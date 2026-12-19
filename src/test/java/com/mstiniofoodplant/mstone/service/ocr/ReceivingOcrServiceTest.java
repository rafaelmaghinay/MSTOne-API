package com.mstiniofoodplant.mstone.service.ocr;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import com.mstiniofoodplant.mstone.dto.production.ocr.ReceivingOcrExtractResponse;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class ReceivingOcrServiceTest {

    private final ObjectMapper objectMapper = JsonMapper.builder().build();

    @Test
    void parseAndCalculate_parsesBountyJsonAnchorsOvernightTimesAndCalculatesMath() {
        GeminiReceivingOcrProvider gemini = new GeminiReceivingOcrProvider(objectMapper, null, "test-key", "gemini-3.5-flash-lite");
        OllamaReceivingOcrProvider ollama = mock(OllamaReceivingOcrProvider.class);
        CurrentUserResolver resolver = mock(CurrentUserResolver.class);

        ReceivingOcrService service = new ReceivingOcrService(gemini, ollama, resolver, objectMapper, "gemini");

        String rawJson = """
                {
                  "documentDate": "December 10, 2026",
                  "supplierName": "GOLDEN BEAK (TIRAMBULO)",
                  "growerOrFarmName": "GOLDEN BEAK (TIRAMBULO)",
                  "broilerAddress": "Lumbangan, Mabinay, Negros Oriental",
                  "plateNumber": "rjc hvp 749",
                  "tripNumber": "01",
                  "truckSealNumber": "0612303",
                  "headsWithdrawnFromBroiler": 1600,
                  "authorizedTotalCoops": 250,
                  "birdsPerCoop": 6,
                  "numberOfHarvesters": 9,
                  "remarks": "Clean up",
                  "times": {
                    "feedsWithdrawal": "11:00 PM",
                    "loadingStart": "6:00 AM",
                    "loadingEnd": "6:43 AM",
                    "baviArrival": "9:57 AM",
                    "weighingStart": "10:20 AM",
                    "weighingFinished": "10:58 AM",
                    "hangingStart": "11:30 AM",
                    "hangingFinished": "12:55 PM"
                  },
                  "tallyRows": [
                    { "columnGroup": 1, "coops": 5, "heads": 28, "grossWeightKg": 87.22 },
                    { "columnGroup": 1, "coops": null, "heads": 32, "grossWeightKg": 88.28 }
                  ],
                  "tareRows": [
                    { "actualCoopWeightKg": 55.44 },
                    { "actualCoopWeightKg": 57.28 }
                  ],
                  "deductions": {
                    "doaHeads": 4,
                    "doaWeightKg": 5.6,
                    "daaHeads": 0,
                    "daaWeightKg": 0,
                    "smallBirdsHeads": 0,
                    "smallBirdsWeightKg": 0
                  },
                  "paperSummary": {
                    "paperTotalCoops": 10,
                    "paperGrossHeads": 60,
                    "paperNetHeads": 56,
                    "paperGrossWeightKg": 175.50,
                    "paperTareWeightKg": 112.72,
                    "paperGrossNetWeightKg": 62.78,
                    "paperFinalNetWeightKg": 57.18
                  }
                }
                """;

        ReceivingOcrExtractResponse res = service.parseAndCalculate(
                rawJson, "gemini:gemini-3.5-flash-lite", true, true, LocalDate.of(2026, 12, 10)
        );

        assertEquals(LocalDate.of(2026, 12, 10), res.getDocumentDate());
        assertEquals("RJC HVP 749", res.getPlateNumber());
        assertEquals("0612303", res.getTruckSealNumber());
        // Overnight 11:00 PM feeds withdrawal anchored to previous evening (Dec 9)
        assertEquals(LocalDateTime.of(2026, 12, 9, 23, 0), res.getFeedsWithdrawalTime());
        assertEquals(LocalDateTime.of(2026, 12, 10, 9, 57), res.getBaviArrivalTime());
        assertEquals(LocalDateTime.of(2026, 12, 10, 12, 55), res.getHangingFinishedTime());

        assertEquals(10, res.getCalculatedSummary().totalCoops());
        assertEquals(60, res.getCalculatedSummary().grossDeliveredHeads());
        assertEquals(new BigDecimal("175.50"), res.getCalculatedSummary().totalGrossWeightKg());
        assertEquals(new BigDecimal("112.72"), res.getCalculatedSummary().totalActualCoopsWeightKg());
        assertEquals(new BigDecimal("57.18"), res.getCalculatedSummary().finalNetLiveWeightKg());
        assertTrue(res.getDiscrepancies().isEmpty());
    }

    @Test
    void geminiProvider_throwsClearErrorWhenApiKeyMissing() {
        GeminiReceivingOcrProvider provider = new GeminiReceivingOcrProvider(objectMapper, null, "", "gemini-3.5-flash-lite");
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> provider.extractStructuredJson(java.util.List.of(), "test")
        );
        assertTrue(ex.getMessage().contains("GEMINI_API_KEY"));
    }

    @Test
    void geminiProvider_stripsMarkdownCodeFencesFromResponse() {
        String fenced = "```json\n{\"plateNumber\":\"ABC 123\"}\n```";
        assertEquals("{\"plateNumber\":\"ABC 123\"}", GeminiReceivingOcrProvider.stripMarkdownCodeFences(fenced));
    }
}
