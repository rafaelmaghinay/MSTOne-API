package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class QaDashboardResponse {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate referenceDate;

    private UUID activeOrderId;
    private String activeOrderNumber;
    private ProductionOrderStatus activeOrderStatus;

    private int todayProcessedHeads;
    private int totalInspectionsCount;

    // FCB metrics
    private BigDecimal fcbAllowanceRate;
    private int fcbAllowanceHeads;
    private int totalFcbHeads;
    private double fcbRatePercent;
    private boolean fcbExceeded;

    // FCC metrics
    private BigDecimal fccAllowanceRate;
    private int fccAllowanceHeads;
    private int totalFccHeads;
    private double fccRatePercent;
    private boolean fccExceeded;
    private BigDecimal totalFccRecoveredWeightKg;
    private BigDecimal totalFccCondemnedWeightKg;

    // Condemnation metrics
    private int totalFullyCondemnedHeads;
    private BigDecimal totalFullyCondemnedWeightKg;
    private double condemnationRatePercent;

    // Unique defective carcasses across dispositions
    private int totalUniqueDefectiveHeads;

    // Defect reason breakdown
    private List<QaDefectFrequencyDto> defectReasonBreakdown = new ArrayList<>();

    // Orders with pending QA work or open QA window
    private List<QaPendingOrderDto> pendingQaRecords = new ArrayList<>();

    // Allowance exception alerts
    private List<DashboardExceptionDto> allowanceExceptions = new ArrayList<>();

    // Recent inspections for the reference date / selected order
    private List<QaInspectionResponse> recentInspections = new ArrayList<>();

    public QaDashboardResponse() {
    }

    public LocalDate getReferenceDate() {
        return referenceDate;
    }

    public void setReferenceDate(LocalDate referenceDate) {
        this.referenceDate = referenceDate;
    }

    public UUID getActiveOrderId() {
        return activeOrderId;
    }

    public void setActiveOrderId(UUID activeOrderId) {
        this.activeOrderId = activeOrderId;
    }

    public String getActiveOrderNumber() {
        return activeOrderNumber;
    }

    public void setActiveOrderNumber(String activeOrderNumber) {
        this.activeOrderNumber = activeOrderNumber;
    }

    public ProductionOrderStatus getActiveOrderStatus() {
        return activeOrderStatus;
    }

    public void setActiveOrderStatus(ProductionOrderStatus activeOrderStatus) {
        this.activeOrderStatus = activeOrderStatus;
    }

    public int getTodayProcessedHeads() {
        return todayProcessedHeads;
    }

    public void setTodayProcessedHeads(int todayProcessedHeads) {
        this.todayProcessedHeads = todayProcessedHeads;
    }

    public int getTotalInspectionsCount() {
        return totalInspectionsCount;
    }

    public void setTotalInspectionsCount(int totalInspectionsCount) {
        this.totalInspectionsCount = totalInspectionsCount;
    }

    public BigDecimal getFcbAllowanceRate() {
        return fcbAllowanceRate;
    }

    public void setFcbAllowanceRate(BigDecimal fcbAllowanceRate) {
        this.fcbAllowanceRate = fcbAllowanceRate;
    }

    public int getFcbAllowanceHeads() {
        return fcbAllowanceHeads;
    }

    public void setFcbAllowanceHeads(int fcbAllowanceHeads) {
        this.fcbAllowanceHeads = fcbAllowanceHeads;
    }

    public int getTotalFcbHeads() {
        return totalFcbHeads;
    }

    public void setTotalFcbHeads(int totalFcbHeads) {
        this.totalFcbHeads = totalFcbHeads;
    }

    public double getFcbRatePercent() {
        return fcbRatePercent;
    }

    public void setFcbRatePercent(double fcbRatePercent) {
        this.fcbRatePercent = fcbRatePercent;
    }

    public boolean isFcbExceeded() {
        return fcbExceeded;
    }

    public void setFcbExceeded(boolean fcbExceeded) {
        this.fcbExceeded = fcbExceeded;
    }

    public BigDecimal getFccAllowanceRate() {
        return fccAllowanceRate;
    }

    public void setFccAllowanceRate(BigDecimal fccAllowanceRate) {
        this.fccAllowanceRate = fccAllowanceRate;
    }

    public int getFccAllowanceHeads() {
        return fccAllowanceHeads;
    }

    public void setFccAllowanceHeads(int fccAllowanceHeads) {
        this.fccAllowanceHeads = fccAllowanceHeads;
    }

    public int getTotalFccHeads() {
        return totalFccHeads;
    }

    public void setTotalFccHeads(int totalFccHeads) {
        this.totalFccHeads = totalFccHeads;
    }

    public double getFccRatePercent() {
        return fccRatePercent;
    }

    public void setFccRatePercent(double fccRatePercent) {
        this.fccRatePercent = fccRatePercent;
    }

    public boolean isFccExceeded() {
        return fccExceeded;
    }

    public void setFccExceeded(boolean fccExceeded) {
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

    public int getTotalFullyCondemnedHeads() {
        return totalFullyCondemnedHeads;
    }

    public void setTotalFullyCondemnedHeads(int totalFullyCondemnedHeads) {
        this.totalFullyCondemnedHeads = totalFullyCondemnedHeads;
    }

    public BigDecimal getTotalFullyCondemnedWeightKg() {
        return totalFullyCondemnedWeightKg;
    }

    public void setTotalFullyCondemnedWeightKg(BigDecimal totalFullyCondemnedWeightKg) {
        this.totalFullyCondemnedWeightKg = totalFullyCondemnedWeightKg;
    }

    public double getCondemnationRatePercent() {
        return condemnationRatePercent;
    }

    public void setCondemnationRatePercent(double condemnationRatePercent) {
        this.condemnationRatePercent = condemnationRatePercent;
    }

    public int getTotalUniqueDefectiveHeads() {
        return totalUniqueDefectiveHeads;
    }

    public void setTotalUniqueDefectiveHeads(int totalUniqueDefectiveHeads) {
        this.totalUniqueDefectiveHeads = totalUniqueDefectiveHeads;
    }

    public List<QaDefectFrequencyDto> getDefectReasonBreakdown() {
        return defectReasonBreakdown;
    }

    public void setDefectReasonBreakdown(List<QaDefectFrequencyDto> defectReasonBreakdown) {
        this.defectReasonBreakdown = defectReasonBreakdown;
    }

    public List<QaPendingOrderDto> getPendingQaRecords() {
        return pendingQaRecords;
    }

    public void setPendingQaRecords(List<QaPendingOrderDto> pendingQaRecords) {
        this.pendingQaRecords = pendingQaRecords;
    }

    public List<DashboardExceptionDto> getAllowanceExceptions() {
        return allowanceExceptions;
    }

    public void setAllowanceExceptions(List<DashboardExceptionDto> allowanceExceptions) {
        this.allowanceExceptions = allowanceExceptions;
    }

    public List<QaInspectionResponse> getRecentInspections() {
        return recentInspections;
    }

    public void setRecentInspections(List<QaInspectionResponse> recentInspections) {
        this.recentInspections = recentInspections;
    }
}
