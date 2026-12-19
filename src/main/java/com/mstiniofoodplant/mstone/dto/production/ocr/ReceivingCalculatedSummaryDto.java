package com.mstiniofoodplant.mstone.dto.production.ocr;

import java.math.BigDecimal;

public record ReceivingCalculatedSummaryDto(
        int totalCoops,
        int grossDeliveredHeads,
        BigDecimal totalGrossWeightKg,
        BigDecimal totalActualCoopsWeightKg,
        BigDecimal grossNetWeightKg,
        int totalDeductedHeads,
        BigDecimal totalDeductedWeightKg,
        int netAcceptedHeads,
        BigDecimal finalNetLiveWeightKg,
        BigDecimal averageLiveWeightKg
) {}
