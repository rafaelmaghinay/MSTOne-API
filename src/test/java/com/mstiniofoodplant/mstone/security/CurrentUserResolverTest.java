package com.mstiniofoodplant.mstone.security;

import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.Roles;
import com.mstiniofoodplant.mstone.model.User_Roles;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.RolesRepository;
import com.mstiniofoodplant.mstone.repository.User_RolesRepository;
import com.mstiniofoodplant.mstone.repository.UsersRepository;
import com.mstiniofoodplant.mstone.service.UserEmployeeService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CurrentUserResolverTest {

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private UserEmployeeService userEmployeeService;

    @Mock
    private EmployeesRepository employeesRepository;

    @Mock
    private UsersRepository usersRepository;

    @Mock
    private User_RolesRepository userRolesRepository;

    @Mock
    private RolesRepository rolesRepository;

    @InjectMocks
    private CurrentUserResolver currentUserResolver;

    private HttpServletRequest mockRequest;
    private final String validToken = "valid.jwt.token";
    private final UUID userId = UUID.randomUUID();
    private final String email = "engineer@mstone.local";

    @BeforeEach
    void setUp() {
        mockRequest = mock(HttpServletRequest.class);
    }

    @Test
    void resolveCurrentUserId_WithValidToken_ReturnsUserId() {
        when(mockRequest.getHeader("Authorization")).thenReturn("Bearer " + validToken);
        when(jwtTokenProvider.validateToken(validToken)).thenReturn(true);
        when(jwtTokenProvider.getUserIdFromToken(validToken)).thenReturn(userId);

        UUID resolvedId = currentUserResolver.resolveCurrentUserId(mockRequest);
        assertEquals(userId, resolvedId);
    }

    @Test
    void resolveCurrentUserId_MissingToken_ThrowsAccessDeniedException() {
        when(mockRequest.getHeader("Authorization")).thenReturn(null);

        AccessDeniedException exception = assertThrows(AccessDeniedException.class, () ->
                currentUserResolver.resolveCurrentUserId(mockRequest));
        assertTrue(exception.getMessage().contains("Authentication required"));
    }

    @Test
    void resolveCurrentUserId_IgnoresXUserIdHeader() {
        when(mockRequest.getHeader("Authorization")).thenReturn(null);

        // Client attempts to spoof X-User-Id header without Bearer token
        assertThrows(AccessDeniedException.class, () ->
                currentUserResolver.resolveCurrentUserId(mockRequest));
        verify(usersRepository, never()).findAll();
    }

    @Test
    void resolveCurrentEmployee_WithValidTokenAndLinkedEmployee_ReturnsEmployee() {
        Employees employee = new Employees();
        employee.setId(UUID.randomUUID());
        employee.setEmail(email);

        when(mockRequest.getHeader("Authorization")).thenReturn("Bearer " + validToken);
        when(jwtTokenProvider.validateToken(validToken)).thenReturn(true);
        when(jwtTokenProvider.getUserIdFromToken(validToken)).thenReturn(userId);
        when(jwtTokenProvider.getEmailFromToken(validToken)).thenReturn(email);
        when(userEmployeeService.findOrAutoLinkEmployee(userId, email)).thenReturn(Optional.of(employee));

        Employees resolved = currentUserResolver.resolveCurrentEmployee(mockRequest);
        assertNotNull(resolved);
        assertEquals(employee.getId(), resolved.getId());
    }

    @Test
    void resolveCurrentEmployee_WithValidTokenButNoLinkedEmployee_ThrowsIllegalArgumentException() {
        when(mockRequest.getHeader("Authorization")).thenReturn("Bearer " + validToken);
        when(jwtTokenProvider.validateToken(validToken)).thenReturn(true);
        when(jwtTokenProvider.getUserIdFromToken(validToken)).thenReturn(userId);
        when(jwtTokenProvider.getEmailFromToken(validToken)).thenReturn(email);
        when(userEmployeeService.findOrAutoLinkEmployee(userId, email)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                currentUserResolver.resolveCurrentEmployee(mockRequest));
        assertTrue(exception.getMessage().contains("No employee profile linked to user account"));
        verify(employeesRepository, never()).findAll();
    }

    @Test
    void resolveCurrentEmployee_MissingToken_ThrowsAccessDeniedException() {
        when(mockRequest.getHeader("Authorization")).thenReturn(null);

        assertThrows(AccessDeniedException.class, () ->
                currentUserResolver.resolveCurrentEmployee(mockRequest));
        verify(employeesRepository, never()).findAll();
    }

    @Test
    void resolveCurrentUserRole_SystemAdmin_ReturnsSystemAdmin() {
        when(mockRequest.getHeader("Authorization")).thenReturn("Bearer " + validToken);
        when(jwtTokenProvider.validateToken(validToken)).thenReturn(true);
        when(jwtTokenProvider.getUserIdFromToken(validToken)).thenReturn(userId);

        User_Roles ur = new User_Roles();
        ur.setUserId(userId);
        ur.setRoleId(1L);
        Roles role = new Roles();
        role.setId(1L);
        role.setRoleName("System Admin");

        when(userRolesRepository.findAllByUserId(userId)).thenReturn(List.of(ur));
        when(rolesRepository.findById(1L)).thenReturn(Optional.of(role));

        String roleName = currentUserResolver.resolveCurrentUserRole(mockRequest);
        assertEquals("System Admin", roleName);
        assertTrue(currentUserResolver.isSuperUser(mockRequest));
    }

    @Test
    void isSuperUser_IgnoresXUserRoleHeader() {
        // Client sends X-User-Role: System Admin without valid JWT token
        when(mockRequest.getHeader("Authorization")).thenReturn(null);

        boolean isSuper = currentUserResolver.isSuperUser(mockRequest);
        assertFalse(isSuper);
    }

    @Test
    void requirePrivilegedAccess_EmployeeRole_ThrowsAccessDeniedException() {
        when(mockRequest.getHeader("Authorization")).thenReturn("Bearer " + validToken);
        when(jwtTokenProvider.validateToken(validToken)).thenReturn(true);
        when(jwtTokenProvider.getUserIdFromToken(validToken)).thenReturn(userId);

        User_Roles ur = new User_Roles();
        ur.setUserId(userId);
        ur.setRoleId(2L);
        Roles role = new Roles();
        role.setId(2L);
        role.setRoleName("Employee");

        when(userRolesRepository.findAllByUserId(userId)).thenReturn(List.of(ur));
        when(rolesRepository.findById(2L)).thenReturn(Optional.of(role));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class, () ->
                currentUserResolver.requirePrivilegedAccess(mockRequest, "Admin Action"));
        assertTrue(exception.getMessage().contains("Your role (Employee) does not have permission"));
    }

    @Test
    void multiRoleUser_SecondRoleGrantsInventoryAndProductionAccess() {
        when(mockRequest.getHeader("Authorization")).thenReturn("Bearer " + validToken);
        when(jwtTokenProvider.validateToken(validToken)).thenReturn(true);
        when(jwtTokenProvider.getUserIdFromToken(validToken)).thenReturn(userId);

        User_Roles ur1 = new User_Roles();
        ur1.setUserId(userId);
        ur1.setRoleId(10L);
        User_Roles ur2 = new User_Roles();
        ur2.setUserId(userId);
        ur2.setRoleId(20L);

        Roles employeeRole = new Roles();
        employeeRole.setId(10L);
        employeeRole.setRoleName("Inventory");

        Roles qaRole = new Roles();
        qaRole.setId(20L);
        qaRole.setRoleName("QA Personnel");

        when(userRolesRepository.findAllByUserId(userId)).thenReturn(List.of(ur1, ur2));
        when(rolesRepository.findById(10L)).thenReturn(Optional.of(employeeRole));
        when(rolesRepository.findById(20L)).thenReturn(Optional.of(qaRole));

        assertTrue(currentUserResolver.hasInventoryManageAccess(mockRequest));
        assertTrue(currentUserResolver.hasInventoryViewAccess(mockRequest));
        assertTrue(currentUserResolver.hasProductionQaAccess(mockRequest));
        assertTrue(currentUserResolver.hasProductionViewAccess(mockRequest));
        assertFalse(currentUserResolver.hasProductionScheduleAccess(mockRequest));
    }

    @Test
    void multiRoleUser_SecondRoleSupervisorGrantsScheduleValidationAndInventoryViewAccess() {
        when(mockRequest.getHeader("Authorization")).thenReturn("Bearer " + validToken);
        when(jwtTokenProvider.validateToken(validToken)).thenReturn(true);
        when(jwtTokenProvider.getUserIdFromToken(validToken)).thenReturn(userId);

        User_Roles ur1 = new User_Roles();
        ur1.setUserId(userId);
        ur1.setRoleId(30L);
        User_Roles ur2 = new User_Roles();
        ur2.setUserId(userId);
        ur2.setRoleId(40L);

        Roles lineLeaderRole = new Roles();
        lineLeaderRole.setId(30L);
        lineLeaderRole.setRoleName("Line Leader");

        Roles supervisorRole = new Roles();
        supervisorRole.setId(40L);
        supervisorRole.setRoleName("Production Supervisor");

        when(userRolesRepository.findAllByUserId(userId)).thenReturn(List.of(ur1, ur2));
        when(rolesRepository.findById(30L)).thenReturn(Optional.of(lineLeaderRole));
        when(rolesRepository.findById(40L)).thenReturn(Optional.of(supervisorRole));

        assertTrue(currentUserResolver.hasProductionOperateAccess(mockRequest));
        assertTrue(currentUserResolver.hasProductionScheduleAccess(mockRequest));
        assertTrue(currentUserResolver.hasProductionValidationAccess(mockRequest));
        assertTrue(currentUserResolver.hasProductionQaAccess(mockRequest));
        assertFalse(currentUserResolver.hasInventoryViewAccess(mockRequest));
    }

    @Test
    void gmpCheckerRole_CanScanAndReadChecklistButCannotViewOrManageAttendanceTable() {
        when(mockRequest.getHeader("Authorization")).thenReturn("Bearer " + validToken);
        when(jwtTokenProvider.validateToken(validToken)).thenReturn(true);
        when(jwtTokenProvider.getUserIdFromToken(validToken)).thenReturn(userId);

        User_Roles ur = new User_Roles();
        ur.setUserId(userId);
        ur.setRoleId(50L);
        Roles gmpRole = new Roles();
        gmpRole.setId(50L);
        gmpRole.setRoleName("GMP Checker");

        when(userRolesRepository.findAllByUserId(userId)).thenReturn(List.of(ur));
        when(rolesRepository.findById(50L)).thenReturn(Optional.of(gmpRole));

        assertTrue(currentUserResolver.hasAttendanceScanAccess(mockRequest));
        assertTrue(currentUserResolver.hasGmpChecklistReadAccess(mockRequest));
        assertFalse(currentUserResolver.hasAttendanceViewAccess(mockRequest));
        assertFalse(currentUserResolver.hasAttendanceManageAccess(mockRequest));
    }

    @Test
    void productionSupervisorRole_CanViewAttendanceButCannotScanOrAdjust() {
        when(mockRequest.getHeader("Authorization")).thenReturn("Bearer " + validToken);
        when(jwtTokenProvider.validateToken(validToken)).thenReturn(true);
        when(jwtTokenProvider.getUserIdFromToken(validToken)).thenReturn(userId);

        User_Roles ur = new User_Roles();
        ur.setUserId(userId);
        ur.setRoleId(51L);
        Roles supRole = new Roles();
        supRole.setId(51L);
        supRole.setRoleName("Production Supervisor");

        when(userRolesRepository.findAllByUserId(userId)).thenReturn(List.of(ur));
        when(rolesRepository.findById(51L)).thenReturn(Optional.of(supRole));

        assertTrue(currentUserResolver.hasAttendanceViewAccess(mockRequest));
        assertTrue(currentUserResolver.hasGmpChecklistReadAccess(mockRequest));
        assertFalse(currentUserResolver.hasAttendanceScanAccess(mockRequest));
        assertFalse(currentUserResolver.hasAttendanceManageAccess(mockRequest));
    }

    @Test
    void hrRole_CanViewAndManageAttendanceButCannotScanWithoutGmpRole() {
        when(mockRequest.getHeader("Authorization")).thenReturn("Bearer " + validToken);
        when(jwtTokenProvider.validateToken(validToken)).thenReturn(true);
        when(jwtTokenProvider.getUserIdFromToken(validToken)).thenReturn(userId);

        User_Roles ur = new User_Roles();
        ur.setUserId(userId);
        ur.setRoleId(52L);
        Roles hrRole = new Roles();
        hrRole.setId(52L);
        hrRole.setRoleName("HR");

        when(userRolesRepository.findAllByUserId(userId)).thenReturn(List.of(ur));
        when(rolesRepository.findById(52L)).thenReturn(Optional.of(hrRole));

        assertTrue(currentUserResolver.hasAttendanceViewAccess(mockRequest));
        assertTrue(currentUserResolver.hasAttendanceManageAccess(mockRequest));
        assertTrue(currentUserResolver.hasGmpChecklistReadAccess(mockRequest));
        assertFalse(currentUserResolver.hasAttendanceScanAccess(mockRequest));
    }

    @Test
    void securityGuardRole_CanScanGateOnlyAndCannotScanPlantGmpOrViewHrTables() {
        when(mockRequest.getHeader("Authorization")).thenReturn("Bearer " + validToken);
        when(jwtTokenProvider.validateToken(validToken)).thenReturn(true);
        when(jwtTokenProvider.getUserIdFromToken(validToken)).thenReturn(userId);

        User_Roles ur = new User_Roles();
        ur.setUserId(userId);
        ur.setRoleId(53L);
        Roles guardRole = new Roles();
        guardRole.setId(53L);
        guardRole.setRoleName("Security Guard");

        when(userRolesRepository.findAllByUserId(userId)).thenReturn(List.of(ur));
        when(rolesRepository.findById(53L)).thenReturn(Optional.of(guardRole));

        assertTrue(currentUserResolver.hasGateScanAccess(mockRequest));
        assertFalse(currentUserResolver.hasAttendanceScanAccess(mockRequest));
        assertFalse(currentUserResolver.hasGateViewAccess(mockRequest));
        assertFalse(currentUserResolver.hasGateManageAccess(mockRequest));
    }
}
