package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.controller.AuthController;
import com.mstiniofoodplant.mstone.dto.AuthResponse;
import com.mstiniofoodplant.mstone.model.Users;
import com.mstiniofoodplant.mstone.model.Roles;
import com.mstiniofoodplant.mstone.model.User_Roles;
import com.mstiniofoodplant.mstone.repository.RolesRepository;
import com.mstiniofoodplant.mstone.repository.User_RolesRepository;
import com.mstiniofoodplant.mstone.security.JwtTokenProvider;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;
import java.time.LocalDateTime;

@Service
public class AuthService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserService userService;

    @Autowired
    private RolesRepository rolesRepository;

    @Autowired
    private User_RolesRepository userRolesRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private UserEmployeeService userEmployeeService;

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);


    @Transactional
    public AuthResponse registerUser(String email, String password, String username, String firstName, String lastName, String middleName, String role) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }

        logger.info("Attempting to register user: {}", email);

        // Check if user already exists
        Optional<Users> existingUser = userService.findByEmail(email);
        if (existingUser.isPresent()) {
            logger.warn("Registration failed - user already exists: {}", email);
            throw new IllegalArgumentException("Email already registered");
        }

        // Hash password
        String passwordHash = passwordEncoder.encode(password);

        // Create new user
        Users newUser = userService.createUser(email, username, firstName, lastName, middleName != null ? middleName : "", passwordHash);

        String requestedRole = role == null || role.trim().isEmpty() ? "Employee" : role.trim();
        Roles assignedRole = rolesRepository.findByRoleNameIgnoreCase(requestedRole)
                .or(() -> rolesRepository.findByRoleName(requestedRole))
                .orElseGet(() -> rolesRepository.findByRoleNameIgnoreCase("Employee")
                        .orElseThrow(() -> new IllegalArgumentException("Role not found: " + requestedRole)));
        User_Roles userRole = new User_Roles();
        userRole.setUserId(newUser.getId());
        userRole.setRoleId(assignedRole.getId());
        userRolesRepository.save(userRole);

        // Automatically link user_employees if employee profile with matching email exists
        userEmployeeService.findOrAutoLinkEmployee(newUser.getId(), newUser.getEmail());

        logger.info("User registered successfully: {} ({}) with role {}", email, newUser.getId(), assignedRole.getRoleName());

        // Generate JWT token
        java.util.List<String> assignedRoles = java.util.List.of(assignedRole.getRoleName());
        String jwtToken = jwtTokenProvider.generateToken(newUser.getId(), newUser.getEmail(), assignedRoles);
        long expirationTime = jwtTokenProvider.getExpirationTime();

        return AuthResponse.of(
                jwtToken,
                newUser.getId(),
                newUser.getEmail(),
                newUser.getFirstName(),
                assignedRole.getRoleName(),
                assignedRoles,
                expirationTime);
    }

    @Transactional
    public AuthResponse loginUser(String email, String password) {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        Users user = userService.findByEmail(email.trim())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!user.isActive() || user.isLocked()
                || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        user.setLastLogin(LocalDateTime.now());
        user.setFailedLoginAttempts(0);
        userService.save(user);

        java.util.List<String> assignedRoles = userRolesRepository.findAllByUserId(user.getId()).stream()
                .map(User_Roles::getRoleId)
                .filter(java.util.Objects::nonNull)
                .map(rolesRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(Roles::getRoleName)
                .filter(r -> r != null && !r.isBlank())
                .distinct()
                .toList();

        java.util.List<String> effectiveRoles = assignedRoles.isEmpty()
                ? java.util.List.of("Employee")
                : assignedRoles;

        String roleName = effectiveRoles.stream()
                .filter(com.mstiniofoodplant.mstone.security.CurrentUserResolver::isMatchingSuperUserRole)
                .findFirst()
                .orElse(effectiveRoles.get(0));

        String jwtToken = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), effectiveRoles);
        return AuthResponse.of(
                jwtToken,
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                roleName,
                effectiveRoles,
                jwtTokenProvider.getExpirationTime());
    }

    @Transactional
    public void changePassword(UUID userId, com.mstiniofoodplant.mstone.dto.ChangePasswordRequest request) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        if (request == null) {
            throw new IllegalArgumentException("Change password request cannot be null");
        }
        String currentPassword = request.getCurrentPassword();
        if (currentPassword == null || currentPassword.isEmpty()) {
            throw new IllegalArgumentException("Current password is required");
        }
        String newPassword = request.getNewPassword();
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("New password cannot be empty");
        }
        if (newPassword.length() < 6) {
            throw new IllegalArgumentException("New password must be at least 6 characters long");
        }
        if (request.getConfirmPassword() != null && !request.getConfirmPassword().isEmpty()) {
            if (!newPassword.equals(request.getConfirmPassword())) {
                throw new IllegalArgumentException("New password and confirmation password do not match");
            }
        }

        Users user = userService.getUserEntityById(userId);
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Incorrect current password");
        }
        if (passwordEncoder.matches(newPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("New password must be different from current password");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userService.save(user);

        logger.info("Password successfully changed for user ID: {}", userId);
    }

    @Transactional
    public void adminResetPassword(UUID targetUserId, String newPassword) {
        if (targetUserId == null) {
            throw new IllegalArgumentException("Target user ID cannot be null");
        }
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("New password cannot be empty");
        }
        if (newPassword.length() < 6) {
            throw new IllegalArgumentException("New password must be at least 6 characters long");
        }

        Users user = userService.getUserEntityById(targetUserId);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userService.save(user);

        logger.info("Password reset by administrator for user ID: {}", targetUserId);
    }
}
