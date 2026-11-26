package com.mstiniofoodplant.mstone.dto.production;

import java.util.UUID;

public class QaDefectFrequencyDto {

    private UUID reasonId;
    private String reasonCode;
    private String reasonName;
    private Integer occurrenceBatches;
    private Integer affectedHeadsTotal;

    public QaDefectFrequencyDto() {
    }

    public QaDefectFrequencyDto(UUID reasonId, String reasonCode, String reasonName, Integer occurrenceBatches, Integer affectedHeadsTotal) {
        this.reasonId = reasonId;
        this.reasonCode = reasonCode;
        this.reasonName = reasonName;
        this.occurrenceBatches = occurrenceBatches;
        this.affectedHeadsTotal = affectedHeadsTotal;
    }

    public UUID getReasonId() {
        return reasonId;
    }

    public void setReasonId(UUID reasonId) {
        this.reasonId = reasonId;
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

    public Integer getOccurrenceBatches() {
        return occurrenceBatches;
    }

    public void setOccurrenceBatches(Integer occurrenceBatches) {
        this.occurrenceBatches = occurrenceBatches;
    }

    public Integer getAffectedHeadsTotal() {
        return affectedHeadsTotal;
    }

    public void setAffectedHeadsTotal(Integer affectedHeadsTotal) {
        this.affectedHeadsTotal = affectedHeadsTotal;
    }
}
