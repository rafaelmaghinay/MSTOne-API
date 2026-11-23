package com.mstiniofoodplant.mstone.dto.inventory;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyTrendResponse {
    private String month;
    private long transactionCount;
    private BigDecimal totalQuantity;
    private BigDecimal totalAmount;
}
