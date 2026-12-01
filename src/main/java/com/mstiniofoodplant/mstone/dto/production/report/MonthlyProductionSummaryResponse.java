package com.mstiniofoodplant.mstone.dto.production.report;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MonthlyProductionSummaryResponse {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private int totalMonths;
    private int totalProductionDays;
    private int totalOrders;
    private int totalTargetHeads;
    private int totalProcessedHeads;
    private double overallTargetAchievementRate;
    private BigDecimal totalLiveWeightProcessedKg;
    private BigDecimal totalDressedWeightKg;
    private BigDecimal overallDressingYieldPercent;
    private BigDecimal overallSaleableProductYieldPercent;
    private int totalDowntimeMinutes;

    private List<MonthlyRow> rows = new ArrayList<>();

    public MonthlyProductionSummaryResponse() {
    }

    public static class MonthlyRow {
        private String month; // YYYY-MM
        private int productionDays;
        private int totalOrders;
        private int validatedOrClosedOrders;
        private int targetHeads;
        private int processedHeads;
        private double targetAchievementRate;
        private int deliveredHeads;
        private int doaHeads;
        private double doaRatePercent;
        private int daaHeads;
        private double daaRatePercent;
        private BigDecimal liveWeightProcessedKg;
        private BigDecimal dressedWeightKg;
        private BigDecimal dressingYieldPercent;
        private BigDecimal saleableProductYieldPercent;
        private int regularWholeHeads;
        private int fcbHeads;
        private double fcbRatePercent;
        private int fccHeads;
        private double fccRatePercent;
        private int fullyCondemnedHeads;
        private double condemnationRatePercent;
        private int downtimeIncidents;
        private int downtimeMinutes;

        public MonthlyRow() {
        }

        public String getMonth() { return month; }
        public void setMonth(String month) { this.month = month; }
        public int getProductionDays() { return productionDays; }
        public void setProductionDays(int productionDays) { this.productionDays = productionDays; }
        public int getTotalOrders() { return totalOrders; }
        public void setTotalOrders(int totalOrders) { this.totalOrders = totalOrders; }
        public int getValidatedOrClosedOrders() { return validatedOrClosedOrders; }
        public void setValidatedOrClosedOrders(int validatedOrClosedOrders) { this.validatedOrClosedOrders = validatedOrClosedOrders; }
        public int getTargetHeads() { return targetHeads; }
        public void setTargetHeads(int targetHeads) { this.targetHeads = targetHeads; }
        public int getProcessedHeads() { return processedHeads; }
        public void setProcessedHeads(int processedHeads) { this.processedHeads = processedHeads; }
        public double getTargetAchievementRate() { return targetAchievementRate; }
        public void setTargetAchievementRate(double targetAchievementRate) { this.targetAchievementRate = targetAchievementRate; }
        public int getDeliveredHeads() { return deliveredHeads; }
        public void setDeliveredHeads(int deliveredHeads) { this.deliveredHeads = deliveredHeads; }
        public int getDoaHeads() { return doaHeads; }
        public void setDoaHeads(int doaHeads) { this.doaHeads = doaHeads; }
        public double getDoaRatePercent() { return doaRatePercent; }
        public void setDoaRatePercent(double doaRatePercent) { this.doaRatePercent = doaRatePercent; }
        public int getDaaHeads() { return daaHeads; }
        public void setDaaHeads(int daaHeads) { this.daaHeads = daaHeads; }
        public double getDaaRatePercent() { return daaRatePercent; }
        public void setDaaRatePercent(double daaRatePercent) { this.daaRatePercent = daaRatePercent; }
        public BigDecimal getLiveWeightProcessedKg() { return liveWeightProcessedKg; }
        public void setLiveWeightProcessedKg(BigDecimal liveWeightProcessedKg) { this.liveWeightProcessedKg = liveWeightProcessedKg; }
        public BigDecimal getDressedWeightKg() { return dressedWeightKg; }
        public void setDressedWeightKg(BigDecimal dressedWeightKg) { this.dressedWeightKg = dressedWeightKg; }
        public BigDecimal getDressingYieldPercent() { return dressingYieldPercent; }
        public void setDressingYieldPercent(BigDecimal dressingYieldPercent) { this.dressingYieldPercent = dressingYieldPercent; }
        public BigDecimal getSaleableProductYieldPercent() { return saleableProductYieldPercent; }
        public void setSaleableProductYieldPercent(BigDecimal saleableProductYieldPercent) { this.saleableProductYieldPercent = saleableProductYieldPercent; }
        public int getRegularWholeHeads() { return regularWholeHeads; }
        public void setRegularWholeHeads(int regularWholeHeads) { this.regularWholeHeads = regularWholeHeads; }
        public int getFcbHeads() { return fcbHeads; }
        public void setFcbHeads(int fcbHeads) { this.fcbHeads = fcbHeads; }
        public double getFcbRatePercent() { return fcbRatePercent; }
        public void setFcbRatePercent(double fcbRatePercent) { this.fcbRatePercent = fcbRatePercent; }
        public int getFccHeads() { return fccHeads; }
        public void setFccHeads(int fccHeads) { this.fccHeads = fccHeads; }
        public double getFccRatePercent() { return fccRatePercent; }
        public void setFccRatePercent(double fccRatePercent) { this.fccRatePercent = fccRatePercent; }
        public int getFullyCondemnedHeads() { return fullyCondemnedHeads; }
        public void setFullyCondemnedHeads(int fullyCondemnedHeads) { this.fullyCondemnedHeads = fullyCondemnedHeads; }
        public double getCondemnationRatePercent() { return condemnationRatePercent; }
        public void setCondemnationRatePercent(double condemnationRatePercent) { this.condemnationRatePercent = condemnationRatePercent; }
        public int getDowntimeIncidents() { return downtimeIncidents; }
        public void setDowntimeIncidents(int downtimeIncidents) { this.downtimeIncidents = downtimeIncidents; }
        public int getDowntimeMinutes() { return downtimeMinutes; }
        public void setDowntimeMinutes(int downtimeMinutes) { this.downtimeMinutes = downtimeMinutes; }
    }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public int getTotalMonths() { return totalMonths; }
    public void setTotalMonths(int totalMonths) { this.totalMonths = totalMonths; }
    public int getTotalProductionDays() { return totalProductionDays; }
    public void setTotalProductionDays(int totalProductionDays) { this.totalProductionDays = totalProductionDays; }
    public int getTotalOrders() { return totalOrders; }
    public void setTotalOrders(int totalOrders) { this.totalOrders = totalOrders; }
    public int getTotalTargetHeads() { return totalTargetHeads; }
    public void setTotalTargetHeads(int totalTargetHeads) { this.totalTargetHeads = totalTargetHeads; }
    public int getTotalProcessedHeads() { return totalProcessedHeads; }
    public void setTotalProcessedHeads(int totalProcessedHeads) { this.totalProcessedHeads = totalProcessedHeads; }
    public double getOverallTargetAchievementRate() { return overallTargetAchievementRate; }
    public void setOverallTargetAchievementRate(double overallTargetAchievementRate) { this.overallTargetAchievementRate = overallTargetAchievementRate; }
    public BigDecimal getTotalLiveWeightProcessedKg() { return totalLiveWeightProcessedKg; }
    public void setTotalLiveWeightProcessedKg(BigDecimal totalLiveWeightProcessedKg) { this.totalLiveWeightProcessedKg = totalLiveWeightProcessedKg; }
    public BigDecimal getTotalDressedWeightKg() { return totalDressedWeightKg; }
    public void setTotalDressedWeightKg(BigDecimal totalDressedWeightKg) { this.totalDressedWeightKg = totalDressedWeightKg; }
    public BigDecimal getOverallDressingYieldPercent() { return overallDressingYieldPercent; }
    public void setOverallDressingYieldPercent(BigDecimal overallDressingYieldPercent) { this.overallDressingYieldPercent = overallDressingYieldPercent; }
    public BigDecimal getOverallSaleableProductYieldPercent() { return overallSaleableProductYieldPercent; }
    public void setOverallSaleableProductYieldPercent(BigDecimal overallSaleableProductYieldPercent) { this.overallSaleableProductYieldPercent = overallSaleableProductYieldPercent; }
    public int getTotalDowntimeMinutes() { return totalDowntimeMinutes; }
    public void setTotalDowntimeMinutes(int totalDowntimeMinutes) { this.totalDowntimeMinutes = totalDowntimeMinutes; }
    public List<MonthlyRow> getRows() { return rows; }
    public void setRows(List<MonthlyRow> rows) { this.rows = rows; }
}
