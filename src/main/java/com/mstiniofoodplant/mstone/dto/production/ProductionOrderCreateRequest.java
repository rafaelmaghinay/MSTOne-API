package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public class ProductionOrderCreateRequest {

    private UUID scheduleId;

    @NotNull(message = "Production date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate productionDate;

    @NotNull(message = "Target heads is required")
    @Min(value = 1, message = "Target heads must be greater than zero")
    private Integer targetHeads;

    private String productionLine = "Line 1";
    private UUID lineLeaderId;
    private UUID supervisorId;
    private String notes;

    public ProductionOrderCreateRequest() {
    }

    public UUID getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(UUID scheduleId) {
        this.scheduleId = scheduleId;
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

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
