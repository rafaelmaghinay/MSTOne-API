package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.custody.FcaAllocationCreateRequest;
import com.mstiniofoodplant.mstone.dto.custody.FcaAllocationResponse;
import com.mstiniofoodplant.mstone.dto.custody.MarinationBatchCreateRequest;
import com.mstiniofoodplant.mstone.dto.custody.MarinationBatchReleaseRequest;
import com.mstiniofoodplant.mstone.dto.custody.MarinationBatchResponse;
import com.mstiniofoodplant.mstone.dto.custody.MarinationMonitoringCheckRequest;
import com.mstiniofoodplant.mstone.dto.custody.MarinationMonitoringCheckResponse;
import com.mstiniofoodplant.mstone.enums.BirdStockLocationType;
import com.mstiniofoodplant.mstone.enums.BirdStockMovementType;
import com.mstiniofoodplant.mstone.enums.FcaAllocationStatus;
import com.mstiniofoodplant.mstone.enums.FcaDestination;
import com.mstiniofoodplant.mstone.enums.MarinationBatchStatus;
import com.mstiniofoodplant.mstone.enums.MarinationMethod;
import com.mstiniofoodplant.mstone.model.BirdStockBalance;
import com.mstiniofoodplant.mstone.model.BirdStockLocation;
import com.mstiniofoodplant.mstone.model.BirdStockProduct;
import com.mstiniofoodplant.mstone.model.BirdStockReceipt;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.FcaAllocation;
import com.mstiniofoodplant.mstone.model.MarinationBatch;
import com.mstiniofoodplant.mstone.model.MarinationMonitoringCheck;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.repository.BirdStockBalanceRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockLocationRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockProductRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockReceiptRepository;
import com.mstiniofoodplant.mstone.repository.FcaAllocationRepository;
import com.mstiniofoodplant.mstone.repository.MarinationBatchRepository;
import com.mstiniofoodplant.mstone.repository.MarinationMonitoringCheckRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class FcaMarinationService {

    private static final long NEARLY_COMPLETE_THRESHOLD_MINUTES = 30L;
    private static final BigDecimal MAX_SAFE_HOLDING_TEMP_C = new BigDecimal("4.0");

    private final FcaAllocationRepository fcaAllocationRepository;
    private final MarinationBatchRepository marinationBatchRepository;
    private final MarinationMonitoringCheckRepository monitoringCheckRepository;
    private final ProductionOrderRepository productionOrderRepository;
    private final BirdStockProductRepository productRepository;
    private final BirdStockLocationRepository locationRepository;
    private final BirdStockBalanceRepository balanceRepository;
    private final BirdStockReceiptRepository receiptRepository;
    private final BirdStockCustodyService custodyService;
    private final NotificationService notificationService;
    private final CurrentUserResolver currentUserResolver;

    public FcaMarinationService(
            FcaAllocationRepository fcaAllocationRepository,
            MarinationBatchRepository marinationBatchRepository,
            MarinationMonitoringCheckRepository monitoringCheckRepository,
            ProductionOrderRepository productionOrderRepository,
            BirdStockProductRepository productRepository,
            BirdStockLocationRepository locationRepository,
            BirdStockBalanceRepository balanceRepository,
            BirdStockReceiptRepository receiptRepository,
            BirdStockCustodyService custodyService,
            NotificationService notificationService,
            CurrentUserResolver currentUserResolver) {
        this.fcaAllocationRepository = fcaAllocationRepository;
        this.marinationBatchRepository = marinationBatchRepository;
        this.monitoringCheckRepository = monitoringCheckRepository;
        this.productionOrderRepository = productionOrderRepository;
        this.productRepository = productRepository;
        this.locationRepository = locationRepository;
        this.balanceRepository = balanceRepository;
        this.receiptRepository = receiptRepository;
        this.custodyService = custodyService;
        this.notificationService = notificationService;
        this.currentUserResolver = currentUserResolver;
    }

    // =========================================================================
    // 1. FCA ALLOCATION & PRODUCTION-TO-HOLDING-ROOM HANDOVER
    // =========================================================================

    @Transactional
    public FcaAllocationResponse createFcaAllocation(FcaAllocationCreateRequest req, HttpServletRequest httpRequest) {
        currentUserResolver.requireFcaAllocateAccess(httpRequest, "Recording FCA allocation and handover");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionOrder order = productionOrderRepository.findById(req.getProductionOrderId())
                .orElseThrow(() -> new NoSuchElementException("Production order not found: " + req.getProductionOrderId()));

        int heads = safeInt(req.getFcaHeads());
        BigDecimal weight = safeDec(req.getFcaWeightKg());
        if (heads <= 0 && weight.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("FCA allocation must specify positive heads or weight (kg).");
        }

        BirdStockProduct product = resolveFcaProduct(req.getDestination());
        BirdStockLocation holdingRoom = resolveHoldingRoom(req.getHoldingLocationId(), req.getDestination());

        String allocationNumber = generateAllocationNumber();
        String receiptRemarks = "FCA Allocation " + allocationNumber + " (" + req.getDestination()
                + ") from Production Order " + order.getOrderNumber()
                + (req.getRemarks() != null && !req.getRemarks().isBlank() ? " - " + req.getRemarks().trim() : "");

        BirdStockReceipt handoverReceipt = custodyService.createPendingFcaHandoverReceipt(
                order, product, holdingRoom, heads, weight, currentEmployee, receiptRemarks);

        FcaAllocation allocation = new FcaAllocation();
        allocation.setAllocationNumber(allocationNumber);
        allocation.setProductionOrder(order);
        allocation.setAllocationDate(req.getAllocationDate() != null ? req.getAllocationDate() : LocalDate.now());
        allocation.setDestination(req.getDestination());
        allocation.setFcaHeads(heads);
        allocation.setFcaWeightKg(weight);
        allocation.setStatus(FcaAllocationStatus.HANDED_OVER);
        allocation.setHandoverReceipt(handoverReceipt);
        allocation.setHoldingLocation(holdingRoom);
        allocation.setRecordedBy(currentEmployee);
        allocation.setRecordedAt(LocalDateTime.now());
        allocation.setRemarks(req.getRemarks());

        FcaAllocation saved = fcaAllocationRepository.save(allocation);

        sendRoleNotificationSafely(
                "STOCK_CUSTODIAN",
                "FCA Handover Ready for Holding Room Confirmation",
                "FCA Allocation " + saved.getAllocationNumber() + " (" + saved.getDestination() + ") from Order "
                        + order.getOrderNumber() + " (" + heads + " heads / " + weight + " kg) is ready for physical confirmation at "
                        + holdingRoom.getLocationName() + " [Receipt " + handoverReceipt.getReceiptNumber() + "].",
                "FCA_HANDOVER_READY",
                "HIGH",
                "/bird-custody/receiving",
                handoverReceipt.getId() != null ? handoverReceipt.getId().toString() : null,
                "BIRD_STOCK_RECEIPT"
        );

        return toFcaAllocationResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FcaAllocationResponse> getFcaAllocations(
            LocalDate startDate,
            LocalDate endDate,
            FcaDestination destination,
            UUID productionOrderId,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireCustodyViewAccess(httpRequest, "Viewing FCA allocations");
        List<FcaAllocation> list = (startDate != null && endDate != null)
                ? fcaAllocationRepository.findByAllocationDateBetweenOrderByAllocationDateDescRecordedAtDesc(startDate, endDate)
                : fcaAllocationRepository.findAllByOrderByAllocationDateDescRecordedAtDesc();

        return list.stream()
                .filter(a -> destination == null || a.getDestination() == destination)
                .filter(a -> productionOrderId == null || (a.getProductionOrder() != null && productionOrderId.equals(a.getProductionOrder().getId())))
                .map(this::toFcaAllocationResponse)
                .collect(Collectors.toList());
    }

    // =========================================================================
    // 2. MARINATION BATCH MANAGEMENT (6H TUMBLER PREP / 8H RUBBED MARINATION)
    // =========================================================================

    @Transactional
    public MarinationBatchResponse createMarinationBatch(MarinationBatchCreateRequest req, HttpServletRequest httpRequest) {
        currentUserResolver.requireCustodyOperateAccess(httpRequest, "Creating marination batch");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        int heads = safeInt(req.getInitialHeads());
        BigDecimal weight = safeDec(req.getInitialWeightKg());
        if (heads <= 0 && weight.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Marination batch must specify positive initial heads or weight (kg).");
        }

        FcaAllocation fcaAllocation = null;
        ProductionOrder order = null;
        BirdStockReceipt handoverReceipt = null;
        BirdStockLocation location = null;

        if (req.getFcaAllocationId() != null) {
            fcaAllocation = fcaAllocationRepository.findById(req.getFcaAllocationId())
                    .orElseThrow(() -> new NoSuchElementException("FCA allocation not found: " + req.getFcaAllocationId()));
            if (fcaAllocation.getDestination() != FcaDestination.MARINATION) {
                throw new IllegalStateException("FCA allocation " + fcaAllocation.getAllocationNumber()
                        + " is assigned to " + fcaAllocation.getDestination() + ", not MARINATION.");
            }
            if (fcaAllocation.getStatus() != FcaAllocationStatus.CONFIRMED_IN_CUSTODY) {
                throw new IllegalStateException("FCA allocation " + fcaAllocation.getAllocationNumber()
                        + " must be confirmed in custody before creating a marination batch. Current status: " + fcaAllocation.getStatus());
            }
            order = fcaAllocation.getProductionOrder();
            handoverReceipt = fcaAllocation.getHandoverReceipt();
            location = fcaAllocation.getHoldingLocation();
        }

        if (req.getProductionOrderId() != null) {
            order = productionOrderRepository.findById(req.getProductionOrderId())
                    .orElseThrow(() -> new NoSuchElementException("Production order not found: " + req.getProductionOrderId()));
        }
        if (req.getHandoverReceiptId() != null) {
            handoverReceipt = receiptRepository.findById(req.getHandoverReceiptId())
                    .orElseThrow(() -> new NoSuchElementException("Handover receipt not found: " + req.getHandoverReceiptId()));
        }
        if (req.getLocationId() != null) {
            location = locationRepository.findById(req.getLocationId())
                    .orElseThrow(() -> new NoSuchElementException("Holding room location not found: " + req.getLocationId()));
        }
        if (location == null) {
            location = resolveHoldingRoom(null, FcaDestination.MARINATION);
        }

        BirdStockProduct product = req.getProductId() != null
                ? productRepository.findById(req.getProductId())
                .orElseThrow(() -> new NoSuchElementException("Bird stock product not found: " + req.getProductId()))
                : resolveFcaProduct(FcaDestination.MARINATION);

        // Verify confirmed holding-room balance is sufficient before staging the marination batch
        BirdStockBalance balance = balanceRepository.findByProductIdAndLocationId(product.getId(), location.getId())
                .orElse(null);
        int availableHeads = balance != null ? safeInt(balance.getHeadsOnHand()) : 0;
        BigDecimal availableWeight = balance != null ? safeDec(balance.getWeightKgOnHand()) : BigDecimal.ZERO;
        if (availableHeads < heads || availableWeight.compareTo(weight) < 0) {
            throw new IllegalStateException("Insufficient confirmed FCA stock in " + location.getLocationName()
                    + " to create marination batch. Available: " + availableHeads + " heads / " + availableWeight
                    + " kg; Requested: " + heads + " heads / " + weight + " kg.");
        }

        MarinationMethod method = req.getMarinationMethod();
        MarinationBatch batch = new MarinationBatch();
        batch.setBatchNumber(generateBatchNumber());
        batch.setProductionOrder(order);
        batch.setFcaAllocation(fcaAllocation);
        batch.setHandoverReceipt(handoverReceipt);
        batch.setProduct(product);
        batch.setLocation(location);
        batch.setMarinationMethod(method);
        batch.setCuringDurationHours(method.getCuringDurationHours());
        batch.setNextProcess(method.getNextProcess());
        batch.setInitialHeads(heads);
        batch.setInitialWeightKg(weight);
        batch.setStatus(MarinationBatchStatus.CREATED);
        batch.setCreatedBy(currentEmployee);
        batch.setRemarks(req.getRemarks());

        MarinationBatch saved = marinationBatchRepository.save(batch);
        return toBatchResponse(saved, true);
    }

    /**
     * Explicitly starts the curing timer ONLY when curing begins.
     * Computes requiredCompletionAt = curingStartedAt + 6h (Tumbler Prep) or 8h (Rubbed Marination).
     */
    @Transactional
    public MarinationBatchResponse startCuring(UUID batchId, HttpServletRequest httpRequest) {
        currentUserResolver.requireCustodyOperateAccess(httpRequest, "Starting marination curing timer");
        MarinationBatch batch = marinationBatchRepository.findById(batchId)
                .orElseThrow(() -> new NoSuchElementException("Marination batch not found: " + batchId));

        if (batch.getStatus() != MarinationBatchStatus.CREATED) {
            throw new IllegalStateException("Curing timer can only be started for CREATED batches. Current status: " + batch.getStatus());
        }

        LocalDateTime now = LocalDateTime.now();
        int durationHours = batch.getCuringDurationHours() != null
                ? batch.getCuringDurationHours()
                : batch.getMarinationMethod().getCuringDurationHours();

        batch.setStatus(MarinationBatchStatus.CURING);
        batch.setCuringStartedAt(now);
        batch.setRequiredCompletionAt(now.plusHours(durationHours));
        batch.setNearlyCompleteNotified(false);
        batch.setCompletedNotified(false);

        return toBatchResponse(marinationBatchRepository.save(batch), true);
    }

    /**
     * Records holding-room temperature & food-safety checks during curing.
     */
    @Transactional
    public MarinationMonitoringCheckResponse recordMonitoringCheck(
            UUID batchId,
            MarinationMonitoringCheckRequest req,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireFcaAllocateAccess(httpRequest, "Recording marination holding-room temperature check");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        MarinationBatch batch = marinationBatchRepository.findById(batchId)
                .orElseThrow(() -> new NoSuchElementException("Marination batch not found: " + batchId));

        if (batch.getStatus() == MarinationBatchStatus.CANCELLED) {
            throw new IllegalStateException("Cannot record monitoring checks for a cancelled marination batch.");
        }

        MarinationMonitoringCheck check = new MarinationMonitoringCheck();
        check.setBatch(batch);
        check.setCheckType(req.getCheckType() != null && !req.getCheckType().isBlank()
                ? req.getCheckType().trim().toUpperCase()
                : "HOLDING_ROOM_TEMP");
        check.setHoldingRoomTempC(req.getHoldingRoomTempC());
        check.setProductCoreTempC(req.getProductCoreTempC());

        boolean withinSpec = req.getIsWithinSpec() != null
                ? req.getIsWithinSpec()
                : (req.getHoldingRoomTempC() == null || req.getHoldingRoomTempC().compareTo(MAX_SAFE_HOLDING_TEMP_C) <= 0);
        check.setIsWithinSpec(withinSpec);
        check.setCheckedBy(currentEmployee);
        check.setCheckedAt(LocalDateTime.now());
        check.setRemarks(req.getRemarks());

        MarinationMonitoringCheck saved = monitoringCheckRepository.save(check);

        if (!withinSpec) {
            String title = "Marination Holding-Room Temperature Alert: " + batch.getBatchNumber();
            String msg = "Out-of-spec temperature check recorded for marination batch " + batch.getBatchNumber()
                    + " at " + (batch.getLocation() != null ? batch.getLocation().getLocationName() : "Holding Room")
                    + " (Room: " + req.getHoldingRoomTempC() + "°C, Core: " + req.getProductCoreTempC() + "°C).";
            String refId = batch.getId() != null ? batch.getId().toString() : null;
            sendRoleNotificationSafely("QA", title, msg, "MARINATION_TEMP_ALERT", "HIGH", "/bird-custody/marination", refId, "MARINATION_BATCH");
            sendRoleNotificationSafely("PRODUCTION_SUPERVISOR", title, msg, "MARINATION_TEMP_ALERT", "HIGH", "/bird-custody/marination", refId, "MARINATION_BATCH");
        }

        return toMonitoringCheckResponse(saved);
    }

    /**
     * Marks curing completed (READY_FOR_RELEASE).
     * NEVER auto-releases stock — explicit authorized release is always required.
     */
    @Transactional
    public MarinationBatchResponse completeCuring(UUID batchId, HttpServletRequest httpRequest) {
        currentUserResolver.requireCustodyOperateAccess(httpRequest, "Marking marination curing complete");
        MarinationBatch batch = marinationBatchRepository.findById(batchId)
                .orElseThrow(() -> new NoSuchElementException("Marination batch not found: " + batchId));

        if (batch.getStatus() != MarinationBatchStatus.CURING) {
            throw new IllegalStateException("Only CURING batches can be marked READY_FOR_RELEASE. Current status: " + batch.getStatus());
        }

        LocalDateTime now = LocalDateTime.now();
        if (batch.getRequiredCompletionAt() != null && now.isBefore(batch.getRequiredCompletionAt())) {
            throw new IllegalStateException("Required curing duration (" + batch.getCuringDurationHours()
                    + "h) has not elapsed yet (completes at " + batch.getRequiredCompletionAt()
                    + "). For early release, use the authorized release endpoint with an early-release reason.");
        }

        batch.setStatus(MarinationBatchStatus.READY_FOR_RELEASE);
        batch.setCuringCompletedAt(now);
        batch.setNearlyCompleteNotified(true);
        batch.setCompletedNotified(true);
        MarinationBatch saved = marinationBatchRepository.save(batch);

        notifyCuringCompleted(saved);
        return toBatchResponse(saved, true);
    }

    /**
     * Releases a cured marination batch to the next processing stage (Tumbler or Next Processing Stage).
     * - Normal release: timer elapsed or READY_FOR_RELEASE.
     * - Early release: requires authorized approver (Production Supervisor, Supervisor, QA, COO, CEO, Admin)
     *   AND a mandatory earlyReleaseReason.
     * - Deducts stock from holding room through the central custody ledger (MARINATION_RELEASE_OUT).
     * - Tracks any heads/weight discrepancy between initial batch quantity and released quantity.
     */
    @Transactional
    public MarinationBatchResponse releaseBatch(
            UUID batchId,
            MarinationBatchReleaseRequest req,
            HttpServletRequest httpRequest) {
        MarinationBatch batch = marinationBatchRepository.findById(batchId)
                .orElseThrow(() -> new NoSuchElementException("Marination batch not found: " + batchId));

        if (batch.getStatus() != MarinationBatchStatus.CURING && batch.getStatus() != MarinationBatchStatus.READY_FOR_RELEASE) {
            throw new IllegalStateException("Only CURING or READY_FOR_RELEASE marination batches can be released. Current status: " + batch.getStatus());
        }

        LocalDateTime now = LocalDateTime.now();
        boolean timerElapsed = batch.getRequiredCompletionAt() != null && !now.isBefore(batch.getRequiredCompletionAt());
        boolean isEarly = (batch.getStatus() == MarinationBatchStatus.CURING && !timerElapsed)
                || (req != null && Boolean.TRUE.equals(req.getEarlyRelease()) && !timerElapsed);

        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        if (isEarly) {
            currentUserResolver.requireMarinationEarlyReleaseApproveAccess(
                    httpRequest, "Early release of marination batch " + batch.getBatchNumber());
            if (req == null || req.getEarlyReleaseReason() == null || req.getEarlyReleaseReason().isBlank()) {
                throw new IllegalArgumentException(
                        "Early release before required curing completion (" + batch.getRequiredCompletionAt()
                                + ") requires a mandatory earlyReleaseReason.");
            }
            batch.setIsEarlyRelease(true);
            batch.setEarlyReleaseReason(req.getEarlyReleaseReason().trim());
            batch.setEarlyReleaseAuthorizedBy(currentEmployee);
        } else {
            currentUserResolver.requireCustodyOperateAccess(
                    httpRequest, "Releasing cured marination batch " + batch.getBatchNumber());
            batch.setIsEarlyRelease(false);
            if (batch.getCuringCompletedAt() == null) {
                batch.setCuringCompletedAt(now);
            }
        }

        int releasedHeads = (req != null && req.getReleasedHeads() != null)
                ? req.getReleasedHeads()
                : safeInt(batch.getInitialHeads());
        BigDecimal releasedWeight = (req != null && req.getReleasedWeightKg() != null)
                ? req.getReleasedWeightKg()
                : safeDec(batch.getInitialWeightKg());

        if (releasedHeads < 0 || releasedWeight.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Released heads and weight cannot be negative.");
        }
        if (releasedHeads == 0 && releasedWeight.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("Released heads or weight must be positive.");
        }

        int discHeads = releasedHeads - safeInt(batch.getInitialHeads());
        BigDecimal discWeight = releasedWeight.subtract(safeDec(batch.getInitialWeightKg()));

        String destination = (req != null && req.getReleaseDestination() != null && !req.getReleaseDestination().isBlank())
                ? req.getReleaseDestination().trim()
                : batch.getNextProcess();

        // Deduct from holding room via central custody ledger engine
        custodyService.postLedgerMovement(
                batch.getProduct(),
                batch.getLocation(),
                BirdStockMovementType.MARINATION_RELEASE_OUT,
                "OUT",
                -releasedHeads,
                releasedWeight.negate(),
                "MARINATION_BATCH",
                batch.getId(),
                batch.getBatchNumber(),
                batch.getProductionOrder(),
                currentEmployee,
                "Marination release (" + batch.getMarinationMethod() + ") -> " + destination
                        + (Boolean.TRUE.equals(batch.getIsEarlyRelease()) ? " [EARLY RELEASE: " + batch.getEarlyReleaseReason() + "]" : "")
                        + (req != null && req.getRemarks() != null && !req.getRemarks().isBlank() ? " | " + req.getRemarks().trim() : "")
        );

        batch.setReleasedHeads(releasedHeads);
        batch.setReleasedWeightKg(releasedWeight);
        batch.setDiscrepancyHeads(discHeads);
        batch.setDiscrepancyWeightKg(discWeight);
        batch.setReleaseDestination(destination);
        batch.setStatus(MarinationBatchStatus.RELEASED);
        batch.setReleasedAt(now);
        batch.setReleasedBy(currentEmployee);
        if (req != null && req.getRemarks() != null && !req.getRemarks().isBlank()) {
            batch.setRemarks((batch.getRemarks() != null ? batch.getRemarks() + " | " : "") + req.getRemarks().trim());
        }

        MarinationBatch saved = marinationBatchRepository.save(batch);

        if (discHeads != 0 || discWeight.compareTo(BigDecimal.ZERO) != 0) {
            String title = "Marination Batch Release Discrepancy (" + saved.getBatchNumber() + ")";
            String msg = "Marination batch " + saved.getBatchNumber() + " released with discrepancy: Initial "
                    + saved.getInitialHeads() + " heads / " + saved.getInitialWeightKg() + " kg vs Released "
                    + releasedHeads + " heads / " + releasedWeight + " kg (Var: " + discHeads + " heads / " + discWeight + " kg).";
            String refId = saved.getId() != null ? saved.getId().toString() : null;
            sendRoleNotificationSafely("PRODUCTION_SUPERVISOR", title, msg, "BIRD_STOCK_DISCREPANCY", "HIGH", "/bird-custody/marination", refId, "MARINATION_BATCH");
            sendRoleNotificationSafely("COO", title, msg, "BIRD_STOCK_DISCREPANCY", "HIGH", "/bird-custody/marination", refId, "MARINATION_BATCH");
            sendRoleNotificationSafely("CEO", title, msg, "BIRD_STOCK_DISCREPANCY", "HIGH", "/bird-custody/marination", refId, "MARINATION_BATCH");
        }

        return toBatchResponse(saved, true);
    }

    @Transactional(readOnly = true)
    public List<MarinationBatchResponse> getMarinationBatches(
            MarinationBatchStatus status,
            MarinationMethod method,
            UUID productionOrderId,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireCustodyViewAccess(httpRequest, "Viewing marination batches");
        List<MarinationBatch> list = status != null
                ? marinationBatchRepository.findByStatusOrderByRequiredCompletionAtAsc(status)
                : marinationBatchRepository.findAllByOrderByCreatedAtDesc();

        return list.stream()
                .filter(b -> method == null || b.getMarinationMethod() == method)
                .filter(b -> productionOrderId == null || (b.getProductionOrder() != null && productionOrderId.equals(b.getProductionOrder().getId())))
                .map(b -> toBatchResponse(b, false))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MarinationBatchResponse getMarinationBatchById(UUID id, HttpServletRequest httpRequest) {
        currentUserResolver.requireCustodyViewAccess(httpRequest, "Viewing marination batch details");
        MarinationBatch batch = marinationBatchRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Marination batch not found: " + id));
        return toBatchResponse(batch, true);
    }

    /**
     * Returns active marination batches (CURING and READY_FOR_RELEASE) for the Custody Dashboard.
     */
    @Transactional(readOnly = true)
    public List<MarinationBatchResponse> getActiveMarinationBatchesInternal() {
        List<MarinationBatch> active = marinationBatchRepository.findByStatusInOrderByRequiredCompletionAtAsc(
                Arrays.asList(MarinationBatchStatus.CURING, MarinationBatchStatus.READY_FOR_RELEASE));
        return active.stream().map(b -> toBatchResponse(b, false)).collect(Collectors.toList());
    }

    // =========================================================================
    // 3. SCHEDULED CURING TIMER MONITOR (NO AUTO-RELEASE — ALERTS ONLY)
    // =========================================================================

    @Scheduled(fixedDelay = 300000)
    @Transactional
    public Map<String, Integer> checkCuringTimers() {
        List<MarinationBatch> curingBatches = marinationBatchRepository.findByStatusOrderByRequiredCompletionAtAsc(
                MarinationBatchStatus.CURING);
        LocalDateTime now = LocalDateTime.now();

        int nearlyCompleteAlerts = 0;
        int completedAlerts = 0;

        for (MarinationBatch batch : curingBatches) {
            if (batch.getRequiredCompletionAt() == null) continue;
            long remainingMinutes = Duration.between(now, batch.getRequiredCompletionAt()).toMinutes();

            if (!now.isBefore(batch.getRequiredCompletionAt())) {
                if (!Boolean.TRUE.equals(batch.getCompletedNotified())) {
                    notifyCuringCompleted(batch);
                    batch.setCompletedNotified(true);
                    batch.setNearlyCompleteNotified(true);
                    marinationBatchRepository.save(batch);
                    completedAlerts++;
                }
            } else if (remainingMinutes <= NEARLY_COMPLETE_THRESHOLD_MINUTES
                    && !Boolean.TRUE.equals(batch.getNearlyCompleteNotified())) {
                sendRoleNotificationSafely(
                        "STOCK_CUSTODIAN",
                        "Marination Curing Nearly Complete: " + batch.getBatchNumber(),
                        "Marination batch " + batch.getBatchNumber() + " (" + batch.getMarinationMethod()
                                + ") has approximately " + Math.max(1, remainingMinutes)
                                + " minute(s) remaining before " + batch.getNextProcess() + ".",
                        "MARINATION_CURING_NEARLY_COMPLETE",
                        "MEDIUM",
                        "/bird-custody/marination",
                        batch.getId() != null ? batch.getId().toString() : null,
                        "MARINATION_BATCH"
                );
                batch.setNearlyCompleteNotified(true);
                marinationBatchRepository.save(batch);
                nearlyCompleteAlerts++;
            }
        }

        Map<String, Integer> summary = new HashMap<>();
        summary.put("checkedBatches", curingBatches.size());
        summary.put("nearlyCompleteAlertsSent", nearlyCompleteAlerts);
        summary.put("completedAlertsSent", completedAlerts);
        return summary;
    }

    // =========================================================================
    // HELPERS & MAPPERS
    // =========================================================================

    private void notifyCuringCompleted(MarinationBatch batch) {
        String title = "Marination Curing Completed: " + batch.getBatchNumber();
        String msg = "Marination batch " + batch.getBatchNumber() + " (" + batch.getMarinationMethod()
                + ", " + batch.getCuringDurationHours() + "h curing) has completed required curing time and is ready for authorized "
                + batch.getNextProcess() + ". Stock will remain in holding room until explicitly released.";
        String refId = batch.getId() != null ? batch.getId().toString() : null;
        sendRoleNotificationSafely("STOCK_CUSTODIAN", title, msg, "MARINATION_CURING_COMPLETED", "HIGH", "/bird-custody/marination", refId, "MARINATION_BATCH");
        sendRoleNotificationSafely("PRODUCTION_SUPERVISOR", title, msg, "MARINATION_CURING_COMPLETED", "HIGH", "/bird-custody/marination", refId, "MARINATION_BATCH");
    }

    private BirdStockProduct resolveFcaProduct(FcaDestination destination) {
        String classification = destination == FcaDestination.DIRECT_DISPATCH ? "FCA_DIRECT_DISPATCH" : "FCA_MARINATION";
        String fallbackCode = destination == FcaDestination.DIRECT_DISPATCH ? "FCA-DIRECT-DISP" : "FCA-MARINATION";
        return productRepository.findFirstByClassificationIgnoreCaseAndIsActiveTrue(classification)
                .or(() -> productRepository.findByProductCodeIgnoreCase(fallbackCode))
                .orElseThrow(() -> new IllegalStateException("FCA bird stock product master not configured for " + classification));
    }

    private BirdStockLocation resolveHoldingRoom(UUID requestedLocationId, FcaDestination destination) {
        if (requestedLocationId != null) {
            return locationRepository.findById(requestedLocationId)
                    .orElseThrow(() -> new NoSuchElementException("Holding room location not found: " + requestedLocationId));
        }
        String preferredCode = destination == FcaDestination.DIRECT_DISPATCH ? "BSC-FCA-HOLD-1" : "BSC-MAR-HOLD-1";
        return locationRepository.findByLocationCodeIgnoreCase(preferredCode)
                .or(() -> locationRepository.findByLocationTypeAndIsActiveTrueOrderByLocationNameAsc(BirdStockLocationType.HOLDING_ROOM).stream().findFirst())
                .orElseThrow(() -> new IllegalStateException("No active HOLDING_ROOM storage location configured."));
    }

    private String generateAllocationNumber() {
        String prefix = "FCA-" + Year.now().getValue() + "-";
        return nextSequence(prefix, fcaAllocationRepository.findTopAllocationNumbersByPrefix(prefix));
    }

    private String generateBatchNumber() {
        String prefix = "MAR-" + Year.now().getValue() + "-";
        return nextSequence(prefix, marinationBatchRepository.findTopBatchNumbersByPrefix(prefix));
    }

    private String nextSequence(String prefix, List<String> tops) {
        int next = 1;
        if (tops != null && !tops.isEmpty()) {
            try {
                next = Integer.parseInt(tops.get(0).substring(prefix.length())) + 1;
            } catch (Exception ignored) {
            }
        }
        return prefix + String.format("%04d", next);
    }

    private Employees resolveEmployeeSilently(HttpServletRequest request) {
        try {
            return currentUserResolver.resolveCurrentEmployee(request);
        } catch (Exception ignored) {
            return null;
        }
    }

    private void sendRoleNotificationSafely(String role, String title, String message, String type, String priority, String url, String refId, String refType) {
        if (notificationService == null) return;
        try {
            notificationService.sendRoleNotification(role, title, message, type, priority, url, refId, refType);
        } catch (Exception ignored) {
        }
    }

    private int safeInt(Integer v) { return v != null ? v : 0; }
    private BigDecimal safeDec(BigDecimal v) { return v != null ? v : BigDecimal.ZERO; }
    private String formatEmployeeName(Employees e) {
        if (e == null) return null;
        return ((e.getFirstName() != null ? e.getFirstName() : "") + " " + (e.getLastName() != null ? e.getLastName() : "")).trim();
    }

    public FcaAllocationResponse toFcaAllocationResponse(FcaAllocation a) {
        FcaAllocationResponse r = new FcaAllocationResponse();
        r.setId(a.getId());
        r.setAllocationNumber(a.getAllocationNumber());
        if (a.getProductionOrder() != null) {
            r.setProductionOrderId(a.getProductionOrder().getId());
            r.setProductionOrderNumber(a.getProductionOrder().getOrderNumber());
            r.setProductionDate(a.getProductionOrder().getProductionDate());
        }
        r.setAllocationDate(a.getAllocationDate());
        r.setDestination(a.getDestination());
        r.setFcaHeads(safeInt(a.getFcaHeads()));
        r.setFcaWeightKg(safeDec(a.getFcaWeightKg()));
        r.setStatus(a.getStatus());
        if (a.getHandoverReceipt() != null) {
            r.setHandoverReceiptId(a.getHandoverReceipt().getId());
            r.setHandoverReceiptNumber(a.getHandoverReceipt().getReceiptNumber());
        }
        if (a.getHoldingLocation() != null) {
            r.setHoldingLocationId(a.getHoldingLocation().getId());
            r.setHoldingLocationCode(a.getHoldingLocation().getLocationCode());
            r.setHoldingLocationName(a.getHoldingLocation().getLocationName());
        }
        if (a.getRecordedBy() != null) {
            r.setRecordedById(a.getRecordedBy().getId());
            r.setRecordedByName(formatEmployeeName(a.getRecordedBy()));
        }
        r.setRecordedAt(a.getRecordedAt());
        r.setRemarks(a.getRemarks());
        return r;
    }

    public MarinationBatchResponse toBatchResponse(MarinationBatch b, boolean includeChecks) {
        MarinationBatchResponse r = new MarinationBatchResponse();
        r.setId(b.getId());
        r.setBatchNumber(b.getBatchNumber());
        if (b.getProductionOrder() != null) {
            r.setProductionOrderId(b.getProductionOrder().getId());
            r.setProductionOrderNumber(b.getProductionOrder().getOrderNumber());
        }
        if (b.getFcaAllocation() != null) {
            r.setFcaAllocationId(b.getFcaAllocation().getId());
            r.setFcaAllocationNumber(b.getFcaAllocation().getAllocationNumber());
        }
        if (b.getHandoverReceipt() != null) {
            r.setHandoverReceiptId(b.getHandoverReceipt().getId());
            r.setHandoverReceiptNumber(b.getHandoverReceipt().getReceiptNumber());
        }
        if (b.getProduct() != null) {
            r.setProductId(b.getProduct().getId());
            r.setProductCode(b.getProduct().getProductCode());
            r.setProductName(b.getProduct().getProductName());
        }
        if (b.getLocation() != null) {
            r.setLocationId(b.getLocation().getId());
            r.setLocationCode(b.getLocation().getLocationCode());
            r.setLocationName(b.getLocation().getLocationName());
        }
        r.setMarinationMethod(b.getMarinationMethod());
        r.setCuringDurationHours(b.getCuringDurationHours());
        r.setNextProcess(b.getNextProcess());
        r.setInitialHeads(safeInt(b.getInitialHeads()));
        r.setInitialWeightKg(safeDec(b.getInitialWeightKg()));
        r.setReleasedHeads(b.getReleasedHeads());
        r.setReleasedWeightKg(b.getReleasedWeightKg());
        r.setDiscrepancyHeads(safeInt(b.getDiscrepancyHeads()));
        r.setDiscrepancyWeightKg(safeDec(b.getDiscrepancyWeightKg()));
        r.setStatus(b.getStatus());

        r.setCuringStartedAt(b.getCuringStartedAt());
        r.setRequiredCompletionAt(b.getRequiredCompletionAt());
        r.setCuringCompletedAt(b.getCuringCompletedAt());
        r.setReleasedAt(b.getReleasedAt());

        // Compute live countdown metrics
        LocalDateTime now = LocalDateTime.now();
        long requiredMinutes = (b.getCuringDurationHours() != null ? b.getCuringDurationHours() : 6) * 60L;
        if (b.getCuringStartedAt() != null && b.getRequiredCompletionAt() != null) {
            LocalDateTime refEnd = b.getReleasedAt() != null ? b.getReleasedAt()
                    : (b.getCuringCompletedAt() != null ? b.getCuringCompletedAt() : now);
            long elapsed = Math.max(0L, Duration.between(b.getCuringStartedAt(), refEnd).toMinutes());
            long remaining = Math.max(0L, Duration.between(now, b.getRequiredCompletionAt()).toMinutes());
            double pct = requiredMinutes > 0 ? Math.min(100.0, Math.round((elapsed * 1000.0) / requiredMinutes) / 10.0) : 0.0;
            boolean elapsedFlag = !now.isBefore(b.getRequiredCompletionAt());
            boolean nearlyFlag = b.getStatus() == MarinationBatchStatus.CURING
                    && !elapsedFlag && remaining <= NEARLY_COMPLETE_THRESHOLD_MINUTES;

            r.setElapsedMinutes(elapsed);
            r.setRemainingMinutes(b.getStatus() == MarinationBatchStatus.RELEASED ? 0L : remaining);
            r.setProgressPercent(b.getStatus() == MarinationBatchStatus.READY_FOR_RELEASE || b.getStatus() == MarinationBatchStatus.RELEASED ? 100.0 : pct);
            r.setIsTimerElapsed(elapsedFlag);
            r.setIsNearlyComplete(nearlyFlag);

            if (b.getStatus() == MarinationBatchStatus.RELEASED) {
                r.setCuringStatusLabel(Boolean.TRUE.equals(b.getIsEarlyRelease()) ? "Released (Early Authorized)" : "Released");
            } else if (b.getStatus() == MarinationBatchStatus.READY_FOR_RELEASE || elapsedFlag) {
                r.setCuringStatusLabel("Curing Complete — Ready for Authorized Release");
            } else if (nearlyFlag) {
                r.setCuringStatusLabel("Nearly Complete (" + remaining + " min left)");
            } else {
                long hrs = remaining / 60;
                long mins = remaining % 60;
                r.setCuringStatusLabel("Curing (" + hrs + "h " + mins + "m remaining)");
            }
        } else {
            r.setElapsedMinutes(0L);
            r.setRemainingMinutes(requiredMinutes);
            r.setProgressPercent(0.0);
            r.setIsTimerElapsed(false);
            r.setIsNearlyComplete(false);
            r.setCuringStatusLabel(b.getStatus() == MarinationBatchStatus.CANCELLED ? "Cancelled" : "Awaiting Curing Start");
        }

        r.setIsEarlyRelease(Boolean.TRUE.equals(b.getIsEarlyRelease()));
        r.setEarlyReleaseReason(b.getEarlyReleaseReason());
        if (b.getEarlyReleaseAuthorizedBy() != null) {
            r.setEarlyReleaseAuthorizedById(b.getEarlyReleaseAuthorizedBy().getId());
            r.setEarlyReleaseAuthorizedByName(formatEmployeeName(b.getEarlyReleaseAuthorizedBy()));
        }
        r.setReleaseDestination(b.getReleaseDestination());
        r.setNearlyCompleteNotified(Boolean.TRUE.equals(b.getNearlyCompleteNotified()));
        r.setCompletedNotified(Boolean.TRUE.equals(b.getCompletedNotified()));
        if (b.getCreatedBy() != null) {
            r.setCreatedById(b.getCreatedBy().getId());
            r.setCreatedByName(formatEmployeeName(b.getCreatedBy()));
        }
        if (b.getReleasedBy() != null) {
            r.setReleasedById(b.getReleasedBy().getId());
            r.setReleasedByName(formatEmployeeName(b.getReleasedBy()));
        }
        r.setRemarks(b.getRemarks());
        r.setCreatedAt(b.getCreatedAt());

        if (b.getId() != null) {
            List<MarinationMonitoringCheck> checks = monitoringCheckRepository.findByBatchIdOrderByCheckedAtDesc(b.getId());
            r.setMonitoringChecksCount(checks.size());
            if (!checks.isEmpty()) {
                r.setLatestHoldingRoomTempC(checks.get(0).getHoldingRoomTempC());
                r.setLatestCheckAt(checks.get(0).getCheckedAt());
            }
            if (includeChecks) {
                r.setMonitoringChecks(checks.stream().map(this::toMonitoringCheckResponse).collect(Collectors.toList()));
            }
        } else {
            r.setMonitoringChecksCount(0);
        }

        return r;
    }

    public MarinationMonitoringCheckResponse toMonitoringCheckResponse(MarinationMonitoringCheck c) {
        MarinationMonitoringCheckResponse r = new MarinationMonitoringCheckResponse();
        r.setId(c.getId());
        if (c.getBatch() != null) r.setBatchId(c.getBatch().getId());
        r.setCheckType(c.getCheckType());
        r.setHoldingRoomTempC(c.getHoldingRoomTempC());
        r.setProductCoreTempC(c.getProductCoreTempC());
        r.setIsWithinSpec(c.getIsWithinSpec());
        if (c.getCheckedBy() != null) {
            r.setCheckedById(c.getCheckedBy().getId());
            r.setCheckedByName(formatEmployeeName(c.getCheckedBy()));
        }
        r.setCheckedAt(c.getCheckedAt());
        r.setRemarks(c.getRemarks());
        return r;
    }
}
