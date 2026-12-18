package com.mstiniofoodplant.mstone.dto.project;

import com.mstiniofoodplant.mstone.enums.ProjectCategory;
import com.mstiniofoodplant.mstone.enums.ProjectStatus;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.Project;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProjectSummaryResponse(
        UUID id,
        String projectCode,
        String title,
        String description,
        ProjectCategory category,
        ProjectStatus status,
        String locationArea,
        UUID projectLeadEmployeeId,
        String projectLeadEmployeeName,
        UUID departmentId,
        String departmentName,
        BigDecimal estimatedBudget,
        BigDecimal totalConsumedCost,
        BigDecimal totalReturnedCredit,
        BigDecimal netMaterialCost,
        BigDecimal remainingBudget,
        BigDecimal budgetUtilizationPercent,
        BigDecimal overallProgressPercent,
        int phaseCount,
        int completedPhaseCount,
        int pendingRequestCount,
        int borrowedAssetsOutCount,
        LocalDate startDate,
        LocalDate targetEndDate,
        LocalDate actualEndDate,
        UUID inspectedByEmployeeId,
        String inspectedByEmployeeName,
        LocalDateTime inspectedAt,
        String inspectionRemarks,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    private static String formatEmployeeName(Employees e) {
        if (e == null) return null;
        String first = e.getFirstName() != null ? e.getFirstName() : "";
        String last = e.getLastName() != null ? e.getLastName() : "";
        return (first + " " + last).trim();
    }

    public static ProjectSummaryResponse fromEntity(
            Project p,
            BigDecimal consumedCost,
            BigDecimal returnedCredit,
            int phaseCount,
            int completedPhaseCount,
            int pendingRequestCount,
            int borrowedAssetsOutCount) {
        BigDecimal budget = p.getEstimatedBudget() != null ? p.getEstimatedBudget() : BigDecimal.ZERO;
        BigDecimal safeConsumed = consumedCost != null ? consumedCost.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal safeReturned = returnedCredit != null ? returnedCredit.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal netCost = safeConsumed.subtract(safeReturned).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        BigDecimal remaining = budget.subtract(netCost).setScale(2, RoundingMode.HALF_UP);
        BigDecimal utilization = budget.compareTo(BigDecimal.ZERO) > 0
                ? netCost.multiply(BigDecimal.valueOf(100)).divide(budget, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        return new ProjectSummaryResponse(
                p.getId(),
                p.getProjectCode(),
                p.getTitle(),
                p.getDescription(),
                p.getCategory(),
                p.getStatus(),
                p.getLocationArea(),
                p.getProjectLead() != null ? p.getProjectLead().getId() : null,
                formatEmployeeName(p.getProjectLead()),
                p.getDepartment() != null ? p.getDepartment().getId() : null,
                p.getDepartment() != null ? p.getDepartment().getDeptName() : null,
                budget.setScale(2, RoundingMode.HALF_UP),
                safeConsumed,
                safeReturned,
                netCost,
                remaining,
                utilization,
                p.getOverallProgressPercent() != null ? p.getOverallProgressPercent().setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                phaseCount,
                completedPhaseCount,
                pendingRequestCount,
                borrowedAssetsOutCount,
                p.getStartDate(),
                p.getTargetEndDate(),
                p.getActualEndDate(),
                p.getInspectedBy() != null ? p.getInspectedBy().getId() : null,
                formatEmployeeName(p.getInspectedBy()),
                p.getInspectedAt(),
                p.getInspectionRemarks(),
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }
}
