package com.mstiniofoodplant.mstone.model;

import com.mstiniofoodplant.mstone.enums.AssetCondition;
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
@Table(name = "stock_issuance_items")
public class StockIssuanceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "issuance_id", nullable = false)
    private StockIssuance issuance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id")
    private ItemAsset asset;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private StorageLocation location;

    @Column(name = "quantity_issued", precision = 12, scale = 2, nullable = false)
    private BigDecimal quantityIssued;

    @Column(name = "quantity_returned", precision = 12, scale = 2, nullable = false)
    private BigDecimal quantityReturned = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "condition_on_release", length = 20, nullable = false)
    private AssetCondition conditionOnRelease = AssetCondition.GOOD;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.quantityReturned == null) {
            this.quantityReturned = BigDecimal.ZERO;
        }
        if (this.conditionOnRelease == null) {
            this.conditionOnRelease = AssetCondition.GOOD;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public StockIssuance getIssuance() {
        return issuance;
    }

    public void setIssuance(StockIssuance issuance) {
        this.issuance = issuance;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public ItemAsset getAsset() {
        return asset;
    }

    public void setAsset(ItemAsset asset) {
        this.asset = asset;
    }

    public StorageLocation getLocation() {
        return location;
    }

    public void setLocation(StorageLocation location) {
        this.location = location;
    }

    public BigDecimal getQuantityIssued() {
        return quantityIssued;
    }

    public void setQuantityIssued(BigDecimal quantityIssued) {
        this.quantityIssued = quantityIssued;
    }

    public BigDecimal getQuantityReturned() {
        return quantityReturned;
    }

    public void setQuantityReturned(BigDecimal quantityReturned) {
        this.quantityReturned = quantityReturned;
    }

    public AssetCondition getConditionOnRelease() {
        return conditionOnRelease;
    }

    public void setConditionOnRelease(AssetCondition conditionOnRelease) {
        this.conditionOnRelease = conditionOnRelease;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
