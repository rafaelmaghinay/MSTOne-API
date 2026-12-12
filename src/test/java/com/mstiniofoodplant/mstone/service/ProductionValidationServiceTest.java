package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.OrderHourlyMonitoringResponse;
import com.mstiniofoodplant.mstone.dto.production.OrderQaSummaryResponse;
import com.mstiniofoodplant.mstone.dto.production.PendingValidationOrderDto;
import com.mstiniofoodplant.mstone.dto.production.ProductionOrderResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionValidationPackageResponse;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.enums.ProductionReviewAction;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.LiveChickenReceipt;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductionValidationServiceTest {

    @Mock
    private ProductionOrderRepository orderRepository;

    @Mock
    private ProductionOrderReviewRepository reviewRepository;

    @Mock
    private ProductionAuditLogRepository auditLogRepository;

    @Mock
    private LiveChickenReceiptRepository receiptRepository;

    @Mock
    private ProductionHourlyLogRepository hourlyLogRepository;

    @Mock
    private ProductionDowntimeEventRepository downtimeRepository;

    @Mock
    private ProductionQaInspectionRepository qaInspectionRepository;

    @Mock
    private ProductionOutputRepository outputRepository;

    @Mock
    private EmployeesRepository employeesRepository;

    @Mock
    private CurrentUserResolver currentUserResolver;

    @Mock
    private ProductionHourlyLogService hourlyLogService;

    @Mock
    private ProductionQaService qaService;

    @Mock
    private ProductionOrderService orderService;

    @InjectMocks
    private ProductionValidationService validationService;

    private ProductionOrder pendingOrder;
    private Employees lineLeader;
    private Employees supervisor;
    private UUID orderId;

    @BeforeEach
    void setUp() {
        orderId = UUID.randomUUID();

        lineLeader = new Employees();
        lineLeader.setId(UUID.randomUUID());
        lineLeader.setFirstName("Juan");
        lineLeader.setLastName("LineLeader");

        supervisor = new Employees();
        supervisor.setId(UUID.randomUUID());
        supervisor.setFirstName("Pedro");
        supervisor.setLastName("Supervisor");

        pendingOrder = new ProductionOrder();
        pendingOrder.setId(orderId);
        pendingOrder.setOrderNumber("PO-2026-0001");
        pendingOrder.setProductionDate(LocalDate.of(2026, 4, 15));
        pendingOrder.setProductionLine("Line 1");
        pendingOrder.setTargetHeads(12000);
        pendingOrder.setActualHeadsProcessed(12000);
        pendingOrder.setStatus(ProductionOrderStatus.PENDING_VALIDATION);
        pendingOrder.setLineLeader(lineLeader);
        pendingOrder.setSupervisor(supervisor);
        pendingOrder.setSubmittedAt(LocalDateTime.of(2026, 4, 15, 17, 30));
        pendingOrder.setSubmittedBy(lineLeader);
    }

    @Test
    @DisplayName("Should list pending validation orders with quick indicator metrics")
    void getPendingValidationOrders_success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findByStatus(ProductionOrderStatus.PENDING_VALIDATION))
                .thenReturn(Collections.singletonList(pendingOrder));

        ProductionOutput output = new ProductionOutput();
        output.setIsReconciled(true);
        output.setReconciliationVarianceHeads(0);
        output.setDressingYieldPercent(new BigDecimal("74.00"));
        output.setSaleableProductYieldPercent(new BigDecimal("73.50"));

        when(outputRepository.findByProductionOrderId(orderId)).thenReturn(Optional.of(output));

        OrderQaSummaryResponse qaSummary = new OrderQaSummaryResponse();
        qaSummary.setFcbExceeded(false);
        qaSummary.setFccExceeded(false);
        when(qaService.getOrderQaSummary(orderId, request)).thenReturn(qaSummary);

        ProductionOrderReview review = new ProductionOrderReview(
                pendingOrder, lineLeader, ProductionReviewAction.SUBMITTED, "Submitted for validation");
        when(reviewRepository.findByProductionOrderIdOrderByReviewedAtDesc(orderId))
                .thenReturn(Collections.singletonList(review));

        List<PendingValidationOrderDto> pendingList = validationService.getPendingValidationOrders(request);

        assertNotNull(pendingList);
        assertEquals(1, pendingList.size());
        PendingValidationOrderDto dto = pendingList.get(0);
        assertEquals(orderId, dto.getProductionOrderId());
        assertEquals("PO-2026-0001", dto.getProductionOrderNumber());
        assertTrue(dto.getHasOutputRecord());
        assertTrue(dto.getIsReconciled());
        assertEquals(new BigDecimal("74.00"), dto.getDressingYieldPercent());
        assertFalse(dto.getFcbExceeded());
        assertFalse(dto.getFccExceeded());
        assertEquals(ProductionReviewAction.SUBMITTED, dto.getLastReviewAction());
    }

    @Test
    @DisplayName("Should return complete validation package with all checks passing and ready for validation")
    void getValidationPackage_readyForValidation_allChecksPass() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(pendingOrder));

        // Receiving
        LiveChickenReceipt receipt = new LiveChickenReceipt();
        receipt.setDeliveredHeads(12100);
        receipt.setActualDoa(30);
        receipt.setActualDaa(35);
        receipt.setAcceptedHeads(12070);
        receipt.setAvailableHeads(12035);
        receipt.setNetLiveWeightKg(new BigDecimal("24100.000"));
        when(receiptRepository.findByProductionOrderIdOrderByArrivalTimeAsc(orderId))
                .thenReturn(Collections.singletonList(receipt));

        // Hourly logs
        ProductionHourlyLog log = new ProductionHourlyLog();
        log.setActualHeads(12000);
        log.setTargetHeads(12000);
        when(hourlyLogRepository.findByProductionOrderIdOrderByStartTimeAsc(orderId))
                .thenReturn(Collections.singletonList(log));
        OrderHourlyMonitoringResponse monitoring = new OrderHourlyMonitoringResponse();
        monitoring.setMissingIntervals(Collections.emptyList());
        when(hourlyLogService.getOrderHourlyMonitoring(orderId, request))
                .thenReturn(monitoring);

        // Downtime
        ProductionDowntimeEvent downtime = new ProductionDowntimeEvent();
        downtime.setDurationMinutes(25);
        when(downtimeRepository.findByProductionOrderIdOrderByStartTimeAsc(orderId))
                .thenReturn(Collections.singletonList(downtime));

        // QA
        OrderQaSummaryResponse qaSummary = new OrderQaSummaryResponse();
        qaSummary.setTotalInspectionsCount(3);
        qaSummary.setFcbAllowanceRate(new BigDecimal("0.040000"));
        qaSummary.setFcbAllowanceHeads(480);
        qaSummary.setTotalFcbHeads(300);
        qaSummary.setFcbRatePercent(2.50);
        qaSummary.setFcbExceeded(false);
        qaSummary.setFccAllowanceRate(new BigDecimal("0.010000"));
        qaSummary.setFccAllowanceHeads(120);
        qaSummary.setTotalFccHeads(80);
        qaSummary.setFccRatePercent(0.67);
        qaSummary.setFccExceeded(false);
        qaSummary.setTotalFccRecoveredWeightKg(new BigDecimal("70.000"));
        qaSummary.setTotalFccCondemnedWeightKg(new BigDecimal("15.000"));
        qaSummary.setTotalFullyCondemnedHeads(20);
        qaSummary.setTotalFullyCondemnedWeightKg(new BigDecimal("30.000"));
        qaSummary.setCondemnationRatePercent(0.17);
        qaSummary.setTotalUniqueDefectiveHeads(400);
        when(qaService.getOrderQaSummary(orderId, request)).thenReturn(qaSummary);

        // Output
        ProductionOutput output = new ProductionOutput();
        output.setOutputNumber("POUT-2026-0001");
        output.setHeadsProcessed(12000);
        output.setLiveWeightProcessedKg(new BigDecimal("24000.000"));
        output.setDressedWeightKg(new BigDecimal("17760.000"));
        output.setRegularWholeHeads(11600);
        output.setRegularWholeWeightKg(new BigDecimal("17100.000"));
        output.setFcbHeads(300);
        output.setFccHeads(80);
        output.setFullyCondemnedHeads(20);
        output.setDressingYieldPercent(new BigDecimal("74.00"));
        output.setSaleableProductYieldPercent(new BigDecimal("73.50"));
        output.setIsReconciled(true);
        output.setReconciliationVarianceHeads(0);
        when(outputRepository.findByProductionOrderId(orderId)).thenReturn(Optional.of(output));

        when(reviewRepository.findByProductionOrderIdOrderByReviewedAtDesc(orderId)).thenReturn(Collections.emptyList());

        ProductionValidationPackageResponse pkg = validationService.getValidationPackage(orderId, request);

        assertNotNull(pkg);
        assertEquals(orderId, pkg.getProductionOrderId());
        assertTrue(pkg.getHasOutputRecord());
        assertTrue(pkg.getIsReconciled());
        assertEquals(0, pkg.getBlockingIssuesCount());
        assertTrue(pkg.getIsReadyForValidation());

        // Verify checklist items
        assertNotNull(pkg.getChecklist());
        assertEquals(6, pkg.getChecklist().size());
        assertTrue(pkg.getChecklist().stream().anyMatch(c -> c.getCheckKey().equals("OUTPUT_RECORDED") && c.getStatus().equals("PASS")));
        assertTrue(pkg.getChecklist().stream().anyMatch(c -> c.getCheckKey().equals("HEAD_RECONCILIATION") && c.getStatus().equals("PASS")));
        assertTrue(pkg.getChecklist().stream().anyMatch(c -> c.getCheckKey().equals("FCB_ALLOWANCE") && c.getStatus().equals("PASS")));
        assertTrue(pkg.getChecklist().stream().anyMatch(c -> c.getCheckKey().equals("RECEIVING_COMPARISON") && c.getStatus().equals("PASS")));
    }

    @Test
    @DisplayName("Should block validation when processed or dressed heads include DOA or DAA birds")
    void getValidationPackage_blockingIssue_doaOrDaaProcessedOrDressed() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(pendingOrder));

        // Delivered 12000, DOA 30, DAA 20 => available = 11950 (DOA/DAA must not be processed or dressed)
        LiveChickenReceipt receipt = new LiveChickenReceipt();
        receipt.setDeliveredHeads(12000);
        receipt.setActualDoa(30);
        receipt.setActualDaa(20);
        receipt.recalculateAllowances();
        when(receiptRepository.findByProductionOrderIdOrderByArrivalTimeAsc(orderId))
                .thenReturn(Collections.singletonList(receipt));

        ProductionHourlyLog log = new ProductionHourlyLog();
        log.setActualHeads(12000);
        log.setTargetHeads(12000);
        when(hourlyLogRepository.findByProductionOrderIdOrderByStartTimeAsc(orderId))
                .thenReturn(Collections.singletonList(log));
        OrderHourlyMonitoringResponse monitoring = new OrderHourlyMonitoringResponse();
        monitoring.setMissingIntervals(Collections.emptyList());
        when(hourlyLogService.getOrderHourlyMonitoring(orderId, request)).thenReturn(monitoring);
        when(downtimeRepository.findByProductionOrderIdOrderByStartTimeAsc(orderId)).thenReturn(Collections.emptyList());

        OrderQaSummaryResponse qaSummary = new OrderQaSummaryResponse();
        qaSummary.setFcbExceeded(false);
        qaSummary.setFccExceeded(false);
        when(qaService.getOrderQaSummary(orderId, request)).thenReturn(qaSummary);

        ProductionOutput output = new ProductionOutput();
        output.setOutputNumber("POUT-2026-0001");
        output.setHeadsProcessed(12000);
        output.setRegularWholeHeads(12000);
        output.setDressedWeightKg(new BigDecimal("17760.000"));
        output.setIsReconciled(true);
        output.setReconciliationVarianceHeads(0);
        when(outputRepository.findByProductionOrderId(orderId)).thenReturn(Optional.of(output));
        when(reviewRepository.findByProductionOrderIdOrderByReviewedAtDesc(orderId)).thenReturn(Collections.emptyList());

        ProductionValidationPackageResponse pkg = validationService.getValidationPackage(orderId, request);

        assertNotNull(pkg);
        assertFalse(pkg.getIsReadyForValidation());
        assertEquals(1, pkg.getBlockingIssuesCount());
        assertTrue(pkg.getChecklist().stream().anyMatch(c ->
                c.getCheckKey().equals("RECEIVING_COMPARISON")
                        && c.getStatus().equals("FAIL")
                        && c.getSeverity().equals("CRITICAL")
                        && c.getMessage().contains("DOA and DAA birds must not be processed or dressed")));
    }

    @Test
    @DisplayName("Should detect blocking issue when daily output has not been recorded")
    void getValidationPackage_blockingIssue_missingOutput() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(pendingOrder));
        when(receiptRepository.findByProductionOrderIdOrderByArrivalTimeAsc(orderId)).thenReturn(Collections.emptyList());
        when(hourlyLogRepository.findByProductionOrderIdOrderByStartTimeAsc(orderId)).thenReturn(Collections.emptyList());
        when(downtimeRepository.findByProductionOrderIdOrderByStartTimeAsc(orderId)).thenReturn(Collections.emptyList());

        OrderQaSummaryResponse qaSummary = new OrderQaSummaryResponse();
        qaSummary.setFcbExceeded(false);
        qaSummary.setFccExceeded(false);
        when(qaService.getOrderQaSummary(orderId, request)).thenReturn(qaSummary);

        when(outputRepository.findByProductionOrderId(orderId)).thenReturn(Optional.empty());
        when(reviewRepository.findByProductionOrderIdOrderByReviewedAtDesc(orderId)).thenReturn(Collections.emptyList());

        ProductionValidationPackageResponse pkg = validationService.getValidationPackage(orderId, request);

        assertNotNull(pkg);
        assertFalse(pkg.getHasOutputRecord());
        assertFalse(pkg.getIsReadyForValidation());
        assertTrue(pkg.getBlockingIssuesCount() > 0);
        assertTrue(pkg.getChecklist().stream().anyMatch(c -> c.getCheckKey().equals("OUTPUT_RECORDED") && c.getStatus().equals("FAIL")));
    }

    @Test
    @DisplayName("Should delegate submit, return, validate, close, and reopen to ProductionOrderService")
    void workflowDelegation_success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        ProductionOrderResponse expected = new ProductionOrderResponse();
        expected.setId(orderId);

        when(orderService.submitOrder(orderId, "Submitting", request)).thenReturn(expected);
        when(orderService.returnOrder(orderId, "Needs correction", request)).thenReturn(expected);
        when(orderService.validateOrder(orderId, "Approved", request)).thenReturn(expected);
        when(orderService.closeOrder(orderId, "Closed", request)).thenReturn(expected);
        when(orderService.reopenOrder(orderId, "Reopening justified", request)).thenReturn(expected);

        assertEquals(expected, validationService.submitOrder(orderId, "Submitting", request));
        assertEquals(expected, validationService.returnOrder(orderId, "Needs correction", request));
        assertEquals(expected, validationService.validateOrder(orderId, "Approved", request));
        assertEquals(expected, validationService.closeOrder(orderId, "Closed", request));
        assertEquals(expected, validationService.reopenOrder(orderId, "Reopening justified", request));

        verify(orderService, times(1)).submitOrder(orderId, "Submitting", request);
        verify(orderService, times(1)).returnOrder(orderId, "Needs correction", request);
        verify(orderService, times(1)).validateOrder(orderId, "Approved", request);
        verify(orderService, times(1)).closeOrder(orderId, "Closed", request);
        verify(orderService, times(1)).reopenOrder(orderId, "Reopening justified", request);
    }

    @Test
    @DisplayName("Should skip hourly monitoring checks cleanly when hourly monitoring is disabled")
    void getValidationPackage_hourlyMonitoringDisabled_skipsHourlyCheck() {
        validationService.setHourlyMonitoringEnabled(false);

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(pendingOrder));
        LiveChickenReceipt receipt = new LiveChickenReceipt();
        receipt.setDeliveredHeads(12100);
        receipt.setActualDoa(30);
        receipt.setActualDaa(20);
        receipt.recalculateAllowances();
        when(receiptRepository.findByProductionOrderIdOrderByArrivalTimeAsc(orderId))
                .thenReturn(Collections.singletonList(receipt));
        when(downtimeRepository.findByProductionOrderIdOrderByStartTimeAsc(orderId)).thenReturn(Collections.emptyList());

        OrderQaSummaryResponse qaSummary = new OrderQaSummaryResponse();
        qaSummary.setFcbExceeded(false);
        qaSummary.setFccExceeded(false);
        when(qaService.getOrderQaSummary(orderId, request)).thenReturn(qaSummary);

        ProductionOutput output = new ProductionOutput();
        output.setOutputNumber("POUT-2026-0001");
        output.setHeadsProcessed(12000);
        output.setRegularWholeHeads(12000);
        output.setDressedWeightKg(new BigDecimal("17760.000"));
        output.setIsReconciled(true);
        output.setReconciliationVarianceHeads(0);
        when(outputRepository.findByProductionOrderId(orderId)).thenReturn(Optional.of(output));
        when(reviewRepository.findByProductionOrderIdOrderByReviewedAtDesc(orderId)).thenReturn(Collections.emptyList());

        ProductionValidationPackageResponse pkg = validationService.getValidationPackage(orderId, request);

        assertNotNull(pkg);
        assertTrue(pkg.getIsReadyForValidation());
        assertEquals(0, pkg.getWarningsCount());
        assertEquals(0, pkg.getMissingIntervalsCount());
        assertTrue(pkg.getChecklist().stream().anyMatch(c ->
                c.getCheckKey().equals("HOURLY_LOGS")
                        && c.getStatus().equals("INFO")
                        && c.getMessage().contains("currently under development")));
        verify(hourlyLogRepository, times(0)).findByProductionOrderIdOrderByStartTimeAsc(any());
        verify(hourlyLogService, times(0)).getOrderHourlyMonitoring(any(), any());
    }
}
