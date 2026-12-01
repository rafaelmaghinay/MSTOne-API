package com.mstiniofoodplant.mstone.dto.custody;

import com.mstiniofoodplant.mstone.enums.BirdStockCategory;
import com.mstiniofoodplant.mstone.enums.BirdStockMovementType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class BirdStockMovementResponse {

    private UUID id;
    private String movementNumber;
    private UUID productId;
    private String productCode;
    private String productName;
    private BirdStockCategory stockCategory;
    private UUID locationId;
    private String locationCode;
    private String locationName;
    private BirdStockMovementType movementType;
    private String direction;
    private Integer headsDelta;
    private BigDecimal weightKgDelta;
    private Integer balanceHeadsAfter;
    private BigDecimal balanceWeightKgAfter;
    private String referenceType;
    private UUID referenceId;
    private String referenceNumber;
    private UUID productionOrderId;
    private String productionOrderNumber;
    private UUID performedById;
    private String performedByName;
    private LocalDateTime movementDate;
    private String remarks;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getMovementNumber() { return movementNumber; }
    public void setMovementNumber(String movementNumber) { this.movementNumber = movementNumber; }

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

    public String getLocationCode() { return locationCode; }
    public void setLocationCode(String locationCode) { this.locationCode = locationCode; }

    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }

    public BirdStockMovementType getMovementType() { return movementType; }
    public void setMovementType(BirdStockMovementType movementType) { this.movementType = movementType; }

    public String getDirection() { return direction; }
    public void setDirection(String direction) { this.direction = direction; }

    public Integer getHeadsDelta() { return headsDelta; }
    public void setHeadsDelta(Integer headsDelta) { this.headsDelta = headsDelta; }

    public BigDecimal getWeightKgDelta() { return weightKgDelta; }
    public void setWeightKgDelta(BigDecimal weightKgDelta) { this.weightKgDelta = weightKgDelta; }

    public Integer getBalanceHeadsAfter() { return balanceHeadsAfter; }
    public void setBalanceHeadsAfter(Integer balanceHeadsAfter) { this.balanceHeadsAfter = balanceHeadsAfter; }

    public BigDecimal getBalanceWeightKgAfter() { return balanceWeightKgAfter; }
    public void setBalanceWeightKgAfter(BigDecimal balanceWeightKgAfter) { this.balanceWeightKgAfter = balanceWeightKgAfter; }

    public String getReferenceType() { return referenceType; }
    public void setReferenceType(String referenceType) { this.referenceType = referenceType; }

    public UUID getReferenceId() { return referenceId; }
    public void setReferenceId(UUID referenceId) { this.referenceId = referenceId; }

    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }

    public UUID getProductionOrderId() { return productionOrderId; }
    public void setProductionOrderId(UUID productionOrderId) { this.productionOrderId = productionOrderId; }

    public String getProductionOrderNumber() { return productionOrderNumber; }
    public void setProductionOrderNumber(String productionOrderNumber) { this.productionOrderNumber = productionOrderNumber; }

    public UUID getPerformedById() { return performedById; }
    public void setPerformedById(UUID performedById) { this.performedById = performedById; }

    public String getPerformedByName() { return performedByName; }
    public void setPerformedByName(String performedByName) { this.performedByName = performedByName; }

    public LocalDateTime getMovementDate() { return movementDate; }
    public void setMovementDate(LocalDateTime movementDate) { this.movementDate = movementDate; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
