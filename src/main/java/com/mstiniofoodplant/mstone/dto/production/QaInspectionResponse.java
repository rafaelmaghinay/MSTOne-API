package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mstiniofoodplant.mstone.enums.QaProductDisposition;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class QaInspectionResponse {

    private UUID id;
    private String inspectionNumber;

    private UUID productionOrderId;
    private String productionOrderNumber;
    private LocalDate productionDate;

    private QaProductDisposition disposition;
    private Integer affectedHeads;

    private BigDecimal fcbAllowanceRate;
    private Integer fcbAllowanceHeads;
    private BigDecimal fccAllowanceRate;
    private Integer fccAllowanceHeads;

    private BigDecimal recoveredPartsWeightKg;
    private BigDecimal condemnedPartsWeightKg;
    private BigDecimal fullyCondemnedWeightKg;

    private BigDecimal conveyorSpeed;
    private BigDecimal scalderTemperature;
    private BigDecimal stunnerVoltage;

    private List<QaDefectReasonResponse> defectReasons = new ArrayList<>();
    private List<FccRecoveryDetailDto> recoveryDetails = new ArrayList<>();

    private String remarks;

    private UUID inspectedById;
    private String inspectedByName;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime inspectedAt;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public QaInspectionResponse() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getInspectionNumber() {
        return inspectionNumber;
    }

    public void setInspectionNumber(String inspectionNumber) {
        this.inspectionNumber = inspectionNumber;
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

    public List<QaDefectReasonResponse> getDefectReasons() {
        return defectReasons;
    }

    public void setDefectReasons(List<QaDefectReasonResponse> defectReasons) {
        this.defectReasons = defectReasons;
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

    public UUID getInspectedById() {
        return inspectedById;
    }

    public void setInspectedById(UUID inspectedById) {
        this.inspectedById = inspectedById;
    }

    public String getInspectedByName() {
        return inspectedByName;
    }

    public void setInspectedByName(String inspectedByName) {
        this.inspectedByName = inspectedByName;
    }

    public LocalDateTime getInspectedAt() {
        return inspectedAt;
    }

    public void setInspectedAt(LocalDateTime inspectedAt) {
        this.inspectedAt = inspectedAt;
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
