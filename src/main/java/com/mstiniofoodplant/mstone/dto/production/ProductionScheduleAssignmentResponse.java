package com.mstiniofoodplant.mstone.dto.production;

import com.mstiniofoodplant.mstone.enums.Gender;
import com.mstiniofoodplant.mstone.enums.ProductionArea;
import com.mstiniofoodplant.mstone.enums.ProductionScheduleStation;

import java.util.UUID;

public class ProductionScheduleAssignmentResponse {

    private UUID id;
    private ProductionArea area;
    private String areaLabel;
    private ProductionScheduleStation station;
    private String stationLabel;
    private UUID employeeId;
    private String employeeNumber;
    private String employeeName;
    private Gender employeeGender;

    public ProductionScheduleAssignmentResponse() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public String getStationLabel() {
        return stationLabel;
    }

    public void setStationLabel(String stationLabel) {
        this.stationLabel = stationLabel;
    }

    public UUID getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(UUID employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeNumber() {
        return employeeNumber;
    }

    public void setEmployeeNumber(String employeeNumber) {
        this.employeeNumber = employeeNumber;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public Gender getEmployeeGender() {
        return employeeGender;
    }

    public void setEmployeeGender(Gender employeeGender) {
        this.employeeGender = employeeGender;
    }
}
