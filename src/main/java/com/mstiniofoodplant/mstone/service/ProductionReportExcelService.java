package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.DowntimeCategorySummaryDto;
import com.mstiniofoodplant.mstone.dto.production.QaDefectFrequencyDto;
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
import com.mstiniofoodplant.mstone.util.ExcelExportUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductionReportExcelService {

    private static final DateTimeFormatter GENERATED_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final ProductionReportService reportService;

    public ProductionReportExcelService(ProductionReportService reportService) {
        this.reportService = reportService;
    }

    public byte[] exportDailyProductionReport(ProductionReportFilter filter, HttpServletRequest httpRequest) {
        DailyProductionReportResponse report = reportService.getDailyProductionReport(filter, httpRequest);
        Map<String, String> meta = baseMetadata(report.getStartDate(), report.getEndDate(), filter);
        meta.put("Total Orders", String.valueOf(report.getTotalOrders()));
        meta.put("Overall Target Achievement (%)", report.getOverallTargetAchievementRate() + "%");
        meta.put("Overall Dressing Yield (%)", report.getOverallDressingYieldPercent() + "%");
        meta.put("Overall Saleable Yield (%)", report.getOverallSaleableProductYieldPercent() + "%");

        List<String> headers = Arrays.asList(
                "Order Number", "Production Date", "Line", "Status", "Line Leader", "Supervisor",
                "Target Heads", "Processed Heads", "Achievement (%)", "Live Weight (kg)", "Dressed Weight (kg)",
                "Dressing Yield (%)", "Saleable Yield (%)", "Regular Heads", "FCB Heads", "FCC Heads",
                "Condemned Heads", "Downtime (min)", "Reconciled"
        );

        List<List<Object>> rows = new ArrayList<>();
        for (DailyProductionReportResponse.DailyProductionRow r : report.getRows()) {
            rows.add(Arrays.asList(
                    r.getOrderNumber(), r.getProductionDate(), r.getProductionLine(),
                    r.getStatus() != null ? r.getStatus().name() : "",
                    r.getLineLeaderName(), r.getSupervisorName(),
                    r.getTargetHeads(), r.getProcessedHeads(), r.getTargetAchievementRate(),
                    r.getLiveWeightProcessedKg(), r.getDressedWeightKg(),
                    r.getDressingYieldPercent(), r.getSaleableProductYieldPercent(),
                    r.getRegularWholeHeads(), r.getFcbHeads(), r.getFccHeads(),
                    r.getFullyCondemnedHeads(), r.getDowntimeMinutes(), r.isReconciled()
            ));
        }

        List<Object> totalRow = Arrays.asList(
                "TOTAL / OVERALL", "", "", "", "", "",
                report.getTotalTargetHeads(), report.getTotalProcessedHeads(), report.getOverallTargetAchievementRate(),
                report.getTotalLiveWeightProcessedKg(), report.getTotalDressedWeightKg(),
                report.getOverallDressingYieldPercent(), report.getOverallSaleableProductYieldPercent(),
                report.getTotalRegularWholeHeads(), report.getTotalFcbHeads(), report.getTotalFccHeads(),
                report.getTotalFullyCondemnedHeads(), report.getTotalDowntimeMinutes(), ""
        );

        return ExcelExportUtil.buildWorkbook(Collections.singletonList(
                new ExcelExportUtil.SheetDefinition("Daily Production", "Daily Production Report", meta, headers, rows, totalRow)
        ));
    }

    public byte[] exportReceivingReport(ProductionReportFilter filter, HttpServletRequest httpRequest) {
        ReceivingReportResponse report = reportService.getReceivingReport(filter, httpRequest);
        Map<String, String> meta = baseMetadata(report.getStartDate(), report.getEndDate(), filter);
        meta.put("Total Trucks", String.valueOf(report.getTotalTrucks()));
        meta.put("Overall DOA Rate (%)", report.getOverallDoaRatePercent() + "%");
        meta.put("Overall DAA Rate (%)", report.getOverallDaaRatePercent() + "%");

        List<String> headers = Arrays.asList(
                "Receiving No.", "Order No.", "Production Date", "Status", "Trip No.", "Supplier",
                "Farm Origin", "Broiler Address", "Plate No.", "Heads Withdrawn from Broiler", "Birds / Coop",
                "Feeds Withdrawal Time", "BAVI Departure Time", "Farm Arrival Time",
                "Loading Start Time", "Loading End Time", "Farm Departure Time", "BAVI Arrival Time",
                "Weighing Time", "Hanging Time", "No. of Harvesters",
                "Arrival Time", "Delivered Heads", "Actual DOA", "DOA Weight (kg)", "DOA Allowance", "DOA Exceeded",
                "Accepted Heads", "Actual DAA", "DAA Weight (kg)", "DAA Allowance", "DAA Exceeded",
                "Small/Unhanged Heads", "Small/Unhanged Weight (kg)", "Available Heads",
                "Net Live Weight (kg)", "Avg Weight (kg)", "Received By"
        );

        List<List<Object>> rows = new ArrayList<>();
        for (ReceivingReportResponse.ReceivingRow r : report.getRows()) {
            rows.add(Arrays.asList(
                    r.getReceivingNumber(), r.getOrderNumber(), r.getProductionDate(),
                    r.getOrderStatus() != null ? r.getOrderStatus().name() : "",
                    r.getTripNumber(), r.getSupplierName(), r.getFarmOrigin(), r.getBroilerAddress(),
                    r.getPlateNumber(), r.getHeadsWithdrawnFromBroiler(), r.getBirdsPerCoop(),
                    r.getFeedsWithdrawalTime(), r.getBaviDepartureTime(), r.getFarmArrivalTime(),
                    r.getLoadingStartTime(), r.getLoadingEndTime(), r.getFarmDepartureTime(),
                    r.getBaviArrivalTime(), r.getWeighingTime(), r.getHangingTime(), r.getNumberOfHarvesters(),
                    r.getArrivalTime(),
                    r.getDeliveredHeads(), r.getActualDoa(), r.getDoaWeightKg(), r.getDoaAllowanceHeads(), r.isDoaExceeded(),
                    r.getAcceptedHeads(), r.getActualDaa(), r.getDaaWeightKg(), r.getDaaAllowanceHeads(), r.isDaaExceeded(),
                    r.getSmallUnhangedHeads(), r.getSmallUnhangedWeightKg(),
                    r.getAvailableHeads(), r.getNetLiveWeightKg(), r.getAverageLiveWeightKg(), r.getReceivedByName()
            ));
        }

        List<Object> totalRow = Arrays.asList(
                "TOTAL", "", "", "", "", "", "", "", "", "", "",
                "", "", "", "", "", "", "", "", "", "", "",
                report.getTotalDeliveredHeads(), report.getTotalActualDoa(), report.getTotalDoaWeightKg(), "", "",
                report.getTotalAcceptedHeads(), report.getTotalActualDaa(), report.getTotalDaaWeightKg(), "", "",
                report.getTotalSmallUnhangedHeads(), report.getTotalSmallUnhangedWeightKg(),
                report.getTotalAvailableHeads(), report.getTotalNetLiveWeightKg(), report.getAverageLiveWeightKg(), ""
        );

        return ExcelExportUtil.buildWorkbook(Collections.singletonList(
                new ExcelExportUtil.SheetDefinition("Live Chicken Receiving", "Live Chicken Receiving Report", meta, headers, rows, totalRow)
        ));
    }

    public byte[] exportDoaDaaReport(ProductionReportFilter filter, HttpServletRequest httpRequest) {
        DoaDaaReportResponse report = reportService.getDoaDaaReport(filter, httpRequest);
        Map<String, String> meta = baseMetadata(report.getStartDate(), report.getEndDate(), filter);
        meta.put("Total Trucks", String.valueOf(report.getTotalTrucks()));
        meta.put("Overall DOA Rate (%)", report.getOverallDoaRatePercent() + "%");
        meta.put("Overall DAA Rate (%)", report.getOverallDaaRatePercent() + "%");

        // Sheet 1: Supplier Summary
        List<String> supHeaders = Arrays.asList(
                "Supplier", "Trucks", "Delivered Heads", "Actual DOA", "DOA Allowance", "DOA Rate (%)",
                "DOA Exceeded Trucks", "Accepted Heads", "Actual DAA", "DAA Allowance", "DAA Rate (%)", "DAA Exceeded Trucks"
        );
        List<List<Object>> supRows = new ArrayList<>();
        for (DoaDaaReportResponse.SupplierMortalitySummary s : report.getSupplierSummaries()) {
            supRows.add(Arrays.asList(
                    s.getSupplierName(), s.getTruckCount(), s.getTotalDeliveredHeads(),
                    s.getTotalActualDoa(), s.getTotalDoaAllowanceHeads(), s.getDoaRatePercent(),
                    s.getDoaExceededTrucks(), s.getTotalAcceptedHeads(),
                    s.getTotalActualDaa(), s.getTotalDaaAllowanceHeads(), s.getDaaRatePercent(), s.getDaaExceededTrucks()
            ));
        }
        List<Object> supTotal = Arrays.asList(
                "TOTAL", report.getTotalTrucks(), report.getTotalDeliveredHeads(),
                report.getTotalActualDoa(), report.getTotalDoaAllowanceHeads(), report.getOverallDoaRatePercent(),
                report.getDoaExceededTrucksCount(), report.getTotalAcceptedHeads(),
                report.getTotalActualDaa(), report.getTotalDaaAllowanceHeads(), report.getOverallDaaRatePercent(),
                report.getDaaExceededTrucksCount()
        );

        // Sheet 2: Per-Truck Details
        List<String> truckHeaders = Arrays.asList(
                "Receiving No.", "Order No.", "Date", "Supplier", "Farm Origin", "Plate No.",
                "Delivered", "DOA Allowance", "Actual DOA", "DOA Variance", "DOA Rate (%)", "DOA Exceeded",
                "Accepted", "DAA Allowance", "Actual DAA", "DAA Variance", "DAA Rate (%)", "DAA Exceeded", "Available"
        );
        List<List<Object>> truckRows = new ArrayList<>();
        for (DoaDaaReportResponse.TruckMortalityRow t : report.getTruckRows()) {
            truckRows.add(Arrays.asList(
                    t.getReceivingNumber(), t.getOrderNumber(), t.getProductionDate(),
                    t.getSupplierName(), t.getFarmOrigin(), t.getPlateNumber(),
                    t.getDeliveredHeads(), t.getDoaAllowanceHeads(), t.getActualDoa(), t.getDoaVariance(),
                    t.getDoaRatePercent(), t.isDoaExceeded(),
                    t.getAcceptedHeads(), t.getDaaAllowanceHeads(), t.getActualDaa(), t.getDaaVariance(),
                    t.getDaaRatePercent(), t.isDaaExceeded(), t.getAvailableHeads()
            ));
        }

        return ExcelExportUtil.buildWorkbook(Arrays.asList(
                new ExcelExportUtil.SheetDefinition("Supplier DOA-DAA Summary", "DOA / DAA Mortality Report — By Supplier", meta, supHeaders, supRows, supTotal),
                new ExcelExportUtil.SheetDefinition("Truck DOA-DAA Details", "DOA / DAA Mortality Report — Per Truck", meta, truckHeaders, truckRows, null)
        ));
    }

    public byte[] exportHourlyProductionReport(ProductionReportFilter filter, HttpServletRequest httpRequest) {
        HourlyProductionReportResponse report = reportService.getHourlyProductionReport(filter, httpRequest);
        Map<String, String> meta = baseMetadata(report.getStartDate(), report.getEndDate(), filter);
        meta.put("Total Logs", String.valueOf(report.getTotalLogs()));
        meta.put("Avg Heads / Operating Hour", String.valueOf(report.getAverageHeadsPerOperatingHour()));

        List<String> headers = Arrays.asList(
                "Order No.", "Production Date", "Order Status", "Time Slot", "Start Time", "End Time",
                "Target Heads", "Actual Heads", "Variance", "Achievement (%)", "Slot Status", "Recorded By", "Remarks"
        );
        List<List<Object>> rows = new ArrayList<>();
        for (HourlyProductionReportResponse.HourlyRow r : report.getRows()) {
            rows.add(Arrays.asList(
                    r.getOrderNumber(), r.getProductionDate(),
                    r.getOrderStatus() != null ? r.getOrderStatus().name() : "",
                    r.getTimeSlotLabel(), r.getStartTime(), r.getEndTime(),
                    r.getTargetHeads(), r.getActualHeads(), r.getVarianceHeads(),
                    r.getAchievementRatePercent(), r.getLogStatus() != null ? r.getLogStatus().name() : "",
                    r.getRecordedByName(), r.getRemarks()
            ));
        }
        List<Object> totalRow = Arrays.asList(
                "TOTAL", "", "", "", "", "",
                report.getTotalTargetHeads(), report.getTotalActualHeads(), report.getTotalVarianceHeads(),
                report.getOverallAchievementRate(), "", "", ""
        );

        return ExcelExportUtil.buildWorkbook(Collections.singletonList(
                new ExcelExportUtil.SheetDefinition("Hourly Production", "Hourly Production Report", meta, headers, rows, totalRow)
        ));
    }

    public byte[] exportDowntimeReport(ProductionReportFilter filter, HttpServletRequest httpRequest) {
        DowntimeReportResponse report = reportService.getDowntimeReport(filter, httpRequest);
        Map<String, String> meta = baseMetadata(report.getStartDate(), report.getEndDate(), filter);
        meta.put("Total Incidents", String.valueOf(report.getTotalIncidents()));
        meta.put("Total Downtime", report.getTotalDowntimeFormatted() + " (" + report.getTotalDowntimeMinutes() + " min)");

        // Sheet 1: Category Breakdown
        List<String> catHeaders = Arrays.asList("Category Code", "Category Name", "Incidents", "Total Minutes", "% of Total Downtime");
        List<List<Object>> catRows = new ArrayList<>();
        for (DowntimeCategorySummaryDto c : report.getCategoryBreakdown()) {
            catRows.add(Arrays.asList(
                    c.getCategoryCode(), c.getCategoryName(), c.getIncidentCount(),
                    c.getTotalMinutes(), c.getPercentageOfTotalDowntime()
            ));
        }
        List<Object> catTotal = Arrays.asList("TOTAL", "", report.getTotalIncidents(), report.getTotalDowntimeMinutes(), 100.00);

        // Sheet 2: Incident Details
        List<String> eventHeaders = Arrays.asList(
                "Event No.", "Order No.", "Production Date", "Category", "Start Time", "End Time",
                "Duration (min)", "Equipment Affected", "Description", "Action Taken", "Recorded By"
        );
        List<List<Object>> eventRows = new ArrayList<>();
        for (DowntimeReportResponse.DowntimeRow r : report.getRows()) {
            eventRows.add(Arrays.asList(
                    r.getEventNumber(), r.getOrderNumber(), r.getProductionDate(), r.getCategoryName(),
                    r.getStartTime(), r.getEndTime(), r.getDurationMinutes(),
                    r.getEquipmentAffected(), r.getDescription(), r.getActionTaken(), r.getRecordedByName()
            ));
        }

        return ExcelExportUtil.buildWorkbook(Arrays.asList(
                new ExcelExportUtil.SheetDefinition("Downtime by Category", "Downtime Report — By Category", meta, catHeaders, catRows, catTotal),
                new ExcelExportUtil.SheetDefinition("Downtime Incidents", "Downtime Report — Incident Log", meta, eventHeaders, eventRows, null)
        ));
    }

    public byte[] exportQaDefectReport(ProductionReportFilter filter, HttpServletRequest httpRequest) {
        QaDefectReportResponse report = reportService.getQaDefectReport(filter, httpRequest);
        Map<String, String> meta = baseMetadata(report.getStartDate(), report.getEndDate(), filter);
        meta.put("Total Inspections", String.valueOf(report.getTotalInspections()));
        meta.put("Total Unique Affected Heads", String.valueOf(report.getTotalUniqueAffectedHeads()));
        meta.put("FCB / FCC / Condemned Heads", report.getTotalFcbHeads() + " / " + report.getTotalFccHeads() + " / " + report.getTotalFullyCondemnedHeads());

        // Sheet 1: Defect Frequencies
        List<String> freqHeaders = Arrays.asList("Defect Code", "Defect Reason", "Inspection Batches", "Affected Heads Occurrences");
        List<List<Object>> freqRows = new ArrayList<>();
        for (QaDefectFrequencyDto f : report.getDefectFrequencies()) {
            freqRows.add(Arrays.asList(f.getReasonCode(), f.getReasonName(), f.getOccurrenceBatches(), f.getAffectedHeadsTotal()));
        }

        // Sheet 2: Inspection Details
        List<String> detailHeaders = Arrays.asList(
                "Inspection No.", "Order No.", "Production Date", "Disposition", "Affected Heads",
                "Conveyor Speed", "Scalder Temp (°C)", "Stunner Voltage (V)",
                "Defect Codes", "Defect Reasons", "Inspected By", "Inspected At", "Remarks"
        );
        List<List<Object>> detailRows = new ArrayList<>();
        for (QaDefectReportResponse.QaDefectDetailRow r : report.getInspectionRows()) {
            detailRows.add(Arrays.asList(
                    r.getInspectionNumber(), r.getOrderNumber(), r.getProductionDate(),
                    r.getDisposition() != null ? r.getDisposition().name() : "",
                    r.getAffectedHeads(),
                    r.getConveyorSpeed(),
                    r.getScalderTemperature(),
                    r.getStunnerVoltage(),
                    String.join(", ", r.getDefectReasonCodes()),
                    String.join(", ", r.getDefectReasonNames()),
                    r.getInspectedByName(), r.getInspectedAt(), r.getRemarks()
            ));
        }
        List<Object> detailTotal = Arrays.asList(
                "TOTAL UNIQUE AFFECTED", "", "", "", report.getTotalUniqueAffectedHeads(), "", "", "", "", "", "", "", ""
        );

        return ExcelExportUtil.buildWorkbook(Arrays.asList(
                new ExcelExportUtil.SheetDefinition("Defect Frequency", "QA Defect Report — Frequency Breakdown", meta, freqHeaders, freqRows, null),
                new ExcelExportUtil.SheetDefinition("Inspection Records", "QA Defect Report — Inspection Log", meta, detailHeaders, detailRows, detailTotal)
        ));
    }

    public byte[] exportFcbFccAllowanceReport(ProductionReportFilter filter, HttpServletRequest httpRequest) {
        FcbFccAllowanceReportResponse report = reportService.getFcbFccAllowanceReport(filter, httpRequest);
        Map<String, String> meta = baseMetadata(report.getStartDate(), report.getEndDate(), filter);
        meta.put("Total Orders", String.valueOf(report.getTotalOrders()));
        meta.put("FCB Exceeded Orders", String.valueOf(report.getFcbExceededOrdersCount()));
        meta.put("FCC Exceeded Orders", String.valueOf(report.getFccExceededOrdersCount()));

        List<String> headers = Arrays.asList(
                "Order No.", "Production Date", "Status", "Processed Heads",
                "FCB Allowance", "Actual FCB", "FCB Variance", "FCB Rate (%)", "FCB Exceeded",
                "FCC Allowance", "Actual FCC", "FCC Variance", "FCC Rate (%)", "FCC Exceeded"
        );
        List<List<Object>> rows = new ArrayList<>();
        for (FcbFccAllowanceReportResponse.AllowanceRow r : report.getRows()) {
            rows.add(Arrays.asList(
                    r.getOrderNumber(), r.getProductionDate(),
                    r.getStatus() != null ? r.getStatus().name() : "",
                    r.getProcessedHeads(),
                    r.getFcbAllowanceHeads(), r.getActualFcbHeads(), r.getFcbVarianceHeads(), r.getFcbRatePercent(), r.isFcbExceeded(),
                    r.getFccAllowanceHeads(), r.getActualFccHeads(), r.getFccVarianceHeads(), r.getFccRatePercent(), r.isFccExceeded()
            ));
        }
        List<Object> totalRow = Arrays.asList(
                "TOTAL / OVERALL", "", "", report.getTotalProcessedHeads(),
                report.getTotalFcbAllowanceHeads(), report.getTotalFcbHeads(),
                report.getTotalFcbHeads() - report.getTotalFcbAllowanceHeads(),
                report.getOverallFcbRatePercent(), report.getFcbExceededOrdersCount() + " exceeded",
                report.getTotalFccAllowanceHeads(), report.getTotalFccHeads(),
                report.getTotalFccHeads() - report.getTotalFccAllowanceHeads(),
                report.getOverallFccRatePercent(), report.getFccExceededOrdersCount() + " exceeded"
        );

        return ExcelExportUtil.buildWorkbook(Collections.singletonList(
                new ExcelExportUtil.SheetDefinition("FCB-FCC Allowances", "FCB / FCC Allowance Report", meta, headers, rows, totalRow)
        ));
    }

    public byte[] exportCondemnationRecoveryReport(ProductionReportFilter filter, HttpServletRequest httpRequest) {
        CondemnationRecoveryReportResponse report = reportService.getCondemnationRecoveryReport(filter, httpRequest);
        Map<String, String> meta = baseMetadata(report.getStartDate(), report.getEndDate(), filter);
        meta.put("Overall FCC Recovery Rate (%)", report.getOverallFccRecoveryRatePercent() + "%");
        meta.put("Overall Condemnation Rate (%)", report.getOverallCondemnationRatePercent() + "%");
        meta.put("Total Waste Weight (kg)", String.valueOf(report.getTotalCondemnedWasteWeightKg()));

        // Sheet 1: Per-Order Condemnation & Recovery
        List<String> headers = Arrays.asList(
                "Order No.", "Production Date", "Status", "Processed Heads",
                "FCC Heads", "FCC Recovered (kg)", "FCC Condemned (kg)", "FCC Recovery (%)",
                "Fully Condemned Heads", "Fully Condemned (kg)", "Condemnation (%)", "Total Waste (kg)"
        );
        List<List<Object>> rows = new ArrayList<>();
        for (CondemnationRecoveryReportResponse.CondemnationRecoveryRow r : report.getRows()) {
            rows.add(Arrays.asList(
                    r.getOrderNumber(), r.getProductionDate(),
                    r.getStatus() != null ? r.getStatus().name() : "",
                    r.getProcessedHeads(), r.getFccHeads(),
                    r.getFccRecoveredWeightKg(), r.getFccCondemnedWeightKg(), r.getFccRecoveryRatePercent(),
                    r.getFullyCondemnedHeads(), r.getFullyCondemnedWeightKg(),
                    r.getCondemnationRatePercent(), r.getTotalWasteWeightKg()
            ));
        }
        List<Object> totalRow = Arrays.asList(
                "TOTAL / OVERALL", "", "", report.getTotalProcessedHeads(), report.getTotalFccHeads(),
                report.getTotalFccRecoveredWeightKg(), report.getTotalFccCondemnedWeightKg(), report.getOverallFccRecoveryRatePercent(),
                report.getTotalFullyCondemnedHeads(), report.getTotalFullyCondemnedWeightKg(),
                report.getOverallCondemnationRatePercent(), report.getTotalCondemnedWasteWeightKg()
        );

        // Sheet 2: Recovered Parts Breakdown
        List<String> partHeaders = Arrays.asList("Recovered Part", "Total Weight (kg)", "% of Recovered Parts");
        List<List<Object>> partRows = new ArrayList<>();
        for (CondemnationRecoveryReportResponse.RecoveredPartSummary p : report.getRecoveredPartBreakdown()) {
            partRows.add(Arrays.asList(p.getPartName(), p.getTotalWeightKg(), p.getPercentageOfRecoveredWeight()));
        }

        return ExcelExportUtil.buildWorkbook(Arrays.asList(
                new ExcelExportUtil.SheetDefinition("Condemnation & Recovery", "Condemnation and Recovery Report", meta, headers, rows, totalRow),
                new ExcelExportUtil.SheetDefinition("Recovered Parts", "FCC Recovered Parts Breakdown", meta, partHeaders, partRows, null)
        ));
    }

    public byte[] exportMonthlyProductionSummary(ProductionReportFilter filter, HttpServletRequest httpRequest) {
        MonthlyProductionSummaryResponse report = reportService.getMonthlyProductionSummary(filter, httpRequest);
        Map<String, String> meta = baseMetadata(report.getStartDate(), report.getEndDate(), filter);
        meta.put("Total Months", String.valueOf(report.getTotalMonths()));
        meta.put("Total Production Days", String.valueOf(report.getTotalProductionDays()));

        List<String> headers = Arrays.asList(
                "Month", "Prod. Days", "Orders", "Validated/Closed", "Target Heads", "Processed Heads",
                "Achievement (%)", "Delivered Heads", "DOA", "DOA (%)", "DAA", "DAA (%)",
                "Live Wt (kg)", "Dressed Wt (kg)", "Dressing Yield (%)", "Saleable Yield (%)",
                "Regular Heads", "FCB", "FCB (%)", "FCC", "FCC (%)", "Condemned", "Condemned (%)",
                "Downtime Incidents", "Downtime (min)"
        );
        List<List<Object>> rows = new ArrayList<>();
        for (MonthlyProductionSummaryResponse.MonthlyRow r : report.getRows()) {
            rows.add(Arrays.asList(
                    r.getMonth(), r.getProductionDays(), r.getTotalOrders(), r.getValidatedOrClosedOrders(),
                    r.getTargetHeads(), r.getProcessedHeads(), r.getTargetAchievementRate(),
                    r.getDeliveredHeads(), r.getDoaHeads(), r.getDoaRatePercent(),
                    r.getDaaHeads(), r.getDaaRatePercent(),
                    r.getLiveWeightProcessedKg(), r.getDressedWeightKg(),
                    r.getDressingYieldPercent(), r.getSaleableProductYieldPercent(),
                    r.getRegularWholeHeads(), r.getFcbHeads(), r.getFcbRatePercent(),
                    r.getFccHeads(), r.getFccRatePercent(),
                    r.getFullyCondemnedHeads(), r.getCondemnationRatePercent(),
                    r.getDowntimeIncidents(), r.getDowntimeMinutes()
            ));
        }
        List<Object> totalRow = Arrays.asList(
                "TOTAL / OVERALL", report.getTotalProductionDays(), report.getTotalOrders(), "",
                report.getTotalTargetHeads(), report.getTotalProcessedHeads(), report.getOverallTargetAchievementRate(),
                "", "", "", "", "",
                report.getTotalLiveWeightProcessedKg(), report.getTotalDressedWeightKg(),
                report.getOverallDressingYieldPercent(), report.getOverallSaleableProductYieldPercent(),
                "", "", "", "", "", "", "",
                "", report.getTotalDowntimeMinutes()
        );

        return ExcelExportUtil.buildWorkbook(Collections.singletonList(
                new ExcelExportUtil.SheetDefinition("Monthly Summary", "Monthly Production Summary Report", meta, headers, rows, totalRow)
        ));
    }

    private Map<String, String> baseMetadata(LocalDate start, LocalDate end, ProductionReportFilter filter) {
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put("Generated At", LocalDateTime.now().format(GENERATED_FMT));
        meta.put("Date Range", (start != null ? start : "N/A") + " to " + (end != null ? end : "N/A"));
        if (filter != null) {
            if (filter.getStatus() != null) meta.put("Status Filter", filter.getStatus().name());
            if (filter.getSupplierName() != null && !filter.getSupplierName().trim().isEmpty()) {
                meta.put("Supplier / Farm Filter", filter.getSupplierName().trim());
            }
            if (filter.getOrderId() != null) meta.put("Order Filter", filter.getOrderId().toString());
            if (filter.getDisposition() != null) meta.put("Disposition Filter", filter.getDisposition().name());
            if (filter.getDefectReasonId() != null) meta.put("Defect Reason Filter", filter.getDefectReasonId().toString());
        }
        return meta;
    }
}
