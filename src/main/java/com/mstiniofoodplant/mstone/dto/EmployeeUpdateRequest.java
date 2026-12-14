package com.mstiniofoodplant.mstone.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.mstiniofoodplant.mstone.enums.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
public class EmployeeUpdateRequest {
    @NotBlank
    private String employeeNumber;

    @NotBlank
    private String firstName;

    private String middleName;

    @NotBlank
    private String lastName;

    @JsonAlias({ "sex" })
    private Gender gender;

    @Email
    private String email;

    private UUID departmentId;
    private LocalDate hireDate;
    private String employmentStatus;
    @NotBlank
    private String role;
    private String contactNumber;

    @JsonAlias({ "employment_classification", "employmentclassification" })
    private String employmentClassification;

    @JsonAlias({ "ss_number", "ssNumber", "ss_no", "ssNo", "sss_number", "sssNumber", "sss_no", "sssNo", "ss", "sss" })
    private String ssNumber;

    @JsonAlias({ "tin", "tin_number", "tinNumber", "tin_no", "tinNo" })
    private String tin;

    @JsonAlias({ "philhealth_number", "philhealthNumber", "philhealth_no", "philhealthNo", "philhealth", "philHealthNumber", "philHealthNo" })
    private String philhealthNumber;
}
