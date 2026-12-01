package com.mstiniofoodplant.mstone.dto.custody;

import com.mstiniofoodplant.mstone.enums.FcaAllocationStatus;
import com.mstiniofoodplant.mstone.enums.FcaDestination;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class FcaAllocationResponse {
    private UUID id;
    private String allocationNumber;
    private UUID productionOrderId;
    private String productionOrderNumber;
    private LocalDate productionDate;
    private LocalDate allocationDate;
    private FcaDestination destination;
    private Integer fcaHeads;
    private BigDecimal fcaWeightKg;
    private FcaAllocationStatus status;
    private UUID handoverReceiptId;
    private String handoverReceiptNumber;
    private UUID holdingLocationId;
    private String holdingLocationCode;
    private String holdingLocationName;
    private UUID recordedById;
    private String recordedByName;
    private LocalDateTime recordedAt;
    private String remarks;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getAllocationNumber() { return allocationNumber; }
    public void setAllocationNumber(String allocationNumber) { this.allocationNumber = allocationNumber; }

    public UUID getProductionOrderId() { return productionOrderId; }
    public void setProductionOrderId(UUID productionOrderId) { this.productionOrderId = productionOrderId; }

    public String getProductionOrderNumber() { return productionOrderNumber; }
    public void setProductionOrderNumber(String productionOrderNumber) { this.productionOrderNumber = productionOrderNumber; }

    public LocalDate getProductionDate() { return productionDate; }
    public void setProductionDate(LocalDate productionDate) { this.productionDate = productionDate; }

    public LocalDate getAllocationDate() { return allocationDate; }
    public void setAllocationDate(LocalDate allocationDate) { this.allocationDate = allocationDate; }

    public FcaDestination getDestination() { return destination; }
    public void setDestination(FcaDestination destination) { this.destination = destination; }

    public Integer getFcaHeads() { return fcaHeads; }
    public void setFcaHeads(Integer fcaHeads) { this.fcaHeads = fcaHeads; }

    public BigDecimal getFcaWeightKg() { return fcaWeightKg; }
    public void setFcaWeightKg(BigDecimal fcaWeightKg) { this.fcaWeightKg = fcaWeightKg; }

    public FcaAllocationStatus getStatus() { return status; }
    public void setStatus(FcaAllocationStatus status) { this.status = status; }

    public UUID getHandoverReceiptId() { return handoverReceiptId; }
    public void setHandoverReceiptId(UUID handoverReceiptId) { this.handoverReceiptId = handoverReceiptId; }

    public String getHandoverReceiptNumber() { return handoverReceiptNumber; }
    public void setHandoverReceiptNumber(String handoverReceiptNumber) { this.handoverReceiptNumber = handoverReceiptNumber; }

    public UUID getHoldingLocationId() { return holdingLocationId; }
    public void setHoldingLocationId(UUID holdingLocationId) { this.holdingLocationId = holdingLocationId; }

    public String getHoldingLocationCode() { return holdingLocationCode; }
    public void setHoldingLocationCode(String holdingLocationCode) { this.holdingLocationCode = holdingLocationCode; }

    public String getHoldingLocationName() { return holdingLocationName; }
    public void setHoldingLocationName(String holdingLocationName) { this.holdingLocationName = holdingLocationName; }

    public UUID getRecordedById() { return recordedById; }
    public void setRecordedById(UUID recordedById) { this.recordedById = recordedById; }

    public String getRecordedByName() { return recordedByName; }
    public void setRecordedByName(String recordedByName) { this.recordedByName = recordedByName; }

    public LocalDateTime getRecordedAt() { return recordedAt; }
    public void setRecordedAt(LocalDateTime recordedAt) { this.recordedAt = recordedAt; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
