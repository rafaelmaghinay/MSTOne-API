package com.mstiniofoodplant.mstone.dto.production;

import com.mstiniofoodplant.mstone.enums.ProductionArea;
import com.mstiniofoodplant.mstone.enums.ProductionScheduleStation;

public class ProductionScheduleStationSpecDto {

    private ProductionArea area;
    private String areaLabel;
    private ProductionScheduleStation station;
    private String label;
    private int requiredCount;
    private int minMale;
    private int minFemale;
    private String genderRequirement;

    public ProductionScheduleStationSpecDto() {
    }

    public static ProductionScheduleStationSpecDto from(ProductionScheduleStation station) {
        ProductionScheduleStationSpecDto dto = new ProductionScheduleStationSpecDto();
        dto.setArea(station.getArea());
        dto.setAreaLabel(station.getArea().getLabel());
        dto.setStation(station);
        dto.setLabel(station.getLabel());
        dto.setRequiredCount(station.getRequiredCount());
        dto.setMinMale(station.getMinMale());
        dto.setMinFemale(station.getMinFemale());
        dto.setGenderRequirement(station.getGenderRequirement());
        return dto;
    }

    public ProductionArea getArea() {
        return area;
    }

    public void setArea(ProductionArea area) {
        this.area = area;
    }

    public String getAreaLabel() {
        return areaLabel;
    }

    public void setAreaLabel(String areaLabel) {
        this.areaLabel = areaLabel;
    }

    public ProductionScheduleStation getStation() {
        return station;
    }

    public void setStation(ProductionScheduleStation station) {
        this.station = station;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public int getRequiredCount() {
        return requiredCount;
    }

    public void setRequiredCount(int requiredCount) {
        this.requiredCount = requiredCount;
    }

    public int getMinMale() {
        return minMale;
    }

    public void setMinMale(int minMale) {
        this.minMale = minMale;
    }

    public int getMinFemale() {
        return minFemale;
    }

    public void setMinFemale(int minFemale) {
        this.minFemale = minFemale;
    }

    public String getGenderRequirement() {
        return genderRequirement;
    }

    public void setGenderRequirement(String genderRequirement) {
        this.genderRequirement = genderRequirement;
    }
}
