package com.mstiniofoodplant.mstone.service.byproduct;

import com.mstiniofoodplant.mstone.dto.production.byproduct.ByProductItemDto;
import com.mstiniofoodplant.mstone.dto.production.byproduct.ByProductOcrDiscrepancyDto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pure deterministic calculator for By-Products Tally Sheet + Recovery Yield Report (MSTFP PRODUCTION-006).
 *
 * Formulas per SKU:
 *   1. If individual tally batch weights exist (e.g. LIVER: 15 + 15 + 12.36),
 *      SKU Kilos = SUM(tallyWeightsKg).
 *   2. Recovery Report (%) = (SKU Kilos / Production Order Total Net Live Weight Kg) * 100.
 */
public final class ByProductRecoveryCalculator {

    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal RECOVERY_TOLERANCE_PERCENT = new BigDecimal("0.05");
    private static final BigDecimal TALLY_SUM_TOLERANCE_KG = new BigDecimal("0.05");

    public record SkuDefinition(int order, String code, String label) {}

    public static final List<SkuDefinition> STANDARD_SKUS = List.of(
            new SkuDefinition(1, "LIVER", "LIVER"),
            new SkuDefinition(2, "GIZZARD", "GIZZARD"),
            new SkuDefinition(3, "SMALL_INTESTINE", "SMALL INTESTINE"),
            new SkuDefinition(4, "PROVEN", "PROVEN"),
            new SkuDefinition(5, "FEET", "FEET"),
            new SkuDefinition(6, "HEADS", "HEADS"),
            new SkuDefinition(7, "SPLEEN", "SPLEEN"),
            new SkuDefinition(8, "BLOOD", "BLOOD"),
            new SkuDefinition(9, "LARGE_INTESTINE", "LARGE INTESTINE"),
            new SkuDefinition(10, "LUNGS", "LUNGS"),
            new SkuDefinition(11, "CROPS", "CROPS"),
            new SkuDefinition(12, "CHICKEN_WASTE", "CHICKEN WASTE"),
            new SkuDefinition(13, "DOA", "DOA"),
            new SkuDefinition(14, "DAA", "DAA"),
            new SkuDefinition(15, "CONDEMNED_LIVER", "CONDEMNED LIVER"),
            new SkuDefinition(16, "CONDEMNED_BODY_PARTS", "CONDEMNED BODY PARTS")
    );

    public record CalculationResult(
            List<ByProductItemDto> items,
            BigDecimal totalByProductKilos,
            BigDecimal totalRecoveryPercent,
            List<ByProductOcrDiscrepancyDto> discrepancies
    ) {}

    private ByProductRecoveryCalculator() {
    }

    public static CalculationResult calculate(
            List<ByProductItemDto> rawItems,
            BigDecimal totalNetLiveWeightKg) {
        BigDecimal denominator = (totalNetLiveWeightKg != null && totalNetLiveWeightKg.compareTo(BigDecimal.ZERO) > 0)
                ? totalNetLiveWeightKg.setScale(3, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        Map<String, ByProductItemDto> inputByCode = new LinkedHashMap<>();
        List<ByProductItemDto> customItems = new ArrayList<>();

        if (rawItems != null) {
            for (ByProductItemDto item : rawItems) {
                if (item == null) continue;
                String canonicalCode = resolveCanonicalCode(item.skuCode(), item.skuLabel());
                if (canonicalCode != null) {
                    inputByCode.merge(canonicalCode, item, ByProductRecoveryCalculator::mergeItem);
                } else if (item.skuLabel() != null && !item.skuLabel().isBlank()) {
                    customItems.add(item);
                }
            }
        }

        List<ByProductItemDto> normalized = new ArrayList<>(STANDARD_SKUS.size() + customItems.size());
        List<ByProductOcrDiscrepancyDto> discrepancies = new ArrayList<>();
        BigDecimal totalKilos = BigDecimal.ZERO;

        for (SkuDefinition def : STANDARD_SKUS) {
            ByProductItemDto match = inputByCode.get(def.code());
            List<BigDecimal> tallyWeights = sanitizeTallyWeights(match != null ? match.tallyWeightsKg() : null);
            BigDecimal paperTallySum = sanitizeKilos(match != null ? match.paperTallySumKg() : null);

            BigDecimal kilos;
            if (!tallyWeights.isEmpty()) {
                kilos = tallyWeights.stream()
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .setScale(3, RoundingMode.HALF_UP);
                if (paperTallySum != null) {
                    BigDecimal diff = kilos.subtract(paperTallySum).abs();
                    if (diff.compareTo(TALLY_SUM_TOLERANCE_KG) > 0) {
                        discrepancies.add(new ByProductOcrDiscrepancyDto(
                                def.code() + "_TALLY",
                                def.label() + " Tally Sum",
                                kilos.stripTrailingZeros().toPlainString() + " kg",
                                paperTallySum.stripTrailingZeros().toPlainString() + " kg",
                                def.label() + ": tally batches add up to " + kilos.stripTrailingZeros().toPlainString()
                                        + " kg, but circled paper total says " + paperTallySum.stripTrailingZeros().toPlainString() + " kg."
                        ));
                    }
                }
            } else {
                kilos = sanitizeKilos(match != null ? match.kilos() : null);
                if (kilos == null && paperTallySum != null) {
                    kilos = paperTallySum;
                }
            }

            BigDecimal paperPct = match != null ? match.paperRecoveryPercent() : null;
            BigDecimal calcPct = computeRecoveryPercent(kilos, denominator);

            if (kilos != null) {
                totalKilos = totalKilos.add(kilos);
            }

            if (calcPct != null && paperPct != null) {
                BigDecimal diff = calcPct.subtract(paperPct).abs();
                if (diff.compareTo(RECOVERY_TOLERANCE_PERCENT) > 0) {
                    discrepancies.add(new ByProductOcrDiscrepancyDto(
                            def.code(),
                            def.label(),
                            calcPct.toPlainString() + "%",
                            paperPct.setScale(2, RoundingMode.HALF_UP).toPlainString() + "%",
                            def.label() + ": calculated " + calcPct.toPlainString()
                                    + "% (" + kilos.stripTrailingZeros().toPlainString() + " / " + denominator.stripTrailingZeros().toPlainString()
                                    + " × 100), but paper says " + paperPct.toPlainString() + "%."
                    ));
                }
            }

            normalized.add(new ByProductItemDto(
                    def.order(),
                    def.code(),
                    def.label(),
                    kilos,
                    calcPct,
                    paperPct != null ? paperPct.setScale(2, RoundingMode.HALF_UP) : null,
                    tallyWeights,
                    paperTallySum
            ));
        }

        int nextOrder = STANDARD_SKUS.size() + 1;
        for (ByProductItemDto custom : customItems) {
            List<BigDecimal> tallyWeights = sanitizeTallyWeights(custom.tallyWeightsKg());
            BigDecimal kilos = !tallyWeights.isEmpty()
                    ? tallyWeights.stream().reduce(BigDecimal.ZERO, BigDecimal::add).setScale(3, RoundingMode.HALF_UP)
                    : sanitizeKilos(custom.kilos());
            BigDecimal calcPct = computeRecoveryPercent(kilos, denominator);
            if (kilos != null) {
                totalKilos = totalKilos.add(kilos);
            }
            String label = custom.skuLabel().trim().toUpperCase(Locale.ROOT);
            String code = (custom.skuCode() != null && !custom.skuCode().isBlank())
                    ? custom.skuCode().trim().toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "_")
                    : label.replaceAll("[^A-Z0-9]+", "_");
            normalized.add(new ByProductItemDto(
                    nextOrder++,
                    code,
                    label,
                    kilos,
                    calcPct,
                    custom.paperRecoveryPercent(),
                    tallyWeights,
                    sanitizeKilos(custom.paperTallySumKg())
            ));
        }

        totalKilos = totalKilos.setScale(3, RoundingMode.HALF_UP);
        BigDecimal totalRecovery = denominator.compareTo(BigDecimal.ZERO) > 0
                ? totalKilos.multiply(HUNDRED).divide(denominator, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        return new CalculationResult(normalized, totalKilos, totalRecovery, discrepancies);
    }

    private static ByProductItemDto mergeItem(ByProductItemDto existing, ByProductItemDto incoming) {
        List<BigDecimal> mergedTally = new ArrayList<>();
        if (existing.tallyWeightsKg() != null) mergedTally.addAll(existing.tallyWeightsKg());
        if (incoming.tallyWeightsKg() != null) mergedTally.addAll(incoming.tallyWeightsKg());
        return new ByProductItemDto(
                existing.skuOrder() != null ? existing.skuOrder() : incoming.skuOrder(),
                existing.skuCode() != null ? existing.skuCode() : incoming.skuCode(),
                existing.skuLabel() != null ? existing.skuLabel() : incoming.skuLabel(),
                incoming.kilos() != null ? incoming.kilos() : existing.kilos(),
                incoming.recoveryPercent() != null ? incoming.recoveryPercent() : existing.recoveryPercent(),
                incoming.paperRecoveryPercent() != null ? incoming.paperRecoveryPercent() : existing.paperRecoveryPercent(),
                mergedTally,
                incoming.paperTallySumKg() != null ? incoming.paperTallySumKg() : existing.paperTallySumKg()
        );
    }

    public static BigDecimal computeRecoveryPercent(BigDecimal kilos, BigDecimal totalNetLiveWeightKg) {
        if (kilos == null || totalNetLiveWeightKg == null || totalNetLiveWeightKg.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        return kilos.multiply(HUNDRED).divide(totalNetLiveWeightKg, 2, RoundingMode.HALF_UP);
    }

    public static String resolveCanonicalCode(String rawCode, String rawLabel) {
        String candidate = normalizeKey(rawCode != null && !rawCode.isBlank() ? rawCode : rawLabel);
        if (candidate.isEmpty()) return null;

        for (SkuDefinition def : STANDARD_SKUS) {
            if (def.code().equals(candidate) || normalizeKey(def.label()).equals(candidate)) {
                return def.code();
            }
        }
        return switch (candidate) {
            case "PROVENTRICULUS", "PROVENS" -> "PROVEN";
            case "SMALL_INT", "SMALL_INTESTINES", "S_INT" -> "SMALL_INTESTINE";
            case "LARGE_INT", "LARGE_INTESTINES", "L_INT" -> "LARGE_INTESTINE";
            case "HEAD", "CHICKEN_HEAD", "CHICKEN_HEADS" -> "HEADS";
            case "CROP" -> "CROPS";
            case "LUNG" -> "LUNGS";
            case "FOOT", "CHICKEN_FEET" -> "FEET";
            case "WASTE" -> "CHICKEN_WASTE";
            case "CONDEMNED_LIVERS" -> "CONDEMNED_LIVER";
            case "CONDEMNED_PARTS", "CONDEMNED_BODY_PART" -> "CONDEMNED_BODY_PARTS";
            default -> null;
        };
    }

    private static String normalizeKey(String raw) {
        if (raw == null) return "";
        return raw.trim()
                .toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
    }

    private static BigDecimal sanitizeKilos(BigDecimal raw) {
        if (raw == null || raw.compareTo(BigDecimal.ZERO) < 0) {
            return null;
        }
        return raw.setScale(3, RoundingMode.HALF_UP);
    }

    private static List<BigDecimal> sanitizeTallyWeights(List<BigDecimal> rawList) {
        if (rawList == null || rawList.isEmpty()) {
            return List.of();
        }
        List<BigDecimal> cleaned = new ArrayList<>();
        for (BigDecimal w : rawList) {
            if (w != null && w.compareTo(BigDecimal.ZERO) > 0) {
                cleaned.add(w.setScale(3, RoundingMode.HALF_UP));
            }
        }
        return cleaned;
    }
}
