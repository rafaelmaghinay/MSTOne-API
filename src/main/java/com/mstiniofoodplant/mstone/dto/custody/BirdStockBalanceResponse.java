package com.mstiniofoodplant.mstone.dto.custody;

import com.mstiniofoodplant.mstone.enums.BirdStockCategory;
import com.mstiniofoodplant.mstone.enums.BirdStockLocationType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class BirdStockBalanceResponse {

    private UUID id;
    private UUID productId;
    private String productCode;
    private String productName;
    private BirdStockCategory stockCategory;
    private String classification;
    private UUID locationId;
    private String locationCode;
    private String locationName;
    private BirdStockLocationType locationType;
    private String temperatureZone;
    private Integer headsOnHand;
    private BigDecimal weightKgOnHand;
    private BigDecimal averageWeightPerHeadKg;
    private LocalDateTime lastMovementAt;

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

    public String getClassification() { return classification; }
    public void setClassification(String classification) { this.classification = classification; }

    public UUID getLocationId() { return locationId; }
    public void setLocationId(UUID locationId) { this.locationId = locationId; }

    public String getLocationCode() { return locationCode; }
    public void setLocationCode(String locationCode) { this.locationCode = locationCode; }

    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }

    public BirdStockLocationType getLocationType() { return locationType; }
    public void setLocationType(BirdStockLocationType locationType) { this.locationType = locationType; }

    public String getTemperatureZone() { return temperatureZone; }
    public void setTemperatureZone(String temperatureZone) { this.temperatureZone = temperatureZone; }

    public Integer getHeadsOnHand() { return headsOnHand; }
    public void setHeadsOnHand(Integer headsOnHand) { this.headsOnHand = headsOnHand; }

    public BigDecimal getWeightKgOnHand() { return weightKgOnHand; }
    public void setWeightKgOnHand(BigDecimal weightKgOnHand) { this.weightKgOnHand = weightKgOnHand; }

    public BigDecimal getAverageWeightPerHeadKg() { return averageWeightPerHeadKg; }
    public void setAverageWeightPerHeadKg(BigDecimal averageWeightPerHeadKg) { this.averageWeightPerHeadKg = averageWeightPerHeadKg; }

    public LocalDateTime getLastMovementAt() { return lastMovementAt; }
    public void setLastMovementAt(LocalDateTime lastMovementAt) { this.lastMovementAt = lastMovementAt; }
}
