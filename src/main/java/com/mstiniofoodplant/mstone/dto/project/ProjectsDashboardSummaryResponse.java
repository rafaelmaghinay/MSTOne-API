package com.mstiniofoodplant.mstone.dto.project;

import java.math.BigDecimal;

public record ProjectsDashboardSummaryResponse(
        long totalProjects,
        long activeProjects,
        long inProgressProjects,
        long completedProjects,
        long pendingMaterialRequests,
        long borrowedAssetsOut,
        BigDecimal totalEstimatedBudget,
        BigDecimal totalNetMaterialCost
) {}
