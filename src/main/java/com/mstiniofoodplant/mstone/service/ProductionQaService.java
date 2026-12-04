package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.production.FccRecoveryDetailDto;
import com.mstiniofoodplant.mstone.dto.production.OrderQaSummaryResponse;
import com.mstiniofoodplant.mstone.dto.production.QaDefectFrequencyDto;
import com.mstiniofoodplant.mstone.dto.production.QaDefectReasonCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.QaDefectReasonResponse;
import com.mstiniofoodplant.mstone.dto.production.QaInspectionCreateRequest;
import com.mstiniofoodplant.mstone.dto.production.QaInspectionResponse;
import com.mstiniofoodplant.mstone.dto.production.QaInspectionUpdateRequest;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.enums.QaProductDisposition;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.ProductionAllowanceSetting;
import com.mstiniofoodplant.mstone.model.ProductionAuditLog;
import com.mstiniofoodplant.mstone.model.ProductionFccRecoveryDetail;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.model.ProductionQaInspection;
import com.mstiniofoodplant.mstone.model.QaDefectReason;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.ProductionAllowanceSettingRepository;
import com.mstiniofoodplant.mstone.repository.ProductionAuditLogRepository;
import com.mstiniofoodplant.mstone.repository.ProductionHourlyLogRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderRepository;
import com.mstiniofoodplant.mstone.repository.ProductionQaInspectionRepository;
import com.mstiniofoodplant.mstone.repository.QaDefectReasonRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProductionQaService {

    private final ProductionQaInspectionRepository inspectionRepository;
    private final QaDefectReasonRepository defectReasonRepository;
    private final ProductionAllowanceSettingRepository allowanceSettingRepository;
    private final ProductionOrderRepository orderRepository;
    private final ProductionHourlyLogRepository hourlyLogRepository;
    private final ProductionAuditLogRepository auditLogRepository;
    private final EmployeesRepository employeesRepository;
    private final CurrentUserResolver currentUserResolver;

    public ProductionQaService(
            ProductionQaInspectionRepository inspectionRepository,
            QaDefectReasonRepository defectReasonRepository,
            ProductionAllowanceSettingRepository allowanceSettingRepository,
            ProductionOrderRepository orderRepository,
            ProductionHourlyLogRepository hourlyLogRepository,
            ProductionAuditLogRepository auditLogRepository,
            EmployeesRepository employeesRepository,
            CurrentUserResolver currentUserResolver) {
        this.inspectionRepository = inspectionRepository;
        this.defectReasonRepository = defectReasonRepository;
        this.allowanceSettingRepository = allowanceSettingRepository;
        this.orderRepository = orderRepository;
        this.hourlyLogRepository = hourlyLogRepository;
        this.auditLogRepository = auditLogRepository;
        this.employeesRepository = employeesRepository;
        this.currentUserResolver = currentUserResolver;
    }

    /**
     * Retrieves active defect reasons.
     */
    @Transactional(readOnly = true)
    public List<QaDefectReasonResponse> getActiveDefectReasons(HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing QA defect reasons");
        return defectReasonRepository.findByIsActiveTrueOrderByDisplayOrderAsc().stream()
                .map(this::toDefectReasonResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all defect reasons (including inactive).
     */
    @Transactional(readOnly = true)
    public List<QaDefectReasonResponse> getAllDefectReasons(HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing all QA defect reasons");
        return defectReasonRepository.findAllByOrderByDisplayOrderAsc().stream()
                .map(this::toDefectReasonResponse)
                .collect(Collectors.toList());
    }

    /**
     * Creates a new master defect reason.
     */
    @Transactional
    public QaDefectReasonResponse createDefectReason(QaDefectReasonCreateRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionQaAccess(httpRequest, "Creating QA defect reason");
        String code = request.getReasonCode().trim().toUpperCase();

        if (defectReasonRepository.findByReasonCode(code).isPresent()) {
            throw new IllegalArgumentException("QA defect reason with code '" + code + "' already exists");
        }

        QaDefectReason reason = new QaDefectReason(
                code,
                request.getReasonName().trim(),
                request.getDescription(),
                request.getDisplayOrder() != null ? request.getDisplayOrder() : 0
        );

        QaDefectReason saved = defectReasonRepository.save(reason);
        return toDefectReasonResponse(saved);
    }

    /**
     * Records a new QA inspection batch.
     */
    @Transactional
    public QaInspectionResponse createInspection(QaInspectionCreateRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionQaAccess(httpRequest, "Recording QA inspection");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionOrder order = orderRepository.findById(request.getProductionOrderId())
                .orElseThrow(() -> new NoSuchElementException("Production order not found with ID: " + request.getProductionOrderId()));

        if (order.getStatus() == ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException("Cannot record QA inspections for a closed production order");
        }

        int year = (order.getProductionDate() != null) ? order.getProductionDate().getYear() : LocalDate.now().getYear();
        String inspectionNumber = generateInspectionNumber(year);

        BigDecimal fcbRate = getEffectiveFcbAllowanceRate();
        BigDecimal fccRate = getEffectiveFccAllowanceRate();
        int dailyProcessedHeads = resolveDailyProcessedHeads(order);

        ProductionQaInspection inspection = new ProductionQaInspection();
        inspection.setInspectionNumber(inspectionNumber);
        inspection.setProductionOrder(order);
        inspection.setDisposition(request.getDisposition());
        inspection.setAffectedHeads(request.getAffectedHeads());
        inspection.setFcbAllowanceRate(fcbRate);
        inspection.setFccAllowanceRate(fccRate);
        inspection.recalculateAllowances(dailyProcessedHeads);

        // Dispositions and weights handling
        applyWeightsAndDispositions(inspection, request.getDisposition(),
                request.getRecoveredPartsWeightKg(),
                request.getCondemnedPartsWeightKg(),
                request.getFullyCondemnedWeightKg());

        // Process parameters (conveyor speed, scalder temperature, stunner voltage)
        inspection.setConveyorSpeed(request.getConveyorSpeed());
        inspection.setScalderTemperature(request.getScalderTemperature());
        inspection.setStunnerVoltage(request.getStunnerVoltage());

        // Defect reasons
        if (request.getDefectReasonIds() != null && !request.getDefectReasonIds().isEmpty()) {
            Set<QaDefectReason> reasons = new HashSet<>(defectReasonRepository.findAllById(request.getDefectReasonIds()));
            inspection.setDefectReasons(reasons);
        }

        // FCC Recovery details
        if (request.getDisposition() == QaProductDisposition.FCC && request.getRecoveryDetails() != null) {
            for (FccRecoveryDetailDto detailDto : request.getRecoveryDetails()) {
                if (detailDto.getPartName() != null && detailDto.getWeightKg() != null) {
                    ProductionFccRecoveryDetail detail = new ProductionFccRecoveryDetail(
                            inspection,
                            detailDto.getPartName().trim(),
                            detailDto.getWeightKg(),
                            detailDto.getRemarks()
                    );
                    inspection.getRecoveryDetails().add(detail);
                }
            }
        }

        inspection.setRemarks(request.getRemarks());
        inspection.setInspectedBy(currentEmployee);
        inspection.setInspectedAt(request.getInspectedAt() != null ? request.getInspectedAt() : LocalDateTime.now());

        ProductionQaInspection saved = inspectionRepository.save(inspection);

        recordAuditLog(order, "production_qa_inspections", saved.getId(), "CREATE", currentEmployee,
                "Recorded QA inspection batch " + saved.getInspectionNumber() + ": " + saved.getAffectedHeads() +
                " heads classified as " + saved.getDisposition());

        return toInspectionResponse(saved);
    }

    /**
     * Updates an existing QA inspection batch.
     */
    @Transactional
    public QaInspectionResponse updateInspection(UUID id, QaInspectionUpdateRequest request, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionQaAccess(httpRequest, "Updating QA inspection");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionQaInspection inspection = inspectionRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("QA inspection not found with ID: " + id));

        ProductionOrder order = inspection.getProductionOrder();
        if (order.getStatus() == ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException("Cannot update QA inspections for a closed production order");
        }

        if (request.getDisposition() != null) {
            inspection.setDisposition(request.getDisposition());
        }

        if (request.getAffectedHeads() != null) {
            inspection.setAffectedHeads(request.getAffectedHeads());
        }

        applyWeightsAndDispositions(inspection, inspection.getDisposition(),
                request.getRecoveredPartsWeightKg(),
                request.getCondemnedPartsWeightKg(),
                request.getFullyCondemnedWeightKg());

        if (request.getConveyorSpeed() != null) {
            inspection.setConveyorSpeed(request.getConveyorSpeed());
        }
        if (request.getScalderTemperature() != null) {
            inspection.setScalderTemperature(request.getScalderTemperature());
        }
        if (request.getStunnerVoltage() != null) {
            inspection.setStunnerVoltage(request.getStunnerVoltage());
        }

        if (request.getDefectReasonIds() != null) {
            Set<QaDefectReason> reasons = new HashSet<>(defectReasonRepository.findAllById(request.getDefectReasonIds()));
            inspection.setDefectReasons(reasons);
        }

        if (request.getRecoveryDetails() != null) {
            inspection.getRecoveryDetails().clear();
            if (inspection.getDisposition() == QaProductDisposition.FCC) {
                for (FccRecoveryDetailDto detailDto : request.getRecoveryDetails()) {
                    if (detailDto.getPartName() != null && detailDto.getWeightKg() != null) {
                        ProductionFccRecoveryDetail detail = new ProductionFccRecoveryDetail(
                                inspection,
                                detailDto.getPartName().trim(),
                                detailDto.getWeightKg(),
                                detailDto.getRemarks()
                        );
                        inspection.getRecoveryDetails().add(detail);
                    }
                }
            }
        }

        if (request.getRemarks() != null) {
            inspection.setRemarks(request.getRemarks());
        }

        if (request.getInspectedAt() != null) {
            inspection.setInspectedAt(request.getInspectedAt());
        }

        int dailyProcessedHeads = resolveDailyProcessedHeads(order);
        inspection.recalculateAllowances(dailyProcessedHeads);

        ProductionQaInspection updated = inspectionRepository.save(inspection);

        recordAuditLog(order, "production_qa_inspections", updated.getId(), "UPDATE", currentEmployee,
                "Updated QA inspection batch " + updated.getInspectionNumber() + ": " + updated.getAffectedHeads() +
                " heads classified as " + updated.getDisposition());

        return toInspectionResponse(updated);
    }

    /**
     * Deletes a QA inspection batch.
     */
    @Transactional
    public void deleteInspection(UUID id, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionQaAccess(httpRequest, "Deleting QA inspection");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionQaInspection inspection = inspectionRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("QA inspection not found with ID: " + id));

        ProductionOrder order = inspection.getProductionOrder();
        if (order.getStatus() == ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException("Cannot delete QA inspections from a closed production order");
        }

        inspectionRepository.delete(inspection);

        recordAuditLog(order, "production_qa_inspections", inspection.getId(), "DELETE", currentEmployee,
                "Deleted QA inspection batch " + inspection.getInspectionNumber());
    }

    /**
     * Retrieves a single QA inspection by ID.
     */
    @Transactional(readOnly = true)
    public QaInspectionResponse getInspectionById(UUID id, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing QA inspection");
        ProductionQaInspection inspection = inspectionRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("QA inspection not found with ID: " + id));
        return toInspectionResponse(inspection);
    }

    /**
     * Lists QA inspections with optional filters.
     */
    @Transactional(readOnly = true)
    public List<QaInspectionResponse> getInspections(
            UUID orderId,
            QaProductDisposition disposition,
            LocalDateTime startDate,
            LocalDateTime endDate,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Listing QA inspections");
        return inspectionRepository.findFiltered(orderId, disposition, startDate, endDate).stream()
                .map(this::toInspectionResponse)
                .collect(Collectors.toList());
    }

    /**
     * Calculates order-level QA summary comparing FCB and FCC actuals against allowances.
     */
    @Transactional(readOnly = true)
    public OrderQaSummaryResponse getOrderQaSummary(UUID orderId, HttpServletRequest httpRequest) {
        currentUserResolver.requireProductionViewAccess(httpRequest, "Viewing order QA summary");

        ProductionOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Production order not found with ID: " + orderId));

        List<ProductionQaInspection> inspections = inspectionRepository.findByProductionOrderIdOrderByInspectedAtAsc(orderId);

        BigDecimal fcbRate = getEffectiveFcbAllowanceRate();
        BigDecimal fccRate = getEffectiveFccAllowanceRate();
        int dailyProcessedHeads = resolveDailyProcessedHeads(order);

        int fcbAllowanceHeads = (dailyProcessedHeads > 0)
                ? (int) Math.round(dailyProcessedHeads * fcbRate.doubleValue())
                : 0;
        int fccAllowanceHeads = (dailyProcessedHeads > 0)
                ? (int) Math.round(dailyProcessedHeads * fccRate.doubleValue())
                : 0;

        int totalFcbHeads = 0;
        int totalFccHeads = 0;
        BigDecimal totalFccRecoveredWeightKg = BigDecimal.ZERO;
        BigDecimal totalFccCondemnedWeightKg = BigDecimal.ZERO;
        int totalFullyCondemnedHeads = 0;
        BigDecimal totalFullyCondemnedWeightKg = BigDecimal.ZERO;

        // Reason aggregation: reasonId -> [occurrenceBatches, affectedHeads]
        Map<UUID, int[]> reasonStats = new HashMap<>();
        Map<UUID, QaDefectReason> reasonMap = new HashMap<>();

        for (ProductionQaInspection i : inspections) {
            int heads = (i.getAffectedHeads() != null) ? i.getAffectedHeads() : 0;

            if (i.getDisposition() == QaProductDisposition.FCB) {
                totalFcbHeads += heads;
            } else if (i.getDisposition() == QaProductDisposition.FCC) {
                totalFccHeads += heads;
                if (i.getRecoveredPartsWeightKg() != null) {
                    totalFccRecoveredWeightKg = totalFccRecoveredWeightKg.add(i.getRecoveredPartsWeightKg());
                }
                if (i.getCondemnedPartsWeightKg() != null) {
                    totalFccCondemnedWeightKg = totalFccCondemnedWeightKg.add(i.getCondemnedPartsWeightKg());
                }
            } else if (i.getDisposition() == QaProductDisposition.FULLY_CONDEMNED) {
                totalFullyCondemnedHeads += heads;
                if (i.getFullyCondemnedWeightKg() != null) {
                    totalFullyCondemnedWeightKg = totalFullyCondemnedWeightKg.add(i.getFullyCondemnedWeightKg());
                }
            }

            if (i.getDefectReasons() != null) {
                for (QaDefectReason reason : i.getDefectReasons()) {
                    reasonMap.put(reason.getId(), reason);
                    reasonStats.compute(reason.getId(), (k, v) -> {
                        if (v == null) {
                            return new int[]{1, heads};
                        } else {
                            v[0] += 1;
                            v[1] += heads;
                            return v;
                        }
                    });
                }
            }
        }

        // Total unique defective heads is the sum of mutually exclusive dispositions
        int totalUniqueDefectiveHeads = totalFcbHeads + totalFccHeads + totalFullyCondemnedHeads;

        double fcbRatePercent = (dailyProcessedHeads > 0)
                ? round2(((double) totalFcbHeads / dailyProcessedHeads) * 100.0)
                : 0.0;
        double fccRatePercent = (dailyProcessedHeads > 0)
                ? round2(((double) totalFccHeads / dailyProcessedHeads) * 100.0)
                : 0.0;
        double condemnationRatePercent = (dailyProcessedHeads > 0)
                ? round2(((double) totalFullyCondemnedHeads / dailyProcessedHeads) * 100.0)
                : 0.0;

        boolean fcbExceeded = totalFcbHeads > fcbAllowanceHeads;
        boolean fccExceeded = totalFccHeads > fccAllowanceHeads;

        List<QaDefectFrequencyDto> defectFrequencies = new ArrayList<>();
        for (Map.Entry<UUID, int[]> entry : reasonStats.entrySet()) {
            QaDefectReason r = reasonMap.get(entry.getKey());
            defectFrequencies.add(new QaDefectFrequencyDto(
                    r.getId(),
                    r.getReasonCode(),
                    r.getReasonName(),
                    entry.getValue()[0],
                    entry.getValue()[1]
            ));
        }
        defectFrequencies.sort((a, b) -> Integer.compare(b.getOccurrenceBatches(), a.getOccurrenceBatches()));

        List<QaInspectionResponse> inspectionDtos = inspections.stream()
                .map(this::toInspectionResponse)
                .collect(Collectors.toList());

        OrderQaSummaryResponse summary = new OrderQaSummaryResponse();
        summary.setProductionOrderId(order.getId());
        summary.setProductionOrderNumber(order.getOrderNumber());
        summary.setProductionDate(order.getProductionDate());
        summary.setOrderStatus(order.getStatus());
        summary.setDailyProcessedHeads(dailyProcessedHeads);
        summary.setTotalInspectionsCount(inspections.size());

        summary.setFcbAllowanceRate(fcbRate);
        summary.setFcbAllowanceHeads(fcbAllowanceHeads);
        summary.setTotalFcbHeads(totalFcbHeads);
        summary.setFcbRatePercent(fcbRatePercent);
        summary.setFcbExceeded(fcbExceeded);

        summary.setFccAllowanceRate(fccRate);
        summary.setFccAllowanceHeads(fccAllowanceHeads);
        summary.setTotalFccHeads(totalFccHeads);
        summary.setFccRatePercent(fccRatePercent);
        summary.setFccExceeded(fccExceeded);
        summary.setTotalFccRecoveredWeightKg(totalFccRecoveredWeightKg.setScale(3, RoundingMode.HALF_UP));
        summary.setTotalFccCondemnedWeightKg(totalFccCondemnedWeightKg.setScale(3, RoundingMode.HALF_UP));

        summary.setTotalFullyCondemnedHeads(totalFullyCondemnedHeads);
        summary.setTotalFullyCondemnedWeightKg(totalFullyCondemnedWeightKg.setScale(3, RoundingMode.HALF_UP));
        summary.setCondemnationRatePercent(condemnationRatePercent);

        summary.setTotalUniqueDefectiveHeads(totalUniqueDefectiveHeads);
        summary.setDefectFrequencies(defectFrequencies);
        summary.setInspections(inspectionDtos);

        return summary;
    }

    /**
     * Resolves daily processed heads for the order.
     */
    public int resolveDailyProcessedHeads(ProductionOrder order) {
        if (order == null || order.getId() == null) return 0;
        int hourlySum = hourlyLogRepository.sumActualHeadsByProductionOrderId(order.getId());
        if (hourlySum > 0) {
            return hourlySum;
        }
        if (order.getActualHeadsProcessed() != null && order.getActualHeadsProcessed() > 0) {
            return order.getActualHeadsProcessed();
        }
        if (order.getTargetHeads() != null) {
            return order.getTargetHeads();
        }
        return 0;
    }

    /**
     * Fetches effective FCB rate (defaults to 0.040000 / 4%).
     */
    public BigDecimal getEffectiveFcbAllowanceRate() {
        return allowanceSettingRepository.findByAllowanceType("FCB")
                .map(ProductionAllowanceSetting::getRate)
                .orElse(ProductionQaInspection.DEFAULT_FCB_ALLOWANCE_RATE);
    }

    /**
     * Fetches effective FCC rate (defaults to 0.010000 / 1%).
     */
    public BigDecimal getEffectiveFccAllowanceRate() {
        return allowanceSettingRepository.findByAllowanceType("FCC")
                .map(ProductionAllowanceSetting::getRate)
                .orElse(ProductionQaInspection.DEFAULT_FCC_ALLOWANCE_RATE);
    }

    private void applyWeightsAndDispositions(
            ProductionQaInspection inspection,
            QaProductDisposition disposition,
            BigDecimal recoveredWeight,
            BigDecimal condemnedWeight,
            BigDecimal fullyCondemnedWeight) {
        if (disposition == QaProductDisposition.FCC) {
            if (recoveredWeight != null) inspection.setRecoveredPartsWeightKg(recoveredWeight);
            if (condemnedWeight != null) inspection.setCondemnedPartsWeightKg(condemnedWeight);
            inspection.setFullyCondemnedWeightKg(null);
        } else if (disposition == QaProductDisposition.FULLY_CONDEMNED) {
            if (fullyCondemnedWeight != null) inspection.setFullyCondemnedWeightKg(fullyCondemnedWeight);
            inspection.setRecoveredPartsWeightKg(null);
            inspection.setCondemnedPartsWeightKg(null);
        } else { // FCB
            inspection.setRecoveredPartsWeightKg(null);
            inspection.setCondemnedPartsWeightKg(null);
            inspection.setFullyCondemnedWeightKg(null);
        }
    }

    private String generateInspectionNumber(int year) {
        String prefix = "QAI-" + year + "-";
        List<String> topNumbers = inspectionRepository.findTopInspectionNumbersByPrefix(prefix);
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
        while (inspectionRepository.findByInspectionNumber(formatted).isPresent()) {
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

    private double round2(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public QaDefectReasonResponse toDefectReasonResponse(QaDefectReason r) {
        QaDefectReasonResponse dto = new QaDefectReasonResponse();
        dto.setId(r.getId());
        dto.setReasonCode(r.getReasonCode());
        dto.setReasonName(r.getReasonName());
        dto.setDescription(r.getDescription());
        dto.setIsActive(r.getIsActive());
        dto.setDisplayOrder(r.getDisplayOrder());
        dto.setCreatedAt(r.getCreatedAt());
        dto.setUpdatedAt(r.getUpdatedAt());
        return dto;
    }

    public QaInspectionResponse toInspectionResponse(ProductionQaInspection i) {
        QaInspectionResponse dto = new QaInspectionResponse();
        dto.setId(i.getId());
        dto.setInspectionNumber(i.getInspectionNumber());

        if (i.getProductionOrder() != null) {
            dto.setProductionOrderId(i.getProductionOrder().getId());
            dto.setProductionOrderNumber(i.getProductionOrder().getOrderNumber());
            dto.setProductionDate(i.getProductionOrder().getProductionDate());
        }

        dto.setDisposition(i.getDisposition());
        dto.setAffectedHeads(i.getAffectedHeads());
        dto.setFcbAllowanceRate(i.getFcbAllowanceRate());
        dto.setFcbAllowanceHeads(i.getFcbAllowanceHeads());
        dto.setFccAllowanceRate(i.getFccAllowanceRate());
        dto.setFccAllowanceHeads(i.getFccAllowanceHeads());

        dto.setRecoveredPartsWeightKg(i.getRecoveredPartsWeightKg());
        dto.setCondemnedPartsWeightKg(i.getCondemnedPartsWeightKg());
        dto.setFullyCondemnedWeightKg(i.getFullyCondemnedWeightKg());

        dto.setConveyorSpeed(i.getConveyorSpeed());
        dto.setScalderTemperature(i.getScalderTemperature());
        dto.setStunnerVoltage(i.getStunnerVoltage());

        if (i.getDefectReasons() != null) {
            dto.setDefectReasons(i.getDefectReasons().stream()
                    .map(this::toDefectReasonResponse)
                    .collect(Collectors.toList()));
        }

        if (i.getRecoveryDetails() != null) {
            dto.setRecoveryDetails(i.getRecoveryDetails().stream()
                    .map(r -> new FccRecoveryDetailDto(r.getPartName(), r.getWeightKg(), r.getRemarks()))
                    .collect(Collectors.toList()));
        }

        dto.setRemarks(i.getRemarks());

        if (i.getInspectedBy() != null) {
            dto.setInspectedById(i.getInspectedBy().getId());
            dto.setInspectedByName(i.getInspectedBy().getFirstName() + " " + i.getInspectedBy().getLastName());
        }

        dto.setInspectedAt(i.getInspectedAt());
        dto.setCreatedAt(i.getCreatedAt());
        dto.setUpdatedAt(i.getUpdatedAt());
        return dto;
    }
}
