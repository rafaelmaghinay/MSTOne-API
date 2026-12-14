package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.enums.ProductionScheduleStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class ProductionScheduleResponse {

    private UUID id;
    private String scheduleNumber;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate productionDate;

    private Integer targetHeads;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime plannedStart;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime plannedEnd;

    private String productionLine;
    private UUID receivingLeaderId;
    private String receivingLeaderName;
    private UUID supervisorId;
    private String supervisorName;
    private UUID dirtyQaId;
    private String dirtyQaName;
    private UUID cleanQaId;
    private String cleanQaName;
    private ProductionScheduleStatus status;
    private String remarks;

    private List<ProductionScheduleAssignmentResponse> assignments;
    private ProductionScheduleStaffingSummaryDto staffingSummary;

    private boolean hasGeneratedOrder;
    private UUID generatedOrderId;
    private String generatedOrderNumber;
    private ProductionOrderStatus generatedOrderStatus;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProductionScheduleResponse() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getScheduleNumber() {
        return scheduleNumber;
    }

    public void setScheduleNumber(String scheduleNumber) {
        this.scheduleNumber = scheduleNumber;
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

    public String getReceivingLeaderName() {
        return receivingLeaderName;
    }

    public void setReceivingLeaderName(String receivingLeaderName) {
        this.receivingLeaderName = receivingLeaderName;
    }

    public UUID getSupervisorId() {
        return supervisorId;
    }

    public void setSupervisorId(UUID supervisorId) {
        this.supervisorId = supervisorId;
    }

    public String getSupervisorName() {
        return supervisorName;
    }

    public void setSupervisorName(String supervisorName) {
        this.supervisorName = supervisorName;
    }

    public UUID getDirtyQaId() {
        return dirtyQaId;
    }

    public void setDirtyQaId(UUID dirtyQaId) {
        this.dirtyQaId = dirtyQaId;
    }

    public String getDirtyQaName() {
        return dirtyQaName;
    }

    public void setDirtyQaName(String dirtyQaName) {
        this.dirtyQaName = dirtyQaName;
    }

    public UUID getCleanQaId() {
        return cleanQaId;
    }

    public void setCleanQaId(UUID cleanQaId) {
        this.cleanQaId = cleanQaId;
    }

    public String getCleanQaName() {
        return cleanQaName;
    }

    public void setCleanQaName(String cleanQaName) {
        this.cleanQaName = cleanQaName;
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

    public boolean isHasGeneratedOrder() {
        return hasGeneratedOrder;
    }

    public void setHasGeneratedOrder(boolean hasGeneratedOrder) {
        this.hasGeneratedOrder = hasGeneratedOrder;
    }

    public UUID getGeneratedOrderId() {
        return generatedOrderId;
    }

    public void setGeneratedOrderId(UUID generatedOrderId) {
        this.generatedOrderId = generatedOrderId;
    }

    public String getGeneratedOrderNumber() {
        return generatedOrderNumber;
    }

    public void setGeneratedOrderNumber(String generatedOrderNumber) {
        this.generatedOrderNumber = generatedOrderNumber;
    }

    public ProductionOrderStatus getGeneratedOrderStatus() {
        return generatedOrderStatus;
    }

    public void setGeneratedOrderStatus(ProductionOrderStatus generatedOrderStatus) {
        this.generatedOrderStatus = generatedOrderStatus;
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

    public List<ProductionScheduleAssignmentResponse> getAssignments() {
        return assignments;
    }

    public void setAssignments(List<ProductionScheduleAssignmentResponse> assignments) {
        this.assignments = assignments;
    }

    public ProductionScheduleStaffingSummaryDto getStaffingSummary() {
        return staffingSummary;
    }

    public void setStaffingSummary(ProductionScheduleStaffingSummaryDto staffingSummary) {
        this.staffingSummary = staffingSummary;
    }
}
