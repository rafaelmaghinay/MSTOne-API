package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.enums.AssetCondition;
import com.mstiniofoodplant.mstone.model.StockIssuanceItem;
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
public class StockIssuanceItemResponse {

    private UUID id;
    private UUID issuanceId;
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
    private BigDecimal quantityIssued;
    private BigDecimal quantityReturned;
    private BigDecimal remainingQuantity;
    private AssetCondition conditionOnRelease;
    private String remarks;

    public static StockIssuanceItemResponse fromEntity(StockIssuanceItem entity) {
        if (entity == null) return null;

        BigDecimal remaining = entity.getQuantityIssued() != null && entity.getQuantityReturned() != null
                ? entity.getQuantityIssued().subtract(entity.getQuantityReturned())
                : entity.getQuantityIssued();

        return StockIssuanceItemResponse.builder()
                .id(entity.getId())
                .issuanceId(entity.getIssuance() != null ? entity.getIssuance().getId() : null)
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
                .quantityIssued(entity.getQuantityIssued())
                .quantityReturned(entity.getQuantityReturned())
                .remainingQuantity(remaining)
                .conditionOnRelease(entity.getConditionOnRelease())
                .remarks(entity.getRemarks())
                .build();
    }
}
