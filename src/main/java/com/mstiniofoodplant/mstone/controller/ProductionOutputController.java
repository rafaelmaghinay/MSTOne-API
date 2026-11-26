package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOutputCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.ProductionOutputReconciliationResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOutputResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOutputUpdateRequest;
import com.mstiniofoodplant.mstone.service.ProductionOutputService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/production/outputs")
public class ProductionOutputController {

    private final ProductionOutputService outputService;

    public ProductionOutputController(ProductionOutputService outputService) {
        this.outputService = outputService;
    }

    /**
     * POST /api/production/outputs - Record consolidated daily production output
     */
    @PostMapping
    public ResponseEntity<ApiResponse> createOutput(
            @Valid @RequestBody ProductionOutputCreateRequest request,
            HttpServletRequest httpRequest) {
        try {
            ProductionOutputResponse created = outputService.createOutput(request, httpRequest);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse(true, "Daily production output recorded successfully", created));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to record daily production output: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/outputs - List production outputs with filters
     */
    @GetMapping
    public ResponseEntity<ApiResponse> getOutputs(
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            HttpServletRequest httpRequest) {
        try {
            List<ProductionOutputResponse> outputs = outputService.getOutputs(orderId, startDate, endDate, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production outputs retrieved successfully", outputs));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to list production outputs: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/outputs/{id} - Get production output by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getOutputById(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        try {
            ProductionOutputResponse output = outputService.getOutputById(id, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production output retrieved successfully", output));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve production output: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/outputs/order/{orderId} - Get production output by order ID
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse> getOutputByOrderId(
            @PathVariable UUID orderId,
            HttpServletRequest httpRequest) {
        try {
            ProductionOutputResponse output = outputService.getOutputByOrderId(orderId, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production output for order retrieved successfully", output));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve production output for order: " + e.getMessage()));
        }
    }

    /**
     * PUT /api/production/outputs/{id} - Update daily production output
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateOutput(
            @PathVariable UUID id,
            @Valid @RequestBody ProductionOutputUpdateRequest request,
            HttpServletRequest httpRequest) {
        try {
            ProductionOutputResponse updated = outputService.updateOutput(id, request, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production output updated successfully", updated));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to update production output: " + e.getMessage()));
        }
    }

    /**
     * DELETE /api/production/outputs/{id} - Delete daily production output
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteOutput(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        try {
            outputService.deleteOutput(id, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production output deleted successfully"));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to delete production output: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/outputs/order/{orderId}/reconciliation - Preview reconciliation and yields for order
     */
    @GetMapping("/order/{orderId}/reconciliation")
    public ResponseEntity<ApiResponse> getReconciliationPreview(
            @PathVariable UUID orderId,
            HttpServletRequest httpRequest) {
        try {
            ProductionOutputReconciliationResponse reconciliation = outputService.getReconciliationPreview(orderId, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production output reconciliation retrieved successfully", reconciliation));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve reconciliation: " + e.getMessage()));
        }
    }
}
