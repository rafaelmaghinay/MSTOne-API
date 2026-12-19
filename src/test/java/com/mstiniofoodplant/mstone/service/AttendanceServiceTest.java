package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.PagedResponse;
import com.mstiniofoodplant.mstone.dto.attendance.AttendanceAdjustRequest;
import com.mstiniofoodplant.mstone.dto.attendance.AttendanceScanPreviewResponse;
import com.mstiniofoodplant.mstone.dto.attendance.AttendanceScanRequest;
import com.mstiniofoodplant.mstone.dto.attendance.AttendanceScanResultResponse;
import com.mstiniofoodplant.mstone.dto.attendance.DailyAttendanceResponse;
import com.mstiniofoodplant.mstone.dto.attendance.DailyAttendanceSummaryResponse;
import com.mstiniofoodplant.mstone.enums.AttendanceScanMode;
import com.mstiniofoodplant.mstone.enums.AttendanceScanType;
import com.mstiniofoodplant.mstone.enums.AttendanceStatus;
import com.mstiniofoodplant.mstone.enums.GmpCheckStatus;
import com.mstiniofoodplant.mstone.model.AttendanceBreak;
import com.mstiniofoodplant.mstone.model.AttendanceScanLog;
import com.mstiniofoodplant.mstone.model.DailyAttendance;
import com.mstiniofoodplant.mstone.model.Department;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.Users;
import com.mstiniofoodplant.mstone.repository.AttendanceBreakRepository;
import com.mstiniofoodplant.mstone.repository.AttendanceScanLogRepository;
import com.mstiniofoodplant.mstone.repository.DailyAttendanceRepository;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.GmpChecklistItemRepository;
import com.mstiniofoodplant.mstone.repository.UsersRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock
    private DailyAttendanceRepository dailyAttendanceRepository;

    @Mock
    private AttendanceBreakRepository attendanceBreakRepository;

    @Mock
    private AttendanceScanLogRepository attendanceScanLogRepository;

    @Mock
    private GmpChecklistItemRepository gmpChecklistItemRepository;

    @Mock
    private EmployeesRepository employeesRepository;

    @Mock
    private UsersRepository usersRepository;

    @Mock
    private CurrentUserResolver currentUserResolver;

    private HttpServletRequest mockRequest;
    private UUID scannerUserId;
    private Users scannerUser;
    private Employees employee;
    private Department department;

    private static final ZoneId ZONE = ZoneId.of("Asia/Manila");

    @BeforeEach
    void setUp() {
        mockRequest = mock(HttpServletRequest.class);
        scannerUserId = UUID.randomUUID();
        scannerUser = new Users();
        scannerUser.setId(scannerUserId);
        scannerUser.setUsername("gmp_checker1");
        scannerUser.setFirstName("Maria");
        scannerUser.setLastName("Checker");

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
        employee.setQrToken("qr-token-emp-001");
    }

    private AttendanceService serviceAt(LocalDateTime fixedTime) {
        Clock fixedClock = Clock.fixed(fixedTime.atZone(ZONE).toInstant(), ZONE);
        return new AttendanceService(
                dailyAttendanceRepository,
                attendanceBreakRepository,
                attendanceScanLogRepository,
                gmpChecklistItemRepository,
                employeesRepository,
                usersRepository,
                currentUserResolver,
                fixedClock
        );
    }

    private void stubScannerAuth() {
        when(currentUserResolver.resolveCurrentUserId(mockRequest)).thenReturn(scannerUserId);
        when(usersRepository.findById(scannerUserId)).thenReturn(Optional.of(scannerUser));
    }

    @Test
    void previewScan_NoOpenShift_AutoResolvesTimeInAndRequiresGmp() {
        LocalDateTime now = LocalDateTime.of(2026, 4, 15, 7, 30);
        AttendanceService service = serviceAt(now);

        when(employeesRepository.findById(employee.getId())).thenReturn(Optional.of(employee));
        when(dailyAttendanceRepository.findFirstByEmployeeIdAndTimeOutIsNullOrderByTimeInDesc(employee.getId()))
                .thenReturn(Optional.empty());
        when(attendanceScanLogRepository.findFirstByEmployeeIdOrderByScannedAtDesc(employee.getId()))
                .thenReturn(Optional.empty());

        AttendanceScanPreviewResponse preview = service.previewScan(employee.getId(), null, mockRequest);

        assertEquals(AttendanceScanType.TIME_IN, preview.getResolvedScanType());
        assertEquals(AttendanceScanMode.AUTO, preview.getModeUsed());
        assertTrue(preview.isRequiresGmpCheck());
        assertFalse(preview.isCooldownActive());
        assertEquals("EMP-001", preview.getEmployeeNumber());
        assertEquals("Juan Dela Cruz", preview.getEmployeeName());
    }

    @Test
    void recordScan_TimeInWithGmpPassed_CreatesAttendanceAndScanLog() {
        LocalDateTime now = LocalDateTime.of(2026, 4, 15, 7, 30);
        AttendanceService service = serviceAt(now);
        stubScannerAuth();

        when(employeesRepository.findById(employee.getId())).thenReturn(Optional.of(employee));
        when(attendanceScanLogRepository.findFirstByEmployeeIdOrderByScannedAtDesc(employee.getId()))
                .thenReturn(Optional.empty());
        when(dailyAttendanceRepository.findFirstByEmployeeIdAndTimeOutIsNullOrderByTimeInDesc(employee.getId()))
                .thenReturn(Optional.empty());
        when(dailyAttendanceRepository.save(any(DailyAttendance.class))).thenAnswer(inv -> {
            DailyAttendance saved = inv.getArgument(0);
            saved.setId(UUID.randomUUID());
            return saved;
        });
        when(attendanceScanLogRepository.save(any(AttendanceScanLog.class))).thenAnswer(inv -> {
            AttendanceScanLog log = inv.getArgument(0);
            log.setId(UUID.randomUUID());
            return log;
        });
        when(attendanceBreakRepository.findByAttendanceIdOrderByBreakOutAsc(any())).thenReturn(List.of());

        AttendanceScanRequest request = new AttendanceScanRequest();
        request.setEmployeeId(employee.getId());
        request.setMatchConfidence(0.8921);
        request.setLivenessScore(0.9510);
        request.setGmpStatus(GmpCheckStatus.PASSED);

        AttendanceScanResultResponse result = service.recordScan(request, mockRequest);

        assertTrue(result.isRecorded());
        assertEquals(AttendanceScanType.TIME_IN, result.getScanType());
        assertEquals(AttendanceScanMode.AUTO, result.getModeUsed());
        assertEquals(GmpCheckStatus.PASSED, result.getGmpStatus());
        assertEquals("FACE", result.getVerificationMethod());
        assertEquals(0.8921, result.getMatchConfidence(), 0.0001);
        assertEquals(0.9510, result.getLivenessScore(), 0.0001);
        assertNotNull(result.getAttendance());
        assertEquals(LocalDate.of(2026, 4, 15), result.getAttendance().getWorkDate());
        assertEquals(AttendanceStatus.PRESENT, result.getAttendance().getStatus());
        assertEquals("Maria Checker", result.getAttendance().getCheckedInByName());
    }

    @Test
    void recordScan_TimeInWithGmpDenied_LogsAuditOnlyAndDoesNotCreateAttendance() {
        LocalDateTime now = LocalDateTime.of(2026, 4, 15, 7, 35);
        AttendanceService service = serviceAt(now);
        stubScannerAuth();

        when(employeesRepository.findById(employee.getId())).thenReturn(Optional.of(employee));
        when(attendanceScanLogRepository.findFirstByEmployeeIdOrderByScannedAtDesc(employee.getId()))
                .thenReturn(Optional.empty());
        when(dailyAttendanceRepository.findFirstByEmployeeIdAndTimeOutIsNullOrderByTimeInDesc(employee.getId()))
                .thenReturn(Optional.empty());
        when(attendanceScanLogRepository.save(any(AttendanceScanLog.class))).thenAnswer(inv -> {
            AttendanceScanLog log = inv.getArgument(0);
            log.setId(UUID.randomUUID());
            return log;
        });

        AttendanceScanRequest request = new AttendanceScanRequest();
        request.setEmployeeId(employee.getId());
        request.setGmpStatus(GmpCheckStatus.DENIED);
        request.setGmpFailedItems(List.of("HAIRNET", "NO_JEWELRY"));
        request.setRemarks("Wearing earrings, no hairnet");

        AttendanceScanResultResponse result = service.recordScan(request, mockRequest);

        assertFalse(result.isRecorded());
        assertNull(result.getAttendance());
        assertEquals(GmpCheckStatus.DENIED, result.getGmpStatus());
        assertEquals(List.of("HAIRNET", "NO_JEWELRY"), result.getGmpFailedItems());
        verify(dailyAttendanceRepository, never()).save(any());

        ArgumentCaptor<AttendanceScanLog> logCaptor = ArgumentCaptor.forClass(AttendanceScanLog.class);
        verify(attendanceScanLogRepository).save(logCaptor.capture());
        assertNull(logCaptor.getValue().getAttendance());
        assertEquals(GmpCheckStatus.DENIED, logCaptor.getValue().getGmpStatus());
        assertEquals("HAIRNET,NO_JEWELRY", logCaptor.getValue().getGmpFailedItems());
    }

    @Test
    void recordScan_OptionalBreaks_AutoTimeInDirectlyToTimeOutComputesZeroBreakMinutes() {
        LocalDateTime timeIn = LocalDateTime.of(2026, 4, 15, 8, 0);
        LocalDateTime timeOut = LocalDateTime.of(2026, 4, 15, 16, 30);
        AttendanceService service = serviceAt(timeOut);
        stubScannerAuth();

        DailyAttendance openShift = new DailyAttendance();
        openShift.setId(UUID.randomUUID());
        openShift.setEmployee(employee);
        openShift.setWorkDate(LocalDate.of(2026, 4, 15));
        openShift.setTimeIn(timeIn);
        openShift.setTotalBreakMinutes(0);
        openShift.setStatus(AttendanceStatus.PRESENT);
        openShift.setGmpStatus(GmpCheckStatus.PASSED);

        when(employeesRepository.findById(employee.getId())).thenReturn(Optional.of(employee));
        when(attendanceScanLogRepository.findFirstByEmployeeIdOrderByScannedAtDesc(employee.getId()))
                .thenReturn(Optional.empty());
        when(dailyAttendanceRepository.findFirstByEmployeeIdAndTimeOutIsNullOrderByTimeInDesc(employee.getId()))
                .thenReturn(Optional.of(openShift));
        when(attendanceBreakRepository.findFirstByAttendanceIdAndBreakInIsNullOrderByBreakOutDesc(openShift.getId()))
                .thenReturn(Optional.empty());
        when(dailyAttendanceRepository.save(any(DailyAttendance.class))).thenAnswer(inv -> inv.getArgument(0));
        when(attendanceScanLogRepository.save(any(AttendanceScanLog.class))).thenAnswer(inv -> {
            AttendanceScanLog log = inv.getArgument(0);
            log.setId(UUID.randomUUID());
            return log;
        });
        when(attendanceBreakRepository.findByAttendanceIdOrderByBreakOutAsc(openShift.getId())).thenReturn(List.of());

        AttendanceScanRequest request = new AttendanceScanRequest();
        request.setEmployeeId(employee.getId());
        request.setGmpStatus(GmpCheckStatus.FLAGGED); // Should be ignored on exit scan!

        AttendanceScanResultResponse result = service.recordScan(request, mockRequest);

        assertTrue(result.isRecorded());
        assertEquals(AttendanceScanType.TIME_OUT, result.getScanType());
        assertNull(result.getGmpStatus()); // Exit scans skip GMP check
        assertEquals(AttendanceStatus.COMPLETED, result.getAttendance().getStatus());
        assertEquals(0, result.getAttendance().getTotalBreakMinutes());
        assertEquals(510, result.getAttendance().getTotalWorkedMinutes());
    }

    @Test
    void recordScan_BreakOutThenBreakInWithGmpFlagged_EscalatesShiftGmpAndUpdatesBreakMinutes() {
        UUID attendanceId = UUID.randomUUID();
        DailyAttendance openShift = new DailyAttendance();
        openShift.setId(attendanceId);
        openShift.setEmployee(employee);
        openShift.setWorkDate(LocalDate.of(2026, 4, 15));
        openShift.setTimeIn(LocalDateTime.of(2026, 4, 15, 8, 0));
        openShift.setTotalBreakMinutes(0);
        openShift.setStatus(AttendanceStatus.PRESENT);
        openShift.setGmpStatus(GmpCheckStatus.PASSED);

        // Step 1: Manual override BREAK_OUT at 12:00 (skips GMP)
        LocalDateTime breakOutTime = LocalDateTime.of(2026, 4, 15, 12, 0);
        AttendanceService breakOutService = serviceAt(breakOutTime);
        stubScannerAuth();

        when(employeesRepository.findById(employee.getId())).thenReturn(Optional.of(employee));
        when(attendanceScanLogRepository.findFirstByEmployeeIdOrderByScannedAtDesc(employee.getId()))
                .thenReturn(Optional.empty());
        when(dailyAttendanceRepository.findFirstByEmployeeIdAndTimeOutIsNullOrderByTimeInDesc(employee.getId()))
                .thenReturn(Optional.of(openShift));
        when(attendanceBreakRepository.findFirstByAttendanceIdAndBreakInIsNullOrderByBreakOutDesc(attendanceId))
                .thenReturn(Optional.empty());
        when(dailyAttendanceRepository.save(any(DailyAttendance.class))).thenAnswer(inv -> inv.getArgument(0));
        when(attendanceScanLogRepository.save(any(AttendanceScanLog.class))).thenAnswer(inv -> {
            AttendanceScanLog log = inv.getArgument(0);
            log.setId(UUID.randomUUID());
            return log;
        });

        AttendanceBreak savedBreak = new AttendanceBreak();
        savedBreak.setId(UUID.randomUUID());
        savedBreak.setAttendance(openShift);
        savedBreak.setBreakOut(breakOutTime);
        when(attendanceBreakRepository.save(any(AttendanceBreak.class))).thenAnswer(inv -> {
            AttendanceBreak b = inv.getArgument(0);
            if (b.getId() == null) b.setId(savedBreak.getId());
            return b;
        });
        when(attendanceBreakRepository.findByAttendanceIdOrderByBreakOutAsc(attendanceId)).thenReturn(List.of(savedBreak));

        AttendanceScanRequest breakOutReq = new AttendanceScanRequest();
        breakOutReq.setEmployeeId(employee.getId());
        breakOutReq.setOverrideScanType(AttendanceScanType.BREAK_OUT);

        AttendanceScanResultResponse breakOutRes = breakOutService.recordScan(breakOutReq, mockRequest);

        assertTrue(breakOutRes.isRecorded());
        assertEquals(AttendanceScanType.BREAK_OUT, breakOutRes.getScanType());
        assertEquals(AttendanceScanMode.MANUAL_OVERRIDE, breakOutRes.getModeUsed());
        assertNull(breakOutRes.getGmpStatus());
        assertEquals(AttendanceStatus.ON_BREAK, openShift.getStatus());

        // Step 2: AUTO BREAK_IN at 12:45 with GMP FLAGGED
        LocalDateTime breakInTime = LocalDateTime.of(2026, 4, 15, 12, 45);
        AttendanceService breakInService = serviceAt(breakInTime);
        when(attendanceBreakRepository.findFirstByAttendanceIdAndBreakInIsNullOrderByBreakOutDesc(attendanceId))
                .thenReturn(Optional.of(savedBreak));

        AttendanceScanRequest breakInReq = new AttendanceScanRequest();
        breakInReq.setEmployeeId(employee.getId());
        breakInReq.setGmpStatus(GmpCheckStatus.FLAGGED);
        breakInReq.setGmpFailedItems(List.of("FACE_MASK"));
        breakInReq.setRemarks("Issued replacement mask");

        AttendanceScanResultResponse breakInRes = breakInService.recordScan(breakInReq, mockRequest);

        assertTrue(breakInRes.isRecorded());
        assertEquals(AttendanceScanType.BREAK_IN, breakInRes.getScanType());
        assertEquals(AttendanceScanMode.AUTO, breakInRes.getModeUsed());
        assertEquals(GmpCheckStatus.FLAGGED, breakInRes.getGmpStatus());
        assertEquals(AttendanceStatus.PRESENT, openShift.getStatus());
        assertEquals(45, openShift.getTotalBreakMinutes());
        assertEquals(GmpCheckStatus.FLAGGED, openShift.getGmpStatus());
        assertTrue(openShift.getGmpRemarks().contains("FACE_MASK"));
    }

    @Test
    void recordScan_NightShiftCrossMidnight_AttachesToStartWorkDateAndComputesWorkedMinutes() {
        LocalDateTime shiftStart = LocalDateTime.of(2026, 4, 15, 22, 0);
        LocalDateTime shiftEnd = LocalDateTime.of(2026, 4, 16, 6, 0);
        AttendanceService service = serviceAt(shiftEnd);
        stubScannerAuth();

        DailyAttendance nightShift = new DailyAttendance();
        nightShift.setId(UUID.randomUUID());
        nightShift.setEmployee(employee);
        nightShift.setWorkDate(LocalDate.of(2026, 4, 15));
        nightShift.setTimeIn(shiftStart);
        nightShift.setTotalBreakMinutes(30);
        nightShift.setStatus(AttendanceStatus.PRESENT);
        nightShift.setGmpStatus(GmpCheckStatus.PASSED);

        when(employeesRepository.findById(employee.getId())).thenReturn(Optional.of(employee));
        when(attendanceScanLogRepository.findFirstByEmployeeIdOrderByScannedAtDesc(employee.getId()))
                .thenReturn(Optional.empty());
        when(dailyAttendanceRepository.findFirstByEmployeeIdAndTimeOutIsNullOrderByTimeInDesc(employee.getId()))
                .thenReturn(Optional.of(nightShift));
        when(attendanceBreakRepository.findFirstByAttendanceIdAndBreakInIsNullOrderByBreakOutDesc(nightShift.getId()))
                .thenReturn(Optional.empty());
        when(dailyAttendanceRepository.save(any(DailyAttendance.class))).thenAnswer(inv -> inv.getArgument(0));
        when(attendanceScanLogRepository.save(any(AttendanceScanLog.class))).thenAnswer(inv -> {
            AttendanceScanLog log = inv.getArgument(0);
            log.setId(UUID.randomUUID());
            return log;
        });
        when(attendanceBreakRepository.findByAttendanceIdOrderByBreakOutAsc(nightShift.getId())).thenReturn(List.of());

        AttendanceScanRequest req = new AttendanceScanRequest();
        req.setEmployeeId(employee.getId());

        AttendanceScanResultResponse result = service.recordScan(req, mockRequest);

        assertTrue(result.isRecorded());
        assertEquals(AttendanceScanType.TIME_OUT, result.getScanType());
        assertEquals(LocalDate.of(2026, 4, 15), result.getAttendance().getWorkDate());
        assertEquals(450, result.getAttendance().getTotalWorkedMinutes()); // 480 gross - 30 break
        assertEquals(AttendanceStatus.COMPLETED, result.getAttendance().getStatus());
    }

    @Test
    void recordScan_StaleOpenShiftOver18Hours_MarksOldShiftIncompleteAndStartsNewShift() {
        LocalDateTime oldTimeIn = LocalDateTime.of(2026, 4, 14, 8, 0);
        LocalDateTime now = LocalDateTime.of(2026, 4, 15, 8, 0); // 24 hours later
        AttendanceService service = serviceAt(now);
        stubScannerAuth();

        DailyAttendance staleShift = new DailyAttendance();
        staleShift.setId(UUID.randomUUID());
        staleShift.setEmployee(employee);
        staleShift.setWorkDate(LocalDate.of(2026, 4, 14));
        staleShift.setTimeIn(oldTimeIn);
        staleShift.setStatus(AttendanceStatus.PRESENT);
        staleShift.setGmpStatus(GmpCheckStatus.PASSED);

        when(employeesRepository.findById(employee.getId())).thenReturn(Optional.of(employee));
        when(attendanceScanLogRepository.findFirstByEmployeeIdOrderByScannedAtDesc(employee.getId()))
                .thenReturn(Optional.empty());
        when(dailyAttendanceRepository.findFirstByEmployeeIdAndTimeOutIsNullOrderByTimeInDesc(employee.getId()))
                .thenReturn(Optional.of(staleShift));
        when(dailyAttendanceRepository.save(any(DailyAttendance.class))).thenAnswer(inv -> {
            DailyAttendance a = inv.getArgument(0);
            if (a.getId() == null) a.setId(UUID.randomUUID());
            return a;
        });
        when(attendanceScanLogRepository.save(any(AttendanceScanLog.class))).thenAnswer(inv -> {
            AttendanceScanLog log = inv.getArgument(0);
            log.setId(UUID.randomUUID());
            return log;
        });
        when(attendanceBreakRepository.findByAttendanceIdOrderByBreakOutAsc(any())).thenReturn(List.of());

        AttendanceScanRequest req = new AttendanceScanRequest();
        req.setEmployeeId(employee.getId());
        req.setGmpStatus(GmpCheckStatus.PASSED);

        AttendanceScanResultResponse result = service.recordScan(req, mockRequest);

        assertEquals(AttendanceStatus.INCOMPLETE, staleShift.getStatus());
        assertTrue(result.isRecorded());
        assertEquals(AttendanceScanType.TIME_IN, result.getScanType());
        assertEquals(LocalDate.of(2026, 4, 15), result.getAttendance().getWorkDate());
    }

    @Test
    void recordScan_WithinCooldownWindow_BlocksUnlessBypassed() {
        LocalDateTime lastScanAt = LocalDateTime.of(2026, 4, 15, 8, 0, 0);
        LocalDateTime now = LocalDateTime.of(2026, 4, 15, 8, 1, 0); // 60s later (< 180s cooldown)
        AttendanceService service = serviceAt(now);
        stubScannerAuth();

        AttendanceScanLog recentLog = new AttendanceScanLog();
        recentLog.setScannedAt(lastScanAt);

        when(employeesRepository.findById(employee.getId())).thenReturn(Optional.of(employee));
        when(attendanceScanLogRepository.findFirstByEmployeeIdOrderByScannedAtDesc(employee.getId()))
                .thenReturn(Optional.of(recentLog));

        AttendanceScanRequest blockedReq = new AttendanceScanRequest();
        blockedReq.setEmployeeId(employee.getId());
        blockedReq.setBypassCooldown(false);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> service.recordScan(blockedReq, mockRequest));
        assertTrue(ex.getMessage().contains("Duplicate scan protection"));

        // Now with bypassCooldown = true
        when(dailyAttendanceRepository.findFirstByEmployeeIdAndTimeOutIsNullOrderByTimeInDesc(employee.getId()))
                .thenReturn(Optional.empty());
        when(dailyAttendanceRepository.save(any(DailyAttendance.class))).thenAnswer(inv -> {
            DailyAttendance a = inv.getArgument(0);
            a.setId(UUID.randomUUID());
            return a;
        });
        when(attendanceScanLogRepository.save(any(AttendanceScanLog.class))).thenAnswer(inv -> {
            AttendanceScanLog log = inv.getArgument(0);
            log.setId(UUID.randomUUID());
            return log;
        });
        when(attendanceBreakRepository.findByAttendanceIdOrderByBreakOutAsc(any())).thenReturn(List.of());

        AttendanceScanRequest bypassReq = new AttendanceScanRequest();
        bypassReq.setEmployeeId(employee.getId());
        bypassReq.setBypassCooldown(true);
        bypassReq.setGmpStatus(GmpCheckStatus.PASSED);

        AttendanceScanResultResponse result = service.recordScan(bypassReq, mockRequest);
        assertTrue(result.isRecorded());
        assertEquals(AttendanceScanType.TIME_IN, result.getScanType());
    }

    @Test
    void getDailyAttendancesPaged_ClampsPageSizeAndBatchesBreaks() {
        LocalDate targetDate = LocalDate.of(2026, 4, 15);
        AttendanceService service = serviceAt(LocalDateTime.of(2026, 4, 15, 10, 0));

        DailyAttendance a = new DailyAttendance();
        a.setId(UUID.randomUUID());
        a.setEmployee(employee);
        a.setWorkDate(targetDate);
        a.setTimeIn(LocalDateTime.of(2026, 4, 15, 8, 0));
        a.setTotalBreakMinutes(15);
        a.setStatus(AttendanceStatus.PRESENT);
        a.setGmpStatus(GmpCheckStatus.PASSED);

        AttendanceBreak b = new AttendanceBreak();
        b.setId(UUID.randomUUID());
        b.setAttendance(a);
        b.setBreakOut(LocalDateTime.of(2026, 4, 15, 10, 0));
        b.setBreakIn(LocalDateTime.of(2026, 4, 15, 10, 15));
        b.setDurationMinutes(15);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        when(dailyAttendanceRepository.searchAttendancesPaged(
                eq(targetDate), eq(targetDate), eq(null), eq(null), eq(null), eq("Juan"), pageableCaptor.capture()))
                .thenReturn(new PageImpl<>(List.of(a)));
        when(attendanceBreakRepository.findByAttendanceIdInOrderByBreakOutAsc(List.of(a.getId())))
                .thenReturn(List.of(b));

        PagedResponse<DailyAttendanceResponse> response = service.getDailyAttendancesPaged(
                targetDate, null, null, null, null, null, "Juan", 0, 500, "timeIn", "desc", mockRequest);

        assertEquals(AttendanceService.MAX_PAGE_SIZE, pageableCaptor.getValue().getPageSize());
        assertEquals(1, response.getContent().size());
        assertEquals(1, response.getContent().get(0).getBreaks().size());
        assertEquals(15, response.getContent().get(0).getBreaks().get(0).getDurationMinutes());
    }

    @Test
    void adjustAttendance_UpdatesTimesRecalculatesWorkedMinutesAndSavesAudit() {
        LocalDateTime now = LocalDateTime.of(2026, 4, 15, 18, 0);
        AttendanceService service = serviceAt(now);
        stubScannerAuth();

        UUID attendanceId = UUID.randomUUID();
        DailyAttendance existing = new DailyAttendance();
        existing.setId(attendanceId);
        existing.setEmployee(employee);
        existing.setWorkDate(LocalDate.of(2026, 4, 15));
        existing.setTimeIn(LocalDateTime.of(2026, 4, 15, 8, 0));
        existing.setTotalBreakMinutes(0);
        existing.setStatus(AttendanceStatus.INCOMPLETE);
        existing.setGmpStatus(GmpCheckStatus.PASSED);

        when(dailyAttendanceRepository.findById(attendanceId)).thenReturn(Optional.of(existing));
        when(dailyAttendanceRepository.save(any(DailyAttendance.class))).thenAnswer(inv -> inv.getArgument(0));
        when(attendanceBreakRepository.findByAttendanceIdOrderByBreakOutAsc(attendanceId)).thenReturn(List.of());

        AttendanceAdjustRequest adjustRequest = new AttendanceAdjustRequest();
        adjustRequest.setTimeOut(LocalDateTime.of(2026, 4, 15, 17, 0));
        adjustRequest.setTotalBreakMinutes(60);
        adjustRequest.setAdjustmentReason("Employee forgot to scan out");

        DailyAttendanceResponse updated = service.adjustAttendance(attendanceId, adjustRequest, mockRequest);

        assertEquals(AttendanceStatus.COMPLETED, updated.getStatus());
        assertEquals(480, updated.getTotalWorkedMinutes()); // 540 gross - 60 break
        assertTrue(Boolean.TRUE.equals(updated.getIsManuallyAdjusted()));
        assertEquals("Employee forgot to scan out", updated.getAdjustmentReason());
        assertEquals("Maria Checker", updated.getAdjustedByName());
    }

    @Test
    void getDailySummaryAndExportCsv_ComputesCountsAndFormatsCsv() {
        LocalDate targetDate = LocalDate.of(2026, 4, 15);
        AttendanceService service = serviceAt(LocalDateTime.of(2026, 4, 15, 14, 0));

        DailyAttendance a1 = new DailyAttendance();
        a1.setId(UUID.randomUUID());
        a1.setEmployee(employee);
        a1.setWorkDate(targetDate);
        a1.setTimeIn(LocalDateTime.of(2026, 4, 15, 8, 0));
        a1.setTotalBreakMinutes(0);
        a1.setStatus(AttendanceStatus.PRESENT);
        a1.setGmpStatus(GmpCheckStatus.FLAGGED);
        a1.setGmpRemarks("Missing hairnet, corrected");

        when(dailyAttendanceRepository.findByWorkDate(targetDate)).thenReturn(List.of(a1));
        when(attendanceScanLogRepository.countByGmpStatusAndScannedAtBetween(eq(GmpCheckStatus.DENIED), any(), any()))
                .thenReturn(2L);
        when(employeesRepository.countByEmploymentStatusIgnoreCase("ACTIVE")).thenReturn(25L);

        DailyAttendanceSummaryResponse summary = service.getDailySummary(targetDate, mockRequest);
        assertEquals(25L, summary.getTotalActiveEmployees());
        assertEquals(1L, summary.getPresentCount());
        assertEquals(1L, summary.getGmpFlaggedCount());
        assertEquals(2L, summary.getGmpDeniedScansCount());

        when(dailyAttendanceRepository.searchAttendancesAll(
                eq(targetDate), eq(targetDate), eq(null), eq(null), eq(null), eq(null), any(Sort.class)))
                .thenReturn(List.of(a1));
        when(attendanceBreakRepository.findByAttendanceIdInOrderByBreakOutAsc(List.of(a1.getId())))
                .thenReturn(List.of());

        String csv = new String(
                service.exportDailyAttendancesCsv(targetDate, null, null, null, null, null, null, mockRequest),
                StandardCharsets.UTF_8);

        assertTrue(csv.contains("Work Date,Employee #,Employee Name"));
        assertTrue(csv.contains("EMP-001,Juan Dela Cruz,Processing"));
        assertTrue(csv.contains("\"Missing hairnet, corrected\""));
    }
}
