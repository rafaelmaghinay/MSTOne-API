package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.enums.StockTransferStatus;
import com.mstiniofoodplant.mstone.model.StockTransfer;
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
public class StockTransferResponse {

    private UUID id;
    private String transferNumber;
    private UUID sourceWarehouseId;
    private String sourceWarehouseName;
    private UUID destinationWarehouseId;
    private String destinationWarehouseName;
    private LocalDate transferDate;
    private UUID requestedByEmployeeId;
    private String requestedByEmployeeName;
    private UUID approvedByEmployeeId;
    private String approvedByEmployeeName;
    private UUID transferredByEmployeeId;
    private String transferredByEmployeeName;
    private UUID receivedByEmployeeId;
    private String receivedByEmployeeName;
    private StockTransferStatus status;
    private String purpose;
    private String remarks;
    private LocalDateTime confirmedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<StockTransferItemResponse> items;

    public static StockTransferResponse fromEntity(StockTransfer entity) {
        if (entity == null) return null;

        String requester = entity.getRequestedBy() != null
                ? (entity.getRequestedBy().getFirstName() + " " + entity.getRequestedBy().getLastName()).trim() : null;
        String approver = entity.getApprovedBy() != null
                ? (entity.getApprovedBy().getFirstName() + " " + entity.getApprovedBy().getLastName()).trim() : null;
        String transferrer = entity.getTransferredBy() != null
                ? (entity.getTransferredBy().getFirstName() + " " + entity.getTransferredBy().getLastName()).trim() : null;
        String receiver = entity.getReceivedBy() != null
                ? (entity.getReceivedBy().getFirstName() + " " + entity.getReceivedBy().getLastName()).trim() : null;

        List<StockTransferItemResponse> itemResponses = entity.getItems() != null
                ? entity.getItems().stream()
                        .map(StockTransferItemResponse::fromEntity)
                        .collect(Collectors.toList())
                : Collections.emptyList();

        return StockTransferResponse.builder()
                .id(entity.getId())
                .transferNumber(entity.getTransferNumber())
                .sourceWarehouseId(entity.getSourceWarehouse() != null ? entity.getSourceWarehouse().getId() : null)
                .sourceWarehouseName(entity.getSourceWarehouse() != null ? entity.getSourceWarehouse().getWarehouseName() : null)
                .destinationWarehouseId(entity.getDestinationWarehouse() != null ? entity.getDestinationWarehouse().getId() : null)
                .destinationWarehouseName(entity.getDestinationWarehouse() != null ? entity.getDestinationWarehouse().getWarehouseName() : null)
                .transferDate(entity.getTransferDate())
                .requestedByEmployeeId(entity.getRequestedBy() != null ? entity.getRequestedBy().getId() : null)
                .requestedByEmployeeName(requester)
                .approvedByEmployeeId(entity.getApprovedBy() != null ? entity.getApprovedBy().getId() : null)
                .approvedByEmployeeName(approver)
                .transferredByEmployeeId(entity.getTransferredBy() != null ? entity.getTransferredBy().getId() : null)
                .transferredByEmployeeName(transferrer)
                .receivedByEmployeeId(entity.getReceivedBy() != null ? entity.getReceivedBy().getId() : null)
                .receivedByEmployeeName(receiver)
                .status(entity.getStatus())
                .purpose(entity.getPurpose())
                .remarks(entity.getRemarks())
                .confirmedAt(entity.getConfirmedAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .items(itemResponses)
                .build();
    }
}
