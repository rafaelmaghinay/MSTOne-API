package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class ProductionOutputCreateRequest {

    @NotNull(message = "Production order ID is required")
    private UUID productionOrderId;

    @NotNull(message = "Heads processed is required")
    @Min(value = 0, message = "Heads processed cannot be negative")
    private Integer headsProcessed;

    @NotNull(message = "Live weight processed in kg is required")
    @DecimalMin(value = "0.0", message = "Live weight processed cannot be negative")
    private BigDecimal liveWeightProcessedKg;

    @NotNull(message = "Dressed weight in kg is required")
    @DecimalMin(value = "0.0", message = "Dressed weight cannot be negative")
    private BigDecimal dressedWeightKg;

    @NotNull(message = "Regular whole heads is required")
    @Min(value = 0, message = "Regular whole heads cannot be negative")
    private Integer regularWholeHeads;

    // Optional/ignored on input: backend calculates regularWholeWeightKg = dressedWeightKg - fcbWeightKg - fccRecoveredWeightKg
    @DecimalMin(value = "0.0", message = "Regular whole weight cannot be negative")
    private BigDecimal regularWholeWeightKg;

    @Min(value = 0, message = "FCB heads cannot be negative")
    private Integer fcbHeads;

    @DecimalMin(value = "0.0", message = "FCB weight cannot be negative")
    private BigDecimal fcbWeightKg;

    @Min(value = 0, message = "FCC heads cannot be negative")
    private Integer fccHeads;

    @DecimalMin(value = "0.0", message = "FCC recovered weight cannot be negative")
    private BigDecimal fccRecoveredWeightKg;

    @DecimalMin(value = "0.0", message = "FCC condemned weight cannot be negative")
    private BigDecimal fccCondemnedWeightKg;

    @Min(value = 0, message = "Fully condemned heads cannot be negative")
    private Integer fullyCondemnedHeads;

    @DecimalMin(value = "0.0", message = "Fully condemned weight cannot be negative")
    private BigDecimal fullyCondemnedWeightKg;

    private Boolean autoPopulateFromQa = false;

    private String remarks;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime recordedAt;

    public ProductionOutputCreateRequest() {
    }

    public UUID getProductionOrderId() {
        return productionOrderId;
    }

    public void setProductionOrderId(UUID productionOrderId) {
        this.productionOrderId = productionOrderId;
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

    public Boolean getAutoPopulateFromQa() {
        return autoPopulateFromQa;
    }

    public void setAutoPopulateFromQa(Boolean autoPopulateFromQa) {
        this.autoPopulateFromQa = autoPopulateFromQa;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }
}
