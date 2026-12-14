package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.mstiniofoodplant.mstone.enums.ProductionScheduleStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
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

    @JsonAlias({ "receiving_leader_id" })
    private UUID receivingLeaderId;

    @JsonAlias({ "supervisor_id" })
    private UUID supervisorId;

    @JsonAlias({ "dirty_qa_id", "dirty_QA_id", "dirty_QA_ID", "dirtyQAId" })
    private UUID dirtyQaId;

    @JsonAlias({ "clean_qa_id", "clean_QA_id", "clean_QA_ID", "cleanQAId" })
    private UUID cleanQaId;

    private ProductionScheduleStatus status;
    private String remarks;

    @Valid
    private List<ProductionScheduleAssignmentRequest> assignments;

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

    public UUID getReceivingLeaderId() {
        return receivingLeaderId;
    }

    public void setReceivingLeaderId(UUID receivingLeaderId) {
        this.receivingLeaderId = receivingLeaderId;
    }

    public UUID getSupervisorId() {
        return supervisorId;
    }

    public void setSupervisorId(UUID supervisorId) {
        this.supervisorId = supervisorId;
    }

    public UUID getDirtyQaId() {
        return dirtyQaId;
    }

    public void setDirtyQaId(UUID dirtyQaId) {
        this.dirtyQaId = dirtyQaId;
    }

    public UUID getCleanQaId() {
        return cleanQaId;
    }

    public void setCleanQaId(UUID cleanQaId) {
        this.cleanQaId = cleanQaId;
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

    public List<ProductionScheduleAssignmentRequest> getAssignments() {
        return assignments;
    }

    public void setAssignments(List<ProductionScheduleAssignmentRequest> assignments) {
        this.assignments = assignments;
    }
}
