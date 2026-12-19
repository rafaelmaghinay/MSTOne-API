package com.mstiniofoodplant.mstone.dto.gate;

import com.mstiniofoodplant.mstone.enums.GateDirection;
import com.mstiniofoodplant.mstone.enums.GateScanMode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class GateLogResponse {
    private UUID id;
    private UUID clientEventId;
    private UUID employeeId;
    private String employeeNumber;
    private String employeeName;
    private UUID departmentId;
    private String departmentName;
    private String role;
    private LocalDate workDate;
    private GateDirection direction;
    private GateScanMode modeUsed;
    private LocalDateTime eventTimestamp;
    private LocalDateTime syncedAt;
    private Boolean wasOffline;
    private UUID scannedById;
    private String scannedByName;
    private String remarks;
    private String verificationMethod;
    private Double matchConfidence;
    private Double livenessScore;
    private Boolean isManuallyAdjusted;
    private String adjustedByName;
    private String adjustmentReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public GateLogResponse() {
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getClientEventId() { return clientEventId; }
    public void setClientEventId(UUID clientEventId) { this.clientEventId = clientEventId; }
    public UUID getEmployeeId() { return employeeId; }
    public void setEmployeeId(UUID employeeId) { this.employeeId = employeeId; }
    public String getEmployeeNumber() { return employeeNumber; }
    public void setEmployeeNumber(String employeeNumber) { this.employeeNumber = employeeNumber; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public UUID getDepartmentId() { return departmentId; }
    public void setDepartmentId(UUID departmentId) { this.departmentId = departmentId; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public LocalDate getWorkDate() { return workDate; }
    public void setWorkDate(LocalDate workDate) { this.workDate = workDate; }
    public GateDirection getDirection() { return direction; }
    public void setDirection(GateDirection direction) { this.direction = direction; }
    public GateScanMode getModeUsed() { return modeUsed; }
    public void setModeUsed(GateScanMode modeUsed) { this.modeUsed = modeUsed; }
    public LocalDateTime getEventTimestamp() { return eventTimestamp; }
    public void setEventTimestamp(LocalDateTime eventTimestamp) { this.eventTimestamp = eventTimestamp; }
    public LocalDateTime getSyncedAt() { return syncedAt; }
    public void setSyncedAt(LocalDateTime syncedAt) { this.syncedAt = syncedAt; }
    public Boolean getWasOffline() { return wasOffline; }
    public void setWasOffline(Boolean wasOffline) { this.wasOffline = wasOffline; }
    public UUID getScannedById() { return scannedById; }
    public void setScannedById(UUID scannedById) { this.scannedById = scannedById; }
    public String getScannedByName() { return scannedByName; }
    public void setScannedByName(String scannedByName) { this.scannedByName = scannedByName; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public String getVerificationMethod() { return verificationMethod; }
    public void setVerificationMethod(String verificationMethod) { this.verificationMethod = verificationMethod; }
    public Double getMatchConfidence() { return matchConfidence; }
    public void setMatchConfidence(Double matchConfidence) { this.matchConfidence = matchConfidence; }
    public Double getLivenessScore() { return livenessScore; }
    public void setLivenessScore(Double livenessScore) { this.livenessScore = livenessScore; }
    public Boolean getIsManuallyAdjusted() { return isManuallyAdjusted; }
    public void setIsManuallyAdjusted(Boolean isManuallyAdjusted) { this.isManuallyAdjusted = isManuallyAdjusted; }
    public String getAdjustedByName() { return adjustedByName; }
    public void setAdjustedByName(String adjustedByName) { this.adjustedByName = adjustedByName; }
    public String getAdjustmentReason() { return adjustmentReason; }
    public void setAdjustmentReason(String adjustmentReason) { this.adjustmentReason = adjustmentReason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
