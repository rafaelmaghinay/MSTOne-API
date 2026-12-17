package com.mstiniofoodplant.mstone.dto.gate;

import java.util.ArrayList;
import java.util.List;

public class GateBatchSyncResponse {
    private int totalReceived;
    private int savedCount;
    private int duplicateCount;
    private int rejectedCount;
    private List<GateBatchSyncItemResult> results = new ArrayList<>();

    public GateBatchSyncResponse() {
    }

    public int getTotalReceived() { return totalReceived; }
    public void setTotalReceived(int totalReceived) { this.totalReceived = totalReceived; }
    public int getSavedCount() { return savedCount; }
    public void setSavedCount(int savedCount) { this.savedCount = savedCount; }
    public int getDuplicateCount() { return duplicateCount; }
    public void setDuplicateCount(int duplicateCount) { this.duplicateCount = duplicateCount; }
    public int getRejectedCount() { return rejectedCount; }
    public void setRejectedCount(int rejectedCount) { this.rejectedCount = rejectedCount; }
    public List<GateBatchSyncItemResult> getResults() { return results; }
    public void setResults(List<GateBatchSyncItemResult> results) { this.results = results; }
}
