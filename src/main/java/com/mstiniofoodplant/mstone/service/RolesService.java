package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.RoleRequest;
import com.mstiniofoodplant.mstone.model.Roles;
import com.mstiniofoodplant.mstone.repository.RolesRepository;
import com.mstiniofoodplant.mstone.repository.User_RolesRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RolesService {

    private final RolesRepository rolesRepository;
    private final User_RolesRepository userRolesRepository;

    public RolesService(RolesRepository rolesRepository, User_RolesRepository userRolesRepository) {
        this.rolesRepository = rolesRepository;
        this.userRolesRepository = userRolesRepository;
    }

    @Transactional
    public Roles createRole(RoleRequest request) {
        String roleName = request.getRoleName().trim();

        if (rolesRepository.findByRoleName(roleName).isPresent()) {
            throw new IllegalArgumentException("Role name already exists");
        }

        Roles role = new Roles();
        role.setRoleName(roleName);
        role.setDescription(request.getDescription() == null
                ? null
                : request.getDescription().trim());

        // The database identity column assigns the next numeric ID.
        return rolesRepository.save(role);
    }

    @Transactional(readOnly = true)
    public List<Roles> getAllRoles() {
        return rolesRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Roles getRoleById(Long id) {
        return rolesRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));
    }

    @Transactional
    public void deleteRole(Long id) {
        Roles role = rolesRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));
        userRolesRepository.deleteByRoleId(id);
        rolesRepository.delete(role);
    }

    @Transactional(readOnly = true)
    public List<String> getRoleNames() {
        return rolesRepository.findAllByOrderByRoleNameAsc()
                .stream()
                .map(Roles::getRoleName)
                .collect(Collectors.toList());
    }
}
