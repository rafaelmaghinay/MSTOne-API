package com.mstiniofoodplant.mstone.dto.inventory;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryAdjustmentItemRequest {

    @NotNull(message = "Item ID is required")
    private UUID itemId;

    @NotNull(message = "Location ID is required")
    private UUID locationId;

    private UUID assetId;

    private BigDecimal bookQuantity;

    @NotNull(message = "Physical counted quantity is required")
    @DecimalMin(value = "0.00", message = "Physical quantity cannot be negative")
    private BigDecimal physicalQuantity;

    private BigDecimal unitCost;

    private String notes;
}
