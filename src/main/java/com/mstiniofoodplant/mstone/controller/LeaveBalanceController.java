package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.exception.InsufficientLeaveBalanceException;
import com.mstiniofoodplant.mstone.exception.InvalidLeaveRequestException;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import com.mstiniofoodplant.mstone.service.LeaveService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/leave")
public class LeaveBalanceController {

    private final LeaveService leaveService;
    private final CurrentUserResolver currentUserResolver;

    public LeaveBalanceController(LeaveService leaveService, CurrentUserResolver currentUserResolver) {
        this.leaveService = leaveService;
        this.currentUserResolver = currentUserResolver;
    }

    /**
     * GET /api/leave/balances/me - View my leave balances (or another employee's balances if authorized)
     * Allowed for all authenticated users for themselves; Production Supervisor, Supervisor, HR, COO, CEO,
     * and System Admin may optionally pass employeeId to check an employee's credits before applying on their behalf.
     */
    @GetMapping("/balances/me")
    public ResponseEntity<ApiResponse> getMyBalances(
            HttpServletRequest request,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) UUID employeeId) {
        try {
            Employees currentEmployee = currentUserResolver.resolveCurrentEmployee(request);
            if (employeeId != null && !employeeId.equals(currentEmployee.getId())) {
                currentUserResolver.requireLeaveProxyAccess(request, "Viewing another employee's leave balances");
                return ResponseEntity.ok(new ApiResponse(
                        true,
                        "Employee leave balances retrieved successfully",
                        leaveService.getBalancesByEmployeeId(employeeId, year)));
            }
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Leave balances retrieved successfully",
                    leaveService.getMyBalances(currentEmployee, year)));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (InsufficientLeaveBalanceException | InvalidLeaveRequestException | IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    /**
     * GET /api/leave/balances/employee/{employeeId} - View a specific employee's leave balances
     * Allowed for the employee themselves, or Production Supervisor, Supervisor, HR, COO, CEO, and System Admin.
     */
    @GetMapping("/balances/employee/{employeeId}")
    public ResponseEntity<ApiResponse> getEmployeeBalances(
            HttpServletRequest request,
            @PathVariable UUID employeeId,
            @RequestParam(required = false) Integer year) {
        try {
            if (!currentUserResolver.hasLeaveProxyAccess(request)) {
                Employees currentEmployee = currentUserResolver.resolveCurrentEmployee(request);
                if (!employeeId.equals(currentEmployee.getId())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(new ApiResponse(false, "Access denied: You can only view your own leave balances."));
                }
            }
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Employee leave balances retrieved successfully",
                    leaveService.getBalancesByEmployeeId(employeeId, year)));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (InsufficientLeaveBalanceException | InvalidLeaveRequestException | IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    /**
     * GET /api/leave/admin/balances - Leave balance overview
     * Allowed for Production Supervisor, Supervisor, HR, COO, CEO, and System Admin; regular Employee is forbidden.
     */
    @GetMapping("/admin/balances")
    public ResponseEntity<ApiResponse> getAdminBalances(
            HttpServletRequest request,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) UUID leaveTypeId) {
        try {
            currentUserResolver.requireLeaveProxyAccess(request, "Viewing employee leave balances");
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Leave balances retrieved successfully",
                    leaveService.getAdminBalances(year, employeeId, leaveTypeId)));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (InsufficientLeaveBalanceException | InvalidLeaveRequestException | IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }
}
