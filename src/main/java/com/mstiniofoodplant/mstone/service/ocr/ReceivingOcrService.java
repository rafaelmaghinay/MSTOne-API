package com.mstiniofoodplant.mstone.service.ocr;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.mstiniofoodplant.mstone.dto.production.ocr.ReceivingDeductionsDto;
import com.mstiniofoodplant.mstone.dto.production.ocr.ReceivingOcrExtractResponse;
import com.mstiniofoodplant.mstone.dto.production.ocr.ReceivingPaperSummaryDto;
import com.mstiniofoodplant.mstone.dto.production.ocr.TallyRowDto;
import com.mstiniofoodplant.mstone.dto.production.ocr.TareRowDto;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ReceivingOcrService {

    private static final long MAX_IMAGE_BYTES = 12L * 1024L * 1024L;
    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp", "image/heic", "image/heif"
    );
    private static final Pattern TIME_12H_PATTERN = Pattern.compile(
            "(?i)\\b(\\d{1,2})[:.;](\\d{2})\\s*(AM|PM|A\\.M\\.?|P\\.M\\.?)\\b"
    );
    private static final Pattern TIME_24H_PATTERN = Pattern.compile(
            "\\b([01]?\\d|2[0-3]):([0-5]\\d)\\b"
    );

    private final GeminiReceivingOcrProvider geminiProvider;
    private final OllamaReceivingOcrProvider ollamaProvider;
    private final CurrentUserResolver currentUserResolver;
    private final ObjectMapper objectMapper;
    private final String configuredProvider;

    public ReceivingOcrService(
            GeminiReceivingOcrProvider geminiProvider,
            OllamaReceivingOcrProvider ollamaProvider,
            CurrentUserResolver currentUserResolver,
            ObjectMapper objectMapper,
            @Value("${app.ocr.provider:gemini}") String configuredProvider) {
        this.geminiProvider = geminiProvider;
        this.ollamaProvider = ollamaProvider;
        this.currentUserResolver = currentUserResolver;
        this.objectMapper = objectMapper;
        this.configuredProvider = configuredProvider != null ? configuredProvider.trim().toLowerCase(Locale.ROOT) : "gemini";
    }

    public ReceivingOcrExtractResponse extractFromForms(
            MultipartFile withdrawalForm,
            MultipartFile tallySheet,
            LocalDate anchorDateHint,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionOperateAccess(httpRequest, "Running handwriting OCR on live chicken receiving forms");

        List<ReceivingOcrImage> images = new ArrayList<>(2);
        boolean hasWithdrawal = withdrawalForm != null && !withdrawalForm.isEmpty();
        boolean hasTally = tallySheet != null && !tallySheet.isEmpty();

        if (!hasWithdrawal && !hasTally) {
            throw new IllegalArgumentException("Please upload at least one photo (Withdrawal Authority Form and/or Birds Tally Sheet).");
        }

        if (hasWithdrawal) {
            images.add(validateAndReadImage(withdrawalForm, "WITHDRAWAL AUTHORITY FORM"));
        }
        if (hasTally) {
            images.add(validateAndReadImage(tallySheet, "BIRDS TALLY SHEET"));
        }

        ReceivingOcrProvider provider = selectProvider();
        String rawJson = provider.extractStructuredJson(images, buildExtractionPrompt(hasWithdrawal, hasTally));

        return parseAndCalculate(rawJson, provider.providerName(), hasWithdrawal, hasTally, anchorDateHint);
    }

    ReceivingOcrExtractResponse parseAndCalculate(
            String rawJson,
            String providerUsed,
            boolean hasWithdrawal,
            boolean hasTally,
            LocalDate anchorDateHint) {
        try {
            JsonNode root = objectMapper.readTree(rawJson);
            ReceivingOcrExtractResponse response = new ReceivingOcrExtractResponse();
            response.setProviderUsed(providerUsed);
            response.setWithdrawalFormParsed(hasWithdrawal);
            response.setTallySheetParsed(hasTally);

            LocalDate parsedDocDate = parseFlexibleDate(textOrNull(root, "documentDate"));
            LocalDate effectiveDate = parsedDocDate != null
                    ? parsedDocDate
                    : (anchorDateHint != null ? anchorDateHint : LocalDate.now());
            response.setDocumentDate(effectiveDate);

            String grower = textOrNull(root, "growerOrFarmName");
            String supplier = textOrNull(root, "supplierName");
            response.setSupplierName(supplier != null ? supplier : grower);
            response.setFarmOrigin(grower != null ? grower : supplier);
            response.setBroilerAddress(textOrNull(root, "broilerAddress"));
            String plate = textOrNull(root, "plateNumber");
            response.setPlateNumber(plate != null ? plate.toUpperCase(Locale.ROOT) : null);
            response.setTripNumber(textOrNull(root, "tripNumber"));
            response.setTruckSealNumber(textOrNull(root, "truckSealNumber"));
            response.setDriverName(textOrNull(root, "driverName"));
            response.setPenNumber(textOrNull(root, "penNumber"));
            response.setSex(normalizeSex(textOrNull(root, "sex")));
            response.setBroilerAge(intOrNull(root, "broilerAge"));
            response.setHeadsWithdrawnFromBroiler(intOrNull(root, "headsWithdrawnFromBroiler"));
            response.setAuthorizedTotalCoops(intOrNull(root, "authorizedTotalCoops"));
            response.setBirdsPerCoop(intOrNull(root, "birdsPerCoop"));
            response.setNumberOfHarvesters(intOrNull(root, "numberOfHarvesters"));
            response.setRemarks(textOrNull(root, "remarks"));

            // Parse actual times anchored to document date (feeds withdrawal evening PM goes to previous evening if arrival is AM)
            JsonNode times = root.path("times");
            LocalTime baviArrivalLt = parseFlexibleTime(textOrNull(times, "baviArrival"));
            LocalTime feedsWithdrawalLt = parseFlexibleTime(textOrNull(times, "feedsWithdrawal"));
            if (feedsWithdrawalLt != null) {
                LocalDate fwDate = (feedsWithdrawalLt.getHour() >= 18 && (baviArrivalLt == null || baviArrivalLt.getHour() < 15))
                        ? effectiveDate.minusDays(1)
                        : effectiveDate;
                response.setFeedsWithdrawalTime(LocalDateTime.of(fwDate, feedsWithdrawalLt));
            }
            response.setBaviDepartureTime(anchorTime(effectiveDate, textOrNull(times, "baviDeparture")));
            response.setFarmArrivalTime(anchorTime(effectiveDate, textOrNull(times, "farmArrival")));
            response.setLoadingStartTime(anchorTime(effectiveDate, textOrNull(times, "loadingStart")));
            response.setLoadingEndTime(anchorTime(effectiveDate, textOrNull(times, "loadingEnd")));
            response.setFarmDepartureTime(anchorTime(effectiveDate, textOrNull(times, "farmDeparture")));
            response.setBaviArrivalTime(anchorTime(effectiveDate, textOrNull(times, "baviArrival")));
            response.setWeighingTime(anchorTime(effectiveDate, textOrNull(times, "weighingStart")));
            response.setWeighingFinishedTime(anchorTime(effectiveDate, textOrNull(times, "weighingFinished")));
            response.setHangingTime(anchorTime(effectiveDate, textOrNull(times, "hangingStart")));
            response.setHangingFinishedTime(anchorTime(effectiveDate, textOrNull(times, "hangingFinished")));

            // Extract raw tally rows
            List<TallyRowDto> rawTallyRows = new ArrayList<>();
            JsonNode tallyNode = root.path("tallyRows");
            if (tallyNode.isArray()) {
                int idx = 1;
                for (JsonNode row : tallyNode) {
                    Integer group = intOrNull(row, "columnGroup");
                    Integer coops = intOrNull(row, "coops");
                    Integer heads = intOrNull(row, "heads");
                    BigDecimal gross = decimalOrNull(row, "grossWeightKg");
                    if (coops == null && heads == null && gross == null) continue;
                    rawTallyRows.add(new TallyRowDto(
                            idx++,
                            group != null && group > 0 ? group : 1,
                            coops,
                            false,
                            heads != null ? heads : 0,
                            gross != null ? gross : BigDecimal.ZERO
                    ));
                }
            }

            // Extract raw tare (actual coops weight) rows
            List<TareRowDto> rawTareRows = new ArrayList<>();
            JsonNode tareNode = root.path("tareRows");
            if (tareNode.isArray()) {
                int idx = 1;
                for (JsonNode item : tareNode) {
                    BigDecimal kg = item.isNumber()
                            ? item.decimalValue()
                            : decimalOrNull(item, "actualCoopWeightKg");
                    if (kg != null && kg.compareTo(BigDecimal.ZERO) > 0) {
                        rawTareRows.add(new TareRowDto(idx++, kg));
                    }
                }
            }

            // Extract deductions (DOA / DAA / Small Birds)
            JsonNode dedNode = root.path("deductions");
            ReceivingDeductionsDto deductions = new ReceivingDeductionsDto(
                    intOrZero(dedNode, "doaHeads"),
                    decimalOrZero(dedNode, "doaWeightKg"),
                    intOrZero(dedNode, "daaHeads"),
                    decimalOrZero(dedNode, "daaWeightKg"),
                    intOrZero(dedNode, "smallBirdsHeads"),
                    decimalOrZero(dedNode, "smallBirdsWeightKg")
            );
            response.setDeductions(deductions);

            // Extract paper handwritten summary for cross-check
            JsonNode paperNode = root.path("paperSummary");
            ReceivingPaperSummaryDto paperSummary = new ReceivingPaperSummaryDto(
                    intOrNull(paperNode, "paperTotalCoops"),
                    intOrNull(paperNode, "paperGrossHeads"),
                    intOrNull(paperNode, "paperNetHeads"),
                    decimalOrNull(paperNode, "paperGrossWeightKg"),
                    decimalOrNull(paperNode, "paperTareWeightKg"),
                    decimalOrNull(paperNode, "paperGrossNetWeightKg"),
                    decimalOrNull(paperNode, "paperFinalNetWeightKg"),
                    decimalOrNull(paperNode, "paperAverageLiveWeightKg")
            );
            response.setPaperSummary(paperSummary);

            // Run deterministic carry-down & calculation math
            ReceivingTallyCalculator.CalculationResult calc = ReceivingTallyCalculator.calculate(
                    rawTallyRows, rawTareRows, deductions, paperSummary
            );
            response.setTallyRows(calc.normalizedTallyRows());
            response.setTareRows(calc.normalizedTareRows());
            response.setCalculatedSummary(calc.summary());
            response.setDiscrepancies(calc.discrepancies());

            List<String> notes = new ArrayList<>();
            JsonNode notesNode = root.path("notes");
            if (notesNode.isArray()) {
                for (JsonNode n : notesNode) {
                    String s = n.asString("").trim();
                    if (!s.isEmpty()) notes.add(s);
                }
            }
            response.setNotes(notes);
            return response;
        } catch (JacksonException ex) {
            throw new IllegalStateException("OCR returned malformed JSON. Please retry with a clearer photo.", ex);
        }
    }

    private ReceivingOcrProvider selectProvider() {
        if ("ollama".equalsIgnoreCase(configuredProvider)) {
            return ollamaProvider;
        }
        return geminiProvider;
    }

    private ReceivingOcrImage validateAndReadImage(MultipartFile file, String label) {
        if (file.getSize() > MAX_IMAGE_BYTES) {
            throw new IllegalArgumentException(label + " exceeds maximum image size of 12 MB.");
        }
        String contentType = file.getContentType();
        if (contentType == null || contentType.isBlank()) {
            contentType = "image/jpeg";
        }
        String normalizedMime = contentType.trim().toLowerCase(Locale.ROOT);
        if (normalizedMime.equals("image/jpg")) {
            normalizedMime = "image/jpeg";
        }
        if (!ALLOWED_MIME_TYPES.contains(normalizedMime)) {
            throw new IllegalArgumentException("Unsupported file type for " + label + ": " + contentType + ". Please upload a JPG, PNG, or WEBP photo.");
        }
        try {
            return new ReceivingOcrImage(label, normalizedMime, file.getBytes());
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read uploaded image for " + label, ex);
        }
    }

    static String buildExtractionPrompt(boolean hasWithdrawal, boolean hasTally) {
        return """
                You are a precision poultry plant document OCR extractor for Bounty Agro Ventures, Inc. (BAVI) live chicken receiving papers.
                The photos may be black-ink originals or blue carbon copies with handwritten digits, margin notes, and handwritten minus deductions.

                CRITICAL EXTRACTION RULES:
                1. Read EVERY filled weighing row in the BIRDS TALLY SHEET across all column groups (columnGroup 1, 2, 3, 4).
                   - Each column group has 3 sub-columns: "NO. of COOPS", "NO. of HEADS", "GROSS WEIGHT".
                   - If "NO. of COOPS" is left BLANK on a row where HEADS or GROSS WEIGHT is filled, return "coops": null (do NOT invent a number; our backend carries it down automatically).
                   - Do NOT include the bottom "TOTAL" row inside tallyRows[]. Put column/sheet totals inside paperSummary instead.
                2. Read EVERY filled value in the "ACTUAL COOPS WEIGHT" (tare weight) column(s) on the right side of the Birds Tally Sheet into tareRows[]. Do NOT include the bottom total inside tareRows[].
                3. Pay special attention to HANDWRITTEN MINUSES and circled deductions (DOA, DAA, SMALL BIRDS):
                   - Example: "1,063 - 4 = 1,059 hds" means paperGrossHeads = 1063, doaHeads = 4, paperNetHeads = 1059.
                   - Example: "1,424 - 5.6 = 1418.4" means paperGrossNetWeightKg = 1424.0, doaWeightKg = 5.6, paperFinalNetWeightKg = 1418.4.
                   - Also read the bottom-left DOA / DAA / SMALL BIRDS table (HEADS and KILOS columns).
                4. On the WITHDRAWAL AUTHORITY FORM, prefer the "ACTUAL" time column over "SCHEDULE" whenever ACTUAL is written.
                   - On the Birds Tally Sheet, look for "WEIGHING STARTED", "WEIGHING FINISHED", and handwritten "S/H" (hangingStart) / "F/H" (hangingFinished).
                5. Return ONLY valid JSON matching this exact schema (use null for unreadable/blank fields, 0 for blank deductions):

                {
                  "documentDate": "YYYY-MM-DD or null",
                  "supplierName": "string or null",
                  "growerOrFarmName": "string or null",
                  "broilerAddress": "string or null",
                  "plateNumber": "string or null",
                  "tripNumber": "string or null",
                  "truckSealNumber": "string or null",
                  "driverName": "string or null",
                  "penNumber": "string or null",
                  "sex": "M | F | M/F | null",
                  "broilerAge": integer or null,
                  "headsWithdrawnFromBroiler": integer or null,
                  "authorizedTotalCoops": integer or null,
                  "birdsPerCoop": integer or null,
                  "numberOfHarvesters": integer or null,
                  "remarks": "string or null",
                  "times": {
                    "feedsWithdrawal": "h:mm AM/PM or null",
                    "baviDeparture": "h:mm AM/PM or null",
                    "farmArrival": "h:mm AM/PM or null",
                    "loadingStart": "h:mm AM/PM or null",
                    "loadingEnd": "h:mm AM/PM or null",
                    "farmDeparture": "h:mm AM/PM or null",
                    "baviArrival": "h:mm AM/PM or null",
                    "weighingStart": "h:mm AM/PM or null",
                    "weighingFinished": "h:mm AM/PM or null",
                    "hangingStart": "h:mm AM/PM or null",
                    "hangingFinished": "h:mm AM/PM or null"
                  },
                  "tallyRows": [
                    { "columnGroup": 1, "coops": 5, "heads": 28, "grossWeightKg": 87.22 }
                  ],
                  "tareRows": [
                    { "actualCoopWeightKg": 55.44 }
                  ],
                  "deductions": {
                    "doaHeads": 0,
                    "doaWeightKg": 0.0,
                    "daaHeads": 0,
                    "daaWeightKg": 0.0,
                    "smallBirdsHeads": 0,
                    "smallBirdsWeightKg": 0.0
                  },
                  "paperSummary": {
                    "paperTotalCoops": integer or null,
                    "paperGrossHeads": integer or null,
                    "paperNetHeads": integer or null,
                    "paperGrossWeightKg": number or null,
                    "paperTareWeightKg": number or null,
                    "paperGrossNetWeightKg": number or null,
                    "paperFinalNetWeightKg": number or null,
                    "paperAverageLiveWeightKg": number or null
                  },
                  "notes": ["any handwritten margin notes or low-confidence warnings"]
                }
                """;
    }

    private LocalDateTime anchorTime(LocalDate date, String rawTime) {
        LocalTime lt = parseFlexibleTime(rawTime);
        return lt != null ? LocalDateTime.of(date, lt) : null;
    }

    static LocalDate parseFlexibleDate(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String cleaned = raw.trim();
        List<DateTimeFormatter> formatters = List.of(
                DateTimeFormatter.ISO_LOCAL_DATE,
                DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US),
                DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US),
                DateTimeFormatter.ofPattern("MM/dd/yyyy", Locale.US),
                DateTimeFormatter.ofPattern("M/d/yyyy", Locale.US),
                DateTimeFormatter.ofPattern("MM/dd/yy", Locale.US),
                DateTimeFormatter.ofPattern("M/d/yy", Locale.US)
        );
        for (DateTimeFormatter fmt : formatters) {
            try {
                return LocalDate.parse(cleaned, fmt);
            } catch (DateTimeParseException ignored) {
                // try next
            }
        }
        return null;
    }

    static LocalTime parseFlexibleTime(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String cleaned = raw.trim();
        Matcher m12 = TIME_12H_PATTERN.matcher(cleaned);
        if (m12.find()) {
            int hour = Integer.parseInt(m12.group(1));
            int minute = Integer.parseInt(m12.group(2));
            String ampm = m12.group(3).toUpperCase(Locale.ROOT);
            if (hour >= 1 && hour <= 12 && minute >= 0 && minute <= 59) {
                boolean isPm = ampm.startsWith("P");
                if (isPm && hour != 12) hour += 12;
                if (!isPm && hour == 12) hour = 0;
                return LocalTime.of(hour, minute);
            }
        }
        Matcher m24 = TIME_24H_PATTERN.matcher(cleaned);
        if (m24.find()) {
            return LocalTime.of(Integer.parseInt(m24.group(1)), Integer.parseInt(m24.group(2)));
        }
        return null;
    }

    private String normalizeSex(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String up = raw.trim().toUpperCase(Locale.ROOT);
        if (up.equals("M") || up.equals("F") || up.equals("M/F")) return up;
        return null;
    }

    private String textOrNull(JsonNode node, String field) {
        if (node == null || node.isMissingNode()) return null;
        JsonNode child = node.path(field);
        if (child.isMissingNode() || child.isNull()) return null;
        String text = child.asString("").trim();
        return (text.isEmpty() || "null".equalsIgnoreCase(text)) ? null : text;
    }

    private Integer intOrNull(JsonNode node, String field) {
        if (node == null || node.isMissingNode()) return null;
        JsonNode child = node.path(field);
        if (child.isMissingNode() || child.isNull()) return null;
        if (child.isNumber()) return child.asInt();
        String s = child.asString("").replace(",", "").trim();
        if (s.isEmpty() || "null".equalsIgnoreCase(s)) return null;
        try {
            return (int) Math.round(Double.parseDouble(s));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private int intOrZero(JsonNode node, String field) {
        Integer v = intOrNull(node, field);
        return (v != null && v > 0) ? v : 0;
    }

    private BigDecimal decimalOrNull(JsonNode node, String field) {
        if (node == null || node.isMissingNode()) return null;
        JsonNode child = node.path(field);
        if (child.isMissingNode() || child.isNull()) return null;
        if (child.isNumber()) return child.decimalValue();
        String s = child.asString("").replace(",", "").trim();
        if (s.isEmpty() || "null".equalsIgnoreCase(s)) return null;
        try {
            return new BigDecimal(s);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private BigDecimal decimalOrZero(JsonNode node, String field) {
        BigDecimal v = decimalOrNull(node, field);
        return (v != null && v.compareTo(BigDecimal.ZERO) > 0) ? v : BigDecimal.ZERO;
    }
}
