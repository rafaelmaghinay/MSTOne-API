package com.mstiniofoodplant.mstone.dto.production.ocr;

public record ReceivingOcrDiscrepancyDto(
        String field,
        String label,
        String calculatedValue,
        String paperValue,
        String message
) {}
