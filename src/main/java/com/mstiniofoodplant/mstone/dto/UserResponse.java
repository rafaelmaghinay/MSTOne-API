package com.mstiniofoodplant.mstone.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private UUID id;
    private String username;
    private String email;
    private String firstName;
    private String middleName;
    private String lastName;
    private String role;
    private java.util.List<String> roles;
    private boolean active;
    private boolean locked;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public UserResponse(UUID id, String username, String email, String firstName, String middleName, String lastName, String role, boolean active, boolean locked, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.middleName = middleName;
        this.lastName = lastName;
        this.role = role;
        this.roles = role != null ? java.util.List.of(role) : java.util.List.of();
        this.active = active;
        this.locked = locked;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @JsonProperty("access_type")
    public String getAccessType() {
        return role;
    }

    @JsonProperty("first_name")
    public String getFirstNameSnakeCase() {
        return firstName;
    }

    @JsonProperty("middle_name")
    public String getMiddleNameSnakeCase() {
        return middleName;
    }

    @JsonProperty("last_name")
    public String getLastNameSnakeCase() {
        return lastName;
    }

    @JsonProperty("is_active")
    public boolean getIsActiveSnakeCase() {
        return active;
    }

    @JsonProperty("is_locked")
    public boolean getIsLockedSnakeCase() {
        return locked;
    }
}
