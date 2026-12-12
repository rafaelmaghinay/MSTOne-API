package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.OrderQaSummaryResponse;
import com.mstiniofoodplant.mstone.dto.production.report.CondemnationRecoveryReportResponse;
import com.mstiniofoodplant.mstone.dto.production.report.DailyProductionReportResponse;
import com.mstiniofoodplant.mstone.dto.production.report.DoaDaaReportResponse;
import com.mstiniofoodplant.mstone.dto.production.report.DowntimeReportResponse;
import com.mstiniofoodplant.mstone.dto.production.report.FcbFccAllowanceReportResponse;
import com.mstiniofoodplant.mstone.dto.production.report.HourlyProductionReportResponse;
import com.mstiniofoodplant.mstone.dto.production.report.MonthlyProductionSummaryResponse;
import com.mstiniofoodplant.mstone.dto.production.report.ProductionReportFilter;
import com.mstiniofoodplant.mstone.dto.production.report.QaDefectReportResponse;
import com.mstiniofoodplant.mstone.dto.production.report.ReceivingReportResponse;
import com.mstiniofoodplant.mstone.enums.HourlyLogStatus;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.enums.QaProductDisposition;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.LiveChickenReceipt;
import com.mstiniofoodplant.mstone.model.ProductionDowntimeCategory;
import com.mstiniofoodplant.mstone.model.ProductionDowntimeEvent;
import com.mstiniofoodplant.mstone.model.ProductionFccRecoveryDetail;
import com.mstiniofoodplant.mstone.model.ProductionHourlyLog;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.model.ProductionOutput;
import com.mstiniofoodplant.mstone.model.ProductionQaInspection;
import com.mstiniofoodplant.mstone.model.QaDefectReason;
import com.mstiniofoodplant.mstone.repository.LiveChickenReceiptRepository;
import com.mstiniofoodplant.mstone.repository.ProductionDowntimeEventRepository;
import com.mstiniofoodplant.mstone.repository.ProductionHourlyLogRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOutputRepository;
import com.mstiniofoodplant.mstone.repository.ProductionQaInspectionRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductionReportServiceTest {

    @Mock
    private ProductionOrderRepository orderRepository;

    @Mock
    private LiveChickenReceiptRepository receiptRepository;

    @Mock
    private ProductionHourlyLogRepository hourlyLogRepository;

    @Mock
    private ProductionDowntimeEventRepository downtimeRepository;

    @Mock
    private ProductionQaInspectionRepository qaInspectionRepository;

    @Mock
    private ProductionOutputRepository outputRepository;

    @Mock
    private ProductionQaService qaService;

    @Mock
    private CurrentUserResolver currentUserResolver;

    @InjectMocks
    private ProductionReportService reportService;

    private ProductionReportExcelService excelService;

    private LocalDate startDate;
    private LocalDate endDate;
    private UUID orderId;
    private ProductionOrder order;
    private Employees lineLeader;

    @BeforeEach
    void setUp() {
        excelService = new ProductionReportExcelService(reportService);
        startDate = LocalDate.of(2026, 11, 1);
        endDate = LocalDate.of(2026, 12, 1);
        orderId = UUID.randomUUID();

        lineLeader = new Employees();
        lineLeader.setId(UUID.randomUUID());
        lineLeader.setFirstName("Juan");
        lineLeader.setLastName("Dela Cruz");

        order = new ProductionOrder();
        order.setId(orderId);
        order.setOrderNumber("PROD-2026-0001");
        order.setProductionDate(LocalDate.of(2026, 11, 25));
        order.setProductionLine("Line 1");
        order.setTargetHeads(12000);
        order.setActualHeadsProcessed(11880);
        order.setStatus(ProductionOrderStatus.CLOSED);
        order.setLineLeader(lineLeader);
    }

    @Test
    @DisplayName("Daily production report aggregates order performance, yields, and exports valid Excel workbook")
    void dailyProductionReport_andExcelExport() throws Exception {
        HttpServletRequest req = mock(HttpServletRequest.class);
        ProductionReportFilter filter = new ProductionReportFilter();
        filter.setStartDate(startDate);
        filter.setEndDate(endDate);
        filter.setStatus(ProductionOrderStatus.CLOSED);

        when(orderRepository.findByProductionDateBetweenOrderByProductionDateDesc(startDate, endDate))
                .thenReturn(Collections.singletonList(order));
        when(qaService.resolveDailyProcessedHeads(order)).thenReturn(11880);
        when(downtimeRepository.sumDurationMinutesByProductionOrderId(orderId)).thenReturn(35);

        ProductionOutput output = new ProductionOutput();
        output.setLiveWeightProcessedKg(new BigDecimal("23760.000"));
        output.setDressedWeightKg(new BigDecimal("17580.000"));
        output.setRegularWholeHeads(11855);
        output.setRegularWholeWeightKg(new BigDecimal("17400.000"));
        output.setFcbHeads(8);
        output.setFcbWeightKg(new BigDecimal("12.000"));
        output.setFccHeads(12);
        output.setFccRecoveredWeightKg(new BigDecimal("14.000"));
        output.setFullyCondemnedHeads(5);
        output.setDressingYieldPercent(new BigDecimal("73.99"));
        output.setSaleableProductYieldPercent(new BigDecimal("73.34"));
        output.setIsReconciled(true);
        when(outputRepository.findByProductionOrderId(orderId)).thenReturn(Optional.of(output));

        OrderQaSummaryResponse qaSummary = new OrderQaSummaryResponse();
        qaSummary.setTotalFcbHeads(8);
        qaSummary.setTotalFccHeads(12);
        qaSummary.setTotalFullyCondemnedHeads(5);
        when(qaService.getOrderQaSummary(orderId, req)).thenReturn(qaSummary);

        DailyProductionReportResponse report = reportService.getDailyProductionReport(filter, req);
        assertEquals(1, report.getTotalOrders());
        assertEquals(11880, report.getTotalProcessedHeads());
        assertEquals(99.0, report.getOverallTargetAchievementRate());
        assertEquals(35, report.getTotalDowntimeMinutes());
        assertTrue(report.getRows().get(0).isReconciled());

        byte[] xlsx = excelService.exportDailyProductionReport(filter, req);
        assertNotNull(xlsx);
        assertTrue(xlsx.length > 0);
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(xlsx))) {
            assertEquals(1, wb.getNumberOfSheets());
            assertEquals("Daily Production", wb.getSheetName(0));
            assertTrue(wb.getSheetAt(0).getRow(0).getCell(0).getStringCellValue().contains("Daily Production Report"));
        }
    }

    @Test
    @DisplayName("Receiving and DOA/DAA reports filter by supplier and calculate supplier & truck mortality rates")
    void receivingAndDoaDaaReport_withSupplierFilter() throws Exception {
        HttpServletRequest req = mock(HttpServletRequest.class);
        ProductionReportFilter filter = new ProductionReportFilter();
        filter.setStartDate(startDate);
        filter.setEndDate(endDate);
        filter.setSupplierName("San Miguel");

        LiveChickenReceipt r1 = new LiveChickenReceipt();
        r1.setId(UUID.randomUUID());
        r1.setReceivingNumber("RCV-2026-0001");
        r1.setSupplierName("San Miguel Poultry");
        r1.setFarmOrigin("Bulacan Farm 1");
        r1.setBroilerAddress("Brgy. Pulong Buhangin, Bulacan");
        r1.setPlateNumber("ABC-123");
        r1.setTripNumber("TRIP-01");
        r1.setHeadsWithdrawnFromBroiler(5010);
        r1.setBirdsPerCoop(10);
        r1.setFeedsWithdrawalTime(LocalDateTime.of(2026, 11, 25, 18, 0));
        r1.setBaviDepartureTime(LocalDateTime.of(2026, 11, 25, 22, 0));
        r1.setFarmArrivalTime(LocalDateTime.of(2026, 11, 25, 23, 30));
        r1.setLoadingStartTime(LocalDateTime.of(2026, 11, 26, 0, 0));
        r1.setLoadingEndTime(LocalDateTime.of(2026, 11, 26, 2, 0));
        r1.setFarmDepartureTime(LocalDateTime.of(2026, 11, 26, 2, 15));
        r1.setBaviArrivalTime(LocalDateTime.of(2026, 11, 26, 4, 0));
        r1.setWeighingTime(LocalDateTime.of(2026, 11, 26, 4, 30));
        r1.setHangingTime(LocalDateTime.of(2026, 11, 26, 5, 0));
        r1.setNumberOfHarvesters(10);
        r1.setDeliveredHeads(5000);
        r1.setActualDoa(20);
        r1.setDoaWeightKg(new BigDecimal("34.00"));
        r1.setDoaAllowanceHeads(17);
        r1.setDoaExceeded(true);
        r1.setAcceptedHeads(4980);
        r1.setActualDaa(10);
        r1.setDaaWeightKg(new BigDecimal("17.50"));
        r1.setDaaAllowanceHeads(16);
        r1.setDaaExceeded(false);
        r1.setSmallUnhangedHeads(12);
        r1.setSmallUnhangedWeightKg(new BigDecimal("14.40"));
        r1.setAvailableHeads(4970);
        r1.setNetLiveWeightKg(new BigDecimal("10000.00"));

        LiveChickenReceipt r2 = new LiveChickenReceipt();
        r2.setId(UUID.randomUUID());
        r2.setReceivingNumber("RCV-2026-0002");
        r2.setSupplierName("Other Farm");
        r2.setFarmOrigin("Pampanga");
        r2.setPlateNumber("XYZ-999");
        r2.setDeliveredHeads(4000);
        r2.setActualDoa(5);
        r2.setAcceptedHeads(3995);
        r2.setActualDaa(5);
        r2.setAvailableHeads(3990);
        r2.setNetLiveWeightKg(new BigDecimal("8000.00"));

        when(orderRepository.findByProductionDateBetweenOrderByProductionDateDesc(startDate, endDate))
                .thenReturn(Collections.singletonList(order));
        when(receiptRepository.findByProductionOrderIdOrderByArrivalTimeAsc(orderId))
                .thenReturn(Arrays.asList(r1, r2));

        ReceivingReportResponse recv = reportService.getReceivingReport(filter, req);
        assertEquals(1, recv.getTotalTrucks());
        assertEquals(5000, recv.getTotalDeliveredHeads());
        assertEquals(new BigDecimal("34.00"), recv.getTotalDoaWeightKg());
        assertEquals(new BigDecimal("17.50"), recv.getTotalDaaWeightKg());
        assertEquals(12, recv.getTotalSmallUnhangedHeads());
        assertEquals(new BigDecimal("14.40"), recv.getTotalSmallUnhangedWeightKg());
        assertEquals(0.40, recv.getOverallDoaRatePercent());
        assertEquals("TRIP-01", recv.getRows().get(0).getTripNumber());
        assertEquals(5010, recv.getRows().get(0).getHeadsWithdrawnFromBroiler());
        assertEquals(10, recv.getRows().get(0).getBirdsPerCoop());
        assertEquals("Brgy. Pulong Buhangin, Bulacan", recv.getRows().get(0).getBroilerAddress());
        assertEquals(10, recv.getRows().get(0).getNumberOfHarvesters());
        assertEquals(new BigDecimal("34.00"), recv.getRows().get(0).getDoaWeightKg());
        assertEquals(new BigDecimal("17.50"), recv.getRows().get(0).getDaaWeightKg());
        assertEquals(12, recv.getRows().get(0).getSmallUnhangedHeads());
        assertEquals(new BigDecimal("14.40"), recv.getRows().get(0).getSmallUnhangedWeightKg());

        byte[] recvXlsx = excelService.exportReceivingReport(filter, req);
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(recvXlsx))) {
            assertEquals(1, wb.getNumberOfSheets());
            assertEquals("Live Chicken Receiving", wb.getSheetName(0));
        }

        DoaDaaReportResponse doaDaa = reportService.getDoaDaaReport(filter, req);
        assertEquals(1, doaDaa.getTotalTrucks());
        assertEquals(1, doaDaa.getDoaExceededTrucksCount());
        assertEquals(0, doaDaa.getDaaExceededTrucksCount());
        assertEquals(1, doaDaa.getSupplierSummaries().size());
        assertEquals("San Miguel Poultry", doaDaa.getSupplierSummaries().get(0).getSupplierName());

        byte[] xlsx = excelService.exportDoaDaaReport(filter, req);
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(xlsx))) {
            assertEquals(2, wb.getNumberOfSheets());
            assertEquals("Supplier DOA-DAA Summary", wb.getSheetName(0));
            assertEquals("Truck DOA-DAA Details", wb.getSheetName(1));
        }
    }

    @Test
    @DisplayName("Hourly production and downtime reports compute averages and category breakdowns")
    void hourlyAndDowntimeReports_success() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        ProductionReportFilter filter = new ProductionReportFilter();
        filter.setOrderId(orderId);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        ProductionHourlyLog log1 = new ProductionHourlyLog();
        log1.setId(UUID.randomUUID());
        log1.setTimeSlotLabel("07:00 - 08:00");
        log1.setStartTime(LocalTime.of(7, 0));
        log1.setEndTime(LocalTime.of(8, 0));
        log1.setTargetHeads(2000);
        log1.setActualHeads(1900);
        log1.setStatus(HourlyLogStatus.RECORDED);

        ProductionHourlyLog log2 = new ProductionHourlyLog();
        log2.setId(UUID.randomUUID());
        log2.setTimeSlotLabel("11:00 - 12:00");
        log2.setStartTime(LocalTime.of(11, 0));
        log2.setEndTime(LocalTime.of(12, 0));
        log2.setTargetHeads(0);
        log2.setActualHeads(0);
        log2.setStatus(HourlyLogStatus.BREAK);

        when(hourlyLogRepository.findByProductionOrderIdOrderByStartTimeAsc(orderId))
                .thenReturn(Arrays.asList(log1, log2));

        HourlyProductionReportResponse hourly = reportService.getHourlyProductionReport(filter, req);
        assertEquals(2, hourly.getTotalLogs());
        assertEquals(1, hourly.getOperatingLogsCount());
        assertEquals(1, hourly.getBreakLogsCount());
        assertEquals(1900.0, hourly.getAverageHeadsPerOperatingHour());

        ProductionDowntimeCategory cat = new ProductionDowntimeCategory("DT-001", "Equipment breakdown", "Mech", 1);
        cat.setId(UUID.randomUUID());
        ProductionDowntimeEvent ev = new ProductionDowntimeEvent();
        ev.setId(UUID.randomUUID());
        ev.setEventNumber("DT-2026-0001");
        ev.setDowntimeCategory(cat);
        ev.setStartTime(LocalDateTime.of(2026, 11, 25, 9, 0));
        ev.setEndTime(LocalDateTime.of(2026, 11, 25, 9, 30));
        ev.setDurationMinutes(30);
        when(downtimeRepository.findByProductionOrderIdOrderByStartTimeAsc(orderId))
                .thenReturn(Collections.singletonList(ev));

        DowntimeReportResponse dt = reportService.getDowntimeReport(filter, req);
        assertEquals(1, dt.getTotalIncidents());
        assertEquals(30, dt.getTotalDowntimeMinutes());
        assertEquals("30m", dt.getTotalDowntimeFormatted());
        assertEquals(1, dt.getCategoryBreakdown().size());
    }

    @Test
    @DisplayName("QA defect report counts unique affected heads once even with multiple defect reasons per batch")
    void qaDefectReport_noDoubleCountingAcrossReasons() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        ProductionReportFilter filter = new ProductionReportFilter();
        filter.setStartDate(startDate);
        filter.setEndDate(endDate);

        when(orderRepository.findByProductionDateBetweenOrderByProductionDateDesc(startDate, endDate))
                .thenReturn(Collections.singletonList(order));

        QaDefectReason rHematoma = new QaDefectReason("QA-012", "Hematoma", "", 12);
        rHematoma.setId(UUID.randomUUID());
        QaDefectReason rCuts = new QaDefectReason("QA-002", "Cuts and Tears", "", 2);
        rCuts.setId(UUID.randomUUID());

        ProductionQaInspection batch = new ProductionQaInspection();
        batch.setId(UUID.randomUUID());
        batch.setInspectionNumber("QA-2026-0001");
        batch.setDisposition(QaProductDisposition.FCB);
        batch.setAffectedHeads(5);
        batch.setDefectReasons(new HashSet<>(Arrays.asList(rHematoma, rCuts)));
        batch.setInspectedAt(LocalDateTime.of(2026, 11, 25, 10, 0));

        when(qaInspectionRepository.findByProductionOrderIdOrderByInspectedAtAsc(orderId))
                .thenReturn(Collections.singletonList(batch));

        QaDefectReportResponse report = reportService.getQaDefectReport(filter, req);

        // Critical QA rule: 5 chickens with 2 defect reasons = 5 unique FCB chickens, NOT 10
        assertEquals(1, report.getTotalInspections());
        assertEquals(5, report.getTotalUniqueAffectedHeads());
        assertEquals(5, report.getTotalFcbHeads());
        assertEquals(2, report.getDefectFrequencies().size());
    }

    @Test
    @DisplayName("FCB/FCC allowance, condemnation & recovery, and monthly summary reports compute accurate metrics")
    void allowanceCondemnationAndMonthlyReports_success() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        ProductionReportFilter filter = new ProductionReportFilter();
        filter.setStartDate(startDate);
        filter.setEndDate(endDate);

        when(orderRepository.findByProductionDateBetweenOrderByProductionDateDesc(startDate, endDate))
                .thenReturn(Collections.singletonList(order));
        when(qaService.resolveDailyProcessedHeads(order)).thenReturn(11880);

        OrderQaSummaryResponse qaSummary = new OrderQaSummaryResponse();
        qaSummary.setDailyProcessedHeads(11880);
        qaSummary.setFcbAllowanceRate(new BigDecimal("0.040000"));
        qaSummary.setFcbAllowanceHeads(475);
        qaSummary.setTotalFcbHeads(500);
        qaSummary.setFcbRatePercent(4.21);
        qaSummary.setFcbExceeded(true);
        qaSummary.setFccAllowanceRate(new BigDecimal("0.010000"));
        qaSummary.setFccAllowanceHeads(119);
        qaSummary.setTotalFccHeads(50);
        qaSummary.setFccRatePercent(0.42);
        qaSummary.setFccExceeded(false);
        qaSummary.setTotalFccRecoveredWeightKg(new BigDecimal("40.000"));
        qaSummary.setTotalFccCondemnedWeightKg(new BigDecimal("10.000"));
        qaSummary.setTotalFullyCondemnedHeads(15);
        qaSummary.setTotalFullyCondemnedWeightKg(new BigDecimal("22.500"));
        when(qaService.getOrderQaSummary(orderId, req)).thenReturn(qaSummary);

        FcbFccAllowanceReportResponse allowance = reportService.getFcbFccAllowanceReport(filter, req);
        assertEquals(1, allowance.getFcbExceededOrdersCount());
        assertEquals(0, allowance.getFccExceededOrdersCount());
        assertEquals(25, allowance.getRows().get(0).getFcbVarianceHeads());

        ProductionQaInspection fccInsp = new ProductionQaInspection();
        fccInsp.setDisposition(QaProductDisposition.FCC);
        fccInsp.setRecoveryDetails(Arrays.asList(
                new ProductionFccRecoveryDetail("Breast", new BigDecimal("25.000"), null),
                new ProductionFccRecoveryDetail("Leg Quarter", new BigDecimal("15.000"), null)
        ));
        when(qaInspectionRepository.findByProductionOrderIdOrderByInspectedAtAsc(orderId))
                .thenReturn(Collections.singletonList(fccInsp));

        CondemnationRecoveryReportResponse cond = reportService.getCondemnationRecoveryReport(filter, req);
        assertEquals(80.0, cond.getOverallFccRecoveryRatePercent());
        assertEquals(new BigDecimal("32.500"), cond.getTotalCondemnedWasteWeightKg());
        assertEquals(2, cond.getRecoveredPartBreakdown().size());
        assertEquals("Breast", cond.getRecoveredPartBreakdown().get(0).getPartName());

        when(receiptRepository.findByProductionOrderIdOrderByArrivalTimeAsc(orderId)).thenReturn(Collections.emptyList());
        when(outputRepository.findByProductionOrderId(orderId)).thenReturn(Optional.empty());
        when(downtimeRepository.countByProductionOrderId(orderId)).thenReturn(2);
        when(downtimeRepository.sumDurationMinutesByProductionOrderId(orderId)).thenReturn(45);

        MonthlyProductionSummaryResponse monthly = reportService.getMonthlyProductionSummary(filter, req);
        assertEquals(1, monthly.getTotalMonths());
        assertEquals("2026-11", monthly.getRows().get(0).getMonth());
        assertEquals(11880, monthly.getTotalProcessedHeads());
        assertEquals(45, monthly.getTotalDowntimeMinutes());
    }
}
