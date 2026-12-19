package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.PagedResponse;
import com.mstiniofoodplant.mstone.dto.face.FaceEmbeddingEntryResponse;
import com.mstiniofoodplant.mstone.dto.gate.GateBatchSyncItemResult;
import com.mstiniofoodplant.mstone.dto.gate.GateBatchSyncRequest;
import com.mstiniofoodplant.mstone.dto.gate.GateBatchSyncResponse;
import com.mstiniofoodplant.mstone.dto.gate.GateCrossingItem;
import com.mstiniofoodplant.mstone.dto.gate.GateDailyEmployeeResponse;
import com.mstiniofoodplant.mstone.dto.gate.GateDailySummaryResponse;
import com.mstiniofoodplant.mstone.dto.gate.GateLogAdjustRequest;
import com.mstiniofoodplant.mstone.dto.gate.GateLogResponse;
import com.mstiniofoodplant.mstone.dto.gate.GateManualLogRequest;
import com.mstiniofoodplant.mstone.dto.gate.GateRosterEntryResponse;
import com.mstiniofoodplant.mstone.dto.gate.GateScanRequest;
import com.mstiniofoodplant.mstone.dto.gate.GateScanResultResponse;
import com.mstiniofoodplant.mstone.enums.GateBatchItemStatus;
import com.mstiniofoodplant.mstone.enums.GateDirection;
import com.mstiniofoodplant.mstone.enums.GateScanMode;
import com.mstiniofoodplant.mstone.model.DailyAttendance;
import com.mstiniofoodplant.mstone.model.EmployeeFaceEmbedding;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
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
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class GateService {

    public static final int DEFAULT_PAGE_SIZE = 50;
    public static final int MAX_PAGE_SIZE = 100;
    public static final long GATE_SCAN_COOLDOWN_SECONDS = 60L;
    public static final long OPEN_SESSION_LOOKBACK_HOURS = 18L;
    public static final long MAX_OFFLINE_PAST_DAYS = 7L;
    public static final long MAX_OFFLINE_FUTURE_MINUTES = 5L;

    public static final String CROSS_CHECK_MATCHED = "MATCHED";
    public static final String CROSS_CHECK_GATE_IN_NO_PLANT_IN = "GATE_IN_NO_PLANT_IN";
    public static final String CROSS_CHECK_PLANT_OUT_STILL_INSIDE_GATE = "PLANT_OUT_STILL_INSIDE_GATE";
    public static final String CROSS_CHECK_PLANT_IN_NO_GATE_IN = "PLANT_IN_NO_GATE_IN";

    private static final Set<String> INACTIVE_EMPLOYMENT_STATUSES = Set.of(
            "INACTIVE", "RESIGNED", "TERMINATED", "SEPARATED", "ARCHIVED"
    );

    private static final Map<String, String> RAW_LOG_SORT_MAP = Map.of(
            "eventTimestamp", "eventTimestamp",
            "workDate", "workDate",
            "direction", "direction",
            "employeeNumber", "employee.employeeNumber",
            "employeeName", "employee.lastName",
            "wasOffline", "wasOffline",
            "syncedAt", "syncedAt"
    );

    private static final DateTimeFormatter CSV_DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter CSV_TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final GateLogRepository gateLogRepository;
    private final DailyAttendanceRepository dailyAttendanceRepository;
    private final EmployeesRepository employeesRepository;
    private final EmployeeFaceEmbeddingRepository employeeFaceEmbeddingRepository;
    private final UsersRepository usersRepository;
    private final CurrentUserResolver currentUserResolver;
    private final Clock clock;

    @Autowired
    public GateService(
            GateLogRepository gateLogRepository,
            DailyAttendanceRepository dailyAttendanceRepository,
            EmployeesRepository employeesRepository,
            EmployeeFaceEmbeddingRepository employeeFaceEmbeddingRepository,
            UsersRepository usersRepository,
            CurrentUserResolver currentUserResolver) {
        this(
                gateLogRepository,
                dailyAttendanceRepository,
                employeesRepository,
                employeeFaceEmbeddingRepository,
                usersRepository,
                currentUserResolver,
                Clock.systemDefaultZone()
        );
    }

    GateService(
            GateLogRepository gateLogRepository,
            DailyAttendanceRepository dailyAttendanceRepository,
            EmployeesRepository employeesRepository,
            EmployeeFaceEmbeddingRepository employeeFaceEmbeddingRepository,
            UsersRepository usersRepository,
            CurrentUserResolver currentUserResolver,
            Clock clock) {
        this.gateLogRepository = gateLogRepository;
        this.dailyAttendanceRepository = dailyAttendanceRepository;
        this.employeesRepository = employeesRepository;
        this.employeeFaceEmbeddingRepository = employeeFaceEmbeddingRepository;
        this.usersRepository = usersRepository;
        this.currentUserResolver = currentUserResolver;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<GateRosterEntryResponse> getGateRoster(HttpServletRequest httpRequest) {
        currentUserResolver.requireGateScanAccess(httpRequest, "Downloading premises gate roster");

        List<Employees> activeEmployees = employeesRepository
                .findByEmploymentStatusIgnoreCaseOrderByEmployeeNumberAsc("ACTIVE");

        List<UUID> employeeIds = activeEmployees.stream()
                .map(Employees::getId)
                .collect(Collectors.toList());

        Map<UUID, List<FaceEmbeddingEntryResponse>> embeddingsByEmployee = new HashMap<>();
        if (!employeeIds.isEmpty() && employeeFaceEmbeddingRepository != null) {
            List<EmployeeFaceEmbedding> activeEmbeddings = employeeFaceEmbeddingRepository
                    .findActiveByEmployeeIds(employeeIds);
            for (EmployeeFaceEmbedding emb : activeEmbeddings) {
                if (emb.getEmployee() == null || emb.getEmployee().getId() == null) continue;
                embeddingsByEmployee
                        .computeIfAbsent(emb.getEmployee().getId(), k -> new ArrayList<>())
                        .add(new FaceEmbeddingEntryResponse(
                                emb.getId(),
                                emb.getPoseLabel(),
                                emb.getEmbeddingModel(),
                                emb.getEmbeddingDim() != null ? emb.getEmbeddingDim() : 0,
                                FaceEnrollmentService.deserializeVector(emb.getEmbeddingVector()),
                                emb.getQualityScore() != null ? emb.getQualityScore().doubleValue() : null,
                                emb.getEnrolledAt()
                        ));
            }
        }

        List<GateRosterEntryResponse> roster = new ArrayList<>(activeEmployees.size());
        for (Employees emp : activeEmployees) {
            Optional<GateLog> latestLog = gateLogRepository
                    .findFirstByEmployeeIdOrderByEventTimestampDesc(emp.getId());

            List<FaceEmbeddingEntryResponse> faceEntries = embeddingsByEmployee
                    .getOrDefault(emp.getId(), Collections.emptyList());

            GateRosterEntryResponse entry = new GateRosterEntryResponse();
            entry.setEmployeeId(emp.getId());
            entry.setEmployeeNumber(emp.getEmployeeNumber());
            entry.setEmployeeName(formatEmployeeName(emp));
            entry.setDepartmentName(emp.getDepartment() != null ? emp.getDepartment().getDeptName() : null);
            entry.setRole(emp.getRole());
            entry.setEmploymentStatus(emp.getEmploymentStatus());
            entry.setFaceEnrolledCount(faceEntries.size());
            entry.setFaceEmbeddings(faceEntries);
            if (latestLog.isPresent()) {
                entry.setLastDirection(latestLog.get().getDirection());
                entry.setLastEventTimestamp(latestLog.get().getEventTimestamp());
            }
            roster.add(entry);
        }
        return roster;
    }

    @Transactional
    public GateScanResultResponse recordScan(GateScanRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireGateScanAccess(httpRequest, "Recording premises gate face scan");
        UUID guardUserId = currentUserResolver.resolveCurrentUserId(httpRequest);
        Users guard = usersRepository.findById(guardUserId).orElse(null);
        return processSingleScan(request, guard);
    }

    @Transactional
    public GateBatchSyncResponse syncOfflineBatch(GateBatchSyncRequest batchRequest, HttpServletRequest httpRequest) {
        currentUserResolver.requireGateScanAccess(httpRequest, "Syncing offline premises gate scans");
        UUID guardUserId = currentUserResolver.resolveCurrentUserId(httpRequest);
        Users guard = usersRepository.findById(guardUserId).orElse(null);

        List<GateScanRequest> incoming = (batchRequest != null && batchRequest.getScans() != null)
                ? new ArrayList<>(batchRequest.getScans())
                : new ArrayList<>();

        // Process chronologically so IN precedes OUT for each employee
        incoming.sort(Comparator.comparing(
                GateScanRequest::getEventTimestamp,
                Comparator.nullsLast(Comparator.naturalOrder())
        ));

        GateBatchSyncResponse response = new GateBatchSyncResponse();
        response.setTotalReceived(incoming.size());

        int savedCount = 0;
        int duplicateCount = 0;
        int rejectedCount = 0;
        List<GateBatchSyncItemResult> results = new ArrayList<>(incoming.size());

        for (GateScanRequest item : incoming) {
            GateBatchSyncItemResult itemResult = new GateBatchSyncItemResult();
            itemResult.setClientEventId(item.getClientEventId());
            itemResult.setEmployeeId(item.getEmployeeId());
            try {
                if (item.getWasOffline() == null) {
                    item.setWasOffline(true);
                }
                GateScanResultResponse scanResult = processSingleScan(item, guard);
                itemResult.setResult(scanResult);
                itemResult.setMessage(scanResult.getMessage());
                if (scanResult.isDuplicateIgnored()) {
                    itemResult.setStatus(GateBatchItemStatus.DUPLICATE_IGNORED);
                    duplicateCount++;
                } else {
                    itemResult.setStatus(GateBatchItemStatus.SAVED);
                    savedCount++;
                }
            } catch (Exception ex) {
                itemResult.setStatus(GateBatchItemStatus.REJECTED);
                itemResult.setMessage(ex.getMessage() != null ? ex.getMessage() : "Scan rejected");
                rejectedCount++;
            }
            results.add(itemResult);
        }

        response.setSavedCount(savedCount);
        response.setDuplicateCount(duplicateCount);
        response.setRejectedCount(rejectedCount);
        response.setResults(results);
        return response;
    }

    private GateScanResultResponse processSingleScan(GateScanRequest request, Users guard) {
        if (request == null) {
            throw new IllegalArgumentException("Gate scan request is required");
        }

        // 1. Idempotency check by clientEventId (guarantees offline retries never duplicate)
        if (request.getClientEventId() != null) {
            Optional<GateLog> existing = gateLogRepository.findByClientEventId(request.getClientEventId());
            if (existing.isPresent()) {
                return toScanResult(existing.get(), false, true, "Duplicate offline event already synced.");
            }
        }

        // 2. Resolve active employee by employeeId matched via on-device facial recognition
        Employees employee = resolveActiveEmployeeById(request.getEmployeeId());

        // 3. Determine authoritative eventTimestamp vs server syncedAt
        LocalDateTime serverNow = LocalDateTime.now(clock);
        boolean wasOffline = Boolean.TRUE.equals(request.getWasOffline());
        LocalDateTime eventTime;
        if (wasOffline && request.getEventTimestamp() != null) {
            validateOfflineTimestamp(request.getEventTimestamp(), serverNow);
            eventTime = request.getEventTimestamp();
        } else {
            eventTime = serverNow;
        }

        // 4. Find latest prior gate crossing for cooldown & AUTO direction resolution
        Optional<GateLog> priorLog = wasOffline
                ? gateLogRepository.findFirstByEmployeeIdAndEventTimestampBeforeOrderByEventTimestampDesc(
                        employee.getId(), eventTime.plusSeconds(1))
                : gateLogRepository.findFirstByEmployeeIdOrderByEventTimestampDesc(employee.getId());

        if (priorLog.isPresent() && !Boolean.TRUE.equals(request.getBypassCooldown())) {
            long elapsedSeconds = Math.abs(Duration.between(priorLog.get().getEventTimestamp(), eventTime).getSeconds());
            if (elapsedSeconds < GATE_SCAN_COOLDOWN_SECONDS) {
                long remaining = GATE_SCAN_COOLDOWN_SECONDS - elapsedSeconds;
                throw new IllegalStateException(
                        "Duplicate scan protection: " + formatEmployeeName(employee)
                                + " was scanned " + elapsedSeconds + "s ago. Wait " + remaining + "s or override."
                );
            }
        }

        // 5. Resolve direction (AUTO vs MANUAL_OVERRIDE) and night-shift workDate
        boolean hasRecentIn = priorLog.isPresent()
                && priorLog.get().getDirection() == GateDirection.IN
                && !isPriorCrossingStale(priorLog.get().getEventTimestamp(), eventTime);

        GateScanMode modeUsed = request.getOverrideDirection() != null
                ? GateScanMode.MANUAL_OVERRIDE
                : GateScanMode.AUTO;

        GateDirection direction = request.getOverrideDirection() != null
                ? request.getOverrideDirection()
                : (hasRecentIn ? GateDirection.OUT : GateDirection.IN);

        LocalDate workDate = (direction == GateDirection.OUT && hasRecentIn && priorLog.get().getWorkDate() != null)
                ? priorLog.get().getWorkDate()
                : eventTime.toLocalDate();

        GateLog log = new GateLog();
        log.setClientEventId(request.getClientEventId() != null ? request.getClientEventId() : UUID.randomUUID());
        log.setEmployee(employee);
        log.setWorkDate(workDate);
        log.setDirection(direction);
        log.setModeUsed(modeUsed);
        log.setEventTimestamp(eventTime);
        log.setSyncedAt(serverNow);
        log.setWasOffline(wasOffline);
        log.setScannedBy(guard);
        log.setRemarks(trimToNull(request.getRemarks()));
        log.setVerificationMethod(normalizeVerificationMethod(request.getVerificationMethod()));
        log.setMatchConfidence(toScaledScore(request.getMatchConfidence()));
        log.setLivenessScore(toScaledScore(request.getLivenessScore()));
        log.setIsManuallyAdjusted(false);

        GateLog saved = gateLogRepository.save(log);
        String msg = direction == GateDirection.IN
                ? "Gate IN recorded for " + formatEmployeeName(employee) + "."
                : "Gate OUT recorded for " + formatEmployeeName(employee) + ".";
        return toScanResult(saved, true, false, msg);
    }

    @Transactional(readOnly = true)
    public List<GateLogResponse> getMyTodayScans(HttpServletRequest httpRequest) {
        currentUserResolver.requireGateScanAccess(httpRequest, "Viewing today's security gate scans");
        UUID guardUserId = currentUserResolver.resolveCurrentUserId(httpRequest);

        LocalDate today = LocalDate.now(clock);
        return gateLogRepository
                .findTop50ByScannedByIdAndEventTimestampBetweenOrderByEventTimestampDesc(
                        guardUserId,
                        today.atStartOfDay(),
                        today.atTime(LocalTime.MAX)
                )
                .stream()
                .map(this::toGateLogResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PagedResponse<GateLogResponse> getGateLogsPaged(
            LocalDate date,
            LocalDate startDate,
            LocalDate endDate,
            UUID departmentId,
            GateDirection direction,
            Boolean offlineOnly,
            String search,
            int page,
            int size,
            String sortBy,
            String sortDir,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireGateViewAccess(httpRequest, "Viewing raw premises gate logs");

        DateRange range = resolveDateRange(date, startDate, endDate);
        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);

        String requestedSortKey = (sortBy != null && RAW_LOG_SORT_MAP.containsKey(sortBy)) ? sortBy : "eventTimestamp";
        String mappedSortField = RAW_LOG_SORT_MAP.get(requestedSortKey);
        Sort.Direction dir = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String safeSortDir = dir == Sort.Direction.ASC ? "asc" : "desc";

        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(dir, mappedSortField));
        Page<GateLog> logPage = gateLogRepository.searchGateLogsPaged(
                range.startDate, range.endDate, departmentId, direction, offlineOnly, search, pageable
        );

        List<GateLogResponse> content = logPage.getContent().stream()
                .map(this::toGateLogResponse)
                .collect(Collectors.toList());

        return PagedResponse.fromPage(logPage, content, requestedSortKey, safeSortDir);
    }

    @Transactional(readOnly = true)
    public PagedResponse<GateDailyEmployeeResponse> getDailyGateSummariesPaged(
            LocalDate date,
            LocalDate startDate,
            LocalDate endDate,
            UUID departmentId,
            String premisesStatus,
            String crossCheckStatus,
            String search,
            int page,
            int size,
            String sortBy,
            String sortDir,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireGateViewAccess(httpRequest, "Viewing daily premises gate summary");

        DateRange range = resolveDateRange(date, startDate, endDate);
        List<GateDailyEmployeeResponse> rows = buildDailySummariesWithCrossCheck(
                range.startDate, range.endDate, departmentId, premisesStatus, crossCheckStatus, search
        );

        String safeSortBy = (sortBy != null && !sortBy.isBlank()) ? sortBy : "firstGateIn";
        boolean asc = "asc".equalsIgnoreCase(sortDir);
        Comparator<GateDailyEmployeeResponse> comparator = buildDailySummaryComparator(safeSortBy);
        rows.sort(asc ? comparator : comparator.reversed());

        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
        int fromIndex = Math.min(safePage * safeSize, rows.size());
        int toIndex = Math.min(fromIndex + safeSize, rows.size());
        List<GateDailyEmployeeResponse> pageSlice = rows.subList(fromIndex, toIndex);

        Page<GateDailyEmployeeResponse> pageObj = new PageImpl<>(
                pageSlice,
                PageRequest.of(safePage, safeSize),
                rows.size()
        );
        return PagedResponse.fromPage(pageObj, pageSlice, safeSortBy, asc ? "asc" : "desc");
    }

    @Transactional(readOnly = true)
    public GateDailySummaryResponse getDailySummary(LocalDate date, HttpServletRequest httpRequest) {
        currentUserResolver.requireGateViewAccess(httpRequest, "Viewing daily premises gate KPIs");

        LocalDate targetDate = date != null ? date : LocalDate.now(clock);
        List<GateLog> logs = gateLogRepository.findByWorkDateOrderByEventTimestampAsc(targetDate);
        List<GateDailyEmployeeResponse> dailyRows = buildDailySummariesWithCrossCheck(
                targetDate, targetDate, null, null, null, null
        );

        long totalEntered = 0;
        long currentlyInside = 0;
        long exited = 0;
        long crossCheckMismatches = 0;

        for (GateDailyEmployeeResponse row : dailyRows) {
            if (row.getFirstGateIn() != null) {
                totalEntered++;
            }
            if ("INSIDE".equals(row.getCurrentPremisesStatus())) {
                currentlyInside++;
            } else if ("OUTSIDE".equals(row.getCurrentPremisesStatus())) {
                exited++;
            }
            if (!CROSS_CHECK_MATCHED.equals(row.getCrossCheckStatus())) {
                crossCheckMismatches++;
            }
        }

        long offlineCount = logs.stream().filter(l -> Boolean.TRUE.equals(l.getWasOffline())).count();
        long totalActiveEmployees = employeesRepository.countByEmploymentStatusIgnoreCase("ACTIVE");

        GateDailySummaryResponse summary = new GateDailySummaryResponse();
        summary.setDate(targetDate);
        summary.setTotalActiveEmployees(totalActiveEmployees);
        summary.setTotalEnteredCount(totalEntered);
        summary.setCurrentlyInsideCount(currentlyInside);
        summary.setExitedCount(exited);
        summary.setTotalCrossingsCount(logs.size());
        summary.setOfflineSyncedCount(offlineCount);
        summary.setCrossCheckMismatchCount(crossCheckMismatches);
        return summary;
    }

    @Transactional
    public GateLogResponse adjustGateLog(UUID logId, GateLogAdjustRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireGateManageAccess(httpRequest, "Adjusting premises gate log");
        if (request == null || request.getAdjustmentReason() == null || request.getAdjustmentReason().trim().isEmpty()) {
            throw new IllegalArgumentException("Adjustment reason is required");
        }

        GateLog log = gateLogRepository.findById(logId)
                .orElseThrow(() -> new NoSuchElementException("Gate log record not found"));

        if (request.getDirection() != null) {
            log.setDirection(request.getDirection());
        }
        if (request.getEventTimestamp() != null) {
            log.setEventTimestamp(request.getEventTimestamp());
            log.setWorkDate(request.getEventTimestamp().toLocalDate());
        }
        if (request.getRemarks() != null) {
            log.setRemarks(trimToNull(request.getRemarks()));
        }

        UUID adjusterId = currentUserResolver.resolveCurrentUserId(httpRequest);
        Users adjuster = usersRepository.findById(adjusterId).orElse(null);

        log.setIsManuallyAdjusted(true);
        log.setAdjustedBy(adjuster);
        log.setAdjustmentReason(request.getAdjustmentReason().trim());

        return toGateLogResponse(gateLogRepository.save(log));
    }

    @Transactional
    public GateLogResponse createManualGateLog(GateManualLogRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireGateManageAccess(httpRequest, "Creating manual premises gate log");
        if (request == null || request.getEmployeeId() == null || request.getDirection() == null) {
            throw new IllegalArgumentException("Employee ID and direction are required");
        }
        if (request.getAdjustmentReason() == null || request.getAdjustmentReason().trim().isEmpty()) {
            throw new IllegalArgumentException("Adjustment reason is required");
        }

        Employees employee = employeesRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new NoSuchElementException("Employee not found"));

        UUID adjusterId = currentUserResolver.resolveCurrentUserId(httpRequest);
        Users adjuster = usersRepository.findById(adjusterId).orElse(null);

        LocalDateTime serverNow = LocalDateTime.now(clock);
        LocalDateTime eventTime = request.getEventTimestamp() != null ? request.getEventTimestamp() : serverNow;

        GateLog log = new GateLog();
        log.setClientEventId(UUID.randomUUID());
        log.setEmployee(employee);
        log.setWorkDate(eventTime.toLocalDate());
        log.setDirection(request.getDirection());
        log.setModeUsed(GateScanMode.MANUAL_OVERRIDE);
        log.setEventTimestamp(eventTime);
        log.setSyncedAt(serverNow);
        log.setWasOffline(false);
        log.setScannedBy(adjuster);
        log.setRemarks(trimToNull(request.getRemarks()));
        log.setIsManuallyAdjusted(true);
        log.setAdjustedBy(adjuster);
        log.setAdjustmentReason(request.getAdjustmentReason().trim());

        return toGateLogResponse(gateLogRepository.save(log));
    }

    @Transactional(readOnly = true)
    public byte[] exportGateCsv(
            String view,
            LocalDate date,
            LocalDate startDate,
            LocalDate endDate,
            UUID departmentId,
            GateDirection direction,
            String premisesStatus,
            String crossCheckStatus,
            Boolean offlineOnly,
            String search,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireGateViewAccess(httpRequest, "Exporting premises gate logs");

        DateRange range = resolveDateRange(date, startDate, endDate);
        StringBuilder csv = new StringBuilder();

        if ("logs".equalsIgnoreCase(view)) {
            List<GateLog> logs = gateLogRepository.searchGateLogsAll(
                    range.startDate, range.endDate, departmentId, direction, offlineOnly, search,
                    Sort.by(Sort.Direction.ASC, "workDate", "eventTimestamp")
            );
            csv.append("Work Date,Employee #,Employee Name,Department,Direction,Event Time,Mode,Offline Synced,Synced At,Guard,Remarks,Manually Adjusted\n");
            for (GateLog log : logs) {
                Employees emp = log.getEmployee();
                csv.append(escapeCsv(log.getWorkDate() != null ? log.getWorkDate().toString() : "")).append(',')
                        .append(escapeCsv(emp != null ? emp.getEmployeeNumber() : "")).append(',')
                        .append(escapeCsv(emp != null ? formatEmployeeName(emp) : "")).append(',')
                        .append(escapeCsv(emp != null && emp.getDepartment() != null ? emp.getDepartment().getDeptName() : "")).append(',')
                        .append(escapeCsv(log.getDirection() != null ? log.getDirection().name() : "")).append(',')
                        .append(escapeCsv(log.getEventTimestamp() != null ? log.getEventTimestamp().format(CSV_DT_FMT) : "")).append(',')
                        .append(escapeCsv(log.getModeUsed() != null ? log.getModeUsed().name() : "")).append(',')
                        .append(Boolean.TRUE.equals(log.getWasOffline()) ? "Yes" : "No").append(',')
                        .append(escapeCsv(log.getSyncedAt() != null ? log.getSyncedAt().format(CSV_DT_FMT) : "")).append(',')
                        .append(escapeCsv(formatUserName(log.getScannedBy()))).append(',')
                        .append(escapeCsv(log.getRemarks())).append(',')
                        .append(Boolean.TRUE.equals(log.getIsManuallyAdjusted()) ? "Yes" : "No")
                        .append('\n');
            }
        } else {
            List<GateDailyEmployeeResponse> rows = buildDailySummariesWithCrossCheck(
                    range.startDate, range.endDate, departmentId, premisesStatus, crossCheckStatus, search
            );
            rows.sort(buildDailySummaryComparator("workDate").thenComparing(buildDailySummaryComparator("employeeNumber")));
            csv.append("Work Date,Employee #,Employee Name,Department,First Gate IN,Last Gate OUT,Crossings,Gate Status,Plant Time In,Plant Time Out,Plant GMP Status,Cross-Check Status,Offline Scans\n");
            for (GateDailyEmployeeResponse row : rows) {
                String crossingsText = row.getCrossings().stream()
                        .map(c -> (c.getEventTimestamp() != null ? c.getEventTimestamp().format(CSV_TIME_FMT) : "")
                                + " " + c.getDirection().name())
                        .collect(Collectors.joining(" -> "));
                csv.append(escapeCsv(row.getWorkDate() != null ? row.getWorkDate().toString() : "")).append(',')
                        .append(escapeCsv(row.getEmployeeNumber())).append(',')
                        .append(escapeCsv(row.getEmployeeName())).append(',')
                        .append(escapeCsv(row.getDepartmentName())).append(',')
                        .append(escapeCsv(row.getFirstGateIn() != null ? row.getFirstGateIn().format(CSV_DT_FMT) : "")).append(',')
                        .append(escapeCsv(row.getLastGateOut() != null ? row.getLastGateOut().format(CSV_DT_FMT) : "")).append(',')
                        .append(escapeCsv(crossingsText)).append(',')
                        .append(escapeCsv(row.getCurrentPremisesStatus())).append(',')
                        .append(escapeCsv(row.getPlantTimeIn() != null ? row.getPlantTimeIn().format(CSV_DT_FMT) : "")).append(',')
                        .append(escapeCsv(row.getPlantTimeOut() != null ? row.getPlantTimeOut().format(CSV_DT_FMT) : "")).append(',')
                        .append(escapeCsv(row.getPlantGmpStatus() != null ? row.getPlantGmpStatus().name() : "")).append(',')
                        .append(escapeCsv(row.getCrossCheckLabel())).append(',')
                        .append(row.isHasOfflineScans() ? "Yes" : "No")
                        .append('\n');
            }
        }

        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    // =========================================================================
    // DAILY SUMMARY + PLANT GMP CROSS-CHECK BUILDER
    // =========================================================================

    private List<GateDailyEmployeeResponse> buildDailySummariesWithCrossCheck(
            LocalDate startDate,
            LocalDate endDate,
            UUID departmentId,
            String premisesStatusFilter,
            String crossCheckFilter,
            String search) {
        List<GateLog> gateLogs = gateLogRepository.findByWorkDateBetweenOrderByEventTimestampAsc(startDate, endDate);
        List<DailyAttendance> plantAttendances = dailyAttendanceRepository.findByWorkDateBetween(startDate, endDate);

        Map<EmployeeDayKey, List<GateLog>> logsByKey = new LinkedHashMap<>();
        Map<EmployeeDayKey, Employees> employeesByKey = new HashMap<>();
        for (GateLog log : gateLogs) {
            if (log.getEmployee() == null || log.getWorkDate() == null) continue;
            EmployeeDayKey key = new EmployeeDayKey(log.getEmployee().getId(), log.getWorkDate());
            logsByKey.computeIfAbsent(key, k -> new ArrayList<>()).add(log);
            employeesByKey.putIfAbsent(key, log.getEmployee());
        }

        Map<EmployeeDayKey, DailyAttendance> plantByKey = new HashMap<>();
        for (DailyAttendance att : plantAttendances) {
            if (att.getEmployee() == null || att.getWorkDate() == null) continue;
            EmployeeDayKey key = new EmployeeDayKey(att.getEmployee().getId(), att.getWorkDate());
            plantByKey.merge(key, att, (existing, candidate) ->
                    (candidate.getTimeIn() != null && (existing.getTimeIn() == null || candidate.getTimeIn().isAfter(existing.getTimeIn())))
                            ? candidate : existing);
            employeesByKey.putIfAbsent(key, att.getEmployee());
        }

        String normalizedSearch = search != null ? search.trim().toLowerCase(Locale.ROOT) : "";
        List<GateDailyEmployeeResponse> results = new ArrayList<>();

        for (Map.Entry<EmployeeDayKey, Employees> entry : employeesByKey.entrySet()) {
            EmployeeDayKey key = entry.getKey();
            Employees emp = entry.getValue();

            if (departmentId != null) {
                if (emp.getDepartment() == null || !departmentId.equals(emp.getDepartment().getId())) {
                    continue;
                }
            }
            if (!normalizedSearch.isEmpty() && !matchesEmployeeSearch(emp, normalizedSearch)) {
                continue;
            }

            List<GateLog> empLogs = logsByKey.getOrDefault(key, List.of());
            DailyAttendance plant = plantByKey.get(key);

            GateDailyEmployeeResponse dto = new GateDailyEmployeeResponse();
            dto.setEmployeeId(emp.getId());
            dto.setEmployeeNumber(emp.getEmployeeNumber());
            dto.setEmployeeName(formatEmployeeName(emp));
            dto.setRole(emp.getRole());
            if (emp.getDepartment() != null) {
                dto.setDepartmentId(emp.getDepartment().getId());
                dto.setDepartmentName(emp.getDepartment().getDeptName());
            }
            dto.setWorkDate(key.workDate);

            LocalDateTime firstIn = null;
            LocalDateTime lastOut = null;
            boolean hasOffline = false;
            List<GateCrossingItem> crossings = new ArrayList<>(empLogs.size());

            for (GateLog l : empLogs) {
                if (l.getDirection() == GateDirection.IN && firstIn == null) {
                    firstIn = l.getEventTimestamp();
                }
                if (l.getDirection() == GateDirection.OUT) {
                    lastOut = l.getEventTimestamp();
                }
                if (Boolean.TRUE.equals(l.getWasOffline())) {
                    hasOffline = true;
                }
                GateCrossingItem item = new GateCrossingItem();
                item.setLogId(l.getId());
                item.setDirection(l.getDirection());
                item.setEventTimestamp(l.getEventTimestamp());
                item.setModeUsed(l.getModeUsed());
                item.setWasOffline(Boolean.TRUE.equals(l.getWasOffline()));
                item.setRemarks(l.getRemarks());
                crossings.add(item);
            }

            String premisesStatus;
            if (empLogs.isEmpty()) {
                premisesStatus = "NO_GATE_SCAN";
            } else {
                GateLog latest = empLogs.get(empLogs.size() - 1);
                premisesStatus = latest.getDirection() == GateDirection.IN ? "INSIDE" : "OUTSIDE";
            }

            dto.setFirstGateIn(firstIn);
            dto.setLastGateOut(lastOut);
            dto.setCrossingCount(empLogs.size());
            dto.setCurrentPremisesStatus(premisesStatus);
            dto.setHasOfflineScans(hasOffline);
            dto.setCrossings(crossings);

            if (plant != null) {
                dto.setPlantAttendanceId(plant.getId());
                dto.setPlantTimeIn(plant.getTimeIn());
                dto.setPlantTimeOut(plant.getTimeOut());
                dto.setPlantStatus(plant.getStatus());
                dto.setPlantGmpStatus(plant.getGmpStatus());
            }

            CrossCheckOutcome crossCheck = evaluatePlantCrossCheck(firstIn != null, premisesStatus, plant);
            dto.setCrossCheckStatus(crossCheck.code);
            dto.setCrossCheckLabel(crossCheck.label);

            if (premisesStatusFilter != null && !premisesStatusFilter.isBlank()
                    && !premisesStatusFilter.equalsIgnoreCase(premisesStatus)) {
                continue;
            }
            if (crossCheckFilter != null && !crossCheckFilter.isBlank()) {
                if ("MISMATCH".equalsIgnoreCase(crossCheckFilter)) {
                    if (CROSS_CHECK_MATCHED.equals(crossCheck.code)) continue;
                } else if (!crossCheckFilter.equalsIgnoreCase(crossCheck.code)) {
                    continue;
                }
            }

            results.add(dto);
        }

        return results;
    }

    private CrossCheckOutcome evaluatePlantCrossCheck(
            boolean hasGateIn,
            String premisesStatus,
            DailyAttendance plant) {
        if (hasGateIn && plant != null) {
            if (plant.getTimeOut() != null && "INSIDE".equals(premisesStatus)) {
                return new CrossCheckOutcome(
                        CROSS_CHECK_PLANT_OUT_STILL_INSIDE_GATE,
                        "Plant Out — Still Inside Gate"
                );
            }
            return new CrossCheckOutcome(CROSS_CHECK_MATCHED, "Matched");
        }
        if (hasGateIn) {
            return new CrossCheckOutcome(
                    CROSS_CHECK_GATE_IN_NO_PLANT_IN,
                    "On Premises — No Plant Time In"
            );
        }
        return new CrossCheckOutcome(
                CROSS_CHECK_PLANT_IN_NO_GATE_IN,
                "Plant Time In — Missing Gate Entry"
        );
    }

    private Comparator<GateDailyEmployeeResponse> buildDailySummaryComparator(String sortBy) {
        return switch (sortBy) {
            case "employeeNumber" -> Comparator.comparing(
                    r -> r.getEmployeeNumber() != null ? r.getEmployeeNumber() : "",
                    String.CASE_INSENSITIVE_ORDER);
            case "employeeName" -> Comparator.comparing(
                    r -> r.getEmployeeName() != null ? r.getEmployeeName() : "",
                    String.CASE_INSENSITIVE_ORDER);
            case "workDate" -> Comparator.comparing(
                    GateDailyEmployeeResponse::getWorkDate,
                    Comparator.nullsLast(Comparator.naturalOrder()));
            case "lastGateOut" -> Comparator.comparing(
                    GateDailyEmployeeResponse::getLastGateOut,
                    Comparator.nullsLast(Comparator.naturalOrder()));
            case "currentPremisesStatus" -> Comparator.comparing(
                    r -> r.getCurrentPremisesStatus() != null ? r.getCurrentPremisesStatus() : "");
            case "crossCheckStatus" -> Comparator.comparing(
                    r -> r.getCrossCheckStatus() != null ? r.getCrossCheckStatus() : "");
            case "crossingCount" -> Comparator.comparingInt(GateDailyEmployeeResponse::getCrossingCount);
            default -> Comparator.comparing(
                    GateDailyEmployeeResponse::getFirstGateIn,
                    Comparator.nullsLast(Comparator.naturalOrder()));
        };
    }

    // =========================================================================
    // VALIDATION & MAPPING HELPERS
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
                    + " is not active (" + empStatus + ") and cannot cross the gate");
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

    private void validateOfflineTimestamp(LocalDateTime eventTimestamp, LocalDateTime serverNow) {
        if (eventTimestamp.isAfter(serverNow.plusMinutes(MAX_OFFLINE_FUTURE_MINUTES))) {
            throw new IllegalArgumentException("Offline scan timestamp is too far in the future. Check device clock.");
        }
        if (eventTimestamp.isBefore(serverNow.minusDays(MAX_OFFLINE_PAST_DAYS))) {
            throw new IllegalArgumentException("Offline scan timestamp is older than " + MAX_OFFLINE_PAST_DAYS + " days.");
        }
    }

    private boolean isPriorCrossingStale(LocalDateTime priorTime, LocalDateTime currentTime) {
        if (priorTime == null || currentTime == null) return true;
        long hours = Duration.between(priorTime, currentTime).toHours();
        return hours >= OPEN_SESSION_LOOKBACK_HOURS || hours < 0;
    }

    private boolean matchesEmployeeSearch(Employees emp, String lowerQuery) {
        String num = emp.getEmployeeNumber() != null ? emp.getEmployeeNumber().toLowerCase(Locale.ROOT) : "";
        String full = formatEmployeeName(emp).toLowerCase(Locale.ROOT);
        return num.contains(lowerQuery) || full.contains(lowerQuery);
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

    private GateScanResultResponse toScanResult(GateLog log, boolean recorded, boolean duplicateIgnored, String message) {
        GateScanResultResponse res = new GateScanResultResponse();
        res.setRecorded(recorded);
        res.setDuplicateIgnored(duplicateIgnored);
        res.setGateLogId(log.getId());
        res.setClientEventId(log.getClientEventId());
        if (log.getEmployee() != null) {
            res.setEmployeeId(log.getEmployee().getId());
            res.setEmployeeNumber(log.getEmployee().getEmployeeNumber());
            res.setEmployeeName(formatEmployeeName(log.getEmployee()));
            if (log.getEmployee().getDepartment() != null) {
                res.setDepartmentName(log.getEmployee().getDepartment().getDeptName());
            }
        }
        res.setWorkDate(log.getWorkDate());
        res.setDirection(log.getDirection());
        res.setModeUsed(log.getModeUsed());
        res.setEventTimestamp(log.getEventTimestamp());
        res.setSyncedAt(log.getSyncedAt());
        res.setWasOffline(Boolean.TRUE.equals(log.getWasOffline()));
        res.setScannedByName(formatUserName(log.getScannedBy()));
        res.setRemarks(log.getRemarks());
        res.setVerificationMethod(log.getVerificationMethod());
        res.setMatchConfidence(log.getMatchConfidence() != null ? log.getMatchConfidence().doubleValue() : null);
        res.setLivenessScore(log.getLivenessScore() != null ? log.getLivenessScore().doubleValue() : null);
        res.setMessage(message);
        return res;
    }

    private GateLogResponse toGateLogResponse(GateLog log) {
        GateLogResponse dto = new GateLogResponse();
        dto.setId(log.getId());
        dto.setClientEventId(log.getClientEventId());
        if (log.getEmployee() != null) {
            dto.setEmployeeId(log.getEmployee().getId());
            dto.setEmployeeNumber(log.getEmployee().getEmployeeNumber());
            dto.setEmployeeName(formatEmployeeName(log.getEmployee()));
            dto.setRole(log.getEmployee().getRole());
            if (log.getEmployee().getDepartment() != null) {
                dto.setDepartmentId(log.getEmployee().getDepartment().getId());
                dto.setDepartmentName(log.getEmployee().getDepartment().getDeptName());
            }
        }
        dto.setWorkDate(log.getWorkDate());
        dto.setDirection(log.getDirection());
        dto.setModeUsed(log.getModeUsed());
        dto.setEventTimestamp(log.getEventTimestamp());
        dto.setSyncedAt(log.getSyncedAt());
        dto.setWasOffline(log.getWasOffline());
        if (log.getScannedBy() != null) {
            dto.setScannedById(log.getScannedBy().getId());
            dto.setScannedByName(formatUserName(log.getScannedBy()));
        }
        dto.setRemarks(log.getRemarks());
        dto.setVerificationMethod(log.getVerificationMethod());
        dto.setMatchConfidence(log.getMatchConfidence() != null ? log.getMatchConfidence().doubleValue() : null);
        dto.setLivenessScore(log.getLivenessScore() != null ? log.getLivenessScore().doubleValue() : null);
        dto.setIsManuallyAdjusted(log.getIsManuallyAdjusted());
        dto.setAdjustedByName(formatUserName(log.getAdjustedBy()));
        dto.setAdjustmentReason(log.getAdjustmentReason());
        dto.setCreatedAt(log.getCreatedAt());
        dto.setUpdatedAt(log.getUpdatedAt());
        return dto;
    }

    private String formatEmployeeName(Employees emp) {
        if (emp == null) return "";
        String first = emp.getFirstName() != null ? emp.getFirstName().trim() : "";
        String last = emp.getLastName() != null ? emp.getLastName().trim() : "";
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

    private record DateRange(LocalDate startDate, LocalDate endDate) {
    }

    private record EmployeeDayKey(UUID employeeId, LocalDate workDate) {
    }

    private record CrossCheckOutcome(String code, String label) {
    }
}
