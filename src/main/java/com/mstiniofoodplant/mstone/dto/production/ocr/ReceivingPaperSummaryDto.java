package com.mstiniofoodplant.mstone.dto.production.ocr;

import java.math.BigDecimal;

public record ReceivingPaperSummaryDto(
        Integer paperTotalCoops,
        Integer paperGrossHeads,
        Integer paperNetHeads,
        BigDecimal paperGrossWeightKg,
        BigDecimal paperTareWeightKg,
        BigDecimal paperGrossNetWeightKg,
        BigDecimal paperFinalNetWeightKg,
        BigDecimal paperAverageLiveWeightKg
) {}
