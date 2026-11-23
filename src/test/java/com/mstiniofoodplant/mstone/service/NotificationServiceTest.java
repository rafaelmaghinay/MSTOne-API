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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private NotificationReadRepository notificationReadRepository;

    @Mock
    private EmployeesRepository employeesRepository;

    @Mock
    private CurrentUserResolver currentUserResolver;

    @InjectMocks
    private NotificationService notificationService;

    private Employees testEmployee;
    private UUID employeeId;

    @BeforeEach
    void setUp() {
        employeeId = UUID.randomUUID();
        testEmployee = new Employees();
        testEmployee.setId(employeeId);
        testEmployee.setFirstName("Juan");
        testEmployee.setLastName("Dela Cruz");
    }

    @Test
    @DisplayName("Employee sees personal notifications")
    void getMyNotifications_EmployeePersonal() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(testEmployee);
        when(currentUserResolver.resolveCurrentUserRoles(request)).thenReturn(Set.of("EMPLOYEE"));

        Notification directNotif = new Notification();
        directNotif.setId(UUID.randomUUID());
        directNotif.setRecipientEmployee(testEmployee);
        directNotif.setTitle("Leave Application Approved");
        directNotif.setMessage("Your VL request has been approved.");
        directNotif.setNotificationType("LEAVE_APPROVAL");
        directNotif.setIsRead(false);
        directNotif.setCreatedAt(LocalDateTime.now());

        when(notificationRepository.findAllVisibleNotifications(eq(employeeId), eq(Set.of("EMPLOYEE"))))
                .thenReturn(List.of(directNotif));
        when(notificationReadRepository.findReadNotificationIds(eq(employeeId), any()))
                .thenReturn(Collections.emptySet());

        List<NotificationResponse> result = notificationService.getMyNotifications(request, false, null);

        assertEquals(1, result.size());
        assertEquals("Leave Application Approved", result.get(0).getTitle());
        assertEquals(employeeId, result.get(0).getRecipientEmployeeId());
        assertFalse(result.get(0).getIsRead());
    }

    @Test
    @DisplayName("CEO role holder sees executive approvals and critical alerts")
    void getMyNotifications_CEORole() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(testEmployee);
        when(currentUserResolver.resolveCurrentUserRoles(request)).thenReturn(Set.of("EMPLOYEE", "CEO"));

        Notification ceoNotif = new Notification();
        ceoNotif.setId(UUID.randomUUID());
        ceoNotif.setTargetRole("CEO");
        ceoNotif.setTitle("Leave Request Pending Stage 3 Approval");
        ceoNotif.setMessage("A leave request is awaiting executive approval.");
        ceoNotif.setNotificationType("LEAVE_REQUEST");
        ceoNotif.setPriority("HIGH");
        ceoNotif.setCreatedAt(LocalDateTime.now());

        when(notificationRepository.findAllVisibleNotifications(eq(employeeId), eq(Set.of("EMPLOYEE", "CEO"))))
                .thenReturn(List.of(ceoNotif));
        when(notificationReadRepository.findReadNotificationIds(eq(employeeId), any()))
                .thenReturn(Collections.emptySet());

        List<NotificationResponse> result = notificationService.getMyNotifications(request, false, 10);

        assertEquals(1, result.size());
        assertEquals("CEO", result.get(0).getTargetRole());
        assertEquals("Leave Request Pending Stage 3 Approval", result.get(0).getTitle());
        assertFalse(result.get(0).getIsRead());
    }

    @Test
    @DisplayName("Get unread notification count badge")
    void getUnreadCount_ReturnsBadgeCount() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(testEmployee);
        when(currentUserResolver.resolveCurrentUserRoles(request)).thenReturn(Set.of("EMPLOYEE", "INVENTORY"));
        when(notificationRepository.countUnreadVisibleNotifications(eq(employeeId), eq(Set.of("EMPLOYEE", "INVENTORY"))))
                .thenReturn(5L);

        UnreadCountResponse response = notificationService.getUnreadCount(request);

        assertNotNull(response);
        assertEquals(5L, response.getUnreadCount());
    }

    @Test
    @DisplayName("Mark direct notification as read")
    void markAsRead_DirectNotification() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(testEmployee);

        UUID notifId = UUID.randomUUID();
        Notification notif = new Notification();
        notif.setId(notifId);
        notif.setRecipientEmployee(testEmployee);
        notif.setTitle("Asset Issued");
        notif.setMessage("Laptop issued to you.");
        notif.setIsRead(false);

        when(notificationRepository.findById(notifId)).thenReturn(Optional.of(notif));
        when(notificationReadRepository.existsByNotificationIdAndEmployeeId(notifId, employeeId)).thenReturn(false);

        NotificationResponse response = notificationService.markAsRead(notifId, request);

        assertTrue(response.getIsRead());
        assertTrue(notif.getIsRead());
        assertNotNull(notif.getReadAt());
        verify(notificationRepository).save(notif);
        verify(notificationReadRepository).save(any(NotificationRead.class));
    }

    @Test
    @DisplayName("Mark all as read updates unread personal and role notifications")
    void markAllAsRead_UpdatesBothTypes() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(testEmployee);
        when(currentUserResolver.resolveCurrentUserRoles(request)).thenReturn(Set.of("EMPLOYEE", "SUPERVISOR"));

        Notification direct = new Notification();
        direct.setId(UUID.randomUUID());
        direct.setRecipientEmployee(testEmployee);
        direct.setIsRead(false);

        Notification roleNotif = new Notification();
        roleNotif.setId(UUID.randomUUID());
        roleNotif.setTargetRole("SUPERVISOR");

        when(notificationRepository.findByRecipientEmployeeIdAndIsReadFalse(employeeId)).thenReturn(List.of(direct));
        when(notificationRepository.findUnreadRoleNotifications(eq(employeeId), eq(Set.of("EMPLOYEE", "SUPERVISOR"))))
                .thenReturn(List.of(roleNotif));

        int updated = notificationService.markAllAsRead(request);

        assertEquals(2, updated);
        assertTrue(direct.getIsRead());
        verify(notificationRepository).saveAll(any());
        verify(notificationReadRepository).saveAll(any());
    }

    @Test
    @DisplayName("Create notification validates recipient or role")
    void createNotification_Validation() {
        NotificationCreateRequest invalid = new NotificationCreateRequest();
        invalid.setTitle("Test");
        invalid.setMessage("Message");

        assertThrows(IllegalArgumentException.class, () -> notificationService.createNotification(invalid, null));

        NotificationCreateRequest validRole = new NotificationCreateRequest();
        validRole.setTargetRole("FINANCE");
        validRole.setTitle("Stock Receipt Confirmed");
        validRole.setMessage("Receipt SR-2026-0001 confirmed.");

        when(notificationRepository.save(any(Notification.class))).thenAnswer(i -> {
            Notification n = i.getArgument(0);
            n.setId(UUID.randomUUID());
            return n;
        });

        NotificationResponse resp = notificationService.createNotification(validRole, null);
        assertNotNull(resp);
        assertEquals("FINANCE", resp.getTargetRole());
    }

    @Test
    @DisplayName("Delete notification denies unauthorized employee")
    void deleteNotification_UnauthorizedEmployee() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.isSuperUser(request)).thenReturn(false);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(testEmployee);

        UUID notifId = UUID.randomUUID();
        Employees anotherEmployee = new Employees();
        anotherEmployee.setId(UUID.randomUUID());

        Notification notif = new Notification();
        notif.setId(notifId);
        notif.setRecipientEmployee(anotherEmployee);

        when(notificationRepository.findById(notifId)).thenReturn(Optional.of(notif));

        assertThrows(AccessDeniedException.class, () -> notificationService.deleteNotification(notifId, request));
    }
}
