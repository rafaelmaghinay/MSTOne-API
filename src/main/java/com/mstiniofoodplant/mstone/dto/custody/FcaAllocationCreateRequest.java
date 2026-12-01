package com.mstiniofoodplant.mstone.dto.custody;

import com.mstiniofoodplant.mstone.enums.FcaDestination;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class FcaAllocationCreateRequest {

    @NotNull(message = "Production order ID is required")
    private UUID productionOrderId;

    private LocalDate allocationDate;

    @NotNull(message = "FCA destination (DIRECT_DISPATCH or MARINATION) is required")
    private FcaDestination destination;

    @NotNull(message = "FCA heads is required")
    @Min(value = 0, message = "FCA heads cannot be negative")
    private Integer fcaHeads;

    @NotNull(message = "FCA weight (kg) is required")
    @DecimalMin(value = "0.000", message = "FCA weight cannot be negative")
    private BigDecimal fcaWeightKg;

    private UUID holdingLocationId;

    private String remarks;

    public UUID getProductionOrderId() { return productionOrderId; }
    public void setProductionOrderId(UUID productionOrderId) { this.productionOrderId = productionOrderId; }

    public LocalDate getAllocationDate() { return allocationDate; }
    public void setAllocationDate(LocalDate allocationDate) { this.allocationDate = allocationDate; }

    public FcaDestination getDestination() { return destination; }
    public void setDestination(FcaDestination destination) { this.destination = destination; }

    public Integer getFcaHeads() { return fcaHeads; }
    public void setFcaHeads(Integer fcaHeads) { this.fcaHeads = fcaHeads; }

    public BigDecimal getFcaWeightKg() { return fcaWeightKg; }
    public void setFcaWeightKg(BigDecimal fcaWeightKg) { this.fcaWeightKg = fcaWeightKg; }

    public UUID getHoldingLocationId() { return holdingLocationId; }
    public void setHoldingLocationId(UUID holdingLocationId) { this.holdingLocationId = holdingLocationId; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
