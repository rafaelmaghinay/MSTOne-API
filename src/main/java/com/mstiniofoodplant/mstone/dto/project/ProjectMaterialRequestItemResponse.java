package com.mstiniofoodplant.mstone.dto.project;

import com.mstiniofoodplant.mstone.enums.AssetCondition;
import com.mstiniofoodplant.mstone.enums.TrackingType;
import com.mstiniofoodplant.mstone.model.ProjectMaterialRequestItem;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProjectMaterialRequestItemResponse(
        UUID id,
        UUID itemId,
        String itemCode,
        String itemName,
        String unitCode,
        TrackingType trackingType,
        UUID assetId,
        String assetTag,
        String serialNumber,
        UUID locationId,
        String locationCode,
        String locationName,
        UUID returnLocationId,
        String returnLocationName,
        BigDecimal requestedQuantity,
        BigDecimal releasedQuantity,
        BigDecimal returnedQuantity,
        BigDecimal netQuantity,
        BigDecimal unitCostSnapshot,
        BigDecimal consumedCost,
        BigDecimal returnedCredit,
        BigDecimal netCost,
        AssetCondition returnCondition,
        LocalDateTime assetReturnedAt,
        String remarks
) {
    public static ProjectMaterialRequestItemResponse fromEntity(ProjectMaterialRequestItem line) {
        BigDecimal released = line.getReleasedQuantity() != null ? line.getReleasedQuantity() : BigDecimal.ZERO;
        BigDecimal returned = line.getReturnedQuantity() != null ? line.getReturnedQuantity() : BigDecimal.ZERO;
        BigDecimal netQty = released.subtract(returned).max(BigDecimal.ZERO);
        BigDecimal unitCost = line.getUnitCostSnapshot() != null ? line.getUnitCostSnapshot() : BigDecimal.ZERO;

        boolean isIndividualAsset = line.getAsset() != null;
        BigDecimal consumedCost = isIndividualAsset
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : released.multiply(unitCost).setScale(2, RoundingMode.HALF_UP);
        BigDecimal returnedCredit = isIndividualAsset
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : returned.multiply(unitCost).setScale(2, RoundingMode.HALF_UP);
        BigDecimal netCost = consumedCost.subtract(returnedCredit).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        return new ProjectMaterialRequestItemResponse(
                line.getId(),
                line.getItem() != null ? line.getItem().getId() : null,
                line.getItem() != null ? line.getItem().getItemCode() : null,
                line.getItem() != null ? line.getItem().getItemName() : null,
                line.getItem() != null && line.getItem().getUnit() != null ? line.getItem().getUnit().getUnitCode() : null,
                line.getItem() != null ? line.getItem().getTrackingType() : null,
                line.getAsset() != null ? line.getAsset().getId() : null,
                line.getAsset() != null ? line.getAsset().getAssetTag() : null,
                line.getAsset() != null ? line.getAsset().getSerialNumber() : null,
                line.getLocation() != null ? line.getLocation().getId() : null,
                line.getLocation() != null ? line.getLocation().getLocationCode() : null,
                line.getLocation() != null ? line.getLocation().getLocationName() : null,
                line.getReturnLocation() != null ? line.getReturnLocation().getId() : null,
                line.getReturnLocation() != null ? line.getReturnLocation().getLocationName() : null,
                line.getRequestedQuantity(),
                released,
                returned,
                netQty,
                unitCost,
                consumedCost,
                returnedCredit,
                netCost,
                line.getReturnCondition(),
                line.getAssetReturnedAt(),
                line.getRemarks()
        );
    }
}
