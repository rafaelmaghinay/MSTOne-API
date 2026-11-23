package com.mstiniofoodplant.mstone.dto.leave;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaveCalendarItem {
    private UUID requestId;
    private String requestNumber;
    private UUID employeeId;
    private String employeeNumber;
    private String employeeName;
    private String departmentName;
    private String leaveTypeCode;
    private String leaveTypeName;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal requestedDays;
    private String status;
}
