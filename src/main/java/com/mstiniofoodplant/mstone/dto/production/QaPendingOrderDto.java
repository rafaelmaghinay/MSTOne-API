package com.mstiniofoodplant.mstone.dto.production;

import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;

import java.time.LocalDate;
import java.util.UUID;

public class QaPendingOrderDto {

    private UUID productionOrderId;
    private String productionOrderNumber;
    private LocalDate productionDate;
    private ProductionOrderStatus status;
    private String lineLeaderName;
    private int processedHeads;
    private int inspectionsRecordedCount;
    private boolean hasQaRecords;
    private boolean fcbExceeded;
    private boolean fccExceeded;
    private String pendingReason;

    public QaPendingOrderDto() {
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

    public ProductionOrderStatus getStatus() {
        return status;
    }

    public void setStatus(ProductionOrderStatus status) {
        this.status = status;
    }

    public String getLineLeaderName() {
        return lineLeaderName;
    }

    public void setLineLeaderName(String lineLeaderName) {
        this.lineLeaderName = lineLeaderName;
    }

    public int getProcessedHeads() {
        return processedHeads;
    }

    public void setProcessedHeads(int processedHeads) {
        this.processedHeads = processedHeads;
    }

    public int getInspectionsRecordedCount() {
        return inspectionsRecordedCount;
    }

    public void setInspectionsRecordedCount(int inspectionsRecordedCount) {
        this.inspectionsRecordedCount = inspectionsRecordedCount;
    }

    public boolean isHasQaRecords() {
        return hasQaRecords;
    }

    public void setHasQaRecords(boolean hasQaRecords) {
        this.hasQaRecords = hasQaRecords;
    }

    public boolean isFcbExceeded() {
        return fcbExceeded;
    }

    public void setFcbExceeded(boolean fcbExceeded) {
        this.fcbExceeded = fcbExceeded;
    }

    public boolean isFccExceeded() {
        return fccExceeded;
    }

    public void setFccExceeded(boolean fccExceeded) {
        this.fccExceeded = fccExceeded;
    }

    public String getPendingReason() {
        return pendingReason;
    }

    public void setPendingReason(String pendingReason) {
        this.pendingReason = pendingReason;
    }
}
