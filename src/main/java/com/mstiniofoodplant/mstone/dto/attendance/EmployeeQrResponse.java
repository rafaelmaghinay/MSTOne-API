package com.mstiniofoodplant.mstone.dto.attendance;

import java.util.UUID;

public class EmployeeQrResponse {

    private UUID employeeId;
    private String employeeNumber;
    private String employeeName;
    private String departmentName;
    private String role;
    private String employmentStatus;
    private String qrToken;

    public EmployeeQrResponse() {
    }

    public EmployeeQrResponse(
            UUID employeeId,
            String employeeNumber,
            String employeeName,
            String departmentName,
            String role,
            String employmentStatus,
            String qrToken) {
        this.employeeId = employeeId;
        this.employeeNumber = employeeNumber;
        this.employeeName = employeeName;
        this.departmentName = departmentName;
        this.role = role;
        this.employmentStatus = employmentStatus;
        this.qrToken = qrToken;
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

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getEmploymentStatus() {
        return employmentStatus;
    }

    public void setEmploymentStatus(String employmentStatus) {
        this.employmentStatus = employmentStatus;
    }

    public String getQrToken() {
        return qrToken;
    }

    public void setQrToken(String qrToken) {
        this.qrToken = qrToken;
    }
}
