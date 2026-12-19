package com.mstiniofoodplant.mstone.dto.face;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record FaceEnrollRequest(
        Boolean replaceExisting,
        @NotEmpty(message = "At least one face embedding sample is required")
        @Valid
        List<FaceEmbeddingSampleRequest> samples
) {}
