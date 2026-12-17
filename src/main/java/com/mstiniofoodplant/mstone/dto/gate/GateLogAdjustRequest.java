package com.mstiniofoodplant.mstone.dto.gate;

import com.mstiniofoodplant.mstone.enums.GateDirection;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public class GateLogAdjustRequest {
    private GateDirection direction;
    private LocalDateTime eventTimestamp;
    private String remarks;

    @NotBlank(message = "Adjustment reason is required")
    private String adjustmentReason;

    public GateLogAdjustRequest() {
    }

    public GateDirection getDirection() { return direction; }
    public void setDirection(GateDirection direction) { this.direction = direction; }
    public LocalDateTime getEventTimestamp() { return eventTimestamp; }
    public void setEventTimestamp(LocalDateTime eventTimestamp) { this.eventTimestamp = eventTimestamp; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public String getAdjustmentReason() { return adjustmentReason; }
    public void setAdjustmentReason(String adjustmentReason) { this.adjustmentReason = adjustmentReason; }
}
