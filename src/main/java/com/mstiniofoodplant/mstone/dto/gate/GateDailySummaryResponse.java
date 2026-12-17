package com.mstiniofoodplant.mstone.dto.gate;

import java.time.LocalDate;

public class GateDailySummaryResponse {
    private LocalDate date;
    private long totalActiveEmployees;
    private long totalEnteredCount;
    private long currentlyInsideCount;
    private long exitedCount;
    private long totalCrossingsCount;
    private long offlineSyncedCount;
    private long crossCheckMismatchCount;

    public GateDailySummaryResponse() {
    }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public long getTotalActiveEmployees() { return totalActiveEmployees; }
    public void setTotalActiveEmployees(long totalActiveEmployees) { this.totalActiveEmployees = totalActiveEmployees; }
    public long getTotalEnteredCount() { return totalEnteredCount; }
    public void setTotalEnteredCount(long totalEnteredCount) { this.totalEnteredCount = totalEnteredCount; }
    public long getCurrentlyInsideCount() { return currentlyInsideCount; }
    public void setCurrentlyInsideCount(long currentlyInsideCount) { this.currentlyInsideCount = currentlyInsideCount; }
    public long getExitedCount() { return exitedCount; }
    public void setExitedCount(long exitedCount) { this.exitedCount = exitedCount; }
    public long getTotalCrossingsCount() { return totalCrossingsCount; }
    public void setTotalCrossingsCount(long totalCrossingsCount) { this.totalCrossingsCount = totalCrossingsCount; }
    public long getOfflineSyncedCount() { return offlineSyncedCount; }
    public void setOfflineSyncedCount(long offlineSyncedCount) { this.offlineSyncedCount = offlineSyncedCount; }
    public long getCrossCheckMismatchCount() { return crossCheckMismatchCount; }
    public void setCrossCheckMismatchCount(long crossCheckMismatchCount) { this.crossCheckMismatchCount = crossCheckMismatchCount; }
}
