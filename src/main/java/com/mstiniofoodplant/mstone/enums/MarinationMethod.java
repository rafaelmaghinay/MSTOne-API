package com.mstiniofoodplant.mstone.enums;

public enum MarinationMethod {
    TUMBLER_PREPARATION(6, "Release to Tumbler"),
    RUBBED_MARINATION(8, "Release to Next Processing Stage");

    private final int curingDurationHours;
    private final String nextProcess;

    MarinationMethod(int curingDurationHours, String nextProcess) {
        this.curingDurationHours = curingDurationHours;
        this.nextProcess = nextProcess;
    }

    public int getCuringDurationHours() {
        return curingDurationHours;
    }

    public String getNextProcess() {
        return nextProcess;
    }
}
