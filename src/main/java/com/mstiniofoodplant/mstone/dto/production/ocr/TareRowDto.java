package com.mstiniofoodplant.mstone.dto.production.ocr;

import java.math.BigDecimal;

public record TareRowDto(
        Integer rowOrder,
        BigDecimal actualCoopWeightKg
) {}
