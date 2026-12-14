package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.ProductionAuditLogResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOrderCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.ProductionOrderResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOrderReviewResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOrderUpdateRequest;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.enums.ProductionReviewAction;
import com.mstiniofoodplant.mstone.enums.ProductionScheduleStatus;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.LiveChickenReceipt;
import com.mstiniofoodplant.mstone.model.ProductionAuditLog;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.model.ProductionOrderReview;
import com.mstiniofoodplant.mstone.model.ProductionOutput;
import com.mstiniofoodplant.mstone.model.ProductionSchedule;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.LiveChickenReceiptRepository;
import com.mstiniofoodplant.mstone.repository.ProductionAuditLogRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderReviewRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOutputRepository;
import com.mstiniofoodplant.mstone.repository.ProductionScheduleRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProductionOrderService {

    private final ProductionOrderRepository orderRepository;
    private final ProductionScheduleRepository scheduleRepository;
    private final ProductionOrderReviewRepository reviewRepository;
    private final ProductionAuditLogRepository auditLogRepository;
    private final EmployeesRepository employeesRepository;
    private final CurrentUserResolver currentUserResolver;
    private NotificationService notificationService;
    private LiveChickenReceiptRepository receiptRepository;
    private ProductionOutputRepository outputRepository;

    public ProductionOrderService(
            ProductionOrderRepository orderRepository,
            ProductionScheduleRepository scheduleRepository,
            ProductionOrderReviewRepository reviewRepository,
            ProductionAuditLogRepository auditLogRepository,
            EmployeesRepository employeesRepository,
            CurrentUserResolver currentUserResolver) {
        this.orderRepository = orderRepository;
        this.scheduleRepository = scheduleRepository;
        this.reviewRepository = reviewRepository;
        this.auditLogRepository = auditLogRepository;
        this.employeesRepository = employeesRepository;
        this.currentUserResolver = currentUserResolver;
    }

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    public void setNotificationService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    public void setReceiptRepository(LiveChickenReceiptRepository receiptRepository) {
        this.receiptRepository = receiptRepository;
    }

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    public void setOutputRepository(ProductionOutputRepository outputRepository) {
        this.outputRepository = outputRepository;
    }

    /**
     * Creates a new production order.
     */
    @Transactional
    public ProductionOrderResponse createOrder(ProductionOrderCreateRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionOperateAccess(httpRequest, "Creating production order");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionSchedule schedule = null;
        if (request.getScheduleId() != null) {
            schedule = scheduleRepository.findById(request.getScheduleId())
                    .orElseThrow(() -> new IllegalArgumentException("Production schedule not found with ID: " + request.getScheduleId()));
        }

        Employees lineLeader = null;
        if (request.getLineLeaderId() != null) {
            lineLeader = employeesRepository.findById(request.getLineLeaderId())
                    .orElseThrow(() -> new IllegalArgumentException("Line Leader not found with ID: " + request.getLineLeaderId()));
        } else if (currentEmployee != null) {
            lineLeader = currentEmployee;
        }

        Employees supervisor = null;
        if (request.getSupervisorId() != null) {
            supervisor = employeesRepository.findById(request.getSupervisorId())
                    .orElseThrow(() -> new IllegalArgumentException("Supervisor not found with ID: " + request.getSupervisorId()));
        } else if (schedule != null && schedule.getSupervisor() != null) {
            supervisor = schedule.getSupervisor();
        }

        int year = request.getProductionDate() != null ? request.getProductionDate().getYear() : LocalDate.now().getYear();
        String orderNumber = generateOrderNumber(year);

        ProductionOrder order = new ProductionOrder();
        order.setOrderNumber(orderNumber);
        order.setSchedule(schedule);
        order.setProductionDate(request.getProductionDate());
        order.setProductionLine(request.getProductionLine() != null ? request.getProductionLine() : "Line 1");
        order.setTargetHeads(request.getTargetHeads());
        order.setActualHeadsProcessed(0);
        order.setLineLeader(lineLeader);
        order.setSupervisor(supervisor);
        order.setStatus(schedule != null ? ProductionOrderStatus.SCHEDULED : ProductionOrderStatus.DRAFT);
        order.setNotes(request.getNotes());

        ProductionOrder saved = orderRepository.save(order);
        syncScheduleStatusFromOrder(saved);

        recordAuditLog(saved, "production_orders", saved.getId(), "CREATE", currentEmployee,
                "Created production order " + saved.getOrderNumber() + " with target " + saved.getTargetHeads() + " heads.");

        return toResponse(saved);
    }

    /**
     * Updates details of a production order.
     * Locked records (VALIDATED, CLOSED) cannot be edited directly without reopening.
     */
    @Transactional
    public ProductionOrderResponse updateOrder(UUID id, ProductionOrderUpdateRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionOperateAccess(httpRequest, "Updating production order");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Production order not found with ID: " + id));

        if (order.getStatus() == ProductionOrderStatus.VALIDATED || order.getStatus() == ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException("Production order is " + order.getStatus() + " and locked. Reopen the order first to make corrections.");
        }

        if (request.getTargetHeads() != null) {
            order.setTargetHeads(request.getTargetHeads());
        }
        if (request.getProductionLine() != null) {
            order.setProductionLine(request.getProductionLine());
        }
        if (request.getLineLeaderId() != null) {
            Employees lineLeader = employeesRepository.findById(request.getLineLeaderId())
                    .orElseThrow(() -> new IllegalArgumentException("Line Leader not found with ID: " + request.getLineLeaderId()));
            order.setLineLeader(lineLeader);
        }
        if (request.getSupervisorId() != null) {
            Employees supervisor = employeesRepository.findById(request.getSupervisorId())
                    .orElseThrow(() -> new IllegalArgumentException("Supervisor not found with ID: " + request.getSupervisorId()));
            order.setSupervisor(supervisor);
        }
        if (request.getNotes() != null) {
            order.setNotes(request.getNotes());
        }

        ProductionOrder updated = orderRepository.save(order);

        recordAuditLog(updated, "production_orders", updated.getId(), "UPDATE", currentEmployee,
                "Updated details for production order " + updated.getOrderNumber());

        return toResponse(updated);
    }

    /**
     * Retrieves production order by ID.
     */
    @Transactional(readOnly = true)
    public ProductionOrderResponse getOrderById(UUID id, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing production order");
        ProductionOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Production order not found with ID: " + id));
        return toResponse(order);
    }

    /**
     * Lists production orders with optional filtering.
     */
    @Transactional(readOnly = true)
    public List<ProductionOrderResponse> getOrders(
            ProductionOrderStatus status,
            LocalDate startDate,
            LocalDate endDate,
            UUID lineLeaderId,
            UUID supervisorId,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Listing production orders");
        return orderRepository.findFiltered(status, startDate, endDate, lineLeaderId, supervisorId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Starts production execution (DRAFT/SCHEDULED -> IN_PROGRESS).
     */
    @Transactional
    public ProductionOrderResponse startProduction(UUID id, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionOperateAccess(httpRequest, "Starting production");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Production order not found with ID: " + id));

        if (order.getStatus() != ProductionOrderStatus.DRAFT && order.getStatus() != ProductionOrderStatus.SCHEDULED && order.getStatus() != ProductionOrderStatus.RETURNED) {
            throw new IllegalStateException("Production cannot be started from status: " + order.getStatus());
        }

        order.setStatus(ProductionOrderStatus.IN_PROGRESS);
        if (order.getStartedAt() == null) {
            order.setStartedAt(LocalDateTime.now());
        }

        ProductionOrder updated = orderRepository.save(order);
        syncScheduleStatusFromOrder(updated);

        recordAuditLog(updated, "production_orders", updated.getId(), "START", currentEmployee,
                "Started production operations for order " + updated.getOrderNumber());

        return toResponse(updated);
    }

    /**
     * Completes physical production activities (IN_PROGRESS -> COMPLETED).
     */
    @Transactional
    public ProductionOrderResponse completeProduction(UUID id, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionOperateAccess(httpRequest, "Completing production");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Production order not found with ID: " + id));

        if (order.getStatus() != ProductionOrderStatus.IN_PROGRESS) {
            throw new IllegalStateException("Only in-progress production orders can be marked as completed");
        }

        order.setStatus(ProductionOrderStatus.COMPLETED);
        order.setCompletedAt(LocalDateTime.now());

        ProductionOrder updated = orderRepository.save(order);
        syncScheduleStatusFromOrder(updated);

        recordAuditLog(updated, "production_orders", updated.getId(), "COMPLETE", currentEmployee,
                "Completed physical production activities for order " + updated.getOrderNumber());

        return toResponse(updated);
    }

    /**
     * Submits production order for supervisor validation (COMPLETED/IN_PROGRESS -> PENDING_VALIDATION).
     */
    @Transactional
    public ProductionOrderResponse submitOrder(UUID id, String comments, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionOperateAccess(httpRequest, "Submitting production order for validation");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Production order not found with ID: " + id));

        if (order.getStatus() == ProductionOrderStatus.VALIDATED || order.getStatus() == ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException("Order is already " + order.getStatus());
        }

        validateProcessedHeadsExcludeDoaAndDaa(order);

        order.setStatus(ProductionOrderStatus.PENDING_VALIDATION);
        order.setSubmittedAt(LocalDateTime.now());
        order.setSubmittedBy(currentEmployee);

        ProductionOrder updated = orderRepository.save(order);
        syncScheduleStatusFromOrder(updated);

        ProductionOrderReview review = new ProductionOrderReview(
                updated,
                currentEmployee,
                ProductionReviewAction.SUBMITTED,
                comments != null ? comments : "Submitted by Line Leader for supervisor validation");
        reviewRepository.save(review);

        recordAuditLog(updated, "production_orders", updated.getId(), "SUBMIT", currentEmployee,
                "Submitted production order " + updated.getOrderNumber() + " for supervisor review.");

        notifyRoleSafely(
                "PRODUCTION_SUPERVISOR",
                "Production Order Pending Validation",
                "Production Order " + updated.getOrderNumber() + " (" + updated.getProductionDate() + ") has been submitted for supervisor validation.",
                "PRODUCTION_ORDER_SUBMITTED",
                "HIGH",
                "/production/validation",
                updated.getId() != null ? updated.getId().toString() : null,
                "PRODUCTION_ORDER");

        return toResponse(updated);
    }

    /**
     * Returns submitted order for corrections (PENDING_VALIDATION -> RETURNED).
     */
    @Transactional
    public ProductionOrderResponse returnOrder(UUID id, String comments, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionValidationAccess(httpRequest, "Returning production order");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Production order not found with ID: " + id));

        if (order.getStatus() != ProductionOrderStatus.PENDING_VALIDATION) {
            throw new IllegalStateException("Only orders pending validation can be returned");
        }

        order.setStatus(ProductionOrderStatus.RETURNED);
        ProductionOrder updated = orderRepository.save(order);
        syncScheduleStatusFromOrder(updated);

        ProductionOrderReview review = new ProductionOrderReview(
                updated,
                currentEmployee,
                ProductionReviewAction.RETURNED,
                comments != null ? comments : "Returned for corrections");
        reviewRepository.save(review);

        recordAuditLog(updated, "production_orders", updated.getId(), "RETURN", currentEmployee,
                "Returned production order " + updated.getOrderNumber() + ". Comments: " + comments);

        if (updated.getLineLeader() != null) {
            notifyEmployeeSafely(
                    updated.getLineLeader().getId(),
                    "Production Order Returned for Correction",
                    "Production Order " + updated.getOrderNumber() + " was returned by supervisor." +
                            (comments != null && !comments.isBlank() ? " Comments: " + comments : ""),
                    "PRODUCTION_ORDER_RETURNED",
                    "HIGH",
                    "/production/orders",
                    updated.getId() != null ? updated.getId().toString() : null,
                    "PRODUCTION_ORDER");
        }

        return toResponse(updated);
    }

    /**
     * Validates production order (PENDING_VALIDATION -> VALIDATED).
     * Enforces the critical rule: Line Leader cannot validate their own production order!
     */
    @Transactional
    public ProductionOrderResponse validateOrder(UUID id, String comments, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionValidationAccess(httpRequest, "Validating production order");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Production order not found with ID: " + id));

        if (order.getStatus() != ProductionOrderStatus.PENDING_VALIDATION) {
            throw new IllegalStateException("Only orders pending validation can be validated");
        }

        // CRITICAL BUSINESS RULE: Line Leader cannot validate their own production order
        if (!currentUserResolver.isSuperUser(httpRequest)) {
            if (currentEmployee != null && order.getLineLeader() != null
                    && order.getLineLeader().getId().equals(currentEmployee.getId())) {
                throw new AccessDeniedException("Permission denied: A Line Leader cannot validate their own production order. A Production Supervisor must validate it.");
            }
        }

        validateProcessedHeadsExcludeDoaAndDaa(order);

        order.setStatus(ProductionOrderStatus.VALIDATED);
        order.setValidatedAt(LocalDateTime.now());
        order.setValidatedBy(currentEmployee);

        ProductionOrder updated = orderRepository.save(order);
        syncScheduleStatusFromOrder(updated);

        ProductionOrderReview review = new ProductionOrderReview(
                updated,
                currentEmployee,
                ProductionReviewAction.VALIDATED,
                comments != null ? comments : "Approved and validated by Production Supervisor");
        reviewRepository.save(review);

        recordAuditLog(updated, "production_orders", updated.getId(), "VALIDATE", currentEmployee,
                "Validated production order " + updated.getOrderNumber());

        // Notify Stock Custodian that dressed chicken output is now validated and eligible for custody handover
        notifyRoleSafely(
                "STOCK_CUSTODIAN",
                "Validated Production Order Ready for Custody Handover",
                "Production Order " + updated.getOrderNumber() + " (" + updated.getProductionDate() + ") has been validated and is eligible for dressed chicken custody handover.",
                "PRODUCTION_ORDER_VALIDATED",
                "HIGH",
                "/bird-custody/receiving",
                updated.getId() != null ? updated.getId().toString() : null,
                "PRODUCTION_ORDER");

        if (updated.getLineLeader() != null) {
            notifyEmployeeSafely(
                    updated.getLineLeader().getId(),
                    "Production Order Validated",
                    "Production Order " + updated.getOrderNumber() + " has been approved and validated.",
                    "PRODUCTION_ORDER_VALIDATED",
                    "MEDIUM",
                    "/production/orders",
                    updated.getId() != null ? updated.getId().toString() : null,
                    "PRODUCTION_ORDER");
        }

        return toResponse(updated);
    }

    /**
     * Closes and locks production order (VALIDATED -> CLOSED).
     */
    @Transactional
    public ProductionOrderResponse closeOrder(UUID id, String comments, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionValidationAccess(httpRequest, "Closing production order");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Production order not found with ID: " + id));

        if (order.getStatus() != ProductionOrderStatus.VALIDATED) {
            throw new IllegalStateException("Only validated orders can be closed and locked");
        }

        order.setStatus(ProductionOrderStatus.CLOSED);
        order.setClosedAt(LocalDateTime.now());
        order.setClosedBy(currentEmployee);

        ProductionOrder updated = orderRepository.save(order);
        syncScheduleStatusFromOrder(updated);

        ProductionOrderReview review = new ProductionOrderReview(
                updated,
                currentEmployee,
                ProductionReviewAction.CLOSED,
                comments != null ? comments : "Closed and permanently locked");
        reviewRepository.save(review);

        recordAuditLog(updated, "production_orders", updated.getId(), "CLOSE", currentEmployee,
                "Closed and locked production order " + updated.getOrderNumber());

        return toResponse(updated);
    }

    /**
     * Authorized reopening of a validated or closed order.
     * Validated records cannot be silently edited. Reopening requires authorization and creates an audit record.
     */
    @Transactional
    public ProductionOrderResponse reopenOrder(UUID id, String reason, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionValidationAccess(httpRequest, "Reopening locked production order");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Production order not found with ID: " + id));

        if (order.getStatus() != ProductionOrderStatus.VALIDATED && order.getStatus() != ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException("Order is not currently locked. Current status: " + order.getStatus());
        }

        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("A formal justification/reason is required to reopen a finalized production order.");
        }

        ProductionOrderStatus oldStatus = order.getStatus();
        order.setStatus(ProductionOrderStatus.RETURNED);

        ProductionOrder updated = orderRepository.save(order);
        syncScheduleStatusFromOrder(updated);

        ProductionOrderReview review = new ProductionOrderReview(
                updated,
                currentEmployee,
                ProductionReviewAction.REOPENED,
                "Reopened from " + oldStatus + ". Reason: " + reason.trim());
        reviewRepository.save(review);

        recordAuditLog(updated, "production_orders", updated.getId(), "REOPEN", currentEmployee,
                "Authorized reopening of production order " + updated.getOrderNumber() + " from " + oldStatus + ". Justification: " + reason.trim());

        String reopenMsg = "Locked Production Order " + updated.getOrderNumber() + " was reopened from " + oldStatus + ". Justification: " + reason.trim();
        notifyRoleSafely("COO", "Locked Production Order Reopened", reopenMsg, "PRODUCTION_ORDER_REOPENED", "URGENT", "/production/validation",
                updated.getId() != null ? updated.getId().toString() : null, "PRODUCTION_ORDER");
        notifyRoleSafely("CEO", "Locked Production Order Reopened", reopenMsg, "PRODUCTION_ORDER_REOPENED", "URGENT", "/production/validation",
                updated.getId() != null ? updated.getId().toString() : null, "PRODUCTION_ORDER");

        return toResponse(updated);
    }

    private void syncScheduleStatusFromOrder(ProductionOrder order) {
        if (order == null || order.getSchedule() == null || order.getStatus() == null) {
            return;
        }
        ProductionSchedule schedule = order.getSchedule();
        if (schedule.getStatus() == ProductionScheduleStatus.CANCELLED) {
            return;
        }
        ProductionScheduleStatus targetStatus = ProductionScheduleStatus.fromOrderStatus(order.getStatus());
        if (schedule.getStatus() != targetStatus) {
            schedule.setStatus(targetStatus);
            scheduleRepository.save(schedule);
        }
    }

    private void notifyRoleSafely(String role, String title, String message, String type, String priority, String url, String refId, String refType) {
        if (notificationService == null) return;
        try {
            notificationService.sendRoleNotification(role, title, message, type, priority, url, refId, refType);
        } catch (Exception ignored) {
        }
    }

    private void notifyEmployeeSafely(UUID employeeId, String title, String message, String type, String priority, String url, String refId, String refType) {
        if (notificationService == null || employeeId == null) return;
        try {
            notificationService.sendEmployeeNotification(employeeId, title, message, type, priority, url, refId, refType);
        } catch (Exception ignored) {
        }
    }

    /**
     * Retrieves audit trail logs for a production order.
     */
    @Transactional(readOnly = true)
    public List<ProductionAuditLogResponse> getAuditLogs(UUID orderId, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing production audit logs");
        return auditLogRepository.findByProductionOrderIdOrderByTimestampDesc(orderId).stream()
                .map(this::toAuditResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves review history for a production order.
     */
    @Transactional(readOnly = true)
    public List<ProductionOrderReviewResponse> getReviewHistory(UUID orderId, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing production review history");
        return reviewRepository.findByProductionOrderIdOrderByReviewedAtDesc(orderId).stream()
                .map(this::toReviewResponse)
                .collect(Collectors.toList());
    }

    private void validateProcessedHeadsExcludeDoaAndDaa(ProductionOrder order) {
        if (order == null || order.getId() == null || receiptRepository == null) {
            return;
        }
        List<LiveChickenReceipt> receipts = receiptRepository.findByProductionOrderId(order.getId());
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

        int orderProcessed = order.getActualHeadsProcessed() != null ? order.getActualHeadsProcessed() : 0;
        int outputProcessed = 0;
        int outputDressedAndClassified = 0;
        if (outputRepository != null) {
            ProductionOutput out = outputRepository.findByProductionOrderId(order.getId()).orElse(null);
            if (out != null) {
                outputProcessed = out.getHeadsProcessed() != null ? out.getHeadsProcessed() : 0;
                outputDressedAndClassified = (out.getRegularWholeHeads() != null ? out.getRegularWholeHeads() : 0)
                        + (out.getFcbHeads() != null ? out.getFcbHeads() : 0)
                        + (out.getFccHeads() != null ? out.getFccHeads() : 0)
                        + (out.getFullyCondemnedHeads() != null ? out.getFullyCondemnedHeads() : 0);
            }
        }

        int processedOrDressedHeads = Math.max(orderProcessed, Math.max(outputProcessed, outputDressedAndClassified));
        if (processedOrDressedHeads > totalAvailable) {
            throw new IllegalStateException(
                    "Cannot proceed: processed/dressed heads (" + processedOrDressedHeads + ") exceed available live birds for processing (" +
                    totalAvailable + " out of " + totalDelivered + " delivered). DOA (" + totalDoa +
                    ") and DAA (" + totalDaa + ") birds must not be processed or dressed.");
        }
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

    public ProductionOrderResponse toResponse(ProductionOrder o) {
        ProductionOrderResponse dto = new ProductionOrderResponse();
        dto.setId(o.getId());
        dto.setOrderNumber(o.getOrderNumber());

        if (o.getSchedule() != null) {
            dto.setScheduleId(o.getSchedule().getId());
            dto.setScheduleNumber(o.getSchedule().getScheduleNumber());
        }

        dto.setProductionDate(o.getProductionDate());
        dto.setProductionLine(o.getProductionLine());
        dto.setTargetHeads(o.getTargetHeads());
        dto.setActualHeadsProcessed(o.getActualHeadsProcessed());

        if (o.getTargetHeads() != null && o.getTargetHeads() > 0 && o.getActualHeadsProcessed() != null) {
            double rate = ((double) o.getActualHeadsProcessed() / o.getTargetHeads()) * 100.0;
            dto.setTargetAchievementRate(Math.round(rate * 100.0) / 100.0);
        } else {
            dto.setTargetAchievementRate(0.0);
        }

        if (o.getLineLeader() != null) {
            dto.setLineLeaderId(o.getLineLeader().getId());
            dto.setLineLeaderName(o.getLineLeader().getFirstName() + " " + o.getLineLeader().getLastName());
        }

        if (o.getSupervisor() != null) {
            dto.setSupervisorId(o.getSupervisor().getId());
            dto.setSupervisorName(o.getSupervisor().getFirstName() + " " + o.getSupervisor().getLastName());
        }

        dto.setStatus(o.getStatus());
        dto.setStartedAt(o.getStartedAt());
        dto.setCompletedAt(o.getCompletedAt());
        dto.setSubmittedAt(o.getSubmittedAt());

        if (o.getSubmittedBy() != null) {
            dto.setSubmittedById(o.getSubmittedBy().getId());
            dto.setSubmittedByName(o.getSubmittedBy().getFirstName() + " " + o.getSubmittedBy().getLastName());
        }

        dto.setValidatedAt(o.getValidatedAt());
        if (o.getValidatedBy() != null) {
            dto.setValidatedById(o.getValidatedBy().getId());
            dto.setValidatedByName(o.getValidatedBy().getFirstName() + " " + o.getValidatedBy().getLastName());
        }

        dto.setClosedAt(o.getClosedAt());
        if (o.getClosedBy() != null) {
            dto.setClosedById(o.getClosedBy().getId());
            dto.setClosedByName(o.getClosedBy().getFirstName() + " " + o.getClosedBy().getLastName());
        }

        dto.setNotes(o.getNotes());

        List<ProductionOrderReview> reviews = reviewRepository.findByProductionOrderIdOrderByReviewedAtDesc(o.getId());
        if (!reviews.isEmpty()) {
            dto.setReviewHistory(reviews.stream().map(this::toReviewResponse).collect(Collectors.toList()));
        } else {
            dto.setReviewHistory(Collections.emptyList());
        }

        dto.setCreatedAt(o.getCreatedAt());
        dto.setUpdatedAt(o.getUpdatedAt());
        return dto;
    }

    public ProductionOrderReviewResponse toReviewResponse(ProductionOrderReview r) {
        ProductionOrderReviewResponse dto = new ProductionOrderReviewResponse();
        dto.setId(r.getId());
        if (r.getReviewer() != null) {
            dto.setReviewerId(r.getReviewer().getId());
            dto.setReviewerName(r.getReviewer().getFirstName() + " " + r.getReviewer().getLastName());
        }
        dto.setAction(r.getAction());
        dto.setComments(r.getComments());
        dto.setReviewedAt(r.getReviewedAt());
        return dto;
    }

    public ProductionAuditLogResponse toAuditResponse(ProductionAuditLog l) {
        ProductionAuditLogResponse dto = new ProductionAuditLogResponse();
        dto.setId(l.getId());
        if (l.getProductionOrder() != null) {
            dto.setProductionOrderId(l.getProductionOrder().getId());
        }
        dto.setEntityName(l.getEntityName());
        dto.setEntityId(l.getEntityId());
        dto.setAction(l.getAction());
        if (l.getPerformedBy() != null) {
            dto.setPerformedById(l.getPerformedBy().getId());
            dto.setPerformedByName(l.getPerformedBy().getFirstName() + " " + l.getPerformedBy().getLastName());
        }
        dto.setDetails(l.getDetails());
        dto.setTimestamp(l.getTimestamp());
        return dto;
    }
}
