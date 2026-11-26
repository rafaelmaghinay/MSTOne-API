package com.mstiniofoodplant.mstone.dto.production;

import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OrderQaSummaryResponse {

    private UUID productionOrderId;
    private String productionOrderNumber;
    private LocalDate productionDate;
    private ProductionOrderStatus orderStatus;
    private Integer dailyProcessedHeads;
    private Integer totalInspectionsCount;

    // FCB Metrics (4.0% standard allowance)
    private BigDecimal fcbAllowanceRate;
    private Integer fcbAllowanceHeads;
    private Integer totalFcbHeads;
    private Double fcbRatePercent;
    private Boolean fcbExceeded;

    // FCC Metrics (1.0% standard allowance)
    private BigDecimal fccAllowanceRate;
    private Integer fccAllowanceHeads;
    private Integer totalFccHeads;
    private Double fccRatePercent;
    private Boolean fccExceeded;
    private BigDecimal totalFccRecoveredWeightKg;
    private BigDecimal totalFccCondemnedWeightKg;

    // Fully Condemned Metrics
    private Integer totalFullyCondemnedHeads;
    private BigDecimal totalFullyCondemnedWeightKg;
    private Double condemnationRatePercent;

    // Total unique defective carcasses (mutually exclusive sum)
    private Integer totalUniqueDefectiveHeads;

    // Defect reason breakdown
    private List<QaDefectFrequencyDto> defectFrequencies = new ArrayList<>();

    // Inspection batch list
    private List<QaInspectionResponse> inspections = new ArrayList<>();

    public OrderQaSummaryResponse() {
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

    public ProductionOrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(ProductionOrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public Integer getDailyProcessedHeads() {
        return dailyProcessedHeads;
    }

    public void setDailyProcessedHeads(Integer dailyProcessedHeads) {
        this.dailyProcessedHeads = dailyProcessedHeads;
    }

    public Integer getTotalInspectionsCount() {
        return totalInspectionsCount;
    }

    public void setTotalInspectionsCount(Integer totalInspectionsCount) {
        this.totalInspectionsCount = totalInspectionsCount;
    }

    public BigDecimal getFcbAllowanceRate() {
        return fcbAllowanceRate;
    }

    public void setFcbAllowanceRate(BigDecimal fcbAllowanceRate) {
        this.fcbAllowanceRate = fcbAllowanceRate;
    }

    public Integer getFcbAllowanceHeads() {
        return fcbAllowanceHeads;
    }

    public void setFcbAllowanceHeads(Integer fcbAllowanceHeads) {
        this.fcbAllowanceHeads = fcbAllowanceHeads;
    }

    public Integer getTotalFcbHeads() {
        return totalFcbHeads;
    }

    public void setTotalFcbHeads(Integer totalFcbHeads) {
        this.totalFcbHeads = totalFcbHeads;
    }

    public Double getFcbRatePercent() {
        return fcbRatePercent;
    }

    public void setFcbRatePercent(Double fcbRatePercent) {
        this.fcbRatePercent = fcbRatePercent;
    }

    public Boolean getFcbExceeded() {
        return fcbExceeded;
    }

    public void setFcbExceeded(Boolean fcbExceeded) {
        this.fcbExceeded = fcbExceeded;
    }

    public BigDecimal getFccAllowanceRate() {
        return fccAllowanceRate;
    }

    public void setFccAllowanceRate(BigDecimal fccAllowanceRate) {
        this.fccAllowanceRate = fccAllowanceRate;
    }

    public Integer getFccAllowanceHeads() {
        return fccAllowanceHeads;
    }

    public void setFccAllowanceHeads(Integer fccAllowanceHeads) {
        this.fccAllowanceHeads = fccAllowanceHeads;
    }

    public Integer getTotalFccHeads() {
        return totalFccHeads;
    }

    public void setTotalFccHeads(Integer totalFccHeads) {
        this.totalFccHeads = totalFccHeads;
    }

    public Double getFccRatePercent() {
        return fccRatePercent;
    }

    public void setFccRatePercent(Double fccRatePercent) {
        this.fccRatePercent = fccRatePercent;
    }

    public Boolean getFccExceeded() {
        return fccExceeded;
    }

    public void setFccExceeded(Boolean fccExceeded) {
        this.fccExceeded = fccExceeded;
    }

    public BigDecimal getTotalFccRecoveredWeightKg() {
        return totalFccRecoveredWeightKg;
    }

    public void setTotalFccRecoveredWeightKg(BigDecimal totalFccRecoveredWeightKg) {
        this.totalFccRecoveredWeightKg = totalFccRecoveredWeightKg;
    }

    public BigDecimal getTotalFccCondemnedWeightKg() {
        return totalFccCondemnedWeightKg;
    }

    public void setTotalFccCondemnedWeightKg(BigDecimal totalFccCondemnedWeightKg) {
        this.totalFccCondemnedWeightKg = totalFccCondemnedWeightKg;
    }

    public Integer getTotalFullyCondemnedHeads() {
        return totalFullyCondemnedHeads;
    }

    public void setTotalFullyCondemnedHeads(Integer totalFullyCondemnedHeads) {
        this.totalFullyCondemnedHeads = totalFullyCondemnedHeads;
    }

    public BigDecimal getTotalFullyCondemnedWeightKg() {
        return totalFullyCondemnedWeightKg;
    }

    public void setTotalFullyCondemnedWeightKg(BigDecimal totalFullyCondemnedWeightKg) {
        this.totalFullyCondemnedWeightKg = totalFullyCondemnedWeightKg;
    }

    public Double getCondemnationRatePercent() {
        return condemnationRatePercent;
    }

    public void setCondemnationRatePercent(Double condemnationRatePercent) {
        this.condemnationRatePercent = condemnationRatePercent;
    }

    public Integer getTotalUniqueDefectiveHeads() {
        return totalUniqueDefectiveHeads;
    }

    public void setTotalUniqueDefectiveHeads(Integer totalUniqueDefectiveHeads) {
        this.totalUniqueDefectiveHeads = totalUniqueDefectiveHeads;
    }

    public List<QaDefectFrequencyDto> getDefectFrequencies() {
        return defectFrequencies;
    }

    public void setDefectFrequencies(List<QaDefectFrequencyDto> defectFrequencies) {
        this.defectFrequencies = defectFrequencies;
    }

    public List<QaInspectionResponse> getInspections() {
        return inspections;
    }

    public void setInspections(List<QaInspectionResponse> inspections) {
        this.inspections = inspections;
    }
}
