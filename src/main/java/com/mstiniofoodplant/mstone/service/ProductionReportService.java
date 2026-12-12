package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.DowntimeCategorySummaryDto;
import com.mstiniofoodplant.mstone.dto.production.OrderQaSummaryResponse;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProductionReportService {

    private final ProductionOrderRepository orderRepository;
    private final LiveChickenReceiptRepository receiptRepository;
    private final ProductionHourlyLogRepository hourlyLogRepository;
    private final ProductionDowntimeEventRepository downtimeRepository;
    private final ProductionQaInspectionRepository qaInspectionRepository;
    private final ProductionOutputRepository outputRepository;
    private final ProductionQaService qaService;
    private final CurrentUserResolver currentUserResolver;

    public ProductionReportService(
            ProductionOrderRepository orderRepository,
            LiveChickenReceiptRepository receiptRepository,
            ProductionHourlyLogRepository hourlyLogRepository,
            ProductionDowntimeEventRepository downtimeRepository,
            ProductionQaInspectionRepository qaInspectionRepository,
            ProductionOutputRepository outputRepository,
            ProductionQaService qaService,
            CurrentUserResolver currentUserResolver) {
        this.orderRepository = orderRepository;
        this.receiptRepository = receiptRepository;
        this.hourlyLogRepository = hourlyLogRepository;
        this.downtimeRepository = downtimeRepository;
        this.qaInspectionRepository = qaInspectionRepository;
        this.outputRepository = outputRepository;
        this.qaService = qaService;
        this.currentUserResolver = currentUserResolver;
    }

    /**
     * Report 1: Daily Production Report
     */
    @Transactional(readOnly = true)
    public DailyProductionReportResponse getDailyProductionReport(
            ProductionReportFilter filter,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Generating daily production report");

        LocalDate[] range = resolveDateRange(filter, 29);
        List<ProductionOrder> orders = resolveFilteredOrders(filter, range[0], range[1]);

        DailyProductionReportResponse report = new DailyProductionReportResponse();
        report.setStartDate(range[0]);
        report.setEndDate(range[1]);

        int totalTarget = 0;
        int totalProcessed = 0;
        BigDecimal totalLiveWeight = BigDecimal.ZERO;
        BigDecimal totalDressedWeight = BigDecimal.ZERO;
        BigDecimal totalSaleableWeight = BigDecimal.ZERO;
        int totalRegular = 0;
        int totalFcb = 0;
        int totalFcc = 0;
        int totalCondemned = 0;
        int totalDowntime = 0;

        List<DailyProductionReportResponse.DailyProductionRow> rows = new ArrayList<>();

        for (ProductionOrder order : orders) {
            int target = safeInt(order.getTargetHeads());
            int processed = qaService.resolveDailyProcessedHeads(order);
            int downtimeMins = downtimeRepository.sumDurationMinutesByProductionOrderId(order.getId());

            Optional<ProductionOutput> outputOpt = outputRepository.findByProductionOrderId(order.getId());
            OrderQaSummaryResponse qaSummary = qaService.getOrderQaSummary(order.getId(), httpRequest);

            int fcbHeads = qaSummary != null ? safeInt(qaSummary.getTotalFcbHeads()) : 0;
            int fccHeads = qaSummary != null ? safeInt(qaSummary.getTotalFccHeads()) : 0;
            int condemnedHeads = qaSummary != null ? safeInt(qaSummary.getTotalFullyCondemnedHeads()) : 0;

            BigDecimal liveWt = BigDecimal.ZERO;
            BigDecimal dressedWt = BigDecimal.ZERO;
            BigDecimal saleableWt = BigDecimal.ZERO;
            BigDecimal dressingYield = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            BigDecimal saleableYield = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            int regularHeads = 0;
            boolean hasOutput = false;
            boolean reconciled = false;

            if (outputOpt.isPresent()) {
                ProductionOutput out = outputOpt.get();
                hasOutput = true;
                reconciled = Boolean.TRUE.equals(out.getIsReconciled());
                liveWt = safeBigDecimal(out.getLiveWeightProcessedKg());
                dressedWt = safeBigDecimal(out.getDressedWeightKg());
                saleableWt = safeBigDecimal(out.getRegularWholeWeightKg())
                        .add(safeBigDecimal(out.getFcbWeightKg()))
                        .add(safeBigDecimal(out.getFccRecoveredWeightKg()));
                dressingYield = out.getDressingYieldPercent() != null
                        ? out.getDressingYieldPercent()
                        : calculateYieldPercent(dressedWt, liveWt);
                saleableYield = out.getSaleableProductYieldPercent() != null
                        ? out.getSaleableProductYieldPercent()
                        : calculateYieldPercent(saleableWt, liveWt);
                regularHeads = safeInt(out.getRegularWholeHeads());
                if (out.getFcbHeads() != null && out.getFcbHeads() > 0) fcbHeads = out.getFcbHeads();
                if (out.getFccHeads() != null && out.getFccHeads() > 0) fccHeads = out.getFccHeads();
                if (out.getFullyCondemnedHeads() != null && out.getFullyCondemnedHeads() > 0) condemnedHeads = out.getFullyCondemnedHeads();
            }

            DailyProductionReportResponse.DailyProductionRow row = new DailyProductionReportResponse.DailyProductionRow();
            row.setProductionOrderId(order.getId());
            row.setOrderNumber(order.getOrderNumber());
            row.setProductionDate(order.getProductionDate());
            row.setProductionLine(order.getProductionLine());
            row.setStatus(order.getStatus());
            row.setLineLeaderName(formatEmployeeName(order.getLineLeader()));
            row.setSupervisorName(formatEmployeeName(order.getSupervisor()));
            row.setTargetHeads(target);
            row.setProcessedHeads(processed);
            row.setTargetAchievementRate(calculatePercentage(processed, target));
            row.setLiveWeightProcessedKg(liveWt.setScale(3, RoundingMode.HALF_UP));
            row.setDressedWeightKg(dressedWt.setScale(3, RoundingMode.HALF_UP));
            row.setDressingYieldPercent(dressingYield);
            row.setSaleableProductYieldPercent(saleableYield);
            row.setRegularWholeHeads(regularHeads);
            row.setFcbHeads(fcbHeads);
            row.setFccHeads(fccHeads);
            row.setFullyCondemnedHeads(condemnedHeads);
            row.setDowntimeMinutes(downtimeMins);
            row.setHasOutputRecord(hasOutput);
            row.setReconciled(reconciled);
            rows.add(row);

            totalTarget += target;
            totalProcessed += processed;
            totalLiveWeight = totalLiveWeight.add(liveWt);
            totalDressedWeight = totalDressedWeight.add(dressedWt);
            totalSaleableWeight = totalSaleableWeight.add(saleableWt);
            totalRegular += regularHeads;
            totalFcb += fcbHeads;
            totalFcc += fccHeads;
            totalCondemned += condemnedHeads;
            totalDowntime += downtimeMins;
        }

        report.setTotalOrders(rows.size());
        report.setTotalTargetHeads(totalTarget);
        report.setTotalProcessedHeads(totalProcessed);
        report.setOverallTargetAchievementRate(calculatePercentage(totalProcessed, totalTarget));
        report.setTotalLiveWeightProcessedKg(totalLiveWeight.setScale(3, RoundingMode.HALF_UP));
        report.setTotalDressedWeightKg(totalDressedWeight.setScale(3, RoundingMode.HALF_UP));
        report.setOverallDressingYieldPercent(calculateYieldPercent(totalDressedWeight, totalLiveWeight));
        report.setOverallSaleableProductYieldPercent(calculateYieldPercent(totalSaleableWeight, totalLiveWeight));
        report.setTotalRegularWholeHeads(totalRegular);
        report.setTotalFcbHeads(totalFcb);
        report.setTotalFccHeads(totalFcc);
        report.setTotalFullyCondemnedHeads(totalCondemned);
        report.setTotalDowntimeMinutes(totalDowntime);
        report.setRows(rows);

        return report;
    }

    /**
     * Report 2: Live Chicken Receiving Report
     */
    @Transactional(readOnly = true)
    public ReceivingReportResponse getReceivingReport(
            ProductionReportFilter filter,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Generating live chicken receiving report");

        LocalDate[] range = resolveDateRange(filter, 29);
        List<ProductionOrder> orders = resolveFilteredOrders(filter, range[0], range[1]);

        ReceivingReportResponse report = new ReceivingReportResponse();
        report.setStartDate(range[0]);
        report.setEndDate(range[1]);

        int totalDelivered = 0;
        int totalDoa = 0;
        BigDecimal totalDoaWeight = BigDecimal.ZERO;
        int totalAccepted = 0;
        int totalDaa = 0;
        BigDecimal totalDaaWeight = BigDecimal.ZERO;
        int totalSmallUnhanged = 0;
        BigDecimal totalSmallUnhangedWeight = BigDecimal.ZERO;
        int totalAvailable = 0;
        BigDecimal totalWeight = BigDecimal.ZERO;

        List<ReceivingReportResponse.ReceivingRow> rows = new ArrayList<>();
        String supplierFilter = normalizeFilterText(filter != null ? filter.getSupplierName() : null);

        for (ProductionOrder order : orders) {
            List<LiveChickenReceipt> receipts = receiptRepository.findByProductionOrderIdOrderByArrivalTimeAsc(order.getId());
            for (LiveChickenReceipt r : receipts) {
                if (!matchesSupplierFilter(r, supplierFilter)) {
                    continue;
                }
                int delivered = safeInt(r.getDeliveredHeads());
                int doa = safeInt(r.getActualDoa());
                BigDecimal doaWt = safeBigDecimal(r.getDoaWeightKg());
                int accepted = safeInt(r.getAcceptedHeads());
                int daa = safeInt(r.getActualDaa());
                BigDecimal daaWt = safeBigDecimal(r.getDaaWeightKg());
                int smallUnhanged = safeInt(r.getSmallUnhangedHeads());
                BigDecimal smallUnhangedWt = safeBigDecimal(r.getSmallUnhangedWeightKg());
                int available = safeInt(r.getAvailableHeads());
                BigDecimal netWt = safeBigDecimal(r.getNetLiveWeightKg());

                ReceivingReportResponse.ReceivingRow row = new ReceivingReportResponse.ReceivingRow();
                row.setReceiptId(r.getId());
                row.setReceivingNumber(r.getReceivingNumber());
                row.setProductionOrderId(order.getId());
                row.setOrderNumber(order.getOrderNumber());
                row.setProductionDate(order.getProductionDate());
                row.setOrderStatus(order.getStatus());
                row.setSupplierName(r.getSupplierName());
                row.setFarmOrigin(r.getFarmOrigin());
                row.setBroilerAddress(r.getBroilerAddress());
                row.setPlateNumber(r.getPlateNumber());
                row.setTripNumber(r.getTripNumber());
                row.setHeadsWithdrawnFromBroiler(r.getHeadsWithdrawnFromBroiler());
                row.setBirdsPerCoop(r.getBirdsPerCoop());
                row.setFeedsWithdrawalTime(r.getFeedsWithdrawalTime());
                row.setBaviDepartureTime(r.getBaviDepartureTime());
                row.setFarmArrivalTime(r.getFarmArrivalTime());
                row.setLoadingStartTime(r.getLoadingStartTime());
                row.setLoadingEndTime(r.getLoadingEndTime());
                row.setFarmDepartureTime(r.getFarmDepartureTime());
                row.setBaviArrivalTime(r.getBaviArrivalTime());
                row.setWeighingTime(r.getWeighingTime());
                row.setHangingTime(r.getHangingTime());
                row.setNumberOfHarvesters(r.getNumberOfHarvesters());
                row.setArrivalTime(r.getArrivalTime());
                row.setDeliveredHeads(delivered);
                row.setActualDoa(doa);
                row.setDoaWeightKg(doaWt.setScale(2, RoundingMode.HALF_UP));
                row.setDoaAllowanceHeads(safeInt(r.getDoaAllowanceHeads()));
                row.setDoaExceeded(Boolean.TRUE.equals(r.getDoaExceeded()));
                row.setAcceptedHeads(accepted);
                row.setActualDaa(daa);
                row.setDaaWeightKg(daaWt.setScale(2, RoundingMode.HALF_UP));
                row.setDaaAllowanceHeads(safeInt(r.getDaaAllowanceHeads()));
                row.setDaaExceeded(Boolean.TRUE.equals(r.getDaaExceeded()));
                row.setSmallUnhangedHeads(smallUnhanged);
                row.setSmallUnhangedWeightKg(smallUnhangedWt.setScale(2, RoundingMode.HALF_UP));
                row.setAvailableHeads(available);
                row.setNetLiveWeightKg(netWt.setScale(2, RoundingMode.HALF_UP));
                row.setAverageLiveWeightKg(r.getAverageLiveWeightKg() != null
                        ? r.getAverageLiveWeightKg()
                        : calculateAverageWeight(netWt, delivered));
                row.setReceivedByName(formatEmployeeName(r.getReceivedBy()));
                rows.add(row);

                totalDelivered += delivered;
                totalDoa += doa;
                totalDoaWeight = totalDoaWeight.add(doaWt);
                totalAccepted += accepted;
                totalDaa += daa;
                totalDaaWeight = totalDaaWeight.add(daaWt);
                totalSmallUnhanged += smallUnhanged;
                totalSmallUnhangedWeight = totalSmallUnhangedWeight.add(smallUnhangedWt);
                totalAvailable += available;
                totalWeight = totalWeight.add(netWt);
            }
        }

        report.setTotalTrucks(rows.size());
        report.setTotalDeliveredHeads(totalDelivered);
        report.setTotalActualDoa(totalDoa);
        report.setTotalDoaWeightKg(totalDoaWeight.setScale(2, RoundingMode.HALF_UP));
        report.setTotalAcceptedHeads(totalAccepted);
        report.setTotalActualDaa(totalDaa);
        report.setTotalDaaWeightKg(totalDaaWeight.setScale(2, RoundingMode.HALF_UP));
        report.setTotalSmallUnhangedHeads(totalSmallUnhanged);
        report.setTotalSmallUnhangedWeightKg(totalSmallUnhangedWeight.setScale(2, RoundingMode.HALF_UP));
        report.setTotalAvailableHeads(totalAvailable);
        report.setTotalNetLiveWeightKg(totalWeight.setScale(2, RoundingMode.HALF_UP));
        report.setAverageLiveWeightKg(calculateAverageWeight(totalWeight, totalDelivered));
        report.setOverallDoaRatePercent(calculatePercentage(totalDoa, totalDelivered));
        report.setOverallDaaRatePercent(calculatePercentage(totalDaa, totalAccepted));
        report.setRows(rows);

        return report;
    }

    /**
     * Report 3: DOA/DAA Mortality Report (per truck and per supplier/farm)
     */
    @Transactional(readOnly = true)
    public DoaDaaReportResponse getDoaDaaReport(
            ProductionReportFilter filter,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Generating DOA/DAA mortality report");

        LocalDate[] range = resolveDateRange(filter, 29);
        List<ProductionOrder> orders = resolveFilteredOrders(filter, range[0], range[1]);

        DoaDaaReportResponse report = new DoaDaaReportResponse();
        report.setStartDate(range[0]);
        report.setEndDate(range[1]);

        int totalDelivered = 0;
        int totalDoa = 0;
        int totalDoaAllowance = 0;
        int doaExceededCount = 0;

        int totalAccepted = 0;
        int totalDaa = 0;
        int totalDaaAllowance = 0;
        int daaExceededCount = 0;

        List<DoaDaaReportResponse.TruckMortalityRow> truckRows = new ArrayList<>();
        Map<String, DoaDaaReportResponse.SupplierMortalitySummary> supplierMap = new LinkedHashMap<>();
        String supplierFilter = normalizeFilterText(filter != null ? filter.getSupplierName() : null);

        for (ProductionOrder order : orders) {
            List<LiveChickenReceipt> receipts = receiptRepository.findByProductionOrderIdOrderByArrivalTimeAsc(order.getId());
            for (LiveChickenReceipt r : receipts) {
                if (!matchesSupplierFilter(r, supplierFilter)) {
                    continue;
                }
                int delivered = safeInt(r.getDeliveredHeads());
                int doa = safeInt(r.getActualDoa());
                int doaAllow = safeInt(r.getDoaAllowanceHeads());
                boolean doaExc = Boolean.TRUE.equals(r.getDoaExceeded());

                int accepted = safeInt(r.getAcceptedHeads());
                int daa = safeInt(r.getActualDaa());
                int daaAllow = safeInt(r.getDaaAllowanceHeads());
                boolean daaExc = Boolean.TRUE.equals(r.getDaaExceeded());
                int available = safeInt(r.getAvailableHeads());

                DoaDaaReportResponse.TruckMortalityRow row = new DoaDaaReportResponse.TruckMortalityRow();
                row.setReceiptId(r.getId());
                row.setReceivingNumber(r.getReceivingNumber());
                row.setOrderNumber(order.getOrderNumber());
                row.setProductionDate(order.getProductionDate());
                row.setSupplierName(r.getSupplierName());
                row.setFarmOrigin(r.getFarmOrigin());
                row.setPlateNumber(r.getPlateNumber());
                row.setDeliveredHeads(delivered);
                row.setDoaAllowanceRate(r.getDoaAllowanceRate());
                row.setDoaAllowanceHeads(doaAllow);
                row.setActualDoa(doa);
                row.setDoaVariance(doa - doaAllow);
                row.setDoaRatePercent(calculatePercentage(doa, delivered));
                row.setDoaExceeded(doaExc);
                row.setAcceptedHeads(accepted);
                row.setDaaAllowanceRate(r.getDaaAllowanceRate());
                row.setDaaAllowanceHeads(daaAllow);
                row.setActualDaa(daa);
                row.setDaaVariance(daa - daaAllow);
                row.setDaaRatePercent(calculatePercentage(daa, accepted));
                row.setDaaExceeded(daaExc);
                row.setAvailableHeads(available);
                truckRows.add(row);

                String supKey = r.getSupplierName() != null ? r.getSupplierName().trim() : "Unknown Supplier";
                DoaDaaReportResponse.SupplierMortalitySummary sup = supplierMap.computeIfAbsent(supKey, k -> {
                    DoaDaaReportResponse.SupplierMortalitySummary s = new DoaDaaReportResponse.SupplierMortalitySummary();
                    s.setSupplierName(k);
                    return s;
                });
                sup.setTruckCount(sup.getTruckCount() + 1);
                sup.setTotalDeliveredHeads(sup.getTotalDeliveredHeads() + delivered);
                sup.setTotalActualDoa(sup.getTotalActualDoa() + doa);
                sup.setTotalDoaAllowanceHeads(sup.getTotalDoaAllowanceHeads() + doaAllow);
                if (doaExc) sup.setDoaExceededTrucks(sup.getDoaExceededTrucks() + 1);
                sup.setTotalAcceptedHeads(sup.getTotalAcceptedHeads() + accepted);
                sup.setTotalActualDaa(sup.getTotalActualDaa() + daa);
                sup.setTotalDaaAllowanceHeads(sup.getTotalDaaAllowanceHeads() + daaAllow);
                if (daaExc) sup.setDaaExceededTrucks(sup.getDaaExceededTrucks() + 1);

                totalDelivered += delivered;
                totalDoa += doa;
                totalDoaAllowance += doaAllow;
                if (doaExc) doaExceededCount++;
                totalAccepted += accepted;
                totalDaa += daa;
                totalDaaAllowance += daaAllow;
                if (daaExc) daaExceededCount++;
            }
        }

        List<DoaDaaReportResponse.SupplierMortalitySummary> supplierSummaries = new ArrayList<>(supplierMap.values());
        for (DoaDaaReportResponse.SupplierMortalitySummary sup : supplierSummaries) {
            sup.setDoaRatePercent(calculatePercentage(sup.getTotalActualDoa(), sup.getTotalDeliveredHeads()));
            sup.setDaaRatePercent(calculatePercentage(sup.getTotalActualDaa(), sup.getTotalAcceptedHeads()));
        }
        supplierSummaries.sort(Comparator.comparingDouble(DoaDaaReportResponse.SupplierMortalitySummary::getDoaRatePercent).reversed());

        report.setTotalTrucks(truckRows.size());
        report.setTotalDeliveredHeads(totalDelivered);
        report.setTotalActualDoa(totalDoa);
        report.setTotalDoaAllowanceHeads(totalDoaAllowance);
        report.setOverallDoaRatePercent(calculatePercentage(totalDoa, totalDelivered));
        report.setDoaExceededTrucksCount(doaExceededCount);
        report.setTotalAcceptedHeads(totalAccepted);
        report.setTotalActualDaa(totalDaa);
        report.setTotalDaaAllowanceHeads(totalDaaAllowance);
        report.setOverallDaaRatePercent(calculatePercentage(totalDaa, totalAccepted));
        report.setDaaExceededTrucksCount(daaExceededCount);
        report.setSupplierSummaries(supplierSummaries);
        report.setTruckRows(truckRows);

        return report;
    }

    /**
     * Report 4: Hourly Production Report
     */
    @Transactional(readOnly = true)
    public HourlyProductionReportResponse getHourlyProductionReport(
            ProductionReportFilter filter,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Generating hourly production report");

        LocalDate[] range = resolveDateRange(filter, 29);
        List<ProductionOrder> orders = resolveFilteredOrders(filter, range[0], range[1]);

        HourlyProductionReportResponse report = new HourlyProductionReportResponse();
        report.setStartDate(range[0]);
        report.setEndDate(range[1]);

        int operatingLogs = 0;
        int breakLogs = 0;
        int stoppedLogs = 0;
        int totalTarget = 0;
        int totalActual = 0;

        List<HourlyProductionReportResponse.HourlyRow> rows = new ArrayList<>();

        for (ProductionOrder order : orders) {
            List<ProductionHourlyLog> logs = hourlyLogRepository.findByProductionOrderIdOrderByStartTimeAsc(order.getId());
            for (ProductionHourlyLog l : logs) {
                int target = safeInt(l.getTargetHeads());
                int actual = safeInt(l.getActualHeads());
                int variance = actual - target;
                double rate = l.getTargetAchievementRate() != null
                        ? l.getTargetAchievementRate().doubleValue()
                        : calculatePercentage(actual, target);

                HourlyProductionReportResponse.HourlyRow row = new HourlyProductionReportResponse.HourlyRow();
                row.setLogId(l.getId());
                row.setProductionOrderId(order.getId());
                row.setOrderNumber(order.getOrderNumber());
                row.setProductionDate(order.getProductionDate());
                row.setOrderStatus(order.getStatus());
                row.setTimeSlotLabel(l.getTimeSlotLabel());
                row.setStartTime(l.getStartTime());
                row.setEndTime(l.getEndTime());
                row.setTargetHeads(target);
                row.setActualHeads(actual);
                row.setVarianceHeads(variance);
                row.setAchievementRatePercent(rate);
                row.setLogStatus(l.getStatus());
                row.setRecordedByName(formatEmployeeName(l.getRecordedBy()));
                row.setRemarks(l.getRemarks());
                rows.add(row);

                if (l.getStatus() == HourlyLogStatus.RECORDED) {
                    operatingLogs++;
                } else if (l.getStatus() == HourlyLogStatus.BREAK) {
                    breakLogs++;
                } else if (l.getStatus() == HourlyLogStatus.STOPPED) {
                    stoppedLogs++;
                }
                totalTarget += target;
                totalActual += actual;
            }
        }

        report.setTotalLogs(rows.size());
        report.setOperatingLogsCount(operatingLogs);
        report.setBreakLogsCount(breakLogs);
        report.setStoppedLogsCount(stoppedLogs);
        report.setTotalTargetHeads(totalTarget);
        report.setTotalActualHeads(totalActual);
        report.setTotalVarianceHeads(totalActual - totalTarget);
        report.setOverallAchievementRate(calculatePercentage(totalActual, totalTarget));
        report.setAverageHeadsPerOperatingHour(operatingLogs > 0
                ? BigDecimal.valueOf((double) totalActual / operatingLogs).setScale(2, RoundingMode.HALF_UP).doubleValue()
                : 0.0);
        report.setRows(rows);

        return report;
    }

    /**
     * Report 5: Downtime Report
     */
    @Transactional(readOnly = true)
    public DowntimeReportResponse getDowntimeReport(
            ProductionReportFilter filter,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Generating downtime report");

        LocalDate[] range = resolveDateRange(filter, 29);
        List<ProductionOrder> orders = resolveFilteredOrders(filter, range[0], range[1]);
        UUID categoryFilter = filter != null ? filter.getDowntimeCategoryId() : null;

        DowntimeReportResponse report = new DowntimeReportResponse();
        report.setStartDate(range[0]);
        report.setEndDate(range[1]);

        int totalMinutes = 0;
        List<ProductionDowntimeEvent> matchedEvents = new ArrayList<>();
        List<DowntimeReportResponse.DowntimeRow> rows = new ArrayList<>();

        for (ProductionOrder order : orders) {
            List<ProductionDowntimeEvent> events = downtimeRepository.findByProductionOrderIdOrderByStartTimeAsc(order.getId());
            for (ProductionDowntimeEvent e : events) {
                if (categoryFilter != null && (e.getDowntimeCategory() == null || !categoryFilter.equals(e.getDowntimeCategory().getId()))) {
                    continue;
                }
                matchedEvents.add(e);
                int mins = safeInt(e.getDurationMinutes());
                totalMinutes += mins;

                DowntimeReportResponse.DowntimeRow row = new DowntimeReportResponse.DowntimeRow();
                row.setEventId(e.getId());
                row.setEventNumber(e.getEventNumber());
                row.setProductionOrderId(order.getId());
                row.setOrderNumber(order.getOrderNumber());
                row.setProductionDate(order.getProductionDate());
                row.setOrderStatus(order.getStatus());
                if (e.getDowntimeCategory() != null) {
                    row.setCategoryCode(e.getDowntimeCategory().getCategoryCode());
                    row.setCategoryName(e.getDowntimeCategory().getCategoryName());
                }
                row.setStartTime(e.getStartTime());
                row.setEndTime(e.getEndTime());
                row.setDurationMinutes(mins);
                row.setEquipmentAffected(e.getEquipmentAffected());
                row.setDescription(e.getDescription());
                row.setActionTaken(e.getActionTaken());
                row.setRecordedByName(formatEmployeeName(e.getRecordedBy()));
                rows.add(row);
            }
        }

        report.setTotalIncidents(rows.size());
        report.setTotalDowntimeMinutes(totalMinutes);
        report.setTotalDowntimeFormatted(formatMinutes(totalMinutes));
        report.setAverageIncidentDurationMinutes(rows.isEmpty()
                ? 0.0
                : BigDecimal.valueOf((double) totalMinutes / rows.size()).setScale(2, RoundingMode.HALF_UP).doubleValue());
        report.setCategoryBreakdown(buildDowntimeCategoryBreakdown(matchedEvents, totalMinutes));
        report.setRows(rows);

        return report;
    }

    /**
     * Report 6: QA Defect Report (supports defectReasonId & disposition filtering; prevents double-counting)
     */
    @Transactional(readOnly = true)
    public QaDefectReportResponse getQaDefectReport(
            ProductionReportFilter filter,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Generating QA defect report");

        LocalDate[] range = resolveDateRange(filter, 29);
        List<ProductionOrder> orders = resolveFilteredOrders(filter, range[0], range[1]);
        UUID defectReasonFilter = filter != null ? filter.getDefectReasonId() : null;
        QaProductDisposition dispositionFilter = filter != null ? filter.getDisposition() : null;

        QaDefectReportResponse report = new QaDefectReportResponse();
        report.setStartDate(range[0]);
        report.setEndDate(range[1]);

        int totalUniqueAffected = 0;
        int totalFcb = 0;
        int totalFcc = 0;
        int totalCondemned = 0;

        Map<UUID, QaDefectFrequencyDto> freqMap = new LinkedHashMap<>();
        List<QaDefectReportResponse.QaDefectDetailRow> detailRows = new ArrayList<>();

        for (ProductionOrder order : orders) {
            List<ProductionQaInspection> inspections = qaInspectionRepository.findByProductionOrderIdOrderByInspectedAtAsc(order.getId());
            for (ProductionQaInspection insp : inspections) {
                if (dispositionFilter != null && insp.getDisposition() != dispositionFilter) {
                    continue;
                }
                Set<QaDefectReason> reasons = insp.getDefectReasons() != null ? insp.getDefectReasons() : Collections.emptySet();
                if (defectReasonFilter != null && reasons.stream().noneMatch(r -> defectReasonFilter.equals(r.getId()))) {
                    continue;
                }

                int heads = safeInt(insp.getAffectedHeads());
                // Count unique affected chickens once per inspection batch (even if multiple defect reasons apply)
                totalUniqueAffected += heads;
                if (insp.getDisposition() == QaProductDisposition.FCB) totalFcb += heads;
                else if (insp.getDisposition() == QaProductDisposition.FCC) totalFcc += heads;
                else if (insp.getDisposition() == QaProductDisposition.FULLY_CONDEMNED) totalCondemned += heads;

                List<String> codes = new ArrayList<>();
                List<String> names = new ArrayList<>();
                for (QaDefectReason reason : reasons) {
                    codes.add(reason.getReasonCode());
                    names.add(reason.getReasonName());
                    if (defectReasonFilter == null || defectReasonFilter.equals(reason.getId())) {
                        QaDefectFrequencyDto freq = freqMap.computeIfAbsent(reason.getId(), k ->
                                new QaDefectFrequencyDto(reason.getId(), reason.getReasonCode(), reason.getReasonName(), 0, 0));
                        freq.setOccurrenceBatches(freq.getOccurrenceBatches() + 1);
                        freq.setAffectedHeadsTotal(freq.getAffectedHeadsTotal() + heads);
                    }
                }

                QaDefectReportResponse.QaDefectDetailRow row = new QaDefectReportResponse.QaDefectDetailRow();
                row.setInspectionId(insp.getId());
                row.setInspectionNumber(insp.getInspectionNumber());
                row.setProductionOrderId(order.getId());
                row.setOrderNumber(order.getOrderNumber());
                row.setProductionDate(order.getProductionDate());
                row.setDisposition(insp.getDisposition());
                row.setAffectedHeads(heads);
                row.setConveyorSpeed(insp.getConveyorSpeed());
                row.setScalderTemperature(insp.getScalderTemperature());
                row.setStunnerVoltage(insp.getStunnerVoltage());
                row.setDefectReasonCodes(codes);
                row.setDefectReasonNames(names);
                row.setInspectedByName(formatEmployeeName(insp.getInspectedBy()));
                row.setInspectedAt(insp.getInspectedAt());
                row.setRemarks(insp.getRemarks());
                detailRows.add(row);
            }
        }

        List<QaDefectFrequencyDto> frequencies = new ArrayList<>(freqMap.values());
        frequencies.sort(Comparator.comparingInt(QaDefectFrequencyDto::getAffectedHeadsTotal).reversed());

        report.setTotalInspections(detailRows.size());
        report.setTotalUniqueAffectedHeads(totalUniqueAffected);
        report.setTotalFcbHeads(totalFcb);
        report.setTotalFccHeads(totalFcc);
        report.setTotalFullyCondemnedHeads(totalCondemned);
        report.setDefectFrequencies(frequencies);
        report.setInspectionRows(detailRows);

        return report;
    }

    /**
     * Report 7: FCB/FCC Allowance Report
     */
    @Transactional(readOnly = true)
    public FcbFccAllowanceReportResponse getFcbFccAllowanceReport(
            ProductionReportFilter filter,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Generating FCB/FCC allowance report");

        LocalDate[] range = resolveDateRange(filter, 29);
        List<ProductionOrder> orders = resolveFilteredOrders(filter, range[0], range[1]);

        FcbFccAllowanceReportResponse report = new FcbFccAllowanceReportResponse();
        report.setStartDate(range[0]);
        report.setEndDate(range[1]);

        int totalProcessed = 0;
        int totalFcb = 0;
        int totalFcbAllow = 0;
        int fcbExceededCount = 0;
        int totalFcc = 0;
        int totalFccAllow = 0;
        int fccExceededCount = 0;

        List<FcbFccAllowanceReportResponse.AllowanceRow> rows = new ArrayList<>();

        for (ProductionOrder order : orders) {
            OrderQaSummaryResponse qa = qaService.getOrderQaSummary(order.getId(), httpRequest);
            if (qa == null) continue;

            int processed = safeInt(qa.getDailyProcessedHeads());
            int fcbActual = safeInt(qa.getTotalFcbHeads());
            int fcbAllow = safeInt(qa.getFcbAllowanceHeads());
            boolean fcbExc = Boolean.TRUE.equals(qa.getFcbExceeded());

            int fccActual = safeInt(qa.getTotalFccHeads());
            int fccAllow = safeInt(qa.getFccAllowanceHeads());
            boolean fccExc = Boolean.TRUE.equals(qa.getFccExceeded());

            // Optional disposition filter: if FCB specified, keep orders with FCB activity; if FCC, keep FCC activity
            if (filter != null && filter.getDisposition() == QaProductDisposition.FCB && fcbActual == 0) {
                continue;
            }
            if (filter != null && filter.getDisposition() == QaProductDisposition.FCC && fccActual == 0) {
                continue;
            }

            FcbFccAllowanceReportResponse.AllowanceRow row = new FcbFccAllowanceReportResponse.AllowanceRow();
            row.setProductionOrderId(order.getId());
            row.setOrderNumber(order.getOrderNumber());
            row.setProductionDate(order.getProductionDate());
            row.setStatus(order.getStatus());
            row.setProcessedHeads(processed);
            row.setFcbAllowanceRate(qa.getFcbAllowanceRate());
            row.setFcbAllowanceHeads(fcbAllow);
            row.setActualFcbHeads(fcbActual);
            row.setFcbVarianceHeads(fcbActual - fcbAllow);
            row.setFcbRatePercent(qa.getFcbRatePercent() != null ? qa.getFcbRatePercent() : calculatePercentage(fcbActual, processed));
            row.setFcbExceeded(fcbExc);
            row.setFccAllowanceRate(qa.getFccAllowanceRate());
            row.setFccAllowanceHeads(fccAllow);
            row.setActualFccHeads(fccActual);
            row.setFccVarianceHeads(fccActual - fccAllow);
            row.setFccRatePercent(qa.getFccRatePercent() != null ? qa.getFccRatePercent() : calculatePercentage(fccActual, processed));
            row.setFccExceeded(fccExc);
            rows.add(row);

            totalProcessed += processed;
            totalFcb += fcbActual;
            totalFcbAllow += fcbAllow;
            if (fcbExc) fcbExceededCount++;
            totalFcc += fccActual;
            totalFccAllow += fccAllow;
            if (fccExc) fccExceededCount++;
        }

        report.setTotalOrders(rows.size());
        report.setTotalProcessedHeads(totalProcessed);
        report.setTotalFcbHeads(totalFcb);
        report.setTotalFcbAllowanceHeads(totalFcbAllow);
        report.setOverallFcbRatePercent(calculatePercentage(totalFcb, totalProcessed));
        report.setFcbExceededOrdersCount(fcbExceededCount);
        report.setTotalFccHeads(totalFcc);
        report.setTotalFccAllowanceHeads(totalFccAllow);
        report.setOverallFccRatePercent(calculatePercentage(totalFcc, totalProcessed));
        report.setFccExceededOrdersCount(fccExceededCount);
        report.setRows(rows);

        return report;
    }

    /**
     * Report 8: Condemnation and Recovery Report
     */
    @Transactional(readOnly = true)
    public CondemnationRecoveryReportResponse getCondemnationRecoveryReport(
            ProductionReportFilter filter,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Generating condemnation and recovery report");

        LocalDate[] range = resolveDateRange(filter, 29);
        List<ProductionOrder> orders = resolveFilteredOrders(filter, range[0], range[1]);

        CondemnationRecoveryReportResponse report = new CondemnationRecoveryReportResponse();
        report.setStartDate(range[0]);
        report.setEndDate(range[1]);

        int totalProcessed = 0;
        int totalFccHeads = 0;
        BigDecimal totalFccRecovered = BigDecimal.ZERO;
        BigDecimal totalFccCondemned = BigDecimal.ZERO;
        int totalFullyCondemnedHeads = 0;
        BigDecimal totalFullyCondemnedWt = BigDecimal.ZERO;

        Map<String, BigDecimal> partWeights = new LinkedHashMap<>();
        List<CondemnationRecoveryReportResponse.CondemnationRecoveryRow> rows = new ArrayList<>();

        for (ProductionOrder order : orders) {
            OrderQaSummaryResponse qa = qaService.getOrderQaSummary(order.getId(), httpRequest);
            if (qa == null) continue;

            int processed = safeInt(qa.getDailyProcessedHeads());
            int fccHeads = safeInt(qa.getTotalFccHeads());
            BigDecimal fccRec = safeBigDecimal(qa.getTotalFccRecoveredWeightKg());
            BigDecimal fccCond = safeBigDecimal(qa.getTotalFccCondemnedWeightKg());
            int fullyCondHeads = safeInt(qa.getTotalFullyCondemnedHeads());
            BigDecimal fullyCondWt = safeBigDecimal(qa.getTotalFullyCondemnedWeightKg());
            BigDecimal wasteWt = fccCond.add(fullyCondWt);

            // Aggregate individual recovered chicken parts from FCC inspections
            List<ProductionQaInspection> inspections = qaInspectionRepository.findByProductionOrderIdOrderByInspectedAtAsc(order.getId());
            for (ProductionQaInspection insp : inspections) {
                if (insp.getDisposition() == QaProductDisposition.FCC && insp.getRecoveryDetails() != null) {
                    for (ProductionFccRecoveryDetail detail : insp.getRecoveryDetails()) {
                        String part = detail.getPartName() != null ? detail.getPartName().trim() : "Other Part";
                        partWeights.merge(part, safeBigDecimal(detail.getWeightKg()), BigDecimal::add);
                    }
                }
            }

            BigDecimal fccTotalWt = fccRec.add(fccCond);
            double fccRecoveryRate = calculateYieldPercent(fccRec, fccTotalWt).doubleValue();

            CondemnationRecoveryReportResponse.CondemnationRecoveryRow row =
                    new CondemnationRecoveryReportResponse.CondemnationRecoveryRow();
            row.setProductionOrderId(order.getId());
            row.setOrderNumber(order.getOrderNumber());
            row.setProductionDate(order.getProductionDate());
            row.setStatus(order.getStatus());
            row.setProcessedHeads(processed);
            row.setFccHeads(fccHeads);
            row.setFccRecoveredWeightKg(fccRec.setScale(3, RoundingMode.HALF_UP));
            row.setFccCondemnedWeightKg(fccCond.setScale(3, RoundingMode.HALF_UP));
            row.setFccRecoveryRatePercent(fccRecoveryRate);
            row.setFullyCondemnedHeads(fullyCondHeads);
            row.setFullyCondemnedWeightKg(fullyCondWt.setScale(3, RoundingMode.HALF_UP));
            row.setCondemnationRatePercent(calculatePercentage(fullyCondHeads, processed));
            row.setTotalWasteWeightKg(wasteWt.setScale(3, RoundingMode.HALF_UP));
            rows.add(row);

            totalProcessed += processed;
            totalFccHeads += fccHeads;
            totalFccRecovered = totalFccRecovered.add(fccRec);
            totalFccCondemned = totalFccCondemned.add(fccCond);
            totalFullyCondemnedHeads += fullyCondHeads;
            totalFullyCondemnedWt = totalFullyCondemnedWt.add(fullyCondWt);
        }

        BigDecimal totalPartsWeight = partWeights.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        List<CondemnationRecoveryReportResponse.RecoveredPartSummary> partSummaries = partWeights.entrySet().stream()
                .map(e -> new CondemnationRecoveryReportResponse.RecoveredPartSummary(
                        e.getKey(),
                        e.getValue().setScale(3, RoundingMode.HALF_UP),
                        calculateYieldPercent(e.getValue(), totalPartsWeight).doubleValue()))
                .sorted(Comparator.comparing(CondemnationRecoveryReportResponse.RecoveredPartSummary::getTotalWeightKg).reversed())
                .collect(Collectors.toList());

        report.setTotalOrders(rows.size());
        report.setTotalProcessedHeads(totalProcessed);
        report.setTotalFccHeads(totalFccHeads);
        report.setTotalFccRecoveredWeightKg(totalFccRecovered.setScale(3, RoundingMode.HALF_UP));
        report.setTotalFccCondemnedWeightKg(totalFccCondemned.setScale(3, RoundingMode.HALF_UP));
        report.setOverallFccRecoveryRatePercent(calculateYieldPercent(totalFccRecovered, totalFccRecovered.add(totalFccCondemned)).doubleValue());
        report.setTotalFullyCondemnedHeads(totalFullyCondemnedHeads);
        report.setTotalFullyCondemnedWeightKg(totalFullyCondemnedWt.setScale(3, RoundingMode.HALF_UP));
        report.setOverallCondemnationRatePercent(calculatePercentage(totalFullyCondemnedHeads, totalProcessed));
        report.setTotalCondemnedWasteWeightKg(totalFccCondemned.add(totalFullyCondemnedWt).setScale(3, RoundingMode.HALF_UP));
        report.setRecoveredPartBreakdown(partSummaries);
        report.setRows(rows);

        return report;
    }

    /**
     * Report 9: Monthly Production Summary
     */
    @Transactional(readOnly = true)
    public MonthlyProductionSummaryResponse getMonthlyProductionSummary(
            ProductionReportFilter filter,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Generating monthly production summary report");

        // Default to last 12 months if no range specified
        LocalDate end = (filter != null && filter.getEndDate() != null) ? filter.getEndDate() : LocalDate.now();
        LocalDate start = (filter != null && filter.getStartDate() != null) ? filter.getStartDate() : end.minusMonths(11).withDayOfMonth(1);
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("startDate cannot be after endDate");
        }

        List<ProductionOrder> orders = resolveFilteredOrders(filter, start, end);

        MonthlyProductionSummaryResponse report = new MonthlyProductionSummaryResponse();
        report.setStartDate(start);
        report.setEndDate(end);

        Map<YearMonth, List<ProductionOrder>> byMonth = new TreeMap<>();
        for (ProductionOrder order : orders) {
            if (order.getProductionDate() != null) {
                byMonth.computeIfAbsent(YearMonth.from(order.getProductionDate()), k -> new ArrayList<>()).add(order);
            }
        }

        int grandDays = 0;
        int grandOrders = 0;
        int grandTarget = 0;
        int grandProcessed = 0;
        BigDecimal grandLiveWt = BigDecimal.ZERO;
        BigDecimal grandDressedWt = BigDecimal.ZERO;
        BigDecimal grandSaleableWt = BigDecimal.ZERO;
        int grandDowntime = 0;

        List<MonthlyProductionSummaryResponse.MonthlyRow> rows = new ArrayList<>();

        for (Map.Entry<YearMonth, List<ProductionOrder>> entry : byMonth.entrySet()) {
            YearMonth ym = entry.getKey();
            List<ProductionOrder> monthOrders = entry.getValue();

            Set<LocalDate> distinctDates = new HashSet<>();
            int validatedOrClosed = 0;
            int target = 0;
            int processed = 0;
            int delivered = 0;
            int doa = 0;
            int accepted = 0;
            int daa = 0;
            BigDecimal liveWt = BigDecimal.ZERO;
            BigDecimal dressedWt = BigDecimal.ZERO;
            BigDecimal saleableWt = BigDecimal.ZERO;
            int regular = 0;
            int fcb = 0;
            int fcc = 0;
            int condemned = 0;
            int dtIncidents = 0;
            int dtMinutes = 0;

            for (ProductionOrder order : monthOrders) {
                distinctDates.add(order.getProductionDate());
                if (order.getStatus() == ProductionOrderStatus.VALIDATED || order.getStatus() == ProductionOrderStatus.CLOSED) {
                    validatedOrClosed++;
                }
                target += safeInt(order.getTargetHeads());
                processed += qaService.resolveDailyProcessedHeads(order);

                List<LiveChickenReceipt> receipts = receiptRepository.findByProductionOrderIdOrderByArrivalTimeAsc(order.getId());
                for (LiveChickenReceipt r : receipts) {
                    delivered += safeInt(r.getDeliveredHeads());
                    doa += safeInt(r.getActualDoa());
                    accepted += safeInt(r.getAcceptedHeads());
                    daa += safeInt(r.getActualDaa());
                }

                Optional<ProductionOutput> outputOpt = outputRepository.findByProductionOrderId(order.getId());
                if (outputOpt.isPresent()) {
                    ProductionOutput out = outputOpt.get();
                    liveWt = liveWt.add(safeBigDecimal(out.getLiveWeightProcessedKg()));
                    dressedWt = dressedWt.add(safeBigDecimal(out.getDressedWeightKg()));
                    saleableWt = saleableWt.add(safeBigDecimal(out.getRegularWholeWeightKg())
                            .add(safeBigDecimal(out.getFcbWeightKg()))
                            .add(safeBigDecimal(out.getFccRecoveredWeightKg())));
                    regular += safeInt(out.getRegularWholeHeads());
                }

                OrderQaSummaryResponse qa = qaService.getOrderQaSummary(order.getId(), httpRequest);
                if (qa != null) {
                    fcb += safeInt(qa.getTotalFcbHeads());
                    fcc += safeInt(qa.getTotalFccHeads());
                    condemned += safeInt(qa.getTotalFullyCondemnedHeads());
                }

                dtIncidents += downtimeRepository.countByProductionOrderId(order.getId());
                dtMinutes += downtimeRepository.sumDurationMinutesByProductionOrderId(order.getId());
            }

            MonthlyProductionSummaryResponse.MonthlyRow row = new MonthlyProductionSummaryResponse.MonthlyRow();
            row.setMonth(ym.toString());
            row.setProductionDays(distinctDates.size());
            row.setTotalOrders(monthOrders.size());
            row.setValidatedOrClosedOrders(validatedOrClosed);
            row.setTargetHeads(target);
            row.setProcessedHeads(processed);
            row.setTargetAchievementRate(calculatePercentage(processed, target));
            row.setDeliveredHeads(delivered);
            row.setDoaHeads(doa);
            row.setDoaRatePercent(calculatePercentage(doa, delivered));
            row.setDaaHeads(daa);
            row.setDaaRatePercent(calculatePercentage(daa, accepted));
            row.setLiveWeightProcessedKg(liveWt.setScale(3, RoundingMode.HALF_UP));
            row.setDressedWeightKg(dressedWt.setScale(3, RoundingMode.HALF_UP));
            row.setDressingYieldPercent(calculateYieldPercent(dressedWt, liveWt));
            row.setSaleableProductYieldPercent(calculateYieldPercent(saleableWt, liveWt));
            row.setRegularWholeHeads(regular);
            row.setFcbHeads(fcb);
            row.setFcbRatePercent(calculatePercentage(fcb, processed));
            row.setFccHeads(fcc);
            row.setFccRatePercent(calculatePercentage(fcc, processed));
            row.setFullyCondemnedHeads(condemned);
            row.setCondemnationRatePercent(calculatePercentage(condemned, processed));
            row.setDowntimeIncidents(dtIncidents);
            row.setDowntimeMinutes(dtMinutes);
            rows.add(row);

            grandDays += distinctDates.size();
            grandOrders += monthOrders.size();
            grandTarget += target;
            grandProcessed += processed;
            grandLiveWt = grandLiveWt.add(liveWt);
            grandDressedWt = grandDressedWt.add(dressedWt);
            grandSaleableWt = grandSaleableWt.add(saleableWt);
            grandDowntime += dtMinutes;
        }

        report.setTotalMonths(rows.size());
        report.setTotalProductionDays(grandDays);
        report.setTotalOrders(grandOrders);
        report.setTotalTargetHeads(grandTarget);
        report.setTotalProcessedHeads(grandProcessed);
        report.setOverallTargetAchievementRate(calculatePercentage(grandProcessed, grandTarget));
        report.setTotalLiveWeightProcessedKg(grandLiveWt.setScale(3, RoundingMode.HALF_UP));
        report.setTotalDressedWeightKg(grandDressedWt.setScale(3, RoundingMode.HALF_UP));
        report.setOverallDressingYieldPercent(calculateYieldPercent(grandDressedWt, grandLiveWt));
        report.setOverallSaleableProductYieldPercent(calculateYieldPercent(grandSaleableWt, grandLiveWt));
        report.setTotalDowntimeMinutes(grandDowntime);
        report.setRows(rows);

        return report;
    }

    private LocalDate[] resolveDateRange(ProductionReportFilter filter, int defaultLookbackDays) {
        LocalDate end = (filter != null && filter.getEndDate() != null) ? filter.getEndDate() : LocalDate.now();
        LocalDate start = (filter != null && filter.getStartDate() != null) ? filter.getStartDate() : end.minusDays(defaultLookbackDays);
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("startDate cannot be after endDate");
        }
        return new LocalDate[]{start, end};
    }

    private List<ProductionOrder> resolveFilteredOrders(ProductionReportFilter filter, LocalDate start, LocalDate end) {
        if (filter != null && filter.getOrderId() != null) {
            ProductionOrder order = orderRepository.findById(filter.getOrderId())
                    .orElseThrow(() -> new NoSuchElementException("Production order not found with ID: " + filter.getOrderId()));
            if (filter.getStatus() != null && order.getStatus() != filter.getStatus()) {
                return Collections.emptyList();
            }
            return Collections.singletonList(order);
        }

        List<ProductionOrder> orders = orderRepository.findByProductionDateBetweenOrderByProductionDateDesc(start, end);
        ProductionOrderStatus statusFilter = filter != null ? filter.getStatus() : null;
        if (statusFilter != null) {
            orders = orders.stream()
                    .filter(o -> o.getStatus() == statusFilter)
                    .collect(Collectors.toList());
        }
        return orders;
    }

    private boolean matchesSupplierFilter(LiveChickenReceipt r, String normalizedFilter) {
        if (normalizedFilter == null) return true;
        String supplier = r.getSupplierName() != null ? r.getSupplierName().toLowerCase() : "";
        String farm = r.getFarmOrigin() != null ? r.getFarmOrigin().toLowerCase() : "";
        return supplier.contains(normalizedFilter) || farm.contains(normalizedFilter);
    }

    private String normalizeFilterText(String raw) {
        if (raw == null || raw.trim().isEmpty()) return null;
        return raw.trim().toLowerCase();
    }

    private List<DowntimeCategorySummaryDto> buildDowntimeCategoryBreakdown(
            List<ProductionDowntimeEvent> events,
            int totalMinutes) {
        if (events == null || events.isEmpty()) return Collections.emptyList();
        Map<UUID, DowntimeCategorySummaryDto> map = new HashMap<>();
        for (ProductionDowntimeEvent e : events) {
            ProductionDowntimeCategory cat = e.getDowntimeCategory();
            if (cat == null) continue;
            DowntimeCategorySummaryDto dto = map.computeIfAbsent(cat.getId(), k ->
                    new DowntimeCategorySummaryDto(cat.getId(), cat.getCategoryCode(), cat.getCategoryName(), 0, 0, BigDecimal.ZERO));
            dto.setIncidentCount(dto.getIncidentCount() + 1);
            dto.setTotalMinutes(dto.getTotalMinutes() + safeInt(e.getDurationMinutes()));
        }
        List<DowntimeCategorySummaryDto> list = new ArrayList<>(map.values());
        for (DowntimeCategorySummaryDto dto : list) {
            BigDecimal pct = totalMinutes > 0
                    ? BigDecimal.valueOf((double) dto.getTotalMinutes() * 100.0 / totalMinutes).setScale(2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            dto.setPercentageOfTotalDowntime(pct);
        }
        list.sort(Comparator.comparingInt(DowntimeCategorySummaryDto::getTotalMinutes).reversed());
        return list;
    }

    private String formatEmployeeName(Employees employee) {
        if (employee == null) return null;
        String first = employee.getFirstName() != null ? employee.getFirstName() : "";
        String last = employee.getLastName() != null ? employee.getLastName() : "";
        return (first + " " + last).trim();
    }

    private int safeInt(Integer value) {
        return value != null ? value : 0;
    }

    private BigDecimal safeBigDecimal(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private double calculatePercentage(int numerator, int denominator) {
        if (denominator <= 0) return 0.0;
        return BigDecimal.valueOf(((double) numerator / denominator) * 100.0)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private BigDecimal calculateYieldPercent(BigDecimal numerator, BigDecimal denominator) {
        if (denominator == null || denominator.compareTo(BigDecimal.ZERO) <= 0 || numerator == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return numerator.multiply(BigDecimal.valueOf(100))
                .divide(denominator, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateAverageWeight(BigDecimal totalWeightKg, int heads) {
        if (heads <= 0 || totalWeightKg == null) {
            return BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);
        }
        return totalWeightKg.divide(BigDecimal.valueOf(heads), 3, RoundingMode.HALF_UP);
    }

    private String formatMinutes(int minutes) {
        if (minutes < 60) return minutes + "m";
        int hours = minutes / 60;
        int remaining = minutes % 60;
        return remaining == 0 ? (hours + "h") : (hours + "h " + remaining + "m");
    }
}
