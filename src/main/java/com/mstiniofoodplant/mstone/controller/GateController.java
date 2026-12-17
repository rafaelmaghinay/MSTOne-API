package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.gate.GateBatchSyncRequest;
import com.mstiniofoodplant.mstone.dto.gate.GateBatchSyncResponse;
import com.mstiniofoodplant.mstone.dto.gate.GateLogAdjustRequest;
import com.mstiniofoodplant.mstone.dto.gate.GateManualLogRequest;
import com.mstiniofoodplant.mstone.dto.gate.GateScanRequest;
import com.mstiniofoodplant.mstone.dto.gate.GateScanResultResponse;
import com.mstiniofoodplant.mstone.enums.GateDirection;
import com.mstiniofoodplant.mstone.service.GateService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/gate")
public class GateController {

    private final GateService gateService;

    public GateController(GateService gateService) {
        this.gateService = gateService;
    }

    @GetMapping("/roster")
    public ResponseEntity<ApiResponse> getGateRoster(HttpServletRequest request) {
        try {
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Gate roster retrieved successfully",
                    gateService.getGateRoster(request)));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @PostMapping("/scan")
    public ResponseEntity<ApiResponse> recordScan(
            HttpServletRequest request,
            @Valid @RequestBody GateScanRequest scanRequest) {
        try {
            GateScanResultResponse result = gateService.recordScan(scanRequest, request);
            return ResponseEntity.ok(new ApiResponse(true, result.getMessage(), result));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, ex.getMessage()));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, ex.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @PostMapping("/scans/batch")
    public ResponseEntity<ApiResponse> syncOfflineBatch(
            HttpServletRequest request,
            @RequestBody GateBatchSyncRequest batchRequest) {
        try {
            GateBatchSyncResponse result = gateService.syncOfflineBatch(batchRequest, request);
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Batch sync processed (" + result.getSavedCount() + " saved, "
                            + result.getDuplicateCount() + " duplicate, "
                            + result.getRejectedCount() + " rejected)",
                    result));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @GetMapping("/my-scans/today")
    public ResponseEntity<ApiResponse> getMyTodayScans(HttpServletRequest request) {
        try {
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Today's gate scans retrieved successfully",
                    gateService.getMyTodayScans(request)));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @GetMapping("/daily/paged")
    public ResponseEntity<ApiResponse> getDailyGateSummariesPaged(
            HttpServletRequest request,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) String premisesStatus,
            @RequestParam(required = false) String crossCheckStatus,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "firstGateIn") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Daily gate summaries retrieved successfully",
                    gateService.getDailyGateSummariesPaged(
                            date, startDate, endDate, departmentId, premisesStatus, crossCheckStatus,
                            search, page, size, sortBy, sortDir, request)));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, ex.getMessage()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @GetMapping("/logs/paged")
    public ResponseEntity<ApiResponse> getGateLogsPaged(
            HttpServletRequest request,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) GateDirection direction,
            @RequestParam(required = false) Boolean offlineOnly,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "eventTimestamp") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Gate logs retrieved successfully",
                    gateService.getGateLogsPaged(
                            date, startDate, endDate, departmentId, direction, offlineOnly,
                            search, page, size, sortBy, sortDir, request)));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, ex.getMessage()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @GetMapping("/daily/summary")
    public ResponseEntity<ApiResponse> getDailySummary(
            HttpServletRequest request,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        try {
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Daily gate summary retrieved successfully",
                    gateService.getDailySummary(date, request)));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @PutMapping("/logs/{id}")
    public ResponseEntity<ApiResponse> adjustGateLog(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody GateLogAdjustRequest adjustRequest) {
        try {
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Gate log adjusted successfully",
                    gateService.adjustGateLog(id, adjustRequest, request)));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, ex.getMessage()));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, ex.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @PostMapping("/logs/manual")
    public ResponseEntity<ApiResponse> createManualGateLog(
            HttpServletRequest request,
            @Valid @RequestBody GateManualLogRequest manualRequest) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(
                    true,
                    "Manual gate log created successfully",
                    gateService.createManualGateLog(manualRequest, request)));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, ex.getMessage()));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, ex.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @GetMapping("/export")
    public ResponseEntity<?> exportGateCsv(
            HttpServletRequest request,
            @RequestParam(defaultValue = "daily") String view,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) GateDirection direction,
            @RequestParam(required = false) String premisesStatus,
            @RequestParam(required = false) String crossCheckStatus,
            @RequestParam(required = false) Boolean offlineOnly,
            @RequestParam(required = false) String search) {
        try {
            byte[] csvBytes = gateService.exportGateCsv(
                    view, date, startDate, endDate, departmentId, direction,
                    premisesStatus, crossCheckStatus, offlineOnly, search, request);
            String fileDate = date != null ? date.toString()
                    : (startDate != null ? startDate.toString() : LocalDate.now().toString());
            String prefix = "logs".equalsIgnoreCase(view) ? "gate-logs-" : "gate-daily-";
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + prefix + fileDate + ".csv\"")
                    .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                    .body(csvBytes);
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, ex.getMessage()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, ex.getMessage()));
        }
    }
}
