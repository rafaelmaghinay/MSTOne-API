package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class LiveChickenReceiptCreateRequest {

    @NotNull(message = "Production order ID is required")
    private UUID productionOrderId;

    @NotBlank(message = "Supplier or farm name is required")
    private String supplierName;

    private String farmOrigin;

    @NotBlank(message = "Plate number is required")
    private String plateNumber;

    private String driverName;

    @JsonProperty("truckSealNumber")
    @JsonAlias({"truck_seal_number", "sealNumber", "seal_number"})
    private String truckSealNumber;

    @JsonProperty("truckingCompany")
    @JsonAlias({"trucking_company", "trucking"})
    private String truckingCompany;

    @JsonProperty("helper1")
    @JsonAlias({"helperNumber1", "helper_number_1", "helper_1", "helperName1"})
    private String helper1;

    @JsonProperty("helper2")
    @JsonAlias({"helperNumber2", "helper_number_2", "helper_2", "helperName2"})
    private String helper2;

    @JsonProperty("totalCoops")
    @JsonAlias({"totalNumberOfCoops", "total_number_of_coops", "total_coops", "coops"})
    @Min(value = 0, message = "Total coops cannot be negative")
    private Integer totalCoops;

    @JsonProperty("broilerAge")
    @JsonAlias({"broilerAgeDays", "broiler_age", "broiler_age_days", "age"})
    @Min(value = 1, message = "Broiler age must be greater than zero")
    private Integer broilerAge;

    @JsonProperty("building")
    @JsonAlias({"buildingName", "building_name"})
    private String building;

    @JsonProperty("penNumber")
    @JsonAlias({"pen_number", "pen"})
    private String penNumber;

    @JsonProperty("sex")
    @JsonAlias({"gender"})
    @Pattern(regexp = "^(?i)(M|F|M/F)?$", message = "Sex must be 'M', 'F', or 'M/F'")
    private String sex;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime arrivalTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime unloadingStart;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime unloadingEnd;

    @NotNull(message = "Delivered heads is required")
    @Min(value = 1, message = "Delivered heads must be greater than zero")
    private Integer deliveredHeads;

    @Min(value = 0, message = "Actual DOA cannot be negative")
    private Integer actualDoa = 0;

    @Min(value = 0, message = "Actual DAA cannot be negative")
    private Integer actualDaa = 0;

    @NotNull(message = "Net live weight in kg is required")
    @DecimalMin(value = "0.01", message = "Net live weight must be greater than zero")
    private BigDecimal netLiveWeightKg;

    private BigDecimal doaAllowanceRate;
    private BigDecimal daaAllowanceRate;

    private UUID birdStockReleaseId;

    private String remarks;

    public LiveChickenReceiptCreateRequest() {
    }

    public UUID getProductionOrderId() {
        return productionOrderId;
    }

    public void setProductionOrderId(UUID productionOrderId) {
        this.productionOrderId = productionOrderId;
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

    public Integer getActualDaa() {
        return actualDaa;
    }

    public void setActualDaa(Integer actualDaa) {
        this.actualDaa = actualDaa;
    }

    public BigDecimal getNetLiveWeightKg() {
        return netLiveWeightKg;
    }

    public void setNetLiveWeightKg(BigDecimal netLiveWeightKg) {
        this.netLiveWeightKg = netLiveWeightKg;
    }

    public BigDecimal getDoaAllowanceRate() {
        return doaAllowanceRate;
    }

    public void setDoaAllowanceRate(BigDecimal doaAllowanceRate) {
        this.doaAllowanceRate = doaAllowanceRate;
    }

    public BigDecimal getDaaAllowanceRate() {
        return daaAllowanceRate;
    }

    public void setDaaAllowanceRate(BigDecimal daaAllowanceRate) {
        this.daaAllowanceRate = daaAllowanceRate;
    }

    public UUID getBirdStockReleaseId() {
        return birdStockReleaseId;
    }

    public void setBirdStockReleaseId(UUID birdStockReleaseId) {
        this.birdStockReleaseId = birdStockReleaseId;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
