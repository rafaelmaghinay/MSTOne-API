package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleAssignmentRequest;
import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleRosterResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleStationSpecDto;
import com.mstiniofoodplant.mstone.dto.production.ProductionScheduleUpdateRequest;
import com.mstiniofoodplant.mstone.enums.ProductionScheduleStatus;
import com.mstiniofoodplant.mstone.service.ProductionScheduleService;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/production/schedules")
public class ProductionScheduleController {

    private final ProductionScheduleService scheduleService;

    public ProductionScheduleController(ProductionScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    /**
     * GET /api/production/schedules/stations - List all Dirty Area and Clean Area station requirements
     */
    @GetMapping("/stations")
    public ResponseEntity<ApiResponse> getStations(HttpServletRequest httpRequest) {
        try {
            List<ProductionScheduleStationSpecDto> stations = scheduleService.getStationSpecifications(httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production schedule stations retrieved successfully", stations));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve production schedule stations: " + e.getMessage()));
        }
    }

    /**
     * POST /api/production/schedules - Create a new production schedule
     */
    @PostMapping
    public ResponseEntity<ApiResponse> createSchedule(
            @Valid @RequestBody ProductionScheduleCreateRequest request,
            HttpServletRequest httpRequest) {
        try {
            ProductionScheduleResponse created = scheduleService.createSchedule(request, httpRequest);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse(true, "Production schedule created successfully", created));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to create production schedule: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/schedules - List production schedules with optional filters
     */
    @GetMapping
    public ResponseEntity<ApiResponse> getSchedules(
            @RequestParam(required = false) ProductionScheduleStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID receivingLeaderId,
            @RequestParam(required = false) UUID supervisorId,
            @RequestParam(required = false) UUID dirtyQaId,
            @RequestParam(required = false) UUID cleanQaId,
            HttpServletRequest httpRequest) {
        try {
            List<ProductionScheduleResponse> schedules = scheduleService.getSchedules(
                    status, startDate, endDate, receivingLeaderId, supervisorId, dirtyQaId, cleanQaId, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production schedules retrieved successfully", schedules));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve production schedules: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/schedules/{id} - Get schedule detail by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getScheduleById(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        try {
            ProductionScheduleResponse schedule = scheduleService.getScheduleById(id, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production schedule retrieved successfully", schedule));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve production schedule: " + e.getMessage()));
        }
    }

    /**
     * PUT /api/production/schedules/{id} - Update schedule
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateSchedule(
            @PathVariable UUID id,
            @Valid @RequestBody ProductionScheduleUpdateRequest request,
            HttpServletRequest httpRequest) {
        try {
            ProductionScheduleResponse updated = scheduleService.updateSchedule(id, request, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production schedule updated successfully", updated));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to update production schedule: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/schedules/{id}/assignments - Get Dirty Area & Clean Area roster for a schedule
     */
    @GetMapping("/{id}/assignments")
    public ResponseEntity<ApiResponse> getScheduleAssignments(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        try {
            ProductionScheduleRosterResponse roster = scheduleService.getScheduleRoster(id, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production schedule assignments retrieved successfully", roster));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve production schedule assignments: " + e.getMessage()));
        }
    }

    /**
     * PUT /api/production/schedules/{id}/assignments - Replace all Dirty/Clean Area assignments for a schedule
     */
    @PutMapping("/{id}/assignments")
    public ResponseEntity<ApiResponse> replaceScheduleAssignments(
            @PathVariable UUID id,
            @Valid @RequestBody List<ProductionScheduleAssignmentRequest> assignments,
            HttpServletRequest httpRequest) {
        try {
            ProductionScheduleRosterResponse roster = scheduleService.replaceScheduleAssignments(id, assignments, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production schedule assignments updated successfully", roster));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to update production schedule assignments: " + e.getMessage()));
        }
    }

    /**
     * POST /api/production/schedules/{id}/assignments - Add a single member assignment to a schedule
     */
    @PostMapping("/{id}/assignments")
    public ResponseEntity<ApiResponse> addScheduleAssignment(
            @PathVariable UUID id,
            @Valid @RequestBody ProductionScheduleAssignmentRequest assignment,
            HttpServletRequest httpRequest) {
        try {
            ProductionScheduleRosterResponse roster = scheduleService.addScheduleAssignment(id, assignment, httpRequest);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse(true, "Member assigned to production schedule successfully", roster));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to add production schedule assignment: " + e.getMessage()));
        }
    }

    /**
     * DELETE /api/production/schedules/{id}/assignments/{assignmentId} - Remove a member assignment from a schedule
     */
    @DeleteMapping("/{id}/assignments/{assignmentId}")
    public ResponseEntity<ApiResponse> removeScheduleAssignment(
            @PathVariable UUID id,
            @PathVariable UUID assignmentId,
            HttpServletRequest httpRequest) {
        try {
            ProductionScheduleRosterResponse roster = scheduleService.removeScheduleAssignment(id, assignmentId, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Member removed from production schedule successfully", roster));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to remove production schedule assignment: " + e.getMessage()));
        }
    }

    /**
     * POST /api/production/schedules/{id}/cancel - Cancel schedule
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse> cancelSchedule(
            @PathVariable UUID id,
            @RequestBody(required = false) Map<String, String> payload,
            HttpServletRequest httpRequest) {
        try {
            String reason = payload != null ? payload.get("reason") : null;
            ProductionScheduleResponse cancelled = scheduleService.cancelSchedule(id, reason, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production schedule cancelled successfully", cancelled));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to cancel production schedule: " + e.getMessage()));
        }
    }

    /**
     * POST /api/production/schedules/{id}/generate-order - Generate Daily Production Order from schedule
     */
    @PostMapping("/{id}/generate-order")
    public ResponseEntity<ApiResponse> generateOrder(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        try {
            ProductionScheduleResponse result = scheduleService.generateProductionOrderFromSchedule(id, httpRequest);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse(true, "Daily Production Order generated successfully from schedule", result));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to generate production order: " + e.getMessage()));
        }
    }
}
