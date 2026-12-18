package com.mstiniofoodplant.mstone.dto.project;

import jakarta.validation.constraints.NotBlank;

public record ProjectCompleteRequest(
        @NotBlank(message = "Inspection remarks are required to mark a project complete")
        String inspectionRemarks
) {}
