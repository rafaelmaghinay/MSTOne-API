package com.mstiniofoodplant.mstone.dto.inventory;

import com.mstiniofoodplant.mstone.enums.StockIssuanceStatus;
import com.mstiniofoodplant.mstone.model.StockIssuance;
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
public class StockIssuanceResponse {

    private UUID id;
    private String issuanceNumber;
    private UUID issuedToEmployeeId;
    private String issuedToEmployeeName;
    private UUID issuedByEmployeeId;
    private String issuedByEmployeeName;
    private UUID departmentId;
    private String departmentName;
    private LocalDate issuanceDate;
    private String purpose;
    private StockIssuanceStatus status;
    private String remarks;
    private LocalDateTime confirmedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<StockIssuanceItemResponse> items;

    public static StockIssuanceResponse fromEntity(StockIssuance entity) {
        if (entity == null) return null;

        String recipientName = entity.getIssuedTo() != null
                ? (entity.getIssuedTo().getFirstName() + " " + entity.getIssuedTo().getLastName()).trim()
                : null;

        String issuerName = entity.getIssuedBy() != null
                ? (entity.getIssuedBy().getFirstName() + " " + entity.getIssuedBy().getLastName()).trim()
                : null;

        String deptName = entity.getDepartment() != null
                ? entity.getDepartment().getDeptName()
                : null;

        List<StockIssuanceItemResponse> itemResponses = entity.getItems() != null
                ? entity.getItems().stream()
                        .map(StockIssuanceItemResponse::fromEntity)
                        .collect(Collectors.toList())
                : Collections.emptyList();

        return StockIssuanceResponse.builder()
                .id(entity.getId())
                .issuanceNumber(entity.getIssuanceNumber())
                .issuedToEmployeeId(entity.getIssuedTo() != null ? entity.getIssuedTo().getId() : null)
                .issuedToEmployeeName(recipientName)
                .issuedByEmployeeId(entity.getIssuedBy() != null ? entity.getIssuedBy().getId() : null)
                .issuedByEmployeeName(issuerName)
                .departmentId(entity.getDepartment() != null ? entity.getDepartment().getId() : null)
                .departmentName(deptName)
                .issuanceDate(entity.getIssuanceDate())
                .purpose(entity.getPurpose())
                .status(entity.getStatus())
                .remarks(entity.getRemarks())
                .confirmedAt(entity.getConfirmedAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .items(itemResponses)
                .build();
    }
}
