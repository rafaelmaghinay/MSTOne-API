package com.mstiniofoodplant.mstone.dto.production;

import jakarta.validation.constraints.NotBlank;

public class QaDefectReasonCreateRequest {

    @NotBlank(message = "Reason code is required (e.g. QA-013)")
    private String reasonCode;

    @NotBlank(message = "Reason name is required")
    private String reasonName;

    private String description;
    private Integer displayOrder = 0;

    public QaDefectReasonCreateRequest() {
    }

    public String getReasonCode() {
        return reasonCode;
    }

    public void setReasonCode(String reasonCode) {
        this.reasonCode = reasonCode;
    }

    public String getReasonName() {
        return reasonName;
    }

    public void setReasonName(String reasonName) {
        this.reasonName = reasonName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
}
