package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.notification.NotificationCreateRequest;
import com.mstiniofoodplant.mstone.dto.notification.NotificationResponse;
import com.mstiniofoodplant.mstone.dto.notification.UnreadCountResponse;
import com.mstiniofoodplant.mstone.service.NotificationService;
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

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * GET /api/notifications
     * Retrieve notifications for current user based on their employee profile and roles.
     */
    @GetMapping
    public ResponseEntity<ApiResponse> getMyNotifications(
            HttpServletRequest request,
            @RequestParam(required = false, defaultValue = "false") Boolean unreadOnly,
            @RequestParam(required = false) Integer limit) {
        try {
            List<NotificationResponse> list = notificationService.getMyNotifications(request, unreadOnly, limit);
            return ResponseEntity.ok(new ApiResponse(true, "Notifications retrieved successfully", list));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse(false, e.getMessage()));
        }
    }

    /**
     * GET /api/notifications/unread-count
     * Get count of unread notifications for notification bell badge.
     */
    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse> getUnreadCount(HttpServletRequest request) {
        try {
            UnreadCountResponse count = notificationService.getUnreadCount(request);
            return ResponseEntity.ok(new ApiResponse(true, "Unread count retrieved successfully", count));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse(false, e.getMessage()));
        }
    }

    /**
     * POST /api/notifications/{id}/read
     * Mark a specific notification as read.
     */
    @PostMapping("/{id}/read")
    public ResponseEntity<ApiResponse> markAsRead(@PathVariable UUID id, HttpServletRequest request) {
        try {
            NotificationResponse updated = notificationService.markAsRead(id, request);
            return ResponseEntity.ok(new ApiResponse(true, "Notification marked as read", updated));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse(false, e.getMessage()));
        }
    }

    /**
     * POST /api/notifications/read-all
     * Mark all visible notifications as read for caller.
     */
    @PostMapping("/read-all")
    public ResponseEntity<ApiResponse> markAllAsRead(HttpServletRequest request) {
        try {
            int updatedCount = notificationService.markAllAsRead(request);
            return ResponseEntity.ok(new ApiResponse(true, "All notifications marked as read", Map.of("updatedCount", updatedCount)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse(false, e.getMessage()));
        }
    }

    /**
     * POST /api/notifications
     * Create/dispatch a notification.
     */
    @PostMapping
    public ResponseEntity<ApiResponse> createNotification(
            @Valid @RequestBody NotificationCreateRequest createRequest,
            HttpServletRequest request) {
        try {
            NotificationResponse created = notificationService.createNotification(createRequest, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(true, "Notification dispatched successfully", created));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse(false, e.getMessage()));
        }
    }

    /**
     * DELETE /api/notifications/{id}
     * Delete a notification.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteNotification(@PathVariable UUID id, HttpServletRequest request) {
        try {
            notificationService.deleteNotification(id, request);
            return ResponseEntity.ok(new ApiResponse(true, "Notification deleted successfully"));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse(false, e.getMessage()));
        }
    }
}
