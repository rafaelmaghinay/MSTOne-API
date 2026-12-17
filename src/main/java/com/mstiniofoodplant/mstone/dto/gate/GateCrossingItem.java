package com.mstiniofoodplant.mstone.dto.gate;

import com.mstiniofoodplant.mstone.enums.GateDirection;
import com.mstiniofoodplant.mstone.enums.GateScanMode;

import java.time.LocalDateTime;
import java.util.UUID;

public class GateCrossingItem {
    private UUID logId;
    private GateDirection direction;
    private LocalDateTime eventTimestamp;
    private GateScanMode modeUsed;
    private boolean wasOffline;
    private String remarks;

    public GateCrossingItem() {
    }

    public UUID getLogId() { return logId; }
    public void setLogId(UUID logId) { this.logId = logId; }
    public GateDirection getDirection() { return direction; }
    public void setDirection(GateDirection direction) { this.direction = direction; }
    public LocalDateTime getEventTimestamp() { return eventTimestamp; }
    public void setEventTimestamp(LocalDateTime eventTimestamp) { this.eventTimestamp = eventTimestamp; }
    public GateScanMode getModeUsed() { return modeUsed; }
    public void setModeUsed(GateScanMode modeUsed) { this.modeUsed = modeUsed; }
    public boolean isWasOffline() { return wasOffline; }
    public void setWasOffline(boolean wasOffline) { this.wasOffline = wasOffline; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
