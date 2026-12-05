package com.mstiniofoodplant.mstone.security;

import com.mstiniofoodplant.mstone.controller.DepartmentsController;
import com.mstiniofoodplant.mstone.controller.EmployeesController;
import com.mstiniofoodplant.mstone.controller.LeaveApprovalController;
import com.mstiniofoodplant.mstone.controller.LeaveBalanceController;
import com.mstiniofoodplant.mstone.controller.RolesController;
import com.mstiniofoodplant.mstone.controller.UsersController;
import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.DepartmentRequest;
import com.mstiniofoodplant.mstone.dto.EmployeeCreateRequest;
import com.mstiniofoodplant.mstone.dto.RoleRequest;
import com.mstiniofoodplant.mstone.dto.leave.ApprovalDecisionRequest;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.service.DepartmentsService;
import com.mstiniofoodplant.mstone.service.EmployeesService;
import com.mstiniofoodplant.mstone.service.LeaveService;
import com.mstiniofoodplant.mstone.service.RolesService;
import com.mstiniofoodplant.mstone.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleBasedAccessControlTest {

    @Mock
    private CurrentUserResolver currentUserResolver;

    @Mock
    private UserService userService;

    @Mock
    private RolesService rolesService;

    @Mock
    private DepartmentsService departmentsService;

    @Mock
    private EmployeesService employeesService;

    @Mock
    private LeaveService leaveService;

    @InjectMocks
    private UsersController usersController;

    @InjectMocks
    private RolesController rolesController;

    @InjectMocks
    private DepartmentsController departmentsController;

    @InjectMocks
    private EmployeesController employeesController;

    @InjectMocks
    private LeaveApprovalController leaveApprovalController;

    @InjectMocks
    private LeaveBalanceController leaveBalanceController;

    private HttpServletRequest mockRequest;

    @BeforeEach
    void setUp() {
        mockRequest = mock(HttpServletRequest.class);
    }

    @Test
    void employeeRole_CannotAccessUsersEndpoint() {
        doThrow(new AccessDeniedException("Access denied")).when(currentUserResolver)
                .requirePrivilegedAccess(any(), anyString());

        ResponseEntity<ApiResponse> response = usersController.getUsers(mockRequest);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void employeeRole_CannotAccessEmployeesEndpoint() {
        doThrow(new AccessDeniedException("Access denied")).when(currentUserResolver)
                .requireEmployeeReadAccess(any(), anyString());

        ResponseEntity<ApiResponse> response = employeesController.getAllEmployees(mockRequest);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void inventoryRole_CanListEmployees() {
        doNothing().when(currentUserResolver).requireEmployeeReadAccess(any(), anyString());

        ResponseEntity<ApiResponse> response = employeesController.getAllEmployees(mockRequest);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void employeeRole_CannotAccessDepartmentsEndpoint() {
        doThrow(new AccessDeniedException("Access denied")).when(currentUserResolver)
                .requireHrManageAccess(any(), anyString());

        ResponseEntity<ApiResponse> response = departmentsController.getDepartments(mockRequest);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void employeeRole_CannotAccessRolesEndpoint() {
        doThrow(new AccessDeniedException("Access denied")).when(currentUserResolver)
                .requirePrivilegedAccess(any(), anyString());

        ResponseEntity<ApiResponse> response = rolesController.getRoles(mockRequest, false);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void employeeRole_CannotAccessPendingApprovals() {
        doThrow(new AccessDeniedException("Access denied")).when(currentUserResolver)
                .requirePrivilegedAccess(any(), anyString());

        ResponseEntity<ApiResponse> response = leaveApprovalController.getPendingApprovals(mockRequest, null, null);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void employeeRole_CannotAccessAdminBalances() {
        doThrow(new AccessDeniedException("Access denied")).when(currentUserResolver)
                .requirePrivilegedAccess(any(), anyString());

        ResponseEntity<ApiResponse> response = leaveBalanceController.getAdminBalances(mockRequest, 2026, null, null);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void systemAdminRole_HasFullAccessToAdminBalances() {
        doNothing().when(currentUserResolver).requirePrivilegedAccess(any(), anyString());

        ResponseEntity<ApiResponse> response = leaveBalanceController.getAdminBalances(mockRequest, 2026, null, null);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void isMatchingSuperUserRole_MatchesVariations() {
        org.junit.jupiter.api.Assertions.assertTrue(CurrentUserResolver.isMatchingSuperUserRole("System Admin"));
        org.junit.jupiter.api.Assertions.assertTrue(CurrentUserResolver.isMatchingSuperUserRole("system_admin"));
        org.junit.jupiter.api.Assertions.assertTrue(CurrentUserResolver.isMatchingSuperUserRole("SYSTEM_ADMIN"));
        org.junit.jupiter.api.Assertions.assertTrue(CurrentUserResolver.isMatchingSuperUserRole("System Administrator"));
        org.junit.jupiter.api.Assertions.assertTrue(CurrentUserResolver.isMatchingSuperUserRole("ADMIN"));
        org.junit.jupiter.api.Assertions.assertTrue(CurrentUserResolver.isMatchingSuperUserRole("admin"));
        org.junit.jupiter.api.Assertions.assertFalse(CurrentUserResolver.isMatchingSuperUserRole("Software Engineer"));
        org.junit.jupiter.api.Assertions.assertFalse(CurrentUserResolver.isMatchingSuperUserRole("Employee"));
        org.junit.jupiter.api.Assertions.assertFalse(CurrentUserResolver.isMatchingSuperUserRole(""));
        org.junit.jupiter.api.Assertions.assertFalse(CurrentUserResolver.isMatchingSuperUserRole(null));
    }

    @Test
    void getCurrentUser_ReturnsOk() {
        UUID userId = UUID.randomUUID();
        when(currentUserResolver.resolveCurrentUserId(mockRequest)).thenReturn(userId);
        com.mstiniofoodplant.mstone.dto.UserResponse mockUser = new com.mstiniofoodplant.mstone.dto.UserResponse();
        mockUser.setId(userId);
        mockUser.setEmail("admin@mstone.local");
        mockUser.setRole("System Admin");
        when(userService.getUserById(userId)).thenReturn(mockUser);

        ResponseEntity<ApiResponse> response = usersController.getCurrentUser(mockRequest);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("System Admin", ((com.mstiniofoodplant.mstone.dto.UserResponse) response.getBody().getData()).getRole());
    }

    @Test
    void employeeRole_CannotUpdateUserRoles() {
        UUID targetUserId = UUID.randomUUID();
        com.mstiniofoodplant.mstone.dto.UserUpdateRequest updateRequest = new com.mstiniofoodplant.mstone.dto.UserUpdateRequest();
        updateRequest.setRole("System Admin");

        doThrow(new AccessDeniedException("Access denied")).when(currentUserResolver)
                .requirePrivilegedAccess(any(), anyString());

        ResponseEntity<ApiResponse> response = usersController.updateUser(mockRequest, targetUserId, updateRequest);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void systemAdminRole_CanUpdateUserRoles() {
        UUID targetUserId = UUID.randomUUID();
        com.mstiniofoodplant.mstone.dto.UserUpdateRequest updateRequest = new com.mstiniofoodplant.mstone.dto.UserUpdateRequest();
        updateRequest.setRole("System Admin");

        doNothing().when(currentUserResolver).requirePrivilegedAccess(any(), anyString());
        com.mstiniofoodplant.mstone.dto.UserResponse mockUpdated = new com.mstiniofoodplant.mstone.dto.UserResponse();
        mockUpdated.setId(targetUserId);
        mockUpdated.setRole("System Admin");
        when(userService.updateUser(targetUserId, updateRequest)).thenReturn(mockUpdated);

        ResponseEntity<ApiResponse> response = usersController.updateUser(mockRequest, targetUserId, updateRequest);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("System Admin", ((com.mstiniofoodplant.mstone.dto.UserResponse) response.getBody().getData()).getRole());
    }

    @Test
    void employeeRole_CannotDeleteEmployee() {
        UUID employeeId = UUID.randomUUID();
        doThrow(new AccessDeniedException("Access denied")).when(currentUserResolver)
                .requireHrManageAccess(any(), anyString());

        ResponseEntity<ApiResponse> response = employeesController.deleteEmployee(mockRequest, employeeId);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void systemAdminRole_CanDeleteEmployee() {
        UUID employeeId = UUID.randomUUID();
        doNothing().when(currentUserResolver).requireHrManageAccess(any(), anyString());
        doNothing().when(employeesService).deleteEmployee(employeeId);

        ResponseEntity<ApiResponse> response = employeesController.deleteEmployee(mockRequest, employeeId);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void hrRole_CanUpdateEmployee() {
        UUID employeeId = UUID.randomUUID();
        com.mstiniofoodplant.mstone.dto.EmployeeUpdateRequest req = new com.mstiniofoodplant.mstone.dto.EmployeeUpdateRequest();
        req.setEmployeeNumber("EMP-001");
        req.setFirstName("Maria");
        req.setLastName("Santos");
        req.setEmail("maria@mstone.local");
        req.setRole("Employee");

        doNothing().when(currentUserResolver).requireHrManageAccess(any(), anyString());
        ResponseEntity<ApiResponse> response = employeesController.updateEmployee(mockRequest, employeeId, req);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
}
