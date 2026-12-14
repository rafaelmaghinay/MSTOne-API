package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleAssignmentRequest;
import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleAssignmentResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleRosterResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleStaffingSummaryDto;
import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleStationRosterDto;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProductionScheduleService {

    private final ProductionScheduleRepository scheduleRepository;
    private final ProductionOrderRepository orderRepository;
    private final ProductionAuditLogRepository auditLogRepository;
    private final EmployeesRepository employeesRepository;
    private final ProductionScheduleAssignmentRepository assignmentRepository;
    private final CurrentUserResolver currentUserResolver;

    public ProductionScheduleService(
            ProductionScheduleRepository scheduleRepository,
            ProductionOrderRepository orderRepository,
            ProductionAuditLogRepository auditLogRepository,
            EmployeesRepository employeesRepository,
            ProductionScheduleAssignmentRepository assignmentRepository,
            CurrentUserResolver currentUserResolver) {
        this.scheduleRepository = scheduleRepository;
        this.orderRepository = orderRepository;
        this.auditLogRepository = auditLogRepository;
        this.employeesRepository = employeesRepository;
        this.assignmentRepository = assignmentRepository;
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

        Employees receivingLeader = null;
        if (request.getReceivingLeaderId() != null) {
            receivingLeader = employeesRepository.findById(request.getReceivingLeaderId())
                    .orElseThrow(() -> new IllegalArgumentException("Receiving Leader not found with ID: " + request.getReceivingLeaderId()));
        }

        Employees dirtyQa = null;
        if (request.getDirtyQaId() != null) {
            dirtyQa = employeesRepository.findById(request.getDirtyQaId())
                    .orElseThrow(() -> new IllegalArgumentException("Dirty QA not found with ID: " + request.getDirtyQaId()));
        }

        Employees cleanQa = null;
        if (request.getCleanQaId() != null) {
            cleanQa = employeesRepository.findById(request.getCleanQaId())
                    .orElseThrow(() -> new IllegalArgumentException("Clean QA not found with ID: " + request.getCleanQaId()));
        }

        List<ResolvedAssignment> resolvedAssignments = request.getAssignments() != null
                ? validateAndResolveAssignments(request.getAssignments())
                : Collections.emptyList();

        int year = request.getProductionDate() != null ? request.getProductionDate().getYear() : LocalDate.now().getYear();
        String scheduleNumber = generateScheduleNumber(year);

        ProductionSchedule schedule = new ProductionSchedule();
        schedule.setScheduleNumber(scheduleNumber);
        schedule.setProductionDate(request.getProductionDate());
        schedule.setTargetHeads(request.getTargetHeads());
        schedule.setPlannedStart(request.getPlannedStart());
        schedule.setPlannedEnd(request.getPlannedEnd());
        schedule.setProductionLine(request.getProductionLine() != null ? request.getProductionLine() : "Line 1");
        schedule.setReceivingLeader(receivingLeader);
        schedule.setSupervisor(supervisor);
        schedule.setDirtyQa(dirtyQa);
        schedule.setCleanQa(cleanQa);
        schedule.setStatus(ProductionScheduleStatus.SCHEDULED);
        schedule.setRemarks(request.getRemarks());
        schedule.setCreatedBy(currentEmployee);

        ProductionSchedule saved = scheduleRepository.save(schedule);

        List<ProductionScheduleAssignment> savedAssignments = Collections.emptyList();
        if (!resolvedAssignments.isEmpty()) {
            List<ProductionScheduleAssignment> entities = resolvedAssignments.stream()
                    .map(ra -> new ProductionScheduleAssignment(saved, ra.station, ra.employee))
                    .collect(Collectors.toList());
            savedAssignments = assignmentRepository.saveAll(entities);
        }

        // Audit log
        recordAuditLog(null, "production_schedules", saved.getId(), "CREATE", currentEmployee,
                "Created production schedule " + saved.getScheduleNumber() + " with target " + saved.getTargetHeads()
                        + " heads and " + savedAssignments.size() + " area member assignment(s).");

        return toResponse(saved, savedAssignments);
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

        ProductionOrder linkedOrder = findLinkedOrder(schedule.getId());
        ProductionScheduleStatus effectiveStatus = resolveEffectiveStatus(schedule, linkedOrder);
        if (effectiveStatus == ProductionScheduleStatus.COMPLETED) {
            throw new IllegalStateException("Cannot modify a completed production schedule");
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
        if (request.getReceivingLeaderId() != null) {
            Employees receivingLeader = employeesRepository.findById(request.getReceivingLeaderId())
                    .orElseThrow(() -> new IllegalArgumentException("Receiving Leader not found with ID: " + request.getReceivingLeaderId()));
            schedule.setReceivingLeader(receivingLeader);
        }
        if (request.getSupervisorId() != null) {
            Employees supervisor = employeesRepository.findById(request.getSupervisorId())
                    .orElseThrow(() -> new IllegalArgumentException("Supervisor not found with ID: " + request.getSupervisorId()));
            schedule.setSupervisor(supervisor);
        }
        if (request.getDirtyQaId() != null) {
            Employees dirtyQa = employeesRepository.findById(request.getDirtyQaId())
                    .orElseThrow(() -> new IllegalArgumentException("Dirty QA not found with ID: " + request.getDirtyQaId()));
            schedule.setDirtyQa(dirtyQa);
        }
        if (request.getCleanQaId() != null) {
            Employees cleanQa = employeesRepository.findById(request.getCleanQaId())
                    .orElseThrow(() -> new IllegalArgumentException("Clean QA not found with ID: " + request.getCleanQaId()));
            schedule.setCleanQa(cleanQa);
        }
        if (linkedOrder != null) {
            schedule.setStatus(ProductionScheduleStatus.fromOrderStatus(linkedOrder.getStatus()));
        } else if (request.getStatus() != null) {
            schedule.setStatus(request.getStatus());
        }
        if (request.getRemarks() != null) {
            schedule.setRemarks(request.getRemarks());
        }

        List<ResolvedAssignment> resolvedAssignments = null;
        if (request.getAssignments() != null) {
            resolvedAssignments = validateAndResolveAssignments(request.getAssignments());
        }

        ProductionSchedule updated = scheduleRepository.save(schedule);

        List<ProductionScheduleAssignment> finalAssignments = null;
        if (resolvedAssignments != null) {
            assignmentRepository.deleteByScheduleId(updated.getId());
            assignmentRepository.flush();
            if (!resolvedAssignments.isEmpty()) {
                List<ProductionScheduleAssignment> entities = resolvedAssignments.stream()
                        .map(ra -> new ProductionScheduleAssignment(updated, ra.station, ra.employee))
                        .collect(Collectors.toList());
                finalAssignments = assignmentRepository.saveAll(entities);
            } else {
                finalAssignments = Collections.emptyList();
            }
        }

        recordAuditLog(null, "production_schedules", updated.getId(), "UPDATE", currentEmployee,
                "Updated production schedule " + updated.getScheduleNumber());

        return finalAssignments != null
                ? toResponse(updated, finalAssignments, linkedOrder)
                : toResponse(updated, safeFindAssignments(updated.getId()), linkedOrder);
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

        ProductionOrder linkedOrder = findLinkedOrder(id);
        if (linkedOrder != null) {
            throw new IllegalStateException("Cannot cancel a production schedule that already has a generated production order: "
                    + linkedOrder.getOrderNumber());
        }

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
            UUID receivingLeaderId,
            UUID supervisorId,
            UUID dirtyQaId,
            UUID cleanQaId,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Listing production schedules");
        return scheduleRepository.findFiltered(null, startDate, endDate, receivingLeaderId, supervisorId, dirtyQaId, cleanQaId).stream()
                .map(this::toResponse)
                .filter(dto -> status == null || dto.getStatus() == status)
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
        if (schedule.getStatus() == ProductionScheduleStatus.COMPLETED) {
            throw new IllegalStateException("Cannot generate production order for a completed schedule");
        }

        List<ProductionOrder> existingOrders = orderRepository.findByScheduleId(scheduleId);
        if (existingOrders != null && !existingOrders.isEmpty()) {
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
        order.setLineLeader(schedule.getReceivingLeader());
        order.setSupervisor(schedule.getSupervisor());
        order.setStatus(ProductionOrderStatus.SCHEDULED);
        order.setNotes("Generated automatically from schedule " + schedule.getScheduleNumber());

        ProductionOrder savedOrder = orderRepository.save(order);

        schedule.setStatus(ProductionScheduleStatus.fromOrderStatus(savedOrder.getStatus()));
        scheduleRepository.save(schedule);

        recordAuditLog(savedOrder, "production_orders", savedOrder.getId(), "CREATE", currentEmployee,
                "Generated production order " + savedOrder.getOrderNumber() + " from schedule " + schedule.getScheduleNumber());

        return toResponse(schedule, safeFindAssignments(schedule.getId()), savedOrder);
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

    /**
     * Returns all Dirty Area and Clean Area station definitions with required headcounts and gender rules.
     */
    @Transactional(readOnly = true)
    public List<ProductionScheduleStationSpecDto> getStationSpecifications(HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing production schedule stations");
        return Arrays.stream(ProductionScheduleStation.values())
                .map(ProductionScheduleStationSpecDto::from)
                .collect(Collectors.toList());
    }

    /**
     * Returns the full Dirty Area and Clean Area staffing roster for a schedule.
     */
    @Transactional(readOnly = true)
    public ProductionScheduleRosterResponse getScheduleRoster(UUID scheduleId, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing production schedule assignments");
        ProductionSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new NoSuchElementException("Production schedule not found with ID: " + scheduleId));
        List<ProductionScheduleAssignment> assignments = safeFindAssignments(schedule.getId());
        return toRosterResponse(schedule, assignments);
    }

    /**
     * Replaces all Dirty/Clean Area member assignments for a production schedule.
     */
    @Transactional
    public ProductionScheduleRosterResponse replaceScheduleAssignments(
            UUID scheduleId,
            List<ProductionScheduleAssignmentRequest> requests,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionScheduleAccess(httpRequest, "Updating production schedule assignments");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new NoSuchElementException("Production schedule not found with ID: " + scheduleId));

        if (schedule.getStatus() == ProductionScheduleStatus.CANCELLED) {
            throw new IllegalStateException("Cannot modify assignments of a cancelled production schedule");
        }

        List<ResolvedAssignment> resolved = requests != null
                ? validateAndResolveAssignments(requests)
                : Collections.emptyList();

        assignmentRepository.deleteByScheduleId(schedule.getId());
        assignmentRepository.flush();

        List<ProductionScheduleAssignment> saved = Collections.emptyList();
        if (!resolved.isEmpty()) {
            List<ProductionScheduleAssignment> entities = resolved.stream()
                    .map(ra -> new ProductionScheduleAssignment(schedule, ra.station, ra.employee))
                    .collect(Collectors.toList());
            saved = assignmentRepository.saveAll(entities);
        }

        recordAuditLog(null, "production_schedules", schedule.getId(), "UPDATE_ASSIGNMENTS", currentEmployee,
                "Updated area member roster for schedule " + schedule.getScheduleNumber()
                        + " (" + saved.size() + " assigned)");

        return toRosterResponse(schedule, saved);
    }

    /**
     * Adds a single Dirty/Clean Area member assignment to a production schedule.
     */
    @Transactional
    public ProductionScheduleRosterResponse addScheduleAssignment(
            UUID scheduleId,
            ProductionScheduleAssignmentRequest request,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionScheduleAccess(httpRequest, "Adding production schedule assignment");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new NoSuchElementException("Production schedule not found with ID: " + scheduleId));

        if (schedule.getStatus() == ProductionScheduleStatus.CANCELLED) {
            throw new IllegalStateException("Cannot modify assignments of a cancelled production schedule");
        }

        if (request == null || request.getStation() == null || request.getEmployeeId() == null) {
            throw new IllegalArgumentException("Both station and employeeId are required");
        }

        Employees employee = employeesRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + request.getEmployeeId()));

        List<ProductionScheduleAssignment> existing = new ArrayList<>(safeFindAssignments(schedule.getId()));
        List<ResolvedAssignment> combined = new ArrayList<>(existing.size() + 1);
        for (ProductionScheduleAssignment a : existing) {
            combined.add(new ResolvedAssignment(a.getStation(), a.getEmployee()));
        }
        combined.add(new ResolvedAssignment(request.getStation(), employee));

        validateResolvedAssignments(combined);

        ProductionScheduleAssignment saved = assignmentRepository.save(
                new ProductionScheduleAssignment(schedule, request.getStation(), employee));
        existing.add(saved);

        recordAuditLog(null, "production_schedules", schedule.getId(), "ADD_ASSIGNMENT", currentEmployee,
                "Assigned " + fullName(employee) + " to " + request.getStation().getLabel()
                        + " on schedule " + schedule.getScheduleNumber());

        return toRosterResponse(schedule, existing);
    }

    /**
     * Removes a single member assignment from a production schedule.
     */
    @Transactional
    public ProductionScheduleRosterResponse removeScheduleAssignment(
            UUID scheduleId,
            UUID assignmentId,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionScheduleAccess(httpRequest, "Removing production schedule assignment");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new NoSuchElementException("Production schedule not found with ID: " + scheduleId));

        if (schedule.getStatus() == ProductionScheduleStatus.CANCELLED) {
            throw new IllegalStateException("Cannot modify assignments of a cancelled production schedule");
        }

        ProductionScheduleAssignment assignment = assignmentRepository.findByIdAndScheduleId(assignmentId, scheduleId)
                .orElseThrow(() -> new NoSuchElementException("Assignment not found with ID: " + assignmentId));

        String empName = assignment.getEmployee() != null ? fullName(assignment.getEmployee()) : "Unknown";
        String stationLabel = assignment.getStation() != null ? assignment.getStation().getLabel() : "Unknown";

        assignmentRepository.delete(assignment);
        assignmentRepository.flush();

        recordAuditLog(null, "production_schedules", schedule.getId(), "REMOVE_ASSIGNMENT", currentEmployee,
                "Removed " + empName + " from " + stationLabel + " on schedule " + schedule.getScheduleNumber());

        List<ProductionScheduleAssignment> remaining = safeFindAssignments(schedule.getId());
        return toRosterResponse(schedule, remaining);
    }

    private List<ResolvedAssignment> validateAndResolveAssignments(List<ProductionScheduleAssignmentRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return Collections.emptyList();
        }
        List<ResolvedAssignment> resolved = new ArrayList<>(requests.size());
        for (ProductionScheduleAssignmentRequest req : requests) {
            if (req == null || req.getStation() == null) {
                throw new IllegalArgumentException("Station is required for every schedule assignment");
            }
            if (req.getEmployeeId() == null) {
                throw new IllegalArgumentException("Employee ID is required for station: " + req.getStation().getLabel());
            }
            Employees employee = employeesRepository.findById(req.getEmployeeId())
                    .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + req.getEmployeeId()));
            resolved.add(new ResolvedAssignment(req.getStation(), employee));
        }
        validateResolvedAssignments(resolved);
        return resolved;
    }

    private void validateResolvedAssignments(List<ResolvedAssignment> resolved) {
        Set<UUID> seenEmployees = new HashSet<>();
        Map<ProductionScheduleStation, List<Employees>> byStation = new EnumMap<>(ProductionScheduleStation.class);

        for (ResolvedAssignment item : resolved) {
            UUID empId = item.employee.getId();
            if (!seenEmployees.add(empId)) {
                throw new IllegalArgumentException(
                        "Employee " + fullName(item.employee) + " (" + empId + ") cannot be assigned to multiple stations in the same schedule");
            }
            byStation.computeIfAbsent(item.station, k -> new ArrayList<>()).add(item.employee);
        }

        for (Map.Entry<ProductionScheduleStation, List<Employees>> entry : byStation.entrySet()) {
            ProductionScheduleStation station = entry.getKey();
            List<Employees> assigned = entry.getValue();

            if (assigned.size() > station.getRequiredCount()) {
                throw new IllegalArgumentException(
                        station.getLabel() + " allows at most " + station.getRequiredCount()
                                + " employee(s), but " + assigned.size() + " were assigned");
            }

            int maleCount = 0;
            int femaleCount = 0;
            for (Employees emp : assigned) {
                if (emp.getGender() == Gender.MALE) {
                    maleCount++;
                } else if (emp.getGender() == Gender.FEMALE) {
                    femaleCount++;
                }
            }

            int remainingSlots = station.getRequiredCount() - assigned.size();

            if (station.getMinMale() > 0 && (maleCount + remainingSlots) < station.getMinMale()) {
                if (station.getMinMale() == station.getRequiredCount()) {
                    Employees invalid = assigned.stream()
                            .filter(e -> e.getGender() != Gender.MALE)
                            .findFirst()
                            .orElse(assigned.get(0));
                    String genderLabel = invalid.getGender() != null ? invalid.getGender().name() : "UNSET";
                    throw new IllegalArgumentException(
                            station.getLabel() + " requires MALE employees only. Employee "
                                    + fullName(invalid) + " has gender: " + genderLabel);
                }
                throw new IllegalArgumentException(
                        station.getLabel() + " requires at least " + station.getMinMale()
                                + " MALE employee(s) out of " + station.getRequiredCount()
                                + " (assigned: " + assigned.size() + ", male: " + maleCount + ")");
            }

            if (station.getMinFemale() > 0 && (femaleCount + remainingSlots) < station.getMinFemale()) {
                if (station.getMinFemale() == station.getRequiredCount()) {
                    Employees invalid = assigned.stream()
                            .filter(e -> e.getGender() != Gender.FEMALE)
                            .findFirst()
                            .orElse(assigned.get(0));
                    String genderLabel = invalid.getGender() != null ? invalid.getGender().name() : "UNSET";
                    throw new IllegalArgumentException(
                            station.getLabel() + " requires FEMALE employees only. Employee "
                                    + fullName(invalid) + " has gender: " + genderLabel);
                }
                throw new IllegalArgumentException(
                        station.getLabel() + " requires at least " + station.getMinFemale()
                                + " FEMALE employee(s) out of " + station.getRequiredCount()
                                + " (assigned: " + assigned.size() + ", female: " + femaleCount + ")");
            }
        }
    }

    private List<ProductionScheduleAssignment> safeFindAssignments(UUID scheduleId) {
        if (scheduleId == null) {
            return Collections.emptyList();
        }
        List<ProductionScheduleAssignment> list = assignmentRepository
                .findByScheduleIdOrderByAreaAscStationAscCreatedAtAsc(scheduleId);
        return list != null ? list : Collections.emptyList();
    }

    private ProductionScheduleRosterResponse toRosterResponse(
            ProductionSchedule schedule,
            List<ProductionScheduleAssignment> assignments) {
        Map<ProductionScheduleStation, List<ProductionScheduleAssignmentResponse>> grouped = new EnumMap<>(ProductionScheduleStation.class);
        for (ProductionScheduleAssignment a : assignments) {
            grouped.computeIfAbsent(a.getStation(), k -> new ArrayList<>()).add(toAssignmentResponse(a));
        }

        List<ProductionScheduleStationRosterDto> dirtyStations = new ArrayList<>();
        List<ProductionScheduleStationRosterDto> cleanStations = new ArrayList<>();

        for (ProductionScheduleStation station : ProductionScheduleStation.values()) {
            List<ProductionScheduleAssignmentResponse> members = grouped.getOrDefault(station, Collections.emptyList());
            ProductionScheduleStationRosterDto stationDto = new ProductionScheduleStationRosterDto();
            stationDto.setArea(station.getArea());
            stationDto.setStation(station);
            stationDto.setLabel(station.getLabel());
            stationDto.setRequiredCount(station.getRequiredCount());
            stationDto.setAssignedCount(members.size());
            stationDto.setRemainingCount(Math.max(0, station.getRequiredCount() - members.size()));
            stationDto.setMinMale(station.getMinMale());
            stationDto.setMinFemale(station.getMinFemale());
            stationDto.setGenderRequirement(station.getGenderRequirement());
            stationDto.setComplete(members.size() == station.getRequiredCount());
            stationDto.setMembers(members);

            if (station.getArea() == ProductionArea.DIRTY_AREA) {
                dirtyStations.add(stationDto);
            } else {
                cleanStations.add(stationDto);
            }
        }

        ProductionScheduleRosterResponse response = new ProductionScheduleRosterResponse();
        response.setScheduleId(schedule.getId());
        response.setScheduleNumber(schedule.getScheduleNumber());
        response.setStaffingSummary(buildStaffingSummary(assignments));
        response.setDirtyArea(dirtyStations);
        response.setCleanArea(cleanStations);
        return response;
    }

    private ProductionScheduleStaffingSummaryDto buildStaffingSummary(List<ProductionScheduleAssignment> assignments) {
        int dirtyAssigned = 0;
        int cleanAssigned = 0;
        for (ProductionScheduleAssignment a : assignments) {
            ProductionArea area = a.getArea() != null ? a.getArea() : (a.getStation() != null ? a.getStation().getArea() : null);
            if (area == ProductionArea.DIRTY_AREA) {
                dirtyAssigned++;
            } else if (area == ProductionArea.CLEAN_AREA) {
                cleanAssigned++;
            }
        }
        int dirtyRequired = ProductionScheduleStation.totalRequiredForArea(ProductionArea.DIRTY_AREA);
        int cleanRequired = ProductionScheduleStation.totalRequiredForArea(ProductionArea.CLEAN_AREA);
        int totalRequired = dirtyRequired + cleanRequired;
        int totalAssigned = dirtyAssigned + cleanAssigned;

        ProductionScheduleStaffingSummaryDto summary = new ProductionScheduleStaffingSummaryDto();
        summary.setDirtyAreaAssigned(dirtyAssigned);
        summary.setDirtyAreaRequired(dirtyRequired);
        summary.setCleanAreaAssigned(cleanAssigned);
        summary.setCleanAreaRequired(cleanRequired);
        summary.setTotalAssigned(totalAssigned);
        summary.setTotalRequired(totalRequired);
        summary.setFullyStaffed(totalAssigned == totalRequired);
        return summary;
    }

    private ProductionScheduleAssignmentResponse toAssignmentResponse(ProductionScheduleAssignment a) {
        ProductionScheduleAssignmentResponse dto = new ProductionScheduleAssignmentResponse();
        dto.setId(a.getId());
        ProductionArea area = a.getArea() != null ? a.getArea() : (a.getStation() != null ? a.getStation().getArea() : null);
        dto.setArea(area);
        dto.setAreaLabel(area != null ? area.getLabel() : null);
        dto.setStation(a.getStation());
        dto.setStationLabel(a.getStation() != null ? a.getStation().getLabel() : null);
        if (a.getEmployee() != null) {
            dto.setEmployeeId(a.getEmployee().getId());
            dto.setEmployeeNumber(a.getEmployee().getEmployeeNumber());
            dto.setEmployeeName(fullName(a.getEmployee()));
            dto.setEmployeeGender(a.getEmployee().getGender());
        }
        return dto;
    }

    private String fullName(Employees e) {
        if (e == null) {
            return "";
        }
        String first = e.getFirstName() != null ? e.getFirstName() : "";
        String last = e.getLastName() != null ? e.getLastName() : "";
        return (first + " " + last).trim();
    }

    private ProductionOrder findLinkedOrder(UUID scheduleId) {
        if (scheduleId == null) {
            return null;
        }
        List<ProductionOrder> linkedOrders = orderRepository.findByScheduleId(scheduleId);
        return (linkedOrders != null && !linkedOrders.isEmpty()) ? linkedOrders.get(0) : null;
    }

    private ProductionScheduleStatus resolveEffectiveStatus(ProductionSchedule schedule, ProductionOrder linkedOrder) {
        if (schedule.getStatus() == ProductionScheduleStatus.CANCELLED) {
            return ProductionScheduleStatus.CANCELLED;
        }
        if (linkedOrder != null && linkedOrder.getStatus() != null) {
            return ProductionScheduleStatus.fromOrderStatus(linkedOrder.getStatus());
        }
        return schedule.getStatus();
    }

    public ProductionScheduleResponse toResponse(ProductionSchedule s) {
        return toResponse(s, safeFindAssignments(s.getId()));
    }

    public ProductionScheduleResponse toResponse(ProductionSchedule s, List<ProductionScheduleAssignment> assignments) {
        return toResponse(s, assignments, findLinkedOrder(s.getId()));
    }

    public ProductionScheduleResponse toResponse(
            ProductionSchedule s,
            List<ProductionScheduleAssignment> assignments,
            ProductionOrder linkedOrder) {
        List<ProductionScheduleAssignment> safeList = assignments != null ? assignments : Collections.emptyList();
        ProductionScheduleResponse dto = new ProductionScheduleResponse();
        dto.setId(s.getId());
        dto.setScheduleNumber(s.getScheduleNumber());
        dto.setProductionDate(s.getProductionDate());
        dto.setTargetHeads(s.getTargetHeads());
        dto.setPlannedStart(s.getPlannedStart());
        dto.setPlannedEnd(s.getPlannedEnd());
        dto.setProductionLine(s.getProductionLine());

        if (s.getReceivingLeader() != null) {
            dto.setReceivingLeaderId(s.getReceivingLeader().getId());
            dto.setReceivingLeaderName(fullName(s.getReceivingLeader()));
        }

        if (s.getSupervisor() != null) {
            dto.setSupervisorId(s.getSupervisor().getId());
            dto.setSupervisorName(fullName(s.getSupervisor()));
        }

        if (s.getDirtyQa() != null) {
            dto.setDirtyQaId(s.getDirtyQa().getId());
            dto.setDirtyQaName(fullName(s.getDirtyQa()));
        }

        if (s.getCleanQa() != null) {
            dto.setCleanQaId(s.getCleanQa().getId());
            dto.setCleanQaName(fullName(s.getCleanQa()));
        }

        dto.setStatus(resolveEffectiveStatus(s, linkedOrder));
        dto.setRemarks(s.getRemarks());

        dto.setAssignments(safeList.stream()
                .map(this::toAssignmentResponse)
                .collect(Collectors.toList()));
        dto.setStaffingSummary(buildStaffingSummary(safeList));

        if (linkedOrder != null) {
            dto.setHasGeneratedOrder(true);
            dto.setGeneratedOrderId(linkedOrder.getId());
            dto.setGeneratedOrderNumber(linkedOrder.getOrderNumber());
            dto.setGeneratedOrderStatus(linkedOrder.getStatus());
        } else {
            dto.setHasGeneratedOrder(false);
        }

        dto.setCreatedAt(s.getCreatedAt());
        dto.setUpdatedAt(s.getUpdatedAt());
        return dto;
    }

    private static class ResolvedAssignment {
        private final ProductionScheduleStation station;
        private final Employees employee;

        private ResolvedAssignment(ProductionScheduleStation station, Employees employee) {
            this.station = station;
            this.employee = employee;
        }
    }
}
