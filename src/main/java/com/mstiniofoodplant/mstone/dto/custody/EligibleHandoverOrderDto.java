package com.mstiniofoodplant.mstone.dto.custody;

import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class EligibleHandoverOrderDto {

    private UUID productionOrderId;
    private String orderNumber;
    private LocalDate productionDate;
    private ProductionOrderStatus status;
    private String outputNumber;
    private Integer regularWholeHeads;
    private BigDecimal regularWholeWeightKg;
    private Integer fcbHeads;
    private BigDecimal fcbWeightKg;
    private Integer fccHeads;
    private BigDecimal fccRecoveredWeightKg;
    private BigDecimal totalSaleableWeightKg;
    private LocalDateTime validatedAt;
    private String validatedByName;

    public UUID getProductionOrderId() { return productionOrderId; }
    public void setProductionOrderId(UUID productionOrderId) { this.productionOrderId = productionOrderId; }
    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public LocalDate getProductionDate() { return productionDate; }
    public void setProductionDate(LocalDate productionDate) { this.productionDate = productionDate; }
    public ProductionOrderStatus getStatus() { return status; }
    public void setStatus(ProductionOrderStatus status) { this.status = status; }
    public String getOutputNumber() { return outputNumber; }
    public void setOutputNumber(String outputNumber) { this.outputNumber = outputNumber; }
    public Integer getRegularWholeHeads() { return regularWholeHeads; }
    public void setRegularWholeHeads(Integer regularWholeHeads) { this.regularWholeHeads = regularWholeHeads; }
    public BigDecimal getRegularWholeWeightKg() { return regularWholeWeightKg; }
    public void setRegularWholeWeightKg(BigDecimal regularWholeWeightKg) { this.regularWholeWeightKg = regularWholeWeightKg; }
    public Integer getFcbHeads() { return fcbHeads; }
    public void setFcbHeads(Integer fcbHeads) { this.fcbHeads = fcbHeads; }
    public BigDecimal getFcbWeightKg() { return fcbWeightKg; }
    public void setFcbWeightKg(BigDecimal fcbWeightKg) { this.fcbWeightKg = fcbWeightKg; }
    public Integer getFccHeads() { return fccHeads; }
    public void setFccHeads(Integer fccHeads) { this.fccHeads = fccHeads; }
    public BigDecimal getFccRecoveredWeightKg() { return fccRecoveredWeightKg; }
    public void setFccRecoveredWeightKg(BigDecimal fccRecoveredWeightKg) { this.fccRecoveredWeightKg = fccRecoveredWeightKg; }
    public BigDecimal getTotalSaleableWeightKg() { return totalSaleableWeightKg; }
    public void setTotalSaleableWeightKg(BigDecimal totalSaleableWeightKg) { this.totalSaleableWeightKg = totalSaleableWeightKg; }
    public LocalDateTime getValidatedAt() { return validatedAt; }
    public void setValidatedAt(LocalDateTime validatedAt) { this.validatedAt = validatedAt; }
    public String getValidatedByName() { return validatedByName; }
    public void setValidatedByName(String validatedByName) { this.validatedByName = validatedByName; }
}
