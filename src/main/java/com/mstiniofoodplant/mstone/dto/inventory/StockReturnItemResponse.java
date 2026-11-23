package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.enums.AssetCondition;
import com.mstiniofoodplant.mstone.model.StockReturnItem;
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
public class StockReturnItemResponse {

    private UUID id;
    private UUID stockReturnId;
    private UUID issuanceItemId;
    private UUID itemId;
    private String itemCode;
    private String itemName;
    private UUID assetId;
    private String assetTag;
    private String serialNumber;
    private UUID locationId;
    private String locationCode;
    private String locationName;
    private String warehouseName;
    private BigDecimal quantityReturned;
    private AssetCondition conditionOnReturn;
    private Boolean acceptedBackToInventory;
    private String remarks;

    public static StockReturnItemResponse fromEntity(StockReturnItem entity) {
        if (entity == null) return null;

        return StockReturnItemResponse.builder()
                .id(entity.getId())
                .stockReturnId(entity.getStockReturn() != null ? entity.getStockReturn().getId() : null)
                .issuanceItemId(entity.getIssuanceItem() != null ? entity.getIssuanceItem().getId() : null)
                .itemId(entity.getItem() != null ? entity.getItem().getId() : null)
                .itemCode(entity.getItem() != null ? entity.getItem().getItemCode() : null)
                .itemName(entity.getItem() != null ? entity.getItem().getItemName() : null)
                .assetId(entity.getAsset() != null ? entity.getAsset().getId() : null)
                .assetTag(entity.getAsset() != null ? entity.getAsset().getAssetTag() : null)
                .serialNumber(entity.getAsset() != null ? entity.getAsset().getSerialNumber() : null)
                .locationId(entity.getLocation() != null ? entity.getLocation().getId() : null)
                .locationCode(entity.getLocation() != null ? entity.getLocation().getLocationCode() : null)
                .locationName(entity.getLocation() != null ? entity.getLocation().getLocationName() : null)
                .warehouseName(entity.getLocation() != null && entity.getLocation().getWarehouse() != null
                        ? entity.getLocation().getWarehouse().getWarehouseName() : null)
                .quantityReturned(entity.getQuantityReturned())
                .conditionOnReturn(entity.getConditionOnReturn())
                .acceptedBackToInventory(entity.getAcceptedBackToInventory())
                .remarks(entity.getRemarks())
                .build();
    }
}
