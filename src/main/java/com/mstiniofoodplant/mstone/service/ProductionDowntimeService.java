package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.DowntimeCategoryCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.DowntimeCategoryResponse;
import com.mstiniofoodplant.mstone.dto.production.DowntimeCategorySummaryDto;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProductionDowntimeService {

    private final ProductionDowntimeCategoryRepository categoryRepository;
    private final ProductionDowntimeEventRepository eventRepository;
    private final ProductionOrderRepository orderRepository;
    private final ProductionAuditLogRepository auditLogRepository;
    private final EmployeesRepository employeesRepository;
    private final CurrentUserResolver currentUserResolver;

    public ProductionDowntimeService(
            ProductionDowntimeCategoryRepository categoryRepository,
            ProductionDowntimeEventRepository eventRepository,
            ProductionOrderRepository orderRepository,
            ProductionAuditLogRepository auditLogRepository,
            EmployeesRepository employeesRepository,
            CurrentUserResolver currentUserResolver) {
        this.categoryRepository = categoryRepository;
        this.eventRepository = eventRepository;
        this.orderRepository = orderRepository;
        this.auditLogRepository = auditLogRepository;
        this.employeesRepository = employeesRepository;
        this.currentUserResolver = currentUserResolver;
    }

    /**
     * Retrieves active downtime categories.
     */
    @Transactional(readOnly = true)
    public List<DowntimeCategoryResponse> getActiveCategories(HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing active downtime categories");
        return categoryRepository.findByIsActiveTrueOrderByDisplayOrderAsc().stream()
                .map(this::toCategoryResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all downtime categories (including inactive).
     */
    @Transactional(readOnly = true)
    public List<DowntimeCategoryResponse> getAllCategories(HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing all downtime categories");
        return categoryRepository.findAllByOrderByDisplayOrderAsc().stream()
                .map(this::toCategoryResponse)
                .collect(Collectors.toList());
    }

    /**
     * Creates a new downtime category.
     */
    @Transactional
    public DowntimeCategoryResponse createCategory(DowntimeCategoryCreateRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionOperateAccess(httpRequest, "Creating downtime category");
        String code = request.getCategoryCode().trim().toUpperCase();

        if (categoryRepository.findByCategoryCode(code).isPresent()) {
            throw new IllegalArgumentException("Downtime category with code '" + code + "' already exists");
        }

        ProductionDowntimeCategory category = new ProductionDowntimeCategory(
                code,
                request.getCategoryName().trim(),
                request.getDescription(),
                request.getDisplayOrder()
        );

        ProductionDowntimeCategory saved = categoryRepository.save(category);
        return toCategoryResponse(saved);
    }

    /**
     * Records a new downtime incident.
     */
    @Transactional
    public DowntimeEventResponse createEvent(DowntimeEventCreateRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionOperateAccess(httpRequest, "Recording downtime incident");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionOrder order = orderRepository.findById(request.getProductionOrderId())
                .orElseThrow(() -> new IllegalArgumentException("Production order not found with ID: " + request.getProductionOrderId()));

        if (order.getStatus() == ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException("Cannot record downtime for a closed production order");
        }

        ProductionDowntimeCategory category = categoryRepository.findById(request.getDowntimeCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Downtime category not found with ID: " + request.getDowntimeCategoryId()));

        if (Boolean.FALSE.equals(category.getIsActive())) {
            throw new IllegalArgumentException("Cannot use inactive downtime category: " + category.getCategoryName());
        }

        validateTimeInterval(request.getStartTime(), request.getEndTime());

        int year = (order.getProductionDate() != null) ? order.getProductionDate().getYear() : LocalDate.now().getYear();
        String eventNumber = generateEventNumber(year);

        ProductionDowntimeEvent event = new ProductionDowntimeEvent();
        event.setEventNumber(eventNumber);
        event.setProductionOrder(order);
        event.setDowntimeCategory(category);
        event.setStartTime(request.getStartTime());
        event.setEndTime(request.getEndTime());
        event.setEquipmentAffected(request.getEquipmentAffected() != null ? request.getEquipmentAffected().trim() : null);
        event.setActionTaken(request.getActionTaken());
        event.setDescription(request.getDescription());
        event.setRecordedBy(currentEmployee);
        event.recalculateDuration();

        ProductionDowntimeEvent saved = eventRepository.save(event);

        recordAuditLog(order, "production_downtime_events", saved.getId(), "CREATE", currentEmployee,
                "Recorded downtime incident " + saved.getEventNumber() + ": " + saved.getDurationMinutes() +
                " mins due to " + category.getCategoryName());

        return toEventResponse(saved);
    }

    /**
     * Updates an existing downtime incident.
     */
    @Transactional
    public DowntimeEventResponse updateEvent(UUID id, DowntimeEventUpdateRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionOperateAccess(httpRequest, "Updating downtime incident");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionDowntimeEvent event = eventRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Downtime incident not found with ID: " + id));

        ProductionOrder order = event.getProductionOrder();
        if (order.getStatus() == ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException("Cannot update downtime incidents for a closed production order");
        }

        if (request.getDowntimeCategoryId() != null) {
            ProductionDowntimeCategory category = categoryRepository.findById(request.getDowntimeCategoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Downtime category not found with ID: " + request.getDowntimeCategoryId()));
            if (Boolean.FALSE.equals(category.getIsActive())) {
                throw new IllegalArgumentException("Cannot use inactive downtime category: " + category.getCategoryName());
            }
            event.setDowntimeCategory(category);
        }

        LocalDateTime start = (request.getStartTime() != null) ? request.getStartTime() : event.getStartTime();
        LocalDateTime end = (request.getEndTime() != null) ? request.getEndTime() : event.getEndTime();
        validateTimeInterval(start, end);

        event.setStartTime(start);
        event.setEndTime(end);

        if (request.getEquipmentAffected() != null) {
            event.setEquipmentAffected(request.getEquipmentAffected().trim());
        }
        if (request.getActionTaken() != null) {
            event.setActionTaken(request.getActionTaken());
        }
        if (request.getDescription() != null) {
            event.setDescription(request.getDescription());
        }

        event.recalculateDuration();
        ProductionDowntimeEvent updated = eventRepository.save(event);

        recordAuditLog(order, "production_downtime_events", updated.getId(), "UPDATE", currentEmployee,
                "Updated downtime incident " + updated.getEventNumber() + ": " + updated.getDurationMinutes() +
                " mins due to " + updated.getDowntimeCategory().getCategoryName());

        return toEventResponse(updated);
    }

    /**
     * Deletes a downtime incident.
     */
    @Transactional
    public void deleteEvent(UUID id, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionOperateAccess(httpRequest, "Deleting downtime incident");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionDowntimeEvent event = eventRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Downtime incident not found with ID: " + id));

        ProductionOrder order = event.getProductionOrder();
        if (order.getStatus() == ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException("Cannot delete downtime incidents from a closed production order");
        }

        eventRepository.delete(event);

        recordAuditLog(order, "production_downtime_events", event.getId(), "DELETE", currentEmployee,
                "Deleted downtime incident " + event.getEventNumber());
    }

    /**
     * Retrieves a single downtime event by ID.
     */
    @Transactional(readOnly = true)
    public DowntimeEventResponse getEventById(UUID id, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing downtime incident");
        ProductionDowntimeEvent event = eventRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Downtime incident not found with ID: " + id));
        return toEventResponse(event);
    }

    /**
     * Lists downtime events with optional filters.
     */
    @Transactional(readOnly = true)
    public List<DowntimeEventResponse> getEvents(
            UUID orderId,
            UUID categoryId,
            LocalDateTime startDate,
            LocalDateTime endDate,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Listing downtime incidents");
        return eventRepository.findFiltered(orderId, categoryId, startDate, endDate).stream()
                .map(this::toEventResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves consolidated downtime summary for a production order.
     */
    @Transactional(readOnly = true)
    public OrderDowntimeSummaryResponse getOrderDowntimeSummary(UUID orderId, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing order downtime summary");

        ProductionOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Production order not found with ID: " + orderId));

        List<ProductionDowntimeEvent> events = eventRepository.findByProductionOrderIdOrderByStartTimeAsc(orderId);

        OrderDowntimeSummaryResponse summary = new OrderDowntimeSummaryResponse();
        summary.setProductionOrderId(order.getId());
        summary.setProductionOrderNumber(order.getOrderNumber());
        summary.setProductionDate(order.getProductionDate());
        summary.setProductionLine(order.getProductionLine());
        summary.setOrderStatus(order.getStatus());

        int totalMinutes = 0;
        Map<UUID, DowntimeCategorySummaryDto> breakdownMap = new LinkedHashMap<>();

        for (ProductionDowntimeEvent e : events) {
            int duration = (e.getDurationMinutes() != null) ? e.getDurationMinutes() : 0;
            totalMinutes += duration;

            ProductionDowntimeCategory cat = e.getDowntimeCategory();
            if (cat != null) {
                DowntimeCategorySummaryDto catSummary = breakdownMap.computeIfAbsent(cat.getId(), k ->
                        new DowntimeCategorySummaryDto(cat.getId(), cat.getCategoryCode(), cat.getCategoryName(), 0, 0, BigDecimal.ZERO));
                catSummary.setIncidentCount(catSummary.getIncidentCount() + 1);
                catSummary.setTotalMinutes(catSummary.getTotalMinutes() + duration);
            }
        }

        // Calculate percentage of total downtime per category
        List<DowntimeCategorySummaryDto> breakdownList = new ArrayList<>(breakdownMap.values());
        for (DowntimeCategorySummaryDto catDto : breakdownList) {
            if (totalMinutes > 0) {
                double pct = ((double) catDto.getTotalMinutes() / totalMinutes) * 100.0;
                catDto.setPercentageOfTotalDowntime(BigDecimal.valueOf(pct).setScale(2, RoundingMode.HALF_UP));
            } else {
                catDto.setPercentageOfTotalDowntime(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
            }
        }

        // Sort breakdown by total minutes descending
        breakdownList.sort((a, b) -> Integer.compare(b.getTotalMinutes(), a.getTotalMinutes()));

        summary.setTotalDowntimeIncidents(events.size());
        summary.setTotalDowntimeMinutes(totalMinutes);
        summary.setTotalDowntimeFormatted(formatDuration(totalMinutes));
        summary.setCategoryBreakdown(breakdownList);
        summary.setEvents(events.stream().map(this::toEventResponse).collect(Collectors.toList()));

        return summary;
    }

    private void validateTimeInterval(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Start time and end time cannot be null");
        }
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Start time (" + startTime + ") must be strictly before end time (" + endTime + ")");
        }
    }

    private String formatDuration(int totalMinutes) {
        if (totalMinutes <= 0) {
            return "0m";
        }
        int hours = totalMinutes / 60;
        int mins = totalMinutes % 60;
        if (hours > 0 && mins > 0) {
            return hours + "h " + mins + "m";
        } else if (hours > 0) {
            return hours + "h";
        } else {
            return mins + "m";
        }
    }

    private String generateEventNumber(int year) {
        String prefix = "DT-" + year + "-";
        List<String> topNumbers = eventRepository.findTopEventNumbersByPrefix(prefix);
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
        while (eventRepository.findByEventNumber(formatted).isPresent()) {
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

    public DowntimeCategoryResponse toCategoryResponse(ProductionDowntimeCategory c) {
        DowntimeCategoryResponse dto = new DowntimeCategoryResponse();
        dto.setId(c.getId());
        dto.setCategoryCode(c.getCategoryCode());
        dto.setCategoryName(c.getCategoryName());
        dto.setDescription(c.getDescription());
        dto.setIsActive(c.getIsActive());
        dto.setDisplayOrder(c.getDisplayOrder());
        dto.setCreatedAt(c.getCreatedAt());
        dto.setUpdatedAt(c.getUpdatedAt());
        return dto;
    }

    public DowntimeEventResponse toEventResponse(ProductionDowntimeEvent e) {
        DowntimeEventResponse dto = new DowntimeEventResponse();
        dto.setId(e.getId());
        dto.setEventNumber(e.getEventNumber());

        if (e.getProductionOrder() != null) {
            dto.setProductionOrderId(e.getProductionOrder().getId());
            dto.setProductionOrderNumber(e.getProductionOrder().getOrderNumber());
            dto.setProductionDate(e.getProductionOrder().getProductionDate());
        }

        if (e.getDowntimeCategory() != null) {
            dto.setCategoryId(e.getDowntimeCategory().getId());
            dto.setCategoryCode(e.getDowntimeCategory().getCategoryCode());
            dto.setCategoryName(e.getDowntimeCategory().getCategoryName());
        }

        dto.setStartTime(e.getStartTime());
        dto.setEndTime(e.getEndTime());
        dto.setDurationMinutes(e.getDurationMinutes());
        dto.setEquipmentAffected(e.getEquipmentAffected());
        dto.setActionTaken(e.getActionTaken());
        dto.setDescription(e.getDescription());

        if (e.getRecordedBy() != null) {
            dto.setRecordedById(e.getRecordedBy().getId());
            dto.setRecordedByName(e.getRecordedBy().getFirstName() + " " + e.getRecordedBy().getLastName());
        }

        dto.setCreatedAt(e.getCreatedAt());
        dto.setUpdatedAt(e.getUpdatedAt());
        return dto;
    }
}
