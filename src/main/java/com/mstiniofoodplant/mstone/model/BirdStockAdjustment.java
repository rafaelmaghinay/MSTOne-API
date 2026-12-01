package com.mstiniofoodplant.mstone.model;

import com.mstiniofoodplant.mstone.enums.BirdStockAdjustmentReason;
import com.mstiniofoodplant.mstone.enums.BirdStockAdjustmentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "bird_stock_adjustments")
public class BirdStockAdjustment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "adjustment_number", length = 50, nullable = false, unique = true)
    private String adjustmentNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private BirdStockProduct product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private BirdStockLocation location;

    @Enumerated(EnumType.STRING)
    @Column(name = "adjustment_reason", length = 40, nullable = false)
    private BirdStockAdjustmentReason adjustmentReason;

    @Column(name = "heads_adjustment", nullable = false)
    private Integer headsAdjustment = 0;

    @Column(name = "weight_kg_adjustment", precision = 12, scale = 3, nullable = false)
    private BigDecimal weightKgAdjustment = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    private BirdStockAdjustmentStatus status = BirdStockAdjustmentStatus.PENDING_APPROVAL;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reference_count_id")
    private BirdStockCount referenceCount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_by")
    private Employees requestedBy;

    @Column(name = "requested_at", nullable = false)
    private LocalDateTime requestedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private Employees approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "approval_comments", columnDefinition = "TEXT")
    private String approvalComments;

    @Column(name = "reason_details", columnDefinition = "TEXT")
    private String reasonDetails;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public BirdStockAdjustment() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (requestedAt == null) requestedAt = LocalDateTime.now();
        if (headsAdjustment == null) headsAdjustment = 0;
        if (weightKgAdjustment == null) weightKgAdjustment = BigDecimal.ZERO;
        if (status == null) status = BirdStockAdjustmentStatus.PENDING_APPROVAL;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getAdjustmentNumber() { return adjustmentNumber; }
    public void setAdjustmentNumber(String adjustmentNumber) { this.adjustmentNumber = adjustmentNumber; }

    public BirdStockProduct getProduct() { return product; }
    public void setProduct(BirdStockProduct product) { this.product = product; }

    public BirdStockLocation getLocation() { return location; }
    public void setLocation(BirdStockLocation location) { this.location = location; }

    public BirdStockAdjustmentReason getAdjustmentReason() { return adjustmentReason; }
    public void setAdjustmentReason(BirdStockAdjustmentReason adjustmentReason) { this.adjustmentReason = adjustmentReason; }

    public Integer getHeadsAdjustment() { return headsAdjustment; }
    public void setHeadsAdjustment(Integer headsAdjustment) { this.headsAdjustment = headsAdjustment; }

    public BigDecimal getWeightKgAdjustment() { return weightKgAdjustment; }
    public void setWeightKgAdjustment(BigDecimal weightKgAdjustment) { this.weightKgAdjustment = weightKgAdjustment; }

    public BirdStockAdjustmentStatus getStatus() { return status; }
    public void setStatus(BirdStockAdjustmentStatus status) { this.status = status; }

    public BirdStockCount getReferenceCount() { return referenceCount; }
    public void setReferenceCount(BirdStockCount referenceCount) { this.referenceCount = referenceCount; }

    public Employees getRequestedBy() { return requestedBy; }
    public void setRequestedBy(Employees requestedBy) { this.requestedBy = requestedBy; }

    public LocalDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDateTime requestedAt) { this.requestedAt = requestedAt; }

    public Employees getApprovedBy() { return approvedBy; }
    public void setApprovedBy(Employees approvedBy) { this.approvedBy = approvedBy; }

    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }

    public String getApprovalComments() { return approvalComments; }
    public void setApprovalComments(String approvalComments) { this.approvalComments = approvalComments; }

    public String getReasonDetails() { return reasonDetails; }
    public void setReasonDetails(String reasonDetails) { this.reasonDetails = reasonDetails; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
