package com.mstiniofoodplant.mstone.dto.custody;

import java.time.LocalDate;
import java.util.UUID;

public class BirdStockCountRequest {

    private LocalDate countDate;
    private String stockCategory = "ALL"; // ALL, LIVE_CHICKEN, DRESSED_CHICKEN
    private UUID locationId; // optional filter to a single storage location
    private String remarks;

    public LocalDate getCountDate() { return countDate; }
    public void setCountDate(LocalDate countDate) { this.countDate = countDate; }
    public String getStockCategory() { return stockCategory; }
    public void setStockCategory(String stockCategory) { this.stockCategory = stockCategory; }
    public UUID getLocationId() { return locationId; }
    public void setLocationId(UUID locationId) { this.locationId = locationId; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
