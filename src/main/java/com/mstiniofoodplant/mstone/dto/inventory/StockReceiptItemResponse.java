package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.model.StockReceiptItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class StockReceiptItemResponse {
    private UUID id;
    private UUID itemId;
    private String itemCode;
    private String itemName;
    private String unitName;
    private String trackingType;
    private BigDecimal orderedQuantity;
    private BigDecimal deliveredQuantity;
    private BigDecimal acceptedQuantity;
    private BigDecimal rejectedQuantity;
    private BigDecimal unitCost;
    private BigDecimal lineTotal;
    private UUID locationId;
    private String locationCode;
    private String locationName;
    private String remarks;
    private List<StockReceiptAssetResponse> assets = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public StockReceiptItemResponse() {
    }

    public static StockReceiptItemResponse fromEntity(StockReceiptItem item) {
        if (item == null) return null;
        StockReceiptItemResponse r = new StockReceiptItemResponse();
        r.setId(item.getId());
        if (item.getItem() != null) {
            r.setItemId(item.getItem().getId());
            r.setItemCode(item.getItem().getItemCode());
            r.setItemName(item.getItem().getItemName());
            if (item.getItem().getUnit() != null) {
                r.setUnitName(item.getItem().getUnit().getUnitName());
            }
            if (item.getItem().getTrackingType() != null) {
                r.setTrackingType(item.getItem().getTrackingType().name());
            }
        }
        r.setOrderedQuantity(item.getOrderedQuantity());
        r.setDeliveredQuantity(item.getDeliveredQuantity());
        r.setAcceptedQuantity(item.getAcceptedQuantity());
        r.setRejectedQuantity(item.getRejectedQuantity());
        r.setUnitCost(item.getUnitCost());

        BigDecimal accepted = item.getAcceptedQuantity() != null ? item.getAcceptedQuantity() : BigDecimal.ZERO;
        BigDecimal cost = item.getUnitCost() != null ? item.getUnitCost() : BigDecimal.ZERO;
        r.setLineTotal(accepted.multiply(cost));

        if (item.getLocation() != null) {
            r.setLocationId(item.getLocation().getId());
            r.setLocationCode(item.getLocation().getLocationCode());
            r.setLocationName(item.getLocation().getLocationName());
        }
        r.setRemarks(item.getRemarks());
        if (item.getAssets() != null) {
            r.setAssets(item.getAssets().stream()
                    .map(StockReceiptAssetResponse::fromEntity)
                    .collect(Collectors.toList()));
        }
        r.setCreatedAt(item.getCreatedAt());
        r.setUpdatedAt(item.getUpdatedAt());
        return r;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getItemId() {
        return itemId;
    }

    public void setItemId(UUID itemId) {
        this.itemId = itemId;
    }

    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    public String getTrackingType() {
        return trackingType;
    }

    public void setTrackingType(String trackingType) {
        this.trackingType = trackingType;
    }

    public BigDecimal getOrderedQuantity() {
        return orderedQuantity;
    }

    public void setOrderedQuantity(BigDecimal orderedQuantity) {
        this.orderedQuantity = orderedQuantity;
    }

    public BigDecimal getDeliveredQuantity() {
        return deliveredQuantity;
    }

    public void setDeliveredQuantity(BigDecimal deliveredQuantity) {
        this.deliveredQuantity = deliveredQuantity;
    }

    public BigDecimal getAcceptedQuantity() {
        return acceptedQuantity;
    }

    public void setAcceptedQuantity(BigDecimal acceptedQuantity) {
        this.acceptedQuantity = acceptedQuantity;
    }

    public BigDecimal getRejectedQuantity() {
        return rejectedQuantity;
    }

    public void setRejectedQuantity(BigDecimal rejectedQuantity) {
        this.rejectedQuantity = rejectedQuantity;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }

    public void setLineTotal(BigDecimal lineTotal) {
        this.lineTotal = lineTotal;
    }

    public UUID getLocationId() {
        return locationId;
    }

    public void setLocationId(UUID locationId) {
        this.locationId = locationId;
    }

    public String getLocationCode() {
        return locationCode;
    }

    public void setLocationCode(String locationCode) {
        this.locationCode = locationCode;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public List<StockReceiptAssetResponse> getAssets() {
        return assets;
    }

    public void setAssets(List<StockReceiptAssetResponse> assets) {
        this.assets = assets;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
