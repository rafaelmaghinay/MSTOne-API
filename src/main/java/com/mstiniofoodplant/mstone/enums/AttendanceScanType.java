package com.mstiniofoodplant.mstone.enums;

public enum AttendanceScanType {
    TIME_IN,
    BREAK_OUT,
    BREAK_IN,
    TIME_OUT;

    /**
     * GMP hygiene checks apply only on entry scans (TIME_IN and BREAK_IN).
     */
    public boolean isEntryScan() {
        return this == TIME_IN || this == BREAK_IN;
    }
}
