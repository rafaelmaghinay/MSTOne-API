package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.LiveChickenReceiptCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.LiveChickenReceiptResponse;
import com.mstiniofoodplant.mstone.dto.production.LiveChickenReceiptUpdateRequest;
import com.mstiniofoodplant.mstone.dto.production.LiveChickenReceivingSummaryResponse;
import com.mstiniofoodplant.mstone.dto.production.ocr.TallyRowDto;
import com.mstiniofoodplant.mstone.dto.production.ocr.TareRowDto;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.LiveChickenReceipt;
import com.mstiniofoodplant.mstone.model.LiveChickenReceiptTallyRow;
import com.mstiniofoodplant.mstone.model.LiveChickenReceiptTareRow;
import com.mstiniofoodplant.mstone.model.ProductionAuditLog;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.LiveChickenReceiptRepository;
import com.mstiniofoodplant.mstone.repository.LiveChickenReceiptTallyRowRepository;
import com.mstiniofoodplant.mstone.repository.LiveChickenReceiptTareRowRepository;
import com.mstiniofoodplant.mstone.repository.ProductionAuditLogRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import com.mstiniofoodplant.mstone.service.ocr.ReceivingTallyCalculator;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class LiveChickenReceivingService {

    private final LiveChickenReceiptRepository receiptRepository;
    private final ProductionOrderRepository orderRepository;
    private final ProductionAuditLogRepository auditLogRepository;
    private final EmployeesRepository employeesRepository;
    private final CurrentUserResolver currentUserResolver;
    private final LiveChickenReceiptTallyRowRepository tallyRowRepository;
    private final LiveChickenReceiptTareRowRepository tareRowRepository;

    @Autowired
    public LiveChickenReceivingService(
            LiveChickenReceiptRepository receiptRepository,
            ProductionOrderRepository orderRepository,
            ProductionAuditLogRepository auditLogRepository,
            EmployeesRepository employeesRepository,
            CurrentUserResolver currentUserResolver,
            LiveChickenReceiptTallyRowRepository tallyRowRepository,
            LiveChickenReceiptTareRowRepository tareRowRepository) {
        this.receiptRepository = receiptRepository;
        this.orderRepository = orderRepository;
        this.auditLogRepository = auditLogRepository;
        this.employeesRepository = employeesRepository;
        this.currentUserResolver = currentUserResolver;
        this.tallyRowRepository = tallyRowRepository;
        this.tareRowRepository = tareRowRepository;
    }

    LiveChickenReceivingService(
            LiveChickenReceiptRepository receiptRepository,
            ProductionOrderRepository orderRepository,
            ProductionAuditLogRepository auditLogRepository,
            EmployeesRepository employeesRepository,
            CurrentUserResolver currentUserResolver) {
        this(receiptRepository, orderRepository, auditLogRepository, employeesRepository, currentUserResolver, null, null);
    }

    /**
     * Records receiving of a single truck delivery.
     */
    @Transactional
    public LiveChickenReceiptResponse createReceipt(LiveChickenReceiptCreateRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionOperateAccess(httpRequest, "Recording live chicken truck receiving");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionOrder order = orderRepository.findById(request.getProductionOrderId())
                .orElseThrow(() -> new IllegalArgumentException("Production order not found with ID: " + request.getProductionOrderId()));

        if (order.getStatus() == ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException("Cannot add receiving records to a closed production order");
        }

        validateReceivingCounts(
                request.getDeliveredHeads(),
                request.getActualDoa(),
                request.getActualDaa(),
                request.getNetLiveWeightKg());
        validateOptionalNonNegativeCounts(
                request.getBirdsPerCoop(),
                request.getHeadsWithdrawnFromBroiler(),
                request.getNumberOfHarvesters(),
                request.getSmallUnhangedHeads(),
                request.getDoaWeightKg(),
                request.getDaaWeightKg(),
                request.getSmallUnhangedWeightKg());

        int year = order.getProductionDate() != null ? order.getProductionDate().getYear() : LocalDate.now().getYear();
        String receivingNumber = generateReceivingNumber(year);

        LiveChickenReceipt receipt = new LiveChickenReceipt();
        receipt.setReceivingNumber(receivingNumber);
        receipt.setProductionOrder(order);
        receipt.setSupplierName(request.getSupplierName().trim());
        receipt.setFarmOrigin(request.getFarmOrigin() != null ? request.getFarmOrigin().trim() : null);
        receipt.setPlateNumber(request.getPlateNumber().trim().toUpperCase());
        receipt.setDriverName(request.getDriverName() != null ? request.getDriverName().trim() : null);
        receipt.setTruckSealNumber(request.getTruckSealNumber() != null ? request.getTruckSealNumber().trim() : null);
        receipt.setTruckingCompany(request.getTruckingCompany() != null ? request.getTruckingCompany().trim() : null);
        receipt.setHelper1(request.getHelper1() != null ? request.getHelper1().trim() : null);
        receipt.setHelper2(request.getHelper2() != null ? request.getHelper2().trim() : null);
        receipt.setTotalCoops(request.getTotalCoops());
        receipt.setActualCoopsCount(request.getActualCoopsCount());
        receipt.setBirdsPerCoop(request.getBirdsPerCoop());
        receipt.setBroilerAge(request.getBroilerAge());
        receipt.setTripNumber(request.getTripNumber() != null ? request.getTripNumber().trim() : null);
        receipt.setHeadsWithdrawnFromBroiler(request.getHeadsWithdrawnFromBroiler());
        receipt.setBroilerAddress(request.getBroilerAddress() != null ? request.getBroilerAddress().trim() : null);
        receipt.setPenNumber(request.getPenNumber() != null ? request.getPenNumber().trim() : null);
        receipt.setSex(normalizeSex(request.getSex()));
        receipt.setFeedsWithdrawalTime(request.getFeedsWithdrawalTime());
        receipt.setBaviDepartureTime(request.getBaviDepartureTime());
        receipt.setFarmArrivalTime(request.getFarmArrivalTime());
        receipt.setLoadingStartTime(request.getLoadingStartTime());
        receipt.setLoadingEndTime(request.getLoadingEndTime());
        receipt.setFarmDepartureTime(request.getFarmDepartureTime());
        receipt.setBaviArrivalTime(request.getBaviArrivalTime());
        receipt.setWeighingTime(request.getWeighingTime());
        receipt.setWeighingFinishedTime(request.getWeighingFinishedTime());
        receipt.setHangingTime(request.getHangingTime());
        receipt.setHangingFinishedTime(request.getHangingFinishedTime());
        receipt.setNumberOfHarvesters(request.getNumberOfHarvesters());
        receipt.setArrivalTime(request.getArrivalTime() != null ? request.getArrivalTime() : LocalDateTime.now());

        receipt.setDeliveredHeads(request.getDeliveredHeads());
        receipt.setActualDoa(request.getActualDoa() != null ? request.getActualDoa() : 0);
        receipt.setDoaWeightKg(request.getDoaWeightKg() != null ? request.getDoaWeightKg() : BigDecimal.ZERO);
        receipt.setActualDaa(request.getActualDaa() != null ? request.getActualDaa() : 0);
        receipt.setDaaWeightKg(request.getDaaWeightKg() != null ? request.getDaaWeightKg() : BigDecimal.ZERO);
        receipt.setSmallUnhangedHeads(request.getSmallUnhangedHeads() != null ? request.getSmallUnhangedHeads() : 0);
        receipt.setSmallUnhangedWeightKg(request.getSmallUnhangedWeightKg() != null ? request.getSmallUnhangedWeightKg() : BigDecimal.ZERO);
        receipt.setGrossWeightKg(request.getGrossWeightKg());
        receipt.setTotalActualCoopsWeightKg(request.getTotalActualCoopsWeightKg());
        receipt.setGrossNetWeightKg(request.getGrossNetWeightKg());
        receipt.setNetLiveWeightKg(request.getNetLiveWeightKg());

        if (request.getDoaAllowanceRate() != null && request.getDoaAllowanceRate().compareTo(BigDecimal.ZERO) > 0) {
            receipt.setDoaAllowanceRate(request.getDoaAllowanceRate());
        }
        if (request.getDaaAllowanceRate() != null && request.getDaaAllowanceRate().compareTo(BigDecimal.ZERO) > 0) {
            receipt.setDaaAllowanceRate(request.getDaaAllowanceRate());
        }

        if (request.getBirdStockReleaseId() != null
                && receiptRepository.existsByBirdStockReleaseId(request.getBirdStockReleaseId())) {
            throw new IllegalStateException("This Bird Stock Custody release has already been received into Production (double-receiving prevented): "
                    + request.getBirdStockReleaseId());
        }

        receipt.setBirdStockReleaseId(request.getBirdStockReleaseId());
        receipt.setRemarks(request.getRemarks());
        receipt.setReceivedBy(currentEmployee);

        // Recalculate acceptedHeads (excluding DOA) and availableHeads (excluding DOA and DAA) immediately
        receipt.recalculateAllowances();
        LiveChickenReceipt saved = receiptRepository.save(receipt);
        saveTallyAndTareRows(saved, request.getTallyRows(), request.getTareRows(), false);

        recordAuditLog(order, "live_chicken_receipts", saved.getId(), "CREATE", currentEmployee,
                "Recorded live chicken truck delivery " + saved.getReceivingNumber() + " with " + saved.getDeliveredHeads() + " heads from " + saved.getSupplierName());

        return toResponse(saved, true);
    }

    /**
     * Updates an existing truck receiving record.
     */
    @Transactional
    public LiveChickenReceiptResponse updateReceipt(UUID id, LiveChickenReceiptUpdateRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionOperateAccess(httpRequest, "Updating live chicken receiving record");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        LiveChickenReceipt receipt = receiptRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Receiving record not found with ID: " + id));

        if (receipt.getProductionOrder().getStatus() == ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException("Cannot update receiving records for a closed production order");
        }

        int delivered = request.getDeliveredHeads() != null ? request.getDeliveredHeads() : receipt.getDeliveredHeads();
        int doa = request.getActualDoa() != null ? request.getActualDoa() : receipt.getActualDoa();
        int daa = request.getActualDaa() != null ? request.getActualDaa() : receipt.getActualDaa();
        BigDecimal weight = request.getNetLiveWeightKg() != null ? request.getNetLiveWeightKg() : receipt.getNetLiveWeightKg();

        validateReceivingCounts(delivered, doa, daa, weight);
        validateOptionalNonNegativeCounts(
                request.getBirdsPerCoop(),
                request.getHeadsWithdrawnFromBroiler(),
                request.getNumberOfHarvesters(),
                request.getSmallUnhangedHeads(),
                request.getDoaWeightKg(),
                request.getDaaWeightKg(),
                request.getSmallUnhangedWeightKg());

        if (request.getSupplierName() != null) receipt.setSupplierName(request.getSupplierName().trim());
        if (request.getFarmOrigin() != null) receipt.setFarmOrigin(request.getFarmOrigin().trim());
        if (request.getPlateNumber() != null) receipt.setPlateNumber(request.getPlateNumber().trim().toUpperCase());
        if (request.getDriverName() != null) receipt.setDriverName(request.getDriverName().trim());
        if (request.getTruckSealNumber() != null) receipt.setTruckSealNumber(request.getTruckSealNumber().trim());
        if (request.getTruckingCompany() != null) receipt.setTruckingCompany(request.getTruckingCompany().trim());
        if (request.getHelper1() != null) receipt.setHelper1(request.getHelper1().trim());
        if (request.getHelper2() != null) receipt.setHelper2(request.getHelper2().trim());
        if (request.getTotalCoops() != null) receipt.setTotalCoops(request.getTotalCoops());
        if (request.getActualCoopsCount() != null) receipt.setActualCoopsCount(request.getActualCoopsCount());
        if (request.getBirdsPerCoop() != null) receipt.setBirdsPerCoop(request.getBirdsPerCoop());
        if (request.getBroilerAge() != null) receipt.setBroilerAge(request.getBroilerAge());
        if (request.getTripNumber() != null) receipt.setTripNumber(request.getTripNumber().trim());
        if (request.getHeadsWithdrawnFromBroiler() != null) receipt.setHeadsWithdrawnFromBroiler(request.getHeadsWithdrawnFromBroiler());
        if (request.getBroilerAddress() != null) receipt.setBroilerAddress(request.getBroilerAddress().trim());
        if (request.getPenNumber() != null) receipt.setPenNumber(request.getPenNumber().trim());
        if (request.getSex() != null) receipt.setSex(normalizeSex(request.getSex()));
        if (request.getFeedsWithdrawalTime() != null) receipt.setFeedsWithdrawalTime(request.getFeedsWithdrawalTime());
        if (request.getBaviDepartureTime() != null) receipt.setBaviDepartureTime(request.getBaviDepartureTime());
        if (request.getFarmArrivalTime() != null) receipt.setFarmArrivalTime(request.getFarmArrivalTime());
        if (request.getLoadingStartTime() != null) receipt.setLoadingStartTime(request.getLoadingStartTime());
        if (request.getLoadingEndTime() != null) receipt.setLoadingEndTime(request.getLoadingEndTime());
        if (request.getFarmDepartureTime() != null) receipt.setFarmDepartureTime(request.getFarmDepartureTime());
        if (request.getBaviArrivalTime() != null) receipt.setBaviArrivalTime(request.getBaviArrivalTime());
        if (request.getWeighingTime() != null) receipt.setWeighingTime(request.getWeighingTime());
        if (request.getWeighingFinishedTime() != null) receipt.setWeighingFinishedTime(request.getWeighingFinishedTime());
        if (request.getHangingTime() != null) receipt.setHangingTime(request.getHangingTime());
        if (request.getHangingFinishedTime() != null) receipt.setHangingFinishedTime(request.getHangingFinishedTime());
        if (request.getNumberOfHarvesters() != null) receipt.setNumberOfHarvesters(request.getNumberOfHarvesters());
        if (request.getArrivalTime() != null) receipt.setArrivalTime(request.getArrivalTime());

        receipt.setDeliveredHeads(delivered);
        receipt.setActualDoa(doa);
        if (request.getDoaWeightKg() != null) receipt.setDoaWeightKg(request.getDoaWeightKg());
        receipt.setActualDaa(daa);
        if (request.getDaaWeightKg() != null) receipt.setDaaWeightKg(request.getDaaWeightKg());
        if (request.getSmallUnhangedHeads() != null) receipt.setSmallUnhangedHeads(request.getSmallUnhangedHeads());
        if (request.getSmallUnhangedWeightKg() != null) receipt.setSmallUnhangedWeightKg(request.getSmallUnhangedWeightKg());
        if (request.getGrossWeightKg() != null) receipt.setGrossWeightKg(request.getGrossWeightKg());
        if (request.getTotalActualCoopsWeightKg() != null) receipt.setTotalActualCoopsWeightKg(request.getTotalActualCoopsWeightKg());
        if (request.getGrossNetWeightKg() != null) receipt.setGrossNetWeightKg(request.getGrossNetWeightKg());
        receipt.setNetLiveWeightKg(weight);

        if (request.getDoaAllowanceRate() != null) receipt.setDoaAllowanceRate(request.getDoaAllowanceRate());
        if (request.getDaaAllowanceRate() != null) receipt.setDaaAllowanceRate(request.getDaaAllowanceRate());
        if (request.getRemarks() != null) receipt.setRemarks(request.getRemarks());

        receipt.recalculateAllowances();
        LiveChickenReceipt updated = receiptRepository.save(receipt);
        if (request.getTallyRows() != null || request.getTareRows() != null) {
            saveTallyAndTareRows(updated, request.getTallyRows(), request.getTareRows(), true);
        }

        recordAuditLog(updated.getProductionOrder(), "live_chicken_receipts", updated.getId(), "UPDATE", currentEmployee,
                "Updated receiving record " + updated.getReceivingNumber());

        return toResponse(updated, true);
    }

    /**
     * Retrieves receiving record by ID.
     */
    @Transactional(readOnly = true)
    public LiveChickenReceiptResponse getReceiptById(UUID id, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing live chicken receipt");
        LiveChickenReceipt receipt = receiptRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Receiving record not found with ID: " + id));
        return toResponse(receipt, true);
    }

    /**
     * Lists receiving records with optional filters.
     */
    @Transactional(readOnly = true)
    public List<LiveChickenReceiptResponse> getReceipts(
            UUID orderId,
            String supplierName,
            String plateNumber,
            LocalDateTime startDate,
            LocalDateTime endDate,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Listing live chicken receipts");
        return receiptRepository.findFiltered(orderId, supplierName, plateNumber, startDate, endDate).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Aggregates live chicken receiving records per Daily Production Order.
     */
    @Transactional(readOnly = true)
    public LiveChickenReceivingSummaryResponse getReceivingSummaryByOrderId(UUID orderId, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing daily receiving summary");

        ProductionOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Production order not found with ID: " + orderId));

        List<LiveChickenReceipt> receipts = receiptRepository.findByProductionOrderIdOrderByArrivalTimeAsc(orderId);

        LiveChickenReceivingSummaryResponse summary = new LiveChickenReceivingSummaryResponse();
        summary.setProductionOrderId(order.getId());
        summary.setProductionOrderNumber(order.getOrderNumber());
        summary.setProductionDate(order.getProductionDate());
        summary.setTotalTrucks(receipts.size());

        int totalDelivered = 0;
        int totalDoa = 0;
        BigDecimal totalDoaWeight = BigDecimal.ZERO;
        int totalDoaAllowance = 0;
        int totalAccepted = 0;
        int totalDaa = 0;
        BigDecimal totalDaaWeight = BigDecimal.ZERO;
        int totalDaaAllowance = 0;
        int totalSmallUnhangedHeads = 0;
        BigDecimal totalSmallUnhangedWeight = BigDecimal.ZERO;
        int totalAvailable = 0;
        BigDecimal totalNetWeight = BigDecimal.ZERO;
        int doaExceededTrucks = 0;
        int daaExceededTrucks = 0;

        for (LiveChickenReceipt r : receipts) {
            totalDelivered += (r.getDeliveredHeads() != null ? r.getDeliveredHeads() : 0);
            totalDoa += (r.getActualDoa() != null ? r.getActualDoa() : 0);
            if (r.getDoaWeightKg() != null) {
                totalDoaWeight = totalDoaWeight.add(r.getDoaWeightKg());
            }
            totalDoaAllowance += (r.getDoaAllowanceHeads() != null ? r.getDoaAllowanceHeads() : 0);
            totalAccepted += (r.getAcceptedHeads() != null ? r.getAcceptedHeads() : 0);
            totalDaa += (r.getActualDaa() != null ? r.getActualDaa() : 0);
            if (r.getDaaWeightKg() != null) {
                totalDaaWeight = totalDaaWeight.add(r.getDaaWeightKg());
            }
            totalDaaAllowance += (r.getDaaAllowanceHeads() != null ? r.getDaaAllowanceHeads() : 0);
            totalSmallUnhangedHeads += (r.getSmallUnhangedHeads() != null ? r.getSmallUnhangedHeads() : 0);
            if (r.getSmallUnhangedWeightKg() != null) {
                totalSmallUnhangedWeight = totalSmallUnhangedWeight.add(r.getSmallUnhangedWeightKg());
            }
            totalAvailable += (r.getAvailableHeads() != null ? r.getAvailableHeads() : 0);

            if (r.getNetLiveWeightKg() != null) {
                totalNetWeight = totalNetWeight.add(r.getNetLiveWeightKg());
            }

            if (Boolean.TRUE.equals(r.getDoaExceeded())) {
                doaExceededTrucks++;
            }
            if (Boolean.TRUE.equals(r.getDaaExceeded())) {
                daaExceededTrucks++;
            }
        }

        summary.setTotalDeliveredHeads(totalDelivered);
        summary.setTotalActualDoa(totalDoa);
        summary.setTotalDoaWeightKg(totalDoaWeight.setScale(2, RoundingMode.HALF_UP));
        summary.setTotalDoaAllowanceHeads(totalDoaAllowance);
        summary.setTotalAcceptedHeads(totalAccepted);
        summary.setTotalActualDaa(totalDaa);
        summary.setTotalDaaWeightKg(totalDaaWeight.setScale(2, RoundingMode.HALF_UP));
        summary.setTotalDaaAllowanceHeads(totalDaaAllowance);
        summary.setTotalSmallUnhangedHeads(totalSmallUnhangedHeads);
        summary.setTotalSmallUnhangedWeightKg(totalSmallUnhangedWeight.setScale(2, RoundingMode.HALF_UP));
        summary.setTotalAvailableHeads(totalAvailable);
        summary.setTotalNetLiveWeightKg(totalNetWeight.setScale(2, RoundingMode.HALF_UP));

        if (totalDelivered > 0) {
            summary.setOverallAverageLiveWeightKg(totalNetWeight.divide(BigDecimal.valueOf(totalDelivered), 3, RoundingMode.HALF_UP));
            double doaRate = ((double) totalDoa / totalDelivered) * 100.0;
            summary.setOverallDoaRatePercent(Math.round(doaRate * 1000.0) / 1000.0);
        } else {
            summary.setOverallAverageLiveWeightKg(BigDecimal.ZERO);
            summary.setOverallDoaRatePercent(0.0);
        }

        if (totalAccepted > 0) {
            double daaRate = ((double) totalDaa / totalAccepted) * 100.0;
            summary.setOverallDaaRatePercent(Math.round(daaRate * 1000.0) / 1000.0);
        } else {
            summary.setOverallDaaRatePercent(0.0);
        }

        summary.setTotalDoaExceededTrucks(doaExceededTrucks);
        summary.setTotalDaaExceededTrucks(daaExceededTrucks);
        summary.setTrucks(receipts.stream().map(this::toResponse).collect(Collectors.toList()));

        return summary;
    }

    /**
     * Deletes a receiving record.
     */
    @Transactional
    public void deleteReceipt(UUID id, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionOperateAccess(httpRequest, "Deleting live chicken receiving record");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        LiveChickenReceipt receipt = receiptRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Receiving record not found with ID: " + id));

        if (receipt.getProductionOrder().getStatus() == ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException("Cannot delete receiving records from a closed production order");
        }

        recordAuditLog(receipt.getProductionOrder(), "live_chicken_receipts", receipt.getId(), "DELETE", currentEmployee,
                "Deleted receiving record " + receipt.getReceivingNumber());

        receiptRepository.delete(receipt);
    }

    private void validateReceivingCounts(Integer delivered, Integer doa, Integer daa, BigDecimal netWeight) {
        if (delivered == null || delivered <= 0) {
            throw new IllegalArgumentException("Delivered heads must be greater than zero");
        }
        if (doa != null && (doa < 0 || doa > delivered)) {
            throw new IllegalArgumentException("Actual DOA (" + doa + ") cannot be negative or greater than delivered heads (" + delivered + ")");
        }
        int accepted = delivered - (doa != null ? doa : 0);
        if (daa != null && (daa < 0 || daa > accepted)) {
            throw new IllegalArgumentException("Actual DAA (" + daa + ") cannot be negative or greater than accepted heads (" + accepted + ")");
        }
        if (netWeight == null || netWeight.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Net live weight must be greater than zero kg");
        }
    }

    private void validateOptionalNonNegativeCounts(
            Integer birdsPerCoop,
            Integer headsWithdrawnFromBroiler,
            Integer numberOfHarvesters,
            Integer smallUnhangedHeads,
            BigDecimal doaWeightKg,
            BigDecimal daaWeightKg,
            BigDecimal smallUnhangedWeightKg) {
        if (birdsPerCoop != null && birdsPerCoop < 0) {
            throw new IllegalArgumentException("Birds per coop cannot be negative");
        }
        if (headsWithdrawnFromBroiler != null && headsWithdrawnFromBroiler < 0) {
            throw new IllegalArgumentException("Number of heads withdrawn from broiler cannot be negative");
        }
        if (numberOfHarvesters != null && numberOfHarvesters < 0) {
            throw new IllegalArgumentException("Number of harvesters cannot be negative");
        }
        if (smallUnhangedHeads != null && smallUnhangedHeads < 0) {
            throw new IllegalArgumentException("Small/unhanged birds heads cannot be negative");
        }
        if (doaWeightKg != null && doaWeightKg.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("DOA weight (kg) cannot be negative");
        }
        if (daaWeightKg != null && daaWeightKg.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("DAA weight (kg) cannot be negative");
        }
        if (smallUnhangedWeightKg != null && smallUnhangedWeightKg.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Small/unhanged birds weight (kg) cannot be negative");
        }
    }

    private String generateReceivingNumber(int year) {
        String prefix = "LCR-" + year + "-";
        List<String> topNumbers = receiptRepository.findTopReceivingNumbersByPrefix(prefix);
        int nextSeq = 1;
        if (!topNumbers.isEmpty()) {
            String top = topNumbers.get(0);
            try {
                String seqStr = top.substring(prefix.length());
                nextSeq = Integer.parseInt(seqStr) + 1;
            } catch (Exception ignored) {
            }
        }
        String formatted = String.format("%s%04d", prefix, nextSeq);
        while (receiptRepository.findByReceivingNumber(formatted).isPresent()) {
            nextSeq++;
            formatted = String.format("%s%04d", prefix, nextSeq);
        }
        return formatted;
    }

    private Employees resolveEmployeeSilently(HttpServletRequest httpRequest) {
        if (httpRequest == null) return null;
        try {
            return currentUserResolver.resolveCurrentEmployee(httpRequest);
        } catch (Exception ignored) {
            return null;
        }
    }

    private void recordAuditLog(ProductionOrder order, String entityName, UUID entityId, String action, Employees performedBy, String details) {
        ProductionAuditLog log = new ProductionAuditLog(order, entityName, entityId, action, performedBy, details);
        auditLogRepository.save(log);
    }

    public static String normalizeSex(String sex) {
        if (sex == null || sex.trim().isEmpty()) {
            return null;
        }
        String s = sex.trim().toUpperCase();
        if ("M".equals(s) || "F".equals(s) || "M/F".equals(s)) {
            return s;
        }
        throw new IllegalArgumentException("Invalid sex: '" + sex + "'. Allowed values are 'M', 'F', or 'M/F'");
    }

    private void saveTallyAndTareRows(
            LiveChickenReceipt receipt,
            List<TallyRowDto> rawTallyRows,
            List<TareRowDto> rawTareRows,
            boolean replaceExisting) {
        if (receipt == null || receipt.getId() == null) return;
        if (tallyRowRepository != null && rawTallyRows != null) {
            if (replaceExisting) {
                tallyRowRepository.deleteByReceiptId(receipt.getId());
            }
            List<TallyRowDto> normalized = ReceivingTallyCalculator.normalizeAndCarryDownTallyRows(rawTallyRows);
            if (!normalized.isEmpty()) {
                List<LiveChickenReceiptTallyRow> entities = normalized.stream().map(r -> {
                    LiveChickenReceiptTallyRow e = new LiveChickenReceiptTallyRow();
                    e.setReceipt(receipt);
                    e.setRowOrder(r.rowOrder());
                    e.setColumnGroup(r.columnGroup() != null ? r.columnGroup() : 1);
                    e.setCoopsCount(r.coopsCount() != null ? r.coopsCount() : 0);
                    e.setCoopsCarriedDown(Boolean.TRUE.equals(r.coopsCarriedDown()));
                    e.setHeadsCount(r.headsCount() != null ? r.headsCount() : 0);
                    e.setGrossWeightKg(r.grossWeightKg() != null ? r.grossWeightKg() : BigDecimal.ZERO);
                    return e;
                }).collect(Collectors.toList());
                tallyRowRepository.saveAll(entities);
            }
        }
        if (tareRowRepository != null && rawTareRows != null) {
            if (replaceExisting) {
                tareRowRepository.deleteByReceiptId(receipt.getId());
            }
            List<TareRowDto> normalized = ReceivingTallyCalculator.normalizeTareRows(rawTareRows);
            if (!normalized.isEmpty()) {
                List<LiveChickenReceiptTareRow> entities = normalized.stream().map(r -> {
                    LiveChickenReceiptTareRow e = new LiveChickenReceiptTareRow();
                    e.setReceipt(receipt);
                    e.setRowOrder(r.rowOrder());
                    e.setActualCoopWeightKg(r.actualCoopWeightKg() != null ? r.actualCoopWeightKg() : BigDecimal.ZERO);
                    return e;
                }).collect(Collectors.toList());
                tareRowRepository.saveAll(entities);
            }
        }
    }

    public LiveChickenReceiptResponse toResponse(LiveChickenReceipt r) {
        return toResponse(r, false);
    }

    public LiveChickenReceiptResponse toResponse(LiveChickenReceipt r, boolean includeTallyRows) {
        LiveChickenReceiptResponse dto = new LiveChickenReceiptResponse();
        dto.setId(r.getId());
        dto.setReceivingNumber(r.getReceivingNumber());

        if (r.getProductionOrder() != null) {
            dto.setProductionOrderId(r.getProductionOrder().getId());
            dto.setProductionOrderNumber(r.getProductionOrder().getOrderNumber());
        }

        dto.setSupplierName(r.getSupplierName());
        dto.setFarmOrigin(r.getFarmOrigin());
        dto.setPlateNumber(r.getPlateNumber());
        dto.setDriverName(r.getDriverName());
        dto.setTruckSealNumber(r.getTruckSealNumber());
        dto.setTruckingCompany(r.getTruckingCompany());
        dto.setHelper1(r.getHelper1());
        dto.setHelper2(r.getHelper2());
        dto.setTotalCoops(r.getTotalCoops());
        dto.setActualCoopsCount(r.getActualCoopsCount());
        dto.setBirdsPerCoop(r.getBirdsPerCoop());
        dto.setBroilerAge(r.getBroilerAge());
        dto.setTripNumber(r.getTripNumber());
        dto.setHeadsWithdrawnFromBroiler(r.getHeadsWithdrawnFromBroiler());
        dto.setBroilerAddress(r.getBroilerAddress());
        dto.setPenNumber(r.getPenNumber());
        dto.setSex(r.getSex());
        dto.setFeedsWithdrawalTime(r.getFeedsWithdrawalTime());
        dto.setBaviDepartureTime(r.getBaviDepartureTime());
        dto.setFarmArrivalTime(r.getFarmArrivalTime());
        dto.setLoadingStartTime(r.getLoadingStartTime());
        dto.setLoadingEndTime(r.getLoadingEndTime());
        dto.setFarmDepartureTime(r.getFarmDepartureTime());
        dto.setBaviArrivalTime(r.getBaviArrivalTime());
        dto.setWeighingTime(r.getWeighingTime());
        dto.setWeighingFinishedTime(r.getWeighingFinishedTime());
        dto.setHangingTime(r.getHangingTime());
        dto.setHangingFinishedTime(r.getHangingFinishedTime());
        dto.setNumberOfHarvesters(r.getNumberOfHarvesters());
        dto.setArrivalTime(r.getArrivalTime());

        dto.setDeliveredHeads(r.getDeliveredHeads());
        dto.setActualDoa(r.getActualDoa());
        dto.setDoaWeightKg(r.getDoaWeightKg());
        dto.setAcceptedHeads(r.getAcceptedHeads());
        dto.setActualDaa(r.getActualDaa());
        dto.setDaaWeightKg(r.getDaaWeightKg());
        dto.setSmallUnhangedHeads(r.getSmallUnhangedHeads());
        dto.setSmallUnhangedWeightKg(r.getSmallUnhangedWeightKg());
        dto.setAvailableHeads(r.getAvailableHeads());

        dto.setGrossWeightKg(r.getGrossWeightKg());
        dto.setTotalActualCoopsWeightKg(r.getTotalActualCoopsWeightKg());
        dto.setGrossNetWeightKg(r.getGrossNetWeightKg());
        dto.setNetLiveWeightKg(r.getNetLiveWeightKg());
        dto.setAverageLiveWeightKg(r.getAverageLiveWeightKg());

        dto.setDoaAllowanceRate(r.getDoaAllowanceRate());
        dto.setDoaAllowanceHeads(r.getDoaAllowanceHeads());
        dto.setDaaAllowanceRate(r.getDaaAllowanceRate());
        dto.setDaaAllowanceHeads(r.getDaaAllowanceHeads());

        dto.setDoaExceeded(r.getDoaExceeded());
        dto.setDaaExceeded(r.getDaaExceeded());

        if (r.getDeliveredHeads() != null && r.getDeliveredHeads() > 0 && r.getActualDoa() != null) {
            double rate = ((double) r.getActualDoa() / r.getDeliveredHeads()) * 100.0;
            dto.setActualDoaRatePercent(Math.round(rate * 1000.0) / 1000.0);
        } else {
            dto.setActualDoaRatePercent(0.0);
        }

        if (r.getAcceptedHeads() != null && r.getAcceptedHeads() > 0 && r.getActualDaa() != null) {
            double rate = ((double) r.getActualDaa() / r.getAcceptedHeads()) * 100.0;
            dto.setActualDaaRatePercent(Math.round(rate * 1000.0) / 1000.0);
        } else {
            dto.setActualDaaRatePercent(0.0);
        }

        dto.setBirdStockReleaseId(r.getBirdStockReleaseId());
        dto.setRemarks(r.getRemarks());

        if (r.getReceivedBy() != null) {
            dto.setReceivedById(r.getReceivedBy().getId());
            dto.setReceivedByName(r.getReceivedBy().getFirstName() + " " + r.getReceivedBy().getLastName());
        }

        dto.setCreatedAt(r.getCreatedAt());
        dto.setUpdatedAt(r.getUpdatedAt());

        if (includeTallyRows && r.getId() != null) {
            if (tallyRowRepository != null) {
                List<TallyRowDto> tallyDtos = tallyRowRepository.findByReceiptIdOrderByRowOrderAsc(r.getId())
                        .stream()
                        .map(t -> new TallyRowDto(
                                t.getRowOrder(),
                                t.getColumnGroup(),
                                t.getCoopsCount(),
                                t.getCoopsCarriedDown(),
                                t.getHeadsCount(),
                                t.getGrossWeightKg()
                        ))
                        .collect(Collectors.toList());
                dto.setTallyRows(tallyDtos);
            }
            if (tareRowRepository != null) {
                List<TareRowDto> tareDtos = tareRowRepository.findByReceiptIdOrderByRowOrderAsc(r.getId())
                        .stream()
                        .map(t -> new TareRowDto(t.getRowOrder(), t.getActualCoopWeightKg()))
                        .collect(Collectors.toList());
                dto.setTareRows(tareDtos);
            }
        }
        return dto;
    }
}
