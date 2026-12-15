package com.mstiniofoodplant.mstone.dto.attendance;

import com.mstiniofoodplant.mstone.enums.AttendanceStatus;
import com.mstiniofoodplant.mstone.enums.GmpCheckStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class DailyAttendanceResponse {
    private UUID id;
    private UUID employeeId;
    private String employeeNumber;
    private String employeeName;
    private UUID departmentId;
    private String departmentName;
    private String role;
    private LocalDate workDate;
    private LocalDateTime timeIn;
    private LocalDateTime timeOut;
    private Integer totalBreakMinutes;
    private Integer totalWorkedMinutes;
    private AttendanceStatus status;
    private GmpCheckStatus gmpStatus;
    private String gmpRemarks;
    private String checkedInByName;
    private String checkedOutByName;
    private Boolean isManuallyAdjusted;
    private String adjustedByName;
    private String adjustmentReason;
    private List<AttendanceBreakResponse> breaks = Collections.emptyList();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DailyAttendanceResponse() {
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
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
    public LocalDateTime getTimeIn() { return timeIn; }
    public void setTimeIn(LocalDateTime timeIn) { this.timeIn = timeIn; }
    public LocalDateTime getTimeOut() { return timeOut; }
    public void setTimeOut(LocalDateTime timeOut) { this.timeOut = timeOut; }
    public Integer getTotalBreakMinutes() { return totalBreakMinutes; }
    public void setTotalBreakMinutes(Integer totalBreakMinutes) { this.totalBreakMinutes = totalBreakMinutes; }
    public Integer getTotalWorkedMinutes() { return totalWorkedMinutes; }
    public void setTotalWorkedMinutes(Integer totalWorkedMinutes) { this.totalWorkedMinutes = totalWorkedMinutes; }
    public AttendanceStatus getStatus() { return status; }
    public void setStatus(AttendanceStatus status) { this.status = status; }
    public GmpCheckStatus getGmpStatus() { return gmpStatus; }
    public void setGmpStatus(GmpCheckStatus gmpStatus) { this.gmpStatus = gmpStatus; }
    public String getGmpRemarks() { return gmpRemarks; }
    public void setGmpRemarks(String gmpRemarks) { this.gmpRemarks = gmpRemarks; }
    public String getCheckedInByName() { return checkedInByName; }
    public void setCheckedInByName(String checkedInByName) { this.checkedInByName = checkedInByName; }
    public String getCheckedOutByName() { return checkedOutByName; }
    public void setCheckedOutByName(String checkedOutByName) { this.checkedOutByName = checkedOutByName; }
    public Boolean getIsManuallyAdjusted() { return isManuallyAdjusted; }
    public void setIsManuallyAdjusted(Boolean isManuallyAdjusted) { this.isManuallyAdjusted = isManuallyAdjusted; }
    public String getAdjustedByName() { return adjustedByName; }
    public void setAdjustedByName(String adjustedByName) { this.adjustedByName = adjustedByName; }
    public String getAdjustmentReason() { return adjustmentReason; }
    public void setAdjustmentReason(String adjustmentReason) { this.adjustmentReason = adjustmentReason; }
    public List<AttendanceBreakResponse> getBreaks() { return breaks; }
    public void setBreaks(List<AttendanceBreakResponse> breaks) { this.breaks = breaks; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
