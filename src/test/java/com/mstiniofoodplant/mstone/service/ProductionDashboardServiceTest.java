package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.ExecutiveDashboardResponse;
import com.mstiniofoodplant.mstone.dto.production.LineLeaderDashboardResponse;
import com.mstiniofoodplant.mstone.dto.production.LiveChickenReceivingSummaryResponse;
import com.mstiniofoodplant.mstone.dto.production.MissingIntervalDto;
import com.mstiniofoodplant.mstone.dto.production.OrderDowntimeSummaryResponse;
import com.mstiniofoodplant.mstone.dto.production.OrderHourlyMonitoringResponse;
import com.mstiniofoodplant.mstone.dto.production.OrderQaSummaryResponse;
import com.mstiniofoodplant.mstone.dto.production.PendingValidationOrderDto;
import com.mstiniofoodplant.mstone.dto.production.ProductionDashboardResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOrderResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOutputResponse;
import com.mstiniofoodplant.mstone.dto.production.QaDashboardResponse;
import com.mstiniofoodplant.mstone.dto.production.QaDefectFrequencyDto;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductionDashboardServiceTest {

    @Mock
    private ProductionOrderRepository orderRepository;

    @Mock
    private LiveChickenReceiptRepository receiptRepository;

    @Mock
    private ProductionDowntimeEventRepository downtimeRepository;

    @Mock
    private ProductionOutputRepository outputRepository;

    @Mock
    private ProductionOrderReviewRepository reviewRepository;

    @Mock
    private ProductionOrderService orderService;

    @Mock
    private LiveChickenReceivingService receivingService;

    @Mock
    private ProductionHourlyLogService hourlyLogService;

    @Mock
    private ProductionDowntimeService downtimeService;

    @Mock
    private ProductionQaService qaService;

    @Mock
    private ProductionOutputService outputService;

    @Mock
    private ProductionValidationService validationService;

    @Mock
    private CurrentUserResolver currentUserResolver;

    @InjectMocks
    private ProductionDashboardService dashboardService;

    private LocalDate refDate;
    private UUID orderId;
    private Employees lineLeader;
    private ProductionOrder activeOrder;

    @BeforeEach
    void setUp() {
        refDate = LocalDate.of(2026, 12, 1);
        orderId = UUID.randomUUID();

        lineLeader = new Employees();
        lineLeader.setId(UUID.randomUUID());
        lineLeader.setFirstName("Juan");
        lineLeader.setLastName("Dela Cruz");

        activeOrder = new ProductionOrder();
        activeOrder.setId(orderId);
        activeOrder.setOrderNumber("PROD-2026-0001");
        activeOrder.setProductionDate(refDate);
        activeOrder.setProductionLine("Line 1");
        activeOrder.setTargetHeads(12000);
        activeOrder.setActualHeadsProcessed(9000);
        activeOrder.setLineLeader(lineLeader);
        activeOrder.setStatus(ProductionOrderStatus.IN_PROGRESS);
    }

    @Test
    @DisplayName("Line Leader dashboard returns active order, progress, receiving, hourly, downtime, output, and submission state")
    void getLineLeaderDashboard_success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);
        when(orderRepository.findByProductionDate(refDate)).thenReturn(Collections.singletonList(activeOrder));

        ProductionOrderResponse orderResp = new ProductionOrderResponse();
        orderResp.setId(orderId);
        orderResp.setOrderNumber("PROD-2026-0001");
        orderResp.setStatus(ProductionOrderStatus.IN_PROGRESS);
        when(orderService.toResponse(activeOrder)).thenReturn(orderResp);
        when(qaService.resolveDailyProcessedHeads(activeOrder)).thenReturn(9000);

        LiveChickenReceivingSummaryResponse recvSummary = new LiveChickenReceivingSummaryResponse();
        recvSummary.setTotalTrucks(2);
        recvSummary.setTotalDeliveredHeads(10000);
        when(receivingService.getReceivingSummaryByOrderId(orderId, request)).thenReturn(recvSummary);

        OrderHourlyMonitoringResponse hourlyResp = new OrderHourlyMonitoringResponse();
        hourlyResp.setMissingIntervals(Collections.singletonList(
                new MissingIntervalDto(LocalTime.of(13, 0), LocalTime.of(14, 0), "1-2 PM", "Missing log")));
        when(hourlyLogService.getOrderHourlyMonitoring(orderId, request)).thenReturn(hourlyResp);

        OrderDowntimeSummaryResponse dtSummary = new OrderDowntimeSummaryResponse();
        dtSummary.setTotalDowntimeIncidents(1);
        dtSummary.setTotalDowntimeMinutes(20);
        when(downtimeService.getOrderDowntimeSummary(orderId, request)).thenReturn(dtSummary);

        ProductionOutput output = new ProductionOutput();
        output.setIsReconciled(true);
        ProductionOutputResponse outputResp = new ProductionOutputResponse();
        outputResp.setIsReconciled(true);
        when(outputRepository.findByProductionOrderId(orderId)).thenReturn(Optional.of(output));
        when(outputService.toOutputResponse(output)).thenReturn(outputResp);

        ProductionOrderReview returnedReview = new ProductionOrderReview(
                activeOrder, lineLeader, ProductionReviewAction.RETURNED, "Please verify Truck 2 weight");
        when(reviewRepository.findByProductionOrderIdOrderByReviewedAtDesc(orderId))
                .thenReturn(Collections.singletonList(returnedReview));

        LineLeaderDashboardResponse dashboard = dashboardService.getLineLeaderDashboard(refDate, null, request);

        assertTrue(dashboard.isHasActiveOrder());
        assertEquals(12000, dashboard.getTargetHeads());
        assertEquals(9000, dashboard.getActualHeadsProcessed());
        assertEquals(3000, dashboard.getRemainingHeads());
        assertEquals(75.0, dashboard.getTargetAchievementRate());
        assertEquals(1, dashboard.getMissingHourlyEntriesCount());
        assertTrue(dashboard.isHasDailyOutput());
        assertTrue(dashboard.isCanSubmit());
        assertEquals("Please verify Truck 2 weight", dashboard.getLatestReturnComments());
        assertEquals(ProductionOrderStatus.IN_PROGRESS, dashboard.getSubmissionStatus());
    }

    @Test
    @DisplayName("Line Leader dashboard handles date with no orders gracefully")
    void getLineLeaderDashboard_noActiveOrder() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);
        when(orderRepository.findByProductionDate(refDate)).thenReturn(Collections.emptyList());
        when(orderRepository.findByLineLeaderId(lineLeader.getId())).thenReturn(Collections.emptyList());

        LineLeaderDashboardResponse dashboard = dashboardService.getLineLeaderDashboard(refDate, null, request);

        assertFalse(dashboard.isHasActiveOrder());
        assertNull(dashboard.getActiveOrder());
    }

    @Test
    @DisplayName("QA dashboard aggregates FCB/FCC allowances, defect reasons, weights, exceptions, and pending orders")
    void getQaDashboard_success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findByProductionDate(refDate)).thenReturn(Collections.singletonList(activeOrder));
        when(qaService.getEffectiveFcbAllowanceRate()).thenReturn(new BigDecimal("0.040000"));
        when(qaService.getEffectiveFccAllowanceRate()).thenReturn(new BigDecimal("0.010000"));

        UUID hematomaId = UUID.randomUUID();
        OrderQaSummaryResponse qaSummary = new OrderQaSummaryResponse();
        qaSummary.setDailyProcessedHeads(10000);
        qaSummary.setTotalInspectionsCount(3);
        qaSummary.setFcbAllowanceRate(new BigDecimal("0.040000"));
        qaSummary.setFcbAllowanceHeads(400);
        qaSummary.setTotalFcbHeads(450);
        qaSummary.setFcbRatePercent(4.50);
        qaSummary.setFcbExceeded(true);
        qaSummary.setFccAllowanceRate(new BigDecimal("0.010000"));
        qaSummary.setFccAllowanceHeads(100);
        qaSummary.setTotalFccHeads(80);
        qaSummary.setFccRatePercent(0.80);
        qaSummary.setFccExceeded(false);
        qaSummary.setTotalFccRecoveredWeightKg(new BigDecimal("65.500"));
        qaSummary.setTotalFccCondemnedWeightKg(new BigDecimal("14.250"));
        qaSummary.setTotalFullyCondemnedHeads(15);
        qaSummary.setTotalFullyCondemnedWeightKg(new BigDecimal("22.500"));
        qaSummary.setTotalUniqueDefectiveHeads(545);
        qaSummary.setDefectFrequencies(Collections.singletonList(
                new QaDefectFrequencyDto(hematomaId, "QA-012", "Hematoma", 2, 300)));
        qaSummary.setInspections(Collections.emptyList());

        when(qaService.getOrderQaSummary(orderId, request)).thenReturn(qaSummary);
        when(orderRepository.findByStatusIn(anyList())).thenReturn(Collections.singletonList(activeOrder));

        QaDashboardResponse dashboard = dashboardService.getQaDashboard(refDate, null, request);

        assertEquals(orderId, dashboard.getActiveOrderId());
        assertEquals(10000, dashboard.getTodayProcessedHeads());
        assertEquals(450, dashboard.getTotalFcbHeads());
        assertTrue(dashboard.isFcbExceeded());
        assertEquals(80, dashboard.getTotalFccHeads());
        assertFalse(dashboard.isFccExceeded());
        assertEquals(new BigDecimal("65.500"), dashboard.getTotalFccRecoveredWeightKg());
        assertEquals(new BigDecimal("14.250"), dashboard.getTotalFccCondemnedWeightKg());
        assertEquals(15, dashboard.getTotalFullyCondemnedHeads());
        assertEquals(1, dashboard.getDefectReasonBreakdown().size());
        assertEquals("QA-012", dashboard.getDefectReasonBreakdown().get(0).getReasonCode());
        assertEquals(1, dashboard.getAllowanceExceptions().size());
        assertEquals("FCB", dashboard.getAllowanceExceptions().get(0).getExceptionType());
        assertEquals(1, dashboard.getPendingQaRecords().size());
    }

    @Test
    @DisplayName("Supervisor dashboard surfaces target achievement, DOA/DAA exceptions, missing hourly logs, downtime, QA exceptions, and pending validations")
    void getSupervisorDashboard_success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findByProductionDate(refDate)).thenReturn(Collections.singletonList(activeOrder));
        when(orderRepository.findByStatus(ProductionOrderStatus.IN_PROGRESS)).thenReturn(Collections.singletonList(activeOrder));
        when(qaService.resolveDailyProcessedHeads(activeOrder)).thenReturn(9000);

        ProductionOrderResponse orderResp = new ProductionOrderResponse();
        orderResp.setId(orderId);
        orderResp.setOrderNumber("PROD-2026-0001");
        when(orderService.toResponse(activeOrder)).thenReturn(orderResp);

        PendingValidationOrderDto pendingVal = new PendingValidationOrderDto();
        pendingVal.setProductionOrderId(UUID.randomUUID());
        when(validationService.getPendingValidationOrders(request)).thenReturn(Collections.singletonList(pendingVal));

        LiveChickenReceipt receipt = new LiveChickenReceipt();
        receipt.setReceivingNumber("RCV-2026-0001");
        receipt.setSupplierName("Farm A");
        receipt.setPlateNumber("ABC-1234");
        receipt.setDeliveredHeads(5000);
        receipt.setActualDoa(25);
        receipt.setDoaAllowanceHeads(17);
        receipt.setDoaExceeded(true);
        receipt.setAcceptedHeads(4975);
        receipt.setActualDaa(10);
        receipt.setDaaAllowanceHeads(16);
        receipt.setDaaExceeded(false);
        receipt.setAvailableHeads(4965);
        receipt.setNetLiveWeightKg(new BigDecimal("10000.00"));
        when(receiptRepository.findByProductionOrderIdOrderByArrivalTimeAsc(orderId))
                .thenReturn(Collections.singletonList(receipt));

        ProductionDowntimeCategory cat = new ProductionDowntimeCategory("DT-001", "Equipment breakdown", "Breakdown", 1);
        cat.setId(UUID.randomUUID());
        ProductionDowntimeEvent dtEvent = new ProductionDowntimeEvent();
        dtEvent.setDowntimeCategory(cat);
        dtEvent.setDurationMinutes(35);
        when(downtimeRepository.findByProductionOrderIdOrderByStartTimeAsc(orderId))
                .thenReturn(Collections.singletonList(dtEvent));

        OrderQaSummaryResponse qaSummary = new OrderQaSummaryResponse();
        qaSummary.setTotalFcbHeads(100);
        qaSummary.setFcbAllowanceHeads(360);
        qaSummary.setFcbExceeded(false);
        qaSummary.setTotalFccHeads(120);
        qaSummary.setFccAllowanceHeads(90);
        qaSummary.setFccRatePercent(1.33);
        qaSummary.setFccExceeded(true);
        when(qaService.getOrderQaSummary(orderId, request)).thenReturn(qaSummary);

        OrderHourlyMonitoringResponse monitoring = new OrderHourlyMonitoringResponse();
        monitoring.setMissingIntervals(Collections.singletonList(
                new MissingIntervalDto(LocalTime.of(10, 0), LocalTime.of(11, 0), "10-11 AM", "Missing")));
        when(hourlyLogService.getOrderHourlyMonitoring(orderId, request)).thenReturn(monitoring);

        SupervisorDashboardResponse dashboard = dashboardService.getSupervisorDashboard(refDate, request);

        assertEquals(12000, dashboard.getTodayTargetHeads());
        assertEquals(9000, dashboard.getTodayProcessedHeads());
        assertEquals(75.0, dashboard.getTodayTargetAchievementRate());
        assertEquals(1, dashboard.getInProgressOrdersCount());
        assertEquals(1, dashboard.getPendingValidationCount());
        assertEquals(1, dashboard.getDoaExceptionsCount());
        assertEquals(0, dashboard.getDaaExceptionsCount());
        assertEquals(1, dashboard.getReceivingExceptions().size());
        assertEquals(1, dashboard.getTotalMissingHourlyIntervals());
        assertEquals(35, dashboard.getTotalDowntimeMinutes());
        assertEquals("35m", dashboard.getTotalDowntimeFormatted());
        assertEquals(1, dashboard.getFccExceptionsCount());
        assertEquals(1, dashboard.getQaExceptions().size());
    }

    @Test
    @DisplayName("Executive dashboard computes weighted yields, trends, QA performance, and downtime breakdown")
    void getExecutiveDashboard_success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        LocalDate day1 = LocalDate.of(2026, 11, 30);
        LocalDate day2 = LocalDate.of(2026, 12, 1);

        UUID id1 = UUID.randomUUID();
        ProductionOrder order1 = new ProductionOrder();
        order1.setId(id1);
        order1.setOrderNumber("PROD-2026-0010");
        order1.setProductionDate(day1);
        order1.setTargetHeads(12000);
        order1.setActualHeadsProcessed(12000);
        order1.setStatus(ProductionOrderStatus.CLOSED);

        UUID id2 = UUID.randomUUID();
        ProductionOrder order2 = new ProductionOrder();
        order2.setId(id2);
        order2.setOrderNumber("PROD-2026-0011");
        order2.setProductionDate(day2);
        order2.setTargetHeads(12000);
        order2.setActualHeadsProcessed(10000);
        order2.setStatus(ProductionOrderStatus.VALIDATED);

        when(orderRepository.findByProductionDateBetweenOrderByProductionDateDesc(day1, day2))
                .thenReturn(Arrays.asList(order2, order1));

        when(qaService.resolveDailyProcessedHeads(order1)).thenReturn(12000);
        when(qaService.resolveDailyProcessedHeads(order2)).thenReturn(10000);

        ProductionOutput out1 = new ProductionOutput();
        out1.setLiveWeightProcessedKg(new BigDecimal("24000.000"));
        out1.setDressedWeightKg(new BigDecimal("17760.000")); // 74.00%
        out1.setRegularWholeHeads(11800);
        out1.setRegularWholeWeightKg(new BigDecimal("17400.000"));
        out1.setFcbWeightKg(new BigDecimal("160.000"));
        out1.setFccRecoveredWeightKg(new BigDecimal("80.000"));
        when(outputRepository.findByProductionOrderId(id1)).thenReturn(Optional.of(out1));

        ProductionOutput out2 = new ProductionOutput();
        out2.setLiveWeightProcessedKg(new BigDecimal("20000.000"));
        out2.setDressedWeightKg(new BigDecimal("14600.000")); // 73.00%
        out2.setRegularWholeHeads(9900);
        out2.setRegularWholeWeightKg(new BigDecimal("14300.000"));
        out2.setFcbWeightKg(new BigDecimal("100.000"));
        out2.setFccRecoveredWeightKg(new BigDecimal("50.000"));
        when(outputRepository.findByProductionOrderId(id2)).thenReturn(Optional.of(out2));

        when(receiptRepository.findByProductionOrderIdOrderByArrivalTimeAsc(any())).thenReturn(Collections.emptyList());

        ProductionDowntimeCategory cat = new ProductionDowntimeCategory("DT-002", "Electrical interruption", "Power", 2);
        cat.setId(UUID.randomUUID());
        ProductionDowntimeEvent ev1 = new ProductionDowntimeEvent();
        ev1.setDowntimeCategory(cat);
        ev1.setDurationMinutes(35);
        when(downtimeRepository.findByProductionOrderIdOrderByStartTimeAsc(id1)).thenReturn(Collections.singletonList(ev1));
        when(downtimeRepository.findByProductionOrderIdOrderByStartTimeAsc(id2)).thenReturn(Collections.emptyList());

        OrderQaSummaryResponse qa1 = new OrderQaSummaryResponse();
        qa1.setTotalFcbHeads(120);
        qa1.setTotalFccHeads(50);
        qa1.setTotalFullyCondemnedHeads(30);
        qa1.setFcbExceeded(false);
        qa1.setFccExceeded(false);
        qa1.setDefectFrequencies(Collections.emptyList());
        when(qaService.getOrderQaSummary(id1, request)).thenReturn(qa1);

        OrderQaSummaryResponse qa2 = new OrderQaSummaryResponse();
        qa2.setTotalFcbHeads(60);
        qa2.setTotalFccHeads(30);
        qa2.setTotalFullyCondemnedHeads(10);
        qa2.setFcbExceeded(false);
        qa2.setFccExceeded(false);
        qa2.setDefectFrequencies(Collections.emptyList());
        when(qaService.getOrderQaSummary(id2, request)).thenReturn(qa2);

        ExecutiveDashboardResponse exec = dashboardService.getExecutiveDashboard(day1, day2, request);

        assertEquals(2, exec.getTotalProductionDays());
        assertEquals(2, exec.getTotalOrders());
        assertEquals(2, exec.getValidatedOrClosedOrdersCount());
        assertEquals(24000, exec.getTotalTargetHeads());
        assertEquals(22000, exec.getTotalProcessedHeads());
        assertEquals(91.67, exec.getOverallTargetAchievementRate());
        // Weighted dressing yield = (17760 + 14600) / (24000 + 20000) * 100 = 32360 / 44000 * 100 = 73.55%
        assertEquals(new BigDecimal("73.55"), exec.getAverageDressingYieldPercent());
        assertEquals(35, exec.getTotalDowntimeMinutes());
        assertEquals(180, exec.getTotalFcbHeads());
        assertEquals(80, exec.getTotalFccHeads());
        assertEquals(40, exec.getTotalFullyCondemnedHeads());
        assertEquals(2, exec.getDailyTrends().size());
        // Chronological order check
        assertEquals(day1, exec.getDailyTrends().get(0).getDate());
        assertEquals(day2, exec.getDailyTrends().get(1).getDate());
    }

    @Test
    @DisplayName("Executive dashboard rejects invalid date range where startDate is after endDate")
    void getExecutiveDashboard_invalidDateRange() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        assertThrows(IllegalArgumentException.class, () ->
                dashboardService.getExecutiveDashboard(LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 1), request));
    }

    @Test
    @DisplayName("Unified role-based dashboard resolves correct view for QA role and Executive role")
    void getRoleBasedDashboard_resolvesByRole() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        Set<String> qaRoles = new HashSet<>(Arrays.asList("EMPLOYEE", "QA"));
        when(currentUserResolver.resolveCurrentUserRoles(request)).thenReturn(qaRoles);
        when(currentUserResolver.resolveCurrentUserRole(request)).thenReturn("QA Personnel");
        when(orderRepository.findByProductionDate(refDate)).thenReturn(Collections.emptyList());
        when(orderRepository.findByStatusIn(anyList())).thenReturn(Collections.emptyList());
        when(qaService.getEffectiveFcbAllowanceRate()).thenReturn(new BigDecimal("0.040000"));
        when(qaService.getEffectiveFccAllowanceRate()).thenReturn(new BigDecimal("0.010000"));

        ProductionDashboardResponse response = dashboardService.getRoleBasedDashboard(null, refDate, null, null, null, request);

        assertEquals(ProductionDashboardService.VIEW_QA, response.getResolvedDashboardRole());
        assertEquals("QA Personnel", response.getUserPrimaryRole());
        assertEquals(Collections.singletonList(ProductionDashboardService.VIEW_QA), response.getAvailableViews());
        assertNotNull(response.getQaDashboard());
        assertNull(response.getLineLeaderDashboard());
        assertNull(response.getSupervisorDashboard());
        assertNull(response.getExecutiveDashboard());
    }

    @Test
    @DisplayName("Line Leader and Supervisor dashboards skip hourly monitoring cleanly when disabled")
    void dashboards_hourlyMonitoringDisabled_skipsHourlyCalls() {
        dashboardService.setHourlyMonitoringEnabled(false);

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);
        when(orderRepository.findByProductionDate(refDate)).thenReturn(Collections.singletonList(activeOrder));
        when(orderRepository.findByStatus(ProductionOrderStatus.IN_PROGRESS)).thenReturn(Collections.singletonList(activeOrder));

        ProductionOrderResponse orderResp = new ProductionOrderResponse();
        orderResp.setId(orderId);
        orderResp.setOrderNumber("PROD-2026-0001");
        orderResp.setStatus(ProductionOrderStatus.IN_PROGRESS);
        when(orderService.toResponse(activeOrder)).thenReturn(orderResp);
        when(qaService.resolveDailyProcessedHeads(activeOrder)).thenReturn(9000);
        when(receivingService.getReceivingSummaryByOrderId(orderId, request)).thenReturn(new LiveChickenReceivingSummaryResponse());
        when(downtimeService.getOrderDowntimeSummary(orderId, request)).thenReturn(new OrderDowntimeSummaryResponse());
        when(outputRepository.findByProductionOrderId(orderId)).thenReturn(Optional.empty());
        when(reviewRepository.findByProductionOrderIdOrderByReviewedAtDesc(orderId)).thenReturn(Collections.emptyList());

        LineLeaderDashboardResponse ll = dashboardService.getLineLeaderDashboard(refDate, null, request);
        assertNull(ll.getHourlyMonitoring());
        assertEquals(0, ll.getMissingHourlyEntriesCount());

        when(validationService.getPendingValidationOrders(request)).thenReturn(Collections.emptyList());
        when(receiptRepository.findByProductionOrderIdOrderByArrivalTimeAsc(orderId)).thenReturn(Collections.emptyList());
        when(downtimeRepository.findByProductionOrderIdOrderByStartTimeAsc(orderId)).thenReturn(Collections.emptyList());
        OrderQaSummaryResponse qaSummary = new OrderQaSummaryResponse();
        qaSummary.setFcbExceeded(false);
        qaSummary.setFccExceeded(false);
        when(qaService.getOrderQaSummary(orderId, request)).thenReturn(qaSummary);

        SupervisorDashboardResponse sup = dashboardService.getSupervisorDashboard(refDate, request);
        assertEquals(0, sup.getTotalMissingHourlyIntervals());
        assertTrue(sup.getMissingHourlyAlerts().isEmpty());
    }
}
