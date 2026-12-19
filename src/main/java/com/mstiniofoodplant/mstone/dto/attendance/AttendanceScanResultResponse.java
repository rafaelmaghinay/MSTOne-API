package com.mstiniofoodplant.mstone.dto.attendance;

import com.mstiniofoodplant.mstone.enums.AttendanceScanMode;
import com.mstiniofoodplant.mstone.enums.AttendanceScanType;
import com.mstiniofoodplant.mstone.enums.GmpCheckStatus;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class AttendanceScanResultResponse {
    private boolean recorded;
    private AttendanceScanType scanType;
    private AttendanceScanMode modeUsed;
    private LocalDateTime scannedAt;
    private GmpCheckStatus gmpStatus;
    private List<String> gmpFailedItems = Collections.emptyList();
    private String remarks;
    private String message;
    private UUID employeeId;
    private String employeeNumber;
    private String employeeName;
    private String departmentName;
    private DailyAttendanceResponse attendance;
    private UUID scanLogId;
    private String verificationMethod;
    private Double matchConfidence;
    private Double livenessScore;

    public AttendanceScanResultResponse() {
    }

    public boolean isRecorded() { return recorded; }
    public void setRecorded(boolean recorded) { this.recorded = recorded; }
    public AttendanceScanType getScanType() { return scanType; }
    public void setScanType(AttendanceScanType scanType) { this.scanType = scanType; }
    public AttendanceScanMode getModeUsed() { return modeUsed; }
    public void setModeUsed(AttendanceScanMode modeUsed) { this.modeUsed = modeUsed; }
    public LocalDateTime getScannedAt() { return scannedAt; }
    public void setScannedAt(LocalDateTime scannedAt) { this.scannedAt = scannedAt; }
    public GmpCheckStatus getGmpStatus() { return gmpStatus; }
    public void setGmpStatus(GmpCheckStatus gmpStatus) { this.gmpStatus = gmpStatus; }
    public List<String> getGmpFailedItems() { return gmpFailedItems; }
    public void setGmpFailedItems(List<String> gmpFailedItems) { this.gmpFailedItems = gmpFailedItems; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public UUID getEmployeeId() { return employeeId; }
    public void setEmployeeId(UUID employeeId) { this.employeeId = employeeId; }
    public String getEmployeeNumber() { return employeeNumber; }
    public void setEmployeeNumber(String employeeNumber) { this.employeeNumber = employeeNumber; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public DailyAttendanceResponse getAttendance() { return attendance; }
    public void setAttendance(DailyAttendanceResponse attendance) { this.attendance = attendance; }
    public UUID getScanLogId() { return scanLogId; }
    public void setScanLogId(UUID scanLogId) { this.scanLogId = scanLogId; }
    public String getVerificationMethod() { return verificationMethod; }
    public void setVerificationMethod(String verificationMethod) { this.verificationMethod = verificationMethod; }
    public Double getMatchConfidence() { return matchConfidence; }
    public void setMatchConfidence(Double matchConfidence) { this.matchConfidence = matchConfidence; }
    public Double getLivenessScore() { return livenessScore; }
    public void setLivenessScore(Double livenessScore) { this.livenessScore = livenessScore; }
}
