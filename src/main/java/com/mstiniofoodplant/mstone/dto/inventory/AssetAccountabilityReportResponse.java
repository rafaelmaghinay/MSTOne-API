package com.mstiniofoodplant.mstone.dto.inventory;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssetAccountabilityReportResponse {

    private UUID employeeId;
    private String employeeName;
    private String departmentName;
    private int assignedAssetCount;
    private List<ItemAssetResponse> assets;
}
