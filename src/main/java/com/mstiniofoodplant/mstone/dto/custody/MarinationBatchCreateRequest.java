package com.mstiniofoodplant.mstone.dto.custody;

import com.mstiniofoodplant.mstone.enums.MarinationMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public class MarinationBatchCreateRequest {

    private UUID productionOrderId;
    private UUID fcaAllocationId;
    private UUID handoverReceiptId;
    private UUID productId;
    private UUID locationId;

    @NotNull(message = "Marination method (TUMBLER_PREPARATION or RUBBED_MARINATION) is required")
    private MarinationMethod marinationMethod;

    @NotNull(message = "Initial heads is required")
    @Min(value = 0, message = "Initial heads cannot be negative")
    private Integer initialHeads;

    @NotNull(message = "Initial weight (kg) is required")
    @DecimalMin(value = "0.000", message = "Initial weight cannot be negative")
    private BigDecimal initialWeightKg;

    private String remarks;

    public UUID getProductionOrderId() { return productionOrderId; }
    public void setProductionOrderId(UUID productionOrderId) { this.productionOrderId = productionOrderId; }

    public UUID getFcaAllocationId() { return fcaAllocationId; }
    public void setFcaAllocationId(UUID fcaAllocationId) { this.fcaAllocationId = fcaAllocationId; }

    public UUID getHandoverReceiptId() { return handoverReceiptId; }
    public void setHandoverReceiptId(UUID handoverReceiptId) { this.handoverReceiptId = handoverReceiptId; }

    public UUID getProductId() { return productId; }
    public void setProductId(UUID productId) { this.productId = productId; }

    public UUID getLocationId() { return locationId; }
    public void setLocationId(UUID locationId) { this.locationId = locationId; }

    public MarinationMethod getMarinationMethod() { return marinationMethod; }
    public void setMarinationMethod(MarinationMethod marinationMethod) { this.marinationMethod = marinationMethod; }

    public Integer getInitialHeads() { return initialHeads; }
    public void setInitialHeads(Integer initialHeads) { this.initialHeads = initialHeads; }

    public BigDecimal getInitialWeightKg() { return initialWeightKg; }
    public void setInitialWeightKg(BigDecimal initialWeightKg) { this.initialWeightKg = initialWeightKg; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
