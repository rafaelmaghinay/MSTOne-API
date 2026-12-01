package com.mstiniofoodplant.mstone.dto.custody;

import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class BirdStockReceiptConfirmRequest {

    private String remarks;

    /**
     * Optional per-line physical quantities and weights confirmed by the Stock Custodian.
     * If a line is omitted, its expected heads and weight are confirmed as received.
     */
    @Valid
    private List<ConfirmedLine> details;

    public static class ConfirmedLine {
        private UUID detailId;
        private UUID productId;
        private UUID locationId; // optional storage override during physical putaway
        private Integer receivedHeads;
        private BigDecimal receivedWeightKg;
        private String remarks;

        public UUID getDetailId() { return detailId; }
        public void setDetailId(UUID detailId) { this.detailId = detailId; }
        public UUID getProductId() { return productId; }
        public void setProductId(UUID productId) { this.productId = productId; }
        public UUID getLocationId() { return locationId; }
        public void setLocationId(UUID locationId) { this.locationId = locationId; }
        public Integer getReceivedHeads() { return receivedHeads; }
        public void setReceivedHeads(Integer receivedHeads) { this.receivedHeads = receivedHeads; }
        public BigDecimal getReceivedWeightKg() { return receivedWeightKg; }
        public void setReceivedWeightKg(BigDecimal receivedWeightKg) { this.receivedWeightKg = receivedWeightKg; }
        public String getRemarks() { return remarks; }
        public void setRemarks(String remarks) { this.remarks = remarks; }
    }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public List<ConfirmedLine> getDetails() { return details; }
    public void setDetails(List<ConfirmedLine> details) { this.details = details; }
}
