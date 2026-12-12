package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.ProductionOutputCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.ProductionOutputReconciliationResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOutputResponse;
import com.mstiniofoodplant.mstone.dto.production.ProductionOutputUpdateRequest;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.enums.QaProductDisposition;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.LiveChickenReceipt;
import com.mstiniofoodplant.mstone.model.ProductionAuditLog;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.model.ProductionOutput;
import com.mstiniofoodplant.mstone.model.ProductionQaInspection;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.LiveChickenReceiptRepository;
import com.mstiniofoodplant.mstone.repository.ProductionAuditLogRepository;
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
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProductionOutputService {

    private final ProductionOutputRepository outputRepository;
    private final ProductionOrderRepository orderRepository;
    private final LiveChickenReceiptRepository receiptRepository;
    private final ProductionHourlyLogRepository hourlyLogRepository;
    private final ProductionQaInspectionRepository qaInspectionRepository;
    private final ProductionAuditLogRepository auditLogRepository;
    private final EmployeesRepository employeesRepository;
    private final CurrentUserResolver currentUserResolver;

    public ProductionOutputService(
            ProductionOutputRepository outputRepository,
            ProductionOrderRepository orderRepository,
            LiveChickenReceiptRepository receiptRepository,
            ProductionHourlyLogRepository hourlyLogRepository,
            ProductionQaInspectionRepository qaInspectionRepository,
            ProductionAuditLogRepository auditLogRepository,
            EmployeesRepository employeesRepository,
            CurrentUserResolver currentUserResolver) {
        this.outputRepository = outputRepository;
        this.orderRepository = orderRepository;
        this.receiptRepository = receiptRepository;
        this.hourlyLogRepository = hourlyLogRepository;
        this.qaInspectionRepository = qaInspectionRepository;
        this.auditLogRepository = auditLogRepository;
        this.employeesRepository = employeesRepository;
        this.currentUserResolver = currentUserResolver;
    }

    /**
     * Records consolidated daily output for a production order.
     */
    @Transactional
    public ProductionOutputResponse createOutput(ProductionOutputCreateRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionOperateAccess(httpRequest, "Recording daily production output");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionOrder order = orderRepository.findById(request.getProductionOrderId())
                .orElseThrow(() -> new NoSuchElementException("Production order not found with ID: " + request.getProductionOrderId()));

        if (order.getStatus() == ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException("Cannot record production output for a closed production order");
        }

        if (outputRepository.existsByProductionOrderId(order.getId())) {
            throw new IllegalArgumentException("Production output has already been recorded for order " +
                    order.getOrderNumber() + ". Only one consolidated output record is allowed per order. Use PUT to update.");
        }

        int year = (order.getProductionDate() != null) ? order.getProductionDate().getYear() : LocalDate.now().getYear();
        String outputNumber = generateOutputNumber(year);

        ProductionOutput output = new ProductionOutput();
        output.setOutputNumber(outputNumber);
        output.setProductionOrder(order);
        output.setHeadsProcessed(request.getHeadsProcessed());
        output.setLiveWeightProcessedKg(request.getLiveWeightProcessedKg());
        output.setDressedWeightKg(request.getDressedWeightKg());
        output.setRegularWholeHeads(request.getRegularWholeHeads());
        output.setRegularWholeWeightKg(request.getRegularWholeWeightKg());

        // QA Aggregates
        QaMetrics qaMetrics = aggregateQaMetrics(order.getId());

        if (Boolean.TRUE.equals(request.getAutoPopulateFromQa())) {
            output.setFcbHeads(request.getFcbHeads() != null ? request.getFcbHeads() : qaMetrics.fcbHeads);
            output.setFcbWeightKg(request.getFcbWeightKg() != null ? request.getFcbWeightKg() : BigDecimal.ZERO);
            output.setFccHeads(request.getFccHeads() != null ? request.getFccHeads() : qaMetrics.fccHeads);
            output.setFccRecoveredWeightKg(request.getFccRecoveredWeightKg() != null ? request.getFccRecoveredWeightKg() : qaMetrics.fccRecoveredWeightKg);
            output.setFccCondemnedWeightKg(request.getFccCondemnedWeightKg() != null ? request.getFccCondemnedWeightKg() : qaMetrics.fccCondemnedWeightKg);
            output.setFullyCondemnedHeads(request.getFullyCondemnedHeads() != null ? request.getFullyCondemnedHeads() : qaMetrics.fullyCondemnedHeads);
            output.setFullyCondemnedWeightKg(request.getFullyCondemnedWeightKg() != null ? request.getFullyCondemnedWeightKg() : qaMetrics.fullyCondemnedWeightKg);
        } else {
            output.setFcbHeads(request.getFcbHeads() != null ? request.getFcbHeads() : 0);
            output.setFcbWeightKg(request.getFcbWeightKg() != null ? request.getFcbWeightKg() : BigDecimal.ZERO);
            output.setFccHeads(request.getFccHeads() != null ? request.getFccHeads() : 0);
            output.setFccRecoveredWeightKg(request.getFccRecoveredWeightKg() != null ? request.getFccRecoveredWeightKg() : BigDecimal.ZERO);
            output.setFccCondemnedWeightKg(request.getFccCondemnedWeightKg() != null ? request.getFccCondemnedWeightKg() : BigDecimal.ZERO);
            output.setFullyCondemnedHeads(request.getFullyCondemnedHeads() != null ? request.getFullyCondemnedHeads() : 0);
            output.setFullyCondemnedWeightKg(request.getFullyCondemnedWeightKg() != null ? request.getFullyCondemnedWeightKg() : BigDecimal.ZERO);
        }

        validateOutputExcludesDoaAndDaa(order.getId(), output);
        validateDispositionWeights(output);

        output.setRemarks(request.getRemarks());
        output.setRecordedBy(currentEmployee);
        output.setRecordedAt(request.getRecordedAt() != null ? request.getRecordedAt() : LocalDateTime.now());

        output.recalculateYieldsAndReconciliation();

        ProductionOutput saved = outputRepository.save(output);

        recordAuditLog(order, "production_outputs", saved.getId(), "CREATE", currentEmployee,
                "Recorded daily production output " + saved.getOutputNumber() + ": " + saved.getDressedWeightKg() +
                " kg dressed, Dressing Yield: " + saved.getDressingYieldPercent() + "%, Saleable Yield: " +
                saved.getSaleableProductYieldPercent() + "% (Reconciled: " + saved.getIsReconciled() + ")");

        return toOutputResponse(saved);
    }

    /**
     * Updates an existing daily production output record.
     */
    @Transactional
    public ProductionOutputResponse updateOutput(UUID id, ProductionOutputUpdateRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionOperateAccess(httpRequest, "Updating daily production output");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionOutput output = outputRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Production output not found with ID: " + id));

        ProductionOrder order = output.getProductionOrder();
        if (order.getStatus() == ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException("Cannot update production output for a closed production order");
        }

        if (request.getHeadsProcessed() != null) output.setHeadsProcessed(request.getHeadsProcessed());
        if (request.getLiveWeightProcessedKg() != null) output.setLiveWeightProcessedKg(request.getLiveWeightProcessedKg());
        if (request.getDressedWeightKg() != null) output.setDressedWeightKg(request.getDressedWeightKg());
        if (request.getRegularWholeHeads() != null) output.setRegularWholeHeads(request.getRegularWholeHeads());
        if (request.getRegularWholeWeightKg() != null) output.setRegularWholeWeightKg(request.getRegularWholeWeightKg());

        QaMetrics qaMetrics = aggregateQaMetrics(order.getId());
        if (Boolean.TRUE.equals(request.getAutoPopulateFromQa())) {
            output.setFcbHeads(request.getFcbHeads() != null ? request.getFcbHeads() : qaMetrics.fcbHeads);
            if (request.getFcbWeightKg() != null) output.setFcbWeightKg(request.getFcbWeightKg());
            output.setFccHeads(request.getFccHeads() != null ? request.getFccHeads() : qaMetrics.fccHeads);
            output.setFccRecoveredWeightKg(request.getFccRecoveredWeightKg() != null ? request.getFccRecoveredWeightKg() : qaMetrics.fccRecoveredWeightKg);
            output.setFccCondemnedWeightKg(request.getFccCondemnedWeightKg() != null ? request.getFccCondemnedWeightKg() : qaMetrics.fccCondemnedWeightKg);
            output.setFullyCondemnedHeads(request.getFullyCondemnedHeads() != null ? request.getFullyCondemnedHeads() : qaMetrics.fullyCondemnedHeads);
            output.setFullyCondemnedWeightKg(request.getFullyCondemnedWeightKg() != null ? request.getFullyCondemnedWeightKg() : qaMetrics.fullyCondemnedWeightKg);
        } else {
            if (request.getFcbHeads() != null) output.setFcbHeads(request.getFcbHeads());
            if (request.getFcbWeightKg() != null) output.setFcbWeightKg(request.getFcbWeightKg());
            if (request.getFccHeads() != null) output.setFccHeads(request.getFccHeads());
            if (request.getFccRecoveredWeightKg() != null) output.setFccRecoveredWeightKg(request.getFccRecoveredWeightKg());
            if (request.getFccCondemnedWeightKg() != null) output.setFccCondemnedWeightKg(request.getFccCondemnedWeightKg());
            if (request.getFullyCondemnedHeads() != null) output.setFullyCondemnedHeads(request.getFullyCondemnedHeads());
            if (request.getFullyCondemnedWeightKg() != null) output.setFullyCondemnedWeightKg(request.getFullyCondemnedWeightKg());
        }

        validateOutputExcludesDoaAndDaa(order.getId(), output);
        validateDispositionWeights(output);

        if (request.getRemarks() != null) output.setRemarks(request.getRemarks());
        if (request.getRecordedAt() != null) output.setRecordedAt(request.getRecordedAt());

        output.recalculateYieldsAndReconciliation();

        ProductionOutput updated = outputRepository.save(output);

        recordAuditLog(order, "production_outputs", updated.getId(), "UPDATE", currentEmployee,
                "Updated daily production output " + updated.getOutputNumber() + ": " + updated.getDressedWeightKg() +
                " kg dressed, Dressing Yield: " + updated.getDressingYieldPercent() + "%, Saleable Yield: " +
                updated.getSaleableProductYieldPercent() + "% (Reconciled: " + updated.getIsReconciled() + ")");

        return toOutputResponse(updated);
    }

    /**
     * Deletes a daily production output record.
     */
    @Transactional
    public void deleteOutput(UUID id, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionOperateAccess(httpRequest, "Deleting daily production output");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionOutput output = outputRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Production output not found with ID: " + id));

        ProductionOrder order = output.getProductionOrder();
        if (order.getStatus() == ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException("Cannot delete production output for a closed production order");
        }

        outputRepository.delete(output);

        recordAuditLog(order, "production_outputs", output.getId(), "DELETE", currentEmployee,
                "Deleted daily production output " + output.getOutputNumber());
    }

    /**
     * Retrieves production output by output ID.
     */
    @Transactional(readOnly = true)
    public ProductionOutputResponse getOutputById(UUID id, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing daily production output");
        ProductionOutput output = outputRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Production output not found with ID: " + id));
        return toOutputResponse(output);
    }

    /**
     * Retrieves production output by production order ID.
     */
    @Transactional(readOnly = true)
    public ProductionOutputResponse getOutputByOrderId(UUID orderId, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing daily production output by order");
        ProductionOutput output = outputRepository.findByProductionOrderId(orderId)
                .orElseThrow(() -> new NoSuchElementException("Production output not found for order ID: " + orderId));
        return toOutputResponse(output);
    }

    /**
     * Lists production outputs with optional filters.
     */
    @Transactional(readOnly = true)
    public List<ProductionOutputResponse> getOutputs(
            UUID orderId,
            LocalDateTime startDate,
            LocalDateTime endDate,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Listing daily production outputs");
        return outputRepository.findFiltered(orderId, startDate, endDate).stream()
                .map(this::toOutputResponse)
                .collect(Collectors.toList());
    }

    /**
     * Previews reconciliation and yield indicators for an order, comparing processed heads with QA inspections.
     */
    @Transactional(readOnly = true)
    public ProductionOutputReconciliationResponse getReconciliationPreview(UUID orderId, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing production output reconciliation");

        ProductionOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Production order not found with ID: " + orderId));

        QaMetrics qa = aggregateQaMetrics(orderId);
        Optional<ProductionOutput> outputOpt = outputRepository.findByProductionOrderId(orderId);

        ProductionOutputReconciliationResponse response = new ProductionOutputReconciliationResponse();
        response.setProductionOrderId(order.getId());
        response.setProductionOrderNumber(order.getOrderNumber());
        response.setProductionDate(order.getProductionDate());

        response.setQaFcbHeadsRecorded(qa.fcbHeads);
        response.setQaFccHeadsRecorded(qa.fccHeads);
        response.setQaFullyCondemnedHeadsRecorded(qa.fullyCondemnedHeads);
        response.setQaFccRecoveredWeightKg(qa.fccRecoveredWeightKg);
        response.setQaFccCondemnedWeightKg(qa.fccCondemnedWeightKg);
        response.setQaFullyCondemnedWeightKg(qa.fullyCondemnedWeightKg);

        if (outputOpt.isPresent()) {
            ProductionOutput out = outputOpt.get();
            response.setHeadsProcessed(out.getHeadsProcessed());
            response.setRegularWholeHeads(out.getRegularWholeHeads());
            response.setFcbHeads(out.getFcbHeads());
            response.setFccHeads(out.getFccHeads());
            response.setFullyCondemnedHeads(out.getFullyCondemnedHeads());
            int totalClassified = out.getRegularWholeHeads() + out.getFcbHeads() + out.getFccHeads() + out.getFullyCondemnedHeads();
            response.setTotalClassifiedHeads(totalClassified);
            response.setReconciliationVarianceHeads(out.getReconciliationVarianceHeads());
            response.setIsReconciled(out.getIsReconciled());
            response.setLiveWeightProcessedKg(out.getLiveWeightProcessedKg());
            response.setDressedWeightKg(out.getDressedWeightKg());
            response.setDressingYieldPercent(out.getDressingYieldPercent());
            response.setSaleableProductYieldPercent(out.getSaleableProductYieldPercent());

            if (Boolean.TRUE.equals(out.getIsReconciled())) {
                response.setReconciliationStatusMessage("Reconciliation Balanced: Processed heads (" +
                        out.getHeadsProcessed() + ") equal classified heads (" + totalClassified + ")");
            } else {
                response.setReconciliationStatusMessage("Discrepancy: Processed heads (" +
                        out.getHeadsProcessed() + ") differ from classified heads (" + totalClassified +
                        ") by " + out.getReconciliationVarianceHeads() + " heads");
            }
        } else {
            // Preview based on hourly logs and QA inspections
            int processed = resolveDailyProcessedHeads(order);
            int classifiedFromQa = qa.fcbHeads + qa.fccHeads + qa.fullyCondemnedHeads;
            int estimatedRegular = Math.max(0, processed - classifiedFromQa);

            response.setHeadsProcessed(processed);
            response.setRegularWholeHeads(estimatedRegular);
            response.setFcbHeads(qa.fcbHeads);
            response.setFccHeads(qa.fccHeads);
            response.setFullyCondemnedHeads(qa.fullyCondemnedHeads);
            int totalClassified = estimatedRegular + classifiedFromQa;
            response.setTotalClassifiedHeads(totalClassified);
            int variance = processed - totalClassified;
            response.setReconciliationVarianceHeads(variance);
            response.setIsReconciled(variance == 0 && processed > 0);
            response.setLiveWeightProcessedKg(BigDecimal.ZERO);
            response.setDressedWeightKg(BigDecimal.ZERO);
            response.setDressingYieldPercent(BigDecimal.ZERO);
            response.setSaleableProductYieldPercent(BigDecimal.ZERO);

            response.setReconciliationStatusMessage("Preview: Output not yet finalized. Estimated regular whole heads: " +
                    estimatedRegular + " based on " + processed + " processed heads and " + classifiedFromQa + " QA defects");
        }

        return response;
    }

    private QaMetrics aggregateQaMetrics(UUID orderId) {
        List<ProductionQaInspection> inspections = qaInspectionRepository.findByProductionOrderIdOrderByInspectedAtAsc(orderId);
        QaMetrics metrics = new QaMetrics();
        for (ProductionQaInspection i : inspections) {
            int heads = i.getAffectedHeads() != null ? i.getAffectedHeads() : 0;
            if (i.getDisposition() == QaProductDisposition.FCB) {
                metrics.fcbHeads += heads;
            } else if (i.getDisposition() == QaProductDisposition.FCC) {
                metrics.fccHeads += heads;
                if (i.getRecoveredPartsWeightKg() != null) {
                    metrics.fccRecoveredWeightKg = metrics.fccRecoveredWeightKg.add(i.getRecoveredPartsWeightKg());
                }
                if (i.getCondemnedPartsWeightKg() != null) {
                    metrics.fccCondemnedWeightKg = metrics.fccCondemnedWeightKg.add(i.getCondemnedPartsWeightKg());
                }
            } else if (i.getDisposition() == QaProductDisposition.FULLY_CONDEMNED) {
                metrics.fullyCondemnedHeads += heads;
                if (i.getFullyCondemnedWeightKg() != null) {
                    metrics.fullyCondemnedWeightKg = metrics.fullyCondemnedWeightKg.add(i.getFullyCondemnedWeightKg());
                }
            }
        }
        metrics.fccRecoveredWeightKg = metrics.fccRecoveredWeightKg.setScale(3, RoundingMode.HALF_UP);
        metrics.fccCondemnedWeightKg = metrics.fccCondemnedWeightKg.setScale(3, RoundingMode.HALF_UP);
        metrics.fullyCondemnedWeightKg = metrics.fullyCondemnedWeightKg.setScale(3, RoundingMode.HALF_UP);
        return metrics;
    }

    private void validateOutputExcludesDoaAndDaa(UUID orderId, ProductionOutput output) {
        if (output == null || receiptRepository == null) {
            return;
        }
        int headsProcessed = output.getHeadsProcessed() != null ? output.getHeadsProcessed() : 0;
        int dressedSaleableHeads = (output.getRegularWholeHeads() != null ? output.getRegularWholeHeads() : 0)
                + (output.getFcbHeads() != null ? output.getFcbHeads() : 0)
                + (output.getFccHeads() != null ? output.getFccHeads() : 0);
        int totalClassifiedHeads = dressedSaleableHeads
                + (output.getFullyCondemnedHeads() != null ? output.getFullyCondemnedHeads() : 0);

        if (headsProcessed <= 0 && totalClassifiedHeads <= 0) {
            return;
        }

        List<LiveChickenReceipt> receipts = receiptRepository.findByProductionOrderId(orderId);
        if (receipts == null || receipts.isEmpty()) {
            return;
        }

        int totalDelivered = 0;
        int totalDoa = 0;
        int totalDaa = 0;
        int totalAvailable = 0;
        for (LiveChickenReceipt r : receipts) {
            int delivered = r.getDeliveredHeads() != null ? r.getDeliveredHeads() : 0;
            int doa = r.getActualDoa() != null ? r.getActualDoa() : 0;
            int daa = r.getActualDaa() != null ? r.getActualDaa() : 0;
            int computedAvailable = Math.max(0, delivered - doa - daa);
            int available = r.getAvailableHeads() != null
                    ? Math.min(r.getAvailableHeads(), computedAvailable)
                    : computedAvailable;
            totalDelivered += delivered;
            totalDoa += doa;
            totalDaa += daa;
            totalAvailable += available;
        }

        if (headsProcessed > totalAvailable) {
            throw new IllegalArgumentException(
                    "Heads processed (" + headsProcessed + ") cannot exceed available live birds for processing (" +
                    totalAvailable + " out of " + totalDelivered + " delivered). DOA (" + totalDoa +
                    ") and DAA (" + totalDaa + ") birds must not be processed or dressed.");
        }
        if (totalClassifiedHeads > totalAvailable) {
            throw new IllegalArgumentException(
                    "Total dressed/classified heads (" + totalClassifiedHeads + ") cannot exceed available live birds for processing (" +
                    totalAvailable + " out of " + totalDelivered + " delivered). DOA (" + totalDoa +
                    ") and DAA (" + totalDaa + ") birds must not be processed or dressed.");
        }
    }

    private void validateDispositionWeights(ProductionOutput output) {
        if (output == null) {
            return;
        }
        BigDecimal dressedWt = output.getDressedWeightKg() != null ? output.getDressedWeightKg() : BigDecimal.ZERO;
        BigDecimal fcbWt = output.getFcbWeightKg() != null ? output.getFcbWeightKg() : BigDecimal.ZERO;
        BigDecimal fccRecWt = output.getFccRecoveredWeightKg() != null ? output.getFccRecoveredWeightKg() : BigDecimal.ZERO;
        BigDecimal combined = fcbWt.add(fccRecWt);
        if (combined.compareTo(dressedWt) > 0) {
            throw new IllegalArgumentException(
                    "FCB Whole Weight (" + fcbWt + " kg) + FCC Recovered Weight (" + fccRecWt + " kg) = " +
                    combined + " kg cannot exceed Total Dressed Chicken Weight (" + dressedWt + " kg).");
        }
    }

    private int resolveDailyProcessedHeads(ProductionOrder order) {
        if (order == null || order.getId() == null) return 0;
        int hourlySum = hourlyLogRepository.sumActualHeadsByProductionOrderId(order.getId());
        if (hourlySum > 0) return hourlySum;
        if (order.getActualHeadsProcessed() != null && order.getActualHeadsProcessed() > 0) {
            return order.getActualHeadsProcessed();
        }
        if (order.getTargetHeads() != null) {
            return order.getTargetHeads();
        }
        return 0;
    }

    private String generateOutputNumber(int year) {
        String prefix = "POUT-" + year + "-";
        List<String> topNumbers = outputRepository.findTopOutputNumbersByPrefix(prefix);
        int nextSeq = 1;
        if (!topNumbers.isEmpty()) {
            String latest = topNumbers.get(0);
            try {
                String numPart = latest.substring(prefix.length());
                nextSeq = Integer.parseInt(numPart) + 1;
            } catch (Exception ignored) {
                nextSeq = topNumbers.size() + 1;
            }
        }
        String formatted = String.format("%s%04d", prefix, nextSeq);
        while (outputRepository.findByOutputNumber(formatted).isPresent()) {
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

    public ProductionOutputResponse toOutputResponse(ProductionOutput o) {
        ProductionOutputResponse dto = new ProductionOutputResponse();
        dto.setId(o.getId());
        dto.setOutputNumber(o.getOutputNumber());

        if (o.getProductionOrder() != null) {
            dto.setProductionOrderId(o.getProductionOrder().getId());
            dto.setProductionOrderNumber(o.getProductionOrder().getOrderNumber());
            dto.setProductionDate(o.getProductionOrder().getProductionDate());
        }

        dto.setHeadsProcessed(o.getHeadsProcessed());
        dto.setLiveWeightProcessedKg(o.getLiveWeightProcessedKg());
        dto.setDressedWeightKg(o.getDressedWeightKg());

        dto.setRegularWholeHeads(o.getRegularWholeHeads());
        dto.setRegularWholeWeightKg(o.getRegularWholeWeightKg());

        dto.setFcbHeads(o.getFcbHeads());
        dto.setFcbWeightKg(o.getFcbWeightKg());

        dto.setFccHeads(o.getFccHeads());
        dto.setFccRecoveredWeightKg(o.getFccRecoveredWeightKg());
        dto.setFccCondemnedWeightKg(o.getFccCondemnedWeightKg());

        dto.setFullyCondemnedHeads(o.getFullyCondemnedHeads());
        dto.setFullyCondemnedWeightKg(o.getFullyCondemnedWeightKg());

        dto.setDressingYieldPercent(o.getDressingYieldPercent());
        dto.setSaleableProductYieldPercent(o.getSaleableProductYieldPercent());

        dto.setIsReconciled(o.getIsReconciled());
        dto.setReconciliationVarianceHeads(o.getReconciliationVarianceHeads());

        dto.setRemarks(o.getRemarks());

        if (o.getRecordedBy() != null) {
            dto.setRecordedById(o.getRecordedBy().getId());
            dto.setRecordedByName(o.getRecordedBy().getFirstName() + " " + o.getRecordedBy().getLastName());
        }

        dto.setRecordedAt(o.getRecordedAt());
        dto.setCreatedAt(o.getCreatedAt());
        dto.setUpdatedAt(o.getUpdatedAt());
        return dto;
    }

    private static class QaMetrics {
        int fcbHeads = 0;
        int fccHeads = 0;
        BigDecimal fccRecoveredWeightKg = BigDecimal.ZERO;
        BigDecimal fccCondemnedWeightKg = BigDecimal.ZERO;
        int fullyCondemnedHeads = 0;
        BigDecimal fullyCondemnedWeightKg = BigDecimal.ZERO;
    }
}
