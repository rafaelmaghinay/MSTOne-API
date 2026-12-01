package com.mstiniofoodplant.mstone.model;

import com.mstiniofoodplant.mstone.enums.BirdStockReceiptStatus;
import com.mstiniofoodplant.mstone.enums.BirdStockReceiptType;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "bird_stock_receipts")
public class BirdStockReceipt {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "receipt_number", length = 50, nullable = false, unique = true)
    private String receiptNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "receipt_type", length = 40, nullable = false)
    private BirdStockReceiptType receiptType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    private BirdStockReceiptStatus status = BirdStockReceiptStatus.PENDING_CONFIRMATION;

    @Column(name = "receipt_date", nullable = false)
    private LocalDate receiptDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_order_id")
    private ProductionOrder productionOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_location_id", nullable = false)
    private BirdStockLocation destinationLocation;

    @Column(name = "supplier_name", length = 150)
    private String supplierName;

    @Column(name = "truck_plate_number", length = 50)
    private String truckPlateNumber;

    @Column(name = "delivery_reference", length = 100)
    private String deliveryReference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "initiated_by")
    private Employees initiatedBy;

    @Column(name = "initiated_at", nullable = false)
    private LocalDateTime initiatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "confirmed_by")
    private Employees confirmedBy;

    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    @Column(name = "has_discrepancy", nullable = false)
    private Boolean hasDiscrepancy = false;

    @Column(name = "discrepancy_summary", columnDefinition = "TEXT")
    private String discrepancySummary;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @OneToMany(mappedBy = "receipt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BirdStockReceiptDetail> details = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public BirdStockReceipt() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (initiatedAt == null) initiatedAt = LocalDateTime.now();
        if (receiptDate == null) receiptDate = LocalDate.now();
        if (status == null) status = BirdStockReceiptStatus.PENDING_CONFIRMATION;
        if (hasDiscrepancy == null) hasDiscrepancy = false;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void addDetail(BirdStockReceiptDetail detail) {
        detail.setReceipt(this);
        this.details.add(detail);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getReceiptNumber() { return receiptNumber; }
    public void setReceiptNumber(String receiptNumber) { this.receiptNumber = receiptNumber; }

    public BirdStockReceiptType getReceiptType() { return receiptType; }
    public void setReceiptType(BirdStockReceiptType receiptType) { this.receiptType = receiptType; }

    public BirdStockReceiptStatus getStatus() { return status; }
    public void setStatus(BirdStockReceiptStatus status) { this.status = status; }

    public LocalDate getReceiptDate() { return receiptDate; }
    public void setReceiptDate(LocalDate receiptDate) { this.receiptDate = receiptDate; }

    public ProductionOrder getProductionOrder() { return productionOrder; }
    public void setProductionOrder(ProductionOrder productionOrder) { this.productionOrder = productionOrder; }

    public BirdStockLocation getDestinationLocation() { return destinationLocation; }
    public void setDestinationLocation(BirdStockLocation destinationLocation) { this.destinationLocation = destinationLocation; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public String getTruckPlateNumber() { return truckPlateNumber; }
    public void setTruckPlateNumber(String truckPlateNumber) { this.truckPlateNumber = truckPlateNumber; }

    public String getDeliveryReference() { return deliveryReference; }
    public void setDeliveryReference(String deliveryReference) { this.deliveryReference = deliveryReference; }

    public Employees getInitiatedBy() { return initiatedBy; }
    public void setInitiatedBy(Employees initiatedBy) { this.initiatedBy = initiatedBy; }

    public LocalDateTime getInitiatedAt() { return initiatedAt; }
    public void setInitiatedAt(LocalDateTime initiatedAt) { this.initiatedAt = initiatedAt; }

    public Employees getConfirmedBy() { return confirmedBy; }
    public void setConfirmedBy(Employees confirmedBy) { this.confirmedBy = confirmedBy; }

    public LocalDateTime getConfirmedAt() { return confirmedAt; }
    public void setConfirmedAt(LocalDateTime confirmedAt) { this.confirmedAt = confirmedAt; }

    public Boolean getHasDiscrepancy() { return hasDiscrepancy; }
    public void setHasDiscrepancy(Boolean hasDiscrepancy) { this.hasDiscrepancy = hasDiscrepancy; }

    public String getDiscrepancySummary() { return discrepancySummary; }
    public void setDiscrepancySummary(String discrepancySummary) { this.discrepancySummary = discrepancySummary; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public List<BirdStockReceiptDetail> getDetails() { return details; }
    public void setDetails(List<BirdStockReceiptDetail> details) { this.details = details; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
