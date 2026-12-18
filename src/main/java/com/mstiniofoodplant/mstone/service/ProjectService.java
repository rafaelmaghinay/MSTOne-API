package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.PagedResponse;
import com.mstiniofoodplant.mstone.dto.project.ProjectCompleteRequest;
import com.mstiniofoodplant.mstone.dto.project.ProjectCreateRequest;
import com.mstiniofoodplant.mstone.dto.project.ProjectDetailResponse;
import com.mstiniofoodplant.mstone.dto.project.ProjectMaterialRequestCreate;
import com.mstiniofoodplant.mstone.dto.project.ProjectMaterialRequestResponse;
import com.mstiniofoodplant.mstone.dto.project.ProjectMaterialReturnRequest;
import com.mstiniofoodplant.mstone.dto.project.ProjectPhaseProgressRequest;
import com.mstiniofoodplant.mstone.dto.project.ProjectPhaseRequest;
import com.mstiniofoodplant.mstone.dto.project.ProjectPhaseResponse;
import com.mstiniofoodplant.mstone.dto.project.ProjectProgressLogResponse;
import com.mstiniofoodplant.mstone.dto.project.ProjectSummaryResponse;
import com.mstiniofoodplant.mstone.dto.project.ProjectUpdateRequest;
import com.mstiniofoodplant.mstone.dto.project.ProjectsDashboardSummaryResponse;
import com.mstiniofoodplant.mstone.enums.AssetCondition;
import com.mstiniofoodplant.mstone.enums.AssetStatus;
import com.mstiniofoodplant.mstone.enums.InventoryMovementType;
import com.mstiniofoodplant.mstone.enums.ProjectCategory;
import com.mstiniofoodplant.mstone.enums.ProjectLogEventType;
import com.mstiniofoodplant.mstone.enums.ProjectMaterialRequestStatus;
import com.mstiniofoodplant.mstone.enums.ProjectPhaseStatus;
import com.mstiniofoodplant.mstone.enums.ProjectStatus;
import com.mstiniofoodplant.mstone.enums.TrackingType;
import com.mstiniofoodplant.mstone.model.Department;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.InventoryBalance;
import com.mstiniofoodplant.mstone.model.InventoryMovement;
import com.mstiniofoodplant.mstone.model.Item;
import com.mstiniofoodplant.mstone.model.ItemAsset;
import com.mstiniofoodplant.mstone.model.Project;
import com.mstiniofoodplant.mstone.model.ProjectMaterialRequest;
import com.mstiniofoodplant.mstone.model.ProjectMaterialRequestItem;
import com.mstiniofoodplant.mstone.model.ProjectPhase;
import com.mstiniofoodplant.mstone.model.ProjectProgressLog;
import com.mstiniofoodplant.mstone.model.StorageLocation;
import com.mstiniofoodplant.mstone.repository.DepartmentRepository;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.InventoryBalanceRepository;
import com.mstiniofoodplant.mstone.repository.InventoryMovementRepository;
import com.mstiniofoodplant.mstone.repository.ItemAssetRepository;
import com.mstiniofoodplant.mstone.repository.ItemRepository;
import com.mstiniofoodplant.mstone.repository.ProjectMaterialRequestItemRepository;
import com.mstiniofoodplant.mstone.repository.ProjectMaterialRequestRepository;
import com.mstiniofoodplant.mstone.repository.ProjectPhaseRepository;
import com.mstiniofoodplant.mstone.repository.ProjectProgressLogRepository;
import com.mstiniofoodplant.mstone.repository.ProjectRepository;
import com.mstiniofoodplant.mstone.repository.StorageLocationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProjectService {

    private static final int DEFAULT_PAGE_SIZE = 50;
    private static final int MAX_PAGE_SIZE = 100;
    private static final BigDecimal HUNDRED = new BigDecimal("100.00");

    private final ProjectRepository projectRepository;
    private final ProjectPhaseRepository projectPhaseRepository;
    private final ProjectMaterialRequestRepository materialRequestRepository;
    private final ProjectMaterialRequestItemRepository materialRequestItemRepository;
    private final ProjectProgressLogRepository progressLogRepository;
    private final EmployeesRepository employeesRepository;
    private final DepartmentRepository departmentRepository;
    private final ItemRepository itemRepository;
    private final ItemAssetRepository itemAssetRepository;
    private final StorageLocationRepository storageLocationRepository;
    private final InventoryBalanceRepository inventoryBalanceRepository;
    private final InventoryMovementRepository inventoryMovementRepository;

    public ProjectService(
            ProjectRepository projectRepository,
            ProjectPhaseRepository projectPhaseRepository,
            ProjectMaterialRequestRepository materialRequestRepository,
            ProjectMaterialRequestItemRepository materialRequestItemRepository,
            ProjectProgressLogRepository progressLogRepository,
            EmployeesRepository employeesRepository,
            DepartmentRepository departmentRepository,
            ItemRepository itemRepository,
            ItemAssetRepository itemAssetRepository,
            StorageLocationRepository storageLocationRepository,
            InventoryBalanceRepository inventoryBalanceRepository,
            InventoryMovementRepository inventoryMovementRepository) {
        this.projectRepository = projectRepository;
        this.projectPhaseRepository = projectPhaseRepository;
        this.materialRequestRepository = materialRequestRepository;
        this.materialRequestItemRepository = materialRequestItemRepository;
        this.progressLogRepository = progressLogRepository;
        this.employeesRepository = employeesRepository;
        this.departmentRepository = departmentRepository;
        this.itemRepository = itemRepository;
        this.itemAssetRepository = itemAssetRepository;
        this.storageLocationRepository = storageLocationRepository;
        this.inventoryBalanceRepository = inventoryBalanceRepository;
        this.inventoryMovementRepository = inventoryMovementRepository;
    }

    // =========================================================================
    // 1. DASHBOARD SUMMARY & PAGED LISTING (ZERO N+1)
    // =========================================================================

    @Transactional(readOnly = true)
    public ProjectsDashboardSummaryResponse getDashboardSummary() {
        long totalProjects = 0L;
        long activeProjects = 0L;
        long inProgressProjects = 0L;
        long completedProjects = 0L;
        BigDecimal totalEstimatedBudget = BigDecimal.ZERO;

        List<Object[]> countRows = projectRepository.getProjectsOverviewCounts();
        if (countRows != null && !countRows.isEmpty() && countRows.get(0) != null) {
            Object[] row = countRows.get(0);
            if (row.length >= 5) {
                totalProjects = toLong(row[0]);
                activeProjects = toLong(row[1]);
                inProgressProjects = toLong(row[2]);
                completedProjects = toLong(row[3]);
                totalEstimatedBudget = toBigDecimal(row[4]);
            }
        }

        long pendingMaterialRequests = materialRequestRepository.countByStatus(ProjectMaterialRequestStatus.REQUESTED);

        BigDecimal consumedCost = BigDecimal.ZERO;
        BigDecimal returnedCredit = BigDecimal.ZERO;
        long borrowedAssetsOut = 0L;
        List<Object[]> costRows = materialRequestItemRepository.aggregateGlobalCostsAndBorrowedAssets();
        if (costRows != null && !costRows.isEmpty() && costRows.get(0) != null) {
            Object[] row = costRows.get(0);
            if (row.length >= 3) {
                consumedCost = toBigDecimal(row[0]);
                returnedCredit = toBigDecimal(row[1]);
                borrowedAssetsOut = toLong(row[2]);
            }
        }

        BigDecimal netMaterialCost = consumedCost.subtract(returnedCredit).max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        return new ProjectsDashboardSummaryResponse(
                totalProjects,
                activeProjects,
                inProgressProjects,
                completedProjects,
                pendingMaterialRequests,
                borrowedAssetsOut,
                totalEstimatedBudget.setScale(2, RoundingMode.HALF_UP),
                netMaterialCost
        );
    }

    @Transactional(readOnly = true)
    public PagedResponse<ProjectSummaryResponse> searchProjectsPaged(
            ProjectStatus status,
            ProjectCategory category,
            UUID leadEmployeeId,
            String search,
            Integer page,
            Integer size,
            String sortBy,
            String sortDir) {
        int safePage = (page == null || page < 0) ? 0 : page;
        int safeSize = (size == null || size <= 0) ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
        String trimmedSearch = (search != null && !search.trim().isEmpty()) ? search.trim() : null;

        String requestedSortKey = (sortBy != null && !sortBy.isBlank()) ? sortBy.trim() : "createdAt";
        String mappedField = switch (requestedSortKey) {
            case "projectCode" -> "projectCode";
            case "title" -> "title";
            case "category" -> "category";
            case "status" -> "status";
            case "overallProgressPercent" -> "overallProgressPercent";
            case "estimatedBudget" -> "estimatedBudget";
            case "targetEndDate" -> "targetEndDate";
            default -> {
                requestedSortKey = "createdAt";
                yield "createdAt";
            }
        };

        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String safeSortDir = direction == Sort.Direction.ASC ? "asc" : "desc";
        Sort sort = "createdAt".equals(mappedField)
                ? Sort.by(new Sort.Order(direction, "createdAt"))
                : Sort.by(new Sort.Order(direction, mappedField), new Sort.Order(Sort.Direction.DESC, "createdAt"));

        Pageable pageable = PageRequest.of(safePage, safeSize, sort);
        Page<Project> projectPage = projectRepository.searchProjectsPaged(
                status, category, leadEmployeeId, trimmedSearch, pageable);

        List<Project> pageEntities = projectPage.getContent();
        if (pageEntities.isEmpty()) {
            return PagedResponse.fromPage(projectPage, Collections.emptyList(), requestedSortKey, safeSortDir);
        }

        List<UUID> projectIds = pageEntities.stream()
                .map(Project::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        Map<UUID, int[]> phaseCountsByProjectId = loadPhaseCountsBatch(projectIds);
        Map<UUID, Integer> pendingReqByProjectId = loadPendingRequestCountsBatch(projectIds);
        Map<UUID, Object[]> costAndAssetsByProjectId = loadCostsAndBorrowedAssetsBatch(projectIds);

        List<ProjectSummaryResponse> content = pageEntities.stream()
                .map(p -> {
                    int[] phaseCounts = phaseCountsByProjectId.getOrDefault(p.getId(), new int[]{0, 0});
                    int pendingReqs = pendingReqByProjectId.getOrDefault(p.getId(), 0);
                    Object[] costRow = costAndAssetsByProjectId.get(p.getId());
                    BigDecimal consumed = costRow != null ? (BigDecimal) costRow[0] : BigDecimal.ZERO;
                    BigDecimal returned = costRow != null ? (BigDecimal) costRow[1] : BigDecimal.ZERO;
                    int borrowedOut = costRow != null ? ((Integer) costRow[2]) : 0;
                    return ProjectSummaryResponse.fromEntity(
                            p, consumed, returned, phaseCounts[0], phaseCounts[1], pendingReqs, borrowedOut);
                })
                .collect(Collectors.toList());

        return PagedResponse.fromPage(projectPage, content, requestedSortKey, safeSortDir);
    }

    @Transactional(readOnly = true)
    public ProjectDetailResponse getProjectDetail(UUID projectId) {
        Project project = projectRepository.findWithDetailsById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found with id: " + projectId));

        List<ProjectPhase> phases = projectPhaseRepository.findAllByProjectIdOrderByPhaseOrderAscCreatedAtAsc(projectId);
        List<ProjectMaterialRequest> requests = materialRequestRepository.findAllByProjectIdOrderByRequestedAtDesc(projectId);
        List<ProjectProgressLog> logs = progressLogRepository.findRecentByProjectId(projectId, PageRequest.of(0, 50));

        List<ProjectPhaseResponse> phaseDtos = phases.stream().map(ProjectPhaseResponse::fromEntity).toList();
        List<ProjectMaterialRequestResponse> requestDtos = requests.stream()
                .map(ProjectMaterialRequestResponse::fromEntity)
                .toList();
        List<ProjectProgressLogResponse> logDtos = logs.stream()
                .map(ProjectProgressLogResponse::fromEntity)
                .toList();

        BigDecimal consumed = BigDecimal.ZERO;
        BigDecimal returned = BigDecimal.ZERO;
        int pendingCount = 0;
        int borrowedAssetsOut = 0;

        for (ProjectMaterialRequest req : requests) {
            if (req.getStatus() == ProjectMaterialRequestStatus.REQUESTED) {
                pendingCount++;
            }
            if (req.getStatus() == ProjectMaterialRequestStatus.RELEASED
                    || req.getStatus() == ProjectMaterialRequestStatus.PARTIALLY_RETURNED
                    || req.getStatus() == ProjectMaterialRequestStatus.RETURNED) {
                for (ProjectMaterialRequestItem item : req.getItems()) {
                    BigDecimal relQty = item.getReleasedQuantity() != null ? item.getReleasedQuantity() : BigDecimal.ZERO;
                    BigDecimal retQty = item.getReturnedQuantity() != null ? item.getReturnedQuantity() : BigDecimal.ZERO;
                    if (item.getAsset() != null) {
                        if (relQty.compareTo(retQty) > 0) {
                            borrowedAssetsOut++;
                        }
                    } else {
                        BigDecimal unitCost = item.getUnitCostSnapshot() != null ? item.getUnitCostSnapshot() : BigDecimal.ZERO;
                        consumed = consumed.add(relQty.multiply(unitCost));
                        returned = returned.add(retQty.multiply(unitCost));
                    }
                }
            }
        }

        int completedPhases = (int) phases.stream()
                .filter(ph -> ph.getProgressPercent() != null && ph.getProgressPercent().compareTo(HUNDRED) >= 0)
                .count();

        ProjectSummaryResponse summary = ProjectSummaryResponse.fromEntity(
                project, consumed, returned, phases.size(), completedPhases, pendingCount, borrowedAssetsOut);

        return new ProjectDetailResponse(summary, phaseDtos, requestDtos, logDtos);
    }

    // =========================================================================
    // 2. PROJECT CRUD & INSPECTION-GATED COMPLETION
    // =========================================================================

    @Transactional
    public ProjectDetailResponse createProject(ProjectCreateRequest request, Employees actingEmployee) {
        String code = resolveProjectCode(request.projectCode());

        Project project = new Project();
        project.setProjectCode(code);
        project.setTitle(request.title().trim());
        project.setDescription(trimToNull(request.description()));
        project.setCategory(request.category());
        project.setStatus(ProjectStatus.PLANNING);
        project.setLocationArea(trimToNull(request.locationArea()));
        project.setEstimatedBudget(request.estimatedBudget() != null
                ? request.estimatedBudget().setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        project.setStartDate(request.startDate());
        project.setTargetEndDate(request.targetEndDate());
        project.setCreatedBy(actingEmployee);

        if (request.projectLeadEmployeeId() != null) {
            Employees lead = employeesRepository.findById(request.projectLeadEmployeeId())
                    .orElseThrow(() -> new IllegalArgumentException("Project lead employee not found: " + request.projectLeadEmployeeId()));
            project.setProjectLead(lead);
        }
        if (request.departmentId() != null) {
            Department dept = departmentRepository.findById(request.departmentId())
                    .orElseThrow(() -> new IllegalArgumentException("Department not found: " + request.departmentId()));
            project.setDepartment(dept);
        }

        project = projectRepository.save(project);

        if (request.initialPhases() != null && !request.initialPhases().isEmpty()) {
            int order = 1;
            for (ProjectPhaseRequest phaseReq : request.initialPhases()) {
                ProjectPhase phase = new ProjectPhase();
                phase.setProject(project);
                phase.setPhaseOrder(phaseReq.phaseOrder() != null ? phaseReq.phaseOrder() : order);
                phase.setPhaseName(phaseReq.phaseName().trim());
                phase.setDescription(trimToNull(phaseReq.description()));
                BigDecimal progress = clampPercent(phaseReq.progressPercent());
                phase.setProgressPercent(progress);
                applyPhaseStatusFromProgress(phase);
                phase.setStartDate(phaseReq.startDate());
                phase.setTargetEndDate(phaseReq.targetEndDate());
                projectPhaseRepository.save(phase);
                order++;
            }
            recomputeProjectProgress(project);
        }

        saveLog(project, null, ProjectLogEventType.PROJECT_CREATED, null, project.getOverallProgressPercent(),
                "Project " + project.getProjectCode() + " created (" + project.getCategory() + ").", actingEmployee);

        return getProjectDetail(project.getId());
    }

    @Transactional
    public ProjectDetailResponse updateProject(UUID projectId, ProjectUpdateRequest request, Employees actingEmployee) {
        Project project = projectRepository.findWithDetailsById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found with id: " + projectId));

        if (project.getStatus() == ProjectStatus.COMPLETED) {
            throw new IllegalArgumentException("Cannot edit a completed project.");
        }

        project.setTitle(request.title().trim());
        project.setDescription(trimToNull(request.description()));
        project.setCategory(request.category());
        project.setLocationArea(trimToNull(request.locationArea()));
        if (request.estimatedBudget() != null) {
            project.setEstimatedBudget(request.estimatedBudget().setScale(2, RoundingMode.HALF_UP));
        }
        project.setStartDate(request.startDate());
        project.setTargetEndDate(request.targetEndDate());

        if (request.projectLeadEmployeeId() != null) {
            Employees lead = employeesRepository.findById(request.projectLeadEmployeeId())
                    .orElseThrow(() -> new IllegalArgumentException("Project lead employee not found: " + request.projectLeadEmployeeId()));
            project.setProjectLead(lead);
        } else {
            project.setProjectLead(null);
        }

        if (request.departmentId() != null) {
            Department dept = departmentRepository.findById(request.departmentId())
                    .orElseThrow(() -> new IllegalArgumentException("Department not found: " + request.departmentId()));
            project.setDepartment(dept);
        } else {
            project.setDepartment(null);
        }

        if (request.status() != null && request.status() != project.getStatus()) {
            if (request.status() == ProjectStatus.COMPLETED) {
                throw new IllegalArgumentException(
                        "Projects cannot be set to COMPLETED directly. Use the Inspect & Mark Complete action.");
            }
            ProjectStatus previous = project.getStatus();
            project.setStatus(request.status());
            saveLog(project, null, ProjectLogEventType.STATUS_CHANGE, project.getOverallProgressPercent(),
                    project.getOverallProgressPercent(),
                    "Status changed from " + previous + " to " + request.status() + ".", actingEmployee);
        }

        projectRepository.save(project);
        return getProjectDetail(project.getId());
    }

    /**
     * Explicit inspection sign-off required to mark a project COMPLETED.
     * Validates:
     * 1) Project is not already COMPLETED or CANCELLED
     * 2) Project has at least one phase and all phases are at 100%
     * 3) Zero unreturned borrowed INDIVIDUAL assets remain out on this project
     */
    @Transactional
    public ProjectDetailResponse completeProject(UUID projectId, ProjectCompleteRequest request, Employees inspector) {
        Project project = projectRepository.findWithDetailsById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found with id: " + projectId));

        if (project.getStatus() == ProjectStatus.COMPLETED) {
            throw new IllegalArgumentException("Project is already marked COMPLETED.");
        }
        if (project.getStatus() == ProjectStatus.CANCELLED) {
            throw new IllegalArgumentException("Cannot complete a CANCELLED project.");
        }

        List<ProjectPhase> phases = projectPhaseRepository.findAllByProjectIdOrderByPhaseOrderAscCreatedAtAsc(projectId);
        if (phases.isEmpty()) {
            throw new IllegalArgumentException("Project must have at least one phase before it can be marked complete.");
        }
        boolean anyIncompletePhase = phases.stream()
                .anyMatch(ph -> ph.getProgressPercent() == null || ph.getProgressPercent().compareTo(HUNDRED) < 0);
        if (anyIncompletePhase) {
            throw new IllegalArgumentException("All project phases must reach 100% before inspection sign-off.");
        }

        long unreturnedAssets = materialRequestItemRepository.countUnreturnedBorrowedAssetsByProjectId(projectId);
        if (unreturnedAssets > 0) {
            throw new IllegalArgumentException(
                    "Cannot mark project complete while " + unreturnedAssets
                            + " borrowed equipment/asset(s) have not been returned to inventory.");
        }

        project.setOverallProgressPercent(HUNDRED);
        project.setStatus(ProjectStatus.COMPLETED);
        project.setActualEndDate(LocalDate.now());
        project.setInspectedBy(inspector);
        project.setInspectedAt(LocalDateTime.now());
        project.setInspectionRemarks(request.inspectionRemarks().trim());
        projectRepository.save(project);

        saveLog(project, null, ProjectLogEventType.INSPECTION_COMPLETED, HUNDRED, HUNDRED,
                "Inspection passed & project marked COMPLETED: " + request.inspectionRemarks().trim(), inspector);

        return getProjectDetail(projectId);
    }

    // =========================================================================
    // 3. PROJECT PHASES & SIMPLE-AVERAGE PROGRESS ROLLUP
    // =========================================================================

    @Transactional
    public ProjectDetailResponse addPhase(UUID projectId, ProjectPhaseRequest request, Employees actingEmployee) {
        Project project = requireEditableProject(projectId);
        List<ProjectPhase> existing = projectPhaseRepository.findAllByProjectIdOrderByPhaseOrderAscCreatedAtAsc(projectId);

        int nextOrder = request.phaseOrder() != null
                ? request.phaseOrder()
                : existing.stream().mapToInt(p -> p.getPhaseOrder() != null ? p.getPhaseOrder() : 0).max().orElse(0) + 1;

        ProjectPhase phase = new ProjectPhase();
        phase.setProject(project);
        phase.setPhaseOrder(nextOrder);
        phase.setPhaseName(request.phaseName().trim());
        phase.setDescription(trimToNull(request.description()));
        phase.setProgressPercent(clampPercent(request.progressPercent()));
        applyPhaseStatusFromProgress(phase);
        phase.setStartDate(request.startDate());
        phase.setTargetEndDate(request.targetEndDate());
        projectPhaseRepository.save(phase);

        BigDecimal previousAvg = project.getOverallProgressPercent();
        recomputeProjectProgress(project);
        saveLog(project, phase, ProjectLogEventType.PHASE_PROGRESS, previousAvg, project.getOverallProgressPercent(),
                "Added phase \"" + phase.getPhaseName() + "\" (" + phase.getProgressPercent() + "%).", actingEmployee);

        return getProjectDetail(projectId);
    }

    @Transactional
    public ProjectDetailResponse updatePhase(
            UUID projectId, UUID phaseId, ProjectPhaseRequest request, Employees actingEmployee) {
        Project project = requireEditableProject(projectId);
        ProjectPhase phase = projectPhaseRepository.findById(phaseId)
                .filter(ph -> ph.getProject() != null && ph.getProject().getId().equals(projectId))
                .orElseThrow(() -> new IllegalArgumentException("Project phase not found: " + phaseId));

        BigDecimal previousPhasePct = phase.getProgressPercent();
        if (request.phaseOrder() != null) {
            phase.setPhaseOrder(request.phaseOrder());
        }
        phase.setPhaseName(request.phaseName().trim());
        phase.setDescription(trimToNull(request.description()));
        if (request.progressPercent() != null) {
            phase.setProgressPercent(clampPercent(request.progressPercent()));
            applyPhaseStatusFromProgress(phase);
        }
        phase.setStartDate(request.startDate());
        phase.setTargetEndDate(request.targetEndDate());
        projectPhaseRepository.save(phase);

        recomputeProjectProgress(project);
        if (request.progressPercent() != null && previousPhasePct.compareTo(phase.getProgressPercent()) != 0) {
            saveLog(project, phase, ProjectLogEventType.PHASE_PROGRESS, previousPhasePct, phase.getProgressPercent(),
                    "Updated phase \"" + phase.getPhaseName() + "\" progress to " + phase.getProgressPercent() + "%.",
                    actingEmployee);
        }

        return getProjectDetail(projectId);
    }

    @Transactional
    public ProjectDetailResponse updatePhaseProgress(
            UUID projectId, UUID phaseId, ProjectPhaseProgressRequest request, Employees actingEmployee) {
        Project project = requireEditableProject(projectId);
        ProjectPhase phase = projectPhaseRepository.findById(phaseId)
                .filter(ph -> ph.getProject() != null && ph.getProject().getId().equals(projectId))
                .orElseThrow(() -> new IllegalArgumentException("Project phase not found: " + phaseId));

        BigDecimal previousPct = phase.getProgressPercent() != null ? phase.getProgressPercent() : BigDecimal.ZERO;
        BigDecimal nextPct = clampPercent(request.progressPercent());
        phase.setProgressPercent(nextPct);
        applyPhaseStatusFromProgress(phase);
        projectPhaseRepository.save(phase);

        recomputeProjectProgress(project);

        String remarks = trimToNull(request.remarks());
        String logMsg = "Phase \"" + phase.getPhaseName() + "\" updated from "
                + previousPct + "% to " + nextPct + "%"
                + (remarks != null ? " — " + remarks : "");
        saveLog(project, phase, ProjectLogEventType.PHASE_PROGRESS, previousPct, nextPct, logMsg, actingEmployee);

        return getProjectDetail(projectId);
    }

    @Transactional
    public ProjectDetailResponse deletePhase(UUID projectId, UUID phaseId, Employees actingEmployee) {
        Project project = requireEditableProject(projectId);
        ProjectPhase phase = projectPhaseRepository.findById(phaseId)
                .filter(ph -> ph.getProject() != null && ph.getProject().getId().equals(projectId))
                .orElseThrow(() -> new IllegalArgumentException("Project phase not found: " + phaseId));

        String removedName = phase.getPhaseName();
        BigDecimal previousAvg = project.getOverallProgressPercent();
        projectPhaseRepository.delete(phase);
        projectPhaseRepository.flush();

        recomputeProjectProgress(project);
        saveLog(project, null, ProjectLogEventType.PHASE_PROGRESS, previousAvg, project.getOverallProgressPercent(),
                "Removed phase \"" + removedName + "\".", actingEmployee);

        return getProjectDetail(projectId);
    }

    // =========================================================================
    // 4. MATERIAL & TOOL REQUESTS (2-STEP + DIRECT WAREHOUSE RELEASE BYPASS)
    // =========================================================================

    @Transactional(readOnly = true)
    public List<ProjectMaterialRequestResponse> getPendingMaterialRequests() {
        return materialRequestRepository
                .findAllByStatusOrderByRequestedAtAsc(ProjectMaterialRequestStatus.REQUESTED)
                .stream()
                .map(ProjectMaterialRequestResponse::fromEntity)
                .toList();
    }

    @Transactional
    public ProjectMaterialRequestResponse createMaterialRequest(
            UUID projectId,
            ProjectMaterialRequestCreate request,
            Employees actingEmployee,
            boolean canDirectRelease) {
        Project project = requireEditableProject(projectId);

        boolean directRelease = Boolean.TRUE.equals(request.releaseImmediately());
        if (directRelease && !canDirectRelease) {
            throw new AccessDeniedException(
                    "Direct Warehouse Release is restricted to Inventory / Warehouse managers.");
        }

        ProjectPhase phase = null;
        if (request.phaseId() != null) {
            phase = projectPhaseRepository.findById(request.phaseId())
                    .filter(ph -> ph.getProject() != null && ph.getProject().getId().equals(projectId))
                    .orElseThrow(() -> new IllegalArgumentException("Phase does not belong to this project: " + request.phaseId()));
        }

        Employees requestedBy = actingEmployee;
        if (request.requestedByEmployeeId() != null) {
            requestedBy = employeesRepository.findById(request.requestedByEmployeeId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Requested-by employee not found: " + request.requestedByEmployeeId()));
        }

        ProjectMaterialRequest pmr = new ProjectMaterialRequest();
        pmr.setRequestNumber(generateRequestNumber());
        pmr.setProject(project);
        pmr.setPhase(phase);
        pmr.setStatus(ProjectMaterialRequestStatus.REQUESTED);
        pmr.setDirectRelease(directRelease);
        pmr.setRequestedBy(requestedBy);
        pmr.setRequestedAt(LocalDateTime.now());
        pmr.setPurpose(trimToNull(request.purpose()));
        pmr.setRemarks(trimToNull(request.remarks()));

        for (ProjectMaterialRequestCreate.LineItem lineReq : request.items()) {
            Item item = itemRepository.findById(lineReq.itemId())
                    .orElseThrow(() -> new IllegalArgumentException("Inventory item not found: " + lineReq.itemId()));
            if (Boolean.FALSE.equals(item.getIsActive())) {
                throw new IllegalArgumentException("Item is inactive and cannot be requested: " + item.getItemName());
            }
            StorageLocation location = storageLocationRepository.findById(lineReq.locationId())
                    .orElseThrow(() -> new IllegalArgumentException("Storage location not found: " + lineReq.locationId()));

            ProjectMaterialRequestItem line = new ProjectMaterialRequestItem();
            line.setItem(item);
            line.setLocation(location);
            line.setRemarks(trimToNull(lineReq.remarks()));

            if (item.getTrackingType() == TrackingType.INDIVIDUAL) {
                if (lineReq.assetId() == null) {
                    throw new IllegalArgumentException(
                            "Please select a specific asset tag for individual equipment: " + item.getItemName());
                }
                ItemAsset asset = itemAssetRepository.findById(lineReq.assetId())
                        .orElseThrow(() -> new IllegalArgumentException("Equipment asset not found: " + lineReq.assetId()));
                if (asset.getItem() != null && !asset.getItem().getId().equals(item.getId())) {
                    throw new IllegalArgumentException(
                            "Asset " + asset.getAssetTag() + " does not belong to item " + item.getItemName());
                }
                if (asset.getAssetStatus() != AssetStatus.AVAILABLE) {
                    throw new IllegalArgumentException(
                            "Asset " + asset.getAssetTag() + " is currently " + asset.getAssetStatus() + " and cannot be borrowed.");
                }
                line.setAsset(asset);
                line.setRequestedQuantity(BigDecimal.ONE.setScale(2, RoundingMode.HALF_UP));
            } else {
                if (lineReq.quantity() == null || lineReq.quantity().compareTo(BigDecimal.ZERO) <= 0) {
                    throw new IllegalArgumentException("Requested quantity must be greater than zero for: " + item.getItemName());
                }
                line.setRequestedQuantity(lineReq.quantity().setScale(2, RoundingMode.HALF_UP));
            }

            pmr.addItem(line);
        }

        pmr = materialRequestRepository.save(pmr);

        if (directRelease) {
            return executeRelease(pmr, actingEmployee);
        }

        saveLog(project, phase, ProjectLogEventType.MATERIAL_REQUESTED, null, null,
                "Material request " + pmr.getRequestNumber() + " submitted (" + pmr.getItems().size() + " item(s)).",
                actingEmployee);

        return ProjectMaterialRequestResponse.fromEntity(pmr);
    }

    @Transactional
    public ProjectMaterialRequestResponse releaseMaterialRequest(UUID requestId, Employees warehouseOfficer) {
        ProjectMaterialRequest pmr = materialRequestRepository.findWithDetailsById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Material request not found: " + requestId));

        if (pmr.getStatus() != ProjectMaterialRequestStatus.REQUESTED) {
            throw new IllegalArgumentException(
                    "Only REQUESTED slips can be released. Current status: " + pmr.getStatus());
        }
        requireEditableProject(pmr.getProject().getId());

        return executeRelease(pmr, warehouseOfficer);
    }

    @Transactional
    public ProjectMaterialRequestResponse rejectMaterialRequest(
            UUID requestId, String reason, Employees warehouseOfficer) {
        ProjectMaterialRequest pmr = materialRequestRepository.findWithDetailsById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Material request not found: " + requestId));

        if (pmr.getStatus() != ProjectMaterialRequestStatus.REQUESTED) {
            throw new IllegalArgumentException(
                    "Only REQUESTED slips can be rejected. Current status: " + pmr.getStatus());
        }

        String trimmedReason = trimToNull(reason);
        pmr.setStatus(ProjectMaterialRequestStatus.REJECTED);
        pmr.setRejectionReason(trimmedReason != null ? trimmedReason : "Rejected by warehouse");
        pmr = materialRequestRepository.save(pmr);

        saveLog(pmr.getProject(), pmr.getPhase(), ProjectLogEventType.MATERIAL_REJECTED, null, null,
                "Material request " + pmr.getRequestNumber() + " rejected: " + pmr.getRejectionReason(),
                warehouseOfficer);

        return ProjectMaterialRequestResponse.fromEntity(pmr);
    }

    @Transactional
    public ProjectMaterialRequestResponse cancelMaterialRequest(UUID requestId, Employees actingEmployee) {
        ProjectMaterialRequest pmr = materialRequestRepository.findWithDetailsById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Material request not found: " + requestId));

        if (pmr.getStatus() != ProjectMaterialRequestStatus.REQUESTED) {
            throw new IllegalArgumentException(
                    "Only REQUESTED slips can be cancelled. Current status: " + pmr.getStatus());
        }

        pmr.setStatus(ProjectMaterialRequestStatus.CANCELLED);
        pmr = materialRequestRepository.save(pmr);

        saveLog(pmr.getProject(), pmr.getPhase(), ProjectLogEventType.MATERIAL_CANCELLED, null, null,
                "Material request " + pmr.getRequestNumber() + " cancelled.", actingEmployee);

        return ProjectMaterialRequestResponse.fromEntity(pmr);
    }

    /**
     * Supports returning leftover QUANTITY materials (crediting Net Material Cost & restoring stock)
     * and returning borrowed INDIVIDUAL assets (restoring AVAILABLE / UNDER_REPAIR / DAMAGED status).
     */
    @Transactional
    public ProjectMaterialRequestResponse returnMaterialRequestItems(
            UUID requestId,
            ProjectMaterialReturnRequest returnRequest,
            Employees warehouseOfficer) {
        ProjectMaterialRequest pmr = materialRequestRepository.findWithDetailsById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Material request not found: " + requestId));

        if (pmr.getStatus() != ProjectMaterialRequestStatus.RELEASED
                && pmr.getStatus() != ProjectMaterialRequestStatus.PARTIALLY_RETURNED) {
            throw new IllegalArgumentException(
                    "Returns are only allowed on RELEASED or PARTIALLY_RETURNED slips. Current status: " + pmr.getStatus());
        }

        Map<UUID, ProjectMaterialRequestItem> lineById = pmr.getItems().stream()
                .collect(Collectors.toMap(ProjectMaterialRequestItem::getId, item -> item));

        int returnedLineCount = 0;
        for (ProjectMaterialReturnRequest.ReturnLine retLine : returnRequest.items()) {
            ProjectMaterialRequestItem line = lineById.get(retLine.requestItemId());
            if (line == null) {
                throw new IllegalArgumentException(
                        "Line item " + retLine.requestItemId() + " does not belong to request " + pmr.getRequestNumber());
            }

            BigDecimal releasedQty = line.getReleasedQuantity() != null ? line.getReleasedQuantity() : BigDecimal.ZERO;
            BigDecimal alreadyReturned = line.getReturnedQuantity() != null ? line.getReturnedQuantity() : BigDecimal.ZERO;
            BigDecimal remaining = releasedQty.subtract(alreadyReturned);

            BigDecimal returnQty = retLine.returnQuantity().setScale(2, RoundingMode.HALF_UP);
            if (returnQty.compareTo(BigDecimal.ZERO) <= 0 || returnQty.compareTo(remaining) > 0) {
                throw new IllegalArgumentException(
                        "Invalid return quantity " + returnQty + " for " + line.getItem().getItemName()
                                + " (maximum returnable: " + remaining + ").");
            }

            StorageLocation returnLocation = retLine.returnLocationId() != null
                    ? storageLocationRepository.findById(retLine.returnLocationId())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Return storage location not found: " + retLine.returnLocationId()))
                    : line.getLocation();

            if (line.getAsset() != null) {
                ItemAsset asset = line.getAsset();
                AssetCondition condition = retLine.returnCondition() != null
                        ? retLine.returnCondition() : AssetCondition.GOOD;
                asset.setCondition(condition);
                asset.setAssignedToEmployee(null);
                asset.setCurrentLocation(returnLocation);
                if (condition == AssetCondition.DAMAGED || condition == AssetCondition.UNDER_MAINTENANCE) {
                    asset.setAssetStatus(AssetStatus.UNDER_REPAIR);
                } else if (condition == AssetCondition.RETIRED) {
                    asset.setAssetStatus(AssetStatus.DISPOSED);
                } else {
                    asset.setAssetStatus(AssetStatus.AVAILABLE);
                }
                itemAssetRepository.save(asset);

                line.setReturnedQuantity(BigDecimal.ONE.setScale(2, RoundingMode.HALF_UP));
                line.setReturnLocation(returnLocation);
                line.setReturnCondition(condition);
                line.setAssetReturnedAt(LocalDateTime.now());

                recordMovement(
                        line.getItem(),
                        null,
                        returnLocation,
                        InventoryMovementType.PROJECT_RETURN,
                        pmr.getProject().getId(),
                        pmr.getProject().getProjectCode() + " / " + pmr.getRequestNumber(),
                        BigDecimal.ONE,
                        BigDecimal.ZERO,
                        warehouseOfficer,
                        "Returned borrowed asset " + asset.getAssetTag() + " (" + condition + ")"
                                + (trimToNull(retLine.remarks()) != null ? " — " + retLine.remarks().trim() : ""));
            } else {
                InventoryBalance balance = inventoryBalanceRepository
                        .findByItemIdAndLocationId(line.getItem().getId(), returnLocation.getId())
                        .orElseGet(() -> new InventoryBalance(line.getItem(), returnLocation, BigDecimal.ZERO));

                BigDecimal currentOnHand = balance.getQuantityOnHand() != null ? balance.getQuantityOnHand() : BigDecimal.ZERO;
                balance.setQuantityOnHand(currentOnHand.add(returnQty).setScale(2, RoundingMode.HALF_UP));
                inventoryBalanceRepository.save(balance);

                line.setReturnedQuantity(alreadyReturned.add(returnQty).setScale(2, RoundingMode.HALF_UP));
                line.setReturnLocation(returnLocation);

                recordMovement(
                        line.getItem(),
                        null,
                        returnLocation,
                        InventoryMovementType.PROJECT_RETURN,
                        pmr.getProject().getId(),
                        pmr.getProject().getProjectCode() + " / " + pmr.getRequestNumber(),
                        returnQty,
                        line.getUnitCostSnapshot(),
                        warehouseOfficer,
                        "Returned leftover project material"
                                + (trimToNull(retLine.remarks()) != null ? " — " + retLine.remarks().trim() : ""));
            }
            returnedLineCount++;
        }

        boolean allReturned = pmr.getItems().stream().allMatch(item -> {
            BigDecimal rel = item.getReleasedQuantity() != null ? item.getReleasedQuantity() : BigDecimal.ZERO;
            BigDecimal ret = item.getReturnedQuantity() != null ? item.getReturnedQuantity() : BigDecimal.ZERO;
            return ret.compareTo(rel) >= 0;
        });

        pmr.setStatus(allReturned
                ? ProjectMaterialRequestStatus.RETURNED
                : ProjectMaterialRequestStatus.PARTIALLY_RETURNED);
        pmr = materialRequestRepository.save(pmr);

        String remarkSuffix = trimToNull(returnRequest.remarks()) != null
                ? " — " + returnRequest.remarks().trim() : "";
        saveLog(pmr.getProject(), pmr.getPhase(), ProjectLogEventType.MATERIAL_RETURNED, null, null,
                "Processed return on " + pmr.getRequestNumber() + " (" + returnedLineCount + " line(s))" + remarkSuffix,
                warehouseOfficer);

        return ProjectMaterialRequestResponse.fromEntity(pmr);
    }

    // =========================================================================
    // INTERNAL HELPERS
    // =========================================================================

    private ProjectMaterialRequestResponse executeRelease(ProjectMaterialRequest pmr, Employees warehouseOfficer) {
        Project project = pmr.getProject();

        for (ProjectMaterialRequestItem line : pmr.getItems()) {
            Item item = line.getItem();
            StorageLocation location = line.getLocation();

            if (line.getAsset() != null) {
                ItemAsset asset = line.getAsset();
                if (asset.getAssetStatus() != AssetStatus.AVAILABLE) {
                    throw new IllegalArgumentException(
                            "Asset " + asset.getAssetTag() + " is no longer AVAILABLE (status: " + asset.getAssetStatus() + ").");
                }
                asset.setAssetStatus(AssetStatus.ISSUED);
                asset.setAssignedToEmployee(pmr.getRequestedBy());
                itemAssetRepository.save(asset);

                line.setReleasedQuantity(BigDecimal.ONE.setScale(2, RoundingMode.HALF_UP));
                line.setUnitCostSnapshot(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));

                recordMovement(
                        item,
                        location,
                        null,
                        InventoryMovementType.PROJECT_ISSUE,
                        project.getId(),
                        project.getProjectCode() + " / " + pmr.getRequestNumber(),
                        BigDecimal.ONE,
                        BigDecimal.ZERO,
                        warehouseOfficer,
                        "Borrowed equipment " + asset.getAssetTag() + " for project " + project.getProjectCode());
            } else {
                BigDecimal qty = line.getRequestedQuantity();
                InventoryBalance balance = inventoryBalanceRepository
                        .findByItemIdAndLocationId(item.getId(), location.getId())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "No stock balance found for " + item.getItemName()
                                        + " at location " + location.getLocationName() + "."));

                BigDecimal onHand = balance.getQuantityOnHand() != null ? balance.getQuantityOnHand() : BigDecimal.ZERO;
                BigDecimal reserved = balance.getQuantityReserved() != null ? balance.getQuantityReserved() : BigDecimal.ZERO;
                BigDecimal available = onHand.subtract(reserved);
                if (available.compareTo(qty) < 0) {
                    throw new IllegalArgumentException(
                            "Insufficient available stock for " + item.getItemName()
                                    + " at " + location.getLocationName()
                                    + " (available: " + available + ", requested: " + qty + ").");
                }

                balance.setQuantityOnHand(onHand.subtract(qty).setScale(2, RoundingMode.HALF_UP));
                inventoryBalanceRepository.save(balance);

                BigDecimal unitCost = item.getUnitCost() != null
                        ? item.getUnitCost().setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
                line.setReleasedQuantity(qty);
                line.setUnitCostSnapshot(unitCost);

                recordMovement(
                        item,
                        location,
                        null,
                        InventoryMovementType.PROJECT_ISSUE,
                        project.getId(),
                        project.getProjectCode() + " / " + pmr.getRequestNumber(),
                        qty,
                        unitCost,
                        warehouseOfficer,
                        (Boolean.TRUE.equals(pmr.getDirectRelease()) ? "Direct warehouse release" : "Released")
                                + " to project " + project.getProjectCode()
                                + (pmr.getPhase() != null ? " (" + pmr.getPhase().getPhaseName() + ")" : ""));
            }
        }

        pmr.setStatus(ProjectMaterialRequestStatus.RELEASED);
        pmr.setReleasedBy(warehouseOfficer);
        pmr.setReleasedAt(LocalDateTime.now());
        pmr = materialRequestRepository.save(pmr);

        if (project.getStatus() == ProjectStatus.PLANNING) {
            project.setStatus(ProjectStatus.IN_PROGRESS);
            projectRepository.save(project);
        }

        String prefix = Boolean.TRUE.equals(pmr.getDirectRelease())
                ? "Direct warehouse release " : "Warehouse released ";
        saveLog(project, pmr.getPhase(), ProjectLogEventType.MATERIAL_RELEASED, null, null,
                prefix + pmr.getRequestNumber() + " (" + pmr.getItems().size() + " item(s)).",
                warehouseOfficer);

        return ProjectMaterialRequestResponse.fromEntity(pmr);
    }

    private Project requireEditableProject(UUID projectId) {
        Project project = projectRepository.findWithDetailsById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found with id: " + projectId));
        if (project.getStatus() == ProjectStatus.COMPLETED || project.getStatus() == ProjectStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "Project " + project.getProjectCode() + " is " + project.getStatus() + " and cannot be modified.");
        }
        return project;
    }

    /**
     * Simple average of all phases' progressPercent. Does NOT auto-complete at 100%.
     */
    private void recomputeProjectProgress(Project project) {
        List<ProjectPhase> phases = projectPhaseRepository.findAllByProjectIdOrderByPhaseOrderAscCreatedAtAsc(project.getId());
        if (phases.isEmpty()) {
            project.setOverallProgressPercent(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        } else {
            BigDecimal sum = phases.stream()
                    .map(p -> p.getProgressPercent() != null ? p.getProgressPercent() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal avg = sum.divide(BigDecimal.valueOf(phases.size()), 2, RoundingMode.HALF_UP);
            project.setOverallProgressPercent(avg);
            if (project.getStatus() == ProjectStatus.PLANNING && avg.compareTo(BigDecimal.ZERO) > 0) {
                project.setStatus(ProjectStatus.IN_PROGRESS);
            }
        }
        projectRepository.save(project);
    }

    private void applyPhaseStatusFromProgress(ProjectPhase phase) {
        BigDecimal pct = phase.getProgressPercent() != null ? phase.getProgressPercent() : BigDecimal.ZERO;
        if (pct.compareTo(HUNDRED) >= 0) {
            phase.setStatus(ProjectPhaseStatus.COMPLETED);
            if (phase.getCompletedAt() == null) {
                phase.setCompletedAt(LocalDateTime.now());
            }
        } else if (pct.compareTo(BigDecimal.ZERO) > 0) {
            phase.setStatus(ProjectPhaseStatus.IN_PROGRESS);
            phase.setCompletedAt(null);
        } else {
            phase.setStatus(ProjectPhaseStatus.NOT_STARTED);
            phase.setCompletedAt(null);
        }
    }

    private BigDecimal clampPercent(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        if (value.compareTo(HUNDRED) > 0) {
            return HUNDRED;
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private void recordMovement(
            Item item,
            StorageLocation fromLocation,
            StorageLocation toLocation,
            InventoryMovementType type,
            UUID referenceId,
            String referenceNumber,
            BigDecimal quantity,
            BigDecimal unitCost,
            Employees performedBy,
            String remarks) {
        InventoryMovement movement = new InventoryMovement();
        movement.setItem(item);
        movement.setFromLocation(fromLocation);
        movement.setToLocation(toLocation);
        movement.setMovementType(type);
        movement.setReferenceId(referenceId);
        movement.setReferenceNumber(referenceNumber);
        movement.setQuantity(quantity.setScale(2, RoundingMode.HALF_UP));
        movement.setUnitCost(unitCost != null ? unitCost.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        movement.setPerformedBy(performedBy);
        movement.setMovementDate(LocalDateTime.now());
        movement.setRemarks(remarks);
        inventoryMovementRepository.save(movement);
    }

    private void saveLog(
            Project project,
            ProjectPhase phase,
            ProjectLogEventType type,
            BigDecimal previousPct,
            BigDecimal newPct,
            String remarks,
            Employees actor) {
        ProjectProgressLog log = new ProjectProgressLog();
        log.setProject(project);
        log.setPhase(phase);
        log.setEventType(type);
        log.setPreviousPercent(previousPct);
        log.setNewPercent(newPct);
        log.setRemarks(remarks);
        log.setLoggedBy(actor);
        log.setLoggedAt(LocalDateTime.now());
        progressLogRepository.save(log);
    }

    private String resolveProjectCode(String requestedCode) {
        String trimmed = trimToNull(requestedCode);
        if (trimmed != null) {
            String normalized = trimmed.toUpperCase();
            if (projectRepository.existsByProjectCodeIgnoreCase(normalized)) {
                throw new IllegalArgumentException("Project code already exists: " + normalized);
            }
            return normalized;
        }
        int year = LocalDate.now().getYear();
        String prefix = "PRJ-" + year + "-";
        long count = projectRepository.countByProjectCodeStartingWith("PRJ-" + year) + 1;
        String candidate = String.format("%s%04d", prefix, count);
        while (projectRepository.existsByProjectCodeIgnoreCase(candidate)) {
            count++;
            candidate = String.format("%s%04d", prefix, count);
        }
        return candidate;
    }

    private String generateRequestNumber() {
        int year = LocalDate.now().getYear();
        String prefix = "PMR-" + year + "-";
        long count = materialRequestRepository.countByRequestNumberStartingWith("PMR-" + year) + 1;
        String candidate = String.format("%s%04d", prefix, count);
        while (materialRequestRepository.existsByRequestNumberIgnoreCase(candidate)) {
            count++;
            candidate = String.format("%s%04d", prefix, count);
        }
        return candidate;
    }

    private Map<UUID, int[]> loadPhaseCountsBatch(List<UUID> projectIds) {
        List<Object[]> rows = projectPhaseRepository.countPhasesByProjectIds(projectIds);
        if (rows == null || rows.isEmpty()) return Collections.emptyMap();
        Map<UUID, int[]> map = new HashMap<>();
        for (Object[] row : rows) {
            if (row != null && row.length >= 3 && row[0] instanceof UUID id) {
                map.put(id, new int[]{(int) toLong(row[1]), (int) toLong(row[2])});
            }
        }
        return map;
    }

    private Map<UUID, Integer> loadPendingRequestCountsBatch(List<UUID> projectIds) {
        List<Object[]> rows = materialRequestRepository.countPendingRequestsByProjectIds(projectIds);
        if (rows == null || rows.isEmpty()) return Collections.emptyMap();
        Map<UUID, Integer> map = new HashMap<>();
        for (Object[] row : rows) {
            if (row != null && row.length >= 2 && row[0] instanceof UUID id) {
                map.put(id, (int) toLong(row[1]));
            }
        }
        return map;
    }

    private Map<UUID, Object[]> loadCostsAndBorrowedAssetsBatch(List<UUID> projectIds) {
        List<Object[]> rows = materialRequestItemRepository.aggregateCostsAndBorrowedAssetsByProjectIds(projectIds);
        if (rows == null || rows.isEmpty()) return Collections.emptyMap();
        Map<UUID, Object[]> map = new HashMap<>();
        for (Object[] row : rows) {
            if (row != null && row.length >= 4 && row[0] instanceof UUID id) {
                map.put(id, new Object[]{toBigDecimal(row[1]), toBigDecimal(row[2]), (int) toLong(row[3])});
            }
        }
        return map;
    }

    private String trimToNull(String val) {
        return (val != null && !val.trim().isEmpty()) ? val.trim() : null;
    }

    private long toLong(Object val) {
        return val instanceof Number n ? n.longValue() : 0L;
    }

    private BigDecimal toBigDecimal(Object val) {
        if (val instanceof BigDecimal bd) return bd;
        if (val instanceof Number n) return BigDecimal.valueOf(n.doubleValue());
        return BigDecimal.ZERO;
    }
}
