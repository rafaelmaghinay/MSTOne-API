package com.mstiniofoodplant.mstone.dto.custody;

import com.mstiniofoodplant.mstone.enums.BirdStockCategory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class BirdStockTransferResponse {

    private UUID id;
    private String transferNumber;
    private UUID productId;
    private String productCode;
    private String productName;
    private BirdStockCategory stockCategory;
    private UUID fromLocationId;
    private String fromLocationName;
    private UUID toLocationId;
    private String toLocationName;
    private Integer headsTransferred;
    private BigDecimal weightKgTransferred;
    private String status;
    private UUID transferredById;
    private String transferredByName;
    private LocalDateTime transferredAt;
    private String remarks;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getTransferNumber() { return transferNumber; }
    public void setTransferNumber(String transferNumber) { this.transferNumber = transferNumber; }
    public UUID getProductId() { return productId; }
    public void setProductId(UUID productId) { this.productId = productId; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public BirdStockCategory getStockCategory() { return stockCategory; }
    public void setStockCategory(BirdStockCategory stockCategory) { this.stockCategory = stockCategory; }
    public UUID getFromLocationId() { return fromLocationId; }
    public void setFromLocationId(UUID fromLocationId) { this.fromLocationId = fromLocationId; }
    public String getFromLocationName() { return fromLocationName; }
    public void setFromLocationName(String fromLocationName) { this.fromLocationName = fromLocationName; }
    public UUID getToLocationId() { return toLocationId; }
    public void setToLocationId(UUID toLocationId) { this.toLocationId = toLocationId; }
    public String getToLocationName() { return toLocationName; }
    public void setToLocationName(String toLocationName) { this.toLocationName = toLocationName; }
    public Integer getHeadsTransferred() { return headsTransferred; }
    public void setHeadsTransferred(Integer headsTransferred) { this.headsTransferred = headsTransferred; }
    public BigDecimal getWeightKgTransferred() { return weightKgTransferred; }
    public void setWeightKgTransferred(BigDecimal weightKgTransferred) { this.weightKgTransferred = weightKgTransferred; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public UUID getTransferredById() { return transferredById; }
    public void setTransferredById(UUID transferredById) { this.transferredById = transferredById; }
    public String getTransferredByName() { return transferredByName; }
    public void setTransferredByName(String transferredByName) { this.transferredByName = transferredByName; }
    public LocalDateTime getTransferredAt() { return transferredAt; }
    public void setTransferredAt(LocalDateTime transferredAt) { this.transferredAt = transferredAt; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
