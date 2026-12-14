package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.ProductionOrderCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.ProductionOrderResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOrderUpdateRequest;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.enums.ProductionReviewAction;
import com.mstiniofoodplant.mstone.enums.ProductionScheduleStatus;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.ProductionAuditLog;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.model.ProductionOrderReview;
import com.mstiniofoodplant.mstone.model.ProductionSchedule;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.ProductionAuditLogRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderReviewRepository;
import com.mstiniofoodplant.mstone.repository.ProductionScheduleRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductionOrderServiceTest {

    @Mock
    private ProductionOrderRepository orderRepository;

    @Mock
    private ProductionScheduleRepository scheduleRepository;

    @Mock
    private ProductionOrderReviewRepository reviewRepository;

    @Mock
    private ProductionAuditLogRepository auditLogRepository;

    @Mock
    private EmployeesRepository employeesRepository;

    @Mock
    private CurrentUserResolver currentUserResolver;

    @InjectMocks
    private ProductionOrderService orderService;

    private Employees supervisor;
    private Employees lineLeader;
    private UUID supervisorId;
    private UUID lineLeaderId;

    @BeforeEach
    void setUp() {
        supervisorId = UUID.randomUUID();
        supervisor = new Employees();
        supervisor.setId(supervisorId);
        supervisor.setFirstName("Pedro");
        supervisor.setLastName("Supervisor");

        lineLeaderId = UUID.randomUUID();
        lineLeader = new Employees();
        lineLeader.setId(lineLeaderId);
        lineLeader.setFirstName("Juan");
        lineLeader.setLastName("LineLeader");
    }

    @Test
    @DisplayName("Create production order successfully")
    void createOrder_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);

        ProductionOrderCreateRequest createReq = new ProductionOrderCreateRequest();
        createReq.setProductionDate(LocalDate.of(2026, 11, 26));
        createReq.setTargetHeads(12000);
        createReq.setProductionLine("Line 1");
        createReq.setSupervisorId(supervisorId);
        createReq.setNotes("First production run");

        when(employeesRepository.findById(supervisorId)).thenReturn(Optional.of(supervisor));
        when(orderRepository.findTopOrderNumbersByPrefix("PROD-2026-")).thenReturn(Collections.emptyList());
        when(orderRepository.findByOrderNumber("PROD-2026-0001")).thenReturn(Optional.empty());

        when(orderRepository.save(any(ProductionOrder.class))).thenAnswer(i -> {
            ProductionOrder o = i.getArgument(0);
            o.setId(UUID.randomUUID());
            return o;
        });

        ProductionOrderResponse response = orderService.createOrder(createReq, request);

        assertNotNull(response);
        assertEquals("PROD-2026-0001", response.getOrderNumber());
        assertEquals(12000, response.getTargetHeads());
        assertEquals(ProductionOrderStatus.DRAFT, response.getStatus());
        verify(auditLogRepository).save(any(ProductionAuditLog.class));
    }

    @Test
    @DisplayName("Lifecycle: Start, Complete, Submit order")
    void orderLifecycle_StartCompleteSubmit() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);

        UUID orderId = UUID.randomUUID();
        ProductionOrder order = new ProductionOrder();
        order.setId(orderId);
        order.setOrderNumber("PROD-2026-0001");
        order.setTargetHeads(12000);
        order.setActualHeadsProcessed(11850);
        order.setLineLeader(lineLeader);
        order.setSupervisor(supervisor);
        order.setStatus(ProductionOrderStatus.SCHEDULED);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(ProductionOrder.class))).thenAnswer(i -> i.getArgument(0));

        // 1. Start production
        ProductionOrderResponse startResp = orderService.startProduction(orderId, request);
        assertEquals(ProductionOrderStatus.IN_PROGRESS, startResp.getStatus());
        assertNotNull(order.getStartedAt());

        // 2. Complete production
        ProductionOrderResponse completeResp = orderService.completeProduction(orderId, request);
        assertEquals(ProductionOrderStatus.COMPLETED, completeResp.getStatus());
        assertNotNull(order.getCompletedAt());

        // 3. Submit order for validation
        ProductionOrderResponse submitResp = orderService.submitOrder(orderId, "Finished run", request);
        assertEquals(ProductionOrderStatus.PENDING_VALIDATION, submitResp.getStatus());
        assertNotNull(order.getSubmittedAt());
        verify(reviewRepository).save(any(ProductionOrderReview.class));
    }

    @Test
    @DisplayName("Supervisor returns order for corrections")
    void returnOrder_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(supervisor);

        UUID orderId = UUID.randomUUID();
        ProductionOrder order = new ProductionOrder();
        order.setId(orderId);
        order.setOrderNumber("PROD-2026-0001");
        order.setStatus(ProductionOrderStatus.PENDING_VALIDATION);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(ProductionOrder.class))).thenAnswer(i -> i.getArgument(0));

        ProductionOrderResponse response = orderService.returnOrder(orderId, "Recount required for Truck 2", request);

        assertEquals(ProductionOrderStatus.RETURNED, response.getStatus());
        verify(reviewRepository).save(any(ProductionOrderReview.class));
    }

    @Test
    @DisplayName("CRITICAL RULE: Line Leader cannot validate their own production order")
    void validateOrder_LineLeaderCannotValidateOwnOrder() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.isSuperUser(request)).thenReturn(false);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);

        UUID orderId = UUID.randomUUID();
        ProductionOrder order = new ProductionOrder();
        order.setId(orderId);
        order.setOrderNumber("PROD-2026-0001");
        order.setLineLeader(lineLeader); // Current user is the Line Leader of this order
        order.setSupervisor(supervisor);
        order.setStatus(ProductionOrderStatus.PENDING_VALIDATION);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        AccessDeniedException ex = assertThrows(AccessDeniedException.class,
                () -> orderService.validateOrder(orderId, "Trying to approve own order", request));
        assertTrue(ex.getMessage().contains("Line Leader cannot validate their own production order"));
    }

    @Test
    @DisplayName("Supervisor validates order successfully")
    void validateOrder_SupervisorSuccess() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.isSuperUser(request)).thenReturn(false);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(supervisor);

        UUID orderId = UUID.randomUUID();
        ProductionOrder order = new ProductionOrder();
        order.setId(orderId);
        order.setOrderNumber("PROD-2026-0001");
        order.setLineLeader(lineLeader);
        order.setSupervisor(supervisor);
        order.setStatus(ProductionOrderStatus.PENDING_VALIDATION);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(ProductionOrder.class))).thenAnswer(i -> i.getArgument(0));

        ProductionOrderResponse response = orderService.validateOrder(orderId, "Records verified", request);

        assertEquals(ProductionOrderStatus.VALIDATED, response.getStatus());
        assertNotNull(order.getValidatedAt());
        assertEquals(supervisor, order.getValidatedBy());
        verify(reviewRepository).save(any(ProductionOrderReview.class));
    }

    @Test
    @DisplayName("Close and lock validated order")
    void closeOrder_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(supervisor);

        UUID orderId = UUID.randomUUID();
        ProductionOrder order = new ProductionOrder();
        order.setId(orderId);
        order.setOrderNumber("PROD-2026-0001");
        order.setStatus(ProductionOrderStatus.VALIDATED);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(ProductionOrder.class))).thenAnswer(i -> i.getArgument(0));

        ProductionOrderResponse response = orderService.closeOrder(orderId, "Final day lock", request);

        assertEquals(ProductionOrderStatus.CLOSED, response.getStatus());
        assertNotNull(order.getClosedAt());
    }

    @Test
    @DisplayName("Reopen locked order creates audit record and requires reason")
    void reopenOrder_WithAudit() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(supervisor);

        UUID orderId = UUID.randomUUID();
        ProductionOrder order = new ProductionOrder();
        order.setId(orderId);
        order.setOrderNumber("PROD-2026-0001");
        order.setStatus(ProductionOrderStatus.CLOSED);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(ProductionOrder.class))).thenAnswer(i -> i.getArgument(0));

        // Reopen without reason fails
        assertThrows(IllegalArgumentException.class,
                () -> orderService.reopenOrder(orderId, "  ", request));

        // Reopen with reason succeeds
        ProductionOrderResponse response = orderService.reopenOrder(orderId, "Discrepancy reported by plant manager", request);

        assertEquals(ProductionOrderStatus.RETURNED, response.getStatus());
        verify(reviewRepository).save(any(ProductionOrderReview.class));
        verify(auditLogRepository).save(any(ProductionAuditLog.class));
    }

    @Test
    @DisplayName("Submit and validate reject orders when processed or dressed heads include DOA or DAA birds")
    void submitAndValidate_RejectsWhenDoaOrDaaProcessedOrDressed() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        com.mstiniofoodplant.mstone.repository.LiveChickenReceiptRepository receiptRepository =
                mock(com.mstiniofoodplant.mstone.repository.LiveChickenReceiptRepository.class);
        com.mstiniofoodplant.mstone.repository.ProductionOutputRepository outputRepository =
                mock(com.mstiniofoodplant.mstone.repository.ProductionOutputRepository.class);
        orderService.setReceiptRepository(receiptRepository);
        orderService.setOutputRepository(outputRepository);

        UUID orderId = UUID.randomUUID();
        ProductionOrder order = new ProductionOrder();
        order.setId(orderId);
        order.setOrderNumber("PROD-2026-0099");
        order.setLineLeader(lineLeader);
        order.setSupervisor(supervisor);
        order.setStatus(ProductionOrderStatus.COMPLETED);
        order.setActualHeadsProcessed(1980);

        // Delivered 2000, DOA 20, DAA 10 => available = 1970 (1980 includes 10 DOA/DAA birds)
        com.mstiniofoodplant.mstone.model.LiveChickenReceipt receipt = new com.mstiniofoodplant.mstone.model.LiveChickenReceipt();
        receipt.setDeliveredHeads(2000);
        receipt.setActualDoa(20);
        receipt.setActualDaa(10);
        receipt.recalculateAllowances();

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(receiptRepository.findByProductionOrderId(orderId)).thenReturn(Collections.singletonList(receipt));
        when(outputRepository.findByProductionOrderId(orderId)).thenReturn(Optional.empty());

        IllegalStateException submitEx = assertThrows(IllegalStateException.class,
                () -> orderService.submitOrder(orderId, "Attempting to submit with DOA/DAA", request));
        assertTrue(submitEx.getMessage().contains("DOA (20) and DAA (10) birds must not be processed or dressed"));

        // Also verify validateOrder blocks if dressed output exceeds available even when order actuals <= available
        order.setStatus(ProductionOrderStatus.PENDING_VALIDATION);
        order.setActualHeadsProcessed(1970);
        com.mstiniofoodplant.mstone.model.ProductionOutput output = new com.mstiniofoodplant.mstone.model.ProductionOutput();
        output.setHeadsProcessed(1970);
        output.setRegularWholeHeads(1975); // Dressed exceeds available (1970)
        when(outputRepository.findByProductionOrderId(orderId)).thenReturn(Optional.of(output));
        when(currentUserResolver.isSuperUser(request)).thenReturn(false);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(supervisor);

        IllegalStateException validateEx = assertThrows(IllegalStateException.class,
                () -> orderService.validateOrder(orderId, "Attempting to validate dressed DOA/DAA", request));
        assertTrue(validateEx.getMessage().contains("DOA (20) and DAA (10) birds must not be processed or dressed"));
    }

    @Test
    @DisplayName("Order lifecycle transitions synchronize linked production schedule status (CLOSED -> COMPLETED)")
    void orderLifecycle_SyncsLinkedScheduleStatus() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.isSuperUser(request)).thenReturn(false);

        ProductionSchedule schedule = new ProductionSchedule();
        schedule.setId(UUID.randomUUID());
        schedule.setScheduleNumber("SCH-2026-0010");
        schedule.setStatus(ProductionScheduleStatus.SCHEDULED);

        UUID orderId = UUID.randomUUID();
        ProductionOrder order = new ProductionOrder();
        order.setId(orderId);
        order.setOrderNumber("PROD-2026-0010");
        order.setSchedule(schedule);
        order.setTargetHeads(12000);
        order.setActualHeadsProcessed(12000);
        order.setLineLeader(lineLeader);
        order.setSupervisor(supervisor);
        order.setStatus(ProductionOrderStatus.SCHEDULED);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(ProductionOrder.class))).thenAnswer(i -> i.getArgument(0));
        when(scheduleRepository.save(any(ProductionSchedule.class))).thenAnswer(i -> i.getArgument(0));

        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);
        orderService.startProduction(orderId, request);
        assertEquals(ProductionScheduleStatus.IN_PROGRESS, schedule.getStatus());

        orderService.completeProduction(orderId, request);
        assertEquals(ProductionScheduleStatus.IN_PROGRESS, schedule.getStatus());

        orderService.submitOrder(orderId, "Ready for validation", request);
        assertEquals(ProductionScheduleStatus.IN_PROGRESS, schedule.getStatus());

        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(supervisor);
        orderService.validateOrder(orderId, "Approved", request);
        assertEquals(ProductionScheduleStatus.IN_PROGRESS, schedule.getStatus());

        orderService.closeOrder(orderId, "Closed for the day", request);
        assertEquals(ProductionScheduleStatus.COMPLETED, schedule.getStatus());

        orderService.reopenOrder(orderId, "Adjustment required", request);
        assertEquals(ProductionScheduleStatus.IN_PROGRESS, schedule.getStatus());
    }
}
