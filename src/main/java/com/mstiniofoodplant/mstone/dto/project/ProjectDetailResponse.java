package com.mstiniofoodplant.mstone.dto.project;

import java.util.List;

public record ProjectDetailResponse(
        ProjectSummaryResponse project,
        List<ProjectPhaseResponse> phases,
        List<ProjectMaterialRequestResponse> materialRequests,
        List<ProjectProgressLogResponse> recentLogs
) {}
