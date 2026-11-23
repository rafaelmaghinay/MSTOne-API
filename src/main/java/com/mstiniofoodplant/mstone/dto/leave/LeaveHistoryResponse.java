package com.mstiniofoodplant.mstone.dto.leave;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaveHistoryResponse {
    private UUID id;
    private UUID leaveRequestId;
    private UUID performedBy;
    private String action;
    private String oldStatus;
    private String newStatus;
    private String remarks;
    private LocalDateTime createdAt;
}
