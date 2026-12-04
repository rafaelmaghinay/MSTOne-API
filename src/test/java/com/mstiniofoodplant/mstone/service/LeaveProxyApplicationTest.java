package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.controller.EmployeesController;
import com.mstiniofoodplant.mstone.controller.LeaveBalanceController;
import com.mstiniofoodplant.mstone.controller.LeaveRequestController;
import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.leave.LeaveCreateRequest;
import com.mstiniofoodplant.mstone.dto.leave.LeaveRequestDetailResponse;
import com.mstiniofoodplant.mstone.dto.leave.LeaveRequestResponse;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.LeaveApproval;
import com.mstiniofoodplant.mstone.model.LeaveBalance;
import com.mstiniofoodplant.mstone.model.LeaveHistory;
import com.mstiniofoodplant.mstone.model.LeaveRequest;
import com.mstiniofoodplant.mstone.model.LeaveType;
import com.mstiniofoodplant.mstone.model.Roles;
import com.mstiniofoodplant.mstone.model.User_Roles;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.LeaveApprovalRepository;
import com.mstiniofoodplant.mstone.repository.LeaveBalanceRepository;
import com.mstiniofoodplant.mstone.repository.LeaveHistoryRepository;
import com.mstiniofoodplant.mstone.repository.LeaveRequestRepository;
import com.mstiniofoodplant.mstone.repository.LeaveTransactionRepository;
import com.mstiniofoodplant.mstone.repository.LeaveTypeRepository;
import com.mstiniofoodplant.mstone.repository.RolesRepository;
import com.mstiniofoodplant.mstone.repository.User_RolesRepository;
import com.mstiniofoodplant.mstone.repository.UsersRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import com.mstiniofoodplant.mstone.security.JwtTokenProvider;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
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
class LeaveProxyApplicationTest {

    @Mock
    private LeaveTypeRepository leaveTypeRepository;

    @Mock
    private LeaveBalanceRepository leaveBalanceRepository;

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @Mock
    private LeaveApprovalRepository leaveApprovalRepository;

    @Mock
    private LeaveTransactionRepository leaveTransactionRepository;

    @Mock
    private LeaveHistoryRepository leaveHistoryRepository;

    @Mock
    private EmployeesRepository employeesRepository;

    @InjectMocks
    private LeaveService leaveService;

    private Employees productionSupervisor;
    private Employees regularWorker;
    private LeaveType vacationType;

    @BeforeEach
    void setUp() {
        productionSupervisor = new Employees();
        productionSupervisor.setId(UUID.randomUUID());
        productionSupervisor.setFirstName("Maria");
        productionSupervisor.setLastName("Santos");
        productionSupervisor.setEmployeeNumber("EMP-SUP-01");

        regularWorker = new Employees();
        regularWorker.setId(UUID.randomUUID());
        regularWorker.setFirstName("Pedro");
        regularWorker.setLastName("Reyes");
        regularWorker.setEmployeeNumber("EMP-LINE-42");

        vacationType = new LeaveType();
        vacationType.setId(UUID.randomUUID());
        vacationType.setCode("VACATION");
        vacationType.setName("Vacation Leave");
        vacationType.setIsPaid(true);
        vacationType.setIsActive(true);
        vacationType.setDefaultEntitlement(BigDecimal.valueOf(5.00));
        vacationType.setRequiresAdvanceNotice(true);
        vacationType.setAdvanceNoticeDays(7);
    }

    // =========================================================================
    // SERVICE-LEVEL PROXY LEAVE WORKFLOW TESTS
    // =========================================================================

    @Test
    void createApplication_OnBehalfOfEmployee_UsesTargetBalanceAndRecordsSupervisorAsFiler() {
        LocalDate start = LocalDate.now().plusDays(10);
        LocalDate end = LocalDate.now().plusDays(11);

        LeaveCreateRequest createRequest = new LeaveCreateRequest();
        createRequest.setEmployeeId(regularWorker.getId());
        createRequest.setLeaveTypeCode("VACATION");
        createRequest.setStartDate(start);
        createRequest.setEndDate(end);
        createRequest.setRequestedDays(BigDecimal.valueOf(2.00));
        createRequest.setReason("Family matter");

        LeaveBalance workerBalance = new LeaveBalance();
        workerBalance.setEmployee(regularWorker);
        workerBalance.setLeaveType(vacationType);
        workerBalance.setLeaveYear(start.getYear());
        workerBalance.setEntitledDays(BigDecimal.valueOf(5.00));
        workerBalance.setUsedDays(BigDecimal.ZERO);
        workerBalance.setReservedDays(BigDecimal.ZERO);
        workerBalance.setAdjustmentDays(BigDecimal.ZERO);

        when(leaveTypeRepository.findByCode("VACATION")).thenReturn(Optional.of(vacationType));
        when(leaveTypeRepository.findByIsActiveTrue()).thenReturn(Collections.singletonList(vacationType));
        when(leaveBalanceRepository.findByEmployeeIdAndLeaveTypeIdAndLeaveYear(
                regularWorker.getId(), vacationType.getId(), start.getYear()))
                .thenReturn(Optional.of(workerBalance));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(inv -> {
            LeaveRequest saved = inv.getArgument(0);
            if (saved.getId() == null) {
                saved.setId(UUID.randomUUID());
            }
            return saved;
        });
        when(leaveRequestRepository.getReferenceById(any(UUID.class))).thenAnswer(inv -> {
            LeaveRequest ref = new LeaveRequest();
            ref.setId(inv.getArgument(0));
            return ref;
        });

        LeaveRequestResponse response = leaveService.createApplication(regularWorker, productionSupervisor, createRequest);

        assertEquals(regularWorker.getId(), response.getEmployeeId());
        assertEquals("Pedro Reyes", response.getEmployeeName());
        assertEquals(productionSupervisor.getId(), response.getFiledById());
        assertEquals("Maria Santos", response.getFiledByName());
        assertTrue(response.isFiledOnBehalf());
        assertEquals("DRAFT", response.getStatus());

        ArgumentCaptor<LeaveHistory> historyCaptor = ArgumentCaptor.forClass(LeaveHistory.class);
        verify(leaveHistoryRepository).save(historyCaptor.capture());
        assertEquals(productionSupervisor.getId(), historyCaptor.getValue().getPerformedBy());
        assertTrue(historyCaptor.getValue().getRemarks().contains("Maria Santos"));
        assertTrue(historyCaptor.getValue().getRemarks().contains("Pedro Reyes"));
    }

    @Test
    void submitApplication_BySupervisorWithProxyAccess_ReservesTargetEmployeeCredits() {
        UUID requestId = UUID.randomUUID();
        LocalDate start = LocalDate.now().plusDays(10);
        LocalDate end = LocalDate.now().plusDays(11);

        LeaveRequest draft = new LeaveRequest();
        draft.setId(requestId);
        draft.setRequestNumber("LR-2026-PROXY01");
        draft.setEmployee(regularWorker);
        draft.setFiledBy(productionSupervisor);
        draft.setLeaveType(vacationType);
        draft.setStatus("DRAFT");
        draft.setStartDate(start);
        draft.setEndDate(end);
        draft.setRequestedDays(BigDecimal.valueOf(2.00));

        LeaveBalance workerBalance = new LeaveBalance();
        workerBalance.setEmployee(regularWorker);
        workerBalance.setLeaveType(vacationType);
        workerBalance.setLeaveYear(start.getYear());
        workerBalance.setEntitledDays(BigDecimal.valueOf(5.00));
        workerBalance.setUsedDays(BigDecimal.ZERO);
        workerBalance.setReservedDays(BigDecimal.ZERO);
        workerBalance.setAdjustmentDays(BigDecimal.ZERO);

        when(leaveRequestRepository.findById(requestId)).thenReturn(Optional.of(draft));
        when(leaveTypeRepository.findByIsActiveTrue()).thenReturn(Collections.singletonList(vacationType));
        when(leaveBalanceRepository.findByEmployeeIdAndLeaveTypeIdAndLeaveYear(
                regularWorker.getId(), vacationType.getId(), start.getYear()))
                .thenReturn(Optional.of(workerBalance));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(inv -> inv.getArgument(0));
        when(leaveRequestRepository.getReferenceById(requestId)).thenReturn(draft);

        LeaveRequestResponse response = leaveService.submitApplication(requestId, productionSupervisor, true);

        assertEquals("PENDING_SUPERVISOR", response.getStatus());
        assertEquals(0, BigDecimal.valueOf(2.00).compareTo(workerBalance.getReservedDays()));
        assertEquals(0, BigDecimal.valueOf(3.00).compareTo(workerBalance.getAvailableDays()));

        ArgumentCaptor<LeaveHistory> historyCaptor = ArgumentCaptor.forClass(LeaveHistory.class);
        verify(leaveHistoryRepository).save(historyCaptor.capture());
        assertEquals(productionSupervisor.getId(), historyCaptor.getValue().getPerformedBy());
        assertTrue(historyCaptor.getValue().getRemarks().contains("on behalf of Pedro Reyes"));
    }

    @Test
    void submitApplication_WithoutProxyAccess_ThrowsAccessDeniedForOtherEmployee() {
        UUID requestId = UUID.randomUUID();
        LeaveRequest draft = new LeaveRequest();
        draft.setId(requestId);
        draft.setEmployee(regularWorker);
        draft.setLeaveType(vacationType);
        draft.setStatus("DRAFT");

        Employees anotherWorker = new Employees();
        anotherWorker.setId(UUID.randomUUID());

        when(leaveRequestRepository.findById(requestId)).thenReturn(Optional.of(draft));

        assertThrows(AccessDeniedException.class,
                () -> leaveService.submitApplication(requestId, anotherWorker, false));
    }

    @Test
    void cancelApplication_BySupervisorWithProxyAccess_ReleasesTargetEmployeeReservedCredits() {
        UUID requestId = UUID.randomUUID();
        LocalDate start = LocalDate.now().plusDays(10);

        LeaveRequest pending = new LeaveRequest();
        pending.setId(requestId);
        pending.setRequestNumber("LR-2026-PROXY02");
        pending.setEmployee(regularWorker);
        pending.setFiledBy(productionSupervisor);
        pending.setLeaveType(vacationType);
        pending.setStatus("PENDING_SUPERVISOR");
        pending.setStartDate(start);
        pending.setEndDate(start.plusDays(1));
        pending.setRequestedDays(BigDecimal.valueOf(2.00));

        LeaveApproval approval = new LeaveApproval();
        approval.setId(UUID.randomUUID());
        approval.setLeaveRequest(pending);
        approval.setApprover(regularWorker);
        approval.setApprovalStage("SUPERVISOR");
        approval.setDecision("PENDING");

        LeaveBalance workerBalance = new LeaveBalance();
        workerBalance.setEmployee(regularWorker);
        workerBalance.setLeaveType(vacationType);
        workerBalance.setLeaveYear(start.getYear());
        workerBalance.setEntitledDays(BigDecimal.valueOf(5.00));
        workerBalance.setUsedDays(BigDecimal.ZERO);
        workerBalance.setReservedDays(BigDecimal.valueOf(2.00));
        workerBalance.setAdjustmentDays(BigDecimal.ZERO);

        when(leaveRequestRepository.findById(requestId)).thenReturn(Optional.of(pending));
        when(leaveBalanceRepository.findByEmployeeIdAndLeaveTypeIdAndLeaveYear(
                regularWorker.getId(), vacationType.getId(), start.getYear()))
                .thenReturn(Optional.of(workerBalance));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(inv -> inv.getArgument(0));
        when(leaveRequestRepository.getReferenceById(requestId)).thenReturn(pending);
        when(leaveApprovalRepository.findByLeaveRequestId(requestId)).thenReturn(List.of(approval));

        LeaveRequestResponse response = leaveService.cancelApplication(requestId, productionSupervisor, null, true);

        assertEquals("CANCELLED", response.getStatus());
        assertEquals(0, BigDecimal.ZERO.compareTo(workerBalance.getReservedDays()));
        assertEquals("CANCELLED", approval.getDecision());
        assertNotNull(response.getCancellationReason());
        assertTrue(response.getCancellationReason().contains("Maria Santos"));

        ArgumentCaptor<LeaveHistory> historyCaptor = ArgumentCaptor.forClass(LeaveHistory.class);
        verify(leaveHistoryRepository).save(historyCaptor.capture());
        assertEquals(productionSupervisor.getId(), historyCaptor.getValue().getPerformedBy());
    }

    @Test
    void cancelApplication_WithoutProxyAccess_ThrowsAccessDeniedForOtherEmployee() {
        UUID requestId = UUID.randomUUID();
        LeaveRequest pending = new LeaveRequest();
        pending.setId(requestId);
        pending.setEmployee(regularWorker);
        pending.setLeaveType(vacationType);
        pending.setStatus("PENDING_SUPERVISOR");

        Employees anotherWorker = new Employees();
        anotherWorker.setId(UUID.randomUUID());

        when(leaveRequestRepository.findById(requestId)).thenReturn(Optional.of(pending));

        assertThrows(AccessDeniedException.class,
                () -> leaveService.cancelApplication(requestId, anotherWorker, "Not mine", false));
    }

    // =========================================================================
    // ROLE PERMISSION TESTS (CurrentUserResolver)
    // =========================================================================

    @Test
    void currentUserResolver_AllowsProductionSupervisorAndSupervisor_DeniesRegularEmployee() {
        assertTrue(buildResolverWithRole("Production Supervisor").hasLeaveProxyAccess(mockAuthRequest()));
        assertTrue(buildResolverWithRole("PRODUCTION_SUPERVISOR").hasLeaveProxyAccess(mockAuthRequest()));
        assertTrue(buildResolverWithRole("Supervisor").hasLeaveProxyAccess(mockAuthRequest()));
        assertTrue(buildResolverWithRole("SUPERVISOR").hasLeaveProxyAccess(mockAuthRequest()));
        assertTrue(buildResolverWithRole("HR").hasLeaveProxyAccess(mockAuthRequest()));
        assertTrue(buildResolverWithRole("COO").hasLeaveProxyAccess(mockAuthRequest()));
        assertTrue(buildResolverWithRole("CEO").hasLeaveProxyAccess(mockAuthRequest()));
        assertTrue(buildResolverWithRole("System Admin").hasLeaveProxyAccess(mockAuthRequest()));

        CurrentUserResolver employeeResolver = buildResolverWithRole("Employee");
        assertFalse(employeeResolver.hasLeaveProxyAccess(mockAuthRequest()));
        assertThrows(AccessDeniedException.class,
                () -> employeeResolver.requireLeaveProxyAccess(mockAuthRequest(), "Applying leave on behalf of another employee"));
    }

    // =========================================================================
    // CONTROLLER ACCESS TESTS
    // =========================================================================

    @Test
    void leaveRequestController_AllowsProductionSupervisorToFileOnBehalf_BlocksRegularEmployee() {
        LeaveService mockLeaveService = mock(LeaveService.class);
        CurrentUserResolver supResolver = buildResolverWithRoleAndEmployee("Production Supervisor", productionSupervisor);
        LeaveRequestController supController = new LeaveRequestController(mockLeaveService, supResolver);

        LeaveCreateRequest proxyPayload = new LeaveCreateRequest();
        proxyPayload.setEmployeeId(regularWorker.getId());
        proxyPayload.setLeaveTypeCode("VACATION");
        proxyPayload.setStartDate(LocalDate.now().plusDays(10));
        proxyPayload.setEndDate(LocalDate.now().plusDays(11));

        LeaveRequestResponse expectedResponse = LeaveRequestResponse.builder()
                .id(UUID.randomUUID())
                .employeeId(regularWorker.getId())
                .filedById(productionSupervisor.getId())
                .filedOnBehalf(true)
                .status("DRAFT")
                .build();

        when(mockLeaveService.resolveEmployeeById(regularWorker.getId())).thenReturn(regularWorker);
        when(mockLeaveService.createApplication(eq(regularWorker), eq(productionSupervisor), eq(proxyPayload)))
                .thenReturn(expectedResponse);

        ResponseEntity<ApiResponse> supResult = supController.createApplication(mockAuthRequest(), proxyPayload);
        assertEquals(HttpStatus.CREATED, supResult.getStatusCode());
        assertNotNull(supResult.getBody());
        assertTrue(supResult.getBody().isSuccess());

        // Now verify regular Employee is blocked with 403 Forbidden
        Employees otherEmployee = new Employees();
        otherEmployee.setId(UUID.randomUUID());
        CurrentUserResolver empResolver = buildResolverWithRoleAndEmployee("Employee", otherEmployee);
        LeaveRequestController empController = new LeaveRequestController(mockLeaveService, empResolver);

        ResponseEntity<ApiResponse> empResult = empController.createApplication(mockAuthRequest(), proxyPayload);
        assertEquals(HttpStatus.FORBIDDEN, empResult.getStatusCode());
        assertNotNull(empResult.getBody());
        assertFalse(empResult.getBody().isSuccess());
    }

    @Test
    void leaveRequestController_AllowsSupervisorToViewRequestDetailsAndEmployeeBalancesAndDirectory() {
        LeaveService mockLeaveService = mock(LeaveService.class);
        EmployeesService mockEmployeesService = mock(EmployeesService.class);
        CurrentUserResolver supervisorResolver = buildResolverWithRoleAndEmployee("Supervisor", productionSupervisor);

        LeaveRequestController requestController = new LeaveRequestController(mockLeaveService, supervisorResolver);
        LeaveBalanceController balanceController = new LeaveBalanceController(mockLeaveService, supervisorResolver);
        EmployeesController employeesController = new EmployeesController(mockEmployeesService, supervisorResolver);

        UUID reqId = UUID.randomUUID();
        LeaveRequestDetailResponse detail = LeaveRequestDetailResponse.builder()
                .request(LeaveRequestResponse.builder()
                        .id(reqId)
                        .employeeId(regularWorker.getId())
                        .filedById(productionSupervisor.getId())
                        .filedOnBehalf(true)
                        .build())
                .approvals(List.of())
                .history(List.of())
                .build();
        when(mockLeaveService.getRequestDetails(reqId)).thenReturn(detail);
        when(mockLeaveService.getBalancesByEmployeeId(regularWorker.getId(), 2026)).thenReturn(List.of());
        when(mockEmployeesService.getAllEmployees()).thenReturn(List.of());

        assertEquals(HttpStatus.OK, requestController.getRequestDetails(mockAuthRequest(), reqId).getStatusCode());
        assertEquals(HttpStatus.OK, balanceController.getEmployeeBalances(mockAuthRequest(), regularWorker.getId(), 2026).getStatusCode());
        assertEquals(HttpStatus.OK, employeesController.getAllEmployees(mockAuthRequest()).getStatusCode());

        // Verify regular Employee is forbidden from listing employees or viewing another employee's balances
        Employees otherEmployee = new Employees();
        otherEmployee.setId(UUID.randomUUID());
        CurrentUserResolver empResolver = buildResolverWithRoleAndEmployee("Employee", otherEmployee);
        LeaveBalanceController empBalanceController = new LeaveBalanceController(mockLeaveService, empResolver);
        EmployeesController empEmployeesController = new EmployeesController(mockEmployeesService, empResolver);

        assertEquals(HttpStatus.FORBIDDEN, empBalanceController.getEmployeeBalances(mockAuthRequest(), regularWorker.getId(), 2026).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, empEmployeesController.getAllEmployees(mockAuthRequest()).getStatusCode());
    }

    // =========================================================================
    // HELPERS
    // =========================================================================

    private HttpServletRequest mockAuthRequest() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getHeader("Authorization")).thenReturn("Bearer test-token");
        return req;
    }

    private CurrentUserResolver buildResolverWithRole(String roleName) {
        return buildResolverWithRoleAndEmployee(roleName, null);
    }

    private CurrentUserResolver buildResolverWithRoleAndEmployee(String roleName, Employees linkedEmployee) {
        UUID userId = UUID.randomUUID();
        Long roleId = 1L;

        JwtTokenProvider jwt = mock(JwtTokenProvider.class);
        when(jwt.validateToken("test-token")).thenReturn(true);
        when(jwt.getUserIdFromToken("test-token")).thenReturn(userId);
        if (linkedEmployee != null) {
            org.mockito.Mockito.lenient().when(jwt.getEmailFromToken("test-token")).thenReturn("user@mstinio.local");
        }

        UserEmployeeService userEmployeeService = mock(UserEmployeeService.class);
        if (linkedEmployee != null) {
            org.mockito.Mockito.lenient().when(userEmployeeService.findOrAutoLinkEmployee(userId, "user@mstinio.local"))
                    .thenReturn(Optional.of(linkedEmployee));
        }

        User_Roles ur = new User_Roles();
        ur.setUserId(userId);
        ur.setRoleId(roleId);

        Roles role = new Roles();
        role.setId(roleId);
        role.setRoleName(roleName);

        User_RolesRepository urRepo = mock(User_RolesRepository.class);
        when(urRepo.findAllByUserId(userId)).thenReturn(List.of(ur));

        RolesRepository rolesRepo = mock(RolesRepository.class);
        when(rolesRepo.findById(roleId)).thenReturn(Optional.of(role));

        return new CurrentUserResolver(
                jwt,
                userEmployeeService,
                mock(EmployeesRepository.class),
                mock(UsersRepository.class),
                urRepo,
                rolesRepo);
    }
}
