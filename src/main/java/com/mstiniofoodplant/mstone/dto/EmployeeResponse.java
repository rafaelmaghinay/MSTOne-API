package com.mstiniofoodplant.mstone.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mstiniofoodplant.mstone.enums.Gender;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class EmployeeResponse {
    private UUID id;
    private String employeeNumber;
    private String firstName;
    private String middleName;
    private String lastName;
    private Gender gender;
    private String email;
    private String deptName;
    private LocalDate hireDate;
    private String employmentStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String role;
    private String contactNumber;
    private String employmentClassification;
    private String ssNumber;
    private String tin;
    private String philhealthNumber;

    @JsonProperty("employment_classification")
    public String getEmploymentClassificationSnakeCase() {
        return employmentClassification;
    }

    @JsonProperty("ss_number")
    public String getSsNumberSnakeCase() {
        return ssNumber;
    }

    @JsonProperty("sss_number")
    public String getSssNumberSnakeCase() {
        return ssNumber;
    }

    @JsonProperty("tin_number")
    public String getTinNumberSnakeCase() {
        return tin;
    }

    @JsonProperty("philhealth_number")
    public String getPhilhealthNumberSnakeCase() {
        return philhealthNumber;
    }
}
