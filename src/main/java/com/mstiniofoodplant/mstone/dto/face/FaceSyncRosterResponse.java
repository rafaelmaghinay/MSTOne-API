package com.mstiniofoodplant.mstone.dto.face;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record FaceSyncRosterResponse(
        LocalDateTime serverTime,
        boolean fullSync,
        int totalActiveEmployees,
        int totalEnrolledEmployees,
        List<FaceEmployeeProfileResponse> employees,
        List<UUID> removedEmployeeIds
) {}
