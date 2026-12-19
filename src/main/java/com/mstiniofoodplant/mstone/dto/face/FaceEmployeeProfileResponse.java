package com.mstiniofoodplant.mstone.dto.face;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record FaceEmployeeProfileResponse(
        UUID employeeId,
        String employeeNumber,
        String employeeName,
        String departmentName,
        String role,
        String employmentStatus,
        boolean enrolled,
        int sampleCount,
        LocalDateTime lastEnrolledAt,
        List<FaceEmbeddingEntryResponse> embeddings
) {}
