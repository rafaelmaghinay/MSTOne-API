package com.mstiniofoodplant.mstone.dto.custody;

import com.mstiniofoodplant.mstone.enums.FcaAllocationStatus;
import com.mstiniofoodplant.mstone.enums.FcaDestination;
import com.mstiniofoodplant.mstone.enums.MarinationBatchStatus;
import com.mstiniofoodplant.mstone.enums.MarinationMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FcaMarinationReportsDto {

    // 1. FCA Disposition Report (Direct Dispatch vs Marination)
    public static class FcaDispositionReportResponse {
        private LocalDate startDate;
        private LocalDate endDate;
        private int totalAllocations;
        private int directDispatchHeads;
        private BigDecimal directDispatchWeightKg = BigDecimal.ZERO;
        private int marinationHeads;
        private BigDecimal marinationWeightKg = BigDecimal.ZERO;
        private int totalFcaHeads;
        private BigDecimal totalFcaWeightKg = BigDecimal.ZERO;
        private int confirmedCount;
        private int pendingCount;
        private List<Row> rows = new ArrayList<>();

        public static class Row {
            private UUID id;
            private String allocationNumber;
            private LocalDate allocationDate;
            private String productionOrderNumber;
            private FcaDestination destination;
            private int fcaHeads;
            private BigDecimal fcaWeightKg = BigDecimal.ZERO;
            private FcaAllocationStatus status;
            private String handoverReceiptNumber;
            private String holdingLocationName;
            private String recordedByName;
            private String remarks;

            public UUID getId() { return id; }
            public void setId(UUID id) { this.id = id; }
            public String getAllocationNumber() { return allocationNumber; }
            public void setAllocationNumber(String allocationNumber) { this.allocationNumber = allocationNumber; }
            public LocalDate getAllocationDate() { return allocationDate; }
            public void setAllocationDate(LocalDate allocationDate) { this.allocationDate = allocationDate; }
            public String getProductionOrderNumber() { return productionOrderNumber; }
            public void setProductionOrderNumber(String productionOrderNumber) { this.productionOrderNumber = productionOrderNumber; }
            public FcaDestination getDestination() { return destination; }
            public void setDestination(FcaDestination destination) { this.destination = destination; }
            public int getFcaHeads() { return fcaHeads; }
            public void setFcaHeads(int fcaHeads) { this.fcaHeads = fcaHeads; }
            public BigDecimal getFcaWeightKg() { return fcaWeightKg; }
            public void setFcaWeightKg(BigDecimal fcaWeightKg) { this.fcaWeightKg = fcaWeightKg; }
            public FcaAllocationStatus getStatus() { return status; }
            public void setStatus(FcaAllocationStatus status) { this.status = status; }
            public String getHandoverReceiptNumber() { return handoverReceiptNumber; }
            public void setHandoverReceiptNumber(String handoverReceiptNumber) { this.handoverReceiptNumber = handoverReceiptNumber; }
            public String getHoldingLocationName() { return holdingLocationName; }
            public void setHoldingLocationName(String holdingLocationName) { this.holdingLocationName = holdingLocationName; }
            public String getRecordedByName() { return recordedByName; }
            public void setRecordedByName(String recordedByName) { this.recordedByName = recordedByName; }
            public String getRemarks() { return remarks; }
            public void setRemarks(String remarks) { this.remarks = remarks; }
        }

        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
        public int getTotalAllocations() { return totalAllocations; }
        public void setTotalAllocations(int totalAllocations) { this.totalAllocations = totalAllocations; }
        public int getDirectDispatchHeads() { return directDispatchHeads; }
        public void setDirectDispatchHeads(int directDispatchHeads) { this.directDispatchHeads = directDispatchHeads; }
        public BigDecimal getDirectDispatchWeightKg() { return directDispatchWeightKg; }
        public void setDirectDispatchWeightKg(BigDecimal directDispatchWeightKg) { this.directDispatchWeightKg = directDispatchWeightKg; }
        public int getMarinationHeads() { return marinationHeads; }
        public void setMarinationHeads(int marinationHeads) { this.marinationHeads = marinationHeads; }
        public BigDecimal getMarinationWeightKg() { return marinationWeightKg; }
        public void setMarinationWeightKg(BigDecimal marinationWeightKg) { this.marinationWeightKg = marinationWeightKg; }
        public int getTotalFcaHeads() { return totalFcaHeads; }
        public void setTotalFcaHeads(int totalFcaHeads) { this.totalFcaHeads = totalFcaHeads; }
        public BigDecimal getTotalFcaWeightKg() { return totalFcaWeightKg; }
        public void setTotalFcaWeightKg(BigDecimal totalFcaWeightKg) { this.totalFcaWeightKg = totalFcaWeightKg; }
        public int getConfirmedCount() { return confirmedCount; }
        public void setConfirmedCount(int confirmedCount) { this.confirmedCount = confirmedCount; }
        public int getPendingCount() { return pendingCount; }
        public void setPendingCount(int pendingCount) { this.pendingCount = pendingCount; }
        public List<Row> getRows() { return rows; }
        public void setRows(List<Row> rows) { this.rows = rows; }
    }

    // 2. Marination Batch & Curing History Report
    public static class MarinationHistoryReportResponse {
        private LocalDate startDate;
        private LocalDate endDate;
        private int totalBatches;
        private int tumblerPrepCount;
        private int rubbedMarinationCount;
        private int releasedCount;
        private int activeCuringCount;
        private int earlyReleaseCount;
        private int totalInitialHeads;
        private BigDecimal totalInitialWeightKg = BigDecimal.ZERO;
        private int totalReleasedHeads;
        private BigDecimal totalReleasedWeightKg = BigDecimal.ZERO;
        private int totalDiscrepancyHeads;
        private BigDecimal totalDiscrepancyWeightKg = BigDecimal.ZERO;
        private List<Row> rows = new ArrayList<>();

        public static class Row {
            private UUID id;
            private String batchNumber;
            private String productionOrderNumber;
            private String fcaAllocationNumber;
            private String locationName;
            private MarinationMethod marinationMethod;
            private int curingDurationHours;
            private String nextProcess;
            private MarinationBatchStatus status;
            private int initialHeads;
            private BigDecimal initialWeightKg = BigDecimal.ZERO;
            private Integer releasedHeads;
            private BigDecimal releasedWeightKg;
            private int discrepancyHeads;
            private BigDecimal discrepancyWeightKg = BigDecimal.ZERO;
            private LocalDateTime curingStartedAt;
            private LocalDateTime requiredCompletionAt;
            private LocalDateTime curingCompletedAt;
            private LocalDateTime releasedAt;
            private boolean earlyRelease;
            private String earlyReleaseReason;
            private String earlyReleaseAuthorizedByName;
            private String releaseDestination;

            public UUID getId() { return id; }
            public void setId(UUID id) { this.id = id; }
            public String getBatchNumber() { return batchNumber; }
            public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }
            public String getProductionOrderNumber() { return productionOrderNumber; }
            public void setProductionOrderNumber(String productionOrderNumber) { this.productionOrderNumber = productionOrderNumber; }
            public String getFcaAllocationNumber() { return fcaAllocationNumber; }
            public void setFcaAllocationNumber(String fcaAllocationNumber) { this.fcaAllocationNumber = fcaAllocationNumber; }
            public String getLocationName() { return locationName; }
            public void setLocationName(String locationName) { this.locationName = locationName; }
            public MarinationMethod getMarinationMethod() { return marinationMethod; }
            public void setMarinationMethod(MarinationMethod marinationMethod) { this.marinationMethod = marinationMethod; }
            public int getCuringDurationHours() { return curingDurationHours; }
            public void setCuringDurationHours(int curingDurationHours) { this.curingDurationHours = curingDurationHours; }
            public String getNextProcess() { return nextProcess; }
            public void setNextProcess(String nextProcess) { this.nextProcess = nextProcess; }
            public MarinationBatchStatus getStatus() { return status; }
            public void setStatus(MarinationBatchStatus status) { this.status = status; }
            public int getInitialHeads() { return initialHeads; }
            public void setInitialHeads(int initialHeads) { this.initialHeads = initialHeads; }
            public BigDecimal getInitialWeightKg() { return initialWeightKg; }
            public void setInitialWeightKg(BigDecimal initialWeightKg) { this.initialWeightKg = initialWeightKg; }
            public Integer getReleasedHeads() { return releasedHeads; }
            public void setReleasedHeads(Integer releasedHeads) { this.releasedHeads = releasedHeads; }
            public BigDecimal getReleasedWeightKg() { return releasedWeightKg; }
            public void setReleasedWeightKg(BigDecimal releasedWeightKg) { this.releasedWeightKg = releasedWeightKg; }
            public int getDiscrepancyHeads() { return discrepancyHeads; }
            public void setDiscrepancyHeads(int discrepancyHeads) { this.discrepancyHeads = discrepancyHeads; }
            public BigDecimal getDiscrepancyWeightKg() { return discrepancyWeightKg; }
            public void setDiscrepancyWeightKg(BigDecimal discrepancyWeightKg) { this.discrepancyWeightKg = discrepancyWeightKg; }
            public LocalDateTime getCuringStartedAt() { return curingStartedAt; }
            public void setCuringStartedAt(LocalDateTime curingStartedAt) { this.curingStartedAt = curingStartedAt; }
            public LocalDateTime getRequiredCompletionAt() { return requiredCompletionAt; }
            public void setRequiredCompletionAt(LocalDateTime requiredCompletionAt) { this.requiredCompletionAt = requiredCompletionAt; }
            public LocalDateTime getCuringCompletedAt() { return curingCompletedAt; }
            public void setCuringCompletedAt(LocalDateTime curingCompletedAt) { this.curingCompletedAt = curingCompletedAt; }
            public LocalDateTime getReleasedAt() { return releasedAt; }
            public void setReleasedAt(LocalDateTime releasedAt) { this.releasedAt = releasedAt; }
            public boolean isEarlyRelease() { return earlyRelease; }
            public void setEarlyRelease(boolean earlyRelease) { this.earlyRelease = earlyRelease; }
            public String getEarlyReleaseReason() { return earlyReleaseReason; }
            public void setEarlyReleaseReason(String earlyReleaseReason) { this.earlyReleaseReason = earlyReleaseReason; }
            public String getEarlyReleaseAuthorizedByName() { return earlyReleaseAuthorizedByName; }
            public void setEarlyReleaseAuthorizedByName(String earlyReleaseAuthorizedByName) { this.earlyReleaseAuthorizedByName = earlyReleaseAuthorizedByName; }
            public String getReleaseDestination() { return releaseDestination; }
            public void setReleaseDestination(String releaseDestination) { this.releaseDestination = releaseDestination; }
        }

        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
        public int getTotalBatches() { return totalBatches; }
        public void setTotalBatches(int totalBatches) { this.totalBatches = totalBatches; }
        public int getTumblerPrepCount() { return tumblerPrepCount; }
        public void setTumblerPrepCount(int tumblerPrepCount) { this.tumblerPrepCount = tumblerPrepCount; }
        public int getRubbedMarinationCount() { return rubbedMarinationCount; }
        public void setRubbedMarinationCount(int rubbedMarinationCount) { this.rubbedMarinationCount = rubbedMarinationCount; }
        public int getReleasedCount() { return releasedCount; }
        public void setReleasedCount(int releasedCount) { this.releasedCount = releasedCount; }
        public int getActiveCuringCount() { return activeCuringCount; }
        public void setActiveCuringCount(int activeCuringCount) { this.activeCuringCount = activeCuringCount; }
        public int getEarlyReleaseCount() { return earlyReleaseCount; }
        public void setEarlyReleaseCount(int earlyReleaseCount) { this.earlyReleaseCount = earlyReleaseCount; }
        public int getTotalInitialHeads() { return totalInitialHeads; }
        public void setTotalInitialHeads(int totalInitialHeads) { this.totalInitialHeads = totalInitialHeads; }
        public BigDecimal getTotalInitialWeightKg() { return totalInitialWeightKg; }
        public void setTotalInitialWeightKg(BigDecimal totalInitialWeightKg) { this.totalInitialWeightKg = totalInitialWeightKg; }
        public int getTotalReleasedHeads() { return totalReleasedHeads; }
        public void setTotalReleasedHeads(int totalReleasedHeads) { this.totalReleasedHeads = totalReleasedHeads; }
        public BigDecimal getTotalReleasedWeightKg() { return totalReleasedWeightKg; }
        public void setTotalReleasedWeightKg(BigDecimal totalReleasedWeightKg) { this.totalReleasedWeightKg = totalReleasedWeightKg; }
        public int getTotalDiscrepancyHeads() { return totalDiscrepancyHeads; }
        public void setTotalDiscrepancyHeads(int totalDiscrepancyHeads) { this.totalDiscrepancyHeads = totalDiscrepancyHeads; }
        public BigDecimal getTotalDiscrepancyWeightKg() { return totalDiscrepancyWeightKg; }
        public void setTotalDiscrepancyWeightKg(BigDecimal totalDiscrepancyWeightKg) { this.totalDiscrepancyWeightKg = totalDiscrepancyWeightKg; }
        public List<Row> getRows() { return rows; }
        public void setRows(List<Row> rows) { this.rows = rows; }
    }

    // 3. Dispatch Report (Customer Dispatches)
    public static class DispatchReportResponse {
        private LocalDate startDate;
        private LocalDate endDate;
        private int totalDispatches;
        private int totalDispatchedHeads;
        private BigDecimal totalDispatchedWeightKg = BigDecimal.ZERO;
        private List<Row> rows = new ArrayList<>();

        public static class Row {
            private UUID id;
            private String releaseNumber;
            private LocalDate releaseDate;
            private String dispatchReference;
            private String recipientName;
            private String destination;
            private String truckPlateNumber;
            private String sourceLocationName;
            private String productSummary;
            private int headsDispatched;
            private BigDecimal weightKgDispatched = BigDecimal.ZERO;
            private String authorizedBy;
            private String releasedByName;
            private LocalDateTime releasedAt;
            private String remarks;

            public UUID getId() { return id; }
            public void setId(UUID id) { this.id = id; }
            public String getReleaseNumber() { return releaseNumber; }
            public void setReleaseNumber(String releaseNumber) { this.releaseNumber = releaseNumber; }
            public LocalDate getReleaseDate() { return releaseDate; }
            public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }
            public String getDispatchReference() { return dispatchReference; }
            public void setDispatchReference(String dispatchReference) { this.dispatchReference = dispatchReference; }
            public String getRecipientName() { return recipientName; }
            public void setRecipientName(String recipientName) { this.recipientName = recipientName; }
            public String getDestination() { return destination; }
            public void setDestination(String destination) { this.destination = destination; }
            public String getTruckPlateNumber() { return truckPlateNumber; }
            public void setTruckPlateNumber(String truckPlateNumber) { this.truckPlateNumber = truckPlateNumber; }
            public String getSourceLocationName() { return sourceLocationName; }
            public void setSourceLocationName(String sourceLocationName) { this.sourceLocationName = sourceLocationName; }
            public String getProductSummary() { return productSummary; }
            public void setProductSummary(String productSummary) { this.productSummary = productSummary; }
            public int getHeadsDispatched() { return headsDispatched; }
            public void setHeadsDispatched(int headsDispatched) { this.headsDispatched = headsDispatched; }
            public BigDecimal getWeightKgDispatched() { return weightKgDispatched; }
            public void setWeightKgDispatched(BigDecimal weightKgDispatched) { this.weightKgDispatched = weightKgDispatched; }
            public String getAuthorizedBy() { return authorizedBy; }
            public void setAuthorizedBy(String authorizedBy) { this.authorizedBy = authorizedBy; }
            public String getReleasedByName() { return releasedByName; }
            public void setReleasedByName(String releasedByName) { this.releasedByName = releasedByName; }
            public LocalDateTime getReleasedAt() { return releasedAt; }
            public void setReleasedAt(LocalDateTime releasedAt) { this.releasedAt = releasedAt; }
            public String getRemarks() { return remarks; }
            public void setRemarks(String remarks) { this.remarks = remarks; }
        }

        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
        public int getTotalDispatches() { return totalDispatches; }
        public void setTotalDispatches(int totalDispatches) { this.totalDispatches = totalDispatches; }
        public int getTotalDispatchedHeads() { return totalDispatchedHeads; }
        public void setTotalDispatchedHeads(int totalDispatchedHeads) { this.totalDispatchedHeads = totalDispatchedHeads; }
        public BigDecimal getTotalDispatchedWeightKg() { return totalDispatchedWeightKg; }
        public void setTotalDispatchedWeightKg(BigDecimal totalDispatchedWeightKg) { this.totalDispatchedWeightKg = totalDispatchedWeightKg; }
        public List<Row> getRows() { return rows; }
        public void setRows(List<Row> rows) { this.rows = rows; }
    }
}
