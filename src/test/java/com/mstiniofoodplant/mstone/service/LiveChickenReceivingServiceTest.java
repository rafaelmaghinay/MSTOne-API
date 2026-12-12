package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.LiveChickenReceiptCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.LiveChickenReceiptResponse;
import com.mstiniofoodplant.mstone.dto.production.LiveChickenReceiptUpdateRequest;
import com.mstiniofoodplant.mstone.dto.production.LiveChickenReceivingSummaryResponse;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.LiveChickenReceipt;
import com.mstiniofoodplant.mstone.model.ProductionAuditLog;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.LiveChickenReceiptRepository;
import com.mstiniofoodplant.mstone.repository.ProductionAuditLogRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderRepository;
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
import java.util.List;
import java.util.NoSuchElementException;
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
class LiveChickenReceivingServiceTest {

    @Mock
    private LiveChickenReceiptRepository receiptRepository;

    @Mock
    private ProductionOrderRepository orderRepository;

    @Mock
    private ProductionAuditLogRepository auditLogRepository;

    @Mock
    private EmployeesRepository employeesRepository;

    @Mock
    private CurrentUserResolver currentUserResolver;

    @InjectMocks
    private LiveChickenReceivingService receivingService;

    private ProductionOrder activeOrder;
    private ProductionOrder closedOrder;
    private Employees lineLeader;
    private UUID orderId;

    @BeforeEach
    void setUp() {
        orderId = UUID.randomUUID();

        activeOrder = new ProductionOrder();
        activeOrder.setId(orderId);
        activeOrder.setOrderNumber("PROD-2026-0001");
        activeOrder.setProductionDate(LocalDate.of(2026, 11, 26));
        activeOrder.setStatus(ProductionOrderStatus.IN_PROGRESS);

        closedOrder = new ProductionOrder();
        closedOrder.setId(UUID.randomUUID());
        closedOrder.setOrderNumber("PROD-2026-0002");
        closedOrder.setStatus(ProductionOrderStatus.CLOSED);

        lineLeader = new Employees();
        lineLeader.setId(UUID.randomUUID());
        lineLeader.setFirstName("Juan");
        lineLeader.setLastName("LineLeader");
    }

    @Test
    @DisplayName("Create truck receipt successfully with exact allowance calculations")
    void createReceipt_Success_CalculatesAllowancesCorrectly() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));
        when(receiptRepository.findTopReceivingNumbersByPrefix("LCR-2026-")).thenReturn(Collections.emptyList());
        when(receiptRepository.findByReceivingNumber("LCR-2026-0001")).thenReturn(Optional.empty());

        when(receiptRepository.save(any(LiveChickenReceipt.class))).thenAnswer(invocation -> {
            LiveChickenReceipt r = invocation.getArgument(0);
            r.setId(UUID.randomUUID());
            r.recalculateAllowances();
            return r;
        });

        LiveChickenReceiptCreateRequest createReq = new LiveChickenReceiptCreateRequest();
        createReq.setProductionOrderId(orderId);
        createReq.setSupplierName("Bounty Fresh Farms");
        createReq.setFarmOrigin("Bulacan Farm 3");
        createReq.setPlateNumber("ABC-1234");
        createReq.setDriverName("Mang Jose");
        createReq.setTruckSealNumber("SEAL-99881");
        createReq.setTruckingCompany("Trans-Agri Logistics Inc.");
        createReq.setHelper1("Kiko");
        createReq.setHelper2("Noli");
        createReq.setTotalCoops(500);
        createReq.setBirdsPerCoop(10);
        createReq.setBroilerAge(32);
        createReq.setTripNumber("TRIP-01");
        createReq.setHeadsWithdrawnFromBroiler(5020);
        createReq.setBroilerAddress("Brgy. San Isidro, Santa Maria, Bulacan");
        createReq.setPenNumber("Pen 4");
        createReq.setSex("m/f");
        createReq.setFeedsWithdrawalTime(LocalDateTime.of(2026, 11, 25, 18, 0));
        createReq.setBaviDepartureTime(LocalDateTime.of(2026, 11, 25, 22, 0));
        createReq.setFarmArrivalTime(LocalDateTime.of(2026, 11, 25, 23, 30));
        createReq.setLoadingStartTime(LocalDateTime.of(2026, 11, 26, 0, 0));
        createReq.setLoadingEndTime(LocalDateTime.of(2026, 11, 26, 2, 15));
        createReq.setFarmDepartureTime(LocalDateTime.of(2026, 11, 26, 2, 30));
        createReq.setBaviArrivalTime(LocalDateTime.of(2026, 11, 26, 4, 15));
        createReq.setWeighingTime(LocalDateTime.of(2026, 11, 26, 4, 45));
        createReq.setHangingTime(LocalDateTime.of(2026, 11, 26, 5, 30));
        createReq.setNumberOfHarvesters(12);
        createReq.setDeliveredHeads(5000);
        createReq.setActualDoa(15);
        createReq.setDoaWeightKg(new BigDecimal("25.50"));
        createReq.setActualDaa(12);
        createReq.setDaaWeightKg(new BigDecimal("20.40"));
        createReq.setSmallUnhangedHeads(8);
        createReq.setSmallUnhangedWeightKg(new BigDecimal("9.60"));
        createReq.setNetLiveWeightKg(BigDecimal.valueOf(8500.00));
        createReq.setArrivalTime(LocalDateTime.of(2026, 11, 26, 6, 0));

        LiveChickenReceiptResponse response = receivingService.createReceipt(createReq, request);

        assertNotNull(response);
        assertEquals("LCR-2026-0001", response.getReceivingNumber());
        assertEquals("SEAL-99881", response.getTruckSealNumber());
        assertEquals("Trans-Agri Logistics Inc.", response.getTruckingCompany());
        assertEquals("Kiko", response.getHelper1());
        assertEquals("Noli", response.getHelper2());
        assertEquals(500, response.getTotalCoops());
        assertEquals(10, response.getBirdsPerCoop());
        assertEquals(32, response.getBroilerAge());
        assertEquals("TRIP-01", response.getTripNumber());
        assertEquals(5020, response.getHeadsWithdrawnFromBroiler());
        assertEquals("Brgy. San Isidro, Santa Maria, Bulacan", response.getBroilerAddress());
        assertEquals("Pen 4", response.getPenNumber());
        assertEquals("M/F", response.getSex());
        assertEquals(LocalDateTime.of(2026, 11, 25, 18, 0), response.getFeedsWithdrawalTime());
        assertEquals(LocalDateTime.of(2026, 11, 25, 22, 0), response.getBaviDepartureTime());
        assertEquals(LocalDateTime.of(2026, 11, 25, 23, 30), response.getFarmArrivalTime());
        assertEquals(LocalDateTime.of(2026, 11, 26, 0, 0), response.getLoadingStartTime());
        assertEquals(LocalDateTime.of(2026, 11, 26, 2, 15), response.getLoadingEndTime());
        assertEquals(LocalDateTime.of(2026, 11, 26, 2, 30), response.getFarmDepartureTime());
        assertEquals(LocalDateTime.of(2026, 11, 26, 4, 15), response.getBaviArrivalTime());
        assertEquals(LocalDateTime.of(2026, 11, 26, 4, 45), response.getWeighingTime());
        assertEquals(LocalDateTime.of(2026, 11, 26, 5, 30), response.getHangingTime());
        assertEquals(12, response.getNumberOfHarvesters());
        assertEquals(5000, response.getDeliveredHeads());
        assertEquals(15, response.getActualDoa());
        assertEquals(new BigDecimal("25.50"), response.getDoaWeightKg());
        // 5000 * 0.0033 = 16.5 -> rounded to 17
        assertEquals(17, response.getDoaAllowanceHeads());
        assertFalse(response.getDoaExceeded());

        // Accepted heads = 5000 - 15 = 4985
        assertEquals(4985, response.getAcceptedHeads());
        assertEquals(12, response.getActualDaa());
        assertEquals(new BigDecimal("20.40"), response.getDaaWeightKg());
        assertEquals(8, response.getSmallUnhangedHeads());
        assertEquals(new BigDecimal("9.60"), response.getSmallUnhangedWeightKg());
        // 4985 * 0.0033 = 16.4505 -> rounded to 16
        assertEquals(16, response.getDaaAllowanceHeads());
        assertFalse(response.getDaaExceeded());

        // Available heads = 4985 - 12 = 4973
        assertEquals(4973, response.getAvailableHeads());

        // Average live weight: 8500 / 5000 = 1.700 kg
        assertEquals(new BigDecimal("1.700"), response.getAverageLiveWeightKg());

        verify(auditLogRepository, times(1)).save(any(ProductionAuditLog.class));
    }

    @Test
    @DisplayName("Create truck receipt with exceeded DOA and DAA flags")
    void createReceipt_DoaAndDaaExceeded() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));
        when(receiptRepository.findTopReceivingNumbersByPrefix("LCR-2026-")).thenReturn(Collections.emptyList());
        when(receiptRepository.findByReceivingNumber("LCR-2026-0001")).thenReturn(Optional.empty());

        when(receiptRepository.save(any(LiveChickenReceipt.class))).thenAnswer(invocation -> {
            LiveChickenReceipt r = invocation.getArgument(0);
            r.setId(UUID.randomUUID());
            r.recalculateAllowances();
            return r;
        });

        LiveChickenReceiptCreateRequest createReq = new LiveChickenReceiptCreateRequest();
        createReq.setProductionOrderId(orderId);
        createReq.setSupplierName("San Miguel Farms");
        createReq.setPlateNumber("XYZ-9876");
        createReq.setDeliveredHeads(2000);
        createReq.setActualDoa(20); // Allowance: 2000 * 0.0033 = 6.6 -> 7 heads. 20 > 7
        createReq.setActualDaa(15); // Accepted: 1980. Allowance: 1980 * 0.0033 = 6.534 -> 7 heads. 15 > 7
        createReq.setNetLiveWeightKg(BigDecimal.valueOf(3400.00));

        LiveChickenReceiptResponse response = receivingService.createReceipt(createReq, request);

        assertNotNull(response);
        assertEquals(2000, response.getDeliveredHeads());
        assertEquals(20, response.getActualDoa());
        assertEquals(7, response.getDoaAllowanceHeads());
        assertTrue(response.getDoaExceeded());

        assertEquals(1980, response.getAcceptedHeads());
        assertEquals(15, response.getActualDaa());
        assertEquals(7, response.getDaaAllowanceHeads());
        assertTrue(response.getDaaExceeded());

        assertEquals(1965, response.getAvailableHeads());
    }

    @Test
    @DisplayName("Create truck receipt throws when order is closed")
    void createReceipt_ThrowsWhenOrderClosed() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(closedOrder.getId())).thenReturn(Optional.of(closedOrder));

        LiveChickenReceiptCreateRequest createReq = new LiveChickenReceiptCreateRequest();
        createReq.setProductionOrderId(closedOrder.getId());
        createReq.setSupplierName("Supplier");
        createReq.setPlateNumber("XYZ-123");
        createReq.setDeliveredHeads(1000);
        createReq.setNetLiveWeightKg(BigDecimal.valueOf(1700));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                receivingService.createReceipt(createReq, request));
        assertTrue(ex.getMessage().contains("closed production order"));
    }

    @Test
    @DisplayName("Create truck receipt validation rejects invalid counts and weights")
    void createReceipt_ValidationRules() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));

        // Zero delivered heads
        LiveChickenReceiptCreateRequest req1 = new LiveChickenReceiptCreateRequest();
        req1.setProductionOrderId(orderId);
        req1.setSupplierName("Test");
        req1.setPlateNumber("ABC-111");
        req1.setDeliveredHeads(0);
        req1.setNetLiveWeightKg(BigDecimal.valueOf(1000));
        assertThrows(IllegalArgumentException.class, () -> receivingService.createReceipt(req1, request));

        // Actual DOA exceeding delivered heads
        LiveChickenReceiptCreateRequest req2 = new LiveChickenReceiptCreateRequest();
        req2.setProductionOrderId(orderId);
        req2.setSupplierName("Test");
        req2.setPlateNumber("ABC-111");
        req2.setDeliveredHeads(1000);
        req2.setActualDoa(1500);
        req2.setNetLiveWeightKg(BigDecimal.valueOf(1000));
        assertThrows(IllegalArgumentException.class, () -> receivingService.createReceipt(req2, request));

        // Actual DAA exceeding accepted heads
        LiveChickenReceiptCreateRequest req3 = new LiveChickenReceiptCreateRequest();
        req3.setProductionOrderId(orderId);
        req3.setSupplierName("Test");
        req3.setPlateNumber("ABC-111");
        req3.setDeliveredHeads(1000);
        req3.setActualDoa(100); // Accepted = 900
        req3.setActualDaa(950); // DAA > 900
        req3.setNetLiveWeightKg(BigDecimal.valueOf(1000));
        assertThrows(IllegalArgumentException.class, () -> receivingService.createReceipt(req3, request));

        // Net live weight zero
        LiveChickenReceiptCreateRequest req4 = new LiveChickenReceiptCreateRequest();
        req4.setProductionOrderId(orderId);
        req4.setSupplierName("Test");
        req4.setPlateNumber("ABC-111");
        req4.setDeliveredHeads(1000);
        req4.setActualDoa(10);
        req4.setActualDaa(10);
        req4.setNetLiveWeightKg(BigDecimal.ZERO);
        assertThrows(IllegalArgumentException.class, () -> receivingService.createReceipt(req4, request));

        // Negative heads withdrawn from broiler
        LiveChickenReceiptCreateRequest req5 = new LiveChickenReceiptCreateRequest();
        req5.setProductionOrderId(orderId);
        req5.setSupplierName("Test");
        req5.setPlateNumber("ABC-111");
        req5.setDeliveredHeads(1000);
        req5.setNetLiveWeightKg(BigDecimal.valueOf(1700));
        req5.setHeadsWithdrawnFromBroiler(-1);
        assertThrows(IllegalArgumentException.class, () -> receivingService.createReceipt(req5, request));

        // Negative number of harvesters
        LiveChickenReceiptCreateRequest req6 = new LiveChickenReceiptCreateRequest();
        req6.setProductionOrderId(orderId);
        req6.setSupplierName("Test");
        req6.setPlateNumber("ABC-111");
        req6.setDeliveredHeads(1000);
        req6.setNetLiveWeightKg(BigDecimal.valueOf(1700));
        req6.setNumberOfHarvesters(-2);
        assertThrows(IllegalArgumentException.class, () -> receivingService.createReceipt(req6, request));

        // Negative small/unhanged heads
        LiveChickenReceiptCreateRequest req7 = new LiveChickenReceiptCreateRequest();
        req7.setProductionOrderId(orderId);
        req7.setSupplierName("Test");
        req7.setPlateNumber("ABC-111");
        req7.setDeliveredHeads(1000);
        req7.setNetLiveWeightKg(BigDecimal.valueOf(1700));
        req7.setSmallUnhangedHeads(-1);
        assertThrows(IllegalArgumentException.class, () -> receivingService.createReceipt(req7, request));

        // Negative DOA weight
        LiveChickenReceiptCreateRequest req8 = new LiveChickenReceiptCreateRequest();
        req8.setProductionOrderId(orderId);
        req8.setSupplierName("Test");
        req8.setPlateNumber("ABC-111");
        req8.setDeliveredHeads(1000);
        req8.setNetLiveWeightKg(BigDecimal.valueOf(1700));
        req8.setDoaWeightKg(new BigDecimal("-0.50"));
        assertThrows(IllegalArgumentException.class, () -> receivingService.createReceipt(req8, request));

        // Negative DAA weight
        LiveChickenReceiptCreateRequest req9 = new LiveChickenReceiptCreateRequest();
        req9.setProductionOrderId(orderId);
        req9.setSupplierName("Test");
        req9.setPlateNumber("ABC-111");
        req9.setDeliveredHeads(1000);
        req9.setNetLiveWeightKg(BigDecimal.valueOf(1700));
        req9.setDaaWeightKg(new BigDecimal("-1.00"));
        assertThrows(IllegalArgumentException.class, () -> receivingService.createReceipt(req9, request));

        // Negative small/unhanged weight
        LiveChickenReceiptCreateRequest req10 = new LiveChickenReceiptCreateRequest();
        req10.setProductionOrderId(orderId);
        req10.setSupplierName("Test");
        req10.setPlateNumber("ABC-111");
        req10.setDeliveredHeads(1000);
        req10.setNetLiveWeightKg(BigDecimal.valueOf(1700));
        req10.setSmallUnhangedWeightKg(new BigDecimal("-2.25"));
        assertThrows(IllegalArgumentException.class, () -> receivingService.createReceipt(req10, request));

        // Negative birds per coop
        LiveChickenReceiptCreateRequest req11 = new LiveChickenReceiptCreateRequest();
        req11.setProductionOrderId(orderId);
        req11.setSupplierName("Test");
        req11.setPlateNumber("ABC-111");
        req11.setDeliveredHeads(1000);
        req11.setNetLiveWeightKg(BigDecimal.valueOf(1700));
        req11.setBirdsPerCoop(-5);
        assertThrows(IllegalArgumentException.class, () -> receivingService.createReceipt(req11, request));
    }

    @Test
    @DisplayName("Update receiving record recalculates values successfully")
    void updateReceipt_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);

        UUID receiptId = UUID.randomUUID();
        LiveChickenReceipt existing = new LiveChickenReceipt();
        existing.setId(receiptId);
        existing.setReceivingNumber("LCR-2026-0001");
        existing.setProductionOrder(activeOrder);
        existing.setSupplierName("Bounty Fresh");
        existing.setPlateNumber("ABC-1234");
        existing.setDeliveredHeads(4000);
        existing.setActualDoa(10);
        existing.setActualDaa(5);
        existing.setNetLiveWeightKg(BigDecimal.valueOf(6800.00));
        existing.recalculateAllowances();

        when(receiptRepository.findById(receiptId)).thenReturn(Optional.of(existing));
        when(receiptRepository.save(any(LiveChickenReceipt.class))).thenAnswer(invocation -> {
            LiveChickenReceipt r = invocation.getArgument(0);
            r.recalculateAllowances();
            return r;
        });

        LiveChickenReceiptUpdateRequest updateReq = new LiveChickenReceiptUpdateRequest();
        updateReq.setBirdsPerCoop(12);
        updateReq.setTripNumber("TRIP-02");
        updateReq.setHeadsWithdrawnFromBroiler(5050);
        updateReq.setBroilerAddress("Brgy. Gaya-Gaya, San Jose del Monte, Bulacan");
        updateReq.setFeedsWithdrawalTime(LocalDateTime.of(2026, 11, 25, 19, 0));
        updateReq.setBaviDepartureTime(LocalDateTime.of(2026, 11, 25, 22, 30));
        updateReq.setFarmArrivalTime(LocalDateTime.of(2026, 11, 25, 23, 45));
        updateReq.setLoadingStartTime(LocalDateTime.of(2026, 11, 26, 0, 15));
        updateReq.setLoadingEndTime(LocalDateTime.of(2026, 11, 26, 2, 0));
        updateReq.setFarmDepartureTime(LocalDateTime.of(2026, 11, 26, 2, 20));
        updateReq.setBaviArrivalTime(LocalDateTime.of(2026, 11, 26, 4, 0));
        updateReq.setWeighingTime(LocalDateTime.of(2026, 11, 26, 4, 30));
        updateReq.setHangingTime(LocalDateTime.of(2026, 11, 26, 5, 15));
        updateReq.setNumberOfHarvesters(14);
        updateReq.setDeliveredHeads(5000);
        updateReq.setActualDoa(15);
        updateReq.setDoaWeightKg(new BigDecimal("26.25"));
        updateReq.setActualDaa(10);
        updateReq.setDaaWeightKg(new BigDecimal("17.10"));
        updateReq.setSmallUnhangedHeads(6);
        updateReq.setSmallUnhangedWeightKg(new BigDecimal("7.20"));
        updateReq.setNetLiveWeightKg(BigDecimal.valueOf(8500.00));

        LiveChickenReceiptResponse updated = receivingService.updateReceipt(receiptId, updateReq, request);

        assertNotNull(updated);
        assertEquals(12, updated.getBirdsPerCoop());
        assertEquals("TRIP-02", updated.getTripNumber());
        assertEquals(5050, updated.getHeadsWithdrawnFromBroiler());
        assertEquals("Brgy. Gaya-Gaya, San Jose del Monte, Bulacan", updated.getBroilerAddress());
        assertEquals(LocalDateTime.of(2026, 11, 25, 19, 0), updated.getFeedsWithdrawalTime());
        assertEquals(LocalDateTime.of(2026, 11, 25, 22, 30), updated.getBaviDepartureTime());
        assertEquals(LocalDateTime.of(2026, 11, 25, 23, 45), updated.getFarmArrivalTime());
        assertEquals(LocalDateTime.of(2026, 11, 26, 0, 15), updated.getLoadingStartTime());
        assertEquals(LocalDateTime.of(2026, 11, 26, 2, 0), updated.getLoadingEndTime());
        assertEquals(LocalDateTime.of(2026, 11, 26, 2, 20), updated.getFarmDepartureTime());
        assertEquals(LocalDateTime.of(2026, 11, 26, 4, 0), updated.getBaviArrivalTime());
        assertEquals(LocalDateTime.of(2026, 11, 26, 4, 30), updated.getWeighingTime());
        assertEquals(LocalDateTime.of(2026, 11, 26, 5, 15), updated.getHangingTime());
        assertEquals(14, updated.getNumberOfHarvesters());
        assertEquals(5000, updated.getDeliveredHeads());
        assertEquals(15, updated.getActualDoa());
        assertEquals(new BigDecimal("26.25"), updated.getDoaWeightKg());
        assertEquals(4985, updated.getAcceptedHeads());
        assertEquals(10, updated.getActualDaa());
        assertEquals(new BigDecimal("17.10"), updated.getDaaWeightKg());
        assertEquals(6, updated.getSmallUnhangedHeads());
        assertEquals(new BigDecimal("7.20"), updated.getSmallUnhangedWeightKg());
        assertEquals(4975, updated.getAvailableHeads());
        assertEquals(new BigDecimal("1.700"), updated.getAverageLiveWeightKg());

        verify(auditLogRepository, times(1)).save(any(ProductionAuditLog.class));
    }

    @Test
    @DisplayName("Delete receiving record successfully and blocks deletion on closed order")
    void deleteReceipt_Behavior() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(currentUserResolver.resolveCurrentEmployee(request)).thenReturn(lineLeader);

        UUID receiptId = UUID.randomUUID();
        LiveChickenReceipt receipt = new LiveChickenReceipt();
        receipt.setId(receiptId);
        receipt.setReceivingNumber("LCR-2026-0001");
        receipt.setProductionOrder(activeOrder);

        when(receiptRepository.findById(receiptId)).thenReturn(Optional.of(receipt));

        receivingService.deleteReceipt(receiptId, request);
        verify(receiptRepository, times(1)).delete(receipt);
        verify(auditLogRepository, times(1)).save(any(ProductionAuditLog.class));

        // When order is closed
        LiveChickenReceipt closedReceipt = new LiveChickenReceipt();
        closedReceipt.setId(UUID.randomUUID());
        closedReceipt.setProductionOrder(closedOrder);
        when(receiptRepository.findById(closedReceipt.getId())).thenReturn(Optional.of(closedReceipt));

        assertThrows(IllegalStateException.class, () ->
                receivingService.deleteReceipt(closedReceipt.getId(), request));
    }

    @Test
    @DisplayName("Aggregated receiving summary per Daily Production Order")
    void getReceivingSummaryByOrderId_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(activeOrder));

        // Truck 1: 5000 heads, 15 DOA, 12 DAA, 8500 kg
        LiveChickenReceipt t1 = new LiveChickenReceipt();
        t1.setId(UUID.randomUUID());
        t1.setReceivingNumber("LCR-2026-0001");
        t1.setProductionOrder(activeOrder);
        t1.setSupplierName("Bounty Fresh");
        t1.setPlateNumber("ABC-123");
        t1.setDeliveredHeads(5000);
        t1.setActualDoa(15);
        t1.setDoaWeightKg(new BigDecimal("25.50"));
        t1.setActualDaa(12);
        t1.setDaaWeightKg(new BigDecimal("20.40"));
        t1.setSmallUnhangedHeads(8);
        t1.setSmallUnhangedWeightKg(new BigDecimal("9.60"));
        t1.setNetLiveWeightKg(BigDecimal.valueOf(8500.00));
        t1.recalculateAllowances();

        // Truck 2: 3000 heads, 25 DOA (exceeded: 25 > 10), 8 DAA, 5100 kg
        LiveChickenReceipt t2 = new LiveChickenReceipt();
        t2.setId(UUID.randomUUID());
        t2.setReceivingNumber("LCR-2026-0002");
        t2.setProductionOrder(activeOrder);
        t2.setSupplierName("San Miguel");
        t2.setPlateNumber("XYZ-789");
        t2.setDeliveredHeads(3000);
        t2.setActualDoa(25);
        t2.setDoaWeightKg(new BigDecimal("42.50"));
        t2.setActualDaa(8);
        t2.setDaaWeightKg(new BigDecimal("13.60"));
        t2.setSmallUnhangedHeads(7);
        t2.setSmallUnhangedWeightKg(new BigDecimal("8.40"));
        t2.setNetLiveWeightKg(BigDecimal.valueOf(5100.00));
        t2.recalculateAllowances();

        List<LiveChickenReceipt> receipts = Arrays.asList(t1, t2);
        when(receiptRepository.findByProductionOrderIdOrderByArrivalTimeAsc(orderId)).thenReturn(receipts);

        LiveChickenReceivingSummaryResponse summary = receivingService.getReceivingSummaryByOrderId(orderId, request);

        assertNotNull(summary);
        assertEquals(orderId, summary.getProductionOrderId());
        assertEquals("PROD-2026-0001", summary.getProductionOrderNumber());
        assertEquals(2, summary.getTotalTrucks());
        assertEquals(8000, summary.getTotalDeliveredHeads());
        assertEquals(40, summary.getTotalActualDoa());
        assertEquals(new BigDecimal("68.00"), summary.getTotalDoaWeightKg());
        // 17 + 10 = 27
        assertEquals(27, summary.getTotalDoaAllowanceHeads());
        // Accepted: 4985 + 2975 = 7960
        assertEquals(7960, summary.getTotalAcceptedHeads());
        assertEquals(20, summary.getTotalActualDaa());
        assertEquals(new BigDecimal("34.00"), summary.getTotalDaaWeightKg());
        // 16 + 10 = 26
        assertEquals(26, summary.getTotalDaaAllowanceHeads());
        assertEquals(15, summary.getTotalSmallUnhangedHeads());
        assertEquals(new BigDecimal("18.00"), summary.getTotalSmallUnhangedWeightKg());
        // Available: 4973 + 2967 = 7940
        assertEquals(7940, summary.getTotalAvailableHeads());
        // Weight: 8500 + 5100 = 13600.00 kg
        assertEquals(new BigDecimal("13600.00"), summary.getTotalNetLiveWeightKg());
        // Average live weight: 13600 / 8000 = 1.700 kg
        assertEquals(new BigDecimal("1.700"), summary.getOverallAverageLiveWeightKg());
        // DOA exceeded trucks: Truck 2 had 25 > 10
        assertEquals(1, summary.getTotalDoaExceededTrucks());
        assertEquals(0, summary.getTotalDaaExceededTrucks());
        assertEquals(2, summary.getTrucks().size());
    }

    @Test
    @DisplayName("Verify sex normalization and rejection of invalid values")
    void sexNormalizationAndValidation() {
        assertEquals("M", LiveChickenReceivingService.normalizeSex("m"));
        assertEquals("M", LiveChickenReceivingService.normalizeSex("M"));
        assertEquals("F", LiveChickenReceivingService.normalizeSex("f"));
        assertEquals("F", LiveChickenReceivingService.normalizeSex("F"));
        assertEquals("M/F", LiveChickenReceivingService.normalizeSex("m/f"));
        assertEquals("M/F", LiveChickenReceivingService.normalizeSex("M/F"));
        assertEquals("M/F", LiveChickenReceivingService.normalizeSex("M/f"));

        assertNull(LiveChickenReceivingService.normalizeSex(null));
        assertNull(LiveChickenReceivingService.normalizeSex("  "));

        assertThrows(IllegalArgumentException.class, () ->
                LiveChickenReceivingService.normalizeSex("unknown"));
        assertThrows(IllegalArgumentException.class, () ->
                LiveChickenReceivingService.normalizeSex("male"));
        assertThrows(IllegalArgumentException.class, () ->
                LiveChickenReceivingService.normalizeSex("x"));
    }
}
