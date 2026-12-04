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
public class LeaveRequestResponse {
    private UUID id;
    private String requestNumber;
    private UUID employeeId;
    private String employeeName;
    private String employeeNumber;
    private String departmentName;
    private UUID leaveTypeId;
    private String leaveTypeCode;
    private String leaveTypeName;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal requestedDays;
    private String reason;
    private String status;
    private LocalDateTime submittedAt;
    private LocalDateTime cancelledAt;
    private String cancellationReason;
    private UUID filedById;
    private String filedByName;
    private boolean filedOnBehalf;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
