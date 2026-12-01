package com.mstiniofoodplant.mstone.dto.production.report;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FcbFccAllowanceReportResponse {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private int totalOrders;
    private int totalProcessedHeads;

    private int totalFcbHeads;
    private int totalFcbAllowanceHeads;
    private double overallFcbRatePercent;
    private int fcbExceededOrdersCount;

    private int totalFccHeads;
    private int totalFccAllowanceHeads;
    private double overallFccRatePercent;
    private int fccExceededOrdersCount;

    private List<AllowanceRow> rows = new ArrayList<>();

    public FcbFccAllowanceReportResponse() {
    }

    public static class AllowanceRow {
        private UUID productionOrderId;
        private String orderNumber;
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate productionDate;
        private ProductionOrderStatus status;
        private int processedHeads;

        private BigDecimal fcbAllowanceRate;
        private int fcbAllowanceHeads;
        private int actualFcbHeads;
        private int fcbVarianceHeads;
        private double fcbRatePercent;
        private boolean fcbExceeded;

        private BigDecimal fccAllowanceRate;
        private int fccAllowanceHeads;
        private int actualFccHeads;
        private int fccVarianceHeads;
        private double fccRatePercent;
        private boolean fccExceeded;

        public AllowanceRow() {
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
        public BigDecimal getFcbAllowanceRate() { return fcbAllowanceRate; }
        public void setFcbAllowanceRate(BigDecimal fcbAllowanceRate) { this.fcbAllowanceRate = fcbAllowanceRate; }
        public int getFcbAllowanceHeads() { return fcbAllowanceHeads; }
        public void setFcbAllowanceHeads(int fcbAllowanceHeads) { this.fcbAllowanceHeads = fcbAllowanceHeads; }
        public int getActualFcbHeads() { return actualFcbHeads; }
        public void setActualFcbHeads(int actualFcbHeads) { this.actualFcbHeads = actualFcbHeads; }
        public int getFcbVarianceHeads() { return fcbVarianceHeads; }
        public void setFcbVarianceHeads(int fcbVarianceHeads) { this.fcbVarianceHeads = fcbVarianceHeads; }
        public double getFcbRatePercent() { return fcbRatePercent; }
        public void setFcbRatePercent(double fcbRatePercent) { this.fcbRatePercent = fcbRatePercent; }
        public boolean isFcbExceeded() { return fcbExceeded; }
        public void setFcbExceeded(boolean fcbExceeded) { this.fcbExceeded = fcbExceeded; }
        public BigDecimal getFccAllowanceRate() { return fccAllowanceRate; }
        public void setFccAllowanceRate(BigDecimal fccAllowanceRate) { this.fccAllowanceRate = fccAllowanceRate; }
        public int getFccAllowanceHeads() { return fccAllowanceHeads; }
        public void setFccAllowanceHeads(int fccAllowanceHeads) { this.fccAllowanceHeads = fccAllowanceHeads; }
        public int getActualFccHeads() { return actualFccHeads; }
        public void setActualFccHeads(int actualFccHeads) { this.actualFccHeads = actualFccHeads; }
        public int getFccVarianceHeads() { return fccVarianceHeads; }
        public void setFccVarianceHeads(int fccVarianceHeads) { this.fccVarianceHeads = fccVarianceHeads; }
        public double getFccRatePercent() { return fccRatePercent; }
        public void setFccRatePercent(double fccRatePercent) { this.fccRatePercent = fccRatePercent; }
        public boolean isFccExceeded() { return fccExceeded; }
        public void setFccExceeded(boolean fccExceeded) { this.fccExceeded = fccExceeded; }
    }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public int getTotalOrders() { return totalOrders; }
    public void setTotalOrders(int totalOrders) { this.totalOrders = totalOrders; }
    public int getTotalProcessedHeads() { return totalProcessedHeads; }
    public void setTotalProcessedHeads(int totalProcessedHeads) { this.totalProcessedHeads = totalProcessedHeads; }
    public int getTotalFcbHeads() { return totalFcbHeads; }
    public void setTotalFcbHeads(int totalFcbHeads) { this.totalFcbHeads = totalFcbHeads; }
    public int getTotalFcbAllowanceHeads() { return totalFcbAllowanceHeads; }
    public void setTotalFcbAllowanceHeads(int totalFcbAllowanceHeads) { this.totalFcbAllowanceHeads = totalFcbAllowanceHeads; }
    public double getOverallFcbRatePercent() { return overallFcbRatePercent; }
    public void setOverallFcbRatePercent(double overallFcbRatePercent) { this.overallFcbRatePercent = overallFcbRatePercent; }
    public int getFcbExceededOrdersCount() { return fcbExceededOrdersCount; }
    public void setFcbExceededOrdersCount(int fcbExceededOrdersCount) { this.fcbExceededOrdersCount = fcbExceededOrdersCount; }
    public int getTotalFccHeads() { return totalFccHeads; }
    public void setTotalFccHeads(int totalFccHeads) { this.totalFccHeads = totalFccHeads; }
    public int getTotalFccAllowanceHeads() { return totalFccAllowanceHeads; }
    public void setTotalFccAllowanceHeads(int totalFccAllowanceHeads) { this.totalFccAllowanceHeads = totalFccAllowanceHeads; }
    public double getOverallFccRatePercent() { return overallFccRatePercent; }
    public void setOverallFccRatePercent(double overallFccRatePercent) { this.overallFccRatePercent = overallFccRatePercent; }
    public int getFccExceededOrdersCount() { return fccExceededOrdersCount; }
    public void setFccExceededOrdersCount(int fccExceededOrdersCount) { this.fccExceededOrdersCount = fccExceededOrdersCount; }
    public List<AllowanceRow> getRows() { return rows; }
    public void setRows(List<AllowanceRow> rows) { this.rows = rows; }
}
