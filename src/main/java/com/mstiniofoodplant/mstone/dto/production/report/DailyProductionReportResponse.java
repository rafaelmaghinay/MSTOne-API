package com.mstiniofoodplant.mstone.dto.production.report;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DailyProductionReportResponse {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private int totalOrders;
    private int totalTargetHeads;
    private int totalProcessedHeads;
    private double overallTargetAchievementRate;
    private BigDecimal totalLiveWeightProcessedKg;
    private BigDecimal totalDressedWeightKg;
    private BigDecimal overallDressingYieldPercent;
    private BigDecimal overallSaleableProductYieldPercent;
    private int totalRegularWholeHeads;
    private int totalFcbHeads;
    private int totalFccHeads;
    private int totalFullyCondemnedHeads;
    private int totalDowntimeMinutes;

    private List<DailyProductionRow> rows = new ArrayList<>();

    public DailyProductionReportResponse() {
    }

    public static class DailyProductionRow {
        private UUID productionOrderId;
        private String orderNumber;
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate productionDate;
        private String productionLine;
        private ProductionOrderStatus status;
        private String lineLeaderName;
        private String supervisorName;
        private int targetHeads;
        private int processedHeads;
        private double targetAchievementRate;
        private BigDecimal liveWeightProcessedKg;
        private BigDecimal dressedWeightKg;
        private BigDecimal dressingYieldPercent;
        private BigDecimal saleableProductYieldPercent;
        private int regularWholeHeads;
        private int fcbHeads;
        private int fccHeads;
        private int fullyCondemnedHeads;
        private int downtimeMinutes;
        private boolean hasOutputRecord;
        private boolean isReconciled;

        public DailyProductionRow() {
        }

        public UUID getProductionOrderId() { return productionOrderId; }
        public void setProductionOrderId(UUID productionOrderId) { this.productionOrderId = productionOrderId; }
        public String getOrderNumber() { return orderNumber; }
        public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
        public LocalDate getProductionDate() { return productionDate; }
        public void setProductionDate(LocalDate productionDate) { this.productionDate = productionDate; }
        public String getProductionLine() { return productionLine; }
        public void setProductionLine(String productionLine) { this.productionLine = productionLine; }
        public ProductionOrderStatus getStatus() { return status; }
        public void setStatus(ProductionOrderStatus status) { this.status = status; }
        public String getLineLeaderName() { return lineLeaderName; }
        public void setLineLeaderName(String lineLeaderName) { this.lineLeaderName = lineLeaderName; }
        public String getSupervisorName() { return supervisorName; }
        public void setSupervisorName(String supervisorName) { this.supervisorName = supervisorName; }
        public int getTargetHeads() { return targetHeads; }
        public void setTargetHeads(int targetHeads) { this.targetHeads = targetHeads; }
        public int getProcessedHeads() { return processedHeads; }
        public void setProcessedHeads(int processedHeads) { this.processedHeads = processedHeads; }
        public double getTargetAchievementRate() { return targetAchievementRate; }
        public void setTargetAchievementRate(double targetAchievementRate) { this.targetAchievementRate = targetAchievementRate; }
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
        public int getFccHeads() { return fccHeads; }
        public void setFccHeads(int fccHeads) { this.fccHeads = fccHeads; }
        public int getFullyCondemnedHeads() { return fullyCondemnedHeads; }
        public void setFullyCondemnedHeads(int fullyCondemnedHeads) { this.fullyCondemnedHeads = fullyCondemnedHeads; }
        public int getDowntimeMinutes() { return downtimeMinutes; }
        public void setDowntimeMinutes(int downtimeMinutes) { this.downtimeMinutes = downtimeMinutes; }
        public boolean isHasOutputRecord() { return hasOutputRecord; }
        public void setHasOutputRecord(boolean hasOutputRecord) { this.hasOutputRecord = hasOutputRecord; }
        public boolean isReconciled() { return isReconciled; }
        public void setReconciled(boolean reconciled) { isReconciled = reconciled; }
    }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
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
    public int getTotalRegularWholeHeads() { return totalRegularWholeHeads; }
    public void setTotalRegularWholeHeads(int totalRegularWholeHeads) { this.totalRegularWholeHeads = totalRegularWholeHeads; }
    public int getTotalFcbHeads() { return totalFcbHeads; }
    public void setTotalFcbHeads(int totalFcbHeads) { this.totalFcbHeads = totalFcbHeads; }
    public int getTotalFccHeads() { return totalFccHeads; }
    public void setTotalFccHeads(int totalFccHeads) { this.totalFccHeads = totalFccHeads; }
    public int getTotalFullyCondemnedHeads() { return totalFullyCondemnedHeads; }
    public void setTotalFullyCondemnedHeads(int totalFullyCondemnedHeads) { this.totalFullyCondemnedHeads = totalFullyCondemnedHeads; }
    public int getTotalDowntimeMinutes() { return totalDowntimeMinutes; }
    public void setTotalDowntimeMinutes(int totalDowntimeMinutes) { this.totalDowntimeMinutes = totalDowntimeMinutes; }
    public List<DailyProductionRow> getRows() { return rows; }
    public void setRows(List<DailyProductionRow> rows) { this.rows = rows; }
}
