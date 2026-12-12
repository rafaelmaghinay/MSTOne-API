package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.production.report.ProductionReportFilter;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.enums.QaProductDisposition;
import com.mstiniofoodplant.mstone.service.ProductionReportExcelService;
import com.mstiniofoodplant.mstone.service.ProductionReportService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.function.Supplier;

@RestController
@RequestMapping("/api/production/reports")
public class ProductionReportController {

    private static final MediaType XLSX_MEDIA_TYPE =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final ProductionReportService reportService;
    private final ProductionReportExcelService excelService;
    private boolean hourlyMonitoringEnabled = false;

    public ProductionReportController(
            ProductionReportService reportService,
            ProductionReportExcelService excelService) {
        this.reportService = reportService;
        this.excelService = excelService;
    }

    @Value("${app.features.hourly-monitoring.enabled:false}")
    public void setHourlyMonitoringEnabled(boolean hourlyMonitoringEnabled) {
        this.hourlyMonitoringEnabled = hourlyMonitoringEnabled;
    }

    /**
     * GET /api/production/reports/types - Lists all available production report definitions
     */
    @GetMapping("/types")
    public ResponseEntity<ApiResponse> getReportTypes() {
        List<Map<String, String>> types = new ArrayList<>();
        types.add(reportType("daily-production", "Daily Production Report", "Daily production volume, target achievement, yields, and disposition breakdown"));
        types.add(reportType("receiving", "Live Chicken Receiving Report", "Per-truck live chicken receipts, weights, and mortality counts"));
        types.add(reportType("doa-daa", "DOA / DAA Mortality Report", "DOA and DAA rates and allowance variances per truck and supplier/farm"));
        if (hourlyMonitoringEnabled) {
            types.add(reportType("hourly-production", "Hourly Production Report", "Hourly processing performance against rated capacity targets"));
        }
        types.add(reportType("downtime", "Downtime Report", "Downtime incidents and duration breakdown by category"));
        types.add(reportType("qa-defects", "QA Defect Report", "Defect frequency across master defect reasons and inspection log"));
        types.add(reportType("fcb-fcc-allowance", "FCB / FCC Allowance Report", "Daily FCB and FCC counts compared against plant allowances"));
        types.add(reportType("condemnation-recovery", "Condemnation & Recovery Report", "FCC recovered vs condemned weights, parts breakdown, and full condemnations"));
        types.add(reportType("monthly-summary", "Monthly Production Summary", "Month-over-month consolidated production, yield, QA, and downtime analytics"));
        return ResponseEntity.ok(new ApiResponse(true, "Production report types retrieved successfully", types));
    }

    // 1. Daily Production Report
    @GetMapping("/daily-production")
    public ResponseEntity<ApiResponse> getDailyProductionReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) ProductionOrderStatus status,
            HttpServletRequest httpRequest) {
        ProductionReportFilter filter = buildFilter(startDate, endDate, null, orderId, null, null, status, null);
        return executeJson("Daily production report generated successfully",
                () -> reportService.getDailyProductionReport(filter, httpRequest));
    }

    @GetMapping("/daily-production/export")
    public ResponseEntity<?> exportDailyProductionReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) ProductionOrderStatus status,
            HttpServletRequest httpRequest) {
        ProductionReportFilter filter = buildFilter(startDate, endDate, null, orderId, null, null, status, null);
        return executeExcel("daily_production_report", startDate, endDate,
                () -> excelService.exportDailyProductionReport(filter, httpRequest));
    }

    // 2. Live Chicken Receiving Report
    @GetMapping("/receiving")
    public ResponseEntity<ApiResponse> getReceivingReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String supplierName,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) ProductionOrderStatus status,
            HttpServletRequest httpRequest) {
        ProductionReportFilter filter = buildFilter(startDate, endDate, supplierName, orderId, null, null, status, null);
        return executeJson("Live chicken receiving report generated successfully",
                () -> reportService.getReceivingReport(filter, httpRequest));
    }

    @GetMapping("/receiving/export")
    public ResponseEntity<?> exportReceivingReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String supplierName,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) ProductionOrderStatus status,
            HttpServletRequest httpRequest) {
        ProductionReportFilter filter = buildFilter(startDate, endDate, supplierName, orderId, null, null, status, null);
        return executeExcel("live_chicken_receiving_report", startDate, endDate,
                () -> excelService.exportReceivingReport(filter, httpRequest));
    }

    // 3. DOA / DAA Mortality Report
    @GetMapping("/doa-daa")
    public ResponseEntity<ApiResponse> getDoaDaaReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String supplierName,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) ProductionOrderStatus status,
            HttpServletRequest httpRequest) {
        ProductionReportFilter filter = buildFilter(startDate, endDate, supplierName, orderId, null, null, status, null);
        return executeJson("DOA/DAA mortality report generated successfully",
                () -> reportService.getDoaDaaReport(filter, httpRequest));
    }

    @GetMapping("/doa-daa/export")
    public ResponseEntity<?> exportDoaDaaReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String supplierName,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) ProductionOrderStatus status,
            HttpServletRequest httpRequest) {
        ProductionReportFilter filter = buildFilter(startDate, endDate, supplierName, orderId, null, null, status, null);
        return executeExcel("doa_daa_mortality_report", startDate, endDate,
                () -> excelService.exportDoaDaaReport(filter, httpRequest));
    }

    // 4. Hourly Production Report
    @GetMapping("/hourly-production")
    public ResponseEntity<ApiResponse> getHourlyProductionReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) ProductionOrderStatus status,
            HttpServletRequest httpRequest) {
        if (!hourlyMonitoringEnabled) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(new ApiResponse(false, ProductionHourlyLogController.HOURLY_MONITORING_DISABLED_MESSAGE));
        }
        ProductionReportFilter filter = buildFilter(startDate, endDate, null, orderId, null, null, status, null);
        return executeJson("Hourly production report generated successfully",
                () -> reportService.getHourlyProductionReport(filter, httpRequest));
    }

    @GetMapping("/hourly-production/export")
    public ResponseEntity<?> exportHourlyProductionReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) ProductionOrderStatus status,
            HttpServletRequest httpRequest) {
        if (!hourlyMonitoringEnabled) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(new ApiResponse(false, ProductionHourlyLogController.HOURLY_MONITORING_DISABLED_MESSAGE));
        }
        ProductionReportFilter filter = buildFilter(startDate, endDate, null, orderId, null, null, status, null);
        return executeExcel("hourly_production_report", startDate, endDate,
                () -> excelService.exportHourlyProductionReport(filter, httpRequest));
    }

    // 5. Downtime Report
    @GetMapping("/downtime")
    public ResponseEntity<ApiResponse> getDowntimeReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) UUID downtimeCategoryId,
            @RequestParam(required = false) ProductionOrderStatus status,
            HttpServletRequest httpRequest) {
        ProductionReportFilter filter = buildFilter(startDate, endDate, null, orderId, null, null, status, downtimeCategoryId);
        return executeJson("Downtime report generated successfully",
                () -> reportService.getDowntimeReport(filter, httpRequest));
    }

    @GetMapping("/downtime/export")
    public ResponseEntity<?> exportDowntimeReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) UUID downtimeCategoryId,
            @RequestParam(required = false) ProductionOrderStatus status,
            HttpServletRequest httpRequest) {
        ProductionReportFilter filter = buildFilter(startDate, endDate, null, orderId, null, null, status, downtimeCategoryId);
        return executeExcel("downtime_report", startDate, endDate,
                () -> excelService.exportDowntimeReport(filter, httpRequest));
    }

    // 6. QA Defect Report
    @GetMapping("/qa-defects")
    public ResponseEntity<ApiResponse> getQaDefectReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) UUID defectReasonId,
            @RequestParam(required = false) QaProductDisposition disposition,
            @RequestParam(required = false) ProductionOrderStatus status,
            HttpServletRequest httpRequest) {
        ProductionReportFilter filter = buildFilter(startDate, endDate, null, orderId, defectReasonId, disposition, status, null);
        return executeJson("QA defect report generated successfully",
                () -> reportService.getQaDefectReport(filter, httpRequest));
    }

    @GetMapping("/qa-defects/export")
    public ResponseEntity<?> exportQaDefectReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) UUID defectReasonId,
            @RequestParam(required = false) QaProductDisposition disposition,
            @RequestParam(required = false) ProductionOrderStatus status,
            HttpServletRequest httpRequest) {
        ProductionReportFilter filter = buildFilter(startDate, endDate, null, orderId, defectReasonId, disposition, status, null);
        return executeExcel("qa_defect_report", startDate, endDate,
                () -> excelService.exportQaDefectReport(filter, httpRequest));
    }

    // 7. FCB / FCC Allowance Report
    @GetMapping("/fcb-fcc-allowance")
    public ResponseEntity<ApiResponse> getFcbFccAllowanceReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) QaProductDisposition disposition,
            @RequestParam(required = false) ProductionOrderStatus status,
            HttpServletRequest httpRequest) {
        ProductionReportFilter filter = buildFilter(startDate, endDate, null, orderId, null, disposition, status, null);
        return executeJson("FCB/FCC allowance report generated successfully",
                () -> reportService.getFcbFccAllowanceReport(filter, httpRequest));
    }

    @GetMapping("/fcb-fcc-allowance/export")
    public ResponseEntity<?> exportFcbFccAllowanceReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) QaProductDisposition disposition,
            @RequestParam(required = false) ProductionOrderStatus status,
            HttpServletRequest httpRequest) {
        ProductionReportFilter filter = buildFilter(startDate, endDate, null, orderId, null, disposition, status, null);
        return executeExcel("fcb_fcc_allowance_report", startDate, endDate,
                () -> excelService.exportFcbFccAllowanceReport(filter, httpRequest));
    }

    // 8. Condemnation and Recovery Report
    @GetMapping("/condemnation-recovery")
    public ResponseEntity<ApiResponse> getCondemnationRecoveryReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) ProductionOrderStatus status,
            HttpServletRequest httpRequest) {
        ProductionReportFilter filter = buildFilter(startDate, endDate, null, orderId, null, null, status, null);
        return executeJson("Condemnation and recovery report generated successfully",
                () -> reportService.getCondemnationRecoveryReport(filter, httpRequest));
    }

    @GetMapping("/condemnation-recovery/export")
    public ResponseEntity<?> exportCondemnationRecoveryReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) ProductionOrderStatus status,
            HttpServletRequest httpRequest) {
        ProductionReportFilter filter = buildFilter(startDate, endDate, null, orderId, null, null, status, null);
        return executeExcel("condemnation_recovery_report", startDate, endDate,
                () -> excelService.exportCondemnationRecoveryReport(filter, httpRequest));
    }

    // 9. Monthly Production Summary Report
    @GetMapping("/monthly-summary")
    public ResponseEntity<ApiResponse> getMonthlyProductionSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) ProductionOrderStatus status,
            HttpServletRequest httpRequest) {
        ProductionReportFilter filter = buildFilter(startDate, endDate, null, null, null, null, status, null);
        return executeJson("Monthly production summary generated successfully",
                () -> reportService.getMonthlyProductionSummary(filter, httpRequest));
    }

    @GetMapping("/monthly-summary/export")
    public ResponseEntity<?> exportMonthlyProductionSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) ProductionOrderStatus status,
            HttpServletRequest httpRequest) {
        ProductionReportFilter filter = buildFilter(startDate, endDate, null, null, null, null, status, null);
        return executeExcel("monthly_production_summary", startDate, endDate,
                () -> excelService.exportMonthlyProductionSummary(filter, httpRequest));
    }

    private ProductionReportFilter buildFilter(
            LocalDate startDate,
            LocalDate endDate,
            String supplierName,
            UUID orderId,
            UUID defectReasonId,
            QaProductDisposition disposition,
            ProductionOrderStatus status,
            UUID downtimeCategoryId) {
        ProductionReportFilter f = new ProductionReportFilter();
        f.setStartDate(startDate);
        f.setEndDate(endDate);
        f.setSupplierName(supplierName);
        f.setOrderId(orderId);
        f.setDefectReasonId(defectReasonId);
        f.setDisposition(disposition);
        f.setStatus(status);
        f.setDowntimeCategoryId(downtimeCategoryId);
        return f;
    }

    private ResponseEntity<ApiResponse> executeJson(String successMessage, Supplier<Object> supplier) {
        try {
            return ResponseEntity.ok(new ApiResponse(true, successMessage, supplier.get()));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to generate report: " + e.getMessage()));
        }
    }

    private ResponseEntity<?> executeExcel(String baseFilename, LocalDate startDate, LocalDate endDate, Supplier<byte[]> supplier) {
        try {
            byte[] bytes = supplier.get();
            LocalDate effEnd = endDate != null ? endDate : LocalDate.now();
            LocalDate effStart = startDate != null ? startDate : effEnd.minusDays(29);
            String filename = baseFilename + "_" + effStart + "_to_" + effEnd + ".xlsx";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(XLSX_MEDIA_TYPE);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(bytes.length);

            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Failed to export Excel report: " + e.getMessage()));
        }
    }

    private Map<String, String> reportType(String slug, String name, String description) {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("slug", slug);
        map.put("name", name);
        map.put("description", description);
        map.put("dataEndpoint", "/api/production/reports/" + slug);
        map.put("exportEndpoint", "/api/production/reports/" + slug + "/export");
        return map;
    }
}
