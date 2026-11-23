package com.mstiniofoodplant.mstone.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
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

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "stock_receipt_assets")
public class StockReceiptAsset {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receipt_item_id", nullable = false)
    @JsonIgnore
    private StockReceiptItem receiptItem;

    @Column(name = "asset_tag", length = 50, nullable = false, unique = true)
    private String assetTag;

    @Column(name = "serial_number", length = 100)
    private String serialNumber;

    @Column(length = 100)
    private String brand;

    @Column(length = 100)
    private String model;

    @Enumerated(EnumType.STRING)
    @Column(length = 50, nullable = false)
    private AssetCondition condition = AssetCondition.GOOD;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_asset_id")
    private ItemAsset createdAsset;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (condition == null) {
            condition = AssetCondition.GOOD;
        }
    }

    public StockReceiptAsset() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public StockReceiptItem getReceiptItem() {
        return receiptItem;
    }

    public void setReceiptItem(StockReceiptItem receiptItem) {
        this.receiptItem = receiptItem;
    }

    public String getAssetTag() {
        return assetTag;
    }

    public void setAssetTag(String assetTag) {
        this.assetTag = assetTag;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public AssetCondition getCondition() {
        return condition;
    }

    public void setCondition(AssetCondition condition) {
        this.condition = condition;
    }

    public ItemAsset getCreatedAsset() {
        return createdAsset;
    }

    public void setCreatedAsset(ItemAsset createdAsset) {
        this.createdAsset = createdAsset;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
