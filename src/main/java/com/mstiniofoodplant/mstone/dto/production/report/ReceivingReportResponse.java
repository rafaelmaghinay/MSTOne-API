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
    private BigDecimal totalDoaWeightKg;
    private int totalAcceptedHeads;
    private int totalActualDaa;
    private BigDecimal totalDaaWeightKg;
    private int totalSmallUnhangedHeads;
    private BigDecimal totalSmallUnhangedWeightKg;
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
        private String broilerAddress;
        private String plateNumber;
        private String tripNumber;
        private Integer headsWithdrawnFromBroiler;
        private Integer birdsPerCoop;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime feedsWithdrawalTime;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime baviDepartureTime;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime farmArrivalTime;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime loadingStartTime;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime loadingEndTime;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime farmDepartureTime;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime baviArrivalTime;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime weighingTime;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime hangingTime;
        private Integer numberOfHarvesters;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime arrivalTime;
        private int deliveredHeads;
        private int actualDoa;
        private BigDecimal doaWeightKg;
        private int doaAllowanceHeads;
        private boolean doaExceeded;
        private int acceptedHeads;
        private int actualDaa;
        private BigDecimal daaWeightKg;
        private int daaAllowanceHeads;
        private boolean daaExceeded;
        private int smallUnhangedHeads;
        private BigDecimal smallUnhangedWeightKg;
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
        public String getBroilerAddress() { return broilerAddress; }
        public void setBroilerAddress(String broilerAddress) { this.broilerAddress = broilerAddress; }
        public String getPlateNumber() { return plateNumber; }
        public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }
        public String getTripNumber() { return tripNumber; }
        public void setTripNumber(String tripNumber) { this.tripNumber = tripNumber; }
        public Integer getHeadsWithdrawnFromBroiler() { return headsWithdrawnFromBroiler; }
        public void setHeadsWithdrawnFromBroiler(Integer headsWithdrawnFromBroiler) { this.headsWithdrawnFromBroiler = headsWithdrawnFromBroiler; }
        public Integer getBirdsPerCoop() { return birdsPerCoop; }
        public void setBirdsPerCoop(Integer birdsPerCoop) { this.birdsPerCoop = birdsPerCoop; }
        public LocalDateTime getFeedsWithdrawalTime() { return feedsWithdrawalTime; }
        public void setFeedsWithdrawalTime(LocalDateTime feedsWithdrawalTime) { this.feedsWithdrawalTime = feedsWithdrawalTime; }
        public LocalDateTime getBaviDepartureTime() { return baviDepartureTime; }
        public void setBaviDepartureTime(LocalDateTime baviDepartureTime) { this.baviDepartureTime = baviDepartureTime; }
        public LocalDateTime getFarmArrivalTime() { return farmArrivalTime; }
        public void setFarmArrivalTime(LocalDateTime farmArrivalTime) { this.farmArrivalTime = farmArrivalTime; }
        public LocalDateTime getLoadingStartTime() { return loadingStartTime; }
        public void setLoadingStartTime(LocalDateTime loadingStartTime) { this.loadingStartTime = loadingStartTime; }
        public LocalDateTime getLoadingEndTime() { return loadingEndTime; }
        public void setLoadingEndTime(LocalDateTime loadingEndTime) { this.loadingEndTime = loadingEndTime; }
        public LocalDateTime getFarmDepartureTime() { return farmDepartureTime; }
        public void setFarmDepartureTime(LocalDateTime farmDepartureTime) { this.farmDepartureTime = farmDepartureTime; }
        public LocalDateTime getBaviArrivalTime() { return baviArrivalTime; }
        public void setBaviArrivalTime(LocalDateTime baviArrivalTime) { this.baviArrivalTime = baviArrivalTime; }
        public LocalDateTime getWeighingTime() { return weighingTime; }
        public void setWeighingTime(LocalDateTime weighingTime) { this.weighingTime = weighingTime; }
        public LocalDateTime getHangingTime() { return hangingTime; }
        public void setHangingTime(LocalDateTime hangingTime) { this.hangingTime = hangingTime; }
        public Integer getNumberOfHarvesters() { return numberOfHarvesters; }
        public void setNumberOfHarvesters(Integer numberOfHarvesters) { this.numberOfHarvesters = numberOfHarvesters; }
        public LocalDateTime getArrivalTime() { return arrivalTime; }
        public void setArrivalTime(LocalDateTime arrivalTime) { this.arrivalTime = arrivalTime; }
        public int getDeliveredHeads() { return deliveredHeads; }
        public void setDeliveredHeads(int deliveredHeads) { this.deliveredHeads = deliveredHeads; }
        public int getActualDoa() { return actualDoa; }
        public void setActualDoa(int actualDoa) { this.actualDoa = actualDoa; }
        public BigDecimal getDoaWeightKg() { return doaWeightKg; }
        public void setDoaWeightKg(BigDecimal doaWeightKg) { this.doaWeightKg = doaWeightKg; }
        public int getDoaAllowanceHeads() { return doaAllowanceHeads; }
        public void setDoaAllowanceHeads(int doaAllowanceHeads) { this.doaAllowanceHeads = doaAllowanceHeads; }
        public boolean isDoaExceeded() { return doaExceeded; }
        public void setDoaExceeded(boolean doaExceeded) { this.doaExceeded = doaExceeded; }
        public int getAcceptedHeads() { return acceptedHeads; }
        public void setAcceptedHeads(int acceptedHeads) { this.acceptedHeads = acceptedHeads; }
        public int getActualDaa() { return actualDaa; }
        public void setActualDaa(int actualDaa) { this.actualDaa = actualDaa; }
        public BigDecimal getDaaWeightKg() { return daaWeightKg; }
        public void setDaaWeightKg(BigDecimal daaWeightKg) { this.daaWeightKg = daaWeightKg; }
        public int getDaaAllowanceHeads() { return daaAllowanceHeads; }
        public void setDaaAllowanceHeads(int daaAllowanceHeads) { this.daaAllowanceHeads = daaAllowanceHeads; }
        public boolean isDaaExceeded() { return daaExceeded; }
        public void setDaaExceeded(boolean daaExceeded) { this.daaExceeded = daaExceeded; }
        public int getSmallUnhangedHeads() { return smallUnhangedHeads; }
        public void setSmallUnhangedHeads(int smallUnhangedHeads) { this.smallUnhangedHeads = smallUnhangedHeads; }
        public BigDecimal getSmallUnhangedWeightKg() { return smallUnhangedWeightKg; }
        public void setSmallUnhangedWeightKg(BigDecimal smallUnhangedWeightKg) { this.smallUnhangedWeightKg = smallUnhangedWeightKg; }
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
    public BigDecimal getTotalDoaWeightKg() { return totalDoaWeightKg; }
    public void setTotalDoaWeightKg(BigDecimal totalDoaWeightKg) { this.totalDoaWeightKg = totalDoaWeightKg; }
    public int getTotalAcceptedHeads() { return totalAcceptedHeads; }
    public void setTotalAcceptedHeads(int totalAcceptedHeads) { this.totalAcceptedHeads = totalAcceptedHeads; }
    public int getTotalActualDaa() { return totalActualDaa; }
    public void setTotalActualDaa(int totalActualDaa) { this.totalActualDaa = totalActualDaa; }
    public BigDecimal getTotalDaaWeightKg() { return totalDaaWeightKg; }
    public void setTotalDaaWeightKg(BigDecimal totalDaaWeightKg) { this.totalDaaWeightKg = totalDaaWeightKg; }
    public int getTotalSmallUnhangedHeads() { return totalSmallUnhangedHeads; }
    public void setTotalSmallUnhangedHeads(int totalSmallUnhangedHeads) { this.totalSmallUnhangedHeads = totalSmallUnhangedHeads; }
    public BigDecimal getTotalSmallUnhangedWeightKg() { return totalSmallUnhangedWeightKg; }
    public void setTotalSmallUnhangedWeightKg(BigDecimal totalSmallUnhangedWeightKg) { this.totalSmallUnhangedWeightKg = totalSmallUnhangedWeightKg; }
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
