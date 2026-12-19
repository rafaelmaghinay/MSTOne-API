package com.mstiniofoodplant.mstone.dto.production.byproduct;

public record ByProductOcrDiscrepancyDto(
        String skuCode,
        String skuLabel,
        String calculatedRecoveryPercent,
        String paperRecoveryPercent,
        String message
) {}
