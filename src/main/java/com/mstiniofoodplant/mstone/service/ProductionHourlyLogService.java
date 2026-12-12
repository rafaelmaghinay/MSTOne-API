package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.HourlyLogCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.HourlyLogResponse;
import com.mstiniofoodplant.mstone.dto.production.HourlyLogUpdateRequest;
import com.mstiniofoodplant.mstone.dto.production.MissingIntervalDto;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProductionHourlyLogService {

    private final ProductionHourlyLogRepository hourlyLogRepository;
    private final ProductionOrderRepository orderRepository;
    private final LiveChickenReceiptRepository receiptRepository;
    private final ProductionAuditLogRepository auditLogRepository;
    private final EmployeesRepository employeesRepository;
    private final CurrentUserResolver currentUserResolver;

    public ProductionHourlyLogService(
            ProductionHourlyLogRepository hourlyLogRepository,
            ProductionOrderRepository orderRepository,
            LiveChickenReceiptRepository receiptRepository,
            ProductionAuditLogRepository auditLogRepository,
            EmployeesRepository employeesRepository,
            CurrentUserResolver currentUserResolver) {
        this.hourlyLogRepository = hourlyLogRepository;
        this.orderRepository = orderRepository;
        this.receiptRepository = receiptRepository;
        this.auditLogRepository = auditLogRepository;
        this.employeesRepository = employeesRepository;
        this.currentUserResolver = currentUserResolver;
    }

    /**
     * Records a new hourly production log.
     */
    @Transactional
    public HourlyLogResponse createLog(HourlyLogCreateRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionOperateAccess(httpRequest, "Recording hourly production log");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionOrder order = orderRepository.findById(request.getProductionOrderId())
                .orElseThrow(() -> new IllegalArgumentException("Production order not found with ID: " + request.getProductionOrderId()));

        if (order.getStatus() == ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException("Cannot add hourly production logs to a closed production order");
        }

        validateTimeInterval(request.getStartTime(), request.getEndTime());
        checkTimeOverlap(order.getId(), request.getStartTime(), request.getEndTime(), null);

        ProductionHourlyLog log = new ProductionHourlyLog();
        log.setProductionOrder(order);
        log.setStartTime(request.getStartTime());
        log.setEndTime(request.getEndTime());
        log.setTimeSlotLabel(formatTimeSlotLabel(request.getTimeSlotLabel(), request.getStartTime(), request.getEndTime()));

        HourlyLogStatus status = (request.getStatus() != null) ? request.getStatus() : HourlyLogStatus.RECORDED;
        log.setStatus(status);

        int target = (request.getTargetHeads() != null)
                ? request.getTargetHeads()
                : (status == HourlyLogStatus.BREAK ? 0 : ProductionHourlyLog.DEFAULT_HOURLY_RATED_CAPACITY);
        log.setTargetHeads(target);

        int actual = (request.getActualHeads() != null) ? request.getActualHeads() : 0;
        validateProcessedHeadsExcludeDoaAndDaa(order.getId(), actual, 0);
        log.setActualHeads(actual);

        log.setRemarks(request.getRemarks());
        log.setRecordedBy(currentEmployee);
        log.recalculateMetrics();

        ProductionHourlyLog saved = hourlyLogRepository.save(log);

        // Sync order actual processed count
        syncOrderProcessedCount(order);

        recordAuditLog(order, "production_hourly_logs", saved.getId(), "CREATE", currentEmployee,
                "Recorded hourly log " + saved.getTimeSlotLabel() + ": " + saved.getActualHeads() + " heads (Target: " + saved.getTargetHeads() + ")");

        return toResponse(saved);
    }

    /**
     * Updates an existing hourly log.
     */
    @Transactional
    public HourlyLogResponse updateLog(UUID id, HourlyLogUpdateRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionOperateAccess(httpRequest, "Updating hourly production log");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionHourlyLog log = hourlyLogRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Hourly production log not found with ID: " + id));

        ProductionOrder order = log.getProductionOrder();
        if (order.getStatus() == ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException("Cannot update hourly production logs for a closed production order");
        }

        LocalTime start = (request.getStartTime() != null) ? request.getStartTime() : log.getStartTime();
        LocalTime end = (request.getEndTime() != null) ? request.getEndTime() : log.getEndTime();
        validateTimeInterval(start, end);
        checkTimeOverlap(order.getId(), start, end, log.getId());

        if (request.getActualHeads() != null) {
            int existingActual = log.getActualHeads() != null ? log.getActualHeads() : 0;
            validateProcessedHeadsExcludeDoaAndDaa(order.getId(), request.getActualHeads(), existingActual);
        }

        log.setStartTime(start);
        log.setEndTime(end);

        if (request.getTimeSlotLabel() != null) {
            log.setTimeSlotLabel(request.getTimeSlotLabel().trim());
        } else {
            log.setTimeSlotLabel(formatTimeSlotLabel(null, start, end));
        }

        if (request.getStatus() != null) {
            log.setStatus(request.getStatus());
        }

        if (request.getTargetHeads() != null) {
            log.setTargetHeads(request.getTargetHeads());
        } else if (log.getStatus() == HourlyLogStatus.BREAK && log.getTargetHeads() == ProductionHourlyLog.DEFAULT_HOURLY_RATED_CAPACITY) {
            log.setTargetHeads(0);
        }

        if (request.getActualHeads() != null) {
            log.setActualHeads(request.getActualHeads());
        }

        if (request.getRemarks() != null) {
            log.setRemarks(request.getRemarks());
        }

        log.recalculateMetrics();
        ProductionHourlyLog updated = hourlyLogRepository.save(log);

        // Sync order actual processed count
        syncOrderProcessedCount(order);

        recordAuditLog(order, "production_hourly_logs", updated.getId(), "UPDATE", currentEmployee,
                "Updated hourly log " + updated.getTimeSlotLabel() + ": " + updated.getActualHeads() + " heads (Status: " + updated.getStatus() + ")");

        return toResponse(updated);
    }

    /**
     * Deletes an hourly log.
     */
    @Transactional
    public void deleteLog(UUID id, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionOperateAccess(httpRequest, "Deleting hourly production log");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionHourlyLog log = hourlyLogRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Hourly production log not found with ID: " + id));

        ProductionOrder order = log.getProductionOrder();
        if (order.getStatus() == ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException("Cannot delete hourly production logs from a closed production order");
        }

        hourlyLogRepository.delete(log);

        // Sync order actual processed count
        syncOrderProcessedCount(order);

        recordAuditLog(order, "production_hourly_logs", log.getId(), "DELETE", currentEmployee,
                "Deleted hourly log for slot " + log.getTimeSlotLabel());
    }

    /**
     * Retrieves an hourly log by ID.
     */
    @Transactional(readOnly = true)
    public HourlyLogResponse getLogById(UUID id, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing hourly production log");
        ProductionHourlyLog log = hourlyLogRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Hourly production log not found with ID: " + id));
        return toResponse(log);
    }

    /**
     * Lists hourly logs with optional filters.
     */
    @Transactional(readOnly = true)
    public List<HourlyLogResponse> getLogs(
            UUID orderId,
            HourlyLogStatus status,
            LocalTime startTime,
            LocalTime endTime,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Listing hourly production logs");
        return hourlyLogRepository.findFiltered(orderId, status, startTime, endTime).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves complete hourly monitoring details for a production order,
     * including aggregation statistics, targets, variance, and detected missing intervals.
     */
    @Transactional(readOnly = true)
    public OrderHourlyMonitoringResponse getOrderHourlyMonitoring(UUID orderId, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing order hourly monitoring");

        ProductionOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Production order not found with ID: " + orderId));

        List<ProductionHourlyLog> logs = hourlyLogRepository.findByProductionOrderIdOrderByStartTimeAsc(orderId);

        OrderHourlyMonitoringResponse response = new OrderHourlyMonitoringResponse();
        response.setProductionOrderId(order.getId());
        response.setProductionOrderNumber(order.getOrderNumber());
        response.setProductionDate(order.getProductionDate());
        response.setProductionLine(order.getProductionLine());
        response.setOrderStatus(order.getStatus());
        response.setOrderTargetHeads(order.getTargetHeads());
        response.setActualHeadsProcessed(order.getActualHeadsProcessed());

        if (order.getTargetHeads() != null && order.getTargetHeads() > 0) {
            double prog = ((double) order.getActualHeadsProcessed() / order.getTargetHeads()) * 100.0;
            response.setOrderProgressPercentage(BigDecimal.valueOf(prog).setScale(2, RoundingMode.HALF_UP));
        } else {
            response.setOrderProgressPercentage(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }

        int totalHourlyTarget = 0;
        int totalHourlyActual = 0;
        int operatingHours = 0;
        int breakHours = 0;
        int stoppedHours = 0;
        int pendingHours = 0;

        for (ProductionHourlyLog l : logs) {
            totalHourlyTarget += (l.getTargetHeads() != null ? l.getTargetHeads() : 0);
            totalHourlyActual += (l.getActualHeads() != null ? l.getActualHeads() : 0);

            if (l.getStatus() == HourlyLogStatus.RECORDED) {
                operatingHours++;
            } else if (l.getStatus() == HourlyLogStatus.BREAK) {
                breakHours++;
            } else if (l.getStatus() == HourlyLogStatus.STOPPED) {
                stoppedHours++;
            } else if (l.getStatus() == HourlyLogStatus.PENDING) {
                pendingHours++;
            }
        }

        response.setTotalHourlyTargetHeads(totalHourlyTarget);
        response.setTotalHourlyActualHeads(totalHourlyActual);
        response.setTotalVarianceHeads(totalHourlyActual - totalHourlyTarget);

        if (totalHourlyTarget > 0) {
            double rate = ((double) totalHourlyActual / totalHourlyTarget) * 100.0;
            response.setOverallHourlyAchievementRate(BigDecimal.valueOf(rate).setScale(2, RoundingMode.HALF_UP));
        } else {
            response.setOverallHourlyAchievementRate(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }

        response.setTotalLogsRecorded(logs.size());
        response.setOperatingHoursRecorded(operatingHours);
        response.setBreakHours(breakHours);
        response.setStoppedHours(stoppedHours);
        response.setPendingHours(pendingHours);
        response.setLogs(logs.stream().map(this::toResponse).collect(Collectors.toList()));

        // Detect missing intervals
        response.setMissingIntervals(detectMissingIntervals(order, logs));

        return response;
    }

    /**
     * Pre-generates standard 8-hour shift time slots for a daily production order (e.g. 07:00 to 16:00).
     */
    @Transactional
    public List<HourlyLogResponse> generateStandardSlots(
            UUID orderId,
            LocalTime shiftStart,
            Integer operatingHoursCount,
            Integer breakSlotIndex,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionOperateAccess(httpRequest, "Pre-generating production shift slots");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Production order not found with ID: " + orderId));

        if (order.getStatus() == ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException("Cannot generate slots for a closed production order");
        }

        LocalTime start = (shiftStart != null) ? shiftStart : resolvePlannedShiftStart(order);
        int hours = (operatingHoursCount != null && operatingHoursCount > 0) ? operatingHoursCount : 8;
        int breakIndex = (breakSlotIndex != null) ? breakSlotIndex : 4; // default 5th slot is lunch break

        List<ProductionHourlyLog> created = new ArrayList<>();
        LocalTime currentSlotStart = start;

        // An 8-hour shift with 1 hour break has 9 total 1-hour slots
        int totalSlots = hours + 1;

        for (int i = 0; i < totalSlots; i++) {
            LocalTime slotEnd = currentSlotStart.plusHours(1);

            // Check if slot overlaps with any existing record
            List<ProductionHourlyLog> existingOverlaps = hourlyLogRepository.findOverlappingLogs(
                    order.getId(), currentSlotStart, slotEnd, null);

            if (existingOverlaps.isEmpty()) {
                ProductionHourlyLog log = new ProductionHourlyLog();
                log.setProductionOrder(order);
                log.setStartTime(currentSlotStart);
                log.setEndTime(slotEnd);
                log.setTimeSlotLabel(formatTimeSlotLabel(null, currentSlotStart, slotEnd));

                if (i == breakIndex) {
                    log.setStatus(HourlyLogStatus.BREAK);
                    log.setTargetHeads(0);
                    log.setActualHeads(0);
                    log.setRemarks("Scheduled Shift Break");
                } else {
                    log.setStatus(HourlyLogStatus.PENDING);
                    log.setTargetHeads(ProductionHourlyLog.DEFAULT_HOURLY_RATED_CAPACITY);
                    log.setActualHeads(0);
                }

                log.setRecordedBy(currentEmployee);
                log.recalculateMetrics();
                created.add(hourlyLogRepository.save(log));
            }

            currentSlotStart = slotEnd;
        }

        recordAuditLog(order, "production_hourly_logs", order.getId(), "GENERATE_SLOTS", currentEmployee,
                "Pre-generated " + created.size() + " shift hourly slots starting from " + start);

        return created.stream().map(this::toResponse).collect(Collectors.toList());
    }

    private void validateTimeInterval(LocalTime startTime, LocalTime endTime) {
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Start time and end time cannot be null");
        }
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Start time (" + startTime + ") must be strictly before end time (" + endTime + ")");
        }
    }

    private void checkTimeOverlap(UUID orderId, LocalTime startTime, LocalTime endTime, UUID excludeId) {
        List<ProductionHourlyLog> overlaps = hourlyLogRepository.findOverlappingLogs(orderId, startTime, endTime, excludeId);
        if (!overlaps.isEmpty()) {
            ProductionHourlyLog conflict = overlaps.get(0);
            throw new IllegalArgumentException("Time interval " + startTime + " - " + endTime +
                    " overlaps with existing log " + conflict.getTimeSlotLabel() +
                    " (" + conflict.getStartTime() + " - " + conflict.getEndTime() + ")");
        }
    }

    private void validateProcessedHeadsExcludeDoaAndDaa(UUID orderId, int newActualHeads, int existingActualHeads) {
        if (newActualHeads <= 0 || receiptRepository == null) {
            return;
        }
        List<LiveChickenReceipt> receipts = receiptRepository.findByProductionOrderId(orderId);
        if (receipts == null || receipts.isEmpty()) {
            return;
        }

        int totalDelivered = 0;
        int totalDoa = 0;
        int totalDaa = 0;
        int totalAvailable = 0;
        for (LiveChickenReceipt r : receipts) {
            int delivered = r.getDeliveredHeads() != null ? r.getDeliveredHeads() : 0;
            int doa = r.getActualDoa() != null ? r.getActualDoa() : 0;
            int daa = r.getActualDaa() != null ? r.getActualDaa() : 0;
            int computedAvailable = Math.max(0, delivered - doa - daa);
            int available = r.getAvailableHeads() != null
                    ? Math.min(r.getAvailableHeads(), computedAvailable)
                    : computedAvailable;
            totalDelivered += delivered;
            totalDoa += doa;
            totalDaa += daa;
            totalAvailable += available;
        }

        int currentTotal = hourlyLogRepository.sumActualHeadsByProductionOrderId(orderId);
        int projectedTotal = Math.max(0, currentTotal - existingActualHeads) + newActualHeads;

        if (projectedTotal > totalAvailable) {
            throw new IllegalArgumentException(
                    "Total processed heads (" + projectedTotal + ") cannot exceed available live birds for processing (" +
                    totalAvailable + " out of " + totalDelivered + " delivered). DOA (" + totalDoa +
                    ") and DAA (" + totalDaa + ") birds must not be processed or dressed.");
        }
    }

    private void syncOrderProcessedCount(ProductionOrder order) {
        int totalActual = hourlyLogRepository.sumActualHeadsByProductionOrderId(order.getId());
        order.setActualHeadsProcessed(totalActual);
        orderRepository.save(order);
    }

    private List<MissingIntervalDto> detectMissingIntervals(ProductionOrder order, List<ProductionHourlyLog> logs) {
        List<MissingIntervalDto> missing = new ArrayList<>();

        LocalTime shiftStart = resolvePlannedShiftStart(order);
        LocalTime shiftEnd = resolvePlannedShiftEnd(order, shiftStart);

        if (logs.isEmpty()) {
            missing.add(new MissingIntervalDto(shiftStart, shiftEnd,
                    formatTimeSlotLabel(null, shiftStart, shiftEnd),
                    "No hourly production records logged for scheduled shift"));
            return missing;
        }

        // 1. Check gap before first logged slot
        ProductionHourlyLog first = logs.get(0);
        if (shiftStart.isBefore(first.getStartTime())) {
            missing.add(new MissingIntervalDto(shiftStart, first.getStartTime(),
                    formatTimeSlotLabel(null, shiftStart, first.getStartTime()),
                    "Missing production log between shift start and first logged hour"));
        }

        // 2. Check gaps between consecutive logged slots
        for (int i = 0; i < logs.size() - 1; i++) {
            ProductionHourlyLog current = logs.get(i);
            ProductionHourlyLog next = logs.get(i + 1);

            if (current.getEndTime().isBefore(next.getStartTime())) {
                missing.add(new MissingIntervalDto(current.getEndTime(), next.getStartTime(),
                        formatTimeSlotLabel(null, current.getEndTime(), next.getStartTime()),
                        "Unrecorded gap between hourly production intervals"));
            }
        }

        // 3. Check gap after last logged slot up to planned shift end
        ProductionHourlyLog last = logs.get(logs.size() - 1);
        if (last.getEndTime().isBefore(shiftEnd)) {
            missing.add(new MissingIntervalDto(last.getEndTime(), shiftEnd,
                    formatTimeSlotLabel(null, last.getEndTime(), shiftEnd),
                    "Remaining unrecorded interval before scheduled shift end"));
        }

        // 4. Also flag any slots specifically saved as PENDING
        for (ProductionHourlyLog l : logs) {
            if (l.getStatus() == HourlyLogStatus.PENDING) {
                missing.add(new MissingIntervalDto(l.getStartTime(), l.getEndTime(),
                        l.getTimeSlotLabel(),
                        "Pending hourly interval awaiting actual production entry"));
            }
        }

        return missing;
    }

    private LocalTime resolvePlannedShiftStart(ProductionOrder order) {
        ProductionSchedule sched = order.getSchedule();
        if (sched != null && sched.getPlannedStart() != null) {
            return sched.getPlannedStart();
        }
        return LocalTime.of(7, 0); // default plant start time 07:00 AM
    }

    private LocalTime resolvePlannedShiftEnd(ProductionOrder order, LocalTime shiftStart) {
        ProductionSchedule sched = order.getSchedule();
        if (sched != null && sched.getPlannedEnd() != null) {
            return sched.getPlannedEnd();
        }
        return shiftStart.plusHours(9); // standard 8 hours operation + 1 hour break = 9 hours window
    }

    private String formatTimeSlotLabel(String label, LocalTime start, LocalTime end) {
        if (label != null && !label.trim().isEmpty()) {
            return label.trim();
        }
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        return start.format(fmt) + " - " + end.format(fmt);
    }

    private Employees resolveEmployeeSilently(HttpServletRequest httpRequest) {
        if (httpRequest == null) return null;
        try {
            return currentUserResolver.resolveCurrentEmployee(httpRequest);
        } catch (Exception ignored) {
            return null;
        }
    }

    private void recordAuditLog(ProductionOrder order, String entityName, UUID entityId, String action, Employees performedBy, String details) {
        ProductionAuditLog log = new ProductionAuditLog(order, entityName, entityId, action, performedBy, details);
        auditLogRepository.save(log);
    }

    public HourlyLogResponse toResponse(ProductionHourlyLog l) {
        HourlyLogResponse dto = new HourlyLogResponse();
        dto.setId(l.getId());

        if (l.getProductionOrder() != null) {
            dto.setProductionOrderId(l.getProductionOrder().getId());
            dto.setProductionOrderNumber(l.getProductionOrder().getOrderNumber());
            dto.setProductionDate(l.getProductionOrder().getProductionDate());
        }

        dto.setTimeSlotLabel(l.getTimeSlotLabel());
        dto.setStartTime(l.getStartTime());
        dto.setEndTime(l.getEndTime());
        dto.setTargetHeads(l.getTargetHeads());
        dto.setActualHeads(l.getActualHeads());
        dto.setVarianceHeads(l.getVarianceHeads());
        dto.setVariancePercentage(l.getVariancePercentage());
        dto.setTargetAchievementRate(l.getTargetAchievementRate());
        dto.setStatus(l.getStatus());
        dto.setRemarks(l.getRemarks());

        if (l.getRecordedBy() != null) {
            dto.setRecordedById(l.getRecordedBy().getId());
            dto.setRecordedByName(l.getRecordedBy().getFirstName() + " " + l.getRecordedBy().getLastName());
        }

        dto.setCreatedAt(l.getCreatedAt());
        dto.setUpdatedAt(l.getUpdatedAt());
        return dto;
    }
}
