package com.mstiniofoodplant.mstone.dto.gate;

import com.mstiniofoodplant.mstone.enums.GateDirection;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.UUID;

public class GateScanRequest {

    @NotBlank(message = "Gate QR token is required")
    private String qrToken;

    /**
     * Client-generated idempotency UUID so offline retries never duplicate gate logs.
     */
    private UUID clientEventId;

    /**
     * Optional manual override (IN or OUT). When null, server resolves automatically
     * from the employee's latest gate crossing within the 18-hour lookback window.
     */
    private GateDirection overrideDirection;

    /**
     * Actual scan timestamp captured on the guard device (used for offline queued scans).
     */
    private LocalDateTime eventTimestamp;

    private Boolean wasOffline = false;

    private String remarks;

    private Boolean bypassCooldown = false;

    public GateScanRequest() {
    }

    public String getQrToken() { return qrToken; }
    public void setQrToken(String qrToken) { this.qrToken = qrToken; }
    public UUID getClientEventId() { return clientEventId; }
    public void setClientEventId(UUID clientEventId) { this.clientEventId = clientEventId; }
    public GateDirection getOverrideDirection() { return overrideDirection; }
    public void setOverrideDirection(GateDirection overrideDirection) { this.overrideDirection = overrideDirection; }
    public LocalDateTime getEventTimestamp() { return eventTimestamp; }
    public void setEventTimestamp(LocalDateTime eventTimestamp) { this.eventTimestamp = eventTimestamp; }
    public Boolean getWasOffline() { return wasOffline; }
    public void setWasOffline(Boolean wasOffline) { this.wasOffline = wasOffline; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public Boolean getBypassCooldown() { return bypassCooldown; }
    public void setBypassCooldown(Boolean bypassCooldown) { this.bypassCooldown = bypassCooldown; }
}
