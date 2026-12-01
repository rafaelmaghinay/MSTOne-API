package com.mstiniofoodplant.mstone.dto.custody;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class BirdStockCountUpdateRequest {

    private String remarks;
    private Boolean createAdjustmentsOnFinalize = true;

    @NotEmpty(message = "Count detail entries are required")
    @Valid
    private List<CountLine> details;

    public static class CountLine {
        private UUID detailId;
        private UUID productId;
        private UUID locationId;
        private Integer countedHeads;
        private BigDecimal countedWeightKg;
        private String remarks;

        public UUID getDetailId() { return detailId; }
        public void setDetailId(UUID detailId) { this.detailId = detailId; }
        public UUID getProductId() { return productId; }
        public void setProductId(UUID productId) { this.productId = productId; }
        public UUID getLocationId() { return locationId; }
        public void setLocationId(UUID locationId) { this.locationId = locationId; }
        public Integer getCountedHeads() { return countedHeads; }
        public void setCountedHeads(Integer countedHeads) { this.countedHeads = countedHeads; }
        public BigDecimal getCountedWeightKg() { return countedWeightKg; }
        public void setCountedWeightKg(BigDecimal countedWeightKg) { this.countedWeightKg = countedWeightKg; }
        public String getRemarks() { return remarks; }
        public void setRemarks(String remarks) { this.remarks = remarks; }
    }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public Boolean getCreateAdjustmentsOnFinalize() { return createAdjustmentsOnFinalize; }
    public void setCreateAdjustmentsOnFinalize(Boolean createAdjustmentsOnFinalize) { this.createAdjustmentsOnFinalize = createAdjustmentsOnFinalize; }
    public List<CountLine> getDetails() { return details; }
    public void setDetails(List<CountLine> details) { this.details = details; }
}
