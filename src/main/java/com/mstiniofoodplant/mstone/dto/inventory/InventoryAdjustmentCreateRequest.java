package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.enums.AdjustmentReason;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryAdjustmentCreateRequest {

    private String adjustmentNumber;

    @NotNull(message = "Warehouse ID is required")
    private UUID warehouseId;

    private LocalDate adjustmentDate;

    @NotNull(message = "Adjustment reason is required")
    private AdjustmentReason reason;

    private String remarks;

    @NotEmpty(message = "At least one item must be adjusted")
    @Valid
    private List<InventoryAdjustmentItemRequest> items;
}
