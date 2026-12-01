package com.mstiniofoodplant.mstone.dto.production.report;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mstiniofoodplant.mstone.dto.production.DowntimeCategorySummaryDto;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DowntimeReportResponse {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private int totalIncidents;
    private int totalDowntimeMinutes;
    private String totalDowntimeFormatted;
    private double averageIncidentDurationMinutes;

    private List<DowntimeCategorySummaryDto> categoryBreakdown = new ArrayList<>();
    private List<DowntimeRow> rows = new ArrayList<>();

    public DowntimeReportResponse() {
    }

    public static class DowntimeRow {
        private UUID eventId;
        private String eventNumber;
        private UUID productionOrderId;
        private String orderNumber;
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate productionDate;
        private ProductionOrderStatus orderStatus;
        private String categoryCode;
        private String categoryName;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime startTime;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime endTime;
        private int durationMinutes;
        private String equipmentAffected;
        private String description;
        private String actionTaken;
        private String recordedByName;

        public DowntimeRow() {
        }

        public UUID getEventId() { return eventId; }
        public void setEventId(UUID eventId) { this.eventId = eventId; }
        public String getEventNumber() { return eventNumber; }
        public void setEventNumber(String eventNumber) { this.eventNumber = eventNumber; }
        public UUID getProductionOrderId() { return productionOrderId; }
        public void setProductionOrderId(UUID productionOrderId) { this.productionOrderId = productionOrderId; }
        public String getOrderNumber() { return orderNumber; }
        public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
        public LocalDate getProductionDate() { return productionDate; }
        public void setProductionDate(LocalDate productionDate) { this.productionDate = productionDate; }
        public ProductionOrderStatus getOrderStatus() { return orderStatus; }
        public void setOrderStatus(ProductionOrderStatus orderStatus) { this.orderStatus = orderStatus; }
        public String getCategoryCode() { return categoryCode; }
        public void setCategoryCode(String categoryCode) { this.categoryCode = categoryCode; }
        public String getCategoryName() { return categoryName; }
        public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
        public LocalDateTime getStartTime() { return startTime; }
        public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
        public LocalDateTime getEndTime() { return endTime; }
        public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
        public int getDurationMinutes() { return durationMinutes; }
        public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
        public String getEquipmentAffected() { return equipmentAffected; }
        public void setEquipmentAffected(String equipmentAffected) { this.equipmentAffected = equipmentAffected; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getActionTaken() { return actionTaken; }
        public void setActionTaken(String actionTaken) { this.actionTaken = actionTaken; }
        public String getRecordedByName() { return recordedByName; }
        public void setRecordedByName(String recordedByName) { this.recordedByName = recordedByName; }
    }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public int getTotalIncidents() { return totalIncidents; }
    public void setTotalIncidents(int totalIncidents) { this.totalIncidents = totalIncidents; }
    public int getTotalDowntimeMinutes() { return totalDowntimeMinutes; }
    public void setTotalDowntimeMinutes(int totalDowntimeMinutes) { this.totalDowntimeMinutes = totalDowntimeMinutes; }
    public String getTotalDowntimeFormatted() { return totalDowntimeFormatted; }
    public void setTotalDowntimeFormatted(String totalDowntimeFormatted) { this.totalDowntimeFormatted = totalDowntimeFormatted; }
    public double getAverageIncidentDurationMinutes() { return averageIncidentDurationMinutes; }
    public void setAverageIncidentDurationMinutes(double averageIncidentDurationMinutes) { this.averageIncidentDurationMinutes = averageIncidentDurationMinutes; }
    public List<DowntimeCategorySummaryDto> getCategoryBreakdown() { return categoryBreakdown; }
    public void setCategoryBreakdown(List<DowntimeCategorySummaryDto> categoryBreakdown) { this.categoryBreakdown = categoryBreakdown; }
    public List<DowntimeRow> getRows() { return rows; }
    public void setRows(List<DowntimeRow> rows) { this.rows = rows; }
}
