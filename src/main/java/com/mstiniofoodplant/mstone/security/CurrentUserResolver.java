package com.mstiniofoodplant.mstone.security;

import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.Roles;
import com.mstiniofoodplant.mstone.model.User_Roles;
import com.mstiniofoodplant.mstone.model.Users;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.RolesRepository;
import com.mstiniofoodplant.mstone.repository.User_RolesRepository;
import com.mstiniofoodplant.mstone.repository.UsersRepository;
import com.mstiniofoodplant.mstone.service.UserEmployeeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class CurrentUserResolver {

    private final JwtTokenProvider jwtTokenProvider;
    private final UserEmployeeService userEmployeeService;
    private final EmployeesRepository employeesRepository;
    private final UsersRepository usersRepository;
    private final User_RolesRepository userRolesRepository;
    private final RolesRepository rolesRepository;

    public CurrentUserResolver(
            JwtTokenProvider jwtTokenProvider,
            UserEmployeeService userEmployeeService,
            EmployeesRepository employeesRepository,
            UsersRepository usersRepository,
            User_RolesRepository userRolesRepository,
            RolesRepository rolesRepository) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.userEmployeeService = userEmployeeService;
        this.employeesRepository = employeesRepository;
        this.usersRepository = usersRepository;
        this.userRolesRepository = userRolesRepository;
        this.rolesRepository = rolesRepository;
    }

    /**
     * Extracts and strips the Bearer JWT token from the Authorization header.
     */
    private String extractJwtToken(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7).trim();
        }
        return null;
    }

    /**
     * Resolves the current employee strictly for the authenticated JWT user.
     * First checks user_employees mapping, and if not yet linked, matches by the
     * authenticated user's email against employees.email (and auto-links in
     * user_employees).
     * Fails with AccessDeniedException (401/403) if JWT is missing/invalid,
     * or IllegalArgumentException (400) if no employee profile is linked.
     */
    public Employees resolveCurrentEmployee(HttpServletRequest request) {
        String token = extractJwtToken(request);
        if (token == null || !jwtTokenProvider.validateToken(token)) {
            throw new AccessDeniedException("Authentication required: Missing or invalid JWT Bearer token");
        }

        UUID userId = jwtTokenProvider.getUserIdFromToken(token);
        String email = jwtTokenProvider.getEmailFromToken(token);

        return userEmployeeService.findOrAutoLinkEmployee(userId, email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No employee profile linked to user account (" + (email != null ? email : userId) + ")."));
    }

    /**
     * Resolves the current user ID strictly from the authenticated JWT token.
     * Fails with AccessDeniedException if token is missing or invalid.
     */
    public UUID resolveCurrentUserId(HttpServletRequest request) {
        String token = extractJwtToken(request);
        if (token != null && jwtTokenProvider.validateToken(token)) {
            return jwtTokenProvider.getUserIdFromToken(token);
        }
        throw new AccessDeniedException("Authentication required: Missing or invalid JWT Bearer token");
    }

    /**
     * Resolves the primary role name of the caller (e.g. "System Admin",
     * "Employee", "ADMIN")
     * strictly from the authenticated user's database role assignments.
     */
    public String resolveCurrentUserRole(HttpServletRequest request) {
        UUID userId = resolveCurrentUserId(request);
        java.util.List<User_Roles> userRoles = userRolesRepository.findAllByUserId(userId);

        // 1. Check if user has a superuser role
        for (User_Roles ur : userRoles) {
            if (ur.getRoleId() != null) {
                Optional<Roles> role = rolesRepository.findById(ur.getRoleId());
                if (role.isPresent() && isMatchingSuperUserRole(role.get().getRoleName())) {
                    return role.get().getRoleName();
                }
            }
        }

        // 2. Return first role assigned if any
        for (User_Roles ur : userRoles) {
            if (ur.getRoleId() != null) {
                Optional<Roles> role = rolesRepository.findById(ur.getRoleId());
                if (role.isPresent()) {
                    return role.get().getRoleName();
                }
            }
        }

        return "Employee";
    }

    /**
     * Resolves all normalized roles for the current authenticated user.
     * Always includes "EMPLOYEE". If the user is a superuser, includes all
     * functional roles.
     */
    public java.util.Set<String> resolveCurrentUserRoles(HttpServletRequest request) {
        java.util.Set<String> roles = new java.util.HashSet<>();
        roles.add("EMPLOYEE");

        try {
            UUID userId = resolveCurrentUserId(request);
            java.util.List<User_Roles> userRoles = userRolesRepository.findAllByUserId(userId);
            boolean isSuper = false;

            for (User_Roles ur : userRoles) {
                if (ur.getRoleId() != null) {
                    Optional<Roles> role = rolesRepository.findById(ur.getRoleId());
                    if (role.isPresent()) {
                        String name = role.get().getRoleName();
                        if (isMatchingSuperUserRole(name)) {
                            isSuper = true;
                        }
                        String normalized = normalizeFunctionalRole(name);
                        if (normalized != null) {
                            roles.add(normalized);
                        }
                    }
                }
            }

            if (isSuper) {
                roles.add("SUPERUSER");
                roles.add("ADMIN");
                roles.add("CEO");
                roles.add("COO");
                roles.add("HR");
                roles.add("SUPERVISOR");
                roles.add("PRODUCTION_SUPERVISOR");
                roles.add("LINE_LEADER");
                roles.add("QA");
                roles.add("INVENTORY");
                roles.add("STOCK_CUSTODIAN");
                roles.add("FINANCE");
                roles.add("GMP_CHECKER");
                roles.add("SECURITY_GUARD");
                roles.add("PROJECT_MANAGER");
            }
        } catch (AccessDeniedException ignored) {
            // Unauthenticated or anonymous
        }

        return roles;
    }

    public static String normalizeFunctionalRole(String roleName) {
        if (roleName == null)
            return null;
        String raw = roleName.trim().toUpperCase().replaceAll("[\\s_\\-]+", "");
        if (raw.equals("CEO"))
            return "CEO";
        if (raw.equals("COO"))
            return "COO";
        if (raw.equals("HR") || raw.equals("HRADMIN") || raw.equals("HUMANRESOURCES"))
            return "HR";
        if (raw.equals("PRODUCTIONSUPERVISOR"))
            return "PRODUCTION_SUPERVISOR";
        if (raw.equals("SUPERVISOR"))
            return "SUPERVISOR";
        if (raw.equals("LINELEADER"))
            return "LINE_LEADER";
        if (raw.equals("QA") || raw.equals("QAPERSONNEL") || raw.equals("QUALITYASSURANCE"))
            return "QA";
        if (raw.equals("INVENTORY") || raw.equals("WAREHOUSE") || raw.equals("INVENTORYMANAGER"))
            return "INVENTORY";
        if (raw.equals("STOCKCUSTODIAN") || raw.equals("CUSTODIAN") || raw.equals("BIRDSTOCKCUSTODIAN"))
            return "STOCK_CUSTODIAN";
        if (raw.equals("FINANCE") || raw.equals("ACCOUNTING"))
            return "FINANCE";
        if (raw.equals("PURCHASING"))
            return "PURCHASING";
        if (raw.equals("GMPCHECKER") || raw.equals("GMP"))
            return "GMP_CHECKER";
        if (raw.equals("SECURITYGUARD") || raw.equals("GUARD") || raw.equals("GATEGUARD") || raw.equals("SECURITY"))
            return "SECURITY_GUARD";
        if (raw.equals("PROJECTMANAGER") || raw.equals("PM"))
            return "PROJECT_MANAGER";
        if (raw.equals("EMPLOYEE"))
            return "EMPLOYEE";
        if (isMatchingSuperUserRole(roleName))
            return "SUPERUSER";
        return roleName.trim().toUpperCase();
    }

    /**
     * Returns true if caller has "System Admin", "ADMIN", or equivalent superuser
     * role
     * assigned in the database.
     */
    public boolean isSuperUser(HttpServletRequest request) {
        try {
            UUID userId = resolveCurrentUserId(request);
            java.util.List<User_Roles> userRoles = userRolesRepository.findAllByUserId(userId);
            for (User_Roles ur : userRoles) {
                if (ur.getRoleId() != null) {
                    Optional<Roles> role = rolesRepository.findById(ur.getRoleId());
                    if (role.isPresent() && isMatchingSuperUserRole(role.get().getRoleName())) {
                        return true;
                    }
                }
            }
            return false;
        } catch (AccessDeniedException ignored) {
            return false;
        }
    }

    /**
     * Normalizes role string to match superuser roles regardless of casing, spaces,
     * underscores, or hyphens.
     */
    public static boolean isMatchingSuperUserRole(String roleName) {
        if (roleName == null)
            return false;
        String normalized = roleName.trim().toLowerCase().replaceAll("[\\s_\\-]+", "");
        return normalized.equals("systemadmin") ||
                normalized.equals("systemadministrator") ||
                normalized.equals("admin") ||
                normalized.equals("superuser") ||
                normalized.equals("hradmin");
    }

    /**
     * Enforces that regular "Employee" accounts cannot access administrative /
     * privileged operations.
     * System Admin has full unrestricted bypass across all features.
     */
    public void requirePrivilegedAccess(HttpServletRequest request, String operationDescription) {
        if (!isSuperUser(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription + " is restricted. Your role ("
                    + role + ") does not have permission.");
        }
    }

    /**
     * Checks if caller has HR management privileges (System Admin, ADMIN, HR, HR
     * Admin, CEO, COO).
     */
    public boolean hasHrManageAccess(HttpServletRequest request) {
        if (isSuperUser(request))
            return true;
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("HR") ||
                roles.contains("CEO") ||
                roles.contains("COO");
    }

    public void requireHrManageAccess(HttpServletRequest request, String operationDescription) {
        if (!hasHrManageAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription
                    + " is restricted to HR or Management. Your role (" + role + ") does not have permission.");
        }
    }

    /**
     * Checks if caller has inventory management privileges (System Admin, ADMIN,
     * CEO, COO, Inventory).
     */
    public boolean hasInventoryManageAccess(HttpServletRequest request) {
        if (isSuperUser(request))
            return true;
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("CEO") ||
                roles.contains("COO") ||
                roles.contains("INVENTORY");
    }

    /**
     * Checks if caller has inventory view privileges (System Admin, ADMIN, CEO,
     * COO, Inventory, Purchasing, Supervisor, Finance).
     */
    public boolean hasInventoryViewAccess(HttpServletRequest request) {
        if (hasInventoryManageAccess(request))
            return true;
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("PURCHASING") ||
                roles.contains("SUPERVISOR") ||
                roles.contains("FINANCE") ||
                roles.contains("PROJECT_MANAGER");
    }

    public void requireInventoryManageAccess(HttpServletRequest request, String operationDescription) {
        if (!hasInventoryManageAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription + " is restricted. Your role ("
                    + role + ") does not have permission.");
        }
    }

    public void requireInventoryViewAccess(HttpServletRequest request, String operationDescription) {
        if (!hasInventoryViewAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription + " is restricted. Your role ("
                    + role + ") does not have permission.");
        }
    }

    /**
     * Checks if caller can view the Projects & Engineering module.
     * Reuses existing roles (all authenticated staff with valid JWT can view
     * projects).
     */
    public boolean hasProjectViewAccess(HttpServletRequest request) {
        try {
            resolveCurrentUserId(request);
            return true;
        } catch (AccessDeniedException e) {
            return false;
        }
    }

    public void requireProjectViewAccess(HttpServletRequest request, String operationDescription) {
        if (!hasProjectViewAccess(request)) {
            throw new AccessDeniedException(
                    "Access denied: " + operationDescription + " is restricted. Authentication required.");
        }
    }

    /**
     * Checks if caller can create/edit projects, phases, progress, and submit
     * material requests.
     * Existing roles: Superuser/Admin, CEO, COO, Inventory, Supervisor, Production
     * Supervisor.
     * Future PROJECT_MANAGER role can be added here in one line.
     */
    public boolean hasProjectManageAccess(HttpServletRequest request) {
        if (hasInventoryManageAccess(request)) {
            return true;
        }
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("SUPERVISOR") ||
                roles.contains("PRODUCTION_SUPERVISOR") ||
                roles.contains("PROJECT_MANAGER");
    }

    public void requireProjectManageAccess(HttpServletRequest request, String operationDescription) {
        if (!hasProjectManageAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription + " is restricted. Your role ("
                    + role + ") does not have permission.");
        }
    }

    /**
     * Checks if caller can release/reject/receive returns for project material
     * requests
     * or bypass requests with Direct Warehouse Release.
     */
    public boolean hasProjectWarehouseReleaseAccess(HttpServletRequest request) {
        return hasInventoryManageAccess(request);
    }

    public void requireProjectWarehouseReleaseAccess(HttpServletRequest request, String operationDescription) {
        requireInventoryManageAccess(request, operationDescription);
    }

    /**
     * Checks if caller can inspect and mark a project as COMPLETED.
     * Existing roles: Superuser/Admin, CEO, COO (plus future PROJECT_MANAGER).
     */
    public boolean hasProjectInspectionAccess(HttpServletRequest request) {
        if (isSuperUser(request)) {
            return true;
        }
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("CEO") ||
                roles.contains("COO") ||
                roles.contains("PROJECT_MANAGER");
    }

    public void requireProjectInspectionAccess(HttpServletRequest request, String operationDescription) {
        if (!hasProjectInspectionAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription
                    + " is restricted to Management / Inspectors. Your role (" + role + ") does not have permission.");
        }
    }

    /**
     * Checks if caller has read-only access to the Inventory Item Masterlist
     * (GET /api/inventory/items and GET /api/inventory/items/{id}).
     * Allowed: All authenticated roles (strictly read-only on item masterlist,
     * without granting access to other inventory endpoints).
     */
    public boolean hasInventoryItemMasterlistReadAccess(HttpServletRequest request) {
        try {
            resolveCurrentUserId(request);
            return true;
        } catch (AccessDeniedException e) {
            return false;
        }
    }

    public void requireInventoryItemMasterlistReadAccess(HttpServletRequest request, String operationDescription) {
        try {
            resolveCurrentUserId(request);
        } catch (AccessDeniedException e) {
            throw new AccessDeniedException(
                    "Access denied: " + operationDescription + " is restricted. Authentication required.");
        }
    }

    /**
     * Checks if caller has production scheduling privileges (System Admin,
     * Production Supervisor, Supervisor, CEO, COO).
     */
    public boolean hasProductionScheduleAccess(HttpServletRequest request) {
        if (isSuperUser(request))
            return true;
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("PRODUCTION_SUPERVISOR") ||
                roles.contains("SUPERVISOR") ||
                roles.contains("CEO") ||
                roles.contains("COO");
    }

    public void requireProductionScheduleAccess(HttpServletRequest request, String operationDescription) {
        if (!hasProductionScheduleAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription + " is restricted. Your role ("
                    + role + ") does not have permission.");
        }
    }

    /**
     * Checks if caller has production operational privileges (Line Leader,
     * Production Supervisor, Supervisor, System Admin, CEO, COO).
     */
    public boolean hasProductionOperateAccess(HttpServletRequest request) {
        if (isSuperUser(request))
            return true;
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("LINE_LEADER") ||
                roles.contains("PRODUCTION_SUPERVISOR") ||
                roles.contains("SUPERVISOR") ||
                roles.contains("CEO") ||
                roles.contains("COO");
    }

    public void requireProductionOperateAccess(HttpServletRequest request, String operationDescription) {
        if (!hasProductionOperateAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription + " is restricted. Your role ("
                    + role + ") does not have permission.");
        }
    }

    /**
     * Checks if caller has production validation privileges (Production Supervisor,
     * Supervisor, System Admin, CEO, COO).
     */
    public boolean hasProductionValidationAccess(HttpServletRequest request) {
        if (isSuperUser(request))
            return true;
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("PRODUCTION_SUPERVISOR") ||
                roles.contains("SUPERVISOR") ||
                roles.contains("CEO") ||
                roles.contains("COO");
    }

    public void requireProductionValidationAccess(HttpServletRequest request, String operationDescription) {
        if (!hasProductionValidationAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription + " is restricted. Your role ("
                    + role + ") does not have permission.");
        }
    }

    /**
     * Checks if caller has production view privileges.
     */
    public boolean hasProductionViewAccess(HttpServletRequest request) {
        if (hasProductionOperateAccess(request))
            return true;
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("QA") ||
                roles.contains("INVENTORY") ||
                roles.contains("STOCK_CUSTODIAN");
    }

    public void requireProductionViewAccess(HttpServletRequest request, String operationDescription) {
        if (!hasProductionViewAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription + " is restricted. Your role ("
                    + role + ") does not have permission.");
        }
    }

    /**
     * Checks if caller has QA recording privileges (QA Personnel, Quality
     * Assurance, Production Supervisor, Supervisor, System Admin, CEO, COO).
     */
    public boolean hasProductionQaAccess(HttpServletRequest request) {
        if (isSuperUser(request))
            return true;
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("QA") ||
                roles.contains("PRODUCTION_SUPERVISOR") ||
                roles.contains("SUPERVISOR") ||
                roles.contains("CEO") ||
                roles.contains("COO");
    }

    public void requireProductionQaAccess(HttpServletRequest request, String operationDescription) {
        if (!hasProductionQaAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription + " is restricted. Your role ("
                    + role + ") does not have permission.");
        }
    }

    // =========================================================================
    // BIRD STOCK CUSTODY PERMISSIONS (PHASE 10B)
    // =========================================================================

    /**
     * View Bird Stock Custody balances, movements, receipts, releases, counts, and
     * reports.
     * Allowed: Stock Custodian, Production Supervisor, Supervisor, QA, Line Leader,
     * Inventory, COO, CEO, System Admin.
     */
    public boolean hasCustodyViewAccess(HttpServletRequest request) {
        if (isSuperUser(request))
            return true;
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("STOCK_CUSTODIAN") ||
                roles.contains("PRODUCTION_SUPERVISOR") ||
                roles.contains("SUPERVISOR") ||
                roles.contains("QA") ||
                roles.contains("LINE_LEADER") ||
                roles.contains("INVENTORY") ||
                roles.contains("COO") ||
                roles.contains("CEO");
    }

    public void requireCustodyViewAccess(HttpServletRequest request, String operationDescription) {
        if (!hasCustodyViewAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription + " is restricted. Your role ("
                    + role + ") does not have permission.");
        }
    }

    /**
     * Operational custody actions: receive stock, confirm production handover
     * physical receipt,
     * release/dispatch stock, transfer between locations, record physical counts,
     * submit adjustment requests.
     * Allowed: Stock Custodian, System Admin (COO/CEO, Production Supervisor, QA
     * have view-only access to physical custody operations).
     */
    public boolean hasCustodyOperateAccess(HttpServletRequest request) {
        if (isSuperUser(request))
            return true;
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("STOCK_CUSTODIAN");
    }

    public void requireCustodyOperateAccess(HttpServletRequest request, String operationDescription) {
        if (!hasCustodyOperateAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription
                    + " is restricted to Stock Custodian. Your role (" + role + ") does not have permission.");
        }
    }

    /**
     * Initiate a production-to-custody handover from a validated production order.
     * Allowed: Production Supervisor, Supervisor, Stock Custodian, System Admin.
     */
    public boolean hasCustodyHandoverInitiateAccess(HttpServletRequest request) {
        if (isSuperUser(request))
            return true;
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("PRODUCTION_SUPERVISOR") ||
                roles.contains("SUPERVISOR") ||
                roles.contains("STOCK_CUSTODIAN");
    }

    public void requireCustodyHandoverInitiateAccess(HttpServletRequest request, String operationDescription) {
        if (!hasCustodyHandoverInitiateAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription
                    + " is restricted to Production Supervisor or Stock Custodian. Your role (" + role
                    + ") does not have permission.");
        }
    }

    /**
     * Approve or reject bird stock custody adjustments (losses, mortality,
     * condemnations, count discrepancies).
     * Allowed: Production Supervisor, Supervisor, COO, CEO, System Admin.
     * Stock Custodian is explicitly excluded so custodians cannot approve their own
     * discrepancies.
     */
    public boolean hasCustodyAdjustmentApproveAccess(HttpServletRequest request) {
        if (isSuperUser(request))
            return true;
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("PRODUCTION_SUPERVISOR") ||
                roles.contains("SUPERVISOR") ||
                roles.contains("COO") ||
                roles.contains("CEO");
    }

    public void requireCustodyAdjustmentApproveAccess(HttpServletRequest request, String operationDescription) {
        if (!hasCustodyAdjustmentApproveAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription
                    + " requires an authorized approver (Production Supervisor, COO, or CEO). Stock Custodians cannot approve their own adjustments.");
        }
    }

    /**
     * Record FCA disposition allocations (Direct Dispatch vs Marination) from
     * Production into Custody Holding Room.
     * Allowed: QA, Production Supervisor, Supervisor, Stock Custodian, System
     * Admin.
     */
    public boolean hasFcaAllocateAccess(HttpServletRequest request) {
        if (isSuperUser(request))
            return true;
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("QA") ||
                roles.contains("PRODUCTION_SUPERVISOR") ||
                roles.contains("SUPERVISOR") ||
                roles.contains("STOCK_CUSTODIAN");
    }

    public void requireFcaAllocateAccess(HttpServletRequest request, String operationDescription) {
        if (!hasFcaAllocateAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription
                    + " is restricted to QA, Production Supervisor, or Stock Custodian. Your role (" + role
                    + ") does not have permission.");
        }
    }

    /**
     * Authorize early release of a marination batch before its required 6h/8h
     * curing duration elapses.
     * Allowed: Production Supervisor, Supervisor, QA, COO, CEO, System Admin.
     */
    public boolean hasMarinationEarlyReleaseApproveAccess(HttpServletRequest request) {
        if (isSuperUser(request))
            return true;
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("PRODUCTION_SUPERVISOR") ||
                roles.contains("SUPERVISOR") ||
                roles.contains("QA") ||
                roles.contains("COO") ||
                roles.contains("CEO");
    }

    public void requireMarinationEarlyReleaseApproveAccess(HttpServletRequest request, String operationDescription) {
        if (!hasMarinationEarlyReleaseApproveAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription
                    + " requires early-release authorization from Production Supervisor, QA, COO, or CEO. Your role ("
                    + role + ") cannot authorize early release.");
        }
    }

    // =========================================================================
    // LEAVE PROXY / SUPERVISOR PERMISSIONS
    // =========================================================================

    /**
     * Checks if caller can apply, submit, cancel, and view leave
     * applications/balances
     * on behalf of another employee (e.g. employees without web app access).
     * Allowed: Production Supervisor, Supervisor, HR, COO, CEO, System Admin.
     */
    public boolean hasLeaveProxyAccess(HttpServletRequest request) {
        if (isSuperUser(request))
            return true;
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("PRODUCTION_SUPERVISOR") ||
                roles.contains("SUPERVISOR") ||
                roles.contains("HR") ||
                roles.contains("COO") ||
                roles.contains("CEO");
    }

    public void requireLeaveProxyAccess(HttpServletRequest request, String operationDescription) {
        if (!hasLeaveProxyAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription
                    + " is restricted to Production Supervisor, Supervisor, HR, or Management. Your role (" + role
                    + ") does not have permission.");
        }
    }

    /**
     * Checks if caller can read the employee directory (GET /api/employees, GET
     * /api/employees/{id}).
     * Allowed: Leave proxy roles (Production Supervisor, Supervisor, HR, COO, CEO,
     * System Admin)
     * plus Inventory (for receiving/issuance/asset custodian lookups without
     * granting HR portal access).
     */
    public boolean hasEmployeeReadAccess(HttpServletRequest request) {
        if (hasLeaveProxyAccess(request))
            return true;
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("INVENTORY");
    }

    public void requireEmployeeReadAccess(HttpServletRequest request, String operationDescription) {
        if (!hasEmployeeReadAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription
                    + " is restricted to HR, Inventory, Supervisors, or Management. Your role (" + role
                    + ") does not have permission.");
        }
    }

    // =========================================================================
    // QR ATTENDANCE & GMP HYGIENE CHECKER PERMISSIONS
    // =========================================================================

    /**
     * Checks if caller can scan employee QR attendance and submit GMP hygiene
     * checks.
     * Allowed: GMP Checker, System Admin.
     */
    public boolean hasAttendanceScanAccess(HttpServletRequest request) {
        if (isSuperUser(request))
            return true;
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("GMP_CHECKER");
    }

    public void requireAttendanceScanAccess(HttpServletRequest request, String operationDescription) {
        if (!hasAttendanceScanAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription
                    + " is restricted to GMP Checker or System Admin. Your role (" + role
                    + ") does not have permission.");
        }
    }

    /**
     * Checks if caller can view the daily employee attendance table, scan logs, and
     * exports.
     * Allowed: HR, CEO, COO, Production Supervisor, Supervisor, System Admin.
     */
    public boolean hasAttendanceViewAccess(HttpServletRequest request) {
        if (isSuperUser(request))
            return true;
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("HR") ||
                roles.contains("CEO") ||
                roles.contains("COO") ||
                roles.contains("PRODUCTION_SUPERVISOR") ||
                roles.contains("SUPERVISOR");
    }

    public void requireAttendanceViewAccess(HttpServletRequest request, String operationDescription) {
        if (!hasAttendanceViewAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription
                    + " is restricted to HR, Supervisors, or Management. Your role (" + role
                    + ") does not have permission.");
        }
    }

    /**
     * Checks if caller can manually adjust employee attendance records.
     * Allowed: HR, CEO, COO, System Admin.
     */
    public boolean hasAttendanceManageAccess(HttpServletRequest request) {
        return hasHrManageAccess(request);
    }

    public void requireAttendanceManageAccess(HttpServletRequest request, String operationDescription) {
        if (!hasAttendanceManageAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription
                    + " is restricted to HR or Management. Your role (" + role + ") does not have permission.");
        }
    }

    /**
     * Checks if caller can read GMP hygiene checklist items (GMP Checker,
     * Attendance viewers, System Admin).
     */
    public boolean hasGmpChecklistReadAccess(HttpServletRequest request) {
        return hasAttendanceScanAccess(request) || hasAttendanceViewAccess(request);
    }

    public void requireGmpChecklistReadAccess(HttpServletRequest request, String operationDescription) {
        if (!hasGmpChecklistReadAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription
                    + " is restricted to GMP Checker, HR, Supervisors, or Management. Your role (" + role
                    + ") does not have permission.");
        }
    }

    // =========================================================================
    // PREMISES SECURITY GATE QR PERMISSIONS
    // =========================================================================

    /**
     * Checks if caller can operate the Security Guard gate scanner and sync offline
     * gate scans.
     * Allowed: Security Guard, System Admin.
     */
    public boolean hasGateScanAccess(HttpServletRequest request) {
        if (isSuperUser(request))
            return true;
        java.util.Set<String> roles = resolveCurrentUserRoles(request);
        return roles.contains("SECURITY_GUARD");
    }

    public void requireGateScanAccess(HttpServletRequest request, String operationDescription) {
        if (!hasGateScanAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription
                    + " is restricted to Security Guard or System Admin. Your role (" + role
                    + ") does not have permission.");
        }
    }

    /**
     * Checks if caller can view daily premises gate logs, summaries, and CSV
     * exports.
     * Allowed: HR, CEO, COO, Production Supervisor, Supervisor, System Admin.
     */
    public boolean hasGateViewAccess(HttpServletRequest request) {
        return hasAttendanceViewAccess(request);
    }

    public void requireGateViewAccess(HttpServletRequest request, String operationDescription) {
        if (!hasGateViewAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription
                    + " is restricted to HR, Supervisors, or Management. Your role (" + role
                    + ") does not have permission.");
        }
    }

    /**
     * Checks if caller can manually adjust or create gate log entries.
     * Allowed: HR, CEO, COO, System Admin.
     */
    public boolean hasGateManageAccess(HttpServletRequest request) {
        return hasHrManageAccess(request);
    }

    public void requireGateManageAccess(HttpServletRequest request, String operationDescription) {
        if (!hasGateManageAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription
                    + " is restricted to HR or Management. Your role (" + role + ") does not have permission.");
        }
    }

    // =========================================================================
    // FACE RECOGNITION & BIOMETRIC ENROLLMENT PERMISSIONS
    // =========================================================================

    /**
     * Checks if caller can download employee face embeddings for on-device recognition
     * or enroll employee face profiles from Android scanner devices.
     * Allowed: System Admin, HR, CEO, COO, GMP Checker, Security Guard.
     */
    public boolean hasFaceSyncAccess(HttpServletRequest request) {
        return hasHrManageAccess(request) || hasAttendanceScanAccess(request) || hasGateScanAccess(request);
    }

    public void requireFaceSyncAccess(HttpServletRequest request, String operationDescription) {
        if (!hasFaceSyncAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription
                    + " is restricted to HR, Management, GMP Checker, or Security Guard. Your role (" + role
                    + ") does not have permission.");
        }
    }

    public boolean hasFaceEnrollmentAccess(HttpServletRequest request) {
        return hasFaceSyncAccess(request);
    }

    public void requireFaceEnrollmentAccess(HttpServletRequest request, String operationDescription) {
        requireFaceSyncAccess(request, operationDescription);
    }

    public boolean hasFaceProfileViewAccess(HttpServletRequest request) {
        return hasFaceSyncAccess(request) || hasAttendanceViewAccess(request);
    }

    public void requireFaceProfileViewAccess(HttpServletRequest request, String operationDescription) {
        if (!hasFaceProfileViewAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription
                    + " is restricted to authorized HR, Management, Supervisors, or Scanner personnel. Your role ("
                    + role + ") does not have permission.");
        }
    }

    /**
     * Checks if caller can revoke/reset an employee's enrolled face profile.
     * Allowed: HR, CEO, COO, System Admin.
     */
    public boolean hasFaceRevokeAccess(HttpServletRequest request) {
        return hasHrManageAccess(request);
    }

    public void requireFaceRevokeAccess(HttpServletRequest request, String operationDescription) {
        if (!hasFaceRevokeAccess(request)) {
            String role;
            try {
                role = resolveCurrentUserRole(request);
            } catch (AccessDeniedException e) {
                throw new AccessDeniedException(
                        "Access denied: " + operationDescription + " is restricted. Authentication required.");
            }
            throw new AccessDeniedException("Access denied: " + operationDescription
                    + " is restricted to HR or Management. Your role (" + role + ") does not have permission.");
        }
    }
}
