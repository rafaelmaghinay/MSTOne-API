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
public class StockReturnCreateRequest {

    private String returnNumber;

    private UUID issuanceId;

    @NotNull(message = "Returning employee ID is required")
    private UUID returnedByEmployeeId;

    private LocalDate returnDate;

    private String remarks;

    @NotEmpty(message = "At least one item must be returned")
    @Valid
    private List<StockReturnItemRequest> items;
}
