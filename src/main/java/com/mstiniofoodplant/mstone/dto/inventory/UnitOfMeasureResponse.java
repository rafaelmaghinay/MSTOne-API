package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.model.UnitOfMeasure;

import java.time.LocalDateTime;
import java.util.UUID;

public class UnitOfMeasureResponse {
    private UUID id;
    private String unitCode;
    private String unitName;
    private String description;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public UnitOfMeasureResponse() {
    }

    public static UnitOfMeasureResponse fromEntity(UnitOfMeasure u) {
        if (u == null) return null;
        UnitOfMeasureResponse r = new UnitOfMeasureResponse();
        r.setId(u.getId());
        r.setUnitCode(u.getUnitCode());
        r.setUnitName(u.getUnitName());
        r.setDescription(u.getDescription());
        r.setIsActive(u.getIsActive());
        r.setCreatedAt(u.getCreatedAt());
        r.setUpdatedAt(u.getUpdatedAt());
        return r;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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
