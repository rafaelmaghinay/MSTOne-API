package com.mstiniofoodplant.mstone.dto.attendance;

import com.mstiniofoodplant.mstone.enums.AttendanceScanType;
import com.mstiniofoodplant.mstone.enums.GmpCheckStatus;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public class AttendanceScanRequest {

    @NotBlank(message = "QR token is required")
    private String qrToken;

    /**
     * Optional manual override. When null, the server resolves the scan type automatically
     * (TIME_IN -> BREAK_IN if ON_BREAK -> TIME_OUT).
     */
    private AttendanceScanType overrideScanType;

    /**
     * GMP hygiene inspection result. Applied only on entry scans (TIME_IN, BREAK_IN).
     * Defaults to PASSED if omitted on an entry scan.
     */
    private GmpCheckStatus gmpStatus;

    /**
     * Optional failed GMP checklist codes (e.g., ["HAIRNET", "NO_JEWELRY"]).
     */
    private List<String> gmpFailedItems;

    private String remarks;

    /**
     * Explicit bypass for the duplicate-scan cooldown window when manually confirmed by the GMP checker.
     */
    private Boolean bypassCooldown = false;

    public AttendanceScanRequest() {
    }

    public String getQrToken() { return qrToken; }
    public void setQrToken(String qrToken) { this.qrToken = qrToken; }
    public AttendanceScanType getOverrideScanType() { return overrideScanType; }
    public void setOverrideScanType(AttendanceScanType overrideScanType) { this.overrideScanType = overrideScanType; }
    public GmpCheckStatus getGmpStatus() { return gmpStatus; }
    public void setGmpStatus(GmpCheckStatus gmpStatus) { this.gmpStatus = gmpStatus; }
    public List<String> getGmpFailedItems() { return gmpFailedItems; }
    public void setGmpFailedItems(List<String> gmpFailedItems) { this.gmpFailedItems = gmpFailedItems; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public Boolean getBypassCooldown() { return bypassCooldown; }
    public void setBypassCooldown(Boolean bypassCooldown) { this.bypassCooldown = bypassCooldown; }
}
