package com.mstiniofoodplant.mstone.dto.face;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record FaceEmbeddingEntryResponse(
        UUID id,
        String poseLabel,
        String embeddingModel,
        int embeddingDim,
        List<Float> vector,
        Double qualityScore,
        LocalDateTime enrolledAt
) {}
