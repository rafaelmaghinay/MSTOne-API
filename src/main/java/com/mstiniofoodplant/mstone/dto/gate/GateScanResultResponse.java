package com.mstiniofoodplant.mstone.dto.gate;

import com.mstiniofoodplant.mstone.enums.GateDirection;
import com.mstiniofoodplant.mstone.enums.GateScanMode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class GateScanResultResponse {
    private boolean recorded;
    private boolean duplicateIgnored;
    private UUID gateLogId;
    private UUID clientEventId;
    private UUID employeeId;
    private String employeeNumber;
    private String employeeName;
    private String departmentName;
    private LocalDate workDate;
    private GateDirection direction;
    private GateScanMode modeUsed;
    private LocalDateTime eventTimestamp;
    private LocalDateTime syncedAt;
    private boolean wasOffline;
    private String scannedByName;
    private String remarks;
    private String verificationMethod;
    private Double matchConfidence;
    private Double livenessScore;
    private String message;

    public GateScanResultResponse() {
    }

    public boolean isRecorded() { return recorded; }
    public void setRecorded(boolean recorded) { this.recorded = recorded; }
    public boolean isDuplicateIgnored() { return duplicateIgnored; }
    public void setDuplicateIgnored(boolean duplicateIgnored) { this.duplicateIgnored = duplicateIgnored; }
    public UUID getGateLogId() { return gateLogId; }
    public void setGateLogId(UUID gateLogId) { this.gateLogId = gateLogId; }
    public UUID getClientEventId() { return clientEventId; }
    public void setClientEventId(UUID clientEventId) { this.clientEventId = clientEventId; }
    public UUID getEmployeeId() { return employeeId; }
    public void setEmployeeId(UUID employeeId) { this.employeeId = employeeId; }
    public String getEmployeeNumber() { return employeeNumber; }
    public void setEmployeeNumber(String employeeNumber) { this.employeeNumber = employeeNumber; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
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
    public boolean isWasOffline() { return wasOffline; }
    public void setWasOffline(boolean wasOffline) { this.wasOffline = wasOffline; }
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
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
