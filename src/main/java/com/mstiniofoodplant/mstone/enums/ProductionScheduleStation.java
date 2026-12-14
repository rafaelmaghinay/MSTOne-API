package com.mstiniofoodplant.mstone.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Arrays;

public enum ProductionScheduleStation {

    // ================= DIRTY AREA (22 stations, 40 heads) =================
    RECEIVING_HANGING(ProductionArea.DIRTY_AREA, "Receiving / Hanging", 4, 4, 0),
    SLITTING(ProductionArea.DIRTY_AREA, "Slitting", 1, 1, 0),
    VENT_OPENING(ProductionArea.DIRTY_AREA, "Vent Opening", 1, 0, 1),
    BACK_SLIT(ProductionArea.DIRTY_AREA, "Back Slit", 1, 0, 1),
    CROPS_LOOSENING(ProductionArea.DIRTY_AREA, "Crops Loosening", 1, 0, 1),
    BLOOD_COLLECTOR(ProductionArea.DIRTY_AREA, "Blood Collector", 1, 1, 0),
    VISCERA_PULLOUT(ProductionArea.DIRTY_AREA, "Viscera Pullout", 2, 2, 0),
    LIVER_HEART(ProductionArea.DIRTY_AREA, "Liver / Heart", 1, 0, 1),
    SPLEEN(ProductionArea.DIRTY_AREA, "Spleen", 1, 0, 1),
    BILE_REMOVER(ProductionArea.DIRTY_AREA, "Bile Remover", 1, 0, 1),
    GIZZARD_PROVEN_CROPS(ProductionArea.DIRTY_AREA, "Gizzard / Proven / Crops", 1, 0, 1),
    ENTRAILS_CUTTING(ProductionArea.DIRTY_AREA, "Entrails Cutting", 2, 0, 2),
    LUNGS_REMOVAL(ProductionArea.DIRTY_AREA, "Lungs Removal", 2, 0, 0),
    CARCASS_INSPECTION(ProductionArea.DIRTY_AREA, "Carcass Inspection", 2, 0, 2),
    HOCK_CUTTING(ProductionArea.DIRTY_AREA, "Hock Cutting", 2, 2, 0),
    INTESTINE(ProductionArea.DIRTY_AREA, "Intestine", 3, 0, 0),
    GIZZARD_PEELER(ProductionArea.DIRTY_AREA, "Gizzard Peeler", 2, 0, 0),
    PROVEN_SLICER(ProductionArea.DIRTY_AREA, "Proven Slicer", 3, 0, 0),
    CONVEYOR_MAN_DIRTY(ProductionArea.DIRTY_AREA, "Conveyor Man (Dirty)", 2, 2, 0),
    FEET_AND_HEAD_PLUCKER(ProductionArea.DIRTY_AREA, "Feet and Head Plucker", 1, 1, 0),
    WEIGHING_RECORDER_DIRTY(ProductionArea.DIRTY_AREA, "Weighing / Recorder (Dirty)", 3, 0, 3),
    BLANCHING(ProductionArea.DIRTY_AREA, "Blanching", 3, 1, 0),

    // ================= CLEAN AREA (8 stations, 19 heads) =================
    DRIPPING_LINE(ProductionArea.CLEAN_AREA, "Dripping Line", 2, 2, 0),
    SORTING_WEIGHING(ProductionArea.CLEAN_AREA, "Sorting / Weighing", 2, 0, 2),
    RECORDER_CLEAN(ProductionArea.CLEAN_AREA, "Recorder (Clean)", 2, 0, 2),
    STOCK_CUSTODIAN(ProductionArea.CLEAN_AREA, "Stock Custodian", 2, 2, 0),
    ICE_MAN(ProductionArea.CLEAN_AREA, "Ice Man", 3, 3, 0),
    SORTING(ProductionArea.CLEAN_AREA, "Sorting", 2, 0, 0),
    DISPATCH(ProductionArea.CLEAN_AREA, "Dispatch", 2, 0, 0),
    SANITATION_TEAM(ProductionArea.CLEAN_AREA, "Sanitation Team", 4, 0, 0);

    private final ProductionArea area;
    private final String label;
    private final int requiredCount;
    private final int minMale;
    private final int minFemale;

    ProductionScheduleStation(ProductionArea area, String label, int requiredCount, int minMale, int minFemale) {
        this.area = area;
        this.label = label;
        this.requiredCount = requiredCount;
        this.minMale = minMale;
        this.minFemale = minFemale;
    }

    public ProductionArea getArea() {
        return area;
    }

    public String getLabel() {
        return label;
    }

    public int getRequiredCount() {
        return requiredCount;
    }

    public int getMinMale() {
        return minMale;
    }

    public int getMinFemale() {
        return minFemale;
    }

    public String getGenderRequirement() {
        if (minMale == requiredCount) {
            return "MALE_ONLY";
        }
        if (minFemale == requiredCount) {
            return "FEMALE_ONLY";
        }
        if (minMale > 0) {
            return "AT_LEAST_" + minMale + "_MALE";
        }
        if (minFemale > 0) {
            return "AT_LEAST_" + minFemale + "_FEMALE";
        }
        return "ANY";
    }

    public static int totalRequiredForArea(ProductionArea area) {
        return Arrays.stream(values())
                .filter(s -> s.area == area)
                .mapToInt(ProductionScheduleStation::getRequiredCount)
                .sum();
    }

    public static int totalRequiredAll() {
        return Arrays.stream(values())
                .mapToInt(ProductionScheduleStation::getRequiredCount)
                .sum();
    }

    @JsonCreator
    public static ProductionScheduleStation fromValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String normalized = value.trim().toUpperCase().replace('-', '_').replace(' ', '_');
        for (ProductionScheduleStation station : values()) {
            if (station.name().equals(normalized)) {
                return station;
            }
        }
        throw new IllegalArgumentException("Invalid production schedule station: '" + value + "'");
    }
}
