package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.PagedResponse;
import com.mstiniofoodplant.mstone.dto.project.ProjectCompleteRequest;
import com.mstiniofoodplant.mstone.dto.project.ProjectDetailResponse;
import com.mstiniofoodplant.mstone.dto.project.ProjectMaterialRequestCreate;
import com.mstiniofoodplant.mstone.dto.project.ProjectMaterialRequestResponse;
import com.mstiniofoodplant.mstone.dto.project.ProjectMaterialReturnRequest;
import com.mstiniofoodplant.mstone.dto.project.ProjectPhaseProgressRequest;
import com.mstiniofoodplant.mstone.dto.project.ProjectSummaryResponse;
import com.mstiniofoodplant.mstone.enums.AssetCondition;
import com.mstiniofoodplant.mstone.enums.AssetStatus;
import com.mstiniofoodplant.mstone.enums.InventoryMovementType;
import com.mstiniofoodplant.mstone.enums.ProjectCategory;
import com.mstiniofoodplant.mstone.enums.ProjectMaterialRequestStatus;
import com.mstiniofoodplant.mstone.enums.ProjectStatus;
import com.mstiniofoodplant.mstone.enums.TrackingType;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.InventoryBalance;
import com.mstiniofoodplant.mstone.model.InventoryMovement;
import com.mstiniofoodplant.mstone.model.Item;
import com.mstiniofoodplant.mstone.model.ItemAsset;
import com.mstiniofoodplant.mstone.model.Project;
import com.mstiniofoodplant.mstone.model.ProjectMaterialRequest;
import com.mstiniofoodplant.mstone.model.ProjectMaterialRequestItem;
import com.mstiniofoodplant.mstone.model.ProjectPhase;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock private ProjectRepository projectRepository;
    @Mock private ProjectPhaseRepository projectPhaseRepository;
    @Mock private ProjectMaterialRequestRepository materialRequestRepository;
    @Mock private ProjectMaterialRequestItemRepository materialRequestItemRepository;
    @Mock private ProjectProgressLogRepository progressLogRepository;
    @Mock private EmployeesRepository employeesRepository;
    @Mock private DepartmentRepository departmentRepository;
    @Mock private ItemRepository itemRepository;
    @Mock private ItemAssetRepository itemAssetRepository;
    @Mock private StorageLocationRepository storageLocationRepository;
    @Mock private InventoryBalanceRepository inventoryBalanceRepository;
    @Mock private InventoryMovementRepository inventoryMovementRepository;

    @InjectMocks
    private ProjectService projectService;

    private Employees warehouseOfficer;
    private Employees electrician;
    private Project project;
    private StorageLocation mainLocation;
    private Item wireItem;
    private Item drillItem;
    private ItemAsset drillAsset;

    @BeforeEach
    void setUp() {
        warehouseOfficer = new Employees();
        warehouseOfficer.setId(UUID.randomUUID());
        warehouseOfficer.setFirstName("Maria");
        warehouseOfficer.setLastName("Santos");

        electrician = new Employees();
        electrician.setId(UUID.randomUUID());
        electrician.setFirstName("Carlos");
        electrician.setLastName("Reyes");

        project = new Project();
        project.setId(UUID.randomUUID());
        project.setProjectCode("PRJ-2026-0001");
        project.setTitle("Cold Storage Electrical Upgrade");
        project.setCategory(ProjectCategory.ELECTRICAL);
        project.setStatus(ProjectStatus.PLANNING);
        project.setEstimatedBudget(new BigDecimal("50000.00"));
        project.setOverallProgressPercent(BigDecimal.ZERO);

        mainLocation = new StorageLocation();
        mainLocation.setId(UUID.randomUUID());
        mainLocation.setLocationCode("LOC-A1");
        mainLocation.setLocationName("Electrical Storage");

        wireItem = new Item();
        wireItem.setId(UUID.randomUUID());
        wireItem.setItemCode("WIRE-12AWG");
        wireItem.setItemName("THHN Copper Wire 12AWG");
        wireItem.setTrackingType(TrackingType.QUANTITY);
        wireItem.setUnitCost(new BigDecimal("150.00"));
        wireItem.setIsActive(true);

        drillItem = new Item();
        drillItem.setId(UUID.randomUUID());
        drillItem.setItemCode("TOOL-DRILL");
        drillItem.setItemName("Hammer Drill");
        drillItem.setTrackingType(TrackingType.INDIVIDUAL);
        drillItem.setUnitCost(new BigDecimal("8500.00"));
        drillItem.setIsActive(true);

        drillAsset = new ItemAsset();
        drillAsset.setId(UUID.randomUUID());
        drillAsset.setItem(drillItem);
        drillAsset.setAssetTag("AST-DRILL-01");
        drillAsset.setAssetStatus(AssetStatus.AVAILABLE);
        drillAsset.setCondition(AssetCondition.GOOD);
    }

    @Test
    void updatePhaseProgress_ComputesSimpleAverageAndDoesNotAutoCompleteAt100() {
        ProjectPhase p1 = new ProjectPhase();
        p1.setId(UUID.randomUUID());
        p1.setProject(project);
        p1.setPhaseOrder(1);
        p1.setPhaseName("Rough-In");
        p1.setProgressPercent(new BigDecimal("100.00"));

        ProjectPhase p2 = new ProjectPhase();
        p2.setId(UUID.randomUUID());
        p2.setProject(project);
        p2.setPhaseOrder(2);
        p2.setPhaseName("Panel Termination");
        p2.setProgressPercent(new BigDecimal("50.00"));

        when(projectRepository.findWithDetailsById(project.getId())).thenReturn(Optional.of(project));
        when(projectPhaseRepository.findById(p2.getId())).thenReturn(Optional.of(p2));
        when(projectPhaseRepository.save(any(ProjectPhase.class))).thenAnswer(inv -> inv.getArgument(0));
        when(projectPhaseRepository.findAllByProjectIdOrderByPhaseOrderAscCreatedAtAsc(project.getId()))
                .thenReturn(List.of(p1, p2));
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));
        when(materialRequestRepository.findAllByProjectIdOrderByRequestedAtDesc(project.getId()))
                .thenReturn(Collections.emptyList());
        when(progressLogRepository.findRecentByProjectId(eq(project.getId()), any(Pageable.class)))
                .thenReturn(Collections.emptyList());

        ProjectDetailResponse detail = projectService.updatePhaseProgress(
                project.getId(),
                p2.getId(),
                new ProjectPhaseProgressRequest(new BigDecimal("100.00"), "Panel done"),
                warehouseOfficer);

        assertEquals(new BigDecimal("100.00"), detail.project().overallProgressPercent());
        // Must remain IN_PROGRESS until explicit inspection sign-off
        assertEquals(ProjectStatus.IN_PROGRESS, detail.project().status());
    }

    @Test
    void completeProject_BlocksWhenUnreturnedAssetsOrIncompletePhases_SucceedsWhenReady() {
        ProjectPhase p1 = new ProjectPhase();
        p1.setId(UUID.randomUUID());
        p1.setProject(project);
        p1.setPhaseName("Installation");
        p1.setProgressPercent(new BigDecimal("80.00"));

        when(projectRepository.findWithDetailsById(project.getId())).thenReturn(Optional.of(project));
        when(projectPhaseRepository.findAllByProjectIdOrderByPhaseOrderAscCreatedAtAsc(project.getId()))
                .thenReturn(List.of(p1));

        // 1. Blocked while phase < 100%
        assertThrows(IllegalArgumentException.class, () ->
                projectService.completeProject(project.getId(), new ProjectCompleteRequest("Inspected OK"), warehouseOfficer));

        // 2. Phase hits 100%, but 1 borrowed tool is still unreturned -> blocked
        p1.setProgressPercent(new BigDecimal("100.00"));
        when(materialRequestItemRepository.countUnreturnedBorrowedAssetsByProjectId(project.getId())).thenReturn(1L);
        assertThrows(IllegalArgumentException.class, () ->
                projectService.completeProject(project.getId(), new ProjectCompleteRequest("Inspected OK"), warehouseOfficer));

        // 3. Asset returned -> succeeds and records inspector
        when(materialRequestItemRepository.countUnreturnedBorrowedAssetsByProjectId(project.getId())).thenReturn(0L);
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));
        when(materialRequestRepository.findAllByProjectIdOrderByRequestedAtDesc(project.getId()))
                .thenReturn(Collections.emptyList());
        when(progressLogRepository.findRecentByProjectId(eq(project.getId()), any(Pageable.class)))
                .thenReturn(Collections.emptyList());

        ProjectDetailResponse completed = projectService.completeProject(
                project.getId(), new ProjectCompleteRequest("All wiring passed QA & safety inspection"), warehouseOfficer);

        assertEquals(ProjectStatus.COMPLETED, completed.project().status());
        assertEquals("Maria Santos", completed.project().inspectedByEmployeeName());
        assertEquals("All wiring passed QA & safety inspection", completed.project().inspectionRemarks());
    }

    @Test
    void createMaterialRequest_TwoStepDoesNotDeductStockUntilWarehouseRelease() {
        when(projectRepository.findWithDetailsById(project.getId())).thenReturn(Optional.of(project));
        when(itemRepository.findById(wireItem.getId())).thenReturn(Optional.of(wireItem));
        when(storageLocationRepository.findById(mainLocation.getId())).thenReturn(Optional.of(mainLocation));
        when(materialRequestRepository.save(any(ProjectMaterialRequest.class))).thenAnswer(inv -> {
            ProjectMaterialRequest r = inv.getArgument(0);
            if (r.getId() == null) r.setId(UUID.randomUUID());
            return r;
        });

        ProjectMaterialRequestCreate req = new ProjectMaterialRequestCreate(
                null, null, false, "Rough-in wiring", null,
                List.of(new ProjectMaterialRequestCreate.LineItem(
                        wireItem.getId(), null, mainLocation.getId(), new BigDecimal("10.00"), null))
        );

        ProjectMaterialRequestResponse created = projectService.createMaterialRequest(
                project.getId(), req, electrician, false);

        assertEquals(ProjectMaterialRequestStatus.REQUESTED, created.status());
        assertEquals(new BigDecimal("0.00"), created.netMaterialCost());
        verify(inventoryBalanceRepository, never()).save(any());
        verify(inventoryMovementRepository, never()).save(any());
    }

    @Test
    void createMaterialRequest_DirectWarehouseReleaseBypass_RejectsNonWarehouseAndReleasesForInventory() {
        when(projectRepository.findWithDetailsById(project.getId())).thenReturn(Optional.of(project));

        ProjectMaterialRequestCreate directReq = new ProjectMaterialRequestCreate(
                null, electrician.getId(), true, "Walk-in electrician pickup", null,
                List.of(
                        new ProjectMaterialRequestCreate.LineItem(
                                wireItem.getId(), null, mainLocation.getId(), new BigDecimal("10.00"), null),
                        new ProjectMaterialRequestCreate.LineItem(
                                drillItem.getId(), drillAsset.getId(), mainLocation.getId(), BigDecimal.ONE, "Borrowed drill")
                )
        );

        // Non-warehouse user cannot bypass request queue
        assertThrows(AccessDeniedException.class, () ->
                projectService.createMaterialRequest(project.getId(), directReq, electrician, false));

        // Warehouse officer CAN bypass request queue in one atomic step
        InventoryBalance wireBalance = new InventoryBalance(wireItem, mainLocation, new BigDecimal("50.00"));
        when(employeesRepository.findById(electrician.getId())).thenReturn(Optional.of(electrician));
        when(itemRepository.findById(wireItem.getId())).thenReturn(Optional.of(wireItem));
        when(itemRepository.findById(drillItem.getId())).thenReturn(Optional.of(drillItem));
        when(itemAssetRepository.findById(drillAsset.getId())).thenReturn(Optional.of(drillAsset));
        when(storageLocationRepository.findById(mainLocation.getId())).thenReturn(Optional.of(mainLocation));
        when(inventoryBalanceRepository.findByItemIdAndLocationId(wireItem.getId(), mainLocation.getId()))
                .thenReturn(Optional.of(wireBalance));
        when(materialRequestRepository.save(any(ProjectMaterialRequest.class))).thenAnswer(inv -> {
            ProjectMaterialRequest r = inv.getArgument(0);
            if (r.getId() == null) r.setId(UUID.randomUUID());
            return r;
        });

        ProjectMaterialRequestResponse res = projectService.createMaterialRequest(
                project.getId(), directReq, warehouseOfficer, true);

        assertEquals(ProjectMaterialRequestStatus.RELEASED, res.status());
        assertTrue(res.directRelease());
        assertEquals("Carlos Reyes", res.requestedByEmployeeName());
        assertEquals("Maria Santos", res.releasedByEmployeeName());
        // Wire stock deducted: 50 - 10 = 40
        assertEquals(new BigDecimal("40.00"), wireBalance.getQuantityOnHand());
        // Drill asset marked ISSUED and assigned to walk-in electrician
        assertEquals(AssetStatus.ISSUED, drillAsset.getAssetStatus());
        assertEquals(electrician, drillAsset.getAssignedToEmployee());
        // Net material cost counts ONLY consumable wire (10 * 150 = 1500), NOT borrowed drill (8500)
        assertEquals(new BigDecimal("1500.00"), res.netMaterialCost());

        ArgumentCaptor<InventoryMovement> mvCaptor = ArgumentCaptor.forClass(InventoryMovement.class);
        verify(inventoryMovementRepository, atLeastOnce()).save(mvCaptor.capture());
        assertTrue(mvCaptor.getAllValues().stream()
                .allMatch(m -> m.getMovementType() == InventoryMovementType.PROJECT_ISSUE));
    }

    @Test
    void returnMaterialRequestItems_CreditsLeftoverCostAndRestoresBorrowedAsset() {
        ProjectMaterialRequest pmr = new ProjectMaterialRequest();
        pmr.setId(UUID.randomUUID());
        pmr.setRequestNumber("PMR-2026-0001");
        pmr.setProject(project);
        pmr.setStatus(ProjectMaterialRequestStatus.RELEASED);
        pmr.setRequestedBy(electrician);

        ProjectMaterialRequestItem wireLine = new ProjectMaterialRequestItem();
        wireLine.setId(UUID.randomUUID());
        wireLine.setItem(wireItem);
        wireLine.setLocation(mainLocation);
        wireLine.setRequestedQuantity(new BigDecimal("10.00"));
        wireLine.setReleasedQuantity(new BigDecimal("10.00"));
        wireLine.setReturnedQuantity(BigDecimal.ZERO);
        wireLine.setUnitCostSnapshot(new BigDecimal("150.00"));
        pmr.addItem(wireLine);

        drillAsset.setAssetStatus(AssetStatus.ISSUED);
        drillAsset.setAssignedToEmployee(electrician);
        ProjectMaterialRequestItem drillLine = new ProjectMaterialRequestItem();
        drillLine.setId(UUID.randomUUID());
        drillLine.setItem(drillItem);
        drillLine.setAsset(drillAsset);
        drillLine.setLocation(mainLocation);
        drillLine.setRequestedQuantity(BigDecimal.ONE);
        drillLine.setReleasedQuantity(BigDecimal.ONE);
        drillLine.setReturnedQuantity(BigDecimal.ZERO);
        drillLine.setUnitCostSnapshot(BigDecimal.ZERO);
        pmr.addItem(drillLine);

        InventoryBalance wireBalance = new InventoryBalance(wireItem, mainLocation, new BigDecimal("40.00"));

        when(materialRequestRepository.findWithDetailsById(pmr.getId())).thenReturn(Optional.of(pmr));
        when(inventoryBalanceRepository.findByItemIdAndLocationId(wireItem.getId(), mainLocation.getId()))
                .thenReturn(Optional.of(wireBalance));
        when(materialRequestRepository.save(any(ProjectMaterialRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        // Return 3 leftover wires + borrowed drill in GOOD condition
        ProjectMaterialReturnRequest retReq = new ProjectMaterialReturnRequest(
                "Project phase done",
                List.of(
                        new ProjectMaterialReturnRequest.ReturnLine(
                                wireLine.getId(), new BigDecimal("3.00"), null, null, "Unused wire"),
                        new ProjectMaterialReturnRequest.ReturnLine(
                                drillLine.getId(), BigDecimal.ONE, null, AssetCondition.GOOD, "Clean & working")
                )
        );

        ProjectMaterialRequestResponse res = projectService.returnMaterialRequestItems(pmr.getId(), retReq, warehouseOfficer);

        assertEquals(ProjectMaterialRequestStatus.PARTIALLY_RETURNED, res.status());
        // Wire stock restored: 40 + 3 = 43
        assertEquals(new BigDecimal("43.00"), wireBalance.getQuantityOnHand());
        // Net cost: (10 - 3) * 150 = 1050.00
        assertEquals(new BigDecimal("1500.00"), res.totalConsumedCost());
        assertEquals(new BigDecimal("450.00"), res.totalReturnedCredit());
        assertEquals(new BigDecimal("1050.00"), res.netMaterialCost());
        // Borrowed drill restored to AVAILABLE & unassigned
        assertEquals(AssetStatus.AVAILABLE, drillAsset.getAssetStatus());
        assertNull(drillAsset.getAssignedToEmployee());
    }

    @Test
    void searchProjectsPaged_UsesBatchedAggregatesAndClampsMaxSizeTo100() {
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        when(projectRepository.searchProjectsPaged(any(), any(), any(), any(), pageableCaptor.capture()))
                .thenAnswer(inv -> new PageImpl<>(List.of(project), inv.getArgument(4), 1L));
        when(projectPhaseRepository.countPhasesByProjectIds(List.of(project.getId())))
                .thenReturn(Collections.singletonList(new Object[]{project.getId(), 4L, 2L}));
        when(materialRequestRepository.countPendingRequestsByProjectIds(List.of(project.getId())))
                .thenReturn(Collections.singletonList(new Object[]{project.getId(), 1L}));
        when(materialRequestItemRepository.aggregateCostsAndBorrowedAssetsByProjectIds(List.of(project.getId())))
                .thenReturn(Collections.singletonList(new Object[]{
                        project.getId(), new BigDecimal("12000.00"), new BigDecimal("2000.00"), 2L
                }));

        PagedResponse<ProjectSummaryResponse> page = projectService.searchProjectsPaged(
                null, null, null, null, -1, 500, "estimatedBudget", "desc");

        assertEquals(0, pageableCaptor.getValue().getPageNumber());
        assertEquals(100, pageableCaptor.getValue().getPageSize());
        assertEquals(1, page.getContent().size());
        ProjectSummaryResponse summary = page.getContent().get(0);
        assertEquals(new BigDecimal("10000.00"), summary.netMaterialCost());
        assertEquals(new BigDecimal("40000.00"), summary.remainingBudget());
        assertEquals(new BigDecimal("20.00"), summary.budgetUtilizationPercent());
        assertEquals(4, summary.phaseCount());
        assertEquals(2, summary.completedPhaseCount());
        assertEquals(1, summary.pendingRequestCount());
        assertEquals(2, summary.borrowedAssetsOutCount());
    }
}
