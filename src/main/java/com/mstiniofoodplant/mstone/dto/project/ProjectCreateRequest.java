package com.mstiniofoodplant.mstone.dto.project;

import com.mstiniofoodplant.mstone.enums.ProjectCategory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ProjectCreateRequest(
        @Size(max = 50, message = "Project code must not exceed 50 characters")
        String projectCode,
        @NotBlank(message = "Project title is required")
        @Size(max = 200, message = "Project title must not exceed 200 characters")
        String title,
        String description,
        @NotNull(message = "Project category is required")
        ProjectCategory category,
        @Size(max = 150, message = "Location area must not exceed 150 characters")
        String locationArea,
        UUID projectLeadEmployeeId,
        UUID departmentId,
        @DecimalMin(value = "0.00", message = "Estimated budget cannot be negative")
        BigDecimal estimatedBudget,
        LocalDate startDate,
        LocalDate targetEndDate,
        @Valid
        List<ProjectPhaseRequest> initialPhases
) {}
