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
public class StockIssuanceItemRequest {

    @NotNull(message = "Item ID is required")
    private UUID itemId;

    private UUID assetId;

    @NotNull(message = "Source location ID is required")
    private UUID locationId;

    @NotNull(message = "Quantity issued is required")
    @DecimalMin(value = "0.01", message = "Quantity issued must be greater than zero")
    private BigDecimal quantityIssued;

    @Builder.Default
    private AssetCondition conditionOnRelease = AssetCondition.GOOD;

    private String remarks;
}
