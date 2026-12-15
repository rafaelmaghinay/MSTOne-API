package com.mstiniofoodplant.mstone.dto.attendance;

import java.time.LocalDate;

public class DailyAttendanceSummaryResponse {
    private LocalDate date;
    private long totalActiveEmployees;
    private long presentCount;
    private long onBreakCount;
    private long completedCount;
    private long incompleteCount;
    private long totalRecordedCount;
    private long gmpPassedCount;
    private long gmpFlaggedCount;
    private long gmpDeniedScansCount;

    public DailyAttendanceSummaryResponse() {
    }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public long getTotalActiveEmployees() { return totalActiveEmployees; }
    public void setTotalActiveEmployees(long totalActiveEmployees) { this.totalActiveEmployees = totalActiveEmployees; }
    public long getPresentCount() { return presentCount; }
    public void setPresentCount(long presentCount) { this.presentCount = presentCount; }
    public long getOnBreakCount() { return onBreakCount; }
    public void setOnBreakCount(long onBreakCount) { this.onBreakCount = onBreakCount; }
    public long getCompletedCount() { return completedCount; }
    public void setCompletedCount(long completedCount) { this.completedCount = completedCount; }
    public long getIncompleteCount() { return incompleteCount; }
    public void setIncompleteCount(long incompleteCount) { this.incompleteCount = incompleteCount; }
    public long getTotalRecordedCount() { return totalRecordedCount; }
    public void setTotalRecordedCount(long totalRecordedCount) { this.totalRecordedCount = totalRecordedCount; }
    public long getGmpPassedCount() { return gmpPassedCount; }
    public void setGmpPassedCount(long gmpPassedCount) { this.gmpPassedCount = gmpPassedCount; }
    public long getGmpFlaggedCount() { return gmpFlaggedCount; }
    public void setGmpFlaggedCount(long gmpFlaggedCount) { this.gmpFlaggedCount = gmpFlaggedCount; }
    public long getGmpDeniedScansCount() { return gmpDeniedScansCount; }
    public void setGmpDeniedScansCount(long gmpDeniedScansCount) { this.gmpDeniedScansCount = gmpDeniedScansCount; }
}
