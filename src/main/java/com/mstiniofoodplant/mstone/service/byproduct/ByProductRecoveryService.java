package com.mstiniofoodplant.mstone.service.byproduct;

import com.mstiniofoodplant.mstone.dto.production.byproduct.ByProductItemDto;
import com.mstiniofoodplant.mstone.dto.production.byproduct.ByProductOrderContextResponse;
import com.mstiniofoodplant.mstone.dto.production.byproduct.ByProductReportRequest;
import com.mstiniofoodplant.mstone.dto.production.byproduct.ByProductReportResponse;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.model.ByProductRecoveryItem;
import com.mstiniofoodplant.mstone.model.ByProductRecoveryReport;
import com.mstiniofoodplant.mstone.model.ByProductTallyEntry;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.LiveChickenReceipt;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.repository.ByProductRecoveryItemRepository;
import com.mstiniofoodplant.mstone.repository.ByProductRecoveryReportRepository;
import com.mstiniofoodplant.mstone.repository.ByProductTallyEntryRepository;
import com.mstiniofoodplant.mstone.repository.LiveChickenReceiptRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

@Service
public class ByProductRecoveryService {

    private static final DateTimeFormatter DATE_PREFIX_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final ByProductRecoveryReportRepository reportRepository;
    private final ByProductRecoveryItemRepository itemRepository;
    private final ByProductTallyEntryRepository tallyEntryRepository;
    private final ProductionOrderRepository orderRepository;
    private final LiveChickenReceiptRepository receiptRepository;
    private final CurrentUserResolver currentUserResolver;

    public ByProductRecoveryService(
            ByProductRecoveryReportRepository reportRepository,
            ByProductRecoveryItemRepository itemRepository,
            ByProductTallyEntryRepository tallyEntryRepository,
            ProductionOrderRepository orderRepository,
            LiveChickenReceiptRepository receiptRepository,
            CurrentUserResolver currentUserResolver) {
        this.reportRepository = reportRepository;
        this.itemRepository = itemRepository;
        this.tallyEntryRepository = tallyEntryRepository;
        this.orderRepository = orderRepository;
        this.receiptRepository = receiptRepository;
        this.currentUserResolver = currentUserResolver;
    }

    @Transactional(readOnly = true)
    public List<ByProductReportResponse> getReports(
            UUID orderId,
            LocalDate startDate,
            LocalDate endDate,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing by-product recovery reports");
        return reportRepository.findFiltered(orderId, startDate, endDate)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ByProductReportResponse getReportById(UUID id, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing by-product recovery report");
        ByProductRecoveryReport report = reportRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("By-product recovery report not found."));
        return toResponse(report);
    }

    @Transactional(readOnly = true)
    public ByProductOrderContextResponse getOrderContext(UUID orderId, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing by-product recovery order context");
        ProductionOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Production order not found."));

        List<LiveChickenReceipt> receipts = receiptRepository.findByProductionOrderId(orderId);
        BigDecimal totalNetWeight = sumOrderNetLiveWeight(receipts);

        Optional<ByProductRecoveryReport> existing = reportRepository.findByProductionOrderId(orderId);

        return new ByProductOrderContextResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getProductionDate(),
                order.getStatus() != null ? order.getStatus().name() : null,
                receipts.size(),
                totalNetWeight,
                existing.map(this::toResponse).orElse(null)
        );
    }

    @Transactional
    public ByProductReportResponse createReport(ByProductReportRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionQaAccess(httpRequest, "Recording by-product recovery yield report");
        if (request.getProductionOrderId() == null) {
            throw new IllegalArgumentException("Production order is required.");
        }

        ProductionOrder order = orderRepository.findById(request.getProductionOrderId())
                .orElseThrow(() -> new NoSuchElementException("Production order not found."));
        ensureOrderEditable(order);

        if (reportRepository.existsByProductionOrderId(order.getId())) {
            throw new IllegalStateException(
                    "A by-product recovery report already exists for order " + order.getOrderNumber()
                            + ". Please edit the existing report instead."
            );
        }

        ByProductRecoveryReport report = new ByProductRecoveryReport();
        report.setProductionOrder(order);
        LocalDate effectiveDate = request.getReportDate() != null
                ? request.getReportDate()
                : (order.getProductionDate() != null ? order.getProductionDate() : LocalDate.now());
        report.setReportDate(effectiveDate);
        report.setReportNumber(generateReportNumber(effectiveDate));
        report.setRecordedBy(resolveCurrentEmployee(httpRequest));

        applyRequestAndCalculate(report, order, request);
        ByProductRecoveryReport saved = reportRepository.save(report);
        replaceItems(saved, request.getItems(), saved.getTotalNetLiveWeightKg());

        return toResponse(saved);
    }

    @Transactional
    public ByProductReportResponse updateReport(UUID id, ByProductReportRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionQaAccess(httpRequest, "Updating by-product recovery yield report");
        ByProductRecoveryReport report = reportRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("By-product recovery report not found."));

        ProductionOrder order = report.getProductionOrder();
        ensureOrderEditable(order);

        if (request.getReportDate() != null) {
            report.setReportDate(request.getReportDate());
        }

        applyRequestAndCalculate(report, order, request);
        ByProductRecoveryReport saved = reportRepository.save(report);
        replaceItems(saved, request.getItems(), saved.getTotalNetLiveWeightKg());

        return toResponse(saved);
    }

    @Transactional
    public void deleteReport(UUID id, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionQaAccess(httpRequest, "Deleting by-product recovery yield report");
        ByProductRecoveryReport report = reportRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("By-product recovery report not found."));
        ensureOrderEditable(report.getProductionOrder());
        tallyEntryRepository.deleteByReportId(report.getId());
        itemRepository.deleteByReportId(report.getId());
        reportRepository.delete(report);
    }

    private void applyRequestAndCalculate(
            ByProductRecoveryReport report,
            ProductionOrder order,
            ByProductReportRequest request) {
        List<LiveChickenReceipt> receipts = receiptRepository.findByProductionOrderId(order.getId());
        BigDecimal orderNetWeight = sumOrderNetLiveWeight(receipts);

        BigDecimal effectiveNetWeight;
        if (request.getTotalNetLiveWeightKg() != null && request.getTotalNetLiveWeightKg().compareTo(BigDecimal.ZERO) > 0) {
            effectiveNetWeight = request.getTotalNetLiveWeightKg().setScale(3, RoundingMode.HALF_UP);
        } else {
            effectiveNetWeight = orderNetWeight;
        }

        if (effectiveNetWeight.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Total net live weight (kg) must be greater than zero. Record live chicken receiving receipts for this order or enter the total net weight."
            );
        }

        ByProductRecoveryCalculator.CalculationResult calc = ByProductRecoveryCalculator.calculate(
                request.getItems(), effectiveNetWeight
        );

        report.setTotalNetLiveWeightKg(effectiveNetWeight);
        report.setTotalByProductKilos(calc.totalByProductKilos());
        report.setTotalRecoveryPercent(calc.totalRecoveryPercent());
        report.setPreparedByName(trimToNull(request.getPreparedByName()));
        report.setVerifiedByName(trimToNull(request.getVerifiedByName()));
        report.setRemarks(trimToNull(request.getRemarks()));
    }

    private void replaceItems(
            ByProductRecoveryReport report,
            List<ByProductItemDto> rawItems,
            BigDecimal totalNetLiveWeightKg) {
        tallyEntryRepository.deleteByReportId(report.getId());
        itemRepository.deleteByReportId(report.getId());
        itemRepository.flush();

        ByProductRecoveryCalculator.CalculationResult calc = ByProductRecoveryCalculator.calculate(
                rawItems, totalNetLiveWeightKg
        );

        List<ByProductRecoveryItem> entities = new ArrayList<>(calc.items().size());
        List<ByProductTallyEntry> tallyEntities = new ArrayList<>();
        for (ByProductItemDto dto : calc.items()) {
            ByProductRecoveryItem item = new ByProductRecoveryItem();
            item.setReport(report);
            item.setSkuOrder(dto.skuOrder());
            item.setSkuCode(dto.skuCode());
            item.setSkuLabel(dto.skuLabel());
            item.setKilos(dto.kilos());
            item.setRecoveryPercent(dto.recoveryPercent());
            entities.add(item);

            if (dto.tallyWeightsKg() != null && !dto.tallyWeightsKg().isEmpty()) {
                int entryOrder = 1;
                for (BigDecimal w : dto.tallyWeightsKg()) {
                    if (w != null && w.compareTo(BigDecimal.ZERO) > 0) {
                        ByProductTallyEntry entry = new ByProductTallyEntry();
                        entry.setReport(report);
                        entry.setSkuCode(dto.skuCode());
                        entry.setEntryOrder(entryOrder++);
                        entry.setWeightKg(w);
                        tallyEntities.add(entry);
                    }
                }
            }
        }
        itemRepository.saveAll(entities);
        if (!tallyEntities.isEmpty()) {
            tallyEntryRepository.saveAll(tallyEntities);
        }
    }

    private ByProductReportResponse toResponse(ByProductRecoveryReport report) {
        ByProductReportResponse dto = new ByProductReportResponse();
        dto.setId(report.getId());
        dto.setReportNumber(report.getReportNumber());
        ProductionOrder order = report.getProductionOrder();
        if (order != null) {
            dto.setProductionOrderId(order.getId());
            dto.setProductionOrderNumber(order.getOrderNumber());
            dto.setOrderStatus(order.getStatus() != null ? order.getStatus().name() : null);
            List<LiveChickenReceipt> receipts = receiptRepository.findByProductionOrderId(order.getId());
            dto.setTruckCount(receipts.size());
            dto.setOrderReceiptsNetLiveWeightKg(sumOrderNetLiveWeight(receipts));
        }
        dto.setReportDate(report.getReportDate());
        dto.setTotalNetLiveWeightKg(report.getTotalNetLiveWeightKg());
        dto.setTotalByProductKilos(report.getTotalByProductKilos());
        dto.setTotalRecoveryPercent(report.getTotalRecoveryPercent());
        dto.setPreparedByName(report.getPreparedByName());
        dto.setVerifiedByName(report.getVerifiedByName());
        dto.setRemarks(report.getRemarks());
        if (report.getRecordedBy() != null) {
            dto.setRecordedById(report.getRecordedBy().getId());
            String first = report.getRecordedBy().getFirstName() != null ? report.getRecordedBy().getFirstName() : "";
            String last = report.getRecordedBy().getLastName() != null ? report.getRecordedBy().getLastName() : "";
            dto.setRecordedByName((first + " " + last).trim());
        }
        dto.setCreatedAt(report.getCreatedAt());
        dto.setUpdatedAt(report.getUpdatedAt());

        java.util.Map<String, List<BigDecimal>> tallyBySku = new java.util.HashMap<>();
        for (ByProductTallyEntry entry : tallyEntryRepository.findByReportIdOrderBySkuCodeAscEntryOrderAsc(report.getId())) {
            tallyBySku.computeIfAbsent(entry.getSkuCode(), k -> new ArrayList<>()).add(entry.getWeightKg());
        }

        List<ByProductItemDto> items = itemRepository.findByReportIdOrderBySkuOrderAsc(report.getId())
                .stream()
                .map(i -> new ByProductItemDto(
                        i.getSkuOrder(),
                        i.getSkuCode(),
                        i.getSkuLabel(),
                        i.getKilos(),
                        i.getRecoveryPercent(),
                        null,
                        tallyBySku.getOrDefault(i.getSkuCode(), List.of()),
                        null
                ))
                .toList();
        dto.setItems(items);
        return dto;
    }

    private BigDecimal sumOrderNetLiveWeight(List<LiveChickenReceipt> receipts) {
        if (receipts == null || receipts.isEmpty()) {
            return BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);
        }
        return receipts.stream()
                .map(LiveChickenReceipt::getNetLiveWeightKg)
                .filter(w -> w != null && w.compareTo(BigDecimal.ZERO) > 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(3, RoundingMode.HALF_UP);
    }

    private void ensureOrderEditable(ProductionOrder order) {
        if (order != null && order.getStatus() == ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException(
                    "Cannot modify by-product recovery report because production order "
                            + order.getOrderNumber() + " is CLOSED."
            );
        }
    }

    private String generateReportNumber(LocalDate date) {
        String prefix = "BPR-" + (date != null ? date : LocalDate.now()).format(DATE_PREFIX_FMT) + "-";
        List<String> existing = reportRepository.findTopReportNumbersByPrefix(prefix);
        int nextSeq = 1;
        if (!existing.isEmpty()) {
            String top = existing.get(0);
            String suffix = top.substring(prefix.length());
            try {
                nextSeq = Integer.parseInt(suffix) + 1;
            } catch (NumberFormatException ignored) {
                nextSeq = existing.size() + 1;
            }
        }
        return prefix + String.format("%03d", nextSeq);
    }

    private Employees resolveCurrentEmployee(HttpServletRequest httpRequest) {
        try {
            return currentUserResolver.resolveCurrentEmployee(httpRequest);
        } catch (Exception ignored) {
            return null;
        }
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
