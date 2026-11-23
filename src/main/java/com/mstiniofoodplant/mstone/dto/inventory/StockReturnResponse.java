package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.model.StockReturn;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockReturnResponse {

    private UUID id;
    private String returnNumber;
    private UUID issuanceId;
    private String issuanceNumber;
    private UUID returnedByEmployeeId;
    private String returnedByEmployeeName;
    private UUID receivedByEmployeeId;
    private String receivedByEmployeeName;
    private LocalDate returnDate;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<StockReturnItemResponse> items;

    public static StockReturnResponse fromEntity(StockReturn entity) {
        if (entity == null) return null;

        String returnerName = entity.getReturnedBy() != null
                ? (entity.getReturnedBy().getFirstName() + " " + entity.getReturnedBy().getLastName()).trim()
                : null;

        String receiverName = entity.getReceivedBy() != null
                ? (entity.getReceivedBy().getFirstName() + " " + entity.getReceivedBy().getLastName()).trim()
                : null;

        List<StockReturnItemResponse> itemResponses = entity.getItems() != null
                ? entity.getItems().stream()
                        .map(StockReturnItemResponse::fromEntity)
                        .collect(Collectors.toList())
                : Collections.emptyList();

        return StockReturnResponse.builder()
                .id(entity.getId())
                .returnNumber(entity.getReturnNumber())
                .issuanceId(entity.getIssuance() != null ? entity.getIssuance().getId() : null)
                .issuanceNumber(entity.getIssuance() != null ? entity.getIssuance().getIssuanceNumber() : null)
                .returnedByEmployeeId(entity.getReturnedBy() != null ? entity.getReturnedBy().getId() : null)
                .returnedByEmployeeName(returnerName)
                .receivedByEmployeeId(entity.getReceivedBy() != null ? entity.getReceivedBy().getId() : null)
                .receivedByEmployeeName(receiverName)
                .returnDate(entity.getReturnDate())
                .remarks(entity.getRemarks())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .items(itemResponses)
                .build();
    }
}
