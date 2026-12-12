package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class LiveChickenReceivingSummaryResponse {

    private UUID productionOrderId;
    private String productionOrderNumber;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate productionDate;

    private int totalTrucks;
    private int totalDeliveredHeads;
    private int totalActualDoa;
    private BigDecimal totalDoaWeightKg;
    private int totalDoaAllowanceHeads;
    private int totalAcceptedHeads;
    private int totalActualDaa;
    private BigDecimal totalDaaWeightKg;
    private int totalDaaAllowanceHeads;
    private int totalSmallUnhangedHeads;
    private BigDecimal totalSmallUnhangedWeightKg;
    private int totalAvailableHeads;

    private BigDecimal totalNetLiveWeightKg;
    private BigDecimal overallAverageLiveWeightKg;

    private Double overallDoaRatePercent;
    private Double overallDaaRatePercent;

    private int totalDoaExceededTrucks;
    private int totalDaaExceededTrucks;

    private List<LiveChickenReceiptResponse> trucks;

    public LiveChickenReceivingSummaryResponse() {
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

    public LocalDate getProductionDate() {
        return productionDate;
    }

    public void setProductionDate(LocalDate productionDate) {
        this.productionDate = productionDate;
    }

    public int getTotalTrucks() {
        return totalTrucks;
    }

    public void setTotalTrucks(int totalTrucks) {
        this.totalTrucks = totalTrucks;
    }

    public int getTotalDeliveredHeads() {
        return totalDeliveredHeads;
    }

    public void setTotalDeliveredHeads(int totalDeliveredHeads) {
        this.totalDeliveredHeads = totalDeliveredHeads;
    }

    public int getTotalActualDoa() {
        return totalActualDoa;
    }

    public void setTotalActualDoa(int totalActualDoa) {
        this.totalActualDoa = totalActualDoa;
    }

    public BigDecimal getTotalDoaWeightKg() {
        return totalDoaWeightKg;
    }

    public void setTotalDoaWeightKg(BigDecimal totalDoaWeightKg) {
        this.totalDoaWeightKg = totalDoaWeightKg;
    }

    public int getTotalDoaAllowanceHeads() {
        return totalDoaAllowanceHeads;
    }

    public void setTotalDoaAllowanceHeads(int totalDoaAllowanceHeads) {
        this.totalDoaAllowanceHeads = totalDoaAllowanceHeads;
    }

    public int getTotalAcceptedHeads() {
        return totalAcceptedHeads;
    }

    public void setTotalAcceptedHeads(int totalAcceptedHeads) {
        this.totalAcceptedHeads = totalAcceptedHeads;
    }

    public int getTotalActualDaa() {
        return totalActualDaa;
    }

    public void setTotalActualDaa(int totalActualDaa) {
        this.totalActualDaa = totalActualDaa;
    }

    public BigDecimal getTotalDaaWeightKg() {
        return totalDaaWeightKg;
    }

    public void setTotalDaaWeightKg(BigDecimal totalDaaWeightKg) {
        this.totalDaaWeightKg = totalDaaWeightKg;
    }

    public int getTotalDaaAllowanceHeads() {
        return totalDaaAllowanceHeads;
    }

    public void setTotalDaaAllowanceHeads(int totalDaaAllowanceHeads) {
        this.totalDaaAllowanceHeads = totalDaaAllowanceHeads;
    }

    public int getTotalSmallUnhangedHeads() {
        return totalSmallUnhangedHeads;
    }

    public void setTotalSmallUnhangedHeads(int totalSmallUnhangedHeads) {
        this.totalSmallUnhangedHeads = totalSmallUnhangedHeads;
    }

    public BigDecimal getTotalSmallUnhangedWeightKg() {
        return totalSmallUnhangedWeightKg;
    }

    public void setTotalSmallUnhangedWeightKg(BigDecimal totalSmallUnhangedWeightKg) {
        this.totalSmallUnhangedWeightKg = totalSmallUnhangedWeightKg;
    }

    public int getTotalAvailableHeads() {
        return totalAvailableHeads;
    }

    public void setTotalAvailableHeads(int totalAvailableHeads) {
        this.totalAvailableHeads = totalAvailableHeads;
    }

    public BigDecimal getTotalNetLiveWeightKg() {
        return totalNetLiveWeightKg;
    }

    public void setTotalNetLiveWeightKg(BigDecimal totalNetLiveWeightKg) {
        this.totalNetLiveWeightKg = totalNetLiveWeightKg;
    }

    public BigDecimal getOverallAverageLiveWeightKg() {
        return overallAverageLiveWeightKg;
    }

    public void setOverallAverageLiveWeightKg(BigDecimal overallAverageLiveWeightKg) {
        this.overallAverageLiveWeightKg = overallAverageLiveWeightKg;
    }

    public Double getOverallDoaRatePercent() {
        return overallDoaRatePercent;
    }

    public void setOverallDoaRatePercent(Double overallDoaRatePercent) {
        this.overallDoaRatePercent = overallDoaRatePercent;
    }

    public Double getOverallDaaRatePercent() {
        return overallDaaRatePercent;
    }

    public void setOverallDaaRatePercent(Double overallDaaRatePercent) {
        this.overallDaaRatePercent = overallDaaRatePercent;
    }

    public int getTotalDoaExceededTrucks() {
        return totalDoaExceededTrucks;
    }

    public void setTotalDoaExceededTrucks(int totalDoaExceededTrucks) {
        this.totalDoaExceededTrucks = totalDoaExceededTrucks;
    }

    public int getTotalDaaExceededTrucks() {
        return totalDaaExceededTrucks;
    }

    public void setTotalDaaExceededTrucks(int totalDaaExceededTrucks) {
        this.totalDaaExceededTrucks = totalDaaExceededTrucks;
    }

    public List<LiveChickenReceiptResponse> getTrucks() {
        return trucks;
    }

    public void setTrucks(List<LiveChickenReceiptResponse> trucks) {
        this.trucks = trucks;
    }
}
