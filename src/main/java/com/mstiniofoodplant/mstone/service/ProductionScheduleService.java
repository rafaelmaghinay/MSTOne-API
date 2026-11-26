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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProductionScheduleService {

    private final ProductionScheduleRepository scheduleRepository;
    private final ProductionOrderRepository orderRepository;
    private final ProductionAuditLogRepository auditLogRepository;
    private final EmployeesRepository employeesRepository;
    private final CurrentUserResolver currentUserResolver;

    public ProductionScheduleService(
            ProductionScheduleRepository scheduleRepository,
            ProductionOrderRepository orderRepository,
            ProductionAuditLogRepository auditLogRepository,
            EmployeesRepository employeesRepository,
            CurrentUserResolver currentUserResolver) {
        this.scheduleRepository = scheduleRepository;
        this.orderRepository = orderRepository;
        this.auditLogRepository = auditLogRepository;
        this.employeesRepository = employeesRepository;
        this.currentUserResolver = currentUserResolver;
    }

    /**
     * Creates a new production schedule.
     */
    @Transactional
    public ProductionScheduleResponse createSchedule(ProductionScheduleCreateRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionScheduleAccess(httpRequest, "Creating production schedule");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        Employees supervisor = null;
        if (request.getSupervisorId() != null) {
            supervisor = employeesRepository.findById(request.getSupervisorId())
                    .orElseThrow(() -> new IllegalArgumentException("Supervisor not found with ID: " + request.getSupervisorId()));
        } else if (currentEmployee != null) {
            supervisor = currentEmployee;
        }

        Employees lineLeader = null;
        if (request.getLineLeaderId() != null) {
            lineLeader = employeesRepository.findById(request.getLineLeaderId())
                    .orElseThrow(() -> new IllegalArgumentException("Line Leader not found with ID: " + request.getLineLeaderId()));
        }

        int year = request.getProductionDate() != null ? request.getProductionDate().getYear() : LocalDate.now().getYear();
        String scheduleNumber = generateScheduleNumber(year);

        ProductionSchedule schedule = new ProductionSchedule();
        schedule.setScheduleNumber(scheduleNumber);
        schedule.setProductionDate(request.getProductionDate());
        schedule.setTargetHeads(request.getTargetHeads());
        schedule.setPlannedStart(request.getPlannedStart());
        schedule.setPlannedEnd(request.getPlannedEnd());
        schedule.setProductionLine(request.getProductionLine() != null ? request.getProductionLine() : "Line 1");
        schedule.setLineLeader(lineLeader);
        schedule.setSupervisor(supervisor);
        schedule.setStatus(ProductionScheduleStatus.SCHEDULED);
        schedule.setRemarks(request.getRemarks());
        schedule.setCreatedBy(currentEmployee);

        ProductionSchedule saved = scheduleRepository.save(schedule);

        // Audit log
        recordAuditLog(null, "production_schedules", saved.getId(), "CREATE", currentEmployee,
                "Created production schedule " + saved.getScheduleNumber() + " with target " + saved.getTargetHeads() + " heads.");

        return toResponse(saved);
    }

    /**
     * Updates an existing production schedule.
     */
    @Transactional
    public ProductionScheduleResponse updateSchedule(UUID id, ProductionScheduleUpdateRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionScheduleAccess(httpRequest, "Updating production schedule");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionSchedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Production schedule not found with ID: " + id));

        if (schedule.getStatus() == ProductionScheduleStatus.CANCELLED) {
            throw new IllegalStateException("Cannot modify a cancelled production schedule");
        }

        if (request.getProductionDate() != null) {
            schedule.setProductionDate(request.getProductionDate());
        }
        if (request.getTargetHeads() != null) {
            schedule.setTargetHeads(request.getTargetHeads());
        }
        if (request.getPlannedStart() != null) {
            schedule.setPlannedStart(request.getPlannedStart());
        }
        if (request.getPlannedEnd() != null) {
            schedule.setPlannedEnd(request.getPlannedEnd());
        }
        if (request.getProductionLine() != null) {
            schedule.setProductionLine(request.getProductionLine());
        }
        if (request.getLineLeaderId() != null) {
            Employees lineLeader = employeesRepository.findById(request.getLineLeaderId())
                    .orElseThrow(() -> new IllegalArgumentException("Line Leader not found with ID: " + request.getLineLeaderId()));
            schedule.setLineLeader(lineLeader);
        }
        if (request.getSupervisorId() != null) {
            Employees supervisor = employeesRepository.findById(request.getSupervisorId())
                    .orElseThrow(() -> new IllegalArgumentException("Supervisor not found with ID: " + request.getSupervisorId()));
            schedule.setSupervisor(supervisor);
        }
        if (request.getStatus() != null) {
            schedule.setStatus(request.getStatus());
        }
        if (request.getRemarks() != null) {
            schedule.setRemarks(request.getRemarks());
        }

        ProductionSchedule updated = scheduleRepository.save(schedule);

        recordAuditLog(null, "production_schedules", updated.getId(), "UPDATE", currentEmployee,
                "Updated production schedule " + updated.getScheduleNumber());

        return toResponse(updated);
    }

    /**
     * Cancels a production schedule.
     */
    @Transactional
    public ProductionScheduleResponse cancelSchedule(UUID id, String reason, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionScheduleAccess(httpRequest, "Cancelling production schedule");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionSchedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Production schedule not found with ID: " + id));

        schedule.setStatus(ProductionScheduleStatus.CANCELLED);
        if (reason != null && !reason.trim().isEmpty()) {
            String updatedRemarks = schedule.getRemarks() != null
                    ? schedule.getRemarks() + " | Cancellation reason: " + reason.trim()
                    : "Cancellation reason: " + reason.trim();
            schedule.setRemarks(updatedRemarks);
        }

        ProductionSchedule updated = scheduleRepository.save(schedule);

        recordAuditLog(null, "production_schedules", updated.getId(), "CANCEL", currentEmployee,
                "Cancelled production schedule " + updated.getScheduleNumber() + ". Reason: " + (reason != null ? reason : "None provided"));

        return toResponse(updated);
    }

    /**
     * Retrieves a production schedule by ID.
     */
    @Transactional(readOnly = true)
    public ProductionScheduleResponse getScheduleById(UUID id, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing production schedule");
        ProductionSchedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Production schedule not found with ID: " + id));
        return toResponse(schedule);
    }

    /**
     * Lists production schedules with optional filters.
     */
    @Transactional(readOnly = true)
    public List<ProductionScheduleResponse> getSchedules(
            ProductionScheduleStatus status,
            LocalDate startDate,
            LocalDate endDate,
            UUID lineLeaderId,
            UUID supervisorId,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Listing production schedules");
        return scheduleRepository.findFiltered(status, startDate, endDate, lineLeaderId, supervisorId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Generates a Daily Production Order from an approved schedule.
     */
    @Transactional
    public ProductionScheduleResponse generateProductionOrderFromSchedule(UUID scheduleId, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionScheduleAccess(httpRequest, "Generating production order from schedule");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new NoSuchElementException("Production schedule not found with ID: " + scheduleId));

        if (schedule.getStatus() == ProductionScheduleStatus.CANCELLED) {
            throw new IllegalStateException("Cannot generate production order for a cancelled schedule");
        }

        List<ProductionOrder> existingOrders = orderRepository.findByScheduleId(scheduleId);
        if (!existingOrders.isEmpty()) {
            throw new IllegalStateException("Production order already exists for this schedule: " + existingOrders.get(0).getOrderNumber());
        }

        int year = schedule.getProductionDate().getYear();
        String orderNumber = generateOrderNumber(year);

        ProductionOrder order = new ProductionOrder();
        order.setOrderNumber(orderNumber);
        order.setSchedule(schedule);
        order.setProductionDate(schedule.getProductionDate());
        order.setProductionLine(schedule.getProductionLine());
        order.setTargetHeads(schedule.getTargetHeads());
        order.setActualHeadsProcessed(0);
        order.setLineLeader(schedule.getLineLeader());
        order.setSupervisor(schedule.getSupervisor());
        order.setStatus(ProductionOrderStatus.SCHEDULED);
        order.setNotes("Generated automatically from schedule " + schedule.getScheduleNumber());

        ProductionOrder savedOrder = orderRepository.save(order);

        schedule.setStatus(ProductionScheduleStatus.IN_PROGRESS);
        scheduleRepository.save(schedule);

        recordAuditLog(savedOrder, "production_orders", savedOrder.getId(), "CREATE", currentEmployee,
                "Generated production order " + savedOrder.getOrderNumber() + " from schedule " + schedule.getScheduleNumber());

        return toResponse(schedule);
    }

    private String generateScheduleNumber(int year) {
        String prefix = "SCH-" + year + "-";
        List<String> topNumbers = scheduleRepository.findTopScheduleNumbersByPrefix(prefix);
        int nextSeq = 1;
        if (!topNumbers.isEmpty()) {
            String top = topNumbers.get(0);
            try {
                String seqStr = top.substring(prefix.length());
                nextSeq = Integer.parseInt(seqStr) + 1;
            } catch (Exception ignored) {
            }
        }
        String formatted = String.format("%s%04d", prefix, nextSeq);
        while (scheduleRepository.findByScheduleNumber(formatted).isPresent()) {
            nextSeq++;
            formatted = String.format("%s%04d", prefix, nextSeq);
        }
        return formatted;
    }

    private String generateOrderNumber(int year) {
        String prefix = "PROD-" + year + "-";
        List<String> topNumbers = orderRepository.findTopOrderNumbersByPrefix(prefix);
        int nextSeq = 1;
        if (!topNumbers.isEmpty()) {
            String top = topNumbers.get(0);
            try {
                String seqStr = top.substring(prefix.length());
                nextSeq = Integer.parseInt(seqStr) + 1;
            } catch (Exception ignored) {
            }
        }
        String formatted = String.format("%s%04d", prefix, nextSeq);
        while (orderRepository.findByOrderNumber(formatted).isPresent()) {
            nextSeq++;
            formatted = String.format("%s%04d", prefix, nextSeq);
        }
        return formatted;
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

    public ProductionScheduleResponse toResponse(ProductionSchedule s) {
        ProductionScheduleResponse dto = new ProductionScheduleResponse();
        dto.setId(s.getId());
        dto.setScheduleNumber(s.getScheduleNumber());
        dto.setProductionDate(s.getProductionDate());
        dto.setTargetHeads(s.getTargetHeads());
        dto.setPlannedStart(s.getPlannedStart());
        dto.setPlannedEnd(s.getPlannedEnd());
        dto.setProductionLine(s.getProductionLine());

        if (s.getLineLeader() != null) {
            dto.setLineLeaderId(s.getLineLeader().getId());
            dto.setLineLeaderName(s.getLineLeader().getFirstName() + " " + s.getLineLeader().getLastName());
        }

        if (s.getSupervisor() != null) {
            dto.setSupervisorId(s.getSupervisor().getId());
            dto.setSupervisorName(s.getSupervisor().getFirstName() + " " + s.getSupervisor().getLastName());
        }

        dto.setStatus(s.getStatus());
        dto.setRemarks(s.getRemarks());

        List<ProductionOrder> linkedOrders = orderRepository.findByScheduleId(s.getId());
        if (!linkedOrders.isEmpty()) {
            dto.setHasGeneratedOrder(true);
            dto.setGeneratedOrderId(linkedOrders.get(0).getId());
            dto.setGeneratedOrderNumber(linkedOrders.get(0).getOrderNumber());
        } else {
            dto.setHasGeneratedOrder(false);
        }

        dto.setCreatedAt(s.getCreatedAt());
        dto.setUpdatedAt(s.getUpdatedAt());
        return dto;
    }
}
