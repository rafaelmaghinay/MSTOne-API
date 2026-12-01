package com.mstiniofoodplant.mstone.dto.production.report;

import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.enums.QaProductDisposition;

import java.time.LocalDate;
import java.util.UUID;

public class ProductionReportFilter {

    private LocalDate startDate;
    private LocalDate endDate;
    private String supplierName;
    private UUID orderId;
    private UUID defectReasonId;
    private QaProductDisposition disposition;
    private ProductionOrderStatus status;
    private UUID downtimeCategoryId;

    public ProductionReportFilter() {
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public UUID getDefectReasonId() {
        return defectReasonId;
    }

    public void setDefectReasonId(UUID defectReasonId) {
        this.defectReasonId = defectReasonId;
    }

    public QaProductDisposition getDisposition() {
        return disposition;
    }

    public void setDisposition(QaProductDisposition disposition) {
        this.disposition = disposition;
    }

    public ProductionOrderStatus getStatus() {
        return status;
    }

    public void setStatus(ProductionOrderStatus status) {
        this.status = status;
    }

    public UUID getDowntimeCategoryId() {
        return downtimeCategoryId;
    }

    public void setDowntimeCategoryId(UUID downtimeCategoryId) {
        this.downtimeCategoryId = downtimeCategoryId;
    }
}
