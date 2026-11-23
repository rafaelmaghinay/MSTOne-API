package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.enums.TrackingType;
import com.mstiniofoodplant.mstone.model.Item;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class ItemResponse {
    private UUID id;
    private String itemCode;
    private String itemName;
    private String description;
    private UUID categoryId;
    private String categoryCode;
    private String categoryName;
    private UUID unitId;
    private String unitCode;
    private String unitName;
    private TrackingType trackingType;
    private BigDecimal minimumStock;
    private BigDecimal reorderQuantity;
    private BigDecimal unitCost;
    private BigDecimal totalOnHand;
    private BigDecimal totalReserved;
    private BigDecimal totalAvailable;
    private Boolean isLowStock;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ItemResponse() {
    }

    public static ItemResponse fromEntity(Item item, BigDecimal totalOnHand, BigDecimal totalReserved) {
        if (item == null) return null;
        ItemResponse r = new ItemResponse();
        r.setId(item.getId());
        r.setItemCode(item.getItemCode());
        r.setItemName(item.getItemName());
        r.setDescription(item.getDescription());
        if (item.getCategory() != null) {
            r.setCategoryId(item.getCategory().getId());
            r.setCategoryCode(item.getCategory().getCategoryCode());
            r.setCategoryName(item.getCategory().getCategoryName());
        }
        if (item.getUnit() != null) {
            r.setUnitId(item.getUnit().getId());
            r.setUnitCode(item.getUnit().getUnitCode());
            r.setUnitName(item.getUnit().getUnitName());
        }
        r.setTrackingType(item.getTrackingType());
        r.setMinimumStock(item.getMinimumStock());
        r.setReorderQuantity(item.getReorderQuantity());
        r.setUnitCost(item.getUnitCost());

        BigDecimal onHand = totalOnHand != null ? totalOnHand : BigDecimal.ZERO;
        BigDecimal reserved = totalReserved != null ? totalReserved : BigDecimal.ZERO;
        r.setTotalOnHand(onHand);
        r.setTotalReserved(reserved);
        r.setTotalAvailable(onHand.subtract(reserved));

        BigDecimal minStock = item.getMinimumStock() != null ? item.getMinimumStock() : BigDecimal.ZERO;
        r.setIsLowStock(minStock.compareTo(BigDecimal.ZERO) > 0 && onHand.compareTo(minStock) <= 0);

        r.setIsActive(item.getIsActive());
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(UUID categoryId) {
        this.categoryId = categoryId;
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

    public UUID getUnitId() {
        return unitId;
    }

    public void setUnitId(UUID unitId) {
        this.unitId = unitId;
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

    public TrackingType getTrackingType() {
        return trackingType;
    }

    public void setTrackingType(TrackingType trackingType) {
        this.trackingType = trackingType;
    }

    public BigDecimal getMinimumStock() {
        return minimumStock;
    }

    public void setMinimumStock(BigDecimal minimumStock) {
        this.minimumStock = minimumStock;
    }

    public BigDecimal getReorderQuantity() {
        return reorderQuantity;
    }

    public void setReorderQuantity(BigDecimal reorderQuantity) {
        this.reorderQuantity = reorderQuantity;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
    }

    public BigDecimal getTotalOnHand() {
        return totalOnHand;
    }

    public void setTotalOnHand(BigDecimal totalOnHand) {
        this.totalOnHand = totalOnHand;
    }

    public BigDecimal getTotalReserved() {
        return totalReserved;
    }

    public void setTotalReserved(BigDecimal totalReserved) {
        this.totalReserved = totalReserved;
    }

    public BigDecimal getTotalAvailable() {
        return totalAvailable;
    }

    public void setTotalAvailable(BigDecimal totalAvailable) {
        this.totalAvailable = totalAvailable;
    }

    public Boolean getIsLowStock() {
        return isLowStock;
    }

    public void setIsLowStock(Boolean lowStock) {
        isLowStock = lowStock;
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
