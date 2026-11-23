package com.mstiniofoodplant.mstone.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UserUpdateRequest {
    private String username;
    private String email;
    private String firstName;
    private String middleName;
    private String lastName;

    @JsonAlias({ "role", "roleName", "role_name", "access_type", "user_role", "userRole" })
    private String role;

    @JsonAlias({ "roleId", "role_id" })
    private Long roleId;

    @JsonAlias({ "roles", "roleNames", "role_names", "user_roles", "userRoles" })
    private List<String> roles;

    @JsonAlias({ "roleIds", "role_ids" })
    private List<Long> roleIds;

    @JsonAlias({ "action", "mode", "operation" })
    private String action;

    @JsonAlias({ "oldRole", "old_role", "oldRoleName", "old_role_name" })
    private String oldRole;

    @JsonAlias({ "oldRoleId", "old_role_id" })
    private Long oldRoleId;

    @JsonAlias({ "addRole", "add_role" })
    private String addRole;

    @JsonAlias({ "addRoleId", "add_role_id" })
    private Long addRoleId;

    @JsonAlias({ "addRoles", "add_roles" })
    private List<String> addRoles;

    @JsonAlias({ "addRoleIds", "add_role_ids" })
    private List<Long> addRoleIds;

    @JsonAlias({ "removeRole", "remove_role" })
    private String removeRole;

    @JsonAlias({ "removeRoleId", "remove_role_id" })
    private Long removeRoleId;

    @JsonAlias({ "removeRoles", "remove_roles" })
    private List<String> removeRoles;

    @JsonAlias({ "removeRoleIds", "remove_role_ids" })
    private List<Long> removeRoleIds;

    @JsonAlias({ "append", "is_append", "isAppend" })
    private Boolean append;

    @JsonAlias({ "isActive", "is_active", "active" })
    private Boolean active;

    @JsonAlias({ "isLocked", "is_locked", "locked" })
    private Boolean locked;
}
