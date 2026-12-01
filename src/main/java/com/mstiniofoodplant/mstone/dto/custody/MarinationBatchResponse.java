package com.mstiniofoodplant.mstone.dto.custody;

import com.mstiniofoodplant.mstone.enums.MarinationBatchStatus;
import com.mstiniofoodplant.mstone.enums.MarinationMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MarinationBatchResponse {
    private UUID id;
    private String batchNumber;

    // Traceability
    private UUID productionOrderId;
    private String productionOrderNumber;
    private UUID fcaAllocationId;
    private String fcaAllocationNumber;
    private UUID handoverReceiptId;
    private String handoverReceiptNumber;

    private UUID productId;
    private String productCode;
    private String productName;

    private UUID locationId;
    private String locationCode;
    private String locationName;

    private MarinationMethod marinationMethod;
    private Integer curingDurationHours;
    private String nextProcess;

    private Integer initialHeads;
    private BigDecimal initialWeightKg;
    private Integer releasedHeads;
    private BigDecimal releasedWeightKg;
    private Integer discrepancyHeads;
    private BigDecimal discrepancyWeightKg;

    private MarinationBatchStatus status;

    // Curing Timer & Live Countdown
    private LocalDateTime curingStartedAt;
    private LocalDateTime requiredCompletionAt;
    private LocalDateTime curingCompletedAt;
    private LocalDateTime releasedAt;
    private Long elapsedMinutes;
    private Long remainingMinutes;
    private Double progressPercent;
    private Boolean isTimerElapsed;
    private Boolean isNearlyComplete;
    private String curingStatusLabel;

    // Early Release Governance
    private Boolean isEarlyRelease;
    private String earlyReleaseReason;
    private UUID earlyReleaseAuthorizedById;
    private String earlyReleaseAuthorizedByName;
    private String releaseDestination;

    private Boolean nearlyCompleteNotified;
    private Boolean completedNotified;

    private UUID createdById;
    private String createdByName;
    private UUID releasedById;
    private String releasedByName;
    private String remarks;
    private LocalDateTime createdAt;

    // Monitoring Checks
    private BigDecimal latestHoldingRoomTempC;
    private LocalDateTime latestCheckAt;
    private Integer monitoringChecksCount;
    private List<MarinationMonitoringCheckResponse> monitoringChecks = new ArrayList<>();

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getBatchNumber() { return batchNumber; }
    public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }

    public UUID getProductionOrderId() { return productionOrderId; }
    public void setProductionOrderId(UUID productionOrderId) { this.productionOrderId = productionOrderId; }

    public String getProductionOrderNumber() { return productionOrderNumber; }
    public void setProductionOrderNumber(String productionOrderNumber) { this.productionOrderNumber = productionOrderNumber; }

    public UUID getFcaAllocationId() { return fcaAllocationId; }
    public void setFcaAllocationId(UUID fcaAllocationId) { this.fcaAllocationId = fcaAllocationId; }

    public String getFcaAllocationNumber() { return fcaAllocationNumber; }
    public void setFcaAllocationNumber(String fcaAllocationNumber) { this.fcaAllocationNumber = fcaAllocationNumber; }

    public UUID getHandoverReceiptId() { return handoverReceiptId; }
    public void setHandoverReceiptId(UUID handoverReceiptId) { this.handoverReceiptId = handoverReceiptId; }

    public String getHandoverReceiptNumber() { return handoverReceiptNumber; }
    public void setHandoverReceiptNumber(String handoverReceiptNumber) { this.handoverReceiptNumber = handoverReceiptNumber; }

    public UUID getProductId() { return productId; }
    public void setProductId(UUID productId) { this.productId = productId; }

    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public UUID getLocationId() { return locationId; }
    public void setLocationId(UUID locationId) { this.locationId = locationId; }

    public String getLocationCode() { return locationCode; }
    public void setLocationCode(String locationCode) { this.locationCode = locationCode; }

    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }

    public MarinationMethod getMarinationMethod() { return marinationMethod; }
    public void setMarinationMethod(MarinationMethod marinationMethod) { this.marinationMethod = marinationMethod; }

    public Integer getCuringDurationHours() { return curingDurationHours; }
    public void setCuringDurationHours(Integer curingDurationHours) { this.curingDurationHours = curingDurationHours; }

    public String getNextProcess() { return nextProcess; }
    public void setNextProcess(String nextProcess) { this.nextProcess = nextProcess; }

    public Integer getInitialHeads() { return initialHeads; }
    public void setInitialHeads(Integer initialHeads) { this.initialHeads = initialHeads; }

    public BigDecimal getInitialWeightKg() { return initialWeightKg; }
    public void setInitialWeightKg(BigDecimal initialWeightKg) { this.initialWeightKg = initialWeightKg; }

    public Integer getReleasedHeads() { return releasedHeads; }
    public void setReleasedHeads(Integer releasedHeads) { this.releasedHeads = releasedHeads; }

    public BigDecimal getReleasedWeightKg() { return releasedWeightKg; }
    public void setReleasedWeightKg(BigDecimal releasedWeightKg) { this.releasedWeightKg = releasedWeightKg; }

    public Integer getDiscrepancyHeads() { return discrepancyHeads; }
    public void setDiscrepancyHeads(Integer discrepancyHeads) { this.discrepancyHeads = discrepancyHeads; }

    public BigDecimal getDiscrepancyWeightKg() { return discrepancyWeightKg; }
    public void setDiscrepancyWeightKg(BigDecimal discrepancyWeightKg) { this.discrepancyWeightKg = discrepancyWeightKg; }

    public MarinationBatchStatus getStatus() { return status; }
    public void setStatus(MarinationBatchStatus status) { this.status = status; }

    public LocalDateTime getCuringStartedAt() { return curingStartedAt; }
    public void setCuringStartedAt(LocalDateTime curingStartedAt) { this.curingStartedAt = curingStartedAt; }

    public LocalDateTime getRequiredCompletionAt() { return requiredCompletionAt; }
    public void setRequiredCompletionAt(LocalDateTime requiredCompletionAt) { this.requiredCompletionAt = requiredCompletionAt; }

    public LocalDateTime getCuringCompletedAt() { return curingCompletedAt; }
    public void setCuringCompletedAt(LocalDateTime curingCompletedAt) { this.curingCompletedAt = curingCompletedAt; }

    public LocalDateTime getReleasedAt() { return releasedAt; }
    public void setReleasedAt(LocalDateTime releasedAt) { this.releasedAt = releasedAt; }

    public Long getElapsedMinutes() { return elapsedMinutes; }
    public void setElapsedMinutes(Long elapsedMinutes) { this.elapsedMinutes = elapsedMinutes; }

    public Long getRemainingMinutes() { return remainingMinutes; }
    public void setRemainingMinutes(Long remainingMinutes) { this.remainingMinutes = remainingMinutes; }

    public Double getProgressPercent() { return progressPercent; }
    public void setProgressPercent(Double progressPercent) { this.progressPercent = progressPercent; }

    public Boolean getIsTimerElapsed() { return isTimerElapsed; }
    public void setIsTimerElapsed(Boolean isTimerElapsed) { this.isTimerElapsed = isTimerElapsed; }

    public Boolean getIsNearlyComplete() { return isNearlyComplete; }
    public void setIsNearlyComplete(Boolean isNearlyComplete) { this.isNearlyComplete = isNearlyComplete; }

    public String getCuringStatusLabel() { return curingStatusLabel; }
    public void setCuringStatusLabel(String curingStatusLabel) { this.curingStatusLabel = curingStatusLabel; }

    public Boolean getIsEarlyRelease() { return isEarlyRelease; }
    public void setIsEarlyRelease(Boolean isEarlyRelease) { this.isEarlyRelease = isEarlyRelease; }

    public String getEarlyReleaseReason() { return earlyReleaseReason; }
    public void setEarlyReleaseReason(String earlyReleaseReason) { this.earlyReleaseReason = earlyReleaseReason; }

    public UUID getEarlyReleaseAuthorizedById() { return earlyReleaseAuthorizedById; }
    public void setEarlyReleaseAuthorizedById(UUID earlyReleaseAuthorizedById) { this.earlyReleaseAuthorizedById = earlyReleaseAuthorizedById; }

    public String getEarlyReleaseAuthorizedByName() { return earlyReleaseAuthorizedByName; }
    public void setEarlyReleaseAuthorizedByName(String earlyReleaseAuthorizedByName) { this.earlyReleaseAuthorizedByName = earlyReleaseAuthorizedByName; }

    public String getReleaseDestination() { return releaseDestination; }
    public void setReleaseDestination(String releaseDestination) { this.releaseDestination = releaseDestination; }

    public Boolean getNearlyCompleteNotified() { return nearlyCompleteNotified; }
    public void setNearlyCompleteNotified(Boolean nearlyCompleteNotified) { this.nearlyCompleteNotified = nearlyCompleteNotified; }

    public Boolean getCompletedNotified() { return completedNotified; }
    public void setCompletedNotified(Boolean completedNotified) { this.completedNotified = completedNotified; }

    public UUID getCreatedById() { return createdById; }
    public void setCreatedById(UUID createdById) { this.createdById = createdById; }

    public String getCreatedByName() { return createdByName; }
    public void setCreatedByName(String createdByName) { this.createdByName = createdByName; }

    public UUID getReleasedById() { return releasedById; }
    public void setReleasedById(UUID releasedById) { this.releasedById = releasedById; }

    public String getReleasedByName() { return releasedByName; }
    public void setReleasedByName(String releasedByName) { this.releasedByName = releasedByName; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public BigDecimal getLatestHoldingRoomTempC() { return latestHoldingRoomTempC; }
    public void setLatestHoldingRoomTempC(BigDecimal latestHoldingRoomTempC) { this.latestHoldingRoomTempC = latestHoldingRoomTempC; }

    public LocalDateTime getLatestCheckAt() { return latestCheckAt; }
    public void setLatestCheckAt(LocalDateTime latestCheckAt) { this.latestCheckAt = latestCheckAt; }

    public Integer getMonitoringChecksCount() { return monitoringChecksCount; }
    public void setMonitoringChecksCount(Integer monitoringChecksCount) { this.monitoringChecksCount = monitoringChecksCount; }

    public List<MarinationMonitoringCheckResponse> getMonitoringChecks() { return monitoringChecks; }
    public void setMonitoringChecks(List<MarinationMonitoringCheckResponse> monitoringChecks) { this.monitoringChecks = monitoringChecks; }
}
