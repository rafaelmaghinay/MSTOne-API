package com.mstiniofoodplant.mstone.dto.custody;

import com.mstiniofoodplant.mstone.enums.BirdStockCategory;
import com.mstiniofoodplant.mstone.enums.BirdStockReleaseStatus;
import com.mstiniofoodplant.mstone.enums.BirdStockReleaseType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class BirdStockReleaseResponse {

    private UUID id;
    private String releaseNumber;
    private BirdStockReleaseType releaseType;
    private BirdStockReleaseStatus status;
    private LocalDate releaseDate;
    private UUID sourceLocationId;
    private String sourceLocationCode;
    private String sourceLocationName;
    private UUID productionOrderId;
    private String productionOrderNumber;
    private String recipientName;
    private String destination;
    private String truckPlateNumber;
    private String dispatchReference;
    private String authorizedBy;
    private UUID releasedById;
    private String releasedByName;
    private LocalDateTime releasedAt;
    private String remarks;
    private Integer totalHeadsReleased;
    private BigDecimal totalWeightKgReleased;
    private List<DetailResponse> details;

    public static class DetailResponse {
        private UUID id;
        private UUID productId;
        private String productCode;
        private String productName;
        private BirdStockCategory stockCategory;
        private UUID locationId;
        private String locationName;
        private Integer headsReleased;
        private BigDecimal weightKgReleased;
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
        public Integer getHeadsReleased() { return headsReleased; }
        public void setHeadsReleased(Integer headsReleased) { this.headsReleased = headsReleased; }
        public BigDecimal getWeightKgReleased() { return weightKgReleased; }
        public void setWeightKgReleased(BigDecimal weightKgReleased) { this.weightKgReleased = weightKgReleased; }
        public String getRemarks() { return remarks; }
        public void setRemarks(String remarks) { this.remarks = remarks; }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getReleaseNumber() { return releaseNumber; }
    public void setReleaseNumber(String releaseNumber) { this.releaseNumber = releaseNumber; }
    public BirdStockReleaseType getReleaseType() { return releaseType; }
    public void setReleaseType(BirdStockReleaseType releaseType) { this.releaseType = releaseType; }
    public BirdStockReleaseStatus getStatus() { return status; }
    public void setStatus(BirdStockReleaseStatus status) { this.status = status; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }
    public UUID getSourceLocationId() { return sourceLocationId; }
    public void setSourceLocationId(UUID sourceLocationId) { this.sourceLocationId = sourceLocationId; }
    public String getSourceLocationCode() { return sourceLocationCode; }
    public void setSourceLocationCode(String sourceLocationCode) { this.sourceLocationCode = sourceLocationCode; }
    public String getSourceLocationName() { return sourceLocationName; }
    public void setSourceLocationName(String sourceLocationName) { this.sourceLocationName = sourceLocationName; }
    public UUID getProductionOrderId() { return productionOrderId; }
    public void setProductionOrderId(UUID productionOrderId) { this.productionOrderId = productionOrderId; }
    public String getProductionOrderNumber() { return productionOrderNumber; }
    public void setProductionOrderNumber(String productionOrderNumber) { this.productionOrderNumber = productionOrderNumber; }
    public String getRecipientName() { return recipientName; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getTruckPlateNumber() { return truckPlateNumber; }
    public void setTruckPlateNumber(String truckPlateNumber) { this.truckPlateNumber = truckPlateNumber; }
    public String getDispatchReference() { return dispatchReference; }
    public void setDispatchReference(String dispatchReference) { this.dispatchReference = dispatchReference; }
    public String getAuthorizedBy() { return authorizedBy; }
    public void setAuthorizedBy(String authorizedBy) { this.authorizedBy = authorizedBy; }
    public UUID getReleasedById() { return releasedById; }
    public void setReleasedById(UUID releasedById) { this.releasedById = releasedById; }
    public String getReleasedByName() { return releasedByName; }
    public void setReleasedByName(String releasedByName) { this.releasedByName = releasedByName; }
    public LocalDateTime getReleasedAt() { return releasedAt; }
    public void setReleasedAt(LocalDateTime releasedAt) { this.releasedAt = releasedAt; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public Integer getTotalHeadsReleased() { return totalHeadsReleased; }
    public void setTotalHeadsReleased(Integer totalHeadsReleased) { this.totalHeadsReleased = totalHeadsReleased; }
    public BigDecimal getTotalWeightKgReleased() { return totalWeightKgReleased; }
    public void setTotalWeightKgReleased(BigDecimal totalWeightKgReleased) { this.totalWeightKgReleased = totalWeightKgReleased; }
    public List<DetailResponse> getDetails() { return details; }
    public void setDetails(List<DetailResponse> details) { this.details = details; }
}
