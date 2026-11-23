package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.model.Warehouse;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class WarehouseResponse {
    private UUID id;
    private String warehouseCode;
    private String warehouseName;
    private String description;
    private Boolean isActive;
    private List<StorageLocationResponse> locations;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public WarehouseResponse() {
    }

    public static WarehouseResponse fromEntity(Warehouse w) {
        if (w == null) return null;
        WarehouseResponse r = new WarehouseResponse();
        r.setId(w.getId());
        r.setWarehouseCode(w.getWarehouseCode());
        r.setWarehouseName(w.getWarehouseName());
        r.setDescription(w.getDescription());
        r.setIsActive(w.getIsActive());
        if (w.getLocations() != null) {
            r.setLocations(w.getLocations().stream()
                    .map(StorageLocationResponse::fromEntity)
                    .collect(Collectors.toList()));
        }
        r.setCreatedAt(w.getCreatedAt());
        r.setUpdatedAt(w.getUpdatedAt());
        return r;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public List<StorageLocationResponse> getLocations() {
        return locations;
    }

    public void setLocations(List<StorageLocationResponse> locations) {
        this.locations = locations;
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
