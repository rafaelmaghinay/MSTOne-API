package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.project.ProjectCompleteRequest;
import com.mstiniofoodplant.mstone.dto.project.ProjectCreateRequest;
import com.mstiniofoodplant.mstone.dto.project.ProjectMaterialRequestCreate;
import com.mstiniofoodplant.mstone.dto.project.ProjectMaterialReturnRequest;
import com.mstiniofoodplant.mstone.dto.project.ProjectPhaseProgressRequest;
import com.mstiniofoodplant.mstone.dto.project.ProjectPhaseRequest;
import com.mstiniofoodplant.mstone.dto.project.ProjectUpdateRequest;
import com.mstiniofoodplant.mstone.enums.ProjectCategory;
import com.mstiniofoodplant.mstone.enums.ProjectStatus;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import com.mstiniofoodplant.mstone.service.ProjectService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final CurrentUserResolver currentUserResolver;

    public ProjectController(ProjectService projectService, CurrentUserResolver currentUserResolver) {
        this.projectService = projectService;
        this.currentUserResolver = currentUserResolver;
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse> getSummary(HttpServletRequest request) {
        try {
            currentUserResolver.requireProjectViewAccess(request, "Viewing projects summary");
            return ResponseEntity.ok(new ApiResponse(true, "Projects summary retrieved successfully",
                    projectService.getDashboardSummary()));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/paged")
    public ResponseEntity<ApiResponse> searchProjectsPaged(
            HttpServletRequest request,
            @RequestParam(required = false) ProjectStatus status,
            @RequestParam(required = false) ProjectCategory category,
            @RequestParam(required = false) UUID leadEmployeeId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "50") Integer size,
            @RequestParam(required = false, defaultValue = "createdAt") String sortBy,
            @RequestParam(required = false, defaultValue = "desc") String sortDir) {
        try {
            currentUserResolver.requireProjectViewAccess(request, "Viewing projects");
            return ResponseEntity.ok(new ApiResponse(true, "Projects retrieved successfully",
                    projectService.searchProjectsPaged(status, category, leadEmployeeId, search, page, size, sortBy, sortDir)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getProjectDetail(HttpServletRequest request, @PathVariable UUID id) {
        try {
            currentUserResolver.requireProjectViewAccess(request, "Viewing project details");
            return ResponseEntity.ok(new ApiResponse(true, "Project details retrieved successfully",
                    projectService.getProjectDetail(id)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createProject(
            HttpServletRequest request,
            @Valid @RequestBody ProjectCreateRequest body) {
        try {
            currentUserResolver.requireProjectManageAccess(request, "Creating project");
            Employees actor = currentUserResolver.resolveCurrentEmployee(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(true, "Project created successfully",
                    projectService.createProject(body, actor)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateProject(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody ProjectUpdateRequest body) {
        try {
            currentUserResolver.requireProjectManageAccess(request, "Updating project");
            Employees actor = currentUserResolver.resolveCurrentEmployee(request);
            return ResponseEntity.ok(new ApiResponse(true, "Project updated successfully",
                    projectService.updateProject(id, body, actor)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<ApiResponse> completeProject(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody ProjectCompleteRequest body) {
        try {
            currentUserResolver.requireProjectInspectionAccess(request, "Inspecting and marking project complete");
            Employees inspector = currentUserResolver.resolveCurrentEmployee(request);
            return ResponseEntity.ok(new ApiResponse(true, "Project inspected and marked complete",
                    projectService.completeProject(id, body, inspector)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    // =========================================================================
    // PHASES
    // =========================================================================

    @PostMapping("/{id}/phases")
    public ResponseEntity<ApiResponse> addPhase(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody ProjectPhaseRequest body) {
        try {
            currentUserResolver.requireProjectManageAccess(request, "Adding project phase");
            Employees actor = currentUserResolver.resolveCurrentEmployee(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(true, "Project phase added",
                    projectService.addPhase(id, body, actor)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/{id}/phases/{phaseId}")
    public ResponseEntity<ApiResponse> updatePhase(
            HttpServletRequest request,
            @PathVariable UUID id,
            @PathVariable UUID phaseId,
            @Valid @RequestBody ProjectPhaseRequest body) {
        try {
            currentUserResolver.requireProjectManageAccess(request, "Updating project phase");
            Employees actor = currentUserResolver.resolveCurrentEmployee(request);
            return ResponseEntity.ok(new ApiResponse(true, "Project phase updated",
                    projectService.updatePhase(id, phaseId, body, actor)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PatchMapping("/{id}/phases/{phaseId}/progress")
    public ResponseEntity<ApiResponse> updatePhaseProgress(
            HttpServletRequest request,
            @PathVariable UUID id,
            @PathVariable UUID phaseId,
            @Valid @RequestBody ProjectPhaseProgressRequest body) {
        try {
            currentUserResolver.requireProjectManageAccess(request, "Updating phase progress");
            Employees actor = currentUserResolver.resolveCurrentEmployee(request);
            return ResponseEntity.ok(new ApiResponse(true, "Phase progress updated",
                    projectService.updatePhaseProgress(id, phaseId, body, actor)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @DeleteMapping("/{id}/phases/{phaseId}")
    public ResponseEntity<ApiResponse> deletePhase(
            HttpServletRequest request,
            @PathVariable UUID id,
            @PathVariable UUID phaseId) {
        try {
            currentUserResolver.requireProjectManageAccess(request, "Deleting project phase");
            Employees actor = currentUserResolver.resolveCurrentEmployee(request);
            return ResponseEntity.ok(new ApiResponse(true, "Project phase removed",
                    projectService.deletePhase(id, phaseId, actor)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    // =========================================================================
    // MATERIAL & TOOL REQUESTS, DIRECT RELEASE, AND RETURNS
    // =========================================================================

    @GetMapping("/material-requests/pending")
    public ResponseEntity<ApiResponse> getPendingMaterialRequests(HttpServletRequest request) {
        try {
            currentUserResolver.requireProjectViewAccess(request, "Viewing pending project material requests");
            return ResponseEntity.ok(new ApiResponse(true, "Pending material requests retrieved",
                    projectService.getPendingMaterialRequests()));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/{id}/material-requests")
    public ResponseEntity<ApiResponse> createMaterialRequest(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody ProjectMaterialRequestCreate body) {
        try {
            boolean directRelease = Boolean.TRUE.equals(body.releaseImmediately());
            if (directRelease) {
                currentUserResolver.requireProjectWarehouseReleaseAccess(
                        request, "Direct warehouse release to project");
            } else {
                currentUserResolver.requireProjectManageAccess(request, "Requesting project materials");
            }
            Employees actor = currentUserResolver.resolveCurrentEmployee(request);
            boolean canDirectRelease = currentUserResolver.hasProjectWarehouseReleaseAccess(request);
            String message = directRelease
                    ? "Materials & tools directly released to project"
                    : "Material request submitted for warehouse release";
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(true, message,
                    projectService.createMaterialRequest(id, body, actor, canDirectRelease)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/material-requests/{requestId}/release")
    public ResponseEntity<ApiResponse> releaseMaterialRequest(
            HttpServletRequest request,
            @PathVariable UUID requestId) {
        try {
            currentUserResolver.requireProjectWarehouseReleaseAccess(request, "Releasing project materials");
            Employees officer = currentUserResolver.resolveCurrentEmployee(request);
            return ResponseEntity.ok(new ApiResponse(true, "Material request released from warehouse",
                    projectService.releaseMaterialRequest(requestId, officer)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/material-requests/{requestId}/reject")
    public ResponseEntity<ApiResponse> rejectMaterialRequest(
            HttpServletRequest request,
            @PathVariable UUID requestId,
            @RequestBody(required = false) Map<String, String> body) {
        try {
            currentUserResolver.requireProjectWarehouseReleaseAccess(request, "Rejecting project material request");
            Employees officer = currentUserResolver.resolveCurrentEmployee(request);
            String reason = body != null ? body.get("reason") : null;
            return ResponseEntity.ok(new ApiResponse(true, "Material request rejected",
                    projectService.rejectMaterialRequest(requestId, reason, officer)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/material-requests/{requestId}/cancel")
    public ResponseEntity<ApiResponse> cancelMaterialRequest(
            HttpServletRequest request,
            @PathVariable UUID requestId) {
        try {
            currentUserResolver.requireProjectManageAccess(request, "Cancelling project material request");
            Employees actor = currentUserResolver.resolveCurrentEmployee(request);
            return ResponseEntity.ok(new ApiResponse(true, "Material request cancelled",
                    projectService.cancelMaterialRequest(requestId, actor)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/material-requests/{requestId}/return")
    public ResponseEntity<ApiResponse> returnMaterialRequestItems(
            HttpServletRequest request,
            @PathVariable UUID requestId,
            @Valid @RequestBody ProjectMaterialReturnRequest body) {
        try {
            currentUserResolver.requireProjectWarehouseReleaseAccess(request, "Receiving project material/asset returns");
            Employees officer = currentUserResolver.resolveCurrentEmployee(request);
            return ResponseEntity.ok(new ApiResponse(true, "Return processed and inventory updated",
                    projectService.returnMaterialRequestItems(requestId, body, officer)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
}
