package com.mstiniofoodplant.mstone.dto.custody;

import com.mstiniofoodplant.mstone.enums.BirdStockCategory;
import com.mstiniofoodplant.mstone.enums.BirdStockReceiptStatus;
import com.mstiniofoodplant.mstone.enums.BirdStockReceiptType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class BirdStockReceiptResponse {

    private UUID id;
    private String receiptNumber;
    private BirdStockReceiptType receiptType;
    private BirdStockReceiptStatus status;
    private LocalDate receiptDate;
    private UUID productionOrderId;
    private String productionOrderNumber;
    private UUID destinationLocationId;
    private String destinationLocationCode;
    private String destinationLocationName;
    private String supplierName;
    private String truckPlateNumber;
    private String deliveryReference;
    private UUID initiatedById;
    private String initiatedByName;
    private LocalDateTime initiatedAt;
    private UUID confirmedById;
    private String confirmedByName;
    private LocalDateTime confirmedAt;
    private Boolean hasDiscrepancy;
    private String discrepancySummary;
    private String remarks;
    private Integer totalExpectedHeads;
    private BigDecimal totalExpectedWeightKg;
    private Integer totalReceivedHeads;
    private BigDecimal totalReceivedWeightKg;
    private Integer totalVarianceHeads;
    private BigDecimal totalVarianceWeightKg;
    private List<DetailResponse> details;

    public static class DetailResponse {
        private UUID id;
        private UUID productId;
        private String productCode;
        private String productName;
        private BirdStockCategory stockCategory;
        private UUID locationId;
        private String locationName;
        private Integer expectedHeads;
        private BigDecimal expectedWeightKg;
        private Integer receivedHeads;
        private BigDecimal receivedWeightKg;
        private Integer varianceHeads;
        private BigDecimal varianceWeightKg;
        private String remarks;

        public UUID getId() { return id; }
        public void setId(UUID id) { this.id = id; }
        public UUID getProductId() { return productId; }
        public void setProductId(UUID productId) { this.productId = productId; }
        public String getProductCode() { return productCode; }
        public void setProductCode(String productCode) { this.productCode = productCode; }
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        public BirdStockCategory getStockCategory() { return stockCategory; }
        public void setStockCategory(BirdStockCategory stockCategory) { this.stockCategory = stockCategory; }
        public UUID getLocationId() { return locationId; }
        public void setLocationId(UUID locationId) { this.locationId = locationId; }
        public String getLocationName() { return locationName; }
        public void setLocationName(String locationName) { this.locationName = locationName; }
        public Integer getExpectedHeads() { return expectedHeads; }
        public void setExpectedHeads(Integer expectedHeads) { this.expectedHeads = expectedHeads; }
        public BigDecimal getExpectedWeightKg() { return expectedWeightKg; }
        public void setExpectedWeightKg(BigDecimal expectedWeightKg) { this.expectedWeightKg = expectedWeightKg; }
        public Integer getReceivedHeads() { return receivedHeads; }
        public void setReceivedHeads(Integer receivedHeads) { this.receivedHeads = receivedHeads; }
        public BigDecimal getReceivedWeightKg() { return receivedWeightKg; }
        public void setReceivedWeightKg(BigDecimal receivedWeightKg) { this.receivedWeightKg = receivedWeightKg; }
        public Integer getVarianceHeads() { return varianceHeads; }
        public void setVarianceHeads(Integer varianceHeads) { this.varianceHeads = varianceHeads; }
        public BigDecimal getVarianceWeightKg() { return varianceWeightKg; }
        public void setVarianceWeightKg(BigDecimal varianceWeightKg) { this.varianceWeightKg = varianceWeightKg; }
        public String getRemarks() { return remarks; }
        public void setRemarks(String remarks) { this.remarks = remarks; }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getReceiptNumber() { return receiptNumber; }
    public void setReceiptNumber(String receiptNumber) { this.receiptNumber = receiptNumber; }
    public BirdStockReceiptType getReceiptType() { return receiptType; }
    public void setReceiptType(BirdStockReceiptType receiptType) { this.receiptType = receiptType; }
    public BirdStockReceiptStatus getStatus() { return status; }
    public void setStatus(BirdStockReceiptStatus status) { this.status = status; }
    public LocalDate getReceiptDate() { return receiptDate; }
    public void setReceiptDate(LocalDate receiptDate) { this.receiptDate = receiptDate; }
    public UUID getProductionOrderId() { return productionOrderId; }
    public void setProductionOrderId(UUID productionOrderId) { this.productionOrderId = productionOrderId; }
    public String getProductionOrderNumber() { return productionOrderNumber; }
    public void setProductionOrderNumber(String productionOrderNumber) { this.productionOrderNumber = productionOrderNumber; }
    public UUID getDestinationLocationId() { return destinationLocationId; }
    public void setDestinationLocationId(UUID destinationLocationId) { this.destinationLocationId = destinationLocationId; }
    public String getDestinationLocationCode() { return destinationLocationCode; }
    public void setDestinationLocationCode(String destinationLocationCode) { this.destinationLocationCode = destinationLocationCode; }
    public String getDestinationLocationName() { return destinationLocationName; }
    public void setDestinationLocationName(String destinationLocationName) { this.destinationLocationName = destinationLocationName; }
    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
    public String getTruckPlateNumber() { return truckPlateNumber; }
    public void setTruckPlateNumber(String truckPlateNumber) { this.truckPlateNumber = truckPlateNumber; }
    public String getDeliveryReference() { return deliveryReference; }
    public void setDeliveryReference(String deliveryReference) { this.deliveryReference = deliveryReference; }
    public UUID getInitiatedById() { return initiatedById; }
    public void setInitiatedById(UUID initiatedById) { this.initiatedById = initiatedById; }
    public String getInitiatedByName() { return initiatedByName; }
    public void setInitiatedByName(String initiatedByName) { this.initiatedByName = initiatedByName; }
    public LocalDateTime getInitiatedAt() { return initiatedAt; }
    public void setInitiatedAt(LocalDateTime initiatedAt) { this.initiatedAt = initiatedAt; }
    public UUID getConfirmedById() { return confirmedById; }
    public void setConfirmedById(UUID confirmedById) { this.confirmedById = confirmedById; }
    public String getConfirmedByName() { return confirmedByName; }
    public void setConfirmedByName(String confirmedByName) { this.confirmedByName = confirmedByName; }
    public LocalDateTime getConfirmedAt() { return confirmedAt; }
    public void setConfirmedAt(LocalDateTime confirmedAt) { this.confirmedAt = confirmedAt; }
    public Boolean getHasDiscrepancy() { return hasDiscrepancy; }
    public void setHasDiscrepancy(Boolean hasDiscrepancy) { this.hasDiscrepancy = hasDiscrepancy; }
    public String getDiscrepancySummary() { return discrepancySummary; }
    public void setDiscrepancySummary(String discrepancySummary) { this.discrepancySummary = discrepancySummary; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public Integer getTotalExpectedHeads() { return totalExpectedHeads; }
    public void setTotalExpectedHeads(Integer totalExpectedHeads) { this.totalExpectedHeads = totalExpectedHeads; }
    public BigDecimal getTotalExpectedWeightKg() { return totalExpectedWeightKg; }
    public void setTotalExpectedWeightKg(BigDecimal totalExpectedWeightKg) { this.totalExpectedWeightKg = totalExpectedWeightKg; }
    public Integer getTotalReceivedHeads() { return totalReceivedHeads; }
    public void setTotalReceivedHeads(Integer totalReceivedHeads) { this.totalReceivedHeads = totalReceivedHeads; }
    public BigDecimal getTotalReceivedWeightKg() { return totalReceivedWeightKg; }
    public void setTotalReceivedWeightKg(BigDecimal totalReceivedWeightKg) { this.totalReceivedWeightKg = totalReceivedWeightKg; }
    public Integer getTotalVarianceHeads() { return totalVarianceHeads; }
    public void setTotalVarianceHeads(Integer totalVarianceHeads) { this.totalVarianceHeads = totalVarianceHeads; }
    public BigDecimal getTotalVarianceWeightKg() { return totalVarianceWeightKg; }
    public void setTotalVarianceWeightKg(BigDecimal totalVarianceWeightKg) { this.totalVarianceWeightKg = totalVarianceWeightKg; }
    public List<DetailResponse> getDetails() { return details; }
    public void setDetails(List<DetailResponse> details) { this.details = details; }
}
