package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.ProductionOutputCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.ProductionOutputReconciliationResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOutputResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOutputUpdateRequest;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.enums.QaProductDisposition;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.ProductionAuditLog;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.model.ProductionOutput;
import com.mstiniofoodplant.mstone.model.ProductionQaInspection;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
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

        // Saleable Yield = (17500 + 120 + 50) / 24000 = 17670 / 24000 * 100 = 73.63%
        assertEquals(new BigDecimal("73.63"), response.getSaleableProductYieldPercent());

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
}
