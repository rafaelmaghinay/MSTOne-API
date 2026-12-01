package com.mstiniofoodplant.mstone.dto.custody;

import com.mstiniofoodplant.mstone.enums.BirdStockReceiptType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class BirdStockReceiptRequest {

    @NotNull(message = "Receipt type is required")
    private BirdStockReceiptType receiptType;

    private LocalDate receiptDate;

    @NotNull(message = "Destination location is required")
    private UUID destinationLocationId;

    private String supplierName;
    private String truckPlateNumber;
    private String deliveryReference;
    private String remarks;

    /**
     * When true (default for live deliveries and opening balances), posts immediately to ledger.
     * When false, saves as PENDING_CONFIRMATION for later custodian confirmation.
     */
    private Boolean confirmImmediately = true;

    @NotEmpty(message = "At least one receipt line item is required")
    @Valid
    private List<DetailItem> details;

    public static class DetailItem {
        @NotNull(message = "Product ID is required")
        private UUID productId;
        private UUID locationId; // optional override of header destinationLocationId
        private Integer expectedHeads;
        private BigDecimal expectedWeightKg;
        private Integer receivedHeads;
        private BigDecimal receivedWeightKg;
        private String remarks;

        public UUID getProductId() { return productId; }
        public void setProductId(UUID productId) { this.productId = productId; }
        public UUID getLocationId() { return locationId; }
        public void setLocationId(UUID locationId) { this.locationId = locationId; }
        public Integer getExpectedHeads() { return expectedHeads; }
        public void setExpectedHeads(Integer expectedHeads) { this.expectedHeads = expectedHeads; }
        public BigDecimal getExpectedWeightKg() { return expectedWeightKg; }
        public void setExpectedWeightKg(BigDecimal expectedWeightKg) { this.expectedWeightKg = expectedWeightKg; }
        public Integer getReceivedHeads() { return receivedHeads; }
        public void setReceivedHeads(Integer receivedHeads) { this.receivedHeads = receivedHeads; }
        public BigDecimal getReceivedWeightKg() { return receivedWeightKg; }
        public void setReceivedWeightKg(BigDecimal receivedWeightKg) { this.receivedWeightKg = receivedWeightKg; }
        public String getRemarks() { return remarks; }
        public void setRemarks(String remarks) { this.remarks = remarks; }
    }

    public BirdStockReceiptType getReceiptType() { return receiptType; }
    public void setReceiptType(BirdStockReceiptType receiptType) { this.receiptType = receiptType; }
    public LocalDate getReceiptDate() { return receiptDate; }
    public void setReceiptDate(LocalDate receiptDate) { this.receiptDate = receiptDate; }
    public UUID getDestinationLocationId() { return destinationLocationId; }
    public void setDestinationLocationId(UUID destinationLocationId) { this.destinationLocationId = destinationLocationId; }
    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
    public String getTruckPlateNumber() { return truckPlateNumber; }
    public void setTruckPlateNumber(String truckPlateNumber) { this.truckPlateNumber = truckPlateNumber; }
    public String getDeliveryReference() { return deliveryReference; }
    public void setDeliveryReference(String deliveryReference) { this.deliveryReference = deliveryReference; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public Boolean getConfirmImmediately() { return confirmImmediately; }
    public void setConfirmImmediately(Boolean confirmImmediately) { this.confirmImmediately = confirmImmediately; }
    public List<DetailItem> getDetails() { return details; }
    public void setDetails(List<DetailItem> details) { this.details = details; }
}
