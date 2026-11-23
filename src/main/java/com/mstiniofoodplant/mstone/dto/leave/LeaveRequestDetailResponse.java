package com.mstiniofoodplant.mstone.dto.leave;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaveRequestDetailResponse {
    private LeaveRequestResponse request;
    private List<LeaveApprovalResponse> approvals;
    private List<LeaveHistoryResponse> history;
}
