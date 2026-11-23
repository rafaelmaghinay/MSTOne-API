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
public class InventoryValuationResponse {

    private BigDecimal totalValuation;
    private long totalItems;
    private BigDecimal totalQuantityOnHand;
    private List<CategoryValuation> categories;
    private List<ItemValuation> items;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryValuation {
        private UUID categoryId;
        private String categoryName;
        private long itemCount;
        private BigDecimal totalQuantity;
        private BigDecimal totalValuation;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ItemValuation {
        private UUID itemId;
        private String itemCode;
        private String itemName;
        private String categoryName;
        private String unitAbbreviation;
        private BigDecimal quantityOnHand;
        private BigDecimal unitCost;
        private BigDecimal totalValue;
    }
}
