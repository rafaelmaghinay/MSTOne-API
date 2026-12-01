package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class LineLeaderDashboardResponse {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate referenceDate;

    private boolean hasActiveOrder;
    private ProductionOrderResponse activeOrder;
    private List<ProductionOrderResponse> otherOrders = new ArrayList<>();

    // Daily production progress
    private int targetHeads;
    private int actualHeadsProcessed;
    private int remainingHeads;
    private double targetAchievementRate;

    // Truck receiving progress & summary
    private LiveChickenReceivingSummaryResponse receivingSummary;

    // Hourly production monitoring & missing intervals
    private OrderHourlyMonitoringResponse hourlyMonitoring;
    private int missingHourlyEntriesCount;

    // Downtime incidents & summary
    private OrderDowntimeSummaryResponse downtimeSummary;

    // Consolidated daily output
    private boolean hasDailyOutput;
    private ProductionOutputResponse dailyOutput;

    // Submission status & return feedback
    private ProductionOrderStatus submissionStatus;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime submittedAt;

    private boolean returnedForCorrection;
    private String latestReturnComments;
    private boolean canSubmit;

    public LineLeaderDashboardResponse() {
    }

    public LocalDate getReferenceDate() {
        return referenceDate;
    }

    public void setReferenceDate(LocalDate referenceDate) {
        this.referenceDate = referenceDate;
    }

    public boolean isHasActiveOrder() {
        return hasActiveOrder;
    }

    public void setHasActiveOrder(boolean hasActiveOrder) {
        this.hasActiveOrder = hasActiveOrder;
    }

    public ProductionOrderResponse getActiveOrder() {
        return activeOrder;
    }

    public void setActiveOrder(ProductionOrderResponse activeOrder) {
        this.activeOrder = activeOrder;
    }

    public List<ProductionOrderResponse> getOtherOrders() {
        return otherOrders;
    }

    public void setOtherOrders(List<ProductionOrderResponse> otherOrders) {
        this.otherOrders = otherOrders;
    }

    public int getTargetHeads() {
        return targetHeads;
    }

    public void setTargetHeads(int targetHeads) {
        this.targetHeads = targetHeads;
    }

    public int getActualHeadsProcessed() {
        return actualHeadsProcessed;
    }

    public void setActualHeadsProcessed(int actualHeadsProcessed) {
        this.actualHeadsProcessed = actualHeadsProcessed;
    }

    public int getRemainingHeads() {
        return remainingHeads;
    }

    public void setRemainingHeads(int remainingHeads) {
        this.remainingHeads = remainingHeads;
    }

    public double getTargetAchievementRate() {
        return targetAchievementRate;
    }

    public void setTargetAchievementRate(double targetAchievementRate) {
        this.targetAchievementRate = targetAchievementRate;
    }

    public LiveChickenReceivingSummaryResponse getReceivingSummary() {
        return receivingSummary;
    }

    public void setReceivingSummary(LiveChickenReceivingSummaryResponse receivingSummary) {
        this.receivingSummary = receivingSummary;
    }

    public OrderHourlyMonitoringResponse getHourlyMonitoring() {
        return hourlyMonitoring;
    }

    public void setHourlyMonitoring(OrderHourlyMonitoringResponse hourlyMonitoring) {
        this.hourlyMonitoring = hourlyMonitoring;
    }

    public int getMissingHourlyEntriesCount() {
        return missingHourlyEntriesCount;
    }

    public void setMissingHourlyEntriesCount(int missingHourlyEntriesCount) {
        this.missingHourlyEntriesCount = missingHourlyEntriesCount;
    }

    public OrderDowntimeSummaryResponse getDowntimeSummary() {
        return downtimeSummary;
    }

    public void setDowntimeSummary(OrderDowntimeSummaryResponse downtimeSummary) {
        this.downtimeSummary = downtimeSummary;
    }

    public boolean isHasDailyOutput() {
        return hasDailyOutput;
    }

    public void setHasDailyOutput(boolean hasDailyOutput) {
        this.hasDailyOutput = hasDailyOutput;
    }

    public ProductionOutputResponse getDailyOutput() {
        return dailyOutput;
    }

    public void setDailyOutput(ProductionOutputResponse dailyOutput) {
        this.dailyOutput = dailyOutput;
    }

    public ProductionOrderStatus getSubmissionStatus() {
        return submissionStatus;
    }

    public void setSubmissionStatus(ProductionOrderStatus submissionStatus) {
        this.submissionStatus = submissionStatus;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public boolean isReturnedForCorrection() {
        return returnedForCorrection;
    }

    public void setReturnedForCorrection(boolean returnedForCorrection) {
        this.returnedForCorrection = returnedForCorrection;
    }

    public String getLatestReturnComments() {
        return latestReturnComments;
    }

    public void setLatestReturnComments(String latestReturnComments) {
        this.latestReturnComments = latestReturnComments;
    }

    public boolean isCanSubmit() {
        return canSubmit;
    }

    public void setCanSubmit(boolean canSubmit) {
        this.canSubmit = canSubmit;
    }
}
