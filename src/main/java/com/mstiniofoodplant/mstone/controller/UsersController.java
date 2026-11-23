package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.UserResponse;
import com.mstiniofoodplant.mstone.dto.UserUpdateRequest;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import com.mstiniofoodplant.mstone.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UsersController {

    private final UserService userService;
    private final CurrentUserResolver currentUserResolver;
    private final com.mstiniofoodplant.mstone.service.AuthService authService;

    public UsersController(
            UserService userService,
            CurrentUserResolver currentUserResolver,
            com.mstiniofoodplant.mstone.service.AuthService authService) {
        this.userService = userService;
        this.currentUserResolver = currentUserResolver;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getUsers(HttpServletRequest request) {
        try {
            currentUserResolver.requirePrivilegedAccess(request, "Listing all users");
            List<UserResponse> users = userService.getAllUsers();
            return ResponseEntity.ok(
                    new ApiResponse(true, "Users retrieved successfully", users));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse> getCurrentUser(HttpServletRequest request) {
        try {
            UUID userId = currentUserResolver.resolveCurrentUserId(request);
            UserResponse user = userService.getUserById(userId);
            return ResponseEntity.ok(
                    new ApiResponse(true, "Current user profile retrieved successfully", user));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getUserById(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requirePrivilegedAccess(request, "Viewing user account details");
            UserResponse user = userService.getUserById(id);
            return ResponseEntity.ok(
                    new ApiResponse(true, "User retrieved successfully", user));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateUser(
            HttpServletRequest request,
            @PathVariable UUID id,
            @RequestBody UserUpdateRequest updateRequest) {
        try {
            currentUserResolver.requirePrivilegedAccess(request, "Updating user accounts and roles");
            UserResponse updatedUser = userService.updateUser(id, updateRequest);
            return ResponseEntity.ok(
                    new ApiResponse(true, "User updated successfully", updatedUser));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    @PostMapping("/{id}/roles")
    public ResponseEntity<ApiResponse> addRoleToUser(
            HttpServletRequest request,
            @PathVariable UUID id,
            @RequestBody UserUpdateRequest updateRequest) {
        try {
            currentUserResolver.requirePrivilegedAccess(request, "Assigning role to user");
            updateRequest.setAppend(true);
            UserResponse updatedUser = userService.updateUser(id, updateRequest);
            return ResponseEntity.ok(
                    new ApiResponse(true, "Role assigned to user successfully", updatedUser));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    @DeleteMapping("/{id}/roles/{roleName}")
    public ResponseEntity<ApiResponse> removeRoleFromUser(
            HttpServletRequest request,
            @PathVariable UUID id,
            @PathVariable String roleName) {
        try {
            currentUserResolver.requirePrivilegedAccess(request, "Removing role from user");
            UserUpdateRequest updateRequest = new UserUpdateRequest();
            updateRequest.setRemoveRole(roleName);
            UserResponse updatedUser = userService.updateUser(id, updateRequest);
            return ResponseEntity.ok(
                    new ApiResponse(true, "Role removed from user successfully", updatedUser));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    @DeleteMapping("/{idOrUsername}")
    public ResponseEntity<ApiResponse> deleteUser(
            HttpServletRequest request,
            @PathVariable String idOrUsername) {
        try {
            currentUserResolver.requirePrivilegedAccess(request, "Deleting user accounts");
            userService.deleteUser(idOrUsername);
            return ResponseEntity.ok(
                    new ApiResponse(true, "User deleted successfully", null));
        } catch (AccessDeniedException exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(false, exception.getMessage()));
        }
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse> changePassword(
            @jakarta.validation.Valid @RequestBody com.mstiniofoodplant.mstone.dto.ChangePasswordRequest changePasswordRequest,
            HttpServletRequest request) {
        try {
            UUID currentUserId = currentUserResolver.resolveCurrentUserId(request);
            authService.changePassword(currentUserId, changePasswordRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Password changed successfully"));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to change password: " + e.getMessage()));
        }
    }

    @PostMapping("/{id}/reset-password")
    public ResponseEntity<ApiResponse> adminResetPassword(
            @PathVariable UUID id,
            @jakarta.validation.Valid @RequestBody com.mstiniofoodplant.mstone.dto.AdminResetPasswordRequest resetRequest,
            HttpServletRequest request) {
        try {
            currentUserResolver.requirePrivilegedAccess(request, "Resetting user password");
            authService.adminResetPassword(id, resetRequest.getNewPassword());
            return ResponseEntity.ok(new ApiResponse(true, "User password reset successfully"));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to reset password: " + e.getMessage()));
        }
    }
}
