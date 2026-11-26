package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mstiniofoodplant.mstone.enums.ProductionScheduleStatus;
import jakarta.validation.constraints.Min;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public class ProductionScheduleUpdateRequest {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate productionDate;

    @Min(value = 1, message = "Target heads must be greater than zero")
    private Integer targetHeads;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime plannedStart;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime plannedEnd;

    private String productionLine;
    private UUID lineLeaderId;
    private UUID supervisorId;
    private ProductionScheduleStatus status;
    private String remarks;

    public ProductionScheduleUpdateRequest() {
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

    public ProductionScheduleStatus getStatus() {
        return status;
    }

    public void setStatus(ProductionScheduleStatus status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
