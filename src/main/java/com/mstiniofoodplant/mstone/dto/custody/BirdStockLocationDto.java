package com.mstiniofoodplant.mstone.dto.custody;

import com.mstiniofoodplant.mstone.enums.BirdStockLocationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class BirdStockLocationDto {

    private UUID id;

    @NotBlank(message = "Location code is required")
    private String locationCode;

    @NotBlank(message = "Location name is required")
    private String locationName;

    @NotNull(message = "Location type is required")
    private BirdStockLocationType locationType;

    private String temperatureZone;
    private Integer capacityHeads;
    private BigDecimal capacityWeightKg;
    private String description;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getLocationCode() { return locationCode; }
    public void setLocationCode(String locationCode) { this.locationCode = locationCode; }

    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }

    public BirdStockLocationType getLocationType() { return locationType; }
    public void setLocationType(BirdStockLocationType locationType) { this.locationType = locationType; }

    public String getTemperatureZone() { return temperatureZone; }
    public void setTemperatureZone(String temperatureZone) { this.temperatureZone = temperatureZone; }

    public Integer getCapacityHeads() { return capacityHeads; }
    public void setCapacityHeads(Integer capacityHeads) { this.capacityHeads = capacityHeads; }

    public BigDecimal getCapacityWeightKg() { return capacityWeightKg; }
    public void setCapacityWeightKg(BigDecimal capacityWeightKg) { this.capacityWeightKg = capacityWeightKg; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
