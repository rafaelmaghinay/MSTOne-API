package com.mstiniofoodplant.mstone.dto.project;

import com.mstiniofoodplant.mstone.enums.AssetCondition;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ProjectMaterialReturnRequest(
        String remarks,
        @NotEmpty(message = "At least one return item is required")
        @Valid
        List<ReturnLine> items
) {
    public record ReturnLine(
            @NotNull(message = "Request item ID is required")
            UUID requestItemId,
            @NotNull(message = "Return quantity is required")
            @DecimalMin(value = "0.01", message = "Return quantity must be greater than zero")
            BigDecimal returnQuantity,
            UUID returnLocationId,
            AssetCondition returnCondition,
            String remarks
    ) {}
}
