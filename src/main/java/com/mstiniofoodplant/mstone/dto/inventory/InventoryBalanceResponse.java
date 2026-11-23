package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.model.InventoryBalance;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class InventoryBalanceResponse {
    private UUID id;
    private UUID itemId;
    private String itemCode;
    private String itemName;
    private String unitCode;
    private String unitName;
    private UUID locationId;
    private String locationCode;
    private String locationName;
    private UUID warehouseId;
    private String warehouseCode;
    private String warehouseName;
    private BigDecimal quantityOnHand;
    private BigDecimal quantityReserved;
    private BigDecimal quantityAvailable;
    private BigDecimal minimumStock;
    private Boolean isLowStock;
    private LocalDateTime updatedAt;

    public InventoryBalanceResponse() {
    }

    public static InventoryBalanceResponse fromEntity(InventoryBalance b) {
        if (b == null) return null;
        InventoryBalanceResponse r = new InventoryBalanceResponse();
        r.setId(b.getId());
        if (b.getItem() != null) {
            r.setItemId(b.getItem().getId());
            r.setItemCode(b.getItem().getItemCode());
            r.setItemName(b.getItem().getItemName());
            if (b.getItem().getUnit() != null) {
                r.setUnitCode(b.getItem().getUnit().getUnitCode());
                r.setUnitName(b.getItem().getUnit().getUnitName());
            }
            r.setMinimumStock(b.getItem().getMinimumStock());
            BigDecimal minStock = b.getItem().getMinimumStock() != null ? b.getItem().getMinimumStock() : BigDecimal.ZERO;
            r.setIsLowStock(minStock.compareTo(BigDecimal.ZERO) > 0 && b.getQuantityOnHand().compareTo(minStock) <= 0);
        }
        if (b.getLocation() != null) {
            r.setLocationId(b.getLocation().getId());
            r.setLocationCode(b.getLocation().getLocationCode());
            r.setLocationName(b.getLocation().getLocationName());
            if (b.getLocation().getWarehouse() != null) {
                r.setWarehouseId(b.getLocation().getWarehouse().getId());
                r.setWarehouseCode(b.getLocation().getWarehouse().getWarehouseCode());
                r.setWarehouseName(b.getLocation().getWarehouse().getWarehouseName());
            }
        }
        r.setQuantityOnHand(b.getQuantityOnHand());
        r.setQuantityReserved(b.getQuantityReserved());
        r.setQuantityAvailable(b.getQuantityAvailable());
        r.setUpdatedAt(b.getUpdatedAt());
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

    public String getUnitCode() {
        return unitCode;
    }

    public void setUnitCode(String unitCode) {
        this.unitCode = unitCode;
    }

    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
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

    public UUID getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(UUID warehouseId) {
        this.warehouseId = warehouseId;
    }

    public String getWarehouseCode() {
        return warehouseCode;
    }

    public void setWarehouseCode(String warehouseCode) {
        this.warehouseCode = warehouseCode;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public void setWarehouseName(String warehouseName) {
        this.warehouseName = warehouseName;
    }

    public BigDecimal getQuantityOnHand() {
        return quantityOnHand;
    }

    public void setQuantityOnHand(BigDecimal quantityOnHand) {
        this.quantityOnHand = quantityOnHand;
    }

    public BigDecimal getQuantityReserved() {
        return quantityReserved;
    }

    public void setQuantityReserved(BigDecimal quantityReserved) {
        this.quantityReserved = quantityReserved;
    }

    public BigDecimal getQuantityAvailable() {
        return quantityAvailable;
    }

    public void setQuantityAvailable(BigDecimal quantityAvailable) {
        this.quantityAvailable = quantityAvailable;
    }

    public BigDecimal getMinimumStock() {
        return minimumStock;
    }

    public void setMinimumStock(BigDecimal minimumStock) {
        this.minimumStock = minimumStock;
    }

    public Boolean getIsLowStock() {
        return isLowStock;
    }

    public void setIsLowStock(Boolean lowStock) {
        isLowStock = lowStock;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
