package com.mstiniofoodplant.mstone.dto.custody;

import com.mstiniofoodplant.mstone.enums.BirdStockReleaseType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class BirdStockReleaseRequest {

    @NotNull(message = "Release type is required")
    private BirdStockReleaseType releaseType;

    private LocalDate releaseDate;

    @NotNull(message = "Source location is required")
    private UUID sourceLocationId;

    private UUID productionOrderId; // used when releaseType == ISSUE_TO_PRODUCTION
    private String recipientName;
    private String destination;
    private String truckPlateNumber;
    private String dispatchReference;
    private String authorizedBy;
    private String remarks;

    @NotEmpty(message = "At least one release line item is required")
    @Valid
    private List<DetailItem> details;

    public static class DetailItem {
        @NotNull(message = "Product ID is required")
        private UUID productId;
        private UUID locationId; // optional override
        private Integer headsReleased;
        private BigDecimal weightKgReleased;
        private String remarks;

        public UUID getProductId() { return productId; }
        public void setProductId(UUID productId) { this.productId = productId; }
        public UUID getLocationId() { return locationId; }
        public void setLocationId(UUID locationId) { this.locationId = locationId; }
        public Integer getHeadsReleased() { return headsReleased; }
        public void setHeadsReleased(Integer headsReleased) { this.headsReleased = headsReleased; }
        public BigDecimal getWeightKgReleased() { return weightKgReleased; }
        public void setWeightKgReleased(BigDecimal weightKgReleased) { this.weightKgReleased = weightKgReleased; }
        public String getRemarks() { return remarks; }
        public void setRemarks(String remarks) { this.remarks = remarks; }
    }

    public BirdStockReleaseType getReleaseType() { return releaseType; }
    public void setReleaseType(BirdStockReleaseType releaseType) { this.releaseType = releaseType; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }
    public UUID getSourceLocationId() { return sourceLocationId; }
    public void setSourceLocationId(UUID sourceLocationId) { this.sourceLocationId = sourceLocationId; }
    public UUID getProductionOrderId() { return productionOrderId; }
    public void setProductionOrderId(UUID productionOrderId) { this.productionOrderId = productionOrderId; }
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
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public List<DetailItem> getDetails() { return details; }
    public void setDetails(List<DetailItem> details) { this.details = details; }
}
