package com.mstiniofoodplant.mstone.dto.custody;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;

public class MarinationBatchReleaseRequest {

    @Min(value = 0, message = "Released heads cannot be negative")
    private Integer releasedHeads;

    @DecimalMin(value = "0.000", message = "Released weight cannot be negative")
    private BigDecimal releasedWeightKg;

    private String releaseDestination;

    private Boolean earlyRelease;

    private String earlyReleaseReason;

    private String remarks;

    public Integer getReleasedHeads() { return releasedHeads; }
    public void setReleasedHeads(Integer releasedHeads) { this.releasedHeads = releasedHeads; }

    public BigDecimal getReleasedWeightKg() { return releasedWeightKg; }
    public void setReleasedWeightKg(BigDecimal releasedWeightKg) { this.releasedWeightKg = releasedWeightKg; }

    public String getReleaseDestination() { return releaseDestination; }
    public void setReleaseDestination(String releaseDestination) { this.releaseDestination = releaseDestination; }

    public Boolean getEarlyRelease() { return earlyRelease; }
    public void setEarlyRelease(Boolean earlyRelease) { this.earlyRelease = earlyRelease; }

    public String getEarlyReleaseReason() { return earlyReleaseReason; }
    public void setEarlyReleaseReason(String earlyReleaseReason) { this.earlyReleaseReason = earlyReleaseReason; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
