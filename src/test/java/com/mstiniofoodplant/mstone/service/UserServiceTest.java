package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.UserResponse;
import com.mstiniofoodplant.mstone.dto.UserUpdateRequest;
import com.mstiniofoodplant.mstone.model.Roles;
import com.mstiniofoodplant.mstone.model.User_Roles;
import com.mstiniofoodplant.mstone.model.Users;
import com.mstiniofoodplant.mstone.repository.RolesRepository;
import com.mstiniofoodplant.mstone.repository.User_RolesRepository;
import com.mstiniofoodplant.mstone.repository.UsersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UsersRepository usersRepository;

    @Mock
    private User_RolesRepository userRolesRepository;

    @Mock
    private RolesRepository rolesRepository;

    @InjectMocks
    private UserService userService;

    private UUID userId;
    private Users existingUser;
    private Roles employeeRole;
    private Roles devRole;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();

        existingUser = new Users();
        existingUser.setId(userId);
        existingUser.setEmail("dev@mstone.local");
        existingUser.setUsername("devuser");
        existingUser.setFirstName("Dev");
        existingUser.setLastName("User");
        existingUser.setActive(true);
        existingUser.setLocked(false);
        existingUser.setCreatedAt(LocalDateTime.now());
        existingUser.setUpdatedAt(LocalDateTime.now());

        employeeRole = new Roles();
        employeeRole.setId(1L);
        employeeRole.setRoleName("Employee");

        devRole = new Roles();
        devRole.setId(2L);
        devRole.setRoleName("System Admin");
    }

    @Test
    void updateUser_AddsRoleSuccessfully_WithoutDeletingExistingRoles() {
        when(usersRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(rolesRepository.findByRoleNameIgnoreCase("System Admin")).thenReturn(Optional.of(devRole));

        // Existing role: Employee (1L)
        User_Roles existingUr = new User_Roles();
        existingUr.setId(10L);
        existingUr.setUserId(userId);
        existingUr.setRoleId(employeeRole.getId());
        when(userRolesRepository.findAllByUserId(userId)).thenReturn(List.of(existingUr));

        UserUpdateRequest request = new UserUpdateRequest();
        request.setRole("System Admin");

        // When getUserById is called:
        when(rolesRepository.findById(employeeRole.getId())).thenReturn(Optional.of(employeeRole));

        UserResponse response = userService.updateUser(userId, request);

        assertNotNull(response);
        verify(userRolesRepository).save(any(User_Roles.class));
        verify(userRolesRepository).flush();
    }

    @Test
    void updateUser_ChangesRoleId_WhenActionIsChange() {
        when(usersRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(rolesRepository.findByRoleNameIgnoreCase("System Admin")).thenReturn(Optional.of(devRole));

        User_Roles existingUr = new User_Roles();
        existingUr.setId(10L);
        existingUr.setUserId(userId);
        existingUr.setRoleId(employeeRole.getId());
        when(userRolesRepository.findAllByUserId(userId)).thenReturn(List.of(existingUr));

        UserUpdateRequest request = new UserUpdateRequest();
        request.setRole("System Admin");
        request.setAction("change");

        when(rolesRepository.findById(devRole.getId())).thenReturn(Optional.of(devRole));

        UserResponse response = userService.updateUser(userId, request);

        assertNotNull(response);
        assertEquals(devRole.getId(), existingUr.getRoleId());
        verify(userRolesRepository).save(existingUr);
        verify(userRolesRepository).flush();
    }

    @Test
    void updateUser_DoesNotInsertDuplicate_WhenRoleAlreadyExists() {
        when(usersRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(rolesRepository.findByRoleNameIgnoreCase("Employee")).thenReturn(Optional.of(employeeRole));

        User_Roles existingUr = new User_Roles();
        existingUr.setId(10L);
        existingUr.setUserId(userId);
        existingUr.setRoleId(employeeRole.getId());
        when(userRolesRepository.findAllByUserId(userId)).thenReturn(List.of(existingUr));

        UserUpdateRequest request = new UserUpdateRequest();
        request.setRole("Employee");

        when(rolesRepository.findById(employeeRole.getId())).thenReturn(Optional.of(employeeRole));

        UserResponse response = userService.updateUser(userId, request);

        assertNotNull(response);
        // Save should NEVER be called because role already exists!
        verify(userRolesRepository, times(0)).save(any(User_Roles.class));
    }

    @Test
    void updateUser_ThrowsWhenRoleNotFound() {
        when(usersRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(rolesRepository.findByRoleNameIgnoreCase("NON_EXISTENT")).thenReturn(Optional.empty());
        when(rolesRepository.findByRoleName("NON_EXISTENT")).thenReturn(Optional.empty());
        when(rolesRepository.findAll()).thenReturn(List.of(employeeRole, devRole));

        UserUpdateRequest request = new UserUpdateRequest();
        request.setRole("NON_EXISTENT");

        assertThrows(IllegalArgumentException.class, () -> userService.updateUser(userId, request));
    }

    @Test
    void updateUser_SyncsRolesAndDeletesUncheckedRoles() {
        when(usersRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(rolesRepository.findByRoleNameIgnoreCase("Employee")).thenReturn(Optional.of(employeeRole));

        User_Roles empUr = new User_Roles();
        empUr.setId(10L);
        empUr.setUserId(userId);
        empUr.setRoleId(employeeRole.getId());

        User_Roles devUr = new User_Roles();
        devUr.setId(11L);
        devUr.setUserId(userId);
        devUr.setRoleId(devRole.getId());

        when(userRolesRepository.findAllByUserId(userId))
                .thenReturn(List.of(empUr, devUr))
                .thenReturn(List.of(empUr));
        when(rolesRepository.findById(employeeRole.getId())).thenReturn(Optional.of(employeeRole));

        UserUpdateRequest request = new UserUpdateRequest();
        request.setRoles(List.of("Employee"));
        request.setAction("sync");

        UserResponse response = userService.updateUser(userId, request);

        assertNotNull(response);
        assertEquals(List.of("Employee"), response.getRoles());
        verify(userRolesRepository).delete(devUr);
        verify(userRolesRepository, times(0)).delete(empUr);
        verify(userRolesRepository).flush();
    }

    @Test
    void updateUser_RemovesRole_WhenRemoveRoleIsProvided() {
        when(usersRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(rolesRepository.findByRoleNameIgnoreCase("System Admin")).thenReturn(Optional.of(devRole));

        User_Roles empUr = new User_Roles();
        empUr.setId(10L);
        empUr.setUserId(userId);
        empUr.setRoleId(employeeRole.getId());

        User_Roles devUr = new User_Roles();
        devUr.setId(11L);
        devUr.setUserId(userId);
        devUr.setRoleId(devRole.getId());

        when(userRolesRepository.findAllByUserId(userId))
                .thenReturn(List.of(empUr, devUr))
                .thenReturn(List.of(empUr));
        when(rolesRepository.findById(employeeRole.getId())).thenReturn(Optional.of(employeeRole));

        UserUpdateRequest request = new UserUpdateRequest();
        request.setRemoveRole("System Admin");

        UserResponse response = userService.updateUser(userId, request);

        assertNotNull(response);
        assertEquals(List.of("Employee"), response.getRoles());
        verify(userRolesRepository).delete(devUr);
        verify(userRolesRepository).flush();
    }

    @Test
    void updateUser_UpdatesMiddleNameAndProfileFields() {
        when(usersRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(usersRepository.save(any(Users.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRolesRepository.findAllByUserId(userId)).thenReturn(List.of());

        UserUpdateRequest request = new UserUpdateRequest();
        request.setFirstName("Juan");
        request.setMiddleName("Santos");
        request.setLastName("Dela Cruz");
        request.setActive(false);

        UserResponse response = userService.updateUser(userId, request);

        assertEquals("Juan", response.getFirstName());
        assertEquals("Santos", response.getMiddleName());
        assertEquals("Dela Cruz", response.getLastName());
        assertEquals(false, response.isActive());
        verify(usersRepository).save(existingUser);
    }
}
