package com.mstiniofoodplant.mstone.dto.custody;

import com.mstiniofoodplant.mstone.enums.BirdStockAdjustmentReason;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public class BirdStockAdjustmentRequest {

    @NotNull(message = "Product ID is required")
    private UUID productId;

    @NotNull(message = "Location ID is required")
    private UUID locationId;

    @NotNull(message = "Adjustment reason is required")
    private BirdStockAdjustmentReason adjustmentReason;

    private Integer headsAdjustment = 0;
    private BigDecimal weightKgAdjustment = BigDecimal.ZERO;
    private UUID referenceCountId;
    private String reasonDetails;

    public UUID getProductId() { return productId; }
    public void setProductId(UUID productId) { this.productId = productId; }
    public UUID getLocationId() { return locationId; }
    public void setLocationId(UUID locationId) { this.locationId = locationId; }
    public BirdStockAdjustmentReason getAdjustmentReason() { return adjustmentReason; }
    public void setAdjustmentReason(BirdStockAdjustmentReason adjustmentReason) { this.adjustmentReason = adjustmentReason; }
    public Integer getHeadsAdjustment() { return headsAdjustment; }
    public void setHeadsAdjustment(Integer headsAdjustment) { this.headsAdjustment = headsAdjustment; }
    public BigDecimal getWeightKgAdjustment() { return weightKgAdjustment; }
    public void setWeightKgAdjustment(BigDecimal weightKgAdjustment) { this.weightKgAdjustment = weightKgAdjustment; }
    public UUID getReferenceCountId() { return referenceCountId; }
    public void setReferenceCountId(UUID referenceCountId) { this.referenceCountId = referenceCountId; }
    public String getReasonDetails() { return reasonDetails; }
    public void setReasonDetails(String reasonDetails) { this.reasonDetails = reasonDetails; }
}
