package com.mstiniofoodplant.mstone.dto.inventory;

import java.util.List;
import java.util.UUID;

public record StockIssuanceLookupsResponse(
        List<EmployeeOption> employees,
        List<DepartmentOption> departments) {

    public record EmployeeOption(UUID id, String employeeNumber, String firstName, String lastName) {
    }

    public record DepartmentOption(UUID id, String deptName) {
    }
}
