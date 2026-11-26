package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleUpdateRequest;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.enums.ProductionScheduleStatus;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.ProductionAuditLog;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.model.ProductionSchedule;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.ProductionAuditLogRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderRepository;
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
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductionScheduleServiceTest {

    @Mock
    private ProductionScheduleRepository scheduleRepository;

    @Mock
    private ProductionOrderRepository orderRepository;

    @Mock
    private ProductionAuditLogRepository auditLogRepository;

    @Mock
    private EmployeesRepository employeesRepository;

    @Mock
    private CurrentUserResolver currentUserResolver;

    @InjectMocks
    private ProductionScheduleService scheduleService;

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
    @DisplayName("Create schedule successfully by supervisor")
    void createSchedule_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(supervisor);

        ProductionScheduleCreateRequest createReq = new ProductionScheduleCreateRequest();
        createReq.setProductionDate(LocalDate.of(2026, 11, 26));
        createReq.setTargetHeads(12000);
        createReq.setPlannedStart(LocalTime.of(7, 0));
        createReq.setPlannedEnd(LocalTime.of(15, 0));
        createReq.setProductionLine("Line 1");
        createReq.setSupervisorId(supervisorId);
        createReq.setLineLeaderId(lineLeaderId);
        createReq.setRemarks("Standard 8-hour shift");

        when(employeesRepository.findById(supervisorId)).thenReturn(Optional.of(supervisor));
        when(employeesRepository.findById(lineLeaderId)).thenReturn(Optional.of(lineLeader));
        when(scheduleRepository.findTopScheduleNumbersByPrefix("SCH-2026-")).thenReturn(Collections.emptyList());
        when(scheduleRepository.findByScheduleNumber("SCH-2026-0001")).thenReturn(Optional.empty());

        when(scheduleRepository.save(any(ProductionSchedule.class))).thenAnswer(i -> {
            ProductionSchedule s = i.getArgument(0);
            s.setId(UUID.randomUUID());
            return s;
        });

        ProductionScheduleResponse response = scheduleService.createSchedule(createReq, request);

        assertNotNull(response);
        assertEquals("SCH-2026-0001", response.getScheduleNumber());
        assertEquals(12000, response.getTargetHeads());
        assertEquals("Line 1", response.getProductionLine());
        assertEquals(ProductionScheduleStatus.SCHEDULED, response.getStatus());
        verify(auditLogRepository).save(any(ProductionAuditLog.class));
    }

    @Test
    @DisplayName("Create schedule access denied for unauthorized employee")
    void createSchedule_AccessDenied() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        doThrow(new AccessDeniedException("Access denied")).when(currentUserResolver)
                .requireProductionScheduleAccess(eq(request), any());

        ProductionScheduleCreateRequest createReq = new ProductionScheduleCreateRequest();
        createReq.setProductionDate(LocalDate.now());
        createReq.setTargetHeads(5000);

        assertThrows(AccessDeniedException.class, () -> scheduleService.createSchedule(createReq, request));
    }

    @Test
    @DisplayName("Update schedule successfully")
    void updateSchedule_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        UUID scheduleId = UUID.randomUUID();

        ProductionSchedule schedule = new ProductionSchedule();
        schedule.setId(scheduleId);
        schedule.setScheduleNumber("SCH-2026-0001");
        schedule.setProductionDate(LocalDate.of(2026, 11, 26));
        schedule.setTargetHeads(10000);
        schedule.setStatus(ProductionScheduleStatus.SCHEDULED);

        when(scheduleRepository.findById(scheduleId)).thenReturn(Optional.of(schedule));
        when(scheduleRepository.save(any(ProductionSchedule.class))).thenAnswer(i -> i.getArgument(0));

        ProductionScheduleUpdateRequest updateReq = new ProductionScheduleUpdateRequest();
        updateReq.setTargetHeads(14000);
        updateReq.setRemarks("Updated quota");

        ProductionScheduleResponse response = scheduleService.updateSchedule(scheduleId, updateReq, request);

        assertEquals(14000, response.getTargetHeads());
        assertEquals("Updated quota", response.getRemarks());
        verify(auditLogRepository).save(any(ProductionAuditLog.class));
    }

    @Test
    @DisplayName("Cancel schedule successfully")
    void cancelSchedule_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        UUID scheduleId = UUID.randomUUID();

        ProductionSchedule schedule = new ProductionSchedule();
        schedule.setId(scheduleId);
        schedule.setScheduleNumber("SCH-2026-0001");
        schedule.setStatus(ProductionScheduleStatus.SCHEDULED);

        when(scheduleRepository.findById(scheduleId)).thenReturn(Optional.of(schedule));
        when(scheduleRepository.save(any(ProductionSchedule.class))).thenAnswer(i -> i.getArgument(0));

        ProductionScheduleResponse response = scheduleService.cancelSchedule(scheduleId, "Truck delivery cancelled", request);

        assertEquals(ProductionScheduleStatus.CANCELLED, response.getStatus());
        assertTrue(response.getRemarks().contains("Truck delivery cancelled"));
    }

    @Test
    @DisplayName("Generate daily production order from schedule successfully")
    void generateProductionOrderFromSchedule_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        UUID scheduleId = UUID.randomUUID();

        ProductionSchedule schedule = new ProductionSchedule();
        schedule.setId(scheduleId);
        schedule.setScheduleNumber("SCH-2026-0001");
        schedule.setProductionDate(LocalDate.of(2026, 11, 26));
        schedule.setTargetHeads(12000);
        schedule.setProductionLine("Line 1");
        schedule.setLineLeader(lineLeader);
        schedule.setSupervisor(supervisor);
        schedule.setStatus(ProductionScheduleStatus.SCHEDULED);

        when(scheduleRepository.findById(scheduleId)).thenReturn(Optional.of(schedule));
        when(orderRepository.findByScheduleId(scheduleId)).thenReturn(Collections.emptyList());
        when(orderRepository.findTopOrderNumbersByPrefix("PROD-2026-")).thenReturn(Collections.emptyList());
        when(orderRepository.findByOrderNumber("PROD-2026-0001")).thenReturn(Optional.empty());

        when(orderRepository.save(any(ProductionOrder.class))).thenAnswer(i -> {
            ProductionOrder o = i.getArgument(0);
            o.setId(UUID.randomUUID());
            return o;
        });

        ProductionScheduleResponse response = scheduleService.generateProductionOrderFromSchedule(scheduleId, request);

        assertNotNull(response);
        assertEquals(ProductionScheduleStatus.IN_PROGRESS, schedule.getStatus());
        verify(orderRepository).save(any(ProductionOrder.class));
        verify(auditLogRepository).save(any(ProductionAuditLog.class));
    }

    @Test
    @DisplayName("Generate order fails if order already exists for schedule")
    void generateProductionOrderFromSchedule_AlreadyExists() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        UUID scheduleId = UUID.randomUUID();

        ProductionSchedule schedule = new ProductionSchedule();
        schedule.setId(scheduleId);
        schedule.setStatus(ProductionScheduleStatus.SCHEDULED);

        ProductionOrder existingOrder = new ProductionOrder();
        existingOrder.setOrderNumber("PROD-2026-0001");

        when(scheduleRepository.findById(scheduleId)).thenReturn(Optional.of(schedule));
        when(orderRepository.findByScheduleId(scheduleId)).thenReturn(List.of(existingOrder));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> scheduleService.generateProductionOrderFromSchedule(scheduleId, request));
        assertTrue(ex.getMessage().contains("already exists"));
    }
}
