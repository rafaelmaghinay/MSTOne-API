package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.leave.LeaveApprovalResponse;
import com.mstiniofoodplant.mstone.dto.leave.LeaveCreateRequest;
import com.mstiniofoodplant.mstone.exception.InsufficientLeaveBalanceException;
import com.mstiniofoodplant.mstone.exception.InvalidLeaveRequestException;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.LeaveApproval;
import com.mstiniofoodplant.mstone.model.LeaveBalance;
import com.mstiniofoodplant.mstone.model.LeaveRequest;
import com.mstiniofoodplant.mstone.model.LeaveType;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.LeaveApprovalRepository;
import com.mstiniofoodplant.mstone.repository.LeaveBalanceRepository;
import com.mstiniofoodplant.mstone.repository.LeaveHistoryRepository;
import com.mstiniofoodplant.mstone.repository.LeaveRequestRepository;
import com.mstiniofoodplant.mstone.repository.LeaveTransactionRepository;
import com.mstiniofoodplant.mstone.repository.LeaveTypeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeaveBalanceAndRequestExceptionTest {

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

    private Employees testEmployee;
    private LeaveType vacationType;

    @BeforeEach
    void setUp() {
        testEmployee = new Employees();
        testEmployee.setId(UUID.randomUUID());
        testEmployee.setFirstName("Juan");
        testEmployee.setLastName("Dela Cruz");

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

    @Test
    void createApplication_FailsWhenDatesAreInvalid() {
        LeaveCreateRequest request = new LeaveCreateRequest();
        request.setLeaveTypeCode("VACATION");
        request.setStartDate(LocalDate.now().plusDays(10));
        request.setEndDate(LocalDate.now().plusDays(8)); // end before start

        assertThrows(InvalidLeaveRequestException.class, () -> {
            leaveService.createApplication(testEmployee, request);
        });
    }

    @Test
    void createApplication_FailsWhenBalanceIsCompletelyUsedUp() {
        LocalDate start = LocalDate.now().plusDays(10);
        LocalDate end = LocalDate.now().plusDays(11);

        LeaveCreateRequest request = new LeaveCreateRequest();
        request.setLeaveTypeCode("VACATION");
        request.setStartDate(start);
        request.setEndDate(end);
        request.setRequestedDays(BigDecimal.valueOf(2.00));

        when(leaveTypeRepository.findByCode("VACATION")).thenReturn(Optional.of(vacationType));
        when(leaveTypeRepository.findByIsActiveTrue()).thenReturn(Collections.singletonList(vacationType));

        // Balance with 0 available days (all 5 entitled days used)
        LeaveBalance zeroBalance = new LeaveBalance();
        zeroBalance.setEmployee(testEmployee);
        zeroBalance.setLeaveType(vacationType);
        zeroBalance.setLeaveYear(start.getYear());
        zeroBalance.setEntitledDays(BigDecimal.valueOf(5.00));
        zeroBalance.setUsedDays(BigDecimal.valueOf(5.00));
        zeroBalance.setReservedDays(BigDecimal.ZERO);
        zeroBalance.setAdjustmentDays(BigDecimal.ZERO);

        when(leaveBalanceRepository.findByEmployeeIdAndLeaveTypeIdAndLeaveYear(
                any(UUID.class), any(UUID.class), anyInt()))
                .thenReturn(Optional.of(zeroBalance));

        InsufficientLeaveBalanceException exception = assertThrows(
                InsufficientLeaveBalanceException.class,
                () -> leaveService.createApplication(testEmployee, request)
        );

        assertTrue(exception.getMessage().contains("used up"));
    }

    @Test
    void createApplication_FailsWhenRequestedDaysExceedAvailableBalance() {
        LocalDate start = LocalDate.now().plusDays(10);
        LocalDate end = LocalDate.now().plusDays(14);

        LeaveCreateRequest request = new LeaveCreateRequest();
        request.setLeaveTypeCode("VACATION");
        request.setStartDate(start);
        request.setEndDate(end);
        request.setRequestedDays(BigDecimal.valueOf(5.00)); // Requests 5 days

        when(leaveTypeRepository.findByCode("VACATION")).thenReturn(Optional.of(vacationType));
        when(leaveTypeRepository.findByIsActiveTrue()).thenReturn(Collections.singletonList(vacationType));

        // Balance with only 2 available days (3 used)
        LeaveBalance lowBalance = new LeaveBalance();
        lowBalance.setEmployee(testEmployee);
        lowBalance.setLeaveType(vacationType);
        lowBalance.setLeaveYear(start.getYear());
        lowBalance.setEntitledDays(BigDecimal.valueOf(5.00));
        lowBalance.setUsedDays(BigDecimal.valueOf(3.00));
        lowBalance.setReservedDays(BigDecimal.ZERO);
        lowBalance.setAdjustmentDays(BigDecimal.ZERO);

        when(leaveBalanceRepository.findByEmployeeIdAndLeaveTypeIdAndLeaveYear(
                any(UUID.class), any(UUID.class), anyInt()))
                .thenReturn(Optional.of(lowBalance));

        InsufficientLeaveBalanceException exception = assertThrows(
                InsufficientLeaveBalanceException.class,
                () -> leaveService.createApplication(testEmployee, request)
        );

        assertTrue(exception.getMessage().contains("Insufficient leave credits"));
    }

    @Test
    void submitApplication_FailsWhenAdvanceNoticeNotMet() {
        UUID requestId = UUID.randomUUID();
        LeaveRequest draftRequest = new LeaveRequest();
        draftRequest.setId(requestId);
        draftRequest.setEmployee(testEmployee);
        draftRequest.setLeaveType(vacationType);
        draftRequest.setStatus("DRAFT");
        // Start date is only 2 days in the future, but vacation requires 7
        draftRequest.setStartDate(LocalDate.now().plusDays(2));
        draftRequest.setEndDate(LocalDate.now().plusDays(3));
        draftRequest.setRequestedDays(BigDecimal.valueOf(2.00));

        when(leaveRequestRepository.findById(requestId)).thenReturn(Optional.of(draftRequest));

        InvalidLeaveRequestException exception = assertThrows(
                InvalidLeaveRequestException.class,
                () -> leaveService.submitApplication(requestId, testEmployee)
        );

        assertTrue(exception.getMessage().contains("advance notice"));
    }

    @Test
    void submitApplication_FailsWhenBalanceBecomesUsedUp() {
        UUID requestId = UUID.randomUUID();
        LeaveRequest draftRequest = new LeaveRequest();
        draftRequest.setId(requestId);
        draftRequest.setEmployee(testEmployee);
        draftRequest.setLeaveType(vacationType);
        draftRequest.setStatus("DRAFT");
        // Valid advance notice: 10 days out
        draftRequest.setStartDate(LocalDate.now().plusDays(10));
        draftRequest.setEndDate(LocalDate.now().plusDays(11));
        draftRequest.setRequestedDays(BigDecimal.valueOf(2.00));

        when(leaveRequestRepository.findById(requestId)).thenReturn(Optional.of(draftRequest));
        when(leaveTypeRepository.findByIsActiveTrue()).thenReturn(Collections.singletonList(vacationType));

        // Balance used up by other approvals in the meantime
        LeaveBalance zeroBalance = new LeaveBalance();
        zeroBalance.setEmployee(testEmployee);
        zeroBalance.setLeaveType(vacationType);
        zeroBalance.setLeaveYear(draftRequest.getStartDate().getYear());
        zeroBalance.setEntitledDays(BigDecimal.valueOf(5.00));
        zeroBalance.setUsedDays(BigDecimal.valueOf(5.00));
        zeroBalance.setReservedDays(BigDecimal.ZERO);
        zeroBalance.setAdjustmentDays(BigDecimal.ZERO);

        when(leaveBalanceRepository.findByEmployeeIdAndLeaveTypeIdAndLeaveYear(
                any(UUID.class), any(UUID.class), anyInt()))
                .thenReturn(Optional.of(zeroBalance));

        InsufficientLeaveBalanceException exception = assertThrows(
                InsufficientLeaveBalanceException.class,
                () -> leaveService.submitApplication(requestId, testEmployee)
        );

        assertTrue(exception.getMessage().contains("used up"));
    }

    @Test
    void cancelApplication_CancelsPendingSupervisorApproval() {
        UUID requestId = UUID.randomUUID();
        LeaveRequest pendingRequest = new LeaveRequest();
        pendingRequest.setId(requestId);
        pendingRequest.setRequestNumber("LR-2026-TEST0001");
        pendingRequest.setEmployee(testEmployee);
        pendingRequest.setLeaveType(vacationType);
        pendingRequest.setStatus("PENDING_SUPERVISOR");
        pendingRequest.setStartDate(LocalDate.now().plusDays(10));
        pendingRequest.setEndDate(LocalDate.now().plusDays(11));
        pendingRequest.setRequestedDays(BigDecimal.valueOf(2.00));

        LeaveApproval supervisorApproval = new LeaveApproval();
        supervisorApproval.setId(UUID.randomUUID());
        supervisorApproval.setLeaveRequest(pendingRequest);
        supervisorApproval.setApprover(testEmployee);
        supervisorApproval.setApprovalStage("SUPERVISOR");
        supervisorApproval.setDecision("PENDING");

        LeaveBalance balance = new LeaveBalance();
        balance.setEmployee(testEmployee);
        balance.setLeaveType(vacationType);
        balance.setLeaveYear(pendingRequest.getStartDate().getYear());
        balance.setEntitledDays(BigDecimal.valueOf(5.00));
        balance.setUsedDays(BigDecimal.ZERO);
        balance.setReservedDays(BigDecimal.valueOf(2.00));
        balance.setAdjustmentDays(BigDecimal.ZERO);

        when(leaveRequestRepository.findById(requestId)).thenReturn(Optional.of(pendingRequest));
        when(leaveBalanceRepository.findByEmployeeIdAndLeaveTypeIdAndLeaveYear(
                any(UUID.class), any(UUID.class), anyInt())).thenReturn(Optional.of(balance));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(inv -> inv.getArgument(0));
        when(leaveRequestRepository.getReferenceById(requestId)).thenReturn(pendingRequest);
        when(leaveApprovalRepository.findByLeaveRequestId(requestId))
                .thenReturn(Collections.singletonList(supervisorApproval));

        leaveService.cancelApplication(requestId, testEmployee, "Plans changed");

        assertEquals("CANCELLED", pendingRequest.getStatus());
        assertEquals("CANCELLED", supervisorApproval.getDecision());
        assertEquals("Plans changed", supervisorApproval.getRemarks());
        assertNotNull(supervisorApproval.getDecidedAt());
        verify(leaveApprovalRepository).save(supervisorApproval);
    }

    @Test
    void getPendingApprovals_ExcludesCancelledLeaveRequests() {
        LeaveRequest cancelledRequest = new LeaveRequest();
        cancelledRequest.setId(UUID.randomUUID());
        cancelledRequest.setRequestNumber("LR-2026-CANCEL01");
        cancelledRequest.setEmployee(testEmployee);
        cancelledRequest.setLeaveType(vacationType);
        cancelledRequest.setStatus("CANCELLED");

        LeaveApproval staleApproval = new LeaveApproval();
        staleApproval.setId(UUID.randomUUID());
        staleApproval.setLeaveRequest(cancelledRequest);
        staleApproval.setApprover(testEmployee);
        staleApproval.setApprovalStage("SUPERVISOR");
        staleApproval.setDecision("PENDING");

        LeaveRequest activeRequest = new LeaveRequest();
        activeRequest.setId(UUID.randomUUID());
        activeRequest.setRequestNumber("LR-2026-ACTIVE01");
        activeRequest.setEmployee(testEmployee);
        activeRequest.setLeaveType(vacationType);
        activeRequest.setStatus("PENDING_SUPERVISOR");

        LeaveApproval activeApproval = new LeaveApproval();
        activeApproval.setId(UUID.randomUUID());
        activeApproval.setLeaveRequest(activeRequest);
        activeApproval.setApprover(testEmployee);
        activeApproval.setApprovalStage("SUPERVISOR");
        activeApproval.setDecision("PENDING");

        when(leaveApprovalRepository.findByDecision("PENDING"))
                .thenReturn(List.of(staleApproval, activeApproval));

        List<LeaveApprovalResponse> result = leaveService.getPendingApprovals(null, null);

        assertEquals(1, result.size());
        assertEquals("LR-2026-ACTIVE01", result.get(0).getRequestNumber());
    }

    @Test
    void approveApplication_FailsWhenLeaveRequestIsCancelled() {
        UUID approvalId = UUID.randomUUID();
        LeaveRequest cancelledRequest = new LeaveRequest();
        cancelledRequest.setId(UUID.randomUUID());
        cancelledRequest.setEmployee(testEmployee);
        cancelledRequest.setLeaveType(vacationType);
        cancelledRequest.setStatus("CANCELLED");

        LeaveApproval staleApproval = new LeaveApproval();
        staleApproval.setId(approvalId);
        staleApproval.setLeaveRequest(cancelledRequest);
        staleApproval.setApprover(testEmployee);
        staleApproval.setApprovalStage("SUPERVISOR");
        staleApproval.setDecision("PENDING");

        when(leaveApprovalRepository.findById(approvalId)).thenReturn(Optional.of(staleApproval));

        InvalidLeaveRequestException exception = assertThrows(
                InvalidLeaveRequestException.class,
                () -> leaveService.approveApplication(approvalId, testEmployee, "Approved")
        );

        assertTrue(exception.getMessage().toLowerCase().contains("cancelled"));
    }
}
