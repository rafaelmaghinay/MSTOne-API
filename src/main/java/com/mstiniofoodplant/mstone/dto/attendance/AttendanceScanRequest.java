package com.mstiniofoodplant.mstone.dto.attendance;

import com.mstiniofoodplant.mstone.enums.AttendanceScanType;
import com.mstiniofoodplant.mstone.enums.GmpCheckStatus;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public class AttendanceScanRequest {

    @NotNull(message = "Employee ID is required")
    private UUID employeeId;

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

    /**
     * Biometric verification audit metadata captured on-device.
     */
    private String verificationMethod = "FACE";
    private Double matchConfidence;
    private Double livenessScore;

    public AttendanceScanRequest() {
    }

    public UUID getEmployeeId() { return employeeId; }
    public void setEmployeeId(UUID employeeId) { this.employeeId = employeeId; }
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
    public String getVerificationMethod() { return verificationMethod; }
    public void setVerificationMethod(String verificationMethod) { this.verificationMethod = verificationMethod; }
    public Double getMatchConfidence() { return matchConfidence; }
    public void setMatchConfidence(Double matchConfidence) { this.matchConfidence = matchConfidence; }
    public Double getLivenessScore() { return livenessScore; }
    public void setLivenessScore(Double livenessScore) { this.livenessScore = livenessScore; }
}
