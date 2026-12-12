package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.production.HourlyLogCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.HourlyLogResponse;
import com.mstiniofoodplant.mstone.dto.production.HourlyLogUpdateRequest;
import com.mstiniofoodplant.mstone.dto.production.OrderHourlyMonitoringResponse;
import com.mstiniofoodplant.mstone.enums.HourlyLogStatus;
import com.mstiniofoodplant.mstone.service.ProductionHourlyLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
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

import java.time.LocalTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/production/hourly-logs")
public class ProductionHourlyLogController {

    public static final String HOURLY_MONITORING_DISABLED_MESSAGE =
            "Hourly Production Monitoring is currently under development and temporarily unavailable.";

    private final ProductionHourlyLogService hourlyLogService;
    private boolean hourlyMonitoringEnabled = false;

    public ProductionHourlyLogController(ProductionHourlyLogService hourlyLogService) {
        this.hourlyLogService = hourlyLogService;
    }

    @Value("${app.features.hourly-monitoring.enabled:false}")
    public void setHourlyMonitoringEnabled(boolean hourlyMonitoringEnabled) {
        this.hourlyMonitoringEnabled = hourlyMonitoringEnabled;
    }

    private ResponseEntity<ApiResponse> serviceUnavailableResponse() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ApiResponse(false, HOURLY_MONITORING_DISABLED_MESSAGE));
    }

    /**
     * POST /api/production/hourly-logs - Record an hourly production entry
     */
    @PostMapping
    public ResponseEntity<ApiResponse> createLog(
            @Valid @RequestBody HourlyLogCreateRequest request,
            HttpServletRequest httpRequest) {
        if (!hourlyMonitoringEnabled) {
            return serviceUnavailableResponse();
        }
        try {
            HourlyLogResponse created = hourlyLogService.createLog(request, httpRequest);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse(true, "Hourly production log recorded successfully", created));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to record hourly log: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/hourly-logs - List hourly logs with optional filters
     */
    @GetMapping
    public ResponseEntity<ApiResponse> getLogs(
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) HourlyLogStatus status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "HH:mm[:ss]") LocalTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "HH:mm[:ss]") LocalTime endTime,
            HttpServletRequest httpRequest) {
        if (!hourlyMonitoringEnabled) {
            return serviceUnavailableResponse();
        }
        try {
            List<HourlyLogResponse> logs = hourlyLogService.getLogs(orderId, status, startTime, endTime, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Hourly production logs retrieved successfully", logs));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve hourly logs: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/hourly-logs/{id} - Get hourly log by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getLogById(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        if (!hourlyMonitoringEnabled) {
            return serviceUnavailableResponse();
        }
        try {
            HourlyLogResponse log = hourlyLogService.getLogById(id, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Hourly production log retrieved successfully", log));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve hourly log: " + e.getMessage()));
        }
    }

    /**
     * PUT /api/production/hourly-logs/{id} - Update an hourly production entry
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateLog(
            @PathVariable UUID id,
            @Valid @RequestBody HourlyLogUpdateRequest request,
            HttpServletRequest httpRequest) {
        if (!hourlyMonitoringEnabled) {
            return serviceUnavailableResponse();
        }
        try {
            HourlyLogResponse updated = hourlyLogService.updateLog(id, request, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Hourly production log updated successfully", updated));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to update hourly log: " + e.getMessage()));
        }
    }

    /**
     * DELETE /api/production/hourly-logs/{id} - Delete an hourly production entry
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteLog(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        if (!hourlyMonitoringEnabled) {
            return serviceUnavailableResponse();
        }
        try {
            hourlyLogService.deleteLog(id, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Hourly production log deleted successfully"));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to delete hourly log: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/hourly-logs/order/{orderId} - Get order hourly monitoring and missing intervals
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse> getOrderHourlyMonitoring(
            @PathVariable UUID orderId,
            HttpServletRequest httpRequest) {
        if (!hourlyMonitoringEnabled) {
            return serviceUnavailableResponse();
        }
        try {
            OrderHourlyMonitoringResponse monitoring = hourlyLogService.getOrderHourlyMonitoring(orderId, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Order hourly monitoring retrieved successfully", monitoring));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve hourly monitoring: " + e.getMessage()));
        }
    }

    /**
     * POST /api/production/hourly-logs/order/{orderId}/generate-slots - Pre-generate standard 8-hour shift time slots
     */
    @PostMapping("/order/{orderId}/generate-slots")
    public ResponseEntity<ApiResponse> generateStandardSlots(
            @PathVariable UUID orderId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "HH:mm[:ss]") LocalTime shiftStart,
            @RequestParam(required = false) Integer operatingHours,
            @RequestParam(required = false) Integer breakIndex,
            HttpServletRequest httpRequest) {
        if (!hourlyMonitoringEnabled) {
            return serviceUnavailableResponse();
        }
        try {
            List<HourlyLogResponse> slots = hourlyLogService.generateStandardSlots(orderId, shiftStart, operatingHours, breakIndex, httpRequest);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse(true, "Shift hourly slots generated successfully", slots));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to generate shift slots: " + e.getMessage()));
        }
    }
}
