package com.mstiniofoodplant.mstone.service.byproduct;

import com.mstiniofoodplant.mstone.dto.production.byproduct.ByProductItemDto;
import com.mstiniofoodplant.mstone.dto.production.byproduct.ByProductOcrExtractResponse;
import com.mstiniofoodplant.mstone.model.LiveChickenReceipt;
import com.mstiniofoodplant.mstone.repository.LiveChickenReceiptRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import com.mstiniofoodplant.mstone.service.ocr.GeminiReceivingOcrProvider;
import com.mstiniofoodplant.mstone.service.ocr.OllamaReceivingOcrProvider;
import com.mstiniofoodplant.mstone.service.ocr.ReceivingOcrImage;
import com.mstiniofoodplant.mstone.service.ocr.ReceivingOcrProvider;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class ByProductOcrService {

    private static final long MAX_IMAGE_BYTES = 12L * 1024L * 1024L;
    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp", "image/heic", "image/heif"
    );

    private final GeminiReceivingOcrProvider geminiProvider;
    private final OllamaReceivingOcrProvider ollamaProvider;
    private final LiveChickenReceiptRepository receiptRepository;
    private final CurrentUserResolver currentUserResolver;
    private final ObjectMapper objectMapper;
    private final String configuredProvider;

    public ByProductOcrService(
            GeminiReceivingOcrProvider geminiProvider,
            OllamaReceivingOcrProvider ollamaProvider,
            LiveChickenReceiptRepository receiptRepository,
            CurrentUserResolver currentUserResolver,
            ObjectMapper objectMapper,
            @Value("${app.ocr.provider:gemini}") String configuredProvider) {
        this.geminiProvider = geminiProvider;
        this.ollamaProvider = ollamaProvider;
        this.receiptRepository = receiptRepository;
        this.currentUserResolver = currentUserResolver;
        this.objectMapper = objectMapper;
        this.configuredProvider = configuredProvider != null ? configuredProvider.trim().toLowerCase(Locale.ROOT) : "gemini";
    }

    public ByProductOcrExtractResponse extractFromForms(
            MultipartFile tallySheet,
            MultipartFile reportPhoto,
            UUID orderId,
            BigDecimal totalNetLiveWeightKgHint,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionQaAccess(httpRequest, "Running handwriting OCR on by-product tally/recovery sheets");

        boolean hasTally = tallySheet != null && !tallySheet.isEmpty();
        boolean hasReport = reportPhoto != null && !reportPhoto.isEmpty();
        if (!hasTally && !hasReport) {
            throw new IllegalArgumentException(
                    "Please capture or upload at least one photo (Tally Sheet - By Products and/or By-Product Recovery Yield Report)."
            );
        }

        List<ReceivingOcrImage> images = new ArrayList<>(2);
        if (hasTally) {
            images.add(validateAndReadImage(tallySheet, "TALLY SHEET - BY PRODUCTS"));
        }
        if (hasReport) {
            images.add(validateAndReadImage(reportPhoto, "BY-PRODUCT RECOVERY YIELD REPORT"));
        }

        BigDecimal orderNetWeight = null;
        if (orderId != null) {
            List<LiveChickenReceipt> receipts = receiptRepository.findByProductionOrderId(orderId);
            BigDecimal sum = receipts.stream()
                    .map(LiveChickenReceipt::getNetLiveWeightKg)
                    .filter(w -> w != null && w.compareTo(BigDecimal.ZERO) > 0)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (sum.compareTo(BigDecimal.ZERO) > 0) {
                orderNetWeight = sum;
            }
        }
        BigDecimal preferredDenominator = (orderNetWeight != null && orderNetWeight.compareTo(BigDecimal.ZERO) > 0)
                ? orderNetWeight
                : (totalNetLiveWeightKgHint != null && totalNetLiveWeightKgHint.compareTo(BigDecimal.ZERO) > 0
                ? totalNetLiveWeightKgHint
                : null);

        ReceivingOcrProvider provider = "ollama".equalsIgnoreCase(configuredProvider) ? ollamaProvider : geminiProvider;
        String rawJson = provider.extractStructuredJson(images, buildExtractionPrompt(hasTally, hasReport));

        return parseAndCalculate(rawJson, provider.providerName(), hasTally, hasReport, preferredDenominator);
    }

    ByProductOcrExtractResponse parseAndCalculate(
            String rawJson,
            String providerUsed,
            boolean hasTally,
            boolean hasReport,
            BigDecimal preferredOrderNetWeightKg) {
        try {
            JsonNode root = objectMapper.readTree(rawJson);
            ByProductOcrExtractResponse response = new ByProductOcrExtractResponse();
            response.setProviderUsed(providerUsed);
            response.setTallySheetParsed(hasTally);
            response.setRecoveryReportParsed(hasReport);
            response.setReportDate(parseFlexibleDate(textOrNull(root, "reportDate")));

            BigDecimal paperNetWeight = decimalOrNull(root, "paperTotalNetWeightKg");
            response.setPaperTotalNetWeightKg(paperNetWeight);
            response.setPreparedByName(textOrNull(root, "preparedByName"));
            response.setVerifiedByName(textOrNull(root, "verifiedByName"));

            BigDecimal effectiveNetWeight = (preferredOrderNetWeightKg != null && preferredOrderNetWeightKg.compareTo(BigDecimal.ZERO) > 0)
                    ? preferredOrderNetWeightKg
                    : (paperNetWeight != null && paperNetWeight.compareTo(BigDecimal.ZERO) > 0
                    ? paperNetWeight
                    : BigDecimal.ZERO);
            response.setEffectiveTotalNetWeightKg(effectiveNetWeight);

            List<ByProductItemDto> rawItems = new ArrayList<>();
            JsonNode itemsNode = root.path("items");
            if (itemsNode.isArray()) {
                int idx = 1;
                for (JsonNode item : itemsNode) {
                    String skuLabel = textOrNull(item, "sku");
                    String skuCode = textOrNull(item, "skuCode");
                    BigDecimal kilos = decimalOrNull(item, "kilos");
                    BigDecimal paperRecovery = decimalOrNull(item, "paperRecoveryPercent");
                    BigDecimal paperTallySum = decimalOrNull(item, "paperTallySumKg");

                    List<BigDecimal> tallyWeights = new ArrayList<>();
                    JsonNode weightsNode = item.path("tallyWeightsKg");
                    if (weightsNode.isArray()) {
                        for (JsonNode w : weightsNode) {
                            BigDecimal val = nodeToDecimal(w);
                            if (val != null && val.compareTo(BigDecimal.ZERO) > 0) {
                                tallyWeights.add(val);
                            }
                        }
                    }

                    if (skuLabel == null && skuCode == null) continue;
                    rawItems.add(new ByProductItemDto(
                            idx++,
                            skuCode,
                            skuLabel,
                            kilos,
                            null,
                            paperRecovery,
                            tallyWeights,
                            paperTallySum
                    ));
                }
            }

            ByProductRecoveryCalculator.CalculationResult calc = ByProductRecoveryCalculator.calculate(
                    rawItems, effectiveNetWeight
            );
            response.setItems(calc.items());
            response.setTotalByProductKilos(calc.totalByProductKilos());
            response.setTotalRecoveryPercent(calc.totalRecoveryPercent());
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
            throw new IllegalStateException("OCR returned malformed JSON. Please retake a clearer photo.", ex);
        }
    }

    static String buildExtractionPrompt(boolean hasTally, boolean hasReport) {
        return """
                You are a precision poultry plant document OCR extractor for MS Tinio Food Plant's
                "Tally Sheet - By Products" and "By-Product Recovery Yield Report" (MSTFP PRODUCTION-006).

                CRITICAL EXTRACTION RULES:
                1. Standard SKUs across both forms (use these exact uppercase names in "sku"):
                   LIVER, GIZZARD, SMALL INTESTINE, PROVEN, FEET, HEADS, SPLEEN, BLOOD, LARGE INTESTINE,
                   LUNGS, CROPS, CHICKEN WASTE, DOA, DAA, CONDEMNED LIVER, CONDEMNED BODY PARTS.
                   - Note: On "Tally Sheet - By Products", "SMALL INT" maps to "SMALL INTESTINE" and "LARGE INT" maps to "LARGE INTESTINE".
                2. For "Tally Sheet - By Products" (multi-row column grid 1..35):
                   - Read EVERY individual weighing entry written down a column into "tallyWeightsKg": [15, 15, 12.36].
                   - Strip unit suffixes like "kg", "kls", "kl" and return plain numbers.
                   - When a column has multiple numbers above an underline and a CIRCLED TOTAL underneath (e.g., 15, 15, 12.36 above line and circled 42.36 below line):
                     * Put ONLY the individual entries [15, 15, 12.36] in "tallyWeightsKg".
                     * Put the circled sum 42.36 in "paperTallySumKg".
                     * Do NOT include the circled total inside "tallyWeightsKg" (otherwise it would be double-counted!).
                   - When a column has ONLY ONE single circled value with no other rows above it (e.g., GIZZARD has just "14.71 kg", SPLEEN has "1 kl", LARGE INT has "15 kls"):
                     * Put [14.71] in "tallyWeightsKg" AND 14.71 in "paperTallySumKg".
                   - Leave empty/blank columns with "tallyWeightsKg": [], "kilos": null, "paperTallySumKg": null.
                3. For "By-Product Recovery Yield Report" (if attached):
                   - Read "reportDate" (YYYY-MM-DD), handwritten top-right net weight ("paperTotalNetWeightKg", e.g., 1418.4),
                     and each SKU's "kilos" and "paperRecoveryPercent".
                   - If BOTH sheets are attached, merge them per SKU: keep "tallyWeightsKg" and "paperTallySumKg" from the Tally Sheet,
                     and "kilos" / "paperRecoveryPercent" from the Recovery Yield Report.
                4. Return ONLY valid JSON matching this exact schema:

                {
                  "reportDate": "YYYY-MM-DD or null",
                  "paperTotalNetWeightKg": number or null,
                  "items": [
                    {
                      "sku": "LIVER",
                      "tallyWeightsKg": [15, 15, 12.36],
                      "paperTallySumKg": 42.36,
                      "kilos": 42.36,
                      "paperRecoveryPercent": 2.98
                    }
                  ],
                  "notes": ["any handwritten notes or low-confidence warnings"]
                }
                """;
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
        if ("image/jpg".equals(normalizedMime)) {
            normalizedMime = "image/jpeg";
        }
        if (!ALLOWED_MIME_TYPES.contains(normalizedMime)) {
            throw new IllegalArgumentException("Unsupported file type for " + label + ": " + contentType + ". Please upload a JPG, PNG, or WEBP photo.");
        }
        try {
            return new ReceivingOcrImage(label, normalizedMime, file.getBytes());
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read uploaded photo for " + label, ex);
        }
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

    private String textOrNull(JsonNode node, String field) {
        if (node == null || node.isMissingNode()) return null;
        JsonNode child = node.path(field);
        if (child.isMissingNode() || child.isNull()) return null;
        String text = child.asString("").trim();
        return (text.isEmpty() || "null".equalsIgnoreCase(text)) ? null : text;
    }

    private BigDecimal decimalOrNull(JsonNode node, String field) {
        if (node == null || node.isMissingNode()) return null;
        return nodeToDecimal(node.path(field));
    }

    private BigDecimal nodeToDecimal(JsonNode child) {
        if (child == null || child.isMissingNode() || child.isNull()) return null;
        if (child.isNumber()) return child.decimalValue();
        String s = child.asString("")
                .replaceAll("(?i)(kgs?|kls?|kl|%)", "")
                .replace(",", "")
                .trim();
        if (s.isEmpty() || "null".equalsIgnoreCase(s)) return null;
        try {
            return new BigDecimal(s);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
