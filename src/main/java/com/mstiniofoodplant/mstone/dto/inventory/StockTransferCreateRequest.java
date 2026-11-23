package com.mstiniofoodplant.mstone.dto.inventory;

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
public class StockTransferCreateRequest {

    private String transferNumber;

    @NotNull(message = "Source warehouse ID is required")
    private UUID sourceWarehouseId;

    @NotNull(message = "Destination warehouse ID is required")
    private UUID destinationWarehouseId;

    private LocalDate transferDate;

    private UUID requestedByEmployeeId;

    private String purpose;

    private String remarks;

    @NotEmpty(message = "At least one item must be transferred")
    @Valid
    private List<StockTransferItemRequest> items;
}
