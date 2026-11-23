package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.model.InventoryAdjustmentItem;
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
public class InventoryAdjustmentItemResponse {

    private UUID id;
    private UUID adjustmentId;
    private UUID itemId;
    private String itemCode;
    private String itemName;
    private UUID locationId;
    private String locationCode;
    private String locationName;
    private UUID assetId;
    private String assetTag;
    private String serialNumber;
    private BigDecimal bookQuantity;
    private BigDecimal physicalQuantity;
    private BigDecimal discrepancyQuantity;
    private BigDecimal unitCost;
    private String notes;

    public static InventoryAdjustmentItemResponse fromEntity(InventoryAdjustmentItem entity) {
        if (entity == null) return null;

        return InventoryAdjustmentItemResponse.builder()
                .id(entity.getId())
                .adjustmentId(entity.getAdjustment() != null ? entity.getAdjustment().getId() : null)
                .itemId(entity.getItem() != null ? entity.getItem().getId() : null)
                .itemCode(entity.getItem() != null ? entity.getItem().getItemCode() : null)
                .itemName(entity.getItem() != null ? entity.getItem().getItemName() : null)
                .locationId(entity.getLocation() != null ? entity.getLocation().getId() : null)
                .locationCode(entity.getLocation() != null ? entity.getLocation().getLocationCode() : null)
                .locationName(entity.getLocation() != null ? entity.getLocation().getLocationName() : null)
                .assetId(entity.getAsset() != null ? entity.getAsset().getId() : null)
                .assetTag(entity.getAsset() != null ? entity.getAsset().getAssetTag() : null)
                .serialNumber(entity.getAsset() != null ? entity.getAsset().getSerialNumber() : null)
                .bookQuantity(entity.getBookQuantity())
                .physicalQuantity(entity.getPhysicalQuantity())
                .discrepancyQuantity(entity.getDiscrepancyQuantity())
                .unitCost(entity.getUnitCost())
                .notes(entity.getNotes())
                .build();
    }
}
