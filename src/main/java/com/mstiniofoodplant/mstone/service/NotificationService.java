package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.notification.NotificationCreateRequest;
import com.mstiniofoodplant.mstone.dto.notification.NotificationResponse;
import com.mstiniofoodplant.mstone.dto.notification.UnreadCountResponse;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.Notification;
import com.mstiniofoodplant.mstone.model.NotificationRead;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.NotificationReadRepository;
import com.mstiniofoodplant.mstone.repository.NotificationRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationReadRepository notificationReadRepository;
    private final EmployeesRepository employeesRepository;
    private final CurrentUserResolver currentUserResolver;

    public NotificationService(
            NotificationRepository notificationRepository,
            NotificationReadRepository notificationReadRepository,
            EmployeesRepository employeesRepository,
            CurrentUserResolver currentUserResolver) {
        this.notificationRepository = notificationRepository;
        this.notificationReadRepository = notificationReadRepository;
        this.employeesRepository = employeesRepository;
        this.currentUserResolver = currentUserResolver;
    }

    /**
     * Retrieve notifications visible to the authenticated user based on their employee ID and active roles.
     */
    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications(HttpServletRequest request, Boolean unreadOnly, Integer limit) {
        Employees currentEmployee = currentUserResolver.resolveCurrentEmployee(request);
        Set<String> roles = currentUserResolver.resolveCurrentUserRoles(request);
        if (roles == null || roles.isEmpty()) {
            roles = Collections.singleton("EMPLOYEE");
        }

        List<Notification> notifications;
        if (Boolean.TRUE.equals(unreadOnly)) {
            notifications = notificationRepository.findUnreadVisibleNotifications(currentEmployee.getId(), roles);
        } else {
            notifications = notificationRepository.findAllVisibleNotifications(currentEmployee.getId(), roles);
        }

        if (notifications.isEmpty()) {
            return Collections.emptyList();
        }

        List<UUID> notificationIds = notifications.stream().map(Notification::getId).collect(Collectors.toList());
        Set<UUID> readNotificationIds = notificationReadRepository.findReadNotificationIds(currentEmployee.getId(), notificationIds);

        List<NotificationResponse> responses = notifications.stream()
                .map(n -> toResponse(n, currentEmployee.getId(), readNotificationIds))
                .collect(Collectors.toList());

        if (limit != null && limit > 0 && responses.size() > limit) {
            return responses.subList(0, limit);
        }

        return responses;
    }

    /**
     * Get unread notification count for current user.
     */
    @Transactional(readOnly = true)
    public UnreadCountResponse getUnreadCount(HttpServletRequest request) {
        Employees currentEmployee = currentUserResolver.resolveCurrentEmployee(request);
        Set<String> roles = currentUserResolver.resolveCurrentUserRoles(request);
        if (roles == null || roles.isEmpty()) {
            roles = Collections.singleton("EMPLOYEE");
        }

        long count = notificationRepository.countUnreadVisibleNotifications(currentEmployee.getId(), roles);
        return new UnreadCountResponse(count);
    }

    /**
     * Mark a specific notification as read by current employee.
     */
    @Transactional
    public NotificationResponse markAsRead(UUID notificationId, HttpServletRequest request) {
        Employees currentEmployee = currentUserResolver.resolveCurrentEmployee(request);
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NoSuchElementException("Notification not found with ID: " + notificationId));

        // If it's a direct notification for this employee
        if (notification.getRecipientEmployee() != null &&
                notification.getRecipientEmployee().getId().equals(currentEmployee.getId())) {
            notification.setIsRead(true);
            notification.setReadAt(LocalDateTime.now());
            notificationRepository.save(notification);
        }

        // Always record in notification_reads for per-user tracking
        if (!notificationReadRepository.existsByNotificationIdAndEmployeeId(notificationId, currentEmployee.getId())) {
            notificationReadRepository.save(new NotificationRead(notification, currentEmployee));
        }

        Set<UUID> readSet = Collections.singleton(notificationId);
        return toResponse(notification, currentEmployee.getId(), readSet);
    }

    /**
     * Mark all visible notifications as read for current employee.
     */
    @Transactional
    public int markAllAsRead(HttpServletRequest request) {
        Employees currentEmployee = currentUserResolver.resolveCurrentEmployee(request);
        Set<String> roles = currentUserResolver.resolveCurrentUserRoles(request);
        if (roles == null || roles.isEmpty()) {
            roles = Collections.singleton("EMPLOYEE");
        }

        int count = 0;

        // 1. Direct unread notifications
        List<Notification> unreadDirect = notificationRepository.findByRecipientEmployeeIdAndIsReadFalse(currentEmployee.getId());
        for (Notification n : unreadDirect) {
            n.setIsRead(true);
            n.setReadAt(LocalDateTime.now());
            count++;
        }
        if (!unreadDirect.isEmpty()) {
            notificationRepository.saveAll(unreadDirect);
        }

        // 2. Unread role-broadcast notifications
        List<Notification> unreadRole = notificationRepository.findUnreadRoleNotifications(currentEmployee.getId(), roles);
        List<NotificationRead> readsToSave = new ArrayList<>();
        for (Notification n : unreadRole) {
            readsToSave.add(new NotificationRead(n, currentEmployee));
            count++;
        }
        if (!readsToSave.isEmpty()) {
            notificationReadRepository.saveAll(readsToSave);
        }

        return count;
    }

    /**
     * Create a notification manually (restricted or system trigger).
     */
    @Transactional
    public NotificationResponse createNotification(NotificationCreateRequest request, HttpServletRequest httpRequest) {
        Employees creator = null;
        if (httpRequest != null) {
            try {
                creator = currentUserResolver.resolveCurrentEmployee(httpRequest);
            } catch (Exception ignored) {
            }
        }

        Notification notification = new Notification();

        if (request.getRecipientEmployeeId() != null) {
            Employees recipient = employeesRepository.findById(request.getRecipientEmployeeId())
                    .orElseThrow(() -> new IllegalArgumentException("Recipient employee not found with ID: " + request.getRecipientEmployeeId()));
            notification.setRecipientEmployee(recipient);
        }

        if (request.getTargetRole() != null && !request.getTargetRole().trim().isEmpty()) {
            notification.setTargetRole(CurrentUserResolver.normalizeFunctionalRole(request.getTargetRole()));
        }

        if (notification.getRecipientEmployee() == null && notification.getTargetRole() == null) {
            throw new IllegalArgumentException("Either recipientEmployeeId or targetRole must be specified.");
        }

        notification.setTitle(request.getTitle().trim());
        notification.setMessage(request.getMessage().trim());
        notification.setNotificationType(request.getNotificationType() != null ? request.getNotificationType().trim().toUpperCase() : "GENERAL");
        notification.setPriority(request.getPriority() != null ? request.getPriority().trim().toUpperCase() : "MEDIUM");
        notification.setActionUrl(request.getActionUrl());
        notification.setReferenceId(request.getReferenceId());
        notification.setReferenceType(request.getReferenceType());
        notification.setCreatedBy(creator);

        Notification saved = notificationRepository.save(notification);
        return toResponse(saved, null, Collections.emptySet());
    }

    /**
     * Delete notification (restricted to recipient or superuser).
     */
    @Transactional
    public void deleteNotification(UUID notificationId, HttpServletRequest request) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NoSuchElementException("Notification not found with ID: " + notificationId));

        if (!currentUserResolver.isSuperUser(request)) {
            Employees currentEmployee = currentUserResolver.resolveCurrentEmployee(request);
            if (notification.getRecipientEmployee() == null ||
                    !notification.getRecipientEmployee().getId().equals(currentEmployee.getId())) {
                throw new AccessDeniedException("You are not authorized to delete this notification.");
            }
        }

        notificationReadRepository.deleteByNotificationId(notificationId);
        notificationRepository.delete(notification);
    }

    /**
     * System helper: Send notification targeted to a functional role (e.g. "CEO", "COO", "HR", "SUPERVISOR", "INVENTORY", "FINANCE").
     */
    @Transactional
    public Notification sendRoleNotification(
            String targetRole,
            String title,
            String message,
            String notificationType,
            String priority,
            String actionUrl,
            String referenceId,
            String referenceType) {
        Notification notification = new Notification();
        notification.setTargetRole(CurrentUserResolver.normalizeFunctionalRole(targetRole));
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setNotificationType(notificationType);
        notification.setPriority(priority != null ? priority : "MEDIUM");
        notification.setActionUrl(actionUrl);
        notification.setReferenceId(referenceId);
        notification.setReferenceType(referenceType);
        return notificationRepository.save(notification);
    }

    /**
     * System helper: Send direct notification to an employee (e.g. personal leave update, assigned equipment).
     */
    @Transactional
    public Notification sendEmployeeNotification(
            UUID employeeId,
            String title,
            String message,
            String notificationType,
            String priority,
            String actionUrl,
            String referenceId,
            String referenceType) {
        Employees recipient = employeesRepository.findById(employeeId).orElse(null);
        if (recipient == null) {
            return null;
        }

        Notification notification = new Notification();
        notification.setRecipientEmployee(recipient);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setNotificationType(notificationType);
        notification.setPriority(priority != null ? priority : "MEDIUM");
        notification.setActionUrl(actionUrl);
        notification.setReferenceId(referenceId);
        notification.setReferenceType(referenceType);
        return notificationRepository.save(notification);
    }

    private NotificationResponse toResponse(Notification n, UUID currentEmployeeId, Set<UUID> readNotificationIds) {
        NotificationResponse dto = new NotificationResponse();
        dto.setId(n.getId());
        if (n.getRecipientEmployee() != null) {
            dto.setRecipientEmployeeId(n.getRecipientEmployee().getId());
            dto.setRecipientEmployeeName(n.getRecipientEmployee().getFirstName() + " " + n.getRecipientEmployee().getLastName());
        }
        dto.setTargetRole(n.getTargetRole());
        dto.setTitle(n.getTitle());
        dto.setMessage(n.getMessage());
        dto.setNotificationType(n.getNotificationType());
        dto.setPriority(n.getPriority());
        dto.setActionUrl(n.getActionUrl());
        dto.setReferenceId(n.getReferenceId());
        dto.setReferenceType(n.getReferenceType());
        dto.setCreatedAt(n.getCreatedAt());

        boolean isRead = false;
        LocalDateTime readAt = null;

        if (currentEmployeeId != null) {
            if (n.getRecipientEmployee() != null && n.getRecipientEmployee().getId().equals(currentEmployeeId)) {
                isRead = Boolean.TRUE.equals(n.getIsRead());
                readAt = n.getReadAt();
            } else if (readNotificationIds != null && readNotificationIds.contains(n.getId())) {
                isRead = true;
                readAt = n.getReadAt();
            }
        } else {
            isRead = Boolean.TRUE.equals(n.getIsRead());
            readAt = n.getReadAt();
        }

        dto.setIsRead(isRead);
        dto.setReadAt(readAt);
        return dto;
    }
}
