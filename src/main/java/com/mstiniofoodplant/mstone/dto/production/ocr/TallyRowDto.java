package com.mstiniofoodplant.mstone.dto.production.ocr;

import java.math.BigDecimal;

public record TallyRowDto(
        Integer rowOrder,
        Integer columnGroup,
        Integer coopsCount,
        Boolean coopsCarriedDown,
        Integer headsCount,
        BigDecimal grossWeightKg
) {}
