package com.mstiniofoodplant.mstone.dto.custody;

import com.mstiniofoodplant.mstone.enums.BirdStockAdjustmentReason;
import com.mstiniofoodplant.mstone.enums.BirdStockAdjustmentStatus;
import com.mstiniofoodplant.mstone.enums.BirdStockCategory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class BirdStockAdjustmentResponse {

    private UUID id;
    private String adjustmentNumber;
    private UUID productId;
    private String productCode;
    private String productName;
    private BirdStockCategory stockCategory;
    private UUID locationId;
    private String locationName;
    private BirdStockAdjustmentReason adjustmentReason;
    private Integer headsAdjustment;
    private BigDecimal weightKgAdjustment;
    private BirdStockAdjustmentStatus status;
    private UUID referenceCountId;
    private String referenceCountNumber;
    private UUID requestedById;
    private String requestedByName;
    private LocalDateTime requestedAt;
    private UUID approvedById;
    private String approvedByName;
    private LocalDateTime approvedAt;
    private String approvalComments;
    private String reasonDetails;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getAdjustmentNumber() { return adjustmentNumber; }
    public void setAdjustmentNumber(String adjustmentNumber) { this.adjustmentNumber = adjustmentNumber; }
    public UUID getProductId() { return productId; }
    public void setProductId(UUID productId) { this.productId = productId; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public BirdStockCategory getStockCategory() { return stockCategory; }
    public void setStockCategory(BirdStockCategory stockCategory) { this.stockCategory = stockCategory; }
    public UUID getLocationId() { return locationId; }
    public void setLocationId(UUID locationId) { this.locationId = locationId; }
    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }
    public BirdStockAdjustmentReason getAdjustmentReason() { return adjustmentReason; }
    public void setAdjustmentReason(BirdStockAdjustmentReason adjustmentReason) { this.adjustmentReason = adjustmentReason; }
    public Integer getHeadsAdjustment() { return headsAdjustment; }
    public void setHeadsAdjustment(Integer headsAdjustment) { this.headsAdjustment = headsAdjustment; }
    public BigDecimal getWeightKgAdjustment() { return weightKgAdjustment; }
    public void setWeightKgAdjustment(BigDecimal weightKgAdjustment) { this.weightKgAdjustment = weightKgAdjustment; }
    public BirdStockAdjustmentStatus getStatus() { return status; }
    public void setStatus(BirdStockAdjustmentStatus status) { this.status = status; }
    public UUID getReferenceCountId() { return referenceCountId; }
    public void setReferenceCountId(UUID referenceCountId) { this.referenceCountId = referenceCountId; }
    public String getReferenceCountNumber() { return referenceCountNumber; }
    public void setReferenceCountNumber(String referenceCountNumber) { this.referenceCountNumber = referenceCountNumber; }
    public UUID getRequestedById() { return requestedById; }
    public void setRequestedById(UUID requestedById) { this.requestedById = requestedById; }
    public String getRequestedByName() { return requestedByName; }
    public void setRequestedByName(String requestedByName) { this.requestedByName = requestedByName; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDateTime requestedAt) { this.requestedAt = requestedAt; }
    public UUID getApprovedById() { return approvedById; }
    public void setApprovedById(UUID approvedById) { this.approvedById = approvedById; }
    public String getApprovedByName() { return approvedByName; }
    public void setApprovedByName(String approvedByName) { this.approvedByName = approvedByName; }
    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }
    public String getApprovalComments() { return approvalComments; }
    public void setApprovalComments(String approvalComments) { this.approvalComments = approvalComments; }
    public String getReasonDetails() { return reasonDetails; }
    public void setReasonDetails(String reasonDetails) { this.reasonDetails = reasonDetails; }
}
