package com.mstiniofoodplant.mstone.dto.production;

import java.time.LocalDate;
import java.util.UUID;

public class DashboardExceptionDto {

    private String exceptionType; // DOA, DAA, FCB, FCC
    private String severity;      // WARNING, CRITICAL
    private UUID productionOrderId;
    private String productionOrderNumber;
    private LocalDate productionDate;
    private String referenceNumber; // Receiving number or Order number
    private String subject;         // e.g., Supplier / Plate or Disposition
    private Integer actualValue;
    private Integer allowanceValue;
    private Double actualRatePercent;
    private String message;

    public DashboardExceptionDto() {
    }

    public String getExceptionType() {
        return exceptionType;
    }

    public void setExceptionType(String exceptionType) {
        this.exceptionType = exceptionType;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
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

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public Integer getActualValue() {
        return actualValue;
    }

    public void setActualValue(Integer actualValue) {
        this.actualValue = actualValue;
    }

    public Integer getAllowanceValue() {
        return allowanceValue;
    }

    public void setAllowanceValue(Integer allowanceValue) {
        this.allowanceValue = allowanceValue;
    }

    public Double getActualRatePercent() {
        return actualRatePercent;
    }

    public void setActualRatePercent(Double actualRatePercent) {
        this.actualRatePercent = actualRatePercent;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
