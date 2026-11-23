package com.mstiniofoodplant.mstone.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleRequest {

    @NotBlank(message = "Role name is required")
    @Size(max = 50, message = "Role name must not exceed 50 characters")
    @JsonAlias({ "rolename", "role_name", "access_type", "accesstype" })
    private String roleName;

    @Size(max = 255, message = "Role description must not exceed 255 characters")
    private String description;
}
