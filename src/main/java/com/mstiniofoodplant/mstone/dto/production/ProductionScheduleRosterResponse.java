package com.mstiniofoodplant.mstone.dto.production;

import java.util.List;
import java.util.UUID;

public class ProductionScheduleRosterResponse {

    private UUID scheduleId;
    private String scheduleNumber;
    private ProductionScheduleStaffingSummaryDto staffingSummary;
    private List<ProductionScheduleStationRosterDto> dirtyArea;
    private List<ProductionScheduleStationRosterDto> cleanArea;

    public ProductionScheduleRosterResponse() {
    }

    public UUID getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(UUID scheduleId) {
        this.scheduleId = scheduleId;
    }

    public String getScheduleNumber() {
        return scheduleNumber;
    }

    public void setScheduleNumber(String scheduleNumber) {
        this.scheduleNumber = scheduleNumber;
    }

    public ProductionScheduleStaffingSummaryDto getStaffingSummary() {
        return staffingSummary;
    }

    public void setStaffingSummary(ProductionScheduleStaffingSummaryDto staffingSummary) {
        this.staffingSummary = staffingSummary;
    }

    public List<ProductionScheduleStationRosterDto> getDirtyArea() {
        return dirtyArea;
    }

    public void setDirtyArea(List<ProductionScheduleStationRosterDto> dirtyArea) {
        this.dirtyArea = dirtyArea;
    }

    public List<ProductionScheduleStationRosterDto> getCleanArea() {
        return cleanArea;
    }

    public void setCleanArea(List<ProductionScheduleStationRosterDto> cleanArea) {
        this.cleanArea = cleanArea;
    }
}
