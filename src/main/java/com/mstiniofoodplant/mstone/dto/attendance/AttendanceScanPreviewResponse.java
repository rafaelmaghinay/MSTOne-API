package com.mstiniofoodplant.mstone.dto.attendance;

import com.mstiniofoodplant.mstone.enums.AttendanceScanMode;
import com.mstiniofoodplant.mstone.enums.AttendanceScanType;
import com.mstiniofoodplant.mstone.enums.AttendanceStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class AttendanceScanPreviewResponse {
    private UUID employeeId;
    private String employeeNumber;
    private String employeeName;
    private String departmentName;
    private String role;
    private String employmentStatus;
    private AttendanceScanType resolvedScanType;
    private AttendanceScanMode modeUsed;
    private boolean requiresGmpCheck;
    private AttendanceStatus currentStatus;
    private UUID openAttendanceId;
    private LocalDate openWorkDate;
    private LocalDateTime openTimeIn;
    private boolean cooldownActive;
    private long cooldownRemainingSeconds;
    private String cooldownWarning;
    private String message;

    public AttendanceScanPreviewResponse() {
    }

    public UUID getEmployeeId() { return employeeId; }
    public void setEmployeeId(UUID employeeId) { this.employeeId = employeeId; }
    public String getEmployeeNumber() { return employeeNumber; }
    public void setEmployeeNumber(String employeeNumber) { this.employeeNumber = employeeNumber; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getEmploymentStatus() { return employmentStatus; }
    public void setEmploymentStatus(String employmentStatus) { this.employmentStatus = employmentStatus; }
    public AttendanceScanType getResolvedScanType() { return resolvedScanType; }
    public void setResolvedScanType(AttendanceScanType resolvedScanType) { this.resolvedScanType = resolvedScanType; }
    public AttendanceScanMode getModeUsed() { return modeUsed; }
    public void setModeUsed(AttendanceScanMode modeUsed) { this.modeUsed = modeUsed; }
    public boolean isRequiresGmpCheck() { return requiresGmpCheck; }
    public void setRequiresGmpCheck(boolean requiresGmpCheck) { this.requiresGmpCheck = requiresGmpCheck; }
    public AttendanceStatus getCurrentStatus() { return currentStatus; }
    public void setCurrentStatus(AttendanceStatus currentStatus) { this.currentStatus = currentStatus; }
    public UUID getOpenAttendanceId() { return openAttendanceId; }
    public void setOpenAttendanceId(UUID openAttendanceId) { this.openAttendanceId = openAttendanceId; }
    public LocalDate getOpenWorkDate() { return openWorkDate; }
    public void setOpenWorkDate(LocalDate openWorkDate) { this.openWorkDate = openWorkDate; }
    public LocalDateTime getOpenTimeIn() { return openTimeIn; }
    public void setOpenTimeIn(LocalDateTime openTimeIn) { this.openTimeIn = openTimeIn; }
    public boolean isCooldownActive() { return cooldownActive; }
    public void setCooldownActive(boolean cooldownActive) { this.cooldownActive = cooldownActive; }
    public long getCooldownRemainingSeconds() { return cooldownRemainingSeconds; }
    public void setCooldownRemainingSeconds(long cooldownRemainingSeconds) { this.cooldownRemainingSeconds = cooldownRemainingSeconds; }
    public String getCooldownWarning() { return cooldownWarning; }
    public void setCooldownWarning(String cooldownWarning) { this.cooldownWarning = cooldownWarning; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
