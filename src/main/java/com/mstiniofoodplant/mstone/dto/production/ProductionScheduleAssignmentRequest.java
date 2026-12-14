package com.mstiniofoodplant.mstone.dto.production;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.mstiniofoodplant.mstone.enums.ProductionScheduleStation;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class ProductionScheduleAssignmentRequest {

    @NotNull(message = "Station is required")
    private ProductionScheduleStation station;

    @NotNull(message = "Employee ID is required")
    @JsonAlias({ "employee_id" })
    private UUID employeeId;

    public ProductionScheduleAssignmentRequest() {
    }

    public ProductionScheduleAssignmentRequest(ProductionScheduleStation station, UUID employeeId) {
        this.station = station;
        this.employeeId = employeeId;
    }

    public ProductionScheduleStation getStation() {
        return station;
    }

    public void setStation(ProductionScheduleStation station) {
        this.station = station;
    }

    public UUID getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(UUID employeeId) {
        this.employeeId = employeeId;
    }
}
