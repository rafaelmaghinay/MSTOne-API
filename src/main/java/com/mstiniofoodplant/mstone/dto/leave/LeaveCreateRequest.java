package com.mstiniofoodplant.mstone.dto.leave;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveCreateRequest {

    @JsonAlias({ "employee_id", "employeeId", "targetEmployeeId", "target_employee_id" })
    private UUID employeeId;

    @JsonAlias({ "leave_type_id", "leaveTypeId" })
    private UUID leaveTypeId;

    @JsonAlias({ "leave_type_code", "leaveTypeCode", "code" })
    private String leaveTypeCode;

    @NotNull(message = "Start date is required")
    @JsonAlias({ "start_date", "startDate" })
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    @JsonAlias({ "end_date", "endDate" })
    private LocalDate endDate;

    @JsonAlias({ "requested_days", "requestedDays" })
    private BigDecimal requestedDays;

    private String reason;
}
