package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.EmployeeCreateRequest;
import com.mstiniofoodplant.mstone.dto.EmployeeUpdateRequest;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import com.mstiniofoodplant.mstone.service.EmployeesService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/employees")
public class EmployeesController {

    private final EmployeesService employeesService;
    private final CurrentUserResolver currentUserResolver;

    public EmployeesController(EmployeesService employeesService, CurrentUserResolver currentUserResolver) {
        this.employeesService = employeesService;
        this.currentUserResolver = currentUserResolver;
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getAllEmployees(HttpServletRequest request) {
        try {
            currentUserResolver.requireEmployeeReadAccess(request, "Listing employees");
            return ResponseEntity.ok(new ApiResponse(
                    true, "Employees retrieved successfully",
                    employeesService.getAllEmployees()));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createEmployee(
            HttpServletRequest request,
            @Valid @RequestBody EmployeeCreateRequest createRequest) {
        try {
            currentUserResolver.requireHrManageAccess(request, "Creating employee records");
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(
                    true, "Employee created successfully",
                    employeesService.createEmployee(createRequest)));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    @GetMapping("/next-number")
    public ResponseEntity<ApiResponse> getNextEmployeeNumber(HttpServletRequest request) {
        try {
            currentUserResolver.requireLeaveProxyAccess(request, "Generating next employee number");
            return ResponseEntity.ok(new ApiResponse(
                    true, "Next employee number retrieved successfully",
                    employeesService.getNextEmployeeNumber()));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getEmployee(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireEmployeeReadAccess(request, "Viewing employee profiles");
            return ResponseEntity.ok(new ApiResponse(
                    true, "Employee retrieved successfully",
                    employeesService.getEmployee(id)));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateEmployee(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody EmployeeUpdateRequest updateRequest) {
        try {
            currentUserResolver.requireHrManageAccess(request, "Updating employee profiles");
            return ResponseEntity.ok(new ApiResponse(
                    true, "Employee updated successfully",
                    employeesService.updateEmployee(id, updateRequest)));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteEmployee(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireHrManageAccess(request, "Deleting employee profiles");
            employeesService.deleteEmployee(id);
            return ResponseEntity.ok(
                    new ApiResponse(true, "Employee deleted successfully", null));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    @GetMapping("/{id}/qr")
    public ResponseEntity<ApiResponse> getEmployeeQr(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireHrManageAccess(request, "Viewing employee QR badge");
            return ResponseEntity.ok(new ApiResponse(
                    true, "Employee QR badge retrieved successfully",
                    employeesService.getEmployeeQr(id)));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    @PostMapping("/{id}/qr/regenerate")
    public ResponseEntity<ApiResponse> regenerateEmployeeQr(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireHrManageAccess(request, "Regenerating employee QR badge");
            return ResponseEntity.ok(new ApiResponse(
                    true, "Employee QR badge regenerated successfully",
                    employeesService.regenerateEmployeeQr(id)));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    @GetMapping("/{id}/gate-qr")
    public ResponseEntity<ApiResponse> getEmployeeGateQr(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireHrManageAccess(request, "Viewing employee Gate Pass QR badge");
            return ResponseEntity.ok(new ApiResponse(
                    true, "Employee Gate Pass QR badge retrieved successfully",
                    employeesService.getEmployeeGateQr(id)));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    @PostMapping("/{id}/gate-qr/regenerate")
    public ResponseEntity<ApiResponse> regenerateEmployeeGateQr(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireHrManageAccess(request, "Regenerating employee Gate Pass QR badge");
            return ResponseEntity.ok(new ApiResponse(
                    true, "Employee Gate Pass QR badge regenerated successfully",
                    employeesService.regenerateEmployeeGateQr(id)));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }
}
