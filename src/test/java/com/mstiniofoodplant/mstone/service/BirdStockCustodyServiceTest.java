package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.custody.BirdStockAdjustmentDecisionRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockAdjustmentRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockAdjustmentResponse;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockCountRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockCountResponse;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockCountUpdateRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockCustodyDashboardResponse;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockReceiptConfirmRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockReceiptRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockReceiptResponse;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockReleaseRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockReleaseResponse;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockTransferRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockTransferResponse;
import com.mstiniofoodplant.mstone.dto.custody.ProductionHandoverInitiateRequest;
import com.mstiniofoodplant.mstone.enums.BirdStockAdjustmentReason;
import com.mstiniofoodplant.mstone.enums.BirdStockAdjustmentStatus;
import com.mstiniofoodplant.mstone.enums.BirdStockCategory;
import com.mstiniofoodplant.mstone.enums.BirdStockCountStatus;
import com.mstiniofoodplant.mstone.enums.BirdStockLocationType;
import com.mstiniofoodplant.mstone.enums.BirdStockReceiptStatus;
import com.mstiniofoodplant.mstone.enums.BirdStockReceiptType;
import com.mstiniofoodplant.mstone.enums.BirdStockReleaseType;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.model.BirdStockAdjustment;
import com.mstiniofoodplant.mstone.model.BirdStockBalance;
import com.mstiniofoodplant.mstone.model.BirdStockCount;
import com.mstiniofoodplant.mstone.model.BirdStockLocation;
import com.mstiniofoodplant.mstone.model.BirdStockMovement;
import com.mstiniofoodplant.mstone.model.BirdStockProduct;
import com.mstiniofoodplant.mstone.model.BirdStockReceipt;
import com.mstiniofoodplant.mstone.model.BirdStockRelease;
import com.mstiniofoodplant.mstone.model.BirdStockTransfer;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.model.ProductionOutput;
import com.mstiniofoodplant.mstone.repository.BirdStockAdjustmentRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockBalanceRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockCountRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockLocationRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockMovementRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockProductRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockReceiptRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockReleaseRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockTransferRepository;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BirdStockCustodyServiceTest {

    @Mock private BirdStockProductRepository productRepository;
    @Mock private BirdStockLocationRepository locationRepository;
    @Mock private BirdStockBalanceRepository balanceRepository;
    @Mock private BirdStockMovementRepository movementRepository;
    @Mock private BirdStockReceiptRepository receiptRepository;
    @Mock private BirdStockReleaseRepository releaseRepository;
    @Mock private BirdStockTransferRepository transferRepository;
    @Mock private BirdStockCountRepository countRepository;
    @Mock private BirdStockAdjustmentRepository adjustmentRepository;
    @Mock private ProductionOrderRepository productionOrderRepository;
    @Mock private ProductionOutputRepository productionOutputRepository;
    @Mock private NotificationService notificationService;
    @Mock private CurrentUserResolver currentUserResolver;

    private BirdStockCustodyService custodyService;
    private BirdStockCustodyReportService reportService;

    private Employees custodian;
    private Employees supervisor;
    private BirdStockProduct liveBroiler;
    private BirdStockProduct regWhole;
    private BirdStockProduct fcbProduct;
    private BirdStockLocation holdingPen;
    private BirdStockLocation chiller1;
    private BirdStockLocation coldRoom1;
    private Map<String, BirdStockBalance> balanceStore;

    @BeforeEach
    void setUp() {
        custodyService = new BirdStockCustodyService(
                productRepository, locationRepository, balanceRepository, movementRepository,
                receiptRepository, releaseRepository, transferRepository, countRepository,
                adjustmentRepository, productionOrderRepository, productionOutputRepository,
                notificationService, currentUserResolver);

        reportService = new BirdStockCustodyReportService(
                custodyService, productRepository, locationRepository, balanceRepository,
                movementRepository, receiptRepository, releaseRepository, countRepository,
                adjustmentRepository, currentUserResolver);

        custodian = new Employees();
        custodian.setId(UUID.randomUUID());
        custodian.setFirstName("Carlos");
        custodian.setLastName("Custodian");

        supervisor = new Employees();
        supervisor.setId(UUID.randomUUID());
        supervisor.setFirstName("Maria");
        supervisor.setLastName("Supervisor");

        liveBroiler = new BirdStockProduct();
        liveBroiler.setId(UUID.randomUUID());
        liveBroiler.setProductCode("LIVE-BROILER");
        liveBroiler.setProductName("Live Broiler Chicken");
        liveBroiler.setStockCategory(BirdStockCategory.LIVE_CHICKEN);
        liveBroiler.setClassification("LIVE_BROILER");

        regWhole = new BirdStockProduct();
        regWhole.setId(UUID.randomUUID());
        regWhole.setProductCode("DRS-REG-WHOLE");
        regWhole.setProductName("Regular Whole Dressed Chicken");
        regWhole.setStockCategory(BirdStockCategory.DRESSED_CHICKEN);
        regWhole.setClassification("REGULAR_WHOLE");

        fcbProduct = new BirdStockProduct();
        fcbProduct.setId(UUID.randomUUID());
        fcbProduct.setProductCode("DRS-FCB");
        fcbProduct.setProductName("FCB Dressed Chicken");
        fcbProduct.setStockCategory(BirdStockCategory.DRESSED_CHICKEN);
        fcbProduct.setClassification("FCB");

        holdingPen = new BirdStockLocation();
        holdingPen.setId(UUID.randomUUID());
        holdingPen.setLocationCode("BSC-HOLD-1");
        holdingPen.setLocationName("Live Holding Pen 1");
        holdingPen.setLocationType(BirdStockLocationType.LIVE_HOLDING);

        chiller1 = new BirdStockLocation();
        chiller1.setId(UUID.randomUUID());
        chiller1.setLocationCode("BSC-CHILL-1");
        chiller1.setLocationName("Main Dressed Chiller 1");
        chiller1.setLocationType(BirdStockLocationType.COLD_STORAGE);

        coldRoom1 = new BirdStockLocation();
        coldRoom1.setId(UUID.randomUUID());
        coldRoom1.setLocationCode("BSC-COLD-1");
        coldRoom1.setLocationName("Finished Goods Cold Room 1");
        coldRoom1.setLocationType(BirdStockLocationType.COLD_STORAGE);

        balanceStore = new HashMap<>();
    }

    private void stubInMemoryLedger() {
        when(balanceRepository.findByProductIdAndLocationId(any(), any())).thenAnswer(inv -> {
            String key = inv.getArgument(0) + "|" + inv.getArgument(1);
            return Optional.ofNullable(balanceStore.get(key));
        });
        when(balanceRepository.save(any(BirdStockBalance.class))).thenAnswer(inv -> {
            BirdStockBalance b = inv.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID());
            String key = b.getProduct().getId() + "|" + b.getLocation().getId();
            balanceStore.put(key, b);
            return b;
        });
        when(movementRepository.findTopMovementNumbersByPrefix(anyString())).thenReturn(Collections.emptyList());
        when(movementRepository.save(any(BirdStockMovement.class))).thenAnswer(inv -> {
            BirdStockMovement m = inv.getArgument(0);
            if (m.getId() == null) m.setId(UUID.randomUUID());
            return m;
        });
    }

    @Test
    @DisplayName("Live receiving posts to ledger, issuing to production deducts stock, and negative stock is blocked")
    void liveReceivingAndIssueToProduction() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(req)).thenReturn(custodian);
        when(locationRepository.findById(holdingPen.getId())).thenReturn(Optional.of(holdingPen));
        when(productRepository.findById(liveBroiler.getId())).thenReturn(Optional.of(liveBroiler));
        when(receiptRepository.findTopReceiptNumbersByPrefix(anyString())).thenReturn(Collections.emptyList());
        when(receiptRepository.save(any(BirdStockReceipt.class))).thenAnswer(inv -> {
            BirdStockReceipt r = inv.getArgument(0);
            if (r.getId() == null) r.setId(UUID.randomUUID());
            return r;
        });
        when(releaseRepository.findTopReleaseNumbersByPrefix(anyString())).thenReturn(Collections.emptyList());
        when(releaseRepository.save(any(BirdStockRelease.class))).thenAnswer(inv -> {
            BirdStockRelease r = inv.getArgument(0);
            if (r.getId() == null) r.setId(UUID.randomUUID());
            return r;
        });
        stubInMemoryLedger();

        // 1. Receive 5,000 live birds (9,500 kg)
        BirdStockReceiptRequest receiptReq = new BirdStockReceiptRequest();
        receiptReq.setReceiptType(BirdStockReceiptType.LIVE_DELIVERY);
        receiptReq.setDestinationLocationId(holdingPen.getId());
        receiptReq.setSupplierName("San Isidro Poultry Farm");
        BirdStockReceiptRequest.DetailItem recItem = new BirdStockReceiptRequest.DetailItem();
        recItem.setProductId(liveBroiler.getId());
        recItem.setReceivedHeads(5000);
        recItem.setReceivedWeightKg(new BigDecimal("9500.000"));
        receiptReq.setDetails(Collections.singletonList(recItem));

        BirdStockReceiptResponse recResp = custodyService.createReceipt(receiptReq, req);
        assertEquals(BirdStockReceiptStatus.CONFIRMED, recResp.getStatus());
        assertEquals(5000, recResp.getTotalReceivedHeads());

        BirdStockBalance balAfterReceipt = balanceStore.get(liveBroiler.getId() + "|" + holdingPen.getId());
        assertEquals(5000, balAfterReceipt.getHeadsOnHand());
        assertEquals(0, new BigDecimal("9500.000").compareTo(balAfterReceipt.getWeightKgOnHand()));

        // 2. Issue 3,000 live birds to production
        ProductionOrder prodOrder = new ProductionOrder();
        prodOrder.setId(UUID.randomUUID());
        prodOrder.setOrderNumber("PROD-2026-0099");
        when(productionOrderRepository.findById(prodOrder.getId())).thenReturn(Optional.of(prodOrder));

        BirdStockReleaseRequest relReq = new BirdStockReleaseRequest();
        relReq.setReleaseType(BirdStockReleaseType.ISSUE_TO_PRODUCTION);
        relReq.setSourceLocationId(holdingPen.getId());
        relReq.setProductionOrderId(prodOrder.getId());
        BirdStockReleaseRequest.DetailItem relItem = new BirdStockReleaseRequest.DetailItem();
        relItem.setProductId(liveBroiler.getId());
        relItem.setHeadsReleased(3000);
        relItem.setWeightKgReleased(new BigDecimal("5700.000"));
        relReq.setDetails(Collections.singletonList(relItem));

        BirdStockReleaseResponse relResp = custodyService.createRelease(relReq, req);
        assertEquals(3000, relResp.getTotalHeadsReleased());
        assertEquals("PROD-2026-0099", relResp.getProductionOrderNumber());
        assertEquals(2000, balAfterReceipt.getHeadsOnHand());
        assertEquals(0, new BigDecimal("3800.000").compareTo(balAfterReceipt.getWeightKgOnHand()));

        // 3. Attempt to issue 2,500 heads (more than remaining 2,000) -> blocked!
        relItem.setHeadsReleased(2500);
        relItem.setWeightKgReleased(new BigDecimal("4750.000"));
        assertThrows(IllegalStateException.class, () -> custodyService.createRelease(relReq, req));
    }

    @Test
    @DisplayName("Production handover requires validated order, creates pending receipt, and custodian confirmation flags discrepancy & fires alerts")
    void productionHandoverAndDiscrepancyConfirmation() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(req)).thenReturn(supervisor, custodian);

        // 1. Unvalidated order must be rejected
        ProductionOrder draftOrder = new ProductionOrder();
        draftOrder.setId(UUID.randomUUID());
        draftOrder.setOrderNumber("PROD-2026-0100");
        draftOrder.setStatus(ProductionOrderStatus.PENDING_VALIDATION);
        when(productionOrderRepository.findById(draftOrder.getId())).thenReturn(Optional.of(draftOrder));

        ProductionHandoverInitiateRequest badReq = new ProductionHandoverInitiateRequest();
        badReq.setProductionOrderId(draftOrder.getId());
        badReq.setDestinationLocationId(chiller1.getId());
        assertThrows(IllegalStateException.class, () -> custodyService.initiateProductionHandover(badReq, req));

        // 2. Validated order creates PENDING_CONFIRMATION handover
        ProductionOrder validOrder = new ProductionOrder();
        validOrder.setId(UUID.randomUUID());
        validOrder.setOrderNumber("PROD-2026-0101");
        validOrder.setStatus(ProductionOrderStatus.VALIDATED);

        ProductionOutput output = new ProductionOutput();
        output.setProductionOrder(validOrder);
        output.setOutputNumber("OUT-2026-0101");
        output.setRegularWholeHeads(9500);
        output.setRegularWholeWeightKg(new BigDecimal("14250.000"));
        output.setFcbHeads(200);
        output.setFcbWeightKg(new BigDecimal("280.000"));
        output.setFccHeads(0);
        output.setFccRecoveredWeightKg(BigDecimal.ZERO);

        when(productionOrderRepository.findById(validOrder.getId())).thenReturn(Optional.of(validOrder));
        when(receiptRepository.existsByProductionOrderIdAndStatusIn(eq(validOrder.getId()), any())).thenReturn(false);
        when(productionOutputRepository.findByProductionOrderId(validOrder.getId())).thenReturn(Optional.of(output));
        when(locationRepository.findById(chiller1.getId())).thenReturn(Optional.of(chiller1));
        when(productRepository.findFirstByClassificationIgnoreCaseAndIsActiveTrue("REGULAR_WHOLE")).thenReturn(Optional.of(regWhole));
        when(productRepository.findFirstByClassificationIgnoreCaseAndIsActiveTrue("FCB")).thenReturn(Optional.of(fcbProduct));
        when(receiptRepository.findTopReceiptNumbersByPrefix(anyString())).thenReturn(Collections.emptyList());

        final BirdStockReceipt[] savedHolder = new BirdStockReceipt[1];
        when(receiptRepository.save(any(BirdStockReceipt.class))).thenAnswer(inv -> {
            BirdStockReceipt r = inv.getArgument(0);
            if (r.getId() == null) r.setId(UUID.randomUUID());
            r.getDetails().forEach(d -> { if (d.getId() == null) d.setId(UUID.randomUUID()); });
            savedHolder[0] = r;
            return r;
        });

        ProductionHandoverInitiateRequest initReq = new ProductionHandoverInitiateRequest();
        initReq.setProductionOrderId(validOrder.getId());
        initReq.setDestinationLocationId(chiller1.getId());

        BirdStockReceiptResponse pendingResp = custodyService.initiateProductionHandover(initReq, req);
        assertEquals(BirdStockReceiptStatus.PENDING_CONFIRMATION, pendingResp.getStatus());
        assertEquals(2, pendingResp.getDetails().size());
        assertTrue(balanceStore.isEmpty(), "Balance must NOT change before Stock Custodian confirms physical receipt");
        verify(notificationService).sendRoleNotification(eq("STOCK_CUSTODIAN"), anyString(), anyString(),
                eq("PRODUCTION_HANDOVER_READY"), eq("HIGH"), anyString(), any(), eq("BIRD_STOCK_RECEIPT"));

        // 3. Stock Custodian confirms physical receipt with a 5-head / 7.5 kg shortage on Regular Whole
        when(receiptRepository.findById(savedHolder[0].getId())).thenReturn(Optional.of(savedHolder[0]));
        stubInMemoryLedger();

        BirdStockReceiptConfirmRequest confirmReq = new BirdStockReceiptConfirmRequest();
        BirdStockReceiptConfirmRequest.ConfirmedLine regLine = new BirdStockReceiptConfirmRequest.ConfirmedLine();
        regLine.setProductId(regWhole.getId());
        regLine.setReceivedHeads(9495);
        regLine.setReceivedWeightKg(new BigDecimal("14242.500"));
        confirmReq.setDetails(Collections.singletonList(regLine));

        BirdStockReceiptResponse confirmedResp = custodyService.confirmReceipt(savedHolder[0].getId(), confirmReq, req);
        assertEquals(BirdStockReceiptStatus.CONFIRMED, confirmedResp.getStatus());
        assertTrue(confirmedResp.getHasDiscrepancy());
        assertEquals(-5, confirmedResp.getTotalVarianceHeads());
        assertEquals(0, new BigDecimal("-7.500").compareTo(confirmedResp.getTotalVarianceWeightKg()));

        // Verify posted balances match CONFIRMED physical quantities
        assertEquals(9495, balanceStore.get(regWhole.getId() + "|" + chiller1.getId()).getHeadsOnHand());
        assertEquals(200, balanceStore.get(fcbProduct.getId() + "|" + chiller1.getId()).getHeadsOnHand());

        // Verify discrepancy alerts fired to Supervisor, COO, and CEO
        verify(notificationService).sendRoleNotification(eq("PRODUCTION_SUPERVISOR"), anyString(), anyString(),
                eq("BIRD_STOCK_DISCREPANCY"), eq("HIGH"), anyString(), any(), eq("BIRD_STOCK_RECEIPT"));
        verify(notificationService).sendRoleNotification(eq("COO"), anyString(), anyString(),
                eq("BIRD_STOCK_DISCREPANCY"), eq("HIGH"), anyString(), any(), eq("BIRD_STOCK_RECEIPT"));
        verify(notificationService).sendRoleNotification(eq("CEO"), anyString(), anyString(),
                eq("BIRD_STOCK_DISCREPANCY"), eq("HIGH"), anyString(), any(), eq("BIRD_STOCK_RECEIPT"));
    }

    @Test
    @DisplayName("Transfer atomically deducts source and credits destination; count finalization creates pending adjustment with segregation of duties")
    void transferPhysicalCountAndAdjustmentSegregationOfDuties() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        stubInMemoryLedger();

        // Seed 1,000 dressed whole birds (1,500 kg) in Chiller 1
        BirdStockBalance initBal = new BirdStockBalance(regWhole, chiller1);
        initBal.setId(UUID.randomUUID());
        initBal.setHeadsOnHand(1000);
        initBal.setWeightKgOnHand(new BigDecimal("1500.000"));
        balanceStore.put(regWhole.getId() + "|" + chiller1.getId(), initBal);

        when(currentUserResolver.resolveCurrentEmployee(req)).thenReturn(custodian);
        when(productRepository.findById(regWhole.getId())).thenReturn(Optional.of(regWhole));
        when(locationRepository.findById(chiller1.getId())).thenReturn(Optional.of(chiller1));
        when(locationRepository.findById(coldRoom1.getId())).thenReturn(Optional.of(coldRoom1));
        when(transferRepository.findTopTransferNumbersByPrefix(anyString())).thenReturn(Collections.emptyList());
        when(transferRepository.save(any(BirdStockTransfer.class))).thenAnswer(inv -> {
            BirdStockTransfer t = inv.getArgument(0);
            t.setId(UUID.randomUUID());
            return t;
        });

        // 1. Transfer 400 heads (600 kg) from Chiller 1 -> Cold Room 1
        BirdStockTransferRequest tReq = new BirdStockTransferRequest();
        tReq.setProductId(regWhole.getId());
        tReq.setFromLocationId(chiller1.getId());
        tReq.setToLocationId(coldRoom1.getId());
        tReq.setHeadsTransferred(400);
        tReq.setWeightKgTransferred(new BigDecimal("600.000"));

        BirdStockTransferResponse tResp = custodyService.createTransfer(tReq, req);
        assertEquals(400, tResp.getHeadsTransferred());
        assertEquals(600, balanceStore.get(regWhole.getId() + "|" + chiller1.getId()).getHeadsOnHand());
        assertEquals(400, balanceStore.get(regWhole.getId() + "|" + coldRoom1.getId()).getHeadsOnHand());

        // 2. Physical stock count detects 10-head shortage in Cold Room 1 -> auto-creates PENDING_APPROVAL adjustment
        when(balanceRepository.findAll()).thenReturn(Arrays.asList(
                balanceStore.get(regWhole.getId() + "|" + chiller1.getId()),
                balanceStore.get(regWhole.getId() + "|" + coldRoom1.getId())));
        when(countRepository.findTopCountNumbersByPrefix(anyString())).thenReturn(Collections.emptyList());
        final BirdStockCount[] countHolder = new BirdStockCount[1];
        when(countRepository.save(any(BirdStockCount.class))).thenAnswer(inv -> {
            BirdStockCount c = inv.getArgument(0);
            if (c.getId() == null) c.setId(UUID.randomUUID());
            c.getDetails().forEach(d -> { if (d.getId() == null) d.setId(UUID.randomUUID()); });
            countHolder[0] = c;
            return c;
        });
        when(adjustmentRepository.findTopAdjustmentNumbersByPrefix(anyString())).thenReturn(Collections.emptyList());
        final BirdStockAdjustment[] adjHolder = new BirdStockAdjustment[1];
        when(adjustmentRepository.save(any(BirdStockAdjustment.class))).thenAnswer(inv -> {
            BirdStockAdjustment a = inv.getArgument(0);
            if (a.getId() == null) a.setId(UUID.randomUUID());
            adjHolder[0] = a;
            return a;
        });

        BirdStockCountResponse started = custodyService.startStockCount(new BirdStockCountRequest(), req);
        assertEquals(BirdStockCountStatus.IN_PROGRESS, started.getStatus());
        assertEquals(2, started.getDetails().size());

        when(countRepository.findById(countHolder[0].getId())).thenReturn(Optional.of(countHolder[0]));
        BirdStockCountUpdateRequest finReq = new BirdStockCountUpdateRequest();
        BirdStockCountUpdateRequest.CountLine line = new BirdStockCountUpdateRequest.CountLine();
        line.setProductId(regWhole.getId());
        line.setLocationId(coldRoom1.getId());
        line.setCountedHeads(390);
        line.setCountedWeightKg(new BigDecimal("585.000"));
        finReq.setDetails(Collections.singletonList(line));

        BirdStockCountResponse finalized = custodyService.finalizeStockCount(countHolder[0].getId(), finReq, req);
        assertEquals(BirdStockCountStatus.FINALIZED, finalized.getStatus());
        assertTrue(finalized.getHasDiscrepancy());
        assertEquals(-10, finalized.getTotalVarianceHeads());
        assertEquals(1, finalized.getGeneratedAdjustmentsCount());
        assertNotNull(adjHolder[0]);
        assertEquals(BirdStockAdjustmentStatus.PENDING_APPROVAL, adjHolder[0].getStatus());

        // 3. Segregation of duties: requester (custodian) cannot self-approve!
        when(adjustmentRepository.findById(adjHolder[0].getId())).thenReturn(Optional.of(adjHolder[0]));
        when(currentUserResolver.isSuperUser(req)).thenReturn(false);
        assertThrows(AccessDeniedException.class, () ->
                custodyService.approveAdjustment(adjHolder[0].getId(), new BirdStockAdjustmentDecisionRequest(), req));

        // 4. Supervisor approves -> balance updates from 400 -> 390 heads!
        when(currentUserResolver.resolveCurrentEmployee(req)).thenReturn(supervisor);
        BirdStockAdjustmentDecisionRequest dec = new BirdStockAdjustmentDecisionRequest();
        dec.setComments("Verified cold room physical count variance");

        BirdStockAdjustmentResponse approved = custodyService.approveAdjustment(adjHolder[0].getId(), dec, req);
        assertEquals(BirdStockAdjustmentStatus.APPROVED, approved.getStatus());
        assertEquals(390, balanceStore.get(regWhole.getId() + "|" + coldRoom1.getId()).getHeadsOnHand());
        assertEquals(0, new BigDecimal("585.000").compareTo(balanceStore.get(regWhole.getId() + "|" + coldRoom1.getId()).getWeightKgOnHand()));
        verify(notificationService, atLeastOnce()).sendEmployeeNotification(eq(custodian.getId()), anyString(), anyString(),
                eq("CUSTODY_ADJUSTMENT_APPROVED"), anyString(), anyString(), any(), eq("BIRD_STOCK_ADJUSTMENT"));
    }

    @Test
    @DisplayName("Custody dashboard KPIs and Apache POI Excel report workbooks generate cleanly")
    void dashboardAndExcelExports_success() throws Exception {
        HttpServletRequest req = mock(HttpServletRequest.class);

        BirdStockBalance liveBal = new BirdStockBalance(liveBroiler, holdingPen);
        liveBal.setId(UUID.randomUUID());
        liveBal.setHeadsOnHand(2500);
        liveBal.setWeightKgOnHand(new BigDecimal("4750.000"));
        liveBal.setLastMovementAt(LocalDateTime.now());

        BirdStockBalance dressedBal = new BirdStockBalance(regWhole, chiller1);
        dressedBal.setId(UUID.randomUUID());
        dressedBal.setHeadsOnHand(8000);
        dressedBal.setWeightKgOnHand(new BigDecimal("12000.000"));
        dressedBal.setLastMovementAt(LocalDateTime.now());

        when(balanceRepository.findAll()).thenReturn(Arrays.asList(liveBal, dressedBal));
        when(productRepository.findByIsActiveTrueOrderByStockCategoryAscProductNameAsc()).thenReturn(Arrays.asList(liveBroiler, regWhole));
        when(locationRepository.findByIsActiveTrueOrderByLocationTypeAscLocationNameAsc()).thenReturn(Arrays.asList(holdingPen, chiller1));
        when(receiptRepository.findByStatusOrderByInitiatedAtDesc(BirdStockReceiptStatus.PENDING_CONFIRMATION)).thenReturn(Collections.emptyList());
        when(adjustmentRepository.findByStatusOrderByRequestedAtDesc(BirdStockAdjustmentStatus.PENDING_APPROVAL)).thenReturn(Collections.emptyList());
        when(receiptRepository.findByHasDiscrepancyTrueOrderByConfirmedAtDesc()).thenReturn(Collections.emptyList());
        when(countRepository.findByHasDiscrepancyTrueOrderByFinalizedAtDesc()).thenReturn(Collections.emptyList());
        when(receiptRepository.findByReceiptDateBetweenOrderByReceiptDateDescInitiatedAtDesc(any(), any())).thenReturn(Collections.emptyList());
        when(releaseRepository.findByReleaseDateBetweenOrderByReleaseDateDescReleasedAtDesc(any(), any())).thenReturn(Collections.emptyList());
        when(movementRepository.findAllByOrderByMovementDateDescCreatedAtDesc()).thenReturn(Collections.emptyList());
        when(productionOrderRepository.findByStatusIn(any())).thenReturn(Collections.emptyList());
        when(countRepository.findByCountDateBetweenOrderByCountDateDescCreatedAtDesc(any(), any())).thenReturn(Collections.emptyList());
        when(adjustmentRepository.findAllByOrderByRequestedAtDesc()).thenReturn(Collections.emptyList());

        BirdStockCustodyDashboardResponse dash = reportService.getDashboard(req);
        assertEquals(2500, dash.getTotalLiveHeadsOnHand());
        assertEquals(8000, dash.getTotalDressedHeadsOnHand());
        assertEquals(0, new BigDecimal("12000.000").compareTo(dash.getTotalDressedWeightKgOnHand()));
        assertFalse(dash.getProductSummaries().isEmpty());

        byte[] balancesXlsx = reportService.exportBalancesExcel(null, null, null, req);
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(balancesXlsx))) {
            assertEquals(1, wb.getNumberOfSheets());
            assertEquals("Custody Stock Balances", wb.getSheetName(0));
        }

        byte[] reconXlsx = reportService.exportReconciliationExcel(LocalDate.now().minusDays(7), LocalDate.now(), req);
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(reconXlsx))) {
            assertEquals(3, wb.getNumberOfSheets());
            assertEquals("Handover Discrepancies", wb.getSheetName(0));
            assertEquals("Count Discrepancies", wb.getSheetName(1));
            assertEquals("Stock Adjustments", wb.getSheetName(2));
        }
    }

    @Test
    @DisplayName("Dressed chicken custody handover and confirmation reject DOA and DAA birds")
    void productionHandoverAndConfirm_rejectsDoaAndDaaDressedBirds() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        com.mstiniofoodplant.mstone.repository.LiveChickenReceiptRepository liveReceiptRepo =
                mock(com.mstiniofoodplant.mstone.repository.LiveChickenReceiptRepository.class);
        custodyService.setLiveChickenReceiptRepository(liveReceiptRepo);

        UUID orderId = UUID.randomUUID();
        ProductionOrder order = new ProductionOrder();
        order.setId(orderId);
        order.setOrderNumber("PROD-2026-0888");
        order.setStatus(ProductionOrderStatus.VALIDATED);

        // Delivered 1000, DOA 15, DAA 10 => available = 975
        com.mstiniofoodplant.mstone.model.LiveChickenReceipt liveReceipt =
                new com.mstiniofoodplant.mstone.model.LiveChickenReceipt();
        liveReceipt.setDeliveredHeads(1000);
        liveReceipt.setActualDoa(15);
        liveReceipt.setActualDaa(10);
        liveReceipt.recalculateAllowances();

        when(liveReceiptRepo.findByProductionOrderId(orderId)).thenReturn(Collections.singletonList(liveReceipt));

        // 1. initiateProductionHandover rejects when output dressed heads (985) > available (975)
        ProductionOutput output = new ProductionOutput();
        output.setProductionOrder(order);
        output.setHeadsProcessed(975);
        output.setRegularWholeHeads(985);
        output.setRegularWholeWeightKg(new BigDecimal("1477.500"));

        when(productionOrderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(receiptRepository.existsByProductionOrderIdAndStatusIn(eq(orderId), any())).thenReturn(false);
        when(productionOutputRepository.findByProductionOrderId(orderId)).thenReturn(Optional.of(output));

        ProductionHandoverInitiateRequest initReq = new ProductionHandoverInitiateRequest();
        initReq.setProductionOrderId(orderId);
        initReq.setDestinationLocationId(chiller1.getId());

        IllegalStateException initEx = assertThrows(IllegalStateException.class,
                () -> custodyService.initiateProductionHandover(initReq, req));
        assertTrue(initEx.getMessage().contains("DOA (15) and DAA (10) birds must not be processed or dressed"));

        // 2. confirmReceipt rejects if custodian tries to confirm dressed heads (980) > available (975)
        UUID custodyReceiptId = UUID.randomUUID();
        BirdStockReceipt pendingReceipt = new BirdStockReceipt();
        pendingReceipt.setId(custodyReceiptId);
        pendingReceipt.setReceiptNumber("BSR-2026-0001");
        pendingReceipt.setReceiptType(BirdStockReceiptType.PRODUCTION_HANDOVER);
        pendingReceipt.setStatus(BirdStockReceiptStatus.PENDING_CONFIRMATION);
        pendingReceipt.setProductionOrder(order);

        com.mstiniofoodplant.mstone.model.BirdStockReceiptDetail detail =
                new com.mstiniofoodplant.mstone.model.BirdStockReceiptDetail();
        detail.setId(UUID.randomUUID());
        detail.setProduct(regWhole);
        detail.setLocation(chiller1);
        detail.setExpectedHeads(975);
        detail.setExpectedWeightKg(new BigDecimal("1462.500"));
        pendingReceipt.addDetail(detail);

        when(receiptRepository.findById(custodyReceiptId)).thenReturn(Optional.of(pendingReceipt));

        BirdStockReceiptConfirmRequest confirmReq = new BirdStockReceiptConfirmRequest();
        BirdStockReceiptConfirmRequest.ConfirmedLine line = new BirdStockReceiptConfirmRequest.ConfirmedLine();
        line.setDetailId(detail.getId());
        line.setReceivedHeads(980); // exceeds available 975
        line.setReceivedWeightKg(new BigDecimal("1470.000"));
        confirmReq.setDetails(Collections.singletonList(line));

        IllegalArgumentException confirmEx = assertThrows(IllegalArgumentException.class,
                () -> custodyService.confirmReceipt(custodyReceiptId, confirmReq, req));
        assertTrue(confirmEx.getMessage().contains("DOA (15) and DAA (10) birds must not be processed or dressed"));
    }
}
