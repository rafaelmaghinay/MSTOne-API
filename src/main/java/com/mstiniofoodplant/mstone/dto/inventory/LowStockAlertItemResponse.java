package com.mstiniofoodplant.mstone.dto.inventory;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LowStockAlertItemResponse {
    private UUID itemId;
    private String itemCode;
    private String itemName;
    private String categoryName;
    private String unitAbbreviation;
    private BigDecimal availableQuantity;
    private BigDecimal minimumStock;
    private BigDecimal reorderQuantity;
    private String alertLevel; // CRITICAL (out of stock) or LOW (<= minimumStock)
    private List<LocationStockSummary> locations;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationStockSummary {
        private UUID locationId;
        private String locationName;
        private String warehouseName;
        private BigDecimal quantityOnHand;
        private BigDecimal quantityAvailable;
    }
}
