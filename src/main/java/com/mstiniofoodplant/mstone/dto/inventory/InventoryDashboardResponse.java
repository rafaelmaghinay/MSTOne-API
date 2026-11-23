package com.mstiniofoodplant.mstone.dto.inventory;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryDashboardResponse {

    // Active Items & Quantities
    private long totalActiveItems;
    private BigDecimal totalAvailableStock;
    private BigDecimal totalStockOnHand;
    private BigDecimal totalInventoryValuation;

    // Stock Alert Counts
    private long lowStockItemCount;
    private long outOfStockItemCount;

    // Asset & Equipment Accountability
    private long totalCompanyAssets;
    private long availableAssetCount;
    private long issuedAssetCount;
    private long underRepairAssetCount;
    private long damagedAssetCount;

    // Quick lists
    private List<LowStockAlertItemResponse> lowStockAlerts;
    private List<InventoryMovementResponse> recentActivities;

    // Trends
    private List<MonthlyTrendResponse> monthlyReceivingTrends;
    private List<MonthlyTrendResponse> monthlyIssuanceTrends;
}
