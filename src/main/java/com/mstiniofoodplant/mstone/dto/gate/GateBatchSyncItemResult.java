package com.mstiniofoodplant.mstone.dto.gate;

import com.mstiniofoodplant.mstone.enums.GateBatchItemStatus;

import java.util.UUID;

public class GateBatchSyncItemResult {
    private UUID clientEventId;
    private String qrToken;
    private GateBatchItemStatus status;
    private String message;
    private GateScanResultResponse result;

    public GateBatchSyncItemResult() {
    }

    public UUID getClientEventId() { return clientEventId; }
    public void setClientEventId(UUID clientEventId) { this.clientEventId = clientEventId; }
    public String getQrToken() { return qrToken; }
    public void setQrToken(String qrToken) { this.qrToken = qrToken; }
    public GateBatchItemStatus getStatus() { return status; }
    public void setStatus(GateBatchItemStatus status) { this.status = status; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public GateScanResultResponse getResult() { return result; }
    public void setResult(GateScanResultResponse result) { this.result = result; }
}
