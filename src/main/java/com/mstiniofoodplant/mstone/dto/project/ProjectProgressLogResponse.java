package com.mstiniofoodplant.mstone.dto.project;

import com.mstiniofoodplant.mstone.enums.ProjectLogEventType;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.ProjectProgressLog;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProjectProgressLogResponse(
        UUID id,
        UUID projectId,
        UUID phaseId,
        String phaseName,
        ProjectLogEventType eventType,
        BigDecimal previousPercent,
        BigDecimal newPercent,
        String remarks,
        UUID loggedByEmployeeId,
        String loggedByEmployeeName,
        LocalDateTime loggedAt
) {
    private static String formatEmployeeName(Employees e) {
        if (e == null) return null;
        String first = e.getFirstName() != null ? e.getFirstName() : "";
        String last = e.getLastName() != null ? e.getLastName() : "";
        return (first + " " + last).trim();
    }

    public static ProjectProgressLogResponse fromEntity(ProjectProgressLog log) {
        return new ProjectProgressLogResponse(
                log.getId(),
                log.getProject() != null ? log.getProject().getId() : null,
                log.getPhase() != null ? log.getPhase().getId() : null,
                log.getPhase() != null ? log.getPhase().getPhaseName() : null,
                log.getEventType(),
                log.getPreviousPercent(),
                log.getNewPercent(),
                log.getRemarks(),
                log.getLoggedBy() != null ? log.getLoggedBy().getId() : null,
                formatEmployeeName(log.getLoggedBy()),
                log.getLoggedAt()
        );
    }
}
