package com.mstiniofoodplant.mstone.dto.production;

import java.math.BigDecimal;
import java.util.UUID;

public class DowntimeCategorySummaryDto {

    private UUID categoryId;
    private String categoryCode;
    private String categoryName;
    private Integer incidentCount;
    private Integer totalMinutes;
    private BigDecimal percentageOfTotalDowntime;

    public DowntimeCategorySummaryDto() {
    }

    public DowntimeCategorySummaryDto(UUID categoryId, String categoryCode, String categoryName, Integer incidentCount, Integer totalMinutes, BigDecimal percentageOfTotalDowntime) {
        this.categoryId = categoryId;
        this.categoryCode = categoryCode;
        this.categoryName = categoryName;
        this.incidentCount = incidentCount;
        this.totalMinutes = totalMinutes;
        this.percentageOfTotalDowntime = percentageOfTotalDowntime;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(UUID categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Integer getIncidentCount() {
        return incidentCount;
    }

    public void setIncidentCount(Integer incidentCount) {
        this.incidentCount = incidentCount;
    }

    public Integer getTotalMinutes() {
        return totalMinutes;
    }

    public void setTotalMinutes(Integer totalMinutes) {
        this.totalMinutes = totalMinutes;
    }

    public BigDecimal getPercentageOfTotalDowntime() {
        return percentageOfTotalDowntime;
    }

    public void setPercentageOfTotalDowntime(BigDecimal percentageOfTotalDowntime) {
        this.percentageOfTotalDowntime = percentageOfTotalDowntime;
    }
}
