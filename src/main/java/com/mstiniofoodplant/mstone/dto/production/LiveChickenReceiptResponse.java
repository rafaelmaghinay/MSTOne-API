package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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
    private Integer broilerAge;
    private String building;
    private String penNumber;
    private String sex;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime arrivalTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime unloadingStart;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime unloadingEnd;

    private Integer deliveredHeads;
    private Integer actualDoa;
    private Integer acceptedHeads;
    private Integer actualDaa;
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

    public Integer getBroilerAge() {
        return broilerAge;
    }

    public void setBroilerAge(Integer broilerAge) {
        this.broilerAge = broilerAge;
    }

    public String getBuilding() {
        return building;
    }

    public void setBuilding(String building) {
        this.building = building;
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

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(LocalDateTime arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public LocalDateTime getUnloadingStart() {
        return unloadingStart;
    }

    public void setUnloadingStart(LocalDateTime unloadingStart) {
        this.unloadingStart = unloadingStart;
    }

    public LocalDateTime getUnloadingEnd() {
        return unloadingEnd;
    }

    public void setUnloadingEnd(LocalDateTime unloadingEnd) {
        this.unloadingEnd = unloadingEnd;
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
}
