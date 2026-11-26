package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.enums.ProductionReviewAction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class PendingValidationOrderDto {

    private UUID productionOrderId;
    private String productionOrderNumber;
    private LocalDate productionDate;
    private String productionLine;
    private ProductionOrderStatus status;

    private UUID lineLeaderId;
    private String lineLeaderName;

    private UUID supervisorId;
    private String supervisorName;

    private Integer targetHeads;
    private Integer actualHeadsProcessed;

    private Boolean hasOutputRecord;
    private Boolean isReconciled;
    private Integer reconciliationVarianceHeads;

    private BigDecimal dressingYieldPercent;
    private BigDecimal saleableProductYieldPercent;

    private Boolean fcbExceeded;
    private Boolean fccExceeded;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime submittedAt;
    private String submittedByName;

    private ProductionReviewAction lastReviewAction;
    private String lastReviewComments;

    public PendingValidationOrderDto() {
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

    public String getProductionLine() {
        return productionLine;
    }

    public void setProductionLine(String productionLine) {
        this.productionLine = productionLine;
    }

    public ProductionOrderStatus getStatus() {
        return status;
    }

    public void setStatus(ProductionOrderStatus status) {
        this.status = status;
    }

    public UUID getLineLeaderId() {
        return lineLeaderId;
    }

    public void setLineLeaderId(UUID lineLeaderId) {
        this.lineLeaderId = lineLeaderId;
    }

    public String getLineLeaderName() {
        return lineLeaderName;
    }

    public void setLineLeaderName(String lineLeaderName) {
        this.lineLeaderName = lineLeaderName;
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

    public Integer getTargetHeads() {
        return targetHeads;
    }

    public void setTargetHeads(Integer targetHeads) {
        this.targetHeads = targetHeads;
    }

    public Integer getActualHeadsProcessed() {
        return actualHeadsProcessed;
    }

    public void setActualHeadsProcessed(Integer actualHeadsProcessed) {
        this.actualHeadsProcessed = actualHeadsProcessed;
    }

    public Boolean getHasOutputRecord() {
        return hasOutputRecord;
    }

    public void setHasOutputRecord(Boolean hasOutputRecord) {
        this.hasOutputRecord = hasOutputRecord;
    }

    public Boolean getIsReconciled() {
        return isReconciled;
    }

    public void setIsReconciled(Boolean isReconciled) {
        this.isReconciled = isReconciled;
    }

    public Integer getReconciliationVarianceHeads() {
        return reconciliationVarianceHeads;
    }

    public void setReconciliationVarianceHeads(Integer reconciliationVarianceHeads) {
        this.reconciliationVarianceHeads = reconciliationVarianceHeads;
    }

    public BigDecimal getDressingYieldPercent() {
        return dressingYieldPercent;
    }

    public void setDressingYieldPercent(BigDecimal dressingYieldPercent) {
        this.dressingYieldPercent = dressingYieldPercent;
    }

    public BigDecimal getSaleableProductYieldPercent() {
        return saleableProductYieldPercent;
    }

    public void setSaleableProductYieldPercent(BigDecimal saleableProductYieldPercent) {
        this.saleableProductYieldPercent = saleableProductYieldPercent;
    }

    public Boolean getFcbExceeded() {
        return fcbExceeded;
    }

    public void setFcbExceeded(Boolean fcbExceeded) {
        this.fcbExceeded = fcbExceeded;
    }

    public Boolean getFccExceeded() {
        return fccExceeded;
    }

    public void setFccExceeded(Boolean fccExceeded) {
        this.fccExceeded = fccExceeded;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public String getSubmittedByName() {
        return submittedByName;
    }

    public void setSubmittedByName(String submittedByName) {
        this.submittedByName = submittedByName;
    }

    public ProductionReviewAction getLastReviewAction() {
        return lastReviewAction;
    }

    public void setLastReviewAction(ProductionReviewAction lastReviewAction) {
        this.lastReviewAction = lastReviewAction;
    }

    public String getLastReviewComments() {
        return lastReviewComments;
    }

    public void setLastReviewComments(String lastReviewComments) {
        this.lastReviewComments = lastReviewComments;
    }
}
