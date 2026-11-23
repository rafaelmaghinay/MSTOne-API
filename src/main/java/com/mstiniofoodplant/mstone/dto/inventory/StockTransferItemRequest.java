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
public class StockTransferItemRequest {

    @NotNull(message = "Item ID is required")
    private UUID itemId;

    private UUID assetId;

    @NotNull(message = "Source location ID is required")
    private UUID fromLocationId;

    @NotNull(message = "Destination location ID is required")
    private UUID toLocationId;

    @NotNull(message = "Transfer quantity is required")
    @DecimalMin(value = "0.01", message = "Transfer quantity must be greater than zero")
    private BigDecimal quantity;

    private String remarks;
}
