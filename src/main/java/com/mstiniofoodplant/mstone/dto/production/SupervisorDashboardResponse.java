package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SupervisorDashboardResponse {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate referenceDate;

    // Today's target & achievement
    private int todayTargetHeads;
    private int todayProcessedHeads;
    private double todayTargetAchievementRate;

    // Order status counts
    private int totalOrdersToday;
    private int inProgressOrdersCount;
    private int completedOrdersCount;
    private int returnedOrdersCount;
    private int pendingValidationCount;
    private int validatedOrdersCount;
    private int closedOrdersCount;

    // Production orders currently in progress / active
    private List<ProductionOrderResponse> ordersInProgress = new ArrayList<>();

    // Receiving totals for the day
    private int totalTrucksReceived;
    private int totalDeliveredHeads;
    private int totalActualDoa;
    private int totalAcceptedHeads;
    private int totalActualDaa;
    private int totalAvailableHeads;
    private BigDecimal totalNetLiveWeightKg;

    // DOA / DAA exceptions
    private int doaExceptionsCount;
    private int daaExceptionsCount;
    private List<DashboardExceptionDto> receivingExceptions = new ArrayList<>();

    // Missing hourly logs
    private int totalMissingHourlyIntervals;
    private List<OrderMissingHourlyDto> missingHourlyAlerts = new ArrayList<>();

    // Downtime summary
    private int totalDowntimeIncidents;
    private int totalDowntimeMinutes;
    private String totalDowntimeFormatted;
    private List<DowntimeCategorySummaryDto> downtimeByCategory = new ArrayList<>();

    // FCB / FCC QA exceptions
    private int fcbExceptionsCount;
    private int fccExceptionsCount;
    private List<DashboardExceptionDto> qaExceptions = new ArrayList<>();

    // Orders pending supervisor validation
    private List<PendingValidationOrderDto> pendingValidationOrders = new ArrayList<>();

    public SupervisorDashboardResponse() {
    }

    public LocalDate getReferenceDate() {
        return referenceDate;
    }

    public void setReferenceDate(LocalDate referenceDate) {
        this.referenceDate = referenceDate;
    }

    public int getTodayTargetHeads() {
        return todayTargetHeads;
    }

    public void setTodayTargetHeads(int todayTargetHeads) {
        this.todayTargetHeads = todayTargetHeads;
    }

    public int getTodayProcessedHeads() {
        return todayProcessedHeads;
    }

    public void setTodayProcessedHeads(int todayProcessedHeads) {
        this.todayProcessedHeads = todayProcessedHeads;
    }

    public double getTodayTargetAchievementRate() {
        return todayTargetAchievementRate;
    }

    public void setTodayTargetAchievementRate(double todayTargetAchievementRate) {
        this.todayTargetAchievementRate = todayTargetAchievementRate;
    }

    public int getTotalOrdersToday() {
        return totalOrdersToday;
    }

    public void setTotalOrdersToday(int totalOrdersToday) {
        this.totalOrdersToday = totalOrdersToday;
    }

    public int getInProgressOrdersCount() {
        return inProgressOrdersCount;
    }

    public void setInProgressOrdersCount(int inProgressOrdersCount) {
        this.inProgressOrdersCount = inProgressOrdersCount;
    }

    public int getCompletedOrdersCount() {
        return completedOrdersCount;
    }

    public void setCompletedOrdersCount(int completedOrdersCount) {
        this.completedOrdersCount = completedOrdersCount;
    }

    public int getReturnedOrdersCount() {
        return returnedOrdersCount;
    }

    public void setReturnedOrdersCount(int returnedOrdersCount) {
        this.returnedOrdersCount = returnedOrdersCount;
    }

    public int getPendingValidationCount() {
        return pendingValidationCount;
    }

    public void setPendingValidationCount(int pendingValidationCount) {
        this.pendingValidationCount = pendingValidationCount;
    }

    public int getValidatedOrdersCount() {
        return validatedOrdersCount;
    }

    public void setValidatedOrdersCount(int validatedOrdersCount) {
        this.validatedOrdersCount = validatedOrdersCount;
    }

    public int getClosedOrdersCount() {
        return closedOrdersCount;
    }

    public void setClosedOrdersCount(int closedOrdersCount) {
        this.closedOrdersCount = closedOrdersCount;
    }

    public List<ProductionOrderResponse> getOrdersInProgress() {
        return ordersInProgress;
    }

    public void setOrdersInProgress(List<ProductionOrderResponse> ordersInProgress) {
        this.ordersInProgress = ordersInProgress;
    }

    public int getTotalTrucksReceived() {
        return totalTrucksReceived;
    }

    public void setTotalTrucksReceived(int totalTrucksReceived) {
        this.totalTrucksReceived = totalTrucksReceived;
    }

    public int getTotalDeliveredHeads() {
        return totalDeliveredHeads;
    }

    public void setTotalDeliveredHeads(int totalDeliveredHeads) {
        this.totalDeliveredHeads = totalDeliveredHeads;
    }

    public int getTotalActualDoa() {
        return totalActualDoa;
    }

    public void setTotalActualDoa(int totalActualDoa) {
        this.totalActualDoa = totalActualDoa;
    }

    public int getTotalAcceptedHeads() {
        return totalAcceptedHeads;
    }

    public void setTotalAcceptedHeads(int totalAcceptedHeads) {
        this.totalAcceptedHeads = totalAcceptedHeads;
    }

    public int getTotalActualDaa() {
        return totalActualDaa;
    }

    public void setTotalActualDaa(int totalActualDaa) {
        this.totalActualDaa = totalActualDaa;
    }

    public int getTotalAvailableHeads() {
        return totalAvailableHeads;
    }

    public void setTotalAvailableHeads(int totalAvailableHeads) {
        this.totalAvailableHeads = totalAvailableHeads;
    }

    public BigDecimal getTotalNetLiveWeightKg() {
        return totalNetLiveWeightKg;
    }

    public void setTotalNetLiveWeightKg(BigDecimal totalNetLiveWeightKg) {
        this.totalNetLiveWeightKg = totalNetLiveWeightKg;
    }

    public int getDoaExceptionsCount() {
        return doaExceptionsCount;
    }

    public void setDoaExceptionsCount(int doaExceptionsCount) {
        this.doaExceptionsCount = doaExceptionsCount;
    }

    public int getDaaExceptionsCount() {
        return daaExceptionsCount;
    }

    public void setDaaExceptionsCount(int daaExceptionsCount) {
        this.daaExceptionsCount = daaExceptionsCount;
    }

    public List<DashboardExceptionDto> getReceivingExceptions() {
        return receivingExceptions;
    }

    public void setReceivingExceptions(List<DashboardExceptionDto> receivingExceptions) {
        this.receivingExceptions = receivingExceptions;
    }

    public int getTotalMissingHourlyIntervals() {
        return totalMissingHourlyIntervals;
    }

    public void setTotalMissingHourlyIntervals(int totalMissingHourlyIntervals) {
        this.totalMissingHourlyIntervals = totalMissingHourlyIntervals;
    }

    public List<OrderMissingHourlyDto> getMissingHourlyAlerts() {
        return missingHourlyAlerts;
    }

    public void setMissingHourlyAlerts(List<OrderMissingHourlyDto> missingHourlyAlerts) {
        this.missingHourlyAlerts = missingHourlyAlerts;
    }

    public int getTotalDowntimeIncidents() {
        return totalDowntimeIncidents;
    }

    public void setTotalDowntimeIncidents(int totalDowntimeIncidents) {
        this.totalDowntimeIncidents = totalDowntimeIncidents;
    }

    public int getTotalDowntimeMinutes() {
        return totalDowntimeMinutes;
    }

    public void setTotalDowntimeMinutes(int totalDowntimeMinutes) {
        this.totalDowntimeMinutes = totalDowntimeMinutes;
    }

    public String getTotalDowntimeFormatted() {
        return totalDowntimeFormatted;
    }

    public void setTotalDowntimeFormatted(String totalDowntimeFormatted) {
        this.totalDowntimeFormatted = totalDowntimeFormatted;
    }

    public List<DowntimeCategorySummaryDto> getDowntimeByCategory() {
        return downtimeByCategory;
    }

    public void setDowntimeByCategory(List<DowntimeCategorySummaryDto> downtimeByCategory) {
        this.downtimeByCategory = downtimeByCategory;
    }

    public int getFcbExceptionsCount() {
        return fcbExceptionsCount;
    }

    public void setFcbExceptionsCount(int fcbExceptionsCount) {
        this.fcbExceptionsCount = fcbExceptionsCount;
    }

    public int getFccExceptionsCount() {
        return fccExceptionsCount;
    }

    public void setFccExceptionsCount(int fccExceptionsCount) {
        this.fccExceptionsCount = fccExceptionsCount;
    }

    public List<DashboardExceptionDto> getQaExceptions() {
        return qaExceptions;
    }

    public void setQaExceptions(List<DashboardExceptionDto> qaExceptions) {
        this.qaExceptions = qaExceptions;
    }

    public List<PendingValidationOrderDto> getPendingValidationOrders() {
        return pendingValidationOrders;
    }

    public void setPendingValidationOrders(List<PendingValidationOrderDto> pendingValidationOrders) {
        this.pendingValidationOrders = pendingValidationOrders;
    }
}
