package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.DashboardExceptionDto;
import com.mstiniofoodplant.mstone.dto.production.DowntimeCategorySummaryDto;
import com.mstiniofoodplant.mstone.dto.production.ExecutiveDailyTrendDto;
import com.mstiniofoodplant.mstone.dto.production.ExecutiveDashboardResponse;
import com.mstiniofoodplant.mstone.dto.production.LineLeaderDashboardResponse;
import com.mstiniofoodplant.mstone.dto.production.LiveChickenReceivingSummaryResponse;
import com.mstiniofoodplant.mstone.dto.production.OrderDowntimeSummaryResponse;
import com.mstiniofoodplant.mstone.dto.production.OrderHourlyMonitoringResponse;
import com.mstiniofoodplant.mstone.dto.production.OrderMissingHourlyDto;
import com.mstiniofoodplant.mstone.dto.production.OrderQaSummaryResponse;
import com.mstiniofoodplant.mstone.dto.production.PendingValidationOrderDto;
import com.mstiniofoodplant.mstone.dto.production.ProductionDashboardResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOrderResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOutputResponse;
import com.mstiniofoodplant.mstone.dto.production.QaDashboardResponse;
import com.mstiniofoodplant.mstone.dto.production.QaDefectFrequencyDto;
import com.mstiniofoodplant.mstone.dto.production.QaInspectionResponse;
import com.mstiniofoodplant.mstone.dto.production.QaPendingOrderDto;
import com.mstiniofoodplant.mstone.dto.production.SupervisorDashboardResponse;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.enums.ProductionReviewAction;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.LiveChickenReceipt;
import com.mstiniofoodplant.mstone.model.ProductionDowntimeCategory;
import com.mstiniofoodplant.mstone.model.ProductionDowntimeEvent;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.model.ProductionOrderReview;
import com.mstiniofoodplant.mstone.model.ProductionOutput;
import com.mstiniofoodplant.mstone.repository.LiveChickenReceiptRepository;
import com.mstiniofoodplant.mstone.repository.ProductionDowntimeEventRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderReviewRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOutputRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProductionDashboardService {

    public static final String VIEW_LINE_LEADER = "LINE_LEADER";
    public static final String VIEW_QA = "QA";
    public static final String VIEW_SUPERVISOR = "SUPERVISOR";
    public static final String VIEW_EXECUTIVE = "EXECUTIVE";

    private static final List<ProductionOrderStatus> OPEN_PRODUCTION_STATUSES = Arrays.asList(
            ProductionOrderStatus.IN_PROGRESS,
            ProductionOrderStatus.RETURNED,
            ProductionOrderStatus.COMPLETED,
            ProductionOrderStatus.PENDING_VALIDATION
    );

    private final ProductionOrderRepository orderRepository;
    private final LiveChickenReceiptRepository receiptRepository;
    private final ProductionDowntimeEventRepository downtimeRepository;
    private final ProductionOutputRepository outputRepository;
    private final ProductionOrderReviewRepository reviewRepository;
    private final ProductionOrderService orderService;
    private final LiveChickenReceivingService receivingService;
    private final ProductionHourlyLogService hourlyLogService;
    private final ProductionDowntimeService downtimeService;
    private final ProductionQaService qaService;
    private final ProductionOutputService outputService;
    private final ProductionValidationService validationService;
    private final CurrentUserResolver currentUserResolver;
    private boolean hourlyMonitoringEnabled = true;

    public ProductionDashboardService(
            ProductionOrderRepository orderRepository,
            LiveChickenReceiptRepository receiptRepository,
            ProductionDowntimeEventRepository downtimeRepository,
            ProductionOutputRepository outputRepository,
            ProductionOrderReviewRepository reviewRepository,
            ProductionOrderService orderService,
            LiveChickenReceivingService receivingService,
            ProductionHourlyLogService hourlyLogService,
            ProductionDowntimeService downtimeService,
            ProductionQaService qaService,
            ProductionOutputService outputService,
            ProductionValidationService validationService,
            CurrentUserResolver currentUserResolver) {
        this.orderRepository = orderRepository;
        this.receiptRepository = receiptRepository;
        this.downtimeRepository = downtimeRepository;
        this.outputRepository = outputRepository;
        this.reviewRepository = reviewRepository;
        this.orderService = orderService;
        this.receivingService = receivingService;
        this.hourlyLogService = hourlyLogService;
        this.downtimeService = downtimeService;
        this.qaService = qaService;
        this.outputService = outputService;
        this.validationService = validationService;
        this.currentUserResolver = currentUserResolver;
    }

    @Value("${app.features.hourly-monitoring.enabled:false}")
    public void setHourlyMonitoringEnabled(boolean hourlyMonitoringEnabled) {
        this.hourlyMonitoringEnabled = hourlyMonitoringEnabled;
    }

    /**
     * Resolves and returns the role-appropriate production dashboard.
     * Supports optional explicit view selection when permitted by the caller's role.
     */
    @Transactional(readOnly = true)
    public ProductionDashboardResponse getRoleBasedDashboard(
            String requestedView,
            LocalDate date,
            LocalDate startDate,
            LocalDate endDate,
            UUID orderId,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing production dashboard");

        LocalDate refDate = date != null ? date : LocalDate.now();
        Set<String> normalizedRoles = currentUserResolver.resolveCurrentUserRoles(httpRequest);
        String primaryRole = resolvePrimaryRoleSilently(httpRequest);

        List<String> availableViews = determineAvailableViews(normalizedRoles);
        String targetView = resolveTargetView(requestedView, normalizedRoles, availableViews);

        ProductionDashboardResponse response = new ProductionDashboardResponse();
        response.setResolvedDashboardRole(targetView);
        response.setUserPrimaryRole(primaryRole);
        response.setAvailableViews(availableViews);
        response.setReferenceDate(refDate);

        switch (targetView) {
            case VIEW_LINE_LEADER:
                response.setLineLeaderDashboard(getLineLeaderDashboard(refDate, orderId, httpRequest));
                break;
            case VIEW_QA:
                response.setQaDashboard(getQaDashboard(refDate, orderId, httpRequest));
                break;
            case VIEW_SUPERVISOR:
                response.setSupervisorDashboard(getSupervisorDashboard(refDate, httpRequest));
                break;
            case VIEW_EXECUTIVE:
            default:
                LocalDate effectiveEnd = endDate != null ? endDate : refDate;
                LocalDate effectiveStart = startDate != null ? startDate : effectiveEnd.minusDays(29);
                response.setExecutiveDashboard(getExecutiveDashboard(effectiveStart, effectiveEnd, httpRequest));
                break;
        }

        return response;
    }

    /**
     * Line Leader Dashboard:
     * Active production order, receiving progress, hourly production entries & missing intervals,
     * downtime incidents, consolidated daily output, and submission status.
     */
    @Transactional(readOnly = true)
    public LineLeaderDashboardResponse getLineLeaderDashboard(
            LocalDate date,
            UUID orderId,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing Line Leader production dashboard");

        LocalDate refDate = date != null ? date : LocalDate.now();
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        LineLeaderDashboardResponse response = new LineLeaderDashboardResponse();
        response.setReferenceDate(refDate);

        ProductionOrder activeOrder;
        List<ProductionOrder> dateOrders = orderRepository.findByProductionDate(refDate);

        if (orderId != null) {
            activeOrder = orderRepository.findById(orderId)
                    .orElseThrow(() -> new NoSuchElementException("Production order not found with ID: " + orderId));
        } else {
            activeOrder = resolveActiveOrderForLineLeader(dateOrders, currentEmployee);
        }

        if (activeOrder == null) {
            response.setHasActiveOrder(false);
            response.setOtherOrders(Collections.emptyList());
            return response;
        }

        UUID activeId = activeOrder.getId();
        response.setHasActiveOrder(true);
        response.setActiveOrder(orderService.toResponse(activeOrder));

        List<ProductionOrderResponse> otherOrders = dateOrders.stream()
                .filter(o -> !o.getId().equals(activeId))
                .map(orderService::toResponse)
                .collect(Collectors.toList());
        response.setOtherOrders(otherOrders);

        int targetHeads = activeOrder.getTargetHeads() != null ? activeOrder.getTargetHeads() : 0;
        int actualProcessed = qaService.resolveDailyProcessedHeads(activeOrder);
        response.setTargetHeads(targetHeads);
        response.setActualHeadsProcessed(actualProcessed);
        response.setRemainingHeads(Math.max(0, targetHeads - actualProcessed));
        response.setTargetAchievementRate(calculatePercentage(actualProcessed, targetHeads));

        // Receiving summary
        LiveChickenReceivingSummaryResponse receivingSummary =
                receivingService.getReceivingSummaryByOrderId(activeId, httpRequest);
        response.setReceivingSummary(receivingSummary);

        // Hourly monitoring & missing entries
        if (hourlyMonitoringEnabled) {
            OrderHourlyMonitoringResponse hourlyMonitoring =
                    hourlyLogService.getOrderHourlyMonitoring(activeId, httpRequest);
            response.setHourlyMonitoring(hourlyMonitoring);
            int missingCount = (hourlyMonitoring != null && hourlyMonitoring.getMissingIntervals() != null)
                    ? hourlyMonitoring.getMissingIntervals().size()
                    : 0;
            response.setMissingHourlyEntriesCount(missingCount);
        } else {
            response.setHourlyMonitoring(null);
            response.setMissingHourlyEntriesCount(0);
        }

        // Downtime summary
        OrderDowntimeSummaryResponse downtimeSummary =
                downtimeService.getOrderDowntimeSummary(activeId, httpRequest);
        response.setDowntimeSummary(downtimeSummary);

        // Consolidated daily output
        Optional<ProductionOutput> outputOpt = outputRepository.findByProductionOrderId(activeId);
        if (outputOpt.isPresent()) {
            ProductionOutputResponse outputResp = outputService.toOutputResponse(outputOpt.get());
            response.setHasDailyOutput(true);
            response.setDailyOutput(outputResp);
        } else {
            response.setHasDailyOutput(false);
        }

        // Submission status & return comments
        ProductionOrderStatus status = activeOrder.getStatus();
        response.setSubmissionStatus(status);
        response.setSubmittedAt(activeOrder.getSubmittedAt());
        response.setReturnedForCorrection(status == ProductionOrderStatus.RETURNED);

        List<ProductionOrderReview> reviews = reviewRepository.findByProductionOrderIdOrderByReviewedAtDesc(activeId);
        reviews.stream()
                .filter(r -> r.getAction() == ProductionReviewAction.RETURNED)
                .findFirst()
                .ifPresent(r -> response.setLatestReturnComments(r.getComments()));

        boolean reconciled = response.isHasDailyOutput()
                && response.getDailyOutput() != null
                && Boolean.TRUE.equals(response.getDailyOutput().getIsReconciled());
        boolean submittableStatus = status == ProductionOrderStatus.IN_PROGRESS
                || status == ProductionOrderStatus.COMPLETED
                || status == ProductionOrderStatus.RETURNED;
        response.setCanSubmit(reconciled && submittableStatus);

        return response;
    }

    /**
     * QA Personnel Dashboard:
     * Today's processed heads, FCB/FCC actual counts vs allowances, defect reason breakdown,
     * fully condemned heads, FCC recovered & condemned weights, allowance exceptions, and pending QA orders.
     */
    @Transactional(readOnly = true)
    public QaDashboardResponse getQaDashboard(
            LocalDate date,
            UUID orderId,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing QA production dashboard");

        LocalDate refDate = date != null ? date : LocalDate.now();
        QaDashboardResponse response = new QaDashboardResponse();
        response.setReferenceDate(refDate);

        List<ProductionOrder> targetOrders;
        if (orderId != null) {
            ProductionOrder order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new NoSuchElementException("Production order not found with ID: " + orderId));
            targetOrders = Collections.singletonList(order);
        } else {
            targetOrders = orderRepository.findByProductionDate(refDate);
        }

        BigDecimal effectiveFcbRate = qaService.getEffectiveFcbAllowanceRate();
        BigDecimal effectiveFccRate = qaService.getEffectiveFccAllowanceRate();
        response.setFcbAllowanceRate(effectiveFcbRate);
        response.setFccAllowanceRate(effectiveFccRate);

        int totalProcessedHeads = 0;
        int totalInspections = 0;
        int totalFcbHeads = 0;
        int totalFcbAllowanceHeads = 0;
        int totalFccHeads = 0;
        int totalFccAllowanceHeads = 0;
        int totalFullyCondemnedHeads = 0;
        int totalUniqueDefectiveHeads = 0;

        BigDecimal totalFccRecoveredWeight = BigDecimal.ZERO;
        BigDecimal totalFccCondemnedWeight = BigDecimal.ZERO;
        BigDecimal totalFullyCondemnedWeight = BigDecimal.ZERO;

        Map<UUID, QaDefectFrequencyDto> mergedDefects = new LinkedHashMap<>();
        List<DashboardExceptionDto> allowanceExceptions = new ArrayList<>();
        List<QaInspectionResponse> allInspections = new ArrayList<>();

        if (!targetOrders.isEmpty()) {
            ProductionOrder primary = pickHighestPriorityOrder(targetOrders);
            response.setActiveOrderId(primary.getId());
            response.setActiveOrderNumber(primary.getOrderNumber());
            response.setActiveOrderStatus(primary.getStatus());

            for (ProductionOrder order : targetOrders) {
                OrderQaSummaryResponse summary = qaService.getOrderQaSummary(order.getId(), httpRequest);
                if (summary == null) {
                    continue;
                }

                totalProcessedHeads += safeInt(summary.getDailyProcessedHeads());
                totalInspections += safeInt(summary.getTotalInspectionsCount());
                totalFcbHeads += safeInt(summary.getTotalFcbHeads());
                totalFcbAllowanceHeads += safeInt(summary.getFcbAllowanceHeads());
                totalFccHeads += safeInt(summary.getTotalFccHeads());
                totalFccAllowanceHeads += safeInt(summary.getFccAllowanceHeads());
                totalFullyCondemnedHeads += safeInt(summary.getTotalFullyCondemnedHeads());
                totalUniqueDefectiveHeads += safeInt(summary.getTotalUniqueDefectiveHeads());

                totalFccRecoveredWeight = totalFccRecoveredWeight.add(safeBigDecimal(summary.getTotalFccRecoveredWeightKg()));
                totalFccCondemnedWeight = totalFccCondemnedWeight.add(safeBigDecimal(summary.getTotalFccCondemnedWeightKg()));
                totalFullyCondemnedWeight = totalFullyCondemnedWeight.add(safeBigDecimal(summary.getTotalFullyCondemnedWeightKg()));

                if (summary.getFcbAllowanceRate() != null) {
                    response.setFcbAllowanceRate(summary.getFcbAllowanceRate());
                }
                if (summary.getFccAllowanceRate() != null) {
                    response.setFccAllowanceRate(summary.getFccAllowanceRate());
                }

                mergeDefectFrequencies(mergedDefects, summary.getDefectFrequencies());

                if (summary.getInspections() != null) {
                    allInspections.addAll(summary.getInspections());
                }

                if (Boolean.TRUE.equals(summary.getFcbExceeded())) {
                    allowanceExceptions.add(buildQaException(
                            "FCB", order, safeInt(summary.getTotalFcbHeads()),
                            safeInt(summary.getFcbAllowanceHeads()), summary.getFcbRatePercent()));
                }
                if (Boolean.TRUE.equals(summary.getFccExceeded())) {
                    allowanceExceptions.add(buildQaException(
                            "FCC", order, safeInt(summary.getTotalFccHeads()),
                            safeInt(summary.getFccAllowanceHeads()), summary.getFccRatePercent()));
                }
            }
        }

        response.setTodayProcessedHeads(totalProcessedHeads);
        response.setTotalInspectionsCount(totalInspections);

        response.setFcbAllowanceHeads(totalFcbAllowanceHeads);
        response.setTotalFcbHeads(totalFcbHeads);
        response.setFcbRatePercent(calculatePercentage(totalFcbHeads, totalProcessedHeads));
        response.setFcbExceeded(totalFcbHeads > totalFcbAllowanceHeads && totalFcbHeads > 0);

        response.setFccAllowanceHeads(totalFccAllowanceHeads);
        response.setTotalFccHeads(totalFccHeads);
        response.setFccRatePercent(calculatePercentage(totalFccHeads, totalProcessedHeads));
        response.setFccExceeded(totalFccHeads > totalFccAllowanceHeads && totalFccHeads > 0);

        response.setTotalFccRecoveredWeightKg(totalFccRecoveredWeight.setScale(3, RoundingMode.HALF_UP));
        response.setTotalFccCondemnedWeightKg(totalFccCondemnedWeight.setScale(3, RoundingMode.HALF_UP));
        response.setTotalFullyCondemnedHeads(totalFullyCondemnedHeads);
        response.setTotalFullyCondemnedWeightKg(totalFullyCondemnedWeight.setScale(3, RoundingMode.HALF_UP));
        response.setCondemnationRatePercent(calculatePercentage(totalFullyCondemnedHeads, totalProcessedHeads));
        response.setTotalUniqueDefectiveHeads(totalUniqueDefectiveHeads);

        List<QaDefectFrequencyDto> sortedDefects = new ArrayList<>(mergedDefects.values());
        sortedDefects.sort(Comparator.comparingInt(QaDefectFrequencyDto::getAffectedHeadsTotal).reversed());
        response.setDefectReasonBreakdown(sortedDefects);
        response.setAllowanceExceptions(allowanceExceptions);

        allInspections.sort(Comparator.comparing(
                QaInspectionResponse::getInspectedAt,
                Comparator.nullsLast(Comparator.reverseOrder())));
        response.setRecentInspections(allInspections);

        // Pending / open QA records across unlocked orders
        List<ProductionOrder> openOrders = orderRepository.findByStatusIn(OPEN_PRODUCTION_STATUSES);
        List<QaPendingOrderDto> pendingQaOrders = new ArrayList<>();
        for (ProductionOrder openOrder : openOrders) {
            OrderQaSummaryResponse openSummary = qaService.getOrderQaSummary(openOrder.getId(), httpRequest);
            int inspectionCount = openSummary != null ? safeInt(openSummary.getTotalInspectionsCount()) : 0;
            boolean fcbExc = openSummary != null && Boolean.TRUE.equals(openSummary.getFcbExceeded());
            boolean fccExc = openSummary != null && Boolean.TRUE.equals(openSummary.getFccExceeded());

            // Include if order has no QA records yet, is currently IN_PROGRESS/RETURNED, or has allowance exceptions
            boolean isPending = inspectionCount == 0
                    || openOrder.getStatus() == ProductionOrderStatus.IN_PROGRESS
                    || openOrder.getStatus() == ProductionOrderStatus.RETURNED
                    || fcbExc
                    || fccExc;

            if (isPending) {
                QaPendingOrderDto pendingDto = new QaPendingOrderDto();
                pendingDto.setProductionOrderId(openOrder.getId());
                pendingDto.setProductionOrderNumber(openOrder.getOrderNumber());
                pendingDto.setProductionDate(openOrder.getProductionDate());
                pendingDto.setStatus(openOrder.getStatus());
                pendingDto.setLineLeaderName(formatEmployeeName(openOrder.getLineLeader()));
                pendingDto.setProcessedHeads(openSummary != null
                        ? safeInt(openSummary.getDailyProcessedHeads())
                        : safeInt(openOrder.getActualHeadsProcessed()));
                pendingDto.setInspectionsRecordedCount(inspectionCount);
                pendingDto.setHasQaRecords(inspectionCount > 0);
                pendingDto.setFcbExceeded(fcbExc);
                pendingDto.setFccExceeded(fccExc);
                pendingDto.setPendingReason(resolveQaPendingReason(openOrder.getStatus(), inspectionCount, fcbExc, fccExc));
                pendingQaOrders.add(pendingDto);
            }
        }
        pendingQaOrders.sort(Comparator.comparing(
                QaPendingOrderDto::getProductionDate,
                Comparator.nullsLast(Comparator.reverseOrder())));
        response.setPendingQaRecords(pendingQaOrders);

        return response;
    }

    /**
     * Production Supervisor Dashboard:
     * Today's target and achievement, orders in progress, receiving totals, DOA/DAA exceptions,
     * missing hourly logs, downtime summary, FCB/FCC exceptions, and pending validations.
     */
    @Transactional(readOnly = true)
    public SupervisorDashboardResponse getSupervisorDashboard(
            LocalDate date,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing Production Supervisor dashboard");

        LocalDate refDate = date != null ? date : LocalDate.now();
        SupervisorDashboardResponse response = new SupervisorDashboardResponse();
        response.setReferenceDate(refDate);

        List<ProductionOrder> todayOrders = orderRepository.findByProductionDate(refDate);
        List<ProductionOrder> inProgressOrders = orderRepository.findByStatus(ProductionOrderStatus.IN_PROGRESS);

        int todayTarget = 0;
        int todayProcessed = 0;
        int completedCount = 0;
        int returnedCount = 0;
        int validatedCount = 0;
        int closedCount = 0;

        for (ProductionOrder order : todayOrders) {
            todayTarget += safeInt(order.getTargetHeads());
            todayProcessed += qaService.resolveDailyProcessedHeads(order);
            if (order.getStatus() == ProductionOrderStatus.COMPLETED) completedCount++;
            else if (order.getStatus() == ProductionOrderStatus.RETURNED) returnedCount++;
            else if (order.getStatus() == ProductionOrderStatus.VALIDATED) validatedCount++;
            else if (order.getStatus() == ProductionOrderStatus.CLOSED) closedCount++;
        }

        response.setTodayTargetHeads(todayTarget);
        response.setTodayProcessedHeads(todayProcessed);
        response.setTodayTargetAchievementRate(calculatePercentage(todayProcessed, todayTarget));
        response.setTotalOrdersToday(todayOrders.size());
        response.setInProgressOrdersCount(inProgressOrders.size());
        response.setCompletedOrdersCount(completedCount);
        response.setReturnedOrdersCount(returnedCount);
        response.setValidatedOrdersCount(validatedCount);
        response.setClosedOrdersCount(closedCount);
        response.setOrdersInProgress(inProgressOrders.stream()
                .map(orderService::toResponse)
                .collect(Collectors.toList()));

        // Pending validation queue (all dates)
        List<PendingValidationOrderDto> pendingValidations = validationService.getPendingValidationOrders(httpRequest);
        response.setPendingValidationOrders(pendingValidations != null ? pendingValidations : Collections.emptyList());
        response.setPendingValidationCount(response.getPendingValidationOrders().size());

        // Receiving totals & DOA/DAA exceptions for referenceDate
        int totalTrucks = 0;
        int totalDelivered = 0;
        int totalDoa = 0;
        int totalAccepted = 0;
        int totalDaa = 0;
        int totalAvailable = 0;
        BigDecimal totalLiveWeight = BigDecimal.ZERO;
        int doaExceptions = 0;
        int daaExceptions = 0;
        List<DashboardExceptionDto> receivingExceptions = new ArrayList<>();

        // Missing hourly logs
        int totalMissingIntervals = 0;
        List<OrderMissingHourlyDto> missingHourlyAlerts = new ArrayList<>();

        // Downtime summary
        int totalDowntimeIncidents = 0;
        int totalDowntimeMinutes = 0;
        List<ProductionDowntimeEvent> dayDowntimeEvents = new ArrayList<>();

        // QA FCB/FCC exceptions
        int fcbExceptions = 0;
        int fccExceptions = 0;
        List<DashboardExceptionDto> qaExceptions = new ArrayList<>();

        // Combine todayOrders + inProgressOrders without duplicates for operational monitoring alerts
        Map<UUID, ProductionOrder> monitoredOrderMap = new LinkedHashMap<>();
        for (ProductionOrder o : todayOrders) {
            monitoredOrderMap.put(o.getId(), o);
        }
        for (ProductionOrder o : inProgressOrders) {
            monitoredOrderMap.putIfAbsent(o.getId(), o);
        }

        for (ProductionOrder order : todayOrders) {
            // Receiving
            List<LiveChickenReceipt> receipts = receiptRepository.findByProductionOrderIdOrderByArrivalTimeAsc(order.getId());
            for (LiveChickenReceipt r : receipts) {
                totalTrucks++;
                int delivered = safeInt(r.getDeliveredHeads());
                int doa = safeInt(r.getActualDoa());
                int accepted = safeInt(r.getAcceptedHeads());
                int daa = safeInt(r.getActualDaa());
                int available = safeInt(r.getAvailableHeads());

                totalDelivered += delivered;
                totalDoa += doa;
                totalAccepted += accepted;
                totalDaa += daa;
                totalAvailable += available;
                totalLiveWeight = totalLiveWeight.add(safeBigDecimal(r.getNetLiveWeightKg()));

                if (Boolean.TRUE.equals(r.getDoaExceeded())) {
                    doaExceptions++;
                    receivingExceptions.add(buildReceivingException("DOA", order, r, doa, safeInt(r.getDoaAllowanceHeads()),
                            calculatePercentage(doa, delivered)));
                }
                if (Boolean.TRUE.equals(r.getDaaExceeded())) {
                    daaExceptions++;
                    receivingExceptions.add(buildReceivingException("DAA", order, r, daa, safeInt(r.getDaaAllowanceHeads()),
                            calculatePercentage(daa, accepted)));
                }
            }

            // Downtime
            List<ProductionDowntimeEvent> events = downtimeRepository.findByProductionOrderIdOrderByStartTimeAsc(order.getId());
            for (ProductionDowntimeEvent e : events) {
                totalDowntimeIncidents++;
                totalDowntimeMinutes += safeInt(e.getDurationMinutes());
                dayDowntimeEvents.add(e);
            }

            // QA exceptions
            OrderQaSummaryResponse qaSummary = qaService.getOrderQaSummary(order.getId(), httpRequest);
            if (qaSummary != null) {
                if (Boolean.TRUE.equals(qaSummary.getFcbExceeded())) {
                    fcbExceptions++;
                    qaExceptions.add(buildQaException("FCB", order,
                            safeInt(qaSummary.getTotalFcbHeads()),
                            safeInt(qaSummary.getFcbAllowanceHeads()),
                            qaSummary.getFcbRatePercent()));
                }
                if (Boolean.TRUE.equals(qaSummary.getFccExceeded())) {
                    fccExceptions++;
                    qaExceptions.add(buildQaException("FCC", order,
                            safeInt(qaSummary.getTotalFccHeads()),
                            safeInt(qaSummary.getFccAllowanceHeads()),
                            qaSummary.getFccRatePercent()));
                }
            }
        }

        // Missing hourly logs check across active & today's started orders
        if (hourlyMonitoringEnabled) {
            for (ProductionOrder order : monitoredOrderMap.values()) {
                if (order.getStatus() == ProductionOrderStatus.DRAFT || order.getStatus() == ProductionOrderStatus.SCHEDULED) {
                    continue;
                }
                OrderHourlyMonitoringResponse monitoring = hourlyLogService.getOrderHourlyMonitoring(order.getId(), httpRequest);
                if (monitoring != null && monitoring.getMissingIntervals() != null && !monitoring.getMissingIntervals().isEmpty()) {
                    int missingCount = monitoring.getMissingIntervals().size();
                    totalMissingIntervals += missingCount;

                    OrderMissingHourlyDto missingDto = new OrderMissingHourlyDto();
                    missingDto.setProductionOrderId(order.getId());
                    missingDto.setProductionOrderNumber(order.getOrderNumber());
                    missingDto.setProductionDate(order.getProductionDate());
                    missingDto.setStatus(order.getStatus());
                    missingDto.setLineLeaderName(formatEmployeeName(order.getLineLeader()));
                    missingDto.setMissingIntervalsCount(missingCount);
                    missingDto.setMissingIntervals(monitoring.getMissingIntervals());
                    missingHourlyAlerts.add(missingDto);
                }
            }
        }

        response.setTotalTrucksReceived(totalTrucks);
        response.setTotalDeliveredHeads(totalDelivered);
        response.setTotalActualDoa(totalDoa);
        response.setTotalAcceptedHeads(totalAccepted);
        response.setTotalActualDaa(totalDaa);
        response.setTotalAvailableHeads(totalAvailable);
        response.setTotalNetLiveWeightKg(totalLiveWeight.setScale(2, RoundingMode.HALF_UP));

        response.setDoaExceptionsCount(doaExceptions);
        response.setDaaExceptionsCount(daaExceptions);
        response.setReceivingExceptions(receivingExceptions);

        response.setTotalMissingHourlyIntervals(totalMissingIntervals);
        response.setMissingHourlyAlerts(missingHourlyAlerts);

        response.setTotalDowntimeIncidents(totalDowntimeIncidents);
        response.setTotalDowntimeMinutes(totalDowntimeMinutes);
        response.setTotalDowntimeFormatted(formatMinutes(totalDowntimeMinutes));
        response.setDowntimeByCategory(buildDowntimeCategoryBreakdown(dayDowntimeEvents, totalDowntimeMinutes));

        response.setFcbExceptionsCount(fcbExceptions);
        response.setFccExceptionsCount(fccExceptions);
        response.setQaExceptions(qaExceptions);

        return response;
    }

    /**
     * COO & CEO Executive Dashboard:
     * Production trends, dressing yield & saleable product yield trends, QA performance,
     * target achievement, mortality summary, and downtime trends over a date range.
     */
    @Transactional(readOnly = true)
    public ExecutiveDashboardResponse getExecutiveDashboard(
            LocalDate startDate,
            LocalDate endDate,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing Executive production dashboard");

        LocalDate effectiveEnd = endDate != null ? endDate : LocalDate.now();
        LocalDate effectiveStart = startDate != null ? startDate : effectiveEnd.minusDays(29);
        if (effectiveStart.isAfter(effectiveEnd)) {
            throw new IllegalArgumentException("startDate cannot be after endDate");
        }

        ExecutiveDashboardResponse response = new ExecutiveDashboardResponse();
        response.setStartDate(effectiveStart);
        response.setEndDate(effectiveEnd);

        List<ProductionOrder> orders = orderRepository.findByProductionDateBetweenOrderByProductionDateDesc(effectiveStart, effectiveEnd);
        response.setTotalOrders(orders.size());

        // Group orders chronologically ascending by productionDate for time-series charts
        Map<LocalDate, List<ProductionOrder>> ordersByDate = new TreeMap<>();
        for (ProductionOrder order : orders) {
            if (order.getProductionDate() != null) {
                ordersByDate.computeIfAbsent(order.getProductionDate(), k -> new ArrayList<>()).add(order);
            }
        }
        response.setTotalProductionDays(ordersByDate.size());

        int validatedOrClosedCount = 0;
        int totalTargetHeads = 0;
        int totalProcessedHeads = 0;

        BigDecimal totalLiveWeightProcessed = BigDecimal.ZERO;
        BigDecimal totalDressedWeight = BigDecimal.ZERO;
        BigDecimal totalSaleableWeight = BigDecimal.ZERO;

        int totalDowntimeIncidents = 0;
        int totalDowntimeMinutes = 0;
        List<ProductionDowntimeEvent> allDowntimeEvents = new ArrayList<>();

        int totalRegularWholeHeads = 0;
        int totalFcbHeads = 0;
        int fcbExceededOrders = 0;
        int totalFccHeads = 0;
        int fccExceededOrders = 0;
        int totalFullyCondemnedHeads = 0;
        BigDecimal totalFccRecoveredWeight = BigDecimal.ZERO;
        BigDecimal totalFccCondemnedWeight = BigDecimal.ZERO;
        BigDecimal totalFullyCondemnedWeight = BigDecimal.ZERO;

        int totalTrucks = 0;
        int totalDeliveredHeads = 0;
        int totalDoaHeads = 0;
        int totalAcceptedHeads = 0;
        int totalDaaHeads = 0;

        Map<UUID, QaDefectFrequencyDto> mergedDefects = new LinkedHashMap<>();
        List<ExecutiveDailyTrendDto> dailyTrends = new ArrayList<>();

        for (Map.Entry<LocalDate, List<ProductionOrder>> entry : ordersByDate.entrySet()) {
            LocalDate day = entry.getKey();
            List<ProductionOrder> dayOrders = entry.getValue();

            int dayTarget = 0;
            int dayProcessed = 0;
            BigDecimal dayLiveWeight = BigDecimal.ZERO;
            BigDecimal dayDressedWeight = BigDecimal.ZERO;
            BigDecimal daySaleableWeight = BigDecimal.ZERO;
            int dayDowntimeIncidents = 0;
            int dayDowntimeMinutes = 0;
            int dayFcbHeads = 0;
            int dayFccHeads = 0;
            int dayCondemnedHeads = 0;

            for (ProductionOrder order : dayOrders) {
                if (order.getStatus() == ProductionOrderStatus.VALIDATED
                        || order.getStatus() == ProductionOrderStatus.CLOSED) {
                    validatedOrClosedCount++;
                }

                int orderTarget = safeInt(order.getTargetHeads());
                int orderProcessed = qaService.resolveDailyProcessedHeads(order);
                dayTarget += orderTarget;
                dayProcessed += orderProcessed;

                // Output
                Optional<ProductionOutput> outputOpt = outputRepository.findByProductionOrderId(order.getId());
                if (outputOpt.isPresent()) {
                    ProductionOutput out = outputOpt.get();
                    BigDecimal liveWt = safeBigDecimal(out.getLiveWeightProcessedKg());
                    BigDecimal dressedWt = safeBigDecimal(out.getDressedWeightKg());
                    BigDecimal saleableWt = safeBigDecimal(out.getRegularWholeWeightKg())
                            .add(safeBigDecimal(out.getFcbWeightKg()))
                            .add(safeBigDecimal(out.getFccRecoveredWeightKg()));

                    dayLiveWeight = dayLiveWeight.add(liveWt);
                    dayDressedWeight = dayDressedWeight.add(dressedWt);
                    daySaleableWeight = daySaleableWeight.add(saleableWt);
                    totalRegularWholeHeads += safeInt(out.getRegularWholeHeads());
                }

                // Receiving
                List<LiveChickenReceipt> receipts = receiptRepository.findByProductionOrderIdOrderByArrivalTimeAsc(order.getId());
                for (LiveChickenReceipt r : receipts) {
                    totalTrucks++;
                    totalDeliveredHeads += safeInt(r.getDeliveredHeads());
                    totalDoaHeads += safeInt(r.getActualDoa());
                    totalAcceptedHeads += safeInt(r.getAcceptedHeads());
                    totalDaaHeads += safeInt(r.getActualDaa());
                }

                // Downtime
                List<ProductionDowntimeEvent> events = downtimeRepository.findByProductionOrderIdOrderByStartTimeAsc(order.getId());
                for (ProductionDowntimeEvent e : events) {
                    int mins = safeInt(e.getDurationMinutes());
                    dayDowntimeIncidents++;
                    dayDowntimeMinutes += mins;
                    allDowntimeEvents.add(e);
                }

                // QA
                OrderQaSummaryResponse qaSummary = qaService.getOrderQaSummary(order.getId(), httpRequest);
                if (qaSummary != null) {
                    int orderFcb = safeInt(qaSummary.getTotalFcbHeads());
                    int orderFcc = safeInt(qaSummary.getTotalFccHeads());
                    int orderCondemned = safeInt(qaSummary.getTotalFullyCondemnedHeads());

                    dayFcbHeads += orderFcb;
                    dayFccHeads += orderFcc;
                    dayCondemnedHeads += orderCondemned;

                    if (Boolean.TRUE.equals(qaSummary.getFcbExceeded())) fcbExceededOrders++;
                    if (Boolean.TRUE.equals(qaSummary.getFccExceeded())) fccExceededOrders++;

                    totalFccRecoveredWeight = totalFccRecoveredWeight.add(safeBigDecimal(qaSummary.getTotalFccRecoveredWeightKg()));
                    totalFccCondemnedWeight = totalFccCondemnedWeight.add(safeBigDecimal(qaSummary.getTotalFccCondemnedWeightKg()));
                    totalFullyCondemnedWeight = totalFullyCondemnedWeight.add(safeBigDecimal(qaSummary.getTotalFullyCondemnedWeightKg()));

                    mergeDefectFrequencies(mergedDefects, qaSummary.getDefectFrequencies());
                }
            }

            totalTargetHeads += dayTarget;
            totalProcessedHeads += dayProcessed;
            totalLiveWeightProcessed = totalLiveWeightProcessed.add(dayLiveWeight);
            totalDressedWeight = totalDressedWeight.add(dayDressedWeight);
            totalSaleableWeight = totalSaleableWeight.add(daySaleableWeight);
            totalDowntimeIncidents += dayDowntimeIncidents;
            totalDowntimeMinutes += dayDowntimeMinutes;
            totalFcbHeads += dayFcbHeads;
            totalFccHeads += dayFccHeads;
            totalFullyCondemnedHeads += dayCondemnedHeads;

            ExecutiveDailyTrendDto trend = new ExecutiveDailyTrendDto();
            trend.setDate(day);
            trend.setOrderCount(dayOrders.size());
            trend.setTargetHeads(dayTarget);
            trend.setProcessedHeads(dayProcessed);
            trend.setTargetAchievementRate(calculatePercentage(dayProcessed, dayTarget));
            trend.setLiveWeightProcessedKg(dayLiveWeight.setScale(3, RoundingMode.HALF_UP));
            trend.setDressedWeightKg(dayDressedWeight.setScale(3, RoundingMode.HALF_UP));
            trend.setDressingYieldPercent(calculateYieldPercent(dayDressedWeight, dayLiveWeight));
            trend.setSaleableProductYieldPercent(calculateYieldPercent(daySaleableWeight, dayLiveWeight));
            trend.setDowntimeIncidents(dayDowntimeIncidents);
            trend.setDowntimeMinutes(dayDowntimeMinutes);
            trend.setFcbHeads(dayFcbHeads);
            trend.setFccHeads(dayFccHeads);
            trend.setFullyCondemnedHeads(dayCondemnedHeads);
            trend.setFcbRatePercent(calculatePercentage(dayFcbHeads, dayProcessed));
            trend.setFccRatePercent(calculatePercentage(dayFccHeads, dayProcessed));
            trend.setCondemnationRatePercent(calculatePercentage(dayCondemnedHeads, dayProcessed));
            dailyTrends.add(trend);
        }

        response.setValidatedOrClosedOrdersCount(validatedOrClosedCount);
        response.setTotalTargetHeads(totalTargetHeads);
        response.setTotalProcessedHeads(totalProcessedHeads);
        response.setOverallTargetAchievementRate(calculatePercentage(totalProcessedHeads, totalTargetHeads));

        response.setTotalLiveWeightProcessedKg(totalLiveWeightProcessed.setScale(3, RoundingMode.HALF_UP));
        response.setTotalDressedWeightKg(totalDressedWeight.setScale(3, RoundingMode.HALF_UP));
        response.setTotalSaleableWeightKg(totalSaleableWeight.setScale(3, RoundingMode.HALF_UP));
        response.setAverageDressingYieldPercent(calculateYieldPercent(totalDressedWeight, totalLiveWeightProcessed));
        response.setAverageSaleableProductYieldPercent(calculateYieldPercent(totalSaleableWeight, totalLiveWeightProcessed));

        response.setTotalDowntimeIncidents(totalDowntimeIncidents);
        response.setTotalDowntimeMinutes(totalDowntimeMinutes);
        response.setTotalDowntimeFormatted(formatMinutes(totalDowntimeMinutes));
        double avgDailyDowntime = ordersByDate.isEmpty()
                ? 0.0
                : BigDecimal.valueOf((double) totalDowntimeMinutes / ordersByDate.size())
                        .setScale(2, RoundingMode.HALF_UP).doubleValue();
        response.setAverageDailyDowntimeMinutes(avgDailyDowntime);

        response.setTotalRegularWholeHeads(totalRegularWholeHeads);
        response.setTotalFcbHeads(totalFcbHeads);
        response.setOverallFcbRatePercent(calculatePercentage(totalFcbHeads, totalProcessedHeads));
        response.setFcbExceededOrdersCount(fcbExceededOrders);

        response.setTotalFccHeads(totalFccHeads);
        response.setOverallFccRatePercent(calculatePercentage(totalFccHeads, totalProcessedHeads));
        response.setFccExceededOrdersCount(fccExceededOrders);
        response.setTotalFccRecoveredWeightKg(totalFccRecoveredWeight.setScale(3, RoundingMode.HALF_UP));
        response.setTotalFccCondemnedWeightKg(totalFccCondemnedWeight.setScale(3, RoundingMode.HALF_UP));

        response.setTotalFullyCondemnedHeads(totalFullyCondemnedHeads);
        response.setTotalFullyCondemnedWeightKg(totalFullyCondemnedWeight.setScale(3, RoundingMode.HALF_UP));
        response.setOverallCondemnationRatePercent(calculatePercentage(totalFullyCondemnedHeads, totalProcessedHeads));

        response.setTotalTrucksReceived(totalTrucks);
        response.setTotalDeliveredHeads(totalDeliveredHeads);
        response.setTotalDoaHeads(totalDoaHeads);
        response.setOverallDoaRatePercent(calculatePercentage(totalDoaHeads, totalDeliveredHeads));
        response.setTotalDaaHeads(totalDaaHeads);
        response.setOverallDaaRatePercent(calculatePercentage(totalDaaHeads, totalAcceptedHeads));

        response.setDailyTrends(dailyTrends);
        response.setDowntimeByCategory(buildDowntimeCategoryBreakdown(allDowntimeEvents, totalDowntimeMinutes));

        List<QaDefectFrequencyDto> topDefects = new ArrayList<>(mergedDefects.values());
        topDefects.sort(Comparator.comparingInt(QaDefectFrequencyDto::getAffectedHeadsTotal).reversed());
        response.setTopDefectReasons(topDefects);

        return response;
    }

    private List<String> determineAvailableViews(Set<String> roles) {
        if (roles.contains("SUPERUSER") || roles.contains("ADMIN") || roles.contains("CEO") || roles.contains("COO")) {
            return Arrays.asList(VIEW_EXECUTIVE, VIEW_SUPERVISOR, VIEW_QA, VIEW_LINE_LEADER);
        }
        if (roles.contains("PRODUCTION_SUPERVISOR") || roles.contains("SUPERVISOR")) {
            return Arrays.asList(VIEW_SUPERVISOR, VIEW_LINE_LEADER, VIEW_QA);
        }
        if (roles.contains("QA")) {
            return Collections.singletonList(VIEW_QA);
        }
        if (roles.contains("LINE_LEADER")) {
            return Collections.singletonList(VIEW_LINE_LEADER);
        }
        return Collections.singletonList(VIEW_EXECUTIVE);
    }

    private String resolveTargetView(String requestedView, Set<String> roles, List<String> availableViews) {
        if (requestedView != null && !requestedView.trim().isEmpty()) {
            String normalized = requestedView.trim().toUpperCase().replace("-", "_");
            if (availableViews.contains(normalized)) {
                return normalized;
            }
        }
        if (roles.contains("SUPERUSER") || roles.contains("ADMIN") || roles.contains("CEO") || roles.contains("COO")) {
            return VIEW_EXECUTIVE;
        }
        if (roles.contains("PRODUCTION_SUPERVISOR") || roles.contains("SUPERVISOR")) {
            return VIEW_SUPERVISOR;
        }
        if (roles.contains("QA")) {
            return VIEW_QA;
        }
        if (roles.contains("LINE_LEADER")) {
            return VIEW_LINE_LEADER;
        }
        return VIEW_EXECUTIVE;
    }

    private ProductionOrder resolveActiveOrderForLineLeader(List<ProductionOrder> dateOrders, Employees currentEmployee) {
        if (dateOrders != null && !dateOrders.isEmpty()) {
            if (currentEmployee != null) {
                List<ProductionOrder> assignedToday = dateOrders.stream()
                        .filter(o -> o.getLineLeader() != null && currentEmployee.getId().equals(o.getLineLeader().getId()))
                        .collect(Collectors.toList());
                if (!assignedToday.isEmpty()) {
                    return pickHighestPriorityOrder(assignedToday);
                }
            }
            return pickHighestPriorityOrder(dateOrders);
        }

        // Fallback: check open orders assigned to the current Line Leader (e.g., unfinished shift from prior day)
        if (currentEmployee != null) {
            List<ProductionOrder> assignedOrders = orderRepository.findByLineLeaderId(currentEmployee.getId());
            List<ProductionOrder> openAssigned = assignedOrders.stream()
                    .filter(o -> o.getStatus() == ProductionOrderStatus.IN_PROGRESS
                            || o.getStatus() == ProductionOrderStatus.RETURNED
                            || o.getStatus() == ProductionOrderStatus.SCHEDULED
                            || o.getStatus() == ProductionOrderStatus.COMPLETED
                            || o.getStatus() == ProductionOrderStatus.PENDING_VALIDATION)
                    .collect(Collectors.toList());
            if (!openAssigned.isEmpty()) {
                return pickHighestPriorityOrder(openAssigned);
            }
        }

        return null;
    }

    private ProductionOrder pickHighestPriorityOrder(List<ProductionOrder> orders) {
        return orders.stream()
                .min(Comparator
                        .comparingInt((ProductionOrder o) -> orderStatusPriority(o.getStatus()))
                        .thenComparing(ProductionOrder::getProductionDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .orElse(orders.get(0));
    }

    private int orderStatusPriority(ProductionOrderStatus status) {
        if (status == null) return 99;
        switch (status) {
            case IN_PROGRESS:
                return 1;
            case RETURNED:
                return 2;
            case SCHEDULED:
                return 3;
            case COMPLETED:
                return 4;
            case PENDING_VALIDATION:
                return 5;
            case DRAFT:
                return 6;
            case VALIDATED:
                return 7;
            case CLOSED:
                return 8;
            default:
                return 99;
        }
    }

    private void mergeDefectFrequencies(Map<UUID, QaDefectFrequencyDto> target, List<QaDefectFrequencyDto> source) {
        if (source == null) return;
        for (QaDefectFrequencyDto dto : source) {
            if (dto.getReasonId() == null) continue;
            QaDefectFrequencyDto existing = target.get(dto.getReasonId());
            if (existing == null) {
                target.put(dto.getReasonId(), new QaDefectFrequencyDto(
                        dto.getReasonId(),
                        dto.getReasonCode(),
                        dto.getReasonName(),
                        safeInt(dto.getOccurrenceBatches()),
                        safeInt(dto.getAffectedHeadsTotal())
                ));
            } else {
                existing.setOccurrenceBatches(safeInt(existing.getOccurrenceBatches()) + safeInt(dto.getOccurrenceBatches()));
                existing.setAffectedHeadsTotal(safeInt(existing.getAffectedHeadsTotal()) + safeInt(dto.getAffectedHeadsTotal()));
            }
        }
    }

    private List<DowntimeCategorySummaryDto> buildDowntimeCategoryBreakdown(
            List<ProductionDowntimeEvent> events,
            int totalMinutes) {
        if (events == null || events.isEmpty()) {
            return Collections.emptyList();
        }
        Map<UUID, DowntimeCategorySummaryDto> map = new HashMap<>();
        for (ProductionDowntimeEvent e : events) {
            ProductionDowntimeCategory cat = e.getDowntimeCategory();
            if (cat == null) continue;
            UUID catId = cat.getId();
            DowntimeCategorySummaryDto dto = map.computeIfAbsent(catId, k ->
                    new DowntimeCategorySummaryDto(catId, cat.getCategoryCode(), cat.getCategoryName(), 0, 0, BigDecimal.ZERO));
            dto.setIncidentCount(dto.getIncidentCount() + 1);
            dto.setTotalMinutes(dto.getTotalMinutes() + safeInt(e.getDurationMinutes()));
        }

        List<DowntimeCategorySummaryDto> result = new ArrayList<>(map.values());
        for (DowntimeCategorySummaryDto dto : result) {
            if (totalMinutes > 0) {
                BigDecimal pct = BigDecimal.valueOf((double) dto.getTotalMinutes() * 100.0 / totalMinutes)
                        .setScale(2, RoundingMode.HALF_UP);
                dto.setPercentageOfTotalDowntime(pct);
            } else {
                dto.setPercentageOfTotalDowntime(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
            }
        }
        result.sort(Comparator.comparingInt(DowntimeCategorySummaryDto::getTotalMinutes).reversed());
        return result;
    }

    private DashboardExceptionDto buildReceivingException(
            String type,
            ProductionOrder order,
            LiveChickenReceipt receipt,
            int actual,
            int allowance,
            double ratePercent) {
        DashboardExceptionDto dto = new DashboardExceptionDto();
        dto.setExceptionType(type);
        dto.setSeverity("WARNING");
        dto.setProductionOrderId(order.getId());
        dto.setProductionOrderNumber(order.getOrderNumber());
        dto.setProductionDate(order.getProductionDate());
        dto.setReferenceNumber(receipt.getReceivingNumber());
        dto.setSubject(receipt.getSupplierName() + " (" + receipt.getPlateNumber() + ")");
        dto.setActualValue(actual);
        dto.setAllowanceValue(allowance);
        dto.setActualRatePercent(ratePercent);
        dto.setMessage(type + " mortality (" + actual + " heads, " + ratePercent + "%) exceeded truck allowance of " + allowance + " heads.");
        return dto;
    }

    private DashboardExceptionDto buildQaException(
            String type,
            ProductionOrder order,
            int actual,
            int allowance,
            Double ratePercent) {
        double rate = ratePercent != null ? ratePercent : 0.0;
        DashboardExceptionDto dto = new DashboardExceptionDto();
        dto.setExceptionType(type);
        dto.setSeverity("WARNING");
        dto.setProductionOrderId(order.getId());
        dto.setProductionOrderNumber(order.getOrderNumber());
        dto.setProductionDate(order.getProductionDate());
        dto.setReferenceNumber(order.getOrderNumber());
        dto.setSubject(type + " Classification");
        dto.setActualValue(actual);
        dto.setAllowanceValue(allowance);
        dto.setActualRatePercent(rate);
        dto.setMessage(type + " count (" + actual + " heads, " + rate + "%) exceeded daily allowance of " + allowance + " heads.");
        return dto;
    }

    private String resolveQaPendingReason(
            ProductionOrderStatus status,
            int inspectionCount,
            boolean fcbExceeded,
            boolean fccExceeded) {
        if (status == ProductionOrderStatus.RETURNED) {
            return "Order returned for correction — QA review/adjustment open";
        }
        if (inspectionCount == 0) {
            return "No QA inspection records logged yet";
        }
        if (fcbExceeded || fccExceeded) {
            return "QA allowance threshold exceeded — review required before lock";
        }
        if (status == ProductionOrderStatus.IN_PROGRESS) {
            return "Production in progress — QA inspection window open";
        }
        return "Awaiting finalization";
    }

    private Employees resolveEmployeeSilently(HttpServletRequest httpRequest) {
        if (httpRequest == null) return null;
        try {
            return currentUserResolver.resolveCurrentEmployee(httpRequest);
        } catch (Exception ignored) {
            return null;
        }
    }

    private String resolvePrimaryRoleSilently(HttpServletRequest httpRequest) {
        if (httpRequest == null) return "Employee";
        try {
            return currentUserResolver.resolveCurrentUserRole(httpRequest);
        } catch (Exception ignored) {
            return "Employee";
        }
    }

    private String formatEmployeeName(Employees employee) {
        if (employee == null) return null;
        String first = employee.getFirstName() != null ? employee.getFirstName() : "";
        String last = employee.getLastName() != null ? employee.getLastName() : "";
        return (first + " " + last).trim();
    }

    private int safeInt(Integer value) {
        return value != null ? value : 0;
    }

    private BigDecimal safeBigDecimal(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private double calculatePercentage(int numerator, int denominator) {
        if (denominator <= 0) return 0.0;
        return BigDecimal.valueOf(((double) numerator / denominator) * 100.0)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private BigDecimal calculateYieldPercent(BigDecimal numerator, BigDecimal denominator) {
        if (denominator == null || denominator.compareTo(BigDecimal.ZERO) <= 0 || numerator == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return numerator.multiply(BigDecimal.valueOf(100))
                .divide(denominator, 2, RoundingMode.HALF_UP);
    }

    private String formatMinutes(int minutes) {
        if (minutes < 60) return minutes + "m";
        int hours = minutes / 60;
        int remainingMins = minutes % 60;
        return remainingMins == 0 ? (hours + "h") : (hours + "h " + remainingMins + "m");
    }
}
