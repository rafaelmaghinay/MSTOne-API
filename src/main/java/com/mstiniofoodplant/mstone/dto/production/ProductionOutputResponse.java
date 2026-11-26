package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class ProductionOutputResponse {

    private UUID id;
    private String outputNumber;

    private UUID productionOrderId;
    private String productionOrderNumber;
    private LocalDate productionDate;

    private Integer headsProcessed;
    private BigDecimal liveWeightProcessedKg;
    private BigDecimal dressedWeightKg;

    private Integer regularWholeHeads;
    private BigDecimal regularWholeWeightKg;

    private Integer fcbHeads;
    private BigDecimal fcbWeightKg;

    private Integer fccHeads;
    private BigDecimal fccRecoveredWeightKg;
    private BigDecimal fccCondemnedWeightKg;

    private Integer fullyCondemnedHeads;
    private BigDecimal fullyCondemnedWeightKg;

    private BigDecimal dressingYieldPercent;
    private BigDecimal saleableProductYieldPercent;

    private Boolean isReconciled;
    private Integer reconciliationVarianceHeads;

    private String remarks;

    private UUID recordedById;
    private String recordedByName;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime recordedAt;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProductionOutputResponse() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getOutputNumber() {
        return outputNumber;
    }

    public void setOutputNumber(String outputNumber) {
        this.outputNumber = outputNumber;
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

    public Integer getRegularWholeHeads() {
        return regularWholeHeads;
    }

    public void setRegularWholeHeads(Integer regularWholeHeads) {
        this.regularWholeHeads = regularWholeHeads;
    }

    public BigDecimal getRegularWholeWeightKg() {
        return regularWholeWeightKg;
    }

    public void setRegularWholeWeightKg(BigDecimal regularWholeWeightKg) {
        this.regularWholeWeightKg = regularWholeWeightKg;
    }

    public Integer getFcbHeads() {
        return fcbHeads;
    }

    public void setFcbHeads(Integer fcbHeads) {
        this.fcbHeads = fcbHeads;
    }

    public BigDecimal getFcbWeightKg() {
        return fcbWeightKg;
    }

    public void setFcbWeightKg(BigDecimal fcbWeightKg) {
        this.fcbWeightKg = fcbWeightKg;
    }

    public Integer getFccHeads() {
        return fccHeads;
    }

    public void setFccHeads(Integer fccHeads) {
        this.fccHeads = fccHeads;
    }

    public BigDecimal getFccRecoveredWeightKg() {
        return fccRecoveredWeightKg;
    }

    public void setFccRecoveredWeightKg(BigDecimal fccRecoveredWeightKg) {
        this.fccRecoveredWeightKg = fccRecoveredWeightKg;
    }

    public BigDecimal getFccCondemnedWeightKg() {
        return fccCondemnedWeightKg;
    }

    public void setFccCondemnedWeightKg(BigDecimal fccCondemnedWeightKg) {
        this.fccCondemnedWeightKg = fccCondemnedWeightKg;
    }

    public Integer getFullyCondemnedHeads() {
        return fullyCondemnedHeads;
    }

    public void setFullyCondemnedHeads(Integer fullyCondemnedHeads) {
        this.fullyCondemnedHeads = fullyCondemnedHeads;
    }

    public BigDecimal getFullyCondemnedWeightKg() {
        return fullyCondemnedWeightKg;
    }

    public void setFullyCondemnedWeightKg(BigDecimal fullyCondemnedWeightKg) {
        this.fullyCondemnedWeightKg = fullyCondemnedWeightKg;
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

    public Boolean getIsReconciled() {
        return isReconciled;
    }

    public void setIsReconciled(Boolean isReconciled) {
        this.isReconciled = isReconciled;
    }

    public Integer getReconciliationVarianceHeads() {
        return reconciliationVarianceHeads;
    }

    public void setReconciliationVarianceHeads(Integer reconciliationVarianceHeads) {
        this.reconciliationVarianceHeads = reconciliationVarianceHeads;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public UUID getRecordedById() {
        return recordedById;
    }

    public void setRecordedById(UUID recordedById) {
        this.recordedById = recordedById;
    }

    public String getRecordedByName() {
        return recordedByName;
    }

    public void setRecordedByName(String recordedByName) {
        this.recordedByName = recordedByName;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
