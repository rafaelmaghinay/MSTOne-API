package com.mstiniofoodplant.mstone.model;

import com.mstiniofoodplant.mstone.enums.MarinationBatchStatus;
import com.mstiniofoodplant.mstone.enums.MarinationMethod;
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
@Table(name = "marination_batches")
public class MarinationBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "batch_number", length = 50, nullable = false, unique = true)
    private String batchNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_order_id")
    private ProductionOrder productionOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fca_allocation_id")
    private FcaAllocation fcaAllocation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "handover_receipt_id")
    private BirdStockReceipt handoverReceipt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private BirdStockProduct product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private BirdStockLocation location;

    @Enumerated(EnumType.STRING)
    @Column(name = "marination_method", length = 40, nullable = false)
    private MarinationMethod marinationMethod;

    @Column(name = "curing_duration_hours", nullable = false)
    private Integer curingDurationHours;

    @Column(name = "next_process", length = 100, nullable = false)
    private String nextProcess;

    @Column(name = "initial_heads", nullable = false)
    private Integer initialHeads = 0;

    @Column(name = "initial_weight_kg", precision = 12, scale = 3, nullable = false)
    private BigDecimal initialWeightKg = BigDecimal.ZERO;

    @Column(name = "released_heads")
    private Integer releasedHeads;

    @Column(name = "released_weight_kg", precision = 12, scale = 3)
    private BigDecimal releasedWeightKg;

    @Column(name = "discrepancy_heads", nullable = false)
    private Integer discrepancyHeads = 0;

    @Column(name = "discrepancy_weight_kg", precision = 12, scale = 3, nullable = false)
    private BigDecimal discrepancyWeightKg = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    private MarinationBatchStatus status = MarinationBatchStatus.CREATED;

    @Column(name = "curing_started_at")
    private LocalDateTime curingStartedAt;

    @Column(name = "required_completion_at")
    private LocalDateTime requiredCompletionAt;

    @Column(name = "curing_completed_at")
    private LocalDateTime curingCompletedAt;

    @Column(name = "released_at")
    private LocalDateTime releasedAt;

    @Column(name = "is_early_release", nullable = false)
    private Boolean isEarlyRelease = false;

    @Column(name = "early_release_reason", columnDefinition = "TEXT")
    private String earlyReleaseReason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "early_release_authorized_by")
    private Employees earlyReleaseAuthorizedBy;

    @Column(name = "release_destination", length = 150)
    private String releaseDestination;

    @Column(name = "nearly_complete_notified", nullable = false)
    private Boolean nearlyCompleteNotified = false;

    @Column(name = "completed_notified", nullable = false)
    private Boolean completedNotified = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private Employees createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "released_by")
    private Employees releasedBy;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public MarinationBatch() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (initialHeads == null) initialHeads = 0;
        if (initialWeightKg == null) initialWeightKg = BigDecimal.ZERO;
        if (discrepancyHeads == null) discrepancyHeads = 0;
        if (discrepancyWeightKg == null) discrepancyWeightKg = BigDecimal.ZERO;
        if (status == null) status = MarinationBatchStatus.CREATED;
        if (isEarlyRelease == null) isEarlyRelease = false;
        if (nearlyCompleteNotified == null) nearlyCompleteNotified = false;
        if (completedNotified == null) completedNotified = false;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getBatchNumber() { return batchNumber; }
    public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }

    public ProductionOrder getProductionOrder() { return productionOrder; }
    public void setProductionOrder(ProductionOrder productionOrder) { this.productionOrder = productionOrder; }

    public FcaAllocation getFcaAllocation() { return fcaAllocation; }
    public void setFcaAllocation(FcaAllocation fcaAllocation) { this.fcaAllocation = fcaAllocation; }

    public BirdStockReceipt getHandoverReceipt() { return handoverReceipt; }
    public void setHandoverReceipt(BirdStockReceipt handoverReceipt) { this.handoverReceipt = handoverReceipt; }

    public BirdStockProduct getProduct() { return product; }
    public void setProduct(BirdStockProduct product) { this.product = product; }

    public BirdStockLocation getLocation() { return location; }
    public void setLocation(BirdStockLocation location) { this.location = location; }

    public MarinationMethod getMarinationMethod() { return marinationMethod; }
    public void setMarinationMethod(MarinationMethod marinationMethod) { this.marinationMethod = marinationMethod; }

    public Integer getCuringDurationHours() { return curingDurationHours; }
    public void setCuringDurationHours(Integer curingDurationHours) { this.curingDurationHours = curingDurationHours; }

    public String getNextProcess() { return nextProcess; }
    public void setNextProcess(String nextProcess) { this.nextProcess = nextProcess; }

    public Integer getInitialHeads() { return initialHeads; }
    public void setInitialHeads(Integer initialHeads) { this.initialHeads = initialHeads; }

    public BigDecimal getInitialWeightKg() { return initialWeightKg; }
    public void setInitialWeightKg(BigDecimal initialWeightKg) { this.initialWeightKg = initialWeightKg; }

    public Integer getReleasedHeads() { return releasedHeads; }
    public void setReleasedHeads(Integer releasedHeads) { this.releasedHeads = releasedHeads; }

    public BigDecimal getReleasedWeightKg() { return releasedWeightKg; }
    public void setReleasedWeightKg(BigDecimal releasedWeightKg) { this.releasedWeightKg = releasedWeightKg; }

    public Integer getDiscrepancyHeads() { return discrepancyHeads; }
    public void setDiscrepancyHeads(Integer discrepancyHeads) { this.discrepancyHeads = discrepancyHeads; }

    public BigDecimal getDiscrepancyWeightKg() { return discrepancyWeightKg; }
    public void setDiscrepancyWeightKg(BigDecimal discrepancyWeightKg) { this.discrepancyWeightKg = discrepancyWeightKg; }

    public MarinationBatchStatus getStatus() { return status; }
    public void setStatus(MarinationBatchStatus status) { this.status = status; }

    public LocalDateTime getCuringStartedAt() { return curingStartedAt; }
    public void setCuringStartedAt(LocalDateTime curingStartedAt) { this.curingStartedAt = curingStartedAt; }

    public LocalDateTime getRequiredCompletionAt() { return requiredCompletionAt; }
    public void setRequiredCompletionAt(LocalDateTime requiredCompletionAt) { this.requiredCompletionAt = requiredCompletionAt; }

    public LocalDateTime getCuringCompletedAt() { return curingCompletedAt; }
    public void setCuringCompletedAt(LocalDateTime curingCompletedAt) { this.curingCompletedAt = curingCompletedAt; }

    public LocalDateTime getReleasedAt() { return releasedAt; }
    public void setReleasedAt(LocalDateTime releasedAt) { this.releasedAt = releasedAt; }

    public Boolean getIsEarlyRelease() { return isEarlyRelease; }
    public void setIsEarlyRelease(Boolean isEarlyRelease) { this.isEarlyRelease = isEarlyRelease; }

    public String getEarlyReleaseReason() { return earlyReleaseReason; }
    public void setEarlyReleaseReason(String earlyReleaseReason) { this.earlyReleaseReason = earlyReleaseReason; }

    public Employees getEarlyReleaseAuthorizedBy() { return earlyReleaseAuthorizedBy; }
    public void setEarlyReleaseAuthorizedBy(Employees earlyReleaseAuthorizedBy) { this.earlyReleaseAuthorizedBy = earlyReleaseAuthorizedBy; }

    public String getReleaseDestination() { return releaseDestination; }
    public void setReleaseDestination(String releaseDestination) { this.releaseDestination = releaseDestination; }

    public Boolean getNearlyCompleteNotified() { return nearlyCompleteNotified; }
    public void setNearlyCompleteNotified(Boolean nearlyCompleteNotified) { this.nearlyCompleteNotified = nearlyCompleteNotified; }

    public Boolean getCompletedNotified() { return completedNotified; }
    public void setCompletedNotified(Boolean completedNotified) { this.completedNotified = completedNotified; }

    public Employees getCreatedBy() { return createdBy; }
    public void setCreatedBy(Employees createdBy) { this.createdBy = createdBy; }

    public Employees getReleasedBy() { return releasedBy; }
    public void setReleasedBy(Employees releasedBy) { this.releasedBy = releasedBy; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
