package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.RoleRequest;
import com.mstiniofoodplant.mstone.model.Roles;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import com.mstiniofoodplant.mstone.service.RolesService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/roles")
public class RolesController {

    private final RolesService rolesService;
    private final CurrentUserResolver currentUserResolver;

    public RolesController(RolesService rolesService, CurrentUserResolver currentUserResolver) {
        this.rolesService = rolesService;
        this.currentUserResolver = currentUserResolver;
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getRoles(
            HttpServletRequest request,
            @RequestParam(required = false, defaultValue = "false") boolean namesOnly) {
        try {
            currentUserResolver.requirePrivilegedAccess(request, "Listing roles");
            Object rolesData = namesOnly ? rolesService.getRoleNames() : rolesService.getAllRoles();
            return ResponseEntity.ok(
                    new ApiResponse(true, "Roles retrieved successfully", rolesData));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getRoleById(
            HttpServletRequest request,
            @PathVariable Long id) {
        try {
            currentUserResolver.requirePrivilegedAccess(request, "Viewing role details");
            return ResponseEntity.ok(
                    new ApiResponse(true, "Role retrieved successfully", rolesService.getRoleById(id)));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createRole(
            HttpServletRequest request,
            @Valid @RequestBody RoleRequest roleRequest) {
        try {
            currentUserResolver.requirePrivilegedAccess(request, "Creating roles");
            Roles role = rolesService.createRole(roleRequest);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(new ApiResponse(true, "Role created successfully", role));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteRole(
            HttpServletRequest request,
            @PathVariable Long id) {
        try {
            currentUserResolver.requirePrivilegedAccess(request, "Deleting roles");
            rolesService.deleteRole(id);
            return ResponseEntity.ok(
                    new ApiResponse(true, "Role deleted successfully", null));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }
}
