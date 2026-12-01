package com.mstiniofoodplant.mstone.dto.custody;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class BirdStockCustodyDashboardResponse {

    private LocalDate asOfDate;
    private Integer totalLiveHeadsOnHand;
    private BigDecimal totalLiveWeightKgOnHand;
    private Integer totalDressedHeadsOnHand;
    private BigDecimal totalDressedWeightKgOnHand;
    private Integer totalFcaHeadsOnHand;
    private BigDecimal totalFcaWeightKgOnHand;
    private Integer marinationBatchesCuringCount;
    private Integer marinationBatchesReadyForReleaseCount;
    private Integer marinationBatchesNearlyCompleteCount;
    private Integer pendingHandoverConfirmationsCount;
    private Integer eligibleValidatedOrdersForHandoverCount;
    private Integer pendingAdjustmentsCount;
    private Integer activeDiscrepanciesCount;
    private Integer todayReceiptsCount;
    private Integer todayReleasesCount;
    private BigDecimal todayReceivedWeightKg;
    private BigDecimal todayDispatchedWeightKg;
    private List<ProductSummary> productSummaries;
    private List<LocationSummary> locationSummaries;
    private List<BirdStockMovementResponse> recentMovements;
    private List<MarinationBatchResponse> activeMarinationBatches;

    public static class ProductSummary {
        private String productCode;
        private String productName;
        private String stockCategory;
        private String classification;
        private Integer totalHeads;
        private BigDecimal totalWeightKg;

        public String getProductCode() { return productCode; }
        public void setProductCode(String productCode) { this.productCode = productCode; }
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        public String getStockCategory() { return stockCategory; }
        public void setStockCategory(String stockCategory) { this.stockCategory = stockCategory; }
        public String getClassification() { return classification; }
        public void setClassification(String classification) { this.classification = classification; }
        public Integer getTotalHeads() { return totalHeads; }
        public void setTotalHeads(Integer totalHeads) { this.totalHeads = totalHeads; }
        public BigDecimal getTotalWeightKg() { return totalWeightKg; }
        public void setTotalWeightKg(BigDecimal totalWeightKg) { this.totalWeightKg = totalWeightKg; }
    }

    public static class LocationSummary {
        private String locationCode;
        private String locationName;
        private String locationType;
        private String temperatureZone;
        private Integer totalHeads;
        private BigDecimal totalWeightKg;
        private Integer capacityHeads;
        private BigDecimal capacityWeightKg;

        public String getLocationCode() { return locationCode; }
        public void setLocationCode(String locationCode) { this.locationCode = locationCode; }
        public String getLocationName() { return locationName; }
        public void setLocationName(String locationName) { this.locationName = locationName; }
        public String getLocationType() { return locationType; }
        public void setLocationType(String locationType) { this.locationType = locationType; }
        public String getTemperatureZone() { return temperatureZone; }
        public void setTemperatureZone(String temperatureZone) { this.temperatureZone = temperatureZone; }
        public Integer getTotalHeads() { return totalHeads; }
        public void setTotalHeads(Integer totalHeads) { this.totalHeads = totalHeads; }
        public BigDecimal getTotalWeightKg() { return totalWeightKg; }
        public void setTotalWeightKg(BigDecimal totalWeightKg) { this.totalWeightKg = totalWeightKg; }
        public Integer getCapacityHeads() { return capacityHeads; }
        public void setCapacityHeads(Integer capacityHeads) { this.capacityHeads = capacityHeads; }
        public BigDecimal getCapacityWeightKg() { return capacityWeightKg; }
        public void setCapacityWeightKg(BigDecimal capacityWeightKg) { this.capacityWeightKg = capacityWeightKg; }
    }

    public LocalDate getAsOfDate() { return asOfDate; }
    public void setAsOfDate(LocalDate asOfDate) { this.asOfDate = asOfDate; }
    public Integer getTotalLiveHeadsOnHand() { return totalLiveHeadsOnHand; }
    public void setTotalLiveHeadsOnHand(Integer totalLiveHeadsOnHand) { this.totalLiveHeadsOnHand = totalLiveHeadsOnHand; }
    public BigDecimal getTotalLiveWeightKgOnHand() { return totalLiveWeightKgOnHand; }
    public void setTotalLiveWeightKgOnHand(BigDecimal totalLiveWeightKgOnHand) { this.totalLiveWeightKgOnHand = totalLiveWeightKgOnHand; }
    public Integer getTotalDressedHeadsOnHand() { return totalDressedHeadsOnHand; }
    public void setTotalDressedHeadsOnHand(Integer totalDressedHeadsOnHand) { this.totalDressedHeadsOnHand = totalDressedHeadsOnHand; }
    public BigDecimal getTotalDressedWeightKgOnHand() { return totalDressedWeightKgOnHand; }
    public void setTotalDressedWeightKgOnHand(BigDecimal totalDressedWeightKgOnHand) { this.totalDressedWeightKgOnHand = totalDressedWeightKgOnHand; }
    public Integer getTotalFcaHeadsOnHand() { return totalFcaHeadsOnHand; }
    public void setTotalFcaHeadsOnHand(Integer totalFcaHeadsOnHand) { this.totalFcaHeadsOnHand = totalFcaHeadsOnHand; }
    public BigDecimal getTotalFcaWeightKgOnHand() { return totalFcaWeightKgOnHand; }
    public void setTotalFcaWeightKgOnHand(BigDecimal totalFcaWeightKgOnHand) { this.totalFcaWeightKgOnHand = totalFcaWeightKgOnHand; }
    public Integer getMarinationBatchesCuringCount() { return marinationBatchesCuringCount; }
    public void setMarinationBatchesCuringCount(Integer marinationBatchesCuringCount) { this.marinationBatchesCuringCount = marinationBatchesCuringCount; }
    public Integer getMarinationBatchesReadyForReleaseCount() { return marinationBatchesReadyForReleaseCount; }
    public void setMarinationBatchesReadyForReleaseCount(Integer marinationBatchesReadyForReleaseCount) { this.marinationBatchesReadyForReleaseCount = marinationBatchesReadyForReleaseCount; }
    public Integer getMarinationBatchesNearlyCompleteCount() { return marinationBatchesNearlyCompleteCount; }
    public void setMarinationBatchesNearlyCompleteCount(Integer marinationBatchesNearlyCompleteCount) { this.marinationBatchesNearlyCompleteCount = marinationBatchesNearlyCompleteCount; }
    public Integer getPendingHandoverConfirmationsCount() { return pendingHandoverConfirmationsCount; }
    public void setPendingHandoverConfirmationsCount(Integer pendingHandoverConfirmationsCount) { this.pendingHandoverConfirmationsCount = pendingHandoverConfirmationsCount; }
    public Integer getEligibleValidatedOrdersForHandoverCount() { return eligibleValidatedOrdersForHandoverCount; }
    public void setEligibleValidatedOrdersForHandoverCount(Integer eligibleValidatedOrdersForHandoverCount) { this.eligibleValidatedOrdersForHandoverCount = eligibleValidatedOrdersForHandoverCount; }
    public Integer getPendingAdjustmentsCount() { return pendingAdjustmentsCount; }
    public void setPendingAdjustmentsCount(Integer pendingAdjustmentsCount) { this.pendingAdjustmentsCount = pendingAdjustmentsCount; }
    public Integer getActiveDiscrepanciesCount() { return activeDiscrepanciesCount; }
    public void setActiveDiscrepanciesCount(Integer activeDiscrepanciesCount) { this.activeDiscrepanciesCount = activeDiscrepanciesCount; }
    public Integer getTodayReceiptsCount() { return todayReceiptsCount; }
    public void setTodayReceiptsCount(Integer todayReceiptsCount) { this.todayReceiptsCount = todayReceiptsCount; }
    public Integer getTodayReleasesCount() { return todayReleasesCount; }
    public void setTodayReleasesCount(Integer todayReleasesCount) { this.todayReleasesCount = todayReleasesCount; }
    public BigDecimal getTodayReceivedWeightKg() { return todayReceivedWeightKg; }
    public void setTodayReceivedWeightKg(BigDecimal todayReceivedWeightKg) { this.todayReceivedWeightKg = todayReceivedWeightKg; }
    public BigDecimal getTodayDispatchedWeightKg() { return todayDispatchedWeightKg; }
    public void setTodayDispatchedWeightKg(BigDecimal todayDispatchedWeightKg) { this.todayDispatchedWeightKg = todayDispatchedWeightKg; }
    public List<ProductSummary> getProductSummaries() { return productSummaries; }
    public void setProductSummaries(List<ProductSummary> productSummaries) { this.productSummaries = productSummaries; }
    public List<LocationSummary> getLocationSummaries() { return locationSummaries; }
    public void setLocationSummaries(List<LocationSummary> locationSummaries) { this.locationSummaries = locationSummaries; }
    public List<BirdStockMovementResponse> getRecentMovements() { return recentMovements; }
    public void setRecentMovements(List<BirdStockMovementResponse> recentMovements) { this.recentMovements = recentMovements; }
    public List<MarinationBatchResponse> getActiveMarinationBatches() { return activeMarinationBatches; }
    public void setActiveMarinationBatches(List<MarinationBatchResponse> activeMarinationBatches) { this.activeMarinationBatches = activeMarinationBatches; }
}
