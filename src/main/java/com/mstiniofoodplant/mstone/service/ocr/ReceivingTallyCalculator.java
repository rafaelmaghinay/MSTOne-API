package com.mstiniofoodplant.mstone.service.ocr;

import com.mstiniofoodplant.mstone.dto.production.ocr.ReceivingCalculatedSummaryDto;
import com.mstiniofoodplant.mstone.dto.production.ocr.ReceivingDeductionsDto;
import com.mstiniofoodplant.mstone.dto.production.ocr.ReceivingOcrDiscrepancyDto;
import com.mstiniofoodplant.mstone.dto.production.ocr.ReceivingPaperSummaryDto;
import com.mstiniofoodplant.mstone.dto.production.ocr.TallyRowDto;
import com.mstiniofoodplant.mstone.dto.production.ocr.TareRowDto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure deterministic calculator for Bounty Birds Tally Sheet & Withdrawal Authority math:
 * - Auto-carries down blank No. of Coops per column group when Heads or Gross Weight is populated
 * - Sums Total Coops, Gross Delivered Heads, Total Gross Weight (kg), and Total Actual Coops Weight (Tare)
 * - Subtracts handwritten minuses (DOA, DAA, Small Birds) for Net Heads, Final Net Live Weight, and ALW
 * - Flags any mismatch between calculated row sums and handwritten paper totals
 */
public final class ReceivingTallyCalculator {

    private static final BigDecimal WEIGHT_TOLERANCE = new BigDecimal("0.05");

    private ReceivingTallyCalculator() {
    }

    public record CalculationResult(
            List<TallyRowDto> normalizedTallyRows,
            List<TareRowDto> normalizedTareRows,
            ReceivingCalculatedSummaryDto summary,
            List<ReceivingOcrDiscrepancyDto> discrepancies
    ) {}

    public static CalculationResult calculate(
            List<TallyRowDto> rawTallyRows,
            List<TareRowDto> rawTareRows,
            ReceivingDeductionsDto deductions,
            ReceivingPaperSummaryDto paperSummary) {

        List<TallyRowDto> normalizedTally = normalizeAndCarryDownTallyRows(rawTallyRows);
        List<TareRowDto> normalizedTare = normalizeTareRows(rawTareRows);

        int totalCoops = 0;
        int grossHeads = 0;
        BigDecimal totalGrossWeight = BigDecimal.ZERO;

        for (TallyRowDto row : normalizedTally) {
            totalCoops += safeInt(row.coopsCount());
            grossHeads += safeInt(row.headsCount());
            totalGrossWeight = totalGrossWeight.add(safeDecimal(row.grossWeightKg()));
        }

        BigDecimal totalActualCoopsWeight = BigDecimal.ZERO;
        for (TareRowDto tare : normalizedTare) {
            totalActualCoopsWeight = totalActualCoopsWeight.add(safeDecimal(tare.actualCoopWeightKg()));
        }

        // If only Withdrawal Authority form was scanned (no tally rows), fall back to paper summary totals
        boolean hasTallyRows = !normalizedTally.isEmpty();
        boolean hasTareRows = !normalizedTare.isEmpty();

        if (!hasTallyRows && paperSummary != null) {
            if (paperSummary.paperTotalCoops() != null && paperSummary.paperTotalCoops() > 0) {
                totalCoops = paperSummary.paperTotalCoops();
            }
            if (paperSummary.paperGrossHeads() != null && paperSummary.paperGrossHeads() > 0) {
                grossHeads = paperSummary.paperGrossHeads();
            }
            if (paperSummary.paperGrossWeightKg() != null && paperSummary.paperGrossWeightKg().compareTo(BigDecimal.ZERO) > 0) {
                totalGrossWeight = paperSummary.paperGrossWeightKg();
            }
        }
        if (!hasTareRows && paperSummary != null
                && paperSummary.paperTareWeightKg() != null
                && paperSummary.paperTareWeightKg().compareTo(BigDecimal.ZERO) > 0) {
            totalActualCoopsWeight = paperSummary.paperTareWeightKg();
        }

        BigDecimal grossNetWeight;
        if (totalGrossWeight.compareTo(BigDecimal.ZERO) > 0) {
            grossNetWeight = totalGrossWeight.subtract(totalActualCoopsWeight).max(BigDecimal.ZERO);
        } else if (paperSummary != null && paperSummary.paperGrossNetWeightKg() != null) {
            grossNetWeight = paperSummary.paperGrossNetWeightKg().max(BigDecimal.ZERO);
        } else {
            grossNetWeight = BigDecimal.ZERO;
        }

        int doaHeads = deductions != null ? safeInt(deductions.doaHeads()) : 0;
        int daaHeads = deductions != null ? safeInt(deductions.daaHeads()) : 0;
        int smallHeads = deductions != null ? safeInt(deductions.smallBirdsHeads()) : 0;
        int totalDeductedHeads = doaHeads + daaHeads + smallHeads;

        BigDecimal doaKg = deductions != null ? safeDecimal(deductions.doaWeightKg()) : BigDecimal.ZERO;
        BigDecimal daaKg = deductions != null ? safeDecimal(deductions.daaWeightKg()) : BigDecimal.ZERO;
        BigDecimal smallKg = deductions != null ? safeDecimal(deductions.smallBirdsWeightKg()) : BigDecimal.ZERO;
        BigDecimal totalDeductedWeight = doaKg.add(daaKg).add(smallKg);

        int netHeads = Math.max(0, grossHeads - totalDeductedHeads);
        BigDecimal finalNetWeight;
        if (grossNetWeight.compareTo(BigDecimal.ZERO) > 0) {
            finalNetWeight = grossNetWeight.subtract(totalDeductedWeight).max(BigDecimal.ZERO);
        } else if (paperSummary != null && paperSummary.paperFinalNetWeightKg() != null) {
            finalNetWeight = paperSummary.paperFinalNetWeightKg().max(BigDecimal.ZERO);
        } else {
            finalNetWeight = BigDecimal.ZERO;
        }

        BigDecimal alw = (netHeads > 0 && finalNetWeight.compareTo(BigDecimal.ZERO) > 0)
                ? finalNetWeight.divide(BigDecimal.valueOf(netHeads), 3, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);

        ReceivingCalculatedSummaryDto summary = new ReceivingCalculatedSummaryDto(
                totalCoops,
                grossHeads,
                totalGrossWeight.setScale(2, RoundingMode.HALF_UP),
                totalActualCoopsWeight.setScale(2, RoundingMode.HALF_UP),
                grossNetWeight.setScale(2, RoundingMode.HALF_UP),
                totalDeductedHeads,
                totalDeductedWeight.setScale(2, RoundingMode.HALF_UP),
                netHeads,
                finalNetWeight.setScale(2, RoundingMode.HALF_UP),
                alw
        );

        List<ReceivingOcrDiscrepancyDto> discrepancies = detectDiscrepancies(
                hasTallyRows, hasTareRows, summary, paperSummary
        );

        return new CalculationResult(normalizedTally, normalizedTare, summary, discrepancies);
    }

    public static List<TallyRowDto> normalizeAndCarryDownTallyRows(List<TallyRowDto> rawRows) {
        if (rawRows == null || rawRows.isEmpty()) {
            return List.of();
        }
        Map<Integer, Integer> lastCoopsByGroup = new HashMap<>();
        List<TallyRowDto> result = new ArrayList<>(rawRows.size());
        int order = 1;

        for (TallyRowDto row : rawRows) {
            if (row == null) continue;
            int group = (row.columnGroup() != null && row.columnGroup() > 0) ? row.columnGroup() : 1;
            int heads = safeInt(row.headsCount());
            BigDecimal gross = safeDecimal(row.grossWeightKg()).setScale(2, RoundingMode.HALF_UP);
            Integer rawCoops = (row.coopsCount() != null && row.coopsCount() > 0) ? row.coopsCount() : null;

            // Skip completely empty rows
            if (rawCoops == null && heads <= 0 && gross.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            boolean carriedDown = false;
            int resolvedCoops;
            if (rawCoops != null) {
                resolvedCoops = rawCoops;
                lastCoopsByGroup.put(group, rawCoops);
            } else {
                Integer previous = lastCoopsByGroup.get(group);
                if (previous != null && previous > 0) {
                    resolvedCoops = previous;
                    carriedDown = true;
                } else {
                    resolvedCoops = 0;
                }
            }

            result.add(new TallyRowDto(
                    order++,
                    group,
                    resolvedCoops,
                    carriedDown,
                    heads,
                    gross
            ));
        }
        return result;
    }

    public static List<TareRowDto> normalizeTareRows(List<TareRowDto> rawRows) {
        if (rawRows == null || rawRows.isEmpty()) {
            return List.of();
        }
        List<TareRowDto> result = new ArrayList<>(rawRows.size());
        int order = 1;
        for (TareRowDto row : rawRows) {
            if (row == null) continue;
            BigDecimal kg = safeDecimal(row.actualCoopWeightKg()).setScale(2, RoundingMode.HALF_UP);
            if (kg.compareTo(BigDecimal.ZERO) <= 0) continue;
            result.add(new TareRowDto(order++, kg));
        }
        return result;
    }

    private static List<ReceivingOcrDiscrepancyDto> detectDiscrepancies(
            boolean hasTallyRows,
            boolean hasTareRows,
            ReceivingCalculatedSummaryDto calc,
            ReceivingPaperSummaryDto paper) {
        if (paper == null) {
            return List.of();
        }
        List<ReceivingOcrDiscrepancyDto> alerts = new ArrayList<>();

        if (hasTallyRows && paper.paperTotalCoops() != null && paper.paperTotalCoops() > 0
                && calc.totalCoops() != paper.paperTotalCoops()) {
            alerts.add(new ReceivingOcrDiscrepancyDto(
                    "totalCoops",
                    "Total No. of Coops",
                    String.valueOf(calc.totalCoops()),
                    String.valueOf(paper.paperTotalCoops()),
                    "Tally rows sum to " + calc.totalCoops() + " coops, while the paper total says "
                            + paper.paperTotalCoops() + ". Please verify coops per row."
            ));
        }

        if (hasTallyRows && paper.paperGrossHeads() != null && paper.paperGrossHeads() > 0
                && calc.grossDeliveredHeads() != paper.paperGrossHeads()) {
            int diff = calc.grossDeliveredHeads() - paper.paperGrossHeads();
            String sign = diff > 0 ? "+" : "";
            alerts.add(new ReceivingOcrDiscrepancyDto(
                    "grossDeliveredHeads",
                    "Total No. of Heads (Gross)",
                    String.valueOf(calc.grossDeliveredHeads()),
                    String.valueOf(paper.paperGrossHeads()),
                    "Tally rows sum to " + calc.grossDeliveredHeads() + " heads (" + sign + diff
                            + " vs " + paper.paperGrossHeads() + " written on paper). Check individual head counts."
            ));
        }

        if (hasTallyRows && paper.paperGrossWeightKg() != null
                && paper.paperGrossWeightKg().compareTo(BigDecimal.ZERO) > 0
                && calc.totalGrossWeightKg().subtract(paper.paperGrossWeightKg()).abs().compareTo(WEIGHT_TOLERANCE) > 0) {
            alerts.add(new ReceivingOcrDiscrepancyDto(
                    "totalGrossWeightKg",
                    "Total Gross Weight (kg)",
                    calc.totalGrossWeightKg().toPlainString(),
                    paper.paperGrossWeightKg().setScale(2, RoundingMode.HALF_UP).toPlainString(),
                    "Tally gross weight rows sum to " + calc.totalGrossWeightKg() + " kg vs "
                            + paper.paperGrossWeightKg().setScale(2, RoundingMode.HALF_UP) + " kg written on paper."
            ));
        }

        if (hasTareRows && paper.paperTareWeightKg() != null
                && paper.paperTareWeightKg().compareTo(BigDecimal.ZERO) > 0
                && calc.totalActualCoopsWeightKg().subtract(paper.paperTareWeightKg()).abs().compareTo(WEIGHT_TOLERANCE) > 0) {
            alerts.add(new ReceivingOcrDiscrepancyDto(
                    "totalActualCoopsWeightKg",
                    "Total Actual Coops Weight (kg)",
                    calc.totalActualCoopsWeightKg().toPlainString(),
                    paper.paperTareWeightKg().setScale(2, RoundingMode.HALF_UP).toPlainString(),
                    "Actual Coops Weight rows sum to " + calc.totalActualCoopsWeightKg() + " kg vs "
                            + paper.paperTareWeightKg().setScale(2, RoundingMode.HALF_UP) + " kg written on paper."
            ));
        }

        if ((hasTallyRows || hasTareRows) && paper.paperFinalNetWeightKg() != null
                && paper.paperFinalNetWeightKg().compareTo(BigDecimal.ZERO) > 0
                && calc.finalNetLiveWeightKg().subtract(paper.paperFinalNetWeightKg()).abs().compareTo(WEIGHT_TOLERANCE) > 0) {
            alerts.add(new ReceivingOcrDiscrepancyDto(
                    "finalNetLiveWeightKg",
                    "Final Net Live Weight (kg)",
                    calc.finalNetLiveWeightKg().toPlainString(),
                    paper.paperFinalNetWeightKg().setScale(2, RoundingMode.HALF_UP).toPlainString(),
                    "Calculated final net weight (" + calc.finalNetLiveWeightKg() + " kg after deductions) differs from paper net weight ("
                            + paper.paperFinalNetWeightKg().setScale(2, RoundingMode.HALF_UP) + " kg)."
            ));
        }

        return alerts;
    }

    private static int safeInt(Integer value) {
        return (value != null && value > 0) ? value : 0;
    }

    private static BigDecimal safeDecimal(BigDecimal value) {
        return (value != null && value.compareTo(BigDecimal.ZERO) > 0) ? value : BigDecimal.ZERO;
    }
}
