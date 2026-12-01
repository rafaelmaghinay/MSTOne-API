package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.custody.BirdStockAdjustmentResponse;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockBalanceResponse;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockCountResponse;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockCustodyDashboardResponse;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockCustodyReportsDto;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockMovementResponse;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockReceiptResponse;
import com.mstiniofoodplant.mstone.dto.custody.FcaMarinationReportsDto;
import com.mstiniofoodplant.mstone.dto.custody.MarinationBatchResponse;
import com.mstiniofoodplant.mstone.enums.BirdStockAdjustmentStatus;
import com.mstiniofoodplant.mstone.enums.BirdStockCategory;
import com.mstiniofoodplant.mstone.enums.BirdStockMovementType;
import com.mstiniofoodplant.mstone.enums.BirdStockReceiptStatus;
import com.mstiniofoodplant.mstone.enums.BirdStockReleaseType;
import com.mstiniofoodplant.mstone.enums.FcaAllocationStatus;
import com.mstiniofoodplant.mstone.enums.FcaDestination;
import com.mstiniofoodplant.mstone.enums.MarinationBatchStatus;
import com.mstiniofoodplant.mstone.enums.MarinationMethod;
import com.mstiniofoodplant.mstone.model.BirdStockAdjustment;
import com.mstiniofoodplant.mstone.model.BirdStockBalance;
import com.mstiniofoodplant.mstone.model.BirdStockCount;
import com.mstiniofoodplant.mstone.model.BirdStockLocation;
import com.mstiniofoodplant.mstone.model.BirdStockMovement;
import com.mstiniofoodplant.mstone.model.BirdStockProduct;
import com.mstiniofoodplant.mstone.model.BirdStockReceipt;
import com.mstiniofoodplant.mstone.model.BirdStockRelease;
import com.mstiniofoodplant.mstone.model.BirdStockReleaseDetail;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.FcaAllocation;
import com.mstiniofoodplant.mstone.model.MarinationBatch;
import com.mstiniofoodplant.mstone.repository.BirdStockAdjustmentRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockBalanceRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockCountRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockLocationRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockMovementRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockProductRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockReceiptRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockReleaseRepository;
import com.mstiniofoodplant.mstone.repository.FcaAllocationRepository;
import com.mstiniofoodplant.mstone.repository.MarinationBatchRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import com.mstiniofoodplant.mstone.util.ExcelExportUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BirdStockCustodyReportService {

    private final BirdStockCustodyService custodyService;
    private final BirdStockProductRepository productRepository;
    private final BirdStockLocationRepository locationRepository;
    private final BirdStockBalanceRepository balanceRepository;
    private final BirdStockMovementRepository movementRepository;
    private final BirdStockReceiptRepository receiptRepository;
    private final BirdStockReleaseRepository releaseRepository;
    private final BirdStockCountRepository countRepository;
    private final BirdStockAdjustmentRepository adjustmentRepository;
    private final CurrentUserResolver currentUserResolver;
    private FcaAllocationRepository fcaAllocationRepository;
    private MarinationBatchRepository marinationBatchRepository;
    private FcaMarinationService fcaMarinationService;

    public BirdStockCustodyReportService(
            BirdStockCustodyService custodyService,
            BirdStockProductRepository productRepository,
            BirdStockLocationRepository locationRepository,
            BirdStockBalanceRepository balanceRepository,
            BirdStockMovementRepository movementRepository,
            BirdStockReceiptRepository receiptRepository,
            BirdStockReleaseRepository releaseRepository,
            BirdStockCountRepository countRepository,
            BirdStockAdjustmentRepository adjustmentRepository,
            CurrentUserResolver currentUserResolver) {
        this.custodyService = custodyService;
        this.productRepository = productRepository;
        this.locationRepository = locationRepository;
        this.balanceRepository = balanceRepository;
        this.movementRepository = movementRepository;
        this.receiptRepository = receiptRepository;
        this.releaseRepository = releaseRepository;
        this.countRepository = countRepository;
        this.adjustmentRepository = adjustmentRepository;
        this.currentUserResolver = currentUserResolver;
    }

    @Autowired(required = false)
    public void setFcaAllocationRepository(FcaAllocationRepository fcaAllocationRepository) {
        this.fcaAllocationRepository = fcaAllocationRepository;
    }

    @Autowired(required = false)
    public void setMarinationBatchRepository(MarinationBatchRepository marinationBatchRepository) {
        this.marinationBatchRepository = marinationBatchRepository;
    }

    @Autowired(required = false)
    public void setFcaMarinationService(FcaMarinationService fcaMarinationService) {
        this.fcaMarinationService = fcaMarinationService;
    }

    // =========================================================================
    // 1. CUSTODY DASHBOARD
    // =========================================================================

    @Transactional(readOnly = true)
    public BirdStockCustodyDashboardResponse getDashboard(HttpServletRequest request) {
        currentUserResolver.requireCustodyViewAccess(request, "Viewing bird stock custody dashboard");
        LocalDate today = LocalDate.now();

        List<BirdStockBalance> balances = balanceRepository.findAll();

        int liveHeads = 0;
        BigDecimal liveWeight = BigDecimal.ZERO;
        int dressedHeads = 0;
        BigDecimal dressedWeight = BigDecimal.ZERO;
        int fcaHeads = 0;
        BigDecimal fcaWeight = BigDecimal.ZERO;

        Map<UUID, BirdStockCustodyDashboardResponse.ProductSummary> productMap = new LinkedHashMap<>();
        Map<UUID, BirdStockCustodyDashboardResponse.LocationSummary> locationMap = new LinkedHashMap<>();

        // Seed active products and locations so 0-balance items still appear clearly
        for (BirdStockProduct p : productRepository.findByIsActiveTrueOrderByStockCategoryAscProductNameAsc()) {
            BirdStockCustodyDashboardResponse.ProductSummary ps = new BirdStockCustodyDashboardResponse.ProductSummary();
            ps.setProductCode(p.getProductCode());
            ps.setProductName(p.getProductName());
            ps.setStockCategory(p.getStockCategory().name());
            ps.setClassification(p.getClassification());
            ps.setTotalHeads(0);
            ps.setTotalWeightKg(BigDecimal.ZERO);
            productMap.put(p.getId(), ps);
        }
        for (BirdStockLocation l : locationRepository.findByIsActiveTrueOrderByLocationTypeAscLocationNameAsc()) {
            BirdStockCustodyDashboardResponse.LocationSummary ls = new BirdStockCustodyDashboardResponse.LocationSummary();
            ls.setLocationCode(l.getLocationCode());
            ls.setLocationName(l.getLocationName());
            ls.setLocationType(l.getLocationType().name());
            ls.setTemperatureZone(l.getTemperatureZone());
            ls.setTotalHeads(0);
            ls.setTotalWeightKg(BigDecimal.ZERO);
            ls.setCapacityHeads(l.getCapacityHeads());
            ls.setCapacityWeightKg(l.getCapacityWeightKg());
            locationMap.put(l.getId(), ls);
        }

        for (BirdStockBalance b : balances) {
            int heads = safeInt(b.getHeadsOnHand());
            BigDecimal wt = safeDec(b.getWeightKgOnHand());
            if (b.getProduct() != null) {
                if (b.getProduct().getStockCategory() == BirdStockCategory.LIVE_CHICKEN) {
                    liveHeads += heads;
                    liveWeight = liveWeight.add(wt);
                } else if (b.getProduct().getStockCategory() == BirdStockCategory.FCA_MARINATED) {
                    fcaHeads += heads;
                    fcaWeight = fcaWeight.add(wt);
                } else {
                    dressedHeads += heads;
                    dressedWeight = dressedWeight.add(wt);
                }
                BirdStockCustodyDashboardResponse.ProductSummary ps = productMap.computeIfAbsent(b.getProduct().getId(), id -> {
                    BirdStockCustodyDashboardResponse.ProductSummary s = new BirdStockCustodyDashboardResponse.ProductSummary();
                    s.setProductCode(b.getProduct().getProductCode());
                    s.setProductName(b.getProduct().getProductName());
                    s.setStockCategory(b.getProduct().getStockCategory().name());
                    s.setClassification(b.getProduct().getClassification());
                    s.setTotalHeads(0);
                    s.setTotalWeightKg(BigDecimal.ZERO);
                    return s;
                });
                ps.setTotalHeads(ps.getTotalHeads() + heads);
                ps.setTotalWeightKg(ps.getTotalWeightKg().add(wt));
            }
            if (b.getLocation() != null) {
                BirdStockCustodyDashboardResponse.LocationSummary ls = locationMap.computeIfAbsent(b.getLocation().getId(), id -> {
                    BirdStockCustodyDashboardResponse.LocationSummary s = new BirdStockCustodyDashboardResponse.LocationSummary();
                    s.setLocationCode(b.getLocation().getLocationCode());
                    s.setLocationName(b.getLocation().getLocationName());
                    s.setLocationType(b.getLocation().getLocationType().name());
                    s.setTemperatureZone(b.getLocation().getTemperatureZone());
                    s.setTotalHeads(0);
                    s.setTotalWeightKg(BigDecimal.ZERO);
                    s.setCapacityHeads(b.getLocation().getCapacityHeads());
                    s.setCapacityWeightKg(b.getLocation().getCapacityWeightKg());
                    return s;
                });
                ls.setTotalHeads(ls.getTotalHeads() + heads);
                ls.setTotalWeightKg(ls.getTotalWeightKg().add(wt));
            }
        }

        List<BirdStockReceipt> pendingReceipts = receiptRepository.findByStatusOrderByInitiatedAtDesc(BirdStockReceiptStatus.PENDING_CONFIRMATION);
        List<BirdStockAdjustment> pendingAdj = adjustmentRepository.findByStatusOrderByRequestedAtDesc(BirdStockAdjustmentStatus.PENDING_APPROVAL);
        List<BirdStockReceipt> discrepancyReceipts = receiptRepository.findByHasDiscrepancyTrueOrderByConfirmedAtDesc();
        List<BirdStockCount> discrepancyCounts = countRepository.findByHasDiscrepancyTrueOrderByFinalizedAtDesc();

        List<BirdStockReceipt> todayReceipts = receiptRepository.findByReceiptDateBetweenOrderByReceiptDateDescInitiatedAtDesc(today, today)
                .stream().filter(r -> r.getStatus() == BirdStockReceiptStatus.CONFIRMED).collect(Collectors.toList());
        List<BirdStockRelease> todayReleases = releaseRepository.findByReleaseDateBetweenOrderByReleaseDateDescReleasedAtDesc(today, today);

        BigDecimal todayReceivedWt = todayReceipts.stream()
                .flatMap(r -> r.getDetails().stream())
                .map(d -> safeDec(d.getReceivedWeightKg()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal todayDispatchedWt = todayReleases.stream()
                .flatMap(r -> r.getDetails().stream())
                .map(d -> safeDec(d.getWeightKgReleased()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<BirdStockMovementResponse> recentMovements = movementRepository.findAllByOrderByMovementDateDescCreatedAtDesc()
                .stream().limit(15).map(custodyService::toMovementResponse).collect(Collectors.toList());

        List<MarinationBatchResponse> activeBatches = fcaMarinationService != null
                ? fcaMarinationService.getActiveMarinationBatchesInternal()
                : Collections.emptyList();
        int curingCount = (int) activeBatches.stream().filter(b -> b.getStatus() == MarinationBatchStatus.CURING).count();
        int readyCount = (int) activeBatches.stream()
                .filter(b -> b.getStatus() == MarinationBatchStatus.READY_FOR_RELEASE || Boolean.TRUE.equals(b.getIsTimerElapsed()))
                .count();
        int nearlyCount = (int) activeBatches.stream().filter(b -> Boolean.TRUE.equals(b.getIsNearlyComplete())).count();

        BirdStockCustodyDashboardResponse res = new BirdStockCustodyDashboardResponse();
        res.setAsOfDate(today);
        res.setTotalLiveHeadsOnHand(liveHeads);
        res.setTotalLiveWeightKgOnHand(liveWeight);
        res.setTotalDressedHeadsOnHand(dressedHeads);
        res.setTotalDressedWeightKgOnHand(dressedWeight);
        res.setTotalFcaHeadsOnHand(fcaHeads);
        res.setTotalFcaWeightKgOnHand(fcaWeight);
        res.setMarinationBatchesCuringCount(curingCount);
        res.setMarinationBatchesReadyForReleaseCount(readyCount);
        res.setMarinationBatchesNearlyCompleteCount(nearlyCount);
        res.setPendingHandoverConfirmationsCount(pendingReceipts.size());
        res.setEligibleValidatedOrdersForHandoverCount(custodyService.getEligibleOrdersForHandover(request).size());
        res.setPendingAdjustmentsCount(pendingAdj.size());
        res.setActiveDiscrepanciesCount(discrepancyReceipts.size() + discrepancyCounts.size());
        res.setTodayReceiptsCount(todayReceipts.size());
        res.setTodayReleasesCount(todayReleases.size());
        res.setTodayReceivedWeightKg(todayReceivedWt);
        res.setTodayDispatchedWeightKg(todayDispatchedWt);
        res.setProductSummaries(new ArrayList<>(productMap.values()));
        res.setLocationSummaries(new ArrayList<>(locationMap.values()));
        res.setRecentMovements(recentMovements);
        res.setActiveMarinationBatches(activeBatches);
        return res;
    }

    // =========================================================================
    // 2. ANALYTICAL REPORTS
    // =========================================================================

    @Transactional(readOnly = true)
    public BirdStockCustodyReportsDto.DailyCustodySummaryReportResponse getDailyCustodySummary(
            LocalDate startDate,
            LocalDate endDate,
            BirdStockCategory category,
            HttpServletRequest request) {
        currentUserResolver.requireCustodyViewAccess(request, "Generating daily bird stock custody summary report");

        LocalDate effEnd = endDate != null ? endDate : LocalDate.now();
        LocalDate effStart = startDate != null ? startDate : effEnd.minusDays(29);

        List<BirdStockMovement> movements = movementRepository
                .findByMovementDateBetweenOrderByMovementDateDescCreatedAtDesc(
                        effStart.atStartOfDay(), effEnd.atTime(23, 59, 59))
                .stream()
                .filter(m -> category == null || (m.getProduct() != null && m.getProduct().getStockCategory() == category))
                .filter(m -> m.getMovementType() != BirdStockMovementType.TRANSFER_IN && m.getMovementType() != BirdStockMovementType.TRANSFER_OUT)
                .collect(Collectors.toList());

        Map<String, BirdStockCustodyReportsDto.DailyCustodySummaryReportResponse.DailyRow> grouped = new TreeMap<>();
        int totalInH = 0, totalOutH = 0;
        BigDecimal totalInW = BigDecimal.ZERO, totalOutW = BigDecimal.ZERO;

        for (BirdStockMovement m : movements) {
            LocalDate date = m.getMovementDate().toLocalDate();
            String prodCode = m.getProduct() != null ? m.getProduct().getProductCode() : "UNKNOWN";
            String key = date + "|" + prodCode;

            BirdStockCustodyReportsDto.DailyCustodySummaryReportResponse.DailyRow row = grouped.computeIfAbsent(key, k -> {
                BirdStockCustodyReportsDto.DailyCustodySummaryReportResponse.DailyRow r =
                        new BirdStockCustodyReportsDto.DailyCustodySummaryReportResponse.DailyRow();
                r.setDate(date);
                r.setStockCategory(m.getProduct() != null ? m.getProduct().getStockCategory().name() : "");
                r.setProductCode(prodCode);
                r.setProductName(m.getProduct() != null ? m.getProduct().getProductName() : "");
                r.setReceiptsHeads(0);
                r.setReceiptsWeightKg(BigDecimal.ZERO);
                r.setReleasesHeads(0);
                r.setReleasesWeightKg(BigDecimal.ZERO);
                r.setAdjustmentsNetHeads(0);
                r.setAdjustmentsNetWeightKg(BigDecimal.ZERO);
                r.setNetChangeHeads(0);
                r.setNetChangeWeightKg(BigDecimal.ZERO);
                return r;
            });

            int hd = safeInt(m.getHeadsDelta());
            BigDecimal wd = safeDec(m.getWeightKgDelta());

            switch (m.getMovementType()) {
                case OPENING_BALANCE, LIVE_RECEIPT, PRODUCTION_HANDOVER_IN, FCA_HANDOVER_IN, EXTERNAL_RECEIPT -> {
                    row.setReceiptsHeads(row.getReceiptsHeads() + hd);
                    row.setReceiptsWeightKg(row.getReceiptsWeightKg().add(wd));
                    totalInH += hd;
                    totalInW = totalInW.add(wd);
                }
                case ISSUE_TO_PRODUCTION, CUSTOMER_DISPATCH, MARINATION_RELEASE_OUT, QA_SAMPLE_RELEASE, OTHER_RELEASE -> {
                    row.setReleasesHeads(row.getReleasesHeads() + Math.abs(hd));
                    row.setReleasesWeightKg(row.getReleasesWeightKg().add(wd.abs()));
                    totalOutH += Math.abs(hd);
                    totalOutW = totalOutW.add(wd.abs());
                }
                default -> {
                    row.setAdjustmentsNetHeads(row.getAdjustmentsNetHeads() + hd);
                    row.setAdjustmentsNetWeightKg(row.getAdjustmentsNetWeightKg().add(wd));
                    if (hd >= 0 && wd.compareTo(BigDecimal.ZERO) >= 0) {
                        totalInH += hd;
                        totalInW = totalInW.add(wd);
                    } else {
                        totalOutH += Math.abs(hd);
                        totalOutW = totalOutW.add(wd.abs());
                    }
                }
            }

            row.setNetChangeHeads(row.getNetChangeHeads() + hd);
            row.setNetChangeWeightKg(row.getNetChangeWeightKg().add(wd));
        }

        BirdStockCustodyReportsDto.DailyCustodySummaryReportResponse resp =
                new BirdStockCustodyReportsDto.DailyCustodySummaryReportResponse();
        resp.setStartDate(effStart);
        resp.setEndDate(effEnd);
        resp.setTotalInHeads(totalInH);
        resp.setTotalInWeightKg(totalInW);
        resp.setTotalOutHeads(totalOutH);
        resp.setTotalOutWeightKg(totalOutW);
        resp.setNetChangeHeads(totalInH - totalOutH);
        resp.setNetChangeWeightKg(totalInW.subtract(totalOutW));
        resp.setRows(new ArrayList<>(grouped.values()));
        return resp;
    }

    @Transactional(readOnly = true)
    public BirdStockCustodyReportsDto.CustodyReconciliationReportResponse getReconciliationReport(
            LocalDate startDate,
            LocalDate endDate,
            HttpServletRequest request) {
        currentUserResolver.requireCustodyViewAccess(request, "Generating bird stock custody reconciliation report");

        LocalDate effEnd = endDate != null ? endDate : LocalDate.now();
        LocalDate effStart = startDate != null ? startDate : effEnd.minusDays(29);

        List<BirdStockReceiptResponse> handoverDisc = receiptRepository
                .findByReceiptDateBetweenOrderByReceiptDateDescInitiatedAtDesc(effStart, effEnd).stream()
                .filter(r -> Boolean.TRUE.equals(r.getHasDiscrepancy()))
                .map(custodyService::toReceiptResponse)
                .collect(Collectors.toList());

        List<BirdStockCountResponse> countDisc = countRepository
                .findByCountDateBetweenOrderByCountDateDescCreatedAtDesc(effStart, effEnd).stream()
                .filter(c -> Boolean.TRUE.equals(c.getHasDiscrepancy()))
                .map(c -> custodyService.toCountResponse(c, adjustmentRepository.findByReferenceCountId(c.getId()).size()))
                .collect(Collectors.toList());

        LocalDateTime startDt = effStart.atStartOfDay();
        LocalDateTime endDt = effEnd.atTime(23, 59, 59);
        List<BirdStockAdjustmentResponse> adjustments = adjustmentRepository.findAllByOrderByRequestedAtDesc().stream()
                .filter(a -> a.getRequestedAt() != null && !a.getRequestedAt().isBefore(startDt) && !a.getRequestedAt().isAfter(endDt))
                .map(custodyService::toAdjustmentResponse)
                .collect(Collectors.toList());

        int pendingCount = (int) adjustments.stream().filter(a -> a.getStatus() == BirdStockAdjustmentStatus.PENDING_APPROVAL).count();
        int approvedCount = (int) adjustments.stream().filter(a -> a.getStatus() == BirdStockAdjustmentStatus.APPROVED).count();

        BirdStockCustodyReportsDto.CustodyReconciliationReportResponse resp =
                new BirdStockCustodyReportsDto.CustodyReconciliationReportResponse();
        resp.setStartDate(effStart);
        resp.setEndDate(effEnd);
        resp.setHandoverDiscrepancyCount(handoverDisc.size());
        resp.setCountDiscrepancyCount(countDisc.size());
        resp.setPendingAdjustmentsCount(pendingCount);
        resp.setApprovedAdjustmentsCount(approvedCount);
        resp.setHandoverDiscrepancies(handoverDisc);
        resp.setCountDiscrepancies(countDisc);
        resp.setAdjustments(adjustments);
        return resp;
    }

    // =========================================================================
    // 3. EXCEL (.XLSX) EXPORTS REUSING ExcelExportUtil
    // =========================================================================

    @Transactional(readOnly = true)
    public byte[] exportBalancesExcel(BirdStockCategory category, UUID productId, UUID locationId, HttpServletRequest request) {
        List<BirdStockBalanceResponse> balances = custodyService.getBalances(category, productId, locationId, false, request);

        Map<String, String> meta = new LinkedHashMap<>();
        meta.put("Report Date", LocalDate.now().toString());
        meta.put("Category Filter", category != null ? category.name() : "ALL");
        meta.put("Total Records", String.valueOf(balances.size()));

        List<String> headers = Arrays.asList(
                "Category", "Product Code", "Product Name", "Classification",
                "Location Code", "Location Name", "Zone",
                "Heads On Hand", "Weight On Hand (kg)", "Avg Weight / Head (kg)", "Last Movement"
        );

        int totalHeads = 0;
        BigDecimal totalWeight = BigDecimal.ZERO;
        List<List<Object>> rows = new ArrayList<>();
        for (BirdStockBalanceResponse b : balances) {
            rows.add(Arrays.asList(
                    b.getStockCategory() != null ? b.getStockCategory().name() : "",
                    b.getProductCode(), b.getProductName(), b.getClassification(),
                    b.getLocationCode(), b.getLocationName(), b.getTemperatureZone(),
                    b.getHeadsOnHand(), b.getWeightKgOnHand(), b.getAverageWeightPerHeadKg(),
                    b.getLastMovementAt()
            ));
            totalHeads += safeInt(b.getHeadsOnHand());
            totalWeight = totalWeight.add(safeDec(b.getWeightKgOnHand()));
        }

        List<Object> totalRow = Arrays.asList("TOTAL", "", "", "", "", "", "", totalHeads, totalWeight, "", "");
        ExcelExportUtil.SheetDefinition sheet = new ExcelExportUtil.SheetDefinition(
                "Custody Stock Balances",
                "MS Tinio Food Plant — Bird Stock Custody Balances",
                meta, headers, rows, totalRow
        );
        return ExcelExportUtil.buildWorkbook(Collections.singletonList(sheet));
    }

    @Transactional(readOnly = true)
    public byte[] exportMovementsExcel(
            LocalDate startDate, LocalDate endDate, BirdStockCategory category,
            UUID productId, UUID locationId, BirdStockMovementType movementType,
            HttpServletRequest request) {
        List<BirdStockMovementResponse> movements = custodyService.getMovements(
                startDate, endDate, category, productId, locationId, movementType, request);

        Map<String, String> meta = new LinkedHashMap<>();
        meta.put("Date Range", (startDate != null ? startDate : "ALL") + " to " + (endDate != null ? endDate : "ALL"));
        meta.put("Category", category != null ? category.name() : "ALL");
        meta.put("Movement Type", movementType != null ? movementType.name() : "ALL");
        meta.put("Total Movements", String.valueOf(movements.size()));

        List<String> headers = Arrays.asList(
                "Movement #", "Date & Time", "Category", "Product", "Location",
                "Type", "Direction", "Heads Delta", "Weight Delta (kg)",
                "Balance Heads After", "Balance Weight After (kg)",
                "Reference #", "Production Order", "Performed By", "Remarks"
        );

        List<List<Object>> rows = new ArrayList<>();
        for (BirdStockMovementResponse m : movements) {
            rows.add(Arrays.asList(
                    m.getMovementNumber(), m.getMovementDate(),
                    m.getStockCategory() != null ? m.getStockCategory().name() : "",
                    m.getProductName(), m.getLocationName(),
                    m.getMovementType() != null ? m.getMovementType().name() : "",
                    m.getDirection(), m.getHeadsDelta(), m.getWeightKgDelta(),
                    m.getBalanceHeadsAfter(), m.getBalanceWeightKgAfter(),
                    m.getReferenceNumber(), m.getProductionOrderNumber(),
                    m.getPerformedByName(), m.getRemarks()
            ));
        }

        ExcelExportUtil.SheetDefinition sheet = new ExcelExportUtil.SheetDefinition(
                "Custody Ledger",
                "MS Tinio Food Plant — Bird Stock Custody Movement Ledger",
                meta, headers, rows, null
        );
        return ExcelExportUtil.buildWorkbook(Collections.singletonList(sheet));
    }

    @Transactional(readOnly = true)
    public byte[] exportDailyCustodySummaryExcel(
            LocalDate startDate, LocalDate endDate, BirdStockCategory category, HttpServletRequest request) {
        BirdStockCustodyReportsDto.DailyCustodySummaryReportResponse report =
                getDailyCustodySummary(startDate, endDate, category, request);

        Map<String, String> meta = new LinkedHashMap<>();
        meta.put("Period", report.getStartDate() + " to " + report.getEndDate());
        meta.put("Category", category != null ? category.name() : "ALL");

        List<String> headers = Arrays.asList(
                "Date", "Category", "Product Code", "Product Name",
                "Receipts (Heads)", "Receipts (kg)",
                "Releases (Heads)", "Releases (kg)",
                "Adjustments Net (Heads)", "Adjustments Net (kg)",
                "Net Change (Heads)", "Net Change (kg)"
        );

        List<List<Object>> rows = new ArrayList<>();
        for (BirdStockCustodyReportsDto.DailyCustodySummaryReportResponse.DailyRow r : report.getRows()) {
            rows.add(Arrays.asList(
                    r.getDate(), r.getStockCategory(), r.getProductCode(), r.getProductName(),
                    r.getReceiptsHeads(), r.getReceiptsWeightKg(),
                    r.getReleasesHeads(), r.getReleasesWeightKg(),
                    r.getAdjustmentsNetHeads(), r.getAdjustmentsNetWeightKg(),
                    r.getNetChangeHeads(), r.getNetChangeWeightKg()
            ));
        }

        List<Object> totalRow = Arrays.asList(
                "TOTAL", "", "", "",
                report.getTotalInHeads(), report.getTotalInWeightKg(),
                report.getTotalOutHeads(), report.getTotalOutWeightKg(),
                "", "",
                report.getNetChangeHeads(), report.getNetChangeWeightKg()
        );

        ExcelExportUtil.SheetDefinition sheet = new ExcelExportUtil.SheetDefinition(
                "Daily Custody Summary",
                "MS Tinio Food Plant — Daily Bird Stock Custody Summary",
                meta, headers, rows, totalRow
        );
        return ExcelExportUtil.buildWorkbook(Collections.singletonList(sheet));
    }

    @Transactional(readOnly = true)
    public byte[] exportReconciliationExcel(LocalDate startDate, LocalDate endDate, HttpServletRequest request) {
        BirdStockCustodyReportsDto.CustodyReconciliationReportResponse report =
                getReconciliationReport(startDate, endDate, request);

        Map<String, String> meta = new LinkedHashMap<>();
        meta.put("Period", report.getStartDate() + " to " + report.getEndDate());
        meta.put("Handover Discrepancies", String.valueOf(report.getHandoverDiscrepancyCount()));
        meta.put("Physical Count Discrepancies", String.valueOf(report.getCountDiscrepancyCount()));
        meta.put("Pending Adjustments", String.valueOf(report.getPendingAdjustmentsCount()));

        // Sheet 1: Handover / Receipt Discrepancies
        List<String> hHeaders = Arrays.asList(
                "Receipt #", "Date", "Type", "Production Order", "Location",
                "Expected Heads", "Received Heads", "Variance Heads",
                "Expected Weight (kg)", "Received Weight (kg)", "Variance Weight (kg)",
                "Confirmed By", "Discrepancy Summary"
        );
        List<List<Object>> hRows = new ArrayList<>();
        for (BirdStockReceiptResponse r : report.getHandoverDiscrepancies()) {
            hRows.add(Arrays.asList(
                    r.getReceiptNumber(), r.getReceiptDate(),
                    r.getReceiptType() != null ? r.getReceiptType().name() : "",
                    r.getProductionOrderNumber(), r.getDestinationLocationName(),
                    r.getTotalExpectedHeads(), r.getTotalReceivedHeads(), r.getTotalVarianceHeads(),
                    r.getTotalExpectedWeightKg(), r.getTotalReceivedWeightKg(), r.getTotalVarianceWeightKg(),
                    r.getConfirmedByName(), r.getDiscrepancySummary()
            ));
        }

        // Sheet 2: Physical Count Discrepancies
        List<String> cHeaders = Arrays.asList(
                "Count #", "Date", "Category", "Location", "Status",
                "Total Variance Heads", "Total Variance Weight (kg)", "Counted By", "Remarks"
        );
        List<List<Object>> cRows = new ArrayList<>();
        for (BirdStockCountResponse c : report.getCountDiscrepancies()) {
            cRows.add(Arrays.asList(
                    c.getCountNumber(), c.getCountDate(), c.getStockCategory(),
                    c.getLocationName() != null ? c.getLocationName() : "All Locations",
                    c.getStatus() != null ? c.getStatus().name() : "",
                    c.getTotalVarianceHeads(), c.getTotalVarianceWeightKg(),
                    c.getCountedByName(), c.getRemarks()
            ));
        }

        // Sheet 3: Stock Adjustments
        List<String> aHeaders = Arrays.asList(
                "Adjustment #", "Requested At", "Product", "Location", "Reason",
                "Heads Adj", "Weight Adj (kg)", "Status", "Requested By", "Approved By", "Comments"
        );
        List<List<Object>> aRows = new ArrayList<>();
        for (BirdStockAdjustmentResponse a : report.getAdjustments()) {
            aRows.add(Arrays.asList(
                    a.getAdjustmentNumber(), a.getRequestedAt(), a.getProductName(), a.getLocationName(),
                    a.getAdjustmentReason() != null ? a.getAdjustmentReason().name() : "",
                    a.getHeadsAdjustment(), a.getWeightKgAdjustment(),
                    a.getStatus() != null ? a.getStatus().name() : "",
                    a.getRequestedByName(), a.getApprovedByName(), a.getApprovalComments()
            ));
        }

        return ExcelExportUtil.buildWorkbook(Arrays.asList(
                new ExcelExportUtil.SheetDefinition("Handover Discrepancies", "Bird Stock Custody — Handover & Receipt Discrepancies", meta, hHeaders, hRows, null),
                new ExcelExportUtil.SheetDefinition("Count Discrepancies", "Bird Stock Custody — Physical Count Discrepancies", meta, cHeaders, cRows, null),
                new ExcelExportUtil.SheetDefinition("Stock Adjustments", "Bird Stock Custody — Adjustments & Approvals", meta, aHeaders, aRows, null)
        ));
    }

    // =========================================================================
    // 4. PHASE 10H REPORTS: DAILY LIVE, DAILY DRESSED, FCA DISPOSITION,
    //    MARINATION CURING HISTORY, AND DISPATCH REPORT (+ EXCEL EXPORTS)
    // =========================================================================

    @Transactional(readOnly = true)
    public BirdStockCustodyReportsDto.DailyCustodySummaryReportResponse getDailyLiveCustodyReport(
            LocalDate startDate, LocalDate endDate, HttpServletRequest request) {
        return getDailyCustodySummary(startDate, endDate, BirdStockCategory.LIVE_CHICKEN, request);
    }

    @Transactional(readOnly = true)
    public byte[] exportDailyLiveCustodyExcel(LocalDate startDate, LocalDate endDate, HttpServletRequest request) {
        return exportDailyCustodySummaryExcel(startDate, endDate, BirdStockCategory.LIVE_CHICKEN, request);
    }

    @Transactional(readOnly = true)
    public BirdStockCustodyReportsDto.DailyCustodySummaryReportResponse getDailyDressedCustodyReport(
            LocalDate startDate, LocalDate endDate, HttpServletRequest request) {
        return getDailyCustodySummary(startDate, endDate, BirdStockCategory.DRESSED_CHICKEN, request);
    }

    @Transactional(readOnly = true)
    public byte[] exportDailyDressedCustodyExcel(LocalDate startDate, LocalDate endDate, HttpServletRequest request) {
        return exportDailyCustodySummaryExcel(startDate, endDate, BirdStockCategory.DRESSED_CHICKEN, request);
    }

    @Transactional(readOnly = true)
    public FcaMarinationReportsDto.FcaDispositionReportResponse getFcaDispositionReport(
            LocalDate startDate, LocalDate endDate, HttpServletRequest request) {
        currentUserResolver.requireCustodyViewAccess(request, "Generating FCA disposition report");
        LocalDate effEnd = endDate != null ? endDate : LocalDate.now();
        LocalDate effStart = startDate != null ? startDate : effEnd.minusDays(29);

        List<FcaAllocation> allocations = fcaAllocationRepository != null
                ? fcaAllocationRepository.findByAllocationDateBetweenOrderByAllocationDateDescRecordedAtDesc(effStart, effEnd)
                : Collections.emptyList();

        FcaMarinationReportsDto.FcaDispositionReportResponse report = new FcaMarinationReportsDto.FcaDispositionReportResponse();
        report.setStartDate(effStart);
        report.setEndDate(effEnd);
        report.setTotalAllocations(allocations.size());

        int directH = 0, marH = 0, confirmed = 0, pending = 0;
        BigDecimal directW = BigDecimal.ZERO, marW = BigDecimal.ZERO;
        List<FcaMarinationReportsDto.FcaDispositionReportResponse.Row> rows = new ArrayList<>();

        for (FcaAllocation a : allocations) {
            int h = safeInt(a.getFcaHeads());
            BigDecimal w = safeDec(a.getFcaWeightKg());
            if (a.getDestination() == FcaDestination.DIRECT_DISPATCH) {
                directH += h;
                directW = directW.add(w);
            } else {
                marH += h;
                marW = marW.add(w);
            }
            if (a.getStatus() == FcaAllocationStatus.CONFIRMED_IN_CUSTODY) confirmed++;
            else if (a.getStatus() != FcaAllocationStatus.CANCELLED) pending++;

            FcaMarinationReportsDto.FcaDispositionReportResponse.Row row = new FcaMarinationReportsDto.FcaDispositionReportResponse.Row();
            row.setId(a.getId());
            row.setAllocationNumber(a.getAllocationNumber());
            row.setAllocationDate(a.getAllocationDate());
            row.setProductionOrderNumber(a.getProductionOrder() != null ? a.getProductionOrder().getOrderNumber() : "");
            row.setDestination(a.getDestination());
            row.setFcaHeads(h);
            row.setFcaWeightKg(w);
            row.setStatus(a.getStatus());
            row.setHandoverReceiptNumber(a.getHandoverReceipt() != null ? a.getHandoverReceipt().getReceiptNumber() : "");
            row.setHoldingLocationName(a.getHoldingLocation() != null ? a.getHoldingLocation().getLocationName() : "");
            row.setRecordedByName(formatEmployeeName(a.getRecordedBy()));
            row.setRemarks(a.getRemarks());
            rows.add(row);
        }

        report.setDirectDispatchHeads(directH);
        report.setDirectDispatchWeightKg(directW);
        report.setMarinationHeads(marH);
        report.setMarinationWeightKg(marW);
        report.setTotalFcaHeads(directH + marH);
        report.setTotalFcaWeightKg(directW.add(marW));
        report.setConfirmedCount(confirmed);
        report.setPendingCount(pending);
        report.setRows(rows);
        return report;
    }

    @Transactional(readOnly = true)
    public byte[] exportFcaDispositionExcel(LocalDate startDate, LocalDate endDate, HttpServletRequest request) {
        FcaMarinationReportsDto.FcaDispositionReportResponse report = getFcaDispositionReport(startDate, endDate, request);

        Map<String, String> meta = new LinkedHashMap<>();
        meta.put("Period", report.getStartDate() + " to " + report.getEndDate());
        meta.put("Total Allocations", String.valueOf(report.getTotalAllocations()));
        meta.put("Direct Dispatch", report.getDirectDispatchHeads() + " heads / " + report.getDirectDispatchWeightKg() + " kg");
        meta.put("Marination", report.getMarinationHeads() + " heads / " + report.getMarinationWeightKg() + " kg");

        List<String> headers = Arrays.asList(
                "Allocation #", "Date", "Production Order", "Destination",
                "FCA Heads", "FCA Weight (kg)", "Status",
                "Handover Receipt #", "Holding Room", "Recorded By", "Remarks"
        );
        List<List<Object>> rows = new ArrayList<>();
        for (FcaMarinationReportsDto.FcaDispositionReportResponse.Row r : report.getRows()) {
            rows.add(Arrays.asList(
                    r.getAllocationNumber(), r.getAllocationDate(), r.getProductionOrderNumber(),
                    r.getDestination() != null ? r.getDestination().name() : "",
                    r.getFcaHeads(), r.getFcaWeightKg(),
                    r.getStatus() != null ? r.getStatus().name() : "",
                    r.getHandoverReceiptNumber(), r.getHoldingLocationName(),
                    r.getRecordedByName(), r.getRemarks()
            ));
        }
        List<Object> totalRow = Arrays.asList(
                "TOTAL", "", "", "",
                report.getTotalFcaHeads(), report.getTotalFcaWeightKg(), "", "", "", "", ""
        );
        ExcelExportUtil.SheetDefinition sheet = new ExcelExportUtil.SheetDefinition(
                "FCA Disposition",
                "MS Tinio Food Plant — FCA Disposition Report (Direct Dispatch vs Marination)",
                meta, headers, rows, totalRow
        );
        return ExcelExportUtil.buildWorkbook(Collections.singletonList(sheet));
    }

    @Transactional(readOnly = true)
    public FcaMarinationReportsDto.MarinationHistoryReportResponse getMarinationHistoryReport(
            LocalDate startDate, LocalDate endDate, HttpServletRequest request) {
        currentUserResolver.requireCustodyViewAccess(request, "Generating marination curing history report");
        LocalDate effEnd = endDate != null ? endDate : LocalDate.now();
        LocalDate effStart = startDate != null ? startDate : effEnd.minusDays(29);

        List<MarinationBatch> batches = marinationBatchRepository != null
                ? marinationBatchRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(
                        effStart.atStartOfDay(), effEnd.atTime(23, 59, 59))
                : Collections.emptyList();

        FcaMarinationReportsDto.MarinationHistoryReportResponse report = new FcaMarinationReportsDto.MarinationHistoryReportResponse();
        report.setStartDate(effStart);
        report.setEndDate(effEnd);
        report.setTotalBatches(batches.size());

        int tumbler = 0, rubbed = 0, released = 0, active = 0, early = 0;
        int initH = 0, relH = 0, discH = 0;
        BigDecimal initW = BigDecimal.ZERO, relW = BigDecimal.ZERO, discW = BigDecimal.ZERO;
        List<FcaMarinationReportsDto.MarinationHistoryReportResponse.Row> rows = new ArrayList<>();

        for (MarinationBatch b : batches) {
            if (b.getMarinationMethod() == MarinationMethod.TUMBLER_PREPARATION) tumbler++;
            else if (b.getMarinationMethod() == MarinationMethod.RUBBED_MARINATION) rubbed++;

            if (b.getStatus() == MarinationBatchStatus.RELEASED) released++;
            else if (b.getStatus() == MarinationBatchStatus.CURING || b.getStatus() == MarinationBatchStatus.READY_FOR_RELEASE) active++;

            if (Boolean.TRUE.equals(b.getIsEarlyRelease())) early++;

            int ih = safeInt(b.getInitialHeads());
            BigDecimal iw = safeDec(b.getInitialWeightKg());
            initH += ih;
            initW = initW.add(iw);

            if (b.getReleasedHeads() != null) relH += b.getReleasedHeads();
            if (b.getReleasedWeightKg() != null) relW = relW.add(b.getReleasedWeightKg());
            discH += safeInt(b.getDiscrepancyHeads());
            discW = discW.add(safeDec(b.getDiscrepancyWeightKg()));

            FcaMarinationReportsDto.MarinationHistoryReportResponse.Row row = new FcaMarinationReportsDto.MarinationHistoryReportResponse.Row();
            row.setId(b.getId());
            row.setBatchNumber(b.getBatchNumber());
            row.setProductionOrderNumber(b.getProductionOrder() != null ? b.getProductionOrder().getOrderNumber() : "");
            row.setFcaAllocationNumber(b.getFcaAllocation() != null ? b.getFcaAllocation().getAllocationNumber() : "");
            row.setLocationName(b.getLocation() != null ? b.getLocation().getLocationName() : "");
            row.setMarinationMethod(b.getMarinationMethod());
            row.setCuringDurationHours(safeInt(b.getCuringDurationHours()));
            row.setNextProcess(b.getNextProcess());
            row.setStatus(b.getStatus());
            row.setInitialHeads(ih);
            row.setInitialWeightKg(iw);
            row.setReleasedHeads(b.getReleasedHeads());
            row.setReleasedWeightKg(b.getReleasedWeightKg());
            row.setDiscrepancyHeads(safeInt(b.getDiscrepancyHeads()));
            row.setDiscrepancyWeightKg(safeDec(b.getDiscrepancyWeightKg()));
            row.setCuringStartedAt(b.getCuringStartedAt());
            row.setRequiredCompletionAt(b.getRequiredCompletionAt());
            row.setCuringCompletedAt(b.getCuringCompletedAt());
            row.setReleasedAt(b.getReleasedAt());
            row.setEarlyRelease(Boolean.TRUE.equals(b.getIsEarlyRelease()));
            row.setEarlyReleaseReason(b.getEarlyReleaseReason());
            row.setEarlyReleaseAuthorizedByName(formatEmployeeName(b.getEarlyReleaseAuthorizedBy()));
            row.setReleaseDestination(b.getReleaseDestination());
            rows.add(row);
        }

        report.setTumblerPrepCount(tumbler);
        report.setRubbedMarinationCount(rubbed);
        report.setReleasedCount(released);
        report.setActiveCuringCount(active);
        report.setEarlyReleaseCount(early);
        report.setTotalInitialHeads(initH);
        report.setTotalInitialWeightKg(initW);
        report.setTotalReleasedHeads(relH);
        report.setTotalReleasedWeightKg(relW);
        report.setTotalDiscrepancyHeads(discH);
        report.setTotalDiscrepancyWeightKg(discW);
        report.setRows(rows);
        return report;
    }

    @Transactional(readOnly = true)
    public byte[] exportMarinationHistoryExcel(LocalDate startDate, LocalDate endDate, HttpServletRequest request) {
        FcaMarinationReportsDto.MarinationHistoryReportResponse report = getMarinationHistoryReport(startDate, endDate, request);

        Map<String, String> meta = new LinkedHashMap<>();
        meta.put("Period", report.getStartDate() + " to " + report.getEndDate());
        meta.put("Total Batches", String.valueOf(report.getTotalBatches()));
        meta.put("Tumbler Prep (6h)", String.valueOf(report.getTumblerPrepCount()));
        meta.put("Rubbed Marination (8h)", String.valueOf(report.getRubbedMarinationCount()));
        meta.put("Early Releases", String.valueOf(report.getEarlyReleaseCount()));

        List<String> headers = Arrays.asList(
                "Batch #", "Production Order", "FCA Allocation #", "Holding Room",
                "Method", "Duration (h)", "Status",
                "Initial Heads", "Initial Weight (kg)",
                "Released Heads", "Released Weight (kg)",
                "Var Heads", "Var Weight (kg)",
                "Curing Started", "Required Completion", "Released At",
                "Early Release?", "Authorized By", "Early Release Reason", "Destination"
        );
        List<List<Object>> rows = new ArrayList<>();
        for (FcaMarinationReportsDto.MarinationHistoryReportResponse.Row r : report.getRows()) {
            rows.add(Arrays.asList(
                    r.getBatchNumber(), r.getProductionOrderNumber(), r.getFcaAllocationNumber(), r.getLocationName(),
                    r.getMarinationMethod() != null ? r.getMarinationMethod().name() : "",
                    r.getCuringDurationHours(),
                    r.getStatus() != null ? r.getStatus().name() : "",
                    r.getInitialHeads(), r.getInitialWeightKg(),
                    r.getReleasedHeads(), r.getReleasedWeightKg(),
                    r.getDiscrepancyHeads(), r.getDiscrepancyWeightKg(),
                    r.getCuringStartedAt(), r.getRequiredCompletionAt(), r.getReleasedAt(),
                    r.isEarlyRelease() ? "YES" : "NO",
                    r.getEarlyReleaseAuthorizedByName(), r.getEarlyReleaseReason(), r.getReleaseDestination()
            ));
        }
        List<Object> totalRow = Arrays.asList(
                "TOTAL", "", "", "", "", "", "",
                report.getTotalInitialHeads(), report.getTotalInitialWeightKg(),
                report.getTotalReleasedHeads(), report.getTotalReleasedWeightKg(),
                report.getTotalDiscrepancyHeads(), report.getTotalDiscrepancyWeightKg(),
                "", "", "", "", "", "", ""
        );
        ExcelExportUtil.SheetDefinition sheet = new ExcelExportUtil.SheetDefinition(
                "Marination History",
                "MS Tinio Food Plant — Marination Batch & Curing History Report",
                meta, headers, rows, totalRow
        );
        return ExcelExportUtil.buildWorkbook(Collections.singletonList(sheet));
    }

    @Transactional(readOnly = true)
    public FcaMarinationReportsDto.DispatchReportResponse getDispatchReport(
            LocalDate startDate, LocalDate endDate, HttpServletRequest request) {
        currentUserResolver.requireCustodyViewAccess(request, "Generating bird stock dispatch report");
        LocalDate effEnd = endDate != null ? endDate : LocalDate.now();
        LocalDate effStart = startDate != null ? startDate : effEnd.minusDays(29);

        List<BirdStockRelease> dispatches = releaseRepository
                .findByReleaseTypeAndReleaseDateBetweenOrderByReleaseDateDescReleasedAtDesc(
                        BirdStockReleaseType.CUSTOMER_DISPATCH, effStart, effEnd);

        FcaMarinationReportsDto.DispatchReportResponse report = new FcaMarinationReportsDto.DispatchReportResponse();
        report.setStartDate(effStart);
        report.setEndDate(effEnd);
        report.setTotalDispatches(dispatches.size());

        int totalH = 0;
        BigDecimal totalW = BigDecimal.ZERO;
        List<FcaMarinationReportsDto.DispatchReportResponse.Row> rows = new ArrayList<>();

        for (BirdStockRelease rel : dispatches) {
            int relH = 0;
            BigDecimal relW = BigDecimal.ZERO;
            List<String> prodLabels = new ArrayList<>();
            if (rel.getDetails() != null) {
                for (BirdStockReleaseDetail d : rel.getDetails()) {
                    relH += safeInt(d.getHeadsReleased());
                    relW = relW.add(safeDec(d.getWeightKgReleased()));
                    if (d.getProduct() != null) {
                        prodLabels.add(d.getProduct().getProductName() + " (" + safeInt(d.getHeadsReleased()) + " hd / " + safeDec(d.getWeightKgReleased()) + " kg)");
                    }
                }
            }
            totalH += relH;
            totalW = totalW.add(relW);

            FcaMarinationReportsDto.DispatchReportResponse.Row row = new FcaMarinationReportsDto.DispatchReportResponse.Row();
            row.setId(rel.getId());
            row.setReleaseNumber(rel.getReleaseNumber());
            row.setReleaseDate(rel.getReleaseDate());
            row.setDispatchReference(rel.getDispatchReference());
            row.setRecipientName(rel.getRecipientName());
            row.setDestination(rel.getDestination());
            row.setTruckPlateNumber(rel.getTruckPlateNumber());
            row.setSourceLocationName(rel.getSourceLocation() != null ? rel.getSourceLocation().getLocationName() : "");
            row.setProductSummary(String.join("; ", prodLabels));
            row.setHeadsDispatched(relH);
            row.setWeightKgDispatched(relW);
            row.setAuthorizedBy(rel.getAuthorizedBy());
            row.setReleasedByName(formatEmployeeName(rel.getReleasedBy()));
            row.setReleasedAt(rel.getReleasedAt());
            row.setRemarks(rel.getRemarks());
            rows.add(row);
        }

        report.setTotalDispatchedHeads(totalH);
        report.setTotalDispatchedWeightKg(totalW);
        report.setRows(rows);
        return report;
    }

    @Transactional(readOnly = true)
    public byte[] exportDispatchReportExcel(LocalDate startDate, LocalDate endDate, HttpServletRequest request) {
        FcaMarinationReportsDto.DispatchReportResponse report = getDispatchReport(startDate, endDate, request);

        Map<String, String> meta = new LinkedHashMap<>();
        meta.put("Period", report.getStartDate() + " to " + report.getEndDate());
        meta.put("Total Dispatches", String.valueOf(report.getTotalDispatches()));
        meta.put("Total Heads Dispatched", String.valueOf(report.getTotalDispatchedHeads()));
        meta.put("Total Weight Dispatched (kg)", report.getTotalDispatchedWeightKg().toString());

        List<String> headers = Arrays.asList(
                "Release #", "Dispatch Date", "Dispatch Ref", "Recipient / Customer",
                "Destination", "Truck Plate", "Source Location", "Products",
                "Heads Dispatched", "Weight Dispatched (kg)", "Authorized By", "Released By", "Remarks"
        );
        List<List<Object>> rows = new ArrayList<>();
        for (FcaMarinationReportsDto.DispatchReportResponse.Row r : report.getRows()) {
            rows.add(Arrays.asList(
                    r.getReleaseNumber(), r.getReleaseDate(), r.getDispatchReference(), r.getRecipientName(),
                    r.getDestination(), r.getTruckPlateNumber(), r.getSourceLocationName(), r.getProductSummary(),
                    r.getHeadsDispatched(), r.getWeightKgDispatched(), r.getAuthorizedBy(),
                    r.getReleasedByName(), r.getRemarks()
            ));
        }
        List<Object> totalRow = Arrays.asList(
                "TOTAL", "", "", "", "", "", "", "",
                report.getTotalDispatchedHeads(), report.getTotalDispatchedWeightKg(), "", "", ""
        );
        ExcelExportUtil.SheetDefinition sheet = new ExcelExportUtil.SheetDefinition(
                "Dispatches",
                "MS Tinio Food Plant — Dressed & FCA Bird Stock Dispatch Report",
                meta, headers, rows, totalRow
        );
        return ExcelExportUtil.buildWorkbook(Collections.singletonList(sheet));
    }

    private int safeInt(Integer v) { return v != null ? v : 0; }
    private BigDecimal safeDec(BigDecimal v) { return v != null ? v : BigDecimal.ZERO; }
    private String formatEmployeeName(Employees e) {
        if (e == null) return "";
        return ((e.getFirstName() != null ? e.getFirstName() : "") + " " + (e.getLastName() != null ? e.getLastName() : "")).trim();
    }
}
