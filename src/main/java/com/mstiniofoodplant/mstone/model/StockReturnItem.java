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
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "stock_return_items")
public class StockReturnItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_return_id", nullable = false)
    private StockReturn stockReturn;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "issuance_item_id")
    private StockIssuanceItem issuanceItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id")
    private ItemAsset asset;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private StorageLocation location;

    @Column(name = "quantity_returned", precision = 12, scale = 2, nullable = false)
    private BigDecimal quantityReturned;

    @Enumerated(EnumType.STRING)
    @Column(name = "condition_on_return", length = 20, nullable = false)
    private AssetCondition conditionOnReturn = AssetCondition.GOOD;

    @Column(name = "accepted_back_to_inventory", nullable = false)
    private Boolean acceptedBackToInventory = true;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.conditionOnReturn == null) {
            this.conditionOnReturn = AssetCondition.GOOD;
        }
        if (this.acceptedBackToInventory == null) {
            this.acceptedBackToInventory = true;
        }
    }

    // Getters and Setters

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public StockReturn getStockReturn() {
        return stockReturn;
    }

    public void setStockReturn(StockReturn stockReturn) {
        this.stockReturn = stockReturn;
    }

    public StockIssuanceItem getIssuanceItem() {
        return issuanceItem;
    }

    public void setIssuanceItem(StockIssuanceItem issuanceItem) {
        this.issuanceItem = issuanceItem;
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

    public BigDecimal getQuantityReturned() {
        return quantityReturned;
    }

    public void setQuantityReturned(BigDecimal quantityReturned) {
        this.quantityReturned = quantityReturned;
    }

    public AssetCondition getConditionOnReturn() {
        return conditionOnReturn;
    }

    public void setConditionOnReturn(AssetCondition conditionOnReturn) {
        this.conditionOnReturn = conditionOnReturn;
    }

    public Boolean getAcceptedBackToInventory() {
        return acceptedBackToInventory;
    }

    public void setAcceptedBackToInventory(Boolean acceptedBackToInventory) {
        this.acceptedBackToInventory = acceptedBackToInventory;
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
}
