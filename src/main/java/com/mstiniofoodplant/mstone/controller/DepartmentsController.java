package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.DepartmentRequest;
import com.mstiniofoodplant.mstone.model.Department;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import com.mstiniofoodplant.mstone.service.DepartmentsService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/departments")
public class DepartmentsController {

    private final DepartmentsService departmentsService;
    private final CurrentUserResolver currentUserResolver;

    public DepartmentsController(DepartmentsService departmentsService, CurrentUserResolver currentUserResolver) {
        this.departmentsService = departmentsService;
        this.currentUserResolver = currentUserResolver;
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getDepartments(HttpServletRequest request) {
        try {
            currentUserResolver.requirePrivilegedAccess(request, "Listing departments");
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Departments retrieved successfully",
                    departmentsService.getAllDepartments()));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createDepartment(
            HttpServletRequest request,
            @Valid @RequestBody DepartmentRequest departmentRequest) {
        try {
            currentUserResolver.requirePrivilegedAccess(request, "Creating departments");
            Department department = departmentsService.createDepartment(departmentRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(
                    true,
                    "Department created successfully",
                    department));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiResponse(
                    false,
                    exception.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteDepartment(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requirePrivilegedAccess(request, "Deleting departments");
            departmentsService.deleteDepartment(id);
            return ResponseEntity.ok(new ApiResponse(
                    true,
                    "Department deleted successfully",
                    null));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(
                    false,
                    exception.getMessage()));
        }
    }
}
