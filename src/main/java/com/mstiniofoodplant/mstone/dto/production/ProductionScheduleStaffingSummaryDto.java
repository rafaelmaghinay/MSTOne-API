package com.mstiniofoodplant.mstone.dto.production;

public class ProductionScheduleStaffingSummaryDto {

    private int dirtyAreaAssigned;
    private int dirtyAreaRequired;
    private int cleanAreaAssigned;
    private int cleanAreaRequired;
    private int totalAssigned;
    private int totalRequired;
    private boolean fullyStaffed;

    public ProductionScheduleStaffingSummaryDto() {
    }

    public int getDirtyAreaAssigned() {
        return dirtyAreaAssigned;
    }

    public void setDirtyAreaAssigned(int dirtyAreaAssigned) {
        this.dirtyAreaAssigned = dirtyAreaAssigned;
    }

    public int getDirtyAreaRequired() {
        return dirtyAreaRequired;
    }

    public void setDirtyAreaRequired(int dirtyAreaRequired) {
        this.dirtyAreaRequired = dirtyAreaRequired;
    }

    public int getCleanAreaAssigned() {
        return cleanAreaAssigned;
    }

    public void setCleanAreaAssigned(int cleanAreaAssigned) {
        this.cleanAreaAssigned = cleanAreaAssigned;
    }

    public int getCleanAreaRequired() {
        return cleanAreaRequired;
    }

    public void setCleanAreaRequired(int cleanAreaRequired) {
        this.cleanAreaRequired = cleanAreaRequired;
    }

    public int getTotalAssigned() {
        return totalAssigned;
    }

    public void setTotalAssigned(int totalAssigned) {
        this.totalAssigned = totalAssigned;
    }

    public int getTotalRequired() {
        return totalRequired;
    }

    public void setTotalRequired(int totalRequired) {
        this.totalRequired = totalRequired;
    }

    public boolean isFullyStaffed() {
        return fullyStaffed;
    }

    public void setFullyStaffed(boolean fullyStaffed) {
        this.fullyStaffed = fullyStaffed;
    }
}
