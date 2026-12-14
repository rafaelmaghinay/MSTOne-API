package com.mstiniofoodplant.mstone.enums;

public enum ProductionArea {
    DIRTY_AREA("Dirty Area"),
    CLEAN_AREA("Clean Area");

    private final String label;

    ProductionArea(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
