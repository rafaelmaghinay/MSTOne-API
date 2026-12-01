package com.mstiniofoodplant.mstone.dto.custody;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public class BirdStockTransferRequest {

    @NotNull(message = "Product ID is required")
    private UUID productId;

    @NotNull(message = "Source location ID is required")
    private UUID fromLocationId;

    @NotNull(message = "Destination location ID is required")
    private UUID toLocationId;

    private Integer headsTransferred;
    private BigDecimal weightKgTransferred;
    private String remarks;

    public UUID getProductId() { return productId; }
    public void setProductId(UUID productId) { this.productId = productId; }
    public UUID getFromLocationId() { return fromLocationId; }
    public void setFromLocationId(UUID fromLocationId) { this.fromLocationId = fromLocationId; }
    public UUID getToLocationId() { return toLocationId; }
    public void setToLocationId(UUID toLocationId) { this.toLocationId = toLocationId; }
    public Integer getHeadsTransferred() { return headsTransferred; }
    public void setHeadsTransferred(Integer headsTransferred) { this.headsTransferred = headsTransferred; }
    public BigDecimal getWeightKgTransferred() { return weightKgTransferred; }
    public void setWeightKgTransferred(BigDecimal weightKgTransferred) { this.weightKgTransferred = weightKgTransferred; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
