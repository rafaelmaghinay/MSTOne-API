package com.mstiniofoodplant.mstone.model;

import com.mstiniofoodplant.mstone.enums.BirdStockMovementType;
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
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "bird_stock_movements")
public class BirdStockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "movement_number", length = 50, nullable = false, unique = true)
    private String movementNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private BirdStockProduct product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private BirdStockLocation location;

    @Enumerated(EnumType.STRING)
    @Column(name = "movement_type", length = 40, nullable = false)
    private BirdStockMovementType movementType;

    @Column(name = "direction", length = 10, nullable = false)
    private String direction; // "IN" or "OUT"

    @Column(name = "heads_delta", nullable = false)
    private Integer headsDelta = 0;

    @Column(name = "weight_kg_delta", precision = 12, scale = 3, nullable = false)
    private BigDecimal weightKgDelta = BigDecimal.ZERO;

    @Column(name = "balance_heads_after", nullable = false)
    private Integer balanceHeadsAfter = 0;

    @Column(name = "balance_weight_kg_after", precision = 12, scale = 3, nullable = false)
    private BigDecimal balanceWeightKgAfter = BigDecimal.ZERO;

    @Column(name = "reference_type", length = 50)
    private String referenceType;

    @Column(name = "reference_id")
    private UUID referenceId;

    @Column(name = "reference_number", length = 100)
    private String referenceNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_order_id")
    private ProductionOrder productionOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "performed_by")
    private Employees performedBy;

    @Column(name = "movement_date", nullable = false)
    private LocalDateTime movementDate;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public BirdStockMovement() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (movementDate == null) movementDate = LocalDateTime.now();
        if (headsDelta == null) headsDelta = 0;
        if (weightKgDelta == null) weightKgDelta = BigDecimal.ZERO;
        if (balanceHeadsAfter == null) balanceHeadsAfter = 0;
        if (balanceWeightKgAfter == null) balanceWeightKgAfter = BigDecimal.ZERO;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getMovementNumber() { return movementNumber; }
    public void setMovementNumber(String movementNumber) { this.movementNumber = movementNumber; }

    public BirdStockProduct getProduct() { return product; }
    public void setProduct(BirdStockProduct product) { this.product = product; }

    public BirdStockLocation getLocation() { return location; }
    public void setLocation(BirdStockLocation location) { this.location = location; }

    public BirdStockMovementType getMovementType() { return movementType; }
    public void setMovementType(BirdStockMovementType movementType) { this.movementType = movementType; }

    public String getDirection() { return direction; }
    public void setDirection(String direction) { this.direction = direction; }

    public Integer getHeadsDelta() { return headsDelta; }
    public void setHeadsDelta(Integer headsDelta) { this.headsDelta = headsDelta; }

    public BigDecimal getWeightKgDelta() { return weightKgDelta; }
    public void setWeightKgDelta(BigDecimal weightKgDelta) { this.weightKgDelta = weightKgDelta; }

    public Integer getBalanceHeadsAfter() { return balanceHeadsAfter; }
    public void setBalanceHeadsAfter(Integer balanceHeadsAfter) { this.balanceHeadsAfter = balanceHeadsAfter; }

    public BigDecimal getBalanceWeightKgAfter() { return balanceWeightKgAfter; }
    public void setBalanceWeightKgAfter(BigDecimal balanceWeightKgAfter) { this.balanceWeightKgAfter = balanceWeightKgAfter; }

    public String getReferenceType() { return referenceType; }
    public void setReferenceType(String referenceType) { this.referenceType = referenceType; }

    public UUID getReferenceId() { return referenceId; }
    public void setReferenceId(UUID referenceId) { this.referenceId = referenceId; }

    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }

    public ProductionOrder getProductionOrder() { return productionOrder; }
    public void setProductionOrder(ProductionOrder productionOrder) { this.productionOrder = productionOrder; }

    public Employees getPerformedBy() { return performedBy; }
    public void setPerformedBy(Employees performedBy) { this.performedBy = performedBy; }

    public LocalDateTime getMovementDate() { return movementDate; }
    public void setMovementDate(LocalDateTime movementDate) { this.movementDate = movementDate; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
