package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.PagedResponse;
import com.mstiniofoodplant.mstone.dto.gate.GateBatchSyncRequest;
import com.mstiniofoodplant.mstone.dto.gate.GateBatchSyncResponse;
import com.mstiniofoodplant.mstone.dto.gate.GateDailyEmployeeResponse;
import com.mstiniofoodplant.mstone.dto.gate.GateDailySummaryResponse;
import com.mstiniofoodplant.mstone.dto.gate.GateLogAdjustRequest;
import com.mstiniofoodplant.mstone.dto.gate.GateLogResponse;
import com.mstiniofoodplant.mstone.dto.gate.GateScanRequest;
import com.mstiniofoodplant.mstone.dto.gate.GateScanResultResponse;
import com.mstiniofoodplant.mstone.enums.AttendanceStatus;
import com.mstiniofoodplant.mstone.enums.GateBatchItemStatus;
import com.mstiniofoodplant.mstone.enums.GateDirection;
import com.mstiniofoodplant.mstone.enums.GateScanMode;
import com.mstiniofoodplant.mstone.enums.GmpCheckStatus;
import com.mstiniofoodplant.mstone.model.DailyAttendance;
import com.mstiniofoodplant.mstone.model.Department;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.GateLog;
import com.mstiniofoodplant.mstone.model.Users;
import com.mstiniofoodplant.mstone.repository.DailyAttendanceRepository;
import com.mstiniofoodplant.mstone.repository.EmployeeFaceEmbeddingRepository;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.GateLogRepository;
import com.mstiniofoodplant.mstone.repository.UsersRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GateServiceTest {

    @Mock
    private GateLogRepository gateLogRepository;

    @Mock
    private DailyAttendanceRepository dailyAttendanceRepository;

    @Mock
    private EmployeesRepository employeesRepository;

    @Mock
    private EmployeeFaceEmbeddingRepository employeeFaceEmbeddingRepository;

    @Mock
    private UsersRepository usersRepository;

    @Mock
    private CurrentUserResolver currentUserResolver;

    private HttpServletRequest mockRequest;
    private UUID guardUserId;
    private Users guardUser;
    private Employees employee;
    private Department department;

    private static final ZoneId ZONE = ZoneId.of("Asia/Manila");

    @BeforeEach
    void setUp() {
        mockRequest = mock(HttpServletRequest.class);
        guardUserId = UUID.randomUUID();
        guardUser = new Users();
        guardUser.setId(guardUserId);
        guardUser.setUsername("guard_main");
        guardUser.setFirstName("Ramon");
        guardUser.setLastName("Guard");

        department = new Department();
        department.setId(UUID.randomUUID());
        department.setDeptName("Processing");

        employee = new Employees();
        employee.setId(UUID.randomUUID());
        employee.setEmployeeNumber("EMP-001");
        employee.setFirstName("Juan");
        employee.setLastName("Dela Cruz");
        employee.setDepartment(department);
        employee.setRole("Production Staff");
        employee.setEmploymentStatus("ACTIVE");
        employee.setQrToken("MSTONE-PLANT001");
        employee.setGateQrToken("GATE-PREMISES001");
    }

    private GateService serviceAt(LocalDateTime fixedTime) {
        Clock fixedClock = Clock.fixed(fixedTime.atZone(ZONE).toInstant(), ZONE);
        return new GateService(
                gateLogRepository,
                dailyAttendanceRepository,
                employeesRepository,
                employeeFaceEmbeddingRepository,
                usersRepository,
                currentUserResolver,
                fixedClock
        );
    }

    private void stubGuardAuth() {
        when(currentUserResolver.resolveCurrentUserId(mockRequest)).thenReturn(guardUserId);
        when(usersRepository.findById(guardUserId)).thenReturn(Optional.of(guardUser));
    }

    @Test
    void recordScan_RejectsMissingEmployeeId() {
        GateService service = serviceAt(LocalDateTime.of(2026, 12, 17, 7, 30));
        stubGuardAuth();

        GateScanRequest req = new GateScanRequest();
        req.setEmployeeId(null);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.recordScan(req, mockRequest));
        assertTrue(ex.getMessage().contains("Employee ID is required"));
    }

    @Test
    void recordScan_AutoResolvesInThenOutAndEnforces60SecondCooldown() {
        LocalDateTime firstScan = LocalDateTime.of(2026, 12, 17, 7, 30, 0);
        GateService service1 = serviceAt(firstScan);
        stubGuardAuth();

        when(employeesRepository.findById(employee.getId())).thenReturn(Optional.of(employee));
        when(gateLogRepository.findFirstByEmployeeIdOrderByEventTimestampDesc(employee.getId()))
                .thenReturn(Optional.empty());
        when(gateLogRepository.save(any(GateLog.class))).thenAnswer(inv -> {
            GateLog log = inv.getArgument(0);
            log.setId(UUID.randomUUID());
            return log;
        });

        GateScanRequest inReq = new GateScanRequest();
        inReq.setEmployeeId(employee.getId());
        inReq.setMatchConfidence(0.8842);
        inReq.setLivenessScore(0.9712);

        GateScanResultResponse inRes = service1.recordScan(inReq, mockRequest);
        assertTrue(inRes.isRecorded());
        assertEquals(GateDirection.IN, inRes.getDirection());
        assertEquals(GateScanMode.AUTO, inRes.getModeUsed());
        assertEquals("FACE", inRes.getVerificationMethod());
        assertEquals(0.8842, inRes.getMatchConfidence(), 0.0001);
        assertEquals(0.9712, inRes.getLivenessScore(), 0.0001);

        // 30 seconds later (< 60s cooldown) -> blocked
        GateLog savedIn = new GateLog();
        savedIn.setId(inRes.getGateLogId());
        savedIn.setEmployee(employee);
        savedIn.setWorkDate(LocalDate.of(2026, 12, 17));
        savedIn.setDirection(GateDirection.IN);
        savedIn.setEventTimestamp(firstScan);

        GateService serviceTooSoon = serviceAt(firstScan.plusSeconds(30));
        when(gateLogRepository.findFirstByEmployeeIdOrderByEventTimestampDesc(employee.getId()))
                .thenReturn(Optional.of(savedIn));

        GateScanRequest blockedReq = new GateScanRequest();
        blockedReq.setEmployeeId(employee.getId());
        assertThrows(IllegalStateException.class, () -> serviceTooSoon.recordScan(blockedReq, mockRequest));

        // 65 seconds later (> 60s cooldown) -> auto resolves OUT
        GateService serviceOut = serviceAt(firstScan.plusSeconds(65));
        GateScanRequest outReq = new GateScanRequest();
        outReq.setEmployeeId(employee.getId());
        GateScanResultResponse outRes = serviceOut.recordScan(outReq, mockRequest);
        assertTrue(outRes.isRecorded());
        assertEquals(GateDirection.OUT, outRes.getDirection());
    }

    @Test
    void syncOfflineBatch_DeduplicatesByClientEventIdAndHandlesMixedResults() {
        LocalDateTime serverNow = LocalDateTime.of(2026, 12, 17, 8, 30, 0);
        GateService service = serviceAt(serverNow);
        stubGuardAuth();

        UUID dupId = UUID.randomUUID();
        UUID freshId = UUID.randomUUID();
        UUID missingEmployeeId = UUID.randomUUID();

        GateLog existingLog = new GateLog();
        existingLog.setId(UUID.randomUUID());
        existingLog.setClientEventId(dupId);
        existingLog.setEmployee(employee);
        existingLog.setDirection(GateDirection.IN);
        existingLog.setEventTimestamp(LocalDateTime.of(2026, 12, 17, 7, 45, 0));

        when(gateLogRepository.findByClientEventId(dupId)).thenReturn(Optional.of(existingLog));
        when(gateLogRepository.findByClientEventId(freshId)).thenReturn(Optional.empty());
        when(employeesRepository.findById(employee.getId())).thenReturn(Optional.of(employee));
        when(employeesRepository.findById(missingEmployeeId)).thenReturn(Optional.empty());
        when(gateLogRepository.findFirstByEmployeeIdAndEventTimestampBeforeOrderByEventTimestampDesc(any(), any()))
                .thenReturn(Optional.of(existingLog));
        when(gateLogRepository.save(any(GateLog.class))).thenAnswer(inv -> {
            GateLog l = inv.getArgument(0);
            l.setId(UUID.randomUUID());
            return l;
        });

        GateScanRequest dupScan = new GateScanRequest();
        dupScan.setClientEventId(dupId);
        dupScan.setEmployeeId(employee.getId());
        dupScan.setEventTimestamp(LocalDateTime.of(2026, 12, 17, 7, 45, 0));
        dupScan.setWasOffline(true);

        GateScanRequest freshOutScan = new GateScanRequest();
        freshOutScan.setClientEventId(freshId);
        freshOutScan.setEmployeeId(employee.getId());
        freshOutScan.setEventTimestamp(LocalDateTime.of(2026, 12, 17, 8, 15, 0));
        freshOutScan.setWasOffline(true);
        freshOutScan.setMatchConfidence(0.86);
        freshOutScan.setLivenessScore(0.94);

        GateScanRequest missingEmpScan = new GateScanRequest();
        missingEmpScan.setClientEventId(UUID.randomUUID());
        missingEmpScan.setEmployeeId(missingEmployeeId);
        missingEmpScan.setEventTimestamp(LocalDateTime.of(2026, 12, 17, 8, 20, 0));
        missingEmpScan.setWasOffline(true);

        GateBatchSyncRequest batch = new GateBatchSyncRequest();
        batch.setScans(List.of(freshOutScan, dupScan, missingEmpScan));

        GateBatchSyncResponse res = service.syncOfflineBatch(batch, mockRequest);
        assertEquals(3, res.getTotalReceived());
        assertEquals(1, res.getSavedCount());
        assertEquals(1, res.getDuplicateCount());
        assertEquals(1, res.getRejectedCount());
        assertTrue(res.getResults().stream().anyMatch(r -> r.getStatus() == GateBatchItemStatus.DUPLICATE_IGNORED));
        assertTrue(res.getResults().stream().anyMatch(r -> r.getStatus() == GateBatchItemStatus.SAVED));
        assertTrue(res.getResults().stream().anyMatch(r -> r.getStatus() == GateBatchItemStatus.REJECTED));
    }

    @Test
    void getDailyGateSummariesPaged_CrossChecksAgainstPlantGmpAttendance() {
        LocalDate date = LocalDate.of(2026, 12, 17);
        GateService service = serviceAt(LocalDateTime.of(2026, 12, 17, 17, 30));

        // Employee 1: Gate IN at 07:45, Plant Time In at 08:00 & Plant Time Out at 17:00, STILL INSIDE GATE!
        GateLog emp1In = new GateLog();
        emp1In.setId(UUID.randomUUID());
        emp1In.setEmployee(employee);
        emp1In.setWorkDate(date);
        emp1In.setDirection(GateDirection.IN);
        emp1In.setModeUsed(GateScanMode.AUTO);
        emp1In.setEventTimestamp(LocalDateTime.of(2026, 12, 17, 7, 45));
        emp1In.setWasOffline(true);

        DailyAttendance emp1Plant = new DailyAttendance();
        emp1Plant.setId(UUID.randomUUID());
        emp1Plant.setEmployee(employee);
        emp1Plant.setWorkDate(date);
        emp1Plant.setTimeIn(LocalDateTime.of(2026, 12, 17, 8, 0));
        emp1Plant.setTimeOut(LocalDateTime.of(2026, 12, 17, 17, 0));
        emp1Plant.setStatus(AttendanceStatus.COMPLETED);
        emp1Plant.setGmpStatus(GmpCheckStatus.PASSED);

        // Employee 2: Plant Time In at 08:05, NO Gate scan at all!
        Employees emp2 = new Employees();
        emp2.setId(UUID.randomUUID());
        emp2.setEmployeeNumber("EMP-002");
        emp2.setFirstName("Maria");
        emp2.setLastName("Santos");
        emp2.setDepartment(department);
        emp2.setRole("Line Leader");

        DailyAttendance emp2Plant = new DailyAttendance();
        emp2Plant.setId(UUID.randomUUID());
        emp2Plant.setEmployee(emp2);
        emp2Plant.setWorkDate(date);
        emp2Plant.setTimeIn(LocalDateTime.of(2026, 12, 17, 8, 5));
        emp2Plant.setStatus(AttendanceStatus.PRESENT);
        emp2Plant.setGmpStatus(GmpCheckStatus.FLAGGED);

        when(gateLogRepository.findByWorkDateBetweenOrderByEventTimestampAsc(date, date))
                .thenReturn(List.of(emp1In));
        when(dailyAttendanceRepository.findByWorkDateBetween(date, date))
                .thenReturn(List.of(emp1Plant, emp2Plant));

        PagedResponse<GateDailyEmployeeResponse> paged = service.getDailyGateSummariesPaged(
                date, null, null, null, null, null, null, 0, 50, "employeeNumber", "asc", mockRequest);

        assertEquals(2, paged.getTotalElements());
        GateDailyEmployeeResponse r1 = paged.getContent().get(0);
        assertEquals("EMP-001", r1.getEmployeeNumber());
        assertEquals("INSIDE", r1.getCurrentPremisesStatus());
        assertEquals(GateService.CROSS_CHECK_PLANT_OUT_STILL_INSIDE_GATE, r1.getCrossCheckStatus());
        assertTrue(r1.isHasOfflineScans());

        GateDailyEmployeeResponse r2 = paged.getContent().get(1);
        assertEquals("EMP-002", r2.getEmployeeNumber());
        assertEquals("NO_GATE_SCAN", r2.getCurrentPremisesStatus());
        assertEquals(GateService.CROSS_CHECK_PLANT_IN_NO_GATE_IN, r2.getCrossCheckStatus());

        // Verify KPI summary and CSV export include cross-check data
        when(gateLogRepository.findByWorkDateOrderByEventTimestampAsc(date)).thenReturn(List.of(emp1In));
        when(employeesRepository.countByEmploymentStatusIgnoreCase("ACTIVE")).thenReturn(10L);
        GateDailySummaryResponse summary = service.getDailySummary(date, mockRequest);
        assertEquals(1L, summary.getCurrentlyInsideCount());
        assertEquals(1L, summary.getOfflineSyncedCount());
        assertEquals(2L, summary.getCrossCheckMismatchCount());

        String csv = new String(
                service.exportGateCsv("daily", date, null, null, null, null, null, null, null, null, mockRequest),
                StandardCharsets.UTF_8);
        assertTrue(csv.contains("Plant Time In,Plant Time Out,Plant GMP Status,Cross-Check Status"));
        assertTrue(csv.contains("Plant Out — Still Inside Gate"));
        assertTrue(csv.contains("Plant Time In — Missing Gate Entry"));
    }

    @Test
    void adjustGateLog_UpdatesDirectionTimestampAndSavesAuditReason() {
        GateService service = serviceAt(LocalDateTime.of(2026, 12, 17, 18, 0));
        stubGuardAuth();

        UUID logId = UUID.randomUUID();
        GateLog existing = new GateLog();
        existing.setId(logId);
        existing.setEmployee(employee);
        existing.setWorkDate(LocalDate.of(2026, 12, 17));
        existing.setDirection(GateDirection.IN);
        existing.setEventTimestamp(LocalDateTime.of(2026, 12, 17, 17, 10));

        when(gateLogRepository.findById(logId)).thenReturn(Optional.of(existing));
        when(gateLogRepository.save(any(GateLog.class))).thenAnswer(inv -> inv.getArgument(0));

        GateLogAdjustRequest req = new GateLogAdjustRequest();
        req.setDirection(GateDirection.OUT);
        req.setAdjustmentReason("Guard accidentally selected Force IN instead of OUT");

        GateLogResponse updated = service.adjustGateLog(logId, req, mockRequest);
        assertEquals(GateDirection.OUT, updated.getDirection());
        assertTrue(Boolean.TRUE.equals(updated.getIsManuallyAdjusted()));
        assertEquals("Ramon Guard", updated.getAdjustedByName());
        assertFalse(updated.getAdjustmentReason().isBlank());
    }
}
