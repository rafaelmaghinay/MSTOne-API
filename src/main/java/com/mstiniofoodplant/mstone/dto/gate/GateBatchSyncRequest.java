package com.mstiniofoodplant.mstone.dto.gate;

import java.util.ArrayList;
import java.util.List;

public class GateBatchSyncRequest {
    private List<GateScanRequest> scans = new ArrayList<>();

    public GateBatchSyncRequest() {
    }

    public List<GateScanRequest> getScans() { return scans; }
    public void setScans(List<GateScanRequest> scans) { this.scans = scans; }
}
