package com.mstiniofoodplant.mstone.dto.production.byproduct;

import java.math.BigDecimal;
import java.util.List;

public record ByProductItemDto(
        Integer skuOrder,
        String skuCode,
        String skuLabel,
        BigDecimal kilos,
        BigDecimal recoveryPercent,
        BigDecimal paperRecoveryPercent,
        List<BigDecimal> tallyWeightsKg,
        BigDecimal paperTallySumKg
) {
    public ByProductItemDto(
            Integer skuOrder,
            String skuCode,
            String skuLabel,
            BigDecimal kilos,
            BigDecimal recoveryPercent,
            BigDecimal paperRecoveryPercent) {
        this(skuOrder, skuCode, skuLabel, kilos, recoveryPercent, paperRecoveryPercent, List.of(), null);
    }
}
