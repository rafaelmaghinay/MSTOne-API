package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.ChangePasswordRequest;
import com.mstiniofoodplant.mstone.model.Users;
import com.mstiniofoodplant.mstone.repository.RolesRepository;
import com.mstiniofoodplant.mstone.repository.User_RolesRepository;
import com.mstiniofoodplant.mstone.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserService userService;

    @Mock
    private RolesRepository rolesRepository;

    @Mock
    private User_RolesRepository userRolesRepository;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private UserEmployeeService userEmployeeService;

    @InjectMocks
    private AuthService authService;

    private UUID userId;
    private Users user;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        user = new Users();
        user.setId(userId);
        user.setEmail("test@mstone.local");
        user.setPasswordHash("hashed_old_password");
        user.setActive(true);
    }

    @Test
    @DisplayName("Change password successfully")
    void changePassword_Success() {
        ChangePasswordRequest request = new ChangePasswordRequest("OldPassword123", "NewSecurePassword456", "NewSecurePassword456");

        when(userService.getUserEntityById(userId)).thenReturn(user);
        when(passwordEncoder.matches("OldPassword123", "hashed_old_password")).thenReturn(true);
        when(passwordEncoder.matches("NewSecurePassword456", "hashed_old_password")).thenReturn(false);
        when(passwordEncoder.encode("NewSecurePassword456")).thenReturn("hashed_new_password");

        authService.changePassword(userId, request);

        assertEquals("hashed_new_password", user.getPasswordHash());
        verify(userService).save(user);
    }

    @Test
    @DisplayName("Change password fails when current password is incorrect")
    void changePassword_WrongCurrentPassword() {
        ChangePasswordRequest request = new ChangePasswordRequest("WrongPassword", "NewSecurePassword456");

        when(userService.getUserEntityById(userId)).thenReturn(user);
        when(passwordEncoder.matches("WrongPassword", "hashed_old_password")).thenReturn(false);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.changePassword(userId, request));
        assertEquals("Incorrect current password", ex.getMessage());
    }

    @Test
    @DisplayName("Change password fails when new password matches current password")
    void changePassword_SamePassword() {
        ChangePasswordRequest request = new ChangePasswordRequest("OldPassword123", "OldPassword123");

        when(userService.getUserEntityById(userId)).thenReturn(user);
        when(passwordEncoder.matches("OldPassword123", "hashed_old_password")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.changePassword(userId, request));
        assertEquals("New password must be different from current password", ex.getMessage());
    }

    @Test
    @DisplayName("Change password fails when confirmation does not match")
    void changePassword_ConfirmMismatch() {
        ChangePasswordRequest request = new ChangePasswordRequest("OldPassword123", "NewSecurePassword456", "DifferentPassword789");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.changePassword(userId, request));
        assertEquals("New password and confirmation password do not match", ex.getMessage());
    }

    @Test
    @DisplayName("Change password fails when new password is too short")
    void changePassword_TooShort() {
        ChangePasswordRequest request = new ChangePasswordRequest("OldPassword123", "12345");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.changePassword(userId, request));
        assertEquals("New password must be at least 6 characters long", ex.getMessage());
    }

    @Test
    @DisplayName("Admin resets user password successfully")
    void adminResetPassword_Success() {
        when(userService.getUserEntityById(userId)).thenReturn(user);
        when(passwordEncoder.encode("AdminGivenPassword123")).thenReturn("hashed_admin_new_password");

        authService.adminResetPassword(userId, "AdminGivenPassword123");

        assertEquals("hashed_admin_new_password", user.getPasswordHash());
        verify(userService).save(user);
    }

    @Test
    @DisplayName("Admin reset fails when new password is too short")
    void adminResetPassword_TooShort() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.adminResetPassword(userId, "abc"));
        assertEquals("New password must be at least 6 characters long", ex.getMessage());
    }
}
