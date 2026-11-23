package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.enums.AssetCondition;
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
public class StockReturnItemRequest {

    private UUID issuanceItemId;

    @NotNull(message = "Item ID is required")
    private UUID itemId;

    private UUID assetId;

    @NotNull(message = "Destination location ID is required")
    private UUID locationId;

    @NotNull(message = "Quantity returned is required")
    @DecimalMin(value = "0.01", message = "Quantity returned must be greater than zero")
    private BigDecimal quantityReturned;

    @Builder.Default
    private AssetCondition conditionOnReturn = AssetCondition.GOOD;

    @Builder.Default
    private Boolean acceptedBackToInventory = true;

    private String remarks;
}
