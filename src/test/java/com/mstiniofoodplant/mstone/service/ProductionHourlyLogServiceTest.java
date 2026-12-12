package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.HourlyLogCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.HourlyLogResponse;
import com.mstiniofoodplant.mstone.dto.production.HourlyLogUpdateRequest;
import com.mstiniofoodplant.mstone.dto.production.OrderHourlyMonitoringResponse;
import com.mstiniofoodplant.mstone.enums.HourlyLogStatus;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.LiveChickenReceipt;
import com.mstiniofoodplant.mstone.model.ProductionAuditLog;
import com.mstiniofoodplant.mstone.model.ProductionHourlyLog;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.model.ProductionSchedule;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.LiveChickenReceiptRepository;
import com.mstiniofoodplant.mstone.repository.ProductionAuditLogRepository;
import com.mstiniofoodplant.mstone.repository.ProductionHourlyLogRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderRepository;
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
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductionHourlyLogServiceTest {

    @Mock
    private ProductionHourlyLogRepository hourlyLogRepository;

    @Mock
    private ProductionOrderRepository orderRepository;

    @Mock
    private LiveChickenReceiptRepository receiptRepository;

    @Mock
    private ProductionAuditLogRepository auditLogRepository;

    @Mock
    private EmployeesRepository employeesRepository;

    @Mock
    private CurrentUserResolver currentUserResolver;

    @InjectMocks
    private ProductionHourlyLogService hourlyLogService;

    private ProductionOrder activeOrder;
    private ProductionOrder closedOrder;
    private Employees lineLeader;
    private UUID orderId;

    @BeforeEach
    void setUp() {
        orderId = UUID.randomUUID();

        ProductionSchedule schedule = new ProductionSchedule();
        schedule.setPlannedStart(LocalTime.of(7, 0));
        schedule.setPlannedEnd(LocalTime.of(16, 0));

        activeOrder = new ProductionOrder();
        activeOrder.setId(orderId);
        activeOrder.setOrderNumber("PROD-2026-0001");
        activeOrder.setProductionDate(LocalDate.of(2026, 11, 26));
        activeOrder.setStatus(ProductionOrderStatus.IN_PROGRESS);
        activeOrder.setTargetHeads(12000);
        activeOrder.setActualHeadsProcessed(0);
        activeOrder.setSchedule(schedule);

        closedOrder = new ProductionOrder();
        closedOrder.setId(UUID.randomUUID());
        closedOrder.setStatus(ProductionOrderStatus.CLOSED);

        lineLeader = new Employees();
        lineLeader.setId(UUID.randomUUID());
        lineLeader.setFirstName("Juan");
        lineLeader.setLastName("LineLeader");
    }

    @Test
    @DisplayName("Create hourly production log successfully and calculate variance and metrics")
    void createLog_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));
        when(hourlyLogRepository.findOverlappingLogs(eq(orderId), any(LocalTime.class), any(LocalTime.class), any())).thenReturn(Collections.emptyList());

        when(hourlyLogRepository.save(any(ProductionHourlyLog.class))).thenAnswer(invocation -> {
            ProductionHourlyLog log = invocation.getArgument(0);
            log.setId(UUID.randomUUID());
            log.recalculateMetrics();
            return log;
        });
        when(hourlyLogRepository.sumActualHeadsByProductionOrderId(orderId)).thenReturn(1950);

        HourlyLogCreateRequest createReq = new HourlyLogCreateRequest();
        createReq.setProductionOrderId(orderId);
        createReq.setStartTime(LocalTime.of(7, 0));
        createReq.setEndTime(LocalTime.of(8, 0));
        createReq.setTargetHeads(2000);
        createReq.setActualHeads(1950);
        createReq.setRemarks("Normal run");

        HourlyLogResponse response = hourlyLogService.createLog(createReq, request);

        assertNotNull(response);
        assertEquals(LocalTime.of(7, 0), response.getStartTime());
        assertEquals(LocalTime.of(8, 0), response.getEndTime());
        assertEquals("07:00 - 08:00", response.getTimeSlotLabel());
        assertEquals(2000, response.getTargetHeads());
        assertEquals(1950, response.getActualHeads());
        assertEquals(-50, response.getVarianceHeads());
        assertEquals(new BigDecimal("-2.50"), response.getVariancePercentage());
        assertEquals(new BigDecimal("97.50"), response.getTargetAchievementRate());
        assertEquals(HourlyLogStatus.RECORDED, response.getStatus());

        // Verify order actual heads processed was updated
        assertEquals(1950, activeOrder.getActualHeadsProcessed());
        verify(orderRepository, times(1)).save(activeOrder);
        verify(auditLogRepository, times(1)).save(any(ProductionAuditLog.class));
    }

    @Test
    @DisplayName("Create scheduled break slot sets target to 0 and variance 0")
    void createLog_BreakSlot() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));
        when(hourlyLogRepository.findOverlappingLogs(eq(orderId), any(LocalTime.class), any(LocalTime.class), any())).thenReturn(Collections.emptyList());

        when(hourlyLogRepository.save(any(ProductionHourlyLog.class))).thenAnswer(invocation -> {
            ProductionHourlyLog log = invocation.getArgument(0);
            log.setId(UUID.randomUUID());
            log.recalculateMetrics();
            return log;
        });

        HourlyLogCreateRequest createReq = new HourlyLogCreateRequest();
        createReq.setProductionOrderId(orderId);
        createReq.setStartTime(LocalTime.of(11, 0));
        createReq.setEndTime(LocalTime.of(12, 0));
        createReq.setStatus(HourlyLogStatus.BREAK);
        createReq.setRemarks("Lunch break");

        HourlyLogResponse response = hourlyLogService.createLog(createReq, request);

        assertNotNull(response);
        assertEquals(HourlyLogStatus.BREAK, response.getStatus());
        assertEquals(0, response.getTargetHeads());
        assertEquals(0, response.getActualHeads());
        assertEquals(0, response.getVarianceHeads());
        assertEquals(new BigDecimal("0.00"), response.getVariancePercentage());
    }

    @Test
    @DisplayName("Create log rejects invalid time interval where start time is not before end time")
    void createLog_InvalidTimeInterval() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));

        HourlyLogCreateRequest req1 = new HourlyLogCreateRequest();
        req1.setProductionOrderId(orderId);
        req1.setStartTime(LocalTime.of(9, 0));
        req1.setEndTime(LocalTime.of(8, 0)); // end before start

        assertThrows(IllegalArgumentException.class, () -> hourlyLogService.createLog(req1, request));

        HourlyLogCreateRequest req2 = new HourlyLogCreateRequest();
        req2.setProductionOrderId(orderId);
        req2.setStartTime(LocalTime.of(8, 0));
        req2.setEndTime(LocalTime.of(8, 0)); // start equal to end

        assertThrows(IllegalArgumentException.class, () -> hourlyLogService.createLog(req2, request));
    }

    @Test
    @DisplayName("Create log rejects overlapping time intervals")
    void createLog_OverlappingInterval() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));

        ProductionHourlyLog existing = new ProductionHourlyLog();
        existing.setTimeSlotLabel("07:00 - 08:00");
        existing.setStartTime(LocalTime.of(7, 0));
        existing.setEndTime(LocalTime.of(8, 0));

        when(hourlyLogRepository.findOverlappingLogs(eq(orderId), any(LocalTime.class), any(LocalTime.class), any()))
                .thenReturn(List.of(existing));

        HourlyLogCreateRequest createReq = new HourlyLogCreateRequest();
        createReq.setProductionOrderId(orderId);
        createReq.setStartTime(LocalTime.of(7, 30));
        createReq.setEndTime(LocalTime.of(8, 30));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                hourlyLogService.createLog(createReq, request));
        assertTrue(ex.getMessage().contains("overlaps with existing log"));
    }

    @Test
    @DisplayName("Create or update throws when order is closed")
    void createOrUpdate_ThrowsWhenOrderClosed() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(closedOrder.getId())).thenReturn(Optional.of(closedOrder));

        HourlyLogCreateRequest createReq = new HourlyLogCreateRequest();
        createReq.setProductionOrderId(closedOrder.getId());
        createReq.setStartTime(LocalTime.of(7, 0));
        createReq.setEndTime(LocalTime.of(8, 0));

        assertThrows(IllegalStateException.class, () -> hourlyLogService.createLog(createReq, request));
    }

    @Test
    @DisplayName("Update hourly log recalculates variance and updates order actual heads")
    void updateLog_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);

        UUID logId = UUID.randomUUID();
        ProductionHourlyLog existing = new ProductionHourlyLog();
        existing.setId(logId);
        existing.setProductionOrder(activeOrder);
        existing.setStartTime(LocalTime.of(8, 0));
        existing.setEndTime(LocalTime.of(9, 0));
        existing.setTargetHeads(2000);
        existing.setActualHeads(1900);
        existing.recalculateMetrics();

        when(hourlyLogRepository.findById(logId)).thenReturn(Optional.of(existing));
        when(hourlyLogRepository.findOverlappingLogs(eq(orderId), any(LocalTime.class), any(LocalTime.class), eq(logId)))
                .thenReturn(Collections.emptyList());
        when(hourlyLogRepository.save(any(ProductionHourlyLog.class))).thenAnswer(invocation -> {
            ProductionHourlyLog l = invocation.getArgument(0);
            l.recalculateMetrics();
            return l;
        });
        when(hourlyLogRepository.sumActualHeadsByProductionOrderId(orderId)).thenReturn(2050);

        HourlyLogUpdateRequest updateReq = new HourlyLogUpdateRequest();
        updateReq.setActualHeads(2050);

        HourlyLogResponse response = hourlyLogService.updateLog(logId, updateReq, request);

        assertNotNull(response);
        assertEquals(2050, response.getActualHeads());
        assertEquals(50, response.getVarianceHeads());
        assertEquals(new BigDecimal("2.50"), response.getVariancePercentage());
        assertEquals(new BigDecimal("102.50"), response.getTargetAchievementRate());

        verify(orderRepository, times(1)).save(activeOrder);
        verify(auditLogRepository, times(1)).save(any(ProductionAuditLog.class));
    }

    @Test
    @DisplayName("Delete hourly log updates order totals")
    void deleteLog_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);

        UUID logId = UUID.randomUUID();
        ProductionHourlyLog log = new ProductionHourlyLog();
        log.setId(logId);
        log.setProductionOrder(activeOrder);
        log.setStartTime(LocalTime.of(7, 0));
        log.setEndTime(LocalTime.of(8, 0));
        log.setTimeSlotLabel("07:00 - 08:00");

        when(hourlyLogRepository.findById(logId)).thenReturn(Optional.of(log));
        when(hourlyLogRepository.sumActualHeadsByProductionOrderId(orderId)).thenReturn(0);

        hourlyLogService.deleteLog(logId, request);

        verify(hourlyLogRepository, times(1)).delete(log);
        verify(orderRepository, times(1)).save(activeOrder);
        verify(auditLogRepository, times(1)).save(any(ProductionAuditLog.class));
    }

    @Test
    @DisplayName("Get order hourly monitoring detects metrics, progress and missing intervals")
    void getOrderHourlyMonitoring_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));

        // Log 1: 07:00 - 08:00 (1900 heads)
        ProductionHourlyLog log1 = new ProductionHourlyLog();
        log1.setId(UUID.randomUUID());
        log1.setProductionOrder(activeOrder);
        log1.setStartTime(LocalTime.of(7, 0));
        log1.setEndTime(LocalTime.of(8, 0));
        log1.setTargetHeads(2000);
        log1.setActualHeads(1900);
        log1.setStatus(HourlyLogStatus.RECORDED);
        log1.recalculateMetrics();

        // Log 2: 08:00 - 09:00 (2050 heads)
        ProductionHourlyLog log2 = new ProductionHourlyLog();
        log2.setId(UUID.randomUUID());
        log2.setProductionOrder(activeOrder);
        log2.setStartTime(LocalTime.of(8, 0));
        log2.setEndTime(LocalTime.of(9, 0));
        log2.setTargetHeads(2000);
        log2.setActualHeads(2050);
        log2.setStatus(HourlyLogStatus.RECORDED);
        log2.recalculateMetrics();

        when(hourlyLogRepository.findByProductionOrderIdOrderByStartTimeAsc(orderId))
                .thenReturn(Arrays.asList(log1, log2));

        activeOrder.setActualHeadsProcessed(3950);

        OrderHourlyMonitoringResponse monitoring = hourlyLogService.getOrderHourlyMonitoring(orderId, request);

        assertNotNull(monitoring);
        assertEquals(orderId, monitoring.getProductionOrderId());
        assertEquals("PROD-2026-0001", monitoring.getProductionOrderNumber());
        assertEquals(12000, monitoring.getOrderTargetHeads());
        assertEquals(3950, monitoring.getActualHeadsProcessed());
        // Progress: 3950 / 12000 = 32.92%
        assertEquals(new BigDecimal("32.92"), monitoring.getOrderProgressPercentage());

        assertEquals(4000, monitoring.getTotalHourlyTargetHeads());
        assertEquals(3950, monitoring.getTotalHourlyActualHeads());
        assertEquals(-50, monitoring.getTotalVarianceHeads());
        assertEquals(new BigDecimal("98.75"), monitoring.getOverallHourlyAchievementRate());
        assertEquals(2, monitoring.getOperatingHoursRecorded());
        assertEquals(0, monitoring.getBreakHours());

        // Shift is planned 07:00 to 16:00. Remaining unrecorded interval: 09:00 to 16:00
        assertFalse(monitoring.getMissingIntervals().isEmpty());
        assertTrue(monitoring.getMissingIntervals().stream().anyMatch(m ->
                m.getStartTime().equals(LocalTime.of(9, 0)) && m.getEndTime().equals(LocalTime.of(16, 0))));
    }

    @Test
    @DisplayName("Pre-generate standard 8-hour shift time slots creates template slots with break")
    void generateStandardSlots_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));
        when(hourlyLogRepository.findOverlappingLogs(eq(orderId), any(LocalTime.class), any(LocalTime.class), any()))
                .thenReturn(Collections.emptyList());

        when(hourlyLogRepository.save(any(ProductionHourlyLog.class))).thenAnswer(invocation -> {
            ProductionHourlyLog log = invocation.getArgument(0);
            log.setId(UUID.randomUUID());
            log.recalculateMetrics();
            return log;
        });

        List<HourlyLogResponse> generated = hourlyLogService.generateStandardSlots(
                orderId, LocalTime.of(7, 0), 8, 4, request);

        // 8 operating hours + 1 lunch break = 9 total slots
        assertEquals(9, generated.size());
        assertEquals("07:00 - 08:00", generated.get(0).getTimeSlotLabel());
        assertEquals(HourlyLogStatus.PENDING, generated.get(0).getStatus());
        assertEquals(2000, generated.get(0).getTargetHeads());

        // 5th slot (index 4) should be 11:00 - 12:00 lunch break
        assertEquals("11:00 - 12:00", generated.get(4).getTimeSlotLabel());
        assertEquals(HourlyLogStatus.BREAK, generated.get(4).getStatus());
        assertEquals(0, generated.get(4).getTargetHeads());

        // Last slot should be 15:00 - 16:00
        assertEquals("15:00 - 16:00", generated.get(8).getTimeSlotLabel());

        verify(auditLogRepository, times(1)).save(any(ProductionAuditLog.class));
    }

    @Test
    @DisplayName("Create and update hourly logs reject processed heads that include DOA or DAA birds")
    void createAndUpdateLog_RejectsDoaAndDaaHeads() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));
        when(hourlyLogRepository.findOverlappingLogs(eq(orderId), any(LocalTime.class), any(LocalTime.class), any()))
                .thenReturn(Collections.emptyList());

        // Delivered 2000, DOA 25, DAA 15 => available = 1960
        LiveChickenReceipt receipt = new LiveChickenReceipt();
        receipt.setDeliveredHeads(2000);
        receipt.setActualDoa(25);
        receipt.setActualDaa(15);
        receipt.recalculateAllowances();
        when(receiptRepository.findByProductionOrderId(orderId)).thenReturn(List.of(receipt));
        when(hourlyLogRepository.sumActualHeadsByProductionOrderId(orderId)).thenReturn(1500);

        // Create attempting to add 500 -> projected 2000 > available 1960
        HourlyLogCreateRequest createReq = new HourlyLogCreateRequest();
        createReq.setProductionOrderId(orderId);
        createReq.setStartTime(LocalTime.of(9, 0));
        createReq.setEndTime(LocalTime.of(10, 0));
        createReq.setActualHeads(500);

        IllegalArgumentException createEx = assertThrows(IllegalArgumentException.class,
                () -> hourlyLogService.createLog(createReq, request));
        assertTrue(createEx.getMessage().contains("DOA (25) and DAA (15) birds must not be processed or dressed"));

        // Update existing log (previously 1000 of 1500) to 1500 -> projected 2000 > available 1960
        UUID logId = UUID.randomUUID();
        ProductionHourlyLog existing = new ProductionHourlyLog();
        existing.setId(logId);
        existing.setProductionOrder(activeOrder);
        existing.setStartTime(LocalTime.of(7, 0));
        existing.setEndTime(LocalTime.of(8, 0));
        existing.setActualHeads(1000);
        when(hourlyLogRepository.findById(logId)).thenReturn(Optional.of(existing));

        HourlyLogUpdateRequest updateReq = new HourlyLogUpdateRequest();
        updateReq.setActualHeads(1500);

        IllegalArgumentException updateEx = assertThrows(IllegalArgumentException.class,
                () -> hourlyLogService.updateLog(logId, updateReq, request));
        assertTrue(updateEx.getMessage().contains("DOA (25) and DAA (15) birds must not be processed or dressed"));
    }
}
