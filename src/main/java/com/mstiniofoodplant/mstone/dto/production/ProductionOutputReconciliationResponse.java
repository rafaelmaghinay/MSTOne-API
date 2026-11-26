package com.mstiniofoodplant.mstone.dto.production;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class ProductionOutputReconciliationResponse {

    private UUID productionOrderId;
    private String productionOrderNumber;
    private LocalDate productionDate;

    // Processed vs Classified Heads
    private Integer headsProcessed;
    private Integer regularWholeHeads;
    private Integer fcbHeads;
    private Integer fccHeads;
    private Integer fullyCondemnedHeads;
    private Integer totalClassifiedHeads;
    private Integer reconciliationVarianceHeads;
    private Boolean isReconciled;

    // Weight and Yields
    private BigDecimal liveWeightProcessedKg;
    private BigDecimal dressedWeightKg;
    private BigDecimal dressingYieldPercent;
    private BigDecimal saleableProductYieldPercent;

    // QA Inspection Reference Metrics
    private Integer qaFcbHeadsRecorded;
    private Integer qaFccHeadsRecorded;
    private Integer qaFullyCondemnedHeadsRecorded;
    private BigDecimal qaFccRecoveredWeightKg;
    private BigDecimal qaFccCondemnedWeightKg;
    private BigDecimal qaFullyCondemnedWeightKg;

    // Descriptive Message
    private String reconciliationStatusMessage;

    public ProductionOutputReconciliationResponse() {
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

    public Integer getHeadsProcessed() {
        return headsProcessed;
    }

    public void setHeadsProcessed(Integer headsProcessed) {
        this.headsProcessed = headsProcessed;
    }

    public Integer getRegularWholeHeads() {
        return regularWholeHeads;
    }

    public void setRegularWholeHeads(Integer regularWholeHeads) {
        this.regularWholeHeads = regularWholeHeads;
    }

    public Integer getFcbHeads() {
        return fcbHeads;
    }

    public void setFcbHeads(Integer fcbHeads) {
        this.fcbHeads = fcbHeads;
    }

    public Integer getFccHeads() {
        return fccHeads;
    }

    public void setFccHeads(Integer fccHeads) {
        this.fccHeads = fccHeads;
    }

    public Integer getFullyCondemnedHeads() {
        return fullyCondemnedHeads;
    }

    public void setFullyCondemnedHeads(Integer fullyCondemnedHeads) {
        this.fullyCondemnedHeads = fullyCondemnedHeads;
    }

    public Integer getTotalClassifiedHeads() {
        return totalClassifiedHeads;
    }

    public void setTotalClassifiedHeads(Integer totalClassifiedHeads) {
        this.totalClassifiedHeads = totalClassifiedHeads;
    }

    public Integer getReconciliationVarianceHeads() {
        return reconciliationVarianceHeads;
    }

    public void setReconciliationVarianceHeads(Integer reconciliationVarianceHeads) {
        this.reconciliationVarianceHeads = reconciliationVarianceHeads;
    }

    public Boolean getIsReconciled() {
        return isReconciled;
    }

    public void setIsReconciled(Boolean isReconciled) {
        this.isReconciled = isReconciled;
    }

    public BigDecimal getLiveWeightProcessedKg() {
        return liveWeightProcessedKg;
    }

    public void setLiveWeightProcessedKg(BigDecimal liveWeightProcessedKg) {
        this.liveWeightProcessedKg = liveWeightProcessedKg;
    }

    public BigDecimal getDressedWeightKg() {
        return dressedWeightKg;
    }

    public void setDressedWeightKg(BigDecimal dressedWeightKg) {
        this.dressedWeightKg = dressedWeightKg;
    }

    public BigDecimal getDressingYieldPercent() {
        return dressingYieldPercent;
    }

    public void setDressingYieldPercent(BigDecimal dressingYieldPercent) {
        this.dressingYieldPercent = dressingYieldPercent;
    }

    public BigDecimal getSaleableProductYieldPercent() {
        return saleableProductYieldPercent;
    }

    public void setSaleableProductYieldPercent(BigDecimal saleableProductYieldPercent) {
        this.saleableProductYieldPercent = saleableProductYieldPercent;
    }

    public Integer getQaFcbHeadsRecorded() {
        return qaFcbHeadsRecorded;
    }

    public void setQaFcbHeadsRecorded(Integer qaFcbHeadsRecorded) {
        this.qaFcbHeadsRecorded = qaFcbHeadsRecorded;
    }

    public Integer getQaFccHeadsRecorded() {
        return qaFccHeadsRecorded;
    }

    public void setQaFccHeadsRecorded(Integer qaFccHeadsRecorded) {
        this.qaFccHeadsRecorded = qaFccHeadsRecorded;
    }

    public Integer getQaFullyCondemnedHeadsRecorded() {
        return qaFullyCondemnedHeadsRecorded;
    }

    public void setQaFullyCondemnedHeadsRecorded(Integer qaFullyCondemnedHeadsRecorded) {
        this.qaFullyCondemnedHeadsRecorded = qaFullyCondemnedHeadsRecorded;
    }

    public BigDecimal getQaFccRecoveredWeightKg() {
        return qaFccRecoveredWeightKg;
    }

    public void setQaFccRecoveredWeightKg(BigDecimal qaFccRecoveredWeightKg) {
        this.qaFccRecoveredWeightKg = qaFccRecoveredWeightKg;
    }

    public BigDecimal getQaFccCondemnedWeightKg() {
        return qaFccCondemnedWeightKg;
    }

    public void setQaFccCondemnedWeightKg(BigDecimal qaFccCondemnedWeightKg) {
        this.qaFccCondemnedWeightKg = qaFccCondemnedWeightKg;
    }

    public BigDecimal getQaFullyCondemnedWeightKg() {
        return qaFullyCondemnedWeightKg;
    }

    public void setQaFullyCondemnedWeightKg(BigDecimal qaFullyCondemnedWeightKg) {
        this.qaFullyCondemnedWeightKg = qaFullyCondemnedWeightKg;
    }

    public String getReconciliationStatusMessage() {
        return reconciliationStatusMessage;
    }

    public void setReconciliationStatusMessage(String reconciliationStatusMessage) {
        this.reconciliationStatusMessage = reconciliationStatusMessage;
    }
}
