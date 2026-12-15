package com.mstiniofoodplant.mstone.dto.attendance;

import com.mstiniofoodplant.mstone.enums.AttendanceStatus;
import com.mstiniofoodplant.mstone.enums.GmpCheckStatus;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public class AttendanceAdjustRequest {
    private LocalDateTime timeIn;
    private LocalDateTime timeOut;
    private Integer totalBreakMinutes;
    private AttendanceStatus status;
    private GmpCheckStatus gmpStatus;
    private String gmpRemarks;

    @NotBlank(message = "Adjustment reason is required")
    private String adjustmentReason;

    public AttendanceAdjustRequest() {
    }

    public LocalDateTime getTimeIn() { return timeIn; }
    public void setTimeIn(LocalDateTime timeIn) { this.timeIn = timeIn; }
    public LocalDateTime getTimeOut() { return timeOut; }
    public void setTimeOut(LocalDateTime timeOut) { this.timeOut = timeOut; }
    public Integer getTotalBreakMinutes() { return totalBreakMinutes; }
    public void setTotalBreakMinutes(Integer totalBreakMinutes) { this.totalBreakMinutes = totalBreakMinutes; }
    public AttendanceStatus getStatus() { return status; }
    public void setStatus(AttendanceStatus status) { this.status = status; }
    public GmpCheckStatus getGmpStatus() { return gmpStatus; }
    public void setGmpStatus(GmpCheckStatus gmpStatus) { this.gmpStatus = gmpStatus; }
    public String getGmpRemarks() { return gmpRemarks; }
    public void setGmpRemarks(String gmpRemarks) { this.gmpRemarks = gmpRemarks; }
    public String getAdjustmentReason() { return adjustmentReason; }
    public void setAdjustmentReason(String adjustmentReason) { this.adjustmentReason = adjustmentReason; }
}
