package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.ProductionOutputCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.ProductionOutputReconciliationResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOutputResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOutputUpdateRequest;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.enums.QaProductDisposition;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.LiveChickenReceipt;
import com.mstiniofoodplant.mstone.model.ProductionAuditLog;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.model.ProductionOutput;
import com.mstiniofoodplant.mstone.model.ProductionQaInspection;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.LiveChickenReceiptRepository;
import com.mstiniofoodplant.mstone.repository.ProductionAuditLogRepository;
import com.mstiniofoodplant.mstone.repository.ProductionHourlyLogRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOutputRepository;
import com.mstiniofoodplant.mstone.repository.ProductionQaInspectionRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductionOutputServiceTest {

    @Mock
    private ProductionOutputRepository outputRepository;

    @Mock
    private ProductionOrderRepository orderRepository;

    @Mock
    private LiveChickenReceiptRepository receiptRepository;

    @Mock
    private ProductionHourlyLogRepository hourlyLogRepository;

    @Mock
    private ProductionQaInspectionRepository qaInspectionRepository;

    @Mock
    private ProductionAuditLogRepository auditLogRepository;

    @Mock
    private EmployeesRepository employeesRepository;

    @Mock
    private CurrentUserResolver currentUserResolver;

    @InjectMocks
    private ProductionOutputService outputService;

    private ProductionOrder activeOrder;
    private ProductionOrder closedOrder;
    private Employees lineLeader;
    private UUID orderId;

    @BeforeEach
    void setUp() {
        orderId = UUID.randomUUID();

        lineLeader = new Employees();
        lineLeader.setId(UUID.randomUUID());
        lineLeader.setFirstName("Juan");
        lineLeader.setLastName("Dela Cruz");

        activeOrder = new ProductionOrder();
        activeOrder.setId(orderId);
        activeOrder.setOrderNumber("PO-2026-0001");
        activeOrder.setProductionDate(LocalDate.of(2026, 4, 15));
        activeOrder.setTargetHeads(12000);
        activeOrder.setActualHeadsProcessed(12000);
        activeOrder.setStatus(ProductionOrderStatus.IN_PROGRESS);

        closedOrder = new ProductionOrder();
        closedOrder.setId(UUID.randomUUID());
        closedOrder.setOrderNumber("PO-2026-0002");
        closedOrder.setStatus(ProductionOrderStatus.CLOSED);
    }

    @Test
    @DisplayName("Should create production output with perfect reconciliation and correct dressing & saleable yields")
    void createOutput_success_reconciledAndYields() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));
        when(outputRepository.existsByProductionOrderId(orderId)).thenReturn(false);
        when(outputRepository.findTopOutputNumbersByPrefix("POUT-2026-")).thenReturn(Collections.emptyList());
        when(outputRepository.findByOutputNumber("POUT-2026-0001")).thenReturn(Optional.empty());
        when(qaInspectionRepository.findByProductionOrderIdOrderByInspectedAtAsc(orderId)).thenReturn(Collections.emptyList());
        when(outputRepository.save(any(ProductionOutput.class))).thenAnswer(invocation -> {
            ProductionOutput saved = invocation.getArgument(0);
            saved.setId(UUID.randomUUID());
            return saved;
        });

        ProductionOutputCreateRequest createRequest = new ProductionOutputCreateRequest();
        createRequest.setProductionOrderId(orderId);
        createRequest.setHeadsProcessed(12000);
        createRequest.setLiveWeightProcessedKg(new BigDecimal("24000.000"));
        createRequest.setDressedWeightKg(new BigDecimal("17760.000")); // 17760 / 24000 = 74.00%
        createRequest.setRegularWholeHeads(11855);
        createRequest.setRegularWholeWeightKg(new BigDecimal("17500.000"));
        createRequest.setFcbHeads(80);
        createRequest.setFcbWeightKg(new BigDecimal("120.000"));
        createRequest.setFccHeads(40);
        createRequest.setFccRecoveredWeightKg(new BigDecimal("50.000"));
        createRequest.setFccCondemnedWeightKg(new BigDecimal("10.000"));
        createRequest.setFullyCondemnedHeads(25);
        createRequest.setFullyCondemnedWeightKg(new BigDecimal("37.500"));
        createRequest.setRemarks("Standard shift completion");

        ProductionOutputResponse response = outputService.createOutput(createRequest, request);

        assertNotNull(response);
        assertEquals("POUT-2026-0001", response.getOutputNumber());
        assertEquals(12000, response.getHeadsProcessed());
        assertEquals(new BigDecimal("74.00"), response.getDressingYieldPercent());

        // Regular Whole Weight = Total Dressed (17760) - FCB Whole (120) - FCC Recovered (50) = 17590.000
        assertEquals(new BigDecimal("17590.000"), response.getRegularWholeWeightKg());

        // Saleable Yield = (17590 + 120 + 50) / 24000 = 17760 / 24000 * 100 = 74.00%
        assertEquals(new BigDecimal("74.00"), response.getSaleableProductYieldPercent());

        // Total classified = 11855 + 80 + 40 + 25 = 12,000 -> variance 0
        assertEquals(0, response.getReconciliationVarianceHeads());
        assertTrue(response.getIsReconciled());

        verify(auditLogRepository, times(1)).save(any(ProductionAuditLog.class));
    }

    @Test
    @DisplayName("Should detect reconciliation variance when classified heads do not equal processed heads")
    void createOutput_withDiscrepancy_unreconciled() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));
        when(outputRepository.existsByProductionOrderId(orderId)).thenReturn(false);
        when(outputRepository.findTopOutputNumbersByPrefix("POUT-2026-")).thenReturn(Collections.emptyList());
        when(outputRepository.findByOutputNumber("POUT-2026-0001")).thenReturn(Optional.empty());
        when(qaInspectionRepository.findByProductionOrderIdOrderByInspectedAtAsc(orderId)).thenReturn(Collections.emptyList());
        when(outputRepository.save(any(ProductionOutput.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProductionOutputCreateRequest createRequest = new ProductionOutputCreateRequest();
        createRequest.setProductionOrderId(orderId);
        createRequest.setHeadsProcessed(12000);
        createRequest.setLiveWeightProcessedKg(new BigDecimal("24000.000"));
        createRequest.setDressedWeightKg(new BigDecimal("17760.000"));
        createRequest.setRegularWholeHeads(11850); // 10 heads missing: 11850 + 80 + 40 + 20 = 11990
        createRequest.setRegularWholeWeightKg(new BigDecimal("17500.000"));
        createRequest.setFcbHeads(80);
        createRequest.setFccHeads(40);
        createRequest.setFullyCondemnedHeads(20);

        ProductionOutputResponse response = outputService.createOutput(createRequest, request);

        assertNotNull(response);
        assertEquals(10, response.getReconciliationVarianceHeads());
        assertFalse(response.getIsReconciled());
    }

    @Test
    @DisplayName("Should auto-populate FCB, FCC, and Condemnation metrics from QA inspections")
    void createOutput_autoPopulateFromQa_success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));
        when(outputRepository.existsByProductionOrderId(orderId)).thenReturn(false);
        when(outputRepository.findTopOutputNumbersByPrefix("POUT-2026-")).thenReturn(Collections.emptyList());
        when(outputRepository.findByOutputNumber("POUT-2026-0001")).thenReturn(Optional.empty());

        ProductionQaInspection i1 = new ProductionQaInspection();
        i1.setDisposition(QaProductDisposition.FCB);
        i1.setAffectedHeads(50);

        ProductionQaInspection i2 = new ProductionQaInspection();
        i2.setDisposition(QaProductDisposition.FCC);
        i2.setAffectedHeads(30);
        i2.setRecoveredPartsWeightKg(new BigDecimal("45.000"));
        i2.setCondemnedPartsWeightKg(new BigDecimal("15.000"));

        ProductionQaInspection i3 = new ProductionQaInspection();
        i3.setDisposition(QaProductDisposition.FULLY_CONDEMNED);
        i3.setAffectedHeads(10);
        i3.setFullyCondemnedWeightKg(new BigDecimal("15.000"));

        when(qaInspectionRepository.findByProductionOrderIdOrderByInspectedAtAsc(orderId))
                .thenReturn(Arrays.asList(i1, i2, i3));
        when(outputRepository.save(any(ProductionOutput.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProductionOutputCreateRequest createRequest = new ProductionOutputCreateRequest();
        createRequest.setProductionOrderId(orderId);
        createRequest.setHeadsProcessed(10000);
        createRequest.setLiveWeightProcessedKg(new BigDecimal("20000.000"));
        createRequest.setDressedWeightKg(new BigDecimal("14800.000"));
        createRequest.setRegularWholeHeads(9910); // 9910 + 50 + 30 + 10 = 10000
        createRequest.setRegularWholeWeightKg(new BigDecimal("14600.000"));
        createRequest.setAutoPopulateFromQa(true);

        ProductionOutputResponse response = outputService.createOutput(createRequest, request);

        assertNotNull(response);
        assertEquals(50, response.getFcbHeads());
        assertEquals(30, response.getFccHeads());
        assertEquals(new BigDecimal("45.000"), response.getFccRecoveredWeightKg());
        assertEquals(new BigDecimal("15.000"), response.getFccCondemnedWeightKg());
        assertEquals(10, response.getFullyCondemnedHeads());
        assertEquals(new BigDecimal("15.000"), response.getFullyCondemnedWeightKg());
        // Regular Whole Weight = 14800 - 0 - 45 = 14755.000
        assertEquals(new BigDecimal("14755.000"), response.getRegularWholeWeightKg());
        assertTrue(response.getIsReconciled());
    }

    @Test
    @DisplayName("Should prevent multiple daily outputs for the same production order")
    void createOutput_duplicateOrder_throwsException() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));
        when(outputRepository.existsByProductionOrderId(orderId)).thenReturn(true);

        ProductionOutputCreateRequest createRequest = new ProductionOutputCreateRequest();
        createRequest.setProductionOrderId(orderId);

        assertThrows(IllegalArgumentException.class, () -> outputService.createOutput(createRequest, request));
    }

    @Test
    @DisplayName("Should reject output recording on closed production order")
    void createOutput_closedOrder_throwsException() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(closedOrder.getId())).thenReturn(Optional.of(closedOrder));

        ProductionOutputCreateRequest createRequest = new ProductionOutputCreateRequest();
        createRequest.setProductionOrderId(closedOrder.getId());

        assertThrows(IllegalStateException.class, () -> outputService.createOutput(createRequest, request));
    }

    @Test
    @DisplayName("Should update production output and recalculate yields")
    void updateOutput_success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);

        UUID outputId = UUID.randomUUID();
        ProductionOutput existing = new ProductionOutput();
        existing.setId(outputId);
        existing.setOutputNumber("POUT-2026-0001");
        existing.setProductionOrder(activeOrder);
        existing.setHeadsProcessed(10000);
        existing.setLiveWeightProcessedKg(new BigDecimal("20000.000"));
        existing.setDressedWeightKg(new BigDecimal("14000.000"));
        existing.setRegularWholeHeads(9900);
        existing.setRegularWholeWeightKg(new BigDecimal("13800.000"));
        existing.setFcbHeads(100);

        when(outputRepository.findById(outputId)).thenReturn(Optional.of(existing));
        when(qaInspectionRepository.findByProductionOrderIdOrderByInspectedAtAsc(orderId)).thenReturn(Collections.emptyList());
        when(outputRepository.save(any(ProductionOutput.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProductionOutputUpdateRequest updateReq = new ProductionOutputUpdateRequest();
        updateReq.setDressedWeightKg(new BigDecimal("15000.000")); // 15000 / 20000 = 75.00%
        updateReq.setRemarks("Updated with final cold storage weight");

        ProductionOutputResponse response = outputService.updateOutput(outputId, updateReq, request);

        assertNotNull(response);
        assertEquals(new BigDecimal("75.00"), response.getDressingYieldPercent());
        assertEquals(new BigDecimal("15000.000"), response.getRegularWholeWeightKg());
        assertEquals("Updated with final cold storage weight", response.getRemarks());
        verify(auditLogRepository, times(1)).save(any(ProductionAuditLog.class));
    }

    @Test
    @DisplayName("Should delete production output and create audit log")
    void deleteOutput_success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);

        UUID outputId = UUID.randomUUID();
        ProductionOutput existing = new ProductionOutput();
        existing.setId(outputId);
        existing.setOutputNumber("POUT-2026-0001");
        existing.setProductionOrder(activeOrder);

        when(outputRepository.findById(outputId)).thenReturn(Optional.of(existing));

        outputService.deleteOutput(outputId, request);

        verify(outputRepository, times(1)).delete(existing);
        verify(auditLogRepository, times(1)).save(any(ProductionAuditLog.class));
    }

    @Test
    @DisplayName("Should return reconciliation preview for order")
    void getReconciliationPreview_success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));

        ProductionOutput existing = new ProductionOutput();
        existing.setProductionOrder(activeOrder);
        existing.setHeadsProcessed(12000);
        existing.setRegularWholeHeads(11855);
        existing.setFcbHeads(80);
        existing.setFccHeads(40);
        existing.setFullyCondemnedHeads(25);
        existing.setLiveWeightProcessedKg(new BigDecimal("24000.000"));
        existing.setDressedWeightKg(new BigDecimal("17760.000"));
        existing.recalculateYieldsAndReconciliation();

        when(outputRepository.findByProductionOrderId(orderId)).thenReturn(Optional.of(existing));
        when(qaInspectionRepository.findByProductionOrderIdOrderByInspectedAtAsc(orderId)).thenReturn(Collections.emptyList());

        ProductionOutputReconciliationResponse preview = outputService.getReconciliationPreview(orderId, request);

        assertNotNull(preview);
        assertEquals(12000, preview.getHeadsProcessed());
        assertEquals(12000, preview.getTotalClassifiedHeads());
        assertEquals(0, preview.getReconciliationVarianceHeads());
        assertTrue(preview.getIsReconciled());
        assertTrue(preview.getReconciliationStatusMessage().contains("Reconciliation Balanced"));
    }

    @Test
    @DisplayName("Should reject daily output when processed or dressed heads include DOA or DAA birds")
    void createAndUpdateOutput_rejectsDoaAndDaaProcessedOrDressed() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));
        when(outputRepository.existsByProductionOrderId(orderId)).thenReturn(false);
        when(outputRepository.findTopOutputNumbersByPrefix("POUT-2026-")).thenReturn(Collections.emptyList());
        when(outputRepository.findByOutputNumber("POUT-2026-0001")).thenReturn(Optional.empty());
        when(qaInspectionRepository.findByProductionOrderIdOrderByInspectedAtAsc(orderId)).thenReturn(Collections.emptyList());

        // Delivered 10000, DOA 40, DAA 20 => available = 9940
        LiveChickenReceipt receipt = new LiveChickenReceipt();
        receipt.setDeliveredHeads(10000);
        receipt.setActualDoa(40);
        receipt.setActualDaa(20);
        receipt.recalculateAllowances();
        when(receiptRepository.findByProductionOrderId(orderId)).thenReturn(Collections.singletonList(receipt));

        // 1. Rejects when headsProcessed (9950) > available (9940)
        ProductionOutputCreateRequest badProcessedReq = new ProductionOutputCreateRequest();
        badProcessedReq.setProductionOrderId(orderId);
        badProcessedReq.setHeadsProcessed(9950);
        badProcessedReq.setLiveWeightProcessedKg(new BigDecimal("19900.000"));
        badProcessedReq.setDressedWeightKg(new BigDecimal("14700.000"));
        badProcessedReq.setRegularWholeHeads(9940);
        badProcessedReq.setRegularWholeWeightKg(new BigDecimal("14700.000"));

        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class,
                () -> outputService.createOutput(badProcessedReq, request));
        assertTrue(ex1.getMessage().contains("DOA (40) and DAA (20) birds must not be processed or dressed"));

        // 2. Rejects when headsProcessed (9940) <= available, but dressed heads (9960) > available (9940)
        ProductionOutputCreateRequest badDressedReq = new ProductionOutputCreateRequest();
        badDressedReq.setProductionOrderId(orderId);
        badDressedReq.setHeadsProcessed(9940);
        badDressedReq.setLiveWeightProcessedKg(new BigDecimal("19880.000"));
        badDressedReq.setDressedWeightKg(new BigDecimal("14700.000"));
        badDressedReq.setRegularWholeHeads(9900);
        badDressedReq.setFcbHeads(60); // 9900 + 60 = 9960 dressed > 9940 available
        badDressedReq.setRegularWholeWeightKg(new BigDecimal("14600.000"));

        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class,
                () -> outputService.createOutput(badDressedReq, request));
        assertTrue(ex2.getMessage().contains("DOA (40) and DAA (20) birds must not be processed or dressed"));

        // 3. Rejects on updateOutput when dressed heads are raised above available (9940)
        UUID outputId = UUID.randomUUID();
        ProductionOutput existing = new ProductionOutput();
        existing.setId(outputId);
        existing.setOutputNumber("POUT-2026-0001");
        existing.setProductionOrder(activeOrder);
        existing.setHeadsProcessed(9940);
        existing.setRegularWholeHeads(9940);
        when(outputRepository.findById(outputId)).thenReturn(Optional.of(existing));

        ProductionOutputUpdateRequest updateReq = new ProductionOutputUpdateRequest();
        updateReq.setRegularWholeHeads(9950);

        IllegalArgumentException ex3 = assertThrows(IllegalArgumentException.class,
                () -> outputService.updateOutput(outputId, updateReq, request));
        assertTrue(ex3.getMessage().contains("DOA (40) and DAA (20) birds must not be processed or dressed"));
    }

    @Test
    @DisplayName("Should auto-calculate regularWholeWeightKg as dressedWeightKg - fcbWeightKg - fccRecoveredWeightKg and reject excess weights")
    void regularWholeWeight_formulaAndValidation() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));
        when(outputRepository.existsByProductionOrderId(orderId)).thenReturn(false);
        when(outputRepository.findTopOutputNumbersByPrefix("POUT-2026-")).thenReturn(Collections.emptyList());
        when(outputRepository.findByOutputNumber("POUT-2026-0001")).thenReturn(Optional.empty());
        when(qaInspectionRepository.findByProductionOrderIdOrderByInspectedAtAsc(orderId)).thenReturn(Collections.emptyList());
        when(outputRepository.save(any(ProductionOutput.class))).thenAnswer(invocation -> {
            ProductionOutput saved = invocation.getArgument(0);
            if (saved.getId() == null) {
                saved.setId(UUID.randomUUID());
            }
            return saved;
        });

        // 1. Omitting regularWholeWeightKg calculates dressed - fcb - fccRecovered = 15000.500 - 250.250 - 75.125 = 14675.125
        ProductionOutputCreateRequest createRequest = new ProductionOutputCreateRequest();
        createRequest.setProductionOrderId(orderId);
        createRequest.setHeadsProcessed(10000);
        createRequest.setLiveWeightProcessedKg(new BigDecimal("20000.000"));
        createRequest.setDressedWeightKg(new BigDecimal("15000.500"));
        createRequest.setRegularWholeHeads(9850);
        createRequest.setRegularWholeWeightKg(null);
        createRequest.setFcbHeads(100);
        createRequest.setFcbWeightKg(new BigDecimal("250.250"));
        createRequest.setFccHeads(50);
        createRequest.setFccRecoveredWeightKg(new BigDecimal("75.125"));

        ProductionOutputResponse created = outputService.createOutput(createRequest, request);
        assertEquals(new BigDecimal("14675.125"), created.getRegularWholeWeightKg());

        // 2. Updating fcbWeightKg and fccRecoveredWeightKg recalculates regularWholeWeightKg automatically
        UUID outputId = UUID.randomUUID();
        ProductionOutput existing = new ProductionOutput();
        existing.setId(outputId);
        existing.setOutputNumber("POUT-2026-0001");
        existing.setProductionOrder(activeOrder);
        existing.setHeadsProcessed(10000);
        existing.setLiveWeightProcessedKg(new BigDecimal("20000.000"));
        existing.setDressedWeightKg(new BigDecimal("15000.500"));
        existing.setRegularWholeHeads(9850);
        existing.setFcbWeightKg(new BigDecimal("250.250"));
        existing.setFccRecoveredWeightKg(new BigDecimal("75.125"));
        when(outputRepository.findById(outputId)).thenReturn(Optional.of(existing));

        ProductionOutputUpdateRequest updateReq = new ProductionOutputUpdateRequest();
        updateReq.setFcbWeightKg(new BigDecimal("300.000"));
        updateReq.setFccRecoveredWeightKg(new BigDecimal("100.500"));
        ProductionOutputResponse updated = outputService.updateOutput(outputId, updateReq, request);
        // 15000.500 - 300.000 - 100.500 = 14600.000
        assertEquals(new BigDecimal("14600.000"), updated.getRegularWholeWeightKg());

        // 3. Rejects when fcbWeightKg + fccRecoveredWeightKg > dressedWeightKg
        ProductionOutputCreateRequest invalidReq = new ProductionOutputCreateRequest();
        invalidReq.setProductionOrderId(orderId);
        invalidReq.setHeadsProcessed(10000);
        invalidReq.setLiveWeightProcessedKg(new BigDecimal("20000.000"));
        invalidReq.setDressedWeightKg(new BigDecimal("1000.000"));
        invalidReq.setRegularWholeHeads(9850);
        invalidReq.setFcbWeightKg(new BigDecimal("700.000"));
        invalidReq.setFccRecoveredWeightKg(new BigDecimal("350.000"));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> outputService.createOutput(invalidReq, request));
        assertTrue(ex.getMessage().contains("cannot exceed Total Dressed Chicken Weight"));
    }
}
