package com.mstiniofoodplant.mstone.dto.production.ocr;

import java.math.BigDecimal;

public record ReceivingDeductionsDto(
        Integer doaHeads,
        BigDecimal doaWeightKg,
        Integer daaHeads,
        BigDecimal daaWeightKg,
        Integer smallBirdsHeads,
        BigDecimal smallBirdsWeightKg
) {}
