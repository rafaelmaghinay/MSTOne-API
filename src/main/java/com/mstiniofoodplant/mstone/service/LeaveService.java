package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.leave.LeaveApprovalResponse;
import com.mstiniofoodplant.mstone.dto.leave.LeaveBalanceResponse;
import com.mstiniofoodplant.mstone.dto.leave.LeaveCalendarItem;
import com.mstiniofoodplant.mstone.dto.leave.LeaveCreateRequest;
import com.mstiniofoodplant.mstone.dto.leave.LeaveHistoryResponse;
import com.mstiniofoodplant.mstone.dto.leave.LeaveRequestDetailResponse;
import com.mstiniofoodplant.mstone.dto.leave.LeaveRequestResponse;
import com.mstiniofoodplant.mstone.dto.leave.LeaveTypeResponse;
import com.mstiniofoodplant.mstone.exception.InsufficientLeaveBalanceException;
import com.mstiniofoodplant.mstone.exception.InvalidLeaveRequestException;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.LeaveApproval;
import com.mstiniofoodplant.mstone.model.LeaveBalance;
import com.mstiniofoodplant.mstone.model.LeaveHistory;
import com.mstiniofoodplant.mstone.model.LeaveRequest;
import com.mstiniofoodplant.mstone.model.LeaveTransaction;
import com.mstiniofoodplant.mstone.model.LeaveType;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.LeaveApprovalRepository;
import com.mstiniofoodplant.mstone.repository.LeaveBalanceRepository;
import com.mstiniofoodplant.mstone.repository.LeaveHistoryRepository;
import com.mstiniofoodplant.mstone.repository.LeaveRequestRepository;
import com.mstiniofoodplant.mstone.repository.LeaveTransactionRepository;
import com.mstiniofoodplant.mstone.repository.LeaveTypeRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class LeaveService {

    private final LeaveTypeRepository leaveTypeRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveApprovalRepository leaveApprovalRepository;
    private final LeaveTransactionRepository leaveTransactionRepository;
    private final LeaveHistoryRepository leaveHistoryRepository;
    private final EmployeesRepository employeesRepository;

    public LeaveService(
            LeaveTypeRepository leaveTypeRepository,
            LeaveBalanceRepository leaveBalanceRepository,
            LeaveRequestRepository leaveRequestRepository,
            LeaveApprovalRepository leaveApprovalRepository,
            LeaveTransactionRepository leaveTransactionRepository,
            LeaveHistoryRepository leaveHistoryRepository,
            EmployeesRepository employeesRepository) {
        this.leaveTypeRepository = leaveTypeRepository;
        this.leaveBalanceRepository = leaveBalanceRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.leaveApprovalRepository = leaveApprovalRepository;
        this.leaveTransactionRepository = leaveTransactionRepository;
        this.leaveHistoryRepository = leaveHistoryRepository;
        this.employeesRepository = employeesRepository;
    }

    /**
     * 1. List available leave types
     */
    @Transactional(readOnly = true)
    public List<LeaveTypeResponse> getAvailableLeaveTypes() {
        return leaveTypeRepository.findByIsActiveTrue().stream()
                .map(this::toLeaveTypeResponse)
                .collect(Collectors.toList());
    }

    /**
     * 2. View my leave balances
     */
    @Transactional
    public List<LeaveBalanceResponse> getMyBalances(Employees employee, Integer year) {
        int targetYear = year != null ? year : LocalDate.now().getYear();
        initializeEmployeeBalances(employee, targetYear);
        return leaveBalanceRepository.findByEmployeeIdAndLeaveYear(employee.getId(), targetYear).stream()
                .map(this::toLeaveBalanceResponse)
                .collect(Collectors.toList());
    }

    /**
     * Resolve an employee by ID for proxy leave applications or balance checks.
     */
    @Transactional(readOnly = true)
    public Employees resolveEmployeeById(UUID employeeId) {
        if (employeeId == null) {
            throw new InvalidLeaveRequestException("Employee ID is required");
        }
        return employeesRepository.findById(employeeId)
                .orElseThrow(() -> new InvalidLeaveRequestException("Employee not found with id: " + employeeId));
    }

    /**
     * View leave balances for a specific employee ID (used by supervisors applying on behalf of an employee).
     */
    @Transactional
    public List<LeaveBalanceResponse> getBalancesByEmployeeId(UUID employeeId, Integer year) {
        Employees targetEmployee = resolveEmployeeById(employeeId);
        return getMyBalances(targetEmployee, year);
    }

    /**
     * 3. View my applications
     */
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getMyRequests(Employees employee) {
        return leaveRequestRepository.findByEmployeeIdOrderByCreatedAtDesc(employee.getId()).stream()
                .map(this::toLeaveRequestResponse)
                .collect(Collectors.toList());
    }

    /**
     * View leave applications for a specific employee ID.
     */
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getRequestsByEmployeeId(UUID employeeId) {
        resolveEmployeeById(employeeId);
        return leaveRequestRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId).stream()
                .map(this::toLeaveRequestResponse)
                .collect(Collectors.toList());
    }

    /**
     * View leave applications filed by the given actor on behalf of other employees.
     */
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getRequestsFiledOnBehalfBy(Employees actor) {
        return leaveRequestRepository.findByFiledByIdOrderByCreatedAtDesc(actor.getId()).stream()
                .filter(r -> r.getEmployee() != null && !actor.getId().equals(r.getEmployee().getId()))
                .map(this::toLeaveRequestResponse)
                .collect(Collectors.toList());
    }

    /**
     * View caller's own applications plus applications they filed on behalf of other employees.
     */
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getMyAndFiledRequests(Employees actor) {
        return leaveRequestRepository.findByEmployeeIdOrFiledByIdOrderByCreatedAtDesc(actor.getId()).stream()
                .map(this::toLeaveRequestResponse)
                .collect(Collectors.toList());
    }

    /**
     * View all leave applications with optional filters (for Supervisors, Production Supervisors, HR, Management).
     */
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getAllRequests(UUID employeeId, String status) {
        List<LeaveRequest> requests = employeeId != null
                ? leaveRequestRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId)
                : leaveRequestRepository.findAllByOrderByCreatedAtDesc();

        if (status != null && !status.trim().isEmpty()) {
            String normalizedStatus = status.trim().toUpperCase();
            requests = requests.stream()
                    .filter(r -> r.getStatus() != null && normalizedStatus.equals(r.getStatus().toUpperCase()))
                    .collect(Collectors.toList());
        }

        return requests.stream()
                .map(this::toLeaveRequestResponse)
                .collect(Collectors.toList());
    }

    /**
     * 4. Create application (Draft) - self application
     */
    @Transactional
    public LeaveRequestResponse createApplication(Employees employee, LeaveCreateRequest request) {
        return createApplication(employee, employee, request);
    }

    /**
     * 4b. Create application (Draft) - supports filing on behalf of another employee.
     * Target employee's leave balance is validated; actor is recorded as filedBy and in LeaveHistory.
     */
    @Transactional
    public LeaveRequestResponse createApplication(Employees targetEmployee, Employees actor, LeaveCreateRequest request) {
        if (targetEmployee == null) {
            throw new InvalidLeaveRequestException("Target employee is required");
        }
        Employees actingEmployee = actor != null ? actor : targetEmployee;

        if (request.getStartDate() == null || request.getEndDate() == null) {
            throw new InvalidLeaveRequestException("Start date and end date are required");
        }
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new InvalidLeaveRequestException("End date cannot be earlier than start date");
        }

        LeaveType leaveType = resolveLeaveType(request.getLeaveTypeId(), request.getLeaveTypeCode());
        if (Boolean.FALSE.equals(leaveType.getIsActive())) {
            throw new InvalidLeaveRequestException("Leave type " + leaveType.getName() + " is currently inactive");
        }

        BigDecimal days = request.getRequestedDays();
        if (days == null || days.compareTo(BigDecimal.ZERO) <= 0) {
            long count = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;
            days = BigDecimal.valueOf(count);
        }

        // Validate balance for paid leave against targetEmployee: fail immediately if balance is used up or insufficient
        if (Boolean.TRUE.equals(leaveType.getIsPaid())) {
            int year = request.getStartDate().getYear();
            initializeEmployeeBalances(targetEmployee, year);
            LeaveBalance balance = leaveBalanceRepository.findByEmployeeIdAndLeaveTypeIdAndLeaveYear(
                            targetEmployee.getId(), leaveType.getId(), year)
                    .orElseThrow(() -> new InvalidLeaveRequestException("Leave balance not configured for " + leaveType.getName()));

            if (balance.getAvailableDays().compareTo(BigDecimal.ZERO) <= 0) {
                throw new InsufficientLeaveBalanceException("Leave balance is completely used up for " +
                        leaveType.getName() + " in year " + year + ". Available: 0");
            }
            if (balance.getAvailableDays().compareTo(days) < 0) {
                throw new InsufficientLeaveBalanceException("Insufficient leave credits for " +
                        leaveType.getName() + ". Available: " + balance.getAvailableDays() + ", Requested: " + days);
            }
        }

        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setRequestNumber(generateRequestNumber());
        leaveRequest.setEmployee(targetEmployee);
        leaveRequest.setFiledBy(actingEmployee);
        leaveRequest.setLeaveType(leaveType);
        leaveRequest.setStartDate(request.getStartDate());
        leaveRequest.setEndDate(request.getEndDate());
        leaveRequest.setRequestedDays(days);
        leaveRequest.setReason(request.getReason() != null ? request.getReason().trim() : "");
        leaveRequest.setStatus("DRAFT");
        leaveRequest = leaveRequestRepository.save(leaveRequest);

        boolean isProxy = !actingEmployee.getId().equals(targetEmployee.getId());
        String remarks = isProxy
                ? "Application created in draft status by " + formatEmployeeName(actingEmployee) + " on behalf of " + formatEmployeeName(targetEmployee)
                : "Application created in draft status";

        recordHistory(leaveRequest.getId(), actingEmployee.getId(), "CREATED", null, "DRAFT", remarks);

        return toLeaveRequestResponse(leaveRequest);
    }

    /**
     * 5. Submit application (self)
     */
    @Transactional
    public LeaveRequestResponse submitApplication(UUID requestId, Employees employee) {
        return submitApplication(requestId, employee, false);
    }

    /**
     * 5b. Submit application (supports proxy submission by authorized supervisors/HR/management).
     */
    @Transactional
    public LeaveRequestResponse submitApplication(UUID requestId, Employees actor, boolean allowProxy) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(requestId)
                .orElseThrow(() -> new InvalidLeaveRequestException("Leave request not found"));

        Employees applicant = leaveRequest.getEmployee();
        boolean isOwner = applicant.getId().equals(actor.getId());
        if (!isOwner && !allowProxy) {
            throw new AccessDeniedException("You are not authorized to submit this application");
        }

        if (!"DRAFT".equalsIgnoreCase(leaveRequest.getStatus())) {
            throw new InvalidLeaveRequestException("Only draft applications can be submitted. Current status: " + leaveRequest.getStatus());
        }

        LeaveType leaveType = leaveRequest.getLeaveType();

        // 1. Advance notice policy validation
        if (Boolean.TRUE.equals(leaveType.getRequiresAdvanceNotice()) && leaveType.getAdvanceNoticeDays() != null && leaveType.getAdvanceNoticeDays() > 0) {
            LocalDate minStartDate = LocalDate.now().plusDays(leaveType.getAdvanceNoticeDays());
            if (leaveRequest.getStartDate().isBefore(minStartDate)) {
                throw new InvalidLeaveRequestException(leaveType.getName() + " requires at least " +
                        leaveType.getAdvanceNoticeDays() + " calendar days advance notice.");
            }
        }

        // 2. Leave credit reservation (if paid leave) on applicant's balance
        if (Boolean.TRUE.equals(leaveType.getIsPaid())) {
            int year = leaveRequest.getStartDate().getYear();
            initializeEmployeeBalances(applicant, year);
            LeaveBalance balance = leaveBalanceRepository.findByEmployeeIdAndLeaveTypeIdAndLeaveYear(
                            applicant.getId(), leaveType.getId(), year)
                    .orElseThrow(() -> new InvalidLeaveRequestException("Leave balance not configured for " + leaveType.getName()));

            if (balance.getAvailableDays().compareTo(BigDecimal.ZERO) <= 0) {
                throw new InsufficientLeaveBalanceException("Leave balance is completely used up for " +
                        leaveType.getName() + " in year " + year + ". Available: 0");
            }

            if (balance.getAvailableDays().compareTo(leaveRequest.getRequestedDays()) < 0) {
                throw new InsufficientLeaveBalanceException("Insufficient leave credits. Available: " +
                        balance.getAvailableDays() + ", Requested: " + leaveRequest.getRequestedDays());
            }

            // Reserve credits on applicant's balance
            balance.setReservedDays(balance.getReservedDays().add(leaveRequest.getRequestedDays()));
            leaveBalanceRepository.save(balance);
        }

        leaveRequest.setStatus("PENDING_SUPERVISOR");
        leaveRequest.setSubmittedAt(LocalDateTime.now());
        leaveRequest = leaveRequestRepository.save(leaveRequest);

        // Create first approval stage record
        LeaveApproval approval = new LeaveApproval();
        approval.setLeaveRequest(leaveRequest);
        approval.setApprover(applicant); // initial placeholder until claimed by supervisor
        approval.setApprovalStage("SUPERVISOR");
        approval.setDecision("PENDING");
        leaveApprovalRepository.save(approval);

        String remarks = isOwner
                ? "Submitted application for supervisor review and reserved " + leaveRequest.getRequestedDays() + " days."
                : "Submitted by " + formatEmployeeName(actor) + " on behalf of " + formatEmployeeName(applicant)
                        + " for supervisor review and reserved " + leaveRequest.getRequestedDays() + " days.";

        recordHistory(leaveRequest.getId(), actor.getId(), "SUBMITTED", "DRAFT", "PENDING_SUPERVISOR", remarks);

        return toLeaveRequestResponse(leaveRequest);
    }

    /**
     * 6. Request cancellation (self)
     */
    @Transactional
    public LeaveRequestResponse cancelApplication(UUID requestId, Employees employee, String reason) {
        return cancelApplication(requestId, employee, reason, false);
    }

    /**
     * 6b. Request cancellation (supports proxy cancellation by authorized supervisors/HR/management).
     */
    @Transactional
    public LeaveRequestResponse cancelApplication(UUID requestId, Employees actor, String reason, boolean allowProxy) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(requestId)
                .orElseThrow(() -> new InvalidLeaveRequestException("Leave request not found"));

        Employees applicant = leaveRequest.getEmployee();
        boolean isOwner = applicant.getId().equals(actor.getId());
        if (!isOwner && !allowProxy) {
            throw new AccessDeniedException("You are not authorized to cancel this application");
        }

        String oldStatus = leaveRequest.getStatus();
        if ("CANCELLED".equalsIgnoreCase(oldStatus) || "REJECTED".equalsIgnoreCase(oldStatus)) {
            throw new InvalidLeaveRequestException("Cannot cancel an application that is already " + oldStatus);
        }

        int year = leaveRequest.getStartDate().getYear();
        LeaveType leaveType = leaveRequest.getLeaveType();

        // Release reserved days / reverse consumed days on applicant's balance
        if (Boolean.TRUE.equals(leaveType.getIsPaid())) {
            Optional<LeaveBalance> balanceOpt = leaveBalanceRepository.findByEmployeeIdAndLeaveTypeIdAndLeaveYear(
                    applicant.getId(), leaveType.getId(), year);

            if (balanceOpt.isPresent()) {
                LeaveBalance balance = balanceOpt.get();
                if (oldStatus.startsWith("PENDING")) {
                    BigDecimal updatedReserved = balance.getReservedDays().subtract(leaveRequest.getRequestedDays());
                    balance.setReservedDays(updatedReserved.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : updatedReserved);
                    leaveBalanceRepository.save(balance);
                } else if ("APPROVED".equalsIgnoreCase(oldStatus)) {
                    // Reverse consumed days
                    BigDecimal updatedUsed = balance.getUsedDays().subtract(leaveRequest.getRequestedDays());
                    balance.setUsedDays(updatedUsed.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : updatedUsed);
                    leaveBalanceRepository.save(balance);

                    LeaveTransaction tx = new LeaveTransaction();
                    tx.setEmployee(applicant);
                    tx.setLeaveType(leaveType);
                    tx.setLeaveRequest(leaveRequest);
                    tx.setTransactionType("REVERSAL");
                    tx.setDays(leaveRequest.getRequestedDays());
                    tx.setRemarks("Reversal for cancelled approved application " + leaveRequest.getRequestNumber());
                    tx.setCreatedBy(actor.getId());
                    leaveTransactionRepository.save(tx);
                }
            }
        }

        String defaultReason = isOwner
                ? "Cancelled by applicant"
                : "Cancelled by " + formatEmployeeName(actor) + " on behalf of " + formatEmployeeName(applicant);
        String resolvedReason = (reason != null && !reason.trim().isEmpty()) ? reason.trim() : defaultReason;

        leaveRequest.setStatus("CANCELLED");
        leaveRequest.setCancelledAt(LocalDateTime.now());
        leaveRequest.setCancellationReason(resolvedReason);
        leaveRequest = leaveRequestRepository.save(leaveRequest);

        // Close any pending approval rows so the cancelled request is removed from approval queues
        List<LeaveApproval> existingApprovals = leaveApprovalRepository.findByLeaveRequestId(leaveRequest.getId());
        for (LeaveApproval approval : existingApprovals) {
            if ("PENDING".equalsIgnoreCase(approval.getDecision())) {
                approval.setDecision("CANCELLED");
                approval.setDecidedAt(LocalDateTime.now());
                approval.setRemarks(leaveRequest.getCancellationReason());
                leaveApprovalRepository.save(approval);
            }
        }

        recordHistory(leaveRequest.getId(), actor.getId(), "CANCELLED", oldStatus, "CANCELLED",
                leaveRequest.getCancellationReason());

        return toLeaveRequestResponse(leaveRequest);
    }

    /**
     * 7. View pending approvals
     */
    @Transactional(readOnly = true)
    public List<LeaveApprovalResponse> getPendingApprovals(String stage, UUID approverId) {
        List<LeaveApproval> approvals;
        if (stage != null && !stage.trim().isEmpty()) {
            approvals = leaveApprovalRepository.findByDecisionAndApprovalStage("PENDING", stage.trim().toUpperCase());
        } else {
            approvals = leaveApprovalRepository.findByDecision("PENDING");
        }

        // Exclude approvals whose parent leave request is no longer pending (e.g. cancelled)
        approvals = approvals.stream()
                .filter(a -> a.getLeaveRequest() != null
                        && a.getLeaveRequest().getStatus() != null
                        && a.getLeaveRequest().getStatus().toUpperCase().startsWith("PENDING"))
                .collect(Collectors.toList());

        if (approverId != null) {
            approvals = approvals.stream()
                    .filter(a -> a.getApprover() != null && approverId.equals(a.getApprover().getId()))
                    .collect(Collectors.toList());
        }

        return approvals.stream()
                .map(this::toLeaveApprovalResponse)
                .collect(Collectors.toList());
    }

    /**
     * 8. Approve
     */
    @Transactional
    public LeaveRequestResponse approveApplication(UUID approvalIdOrRequestId, Employees approver, String remarks) {
        LeaveApproval approval = resolveApproval(approvalIdOrRequestId);
        if (!"PENDING".equalsIgnoreCase(approval.getDecision())) {
            throw new InvalidLeaveRequestException("This approval is already marked as " + approval.getDecision());
        }

        LeaveRequest leaveRequest = approval.getLeaveRequest();
        if (leaveRequest != null && "CANCELLED".equalsIgnoreCase(leaveRequest.getStatus())) {
            throw new InvalidLeaveRequestException("Cannot approve a leave application that has been cancelled by the applicant");
        }

        approval.setDecision("APPROVED");
        approval.setApprover(approver);
        approval.setDecidedAt(LocalDateTime.now());
        approval.setRemarks(remarks != null ? remarks.trim() : "");
        leaveApprovalRepository.save(approval);

        String currentStage = approval.getApprovalStage();

        if ("SUPERVISOR".equalsIgnoreCase(currentStage)) {
            leaveRequest.setStatus("PENDING_HR");
            leaveRequestRepository.save(leaveRequest);

            LeaveApproval nextApproval = new LeaveApproval();
            nextApproval.setLeaveRequest(leaveRequest);
            nextApproval.setApprover(approver);
            nextApproval.setApprovalStage("HR");
            nextApproval.setDecision("PENDING");
            leaveApprovalRepository.save(nextApproval);

            recordHistory(leaveRequest.getId(), approver.getId(), "SUPERVISOR_APPROVED", "PENDING_SUPERVISOR",
                    "PENDING_HR", remarks);

        } else if ("HR".equalsIgnoreCase(currentStage)) {
            leaveRequest.setStatus("PENDING_MANAGEMENT");
            leaveRequestRepository.save(leaveRequest);

            LeaveApproval nextApproval = new LeaveApproval();
            nextApproval.setLeaveRequest(leaveRequest);
            nextApproval.setApprover(approver);
            nextApproval.setApprovalStage("MANAGEMENT");
            nextApproval.setDecision("PENDING");
            leaveApprovalRepository.save(nextApproval);

            recordHistory(leaveRequest.getId(), approver.getId(), "HR_VERIFIED", "PENDING_HR",
                    "PENDING_MANAGEMENT", remarks);

        } else {
            // Final Approval (MANAGEMENT)
            leaveRequest.setStatus("APPROVED");
            leaveRequest.setReviewedBy(approver);
            leaveRequest.setReviewedAt(LocalDateTime.now());
            leaveRequestRepository.save(leaveRequest);

            LeaveType leaveType = leaveRequest.getLeaveType();
            if (Boolean.TRUE.equals(leaveType.getIsPaid())) {
                int year = leaveRequest.getStartDate().getYear();
                LeaveBalance balance = leaveBalanceRepository.findByEmployeeIdAndLeaveTypeIdAndLeaveYear(
                                leaveRequest.getEmployee().getId(), leaveType.getId(), year)
                        .orElse(null);

                if (balance != null) {
                    BigDecimal updatedReserved = balance.getReservedDays().subtract(leaveRequest.getRequestedDays());
                    balance.setReservedDays(updatedReserved.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : updatedReserved);
                    balance.setUsedDays(balance.getUsedDays().add(leaveRequest.getRequestedDays()));
                    leaveBalanceRepository.save(balance);

                    LeaveTransaction tx = new LeaveTransaction();
                    tx.setEmployee(leaveRequest.getEmployee());
                    tx.setLeaveType(leaveType);
                    tx.setLeaveRequest(leaveRequest);
                    tx.setTransactionType("DEDUCTION");
                    tx.setDays(leaveRequest.getRequestedDays().negate());
                    tx.setRemarks("Deduction for approved leave application " + leaveRequest.getRequestNumber());
                    tx.setCreatedBy(approver.getId());
                    leaveTransactionRepository.save(tx);
                }
            }

            recordHistory(leaveRequest.getId(), approver.getId(), "FINAL_APPROVED", "PENDING_MANAGEMENT",
                    "APPROVED", remarks);
        }

        return toLeaveRequestResponse(leaveRequest);
    }

    /**
     * 9. Reject
     */
    @Transactional
    public LeaveRequestResponse rejectApplication(UUID approvalIdOrRequestId, Employees approver, String remarks) {
        LeaveApproval approval = resolveApproval(approvalIdOrRequestId);
        if (!"PENDING".equalsIgnoreCase(approval.getDecision())) {
            throw new InvalidLeaveRequestException("This approval is already marked as " + approval.getDecision());
        }

        LeaveRequest leaveRequest = approval.getLeaveRequest();
        if (leaveRequest != null && "CANCELLED".equalsIgnoreCase(leaveRequest.getStatus())) {
            throw new InvalidLeaveRequestException("Cannot reject a leave application that has been cancelled by the applicant");
        }

        approval.setDecision("REJECTED");
        approval.setApprover(approver);
        approval.setDecidedAt(LocalDateTime.now());
        approval.setRemarks(remarks != null ? remarks.trim() : "");
        leaveApprovalRepository.save(approval);

        String oldStatus = leaveRequest.getStatus();

        // Release reserved credits
        LeaveType leaveType = leaveRequest.getLeaveType();
        if (Boolean.TRUE.equals(leaveType.getIsPaid())) {
            int year = leaveRequest.getStartDate().getYear();
            leaveBalanceRepository.findByEmployeeIdAndLeaveTypeIdAndLeaveYear(
                    leaveRequest.getEmployee().getId(), leaveType.getId(), year).ifPresent(balance -> {
                BigDecimal updatedReserved = balance.getReservedDays().subtract(leaveRequest.getRequestedDays());
                balance.setReservedDays(updatedReserved.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : updatedReserved);
                leaveBalanceRepository.save(balance);
            });
        }

        leaveRequest.setStatus("REJECTED");
        leaveRequest.setReviewedBy(approver);
        leaveRequest.setReviewedAt(LocalDateTime.now());
        leaveRequestRepository.save(leaveRequest);

        recordHistory(leaveRequest.getId(), approver.getId(), "REJECTED", oldStatus, "REJECTED",
                remarks != null ? remarks : "Application rejected at " + approval.getApprovalStage() + " stage.");

        return toLeaveRequestResponse(leaveRequest);
    }

    /**
     * 10. View application details
     */
    @Transactional(readOnly = true)
    public LeaveRequestDetailResponse getRequestDetails(UUID requestId) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(requestId)
                .orElseThrow(() -> new InvalidLeaveRequestException("Leave request not found"));

        List<LeaveApprovalResponse> approvals = leaveApprovalRepository.findByLeaveRequestIdOrderByCreatedAtAsc(requestId)
                .stream()
                .map(this::toLeaveApprovalResponse)
                .collect(Collectors.toList());

        List<LeaveHistoryResponse> history = leaveHistoryRepository.findByLeaveRequestIdOrderByCreatedAtAsc(requestId)
                .stream()
                .map(this::toLeaveHistoryResponse)
                .collect(Collectors.toList());

        return LeaveRequestDetailResponse.builder()
                .request(toLeaveRequestResponse(leaveRequest))
                .approvals(approvals)
                .history(history)
                .build();
    }

    /**
     * 11. View approved leave calendar
     */
    @Transactional(readOnly = true)
    public List<LeaveCalendarItem> getApprovedCalendar(LocalDate startDate, LocalDate endDate, UUID departmentId) {
        LocalDate start = startDate != null ? startDate : LocalDate.now().withDayOfMonth(1);
        LocalDate end = endDate != null ? endDate : LocalDate.now().plusMonths(3);

        List<LeaveRequest> requests = leaveRequestRepository.findCalendarLeaves("APPROVED", start, end);

        if (departmentId != null) {
            requests = requests.stream()
                    .filter(r -> r.getEmployee() != null && r.getEmployee().getDepartment() != null
                            && departmentId.equals(r.getEmployee().getDepartment().getId()))
                    .collect(Collectors.toList());
        }

        return requests.stream()
                .map(this::toLeaveCalendarItem)
                .collect(Collectors.toList());
    }

    /**
     * 12. HR balance management
     */
    @Transactional
    public List<LeaveBalanceResponse> getAdminBalances(Integer year, UUID employeeId, UUID leaveTypeId) {
        int targetYear = year != null ? year : LocalDate.now().getYear();

        if (employeeId != null && leaveTypeId != null) {
            return leaveBalanceRepository.findByEmployeeIdAndLeaveTypeIdAndLeaveYear(employeeId, leaveTypeId, targetYear)
                    .map(this::toLeaveBalanceResponse)
                    .map(List::of)
                    .orElseGet(List::of);
        }

        if (employeeId != null) {
            Employees employee = employeesRepository.findById(employeeId)
                    .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
            initializeEmployeeBalances(employee, targetYear);
            return leaveBalanceRepository.findByEmployeeIdAndLeaveYear(employeeId, targetYear).stream()
                    .map(this::toLeaveBalanceResponse)
                    .collect(Collectors.toList());
        }

        if (leaveTypeId != null) {
            return leaveBalanceRepository.findByLeaveTypeIdAndLeaveYear(leaveTypeId, targetYear).stream()
                    .map(this::toLeaveBalanceResponse)
                    .collect(Collectors.toList());
        }

        List<LeaveBalance> balances = leaveBalanceRepository.findByLeaveYear(targetYear);
        if (balances.isEmpty()) {
            // Auto-initialize for all active employees if empty
            for (Employees emp : employeesRepository.findAll()) {
                initializeEmployeeBalances(emp, targetYear);
            }
            balances = leaveBalanceRepository.findByLeaveYear(targetYear);
        }

        return balances.stream()
                .map(this::toLeaveBalanceResponse)
                .collect(Collectors.toList());
    }

    private void initializeEmployeeBalances(Employees employee, int year) {
        List<LeaveType> activeTypes = leaveTypeRepository.findByIsActiveTrue();
        for (LeaveType type : activeTypes) {
            if (!leaveBalanceRepository.findByEmployeeIdAndLeaveTypeIdAndLeaveYear(employee.getId(), type.getId(), year).isPresent()) {
                LeaveBalance balance = new LeaveBalance();
                balance.setEmployee(employee);
                balance.setLeaveType(type);
                balance.setLeaveYear(year);
                balance.setEntitledDays(type.getDefaultEntitlement() != null ? type.getDefaultEntitlement() : BigDecimal.ZERO);
                balance.setUsedDays(BigDecimal.ZERO);
                balance.setReservedDays(BigDecimal.ZERO);
                balance.setAdjustmentDays(BigDecimal.ZERO);
                leaveBalanceRepository.save(balance);
            }
        }
    }

    private LeaveType resolveLeaveType(UUID typeId, String typeCode) {
        if (typeId != null) {
            return leaveTypeRepository.findById(typeId)
                    .orElseThrow(() -> new InvalidLeaveRequestException("Leave type not found with id: " + typeId));
        }
        if (typeCode != null && !typeCode.trim().isEmpty()) {
            return leaveTypeRepository.findByCode(typeCode.trim().toUpperCase())
                    .orElseThrow(() -> new InvalidLeaveRequestException("Leave type not found with code: " + typeCode));
        }
        throw new InvalidLeaveRequestException("Leave type id or code is required");
    }

    private LeaveApproval resolveApproval(UUID approvalIdOrRequestId) {
        Optional<LeaveApproval> approvalOpt = leaveApprovalRepository.findById(approvalIdOrRequestId);
        if (approvalOpt.isPresent()) {
            return approvalOpt.get();
        }

        return leaveApprovalRepository.findByLeaveRequestIdAndDecision(approvalIdOrRequestId, "PENDING")
                .orElseThrow(() -> new InvalidLeaveRequestException("No pending approval found for identifier: " + approvalIdOrRequestId));
    }

    private String generateRequestNumber() {
        return "LR-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private void recordHistory(UUID requestId, UUID performedBy, String action, String oldStatus, String newStatus, String remarks) {
        LeaveRequest requestRef = leaveRequestRepository.getReferenceById(requestId);
        LeaveHistory history = new LeaveHistory();
        history.setLeaveRequest(requestRef);
        history.setPerformedBy(performedBy);
        history.setAction(action);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setRemarks(remarks);
        leaveHistoryRepository.save(history);
    }

    private LeaveTypeResponse toLeaveTypeResponse(LeaveType type) {
        return LeaveTypeResponse.builder()
                .id(type.getId())
                .code(type.getCode())
                .name(type.getName())
                .description(type.getDescription())
                .defaultEntitlement(type.getDefaultEntitlement())
                .requiresAdvanceNotice(type.getRequiresAdvanceNotice())
                .advanceNoticeDays(type.getAdvanceNoticeDays())
                .requiresDocument(type.getRequiresDocument())
                .isPaid(type.getIsPaid())
                .isActive(type.getIsActive())
                .build();
    }

    private LeaveBalanceResponse toLeaveBalanceResponse(LeaveBalance balance) {
        String empName = balance.getEmployee() != null
                ? balance.getEmployee().getFirstName() + " " + balance.getEmployee().getLastName()
                : "";
        String deptName = balance.getEmployee() != null ? balance.getEmployee().getDeptName() : "";
        String empNum = balance.getEmployee() != null ? balance.getEmployee().getEmployeeNumber() : "";

        return LeaveBalanceResponse.builder()
                .id(balance.getId())
                .employeeId(balance.getEmployeeId())
                .employeeName(empName)
                .employeeNumber(empNum)
                .departmentName(deptName)
                .leaveTypeId(balance.getLeaveTypeId())
                .leaveTypeCode(balance.getLeaveType() != null ? balance.getLeaveType().getCode() : "")
                .leaveTypeName(balance.getLeaveType() != null ? balance.getLeaveType().getName() : "")
                .leaveYear(balance.getLeaveYear())
                .entitledDays(balance.getEntitledDays())
                .usedDays(balance.getUsedDays())
                .reservedDays(balance.getReservedDays())
                .adjustmentDays(balance.getAdjustmentDays())
                .availableDays(balance.getAvailableDays())
                .build();
    }

    private String formatEmployeeName(Employees employee) {
        if (employee == null) {
            return "";
        }
        String first = employee.getFirstName() != null ? employee.getFirstName().trim() : "";
        String last = employee.getLastName() != null ? employee.getLastName().trim() : "";
        return (first + " " + last).trim();
    }

    private LeaveRequestResponse toLeaveRequestResponse(LeaveRequest req) {
        String empName = formatEmployeeName(req.getEmployee());
        String deptName = req.getEmployee() != null ? req.getEmployee().getDeptName() : "";
        String empNum = req.getEmployee() != null ? req.getEmployee().getEmployeeNumber() : "";
        UUID filedById = req.getFiledById();
        String filedByName = req.getFiledBy() != null ? formatEmployeeName(req.getFiledBy()) : null;
        boolean filedOnBehalf = filedById != null
                && req.getEmployeeId() != null
                && !filedById.equals(req.getEmployeeId());

        return LeaveRequestResponse.builder()
                .id(req.getId())
                .requestNumber(req.getRequestNumber())
                .employeeId(req.getEmployeeId())
                .employeeName(empName)
                .employeeNumber(empNum)
                .departmentName(deptName)
                .leaveTypeId(req.getLeaveTypeId())
                .leaveTypeCode(req.getLeaveType() != null ? req.getLeaveType().getCode() : "")
                .leaveTypeName(req.getLeaveType() != null ? req.getLeaveType().getName() : "")
                .startDate(req.getStartDate())
                .endDate(req.getEndDate())
                .requestedDays(req.getRequestedDays())
                .reason(req.getReason())
                .status(req.getStatus())
                .submittedAt(req.getSubmittedAt())
                .cancelledAt(req.getCancelledAt())
                .cancellationReason(req.getCancellationReason())
                .filedById(filedById)
                .filedByName(filedByName)
                .filedOnBehalf(filedOnBehalf)
                .createdAt(req.getCreatedAt())
                .updatedAt(req.getUpdatedAt())
                .build();
    }

    private LeaveApprovalResponse toLeaveApprovalResponse(LeaveApproval a) {
        LeaveRequest r = a.getLeaveRequest();
        String empName = (r != null && r.getEmployee() != null)
                ? r.getEmployee().getFirstName() + " " + r.getEmployee().getLastName()
                : "";
        String deptName = (r != null && r.getEmployee() != null) ? r.getEmployee().getDeptName() : "";
        String empNum = (r != null && r.getEmployee() != null) ? r.getEmployee().getEmployeeNumber() : "";
        String approverName = a.getApprover() != null
                ? a.getApprover().getFirstName() + " " + a.getApprover().getLastName()
                : "";

        return LeaveApprovalResponse.builder()
                .id(a.getId())
                .leaveRequestId(a.getLeaveRequestId())
                .requestNumber(r != null ? r.getRequestNumber() : "")
                .employeeId(r != null ? r.getEmployeeId() : null)
                .employeeName(empName)
                .employeeNumber(empNum)
                .departmentName(deptName)
                .leaveTypeCode(r != null && r.getLeaveType() != null ? r.getLeaveType().getCode() : "")
                .leaveTypeName(r != null && r.getLeaveType() != null ? r.getLeaveType().getName() : "")
                .startDate(r != null ? r.getStartDate() : null)
                .endDate(r != null ? r.getEndDate() : null)
                .requestedDays(r != null ? r.getRequestedDays() : null)
                .approvalStage(a.getApprovalStage())
                .decision(a.getDecision())
                .remarks(a.getRemarks())
                .approverId(a.getApproverId())
                .approverName(approverName)
                .decidedAt(a.getDecidedAt())
                .createdAt(a.getCreatedAt())
                .build();
    }

    private LeaveHistoryResponse toLeaveHistoryResponse(LeaveHistory h) {
        return LeaveHistoryResponse.builder()
                .id(h.getId())
                .leaveRequestId(h.getLeaveRequestId())
                .performedBy(h.getPerformedBy())
                .action(h.getAction())
                .oldStatus(h.getOldStatus())
                .newStatus(h.getNewStatus())
                .remarks(h.getRemarks())
                .createdAt(h.getCreatedAt())
                .build();
    }

    private LeaveCalendarItem toLeaveCalendarItem(LeaveRequest r) {
        String empName = r.getEmployee() != null
                ? r.getEmployee().getFirstName() + " " + r.getEmployee().getLastName()
                : "";
        String deptName = r.getEmployee() != null ? r.getEmployee().getDeptName() : "";
        String empNum = r.getEmployee() != null ? r.getEmployee().getEmployeeNumber() : "";

        return LeaveCalendarItem.builder()
                .requestId(r.getId())
                .requestNumber(r.getRequestNumber())
                .employeeId(r.getEmployeeId())
                .employeeNumber(empNum)
                .employeeName(empName)
                .departmentName(deptName)
                .leaveTypeCode(r.getLeaveType() != null ? r.getLeaveType().getCode() : "")
                .leaveTypeName(r.getLeaveType() != null ? r.getLeaveType().getName() : "")
                .startDate(r.getStartDate())
                .endDate(r.getEndDate())
                .requestedDays(r.getRequestedDays())
                .status(r.getStatus())
                .build();
    }
}
