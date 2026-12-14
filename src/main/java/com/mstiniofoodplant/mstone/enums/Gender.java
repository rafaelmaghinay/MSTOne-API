package com.mstiniofoodplant.mstone.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Gender {
    MALE,
    FEMALE;

    @JsonCreator
    public static Gender fromValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String normalized = value.trim().toUpperCase();
        if ("MALE".equals(normalized) || "M".equals(normalized)) {
            return MALE;
        }
        if ("FEMALE".equals(normalized) || "F".equals(normalized)) {
            return FEMALE;
        }
        throw new IllegalArgumentException("Invalid gender '" + value + "'. Allowed values: MALE, FEMALE");
    }
}
