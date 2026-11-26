package com.mstiniofoodplant.mstone.dto.production;

import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OrderHourlyMonitoringResponse {

    private UUID productionOrderId;
    private String productionOrderNumber;
    private LocalDate productionDate;
    private String productionLine;
    private ProductionOrderStatus orderStatus;

    private Integer orderTargetHeads;
    private Integer actualHeadsProcessed;
    private BigDecimal orderProgressPercentage;

    private Integer totalHourlyTargetHeads;
    private Integer totalHourlyActualHeads;
    private Integer totalVarianceHeads;
    private BigDecimal overallHourlyAchievementRate;

    private Integer totalLogsRecorded;
    private Integer operatingHoursRecorded;
    private Integer breakHours;
    private Integer stoppedHours;
    private Integer pendingHours;

    private List<HourlyLogResponse> logs = new ArrayList<>();
    private List<MissingIntervalDto> missingIntervals = new ArrayList<>();

    public OrderHourlyMonitoringResponse() {
    }

    public UUID getProductionOrderId() {
        return productionOrderId;
    }

    public void setProductionOrderId(UUID productionOrderId) {
        this.productionOrderId = productionOrderId;
    }

    public String getProductionOrderNumber() {
        return productionOrderNumber;
    }

    public void setProductionOrderNumber(String productionOrderNumber) {
        this.productionOrderNumber = productionOrderNumber;
    }

    public LocalDate getProductionDate() {
        return productionDate;
    }

    public void setProductionDate(LocalDate productionDate) {
        this.productionDate = productionDate;
    }

    public String getProductionLine() {
        return productionLine;
    }

    public void setProductionLine(String productionLine) {
        this.productionLine = productionLine;
    }

    public ProductionOrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(ProductionOrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public Integer getOrderTargetHeads() {
        return orderTargetHeads;
    }

    public void setOrderTargetHeads(Integer orderTargetHeads) {
        this.orderTargetHeads = orderTargetHeads;
    }

    public Integer getActualHeadsProcessed() {
        return actualHeadsProcessed;
    }

    public void setActualHeadsProcessed(Integer actualHeadsProcessed) {
        this.actualHeadsProcessed = actualHeadsProcessed;
    }

    public BigDecimal getOrderProgressPercentage() {
        return orderProgressPercentage;
    }

    public void setOrderProgressPercentage(BigDecimal orderProgressPercentage) {
        this.orderProgressPercentage = orderProgressPercentage;
    }

    public Integer getTotalHourlyTargetHeads() {
        return totalHourlyTargetHeads;
    }

    public void setTotalHourlyTargetHeads(Integer totalHourlyTargetHeads) {
        this.totalHourlyTargetHeads = totalHourlyTargetHeads;
    }

    public Integer getTotalHourlyActualHeads() {
        return totalHourlyActualHeads;
    }

    public void setTotalHourlyActualHeads(Integer totalHourlyActualHeads) {
        this.totalHourlyActualHeads = totalHourlyActualHeads;
    }

    public Integer getTotalVarianceHeads() {
        return totalVarianceHeads;
    }

    public void setTotalVarianceHeads(Integer totalVarianceHeads) {
        this.totalVarianceHeads = totalVarianceHeads;
    }

    public BigDecimal getOverallHourlyAchievementRate() {
        return overallHourlyAchievementRate;
    }

    public void setOverallHourlyAchievementRate(BigDecimal overallHourlyAchievementRate) {
        this.overallHourlyAchievementRate = overallHourlyAchievementRate;
    }

    public Integer getTotalLogsRecorded() {
        return totalLogsRecorded;
    }

    public void setTotalLogsRecorded(Integer totalLogsRecorded) {
        this.totalLogsRecorded = totalLogsRecorded;
    }

    public Integer getOperatingHoursRecorded() {
        return operatingHoursRecorded;
    }

    public void setOperatingHoursRecorded(Integer operatingHoursRecorded) {
        this.operatingHoursRecorded = operatingHoursRecorded;
    }

    public Integer getBreakHours() {
        return breakHours;
    }

    public void setBreakHours(Integer breakHours) {
        this.breakHours = breakHours;
    }

    public Integer getStoppedHours() {
        return stoppedHours;
    }

    public void setStoppedHours(Integer stoppedHours) {
        this.stoppedHours = stoppedHours;
    }

    public Integer getPendingHours() {
        return pendingHours;
    }

    public void setPendingHours(Integer pendingHours) {
        this.pendingHours = pendingHours;
    }

    public List<HourlyLogResponse> getLogs() {
        return logs;
    }

    public void setLogs(List<HourlyLogResponse> logs) {
        this.logs = logs;
    }

    public List<MissingIntervalDto> getMissingIntervals() {
        return missingIntervals;
    }

    public void setMissingIntervals(List<MissingIntervalDto> missingIntervals) {
        this.missingIntervals = missingIntervals;
    }
}
