package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.model.StorageLocation;

import java.time.LocalDateTime;
import java.util.UUID;

public class StorageLocationResponse {
    private UUID id;
    private UUID warehouseId;
    private String warehouseCode;
    private String warehouseName;
    private String locationCode;
    private String locationName;
    private String description;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public StorageLocationResponse() {
    }

    public static StorageLocationResponse fromEntity(StorageLocation l) {
        if (l == null) return null;
        StorageLocationResponse r = new StorageLocationResponse();
        r.setId(l.getId());
        if (l.getWarehouse() != null) {
            r.setWarehouseId(l.getWarehouse().getId());
            r.setWarehouseCode(l.getWarehouse().getWarehouseCode());
            r.setWarehouseName(l.getWarehouse().getWarehouseName());
        }
        r.setLocationCode(l.getLocationCode());
        r.setLocationName(l.getLocationName());
        r.setDescription(l.getDescription());
        r.setIsActive(l.getIsActive());
        r.setCreatedAt(l.getCreatedAt());
        r.setUpdatedAt(l.getUpdatedAt());
        return r;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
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
