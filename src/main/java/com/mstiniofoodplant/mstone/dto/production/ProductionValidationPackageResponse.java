package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ProductionValidationPackageResponse {

    // 1. Production Order Header & Metadata
    private UUID productionOrderId;
    private String productionOrderNumber;
    private LocalDate productionDate;
    private String productionLine;
    private ProductionOrderStatus status;
    private Integer targetHeads;
    private Integer actualHeadsProcessed;

    private UUID lineLeaderId;
    private String lineLeaderName;
    private UUID supervisorId;
    private String supervisorName;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime startedAt;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime completedAt;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime submittedAt;
    private String submittedByName;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime validatedAt;
    private String validatedByName;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime closedAt;
    private String closedByName;

    // 2. Receiving Dossier
    private Integer totalTrucksReceived;
    private Integer totalDeliveredHeads;
    private Integer totalDoaHeads;
    private Integer totalDaaHeads;
    private Integer totalAcceptedHeads;
    private Integer availableForProcessingHeads;
    private BigDecimal totalLiveWeightReceivedKg;

    // 3. Hourly Monitoring Dossier
    private Integer totalHourlyLogsRecorded;
    private Integer totalHourlyActualHeads;
    private Integer hourlyVarianceHeads;
    private Double hourlyTargetAchievementRate;
    private Integer missingIntervalsCount;

    // 4. Downtime Dossier
    private Integer totalDowntimeIncidents;
    private Integer totalDowntimeMinutes;
    private String totalDowntimeFormatted;

    // 5. QA Dossier
    private Integer totalInspectionsCount;
    private BigDecimal fcbAllowanceRate;
    private Integer fcbAllowanceHeads;
    private Integer totalFcbHeads;
    private Double fcbRatePercent;
    private Boolean fcbExceeded;

    private BigDecimal fccAllowanceRate;
    private Integer fccAllowanceHeads;
    private Integer totalFccHeads;
    private Double fccRatePercent;
    private Boolean fccExceeded;
    private BigDecimal totalFccRecoveredWeightKg;
    private BigDecimal totalFccCondemnedWeightKg;

    private Integer totalFullyCondemnedHeads;
    private BigDecimal totalFullyCondemnedWeightKg;
    private Double condemnationRatePercent;
    private Integer totalUniqueDefectiveHeads;
    private List<QaDefectFrequencyDto> topDefects = new ArrayList<>();

    // 6. Daily Output & Yield Dossier
    private Boolean hasOutputRecord;
    private String outputNumber;
    private BigDecimal liveWeightProcessedKg;
    private BigDecimal dressedWeightKg;
    private BigDecimal dressingYieldPercent;
    private BigDecimal saleableProductYieldPercent;
    private Integer regularWholeHeads;
    private BigDecimal regularWholeWeightKg;
    private Boolean isReconciled;
    private Integer reconciliationVarianceHeads;

    // 7. Validation Checklist & Status
    private Boolean isReadyForValidation;
    private Integer blockingIssuesCount = 0;
    private Integer warningsCount = 0;
    private List<ValidationCheckItemDto> checklist = new ArrayList<>();

    // 8. Review History
    private List<ProductionOrderReviewResponse> reviewHistory = new ArrayList<>();

    public ProductionValidationPackageResponse() {
    }

    public UUID getProductionOrderId() {
        return productionOrderId;
    }

    public void setProductionOrderId(UUID productionOrderId) {
        this.productionOrderId = productionOrderId;
    }

    public String getProductionOrderNumber() {
        return productionOrderNumber;
    }

    public void setProductionOrderNumber(String productionOrderNumber) {
        this.productionOrderNumber = productionOrderNumber;
    }

    public LocalDate getProductionDate() {
        return productionDate;
    }

    public void setProductionDate(LocalDate productionDate) {
        this.productionDate = productionDate;
    }

    public String getProductionLine() {
        return productionLine;
    }

    public void setProductionLine(String productionLine) {
        this.productionLine = productionLine;
    }

    public ProductionOrderStatus getStatus() {
        return status;
    }

    public void setStatus(ProductionOrderStatus status) {
        this.status = status;
    }

    public Integer getTargetHeads() {
        return targetHeads;
    }

    public void setTargetHeads(Integer targetHeads) {
        this.targetHeads = targetHeads;
    }

    public Integer getActualHeadsProcessed() {
        return actualHeadsProcessed;
    }

    public void setActualHeadsProcessed(Integer actualHeadsProcessed) {
        this.actualHeadsProcessed = actualHeadsProcessed;
    }

    public UUID getLineLeaderId() {
        return lineLeaderId;
    }

    public void setLineLeaderId(UUID lineLeaderId) {
        this.lineLeaderId = lineLeaderId;
    }

    public String getLineLeaderName() {
        return lineLeaderName;
    }

    public void setLineLeaderName(String lineLeaderName) {
        this.lineLeaderName = lineLeaderName;
    }

    public UUID getSupervisorId() {
        return supervisorId;
    }

    public void setSupervisorId(UUID supervisorId) {
        this.supervisorId = supervisorId;
    }

    public String getSupervisorName() {
        return supervisorName;
    }

    public void setSupervisorName(String supervisorName) {
        this.supervisorName = supervisorName;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public String getSubmittedByName() {
        return submittedByName;
    }

    public void setSubmittedByName(String submittedByName) {
        this.submittedByName = submittedByName;
    }

    public LocalDateTime getValidatedAt() {
        return validatedAt;
    }

    public void setValidatedAt(LocalDateTime validatedAt) {
        this.validatedAt = validatedAt;
    }

    public String getValidatedByName() {
        return validatedByName;
    }

    public void setValidatedByName(String validatedByName) {
        this.validatedByName = validatedByName;
    }

    public LocalDateTime getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(LocalDateTime closedAt) {
        this.closedAt = closedAt;
    }

    public String getClosedByName() {
        return closedByName;
    }

    public void setClosedByName(String closedByName) {
        this.closedByName = closedByName;
    }

    public Integer getTotalTrucksReceived() {
        return totalTrucksReceived;
    }

    public void setTotalTrucksReceived(Integer totalTrucksReceived) {
        this.totalTrucksReceived = totalTrucksReceived;
    }

    public Integer getTotalDeliveredHeads() {
        return totalDeliveredHeads;
    }

    public void setTotalDeliveredHeads(Integer totalDeliveredHeads) {
        this.totalDeliveredHeads = totalDeliveredHeads;
    }

    public Integer getTotalDoaHeads() {
        return totalDoaHeads;
    }

    public void setTotalDoaHeads(Integer totalDoaHeads) {
        this.totalDoaHeads = totalDoaHeads;
    }

    public Integer getTotalDaaHeads() {
        return totalDaaHeads;
    }

    public void setTotalDaaHeads(Integer totalDaaHeads) {
        this.totalDaaHeads = totalDaaHeads;
    }

    public Integer getTotalAcceptedHeads() {
        return totalAcceptedHeads;
    }

    public void setTotalAcceptedHeads(Integer totalAcceptedHeads) {
        this.totalAcceptedHeads = totalAcceptedHeads;
    }

    public Integer getAvailableForProcessingHeads() {
        return availableForProcessingHeads;
    }

    public void setAvailableForProcessingHeads(Integer availableForProcessingHeads) {
        this.availableForProcessingHeads = availableForProcessingHeads;
    }

    public BigDecimal getTotalLiveWeightReceivedKg() {
        return totalLiveWeightReceivedKg;
    }

    public void setTotalLiveWeightReceivedKg(BigDecimal totalLiveWeightReceivedKg) {
        this.totalLiveWeightReceivedKg = totalLiveWeightReceivedKg;
    }

    public Integer getTotalHourlyLogsRecorded() {
        return totalHourlyLogsRecorded;
    }

    public void setTotalHourlyLogsRecorded(Integer totalHourlyLogsRecorded) {
        this.totalHourlyLogsRecorded = totalHourlyLogsRecorded;
    }

    public Integer getTotalHourlyActualHeads() {
        return totalHourlyActualHeads;
    }

    public void setTotalHourlyActualHeads(Integer totalHourlyActualHeads) {
        this.totalHourlyActualHeads = totalHourlyActualHeads;
    }

    public Integer getHourlyVarianceHeads() {
        return hourlyVarianceHeads;
    }

    public void setHourlyVarianceHeads(Integer hourlyVarianceHeads) {
        this.hourlyVarianceHeads = hourlyVarianceHeads;
    }

    public Double getHourlyTargetAchievementRate() {
        return hourlyTargetAchievementRate;
    }

    public void setHourlyTargetAchievementRate(Double hourlyTargetAchievementRate) {
        this.hourlyTargetAchievementRate = hourlyTargetAchievementRate;
    }

    public Integer getMissingIntervalsCount() {
        return missingIntervalsCount;
    }

    public void setMissingIntervalsCount(Integer missingIntervalsCount) {
        this.missingIntervalsCount = missingIntervalsCount;
    }

    public Integer getTotalDowntimeIncidents() {
        return totalDowntimeIncidents;
    }

    public void setTotalDowntimeIncidents(Integer totalDowntimeIncidents) {
        this.totalDowntimeIncidents = totalDowntimeIncidents;
    }

    public Integer getTotalDowntimeMinutes() {
        return totalDowntimeMinutes;
    }

    public void setTotalDowntimeMinutes(Integer totalDowntimeMinutes) {
        this.totalDowntimeMinutes = totalDowntimeMinutes;
    }

    public String getTotalDowntimeFormatted() {
        return totalDowntimeFormatted;
    }

    public void setTotalDowntimeFormatted(String totalDowntimeFormatted) {
        this.totalDowntimeFormatted = totalDowntimeFormatted;
    }

    public Integer getTotalInspectionsCount() {
        return totalInspectionsCount;
    }

    public void setTotalInspectionsCount(Integer totalInspectionsCount) {
        this.totalInspectionsCount = totalInspectionsCount;
    }

    public BigDecimal getFcbAllowanceRate() {
        return fcbAllowanceRate;
    }

    public void setFcbAllowanceRate(BigDecimal fcbAllowanceRate) {
        this.fcbAllowanceRate = fcbAllowanceRate;
    }

    public Integer getFcbAllowanceHeads() {
        return fcbAllowanceHeads;
    }

    public void setFcbAllowanceHeads(Integer fcbAllowanceHeads) {
        this.fcbAllowanceHeads = fcbAllowanceHeads;
    }

    public Integer getTotalFcbHeads() {
        return totalFcbHeads;
    }

    public void setTotalFcbHeads(Integer totalFcbHeads) {
        this.totalFcbHeads = totalFcbHeads;
    }

    public Double getFcbRatePercent() {
        return fcbRatePercent;
    }

    public void setFcbRatePercent(Double fcbRatePercent) {
        this.fcbRatePercent = fcbRatePercent;
    }

    public Boolean getFcbExceeded() {
        return fcbExceeded;
    }

    public void setFcbExceeded(Boolean fcbExceeded) {
        this.fcbExceeded = fcbExceeded;
    }

    public BigDecimal getFccAllowanceRate() {
        return fccAllowanceRate;
    }

    public void setFccAllowanceRate(BigDecimal fccAllowanceRate) {
        this.fccAllowanceRate = fccAllowanceRate;
    }

    public Integer getFccAllowanceHeads() {
        return fccAllowanceHeads;
    }

    public void setFccAllowanceHeads(Integer fccAllowanceHeads) {
        this.fccAllowanceHeads = fccAllowanceHeads;
    }

    public Integer getTotalFccHeads() {
        return totalFccHeads;
    }

    public void setTotalFccHeads(Integer totalFccHeads) {
        this.totalFccHeads = totalFccHeads;
    }

    public Double getFccRatePercent() {
        return fccRatePercent;
    }

    public void setFccRatePercent(Double fccRatePercent) {
        this.fccRatePercent = fccRatePercent;
    }

    public Boolean getFccExceeded() {
        return fccExceeded;
    }

    public void setFccExceeded(Boolean fccExceeded) {
        this.fccExceeded = fccExceeded;
    }

    public BigDecimal getTotalFccRecoveredWeightKg() {
        return totalFccRecoveredWeightKg;
    }

    public void setTotalFccRecoveredWeightKg(BigDecimal totalFccRecoveredWeightKg) {
        this.totalFccRecoveredWeightKg = totalFccRecoveredWeightKg;
    }

    public BigDecimal getTotalFccCondemnedWeightKg() {
        return totalFccCondemnedWeightKg;
    }

    public void setTotalFccCondemnedWeightKg(BigDecimal totalFccCondemnedWeightKg) {
        this.totalFccCondemnedWeightKg = totalFccCondemnedWeightKg;
    }

    public Integer getTotalFullyCondemnedHeads() {
        return totalFullyCondemnedHeads;
    }

    public void setTotalFullyCondemnedHeads(Integer totalFullyCondemnedHeads) {
        this.totalFullyCondemnedHeads = totalFullyCondemnedHeads;
    }

    public BigDecimal getTotalFullyCondemnedWeightKg() {
        return totalFullyCondemnedWeightKg;
    }

    public void setTotalFullyCondemnedWeightKg(BigDecimal totalFullyCondemnedWeightKg) {
        this.totalFullyCondemnedWeightKg = totalFullyCondemnedWeightKg;
    }

    public Double getCondemnationRatePercent() {
        return condemnationRatePercent;
    }

    public void setCondemnationRatePercent(Double condemnationRatePercent) {
        this.condemnationRatePercent = condemnationRatePercent;
    }

    public Integer getTotalUniqueDefectiveHeads() {
        return totalUniqueDefectiveHeads;
    }

    public void setTotalUniqueDefectiveHeads(Integer totalUniqueDefectiveHeads) {
        this.totalUniqueDefectiveHeads = totalUniqueDefectiveHeads;
    }

    public List<QaDefectFrequencyDto> getTopDefects() {
        return topDefects;
    }

    public void setTopDefects(List<QaDefectFrequencyDto> topDefects) {
        this.topDefects = topDefects;
    }

    public Boolean getHasOutputRecord() {
        return hasOutputRecord;
    }

    public void setHasOutputRecord(Boolean hasOutputRecord) {
        this.hasOutputRecord = hasOutputRecord;
    }

    public String getOutputNumber() {
        return outputNumber;
    }

    public void setOutputNumber(String outputNumber) {
        this.outputNumber = outputNumber;
    }

    public BigDecimal getLiveWeightProcessedKg() {
        return liveWeightProcessedKg;
    }

    public void setLiveWeightProcessedKg(BigDecimal liveWeightProcessedKg) {
        this.liveWeightProcessedKg = liveWeightProcessedKg;
    }

    public BigDecimal getDressedWeightKg() {
        return dressedWeightKg;
    }

    public void setDressedWeightKg(BigDecimal dressedWeightKg) {
        this.dressedWeightKg = dressedWeightKg;
    }

    public BigDecimal getDressingYieldPercent() {
        return dressingYieldPercent;
    }

    public void setDressingYieldPercent(BigDecimal dressingYieldPercent) {
        this.dressingYieldPercent = dressingYieldPercent;
    }

    public BigDecimal getSaleableProductYieldPercent() {
        return saleableProductYieldPercent;
    }

    public void setSaleableProductYieldPercent(BigDecimal saleableProductYieldPercent) {
        this.saleableProductYieldPercent = saleableProductYieldPercent;
    }

    public Integer getRegularWholeHeads() {
        return regularWholeHeads;
    }

    public void setRegularWholeHeads(Integer regularWholeHeads) {
        this.regularWholeHeads = regularWholeHeads;
    }

    public BigDecimal getRegularWholeWeightKg() {
        return regularWholeWeightKg;
    }

    public void setRegularWholeWeightKg(BigDecimal regularWholeWeightKg) {
        this.regularWholeWeightKg = regularWholeWeightKg;
    }

    public Boolean getIsReconciled() {
        return isReconciled;
    }

    public void setIsReconciled(Boolean isReconciled) {
        this.isReconciled = isReconciled;
    }

    public Integer getReconciliationVarianceHeads() {
        return reconciliationVarianceHeads;
    }

    public void setReconciliationVarianceHeads(Integer reconciliationVarianceHeads) {
        this.reconciliationVarianceHeads = reconciliationVarianceHeads;
    }

    public Boolean getIsReadyForValidation() {
        return isReadyForValidation;
    }

    public void setIsReadyForValidation(Boolean isReadyForValidation) {
        this.isReadyForValidation = isReadyForValidation;
    }

    public Integer getBlockingIssuesCount() {
        return blockingIssuesCount;
    }

    public void setBlockingIssuesCount(Integer blockingIssuesCount) {
        this.blockingIssuesCount = blockingIssuesCount;
    }

    public Integer getWarningsCount() {
        return warningsCount;
    }

    public void setWarningsCount(Integer warningsCount) {
        this.warningsCount = warningsCount;
    }

    public List<ValidationCheckItemDto> getChecklist() {
        return checklist;
    }

    public void setChecklist(List<ValidationCheckItemDto> checklist) {
        this.checklist = checklist;
    }

    public List<ProductionOrderReviewResponse> getReviewHistory() {
        return reviewHistory;
    }

    public void setReviewHistory(List<ProductionOrderReviewResponse> reviewHistory) {
        this.reviewHistory = reviewHistory;
    }
}
