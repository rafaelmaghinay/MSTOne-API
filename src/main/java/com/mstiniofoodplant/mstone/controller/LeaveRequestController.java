package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.leave.LeaveCancellationRequest;
import com.mstiniofoodplant.mstone.dto.leave.LeaveCreateRequest;
import com.mstiniofoodplant.mstone.dto.leave.LeaveRequestDetailResponse;
import com.mstiniofoodplant.mstone.exception.InsufficientLeaveBalanceException;
import com.mstiniofoodplant.mstone.exception.InvalidLeaveRequestException;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import com.mstiniofoodplant.mstone.service.LeaveService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/leave")
public class LeaveRequestController {

    private final LeaveService leaveService;
    private final CurrentUserResolver currentUserResolver;

    public LeaveRequestController(LeaveService leaveService, CurrentUserResolver currentUserResolver) {
        this.leaveService = leaveService;
        this.currentUserResolver = currentUserResolver;
    }

    /**
     * GET /api/leave/types - List available leave types
     */
    @GetMapping("/types")
    public ResponseEntity<ApiResponse> getLeaveTypes() {
        return ResponseEntity.ok(new ApiResponse(
                true,
                "Leave types retrieved successfully",
                leaveService.getAvailableLeaveTypes()));
    }

    /**
     * GET /api/leave/requests - View all leave applications (optionally filtered by employeeId or status)
     * Restricted to Production Supervisor, Supervisor, HR, COO, CEO, and System Admin.
     */
    @GetMapping("/requests")
    public ResponseEntity<ApiResponse> getAllRequests(
            HttpServletRequest request,
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) String status) {
        try {
            currentUserResolver.requireLeaveProxyAccess(request, "Viewing employee leave applications");
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Leave applications retrieved successfully",
                    leaveService.getAllRequests(employeeId, status)));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (InvalidLeaveRequestException | IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    /**
     * GET /api/leave/requests/filed-by-me - View leave applications filed by the current user on behalf of other employees
     * Restricted to Production Supervisor, Supervisor, HR, COO, CEO, and System Admin.
     */
    @GetMapping("/requests/filed-by-me")
    public ResponseEntity<ApiResponse> getRequestsFiledByMe(HttpServletRequest request) {
        try {
            currentUserResolver.requireLeaveProxyAccess(request, "Viewing leave applications filed on behalf of employees");
            Employees actor = currentUserResolver.resolveCurrentEmployee(request);
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Proxy leave applications retrieved successfully",
                    leaveService.getRequestsFiledOnBehalfBy(actor)));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (InvalidLeaveRequestException | IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    /**
     * GET /api/leave/requests/me - View my applications
     * Optionally accepts employeeId (for authorized supervisors viewing a specific employee's requests)
     * or includeFiledOnBehalf=true (to include proxy applications filed by the caller).
     */
    @GetMapping("/requests/me")
    public ResponseEntity<ApiResponse> getMyRequests(
            HttpServletRequest request,
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false, defaultValue = "false") boolean includeFiledOnBehalf) {
        try {
            Employees currentEmployee = currentUserResolver.resolveCurrentEmployee(request);
            if (employeeId != null && !employeeId.equals(currentEmployee.getId())) {
                currentUserResolver.requireLeaveProxyAccess(request, "Viewing another employee's leave applications");
                return ResponseEntity.ok(new ApiResponse(
                        true,
                        "Employee leave applications retrieved successfully",
                        leaveService.getRequestsByEmployeeId(employeeId)));
            }
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Leave applications retrieved successfully",
                    includeFiledOnBehalf
                            ? leaveService.getMyAndFiledRequests(currentEmployee)
                            : leaveService.getMyRequests(currentEmployee)));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (InsufficientLeaveBalanceException | InvalidLeaveRequestException | IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    /**
     * POST /api/leave/requests - Create application (Draft)
     * If employeeId is provided and differs from the caller, requires Production Supervisor, Supervisor,
     * HR, COO, CEO, or System Admin access to file leave on behalf of that employee.
     * Fails if leave balance is used up or insufficient.
     */
    @PostMapping("/requests")
    public ResponseEntity<ApiResponse> createApplication(
            HttpServletRequest request,
            @Valid @RequestBody LeaveCreateRequest createRequest) {
        try {
            Employees currentEmployee = currentUserResolver.resolveCurrentEmployee(request);
            UUID targetEmployeeId = createRequest.getEmployeeId();
            if (targetEmployeeId != null && !targetEmployeeId.equals(currentEmployee.getId())) {
                currentUserResolver.requireLeaveProxyAccess(request, "Applying leave on behalf of another employee");
                Employees targetEmployee = leaveService.resolveEmployeeById(targetEmployeeId);
                return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(
                        true,
                        "Leave application created successfully on behalf of employee as draft",
                        leaveService.createApplication(targetEmployee, currentEmployee, createRequest)));
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(
                    true,
                    "Leave application created successfully as draft",
                    leaveService.createApplication(currentEmployee, createRequest)));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (InsufficientLeaveBalanceException | InvalidLeaveRequestException | IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    /**
     * POST /api/leave/requests/{id}/submit - Submit application
     * Employees can submit their own drafts; Production Supervisor, Supervisor, HR, COO, CEO,
     * and System Admin can also submit drafts filed for other employees.
     * Fails if leave balance is used up or insufficient.
     */
    @PostMapping("/requests/{id}/submit")
    public ResponseEntity<ApiResponse> submitApplication(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            Employees currentEmployee = currentUserResolver.resolveCurrentEmployee(request);
            boolean allowProxy = currentUserResolver.hasLeaveProxyAccess(request);
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Leave application submitted successfully for review",
                    leaveService.submitApplication(id, currentEmployee, allowProxy)));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (InsufficientLeaveBalanceException | InvalidLeaveRequestException | IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    /**
     * POST /api/leave/requests/{id}/cancel - Request cancellation
     * Employees can cancel their own requests; Production Supervisor, Supervisor, HR, COO, CEO,
     * and System Admin can also cancel requests on behalf of other employees.
     */
    @PostMapping("/requests/{id}/cancel")
    public ResponseEntity<ApiResponse> cancelApplication(
            HttpServletRequest request,
            @PathVariable UUID id,
            @RequestBody(required = false) LeaveCancellationRequest cancellationRequest) {
        try {
            Employees currentEmployee = currentUserResolver.resolveCurrentEmployee(request);
            boolean allowProxy = currentUserResolver.hasLeaveProxyAccess(request);
            String reason = cancellationRequest != null ? cancellationRequest.getReason() : null;
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Leave application cancelled successfully",
                    leaveService.cancelApplication(id, currentEmployee, reason, allowProxy)));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (InsufficientLeaveBalanceException | InvalidLeaveRequestException | IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    /**
     * GET /api/leave/requests/{id} - View application details
     * Production Supervisor, Supervisor, HR, COO, CEO, and System Admin can view any;
     * Employee can only view their own request.
     */
    @GetMapping("/requests/{id}")
    public ResponseEntity<ApiResponse> getRequestDetails(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            LeaveRequestDetailResponse details = leaveService.getRequestDetails(id);
            if (!currentUserResolver.hasLeaveProxyAccess(request)) {
                Employees currentEmployee = currentUserResolver.resolveCurrentEmployee(request);
                boolean isOwner = details.getRequest() != null && currentEmployee.getId().equals(details.getRequest().getEmployeeId());
                boolean isFiler = details.getRequest() != null && currentEmployee.getId().equals(details.getRequest().getFiledById());
                if (!isOwner && !isFiler) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(new ApiResponse(false, "Access denied: You can only view your own leave applications."));
                }
            }
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Leave application details retrieved successfully",
                    details));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (InvalidLeaveRequestException | IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    /**
     * GET /api/leave/calendar - View approved leave calendar
     */
    @GetMapping("/calendar")
    public ResponseEntity<ApiResponse> getApprovedCalendar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID departmentId) {
        return ResponseEntity.ok(new ApiResponse(
                true,
                "Approved leave calendar retrieved successfully",
                leaveService.getApprovedCalendar(startDate, endDate, departmentId)));
    }
}
