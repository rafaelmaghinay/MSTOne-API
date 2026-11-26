package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.production.DowntimeCategoryCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.DowntimeCategoryResponse;
import com.mstiniofoodplant.mstone.dto.production.DowntimeEventCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.DowntimeEventResponse;
import com.mstiniofoodplant.mstone.dto.production.DowntimeEventUpdateRequest;
import com.mstiniofoodplant.mstone.dto.production.OrderDowntimeSummaryResponse;
import com.mstiniofoodplant.mstone.service.ProductionDowntimeService;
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
@RequestMapping("/api/production/downtime")
public class ProductionDowntimeController {

    private final ProductionDowntimeService downtimeService;

    public ProductionDowntimeController(ProductionDowntimeService downtimeService) {
        this.downtimeService = downtimeService;
    }

    /**
     * GET /api/production/downtime/categories - List downtime categories
     */
    @GetMapping("/categories")
    public ResponseEntity<ApiResponse> getCategories(
            @RequestParam(required = false, defaultValue = "false") boolean includeInactive,
            HttpServletRequest httpRequest) {
        try {
            List<DowntimeCategoryResponse> categories = includeInactive
                    ? downtimeService.getAllCategories(httpRequest)
                    : downtimeService.getActiveCategories(httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Downtime categories retrieved successfully", categories));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve downtime categories: " + e.getMessage()));
        }
    }

    /**
     * POST /api/production/downtime/categories - Create a new downtime category
     */
    @PostMapping("/categories")
    public ResponseEntity<ApiResponse> createCategory(
            @Valid @RequestBody DowntimeCategoryCreateRequest request,
            HttpServletRequest httpRequest) {
        try {
            DowntimeCategoryResponse created = downtimeService.createCategory(request, httpRequest);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse(true, "Downtime category created successfully", created));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to create downtime category: " + e.getMessage()));
        }
    }

    /**
     * POST /api/production/downtime/events - Record a downtime incident
     */
    @PostMapping("/events")
    public ResponseEntity<ApiResponse> createEvent(
            @Valid @RequestBody DowntimeEventCreateRequest request,
            HttpServletRequest httpRequest) {
        try {
            DowntimeEventResponse created = downtimeService.createEvent(request, httpRequest);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse(true, "Downtime incident recorded successfully", created));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to record downtime incident: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/downtime/events - List downtime events with optional filters
     */
    @GetMapping("/events")
    public ResponseEntity<ApiResponse> getEvents(
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            HttpServletRequest httpRequest) {
        try {
            List<DowntimeEventResponse> events = downtimeService.getEvents(orderId, categoryId, startDate, endDate, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Downtime events retrieved successfully", events));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve downtime events: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/downtime/events/{id} - Get downtime incident by ID
     */
    @GetMapping("/events/{id}")
    public ResponseEntity<ApiResponse> getEventById(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        try {
            DowntimeEventResponse event = downtimeService.getEventById(id, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Downtime incident retrieved successfully", event));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve downtime incident: " + e.getMessage()));
        }
    }

    /**
     * PUT /api/production/downtime/events/{id} - Update downtime incident
     */
    @PutMapping("/events/{id}")
    public ResponseEntity<ApiResponse> updateEvent(
            @PathVariable UUID id,
            @Valid @RequestBody DowntimeEventUpdateRequest request,
            HttpServletRequest httpRequest) {
        try {
            DowntimeEventResponse updated = downtimeService.updateEvent(id, request, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Downtime incident updated successfully", updated));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to update downtime incident: " + e.getMessage()));
        }
    }

    /**
     * DELETE /api/production/downtime/events/{id} - Delete downtime incident
     */
    @DeleteMapping("/events/{id}")
    public ResponseEntity<ApiResponse> deleteEvent(
            @PathVariable UUID id,
            HttpServletRequest httpRequest) {
        try {
            downtimeService.deleteEvent(id, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Downtime incident deleted successfully"));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to delete downtime incident: " + e.getMessage()));
        }
    }

    /**
     * GET /api/production/downtime/order/{orderId}/summary - Get consolidated order downtime summary
     */
    @GetMapping("/order/{orderId}/summary")
    public ResponseEntity<ApiResponse> getOrderDowntimeSummary(
            @PathVariable UUID orderId,
            HttpServletRequest httpRequest) {
        try {
            OrderDowntimeSummaryResponse summary = downtimeService.getOrderDowntimeSummary(orderId, httpRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Order downtime summary retrieved successfully", summary));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to retrieve order downtime summary: " + e.getMessage()));
        }
    }
}
