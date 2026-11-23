package com.mstiniofoodplant.mstone.dto.leave;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaveBalanceResponse {
    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private String employeeNumber;
    private String departmentName;
    private UUID leaveTypeId;
    private String leaveTypeCode;
    private String leaveTypeName;
    private Integer leaveYear;
    private BigDecimal entitledDays;
    private BigDecimal usedDays;
    private BigDecimal reservedDays;
    private BigDecimal adjustmentDays;
    private BigDecimal availableDays;
}
