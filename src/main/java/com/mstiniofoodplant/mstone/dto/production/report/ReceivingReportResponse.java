package com.mstiniofoodplant.mstone.dto.production.report;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ReceivingReportResponse {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private int totalTrucks;
    private int totalDeliveredHeads;
    private int totalActualDoa;
    private int totalAcceptedHeads;
    private int totalActualDaa;
    private int totalAvailableHeads;
    private BigDecimal totalNetLiveWeightKg;
    private BigDecimal averageLiveWeightKg;
    private double overallDoaRatePercent;
    private double overallDaaRatePercent;

    private List<ReceivingRow> rows = new ArrayList<>();

    public ReceivingReportResponse() {
    }

    public static class ReceivingRow {
        private UUID receiptId;
        private String receivingNumber;
        private UUID productionOrderId;
        private String orderNumber;
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate productionDate;
        private ProductionOrderStatus orderStatus;
        private String supplierName;
        private String farmOrigin;
        private String plateNumber;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime arrivalTime;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime unloadingStart;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime unloadingEnd;
        private int deliveredHeads;
        private int actualDoa;
        private int doaAllowanceHeads;
        private boolean doaExceeded;
        private int acceptedHeads;
        private int actualDaa;
        private int daaAllowanceHeads;
        private boolean daaExceeded;
        private int availableHeads;
        private BigDecimal netLiveWeightKg;
        private BigDecimal averageLiveWeightKg;
        private String receivedByName;

        public ReceivingRow() {
        }

        public UUID getReceiptId() { return receiptId; }
        public void setReceiptId(UUID receiptId) { this.receiptId = receiptId; }
        public String getReceivingNumber() { return receivingNumber; }
        public void setReceivingNumber(String receivingNumber) { this.receivingNumber = receivingNumber; }
        public UUID getProductionOrderId() { return productionOrderId; }
        public void setProductionOrderId(UUID productionOrderId) { this.productionOrderId = productionOrderId; }
        public String getOrderNumber() { return orderNumber; }
        public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
        public LocalDate getProductionDate() { return productionDate; }
        public void setProductionDate(LocalDate productionDate) { this.productionDate = productionDate; }
        public ProductionOrderStatus getOrderStatus() { return orderStatus; }
        public void setOrderStatus(ProductionOrderStatus orderStatus) { this.orderStatus = orderStatus; }
        public String getSupplierName() { return supplierName; }
        public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
        public String getFarmOrigin() { return farmOrigin; }
        public void setFarmOrigin(String farmOrigin) { this.farmOrigin = farmOrigin; }
        public String getPlateNumber() { return plateNumber; }
        public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }
        public LocalDateTime getArrivalTime() { return arrivalTime; }
        public void setArrivalTime(LocalDateTime arrivalTime) { this.arrivalTime = arrivalTime; }
        public LocalDateTime getUnloadingStart() { return unloadingStart; }
        public void setUnloadingStart(LocalDateTime unloadingStart) { this.unloadingStart = unloadingStart; }
        public LocalDateTime getUnloadingEnd() { return unloadingEnd; }
        public void setUnloadingEnd(LocalDateTime unloadingEnd) { this.unloadingEnd = unloadingEnd; }
        public int getDeliveredHeads() { return deliveredHeads; }
        public void setDeliveredHeads(int deliveredHeads) { this.deliveredHeads = deliveredHeads; }
        public int getActualDoa() { return actualDoa; }
        public void setActualDoa(int actualDoa) { this.actualDoa = actualDoa; }
        public int getDoaAllowanceHeads() { return doaAllowanceHeads; }
        public void setDoaAllowanceHeads(int doaAllowanceHeads) { this.doaAllowanceHeads = doaAllowanceHeads; }
        public boolean isDoaExceeded() { return doaExceeded; }
        public void setDoaExceeded(boolean doaExceeded) { this.doaExceeded = doaExceeded; }
        public int getAcceptedHeads() { return acceptedHeads; }
        public void setAcceptedHeads(int acceptedHeads) { this.acceptedHeads = acceptedHeads; }
        public int getActualDaa() { return actualDaa; }
        public void setActualDaa(int actualDaa) { this.actualDaa = actualDaa; }
        public int getDaaAllowanceHeads() { return daaAllowanceHeads; }
        public void setDaaAllowanceHeads(int daaAllowanceHeads) { this.daaAllowanceHeads = daaAllowanceHeads; }
        public boolean isDaaExceeded() { return daaExceeded; }
        public void setDaaExceeded(boolean daaExceeded) { this.daaExceeded = daaExceeded; }
        public int getAvailableHeads() { return availableHeads; }
        public void setAvailableHeads(int availableHeads) { this.availableHeads = availableHeads; }
        public BigDecimal getNetLiveWeightKg() { return netLiveWeightKg; }
        public void setNetLiveWeightKg(BigDecimal netLiveWeightKg) { this.netLiveWeightKg = netLiveWeightKg; }
        public BigDecimal getAverageLiveWeightKg() { return averageLiveWeightKg; }
        public void setAverageLiveWeightKg(BigDecimal averageLiveWeightKg) { this.averageLiveWeightKg = averageLiveWeightKg; }
        public String getReceivedByName() { return receivedByName; }
        public void setReceivedByName(String receivedByName) { this.receivedByName = receivedByName; }
    }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public int getTotalTrucks() { return totalTrucks; }
    public void setTotalTrucks(int totalTrucks) { this.totalTrucks = totalTrucks; }
    public int getTotalDeliveredHeads() { return totalDeliveredHeads; }
    public void setTotalDeliveredHeads(int totalDeliveredHeads) { this.totalDeliveredHeads = totalDeliveredHeads; }
    public int getTotalActualDoa() { return totalActualDoa; }
    public void setTotalActualDoa(int totalActualDoa) { this.totalActualDoa = totalActualDoa; }
    public int getTotalAcceptedHeads() { return totalAcceptedHeads; }
    public void setTotalAcceptedHeads(int totalAcceptedHeads) { this.totalAcceptedHeads = totalAcceptedHeads; }
    public int getTotalActualDaa() { return totalActualDaa; }
    public void setTotalActualDaa(int totalActualDaa) { this.totalActualDaa = totalActualDaa; }
    public int getTotalAvailableHeads() { return totalAvailableHeads; }
    public void setTotalAvailableHeads(int totalAvailableHeads) { this.totalAvailableHeads = totalAvailableHeads; }
    public BigDecimal getTotalNetLiveWeightKg() { return totalNetLiveWeightKg; }
    public void setTotalNetLiveWeightKg(BigDecimal totalNetLiveWeightKg) { this.totalNetLiveWeightKg = totalNetLiveWeightKg; }
    public BigDecimal getAverageLiveWeightKg() { return averageLiveWeightKg; }
    public void setAverageLiveWeightKg(BigDecimal averageLiveWeightKg) { this.averageLiveWeightKg = averageLiveWeightKg; }
    public double getOverallDoaRatePercent() { return overallDoaRatePercent; }
    public void setOverallDoaRatePercent(double overallDoaRatePercent) { this.overallDoaRatePercent = overallDoaRatePercent; }
    public double getOverallDaaRatePercent() { return overallDaaRatePercent; }
    public void setOverallDaaRatePercent(double overallDaaRatePercent) { this.overallDaaRatePercent = overallDaaRatePercent; }
    public List<ReceivingRow> getRows() { return rows; }
    public void setRows(List<ReceivingRow> rows) { this.rows = rows; }
}
