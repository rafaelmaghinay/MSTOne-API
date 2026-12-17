package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.enums.StockReceiptStatus;
import com.mstiniofoodplant.mstone.model.StockReceipt;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class StockReceiptResponse {
    private UUID id;
    private String receiptNumber;
    private String supplierName;
    private UUID supplierId;
    private UUID purchaseOrderId;
    private String purchaseOrderNumber;
    private LocalDate deliveryDate;
    private String deliveryReceiptNumber;
    private String invoiceNumber;
    private UUID receivedByEmployeeId;
    private String receivedByEmployeeNumber;
    private String receivedByEmployeeName;
    private UUID purchasedByEmployeeId;
    private String purchasedByEmployeeNumber;
    private String purchasedByEmployeeName;
    private UUID warehouseId;
    private String warehouseCode;
    private String warehouseName;
    private StockReceiptStatus status;
    private BigDecimal totalAmount;
    private String remarks;
    private LocalDateTime confirmedAt;
    private List<StockReceiptItemResponse> items = new ArrayList<>();
    private Integer itemCount = 0;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public StockReceiptResponse() {
    }

    public static StockReceiptResponse fromEntity(StockReceipt receipt) {
        if (receipt == null) return null;
        StockReceiptResponse r = new StockReceiptResponse();
        r.setId(receipt.getId());
        r.setReceiptNumber(receipt.getReceiptNumber());
        r.setSupplierName(receipt.getSupplierName());
        r.setSupplierId(receipt.getSupplierId());
        r.setPurchaseOrderId(receipt.getPurchaseOrderId());
        r.setPurchaseOrderNumber(receipt.getPurchaseOrderNumber());
        r.setDeliveryDate(receipt.getDeliveryDate());
        r.setDeliveryReceiptNumber(receipt.getDeliveryReceiptNumber());
        r.setInvoiceNumber(receipt.getInvoiceNumber());

        if (receipt.getReceivedBy() != null) {
            r.setReceivedByEmployeeId(receipt.getReceivedBy().getId());
            r.setReceivedByEmployeeNumber(receipt.getReceivedBy().getEmployeeNumber());
            String fullName = receipt.getReceivedBy().getFirstName() + " " + receipt.getReceivedBy().getLastName();
            r.setReceivedByEmployeeName(fullName.trim());
        }

        if (receipt.getPurchasedBy() != null) {
            r.setPurchasedByEmployeeId(receipt.getPurchasedBy().getId());
            r.setPurchasedByEmployeeNumber(receipt.getPurchasedBy().getEmployeeNumber());
            String fullName = receipt.getPurchasedBy().getFirstName() + " " + receipt.getPurchasedBy().getLastName();
            r.setPurchasedByEmployeeName(fullName.trim());
        }

        if (receipt.getWarehouse() != null) {
            r.setWarehouseId(receipt.getWarehouse().getId());
            r.setWarehouseCode(receipt.getWarehouse().getWarehouseCode());
            r.setWarehouseName(receipt.getWarehouse().getWarehouseName());
        }

        r.setStatus(receipt.getStatus());
        r.setTotalAmount(receipt.getTotalAmount());
        r.setRemarks(receipt.getRemarks());
        r.setConfirmedAt(receipt.getConfirmedAt());

        if (receipt.getItems() != null) {
            List<StockReceiptItemResponse> mappedItems = receipt.getItems().stream()
                    .map(StockReceiptItemResponse::fromEntity)
                    .collect(Collectors.toList());
            r.setItems(mappedItems);
            r.setItemCount(mappedItems.size());
        } else {
            r.setItemCount(0);
        }

        r.setCreatedAt(receipt.getCreatedAt());
        r.setUpdatedAt(receipt.getUpdatedAt());
        return r;
    }

    /**
     * Lightweight summary mapper for paginated list views.
     * Deliberately avoids touching lazy receipt.getItems() to eliminate N+1 queries.
     */
    public static StockReceiptResponse fromEntitySummary(StockReceipt receipt, int itemCount) {
        if (receipt == null) return null;
        StockReceiptResponse r = new StockReceiptResponse();
        r.setId(receipt.getId());
        r.setReceiptNumber(receipt.getReceiptNumber());
        r.setSupplierName(receipt.getSupplierName());
        r.setSupplierId(receipt.getSupplierId());
        r.setPurchaseOrderId(receipt.getPurchaseOrderId());
        r.setPurchaseOrderNumber(receipt.getPurchaseOrderNumber());
        r.setDeliveryDate(receipt.getDeliveryDate());
        r.setDeliveryReceiptNumber(receipt.getDeliveryReceiptNumber());
        r.setInvoiceNumber(receipt.getInvoiceNumber());

        if (receipt.getReceivedBy() != null) {
            r.setReceivedByEmployeeId(receipt.getReceivedBy().getId());
            r.setReceivedByEmployeeNumber(receipt.getReceivedBy().getEmployeeNumber());
            String fullName = receipt.getReceivedBy().getFirstName() + " " + receipt.getReceivedBy().getLastName();
            r.setReceivedByEmployeeName(fullName.trim());
        }

        if (receipt.getPurchasedBy() != null) {
            r.setPurchasedByEmployeeId(receipt.getPurchasedBy().getId());
            r.setPurchasedByEmployeeNumber(receipt.getPurchasedBy().getEmployeeNumber());
            String fullName = receipt.getPurchasedBy().getFirstName() + " " + receipt.getPurchasedBy().getLastName();
            r.setPurchasedByEmployeeName(fullName.trim());
        }

        if (receipt.getWarehouse() != null) {
            r.setWarehouseId(receipt.getWarehouse().getId());
            r.setWarehouseCode(receipt.getWarehouse().getWarehouseCode());
            r.setWarehouseName(receipt.getWarehouse().getWarehouseName());
        }

        r.setStatus(receipt.getStatus());
        r.setTotalAmount(receipt.getTotalAmount());
        r.setRemarks(receipt.getRemarks());
        r.setConfirmedAt(receipt.getConfirmedAt());
        r.setItems(new ArrayList<>());
        r.setItemCount(Math.max(0, itemCount));
        r.setCreatedAt(receipt.getCreatedAt());
        r.setUpdatedAt(receipt.getUpdatedAt());
        return r;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public String getReceivedByEmployeeNumber() {
        return receivedByEmployeeNumber;
    }

    public void setReceivedByEmployeeNumber(String receivedByEmployeeNumber) {
        this.receivedByEmployeeNumber = receivedByEmployeeNumber;
    }

    public String getReceivedByEmployeeName() {
        return receivedByEmployeeName;
    }

    public void setReceivedByEmployeeName(String receivedByEmployeeName) {
        this.receivedByEmployeeName = receivedByEmployeeName;
    }

    public UUID getPurchasedByEmployeeId() {
        return purchasedByEmployeeId;
    }

    public void setPurchasedByEmployeeId(UUID purchasedByEmployeeId) {
        this.purchasedByEmployeeId = purchasedByEmployeeId;
    }

    public String getPurchasedByEmployeeNumber() {
        return purchasedByEmployeeNumber;
    }

    public void setPurchasedByEmployeeNumber(String purchasedByEmployeeNumber) {
        this.purchasedByEmployeeNumber = purchasedByEmployeeNumber;
    }

    public String getPurchasedByEmployeeName() {
        return purchasedByEmployeeName;
    }

    public void setPurchasedByEmployeeName(String purchasedByEmployeeName) {
        this.purchasedByEmployeeName = purchasedByEmployeeName;
    }

    public UUID getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(UUID warehouseId) {
        this.warehouseId = warehouseId;
    }

    public String getWarehouseCode() {
        return warehouseCode;
    }

    public void setWarehouseCode(String warehouseCode) {
        this.warehouseCode = warehouseCode;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public void setWarehouseName(String warehouseName) {
        this.warehouseName = warehouseName;
    }

    public StockReceiptStatus getStatus() {
        return status;
    }

    public void setStatus(StockReceiptStatus status) {
        this.status = status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getConfirmedAt() {
        return confirmedAt;
    }

    public void setConfirmedAt(LocalDateTime confirmedAt) {
        this.confirmedAt = confirmedAt;
    }

    public List<StockReceiptItemResponse> getItems() {
        return items;
    }

    public void setItems(List<StockReceiptItemResponse> items) {
        this.items = items;
    }

    public Integer getItemCount() {
        return itemCount;
    }

    public void setItemCount(Integer itemCount) {
        this.itemCount = itemCount;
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
}
