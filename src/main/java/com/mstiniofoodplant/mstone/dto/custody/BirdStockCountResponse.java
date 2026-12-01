package com.mstiniofoodplant.mstone.dto.custody;

import com.mstiniofoodplant.mstone.enums.BirdStockCategory;
import com.mstiniofoodplant.mstone.enums.BirdStockCountStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class BirdStockCountResponse {

    private UUID id;
    private String countNumber;
    private LocalDate countDate;
    private String stockCategory;
    private UUID locationId;
    private String locationName;
    private BirdStockCountStatus status;
    private UUID countedById;
    private String countedByName;
    private LocalDateTime finalizedAt;
    private Boolean hasDiscrepancy;
    private Integer totalVarianceHeads;
    private BigDecimal totalVarianceWeightKg;
    private String remarks;
    private Integer generatedAdjustmentsCount;
    private List<DetailResponse> details;

    public static class DetailResponse {
        private UUID id;
        private UUID productId;
        private String productCode;
        private String productName;
        private BirdStockCategory stockCategory;
        private UUID locationId;
        private String locationName;
        private Integer systemHeads;
        private BigDecimal systemWeightKg;
        private Integer countedHeads;
        private BigDecimal countedWeightKg;
        private Integer varianceHeads;
        private BigDecimal varianceWeightKg;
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
        public Integer getSystemHeads() { return systemHeads; }
        public void setSystemHeads(Integer systemHeads) { this.systemHeads = systemHeads; }
        public BigDecimal getSystemWeightKg() { return systemWeightKg; }
        public void setSystemWeightKg(BigDecimal systemWeightKg) { this.systemWeightKg = systemWeightKg; }
        public Integer getCountedHeads() { return countedHeads; }
        public void setCountedHeads(Integer countedHeads) { this.countedHeads = countedHeads; }
        public BigDecimal getCountedWeightKg() { return countedWeightKg; }
        public void setCountedWeightKg(BigDecimal countedWeightKg) { this.countedWeightKg = countedWeightKg; }
        public Integer getVarianceHeads() { return varianceHeads; }
        public void setVarianceHeads(Integer varianceHeads) { this.varianceHeads = varianceHeads; }
        public BigDecimal getVarianceWeightKg() { return varianceWeightKg; }
        public void setVarianceWeightKg(BigDecimal varianceWeightKg) { this.varianceWeightKg = varianceWeightKg; }
        public String getRemarks() { return remarks; }
        public void setRemarks(String remarks) { this.remarks = remarks; }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getCountNumber() { return countNumber; }
    public void setCountNumber(String countNumber) { this.countNumber = countNumber; }
    public LocalDate getCountDate() { return countDate; }
    public void setCountDate(LocalDate countDate) { this.countDate = countDate; }
    public String getStockCategory() { return stockCategory; }
    public void setStockCategory(String stockCategory) { this.stockCategory = stockCategory; }
    public UUID getLocationId() { return locationId; }
    public void setLocationId(UUID locationId) { this.locationId = locationId; }
    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }
    public BirdStockCountStatus getStatus() { return status; }
    public void setStatus(BirdStockCountStatus status) { this.status = status; }
    public UUID getCountedById() { return countedById; }
    public void setCountedById(UUID countedById) { this.countedById = countedById; }
    public String getCountedByName() { return countedByName; }
    public void setCountedByName(String countedByName) { this.countedByName = countedByName; }
    public LocalDateTime getFinalizedAt() { return finalizedAt; }
    public void setFinalizedAt(LocalDateTime finalizedAt) { this.finalizedAt = finalizedAt; }
    public Boolean getHasDiscrepancy() { return hasDiscrepancy; }
    public void setHasDiscrepancy(Boolean hasDiscrepancy) { this.hasDiscrepancy = hasDiscrepancy; }
    public Integer getTotalVarianceHeads() { return totalVarianceHeads; }
    public void setTotalVarianceHeads(Integer totalVarianceHeads) { this.totalVarianceHeads = totalVarianceHeads; }
    public BigDecimal getTotalVarianceWeightKg() { return totalVarianceWeightKg; }
    public void setTotalVarianceWeightKg(BigDecimal totalVarianceWeightKg) { this.totalVarianceWeightKg = totalVarianceWeightKg; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public Integer getGeneratedAdjustmentsCount() { return generatedAdjustmentsCount; }
    public void setGeneratedAdjustmentsCount(Integer generatedAdjustmentsCount) { this.generatedAdjustmentsCount = generatedAdjustmentsCount; }
    public List<DetailResponse> getDetails() { return details; }
    public void setDetails(List<DetailResponse> details) { this.details = details; }
}
