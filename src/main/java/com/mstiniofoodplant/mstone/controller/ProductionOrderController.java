package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionAuditLogResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOrderCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.ProductionOrderResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOrderReviewResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOrderUpdateRequest;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.service.ProductionOrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/production/orders")
public class ProductionOrderController {

    private final ProductionOrderService orderService;

    public ProductionOrderController(ProductionOrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * POST /api/production/orders - Create a new daily production order
     */
    @PostMapping
    public ResponseEntity<ApiResponse> createOrder(
            @Valid @RequestBody ProductionOrderCreateRequest request,
            HttpServletRequest httpRequest) {
        try {
            ProductionOrderResponse created = orderService.createOrder(request, httpRequest);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse(true, "Production order created successfully", created));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to create production order: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/orders - List production orders with optional filters
     */
    @GetMapping
    public ResponseEntity<ApiResponse> getOrders(
            @RequestParam(required = false) ProductionOrderStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID lineLeaderId,
            @RequestParam(required = false) UUID supervisorId,
            HttpServletRequest httpRequest) {
        try {
            List<ProductionOrderResponse> orders = orderService.getOrders(
                    status, startDate, endDate, lineLeaderId, supervisorId, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production orders retrieved successfully", orders));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve production orders: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/orders/{id} - Get order details by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getOrderById(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        try {
            ProductionOrderResponse order = orderService.getOrderById(id, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production order retrieved successfully", order));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve production order: " + e.getMessage()));
        }
    }

    /**
     * PUT /api/production/orders/{id} - Update production order details
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateOrder(
            @PathVariable UUID id,
            @Valid @RequestBody ProductionOrderUpdateRequest request,
            HttpServletRequest httpRequest) {
        try {
            ProductionOrderResponse updated = orderService.updateOrder(id, request, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production order updated successfully", updated));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to update production order: " + e.getMessage()));
        }
    }

    /**
     * POST /api/production/orders/{id}/start - Start production operations
     */
    @PostMapping("/{id}/start")
    public ResponseEntity<ApiResponse> startProduction(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        try {
            ProductionOrderResponse updated = orderService.startProduction(id, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production order marked as In Progress", updated));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to start production: " + e.getMessage()));
        }
    }

    /**
     * POST /api/production/orders/{id}/complete - Complete production operations
     */
    @PostMapping("/{id}/complete")
    public ResponseEntity<ApiResponse> completeProduction(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        try {
            ProductionOrderResponse updated = orderService.completeProduction(id, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production activities marked as Completed", updated));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to complete production: " + e.getMessage()));
        }
    }

    /**
     * POST /api/production/orders/{id}/submit - Submit order for supervisor validation
     */
    @PostMapping("/{id}/submit")
    public ResponseEntity<ApiResponse> submitOrder(
            @PathVariable UUID id,
            @RequestBody(required = false) Map<String, String> payload,
            HttpServletRequest httpRequest) {
        try {
            String comments = payload != null ? payload.get("comments") : null;
            ProductionOrderResponse updated = orderService.submitOrder(id, comments, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production order submitted for validation", updated));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to submit production order: " + e.getMessage()));
        }
    }

    /**
     * POST /api/production/orders/{id}/return - Return order for corrections
     */
    @PostMapping("/{id}/return")
    public ResponseEntity<ApiResponse> returnOrder(
            @PathVariable UUID id,
            @RequestBody(required = false) Map<String, String> payload,
            HttpServletRequest httpRequest) {
        try {
            String comments = payload != null ? payload.get("comments") : null;
            ProductionOrderResponse updated = orderService.returnOrder(id, comments, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production order returned for correction", updated));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to return production order: " + e.getMessage()));
        }
    }

    /**
     * POST /api/production/orders/{id}/validate - Validate production order
     * Business rule: Line Leader cannot validate their own order
     */
    @PostMapping("/{id}/validate")
    public ResponseEntity<ApiResponse> validateOrder(
            @PathVariable UUID id,
            @RequestBody(required = false) Map<String, String> payload,
            HttpServletRequest httpRequest) {
        try {
            String comments = payload != null ? payload.get("comments") : null;
            ProductionOrderResponse updated = orderService.validateOrder(id, comments, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production order validated successfully", updated));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to validate production order: " + e.getMessage()));
        }
    }

    /**
     * POST /api/production/orders/{id}/close - Close and lock production order
     */
    @PostMapping("/{id}/close")
    public ResponseEntity<ApiResponse> closeOrder(
            @PathVariable UUID id,
            @RequestBody(required = false) Map<String, String> payload,
            HttpServletRequest httpRequest) {
        try {
            String comments = payload != null ? payload.get("comments") : null;
            ProductionOrderResponse updated = orderService.closeOrder(id, comments, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production order closed and permanently locked", updated));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to close production order: " + e.getMessage()));
        }
    }

    /**
     * POST /api/production/orders/{id}/reopen - Authorized reopening of a locked order
     */
    @PostMapping("/{id}/reopen")
    public ResponseEntity<ApiResponse> reopenOrder(
            @PathVariable UUID id,
            @RequestBody Map<String, String> payload,
            HttpServletRequest httpRequest) {
        try {
            String reason = payload != null ? payload.get("reason") : null;
            ProductionOrderResponse updated = orderService.reopenOrder(id, reason, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production order reopened successfully", updated));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to reopen production order: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/orders/{id}/reviews - View review and validation history
     */
    @GetMapping("/{id}/reviews")
    public ResponseEntity<ApiResponse> getReviewHistory(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        try {
            List<ProductionOrderReviewResponse> reviews = orderService.getReviewHistory(id, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production order review history retrieved successfully", reviews));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve review history: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/orders/{id}/audit-logs - View audit trail logs
     */
    @GetMapping("/{id}/audit-logs")
    public ResponseEntity<ApiResponse> getAuditLogs(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        try {
            List<ProductionAuditLogResponse> logs = orderService.getAuditLogs(id, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production order audit logs retrieved successfully", logs));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve audit logs: " + e.getMessage()));
        }
    }
}
