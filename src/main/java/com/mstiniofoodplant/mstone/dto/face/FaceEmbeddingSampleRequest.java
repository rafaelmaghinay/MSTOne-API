package com.mstiniofoodplant.mstone.dto.face;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record FaceEmbeddingSampleRequest(
        String poseLabel,
        String embeddingModel,
        Double qualityScore,
        @NotEmpty(message = "Embedding vector must not be empty")
        List<Float> vector
) {}
