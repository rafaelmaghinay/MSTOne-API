package com.mstiniofoodplant.mstone.dto.production;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public class FccRecoveryDetailDto {

    private UUID id;

    @NotBlank(message = "Part name is required (e.g. Breast, Wings, Thighs)")
    private String partName;

    @NotNull(message = "Weight in kg is required")
    @DecimalMin(value = "0.001", message = "Weight must be greater than zero kg")
    private BigDecimal weightKg;

    private String remarks;

    public FccRecoveryDetailDto() {
    }

    public FccRecoveryDetailDto(String partName, BigDecimal weightKg, String remarks) {
        this.partName = partName;
        this.weightKg = weightKg;
        this.remarks = remarks;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getPartName() {
        return partName;
    }

    public void setPartName(String partName) {
        this.partName = partName;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(BigDecimal weightKg) {
        this.weightKg = weightKg;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
