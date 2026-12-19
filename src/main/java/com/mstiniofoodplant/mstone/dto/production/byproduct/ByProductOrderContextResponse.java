package com.mstiniofoodplant.mstone.dto.production.byproduct;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ByProductOrderContextResponse(
        UUID productionOrderId,
        String productionOrderNumber,
        LocalDate productionDate,
        String orderStatus,
        int truckCount,
        BigDecimal orderTotalNetLiveWeightKg,
        ByProductReportResponse existingReport
) {}
