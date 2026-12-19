package com.mstiniofoodplant.mstone.service.ocr;

import com.mstiniofoodplant.mstone.dto.production.ocr.ReceivingDeductionsDto;
import com.mstiniofoodplant.mstone.dto.production.ocr.ReceivingPaperSummaryDto;
import com.mstiniofoodplant.mstone.dto.production.ocr.TallyRowDto;
import com.mstiniofoodplant.mstone.dto.production.ocr.TareRowDto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReceivingTallyCalculatorTest {

    @Test
    void calculate_carriesDownBlankCoopsAndComputesExactGoldenBeakTotals() {
        List<TallyRowDto> tallyRows = new ArrayList<>();
        // Column group 1: 25 rows x 5 coops (rows 11-24 have null coops -> auto carry-down 5) = 125 coops
        for (int i = 1; i <= 25; i++) {
            Integer coops = (i <= 10 || i == 25) ? 5 : null;
            int heads = (i == 25) ? 38 : 30; // 24*30 + 38 = 758 heads
            BigDecimal weight = (i == 25) ? new BigDecimal("81.54") : new BigDecimal("81.5833");
            tallyRows.add(new TallyRowDto(i, 1, coops, false, heads, weight));
        }
        // Adjust row 1 gross weight so group 1 sums cleanly to 2039.54
        BigDecimal group1Current = tallyRows.stream()
                .map(TallyRowDto::grossWeightKg)
                .map(w -> w.setScale(2, java.math.RoundingMode.HALF_UP))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal delta1 = new BigDecimal("2039.54").subtract(group1Current);
        TallyRowDto first = tallyRows.get(0);
        tallyRows.set(0, new TallyRowDto(1, 1, 5, false, first.headsCount(), first.grossWeightKg().add(delta1)));

        // Column group 3: 8 rows x 5 coops + 1 row x 3 coops = 43 coops, 305 heads, 740.38 kg
        int[] group3Heads = {34, 39, 33, 30, 33, 39, 34, 39, 24}; // sums to 305
        BigDecimal[] group3Weights = {
                new BigDecimal("86.44"), new BigDecimal("84.90"), new BigDecimal("84.86"),
                new BigDecimal("80.50"), new BigDecimal("81.74"), new BigDecimal("88.60"),
                new BigDecimal("84.54"), new BigDecimal("93.90"), new BigDecimal("54.90")
        }; // sums to 740.38
        for (int i = 0; i < group3Heads.length; i++) {
            Integer coops = (i == 0 || i == 7) ? Integer.valueOf(5) : (i == 8 ? Integer.valueOf(3) : null);
            tallyRows.add(new TallyRowDto(26 + i, 3, coops, false, group3Heads[i], group3Weights[i]));
        }

        // Actual Coops Weight (tare): sums to 1355.92 kg
        List<TareRowDto> tareRows = List.of(
                new TareRowDto(1, new BigDecimal("700.00")),
                new TareRowDto(2, new BigDecimal("655.92"))
        );

        // Handwritten minuses: DOA 4 heads / 5.6 kg
        ReceivingDeductionsDto deductions = new ReceivingDeductionsDto(
                4, new BigDecimal("5.60"),
                0, BigDecimal.ZERO,
                0, BigDecimal.ZERO
        );

        ReceivingPaperSummaryDto paper = new ReceivingPaperSummaryDto(
                168,
                1063,
                1059,
                new BigDecimal("2779.92"),
                new BigDecimal("1355.92"),
                new BigDecimal("1424.00"),
                new BigDecimal("1418.40"),
                new BigDecimal("1.339")
        );

        ReceivingTallyCalculator.CalculationResult result = ReceivingTallyCalculator.calculate(
                tallyRows, tareRows, deductions, paper
        );

        // Verify carry-down flagged on row 11 (index 10)
        assertEquals(5, result.normalizedTallyRows().get(10).coopsCount());
        assertTrue(Boolean.TRUE.equals(result.normalizedTallyRows().get(10).coopsCarriedDown()));
        assertFalse(Boolean.TRUE.equals(result.normalizedTallyRows().get(0).coopsCarriedDown()));

        // Verify exact totals
        assertEquals(168, result.summary().totalCoops());
        assertEquals(1063, result.summary().grossDeliveredHeads());
        assertEquals(new BigDecimal("2779.92"), result.summary().totalGrossWeightKg());
        assertEquals(new BigDecimal("1355.92"), result.summary().totalActualCoopsWeightKg());
        assertEquals(new BigDecimal("1424.00"), result.summary().grossNetWeightKg());
        assertEquals(4, result.summary().totalDeductedHeads());
        assertEquals(new BigDecimal("5.60"), result.summary().totalDeductedWeightKg());
        assertEquals(1059, result.summary().netAcceptedHeads());
        assertEquals(new BigDecimal("1418.40"), result.summary().finalNetLiveWeightKg());
        assertEquals(new BigDecimal("1.339"), result.summary().averageLiveWeightKg());
        assertTrue(result.discrepancies().isEmpty());
    }

    @Test
    void calculate_subtractsDoaDaaSmallBirdsAndFlagsPaperMismatch() {
        List<TallyRowDto> tally = List.of(
                new TallyRowDto(1, 1, 5, false, 30, new BigDecimal("90.00")),
                new TallyRowDto(2, 1, null, false, 30, new BigDecimal("90.00"))
        );
        List<TareRowDto> tare = List.of(new TareRowDto(1, new BigDecimal("50.00")));
        ReceivingDeductionsDto deductions = new ReceivingDeductionsDto(
                2, new BigDecimal("3.00"),
                1, new BigDecimal("1.50"),
                3, new BigDecimal("2.50")
        );
        ReceivingPaperSummaryDto paper = new ReceivingPaperSummaryDto(
                10,
                65, // Paper says 65 heads, rows sum to 60 -> discrepancy alert!
                59,
                new BigDecimal("180.00"),
                new BigDecimal("50.00"),
                new BigDecimal("130.00"),
                new BigDecimal("123.00"),
                new BigDecimal("2.278")
        );

        ReceivingTallyCalculator.CalculationResult result = ReceivingTallyCalculator.calculate(
                tally, tare, deductions, paper
        );

        assertEquals(10, result.summary().totalCoops());
        assertEquals(60, result.summary().grossDeliveredHeads());
        assertEquals(6, result.summary().totalDeductedHeads());
        assertEquals(new BigDecimal("7.00"), result.summary().totalDeductedWeightKg());
        assertEquals(54, result.summary().netAcceptedHeads());
        assertEquals(new BigDecimal("123.00"), result.summary().finalNetLiveWeightKg());
        assertEquals(1, result.discrepancies().size());
        assertEquals("grossDeliveredHeads", result.discrepancies().get(0).field());
    }
}
