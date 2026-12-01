package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ExecutiveDashboardResponse {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private int totalProductionDays;
    private int totalOrders;
    private int validatedOrClosedOrdersCount;

    // Headline KPIs
    private int totalTargetHeads;
    private int totalProcessedHeads;
    private double overallTargetAchievementRate;

    private BigDecimal totalLiveWeightProcessedKg;
    private BigDecimal totalDressedWeightKg;
    private BigDecimal totalSaleableWeightKg;
    private BigDecimal averageDressingYieldPercent;
    private BigDecimal averageSaleableProductYieldPercent;

    // Downtime KPIs
    private int totalDowntimeIncidents;
    private int totalDowntimeMinutes;
    private String totalDowntimeFormatted;
    private double averageDailyDowntimeMinutes;

    // QA Performance KPIs
    private int totalRegularWholeHeads;
    private int totalFcbHeads;
    private double overallFcbRatePercent;
    private int fcbExceededOrdersCount;

    private int totalFccHeads;
    private double overallFccRatePercent;
    private int fccExceededOrdersCount;
    private BigDecimal totalFccRecoveredWeightKg;
    private BigDecimal totalFccCondemnedWeightKg;

    private int totalFullyCondemnedHeads;
    private BigDecimal totalFullyCondemnedWeightKg;
    private double overallCondemnationRatePercent;

    // Receiving / Mortality KPIs
    private int totalTrucksReceived;
    private int totalDeliveredHeads;
    private int totalDoaHeads;
    private double overallDoaRatePercent;
    private int totalDaaHeads;
    private double overallDaaRatePercent;

    // Trends & Breakdowns
    private List<ExecutiveDailyTrendDto> dailyTrends = new ArrayList<>();
    private List<DowntimeCategorySummaryDto> downtimeByCategory = new ArrayList<>();
    private List<QaDefectFrequencyDto> topDefectReasons = new ArrayList<>();

    public ExecutiveDashboardResponse() {
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public int getTotalProductionDays() {
        return totalProductionDays;
    }

    public void setTotalProductionDays(int totalProductionDays) {
        this.totalProductionDays = totalProductionDays;
    }

    public int getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(int totalOrders) {
        this.totalOrders = totalOrders;
    }

    public int getValidatedOrClosedOrdersCount() {
        return validatedOrClosedOrdersCount;
    }

    public void setValidatedOrClosedOrdersCount(int validatedOrClosedOrdersCount) {
        this.validatedOrClosedOrdersCount = validatedOrClosedOrdersCount;
    }

    public int getTotalTargetHeads() {
        return totalTargetHeads;
    }

    public void setTotalTargetHeads(int totalTargetHeads) {
        this.totalTargetHeads = totalTargetHeads;
    }

    public int getTotalProcessedHeads() {
        return totalProcessedHeads;
    }

    public void setTotalProcessedHeads(int totalProcessedHeads) {
        this.totalProcessedHeads = totalProcessedHeads;
    }

    public double getOverallTargetAchievementRate() {
        return overallTargetAchievementRate;
    }

    public void setOverallTargetAchievementRate(double overallTargetAchievementRate) {
        this.overallTargetAchievementRate = overallTargetAchievementRate;
    }

    public BigDecimal getTotalLiveWeightProcessedKg() {
        return totalLiveWeightProcessedKg;
    }

    public void setTotalLiveWeightProcessedKg(BigDecimal totalLiveWeightProcessedKg) {
        this.totalLiveWeightProcessedKg = totalLiveWeightProcessedKg;
    }

    public BigDecimal getTotalDressedWeightKg() {
        return totalDressedWeightKg;
    }

    public void setTotalDressedWeightKg(BigDecimal totalDressedWeightKg) {
        this.totalDressedWeightKg = totalDressedWeightKg;
    }

    public BigDecimal getTotalSaleableWeightKg() {
        return totalSaleableWeightKg;
    }

    public void setTotalSaleableWeightKg(BigDecimal totalSaleableWeightKg) {
        this.totalSaleableWeightKg = totalSaleableWeightKg;
    }

    public BigDecimal getAverageDressingYieldPercent() {
        return averageDressingYieldPercent;
    }

    public void setAverageDressingYieldPercent(BigDecimal averageDressingYieldPercent) {
        this.averageDressingYieldPercent = averageDressingYieldPercent;
    }

    public BigDecimal getAverageSaleableProductYieldPercent() {
        return averageSaleableProductYieldPercent;
    }

    public void setAverageSaleableProductYieldPercent(BigDecimal averageSaleableProductYieldPercent) {
        this.averageSaleableProductYieldPercent = averageSaleableProductYieldPercent;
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

    public double getAverageDailyDowntimeMinutes() {
        return averageDailyDowntimeMinutes;
    }

    public void setAverageDailyDowntimeMinutes(double averageDailyDowntimeMinutes) {
        this.averageDailyDowntimeMinutes = averageDailyDowntimeMinutes;
    }

    public int getTotalRegularWholeHeads() {
        return totalRegularWholeHeads;
    }

    public void setTotalRegularWholeHeads(int totalRegularWholeHeads) {
        this.totalRegularWholeHeads = totalRegularWholeHeads;
    }

    public int getTotalFcbHeads() {
        return totalFcbHeads;
    }

    public void setTotalFcbHeads(int totalFcbHeads) {
        this.totalFcbHeads = totalFcbHeads;
    }

    public double getOverallFcbRatePercent() {
        return overallFcbRatePercent;
    }

    public void setOverallFcbRatePercent(double overallFcbRatePercent) {
        this.overallFcbRatePercent = overallFcbRatePercent;
    }

    public int getFcbExceededOrdersCount() {
        return fcbExceededOrdersCount;
    }

    public void setFcbExceededOrdersCount(int fcbExceededOrdersCount) {
        this.fcbExceededOrdersCount = fcbExceededOrdersCount;
    }

    public int getTotalFccHeads() {
        return totalFccHeads;
    }

    public void setTotalFccHeads(int totalFccHeads) {
        this.totalFccHeads = totalFccHeads;
    }

    public double getOverallFccRatePercent() {
        return overallFccRatePercent;
    }

    public void setOverallFccRatePercent(double overallFccRatePercent) {
        this.overallFccRatePercent = overallFccRatePercent;
    }

    public int getFccExceededOrdersCount() {
        return fccExceededOrdersCount;
    }

    public void setFccExceededOrdersCount(int fccExceededOrdersCount) {
        this.fccExceededOrdersCount = fccExceededOrdersCount;
    }

    public BigDecimal getTotalFccRecoveredWeightKg() {
        return totalFccRecoveredWeightKg;
    }

    public void setTotalFccRecoveredWeightKg(BigDecimal totalFccRecoveredWeightKg) {
        this.totalFccRecoveredWeightKg = totalFccRecoveredWeightKg;
    }

    public BigDecimal getTotalFccCondemnedWeightKg() {
        return totalFccCondemnedWeightKg;
    }

    public void setTotalFccCondemnedWeightKg(BigDecimal totalFccCondemnedWeightKg) {
        this.totalFccCondemnedWeightKg = totalFccCondemnedWeightKg;
    }

    public int getTotalFullyCondemnedHeads() {
        return totalFullyCondemnedHeads;
    }

    public void setTotalFullyCondemnedHeads(int totalFullyCondemnedHeads) {
        this.totalFullyCondemnedHeads = totalFullyCondemnedHeads;
    }

    public BigDecimal getTotalFullyCondemnedWeightKg() {
        return totalFullyCondemnedWeightKg;
    }

    public void setTotalFullyCondemnedWeightKg(BigDecimal totalFullyCondemnedWeightKg) {
        this.totalFullyCondemnedWeightKg = totalFullyCondemnedWeightKg;
    }

    public double getOverallCondemnationRatePercent() {
        return overallCondemnationRatePercent;
    }

    public void setOverallCondemnationRatePercent(double overallCondemnationRatePercent) {
        this.overallCondemnationRatePercent = overallCondemnationRatePercent;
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

    public int getTotalDoaHeads() {
        return totalDoaHeads;
    }

    public void setTotalDoaHeads(int totalDoaHeads) {
        this.totalDoaHeads = totalDoaHeads;
    }

    public double getOverallDoaRatePercent() {
        return overallDoaRatePercent;
    }

    public void setOverallDoaRatePercent(double overallDoaRatePercent) {
        this.overallDoaRatePercent = overallDoaRatePercent;
    }

    public int getTotalDaaHeads() {
        return totalDaaHeads;
    }

    public void setTotalDaaHeads(int totalDaaHeads) {
        this.totalDaaHeads = totalDaaHeads;
    }

    public double getOverallDaaRatePercent() {
        return overallDaaRatePercent;
    }

    public void setOverallDaaRatePercent(double overallDaaRatePercent) {
        this.overallDaaRatePercent = overallDaaRatePercent;
    }

    public List<ExecutiveDailyTrendDto> getDailyTrends() {
        return dailyTrends;
    }

    public void setDailyTrends(List<ExecutiveDailyTrendDto> dailyTrends) {
        this.dailyTrends = dailyTrends;
    }

    public List<DowntimeCategorySummaryDto> getDowntimeByCategory() {
        return downtimeByCategory;
    }

    public void setDowntimeByCategory(List<DowntimeCategorySummaryDto> downtimeByCategory) {
        this.downtimeByCategory = downtimeByCategory;
    }

    public List<QaDefectFrequencyDto> getTopDefectReasons() {
        return topDefectReasons;
    }

    public void setTopDefectReasons(List<QaDefectFrequencyDto> topDefectReasons) {
        this.topDefectReasons = topDefectReasons;
    }
}
