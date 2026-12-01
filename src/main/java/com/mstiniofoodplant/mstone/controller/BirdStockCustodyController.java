package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockAdjustmentDecisionRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockAdjustmentRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockCountRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockCountUpdateRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockLocationDto;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockProductDto;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockReceiptConfirmRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockReceiptRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockReleaseRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockTransferRequest;
import com.mstiniofoodplant.mstone.dto.custody.FcaAllocationCreateRequest;
import com.mstiniofoodplant.mstone.dto.custody.MarinationBatchCreateRequest;
import com.mstiniofoodplant.mstone.dto.custody.MarinationBatchReleaseRequest;
import com.mstiniofoodplant.mstone.dto.custody.MarinationMonitoringCheckRequest;
import com.mstiniofoodplant.mstone.dto.custody.ProductionHandoverInitiateRequest;
import com.mstiniofoodplant.mstone.enums.BirdStockAdjustmentStatus;
import com.mstiniofoodplant.mstone.enums.BirdStockCategory;
import com.mstiniofoodplant.mstone.enums.BirdStockCountStatus;
import com.mstiniofoodplant.mstone.enums.BirdStockLocationType;
import com.mstiniofoodplant.mstone.enums.BirdStockMovementType;
import com.mstiniofoodplant.mstone.enums.BirdStockReceiptStatus;
import com.mstiniofoodplant.mstone.enums.BirdStockReceiptType;
import com.mstiniofoodplant.mstone.enums.BirdStockReleaseType;
import com.mstiniofoodplant.mstone.enums.FcaDestination;
import com.mstiniofoodplant.mstone.enums.MarinationBatchStatus;
import com.mstiniofoodplant.mstone.enums.MarinationMethod;
import com.mstiniofoodplant.mstone.service.BirdStockCustodyReportService;
import com.mstiniofoodplant.mstone.service.BirdStockCustodyService;
import com.mstiniofoodplant.mstone.service.FcaMarinationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.function.Supplier;

@RestController
@RequestMapping("/api/bird-custody")
public class BirdStockCustodyController {

    private static final MediaType XLSX_MEDIA_TYPE =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final BirdStockCustodyService custodyService;
    private final BirdStockCustodyReportService reportService;
    private final FcaMarinationService fcaMarinationService;

    public BirdStockCustodyController(
            BirdStockCustodyService custodyService,
            BirdStockCustodyReportService reportService,
            FcaMarinationService fcaMarinationService) {
        this.custodyService = custodyService;
        this.reportService = reportService;
        this.fcaMarinationService = fcaMarinationService;
    }

    // =========================================================================
    // 1. DASHBOARD
    // =========================================================================

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse> getDashboard(HttpServletRequest request) {
        return exec(HttpStatus.OK, "Bird stock custody dashboard retrieved successfully",
                () -> reportService.getDashboard(request));
    }

    // =========================================================================
    // 2. MASTER DATA: PRODUCTS & LOCATIONS
    // =========================================================================

    @GetMapping("/products")
    public ResponseEntity<ApiResponse> getProducts(
            @RequestParam(required = false) BirdStockCategory category,
            @RequestParam(required = false) Boolean activeOnly,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Bird stock products retrieved successfully",
                () -> custodyService.getProducts(category, activeOnly, request));
    }

    @PostMapping("/products")
    public ResponseEntity<ApiResponse> createProduct(
            @Valid @RequestBody BirdStockProductDto dto,
            HttpServletRequest request) {
        return exec(HttpStatus.CREATED, "Bird stock product created successfully",
                () -> custodyService.createProduct(dto, request));
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<ApiResponse> updateProduct(
            @PathVariable UUID id,
            @RequestBody BirdStockProductDto dto,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Bird stock product updated successfully",
                () -> custodyService.updateProduct(id, dto, request));
    }

    @GetMapping("/locations")
    public ResponseEntity<ApiResponse> getLocations(
            @RequestParam(required = false) BirdStockLocationType type,
            @RequestParam(required = false) Boolean activeOnly,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Bird stock storage locations retrieved successfully",
                () -> custodyService.getLocations(type, activeOnly, request));
    }

    @PostMapping("/locations")
    public ResponseEntity<ApiResponse> createLocation(
            @Valid @RequestBody BirdStockLocationDto dto,
            HttpServletRequest request) {
        return exec(HttpStatus.CREATED, "Bird stock storage location created successfully",
                () -> custodyService.createLocation(dto, request));
    }

    @PutMapping("/locations/{id}")
    public ResponseEntity<ApiResponse> updateLocation(
            @PathVariable UUID id,
            @RequestBody BirdStockLocationDto dto,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Bird stock storage location updated successfully",
                () -> custodyService.updateLocation(id, dto, request));
    }

    // =========================================================================
    // 3. BALANCES & LEDGER MOVEMENTS (READ-ONLY)
    // =========================================================================

    @GetMapping("/balances")
    public ResponseEntity<ApiResponse> getBalances(
            @RequestParam(required = false) BirdStockCategory category,
            @RequestParam(required = false) UUID productId,
            @RequestParam(required = false) UUID locationId,
            @RequestParam(required = false) Boolean nonZeroOnly,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Bird stock balances retrieved successfully",
                () -> custodyService.getBalances(category, productId, locationId, nonZeroOnly, request));
    }

    @GetMapping("/balances/live")
    public ResponseEntity<ApiResponse> getLiveBalances(
            @RequestParam(required = false) UUID locationId,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Live chicken custody balances retrieved successfully",
                () -> custodyService.getBalances(BirdStockCategory.LIVE_CHICKEN, null, locationId, false, request));
    }

    @GetMapping("/balances/dressed")
    public ResponseEntity<ApiResponse> getDressedBalances(
            @RequestParam(required = false) UUID locationId,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Dressed chicken custody balances retrieved successfully",
                () -> custodyService.getBalances(BirdStockCategory.DRESSED_CHICKEN, null, locationId, false, request));
    }

    @GetMapping("/balances/fca")
    public ResponseEntity<ApiResponse> getFcaBalances(
            @RequestParam(required = false) UUID locationId,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "FCA / Marinated chicken custody balances retrieved successfully",
                () -> custodyService.getBalances(BirdStockCategory.FCA_MARINATED, null, locationId, false, request));
    }

    @GetMapping("/movements")
    public ResponseEntity<ApiResponse> getMovements(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) BirdStockCategory category,
            @RequestParam(required = false) UUID productId,
            @RequestParam(required = false) UUID locationId,
            @RequestParam(required = false) BirdStockMovementType movementType,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Bird stock movements ledger retrieved successfully",
                () -> custodyService.getMovements(startDate, endDate, category, productId, locationId, movementType, request));
    }

    // =========================================================================
    // 4. PRODUCTION HANDOVER & STOCK RECEIVING
    // =========================================================================

    @GetMapping("/handovers/eligible-orders")
    public ResponseEntity<ApiResponse> getEligibleHandoverOrders(HttpServletRequest request) {
        return exec(HttpStatus.OK, "Eligible validated production orders retrieved successfully",
                () -> custodyService.getEligibleOrdersForHandover(request));
    }

    @PostMapping("/handovers/initiate")
    public ResponseEntity<ApiResponse> initiateProductionHandover(
            @Valid @RequestBody ProductionHandoverInitiateRequest req,
            HttpServletRequest request) {
        return exec(HttpStatus.CREATED, "Production handover initiated and awaiting Stock Custodian confirmation",
                () -> custodyService.initiateProductionHandover(req, request));
    }

    @GetMapping("/receipts")
    public ResponseEntity<ApiResponse> getReceipts(
            @RequestParam(required = false) BirdStockReceiptStatus status,
            @RequestParam(required = false) BirdStockReceiptType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Bird stock receipts retrieved successfully",
                () -> custodyService.getReceipts(status, type, startDate, endDate, request));
    }

    @GetMapping("/receipts/{id}")
    public ResponseEntity<ApiResponse> getReceiptById(@PathVariable UUID id, HttpServletRequest request) {
        return exec(HttpStatus.OK, "Bird stock receipt retrieved successfully",
                () -> custodyService.getReceiptById(id, request));
    }

    @PostMapping("/receipts")
    public ResponseEntity<ApiResponse> createReceipt(
            @Valid @RequestBody BirdStockReceiptRequest req,
            HttpServletRequest request) {
        return exec(HttpStatus.CREATED, "Bird stock receipt recorded successfully",
                () -> custodyService.createReceipt(req, request));
    }

    @PostMapping("/receipts/{id}/confirm")
    public ResponseEntity<ApiResponse> confirmReceipt(
            @PathVariable UUID id,
            @RequestBody(required = false) BirdStockReceiptConfirmRequest req,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Physical bird stock receipt confirmed and posted to custody ledger",
                () -> custodyService.confirmReceipt(id, req, request));
    }

    @PostMapping("/receipts/{id}/cancel")
    public ResponseEntity<ApiResponse> cancelReceipt(
            @PathVariable UUID id,
            @RequestBody(required = false) Map<String, String> body,
            HttpServletRequest request) {
        String reason = body != null ? body.get("reason") : null;
        return exec(HttpStatus.OK, "Pending bird stock receipt cancelled",
                () -> custodyService.cancelReceipt(id, reason, request));
    }

    // =========================================================================
    // 5. RELEASES & DISPATCHES
    // =========================================================================

    @GetMapping("/releases")
    public ResponseEntity<ApiResponse> getReleases(
            @RequestParam(required = false) BirdStockReleaseType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Bird stock releases retrieved successfully",
                () -> custodyService.getReleases(type, startDate, endDate, request));
    }

    @GetMapping("/releases/{id}")
    public ResponseEntity<ApiResponse> getReleaseById(@PathVariable UUID id, HttpServletRequest request) {
        return exec(HttpStatus.OK, "Bird stock release retrieved successfully",
                () -> custodyService.getReleaseById(id, request));
    }

    @PostMapping("/releases")
    public ResponseEntity<ApiResponse> createRelease(
            @Valid @RequestBody BirdStockReleaseRequest req,
            HttpServletRequest request) {
        return exec(HttpStatus.CREATED, "Bird stock release posted to custody ledger",
                () -> custodyService.createRelease(req, request));
    }

    // =========================================================================
    // 6. LOCATION TRANSFERS
    // =========================================================================

    @GetMapping("/transfers")
    public ResponseEntity<ApiResponse> getTransfers(HttpServletRequest request) {
        return exec(HttpStatus.OK, "Bird stock transfers retrieved successfully",
                () -> custodyService.getTransfers(request));
    }

    @PostMapping("/transfers")
    public ResponseEntity<ApiResponse> createTransfer(
            @Valid @RequestBody BirdStockTransferRequest req,
            HttpServletRequest request) {
        return exec(HttpStatus.CREATED, "Bird stock transfer completed successfully",
                () -> custodyService.createTransfer(req, request));
    }

    // =========================================================================
    // 7. PHYSICAL STOCK COUNTS
    // =========================================================================

    @GetMapping("/counts")
    public ResponseEntity<ApiResponse> getCounts(
            @RequestParam(required = false) BirdStockCountStatus status,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Physical stock counts retrieved successfully",
                () -> custodyService.getStockCounts(status, request));
    }

    @GetMapping("/counts/{id}")
    public ResponseEntity<ApiResponse> getCountById(@PathVariable UUID id, HttpServletRequest request) {
        return exec(HttpStatus.OK, "Physical stock count retrieved successfully",
                () -> custodyService.getStockCountById(id, request));
    }

    @PostMapping("/counts")
    public ResponseEntity<ApiResponse> startCount(
            @RequestBody(required = false) BirdStockCountRequest req,
            HttpServletRequest request) {
        return exec(HttpStatus.CREATED, "Physical stock count session started",
                () -> custodyService.startStockCount(req, request));
    }

    @PutMapping("/counts/{id}/details")
    public ResponseEntity<ApiResponse> updateCountDetails(
            @PathVariable UUID id,
            @Valid @RequestBody BirdStockCountUpdateRequest req,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Physical stock count entries updated",
                () -> custodyService.updateStockCountDetails(id, req, request));
    }

    @PostMapping("/counts/{id}/finalize")
    public ResponseEntity<ApiResponse> finalizeCount(
            @PathVariable UUID id,
            @RequestBody(required = false) BirdStockCountUpdateRequest req,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Physical stock count finalized",
                () -> custodyService.finalizeStockCount(id, req, request));
    }

    // =========================================================================
    // 8. STOCK ADJUSTMENTS & APPROVALS
    // =========================================================================

    @GetMapping("/adjustments")
    public ResponseEntity<ApiResponse> getAdjustments(
            @RequestParam(required = false) BirdStockAdjustmentStatus status,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Bird stock adjustments retrieved successfully",
                () -> custodyService.getAdjustments(status, request));
    }

    @PostMapping("/adjustments")
    public ResponseEntity<ApiResponse> createAdjustment(
            @Valid @RequestBody BirdStockAdjustmentRequest req,
            HttpServletRequest request) {
        return exec(HttpStatus.CREATED, "Bird stock adjustment submitted for approval",
                () -> custodyService.createAdjustment(req, request));
    }

    @PostMapping("/adjustments/{id}/approve")
    public ResponseEntity<ApiResponse> approveAdjustment(
            @PathVariable UUID id,
            @RequestBody(required = false) BirdStockAdjustmentDecisionRequest req,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Bird stock adjustment approved and posted to custody ledger",
                () -> custodyService.approveAdjustment(id, req, request));
    }

    @PostMapping("/adjustments/{id}/reject")
    public ResponseEntity<ApiResponse> rejectAdjustment(
            @PathVariable UUID id,
            @RequestBody(required = false) BirdStockAdjustmentDecisionRequest req,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Bird stock adjustment rejected",
                () -> custodyService.rejectAdjustment(id, req, request));
    }

    // =========================================================================
    // 9. CUSTODY REPORTS & EXCEL EXPORTS
    // =========================================================================

    @GetMapping("/reports/balances")
    public ResponseEntity<ApiResponse> getBalancesReport(
            @RequestParam(required = false) BirdStockCategory category,
            @RequestParam(required = false) UUID productId,
            @RequestParam(required = false) UUID locationId,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Bird stock balances report generated successfully",
                () -> custodyService.getBalances(category, productId, locationId, false, request));
    }

    @GetMapping("/reports/balances/export")
    public ResponseEntity<?> exportBalancesReport(
            @RequestParam(required = false) BirdStockCategory category,
            @RequestParam(required = false) UUID productId,
            @RequestParam(required = false) UUID locationId,
            HttpServletRequest request) {
        return execExcel("bird_custody_balances", LocalDate.now(), LocalDate.now(),
                () -> reportService.exportBalancesExcel(category, productId, locationId, request));
    }

    @GetMapping("/reports/movements")
    public ResponseEntity<ApiResponse> getMovementsReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) BirdStockCategory category,
            @RequestParam(required = false) UUID productId,
            @RequestParam(required = false) UUID locationId,
            @RequestParam(required = false) BirdStockMovementType movementType,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Bird stock movement ledger report generated successfully",
                () -> custodyService.getMovements(startDate, endDate, category, productId, locationId, movementType, request));
    }

    @GetMapping("/reports/movements/export")
    public ResponseEntity<?> exportMovementsReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) BirdStockCategory category,
            @RequestParam(required = false) UUID productId,
            @RequestParam(required = false) UUID locationId,
            @RequestParam(required = false) BirdStockMovementType movementType,
            HttpServletRequest request) {
        return execExcel("bird_custody_movements", startDate, endDate,
                () -> reportService.exportMovementsExcel(startDate, endDate, category, productId, locationId, movementType, request));
    }

    @GetMapping("/reports/daily-summary")
    public ResponseEntity<ApiResponse> getDailySummaryReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) BirdStockCategory category,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Daily bird stock custody summary generated successfully",
                () -> reportService.getDailyCustodySummary(startDate, endDate, category, request));
    }

    @GetMapping("/reports/daily-summary/export")
    public ResponseEntity<?> exportDailySummaryReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) BirdStockCategory category,
            HttpServletRequest request) {
        return execExcel("bird_custody_daily_summary", startDate, endDate,
                () -> reportService.exportDailyCustodySummaryExcel(startDate, endDate, category, request));
    }

    @GetMapping("/reports/reconciliation")
    public ResponseEntity<ApiResponse> getReconciliationReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Bird stock reconciliation report generated successfully",
                () -> reportService.getReconciliationReport(startDate, endDate, request));
    }

    @GetMapping("/reports/reconciliation/export")
    public ResponseEntity<?> exportReconciliationReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        return execExcel("bird_custody_reconciliation", startDate, endDate,
                () -> reportService.exportReconciliationExcel(startDate, endDate, request));
    }

    @GetMapping("/reports/daily-live")
    public ResponseEntity<ApiResponse> getDailyLiveCustodyReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Daily live chicken custody report generated successfully",
                () -> reportService.getDailyLiveCustodyReport(startDate, endDate, request));
    }

    @GetMapping("/reports/daily-live/export")
    public ResponseEntity<?> exportDailyLiveCustodyReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        return execExcel("bird_custody_daily_live", startDate, endDate,
                () -> reportService.exportDailyLiveCustodyExcel(startDate, endDate, request));
    }

    @GetMapping("/reports/daily-dressed")
    public ResponseEntity<ApiResponse> getDailyDressedCustodyReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Daily dressed chicken custody report generated successfully",
                () -> reportService.getDailyDressedCustodyReport(startDate, endDate, request));
    }

    @GetMapping("/reports/daily-dressed/export")
    public ResponseEntity<?> exportDailyDressedCustodyReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        return execExcel("bird_custody_daily_dressed", startDate, endDate,
                () -> reportService.exportDailyDressedCustodyExcel(startDate, endDate, request));
    }

    @GetMapping("/reports/fca-disposition")
    public ResponseEntity<ApiResponse> getFcaDispositionReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "FCA disposition report generated successfully",
                () -> reportService.getFcaDispositionReport(startDate, endDate, request));
    }

    @GetMapping("/reports/fca-disposition/export")
    public ResponseEntity<?> exportFcaDispositionReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        return execExcel("bird_custody_fca_disposition", startDate, endDate,
                () -> reportService.exportFcaDispositionExcel(startDate, endDate, request));
    }

    @GetMapping("/reports/marination-history")
    public ResponseEntity<ApiResponse> getMarinationHistoryReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Marination curing history report generated successfully",
                () -> reportService.getMarinationHistoryReport(startDate, endDate, request));
    }

    @GetMapping("/reports/marination-history/export")
    public ResponseEntity<?> exportMarinationHistoryReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        return execExcel("bird_custody_marination_history", startDate, endDate,
                () -> reportService.exportMarinationHistoryExcel(startDate, endDate, request));
    }

    @GetMapping("/reports/dispatches")
    public ResponseEntity<ApiResponse> getDispatchReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Bird stock dispatch report generated successfully",
                () -> reportService.getDispatchReport(startDate, endDate, request));
    }

    @GetMapping("/reports/dispatches/export")
    public ResponseEntity<?> exportDispatchReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        return execExcel("bird_custody_dispatches", startDate, endDate,
                () -> reportService.exportDispatchReportExcel(startDate, endDate, request));
    }

    // =========================================================================
    // 10. PHASE 10E: FCA ALLOCATIONS & MARINATION MANAGEMENT
    // =========================================================================

    @GetMapping("/fca/allocations")
    public ResponseEntity<ApiResponse> getFcaAllocations(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) FcaDestination destination,
            @RequestParam(required = false) UUID productionOrderId,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "FCA allocations retrieved successfully",
                () -> fcaMarinationService.getFcaAllocations(startDate, endDate, destination, productionOrderId, request));
    }

    @PostMapping("/fca/allocations")
    public ResponseEntity<ApiResponse> createFcaAllocation(
            @Valid @RequestBody FcaAllocationCreateRequest req,
            HttpServletRequest request) {
        return exec(HttpStatus.CREATED, "FCA allocation recorded and holding-room handover receipt initiated",
                () -> fcaMarinationService.createFcaAllocation(req, request));
    }

    @GetMapping("/marination/batches")
    public ResponseEntity<ApiResponse> getMarinationBatches(
            @RequestParam(required = false) MarinationBatchStatus status,
            @RequestParam(required = false) MarinationMethod method,
            @RequestParam(required = false) UUID productionOrderId,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Marination batches retrieved successfully",
                () -> fcaMarinationService.getMarinationBatches(status, method, productionOrderId, request));
    }

    @GetMapping("/marination/batches/{id}")
    public ResponseEntity<ApiResponse> getMarinationBatchById(
            @PathVariable UUID id,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Marination batch details retrieved successfully",
                () -> fcaMarinationService.getMarinationBatchById(id, request));
    }

    @PostMapping("/marination/batches")
    public ResponseEntity<ApiResponse> createMarinationBatch(
            @Valid @RequestBody MarinationBatchCreateRequest req,
            HttpServletRequest request) {
        return exec(HttpStatus.CREATED, "Marination batch created (awaiting curing timer start)",
                () -> fcaMarinationService.createMarinationBatch(req, request));
    }

    @PostMapping("/marination/batches/{id}/start-curing")
    public ResponseEntity<ApiResponse> startMarinationCuring(
            @PathVariable UUID id,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Marination curing timer started",
                () -> fcaMarinationService.startCuring(id, request));
    }

    @PostMapping("/marination/batches/{id}/monitoring-checks")
    public ResponseEntity<ApiResponse> recordMarinationMonitoringCheck(
            @PathVariable UUID id,
            @RequestBody MarinationMonitoringCheckRequest req,
            HttpServletRequest request) {
        return exec(HttpStatus.CREATED, "Holding-room temperature monitoring check recorded",
                () -> fcaMarinationService.recordMonitoringCheck(id, req, request));
    }

    @PostMapping("/marination/batches/{id}/complete-curing")
    public ResponseEntity<ApiResponse> completeMarinationCuring(
            @PathVariable UUID id,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Marination curing marked complete (ready for authorized release)",
                () -> fcaMarinationService.completeCuring(id, request));
    }

    @PostMapping("/marination/batches/{id}/release")
    public ResponseEntity<ApiResponse> releaseMarinationBatch(
            @PathVariable UUID id,
            @RequestBody(required = false) MarinationBatchReleaseRequest req,
            HttpServletRequest request) {
        return exec(HttpStatus.OK, "Marination batch released and deducted from holding-room custody ledger",
                () -> fcaMarinationService.releaseBatch(id, req, request));
    }

    @PostMapping("/marination/check-timers")
    public ResponseEntity<ApiResponse> checkMarinationCuringTimers(HttpServletRequest request) {
        return exec(HttpStatus.OK, "Marination curing timers evaluated",
                () -> {
                    custodyService.getProducts(null, true, request); // enforce view auth
                    return fcaMarinationService.checkCuringTimers();
                });
    }

    // =========================================================================
    // HELPERS
    // =========================================================================

    private ResponseEntity<ApiResponse> exec(HttpStatus status, String successMessage, Supplier<Object> supplier) {
        try {
            return ResponseEntity.status(status).body(new ApiResponse(true, successMessage, supplier.get()));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(false, "Operation failed: " + e.getMessage()));
        }
    }

    private ResponseEntity<?> execExcel(String baseName, LocalDate startDate, LocalDate endDate, Supplier<byte[]> supplier) {
        try {
            byte[] bytes = supplier.get();
            LocalDate effEnd = endDate != null ? endDate : LocalDate.now();
            LocalDate effStart = startDate != null ? startDate : effEnd.minusDays(29);
            String filename = baseName + "_" + effStart + "_to_" + effEnd + ".xlsx";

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
}
