package com.mstiniofoodplant.mstone.dto.production;

import com.mstiniofoodplant.mstone.enums.ProductionArea;
import com.mstiniofoodplant.mstone.enums.ProductionScheduleStation;

import java.util.List;

public class ProductionScheduleStationRosterDto {

    private ProductionArea area;
    private ProductionScheduleStation station;
    private String label;
    private int requiredCount;
    private int assignedCount;
    private int remainingCount;
    private int minMale;
    private int minFemale;
    private String genderRequirement;
    private boolean complete;
    private List<ProductionScheduleAssignmentResponse> members;

    public ProductionScheduleStationRosterDto() {
    }

    public ProductionArea getArea() {
        return area;
    }

    public void setArea(ProductionArea area) {
        this.area = area;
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

    public int getAssignedCount() {
        return assignedCount;
    }

    public void setAssignedCount(int assignedCount) {
        this.assignedCount = assignedCount;
    }

    public int getRemainingCount() {
        return remainingCount;
    }

    public void setRemainingCount(int remainingCount) {
        this.remainingCount = remainingCount;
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

    public boolean isComplete() {
        return complete;
    }

    public void setComplete(boolean complete) {
        this.complete = complete;
    }

    public List<ProductionScheduleAssignmentResponse> getMembers() {
        return members;
    }

    public void setMembers(List<ProductionScheduleAssignmentResponse> members) {
        this.members = members;
    }
}
