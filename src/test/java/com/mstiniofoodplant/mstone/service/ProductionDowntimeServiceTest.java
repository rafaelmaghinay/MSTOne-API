package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.DowntimeCategoryCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.DowntimeCategoryResponse;
import com.mstiniofoodplant.mstone.dto.production.DowntimeEventCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.DowntimeEventResponse;
import com.mstiniofoodplant.mstone.dto.production.DowntimeEventUpdateRequest;
import com.mstiniofoodplant.mstone.dto.production.OrderDowntimeSummaryResponse;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.ProductionAuditLog;
import com.mstiniofoodplant.mstone.model.ProductionDowntimeCategory;
import com.mstiniofoodplant.mstone.model.ProductionDowntimeEvent;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.ProductionAuditLogRepository;
import com.mstiniofoodplant.mstone.repository.ProductionDowntimeCategoryRepository;
import com.mstiniofoodplant.mstone.repository.ProductionDowntimeEventRepository;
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
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductionDowntimeServiceTest {

    @Mock
    private ProductionDowntimeCategoryRepository categoryRepository;

    @Mock
    private ProductionDowntimeEventRepository eventRepository;

    @Mock
    private ProductionOrderRepository orderRepository;

    @Mock
    private ProductionAuditLogRepository auditLogRepository;

    @Mock
    private EmployeesRepository employeesRepository;

    @Mock
    private CurrentUserResolver currentUserResolver;

    @InjectMocks
    private ProductionDowntimeService downtimeService;

    private ProductionOrder activeOrder;
    private ProductionOrder closedOrder;
    private ProductionDowntimeCategory equipmentCategory;
    private ProductionDowntimeCategory electricalCategory;
    private Employees lineLeader;
    private UUID orderId;
    private UUID categoryId;

    @BeforeEach
    void setUp() {
        orderId = UUID.randomUUID();
        categoryId = UUID.randomUUID();

        activeOrder = new ProductionOrder();
        activeOrder.setId(orderId);
        activeOrder.setOrderNumber("PROD-2026-0001");
        activeOrder.setProductionDate(LocalDate.of(2026, 11, 26));
        activeOrder.setStatus(ProductionOrderStatus.IN_PROGRESS);

        closedOrder = new ProductionOrder();
        closedOrder.setId(UUID.randomUUID());
        closedOrder.setStatus(ProductionOrderStatus.CLOSED);

        equipmentCategory = new ProductionDowntimeCategory();
        equipmentCategory.setId(categoryId);
        equipmentCategory.setCategoryCode("EQUIPMENT_BREAKDOWN");
        equipmentCategory.setCategoryName("Equipment Breakdown");
        equipmentCategory.setIsActive(true);

        electricalCategory = new ProductionDowntimeCategory();
        electricalCategory.setId(UUID.randomUUID());
        electricalCategory.setCategoryCode("ELECTRICAL_INTERRUPTION");
        electricalCategory.setCategoryName("Electrical Interruption");
        electricalCategory.setIsActive(true);

        lineLeader = new Employees();
        lineLeader.setId(UUID.randomUUID());
        lineLeader.setFirstName("Juan");
        lineLeader.setLastName("LineLeader");
    }

    @Test
    @DisplayName("Record downtime incident successfully with exact duration calculation")
    void createEvent_Success_CalculatesDuration() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(equipmentCategory));
        when(eventRepository.findTopEventNumbersByPrefix("DT-2026-")).thenReturn(Collections.emptyList());
        when(eventRepository.findByEventNumber("DT-2026-0001")).thenReturn(Optional.empty());

        when(eventRepository.save(any(ProductionDowntimeEvent.class))).thenAnswer(invocation -> {
            ProductionDowntimeEvent e = invocation.getArgument(0);
            e.setId(UUID.randomUUID());
            e.recalculateDuration();
            return e;
        });

        LocalDateTime start = LocalDateTime.of(2026, 11, 26, 9, 15);
        LocalDateTime end = LocalDateTime.of(2026, 11, 26, 9, 40);

        DowntimeEventCreateRequest createReq = new DowntimeEventCreateRequest();
        createReq.setProductionOrderId(orderId);
        createReq.setDowntimeCategoryId(categoryId);
        createReq.setStartTime(start);
        createReq.setEndTime(end);
        createReq.setEquipmentAffected("Scalder #1");
        createReq.setActionTaken("Replaced heating element gasket and restarted burner");
        createReq.setDescription("Scalder temperature dropped below critical limit due to burner trip");

        DowntimeEventResponse response = downtimeService.createEvent(createReq, request);

        assertNotNull(response);
        assertEquals("DT-2026-0001", response.getEventNumber());
        assertEquals(orderId, response.getProductionOrderId());
        assertEquals("PROD-2026-0001", response.getProductionOrderNumber());
        assertEquals(categoryId, response.getCategoryId());
        assertEquals("EQUIPMENT_BREAKDOWN", response.getCategoryCode());
        assertEquals("Equipment Breakdown", response.getCategoryName());
        assertEquals(start, response.getStartTime());
        assertEquals(end, response.getEndTime());
        // Duration: 09:15 to 09:40 = 25 minutes
        assertEquals(25, response.getDurationMinutes());
        assertEquals("Scalder #1", response.getEquipmentAffected());
        assertEquals("Replaced heating element gasket and restarted burner", response.getActionTaken());

        verify(auditLogRepository, times(1)).save(any(ProductionAuditLog.class));
    }

    @Test
    @DisplayName("Record downtime rejects start time equal to or after end time")
    void createEvent_InvalidTimeInterval() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(equipmentCategory));

        LocalDateTime start = LocalDateTime.of(2026, 11, 26, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 11, 26, 9, 30); // end before start

        DowntimeEventCreateRequest createReq = new DowntimeEventCreateRequest();
        createReq.setProductionOrderId(orderId);
        createReq.setDowntimeCategoryId(categoryId);
        createReq.setStartTime(start);
        createReq.setEndTime(end);

        assertThrows(IllegalArgumentException.class, () -> downtimeService.createEvent(createReq, request));
    }

    @Test
    @DisplayName("Record downtime throws when production order is closed")
    void createEvent_ThrowsWhenOrderClosed() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(closedOrder.getId())).thenReturn(Optional.of(closedOrder));

        DowntimeEventCreateRequest createReq = new DowntimeEventCreateRequest();
        createReq.setProductionOrderId(closedOrder.getId());
        createReq.setDowntimeCategoryId(categoryId);
        createReq.setStartTime(LocalDateTime.of(2026, 11, 26, 9, 0));
        createReq.setEndTime(LocalDateTime.of(2026, 11, 26, 9, 30));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                downtimeService.createEvent(createReq, request));
        assertTrue(ex.getMessage().contains("closed production order"));
    }

    @Test
    @DisplayName("Record downtime throws when category is inactive")
    void createEvent_ThrowsWhenCategoryInactive() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));

        ProductionDowntimeCategory inactive = new ProductionDowntimeCategory();
        inactive.setId(UUID.randomUUID());
        inactive.setCategoryName("Deactivated Category");
        inactive.setIsActive(false);

        when(categoryRepository.findById(inactive.getId())).thenReturn(Optional.of(inactive));

        DowntimeEventCreateRequest createReq = new DowntimeEventCreateRequest();
        createReq.setProductionOrderId(orderId);
        createReq.setDowntimeCategoryId(inactive.getId());
        createReq.setStartTime(LocalDateTime.of(2026, 11, 26, 9, 0));
        createReq.setEndTime(LocalDateTime.of(2026, 11, 26, 9, 30));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                downtimeService.createEvent(createReq, request));
        assertTrue(ex.getMessage().contains("inactive downtime category"));
    }

    @Test
    @DisplayName("Update downtime incident recalculates duration and updates equipment details")
    void updateEvent_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);

        UUID eventId = UUID.randomUUID();
        ProductionDowntimeEvent existing = new ProductionDowntimeEvent();
        existing.setId(eventId);
        existing.setEventNumber("DT-2026-0001");
        existing.setProductionOrder(activeOrder);
        existing.setDowntimeCategory(equipmentCategory);
        existing.setStartTime(LocalDateTime.of(2026, 11, 26, 9, 0));
        existing.setEndTime(LocalDateTime.of(2026, 11, 26, 9, 20));
        existing.recalculateDuration();

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(existing));
        when(eventRepository.save(any(ProductionDowntimeEvent.class))).thenAnswer(invocation -> {
            ProductionDowntimeEvent e = invocation.getArgument(0);
            e.recalculateDuration();
            return e;
        });

        // Extend duration to 09:45 (45 minutes)
        DowntimeEventUpdateRequest updateReq = new DowntimeEventUpdateRequest();
        updateReq.setEndTime(LocalDateTime.of(2026, 11, 26, 9, 45));
        updateReq.setEquipmentAffected("Plucker #2");
        updateReq.setActionTaken("Replaced drive belt");

        DowntimeEventResponse response = downtimeService.updateEvent(eventId, updateReq, request);

        assertNotNull(response);
        assertEquals(45, response.getDurationMinutes());
        assertEquals("Plucker #2", response.getEquipmentAffected());
        assertEquals("Replaced drive belt", response.getActionTaken());

        verify(auditLogRepository, times(1)).save(any(ProductionAuditLog.class));
    }

    @Test
    @DisplayName("Delete downtime incident successfully and rejects deletion on closed order")
    void deleteEvent_Behavior() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);

        UUID eventId = UUID.randomUUID();
        ProductionDowntimeEvent event = new ProductionDowntimeEvent();
        event.setId(eventId);
        event.setEventNumber("DT-2026-0001");
        event.setProductionOrder(activeOrder);

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(event));

        downtimeService.deleteEvent(eventId, request);
        verify(eventRepository, times(1)).delete(event);
        verify(auditLogRepository, times(1)).save(any(ProductionAuditLog.class));

        // When order is closed
        ProductionDowntimeEvent closedEvent = new ProductionDowntimeEvent();
        closedEvent.setId(UUID.randomUUID());
        closedEvent.setProductionOrder(closedOrder);
        when(eventRepository.findById(closedEvent.getId())).thenReturn(Optional.of(closedEvent));

        assertThrows(IllegalStateException.class, () -> downtimeService.deleteEvent(closedEvent.getId(), request));
    }

    @Test
    @DisplayName("Get order downtime summary aggregates total duration and category percentage breakdown")
    void getOrderDowntimeSummary_CalculatesAggregatesAndBreakdown() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));

        // Event 1: Equipment Breakdown (30 mins)
        ProductionDowntimeEvent e1 = new ProductionDowntimeEvent();
        e1.setId(UUID.randomUUID());
        e1.setEventNumber("DT-2026-0001");
        e1.setProductionOrder(activeOrder);
        e1.setDowntimeCategory(equipmentCategory);
        e1.setStartTime(LocalDateTime.of(2026, 11, 26, 8, 30));
        e1.setEndTime(LocalDateTime.of(2026, 11, 26, 9, 0));
        e1.setDurationMinutes(30);

        // Event 2: Equipment Breakdown (15 mins) -> Total Equipment = 45 mins
        ProductionDowntimeEvent e2 = new ProductionDowntimeEvent();
        e2.setId(UUID.randomUUID());
        e2.setEventNumber("DT-2026-0002");
        e2.setProductionOrder(activeOrder);
        e2.setDowntimeCategory(equipmentCategory);
        e2.setStartTime(LocalDateTime.of(2026, 11, 26, 10, 0));
        e2.setEndTime(LocalDateTime.of(2026, 11, 26, 10, 15));
        e2.setDurationMinutes(15);

        // Event 3: Electrical Interruption (15 mins) -> Total Electrical = 15 mins
        ProductionDowntimeEvent e3 = new ProductionDowntimeEvent();
        e3.setId(UUID.randomUUID());
        e3.setEventNumber("DT-2026-0003");
        e3.setProductionOrder(activeOrder);
        e3.setDowntimeCategory(electricalCategory);
        e3.setStartTime(LocalDateTime.of(2026, 11, 26, 13, 0));
        e3.setEndTime(LocalDateTime.of(2026, 11, 26, 13, 15));
        e3.setDurationMinutes(15);

        // Total downtime: 45 + 15 = 60 mins (1h)
        when(eventRepository.findByProductionOrderIdOrderByStartTimeAsc(orderId))
                .thenReturn(Arrays.asList(e1, e2, e3));

        OrderDowntimeSummaryResponse summary = downtimeService.getOrderDowntimeSummary(orderId, request);

        assertNotNull(summary);
        assertEquals(orderId, summary.getProductionOrderId());
        assertEquals("PROD-2026-0001", summary.getProductionOrderNumber());
        assertEquals(3, summary.getTotalDowntimeIncidents());
        assertEquals(60, summary.getTotalDowntimeMinutes());
        assertEquals("1h", summary.getTotalDowntimeFormatted());
        assertEquals(3, summary.getEvents().size());

        // Category Breakdown check
        assertEquals(2, summary.getCategoryBreakdown().size());

        // Category 1: Equipment Breakdown (45 mins = 75.00%)
        assertEquals("EQUIPMENT_BREAKDOWN", summary.getCategoryBreakdown().get(0).getCategoryCode());
        assertEquals(2, summary.getCategoryBreakdown().get(0).getIncidentCount());
        assertEquals(45, summary.getCategoryBreakdown().get(0).getTotalMinutes());
        assertEquals(new BigDecimal("75.00"), summary.getCategoryBreakdown().get(0).getPercentageOfTotalDowntime());

        // Category 2: Electrical Interruption (15 mins = 25.00%)
        assertEquals("ELECTRICAL_INTERRUPTION", summary.getCategoryBreakdown().get(1).getCategoryCode());
        assertEquals(1, summary.getCategoryBreakdown().get(1).getIncidentCount());
        assertEquals(15, summary.getCategoryBreakdown().get(1).getTotalMinutes());
        assertEquals(new BigDecimal("25.00"), summary.getCategoryBreakdown().get(1).getPercentageOfTotalDowntime());
    }

    @Test
    @DisplayName("Create category and reject duplicate category code")
    void createCategory_Behavior() {
        HttpServletRequest request = mock(HttpServletRequest.class);

        when(categoryRepository.findByCategoryCode("NEW_CATEGORY")).thenReturn(Optional.empty());
        when(categoryRepository.save(any(ProductionDowntimeCategory.class))).thenAnswer(invocation -> {
            ProductionDowntimeCategory c = invocation.getArgument(0);
            c.setId(UUID.randomUUID());
            return c;
        });

        DowntimeCategoryCreateRequest createReq = new DowntimeCategoryCreateRequest();
        createReq.setCategoryCode("new_category");
        createReq.setCategoryName("New Category");
        createReq.setDescription("Description");
        createReq.setDisplayOrder(9);

        DowntimeCategoryResponse response = downtimeService.createCategory(createReq, request);
        assertNotNull(response);
        assertEquals("NEW_CATEGORY", response.getCategoryCode());

        // Duplicate rejection
        when(categoryRepository.findByCategoryCode("EQUIPMENT_BREAKDOWN")).thenReturn(Optional.of(equipmentCategory));
        DowntimeCategoryCreateRequest dupReq = new DowntimeCategoryCreateRequest();
        dupReq.setCategoryCode("equipment_breakdown");
        dupReq.setCategoryName("Equipment Breakdown");

        assertThrows(IllegalArgumentException.class, () -> downtimeService.createCategory(dupReq, request));
    }
}
