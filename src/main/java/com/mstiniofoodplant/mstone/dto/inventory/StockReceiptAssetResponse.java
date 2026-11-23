package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.enums.AssetCondition;
import com.mstiniofoodplant.mstone.model.StockReceiptAsset;

import java.util.UUID;

public class StockReceiptAssetResponse {
    private UUID id;
    private String assetTag;
    private String serialNumber;
    private String brand;
    private String model;
    private AssetCondition condition;
    private UUID createdAssetId;

    public StockReceiptAssetResponse() {
    }

    public static StockReceiptAssetResponse fromEntity(StockReceiptAsset a) {
        if (a == null) return null;
        StockReceiptAssetResponse r = new StockReceiptAssetResponse();
        r.setId(a.getId());
        r.setAssetTag(a.getAssetTag());
        r.setSerialNumber(a.getSerialNumber());
        r.setBrand(a.getBrand());
        r.setModel(a.getModel());
        r.setCondition(a.getCondition());
        if (a.getCreatedAsset() != null) {
            r.setCreatedAssetId(a.getCreatedAsset().getId());
        }
        return r;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public UUID getCreatedAssetId() {
        return createdAssetId;
    }

    public void setCreatedAssetId(UUID createdAssetId) {
        this.createdAssetId = createdAssetId;
    }
}
