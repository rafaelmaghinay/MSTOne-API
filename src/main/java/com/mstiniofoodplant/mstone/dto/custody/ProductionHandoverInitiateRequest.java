package com.mstiniofoodplant.mstone.dto.custody;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class ProductionHandoverInitiateRequest {

    @NotNull(message = "Production order ID is required")
    private UUID productionOrderId;

    @NotNull(message = "Destination storage location ID is required")
    private UUID destinationLocationId;

    private String remarks;

    public UUID getProductionOrderId() { return productionOrderId; }
    public void setProductionOrderId(UUID productionOrderId) { this.productionOrderId = productionOrderId; }

    public UUID getDestinationLocationId() { return destinationLocationId; }
    public void setDestinationLocationId(UUID destinationLocationId) { this.destinationLocationId = destinationLocationId; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
