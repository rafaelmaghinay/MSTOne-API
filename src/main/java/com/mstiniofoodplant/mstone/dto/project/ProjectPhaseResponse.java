package com.mstiniofoodplant.mstone.dto.project;

import com.mstiniofoodplant.mstone.enums.ProjectPhaseStatus;
import com.mstiniofoodplant.mstone.model.ProjectPhase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProjectPhaseResponse(
        UUID id,
        UUID projectId,
        Integer phaseOrder,
        String phaseName,
        String description,
        BigDecimal progressPercent,
        ProjectPhaseStatus status,
        LocalDate startDate,
        LocalDate targetEndDate,
        LocalDateTime completedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ProjectPhaseResponse fromEntity(ProjectPhase phase) {
        return new ProjectPhaseResponse(
                phase.getId(),
                phase.getProject() != null ? phase.getProject().getId() : null,
                phase.getPhaseOrder(),
                phase.getPhaseName(),
                phase.getDescription(),
                phase.getProgressPercent(),
                phase.getStatus(),
                phase.getStartDate(),
                phase.getTargetEndDate(),
                phase.getCompletedAt(),
                phase.getCreatedAt(),
                phase.getUpdatedAt()
        );
    }
}
