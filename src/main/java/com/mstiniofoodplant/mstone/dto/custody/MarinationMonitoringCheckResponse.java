package com.mstiniofoodplant.mstone.dto.custody;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class MarinationMonitoringCheckResponse {
    private UUID id;
    private UUID batchId;
    private String checkType;
    private BigDecimal holdingRoomTempC;
    private BigDecimal productCoreTempC;
    private Boolean isWithinSpec;
    private UUID checkedById;
    private String checkedByName;
    private LocalDateTime checkedAt;
    private String remarks;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getBatchId() { return batchId; }
    public void setBatchId(UUID batchId) { this.batchId = batchId; }

    public String getCheckType() { return checkType; }
    public void setCheckType(String checkType) { this.checkType = checkType; }

    public BigDecimal getHoldingRoomTempC() { return holdingRoomTempC; }
    public void setHoldingRoomTempC(BigDecimal holdingRoomTempC) { this.holdingRoomTempC = holdingRoomTempC; }

    public BigDecimal getProductCoreTempC() { return productCoreTempC; }
    public void setProductCoreTempC(BigDecimal productCoreTempC) { this.productCoreTempC = productCoreTempC; }

    public Boolean getIsWithinSpec() { return isWithinSpec; }
    public void setIsWithinSpec(Boolean isWithinSpec) { this.isWithinSpec = isWithinSpec; }

    public UUID getCheckedById() { return checkedById; }
    public void setCheckedById(UUID checkedById) { this.checkedById = checkedById; }

    public String getCheckedByName() { return checkedByName; }
    public void setCheckedByName(String checkedByName) { this.checkedByName = checkedByName; }

    public LocalDateTime getCheckedAt() { return checkedAt; }
    public void setCheckedAt(LocalDateTime checkedAt) { this.checkedAt = checkedAt; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
