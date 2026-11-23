package com.mstiniofoodplant.mstone.dto.inventory;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class StockReceiptItemRequest {

    private UUID id;

    @NotNull(message = "Item ID is required")
    private UUID itemId;

    private BigDecimal orderedQuantity;

    @NotNull(message = "Delivered quantity is required")
    @DecimalMin(value = "0.00", message = "Delivered quantity cannot be negative")
    private BigDecimal deliveredQuantity;

    @NotNull(message = "Accepted quantity is required")
    @DecimalMin(value = "0.00", message = "Accepted quantity cannot be negative")
    private BigDecimal acceptedQuantity;

    private BigDecimal rejectedQuantity = BigDecimal.ZERO;

    @NotNull(message = "Unit cost is required")
    @DecimalMin(value = "0.00", message = "Unit cost cannot be negative")
    private BigDecimal unitCost = BigDecimal.ZERO;

    @NotNull(message = "Destination storage location ID is required")
    private UUID locationId;

    private String remarks;

    @Valid
    private List<StockReceiptAssetRequest> assets = new ArrayList<>();

    public StockReceiptItemRequest() {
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

    public UUID getLocationId() {
        return locationId;
    }

    public void setLocationId(UUID locationId) {
        this.locationId = locationId;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public List<StockReceiptAssetRequest> getAssets() {
        return assets;
    }

    public void setAssets(List<StockReceiptAssetRequest> assets) {
        this.assets = assets;
    }
}
