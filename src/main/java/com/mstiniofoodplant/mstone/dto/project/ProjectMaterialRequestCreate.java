package com.mstiniofoodplant.mstone.dto.project;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ProjectMaterialRequestCreate(
        UUID phaseId,
        UUID requestedByEmployeeId,
        Boolean releaseImmediately,
        String purpose,
        String remarks,
        @NotEmpty(message = "At least one material or tool item is required")
        @Valid
        List<LineItem> items
) {
    public record LineItem(
            @NotNull(message = "Item ID is required")
            UUID itemId,
            UUID assetId,
            @NotNull(message = "Storage location ID is required")
            UUID locationId,
            @NotNull(message = "Quantity is required")
            @DecimalMin(value = "0.01", message = "Quantity must be greater than zero")
            BigDecimal quantity,
            String remarks
    ) {}
}
