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
public class StockIssuanceCreateRequest {

    private String issuanceNumber;

    @NotNull(message = "Recipient employee ID is required")
    private UUID issuedToEmployeeId;

    private UUID departmentId;

    private LocalDate issuanceDate;

    private String purpose;

    private String remarks;

    @NotEmpty(message = "At least one item must be issued")
    @Valid
    private List<StockIssuanceItemRequest> items;
}
