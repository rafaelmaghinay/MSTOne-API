package com.mstiniofoodplant.mstone.dto.attendance;

import com.mstiniofoodplant.mstone.enums.AttendanceScanMode;
import com.mstiniofoodplant.mstone.enums.AttendanceScanType;
import com.mstiniofoodplant.mstone.enums.GmpCheckStatus;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class AttendanceScanLogResponse {
    private UUID id;
    private UUID employeeId;
    private String employeeNumber;
    private String employeeName;
    private String departmentName;
    private UUID attendanceId;
    private AttendanceScanType scanType;
    private AttendanceScanMode modeUsed;
    private LocalDateTime scannedAt;
    private UUID scannedById;
    private String scannedByName;
    private GmpCheckStatus gmpStatus;
    private List<String> gmpFailedItems = Collections.emptyList();
    private String remarks;
    private String verificationMethod;
    private Double matchConfidence;
    private Double livenessScore;

    public AttendanceScanLogResponse() {
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getEmployeeId() { return employeeId; }
    public void setEmployeeId(UUID employeeId) { this.employeeId = employeeId; }
    public String getEmployeeNumber() { return employeeNumber; }
    public void setEmployeeNumber(String employeeNumber) { this.employeeNumber = employeeNumber; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public UUID getAttendanceId() { return attendanceId; }
    public void setAttendanceId(UUID attendanceId) { this.attendanceId = attendanceId; }
    public AttendanceScanType getScanType() { return scanType; }
    public void setScanType(AttendanceScanType scanType) { this.scanType = scanType; }
    public AttendanceScanMode getModeUsed() { return modeUsed; }
    public void setModeUsed(AttendanceScanMode modeUsed) { this.modeUsed = modeUsed; }
    public LocalDateTime getScannedAt() { return scannedAt; }
    public void setScannedAt(LocalDateTime scannedAt) { this.scannedAt = scannedAt; }
    public UUID getScannedById() { return scannedById; }
    public void setScannedById(UUID scannedById) { this.scannedById = scannedById; }
    public String getScannedByName() { return scannedByName; }
    public void setScannedByName(String scannedByName) { this.scannedByName = scannedByName; }
    public GmpCheckStatus getGmpStatus() { return gmpStatus; }
    public void setGmpStatus(GmpCheckStatus gmpStatus) { this.gmpStatus = gmpStatus; }
    public List<String> getGmpFailedItems() { return gmpFailedItems; }
    public void setGmpFailedItems(List<String> gmpFailedItems) { this.gmpFailedItems = gmpFailedItems; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public String getVerificationMethod() { return verificationMethod; }
    public void setVerificationMethod(String verificationMethod) { this.verificationMethod = verificationMethod; }
    public Double getMatchConfidence() { return matchConfidence; }
    public void setMatchConfidence(Double matchConfidence) { this.matchConfidence = matchConfidence; }
    public Double getLivenessScore() { return livenessScore; }
    public void setLivenessScore(Double livenessScore) { this.livenessScore = livenessScore; }
}
