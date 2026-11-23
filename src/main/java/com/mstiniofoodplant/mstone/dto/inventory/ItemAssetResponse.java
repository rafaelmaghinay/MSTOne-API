package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.enums.AssetCondition;
import com.mstiniofoodplant.mstone.enums.AssetStatus;
import com.mstiniofoodplant.mstone.model.ItemAsset;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class ItemAssetResponse {
    private UUID id;
    private UUID itemId;
    private String itemCode;
    private String itemName;
    private String assetTag;
    private String serialNumber;
    private String brand;
    private String model;
    private LocalDate acquisitionDate;
    private BigDecimal acquisitionCost;
    private AssetCondition condition;
    private AssetStatus assetStatus;
    private UUID currentLocationId;
    private String currentLocationCode;
    private String currentLocationName;
    private UUID assignedToEmployeeId;
    private String assignedToEmployeeNumber;
    private String assignedToEmployeeName;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ItemAssetResponse() {
    }

    public static ItemAssetResponse fromEntity(ItemAsset a) {
        if (a == null) return null;
        ItemAssetResponse r = new ItemAssetResponse();
        r.setId(a.getId());
        if (a.getItem() != null) {
            r.setItemId(a.getItem().getId());
            r.setItemCode(a.getItem().getItemCode());
            r.setItemName(a.getItem().getItemName());
        }
        r.setAssetTag(a.getAssetTag());
        r.setSerialNumber(a.getSerialNumber());
        r.setBrand(a.getBrand());
        r.setModel(a.getModel());
        r.setAcquisitionDate(a.getAcquisitionDate());
        r.setAcquisitionCost(a.getAcquisitionCost());
        r.setCondition(a.getCondition());
        r.setAssetStatus(a.getAssetStatus());
        if (a.getCurrentLocation() != null) {
            r.setCurrentLocationId(a.getCurrentLocation().getId());
            r.setCurrentLocationCode(a.getCurrentLocation().getLocationCode());
            r.setCurrentLocationName(a.getCurrentLocation().getLocationName());
        }
        if (a.getAssignedToEmployee() != null) {
            r.setAssignedToEmployeeId(a.getAssignedToEmployee().getId());
            r.setAssignedToEmployeeNumber(a.getAssignedToEmployee().getEmployeeNumber());
            String fullName = a.getAssignedToEmployee().getFirstName() + " " + a.getAssignedToEmployee().getLastName();
            r.setAssignedToEmployeeName(fullName.trim());
        }
        r.setRemarks(a.getRemarks());
        r.setCreatedAt(a.getCreatedAt());
        r.setUpdatedAt(a.getUpdatedAt());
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

    public LocalDate getAcquisitionDate() {
        return acquisitionDate;
    }

    public void setAcquisitionDate(LocalDate acquisitionDate) {
        this.acquisitionDate = acquisitionDate;
    }

    public BigDecimal getAcquisitionCost() {
        return acquisitionCost;
    }

    public void setAcquisitionCost(BigDecimal acquisitionCost) {
        this.acquisitionCost = acquisitionCost;
    }

    public AssetCondition getCondition() {
        return condition;
    }

    public void setCondition(AssetCondition condition) {
        this.condition = condition;
    }

    public AssetStatus getAssetStatus() {
        return assetStatus;
    }

    public void setAssetStatus(AssetStatus assetStatus) {
        this.assetStatus = assetStatus;
    }

    public UUID getCurrentLocationId() {
        return currentLocationId;
    }

    public void setCurrentLocationId(UUID currentLocationId) {
        this.currentLocationId = currentLocationId;
    }

    public String getCurrentLocationCode() {
        return currentLocationCode;
    }

    public void setCurrentLocationCode(String currentLocationCode) {
        this.currentLocationCode = currentLocationCode;
    }

    public String getCurrentLocationName() {
        return currentLocationName;
    }

    public void setCurrentLocationName(String currentLocationName) {
        this.currentLocationName = currentLocationName;
    }

    public UUID getAssignedToEmployeeId() {
        return assignedToEmployeeId;
    }

    public void setAssignedToEmployeeId(UUID assignedToEmployeeId) {
        this.assignedToEmployeeId = assignedToEmployeeId;
    }

    public String getAssignedToEmployeeNumber() {
        return assignedToEmployeeNumber;
    }

    public void setAssignedToEmployeeNumber(String assignedToEmployeeNumber) {
        this.assignedToEmployeeNumber = assignedToEmployeeNumber;
    }

    public String getAssignedToEmployeeName() {
        return assignedToEmployeeName;
    }

    public void setAssignedToEmployeeName(String assignedToEmployeeName) {
        this.assignedToEmployeeName = assignedToEmployeeName;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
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
