package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.model.StockTransferItem;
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
public class StockTransferItemResponse {

    private UUID id;
    private UUID transferId;
    private UUID itemId;
    private String itemCode;
    private String itemName;
    private UUID assetId;
    private String assetTag;
    private String serialNumber;
    private UUID fromLocationId;
    private String fromLocationCode;
    private String fromLocationName;
    private UUID toLocationId;
    private String toLocationCode;
    private String toLocationName;
    private BigDecimal quantity;
    private String remarks;

    public static StockTransferItemResponse fromEntity(StockTransferItem entity) {
        if (entity == null) return null;

        return StockTransferItemResponse.builder()
                .id(entity.getId())
                .transferId(entity.getTransfer() != null ? entity.getTransfer().getId() : null)
                .itemId(entity.getItem() != null ? entity.getItem().getId() : null)
                .itemCode(entity.getItem() != null ? entity.getItem().getItemCode() : null)
                .itemName(entity.getItem() != null ? entity.getItem().getItemName() : null)
                .assetId(entity.getAsset() != null ? entity.getAsset().getId() : null)
                .assetTag(entity.getAsset() != null ? entity.getAsset().getAssetTag() : null)
                .serialNumber(entity.getAsset() != null ? entity.getAsset().getSerialNumber() : null)
                .fromLocationId(entity.getFromLocation() != null ? entity.getFromLocation().getId() : null)
                .fromLocationCode(entity.getFromLocation() != null ? entity.getFromLocation().getLocationCode() : null)
                .fromLocationName(entity.getFromLocation() != null ? entity.getFromLocation().getLocationName() : null)
                .toLocationId(entity.getToLocation() != null ? entity.getToLocation().getId() : null)
                .toLocationCode(entity.getToLocation() != null ? entity.getToLocation().getLocationCode() : null)
                .toLocationName(entity.getToLocation() != null ? entity.getToLocation().getLocationName() : null)
                .quantity(entity.getQuantity())
                .remarks(entity.getRemarks())
                .build();
    }
}
