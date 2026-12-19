package com.mstiniofoodplant.mstone.dto.production.byproduct;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class ByProductReportRequest {

    @NotNull(message = "Production order ID is required.")
    private UUID productionOrderId;

    private LocalDate reportDate;

    /**
     * Optional manual override. When null or <= 0, backend automatically sums
     * net_live_weight_kg across all live chicken receipts for the production order.
     */
    private BigDecimal totalNetLiveWeightKg;

    private String preparedByName;
    private String verifiedByName;
    private String remarks;
    private List<ByProductItemDto> items;

    public UUID getProductionOrderId() { return productionOrderId; }
    public void setProductionOrderId(UUID productionOrderId) { this.productionOrderId = productionOrderId; }

    public LocalDate getReportDate() { return reportDate; }
    public void setReportDate(LocalDate reportDate) { this.reportDate = reportDate; }

    public BigDecimal getTotalNetLiveWeightKg() { return totalNetLiveWeightKg; }
    public void setTotalNetLiveWeightKg(BigDecimal totalNetLiveWeightKg) { this.totalNetLiveWeightKg = totalNetLiveWeightKg; }

    public String getPreparedByName() { return preparedByName; }
    public void setPreparedByName(String preparedByName) { this.preparedByName = preparedByName; }

    public String getVerifiedByName() { return verifiedByName; }
    public void setVerifiedByName(String verifiedByName) { this.verifiedByName = verifiedByName; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public List<ByProductItemDto> getItems() { return items; }
    public void setItems(List<ByProductItemDto> items) { this.items = items; }
}
