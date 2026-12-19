package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import com.mstiniofoodplant.mstone.dto.production.ocr.TallyRowDto;
import com.mstiniofoodplant.mstone.dto.production.ocr.TareRowDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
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

    @JsonProperty("birdsPerCoop")
    @JsonAlias({"birds_per_coop", "headsPerCoop", "heads_per_coop", "coopCapacity", "coop_capacity"})
    @Min(value = 0, message = "Birds per coop cannot be negative")
    private Integer birdsPerCoop;

    @JsonProperty("broilerAge")
    @JsonAlias({"broilerAgeDays", "broiler_age", "broiler_age_days", "age"})
    @Min(value = 1, message = "Broiler age must be greater than zero")
    private Integer broilerAge;

    @JsonProperty("tripNumber")
    @JsonAlias({"trip_number", "tripNo", "trip_no"})
    private String tripNumber;

    @JsonProperty("headsWithdrawnFromBroiler")
    @JsonAlias({
        "heads_withdrawn_from_broiler",
        "numberOfHeadsWithdrawnFromBroiler",
        "number_of_heads_withdrawn_from_broiler",
        "broilerHeadsWithdrawn",
        "broiler_heads_withdrawn",
        "withdrawnHeads",
        "withdrawn_heads"
    })
    @Min(value = 0, message = "Number of heads withdrawn from broiler cannot be negative")
    private Integer headsWithdrawnFromBroiler;

    @JsonProperty("broilerAddress")
    @JsonAlias({"broiler_address", "addressOfBroiler", "address_of_broiler"})
    private String broilerAddress;

    @JsonProperty("penNumber")
    @JsonAlias({"pen_number", "pen"})
    private String penNumber;

    @JsonProperty("sex")
    @JsonAlias({"gender"})
    @Pattern(regexp = "^(?i)(M|F|M/F)?$", message = "Sex must be 'M', 'F', or 'M/F'")
    private String sex;

    @JsonProperty("feedsWithdrawalTime")
    @JsonAlias({"feeds_withdrawal_time", "feedWithdrawalTime", "feed_withdrawal_time"})
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime feedsWithdrawalTime;

    @JsonProperty("baviDepartureTime")
    @JsonAlias({"bavi_departure_time"})
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime baviDepartureTime;

    @JsonProperty("farmArrivalTime")
    @JsonAlias({"farm_arrival_time"})
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime farmArrivalTime;

    @JsonProperty("loadingStartTime")
    @JsonAlias({"loading_start_time", "startOfLoadingTime", "start_of_loading_time", "startLoadingTime", "start_loading_time"})
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime loadingStartTime;

    @JsonProperty("loadingEndTime")
    @JsonAlias({"loading_end_time", "endOfLoadingTime", "end_of_loading_time", "endLoadingTime", "end_loading_time"})
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime loadingEndTime;

    @JsonProperty("farmDepartureTime")
    @JsonAlias({"farm_departure_time"})
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime farmDepartureTime;

    @JsonProperty("baviArrivalTime")
    @JsonAlias({"bavi_arrival_time"})
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime baviArrivalTime;

    @JsonProperty("weighingTime")
    @JsonAlias({"weighing_time"})
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime weighingTime;

    @JsonProperty("hangingTime")
    @JsonAlias({"hanging_time"})
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime hangingTime;

    @JsonProperty("numberOfHarvesters")
    @JsonAlias({"number_of_harvesters", "harvestersCount", "harvesters_count", "harvesterCount", "harvester_count", "harvesters"})
    @Min(value = 0, message = "Number of harvesters cannot be negative")
    private Integer numberOfHarvesters;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime arrivalTime;

    @NotNull(message = "Delivered heads is required")
    @Min(value = 1, message = "Delivered heads must be greater than zero")
    private Integer deliveredHeads;

    @Min(value = 0, message = "Actual DOA cannot be negative")
    private Integer actualDoa = 0;

    @JsonProperty("doaWeightKg")
    @JsonAlias({"doa_weight_kg", "actualDoaWeightKg", "actual_doa_weight_kg", "doaTotalKg", "doa_total_kg", "doaKg", "doa_kg"})
    @DecimalMin(value = "0.00", message = "DOA weight in kg cannot be negative")
    private BigDecimal doaWeightKg = BigDecimal.ZERO;

    @Min(value = 0, message = "Actual DAA cannot be negative")
    private Integer actualDaa = 0;

    @JsonProperty("daaWeightKg")
    @JsonAlias({"daa_weight_kg", "actualDaaWeightKg", "actual_daa_weight_kg", "daaTotalKg", "daa_total_kg", "daaKg", "daa_kg"})
    @DecimalMin(value = "0.00", message = "DAA weight in kg cannot be negative")
    private BigDecimal daaWeightKg = BigDecimal.ZERO;

    @JsonProperty("smallUnhangedHeads")
    @JsonAlias({
        "small_unhanged_heads",
        "smallBirdsUnhangedHeads",
        "small_birds_unhanged_heads",
        "unhangedBirdsHeads",
        "unhanged_birds_heads",
        "smallBirdsHeads",
        "small_birds_heads",
        "unhangedHeads",
        "unhanged_heads"
    })
    @Min(value = 0, message = "Small/unhanged birds heads cannot be negative")
    private Integer smallUnhangedHeads = 0;

    @JsonProperty("smallUnhangedWeightKg")
    @JsonAlias({
        "small_unhanged_weight_kg",
        "smallBirdsUnhangedWeightKg",
        "small_birds_unhanged_weight_kg",
        "unhangedBirdsWeightKg",
        "unhanged_birds_weight_kg",
        "smallBirdsWeightKg",
        "small_birds_weight_kg",
        "unhangedWeightKg",
        "unhanged_weight_kg",
        "smallUnhangedTotalKg",
        "small_unhanged_total_kg"
    })
    @DecimalMin(value = "0.00", message = "Small/unhanged birds weight in kg cannot be negative")
    private BigDecimal smallUnhangedWeightKg = BigDecimal.ZERO;

    @NotNull(message = "Net live weight in kg is required")
    @DecimalMin(value = "0.01", message = "Net live weight must be greater than zero")
    private BigDecimal netLiveWeightKg;

    private BigDecimal doaAllowanceRate;
    private BigDecimal daaAllowanceRate;

    private UUID birdStockReleaseId;

    @Min(value = 0, message = "Actual coops count cannot be negative")
    private Integer actualCoopsCount;

    @DecimalMin(value = "0.00", message = "Gross weight in kg cannot be negative")
    private BigDecimal grossWeightKg;

    @DecimalMin(value = "0.00", message = "Total actual coops weight in kg cannot be negative")
    private BigDecimal totalActualCoopsWeightKg;

    @DecimalMin(value = "0.00", message = "Gross net weight in kg cannot be negative")
    private BigDecimal grossNetWeightKg;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime weighingFinishedTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime hangingFinishedTime;

    private List<TallyRowDto> tallyRows;
    private List<TareRowDto> tareRows;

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
    public void setTallyRows(List<TallyRowDto> tallyRows) { this.tallyRows = tallyRows; }
    public List<TareRowDto> getTareRows() { return tareRows; }
    public void setTareRows(List<TareRowDto> tareRows) { this.tareRows = tareRows; }
}
