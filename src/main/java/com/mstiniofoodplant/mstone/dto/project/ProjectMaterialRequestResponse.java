package com.mstiniofoodplant.mstone.dto.project;

import com.mstiniofoodplant.mstone.enums.ProjectMaterialRequestStatus;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.ProjectMaterialRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ProjectMaterialRequestResponse(
        UUID id,
        String requestNumber,
        UUID projectId,
        String projectCode,
        String projectTitle,
        UUID phaseId,
        String phaseName,
        ProjectMaterialRequestStatus status,
        boolean directRelease,
        UUID requestedByEmployeeId,
        String requestedByEmployeeName,
        LocalDateTime requestedAt,
        UUID releasedByEmployeeId,
        String releasedByEmployeeName,
        LocalDateTime releasedAt,
        String rejectionReason,
        String purpose,
        String remarks,
        BigDecimal totalConsumedCost,
        BigDecimal totalReturnedCredit,
        BigDecimal netMaterialCost,
        List<ProjectMaterialRequestItemResponse> items
) {
    private static String formatEmployeeName(Employees e) {
        if (e == null) return null;
        String first = e.getFirstName() != null ? e.getFirstName() : "";
        String last = e.getLastName() != null ? e.getLastName() : "";
        return (first + " " + last).trim();
    }

    public static ProjectMaterialRequestResponse fromEntity(ProjectMaterialRequest req) {
        List<ProjectMaterialRequestItemResponse> itemDtos = req.getItems() == null
                ? List.of()
                : req.getItems().stream().map(ProjectMaterialRequestItemResponse::fromEntity).toList();

        BigDecimal consumed = itemDtos.stream()
                .map(ProjectMaterialRequestItemResponse::consumedCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal returned = itemDtos.stream()
                .map(ProjectMaterialRequestItemResponse::returnedCredit)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal net = consumed.subtract(returned).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        return new ProjectMaterialRequestResponse(
                req.getId(),
                req.getRequestNumber(),
                req.getProject() != null ? req.getProject().getId() : null,
                req.getProject() != null ? req.getProject().getProjectCode() : null,
                req.getProject() != null ? req.getProject().getTitle() : null,
                req.getPhase() != null ? req.getPhase().getId() : null,
                req.getPhase() != null ? req.getPhase().getPhaseName() : null,
                req.getStatus(),
                Boolean.TRUE.equals(req.getDirectRelease()),
                req.getRequestedBy() != null ? req.getRequestedBy().getId() : null,
                formatEmployeeName(req.getRequestedBy()),
                req.getRequestedAt(),
                req.getReleasedBy() != null ? req.getReleasedBy().getId() : null,
                formatEmployeeName(req.getReleasedBy()),
                req.getReleasedAt(),
                req.getRejectionReason(),
                req.getPurpose(),
                req.getRemarks(),
                consumed,
                returned,
                net,
                itemDtos
        );
    }
}
