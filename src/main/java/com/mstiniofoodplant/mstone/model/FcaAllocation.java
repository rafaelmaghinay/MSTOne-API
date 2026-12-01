package com.mstiniofoodplant.mstone.model;

import com.mstiniofoodplant.mstone.enums.FcaAllocationStatus;
import com.mstiniofoodplant.mstone.enums.FcaDestination;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "fca_allocations")
public class FcaAllocation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "allocation_number", length = 50, nullable = false, unique = true)
    private String allocationNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_order_id", nullable = false)
    private ProductionOrder productionOrder;

    @Column(name = "allocation_date", nullable = false)
    private LocalDate allocationDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "destination", length = 30, nullable = false)
    private FcaDestination destination;

    @Column(name = "fca_heads", nullable = false)
    private Integer fcaHeads = 0;

    @Column(name = "fca_weight_kg", precision = 12, scale = 3, nullable = false)
    private BigDecimal fcaWeightKg = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    private FcaAllocationStatus status = FcaAllocationStatus.HANDED_OVER;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "handover_receipt_id")
    private BirdStockReceipt handoverReceipt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "holding_location_id", nullable = false)
    private BirdStockLocation holdingLocation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by")
    private Employees recordedBy;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public FcaAllocation() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (recordedAt == null) recordedAt = LocalDateTime.now();
        if (allocationDate == null) allocationDate = LocalDate.now();
        if (fcaHeads == null) fcaHeads = 0;
        if (fcaWeightKg == null) fcaWeightKg = BigDecimal.ZERO;
        if (status == null) status = FcaAllocationStatus.HANDED_OVER;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getAllocationNumber() { return allocationNumber; }
    public void setAllocationNumber(String allocationNumber) { this.allocationNumber = allocationNumber; }

    public ProductionOrder getProductionOrder() { return productionOrder; }
    public void setProductionOrder(ProductionOrder productionOrder) { this.productionOrder = productionOrder; }

    public LocalDate getAllocationDate() { return allocationDate; }
    public void setAllocationDate(LocalDate allocationDate) { this.allocationDate = allocationDate; }

    public FcaDestination getDestination() { return destination; }
    public void setDestination(FcaDestination destination) { this.destination = destination; }

    public Integer getFcaHeads() { return fcaHeads; }
    public void setFcaHeads(Integer fcaHeads) { this.fcaHeads = fcaHeads; }

    public BigDecimal getFcaWeightKg() { return fcaWeightKg; }
    public void setFcaWeightKg(BigDecimal fcaWeightKg) { this.fcaWeightKg = fcaWeightKg; }

    public FcaAllocationStatus getStatus() { return status; }
    public void setStatus(FcaAllocationStatus status) { this.status = status; }

    public BirdStockReceipt getHandoverReceipt() { return handoverReceipt; }
    public void setHandoverReceipt(BirdStockReceipt handoverReceipt) { this.handoverReceipt = handoverReceipt; }

    public BirdStockLocation getHoldingLocation() { return holdingLocation; }
    public void setHoldingLocation(BirdStockLocation holdingLocation) { this.holdingLocation = holdingLocation; }

    public Employees getRecordedBy() { return recordedBy; }
    public void setRecordedBy(Employees recordedBy) { this.recordedBy = recordedBy; }

    public LocalDateTime getRecordedAt() { return recordedAt; }
    public void setRecordedAt(LocalDateTime recordedAt) { this.recordedAt = recordedAt; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
