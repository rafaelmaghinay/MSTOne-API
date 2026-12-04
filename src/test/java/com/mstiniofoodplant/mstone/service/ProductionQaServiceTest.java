package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.FccRecoveryDetailDto;
import com.mstiniofoodplant.mstone.dto.production.OrderQaSummaryResponse;
import com.mstiniofoodplant.mstone.dto.production.QaDefectReasonCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.QaDefectReasonResponse;
import com.mstiniofoodplant.mstone.dto.production.QaInspectionCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.QaInspectionResponse;
import com.mstiniofoodplant.mstone.dto.production.QaInspectionUpdateRequest;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.enums.QaProductDisposition;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.ProductionAllowanceSetting;
import com.mstiniofoodplant.mstone.model.ProductionAuditLog;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.model.ProductionQaInspection;
import com.mstiniofoodplant.mstone.model.QaDefectReason;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.ProductionAllowanceSettingRepository;
import com.mstiniofoodplant.mstone.repository.ProductionAuditLogRepository;
import com.mstiniofoodplant.mstone.repository.ProductionHourlyLogRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderRepository;
import com.mstiniofoodplant.mstone.repository.ProductionQaInspectionRepository;
import com.mstiniofoodplant.mstone.repository.QaDefectReasonRepository;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductionQaServiceTest {

    @Mock
    private ProductionQaInspectionRepository inspectionRepository;

    @Mock
    private QaDefectReasonRepository defectReasonRepository;

    @Mock
    private ProductionAllowanceSettingRepository allowanceSettingRepository;

    @Mock
    private ProductionOrderRepository orderRepository;

    @Mock
    private ProductionHourlyLogRepository hourlyLogRepository;

    @Mock
    private ProductionAuditLogRepository auditLogRepository;

    @Mock
    private EmployeesRepository employeesRepository;

    @Mock
    private CurrentUserResolver currentUserResolver;

    @InjectMocks
    private ProductionQaService qaService;

    private ProductionOrder activeOrder;
    private ProductionOrder closedOrder;
    private Employees qaUser;
    private QaDefectReason defectBrokenBones;
    private QaDefectReason defectCutsTears;
    private UUID orderId;
    private UUID defect1Id;
    private UUID defect2Id;

    @BeforeEach
    void setUp() {
        orderId = UUID.randomUUID();
        defect1Id = UUID.randomUUID();
        defect2Id = UUID.randomUUID();

        qaUser = new Employees();
        qaUser.setId(UUID.randomUUID());
        qaUser.setFirstName("Maria");
        qaUser.setLastName("Santos");

        activeOrder = new ProductionOrder();
        activeOrder.setId(orderId);
        activeOrder.setOrderNumber("PO-2026-0001");
        activeOrder.setProductionDate(LocalDate.of(2026, 4, 15));
        activeOrder.setProductionLine("Line 1");
        activeOrder.setTargetHeads(12000);
        activeOrder.setActualHeadsProcessed(12000);
        activeOrder.setStatus(ProductionOrderStatus.IN_PROGRESS);

        closedOrder = new ProductionOrder();
        closedOrder.setId(UUID.randomUUID());
        closedOrder.setOrderNumber("PO-2026-0002");
        closedOrder.setProductionDate(LocalDate.of(2026, 4, 14));
        closedOrder.setStatus(ProductionOrderStatus.CLOSED);

        defectBrokenBones = new QaDefectReason("QA-001", "Disjointed / Broken Bones with Hematoma", "Fractured or dislocated bones", 1);
        defectBrokenBones.setId(defect1Id);

        defectCutsTears = new QaDefectReason("QA-002", "Cuts and Tears", "Skin or muscle lacerations", 2);
        defectCutsTears.setId(defect2Id);
    }

    @Test
    @DisplayName("Should create FCB inspection with 4% allowance and multiple defect reasons")
    void createInspection_fcb_success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(qaUser);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));
        when(hourlyLogRepository.sumActualHeadsByProductionOrderId(orderId)).thenReturn(12000);
        when(allowanceSettingRepository.findByAllowanceType("FCB"))
                .thenReturn(Optional.of(new ProductionAllowanceSetting("FCB", new BigDecimal("0.040000"), "4% allowance")));
        when(allowanceSettingRepository.findByAllowanceType("FCC"))
                .thenReturn(Optional.of(new ProductionAllowanceSetting("FCC", new BigDecimal("0.010000"), "1% allowance")));
        when(defectReasonRepository.findAllById(any())).thenReturn(Arrays.asList(defectBrokenBones, defectCutsTears));
        when(inspectionRepository.findTopInspectionNumbersByPrefix("QAI-2026-")).thenReturn(Collections.emptyList());
        when(inspectionRepository.findByInspectionNumber("QAI-2026-0001")).thenReturn(Optional.empty());
        when(inspectionRepository.save(any(ProductionQaInspection.class))).thenAnswer(invocation -> {
            ProductionQaInspection saved = invocation.getArgument(0);
            saved.setId(UUID.randomUUID());
            return saved;
        });

        QaInspectionCreateRequest createRequest = new QaInspectionCreateRequest();
        createRequest.setProductionOrderId(orderId);
        createRequest.setDisposition(QaProductDisposition.FCB);
        createRequest.setAffectedHeads(100);
        createRequest.setConveyorSpeed(new BigDecimal("32.50"));
        createRequest.setScalderTemperature(new BigDecimal("58.40"));
        createRequest.setStunnerVoltage(new BigDecimal("45.25"));
        createRequest.setDefectReasonIds(Arrays.asList(defect1Id, defect2Id));
        createRequest.setRemarks("First shift defect check");

        QaInspectionResponse response = qaService.createInspection(createRequest, request);

        assertNotNull(response);
        assertEquals("QAI-2026-0001", response.getInspectionNumber());
        assertEquals(QaProductDisposition.FCB, response.getDisposition());
        assertEquals(100, response.getAffectedHeads());
        assertEquals(new BigDecimal("32.50"), response.getConveyorSpeed());
        assertEquals(new BigDecimal("58.40"), response.getScalderTemperature());
        assertEquals(new BigDecimal("45.25"), response.getStunnerVoltage());
        // 12,000 * 0.04 = 480 heads
        assertEquals(480, response.getFcbAllowanceHeads());
        assertEquals(new BigDecimal("0.040000"), response.getFcbAllowanceRate());
        // 12,000 * 0.01 = 120 heads
        assertEquals(120, response.getFccAllowanceHeads());
        assertEquals(new BigDecimal("0.010000"), response.getFccAllowanceRate());
        assertEquals(2, response.getDefectReasons().size());
        assertNull(response.getRecoveredPartsWeightKg());
        assertNull(response.getFullyCondemnedWeightKg());

        verify(auditLogRepository, times(1)).save(any(ProductionAuditLog.class));
    }

    @Test
    @DisplayName("Should create FCC inspection with recovery details and weights")
    void createInspection_fcc_with_recovery_details_success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(qaUser);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));
        when(hourlyLogRepository.sumActualHeadsByProductionOrderId(orderId)).thenReturn(10000);
        when(allowanceSettingRepository.findByAllowanceType("FCB")).thenReturn(Optional.empty());
        when(allowanceSettingRepository.findByAllowanceType("FCC")).thenReturn(Optional.empty());
        when(defectReasonRepository.findAllById(any())).thenReturn(Collections.singletonList(defectBrokenBones));
        when(inspectionRepository.findTopInspectionNumbersByPrefix("QAI-2026-")).thenReturn(Collections.emptyList());
        when(inspectionRepository.findByInspectionNumber("QAI-2026-0001")).thenReturn(Optional.empty());
        when(inspectionRepository.save(any(ProductionQaInspection.class))).thenAnswer(invocation -> {
            ProductionQaInspection saved = invocation.getArgument(0);
            saved.setId(UUID.randomUUID());
            return saved;
        });

        QaInspectionCreateRequest createRequest = new QaInspectionCreateRequest();
        createRequest.setProductionOrderId(orderId);
        createRequest.setDisposition(QaProductDisposition.FCC);
        createRequest.setAffectedHeads(50);
        createRequest.setDefectReasonIds(Collections.singletonList(defect1Id));
        createRequest.setRecoveredPartsWeightKg(new BigDecimal("45.500"));
        createRequest.setCondemnedPartsWeightKg(new BigDecimal("12.200"));
        createRequest.setRecoveryDetails(Arrays.asList(
                new FccRecoveryDetailDto("Wings", new BigDecimal("20.000"), "Salvaged wings"),
                new FccRecoveryDetailDto("Thighs", new BigDecimal("25.500"), "Salvaged thighs")
        ));

        QaInspectionResponse response = qaService.createInspection(createRequest, request);

        assertNotNull(response);
        assertEquals(QaProductDisposition.FCC, response.getDisposition());
        assertEquals(50, response.getAffectedHeads());
        assertEquals(new BigDecimal("45.500"), response.getRecoveredPartsWeightKg());
        assertEquals(new BigDecimal("12.200"), response.getCondemnedPartsWeightKg());
        assertEquals(2, response.getRecoveryDetails().size());
        // 10,000 * 0.01 = 100 heads
        assertEquals(100, response.getFccAllowanceHeads());
    }

    @Test
    @DisplayName("Should create Fully Condemned inspection with full condemnation weight")
    void createInspection_fullyCondemned_success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(qaUser);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));
        when(hourlyLogRepository.sumActualHeadsByProductionOrderId(orderId)).thenReturn(5000);
        when(allowanceSettingRepository.findByAllowanceType("FCB")).thenReturn(Optional.empty());
        when(allowanceSettingRepository.findByAllowanceType("FCC")).thenReturn(Optional.empty());
        when(inspectionRepository.findTopInspectionNumbersByPrefix("QAI-2026-")).thenReturn(Collections.emptyList());
        when(inspectionRepository.findByInspectionNumber("QAI-2026-0001")).thenReturn(Optional.empty());
        when(inspectionRepository.save(any(ProductionQaInspection.class))).thenAnswer(invocation -> invocation.getArgument(0));

        QaInspectionCreateRequest createRequest = new QaInspectionCreateRequest();
        createRequest.setProductionOrderId(orderId);
        createRequest.setDisposition(QaProductDisposition.FULLY_CONDEMNED);
        createRequest.setAffectedHeads(25);
        createRequest.setFullyCondemnedWeightKg(new BigDecimal("37.500"));

        QaInspectionResponse response = qaService.createInspection(createRequest, request);

        assertNotNull(response);
        assertEquals(QaProductDisposition.FULLY_CONDEMNED, response.getDisposition());
        assertEquals(25, response.getAffectedHeads());
        assertEquals(new BigDecimal("37.500"), response.getFullyCondemnedWeightKg());
        assertNull(response.getRecoveredPartsWeightKg());
    }

    @Test
    @DisplayName("Should reject QA recording on closed production order")
    void createInspection_closedOrder_throwsException() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(closedOrder.getId())).thenReturn(Optional.of(closedOrder));

        QaInspectionCreateRequest createRequest = new QaInspectionCreateRequest();
        createRequest.setProductionOrderId(closedOrder.getId());
        createRequest.setDisposition(QaProductDisposition.FCB);
        createRequest.setAffectedHeads(10);

        assertThrows(IllegalStateException.class, () -> qaService.createInspection(createRequest, request));
    }

    @Test
    @DisplayName("Should calculate order QA summary comparing FCB (4%) and FCC (1%) with exceeded flags and no double counting")
    void getOrderQaSummary_fcb_and_fcc_calculations_and_exceeded_flags() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));
        when(hourlyLogRepository.sumActualHeadsByProductionOrderId(orderId)).thenReturn(10000);
        when(allowanceSettingRepository.findByAllowanceType("FCB"))
                .thenReturn(Optional.of(new ProductionAllowanceSetting("FCB", new BigDecimal("0.040000"), "4% allowance")));
        when(allowanceSettingRepository.findByAllowanceType("FCC"))
                .thenReturn(Optional.of(new ProductionAllowanceSetting("FCC", new BigDecimal("0.010000"), "1% allowance")));

        // Batch 1: FCB 300 heads with Broken Bones & Cuts/Tears
        ProductionQaInspection i1 = new ProductionQaInspection();
        i1.setId(UUID.randomUUID());
        i1.setInspectionNumber("QAI-2026-0001");
        i1.setProductionOrder(activeOrder);
        i1.setDisposition(QaProductDisposition.FCB);
        i1.setAffectedHeads(300);
        i1.getDefectReasons().add(defectBrokenBones);
        i1.getDefectReasons().add(defectCutsTears);

        // Batch 2: FCB 150 heads with Cuts/Tears -> Total FCB = 450 (exceeds 400 allowance: 10,000 * 0.04)
        ProductionQaInspection i2 = new ProductionQaInspection();
        i2.setId(UUID.randomUUID());
        i2.setInspectionNumber("QAI-2026-0002");
        i2.setProductionOrder(activeOrder);
        i2.setDisposition(QaProductDisposition.FCB);
        i2.setAffectedHeads(150);
        i2.getDefectReasons().add(defectCutsTears);

        // Batch 3: FCC 80 heads -> Total FCC = 80 (under 100 allowance: 10,000 * 0.01)
        ProductionQaInspection i3 = new ProductionQaInspection();
        i3.setId(UUID.randomUUID());
        i3.setInspectionNumber("QAI-2026-0003");
        i3.setProductionOrder(activeOrder);
        i3.setDisposition(QaProductDisposition.FCC);
        i3.setAffectedHeads(80);
        i3.setRecoveredPartsWeightKg(new BigDecimal("70.000"));
        i3.setCondemnedPartsWeightKg(new BigDecimal("15.000"));
        i3.getDefectReasons().add(defectBrokenBones);

        // Batch 4: FULLY_CONDEMNED 50 heads
        ProductionQaInspection i4 = new ProductionQaInspection();
        i4.setId(UUID.randomUUID());
        i4.setInspectionNumber("QAI-2026-0004");
        i4.setProductionOrder(activeOrder);
        i4.setDisposition(QaProductDisposition.FULLY_CONDEMNED);
        i4.setAffectedHeads(50);
        i4.setFullyCondemnedWeightKg(new BigDecimal("75.000"));

        when(inspectionRepository.findByProductionOrderIdOrderByInspectedAtAsc(orderId))
                .thenReturn(Arrays.asList(i1, i2, i3, i4));

        OrderQaSummaryResponse summary = qaService.getOrderQaSummary(orderId, request);

        assertNotNull(summary);
        assertEquals(10000, summary.getDailyProcessedHeads());
        assertEquals(4, summary.getTotalInspectionsCount());

        // FCB checks (4% of 10,000 = 400 allowance heads)
        assertEquals(400, summary.getFcbAllowanceHeads());
        assertEquals(450, summary.getTotalFcbHeads());
        assertEquals(4.50, summary.getFcbRatePercent());
        assertTrue(summary.getFcbExceeded(), "FCB should be flagged as exceeded (450 > 400)");

        // FCC checks (1% of 10,000 = 100 allowance heads)
        assertEquals(100, summary.getFccAllowanceHeads());
        assertEquals(80, summary.getTotalFccHeads());
        assertEquals(0.80, summary.getFccRatePercent());
        assertFalse(summary.getFccExceeded(), "FCC should NOT be flagged as exceeded (80 <= 100)");
        assertEquals(new BigDecimal("70.000"), summary.getTotalFccRecoveredWeightKg());
        assertEquals(new BigDecimal("15.000"), summary.getTotalFccCondemnedWeightKg());

        // Fully condemned checks
        assertEquals(50, summary.getTotalFullyCondemnedHeads());
        assertEquals(new BigDecimal("75.000"), summary.getTotalFullyCondemnedWeightKg());
        assertEquals(0.50, summary.getCondemnationRatePercent());

        // Total unique defective carcasses = 450 (FCB) + 80 (FCC) + 50 (Condemned) = 580
        assertEquals(580, summary.getTotalUniqueDefectiveHeads());

        // Defect frequency breakdown
        assertNotNull(summary.getDefectFrequencies());
        assertEquals(2, summary.getDefectFrequencies().size());
    }

    @Test
    @DisplayName("Should update inspection batch and recalculate allowances")
    void updateInspection_success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(qaUser);

        UUID inspectionId = UUID.randomUUID();
        ProductionQaInspection inspection = new ProductionQaInspection();
        inspection.setId(inspectionId);
        inspection.setInspectionNumber("QAI-2026-0005");
        inspection.setProductionOrder(activeOrder);
        inspection.setDisposition(QaProductDisposition.FCB);
        inspection.setAffectedHeads(50);

        when(inspectionRepository.findById(inspectionId)).thenReturn(Optional.of(inspection));
        when(hourlyLogRepository.sumActualHeadsByProductionOrderId(orderId)).thenReturn(12000);
        when(inspectionRepository.save(any(ProductionQaInspection.class))).thenAnswer(invocation -> invocation.getArgument(0));

        QaInspectionUpdateRequest updateRequest = new QaInspectionUpdateRequest();
        updateRequest.setAffectedHeads(75);
        updateRequest.setConveyorSpeed(new BigDecimal("30.75"));
        updateRequest.setScalderTemperature(new BigDecimal("57.80"));
        updateRequest.setStunnerVoltage(new BigDecimal("42.00"));
        updateRequest.setRemarks("Updated defect count after recount");

        QaInspectionResponse response = qaService.updateInspection(inspectionId, updateRequest, request);

        assertNotNull(response);
        assertEquals(75, response.getAffectedHeads());
        assertEquals(new BigDecimal("30.75"), response.getConveyorSpeed());
        assertEquals(new BigDecimal("57.80"), response.getScalderTemperature());
        assertEquals(new BigDecimal("42.00"), response.getStunnerVoltage());
        assertEquals("Updated defect count after recount", response.getRemarks());
        verify(auditLogRepository, times(1)).save(any(ProductionAuditLog.class));
    }

    @Test
    @DisplayName("Should delete QA inspection batch")
    void deleteInspection_success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(qaUser);

        UUID inspectionId = UUID.randomUUID();
        ProductionQaInspection inspection = new ProductionQaInspection();
        inspection.setId(inspectionId);
        inspection.setInspectionNumber("QAI-2026-0006");
        inspection.setProductionOrder(activeOrder);

        when(inspectionRepository.findById(inspectionId)).thenReturn(Optional.of(inspection));

        qaService.deleteInspection(inspectionId, request);

        verify(inspectionRepository, times(1)).delete(inspection);
        verify(auditLogRepository, times(1)).save(any(ProductionAuditLog.class));
    }

    @Test
    @DisplayName("Should reject QA deletion on closed order")
    void deleteInspection_closedOrder_throwsException() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        UUID inspectionId = UUID.randomUUID();
        ProductionQaInspection inspection = new ProductionQaInspection();
        inspection.setId(inspectionId);
        inspection.setProductionOrder(closedOrder);

        when(inspectionRepository.findById(inspectionId)).thenReturn(Optional.of(inspection));

        assertThrows(IllegalStateException.class, () -> qaService.deleteInspection(inspectionId, request));
    }

    @Test
    @DisplayName("Should list active defect reasons and create new defect reason")
    void getActiveDefectReasons_and_createDefectReason() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(defectReasonRepository.findByIsActiveTrueOrderByDisplayOrderAsc())
                .thenReturn(Arrays.asList(defectBrokenBones, defectCutsTears));

        List<QaDefectReasonResponse> activeList = qaService.getActiveDefectReasons(request);
        assertEquals(2, activeList.size());
        assertEquals("QA-001", activeList.get(0).getReasonCode());

        // Create new defect reason
        when(defectReasonRepository.findByReasonCode("QA-013")).thenReturn(Optional.empty());
        when(defectReasonRepository.save(any(QaDefectReason.class))).thenAnswer(invocation -> {
            QaDefectReason saved = invocation.getArgument(0);
            saved.setId(UUID.randomUUID());
            return saved;
        });

        QaDefectReasonCreateRequest createReq = new QaDefectReasonCreateRequest();
        createReq.setReasonCode("QA-013");
        createReq.setReasonName("Dehydration");
        createReq.setDescription("Severe carcass dehydration");
        createReq.setDisplayOrder(13);

        QaDefectReasonResponse created = qaService.createDefectReason(createReq, request);
        assertNotNull(created);
        assertEquals("QA-013", created.getReasonCode());
        assertEquals("Dehydration", created.getReasonName());
    }

    @Test
    @DisplayName("Should prevent duplicate defect reason code")
    void createDefectReason_duplicateCode_throwsException() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(defectReasonRepository.findByReasonCode("QA-001")).thenReturn(Optional.of(defectBrokenBones));

        QaDefectReasonCreateRequest createReq = new QaDefectReasonCreateRequest();
        createReq.setReasonCode("QA-001");
        createReq.setReasonName("Duplicate");

        assertThrows(IllegalArgumentException.class, () -> qaService.createDefectReason(createReq, request));
    }
}
