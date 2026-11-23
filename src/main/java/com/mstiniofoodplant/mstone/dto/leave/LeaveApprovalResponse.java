package com.mstiniofoodplant.mstone.dto.leave;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaveApprovalResponse {
    private UUID id;
    private UUID leaveRequestId;
    private String requestNumber;
    private UUID employeeId;
    private String employeeName;
    private String employeeNumber;
    private String departmentName;
    private String leaveTypeCode;
    private String leaveTypeName;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal requestedDays;
    private String approvalStage;
    private String decision;
    private String remarks;
    private UUID approverId;
    private String approverName;
    private LocalDateTime decidedAt;
    private LocalDateTime createdAt;
}
