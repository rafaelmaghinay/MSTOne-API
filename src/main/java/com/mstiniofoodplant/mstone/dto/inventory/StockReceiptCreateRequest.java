package com.mstiniofoodplant.mstone.dto.inventory;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class StockReceiptCreateRequest {

    private String receiptNumber;

    @NotBlank(message = "Supplier name is required")
    @Size(max = 150, message = "Supplier name must not exceed 150 characters")
    private String supplierName;

    private UUID supplierId;

    private UUID purchaseOrderId;

    @Size(max = 100, message = "Purchase order number must not exceed 100 characters")
    private String purchaseOrderNumber;

    @NotNull(message = "Delivery date is required")
    private LocalDate deliveryDate = LocalDate.now();

    @Size(max = 100, message = "Delivery receipt number must not exceed 100 characters")
    private String deliveryReceiptNumber;

    @Size(max = 100, message = "Invoice number must not exceed 100 characters")
    private String invoiceNumber;

    private UUID receivedByEmployeeId;

    private UUID purchasedByEmployeeId;

    @NotNull(message = "Destination warehouse ID is required")
    private UUID warehouseId;

    private String remarks;

    @NotEmpty(message = "At least one item is required in the stock receipt")
    @Valid
    private List<StockReceiptItemRequest> items = new ArrayList<>();

    public StockReceiptCreateRequest() {
    }

    public String getReceiptNumber() {
        return receiptNumber;
    }

    public void setReceiptNumber(String receiptNumber) {
        this.receiptNumber = receiptNumber;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public UUID getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(UUID supplierId) {
        this.supplierId = supplierId;
    }

    public UUID getPurchaseOrderId() {
        return purchaseOrderId;
    }

    public void setPurchaseOrderId(UUID purchaseOrderId) {
        this.purchaseOrderId = purchaseOrderId;
    }

    public String getPurchaseOrderNumber() {
        return purchaseOrderNumber;
    }

    public void setPurchaseOrderNumber(String purchaseOrderNumber) {
        this.purchaseOrderNumber = purchaseOrderNumber;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public String getDeliveryReceiptNumber() {
        return deliveryReceiptNumber;
    }

    public void setDeliveryReceiptNumber(String deliveryReceiptNumber) {
        this.deliveryReceiptNumber = deliveryReceiptNumber;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public UUID getReceivedByEmployeeId() {
        return receivedByEmployeeId;
    }

    public void setReceivedByEmployeeId(UUID receivedByEmployeeId) {
        this.receivedByEmployeeId = receivedByEmployeeId;
    }

    public UUID getPurchasedByEmployeeId() {
        return purchasedByEmployeeId;
    }

    public void setPurchasedByEmployeeId(UUID purchasedByEmployeeId) {
        this.purchasedByEmployeeId = purchasedByEmployeeId;
    }

    public UUID getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(UUID warehouseId) {
        this.warehouseId = warehouseId;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public List<StockReceiptItemRequest> getItems() {
        return items;
    }

    public void setItems(List<StockReceiptItemRequest> items) {
        this.items = items;
    }
}
