package com.mstiniofoodplant.mstone.dto.project;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProjectPhaseRequest(
        Integer phaseOrder,
        @NotBlank(message = "Phase name is required")
        @Size(max = 150, message = "Phase name must not exceed 150 characters")
        String phaseName,
        String description,
        @DecimalMin(value = "0.00", message = "Progress must be between 0 and 100")
        @DecimalMax(value = "100.00", message = "Progress must be between 0 and 100")
        BigDecimal progressPercent,
        LocalDate startDate,
        LocalDate targetEndDate
) {}
