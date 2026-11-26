package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mstiniofoodplant.mstone.enums.HourlyLogStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;
import java.util.UUID;

public class HourlyLogCreateRequest {

    @NotNull(message = "Production order ID is required")
    private UUID productionOrderId;

    @NotNull(message = "Start time is required")
    @JsonFormat(pattern = "HH:mm[:ss]")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    @JsonFormat(pattern = "HH:mm[:ss]")
    private LocalTime endTime;

    private String timeSlotLabel;

    @Min(value = 0, message = "Target heads cannot be negative")
    private Integer targetHeads;

    @Min(value = 0, message = "Actual heads cannot be negative")
    private Integer actualHeads;

    private HourlyLogStatus status = HourlyLogStatus.RECORDED;

    private String remarks;

    public HourlyLogCreateRequest() {
    }

    public UUID getProductionOrderId() {
        return productionOrderId;
    }

    public void setProductionOrderId(UUID productionOrderId) {
        this.productionOrderId = productionOrderId;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getTimeSlotLabel() {
        return timeSlotLabel;
    }

    public void setTimeSlotLabel(String timeSlotLabel) {
        this.timeSlotLabel = timeSlotLabel;
    }

    public Integer getTargetHeads() {
        return targetHeads;
    }

    public void setTargetHeads(Integer targetHeads) {
        this.targetHeads = targetHeads;
    }

    public Integer getActualHeads() {
        return actualHeads;
    }

    public void setActualHeads(Integer actualHeads) {
        this.actualHeads = actualHeads;
    }

    public HourlyLogStatus getStatus() {
        return status;
    }

    public void setStatus(HourlyLogStatus status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
