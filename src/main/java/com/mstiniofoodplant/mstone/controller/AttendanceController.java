package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.attendance.AttendanceAdjustRequest;
import com.mstiniofoodplant.mstone.dto.attendance.AttendanceScanRequest;
import com.mstiniofoodplant.mstone.dto.attendance.AttendanceScanResultResponse;
import com.mstiniofoodplant.mstone.enums.AttendanceScanType;
import com.mstiniofoodplant.mstone.enums.AttendanceStatus;
import com.mstiniofoodplant.mstone.enums.GmpCheckStatus;
import com.mstiniofoodplant.mstone.service.AttendanceService;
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
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping("/gmp-checklist")
    public ResponseEntity<ApiResponse> getGmpChecklist(
            HttpServletRequest request,
            @RequestParam(defaultValue = "false") boolean includeInactive) {
        try {
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "GMP checklist retrieved successfully",
                    attendanceService.getGmpChecklist(includeInactive, request)));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @GetMapping("/scan-preview")
    public ResponseEntity<ApiResponse> previewScan(
            HttpServletRequest request,
            @RequestParam UUID employeeId,
            @RequestParam(required = false) AttendanceScanType overrideScanType) {
        try {
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Scan preview resolved successfully",
                    attendanceService.previewScan(employeeId, overrideScanType, request)));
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

    @PostMapping("/scan")
    public ResponseEntity<ApiResponse> recordScan(
            HttpServletRequest request,
            @Valid @RequestBody AttendanceScanRequest scanRequest) {
        try {
            AttendanceScanResultResponse result = attendanceService.recordScan(scanRequest, request);
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    result.getMessage(),
                    result));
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

    @GetMapping("/my-scans/today")
    public ResponseEntity<ApiResponse> getMyTodayScans(HttpServletRequest request) {
        try {
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Today's scans retrieved successfully",
                    attendanceService.getMyTodayScans(request)));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @GetMapping("/daily/paged")
    public ResponseEntity<ApiResponse> getDailyAttendancesPaged(
            HttpServletRequest request,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) AttendanceStatus status,
            @RequestParam(required = false) GmpCheckStatus gmpStatus,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "timeIn") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Daily attendances retrieved successfully",
                    attendanceService.getDailyAttendancesPaged(
                            date, startDate, endDate, departmentId, status, gmpStatus, search,
                            page, size, sortBy, sortDir, request)));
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
                    "Daily attendance summary retrieved successfully",
                    attendanceService.getDailySummary(date, request)));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @GetMapping("/daily/{id}/logs")
    public ResponseEntity<ApiResponse> getAttendanceScanLogs(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Attendance scan logs retrieved successfully",
                    attendanceService.getAttendanceScanLogs(id, request)));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, ex.getMessage()));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @PutMapping("/daily/{id}")
    public ResponseEntity<ApiResponse> adjustAttendance(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody AttendanceAdjustRequest adjustRequest) {
        try {
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Attendance record adjusted successfully",
                    attendanceService.adjustAttendance(id, adjustRequest, request)));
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
    public ResponseEntity<?> exportDailyAttendancesCsv(
            HttpServletRequest request,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) AttendanceStatus status,
            @RequestParam(required = false) GmpCheckStatus gmpStatus,
            @RequestParam(required = false) String search) {
        try {
            byte[] csvBytes = attendanceService.exportDailyAttendancesCsv(
                    date, startDate, endDate, departmentId, status, gmpStatus, search, request);
            String fileDate = date != null ? date.toString()
                    : (startDate != null ? startDate.toString() : LocalDate.now().toString());
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"attendance-" + fileDate + ".csv\"")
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
