package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.enums.AdjustmentReason;
import com.mstiniofoodplant.mstone.enums.AdjustmentStatus;
import com.mstiniofoodplant.mstone.model.InventoryAdjustment;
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
public class InventoryAdjustmentResponse {

    private UUID id;
    private String adjustmentNumber;
    private UUID warehouseId;
    private String warehouseName;
    private LocalDate adjustmentDate;
    private UUID adjustedByEmployeeId;
    private String adjustedByEmployeeName;
    private UUID approvedByEmployeeId;
    private String approvedByEmployeeName;
    private AdjustmentReason reason;
    private AdjustmentStatus status;
    private String remarks;
    private LocalDateTime approvedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<InventoryAdjustmentItemResponse> items;

    public static InventoryAdjustmentResponse fromEntity(InventoryAdjustment entity) {
        if (entity == null) return null;

        String adjuster = entity.getAdjustedBy() != null
                ? (entity.getAdjustedBy().getFirstName() + " " + entity.getAdjustedBy().getLastName()).trim() : null;
        String approver = entity.getApprovedBy() != null
                ? (entity.getApprovedBy().getFirstName() + " " + entity.getApprovedBy().getLastName()).trim() : null;

        List<InventoryAdjustmentItemResponse> itemResponses = entity.getItems() != null
                ? entity.getItems().stream()
                        .map(InventoryAdjustmentItemResponse::fromEntity)
                        .collect(Collectors.toList())
                : Collections.emptyList();

        return InventoryAdjustmentResponse.builder()
                .id(entity.getId())
                .adjustmentNumber(entity.getAdjustmentNumber())
                .warehouseId(entity.getWarehouse() != null ? entity.getWarehouse().getId() : null)
                .warehouseName(entity.getWarehouse() != null ? entity.getWarehouse().getWarehouseName() : null)
                .adjustmentDate(entity.getAdjustmentDate())
                .adjustedByEmployeeId(entity.getAdjustedBy() != null ? entity.getAdjustedBy().getId() : null)
                .adjustedByEmployeeName(adjuster)
                .approvedByEmployeeId(entity.getApprovedBy() != null ? entity.getApprovedBy().getId() : null)
                .approvedByEmployeeName(approver)
                .reason(entity.getReason())
                .status(entity.getStatus())
                .remarks(entity.getRemarks())
                .approvedAt(entity.getApprovedAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .items(itemResponses)
                .build();
    }
}
