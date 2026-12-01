package com.mstiniofoodplant.mstone.dto.production.report;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CondemnationRecoveryReportResponse {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private int totalOrders;
    private int totalProcessedHeads;

    private int totalFccHeads;
    private BigDecimal totalFccRecoveredWeightKg;
    private BigDecimal totalFccCondemnedWeightKg;
    private double overallFccRecoveryRatePercent;

    private int totalFullyCondemnedHeads;
    private BigDecimal totalFullyCondemnedWeightKg;
    private double overallCondemnationRatePercent;

    private BigDecimal totalCondemnedWasteWeightKg;

    private List<RecoveredPartSummary> recoveredPartBreakdown = new ArrayList<>();
    private List<CondemnationRecoveryRow> rows = new ArrayList<>();

    public CondemnationRecoveryReportResponse() {
    }

    public static class RecoveredPartSummary {
        private String partName;
        private BigDecimal totalWeightKg;
        private double percentageOfRecoveredWeight;

        public RecoveredPartSummary() {
        }

        public RecoveredPartSummary(String partName, BigDecimal totalWeightKg, double percentageOfRecoveredWeight) {
            this.partName = partName;
            this.totalWeightKg = totalWeightKg;
            this.percentageOfRecoveredWeight = percentageOfRecoveredWeight;
        }

        public String getPartName() { return partName; }
        public void setPartName(String partName) { this.partName = partName; }
        public BigDecimal getTotalWeightKg() { return totalWeightKg; }
        public void setTotalWeightKg(BigDecimal totalWeightKg) { this.totalWeightKg = totalWeightKg; }
        public double getPercentageOfRecoveredWeight() { return percentageOfRecoveredWeight; }
        public void setPercentageOfRecoveredWeight(double percentageOfRecoveredWeight) { this.percentageOfRecoveredWeight = percentageOfRecoveredWeight; }
    }

    public static class CondemnationRecoveryRow {
        private UUID productionOrderId;
        private String orderNumber;
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate productionDate;
        private ProductionOrderStatus status;
        private int processedHeads;
        private int fccHeads;
        private BigDecimal fccRecoveredWeightKg;
        private BigDecimal fccCondemnedWeightKg;
        private double fccRecoveryRatePercent;
        private int fullyCondemnedHeads;
        private BigDecimal fullyCondemnedWeightKg;
        private double condemnationRatePercent;
        private BigDecimal totalWasteWeightKg;

        public CondemnationRecoveryRow() {
        }

        public UUID getProductionOrderId() { return productionOrderId; }
        public void setProductionOrderId(UUID productionOrderId) { this.productionOrderId = productionOrderId; }
        public String getOrderNumber() { return orderNumber; }
        public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
        public LocalDate getProductionDate() { return productionDate; }
        public void setProductionDate(LocalDate productionDate) { this.productionDate = productionDate; }
        public ProductionOrderStatus getStatus() { return status; }
        public void setStatus(ProductionOrderStatus status) { this.status = status; }
        public int getProcessedHeads() { return processedHeads; }
        public void setProcessedHeads(int processedHeads) { this.processedHeads = processedHeads; }
        public int getFccHeads() { return fccHeads; }
        public void setFccHeads(int fccHeads) { this.fccHeads = fccHeads; }
        public BigDecimal getFccRecoveredWeightKg() { return fccRecoveredWeightKg; }
        public void setFccRecoveredWeightKg(BigDecimal fccRecoveredWeightKg) { this.fccRecoveredWeightKg = fccRecoveredWeightKg; }
        public BigDecimal getFccCondemnedWeightKg() { return fccCondemnedWeightKg; }
        public void setFccCondemnedWeightKg(BigDecimal fccCondemnedWeightKg) { this.fccCondemnedWeightKg = fccCondemnedWeightKg; }
        public double getFccRecoveryRatePercent() { return fccRecoveryRatePercent; }
        public void setFccRecoveryRatePercent(double fccRecoveryRatePercent) { this.fccRecoveryRatePercent = fccRecoveryRatePercent; }
        public int getFullyCondemnedHeads() { return fullyCondemnedHeads; }
        public void setFullyCondemnedHeads(int fullyCondemnedHeads) { this.fullyCondemnedHeads = fullyCondemnedHeads; }
        public BigDecimal getFullyCondemnedWeightKg() { return fullyCondemnedWeightKg; }
        public void setFullyCondemnedWeightKg(BigDecimal fullyCondemnedWeightKg) { this.fullyCondemnedWeightKg = fullyCondemnedWeightKg; }
        public double getCondemnationRatePercent() { return condemnationRatePercent; }
        public void setCondemnationRatePercent(double condemnationRatePercent) { this.condemnationRatePercent = condemnationRatePercent; }
        public BigDecimal getTotalWasteWeightKg() { return totalWasteWeightKg; }
        public void setTotalWasteWeightKg(BigDecimal totalWasteWeightKg) { this.totalWasteWeightKg = totalWasteWeightKg; }
    }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public int getTotalOrders() { return totalOrders; }
    public void setTotalOrders(int totalOrders) { this.totalOrders = totalOrders; }
    public int getTotalProcessedHeads() { return totalProcessedHeads; }
    public void setTotalProcessedHeads(int totalProcessedHeads) { this.totalProcessedHeads = totalProcessedHeads; }
    public int getTotalFccHeads() { return totalFccHeads; }
    public void setTotalFccHeads(int totalFccHeads) { this.totalFccHeads = totalFccHeads; }
    public BigDecimal getTotalFccRecoveredWeightKg() { return totalFccRecoveredWeightKg; }
    public void setTotalFccRecoveredWeightKg(BigDecimal totalFccRecoveredWeightKg) { this.totalFccRecoveredWeightKg = totalFccRecoveredWeightKg; }
    public BigDecimal getTotalFccCondemnedWeightKg() { return totalFccCondemnedWeightKg; }
    public void setTotalFccCondemnedWeightKg(BigDecimal totalFccCondemnedWeightKg) { this.totalFccCondemnedWeightKg = totalFccCondemnedWeightKg; }
    public double getOverallFccRecoveryRatePercent() { return overallFccRecoveryRatePercent; }
    public void setOverallFccRecoveryRatePercent(double overallFccRecoveryRatePercent) { this.overallFccRecoveryRatePercent = overallFccRecoveryRatePercent; }
    public int getTotalFullyCondemnedHeads() { return totalFullyCondemnedHeads; }
    public void setTotalFullyCondemnedHeads(int totalFullyCondemnedHeads) { this.totalFullyCondemnedHeads = totalFullyCondemnedHeads; }
    public BigDecimal getTotalFullyCondemnedWeightKg() { return totalFullyCondemnedWeightKg; }
    public void setTotalFullyCondemnedWeightKg(BigDecimal totalFullyCondemnedWeightKg) { this.totalFullyCondemnedWeightKg = totalFullyCondemnedWeightKg; }
    public double getOverallCondemnationRatePercent() { return overallCondemnationRatePercent; }
    public void setOverallCondemnationRatePercent(double overallCondemnationRatePercent) { this.overallCondemnationRatePercent = overallCondemnationRatePercent; }
    public BigDecimal getTotalCondemnedWasteWeightKg() { return totalCondemnedWasteWeightKg; }
    public void setTotalCondemnedWasteWeightKg(BigDecimal totalCondemnedWasteWeightKg) { this.totalCondemnedWasteWeightKg = totalCondemnedWasteWeightKg; }
    public List<RecoveredPartSummary> getRecoveredPartBreakdown() { return recoveredPartBreakdown; }
    public void setRecoveredPartBreakdown(List<RecoveredPartSummary> recoveredPartBreakdown) { this.recoveredPartBreakdown = recoveredPartBreakdown; }
    public List<CondemnationRecoveryRow> getRows() { return rows; }
    public void setRows(List<CondemnationRecoveryRow> rows) { this.rows = rows; }
}
