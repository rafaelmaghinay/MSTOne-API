package com.mstiniofoodplant.mstone.dto.production;

import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OrderMissingHourlyDto {

    private UUID productionOrderId;
    private String productionOrderNumber;
    private LocalDate productionDate;
    private ProductionOrderStatus status;
    private String lineLeaderName;
    private int missingIntervalsCount;
    private List<MissingIntervalDto> missingIntervals = new ArrayList<>();

    public OrderMissingHourlyDto() {
    }

    public UUID getProductionOrderId() {
        return productionOrderId;
    }

    public void setProductionOrderId(UUID productionOrderId) {
        this.productionOrderId = productionOrderId;
    }

    public String getProductionOrderNumber() {
        return productionOrderNumber;
    }

    public void setProductionOrderNumber(String productionOrderNumber) {
        this.productionOrderNumber = productionOrderNumber;
    }

    public LocalDate getProductionDate() {
        return productionDate;
    }

    public void setProductionDate(LocalDate productionDate) {
        this.productionDate = productionDate;
    }

    public ProductionOrderStatus getStatus() {
        return status;
    }

    public void setStatus(ProductionOrderStatus status) {
        this.status = status;
    }

    public String getLineLeaderName() {
        return lineLeaderName;
    }

    public void setLineLeaderName(String lineLeaderName) {
        this.lineLeaderName = lineLeaderName;
    }

    public int getMissingIntervalsCount() {
        return missingIntervalsCount;
    }

    public void setMissingIntervalsCount(int missingIntervalsCount) {
        this.missingIntervalsCount = missingIntervalsCount;
    }

    public List<MissingIntervalDto> getMissingIntervals() {
        return missingIntervals;
    }

    public void setMissingIntervals(List<MissingIntervalDto> missingIntervals) {
        this.missingIntervals = missingIntervals;
    }
}
