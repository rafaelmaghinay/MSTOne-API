package com.mstiniofoodplant.mstone.dto.production;

import jakarta.validation.constraints.Min;

import java.util.UUID;

public class ProductionOrderUpdateRequest {

    @Min(value = 1, message = "Target heads must be greater than zero")
    private Integer targetHeads;

    private String productionLine;
    private UUID lineLeaderId;
    private UUID supervisorId;
    private String notes;

    public ProductionOrderUpdateRequest() {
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
