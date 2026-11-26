package com.mstiniofoodplant.mstone.dto.production;

import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OrderDowntimeSummaryResponse {

    private UUID productionOrderId;
    private String productionOrderNumber;
    private LocalDate productionDate;
    private String productionLine;
    private ProductionOrderStatus orderStatus;

    private Integer totalDowntimeIncidents;
    private Integer totalDowntimeMinutes;
    private String totalDowntimeFormatted;

    private List<DowntimeCategorySummaryDto> categoryBreakdown = new ArrayList<>();
    private List<DowntimeEventResponse> events = new ArrayList<>();

    public OrderDowntimeSummaryResponse() {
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

    public String getProductionLine() {
        return productionLine;
    }

    public void setProductionLine(String productionLine) {
        this.productionLine = productionLine;
    }

    public ProductionOrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(ProductionOrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public Integer getTotalDowntimeIncidents() {
        return totalDowntimeIncidents;
    }

    public void setTotalDowntimeIncidents(Integer totalDowntimeIncidents) {
        this.totalDowntimeIncidents = totalDowntimeIncidents;
    }

    public Integer getTotalDowntimeMinutes() {
        return totalDowntimeMinutes;
    }

    public void setTotalDowntimeMinutes(Integer totalDowntimeMinutes) {
        this.totalDowntimeMinutes = totalDowntimeMinutes;
    }

    public String getTotalDowntimeFormatted() {
        return totalDowntimeFormatted;
    }

    public void setTotalDowntimeFormatted(String totalDowntimeFormatted) {
        this.totalDowntimeFormatted = totalDowntimeFormatted;
    }

    public List<DowntimeCategorySummaryDto> getCategoryBreakdown() {
        return categoryBreakdown;
    }

    public void setCategoryBreakdown(List<DowntimeCategorySummaryDto> categoryBreakdown) {
        this.categoryBreakdown = categoryBreakdown;
    }

    public List<DowntimeEventResponse> getEvents() {
        return events;
    }

    public void setEvents(List<DowntimeEventResponse> events) {
        this.events = events;
    }
}
