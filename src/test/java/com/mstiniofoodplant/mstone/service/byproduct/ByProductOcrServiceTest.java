package com.mstiniofoodplant.mstone.service.byproduct;

import com.mstiniofoodplant.mstone.dto.production.byproduct.ByProductOcrExtractResponse;
import com.mstiniofoodplant.mstone.repository.LiveChickenReceiptRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import com.mstiniofoodplant.mstone.service.ocr.GeminiReceivingOcrProvider;
import com.mstiniofoodplant.mstone.service.ocr.OllamaReceivingOcrProvider;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class ByProductOcrServiceTest {

    private final ObjectMapper objectMapper = JsonMapper.builder().build();

    @Test
    void parseAndCalculate_sumsTallySheetBatchesAndComputesRecoveryAgainstOrderNetWeight() {
        ByProductOcrService service = new ByProductOcrService(
                mock(GeminiReceivingOcrProvider.class),
                mock(OllamaReceivingOcrProvider.class),
                mock(LiveChickenReceiptRepository.class),
                mock(CurrentUserResolver.class),
                objectMapper,
                "gemini"
        );

        String rawJson = """
                {
                  "reportDate": "December 10, 2026",
                  "paperTotalNetWeightKg": 1418.4,
                  "items": [
                    { "sku": "LIVER", "tallyWeightsKg": [15, 15, 12.36], "paperTallySumKg": 42.36, "paperRecoveryPercent": 2.98 },
                    { "sku": "SMALL INT", "tallyWeightsKg": [15, 13.14], "paperTallySumKg": 28.14, "paperRecoveryPercent": 1.98 },
                    { "sku": "FEET", "tallyWeightsKg": [15, 15, 15, 4.30], "paperTallySumKg": 49.3, "paperRecoveryPercent": 3.47 },
                    { "sku": "HEADS", "tallyWeightsKg": [15, 15, 4.82], "paperTallySumKg": 34.82 },
                    { "sku": "BLOOD", "tallyWeightsKg": [] }
                  ],
                  "notes": []
                }
                """;

        ByProductOcrExtractResponse res = service.parseAndCalculate(
                rawJson, "gemini:gemini-3.5-flash-lite", true, true, new BigDecimal("1418.4")
        );

        assertEquals(LocalDate.of(2026, 12, 10), res.getReportDate());
        assertTrue(res.isTallySheetParsed());
        assertTrue(res.isRecoveryReportParsed());
        assertEquals(16, res.getItems().size());
        // LIVER: 42.360 kg (3 batches) -> 2.99%
        assertEquals(new BigDecimal("42.360"), res.getItems().get(0).kilos());
        assertEquals(3, res.getItems().get(0).tallyWeightsKg().size());
        assertEquals(new BigDecimal("2.99"), res.getItems().get(0).recoveryPercent());
        // HEADS: 34.820 kg (3 batches) -> 2.45%
        assertEquals(new BigDecimal("34.820"), res.getItems().get(5).kilos());
        assertEquals(new BigDecimal("2.45"), res.getItems().get(5).recoveryPercent());
        // Total = 42.36 + 28.14 + 49.30 + 34.82 = 154.620 kg -> 10.90%
        assertEquals(new BigDecimal("154.620"), res.getTotalByProductKilos());
        assertEquals(new BigDecimal("10.90"), res.getTotalRecoveryPercent());
        assertTrue(res.getDiscrepancies().isEmpty());
    }
}
