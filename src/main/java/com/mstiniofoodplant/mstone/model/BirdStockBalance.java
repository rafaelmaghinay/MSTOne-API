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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "bird_stock_balances", uniqueConstraints = {
        @UniqueConstraint(name = "uq_bird_stock_balance_product_location", columnNames = {"product_id", "location_id"})
})
public class BirdStockBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private BirdStockProduct product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private BirdStockLocation location;

    @Column(name = "heads_on_hand", nullable = false)
    private Integer headsOnHand = 0;

    @Column(name = "weight_kg_on_hand", precision = 12, scale = 3, nullable = false)
    private BigDecimal weightKgOnHand = BigDecimal.ZERO;

    @Column(name = "last_movement_at")
    private LocalDateTime lastMovementAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public BirdStockBalance() {
    }

    public BirdStockBalance(BirdStockProduct product, BirdStockLocation location) {
        this.product = product;
        this.location = location;
        this.headsOnHand = 0;
        this.weightKgOnHand = BigDecimal.ZERO;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (headsOnHand == null) headsOnHand = 0;
        if (weightKgOnHand == null) weightKgOnHand = BigDecimal.ZERO;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public BirdStockProduct getProduct() { return product; }
    public void setProduct(BirdStockProduct product) { this.product = product; }

    public BirdStockLocation getLocation() { return location; }
    public void setLocation(BirdStockLocation location) { this.location = location; }

    public Integer getHeadsOnHand() { return headsOnHand; }
    public void setHeadsOnHand(Integer headsOnHand) { this.headsOnHand = headsOnHand; }

    public BigDecimal getWeightKgOnHand() { return weightKgOnHand; }
    public void setWeightKgOnHand(BigDecimal weightKgOnHand) { this.weightKgOnHand = weightKgOnHand; }

    public LocalDateTime getLastMovementAt() { return lastMovementAt; }
    public void setLastMovementAt(LocalDateTime lastMovementAt) { this.lastMovementAt = lastMovementAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
