package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.production.OrderQaSummaryResponse;
import com.mstiniofoodplant.mstone.dto.production.QaDefectReasonCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.QaDefectReasonResponse;
import com.mstiniofoodplant.mstone.dto.production.QaInspectionCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.QaInspectionResponse;
import com.mstiniofoodplant.mstone.dto.production.QaInspectionUpdateRequest;
import com.mstiniofoodplant.mstone.enums.QaProductDisposition;
import com.mstiniofoodplant.mstone.service.ProductionQaService;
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
@RequestMapping("/api/production/qa")
public class ProductionQaController {

    private final ProductionQaService qaService;

    public ProductionQaController(ProductionQaService qaService) {
        this.qaService = qaService;
    }

    /**
     * GET /api/production/qa/defect-reasons - List defect reasons
     */
    @GetMapping("/defect-reasons")
    public ResponseEntity<ApiResponse> getDefectReasons(
            @RequestParam(required = false, defaultValue = "false") boolean includeInactive,
            HttpServletRequest httpRequest) {
        try {
            List<QaDefectReasonResponse> reasons = includeInactive
                    ? qaService.getAllDefectReasons(httpRequest)
                    : qaService.getActiveDefectReasons(httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "QA defect reasons retrieved successfully", reasons));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve QA defect reasons: " + e.getMessage()));
        }
    }

    /**
     * POST /api/production/qa/defect-reasons - Create a new master defect reason
     */
    @PostMapping("/defect-reasons")
    public ResponseEntity<ApiResponse> createDefectReason(
            @Valid @RequestBody QaDefectReasonCreateRequest request,
            HttpServletRequest httpRequest) {
        try {
            QaDefectReasonResponse created = qaService.createDefectReason(request, httpRequest);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse(true, "QA defect reason created successfully", created));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to create QA defect reason: " + e.getMessage()));
        }
    }

    /**
     * POST /api/production/qa/inspections - Record a QA inspection batch
     */
    @PostMapping("/inspections")
    public ResponseEntity<ApiResponse> createInspection(
            @Valid @RequestBody QaInspectionCreateRequest request,
            HttpServletRequest httpRequest) {
        try {
            QaInspectionResponse created = qaService.createInspection(request, httpRequest);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse(true, "QA inspection recorded successfully", created));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to record QA inspection: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/qa/inspections - Filter QA inspections
     */
    @GetMapping("/inspections")
    public ResponseEntity<ApiResponse> getInspections(
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) QaProductDisposition disposition,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            HttpServletRequest httpRequest) {
        try {
            List<QaInspectionResponse> inspections = qaService.getInspections(orderId, disposition, startDate, endDate, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "QA inspections retrieved successfully", inspections));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to list QA inspections: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/qa/inspections/{id} - Get inspection by ID
     */
    @GetMapping("/inspections/{id}")
    public ResponseEntity<ApiResponse> getInspectionById(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        try {
            QaInspectionResponse inspection = qaService.getInspectionById(id, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "QA inspection retrieved successfully", inspection));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve QA inspection: " + e.getMessage()));
        }
    }

    /**
     * PUT /api/production/qa/inspections/{id} - Update inspection batch
     */
    @PutMapping("/inspections/{id}")
    public ResponseEntity<ApiResponse> updateInspection(
            @PathVariable UUID id,
            @Valid @RequestBody QaInspectionUpdateRequest request,
            HttpServletRequest httpRequest) {
        try {
            QaInspectionResponse updated = qaService.updateInspection(id, request, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "QA inspection updated successfully", updated));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to update QA inspection: " + e.getMessage()));
        }
    }

    /**
     * DELETE /api/production/qa/inspections/{id} - Delete QA inspection batch
     */
    @DeleteMapping("/inspections/{id}")
    public ResponseEntity<ApiResponse> deleteInspection(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        try {
            qaService.deleteInspection(id, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "QA inspection deleted successfully"));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to delete QA inspection: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/qa/order/{orderId}/summary - Order QA summary with FCB (4%) and FCC (1%) allowances
     */
    @GetMapping("/order/{orderId}/summary")
    public ResponseEntity<ApiResponse> getOrderQaSummary(
            @PathVariable UUID orderId,
            HttpServletRequest httpRequest) {
        try {
            OrderQaSummaryResponse summary = qaService.getOrderQaSummary(orderId, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Order QA summary retrieved successfully", summary));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve order QA summary: " + e.getMessage()));
        }
    }
}
