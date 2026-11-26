package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public class ProductionScheduleCreateRequest {

    @NotNull(message = "Production date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate productionDate;

    @NotNull(message = "Target heads is required")
    @Min(value = 1, message = "Target heads must be greater than zero")
    private Integer targetHeads;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime plannedStart;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime plannedEnd;

    private String productionLine = "Line 1";
    private UUID lineLeaderId;
    private UUID supervisorId;
    private String remarks;

    public ProductionScheduleCreateRequest() {
    }

    public LocalDate getProductionDate() {
        return productionDate;
    }

    public void setProductionDate(LocalDate productionDate) {
        this.productionDate = productionDate;
    }

    public Integer getTargetHeads() {
        return targetHeads;
    }

    public void setTargetHeads(Integer targetHeads) {
        this.targetHeads = targetHeads;
    }

    public LocalTime getPlannedStart() {
        return plannedStart;
    }

    public void setPlannedStart(LocalTime plannedStart) {
        this.plannedStart = plannedStart;
    }

    public LocalTime getPlannedEnd() {
        return plannedEnd;
    }

    public void setPlannedEnd(LocalTime plannedEnd) {
        this.plannedEnd = plannedEnd;
    }

    public String getProductionLine() {
        return productionLine;
    }

    public void setProductionLine(String productionLine) {
        this.productionLine = productionLine;
    }

    public UUID getLineLeaderId() {
        return lineLeaderId;
    }

    public void setLineLeaderId(UUID lineLeaderId) {
        this.lineLeaderId = lineLeaderId;
    }

    public UUID getSupervisorId() {
        return supervisorId;
    }

    public void setSupervisorId(UUID supervisorId) {
        this.supervisorId = supervisorId;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
