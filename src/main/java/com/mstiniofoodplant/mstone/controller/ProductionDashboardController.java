package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.production.ExecutiveDashboardResponse;
import com.mstiniofoodplant.mstone.dto.production.LineLeaderDashboardResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionDashboardResponse;
import com.mstiniofoodplant.mstone.dto.production.QaDashboardResponse;
import com.mstiniofoodplant.mstone.dto.production.SupervisorDashboardResponse;
import com.mstiniofoodplant.mstone.service.ProductionDashboardService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/production/dashboard")
public class ProductionDashboardController {

    private final ProductionDashboardService dashboardService;

    public ProductionDashboardController(ProductionDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * GET /api/production/dashboard - Automatically resolves role-specific production dashboard.
     */
    @GetMapping
    public ResponseEntity<ApiResponse> getRoleBasedDashboard(
            @RequestParam(required = false) String view,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID orderId,
            HttpServletRequest httpRequest) {
        try {
            ProductionDashboardResponse dashboard = dashboardService.getRoleBasedDashboard(
                    view, date, startDate, endDate, orderId, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Production dashboard retrieved successfully", dashboard));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve production dashboard: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/dashboard/line-leader - Line Leader dashboard
     */
    @GetMapping("/line-leader")
    public ResponseEntity<ApiResponse> getLineLeaderDashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) UUID orderId,
            HttpServletRequest httpRequest) {
        try {
            LineLeaderDashboardResponse dashboard = dashboardService.getLineLeaderDashboard(date, orderId, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Line Leader dashboard retrieved successfully", dashboard));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve Line Leader dashboard: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/dashboard/qa - QA Personnel dashboard
     */
    @GetMapping("/qa")
    public ResponseEntity<ApiResponse> getQaDashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) UUID orderId,
            HttpServletRequest httpRequest) {
        try {
            QaDashboardResponse dashboard = dashboardService.getQaDashboard(date, orderId, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "QA dashboard retrieved successfully", dashboard));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve QA dashboard: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/dashboard/supervisor - Production Supervisor dashboard
     */
    @GetMapping("/supervisor")
    public ResponseEntity<ApiResponse> getSupervisorDashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            HttpServletRequest httpRequest) {
        try {
            SupervisorDashboardResponse dashboard = dashboardService.getSupervisorDashboard(date, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Supervisor dashboard retrieved successfully", dashboard));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve Supervisor dashboard: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/dashboard/executive - COO and CEO executive dashboard
     */
    @GetMapping("/executive")
    public ResponseEntity<ApiResponse> getExecutiveDashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest httpRequest) {
        try {
            ExecutiveDashboardResponse dashboard = dashboardService.getExecutiveDashboard(startDate, endDate, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Executive production dashboard retrieved successfully", dashboard));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve Executive dashboard: " + e.getMessage()));
        }
    }
}
