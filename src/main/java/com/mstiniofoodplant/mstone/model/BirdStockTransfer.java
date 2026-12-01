package com.mstiniofoodplant.mstone.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "bird_stock_transfers")
public class BirdStockTransfer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "transfer_number", length = 50, nullable = false, unique = true)
    private String transferNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private BirdStockProduct product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_location_id", nullable = false)
    private BirdStockLocation fromLocation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_location_id", nullable = false)
    private BirdStockLocation toLocation;

    @Column(name = "heads_transferred", nullable = false)
    private Integer headsTransferred = 0;

    @Column(name = "weight_kg_transferred", precision = 12, scale = 3, nullable = false)
    private BigDecimal weightKgTransferred = BigDecimal.ZERO;

    @Column(name = "status", length = 30, nullable = false)
    private String status = "COMPLETED";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transferred_by")
    private Employees transferredBy;

    @Column(name = "transferred_at", nullable = false)
    private LocalDateTime transferredAt;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public BirdStockTransfer() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (transferredAt == null) transferredAt = LocalDateTime.now();
        if (headsTransferred == null) headsTransferred = 0;
        if (weightKgTransferred == null) weightKgTransferred = BigDecimal.ZERO;
        if (status == null) status = "COMPLETED";
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getTransferNumber() { return transferNumber; }
    public void setTransferNumber(String transferNumber) { this.transferNumber = transferNumber; }

    public BirdStockProduct getProduct() { return product; }
    public void setProduct(BirdStockProduct product) { this.product = product; }

    public BirdStockLocation getFromLocation() { return fromLocation; }
    public void setFromLocation(BirdStockLocation fromLocation) { this.fromLocation = fromLocation; }

    public BirdStockLocation getToLocation() { return toLocation; }
    public void setToLocation(BirdStockLocation toLocation) { this.toLocation = toLocation; }

    public Integer getHeadsTransferred() { return headsTransferred; }
    public void setHeadsTransferred(Integer headsTransferred) { this.headsTransferred = headsTransferred; }

    public BigDecimal getWeightKgTransferred() { return weightKgTransferred; }
    public void setWeightKgTransferred(BigDecimal weightKgTransferred) { this.weightKgTransferred = weightKgTransferred; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Employees getTransferredBy() { return transferredBy; }
    public void setTransferredBy(Employees transferredBy) { this.transferredBy = transferredBy; }

    public LocalDateTime getTransferredAt() { return transferredAt; }
    public void setTransferredAt(LocalDateTime transferredAt) { this.transferredAt = transferredAt; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
