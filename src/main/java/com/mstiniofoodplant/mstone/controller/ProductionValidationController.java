package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.production.PendingValidationOrderDto;
import com.mstiniofoodplant.mstone.dto.production.ProductionOrderResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionValidationPackageResponse;
import com.mstiniofoodplant.mstone.dto.production.ValidationActionRequest;
import com.mstiniofoodplant.mstone.service.ProductionValidationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/production/validation")
public class ProductionValidationController {

    private final ProductionValidationService validationService;

    public ProductionValidationController(ProductionValidationService validationService) {
        this.validationService = validationService;
    }

    /**
     * GET /api/production/validation/pending - Get orders awaiting supervisor validation
     */
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse> getPendingValidationOrders(HttpServletRequest httpRequest) {
        try {
            List<PendingValidationOrderDto> pending = validationService.getPendingValidationOrders(httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Pending validation orders retrieved successfully", pending));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve pending validation orders: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/validation/order/{orderId} - Get comprehensive validation dossier & checklist
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse> getValidationPackage(
            @PathVariable UUID orderId,
            HttpServletRequest httpRequest) {
        try {
            ProductionValidationPackageResponse validationPackage = validationService.getValidationPackage(orderId, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production validation package retrieved successfully", validationPackage));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to build validation package: " + e.getMessage()));
        }
    }

    /**
     * POST /api/production/validation/order/{orderId}/submit - Submit order for supervisor review
     */
    @PostMapping("/order/{orderId}/submit")
    public ResponseEntity<ApiResponse> submitOrder(
            @PathVariable UUID orderId,
            @RequestBody(required = false) ValidationActionRequest request,
            HttpServletRequest httpRequest) {
        try {
            String comments = request != null ? request.getComments() : null;
            ProductionOrderResponse response = validationService.submitOrder(orderId, comments, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production order submitted for validation successfully", response));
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
     * POST /api/production/validation/order/{orderId}/return - Return order for correction
     */
    @PostMapping("/order/{orderId}/return")
    public ResponseEntity<ApiResponse> returnOrder(
            @PathVariable UUID orderId,
            @RequestBody(required = false) ValidationActionRequest request,
            HttpServletRequest httpRequest) {
        try {
            String comments = request != null ? request.getComments() : null;
            ProductionOrderResponse response = validationService.returnOrder(orderId, comments, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production order returned for correction successfully", response));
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
     * POST /api/production/validation/order/{orderId}/validate - Validate and approve order
     */
    @PostMapping("/order/{orderId}/validate")
    public ResponseEntity<ApiResponse> validateOrder(
            @PathVariable UUID orderId,
            @RequestBody(required = false) ValidationActionRequest request,
            HttpServletRequest httpRequest) {
        try {
            String comments = request != null ? request.getComments() : null;
            ProductionOrderResponse response = validationService.validateOrder(orderId, comments, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production order validated and approved successfully", response));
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
     * POST /api/production/validation/order/{orderId}/close - Close and lock production order
     */
    @PostMapping("/order/{orderId}/close")
    public ResponseEntity<ApiResponse> closeOrder(
            @PathVariable UUID orderId,
            @RequestBody(required = false) ValidationActionRequest request,
            HttpServletRequest httpRequest) {
        try {
            String comments = request != null ? request.getComments() : null;
            ProductionOrderResponse response = validationService.closeOrder(orderId, comments, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production order closed and locked successfully", response));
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
     * POST /api/production/validation/order/{orderId}/reopen - Authorized reopening of locked order
     */
    @PostMapping("/order/{orderId}/reopen")
    public ResponseEntity<ApiResponse> reopenOrder(
            @PathVariable UUID orderId,
            @RequestBody(required = false) ValidationActionRequest request,
            HttpServletRequest httpRequest) {
        try {
            String reason = request != null ? request.getComments() : null;
            ProductionOrderResponse response = validationService.reopenOrder(orderId, reason, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production order reopened successfully with audit entry", response));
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
}
