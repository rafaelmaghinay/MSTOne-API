package com.mstiniofoodplant.mstone.dto.custody;

import java.math.BigDecimal;

public class MarinationMonitoringCheckRequest {
    private String checkType;
    private BigDecimal holdingRoomTempC;
    private BigDecimal productCoreTempC;
    private Boolean isWithinSpec;
    private String remarks;

    public String getCheckType() { return checkType; }
    public void setCheckType(String checkType) { this.checkType = checkType; }

    public BigDecimal getHoldingRoomTempC() { return holdingRoomTempC; }
    public void setHoldingRoomTempC(BigDecimal holdingRoomTempC) { this.holdingRoomTempC = holdingRoomTempC; }

    public BigDecimal getProductCoreTempC() { return productCoreTempC; }
    public void setProductCoreTempC(BigDecimal productCoreTempC) { this.productCoreTempC = productCoreTempC; }

    public Boolean getIsWithinSpec() { return isWithinSpec; }
    public void setIsWithinSpec(Boolean isWithinSpec) { this.isWithinSpec = isWithinSpec; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
