package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleAssignmentRequest;
import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleRosterResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleStationSpecDto;
import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleUpdateRequest;
import com.mstiniofoodplant.mstone.enums.Gender;
import com.mstiniofoodplant.mstone.enums.ProductionArea;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.enums.ProductionScheduleStation;
import com.mstiniofoodplant.mstone.enums.ProductionScheduleStatus;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.ProductionAuditLog;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.model.ProductionSchedule;
import com.mstiniofoodplant.mstone.model.ProductionScheduleAssignment;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.ProductionAuditLogRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderRepository;
import com.mstiniofoodplant.mstone.repository.ProductionScheduleAssignmentRepository;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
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
    private ProductionScheduleAssignmentRepository assignmentRepository;

    @Mock
    private CurrentUserResolver currentUserResolver;

    @InjectMocks
    private ProductionScheduleService scheduleService;

    private Employees supervisor;
    private Employees receivingLeader;
    private Employees dirtyQa;
    private Employees cleanQa;
    private UUID supervisorId;
    private UUID receivingLeaderId;
    private UUID dirtyQaId;
    private UUID cleanQaId;

    @BeforeEach
    void setUp() {
        supervisorId = UUID.randomUUID();
        supervisor = new Employees();
        supervisor.setId(supervisorId);
        supervisor.setFirstName("Pedro");
        supervisor.setLastName("Supervisor");

        receivingLeaderId = UUID.randomUUID();
        receivingLeader = new Employees();
        receivingLeader.setId(receivingLeaderId);
        receivingLeader.setFirstName("Juan");
        receivingLeader.setLastName("ReceivingLeader");

        dirtyQaId = UUID.randomUUID();
        dirtyQa = new Employees();
        dirtyQa.setId(dirtyQaId);
        dirtyQa.setFirstName("Maria");
        dirtyQa.setLastName("DirtyQA");

        cleanQaId = UUID.randomUUID();
        cleanQa = new Employees();
        cleanQa.setId(cleanQaId);
        cleanQa.setFirstName("Ana");
        cleanQa.setLastName("CleanQA");
    }

    @Test
    @DisplayName("Create schedule successfully with receiving leader, dirty QA, and clean QA")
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
        createReq.setReceivingLeaderId(receivingLeaderId);
        createReq.setDirtyQaId(dirtyQaId);
        createReq.setCleanQaId(cleanQaId);
        createReq.setRemarks("Standard 8-hour shift");

        when(employeesRepository.findById(supervisorId)).thenReturn(Optional.of(supervisor));
        when(employeesRepository.findById(receivingLeaderId)).thenReturn(Optional.of(receivingLeader));
        when(employeesRepository.findById(dirtyQaId)).thenReturn(Optional.of(dirtyQa));
        when(employeesRepository.findById(cleanQaId)).thenReturn(Optional.of(cleanQa));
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
        assertEquals(receivingLeaderId, response.getReceivingLeaderId());
        assertEquals("Juan ReceivingLeader", response.getReceivingLeaderName());
        assertEquals(dirtyQaId, response.getDirtyQaId());
        assertEquals("Maria DirtyQA", response.getDirtyQaName());
        assertEquals(cleanQaId, response.getCleanQaId());
        assertEquals("Ana CleanQA", response.getCleanQaName());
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
    @DisplayName("Update schedule successfully including personnel assignments")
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
        when(employeesRepository.findById(receivingLeaderId)).thenReturn(Optional.of(receivingLeader));
        when(employeesRepository.findById(dirtyQaId)).thenReturn(Optional.of(dirtyQa));
        when(employeesRepository.findById(cleanQaId)).thenReturn(Optional.of(cleanQa));
        when(scheduleRepository.save(any(ProductionSchedule.class))).thenAnswer(i -> i.getArgument(0));

        ProductionScheduleUpdateRequest updateReq = new ProductionScheduleUpdateRequest();
        updateReq.setTargetHeads(14000);
        updateReq.setReceivingLeaderId(receivingLeaderId);
        updateReq.setDirtyQaId(dirtyQaId);
        updateReq.setCleanQaId(cleanQaId);
        updateReq.setRemarks("Updated quota");

        ProductionScheduleResponse response = scheduleService.updateSchedule(scheduleId, updateReq, request);

        assertEquals(14000, response.getTargetHeads());
        assertEquals(receivingLeaderId, response.getReceivingLeaderId());
        assertEquals(dirtyQaId, response.getDirtyQaId());
        assertEquals(cleanQaId, response.getCleanQaId());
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
        schedule.setReceivingLeader(receivingLeader);
        schedule.setSupervisor(supervisor);
        schedule.setDirtyQa(dirtyQa);
        schedule.setCleanQa(cleanQa);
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
        assertEquals(ProductionScheduleStatus.SCHEDULED, schedule.getStatus());
        assertEquals(ProductionScheduleStatus.SCHEDULED, response.getStatus());
        assertTrue(response.isHasGeneratedOrder());
        assertNotNull(response.getGeneratedOrderId());
        assertEquals("PROD-2026-0001", response.getGeneratedOrderNumber());
        assertEquals(ProductionOrderStatus.SCHEDULED, response.getGeneratedOrderStatus());
        assertEquals(receivingLeaderId, response.getReceivingLeaderId());
        assertEquals(dirtyQaId, response.getDirtyQaId());
        assertEquals(cleanQaId, response.getCleanQaId());
        verify(orderRepository).save(any(ProductionOrder.class));
        verify(auditLogRepository).save(any(ProductionAuditLog.class));
    }

    @Test
    @DisplayName("Schedule status derives from linked production order status (CLOSED -> COMPLETED)")
    void getSchedules_DerivesStatusFromLinkedOrder() {
        HttpServletRequest request = mock(HttpServletRequest.class);

        UUID closedSchedId = UUID.randomUUID();
        ProductionSchedule closedSched = new ProductionSchedule();
        closedSched.setId(closedSchedId);
        closedSched.setScheduleNumber("SCH-2026-0001");
        closedSched.setStatus(ProductionScheduleStatus.IN_PROGRESS); // stale DB status before sync

        ProductionOrder closedOrder = new ProductionOrder();
        closedOrder.setId(UUID.randomUUID());
        closedOrder.setOrderNumber("PROD-2026-0001");
        closedOrder.setStatus(ProductionOrderStatus.CLOSED);

        UUID activeSchedId = UUID.randomUUID();
        ProductionSchedule activeSched = new ProductionSchedule();
        activeSched.setId(activeSchedId);
        activeSched.setScheduleNumber("SCH-2026-0002");
        activeSched.setStatus(ProductionScheduleStatus.SCHEDULED);

        ProductionOrder validatedOrder = new ProductionOrder();
        validatedOrder.setId(UUID.randomUUID());
        validatedOrder.setOrderNumber("PROD-2026-0002");
        validatedOrder.setStatus(ProductionOrderStatus.VALIDATED);

        when(scheduleRepository.findFiltered(null, null, null, null, null, null, null))
                .thenReturn(List.of(closedSched, activeSched));
        when(orderRepository.findByScheduleId(closedSchedId)).thenReturn(List.of(closedOrder));
        when(orderRepository.findByScheduleId(activeSchedId)).thenReturn(List.of(validatedOrder));

        List<ProductionScheduleResponse> all = scheduleService.getSchedules(null, null, null, null, null, null, null, request);
        assertEquals(2, all.size());
        assertEquals(ProductionScheduleStatus.COMPLETED, all.get(0).getStatus());
        assertEquals(ProductionOrderStatus.CLOSED, all.get(0).getGeneratedOrderStatus());
        assertTrue(all.get(0).isHasGeneratedOrder());
        assertEquals(ProductionScheduleStatus.IN_PROGRESS, all.get(1).getStatus());
        assertEquals(ProductionOrderStatus.VALIDATED, all.get(1).getGeneratedOrderStatus());

        List<ProductionScheduleResponse> completedOnly = scheduleService.getSchedules(
                ProductionScheduleStatus.COMPLETED, null, null, null, null, null, null, request);
        assertEquals(1, completedOnly.size());
        assertEquals(closedSchedId, completedOnly.get(0).getId());
    }

    @Test
    @DisplayName("Cancel schedule fails if production order was already generated")
    void cancelSchedule_FailsWhenOrderAlreadyGenerated() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        UUID scheduleId = UUID.randomUUID();

        ProductionSchedule schedule = new ProductionSchedule();
        schedule.setId(scheduleId);
        schedule.setScheduleNumber("SCH-2026-0003");
        schedule.setStatus(ProductionScheduleStatus.SCHEDULED);

        ProductionOrder existingOrder = new ProductionOrder();
        existingOrder.setId(UUID.randomUUID());
        existingOrder.setOrderNumber("PROD-2026-0003");
        existingOrder.setStatus(ProductionOrderStatus.SCHEDULED);

        when(scheduleRepository.findById(scheduleId)).thenReturn(Optional.of(schedule));
        when(orderRepository.findByScheduleId(scheduleId)).thenReturn(List.of(existingOrder));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> scheduleService.cancelSchedule(scheduleId, "No longer needed", request));
        assertTrue(ex.getMessage().contains("already has a generated production order"));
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

    private Employees makeEmployee(String first, String last, Gender gender) {
        Employees emp = new Employees();
        emp.setId(UUID.randomUUID());
        emp.setEmployeeNumber("EMP-" + emp.getId().toString().substring(0, 6));
        emp.setFirstName(first);
        emp.setLastName(last);
        emp.setGender(gender);
        return emp;
    }

    @Test
    @DisplayName("Station specifications match exact Dirty Area (40) and Clean Area (19) staffing rules")
    void getStationSpecifications_MatchesExactHeadcountsAndGenderRules() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        List<ProductionScheduleStationSpecDto> specs = scheduleService.getStationSpecifications(request);

        assertEquals(30, specs.size());
        long dirtyStationCount = specs.stream().filter(s -> s.getArea() == ProductionArea.DIRTY_AREA).count();
        long cleanStationCount = specs.stream().filter(s -> s.getArea() == ProductionArea.CLEAN_AREA).count();
        int dirtyTotal = specs.stream().filter(s -> s.getArea() == ProductionArea.DIRTY_AREA)
                .mapToInt(ProductionScheduleStationSpecDto::getRequiredCount).sum();
        int cleanTotal = specs.stream().filter(s -> s.getArea() == ProductionArea.CLEAN_AREA)
                .mapToInt(ProductionScheduleStationSpecDto::getRequiredCount).sum();

        assertEquals(22, dirtyStationCount);
        assertEquals(8, cleanStationCount);
        assertEquals(40, dirtyTotal);
        assertEquals(19, cleanTotal);
        assertEquals(59, ProductionScheduleStation.totalRequiredAll());

        ProductionScheduleStationSpecDto blanching = specs.stream()
                .filter(s -> s.getStation() == ProductionScheduleStation.BLANCHING)
                .findFirst()
                .orElseThrow();
        assertEquals(3, blanching.getRequiredCount());
        assertEquals(1, blanching.getMinMale());
        assertEquals(0, blanching.getMinFemale());
        assertEquals("AT_LEAST_1_MALE", blanching.getGenderRequirement());
    }

    @Test
    @DisplayName("Create schedule with valid Dirty & Clean Area assignments succeeds")
    void createSchedule_WithValidAreaAssignments_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(supervisor);

        Employees male1 = makeEmployee("Mario", "One", Gender.MALE);
        Employees male2 = makeEmployee("Mario", "Two", Gender.MALE);
        Employees female1 = makeEmployee("Anna", "One", Gender.FEMALE);
        Employees female2 = makeEmployee("Anna", "Two", Gender.FEMALE);
        Employees female3 = makeEmployee("Anna", "Three", Gender.FEMALE);

        when(employeesRepository.findById(male1.getId())).thenReturn(Optional.of(male1));
        when(employeesRepository.findById(male2.getId())).thenReturn(Optional.of(male2));
        when(employeesRepository.findById(female1.getId())).thenReturn(Optional.of(female1));
        when(employeesRepository.findById(female2.getId())).thenReturn(Optional.of(female2));
        when(employeesRepository.findById(female3.getId())).thenReturn(Optional.of(female3));
        when(scheduleRepository.findTopScheduleNumbersByPrefix("SCH-2026-")).thenReturn(Collections.emptyList());
        when(scheduleRepository.findByScheduleNumber("SCH-2026-0001")).thenReturn(Optional.empty());
        when(scheduleRepository.save(any(ProductionSchedule.class))).thenAnswer(i -> {
            ProductionSchedule s = i.getArgument(0);
            s.setId(UUID.randomUUID());
            return s;
        });
        when(assignmentRepository.saveAll(anyList())).thenAnswer(i -> {
            List<ProductionScheduleAssignment> list = i.getArgument(0);
            list.forEach(a -> a.setId(UUID.randomUUID()));
            return list;
        });

        ProductionScheduleCreateRequest createReq = new ProductionScheduleCreateRequest();
        createReq.setProductionDate(LocalDate.of(2026, 12, 15));
        createReq.setTargetHeads(10000);
        createReq.setAssignments(List.of(
                new ProductionScheduleAssignmentRequest(ProductionScheduleStation.RECEIVING_HANGING, male1.getId()),
                new ProductionScheduleAssignmentRequest(ProductionScheduleStation.BLANCHING, male2.getId()),
                new ProductionScheduleAssignmentRequest(ProductionScheduleStation.BLANCHING, female1.getId()),
                new ProductionScheduleAssignmentRequest(ProductionScheduleStation.BLANCHING, female2.getId()),
                new ProductionScheduleAssignmentRequest(ProductionScheduleStation.SORTING_WEIGHING, female3.getId())
        ));

        ProductionScheduleResponse response = scheduleService.createSchedule(createReq, request);

        assertNotNull(response);
        assertEquals(5, response.getAssignments().size());
        assertEquals(4, response.getStaffingSummary().getDirtyAreaAssigned());
        assertEquals(40, response.getStaffingSummary().getDirtyAreaRequired());
        assertEquals(1, response.getStaffingSummary().getCleanAreaAssigned());
        assertEquals(19, response.getStaffingSummary().getCleanAreaRequired());
        assertFalse(response.getStaffingSummary().isFullyStaffed());
    }

    @Test
    @DisplayName("Reject female or unset-gender employee on male-only station")
    void replaceAssignments_RejectsWrongGenderOnMaleOnlyStation() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        UUID scheduleId = UUID.randomUUID();
        ProductionSchedule schedule = new ProductionSchedule();
        schedule.setId(scheduleId);
        schedule.setScheduleNumber("SCH-2026-0001");
        schedule.setStatus(ProductionScheduleStatus.SCHEDULED);

        Employees female = makeEmployee("Rosa", "Cruz", Gender.FEMALE);
        when(scheduleRepository.findById(scheduleId)).thenReturn(Optional.of(schedule));
        when(employeesRepository.findById(female.getId())).thenReturn(Optional.of(female));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                scheduleService.replaceScheduleAssignments(
                        scheduleId,
                        List.of(new ProductionScheduleAssignmentRequest(ProductionScheduleStation.RECEIVING_HANGING, female.getId())),
                        request));
        assertTrue(ex.getMessage().contains("requires MALE employees only"));
    }

    @Test
    @DisplayName("Reject male employee on female-only station")
    void replaceAssignments_RejectsWrongGenderOnFemaleOnlyStation() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        UUID scheduleId = UUID.randomUUID();
        ProductionSchedule schedule = new ProductionSchedule();
        schedule.setId(scheduleId);
        schedule.setScheduleNumber("SCH-2026-0001");
        schedule.setStatus(ProductionScheduleStatus.SCHEDULED);

        Employees male = makeEmployee("Jose", "Cruz", Gender.MALE);
        when(scheduleRepository.findById(scheduleId)).thenReturn(Optional.of(schedule));
        when(employeesRepository.findById(male.getId())).thenReturn(Optional.of(male));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                scheduleService.replaceScheduleAssignments(
                        scheduleId,
                        List.of(new ProductionScheduleAssignmentRequest(ProductionScheduleStation.VENT_OPENING, male.getId())),
                        request));
        assertTrue(ex.getMessage().contains("requires FEMALE employees only"));
    }

    @Test
    @DisplayName("Blanching rejects 3 females (requires at least 1 male)")
    void replaceAssignments_BlanchingRequiresAtLeastOneMale() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        UUID scheduleId = UUID.randomUUID();
        ProductionSchedule schedule = new ProductionSchedule();
        schedule.setId(scheduleId);
        schedule.setScheduleNumber("SCH-2026-0001");
        schedule.setStatus(ProductionScheduleStatus.SCHEDULED);

        Employees f1 = makeEmployee("F1", "Test", Gender.FEMALE);
        Employees f2 = makeEmployee("F2", "Test", Gender.FEMALE);
        Employees f3 = makeEmployee("F3", "Test", Gender.FEMALE);

        when(scheduleRepository.findById(scheduleId)).thenReturn(Optional.of(schedule));
        when(employeesRepository.findById(f1.getId())).thenReturn(Optional.of(f1));
        when(employeesRepository.findById(f2.getId())).thenReturn(Optional.of(f2));
        when(employeesRepository.findById(f3.getId())).thenReturn(Optional.of(f3));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                scheduleService.replaceScheduleAssignments(
                        scheduleId,
                        List.of(
                                new ProductionScheduleAssignmentRequest(ProductionScheduleStation.BLANCHING, f1.getId()),
                                new ProductionScheduleAssignmentRequest(ProductionScheduleStation.BLANCHING, f2.getId()),
                                new ProductionScheduleAssignmentRequest(ProductionScheduleStation.BLANCHING, f3.getId())),
                        request));
        assertTrue(ex.getMessage().contains("requires at least 1 MALE employee"));
    }

    @Test
    @DisplayName("Reject exceeding station capacity and duplicate employee across stations")
    void replaceAssignments_RejectsOverflowAndDuplicateEmployee() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        UUID scheduleId = UUID.randomUUID();
        ProductionSchedule schedule = new ProductionSchedule();
        schedule.setId(scheduleId);
        schedule.setScheduleNumber("SCH-2026-0001");
        schedule.setStatus(ProductionScheduleStatus.SCHEDULED);

        Employees m1 = makeEmployee("M1", "Test", Gender.MALE);
        Employees m2 = makeEmployee("M2", "Test", Gender.MALE);

        when(scheduleRepository.findById(scheduleId)).thenReturn(Optional.of(schedule));
        when(employeesRepository.findById(m1.getId())).thenReturn(Optional.of(m1));
        when(employeesRepository.findById(m2.getId())).thenReturn(Optional.of(m2));

        // Exceeds Slitting capacity (1)
        IllegalArgumentException capEx = assertThrows(IllegalArgumentException.class, () ->
                scheduleService.replaceScheduleAssignments(
                        scheduleId,
                        List.of(
                                new ProductionScheduleAssignmentRequest(ProductionScheduleStation.SLITTING, m1.getId()),
                                new ProductionScheduleAssignmentRequest(ProductionScheduleStation.SLITTING, m2.getId())),
                        request));
        assertTrue(capEx.getMessage().contains("allows at most 1"));

        // Duplicate employee in two stations
        IllegalArgumentException dupEx = assertThrows(IllegalArgumentException.class, () ->
                scheduleService.replaceScheduleAssignments(
                        scheduleId,
                        List.of(
                                new ProductionScheduleAssignmentRequest(ProductionScheduleStation.SLITTING, m1.getId()),
                                new ProductionScheduleAssignmentRequest(ProductionScheduleStation.BLOOD_COLLECTOR, m1.getId())),
                        request));
        assertTrue(dupEx.getMessage().contains("cannot be assigned to multiple stations"));
    }

    @Test
    @DisplayName("Add and remove single assignment returns grouped Dirty/Clean Area roster")
    void addAndRemoveAssignment_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        UUID scheduleId = UUID.randomUUID();
        ProductionSchedule schedule = new ProductionSchedule();
        schedule.setId(scheduleId);
        schedule.setScheduleNumber("SCH-2026-0001");
        schedule.setStatus(ProductionScheduleStatus.SCHEDULED);

        Employees male = makeEmployee("Pedro", "Ice", Gender.MALE);
        UUID assignmentId = UUID.randomUUID();

        when(scheduleRepository.findById(scheduleId)).thenReturn(Optional.of(schedule));
        when(employeesRepository.findById(male.getId())).thenReturn(Optional.of(male));
        when(assignmentRepository.findByScheduleIdOrderByAreaAscStationAscCreatedAtAsc(scheduleId))
                .thenReturn(Collections.emptyList());
        when(assignmentRepository.save(any(ProductionScheduleAssignment.class))).thenAnswer(i -> {
            ProductionScheduleAssignment a = i.getArgument(0);
            a.setId(assignmentId);
            return a;
        });

        ProductionScheduleRosterResponse afterAdd = scheduleService.addScheduleAssignment(
                scheduleId,
                new ProductionScheduleAssignmentRequest(ProductionScheduleStation.ICE_MAN, male.getId()),
                request);

        assertEquals(22, afterAdd.getDirtyArea().size());
        assertEquals(8, afterAdd.getCleanArea().size());
        assertEquals(1, afterAdd.getStaffingSummary().getCleanAreaAssigned());
        assertEquals(0, afterAdd.getStaffingSummary().getDirtyAreaAssigned());

        ProductionScheduleAssignment savedEntity = new ProductionScheduleAssignment(schedule, ProductionScheduleStation.ICE_MAN, male);
        savedEntity.setId(assignmentId);
        when(assignmentRepository.findByIdAndScheduleId(assignmentId, scheduleId)).thenReturn(Optional.of(savedEntity));

        ProductionScheduleRosterResponse afterRemove = scheduleService.removeScheduleAssignment(scheduleId, assignmentId, request);
        assertEquals(0, afterRemove.getStaffingSummary().getCleanAreaAssigned());
        verify(assignmentRepository).delete(savedEntity);
    }
}
