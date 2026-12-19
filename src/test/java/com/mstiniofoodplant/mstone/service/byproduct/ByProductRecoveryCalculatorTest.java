package com.mstiniofoodplant.mstone.service.byproduct;

import com.mstiniofoodplant.mstone.dto.production.byproduct.ByProductItemDto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ByProductRecoveryCalculatorTest {

    @Test
    void calculate_addsTallySheetBatchesAndComputesRecoveryAgainst1418Point4Kg() {
        List<ByProductItemDto> items = List.of(
                new ByProductItemDto(1, "LIVER", "LIVER", null, null, new BigDecimal("2.98"),
                        List.of(new BigDecimal("15"), new BigDecimal("15"), new BigDecimal("12.36")), new BigDecimal("42.36")),
                new ByProductItemDto(2, "GIZZARD", "GIZZARD", null, null, new BigDecimal("1.03"),
                        List.of(new BigDecimal("14.71")), new BigDecimal("14.71")),
                new ByProductItemDto(3, "SMALL_INT", "SMALL INT", null, null, new BigDecimal("1.98"),
                        List.of(new BigDecimal("15"), new BigDecimal("13.14")), new BigDecimal("28.14")),
                new ByProductItemDto(4, "PROVEN", "PROVEN", null, null, new BigDecimal("0.32"),
                        List.of(new BigDecimal("4.6")), new BigDecimal("4.6")),
                new ByProductItemDto(5, "FEET", "FEET", null, null, new BigDecimal("3.47"),
                        List.of(new BigDecimal("15"), new BigDecimal("15"), new BigDecimal("15"), new BigDecimal("4.30")), new BigDecimal("49.3")),
                new ByProductItemDto(6, "HEADS", "HEADS", null, null, null,
                        List.of(new BigDecimal("15"), new BigDecimal("15"), new BigDecimal("4.82")), new BigDecimal("34.82")),
                new ByProductItemDto(7, "SPLEEN", "SPLEEN", null, null, new BigDecimal("0.07"),
                        List.of(new BigDecimal("1")), new BigDecimal("1")),
                new ByProductItemDto(9, "LARGE_INT", "LARGE INT", null, null, new BigDecimal("1.05"),
                        List.of(new BigDecimal("15")), new BigDecimal("15")),
                new ByProductItemDto(10, "LUNGS", "LUNGS", null, null, new BigDecimal("0.68"),
                        List.of(new BigDecimal("9.70")), new BigDecimal("9.70")),
                new ByProductItemDto(11, "CROPS", "CROPS", null, null, new BigDecimal("0.42"),
                        List.of(new BigDecimal("6.0")), new BigDecimal("6.0")),
                new ByProductItemDto(13, "DOA", "DOA", new BigDecimal("4.00"), null, new BigDecimal("0.28")),
                new ByProductItemDto(16, "CONDEMNED_BODY_PARTS", "CONDEMNED BODY PARTS", new BigDecimal("2.40"), null, new BigDecimal("0.16"))
        );

        ByProductRecoveryCalculator.CalculationResult result = ByProductRecoveryCalculator.calculate(
                items, new BigDecimal("1418.4")
        );

        assertEquals(16, result.items().size());
        // LIVER: 15 + 15 + 12.36 = 42.360 kg -> 2.99%
        assertEquals(new BigDecimal("42.360"), result.items().get(0).kilos());
        assertEquals(new BigDecimal("2.99"), result.items().get(0).recoveryPercent());
        // FEET: 15 + 15 + 15 + 4.30 = 49.300 kg -> 3.48%
        assertEquals(new BigDecimal("49.300"), result.items().get(4).kilos());
        assertEquals(new BigDecimal("3.48"), result.items().get(4).recoveryPercent());
        // HEADS: 15 + 15 + 4.82 = 34.820 kg -> 2.45%
        assertEquals(new BigDecimal("34.820"), result.items().get(5).kilos());
        assertEquals(new BigDecimal("2.45"), result.items().get(5).recoveryPercent());
        // BLOOD is blank
        assertNull(result.items().get(7).kilos());
        assertNull(result.items().get(7).recoveryPercent());
        // Total kilos = 177.21 + 34.82 = 212.030 kg -> 14.95%
        assertEquals(new BigDecimal("212.030"), result.totalByProductKilos());
        assertEquals(new BigDecimal("14.95"), result.totalRecoveryPercent());
        assertTrue(result.discrepancies().isEmpty());
    }

    @Test
    void calculate_flagsDiscrepancyWhenTallyBatchSumDiffersFromCircledPaperSum() {
        List<ByProductItemDto> items = List.of(
                new ByProductItemDto(1, "LIVER", "LIVER", null, null, null,
                        List.of(new BigDecimal("15"), new BigDecimal("15"), new BigDecimal("12.36")), new BigDecimal("45.00"))
        );

        ByProductRecoveryCalculator.CalculationResult result = ByProductRecoveryCalculator.calculate(
                items, new BigDecimal("1418.4")
        );

        assertEquals(new BigDecimal("42.360"), result.items().get(0).kilos());
        assertEquals(1, result.discrepancies().size());
        assertEquals("LIVER_TALLY", result.discrepancies().get(0).skuCode());
    }
}
