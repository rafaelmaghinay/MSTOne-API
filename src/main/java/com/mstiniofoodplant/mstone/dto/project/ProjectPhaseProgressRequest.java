package com.mstiniofoodplant.mstone.dto.project;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ProjectPhaseProgressRequest(
        @NotNull(message = "Progress percent is required")
        @DecimalMin(value = "0.00", message = "Progress percent must be between 0 and 100")
        @DecimalMax(value = "100.00", message = "Progress percent must be between 0 and 100")
        BigDecimal progressPercent,
        String remarks
) {}
