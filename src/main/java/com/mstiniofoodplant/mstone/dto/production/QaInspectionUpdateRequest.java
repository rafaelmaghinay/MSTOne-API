package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mstiniofoodplant.mstone.enums.QaProductDisposition;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class QaInspectionUpdateRequest {

    private QaProductDisposition disposition;

    @Min(value = 1, message = "Affected heads must be greater than zero")
    private Integer affectedHeads;

    private List<UUID> defectReasonIds;

    private BigDecimal recoveredPartsWeightKg;
    private BigDecimal condemnedPartsWeightKg;
    private BigDecimal fullyCondemnedWeightKg;

    private List<FccRecoveryDetailDto> recoveryDetails;

    private String remarks;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime inspectedAt;

    public QaInspectionUpdateRequest() {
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
