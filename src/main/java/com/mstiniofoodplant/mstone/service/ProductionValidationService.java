package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.MissingIntervalDto;
import com.mstiniofoodplant.mstone.dto.production.OrderQaSummaryResponse;
import com.mstiniofoodplant.mstone.dto.production.PendingValidationOrderDto;
import com.mstiniofoodplant.mstone.dto.production.ProductionOrderResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOrderReviewResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionValidationPackageResponse;
import com.mstiniofoodplant.mstone.dto.production.QaDefectFrequencyDto;
import com.mstiniofoodplant.mstone.dto.production.ValidationCheckItemDto;
import com.mstiniofoodplant.mstone.enums.HourlyLogStatus;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.enums.ProductionReviewAction;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.LiveChickenReceipt;
import com.mstiniofoodplant.mstone.model.ProductionAuditLog;
import com.mstiniofoodplant.mstone.model.ProductionDowntimeEvent;
import com.mstiniofoodplant.mstone.model.ProductionHourlyLog;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.model.ProductionOrderReview;
import com.mstiniofoodplant.mstone.model.ProductionOutput;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.LiveChickenReceiptRepository;
import com.mstiniofoodplant.mstone.repository.ProductionAuditLogRepository;
import com.mstiniofoodplant.mstone.repository.ProductionDowntimeEventRepository;
import com.mstiniofoodplant.mstone.repository.ProductionHourlyLogRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderReviewRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOutputRepository;
import com.mstiniofoodplant.mstone.repository.ProductionQaInspectionRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProductionValidationService {

    private final ProductionOrderRepository orderRepository;
    private final ProductionOrderReviewRepository reviewRepository;
    private final ProductionAuditLogRepository auditLogRepository;
    private final LiveChickenReceiptRepository receiptRepository;
    private final ProductionHourlyLogRepository hourlyLogRepository;
    private final ProductionDowntimeEventRepository downtimeRepository;
    private final ProductionQaInspectionRepository qaInspectionRepository;
    private final ProductionOutputRepository outputRepository;
    private final EmployeesRepository employeesRepository;
    private final CurrentUserResolver currentUserResolver;
    private final ProductionHourlyLogService hourlyLogService;
    private final ProductionQaService qaService;
    private final ProductionOrderService orderService;
    private boolean hourlyMonitoringEnabled = true;

    public ProductionValidationService(
            ProductionOrderRepository orderRepository,
            ProductionOrderReviewRepository reviewRepository,
            ProductionAuditLogRepository auditLogRepository,
            LiveChickenReceiptRepository receiptRepository,
            ProductionHourlyLogRepository hourlyLogRepository,
            ProductionDowntimeEventRepository downtimeRepository,
            ProductionQaInspectionRepository qaInspectionRepository,
            ProductionOutputRepository outputRepository,
            EmployeesRepository employeesRepository,
            CurrentUserResolver currentUserResolver,
            ProductionHourlyLogService hourlyLogService,
            ProductionQaService qaService,
            ProductionOrderService orderService) {
        this.orderRepository = orderRepository;
        this.reviewRepository = reviewRepository;
        this.auditLogRepository = auditLogRepository;
        this.receiptRepository = receiptRepository;
        this.hourlyLogRepository = hourlyLogRepository;
        this.downtimeRepository = downtimeRepository;
        this.qaInspectionRepository = qaInspectionRepository;
        this.outputRepository = outputRepository;
        this.employeesRepository = employeesRepository;
        this.currentUserResolver = currentUserResolver;
        this.hourlyLogService = hourlyLogService;
        this.qaService = qaService;
        this.orderService = orderService;
    }

    @Value("${app.features.hourly-monitoring.enabled:false}")
    public void setHourlyMonitoringEnabled(boolean hourlyMonitoringEnabled) {
        this.hourlyMonitoringEnabled = hourlyMonitoringEnabled;
    }

    /**
     * Lists production orders pending supervisor validation.
     */
    @Transactional(readOnly = true)
    public List<PendingValidationOrderDto> getPendingValidationOrders(HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing pending validation orders");

        List<ProductionOrder> pendingOrders = orderRepository.findByStatus(ProductionOrderStatus.PENDING_VALIDATION);

        return pendingOrders.stream().map(order -> {
            PendingValidationOrderDto dto = new PendingValidationOrderDto();
            dto.setProductionOrderId(order.getId());
            dto.setProductionOrderNumber(order.getOrderNumber());
            dto.setProductionDate(order.getProductionDate());
            dto.setProductionLine(order.getProductionLine());
            dto.setStatus(order.getStatus());
            dto.setTargetHeads(order.getTargetHeads());
            dto.setActualHeadsProcessed(order.getActualHeadsProcessed());

            if (order.getLineLeader() != null) {
                dto.setLineLeaderId(order.getLineLeader().getId());
                dto.setLineLeaderName(order.getLineLeader().getFirstName() + " " + order.getLineLeader().getLastName());
            }

            if (order.getSupervisor() != null) {
                dto.setSupervisorId(order.getSupervisor().getId());
                dto.setSupervisorName(order.getSupervisor().getFirstName() + " " + order.getSupervisor().getLastName());
            }

            dto.setSubmittedAt(order.getSubmittedAt());
            if (order.getSubmittedBy() != null) {
                dto.setSubmittedByName(order.getSubmittedBy().getFirstName() + " " + order.getSubmittedBy().getLastName());
            }

            // Output check
            Optional<ProductionOutput> outputOpt = outputRepository.findByProductionOrderId(order.getId());
            if (outputOpt.isPresent()) {
                ProductionOutput out = outputOpt.get();
                dto.setHasOutputRecord(true);
                dto.setIsReconciled(out.getIsReconciled());
                dto.setReconciliationVarianceHeads(out.getReconciliationVarianceHeads());
                dto.setDressingYieldPercent(out.getDressingYieldPercent());
                dto.setSaleableProductYieldPercent(out.getSaleableProductYieldPercent());
            } else {
                dto.setHasOutputRecord(false);
                dto.setIsReconciled(false);
                dto.setReconciliationVarianceHeads(0);
                dto.setDressingYieldPercent(BigDecimal.ZERO);
                dto.setSaleableProductYieldPercent(BigDecimal.ZERO);
            }

            // QA allowance check
            try {
                OrderQaSummaryResponse qaSummary = qaService.getOrderQaSummary(order.getId(), httpRequest);
                dto.setFcbExceeded(qaSummary.getFcbExceeded());
                dto.setFccExceeded(qaSummary.getFccExceeded());
            } catch (Exception ignored) {
                dto.setFcbExceeded(false);
                dto.setFccExceeded(false);
            }

            // Last review comment
            List<ProductionOrderReview> reviews = reviewRepository.findByProductionOrderIdOrderByReviewedAtDesc(order.getId());
            if (!reviews.isEmpty()) {
                ProductionOrderReview lastReview = reviews.get(0);
                dto.setLastReviewAction(lastReview.getAction());
                dto.setLastReviewComments(lastReview.getComments());
            }

            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * Builds comprehensive supervisor validation package for an order with record comparisons and discrepancy checks.
     */
    @Transactional(readOnly = true)
    public ProductionValidationPackageResponse getValidationPackage(UUID orderId, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing production order validation package");

        ProductionOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Production order not found with ID: " + orderId));

        ProductionValidationPackageResponse pkg = new ProductionValidationPackageResponse();

        // 1. Order Header
        pkg.setProductionOrderId(order.getId());
        pkg.setProductionOrderNumber(order.getOrderNumber());
        pkg.setProductionDate(order.getProductionDate());
        pkg.setProductionLine(order.getProductionLine());
        pkg.setStatus(order.getStatus());
        pkg.setTargetHeads(order.getTargetHeads());
        pkg.setActualHeadsProcessed(order.getActualHeadsProcessed());

        if (order.getLineLeader() != null) {
            pkg.setLineLeaderId(order.getLineLeader().getId());
            pkg.setLineLeaderName(order.getLineLeader().getFirstName() + " " + order.getLineLeader().getLastName());
        }
        if (order.getSupervisor() != null) {
            pkg.setSupervisorId(order.getSupervisor().getId());
            pkg.setSupervisorName(order.getSupervisor().getFirstName() + " " + order.getSupervisor().getLastName());
        }

        pkg.setStartedAt(order.getStartedAt());
        pkg.setCompletedAt(order.getCompletedAt());
        pkg.setSubmittedAt(order.getSubmittedAt());
        if (order.getSubmittedBy() != null) {
            pkg.setSubmittedByName(order.getSubmittedBy().getFirstName() + " " + order.getSubmittedBy().getLastName());
        }
        pkg.setValidatedAt(order.getValidatedAt());
        if (order.getValidatedBy() != null) {
            pkg.setValidatedByName(order.getValidatedBy().getFirstName() + " " + order.getValidatedBy().getLastName());
        }
        pkg.setClosedAt(order.getClosedAt());
        if (order.getClosedBy() != null) {
            pkg.setClosedByName(order.getClosedBy().getFirstName() + " " + order.getClosedBy().getLastName());
        }

        // 2. Receiving Dossier
        List<LiveChickenReceipt> receipts = receiptRepository.findByProductionOrderIdOrderByArrivalTimeAsc(orderId);
        int totalTrucks = receipts.size();
        int totalDelivered = receipts.stream().mapToInt(r -> r.getDeliveredHeads() != null ? r.getDeliveredHeads() : 0).sum();
        int totalDoa = receipts.stream().mapToInt(r -> r.getActualDoa() != null ? r.getActualDoa() : 0).sum();
        int totalDaa = receipts.stream().mapToInt(r -> r.getActualDaa() != null ? r.getActualDaa() : 0).sum();
        int totalAccepted = receipts.stream().mapToInt(r -> r.getAcceptedHeads() != null ? r.getAcceptedHeads() : 0).sum();
        int availableForProcessing = receipts.stream().mapToInt(r -> {
            int delivered = r.getDeliveredHeads() != null ? r.getDeliveredHeads() : 0;
            int doa = r.getActualDoa() != null ? r.getActualDoa() : 0;
            int daa = r.getActualDaa() != null ? r.getActualDaa() : 0;
            int computed = Math.max(0, delivered - doa - daa);
            return r.getAvailableHeads() != null ? Math.min(r.getAvailableHeads(), computed) : computed;
        }).sum();
        BigDecimal totalLiveWeight = receipts.stream()
                .map(r -> r.getNetLiveWeightKg() != null ? r.getNetLiveWeightKg() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        pkg.setTotalTrucksReceived(totalTrucks);
        pkg.setTotalDeliveredHeads(totalDelivered);
        pkg.setTotalDoaHeads(totalDoa);
        pkg.setTotalDaaHeads(totalDaa);
        pkg.setTotalAcceptedHeads(totalAccepted);
        pkg.setAvailableForProcessingHeads(availableForProcessing);
        pkg.setTotalLiveWeightReceivedKg(totalLiveWeight.setScale(3, RoundingMode.HALF_UP));

        // 3. Hourly Monitoring Dossier
        int hourlyLogsCount = 0;
        int hourlyActualTotal = 0;
        int hourlyTargetTotal = 0;
        int hourlyVariance = 0;
        double hourlyAchievement = 0.0;
        List<MissingIntervalDto> missingIntervals = Collections.emptyList();

        if (hourlyMonitoringEnabled) {
            List<ProductionHourlyLog> hourlyLogs = hourlyLogRepository.findByProductionOrderIdOrderByStartTimeAsc(orderId);
            hourlyLogsCount = hourlyLogs.size();
            hourlyActualTotal = hourlyLogs.stream().mapToInt(l -> l.getActualHeads() != null ? l.getActualHeads() : 0).sum();
            hourlyTargetTotal = hourlyLogs.stream().mapToInt(l -> l.getTargetHeads() != null ? l.getTargetHeads() : 0).sum();
            hourlyVariance = hourlyActualTotal - hourlyTargetTotal;
            hourlyAchievement = hourlyTargetTotal > 0
                    ? BigDecimal.valueOf(((double) hourlyActualTotal / hourlyTargetTotal) * 100.0).setScale(2, RoundingMode.HALF_UP).doubleValue()
                    : 0.0;

            try {
                com.mstiniofoodplant.mstone.dto.production.OrderHourlyMonitoringResponse monitoring =
                        hourlyLogService.getOrderHourlyMonitoring(orderId, httpRequest);
                if (monitoring != null && monitoring.getMissingIntervals() != null) {
                    missingIntervals = monitoring.getMissingIntervals();
                }
            } catch (Exception ignored) {
            }
        }

        pkg.setTotalHourlyLogsRecorded(hourlyLogsCount);
        pkg.setTotalHourlyActualHeads(hourlyActualTotal);
        pkg.setHourlyVarianceHeads(hourlyVariance);
        pkg.setHourlyTargetAchievementRate(hourlyAchievement);
        pkg.setMissingIntervalsCount(missingIntervals.size());

        // 4. Downtime Dossier
        List<ProductionDowntimeEvent> downtimeEvents = downtimeRepository.findByProductionOrderIdOrderByStartTimeAsc(orderId);
        int downtimeIncidents = downtimeEvents.size();
        int totalDowntimeMins = downtimeEvents.stream().mapToInt(e -> e.getDurationMinutes() != null ? e.getDurationMinutes() : 0).sum();
        pkg.setTotalDowntimeIncidents(downtimeIncidents);
        pkg.setTotalDowntimeMinutes(totalDowntimeMins);
        pkg.setTotalDowntimeFormatted(formatMinutes(totalDowntimeMins));

        // 5. QA Dossier
        OrderQaSummaryResponse qaSummary = qaService.getOrderQaSummary(orderId, httpRequest);
        pkg.setTotalInspectionsCount(qaSummary.getTotalInspectionsCount());
        pkg.setFcbAllowanceRate(qaSummary.getFcbAllowanceRate());
        pkg.setFcbAllowanceHeads(qaSummary.getFcbAllowanceHeads());
        pkg.setTotalFcbHeads(qaSummary.getTotalFcbHeads());
        pkg.setFcbRatePercent(qaSummary.getFcbRatePercent());
        pkg.setFcbExceeded(qaSummary.getFcbExceeded());

        pkg.setFccAllowanceRate(qaSummary.getFccAllowanceRate());
        pkg.setFccAllowanceHeads(qaSummary.getFccAllowanceHeads());
        pkg.setTotalFccHeads(qaSummary.getTotalFccHeads());
        pkg.setFccRatePercent(qaSummary.getFccRatePercent());
        pkg.setFccExceeded(qaSummary.getFccExceeded());
        pkg.setTotalFccRecoveredWeightKg(qaSummary.getTotalFccRecoveredWeightKg());
        pkg.setTotalFccCondemnedWeightKg(qaSummary.getTotalFccCondemnedWeightKg());

        pkg.setTotalFullyCondemnedHeads(qaSummary.getTotalFullyCondemnedHeads());
        pkg.setTotalFullyCondemnedWeightKg(qaSummary.getTotalFullyCondemnedWeightKg());
        pkg.setCondemnationRatePercent(qaSummary.getCondemnationRatePercent());
        pkg.setTotalUniqueDefectiveHeads(qaSummary.getTotalUniqueDefectiveHeads());
        pkg.setTopDefects(qaSummary.getDefectFrequencies());

        // 6. Daily Output Dossier
        Optional<ProductionOutput> outputOpt = outputRepository.findByProductionOrderId(orderId);
        ProductionOutput output = outputOpt.orElse(null);

        if (output != null) {
            pkg.setHasOutputRecord(true);
            pkg.setOutputNumber(output.getOutputNumber());
            pkg.setLiveWeightProcessedKg(output.getLiveWeightProcessedKg());
            pkg.setDressedWeightKg(output.getDressedWeightKg());
            pkg.setDressingYieldPercent(output.getDressingYieldPercent());
            pkg.setSaleableProductYieldPercent(output.getSaleableProductYieldPercent());
            pkg.setRegularWholeHeads(output.getRegularWholeHeads());
            pkg.setRegularWholeWeightKg(output.getRegularWholeWeightKg());
            pkg.setIsReconciled(output.getIsReconciled());
            pkg.setReconciliationVarianceHeads(output.getReconciliationVarianceHeads());
        } else {
            pkg.setHasOutputRecord(false);
            pkg.setIsReconciled(false);
            pkg.setReconciliationVarianceHeads(0);
            pkg.setDressingYieldPercent(BigDecimal.ZERO);
            pkg.setSaleableProductYieldPercent(BigDecimal.ZERO);
        }

        // 7. Validation Checklist & Discrepancy Indicators
        List<ValidationCheckItemDto> checklist = new ArrayList<>();
        int blockingCount = 0;
        int warningsCount = 0;

        // Check 1: Daily Output Recorded
        if (output != null) {
            checklist.add(new ValidationCheckItemDto(
                    "OUTPUT_RECORDED",
                    "Daily Production Output Record",
                    "PASS",
                    "Consolidated daily output recorded (" + output.getOutputNumber() + ") with " + output.getDressedWeightKg() + " kg dressed.",
                    "INFO"
            ));
        } else {
            blockingCount++;
            checklist.add(new ValidationCheckItemDto(
                    "OUTPUT_RECORDED",
                    "Daily Production Output Record",
                    "FAIL",
                    "Daily production output has not been recorded yet. Output record is mandatory before validation.",
                    "CRITICAL"
            ));
        }

        // Check 2: Head Balance Reconciliation
        if (output != null) {
            if (Boolean.TRUE.equals(output.getIsReconciled())) {
                checklist.add(new ValidationCheckItemDto(
                        "HEAD_RECONCILIATION",
                        "Daily Head Balance Reconciliation",
                        "PASS",
                        "All processed heads (" + output.getHeadsProcessed() + ") are perfectly accounted for (Regular: " +
                        output.getRegularWholeHeads() + ", FCB: " + output.getFcbHeads() + ", FCC: " + output.getFccHeads() +
                        ", Condemned: " + output.getFullyCondemnedHeads() + ").",
                        "INFO"
                ));
            } else {
                blockingCount++;
                checklist.add(new ValidationCheckItemDto(
                        "HEAD_RECONCILIATION",
                        "Daily Head Balance Reconciliation",
                        "FAIL",
                        "Reconciliation Discrepancy: Variance of " + output.getReconciliationVarianceHeads() +
                        " heads between processed and classified dispositions. Must balance before validation.",
                        "CRITICAL"
                ));
            }
        } else {
            checklist.add(new ValidationCheckItemDto(
                    "HEAD_RECONCILIATION",
                    "Daily Head Balance Reconciliation",
                    "WARN",
                    "Pending daily output submission to verify head balance reconciliation.",
                    "WARNING"
            ));
            warningsCount++;
        }

        // Check 3: Hourly Logs Completeness
        if (!hourlyMonitoringEnabled) {
            checklist.add(new ValidationCheckItemDto(
                    "HOURLY_LOGS",
                    "Hourly Production Logs Coverage",
                    "INFO",
                    "Hourly Production Monitoring is currently under development and skipped during validation.",
                    "INFO"
            ));
        } else if (missingIntervals.isEmpty()) {
            checklist.add(new ValidationCheckItemDto(
                    "HOURLY_LOGS",
                    "Hourly Production Logs Coverage",
                    "PASS",
                    "All shift intervals recorded (" + hourlyLogsCount + " logs, " + hourlyActualTotal + " heads processed).",
                    "INFO"
            ));
        } else {
            warningsCount++;
            checklist.add(new ValidationCheckItemDto(
                    "HOURLY_LOGS",
                    "Hourly Production Logs Coverage",
                    "WARN",
                    missingIntervals.size() + " unrecorded hourly interval(s) detected during scheduled shift.",
                    "WARNING"
            ));
        }

        // Check 4: FCB Quality Allowance (4.0%)
        if (Boolean.TRUE.equals(qaSummary.getFcbExceeded())) {
            warningsCount++;
            checklist.add(new ValidationCheckItemDto(
                    "FCB_ALLOWANCE",
                    "FCB Quality Allowance (4.0%)",
                    "WARN",
                    "FCB count (" + qaSummary.getTotalFcbHeads() + " heads, " + qaSummary.getFcbRatePercent() +
                    "%) exceeded standard allowance of " + qaSummary.getFcbAllowanceHeads() + " heads.",
                    "WARNING"
            ));
        } else {
            checklist.add(new ValidationCheckItemDto(
                    "FCB_ALLOWANCE",
                    "FCB Quality Allowance (4.0%)",
                    "PASS",
                    "FCB count (" + qaSummary.getTotalFcbHeads() + " heads, " + qaSummary.getFcbRatePercent() +
                    "%) within standard 4.0% allowance (" + qaSummary.getFcbAllowanceHeads() + " heads).",
                    "INFO"
            ));
        }

        // Check 5: FCC Quality Allowance (1.0%)
        if (Boolean.TRUE.equals(qaSummary.getFccExceeded())) {
            warningsCount++;
            checklist.add(new ValidationCheckItemDto(
                    "FCC_ALLOWANCE",
                    "FCC Quality Allowance (1.0%)",
                    "WARN",
                    "FCC count (" + qaSummary.getTotalFccHeads() + " heads, " + qaSummary.getFccRatePercent() +
                    "%) exceeded standard allowance of " + qaSummary.getFccAllowanceHeads() + " heads.",
                    "WARNING"
            ));
        } else {
            checklist.add(new ValidationCheckItemDto(
                    "FCC_ALLOWANCE",
                    "FCC Quality Allowance (1.0%)",
                    "PASS",
                    "FCC count (" + qaSummary.getTotalFccHeads() + " heads, " + qaSummary.getFccRatePercent() +
                    "%) within standard 1.0% allowance (" + qaSummary.getFccAllowanceHeads() + " heads).",
                    "INFO"
            ));
        }

        // Check 6: Receiving vs Processing Discrepancy (DOA and DAA must never be processed or dressed)
        if (totalTrucks > 0) {
            int outputHeads = (output != null && output.getHeadsProcessed() != null) ? output.getHeadsProcessed() : 0;
            int dressedAndClassifiedHeads = output != null
                    ? (output.getRegularWholeHeads() != null ? output.getRegularWholeHeads() : 0)
                    + (output.getFcbHeads() != null ? output.getFcbHeads() : 0)
                    + (output.getFccHeads() != null ? output.getFccHeads() : 0)
                    + (output.getFullyCondemnedHeads() != null ? output.getFullyCondemnedHeads() : 0)
                    : 0;
            int orderHeads = order.getActualHeadsProcessed() != null ? order.getActualHeadsProcessed() : 0;
            int headsProcessedVal = Math.max(Math.max(outputHeads, dressedAndClassifiedHeads), Math.max(orderHeads, hourlyActualTotal));
            int receivingDiff = availableForProcessing - headsProcessedVal;
            if (headsProcessedVal > availableForProcessing) {
                blockingCount++;
                checklist.add(new ValidationCheckItemDto(
                        "RECEIVING_COMPARISON",
                        "Receiving vs Processed/Dressed Heads (DOA/DAA Excluded)",
                        "FAIL",
                        "Processed/dressed heads (" + headsProcessedVal + ") exceed available live birds for processing (" +
                        availableForProcessing + " out of " + totalDelivered + " delivered; DOA: " + totalDoa +
                        ", DAA: " + totalDaa + "). DOA and DAA birds must not be processed or dressed.",
                        "CRITICAL"
                ));
            } else {
                checklist.add(new ValidationCheckItemDto(
                        "RECEIVING_COMPARISON",
                        "Receiving vs Processed/Dressed Heads (DOA/DAA Excluded)",
                        "PASS",
                        "DOA (" + totalDoa + ") and DAA (" + totalDaa + ") excluded. Truck receiving recorded " +
                        totalAccepted + " accepted birds (" + availableForProcessing +
                        " available after DAA). Actual processed/dressed: " + headsProcessedVal +
                        " birds (Remaining available: " + receivingDiff + ").",
                        "INFO"
                ));
            }
        } else {
            warningsCount++;
            checklist.add(new ValidationCheckItemDto(
                    "RECEIVING_COMPARISON",
                    "Receiving vs Processed/Dressed Heads (DOA/DAA Excluded)",
                    "WARN",
                    "No truck receiving records attached to this production order.",
                    "WARNING"
            ));
        }

        pkg.setChecklist(checklist);
        pkg.setBlockingIssuesCount(blockingCount);
        pkg.setWarningsCount(warningsCount);
        pkg.setIsReadyForValidation(blockingCount == 0 &&
                (order.getStatus() == ProductionOrderStatus.PENDING_VALIDATION || order.getStatus() == ProductionOrderStatus.COMPLETED));

        // 8. Review History
        List<ProductionOrderReviewResponse> reviewResponses = reviewRepository.findByProductionOrderIdOrderByReviewedAtDesc(orderId).stream()
                .map(r -> {
                    ProductionOrderReviewResponse res = new ProductionOrderReviewResponse();
                    res.setId(r.getId());
                    if (r.getReviewer() != null) {
                        res.setReviewerId(r.getReviewer().getId());
                        res.setReviewerName(r.getReviewer().getFirstName() + " " + r.getReviewer().getLastName());
                    }
                    res.setAction(r.getAction());
                    res.setComments(r.getComments());
                    res.setReviewedAt(r.getReviewedAt());
                    return res;
                }).collect(Collectors.toList());

        pkg.setReviewHistory(reviewResponses);

        return pkg;
    }

    /**
     * Submits production order for supervisor validation (delegates to OrderService).
     */
    @Transactional
    public ProductionOrderResponse submitOrder(UUID orderId, String comments, HttpServletRequest httpRequest) {
        return orderService.submitOrder(orderId, comments, httpRequest);
    }

    /**
     * Returns submitted order for corrections with supervisor comments (delegates to OrderService).
     */
    @Transactional
    public ProductionOrderResponse returnOrder(UUID orderId, String comments, HttpServletRequest httpRequest) {
        return orderService.returnOrder(orderId, comments, httpRequest);
    }

    /**
     * Validates production order (delegates to OrderService with Line Leader check).
     */
    @Transactional
    public ProductionOrderResponse validateOrder(UUID orderId, String comments, HttpServletRequest httpRequest) {
        return orderService.validateOrder(orderId, comments, httpRequest);
    }

    /**
     * Closes and permanently locks production order (delegates to OrderService).
     */
    @Transactional
    public ProductionOrderResponse closeOrder(UUID orderId, String comments, HttpServletRequest httpRequest) {
        return orderService.closeOrder(orderId, comments, httpRequest);
    }

    /**
     * Reopens locked production order with mandatory justification (delegates to OrderService).
     */
    @Transactional
    public ProductionOrderResponse reopenOrder(UUID orderId, String reason, HttpServletRequest httpRequest) {
        return orderService.reopenOrder(orderId, reason, httpRequest);
    }

    private String formatMinutes(int minutes) {
        if (minutes < 60) return minutes + "m";
        int hours = minutes / 60;
        int remainingMins = minutes % 60;
        return (remainingMins == 0) ? (hours + "h") : (hours + "h " + remainingMins + "m");
    }
}
