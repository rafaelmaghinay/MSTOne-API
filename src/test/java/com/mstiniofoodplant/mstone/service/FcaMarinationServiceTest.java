package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.custody.BirdStockCustodyDashboardResponse;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockReceiptRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockReleaseRequest;
import com.mstiniofoodplant.mstone.dto.custody.FcaAllocationCreateRequest;
import com.mstiniofoodplant.mstone.dto.custody.FcaAllocationResponse;
import com.mstiniofoodplant.mstone.dto.custody.FcaMarinationReportsDto;
import com.mstiniofoodplant.mstone.dto.custody.MarinationBatchCreateRequest;
import com.mstiniofoodplant.mstone.dto.custody.MarinationBatchReleaseRequest;
import com.mstiniofoodplant.mstone.dto.custody.MarinationBatchResponse;
import com.mstiniofoodplant.mstone.dto.custody.MarinationMonitoringCheckRequest;
import com.mstiniofoodplant.mstone.dto.custody.MarinationMonitoringCheckResponse;
import com.mstiniofoodplant.mstone.dto.production.LiveChickenReceiptCreateRequest;
import com.mstiniofoodplant.mstone.enums.BirdStockCategory;
import com.mstiniofoodplant.mstone.enums.BirdStockLocationType;
import com.mstiniofoodplant.mstone.enums.BirdStockMovementType;
import com.mstiniofoodplant.mstone.enums.BirdStockReceiptStatus;
import com.mstiniofoodplant.mstone.enums.BirdStockReceiptType;
import com.mstiniofoodplant.mstone.enums.BirdStockReleaseStatus;
import com.mstiniofoodplant.mstone.enums.BirdStockReleaseType;
import com.mstiniofoodplant.mstone.enums.FcaAllocationStatus;
import com.mstiniofoodplant.mstone.enums.FcaDestination;
import com.mstiniofoodplant.mstone.enums.MarinationBatchStatus;
import com.mstiniofoodplant.mstone.enums.MarinationMethod;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.model.BirdStockBalance;
import com.mstiniofoodplant.mstone.model.BirdStockLocation;
import com.mstiniofoodplant.mstone.model.BirdStockMovement;
import com.mstiniofoodplant.mstone.model.BirdStockProduct;
import com.mstiniofoodplant.mstone.model.BirdStockReceipt;
import com.mstiniofoodplant.mstone.model.BirdStockRelease;
import com.mstiniofoodplant.mstone.model.BirdStockReleaseDetail;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.FcaAllocation;
import com.mstiniofoodplant.mstone.model.MarinationBatch;
import com.mstiniofoodplant.mstone.model.MarinationMonitoringCheck;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.repository.BirdStockAdjustmentRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockBalanceRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockCountRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockLocationRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockMovementRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockProductRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockReceiptRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockReleaseRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockTransferRepository;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.FcaAllocationRepository;
import com.mstiniofoodplant.mstone.repository.LiveChickenReceiptRepository;
import com.mstiniofoodplant.mstone.repository.MarinationBatchRepository;
import com.mstiniofoodplant.mstone.repository.MarinationMonitoringCheckRepository;
import com.mstiniofoodplant.mstone.repository.ProductionAuditLogRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOutputRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FcaMarinationServiceTest {

    @Mock private FcaAllocationRepository fcaAllocationRepository;
    @Mock private MarinationBatchRepository marinationBatchRepository;
    @Mock private MarinationMonitoringCheckRepository monitoringCheckRepository;
    @Mock private ProductionOrderRepository productionOrderRepository;
    @Mock private ProductionOutputRepository productionOutputRepository;
    @Mock private BirdStockProductRepository productRepository;
    @Mock private BirdStockLocationRepository locationRepository;
    @Mock private BirdStockBalanceRepository balanceRepository;
    @Mock private BirdStockMovementRepository movementRepository;
    @Mock private BirdStockReceiptRepository receiptRepository;
    @Mock private BirdStockReleaseRepository releaseRepository;
    @Mock private BirdStockTransferRepository transferRepository;
    @Mock private BirdStockCountRepository countRepository;
    @Mock private BirdStockAdjustmentRepository adjustmentRepository;
    @Mock private LiveChickenReceiptRepository liveChickenReceiptRepository;
    @Mock private ProductionAuditLogRepository productionAuditLogRepository;
    @Mock private EmployeesRepository employeesRepository;
    @Mock private NotificationService notificationService;
    @Mock private CurrentUserResolver currentUserResolver;

    private BirdStockCustodyService custodyService;
    private FcaMarinationService fcaMarinationService;
    private BirdStockCustodyReportService reportService;
    private LiveChickenReceivingService liveChickenReceivingService;
    private HttpServletRequest httpRequest;

    private Employees custodian;
    private Employees supervisor;
    private ProductionOrder order;
    private BirdStockProduct fcaMarinationProduct;
    private BirdStockProduct fcaDirectProduct;
    private BirdStockLocation marinationHoldingRoom;
    private BirdStockLocation fcaDirectHoldingRoom;
    private Map<String, BirdStockBalance> balanceStore;

    @BeforeEach
    void setUp() {
        custodyService = new BirdStockCustodyService(
                productRepository, locationRepository, balanceRepository, movementRepository,
                receiptRepository, releaseRepository, transferRepository, countRepository,
                adjustmentRepository, productionOrderRepository, productionOutputRepository,
                notificationService, currentUserResolver);
        custodyService.setFcaAllocationRepository(fcaAllocationRepository);

        fcaMarinationService = new FcaMarinationService(
                fcaAllocationRepository, marinationBatchRepository, monitoringCheckRepository,
                productionOrderRepository, productRepository, locationRepository, balanceRepository,
                receiptRepository, custodyService, notificationService, currentUserResolver);

        reportService = new BirdStockCustodyReportService(
                custodyService, productRepository, locationRepository, balanceRepository,
                movementRepository, receiptRepository, releaseRepository, countRepository,
                adjustmentRepository, currentUserResolver);
        reportService.setFcaAllocationRepository(fcaAllocationRepository);
        reportService.setMarinationBatchRepository(marinationBatchRepository);
        reportService.setFcaMarinationService(fcaMarinationService);

        liveChickenReceivingService = new LiveChickenReceivingService(
                liveChickenReceiptRepository, productionOrderRepository,
                productionAuditLogRepository, employeesRepository, currentUserResolver);

        httpRequest = mock(HttpServletRequest.class);

        custodian = new Employees();
        custodian.setId(UUID.randomUUID());
        custodian.setFirstName("Juan");
        custodian.setLastName("Custodian");

        supervisor = new Employees();
        supervisor.setId(UUID.randomUUID());
        supervisor.setFirstName("Maria");
        supervisor.setLastName("Supervisor");

        order = new ProductionOrder();
        order.setId(UUID.randomUUID());
        order.setOrderNumber("PO-2026-0101");
        order.setProductionDate(LocalDate.now());
        order.setStatus(ProductionOrderStatus.VALIDATED);

        fcaMarinationProduct = new BirdStockProduct();
        fcaMarinationProduct.setId(UUID.randomUUID());
        fcaMarinationProduct.setProductCode("FCA-MARINATION");
        fcaMarinationProduct.setProductName("FCA Chicken (Marination / Further Processing)");
        fcaMarinationProduct.setStockCategory(BirdStockCategory.FCA_MARINATED);
        fcaMarinationProduct.setClassification("FCA_MARINATION");

        fcaDirectProduct = new BirdStockProduct();
        fcaDirectProduct.setId(UUID.randomUUID());
        fcaDirectProduct.setProductCode("FCA-DIRECT-DISP");
        fcaDirectProduct.setProductName("FCA Chicken (Direct Dispatch)");
        fcaDirectProduct.setStockCategory(BirdStockCategory.FCA_MARINATED);
        fcaDirectProduct.setClassification("FCA_DIRECT_DISPATCH");

        marinationHoldingRoom = new BirdStockLocation();
        marinationHoldingRoom.setId(UUID.randomUUID());
        marinationHoldingRoom.setLocationCode("BSC-MAR-HOLD-1");
        marinationHoldingRoom.setLocationName("Marination Curing Holding Room");
        marinationHoldingRoom.setLocationType(BirdStockLocationType.HOLDING_ROOM);

        fcaDirectHoldingRoom = new BirdStockLocation();
        fcaDirectHoldingRoom.setId(UUID.randomUUID());
        fcaDirectHoldingRoom.setLocationCode("BSC-FCA-HOLD-1");
        fcaDirectHoldingRoom.setLocationName("FCA Direct Dispatch Holding Room");
        fcaDirectHoldingRoom.setLocationType(BirdStockLocationType.HOLDING_ROOM);

        balanceStore = new HashMap<>();

        lenient().when(currentUserResolver.resolveCurrentEmployee(httpRequest)).thenReturn(custodian);
        lenient().when(balanceRepository.findByProductIdAndLocationId(any(), any())).thenAnswer(inv -> {
            String key = inv.getArgument(0) + "|" + inv.getArgument(1);
            return Optional.ofNullable(balanceStore.get(key));
        });
        lenient().when(balanceRepository.save(any(BirdStockBalance.class))).thenAnswer(inv -> {
            BirdStockBalance b = inv.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID());
            balanceStore.put(b.getProduct().getId() + "|" + b.getLocation().getId(), b);
            return b;
        });
        lenient().when(movementRepository.save(any(BirdStockMovement.class))).thenAnswer(inv -> {
            BirdStockMovement m = inv.getArgument(0);
            if (m.getId() == null) m.setId(UUID.randomUUID());
            return m;
        });
        lenient().when(monitoringCheckRepository.findByBatchIdOrderByCheckedAtDesc(any())).thenReturn(Collections.emptyList());
    }

    @Test
    @DisplayName("10E: FCA allocation initiates pending FCA_HANDOVER receipt in Holding Room and notifies Stock Custodian")
    void createFcaAllocation_CreatesPendingHandoverAndNotifiesCustodian() {
        when(productionOrderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(productRepository.findFirstByClassificationIgnoreCaseAndIsActiveTrue("FCA_MARINATION"))
                .thenReturn(Optional.of(fcaMarinationProduct));
        when(locationRepository.findByLocationCodeIgnoreCase("BSC-MAR-HOLD-1"))
                .thenReturn(Optional.of(marinationHoldingRoom));
        when(receiptRepository.save(any(BirdStockReceipt.class))).thenAnswer(inv -> {
            BirdStockReceipt r = inv.getArgument(0);
            r.setId(UUID.randomUUID());
            return r;
        });
        when(fcaAllocationRepository.save(any(FcaAllocation.class))).thenAnswer(inv -> {
            FcaAllocation a = inv.getArgument(0);
            a.setId(UUID.randomUUID());
            return a;
        });

        FcaAllocationCreateRequest req = new FcaAllocationCreateRequest();
        req.setProductionOrderId(order.getId());
        req.setDestination(FcaDestination.MARINATION);
        req.setFcaHeads(500);
        req.setFcaWeightKg(new BigDecimal("825.500"));
        req.setRemarks("Batch A for rubbed marination");

        FcaAllocationResponse res = fcaMarinationService.createFcaAllocation(req, httpRequest);

        assertNotNull(res.getId());
        assertEquals(FcaDestination.MARINATION, res.getDestination());
        assertEquals(FcaAllocationStatus.HANDED_OVER, res.getStatus());
        assertEquals(500, res.getFcaHeads());
        assertNotNull(res.getHandoverReceiptId());
        assertEquals("Marination Curing Holding Room", res.getHoldingLocationName());

        verify(notificationService, atLeastOnce()).sendRoleNotification(
                eq("STOCK_CUSTODIAN"), anyString(), anyString(), eq("FCA_HANDOVER_READY"),
                eq("HIGH"), anyString(), anyString(), eq("BIRD_STOCK_RECEIPT"));
    }

    @Test
    @DisplayName("10E: Marination batch requires confirmed FCA custody and sets 6h Tumbler / 8h Rubbed duration without auto-starting timer")
    void createMarinationBatch_EnforcesConfirmedCustodyAndDurations() {
        FcaAllocation alloc = new FcaAllocation();
        alloc.setId(UUID.randomUUID());
        alloc.setAllocationNumber("FCA-2026-0001");
        alloc.setProductionOrder(order);
        alloc.setDestination(FcaDestination.MARINATION);
        alloc.setHoldingLocation(marinationHoldingRoom);
        alloc.setStatus(FcaAllocationStatus.HANDED_OVER); // Not yet confirmed!

        when(fcaAllocationRepository.findById(alloc.getId())).thenReturn(Optional.of(alloc));

        MarinationBatchCreateRequest req = new MarinationBatchCreateRequest();
        req.setFcaAllocationId(alloc.getId());
        req.setMarinationMethod(MarinationMethod.RUBBED_MARINATION);
        req.setInitialHeads(300);
        req.setInitialWeightKg(new BigDecimal("500.000"));

        // Must fail while FCA handover is not confirmed
        assertThrows(IllegalStateException.class, () -> fcaMarinationService.createMarinationBatch(req, httpRequest));

        // Now confirm in custody and seed holding-room balance
        alloc.setStatus(FcaAllocationStatus.CONFIRMED_IN_CUSTODY);
        BirdStockBalance bal = new BirdStockBalance(fcaMarinationProduct, marinationHoldingRoom);
        bal.setHeadsOnHand(500);
        bal.setWeightKgOnHand(new BigDecimal("825.500"));
        balanceStore.put(fcaMarinationProduct.getId() + "|" + marinationHoldingRoom.getId(), bal);

        when(productRepository.findFirstByClassificationIgnoreCaseAndIsActiveTrue("FCA_MARINATION"))
                .thenReturn(Optional.of(fcaMarinationProduct));
        when(marinationBatchRepository.save(any(MarinationBatch.class))).thenAnswer(inv -> {
            MarinationBatch b = inv.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID());
            return b;
        });

        MarinationBatchResponse created = fcaMarinationService.createMarinationBatch(req, httpRequest);
        assertEquals(MarinationBatchStatus.CREATED, created.getStatus());
        assertEquals(8, created.getCuringDurationHours());
        assertEquals("Release to Next Processing Stage", created.getNextProcess());
        assertNull(created.getCuringStartedAt());
        assertNull(created.getRequiredCompletionAt());

        // Start curing explicitly -> timer begins now and requiredCompletionAt = start + 8h
        MarinationBatch entity = new MarinationBatch();
        entity.setId(created.getId());
        entity.setBatchNumber(created.getBatchNumber());
        entity.setProduct(fcaMarinationProduct);
        entity.setLocation(marinationHoldingRoom);
        entity.setMarinationMethod(MarinationMethod.RUBBED_MARINATION);
        entity.setCuringDurationHours(8);
        entity.setNextProcess(MarinationMethod.RUBBED_MARINATION.getNextProcess());
        entity.setInitialHeads(300);
        entity.setInitialWeightKg(new BigDecimal("500.000"));
        entity.setStatus(MarinationBatchStatus.CREATED);
        when(marinationBatchRepository.findById(entity.getId())).thenReturn(Optional.of(entity));

        MarinationBatchResponse curing = fcaMarinationService.startCuring(entity.getId(), httpRequest);
        assertEquals(MarinationBatchStatus.CURING, curing.getStatus());
        assertNotNull(curing.getCuringStartedAt());
        assertEquals(curing.getCuringStartedAt().plusHours(8), curing.getRequiredCompletionAt());
    }

    @Test
    @DisplayName("10E/10G: Scheduled curing timer check sends nearly-complete and completed alerts WITHOUT auto-releasing stock")
    void checkCuringTimers_NotifiesWithoutAutoReleasingStock() {
        LocalDateTime now = LocalDateTime.now();

        MarinationBatch nearlyBatch = new MarinationBatch();
        nearlyBatch.setId(UUID.randomUUID());
        nearlyBatch.setBatchNumber("MAR-2026-0001");
        nearlyBatch.setMarinationMethod(MarinationMethod.TUMBLER_PREPARATION);
        nearlyBatch.setCuringDurationHours(6);
        nearlyBatch.setNextProcess("Release to Tumbler");
        nearlyBatch.setStatus(MarinationBatchStatus.CURING);
        nearlyBatch.setCuringStartedAt(now.minusHours(5).minusMinutes(45));
        nearlyBatch.setRequiredCompletionAt(now.plusMinutes(15));
        nearlyBatch.setNearlyCompleteNotified(false);
        nearlyBatch.setCompletedNotified(false);

        MarinationBatch elapsedBatch = new MarinationBatch();
        elapsedBatch.setId(UUID.randomUUID());
        elapsedBatch.setBatchNumber("MAR-2026-0002");
        elapsedBatch.setMarinationMethod(MarinationMethod.RUBBED_MARINATION);
        elapsedBatch.setCuringDurationHours(8);
        elapsedBatch.setNextProcess("Release to Next Processing Stage");
        elapsedBatch.setStatus(MarinationBatchStatus.CURING);
        elapsedBatch.setCuringStartedAt(now.minusHours(8).minusMinutes(5));
        elapsedBatch.setRequiredCompletionAt(now.minusMinutes(5));
        elapsedBatch.setNearlyCompleteNotified(true);
        elapsedBatch.setCompletedNotified(false);

        when(marinationBatchRepository.findByStatusOrderByRequiredCompletionAtAsc(MarinationBatchStatus.CURING))
                .thenReturn(Arrays.asList(nearlyBatch, elapsedBatch));
        when(marinationBatchRepository.save(any(MarinationBatch.class))).thenAnswer(inv -> inv.getArgument(0));

        Map<String, Integer> result = fcaMarinationService.checkCuringTimers();

        assertEquals(2, result.get("checkedBatches"));
        assertEquals(1, result.get("nearlyCompleteAlertsSent"));
        assertEquals(1, result.get("completedAlertsSent"));
        // Crucial control: neither batch is auto-released!
        assertEquals(MarinationBatchStatus.CURING, elapsedBatch.getStatus());
        assertNull(elapsedBatch.getReleasedAt());
        assertTrue(nearlyBatch.getNearlyCompleteNotified());
        assertTrue(elapsedBatch.getCompletedNotified());

        verify(notificationService, atLeastOnce()).sendRoleNotification(
                eq("STOCK_CUSTODIAN"), anyString(), anyString(), eq("MARINATION_CURING_NEARLY_COMPLETE"),
                eq("MEDIUM"), anyString(), anyString(), eq("MARINATION_BATCH"));
        verify(notificationService, atLeastOnce()).sendRoleNotification(
                eq("STOCK_CUSTODIAN"), anyString(), anyString(), eq("MARINATION_CURING_COMPLETED"),
                eq("HIGH"), anyString(), anyString(), eq("MARINATION_BATCH"));
        verify(notificationService, atLeastOnce()).sendRoleNotification(
                eq("PRODUCTION_SUPERVISOR"), anyString(), anyString(), eq("MARINATION_CURING_COMPLETED"),
                eq("HIGH"), anyString(), anyString(), eq("MARINATION_BATCH"));
    }

    @Test
    @DisplayName("10E: Early release requires authorized approver AND mandatory reason; normal release deducts ledger and flags discrepancy")
    void releaseBatch_EnforcesEarlyReleaseControlsAndTracksDiscrepancy() {
        BirdStockBalance bal = new BirdStockBalance(fcaMarinationProduct, marinationHoldingRoom);
        bal.setHeadsOnHand(400);
        bal.setWeightKgOnHand(new BigDecimal("680.000"));
        balanceStore.put(fcaMarinationProduct.getId() + "|" + marinationHoldingRoom.getId(), bal);

        MarinationBatch curingBatch = new MarinationBatch();
        curingBatch.setId(UUID.randomUUID());
        curingBatch.setBatchNumber("MAR-2026-0003");
        curingBatch.setProductionOrder(order);
        curingBatch.setProduct(fcaMarinationProduct);
        curingBatch.setLocation(marinationHoldingRoom);
        curingBatch.setMarinationMethod(MarinationMethod.TUMBLER_PREPARATION);
        curingBatch.setCuringDurationHours(6);
        curingBatch.setNextProcess("Release to Tumbler");
        curingBatch.setInitialHeads(200);
        curingBatch.setInitialWeightKg(new BigDecimal("340.000"));
        curingBatch.setStatus(MarinationBatchStatus.CURING);
        curingBatch.setCuringStartedAt(LocalDateTime.now().minusHours(2));
        curingBatch.setRequiredCompletionAt(LocalDateTime.now().plusHours(4)); // 4 hours left!

        when(marinationBatchRepository.findById(curingBatch.getId())).thenReturn(Optional.of(curingBatch));
        when(marinationBatchRepository.save(any(MarinationBatch.class))).thenAnswer(inv -> inv.getArgument(0));

        // 1. Missing early-release reason -> IllegalArgumentException
        MarinationBatchReleaseRequest noReasonReq = new MarinationBatchReleaseRequest();
        noReasonReq.setReleasedHeads(200);
        noReasonReq.setReleasedWeightKg(new BigDecimal("340.000"));
        assertThrows(IllegalArgumentException.class,
                () -> fcaMarinationService.releaseBatch(curingBatch.getId(), noReasonReq, httpRequest));

        // 2. Unauthorized user -> AccessDeniedException
        doThrow(new AccessDeniedException("Requires supervisor approval"))
                .when(currentUserResolver).requireMarinationEarlyReleaseApproveAccess(eq(httpRequest), anyString());
        MarinationBatchReleaseRequest earlyReq = new MarinationBatchReleaseRequest();
        earlyReq.setReleasedHeads(195); // 5 heads discrepancy
        earlyReq.setReleasedWeightKg(new BigDecimal("332.000")); // -8 kg discrepancy
        earlyReq.setEarlyReleaseReason("Urgent customer shipment approved by QA");
        assertThrows(AccessDeniedException.class,
                () -> fcaMarinationService.releaseBatch(curingBatch.getId(), earlyReq, httpRequest));

        // 3. Authorized approver + reason -> succeeds, deducts holding-room ledger, flags discrepancy!
        org.mockito.Mockito.reset(currentUserResolver);
        when(currentUserResolver.resolveCurrentEmployee(httpRequest)).thenReturn(supervisor);

        MarinationBatchResponse released = fcaMarinationService.releaseBatch(curingBatch.getId(), earlyReq, httpRequest);
        assertEquals(MarinationBatchStatus.RELEASED, released.getStatus());
        assertTrue(released.getIsEarlyRelease());
        assertEquals("Urgent customer shipment approved by QA", released.getEarlyReleaseReason());
        assertEquals(-5, released.getDiscrepancyHeads());
        assertEquals(new BigDecimal("-8.000"), released.getDiscrepancyWeightKg());

        // Verify holding room balance was deducted via central ledger
        assertEquals(205, bal.getHeadsOnHand());
        assertEquals(new BigDecimal("348.000"), bal.getWeightKgOnHand());

        verify(notificationService, atLeastOnce()).sendRoleNotification(
                eq("PRODUCTION_SUPERVISOR"), anyString(), anyString(), eq("BIRD_STOCK_DISCREPANCY"),
                eq("HIGH"), anyString(), anyString(), eq("MARINATION_BATCH"));
    }

    @Test
    @DisplayName("10E: Out-of-spec holding-room temperature check triggers QA & Supervisor alert")
    void recordMonitoringCheck_OutOfSpecAlertsQaAndSupervisor() {
        MarinationBatch batch = new MarinationBatch();
        batch.setId(UUID.randomUUID());
        batch.setBatchNumber("MAR-2026-0004");
        batch.setLocation(marinationHoldingRoom);
        batch.setStatus(MarinationBatchStatus.CURING);

        when(marinationBatchRepository.findById(batch.getId())).thenReturn(Optional.of(batch));
        when(monitoringCheckRepository.save(any(MarinationMonitoringCheck.class))).thenAnswer(inv -> {
            MarinationMonitoringCheck c = inv.getArgument(0);
            c.setId(UUID.randomUUID());
            return c;
        });

        MarinationMonitoringCheckRequest req = new MarinationMonitoringCheckRequest();
        req.setHoldingRoomTempC(new BigDecimal("6.50")); // > 4.0°C safe limit
        req.setProductCoreTempC(new BigDecimal("5.20"));
        req.setRemarks("Chiller door left open");

        MarinationMonitoringCheckResponse res = fcaMarinationService.recordMonitoringCheck(batch.getId(), req, httpRequest);
        assertFalse(res.getIsWithinSpec());
        verify(notificationService, atLeastOnce()).sendRoleNotification(
                eq("QA"), anyString(), anyString(), eq("MARINATION_TEMP_ALERT"),
                eq("HIGH"), anyString(), anyString(), eq("MARINATION_BATCH"));
        verify(notificationService, atLeastOnce()).sendRoleNotification(
                eq("PRODUCTION_SUPERVISOR"), anyString(), anyString(), eq("MARINATION_TEMP_ALERT"),
                eq("HIGH"), anyString(), anyString(), eq("MARINATION_BATCH"));
    }

    @Test
    @DisplayName("10C/10D: Prevent double-receiving live chicken custody release into Production and prevent duplicate delivery/dispatch references")
    void duplicatePreventionAndDispatchNotification() {
        // 1. Phase 10C: Live chicken custody release cannot be received twice in Production
        UUID custodyReleaseId = UUID.randomUUID();
        when(productionOrderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(liveChickenReceiptRepository.existsByBirdStockReleaseId(custodyReleaseId)).thenReturn(true);

        LiveChickenReceiptCreateRequest liveReq = new LiveChickenReceiptCreateRequest();
        liveReq.setProductionOrderId(order.getId());
        liveReq.setSupplierName("Custody Holding");
        liveReq.setPlateNumber("CUST-01");
        liveReq.setDeliveredHeads(1000);
        liveReq.setNetLiveWeightKg(new BigDecimal("1800.00"));
        liveReq.setBirdStockReleaseId(custodyReleaseId);

        assertThrows(IllegalStateException.class, () -> liveChickenReceivingService.createReceipt(liveReq, httpRequest));

        // 2. Duplicate deliveryReference on custody receipt
        when(receiptRepository.existsByDeliveryReferenceIgnoreCaseAndStatusNot("DR-999", BirdStockReceiptStatus.CANCELLED))
                .thenReturn(true);
        BirdStockReceiptRequest recReq = new BirdStockReceiptRequest();
        recReq.setReceiptType(BirdStockReceiptType.LIVE_DELIVERY);
        recReq.setDestinationLocationId(marinationHoldingRoom.getId());
        recReq.setDeliveryReference("DR-999");
        assertThrows(IllegalStateException.class, () -> custodyService.createReceipt(recReq, httpRequest));

        // 3. Duplicate dispatchReference on custody release
        when(releaseRepository.existsByDispatchReferenceIgnoreCaseAndStatusNot("DISP-777", BirdStockReleaseStatus.CANCELLED))
                .thenReturn(true);
        BirdStockReleaseRequest relReq = new BirdStockReleaseRequest();
        relReq.setReleaseType(BirdStockReleaseType.CUSTOMER_DISPATCH);
        relReq.setSourceLocationId(fcaDirectHoldingRoom.getId());
        relReq.setDispatchReference("DISP-777");
        assertThrows(IllegalStateException.class, () -> custodyService.createRelease(relReq, httpRequest));
    }

    @Test
    @DisplayName("10H: Enriched Custody Dashboard and 5 new reports + Apache POI Excel exports build cleanly")
    void phase10HDashboardAndExcelReportsParseCleanly() throws Exception {
        BirdStockBalance fcaBal = new BirdStockBalance(fcaMarinationProduct, marinationHoldingRoom);
        fcaBal.setHeadsOnHand(450);
        fcaBal.setWeightKgOnHand(new BigDecimal("740.000"));

        when(balanceRepository.findAll()).thenReturn(Collections.singletonList(fcaBal));
        when(productRepository.findByIsActiveTrueOrderByStockCategoryAscProductNameAsc())
                .thenReturn(Arrays.asList(fcaMarinationProduct, fcaDirectProduct));
        when(locationRepository.findByIsActiveTrueOrderByLocationTypeAscLocationNameAsc())
                .thenReturn(Arrays.asList(marinationHoldingRoom, fcaDirectHoldingRoom));
        when(receiptRepository.findByStatusOrderByInitiatedAtDesc(BirdStockReceiptStatus.PENDING_CONFIRMATION))
                .thenReturn(Collections.emptyList());
        when(adjustmentRepository.findByStatusOrderByRequestedAtDesc(any())).thenReturn(Collections.emptyList());
        when(receiptRepository.findByHasDiscrepancyTrueOrderByConfirmedAtDesc()).thenReturn(Collections.emptyList());
        when(countRepository.findByHasDiscrepancyTrueOrderByFinalizedAtDesc()).thenReturn(Collections.emptyList());
        when(receiptRepository.findByReceiptDateBetweenOrderByReceiptDateDescInitiatedAtDesc(any(), any()))
                .thenReturn(Collections.emptyList());
        when(releaseRepository.findByReleaseDateBetweenOrderByReleaseDateDescReleasedAtDesc(any(), any()))
                .thenReturn(Collections.emptyList());
        when(movementRepository.findAllByOrderByMovementDateDescCreatedAtDesc()).thenReturn(Collections.emptyList());
        when(productionOrderRepository.findByStatusIn(any())).thenReturn(Collections.emptyList());

        MarinationBatch activeBatch = new MarinationBatch();
        activeBatch.setId(UUID.randomUUID());
        activeBatch.setBatchNumber("MAR-2026-0010");
        activeBatch.setProductionOrder(order);
        activeBatch.setProduct(fcaMarinationProduct);
        activeBatch.setLocation(marinationHoldingRoom);
        activeBatch.setMarinationMethod(MarinationMethod.TUMBLER_PREPARATION);
        activeBatch.setCuringDurationHours(6);
        activeBatch.setNextProcess("Release to Tumbler");
        activeBatch.setInitialHeads(250);
        activeBatch.setInitialWeightKg(new BigDecimal("410.000"));
        activeBatch.setStatus(MarinationBatchStatus.CURING);
        activeBatch.setCuringStartedAt(LocalDateTime.now().minusHours(5).minusMinutes(45));
        activeBatch.setRequiredCompletionAt(LocalDateTime.now().plusMinutes(15));
        when(marinationBatchRepository.findByStatusInOrderByRequiredCompletionAtAsc(any()))
                .thenReturn(Collections.singletonList(activeBatch));

        BirdStockCustodyDashboardResponse dash = reportService.getDashboard(httpRequest);
        assertEquals(450, dash.getTotalFcaHeadsOnHand());
        assertEquals(new BigDecimal("740.000"), dash.getTotalFcaWeightKgOnHand());
        assertEquals(1, dash.getMarinationBatchesCuringCount());
        assertEquals(1, dash.getMarinationBatchesNearlyCompleteCount());
        assertEquals(1, dash.getActiveMarinationBatches().size());

        // Test FCA Disposition report & Excel
        FcaAllocation alloc = new FcaAllocation();
        alloc.setId(UUID.randomUUID());
        alloc.setAllocationNumber("FCA-2026-0009");
        alloc.setProductionOrder(order);
        alloc.setAllocationDate(LocalDate.now());
        alloc.setDestination(FcaDestination.DIRECT_DISPATCH);
        alloc.setFcaHeads(200);
        alloc.setFcaWeightKg(new BigDecimal("320.000"));
        alloc.setStatus(FcaAllocationStatus.CONFIRMED_IN_CUSTODY);
        alloc.setHoldingLocation(fcaDirectHoldingRoom);
        when(fcaAllocationRepository.findByAllocationDateBetweenOrderByAllocationDateDescRecordedAtDesc(any(), any()))
                .thenReturn(Collections.singletonList(alloc));

        byte[] fcaXlsx = reportService.exportFcaDispositionExcel(LocalDate.now().minusDays(7), LocalDate.now(), httpRequest);
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(fcaXlsx))) {
            assertEquals(1, wb.getNumberOfSheets());
            assertEquals("FCA Disposition", wb.getSheetAt(0).getSheetName());
        }

        // Test Marination History report & Excel
        when(marinationBatchRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(any(), any()))
                .thenReturn(Collections.singletonList(activeBatch));
        byte[] marXlsx = reportService.exportMarinationHistoryExcel(LocalDate.now().minusDays(7), LocalDate.now(), httpRequest);
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(marXlsx))) {
            assertEquals(1, wb.getNumberOfSheets());
            assertEquals("Marination History", wb.getSheetAt(0).getSheetName());
        }

        // Test Dispatch report & Excel
        BirdStockRelease dispatch = new BirdStockRelease();
        dispatch.setId(UUID.randomUUID());
        dispatch.setReleaseNumber("BSD-2026-0005");
        dispatch.setReleaseType(BirdStockReleaseType.CUSTOMER_DISPATCH);
        dispatch.setReleaseDate(LocalDate.now());
        dispatch.setDispatchReference("DR-CUST-501");
        dispatch.setRecipientName("ABC Food Corp");
        dispatch.setSourceLocation(fcaDirectHoldingRoom);
        BirdStockReleaseDetail det = new BirdStockReleaseDetail();
        det.setProduct(fcaDirectProduct);
        det.setLocation(fcaDirectHoldingRoom);
        det.setHeadsReleased(150);
        det.setWeightKgReleased(new BigDecimal("240.000"));
        dispatch.addDetail(det);
        when(releaseRepository.findByReleaseTypeAndReleaseDateBetweenOrderByReleaseDateDescReleasedAtDesc(
                eq(BirdStockReleaseType.CUSTOMER_DISPATCH), any(), any()))
                .thenReturn(Collections.singletonList(dispatch));

        FcaMarinationReportsDto.DispatchReportResponse dispRep = reportService.getDispatchReport(
                LocalDate.now().minusDays(7), LocalDate.now(), httpRequest);
        assertEquals(1, dispRep.getTotalDispatches());
        assertEquals(150, dispRep.getTotalDispatchedHeads());

        byte[] dispXlsx = reportService.exportDispatchReportExcel(LocalDate.now().minusDays(7), LocalDate.now(), httpRequest);
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(dispXlsx))) {
            assertEquals(1, wb.getNumberOfSheets());
            assertEquals("Dispatches", wb.getSheetAt(0).getSheetName());
        }
    }
}
