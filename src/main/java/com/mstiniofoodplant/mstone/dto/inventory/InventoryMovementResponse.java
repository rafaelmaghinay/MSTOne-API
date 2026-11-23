package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.enums.InventoryMovementType;
import com.mstiniofoodplant.mstone.model.InventoryMovement;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class InventoryMovementResponse {
    private UUID id;
    private UUID itemId;
    private String itemCode;
    private String itemName;
    private UUID fromLocationId;
    private String fromLocationCode;
    private String fromLocationName;
    private UUID toLocationId;
    private String toLocationCode;
    private String toLocationName;
    private InventoryMovementType movementType;
    private UUID referenceId;
    private String referenceNumber;
    private BigDecimal quantity;
    private BigDecimal unitCost;
    private UUID performedByEmployeeId;
    private String performedByEmployeeName;
    private LocalDateTime movementDate;
    private String remarks;
    private LocalDateTime createdAt;

    public InventoryMovementResponse() {
    }

    public static InventoryMovementResponse fromEntity(InventoryMovement m) {
        if (m == null) return null;
        InventoryMovementResponse r = new InventoryMovementResponse();
        r.setId(m.getId());
        if (m.getItem() != null) {
            r.setItemId(m.getItem().getId());
            r.setItemCode(m.getItem().getItemCode());
            r.setItemName(m.getItem().getItemName());
        }
        if (m.getFromLocation() != null) {
            r.setFromLocationId(m.getFromLocation().getId());
            r.setFromLocationCode(m.getFromLocation().getLocationCode());
            r.setFromLocationName(m.getFromLocation().getLocationName());
        }
        if (m.getToLocation() != null) {
            r.setToLocationId(m.getToLocation().getId());
            r.setToLocationCode(m.getToLocation().getLocationCode());
            r.setToLocationName(m.getToLocation().getLocationName());
        }
        r.setMovementType(m.getMovementType());
        r.setReferenceId(m.getReferenceId());
        r.setReferenceNumber(m.getReferenceNumber());
        r.setQuantity(m.getQuantity());
        r.setUnitCost(m.getUnitCost());
        if (m.getPerformedBy() != null) {
            r.setPerformedByEmployeeId(m.getPerformedBy().getId());
            String fullName = m.getPerformedBy().getFirstName() + " " + m.getPerformedBy().getLastName();
            r.setPerformedByEmployeeName(fullName.trim());
        }
        r.setMovementDate(m.getMovementDate());
        r.setRemarks(m.getRemarks());
        r.setCreatedAt(m.getCreatedAt());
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

    public UUID getFromLocationId() {
        return fromLocationId;
    }

    public void setFromLocationId(UUID fromLocationId) {
        this.fromLocationId = fromLocationId;
    }

    public String getFromLocationCode() {
        return fromLocationCode;
    }

    public void setFromLocationCode(String fromLocationCode) {
        this.fromLocationCode = fromLocationCode;
    }

    public String getFromLocationName() {
        return fromLocationName;
    }

    public void setFromLocationName(String fromLocationName) {
        this.fromLocationName = fromLocationName;
    }

    public UUID getToLocationId() {
        return toLocationId;
    }

    public void setToLocationId(UUID toLocationId) {
        this.toLocationId = toLocationId;
    }

    public String getToLocationCode() {
        return toLocationCode;
    }

    public void setToLocationCode(String toLocationCode) {
        this.toLocationCode = toLocationCode;
    }

    public String getToLocationName() {
        return toLocationName;
    }

    public void setToLocationName(String toLocationName) {
        this.toLocationName = toLocationName;
    }

    public InventoryMovementType getMovementType() {
        return movementType;
    }

    public void setMovementType(InventoryMovementType movementType) {
        this.movementType = movementType;
    }

    public UUID getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(UUID referenceId) {
        this.referenceId = referenceId;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
    }

    public UUID getPerformedByEmployeeId() {
        return performedByEmployeeId;
    }

    public void setPerformedByEmployeeId(UUID performedByEmployeeId) {
        this.performedByEmployeeId = performedByEmployeeId;
    }

    public String getPerformedByEmployeeName() {
        return performedByEmployeeName;
    }

    public void setPerformedByEmployeeName(String performedByEmployeeName) {
        this.performedByEmployeeName = performedByEmployeeName;
    }

    public LocalDateTime getMovementDate() {
        return movementDate;
    }

    public void setMovementDate(LocalDateTime movementDate) {
        this.movementDate = movementDate;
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
}
