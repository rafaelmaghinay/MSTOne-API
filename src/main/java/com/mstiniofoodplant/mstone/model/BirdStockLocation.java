package com.mstiniofoodplant.mstone.model;

import com.mstiniofoodplant.mstone.enums.BirdStockLocationType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "bird_stock_locations")
public class BirdStockLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "location_code", length = 50, nullable = false, unique = true)
    private String locationCode;

    @Column(name = "location_name", length = 150, nullable = false)
    private String locationName;

    @Enumerated(EnumType.STRING)
    @Column(name = "location_type", length = 30, nullable = false)
    private BirdStockLocationType locationType;

    @Column(name = "temperature_zone", length = 50)
    private String temperatureZone;

    @Column(name = "capacity_heads")
    private Integer capacityHeads;

    @Column(name = "capacity_weight_kg", precision = 12, scale = 3)
    private BigDecimal capacityWeightKg;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public BirdStockLocation() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (isActive == null) isActive = true;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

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
