package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.model.ItemCategory;

import java.time.LocalDateTime;
import java.util.UUID;

public class ItemCategoryResponse {
    private UUID id;
    private String categoryCode;
    private String categoryName;
    private String description;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ItemCategoryResponse() {
    }

    public static ItemCategoryResponse fromEntity(ItemCategory c) {
        if (c == null) return null;
        ItemCategoryResponse r = new ItemCategoryResponse();
        r.setId(c.getId());
        r.setCategoryCode(c.getCategoryCode());
        r.setCategoryName(c.getCategoryName());
        r.setDescription(c.getDescription());
        r.setIsActive(c.getIsActive());
        r.setCreatedAt(c.getCreatedAt());
        r.setUpdatedAt(c.getUpdatedAt());
        return r;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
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
