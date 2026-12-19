package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.PagedResponse;
import com.mstiniofoodplant.mstone.dto.attendance.AttendanceAdjustRequest;
import com.mstiniofoodplant.mstone.dto.attendance.AttendanceBreakResponse;
import com.mstiniofoodplant.mstone.dto.attendance.AttendanceScanLogResponse;
import com.mstiniofoodplant.mstone.dto.attendance.AttendanceScanPreviewResponse;
import com.mstiniofoodplant.mstone.dto.attendance.AttendanceScanRequest;
import com.mstiniofoodplant.mstone.dto.attendance.AttendanceScanResultResponse;
import com.mstiniofoodplant.mstone.dto.attendance.DailyAttendanceResponse;
import com.mstiniofoodplant.mstone.dto.attendance.DailyAttendanceSummaryResponse;
import com.mstiniofoodplant.mstone.dto.attendance.GmpChecklistItemResponse;
import com.mstiniofoodplant.mstone.enums.AttendanceScanMode;
import com.mstiniofoodplant.mstone.enums.AttendanceScanType;
import com.mstiniofoodplant.mstone.enums.AttendanceStatus;
import com.mstiniofoodplant.mstone.enums.GmpCheckStatus;
import com.mstiniofoodplant.mstone.model.AttendanceBreak;
import com.mstiniofoodplant.mstone.model.AttendanceScanLog;
import com.mstiniofoodplant.mstone.model.DailyAttendance;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.GmpChecklistItem;
import com.mstiniofoodplant.mstone.model.Users;
import com.mstiniofoodplant.mstone.repository.AttendanceBreakRepository;
import com.mstiniofoodplant.mstone.repository.AttendanceScanLogRepository;
import com.mstiniofoodplant.mstone.repository.DailyAttendanceRepository;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.GmpChecklistItemRepository;
import com.mstiniofoodplant.mstone.repository.UsersRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AttendanceService {

    public static final int DEFAULT_PAGE_SIZE = 50;
    public static final int MAX_PAGE_SIZE = 100;
    public static final long OPEN_SHIFT_MAX_HOURS = 18L;
    public static final long SCAN_COOLDOWN_SECONDS = 180L;

    private static final Set<String> INACTIVE_EMPLOYMENT_STATUSES = Set.of(
            "INACTIVE", "RESIGNED", "TERMINATED", "SEPARATED", "ARCHIVED"
    );

    private static final Map<String, String> SORT_FIELD_MAP = Map.ofEntries(
            Map.entry("workDate", "workDate"),
            Map.entry("timeIn", "timeIn"),
            Map.entry("timeOut", "timeOut"),
            Map.entry("employeeNumber", "employee.employeeNumber"),
            Map.entry("employeeName", "employee.lastName"),
            Map.entry("status", "status"),
            Map.entry("gmpStatus", "gmpStatus"),
            Map.entry("totalWorkedMinutes", "totalWorkedMinutes"),
            Map.entry("totalBreakMinutes", "totalBreakMinutes"),
            Map.entry("createdAt", "createdAt")
    );

    private static final DateTimeFormatter CSV_DATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter CSV_TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final DailyAttendanceRepository dailyAttendanceRepository;
    private final AttendanceBreakRepository attendanceBreakRepository;
    private final AttendanceScanLogRepository attendanceScanLogRepository;
    private final GmpChecklistItemRepository gmpChecklistItemRepository;
    private final EmployeesRepository employeesRepository;
    private final UsersRepository usersRepository;
    private final CurrentUserResolver currentUserResolver;
    private final Clock clock;

    @Autowired
    public AttendanceService(
            DailyAttendanceRepository dailyAttendanceRepository,
            AttendanceBreakRepository attendanceBreakRepository,
            AttendanceScanLogRepository attendanceScanLogRepository,
            GmpChecklistItemRepository gmpChecklistItemRepository,
            EmployeesRepository employeesRepository,
            UsersRepository usersRepository,
            CurrentUserResolver currentUserResolver) {
        this(
                dailyAttendanceRepository,
                attendanceBreakRepository,
                attendanceScanLogRepository,
                gmpChecklistItemRepository,
                employeesRepository,
                usersRepository,
                currentUserResolver,
                Clock.systemDefaultZone()
        );
    }

    AttendanceService(
            DailyAttendanceRepository dailyAttendanceRepository,
            AttendanceBreakRepository attendanceBreakRepository,
            AttendanceScanLogRepository attendanceScanLogRepository,
            GmpChecklistItemRepository gmpChecklistItemRepository,
            EmployeesRepository employeesRepository,
            UsersRepository usersRepository,
            CurrentUserResolver currentUserResolver,
            Clock clock) {
        this.dailyAttendanceRepository = dailyAttendanceRepository;
        this.attendanceBreakRepository = attendanceBreakRepository;
        this.attendanceScanLogRepository = attendanceScanLogRepository;
        this.gmpChecklistItemRepository = gmpChecklistItemRepository;
        this.employeesRepository = employeesRepository;
        this.usersRepository = usersRepository;
        this.currentUserResolver = currentUserResolver;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<GmpChecklistItemResponse> getGmpChecklist(boolean includeInactive, HttpServletRequest httpRequest) {
        currentUserResolver.requireGmpChecklistReadAccess(httpRequest, "Viewing GMP hygiene checklist");
        List<GmpChecklistItem> items = includeInactive
                ? gmpChecklistItemRepository.findAllByOrderByDisplayOrderAsc()
                : gmpChecklistItemRepository.findByIsActiveTrueOrderByDisplayOrderAsc();
        return items.stream()
                .map(GmpChecklistItemResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AttendanceScanPreviewResponse previewScan(
            UUID employeeId,
            AttendanceScanType overrideScanType,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireAttendanceScanAccess(httpRequest, "Previewing face attendance scan");

        Employees employee = resolveActiveEmployeeById(employeeId);
        LocalDateTime now = LocalDateTime.now(clock);

        Optional<DailyAttendance> latestOpen = dailyAttendanceRepository
                .findFirstByEmployeeIdAndTimeOutIsNullOrderByTimeInDesc(employee.getId());

        DailyAttendance activeOpenShift = latestOpen
                .filter(shift -> !isShiftStale(shift, now))
                .orElse(null);

        Optional<AttendanceBreak> openBreak = activeOpenShift != null
                ? attendanceBreakRepository.findFirstByAttendanceIdAndBreakInIsNullOrderByBreakOutDesc(activeOpenShift.getId())
                : Optional.empty();

        AttendanceScanMode modeUsed = overrideScanType != null
                ? AttendanceScanMode.MANUAL_OVERRIDE
                : AttendanceScanMode.AUTO;

        AttendanceScanType resolvedScanType = overrideScanType != null
                ? overrideScanType
                : resolveAutoScanType(activeOpenShift, openBreak.isPresent());

        // Validate whether the resolved/overridden scan type is permissible in the current state
        String validationError = validateScanTransition(resolvedScanType, activeOpenShift, openBreak.isPresent());
        if (validationError != null) {
            throw new IllegalStateException(validationError);
        }

        CooldownInfo cooldown = evaluateCooldown(employee.getId(), now);

        AttendanceScanPreviewResponse preview = new AttendanceScanPreviewResponse();
        preview.setEmployeeId(employee.getId());
        preview.setEmployeeNumber(employee.getEmployeeNumber());
        preview.setEmployeeName(formatEmployeeName(employee));
        preview.setDepartmentName(employee.getDepartment() != null ? employee.getDepartment().getDeptName() : null);
        preview.setRole(employee.getRole());
        preview.setEmploymentStatus(employee.getEmploymentStatus());
        preview.setResolvedScanType(resolvedScanType);
        preview.setModeUsed(modeUsed);
        preview.setRequiresGmpCheck(resolvedScanType.isEntryScan());

        if (activeOpenShift != null) {
            preview.setCurrentStatus(activeOpenShift.getStatus());
            preview.setOpenAttendanceId(activeOpenShift.getId());
            preview.setOpenWorkDate(activeOpenShift.getWorkDate());
            preview.setOpenTimeIn(activeOpenShift.getTimeIn());
        } else {
            preview.setCurrentStatus(null);
        }

        preview.setCooldownActive(cooldown.active);
        preview.setCooldownRemainingSeconds(cooldown.remainingSeconds);
        preview.setCooldownWarning(cooldown.warningMessage);
        preview.setMessage(buildPreviewMessage(resolvedScanType, preview.isRequiresGmpCheck()));
        return preview;
    }

    @Transactional
    public AttendanceScanResultResponse recordScan(AttendanceScanRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireAttendanceScanAccess(httpRequest, "Recording face attendance scan");
        if (request == null) {
            throw new IllegalArgumentException("Scan request body is required");
        }

        UUID scannerUserId = currentUserResolver.resolveCurrentUserId(httpRequest);
        Users scanner = usersRepository.findById(scannerUserId).orElse(null);

        Employees employee = resolveActiveEmployeeById(request.getEmployeeId());
        LocalDateTime now = LocalDateTime.now(clock);

        CooldownInfo cooldown = evaluateCooldown(employee.getId(), now);
        if (cooldown.active && !Boolean.TRUE.equals(request.getBypassCooldown())) {
            throw new IllegalStateException(cooldown.warningMessage);
        }

        // Auto-close any stale open shift (> 18 hours old) as INCOMPLETE so the new shift can begin cleanly
        Optional<DailyAttendance> latestOpen = dailyAttendanceRepository
                .findFirstByEmployeeIdAndTimeOutIsNullOrderByTimeInDesc(employee.getId());

        DailyAttendance activeOpenShift = null;
        if (latestOpen.isPresent()) {
            DailyAttendance candidate = latestOpen.get();
            if (isShiftStale(candidate, now)) {
                candidate.setStatus(AttendanceStatus.INCOMPLETE);
                dailyAttendanceRepository.save(candidate);
            } else {
                activeOpenShift = candidate;
            }
        }

        Optional<AttendanceBreak> openBreak = activeOpenShift != null
                ? attendanceBreakRepository.findFirstByAttendanceIdAndBreakInIsNullOrderByBreakOutDesc(activeOpenShift.getId())
                : Optional.empty();

        AttendanceScanMode modeUsed = request.getOverrideScanType() != null
                ? AttendanceScanMode.MANUAL_OVERRIDE
                : AttendanceScanMode.AUTO;

        AttendanceScanType scanType = request.getOverrideScanType() != null
                ? request.getOverrideScanType()
                : resolveAutoScanType(activeOpenShift, openBreak.isPresent());

        String validationError = validateScanTransition(scanType, activeOpenShift, openBreak.isPresent());
        if (validationError != null) {
            throw new IllegalStateException(validationError);
        }

        List<String> failedItems = sanitizeFailedItems(request.getGmpFailedItems());
        String remarks = trimToNull(request.getRemarks());

        // GMP check applies ONLY on entry scans (TIME_IN, BREAK_IN)
        GmpCheckStatus effectiveGmpStatus = null;
        if (scanType.isEntryScan()) {
            effectiveGmpStatus = request.getGmpStatus() != null ? request.getGmpStatus() : GmpCheckStatus.PASSED;
            if (effectiveGmpStatus == GmpCheckStatus.PASSED && !failedItems.isEmpty()) {
                failedItems = Collections.emptyList();
            }
        } else {
            failedItems = Collections.emptyList();
        }

        DailyAttendance savedAttendance;
        boolean recorded;
        String resultMessage;

        switch (scanType) {
            case TIME_IN -> {
                if (effectiveGmpStatus == GmpCheckStatus.DENIED) {
                    savedAttendance = null;
                    recorded = false;
                    resultMessage = "Entry denied due to GMP hygiene failure. Attendance was not clocked in.";
                } else {
                    DailyAttendance attendance = new DailyAttendance();
                    attendance.setEmployee(employee);
                    attendance.setWorkDate(now.toLocalDate());
                    attendance.setTimeIn(now);
                    attendance.setTotalBreakMinutes(0);
                    attendance.setStatus(AttendanceStatus.PRESENT);
                    attendance.setGmpStatus(effectiveGmpStatus);
                    attendance.setGmpRemarks(buildGmpRemarks(effectiveGmpStatus, failedItems, remarks));
                    attendance.setCheckedInBy(scanner);
                    attendance.setIsManuallyAdjusted(false);
                    savedAttendance = dailyAttendanceRepository.save(attendance);
                    recorded = true;
                    resultMessage = effectiveGmpStatus == GmpCheckStatus.FLAGGED
                            ? "Time In recorded with GMP hygiene flag."
                            : "Time In recorded successfully.";
                }
            }
            case BREAK_OUT -> {
                AttendanceBreak newBreak = new AttendanceBreak();
                newBreak.setAttendance(activeOpenShift);
                newBreak.setBreakOut(now);
                newBreak.setCheckedOutBy(scanner);
                attendanceBreakRepository.save(newBreak);

                activeOpenShift.setStatus(AttendanceStatus.ON_BREAK);
                savedAttendance = dailyAttendanceRepository.save(activeOpenShift);
                recorded = true;
                resultMessage = "Break Out recorded successfully.";
            }
            case BREAK_IN -> {
                if (effectiveGmpStatus == GmpCheckStatus.DENIED) {
                    savedAttendance = activeOpenShift;
                    recorded = false;
                    resultMessage = "Return from break denied due to GMP hygiene failure. Employee remains on break.";
                } else {
                    AttendanceBreak currentBreak = openBreak.orElseThrow(
                            () -> new IllegalStateException("No open break found for employee"));
                    currentBreak.setBreakIn(now);
                    currentBreak.setDurationMinutes(computeNonNegativeMinutes(currentBreak.getBreakOut(), now));
                    currentBreak.setCheckedInBy(scanner);
                    attendanceBreakRepository.save(currentBreak);

                    int totalBreakMinutes = computeTotalBreakMinutes(activeOpenShift.getId(), currentBreak);
                    activeOpenShift.setTotalBreakMinutes(totalBreakMinutes);
                    activeOpenShift.setStatus(AttendanceStatus.PRESENT);

                    if (effectiveGmpStatus == GmpCheckStatus.FLAGGED) {
                        activeOpenShift.setGmpStatus(GmpCheckStatus.FLAGGED);
                        String note = buildGmpRemarks(effectiveGmpStatus, failedItems, remarks);
                        activeOpenShift.setGmpRemarks(appendRemarks(activeOpenShift.getGmpRemarks(), "Break In", note));
                    }

                    savedAttendance = dailyAttendanceRepository.save(activeOpenShift);
                    recorded = true;
                    resultMessage = effectiveGmpStatus == GmpCheckStatus.FLAGGED
                            ? "Break In recorded with GMP hygiene flag."
                            : "Break In recorded successfully.";
                }
            }
            case TIME_OUT -> {
                int totalBreakMinutes = activeOpenShift.getTotalBreakMinutes() != null
                        ? activeOpenShift.getTotalBreakMinutes()
                        : 0;

                if (openBreak.isPresent()) {
                    AttendanceBreak currentBreak = openBreak.get();
                    currentBreak.setBreakIn(now);
                    currentBreak.setDurationMinutes(computeNonNegativeMinutes(currentBreak.getBreakOut(), now));
                    currentBreak.setCheckedInBy(scanner);
                    attendanceBreakRepository.save(currentBreak);
                    totalBreakMinutes = computeTotalBreakMinutes(activeOpenShift.getId(), currentBreak);
                }

                activeOpenShift.setTotalBreakMinutes(totalBreakMinutes);
                activeOpenShift.setTimeOut(now);
                activeOpenShift.setTotalWorkedMinutes(computeWorkedMinutes(activeOpenShift.getTimeIn(), now, totalBreakMinutes));
                activeOpenShift.setStatus(AttendanceStatus.COMPLETED);
                activeOpenShift.setCheckedOutBy(scanner);
                savedAttendance = dailyAttendanceRepository.save(activeOpenShift);
                recorded = true;
                resultMessage = "Time Out recorded successfully.";
            }
            default -> throw new IllegalArgumentException("Unsupported scan type: " + scanType);
        }

        AttendanceScanLog scanLog = new AttendanceScanLog();
        scanLog.setEmployee(employee);
        scanLog.setAttendance(savedAttendance);
        scanLog.setScanType(scanType);
        scanLog.setModeUsed(modeUsed);
        scanLog.setScannedAt(now);
        scanLog.setScannedBy(scanner);
        scanLog.setGmpStatus(effectiveGmpStatus);
        scanLog.setGmpFailedItems(serializeFailedItems(failedItems));
        scanLog.setRemarks(remarks);
        scanLog.setVerificationMethod(normalizeVerificationMethod(request.getVerificationMethod()));
        scanLog.setMatchConfidence(toScaledScore(request.getMatchConfidence()));
        scanLog.setLivenessScore(toScaledScore(request.getLivenessScore()));
        scanLog = attendanceScanLogRepository.save(scanLog);

        AttendanceScanResultResponse response = new AttendanceScanResultResponse();
        response.setRecorded(recorded);
        response.setScanType(scanType);
        response.setModeUsed(modeUsed);
        response.setScannedAt(now);
        response.setGmpStatus(effectiveGmpStatus);
        response.setGmpFailedItems(failedItems);
        response.setRemarks(remarks);
        response.setMessage(resultMessage);
        response.setEmployeeId(employee.getId());
        response.setEmployeeNumber(employee.getEmployeeNumber());
        response.setEmployeeName(formatEmployeeName(employee));
        response.setDepartmentName(employee.getDepartment() != null ? employee.getDepartment().getDeptName() : null);
        response.setScanLogId(scanLog.getId());
        response.setVerificationMethod(scanLog.getVerificationMethod());
        response.setMatchConfidence(scanLog.getMatchConfidence() != null ? scanLog.getMatchConfidence().doubleValue() : null);
        response.setLivenessScore(scanLog.getLivenessScore() != null ? scanLog.getLivenessScore().doubleValue() : null);
        if (savedAttendance != null) {
            List<AttendanceBreak> breaks = savedAttendance.getId() != null
                    ? attendanceBreakRepository.findByAttendanceIdOrderByBreakOutAsc(savedAttendance.getId())
                    : Collections.emptyList();
            response.setAttendance(toDailyAttendanceResponse(savedAttendance, breaks));
        }
        return response;
    }

    @Transactional(readOnly = true)
    public List<AttendanceScanLogResponse> getMyTodayScans(HttpServletRequest httpRequest) {
        currentUserResolver.requireAttendanceScanAccess(httpRequest, "Viewing today's GMP scan history");
        UUID scannerUserId = currentUserResolver.resolveCurrentUserId(httpRequest);

        LocalDate today = LocalDate.now(clock);
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        return attendanceScanLogRepository
                .findTop50ByScannedByIdAndScannedAtBetweenOrderByScannedAtDesc(scannerUserId, startOfDay, endOfDay)
                .stream()
                .map(this::toScanLogResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PagedResponse<DailyAttendanceResponse> getDailyAttendancesPaged(
            LocalDate date,
            LocalDate startDate,
            LocalDate endDate,
            UUID departmentId,
            AttendanceStatus status,
            GmpCheckStatus gmpStatus,
            String search,
            int page,
            int size,
            String sortBy,
            String sortDir,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireAttendanceViewAccess(httpRequest, "Viewing daily employee attendances");

        DateRange range = resolveDateRange(date, startDate, endDate);
        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);

        String requestedSortKey = (sortBy != null && SORT_FIELD_MAP.containsKey(sortBy)) ? sortBy : "timeIn";
        String mappedSortField = SORT_FIELD_MAP.get(requestedSortKey);
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String safeSortDir = direction == Sort.Direction.ASC ? "asc" : "desc";

        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(direction, mappedSortField));
        Page<DailyAttendance> attendancePage = dailyAttendanceRepository.searchAttendancesPaged(
                range.startDate,
                range.endDate,
                departmentId,
                status,
                gmpStatus,
                search,
                pageable
        );

        Map<UUID, List<AttendanceBreak>> breaksByAttendanceId = loadBreaksByAttendanceIds(attendancePage.getContent());
        List<DailyAttendanceResponse> content = attendancePage.getContent().stream()
                .map(a -> toDailyAttendanceResponse(a, breaksByAttendanceId.getOrDefault(a.getId(), Collections.emptyList())))
                .collect(Collectors.toList());

        return PagedResponse.fromPage(attendancePage, content, requestedSortKey, safeSortDir);
    }

    @Transactional(readOnly = true)
    public DailyAttendanceSummaryResponse getDailySummary(LocalDate date, HttpServletRequest httpRequest) {
        currentUserResolver.requireAttendanceViewAccess(httpRequest, "Viewing daily attendance summary");

        LocalDate targetDate = date != null ? date : LocalDate.now(clock);
        List<DailyAttendance> attendances = dailyAttendanceRepository.findByWorkDate(targetDate);

        long presentCount = 0;
        long onBreakCount = 0;
        long completedCount = 0;
        long incompleteCount = 0;
        long gmpPassedCount = 0;
        long gmpFlaggedCount = 0;

        for (DailyAttendance attendance : attendances) {
            if (attendance.getStatus() != null) {
                switch (attendance.getStatus()) {
                    case PRESENT -> presentCount++;
                    case ON_BREAK -> onBreakCount++;
                    case COMPLETED -> completedCount++;
                    case INCOMPLETE -> incompleteCount++;
                }
            }
            if (attendance.getGmpStatus() == GmpCheckStatus.PASSED) {
                gmpPassedCount++;
            } else if (attendance.getGmpStatus() == GmpCheckStatus.FLAGGED) {
                gmpFlaggedCount++;
            }
        }

        long deniedScansCount = attendanceScanLogRepository.countByGmpStatusAndScannedAtBetween(
                GmpCheckStatus.DENIED,
                targetDate.atStartOfDay(),
                targetDate.atTime(LocalTime.MAX)
        );

        long totalActiveEmployees = employeesRepository.countByEmploymentStatusIgnoreCase("ACTIVE");

        DailyAttendanceSummaryResponse summary = new DailyAttendanceSummaryResponse();
        summary.setDate(targetDate);
        summary.setTotalActiveEmployees(totalActiveEmployees);
        summary.setPresentCount(presentCount);
        summary.setOnBreakCount(onBreakCount);
        summary.setCompletedCount(completedCount);
        summary.setIncompleteCount(incompleteCount);
        summary.setTotalRecordedCount(attendances.size());
        summary.setGmpPassedCount(gmpPassedCount);
        summary.setGmpFlaggedCount(gmpFlaggedCount);
        summary.setGmpDeniedScansCount(deniedScansCount);
        return summary;
    }

    @Transactional(readOnly = true)
    public List<AttendanceScanLogResponse> getAttendanceScanLogs(UUID attendanceId, HttpServletRequest httpRequest) {
        currentUserResolver.requireAttendanceViewAccess(httpRequest, "Viewing attendance scan logs");

        if (!dailyAttendanceRepository.existsById(attendanceId)) {
            throw new NoSuchElementException("Attendance record not found");
        }

        return attendanceScanLogRepository.findByAttendanceIdOrderByScannedAtAsc(attendanceId)
                .stream()
                .map(this::toScanLogResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public DailyAttendanceResponse adjustAttendance(
            UUID attendanceId,
            AttendanceAdjustRequest request,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireAttendanceManageAccess(httpRequest, "Manually adjusting attendance records");
        if (request == null || request.getAdjustmentReason() == null || request.getAdjustmentReason().trim().isEmpty()) {
            throw new IllegalArgumentException("Adjustment reason is required");
        }

        DailyAttendance attendance = dailyAttendanceRepository.findById(attendanceId)
                .orElseThrow(() -> new NoSuchElementException("Attendance record not found"));

        if (request.getTimeIn() != null) {
            attendance.setTimeIn(request.getTimeIn());
            attendance.setWorkDate(request.getTimeIn().toLocalDate());
        }
        if (request.getTimeOut() != null) {
            if (attendance.getTimeIn() != null && request.getTimeOut().isBefore(attendance.getTimeIn())) {
                throw new IllegalArgumentException("Time Out cannot be earlier than Time In");
            }
            attendance.setTimeOut(request.getTimeOut());
        }
        if (request.getTotalBreakMinutes() != null) {
            if (request.getTotalBreakMinutes() < 0) {
                throw new IllegalArgumentException("Total break minutes cannot be negative");
            }
            attendance.setTotalBreakMinutes(request.getTotalBreakMinutes());
        }
        if (request.getGmpStatus() != null) {
            if (request.getGmpStatus() == GmpCheckStatus.DENIED) {
                throw new IllegalArgumentException("Recorded attendance GMP status must be PASSED or FLAGGED");
            }
            attendance.setGmpStatus(request.getGmpStatus());
        }
        if (request.getGmpRemarks() != null) {
            attendance.setGmpRemarks(trimToNull(request.getGmpRemarks()));
        }

        int breakMinutes = attendance.getTotalBreakMinutes() != null ? attendance.getTotalBreakMinutes() : 0;
        if (attendance.getTimeIn() != null && attendance.getTimeOut() != null) {
            attendance.setTotalWorkedMinutes(computeWorkedMinutes(attendance.getTimeIn(), attendance.getTimeOut(), breakMinutes));
            attendance.setStatus(request.getStatus() != null ? request.getStatus() : AttendanceStatus.COMPLETED);
        } else if (request.getStatus() != null) {
            attendance.setStatus(request.getStatus());
        }

        UUID adjusterUserId = currentUserResolver.resolveCurrentUserId(httpRequest);
        Users adjuster = usersRepository.findById(adjusterUserId).orElse(null);

        attendance.setIsManuallyAdjusted(true);
        attendance.setAdjustedBy(adjuster);
        attendance.setAdjustmentReason(request.getAdjustmentReason().trim());

        DailyAttendance saved = dailyAttendanceRepository.save(attendance);
        List<AttendanceBreak> breaks = attendanceBreakRepository.findByAttendanceIdOrderByBreakOutAsc(saved.getId());
        return toDailyAttendanceResponse(saved, breaks);
    }

    @Transactional(readOnly = true)
    public byte[] exportDailyAttendancesCsv(
            LocalDate date,
            LocalDate startDate,
            LocalDate endDate,
            UUID departmentId,
            AttendanceStatus status,
            GmpCheckStatus gmpStatus,
            String search,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireAttendanceViewAccess(httpRequest, "Exporting daily employee attendances");

        DateRange range = resolveDateRange(date, startDate, endDate);
        List<DailyAttendance> attendances = dailyAttendanceRepository.searchAttendancesAll(
                range.startDate,
                range.endDate,
                departmentId,
                status,
                gmpStatus,
                search,
                Sort.by(Sort.Direction.ASC, "workDate", "timeIn")
        );

        Map<UUID, List<AttendanceBreak>> breaksByAttendanceId = loadBreaksByAttendanceIds(attendances);

        StringBuilder csv = new StringBuilder();
        csv.append("Work Date,Employee #,Employee Name,Department,Time In,Breaks,Break Minutes,Time Out,Worked Minutes,Status,GMP Status,GMP Remarks,Manually Adjusted\n");

        for (DailyAttendance attendance : attendances) {
            Employees emp = attendance.getEmployee();
            List<AttendanceBreak> breaks = breaksByAttendanceId.getOrDefault(attendance.getId(), Collections.emptyList());

            String breaksSummary = breaks.stream()
                    .map(b -> {
                        String outStr = b.getBreakOut() != null ? b.getBreakOut().format(CSV_TIME_FMT) : "";
                        String inStr = b.getBreakIn() != null ? b.getBreakIn().format(CSV_TIME_FMT) : "Ongoing";
                        return outStr + "-" + inStr;
                    })
                    .collect(Collectors.joining("; "));

            csv.append(escapeCsv(attendance.getWorkDate() != null ? attendance.getWorkDate().toString() : "")).append(',')
                    .append(escapeCsv(emp != null ? emp.getEmployeeNumber() : "")).append(',')
                    .append(escapeCsv(emp != null ? formatEmployeeName(emp) : "")).append(',')
                    .append(escapeCsv(emp != null && emp.getDepartment() != null ? emp.getDepartment().getDeptName() : "")).append(',')
                    .append(escapeCsv(attendance.getTimeIn() != null ? attendance.getTimeIn().format(CSV_DATE_TIME_FMT) : "")).append(',')
                    .append(escapeCsv(breaksSummary)).append(',')
                    .append(attendance.getTotalBreakMinutes() != null ? attendance.getTotalBreakMinutes() : 0).append(',')
                    .append(escapeCsv(attendance.getTimeOut() != null ? attendance.getTimeOut().format(CSV_DATE_TIME_FMT) : "")).append(',')
                    .append(attendance.getTotalWorkedMinutes() != null ? attendance.getTotalWorkedMinutes() : "").append(',')
                    .append(escapeCsv(attendance.getStatus() != null ? attendance.getStatus().name() : "")).append(',')
                    .append(escapeCsv(attendance.getGmpStatus() != null ? attendance.getGmpStatus().name() : "")).append(',')
                    .append(escapeCsv(attendance.getGmpRemarks() != null ? attendance.getGmpRemarks() : "")).append(',')
                    .append(Boolean.TRUE.equals(attendance.getIsManuallyAdjusted()) ? "Yes" : "No")
                    .append('\n');
        }

        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    // =========================================================================
    // HELPER METHODS
    // =========================================================================

    private Employees resolveActiveEmployeeById(UUID employeeId) {
        if (employeeId == null) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        Employees employee = employeesRepository.findById(employeeId)
                .orElseThrow(() -> new NoSuchElementException("Employee not found: " + employeeId));

        String empStatus = employee.getEmploymentStatus();
        if (empStatus != null && INACTIVE_EMPLOYMENT_STATUSES.contains(empStatus.trim().toUpperCase(Locale.ROOT))) {
            throw new IllegalStateException("Employee " + employee.getEmployeeNumber()
                    + " is not active (" + empStatus + ") and cannot be scanned");
        }
        return employee;
    }

    private String normalizeVerificationMethod(String method) {
        if (method == null || method.isBlank()) return "FACE";
        String cleaned = method.trim().toUpperCase(Locale.ROOT);
        return cleaned.length() > 20 ? cleaned.substring(0, 20) : cleaned;
    }

    private BigDecimal toScaledScore(Double value) {
        if (value == null || !Double.isFinite(value)) return null;
        double clamped = Math.max(0.0, Math.min(1.0, value));
        return BigDecimal.valueOf(clamped).setScale(4, RoundingMode.HALF_UP);
    }

    private boolean isShiftStale(DailyAttendance shift, LocalDateTime now) {
        if (shift == null || shift.getTimeIn() == null) {
            return false;
        }
        long hours = Duration.between(shift.getTimeIn(), now).toHours();
        return hours >= OPEN_SHIFT_MAX_HOURS;
    }

    private AttendanceScanType resolveAutoScanType(DailyAttendance activeOpenShift, boolean hasOpenBreak) {
        if (activeOpenShift == null) {
            return AttendanceScanType.TIME_IN;
        }
        if (hasOpenBreak || activeOpenShift.getStatus() == AttendanceStatus.ON_BREAK) {
            return AttendanceScanType.BREAK_IN;
        }
        return AttendanceScanType.TIME_OUT;
    }

    private String validateScanTransition(
            AttendanceScanType scanType,
            DailyAttendance activeOpenShift,
            boolean hasOpenBreak) {
        return switch (scanType) {
            case TIME_IN -> activeOpenShift != null
                    ? "Employee already has an active open shift (checked in at " + activeOpenShift.getTimeIn() + "). Please Time Out first."
                    : null;
            case BREAK_OUT -> {
                if (activeOpenShift == null) {
                    yield "Employee must Time In before starting a break.";
                }
                if (hasOpenBreak || activeOpenShift.getStatus() == AttendanceStatus.ON_BREAK) {
                    yield "Employee is already on break. Scan Break In to return.";
                }
                yield null;
            }
            case BREAK_IN -> {
                if (activeOpenShift == null) {
                    yield "Employee has no active shift to return from break.";
                }
                if (!hasOpenBreak) {
                    yield "Employee is not currently on break.";
                }
                yield null;
            }
            case TIME_OUT -> activeOpenShift == null
                    ? "Employee has no active open shift to Time Out."
                    : null;
        };
    }

    private CooldownInfo evaluateCooldown(UUID employeeId, LocalDateTime now) {
        Optional<AttendanceScanLog> lastScan = attendanceScanLogRepository.findFirstByEmployeeIdOrderByScannedAtDesc(employeeId);
        if (lastScan.isEmpty() || lastScan.get().getScannedAt() == null) {
            return new CooldownInfo(false, 0L, null);
        }
        long elapsedSeconds = Duration.between(lastScan.get().getScannedAt(), now).getSeconds();
        if (elapsedSeconds >= 0 && elapsedSeconds < SCAN_COOLDOWN_SECONDS) {
            long remaining = SCAN_COOLDOWN_SECONDS - elapsedSeconds;
            String warning = "Duplicate scan protection: employee was scanned " + elapsedSeconds
                    + "s ago. Wait " + remaining + "s or confirm override.";
            return new CooldownInfo(true, remaining, warning);
        }
        return new CooldownInfo(false, 0L, null);
    }

    private int computeTotalBreakMinutes(UUID attendanceId, AttendanceBreak justClosedBreak) {
        List<AttendanceBreak> allBreaks = attendanceId != null
                ? attendanceBreakRepository.findByAttendanceIdOrderByBreakOutAsc(attendanceId)
                : Collections.emptyList();
        int sum = 0;
        boolean foundClosed = false;
        for (AttendanceBreak b : allBreaks) {
            if (justClosedBreak != null && justClosedBreak.getId() != null && justClosedBreak.getId().equals(b.getId())) {
                sum += justClosedBreak.getDurationMinutes() != null ? justClosedBreak.getDurationMinutes() : 0;
                foundClosed = true;
            } else if (b.getDurationMinutes() != null) {
                sum += b.getDurationMinutes();
            }
        }
        if (!foundClosed && justClosedBreak != null && justClosedBreak.getDurationMinutes() != null) {
            sum += justClosedBreak.getDurationMinutes();
        }
        return sum;
    }

    private int computeNonNegativeMinutes(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            return 0;
        }
        long mins = Duration.between(start, end).toMinutes();
        return (int) Math.max(0L, mins);
    }

    private int computeWorkedMinutes(LocalDateTime timeIn, LocalDateTime timeOut, int totalBreakMinutes) {
        int gross = computeNonNegativeMinutes(timeIn, timeOut);
        return Math.max(0, gross - Math.max(0, totalBreakMinutes));
    }

    private Map<UUID, List<AttendanceBreak>> loadBreaksByAttendanceIds(List<DailyAttendance> attendances) {
        if (attendances == null || attendances.isEmpty()) {
            return Collections.emptyMap();
        }
        List<UUID> ids = attendances.stream()
                .map(DailyAttendance::getId)
                .filter(id -> id != null)
                .collect(Collectors.toList());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        List<AttendanceBreak> allBreaks = attendanceBreakRepository.findByAttendanceIdInOrderByBreakOutAsc(ids);
        Map<UUID, List<AttendanceBreak>> grouped = new HashMap<>();
        for (AttendanceBreak b : allBreaks) {
            if (b.getAttendance() != null && b.getAttendance().getId() != null) {
                grouped.computeIfAbsent(b.getAttendance().getId(), k -> new ArrayList<>()).add(b);
            }
        }
        return grouped;
    }

    private DateRange resolveDateRange(LocalDate date, LocalDate startDate, LocalDate endDate) {
        if (startDate != null || endDate != null) {
            LocalDate effectiveStart = startDate != null ? startDate : endDate;
            LocalDate effectiveEnd = endDate != null ? endDate : startDate;
            if (effectiveEnd.isBefore(effectiveStart)) {
                throw new IllegalArgumentException("endDate cannot be before startDate");
            }
            return new DateRange(effectiveStart, effectiveEnd);
        }
        LocalDate singleDate = date != null ? date : LocalDate.now(clock);
        return new DateRange(singleDate, singleDate);
    }

    private List<String> sanitizeFailedItems(List<String> raw) {
        if (raw == null || raw.isEmpty()) {
            return Collections.emptyList();
        }
        return raw.stream()
                .filter(s -> s != null && !s.trim().isEmpty())
                .map(s -> s.trim().toUpperCase(Locale.ROOT))
                .distinct()
                .collect(Collectors.toList());
    }

    private String serializeFailedItems(List<String> failedItems) {
        if (failedItems == null || failedItems.isEmpty()) {
            return null;
        }
        return String.join(",", failedItems);
    }

    private List<String> deserializeFailedItems(String serialized) {
        if (serialized == null || serialized.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.stream(serialized.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private String buildGmpRemarks(GmpCheckStatus gmpStatus, List<String> failedItems, String remarks) {
        List<String> parts = new ArrayList<>();
        if (failedItems != null && !failedItems.isEmpty()) {
            parts.add("Issues: " + String.join(", ", failedItems));
        }
        if (remarks != null && !remarks.isEmpty()) {
            parts.add(remarks);
        }
        if (parts.isEmpty()) {
            return null;
        }
        return String.join(" | ", parts);
    }

    private String appendRemarks(String existing, String prefix, String addition) {
        if (addition == null || addition.isEmpty()) {
            return existing;
        }
        String labeled = "[" + prefix + "] " + addition;
        if (existing == null || existing.isEmpty()) {
            return labeled;
        }
        return existing + " ; " + labeled;
    }

    private String buildPreviewMessage(AttendanceScanType scanType, boolean requiresGmpCheck) {
        return switch (scanType) {
            case TIME_IN -> requiresGmpCheck
                    ? "Ready for Time In — complete GMP hygiene check."
                    : "Ready for Time In.";
            case BREAK_OUT -> "Ready for Break Out — no GMP check required.";
            case BREAK_IN -> requiresGmpCheck
                    ? "Ready for Break In — complete GMP hygiene re-check."
                    : "Ready for Break In.";
            case TIME_OUT -> "Ready for Time Out — no GMP check required.";
        };
    }

    private DailyAttendanceResponse toDailyAttendanceResponse(DailyAttendance a, List<AttendanceBreak> breaks) {
        DailyAttendanceResponse dto = new DailyAttendanceResponse();
        dto.setId(a.getId());
        if (a.getEmployee() != null) {
            dto.setEmployeeId(a.getEmployee().getId());
            dto.setEmployeeNumber(a.getEmployee().getEmployeeNumber());
            dto.setEmployeeName(formatEmployeeName(a.getEmployee()));
            dto.setRole(a.getEmployee().getRole());
            if (a.getEmployee().getDepartment() != null) {
                dto.setDepartmentId(a.getEmployee().getDepartment().getId());
                dto.setDepartmentName(a.getEmployee().getDepartment().getDeptName());
            }
        }
        dto.setWorkDate(a.getWorkDate());
        dto.setTimeIn(a.getTimeIn());
        dto.setTimeOut(a.getTimeOut());
        dto.setTotalBreakMinutes(a.getTotalBreakMinutes());
        dto.setTotalWorkedMinutes(a.getTotalWorkedMinutes());
        dto.setStatus(a.getStatus());
        dto.setGmpStatus(a.getGmpStatus());
        dto.setGmpRemarks(a.getGmpRemarks());
        dto.setCheckedInByName(formatUserName(a.getCheckedInBy()));
        dto.setCheckedOutByName(formatUserName(a.getCheckedOutBy()));
        dto.setIsManuallyAdjusted(a.getIsManuallyAdjusted());
        dto.setAdjustedByName(formatUserName(a.getAdjustedBy()));
        dto.setAdjustmentReason(a.getAdjustmentReason());
        dto.setBreaks(breaks != null
                ? breaks.stream().map(AttendanceBreakResponse::fromEntity).collect(Collectors.toList())
                : Collections.emptyList());
        dto.setCreatedAt(a.getCreatedAt());
        dto.setUpdatedAt(a.getUpdatedAt());
        return dto;
    }

    private AttendanceScanLogResponse toScanLogResponse(AttendanceScanLog log) {
        AttendanceScanLogResponse dto = new AttendanceScanLogResponse();
        dto.setId(log.getId());
        if (log.getEmployee() != null) {
            dto.setEmployeeId(log.getEmployee().getId());
            dto.setEmployeeNumber(log.getEmployee().getEmployeeNumber());
            dto.setEmployeeName(formatEmployeeName(log.getEmployee()));
            if (log.getEmployee().getDepartment() != null) {
                dto.setDepartmentName(log.getEmployee().getDepartment().getDeptName());
            }
        }
        if (log.getAttendance() != null) {
            dto.setAttendanceId(log.getAttendance().getId());
        }
        dto.setScanType(log.getScanType());
        dto.setModeUsed(log.getModeUsed());
        dto.setScannedAt(log.getScannedAt());
        if (log.getScannedBy() != null) {
            dto.setScannedById(log.getScannedBy().getId());
            dto.setScannedByName(formatUserName(log.getScannedBy()));
        }
        dto.setGmpStatus(log.getGmpStatus());
        dto.setGmpFailedItems(deserializeFailedItems(log.getGmpFailedItems()));
        dto.setRemarks(log.getRemarks());
        dto.setVerificationMethod(log.getVerificationMethod());
        dto.setMatchConfidence(log.getMatchConfidence() != null ? log.getMatchConfidence().doubleValue() : null);
        dto.setLivenessScore(log.getLivenessScore() != null ? log.getLivenessScore().doubleValue() : null);
        return dto;
    }

    private String formatEmployeeName(Employees employee) {
        if (employee == null) return "";
        String first = employee.getFirstName() != null ? employee.getFirstName().trim() : "";
        String last = employee.getLastName() != null ? employee.getLastName().trim() : "";
        return (first + " " + last).trim();
    }

    private String formatUserName(Users user) {
        if (user == null) return null;
        String first = user.getFirstName() != null ? user.getFirstName().trim() : "";
        String last = user.getLastName() != null ? user.getLastName().trim() : "";
        String full = (first + " " + last).trim();
        return full.isEmpty() ? user.getUsername() : full;
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        boolean needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        if (!needsQuotes) return value;
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private record CooldownInfo(boolean active, long remainingSeconds, String warningMessage) {
    }

    private record DateRange(LocalDate startDate, LocalDate endDate) {
    }
}
