package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.UUID;

public class DowntimeEventUpdateRequest {

    private UUID downtimeCategoryId;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime endTime;

    private String equipmentAffected;
    private String actionTaken;
    private String description;

    public DowntimeEventUpdateRequest() {
    }

    public UUID getDowntimeCategoryId() {
        return downtimeCategoryId;
    }

    public void setDowntimeCategoryId(UUID downtimeCategoryId) {
        this.downtimeCategoryId = downtimeCategoryId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getEquipmentAffected() {
        return equipmentAffected;
    }

    public void setEquipmentAffected(String equipmentAffected) {
        this.equipmentAffected = equipmentAffected;
    }

    public String getActionTaken() {
        return actionTaken;
    }

    public void setActionTaken(String actionTaken) {
        this.actionTaken = actionTaken;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
