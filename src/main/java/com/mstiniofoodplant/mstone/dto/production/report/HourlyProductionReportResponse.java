package com.mstiniofoodplant.mstone.dto.production.report;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mstiniofoodplant.mstone.enums.HourlyLogStatus;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class HourlyProductionReportResponse {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private int totalLogs;
    private int operatingLogsCount;
    private int breakLogsCount;
    private int stoppedLogsCount;
    private int totalTargetHeads;
    private int totalActualHeads;
    private int totalVarianceHeads;
    private double overallAchievementRate;
    private double averageHeadsPerOperatingHour;

    private List<HourlyRow> rows = new ArrayList<>();

    public HourlyProductionReportResponse() {
    }

    public static class HourlyRow {
        private UUID logId;
        private UUID productionOrderId;
        private String orderNumber;
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate productionDate;
        private ProductionOrderStatus orderStatus;
        private String timeSlotLabel;
        @JsonFormat(pattern = "HH:mm")
        private LocalTime startTime;
        @JsonFormat(pattern = "HH:mm")
        private LocalTime endTime;
        private int targetHeads;
        private int actualHeads;
        private int varianceHeads;
        private double achievementRatePercent;
        private HourlyLogStatus logStatus;
        private String recordedByName;
        private String remarks;

        public HourlyRow() {
        }

        public UUID getLogId() { return logId; }
        public void setLogId(UUID logId) { this.logId = logId; }
        public UUID getProductionOrderId() { return productionOrderId; }
        public void setProductionOrderId(UUID productionOrderId) { this.productionOrderId = productionOrderId; }
        public String getOrderNumber() { return orderNumber; }
        public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
        public LocalDate getProductionDate() { return productionDate; }
        public void setProductionDate(LocalDate productionDate) { this.productionDate = productionDate; }
        public ProductionOrderStatus getOrderStatus() { return orderStatus; }
        public void setOrderStatus(ProductionOrderStatus orderStatus) { this.orderStatus = orderStatus; }
        public String getTimeSlotLabel() { return timeSlotLabel; }
        public void setTimeSlotLabel(String timeSlotLabel) { this.timeSlotLabel = timeSlotLabel; }
        public LocalTime getStartTime() { return startTime; }
        public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
        public LocalTime getEndTime() { return endTime; }
        public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
        public int getTargetHeads() { return targetHeads; }
        public void setTargetHeads(int targetHeads) { this.targetHeads = targetHeads; }
        public int getActualHeads() { return actualHeads; }
        public void setActualHeads(int actualHeads) { this.actualHeads = actualHeads; }
        public int getVarianceHeads() { return varianceHeads; }
        public void setVarianceHeads(int varianceHeads) { this.varianceHeads = varianceHeads; }
        public double getAchievementRatePercent() { return achievementRatePercent; }
        public void setAchievementRatePercent(double achievementRatePercent) { this.achievementRatePercent = achievementRatePercent; }
        public HourlyLogStatus getLogStatus() { return logStatus; }
        public void setLogStatus(HourlyLogStatus logStatus) { this.logStatus = logStatus; }
        public String getRecordedByName() { return recordedByName; }
        public void setRecordedByName(String recordedByName) { this.recordedByName = recordedByName; }
        public String getRemarks() { return remarks; }
        public void setRemarks(String remarks) { this.remarks = remarks; }
    }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public int getTotalLogs() { return totalLogs; }
    public void setTotalLogs(int totalLogs) { this.totalLogs = totalLogs; }
    public int getOperatingLogsCount() { return operatingLogsCount; }
    public void setOperatingLogsCount(int operatingLogsCount) { this.operatingLogsCount = operatingLogsCount; }
    public int getBreakLogsCount() { return breakLogsCount; }
    public void setBreakLogsCount(int breakLogsCount) { this.breakLogsCount = breakLogsCount; }
    public int getStoppedLogsCount() { return stoppedLogsCount; }
    public void setStoppedLogsCount(int stoppedLogsCount) { this.stoppedLogsCount = stoppedLogsCount; }
    public int getTotalTargetHeads() { return totalTargetHeads; }
    public void setTotalTargetHeads(int totalTargetHeads) { this.totalTargetHeads = totalTargetHeads; }
    public int getTotalActualHeads() { return totalActualHeads; }
    public void setTotalActualHeads(int totalActualHeads) { this.totalActualHeads = totalActualHeads; }
    public int getTotalVarianceHeads() { return totalVarianceHeads; }
    public void setTotalVarianceHeads(int totalVarianceHeads) { this.totalVarianceHeads = totalVarianceHeads; }
    public double getOverallAchievementRate() { return overallAchievementRate; }
    public void setOverallAchievementRate(double overallAchievementRate) { this.overallAchievementRate = overallAchievementRate; }
    public double getAverageHeadsPerOperatingHour() { return averageHeadsPerOperatingHour; }
    public void setAverageHeadsPerOperatingHour(double averageHeadsPerOperatingHour) { this.averageHeadsPerOperatingHour = averageHeadsPerOperatingHour; }
    public List<HourlyRow> getRows() { return rows; }
    public void setRows(List<HourlyRow> rows) { this.rows = rows; }
}
