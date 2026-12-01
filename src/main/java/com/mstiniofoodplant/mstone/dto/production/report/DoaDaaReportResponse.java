package com.mstiniofoodplant.mstone.dto.production.report;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DoaDaaReportResponse {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private int totalTrucks;
    private int totalDeliveredHeads;
    private int totalActualDoa;
    private int totalDoaAllowanceHeads;
    private double overallDoaRatePercent;
    private int doaExceededTrucksCount;

    private int totalAcceptedHeads;
    private int totalActualDaa;
    private int totalDaaAllowanceHeads;
    private double overallDaaRatePercent;
    private int daaExceededTrucksCount;

    private List<SupplierMortalitySummary> supplierSummaries = new ArrayList<>();
    private List<TruckMortalityRow> truckRows = new ArrayList<>();

    public DoaDaaReportResponse() {
    }

    public static class SupplierMortalitySummary {
        private String supplierName;
        private int truckCount;
        private int totalDeliveredHeads;
        private int totalActualDoa;
        private int totalDoaAllowanceHeads;
        private double doaRatePercent;
        private int doaExceededTrucks;
        private int totalAcceptedHeads;
        private int totalActualDaa;
        private int totalDaaAllowanceHeads;
        private double daaRatePercent;
        private int daaExceededTrucks;

        public SupplierMortalitySummary() {
        }

        public String getSupplierName() { return supplierName; }
        public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
        public int getTruckCount() { return truckCount; }
        public void setTruckCount(int truckCount) { this.truckCount = truckCount; }
        public int getTotalDeliveredHeads() { return totalDeliveredHeads; }
        public void setTotalDeliveredHeads(int totalDeliveredHeads) { this.totalDeliveredHeads = totalDeliveredHeads; }
        public int getTotalActualDoa() { return totalActualDoa; }
        public void setTotalActualDoa(int totalActualDoa) { this.totalActualDoa = totalActualDoa; }
        public int getTotalDoaAllowanceHeads() { return totalDoaAllowanceHeads; }
        public void setTotalDoaAllowanceHeads(int totalDoaAllowanceHeads) { this.totalDoaAllowanceHeads = totalDoaAllowanceHeads; }
        public double getDoaRatePercent() { return doaRatePercent; }
        public void setDoaRatePercent(double doaRatePercent) { this.doaRatePercent = doaRatePercent; }
        public int getDoaExceededTrucks() { return doaExceededTrucks; }
        public void setDoaExceededTrucks(int doaExceededTrucks) { this.doaExceededTrucks = doaExceededTrucks; }
        public int getTotalAcceptedHeads() { return totalAcceptedHeads; }
        public void setTotalAcceptedHeads(int totalAcceptedHeads) { this.totalAcceptedHeads = totalAcceptedHeads; }
        public int getTotalActualDaa() { return totalActualDaa; }
        public void setTotalActualDaa(int totalActualDaa) { this.totalActualDaa = totalActualDaa; }
        public int getTotalDaaAllowanceHeads() { return totalDaaAllowanceHeads; }
        public void setTotalDaaAllowanceHeads(int totalDaaAllowanceHeads) { this.totalDaaAllowanceHeads = totalDaaAllowanceHeads; }
        public double getDaaRatePercent() { return daaRatePercent; }
        public void setDaaRatePercent(double daaRatePercent) { this.daaRatePercent = daaRatePercent; }
        public int getDaaExceededTrucks() { return daaExceededTrucks; }
        public void setDaaExceededTrucks(int daaExceededTrucks) { this.daaExceededTrucks = daaExceededTrucks; }
    }

    public static class TruckMortalityRow {
        private UUID receiptId;
        private String receivingNumber;
        private String orderNumber;
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate productionDate;
        private String supplierName;
        private String farmOrigin;
        private String plateNumber;
        private int deliveredHeads;
        private BigDecimal doaAllowanceRate;
        private int doaAllowanceHeads;
        private int actualDoa;
        private int doaVariance;
        private double doaRatePercent;
        private boolean doaExceeded;
        private int acceptedHeads;
        private BigDecimal daaAllowanceRate;
        private int daaAllowanceHeads;
        private int actualDaa;
        private int daaVariance;
        private double daaRatePercent;
        private boolean daaExceeded;
        private int availableHeads;

        public TruckMortalityRow() {
        }

        public UUID getReceiptId() { return receiptId; }
        public void setReceiptId(UUID receiptId) { this.receiptId = receiptId; }
        public String getReceivingNumber() { return receivingNumber; }
        public void setReceivingNumber(String receivingNumber) { this.receivingNumber = receivingNumber; }
        public String getOrderNumber() { return orderNumber; }
        public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
        public LocalDate getProductionDate() { return productionDate; }
        public void setProductionDate(LocalDate productionDate) { this.productionDate = productionDate; }
        public String getSupplierName() { return supplierName; }
        public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
        public String getFarmOrigin() { return farmOrigin; }
        public void setFarmOrigin(String farmOrigin) { this.farmOrigin = farmOrigin; }
        public String getPlateNumber() { return plateNumber; }
        public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }
        public int getDeliveredHeads() { return deliveredHeads; }
        public void setDeliveredHeads(int deliveredHeads) { this.deliveredHeads = deliveredHeads; }
        public BigDecimal getDoaAllowanceRate() { return doaAllowanceRate; }
        public void setDoaAllowanceRate(BigDecimal doaAllowanceRate) { this.doaAllowanceRate = doaAllowanceRate; }
        public int getDoaAllowanceHeads() { return doaAllowanceHeads; }
        public void setDoaAllowanceHeads(int doaAllowanceHeads) { this.doaAllowanceHeads = doaAllowanceHeads; }
        public int getActualDoa() { return actualDoa; }
        public void setActualDoa(int actualDoa) { this.actualDoa = actualDoa; }
        public int getDoaVariance() { return doaVariance; }
        public void setDoaVariance(int doaVariance) { this.doaVariance = doaVariance; }
        public double getDoaRatePercent() { return doaRatePercent; }
        public void setDoaRatePercent(double doaRatePercent) { this.doaRatePercent = doaRatePercent; }
        public boolean isDoaExceeded() { return doaExceeded; }
        public void setDoaExceeded(boolean doaExceeded) { this.doaExceeded = doaExceeded; }
        public int getAcceptedHeads() { return acceptedHeads; }
        public void setAcceptedHeads(int acceptedHeads) { this.acceptedHeads = acceptedHeads; }
        public BigDecimal getDaaAllowanceRate() { return daaAllowanceRate; }
        public void setDaaAllowanceRate(BigDecimal daaAllowanceRate) { this.daaAllowanceRate = daaAllowanceRate; }
        public int getDaaAllowanceHeads() { return daaAllowanceHeads; }
        public void setDaaAllowanceHeads(int daaAllowanceHeads) { this.daaAllowanceHeads = daaAllowanceHeads; }
        public int getActualDaa() { return actualDaa; }
        public void setActualDaa(int actualDaa) { this.actualDaa = actualDaa; }
        public int getDaaVariance() { return daaVariance; }
        public void setDaaVariance(int daaVariance) { this.daaVariance = daaVariance; }
        public double getDaaRatePercent() { return daaRatePercent; }
        public void setDaaRatePercent(double daaRatePercent) { this.daaRatePercent = daaRatePercent; }
        public boolean isDaaExceeded() { return daaExceeded; }
        public void setDaaExceeded(boolean daaExceeded) { this.daaExceeded = daaExceeded; }
        public int getAvailableHeads() { return availableHeads; }
        public void setAvailableHeads(int availableHeads) { this.availableHeads = availableHeads; }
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
    public int getTotalDoaAllowanceHeads() { return totalDoaAllowanceHeads; }
    public void setTotalDoaAllowanceHeads(int totalDoaAllowanceHeads) { this.totalDoaAllowanceHeads = totalDoaAllowanceHeads; }
    public double getOverallDoaRatePercent() { return overallDoaRatePercent; }
    public void setOverallDoaRatePercent(double overallDoaRatePercent) { this.overallDoaRatePercent = overallDoaRatePercent; }
    public int getDoaExceededTrucksCount() { return doaExceededTrucksCount; }
    public void setDoaExceededTrucksCount(int doaExceededTrucksCount) { this.doaExceededTrucksCount = doaExceededTrucksCount; }
    public int getTotalAcceptedHeads() { return totalAcceptedHeads; }
    public void setTotalAcceptedHeads(int totalAcceptedHeads) { this.totalAcceptedHeads = totalAcceptedHeads; }
    public int getTotalActualDaa() { return totalActualDaa; }
    public void setTotalActualDaa(int totalActualDaa) { this.totalActualDaa = totalActualDaa; }
    public int getTotalDaaAllowanceHeads() { return totalDaaAllowanceHeads; }
    public void setTotalDaaAllowanceHeads(int totalDaaAllowanceHeads) { this.totalDaaAllowanceHeads = totalDaaAllowanceHeads; }
    public double getOverallDaaRatePercent() { return overallDaaRatePercent; }
    public void setOverallDaaRatePercent(double overallDaaRatePercent) { this.overallDaaRatePercent = overallDaaRatePercent; }
    public int getDaaExceededTrucksCount() { return daaExceededTrucksCount; }
    public void setDaaExceededTrucksCount(int daaExceededTrucksCount) { this.daaExceededTrucksCount = daaExceededTrucksCount; }
    public List<SupplierMortalitySummary> getSupplierSummaries() { return supplierSummaries; }
    public void setSupplierSummaries(List<SupplierMortalitySummary> supplierSummaries) { this.supplierSummaries = supplierSummaries; }
    public List<TruckMortalityRow> getTruckRows() { return truckRows; }
    public void setTruckRows(List<TruckMortalityRow> truckRows) { this.truckRows = truckRows; }
}
