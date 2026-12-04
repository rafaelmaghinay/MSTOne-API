package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.mstiniofoodplant.mstone.enums.QaProductDisposition;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class QaInspectionCreateRequest {

    @NotNull(message = "Production order ID is required")
    private UUID productionOrderId;

    @NotNull(message = "Product disposition is required (FCB, FCC, or FULLY_CONDEMNED)")
    private QaProductDisposition disposition;

    @NotNull(message = "Affected heads is required")
    @Min(value = 1, message = "Affected heads must be greater than zero")
    private Integer affectedHeads;

    private List<UUID> defectReasonIds = new ArrayList<>();

    private BigDecimal recoveredPartsWeightKg;
    private BigDecimal condemnedPartsWeightKg;
    private BigDecimal fullyCondemnedWeightKg;

    @DecimalMin(value = "0.0", message = "Conveyor speed cannot be negative")
    @JsonAlias({ "conveyor_speed", "conveyorSpeed" })
    private BigDecimal conveyorSpeed;

    @JsonAlias({ "scalder_temperature", "scalderTemperature", "scalderTemp", "scalder_temp" })
    private BigDecimal scalderTemperature;

    @DecimalMin(value = "0.0", message = "Stunner voltage cannot be negative")
    @JsonAlias({ "stunner_voltage", "stunnerVoltage" })
    private BigDecimal stunnerVoltage;

    private List<FccRecoveryDetailDto> recoveryDetails = new ArrayList<>();

    private String remarks;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime inspectedAt;

    public QaInspectionCreateRequest() {
    }

    public UUID getProductionOrderId() {
        return productionOrderId;
    }

    public void setProductionOrderId(UUID productionOrderId) {
        this.productionOrderId = productionOrderId;
    }

    public QaProductDisposition getDisposition() {
        return disposition;
    }

    public void setDisposition(QaProductDisposition disposition) {
        this.disposition = disposition;
    }

    public Integer getAffectedHeads() {
        return affectedHeads;
    }

    public void setAffectedHeads(Integer affectedHeads) {
        this.affectedHeads = affectedHeads;
    }

    public List<UUID> getDefectReasonIds() {
        return defectReasonIds;
    }

    public void setDefectReasonIds(List<UUID> defectReasonIds) {
        this.defectReasonIds = defectReasonIds;
    }

    public BigDecimal getRecoveredPartsWeightKg() {
        return recoveredPartsWeightKg;
    }

    public void setRecoveredPartsWeightKg(BigDecimal recoveredPartsWeightKg) {
        this.recoveredPartsWeightKg = recoveredPartsWeightKg;
    }

    public BigDecimal getCondemnedPartsWeightKg() {
        return condemnedPartsWeightKg;
    }

    public void setCondemnedPartsWeightKg(BigDecimal condemnedPartsWeightKg) {
        this.condemnedPartsWeightKg = condemnedPartsWeightKg;
    }

    public BigDecimal getFullyCondemnedWeightKg() {
        return fullyCondemnedWeightKg;
    }

    public void setFullyCondemnedWeightKg(BigDecimal fullyCondemnedWeightKg) {
        this.fullyCondemnedWeightKg = fullyCondemnedWeightKg;
    }

    public BigDecimal getConveyorSpeed() {
        return conveyorSpeed;
    }

    public void setConveyorSpeed(BigDecimal conveyorSpeed) {
        this.conveyorSpeed = conveyorSpeed;
    }

    public BigDecimal getScalderTemperature() {
        return scalderTemperature;
    }

    public void setScalderTemperature(BigDecimal scalderTemperature) {
        this.scalderTemperature = scalderTemperature;
    }

    public BigDecimal getStunnerVoltage() {
        return stunnerVoltage;
    }

    public void setStunnerVoltage(BigDecimal stunnerVoltage) {
        this.stunnerVoltage = stunnerVoltage;
    }

    public List<FccRecoveryDetailDto> getRecoveryDetails() {
        return recoveryDetails;
    }

    public void setRecoveryDetails(List<FccRecoveryDetailDto> recoveryDetails) {
        this.recoveryDetails = recoveryDetails;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getInspectedAt() {
        return inspectedAt;
    }

    public void setInspectedAt(LocalDateTime inspectedAt) {
        this.inspectedAt = inspectedAt;
    }
}
