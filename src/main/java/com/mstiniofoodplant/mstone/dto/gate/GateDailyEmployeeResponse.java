package com.mstiniofoodplant.mstone.dto.gate;

import com.mstiniofoodplant.mstone.enums.AttendanceStatus;
import com.mstiniofoodplant.mstone.enums.GmpCheckStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class GateDailyEmployeeResponse {
    private UUID employeeId;
    private String employeeNumber;
    private String employeeName;
    private UUID departmentId;
    private String departmentName;
    private String role;
    private LocalDate workDate;
    private LocalDateTime firstGateIn;
    private LocalDateTime lastGateOut;
    private int crossingCount;
    private String currentPremisesStatus; // INSIDE, OUTSIDE, NO_GATE_SCAN
    private boolean hasOfflineScans;
    private List<GateCrossingItem> crossings = Collections.emptyList();

    // Plant GMP Attendance cross-check fields
    private UUID plantAttendanceId;
    private LocalDateTime plantTimeIn;
    private LocalDateTime plantTimeOut;
    private AttendanceStatus plantStatus;
    private GmpCheckStatus plantGmpStatus;
    private String crossCheckStatus; // MATCHED, GATE_IN_NO_PLANT_IN, PLANT_OUT_STILL_INSIDE_GATE, PLANT_IN_NO_GATE_IN
    private String crossCheckLabel;

    public GateDailyEmployeeResponse() {
    }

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
    public LocalDateTime getFirstGateIn() { return firstGateIn; }
    public void setFirstGateIn(LocalDateTime firstGateIn) { this.firstGateIn = firstGateIn; }
    public LocalDateTime getLastGateOut() { return lastGateOut; }
    public void setLastGateOut(LocalDateTime lastGateOut) { this.lastGateOut = lastGateOut; }
    public int getCrossingCount() { return crossingCount; }
    public void setCrossingCount(int crossingCount) { this.crossingCount = crossingCount; }
    public String getCurrentPremisesStatus() { return currentPremisesStatus; }
    public void setCurrentPremisesStatus(String currentPremisesStatus) { this.currentPremisesStatus = currentPremisesStatus; }
    public boolean isHasOfflineScans() { return hasOfflineScans; }
    public void setHasOfflineScans(boolean hasOfflineScans) { this.hasOfflineScans = hasOfflineScans; }
    public List<GateCrossingItem> getCrossings() { return crossings; }
    public void setCrossings(List<GateCrossingItem> crossings) { this.crossings = crossings; }
    public UUID getPlantAttendanceId() { return plantAttendanceId; }
    public void setPlantAttendanceId(UUID plantAttendanceId) { this.plantAttendanceId = plantAttendanceId; }
    public LocalDateTime getPlantTimeIn() { return plantTimeIn; }
    public void setPlantTimeIn(LocalDateTime plantTimeIn) { this.plantTimeIn = plantTimeIn; }
    public LocalDateTime getPlantTimeOut() { return plantTimeOut; }
    public void setPlantTimeOut(LocalDateTime plantTimeOut) { this.plantTimeOut = plantTimeOut; }
    public AttendanceStatus getPlantStatus() { return plantStatus; }
    public void setPlantStatus(AttendanceStatus plantStatus) { this.plantStatus = plantStatus; }
    public GmpCheckStatus getPlantGmpStatus() { return plantGmpStatus; }
    public void setPlantGmpStatus(GmpCheckStatus plantGmpStatus) { this.plantGmpStatus = plantGmpStatus; }
    public String getCrossCheckStatus() { return crossCheckStatus; }
    public void setCrossCheckStatus(String crossCheckStatus) { this.crossCheckStatus = crossCheckStatus; }
    public String getCrossCheckLabel() { return crossCheckLabel; }
    public void setCrossCheckLabel(String crossCheckLabel) { this.crossCheckLabel = crossCheckLabel; }
}
