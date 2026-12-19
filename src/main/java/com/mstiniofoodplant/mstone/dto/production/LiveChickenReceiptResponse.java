package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mstiniofoodplant.mstone.dto.production.ocr.TallyRowDto;
import com.mstiniofoodplant.mstone.dto.production.ocr.TareRowDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class LiveChickenReceiptResponse {

    private UUID id;
    private String receivingNumber;
    private UUID productionOrderId;
    private String productionOrderNumber;
    private String supplierName;
    private String farmOrigin;
    private String plateNumber;
    private String driverName;

    private String truckSealNumber;
    private String truckingCompany;
    private String helper1;
    private String helper2;
    private Integer totalCoops;
    private Integer birdsPerCoop;
    private Integer broilerAge;
    private String tripNumber;
    private Integer headsWithdrawnFromBroiler;
    private String broilerAddress;
    private String penNumber;
    private String sex;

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

    private Integer deliveredHeads;
    private Integer actualDoa;
    private BigDecimal doaWeightKg;
    private Integer acceptedHeads;
    private Integer actualDaa;
    private BigDecimal daaWeightKg;
    private Integer smallUnhangedHeads;
    private BigDecimal smallUnhangedWeightKg;
    private Integer availableHeads;

    private BigDecimal netLiveWeightKg;
    private BigDecimal averageLiveWeightKg;

    private BigDecimal doaAllowanceRate;
    private Integer doaAllowanceHeads;
    private BigDecimal daaAllowanceRate;
    private Integer daaAllowanceHeads;

    private Boolean doaExceeded;
    private Boolean daaExceeded;

    private Double actualDoaRatePercent;
    private Double actualDaaRatePercent;

    private UUID birdStockReleaseId;

    private Integer actualCoopsCount;
    private BigDecimal grossWeightKg;
    private BigDecimal totalActualCoopsWeightKg;
    private BigDecimal grossNetWeightKg;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime weighingFinishedTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime hangingFinishedTime;

    private List<TallyRowDto> tallyRows = List.of();
    private List<TareRowDto> tareRows = List.of();

    private String remarks;
    private UUID receivedById;
    private String receivedByName;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public LiveChickenReceiptResponse() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getReceivingNumber() {
        return receivingNumber;
    }

    public void setReceivingNumber(String receivingNumber) {
        this.receivingNumber = receivingNumber;
    }

    public UUID getProductionOrderId() {
        return productionOrderId;
    }

    public void setProductionOrderId(UUID productionOrderId) {
        this.productionOrderId = productionOrderId;
    }

    public String getProductionOrderNumber() {
        return productionOrderNumber;
    }

    public void setProductionOrderNumber(String productionOrderNumber) {
        this.productionOrderNumber = productionOrderNumber;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public String getFarmOrigin() {
        return farmOrigin;
    }

    public void setFarmOrigin(String farmOrigin) {
        this.farmOrigin = farmOrigin;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public void setPlateNumber(String plateNumber) {
        this.plateNumber = plateNumber;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public String getTruckSealNumber() {
        return truckSealNumber;
    }

    public void setTruckSealNumber(String truckSealNumber) {
        this.truckSealNumber = truckSealNumber;
    }

    public String getTruckingCompany() {
        return truckingCompany;
    }

    public void setTruckingCompany(String truckingCompany) {
        this.truckingCompany = truckingCompany;
    }

    public String getHelper1() {
        return helper1;
    }

    public void setHelper1(String helper1) {
        this.helper1 = helper1;
    }

    public String getHelper2() {
        return helper2;
    }

    public void setHelper2(String helper2) {
        this.helper2 = helper2;
    }

    public Integer getTotalCoops() {
        return totalCoops;
    }

    public void setTotalCoops(Integer totalCoops) {
        this.totalCoops = totalCoops;
    }

    public Integer getBirdsPerCoop() {
        return birdsPerCoop;
    }

    public void setBirdsPerCoop(Integer birdsPerCoop) {
        this.birdsPerCoop = birdsPerCoop;
    }

    public Integer getBroilerAge() {
        return broilerAge;
    }

    public void setBroilerAge(Integer broilerAge) {
        this.broilerAge = broilerAge;
    }

    public String getTripNumber() {
        return tripNumber;
    }

    public void setTripNumber(String tripNumber) {
        this.tripNumber = tripNumber;
    }

    public Integer getHeadsWithdrawnFromBroiler() {
        return headsWithdrawnFromBroiler;
    }

    public void setHeadsWithdrawnFromBroiler(Integer headsWithdrawnFromBroiler) {
        this.headsWithdrawnFromBroiler = headsWithdrawnFromBroiler;
    }

    public String getBroilerAddress() {
        return broilerAddress;
    }

    public void setBroilerAddress(String broilerAddress) {
        this.broilerAddress = broilerAddress;
    }

    public String getPenNumber() {
        return penNumber;
    }

    public void setPenNumber(String penNumber) {
        this.penNumber = penNumber;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public LocalDateTime getFeedsWithdrawalTime() {
        return feedsWithdrawalTime;
    }

    public void setFeedsWithdrawalTime(LocalDateTime feedsWithdrawalTime) {
        this.feedsWithdrawalTime = feedsWithdrawalTime;
    }

    public LocalDateTime getBaviDepartureTime() {
        return baviDepartureTime;
    }

    public void setBaviDepartureTime(LocalDateTime baviDepartureTime) {
        this.baviDepartureTime = baviDepartureTime;
    }

    public LocalDateTime getFarmArrivalTime() {
        return farmArrivalTime;
    }

    public void setFarmArrivalTime(LocalDateTime farmArrivalTime) {
        this.farmArrivalTime = farmArrivalTime;
    }

    public LocalDateTime getLoadingStartTime() {
        return loadingStartTime;
    }

    public void setLoadingStartTime(LocalDateTime loadingStartTime) {
        this.loadingStartTime = loadingStartTime;
    }

    public LocalDateTime getLoadingEndTime() {
        return loadingEndTime;
    }

    public void setLoadingEndTime(LocalDateTime loadingEndTime) {
        this.loadingEndTime = loadingEndTime;
    }

    public LocalDateTime getFarmDepartureTime() {
        return farmDepartureTime;
    }

    public void setFarmDepartureTime(LocalDateTime farmDepartureTime) {
        this.farmDepartureTime = farmDepartureTime;
    }

    public LocalDateTime getBaviArrivalTime() {
        return baviArrivalTime;
    }

    public void setBaviArrivalTime(LocalDateTime baviArrivalTime) {
        this.baviArrivalTime = baviArrivalTime;
    }

    public LocalDateTime getWeighingTime() {
        return weighingTime;
    }

    public void setWeighingTime(LocalDateTime weighingTime) {
        this.weighingTime = weighingTime;
    }

    public LocalDateTime getHangingTime() {
        return hangingTime;
    }

    public void setHangingTime(LocalDateTime hangingTime) {
        this.hangingTime = hangingTime;
    }

    public Integer getNumberOfHarvesters() {
        return numberOfHarvesters;
    }

    public void setNumberOfHarvesters(Integer numberOfHarvesters) {
        this.numberOfHarvesters = numberOfHarvesters;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(LocalDateTime arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public Integer getDeliveredHeads() {
        return deliveredHeads;
    }

    public void setDeliveredHeads(Integer deliveredHeads) {
        this.deliveredHeads = deliveredHeads;
    }

    public Integer getActualDoa() {
        return actualDoa;
    }

    public void setActualDoa(Integer actualDoa) {
        this.actualDoa = actualDoa;
    }

    public BigDecimal getDoaWeightKg() {
        return doaWeightKg;
    }

    public void setDoaWeightKg(BigDecimal doaWeightKg) {
        this.doaWeightKg = doaWeightKg;
    }

    public Integer getAcceptedHeads() {
        return acceptedHeads;
    }

    public void setAcceptedHeads(Integer acceptedHeads) {
        this.acceptedHeads = acceptedHeads;
    }

    public Integer getActualDaa() {
        return actualDaa;
    }

    public void setActualDaa(Integer actualDaa) {
        this.actualDaa = actualDaa;
    }

    public BigDecimal getDaaWeightKg() {
        return daaWeightKg;
    }

    public void setDaaWeightKg(BigDecimal daaWeightKg) {
        this.daaWeightKg = daaWeightKg;
    }

    public Integer getSmallUnhangedHeads() {
        return smallUnhangedHeads;
    }

    public void setSmallUnhangedHeads(Integer smallUnhangedHeads) {
        this.smallUnhangedHeads = smallUnhangedHeads;
    }

    public BigDecimal getSmallUnhangedWeightKg() {
        return smallUnhangedWeightKg;
    }

    public void setSmallUnhangedWeightKg(BigDecimal smallUnhangedWeightKg) {
        this.smallUnhangedWeightKg = smallUnhangedWeightKg;
    }

    public Integer getAvailableHeads() {
        return availableHeads;
    }

    public void setAvailableHeads(Integer availableHeads) {
        this.availableHeads = availableHeads;
    }

    public BigDecimal getNetLiveWeightKg() {
        return netLiveWeightKg;
    }

    public void setNetLiveWeightKg(BigDecimal netLiveWeightKg) {
        this.netLiveWeightKg = netLiveWeightKg;
    }

    public BigDecimal getAverageLiveWeightKg() {
        return averageLiveWeightKg;
    }

    public void setAverageLiveWeightKg(BigDecimal averageLiveWeightKg) {
        this.averageLiveWeightKg = averageLiveWeightKg;
    }

    public BigDecimal getDoaAllowanceRate() {
        return doaAllowanceRate;
    }

    public void setDoaAllowanceRate(BigDecimal doaAllowanceRate) {
        this.doaAllowanceRate = doaAllowanceRate;
    }

    public Integer getDoaAllowanceHeads() {
        return doaAllowanceHeads;
    }

    public void setDoaAllowanceHeads(Integer doaAllowanceHeads) {
        this.doaAllowanceHeads = doaAllowanceHeads;
    }

    public BigDecimal getDaaAllowanceRate() {
        return daaAllowanceRate;
    }

    public void setDaaAllowanceRate(BigDecimal daaAllowanceRate) {
        this.daaAllowanceRate = daaAllowanceRate;
    }

    public Integer getDaaAllowanceHeads() {
        return daaAllowanceHeads;
    }

    public void setDaaAllowanceHeads(Integer daaAllowanceHeads) {
        this.daaAllowanceHeads = daaAllowanceHeads;
    }

    public Boolean getDoaExceeded() {
        return doaExceeded;
    }

    public void setDoaExceeded(Boolean doaExceeded) {
        this.doaExceeded = doaExceeded;
    }

    public Boolean getDaaExceeded() {
        return daaExceeded;
    }

    public void setDaaExceeded(Boolean daaExceeded) {
        this.daaExceeded = daaExceeded;
    }

    public Double getActualDoaRatePercent() {
        return actualDoaRatePercent;
    }

    public void setActualDoaRatePercent(Double actualDoaRatePercent) {
        this.actualDoaRatePercent = actualDoaRatePercent;
    }

    public Double getActualDaaRatePercent() {
        return actualDaaRatePercent;
    }

    public void setActualDaaRatePercent(Double actualDaaRatePercent) {
        this.actualDaaRatePercent = actualDaaRatePercent;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public UUID getReceivedById() {
        return receivedById;
    }

    public void setReceivedById(UUID receivedById) {
        this.receivedById = receivedById;
    }

    public String getReceivedByName() {
        return receivedByName;
    }

    public void setReceivedByName(String receivedByName) {
        this.receivedByName = receivedByName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public UUID getBirdStockReleaseId() {
        return birdStockReleaseId;
    }

    public void setBirdStockReleaseId(UUID birdStockReleaseId) {
        this.birdStockReleaseId = birdStockReleaseId;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getActualCoopsCount() { return actualCoopsCount; }
    public void setActualCoopsCount(Integer actualCoopsCount) { this.actualCoopsCount = actualCoopsCount; }
    public BigDecimal getGrossWeightKg() { return grossWeightKg; }
    public void setGrossWeightKg(BigDecimal grossWeightKg) { this.grossWeightKg = grossWeightKg; }
    public BigDecimal getTotalActualCoopsWeightKg() { return totalActualCoopsWeightKg; }
    public void setTotalActualCoopsWeightKg(BigDecimal totalActualCoopsWeightKg) { this.totalActualCoopsWeightKg = totalActualCoopsWeightKg; }
    public BigDecimal getGrossNetWeightKg() { return grossNetWeightKg; }
    public void setGrossNetWeightKg(BigDecimal grossNetWeightKg) { this.grossNetWeightKg = grossNetWeightKg; }
    public LocalDateTime getWeighingFinishedTime() { return weighingFinishedTime; }
    public void setWeighingFinishedTime(LocalDateTime weighingFinishedTime) { this.weighingFinishedTime = weighingFinishedTime; }
    public LocalDateTime getHangingFinishedTime() { return hangingFinishedTime; }
    public void setHangingFinishedTime(LocalDateTime hangingFinishedTime) { this.hangingFinishedTime = hangingFinishedTime; }
    public List<TallyRowDto> getTallyRows() { return tallyRows; }
    public void setTallyRows(List<TallyRowDto> tallyRows) { this.tallyRows = tallyRows != null ? tallyRows : List.of(); }
    public List<TareRowDto> getTareRows() { return tareRows; }
    public void setTareRows(List<TareRowDto> tareRows) { this.tareRows = tareRows != null ? tareRows : List.of(); }
}
