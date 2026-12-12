package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.custody.BirdStockAdjustmentDecisionRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockAdjustmentRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockAdjustmentResponse;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockBalanceResponse;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockCountRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockCountResponse;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockCountUpdateRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockLocationDto;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockMovementResponse;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockProductDto;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockReceiptConfirmRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockReceiptRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockReceiptResponse;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockReleaseRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockReleaseResponse;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockTransferRequest;
import com.mstiniofoodplant.mstone.dto.custody.BirdStockTransferResponse;
import com.mstiniofoodplant.mstone.dto.custody.EligibleHandoverOrderDto;
import com.mstiniofoodplant.mstone.dto.custody.ProductionHandoverInitiateRequest;
import com.mstiniofoodplant.mstone.enums.BirdStockAdjustmentReason;
import com.mstiniofoodplant.mstone.enums.BirdStockAdjustmentStatus;
import com.mstiniofoodplant.mstone.enums.BirdStockCategory;
import com.mstiniofoodplant.mstone.enums.BirdStockCountStatus;
import com.mstiniofoodplant.mstone.enums.BirdStockLocationType;
import com.mstiniofoodplant.mstone.enums.BirdStockMovementType;
import com.mstiniofoodplant.mstone.enums.BirdStockReceiptStatus;
import com.mstiniofoodplant.mstone.enums.BirdStockReceiptType;
import com.mstiniofoodplant.mstone.enums.BirdStockReleaseStatus;
import com.mstiniofoodplant.mstone.enums.BirdStockReleaseType;
import com.mstiniofoodplant.mstone.enums.FcaAllocationStatus;
import com.mstiniofoodplant.mstone.enums.ProductionOrderStatus;
import com.mstiniofoodplant.mstone.model.BirdStockAdjustment;
import com.mstiniofoodplant.mstone.model.BirdStockBalance;
import com.mstiniofoodplant.mstone.model.BirdStockCount;
import com.mstiniofoodplant.mstone.model.BirdStockCountDetail;
import com.mstiniofoodplant.mstone.model.BirdStockLocation;
import com.mstiniofoodplant.mstone.model.BirdStockMovement;
import com.mstiniofoodplant.mstone.model.BirdStockProduct;
import com.mstiniofoodplant.mstone.model.BirdStockReceipt;
import com.mstiniofoodplant.mstone.model.BirdStockReceiptDetail;
import com.mstiniofoodplant.mstone.model.BirdStockRelease;
import com.mstiniofoodplant.mstone.model.BirdStockReleaseDetail;
import com.mstiniofoodplant.mstone.model.BirdStockTransfer;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.LiveChickenReceipt;
import com.mstiniofoodplant.mstone.model.ProductionOrder;
import com.mstiniofoodplant.mstone.model.ProductionOutput;
import com.mstiniofoodplant.mstone.repository.BirdStockAdjustmentRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockBalanceRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockCountRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockLocationRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockMovementRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockProductRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockReceiptRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockReleaseRepository;
import com.mstiniofoodplant.mstone.repository.BirdStockTransferRepository;
import com.mstiniofoodplant.mstone.repository.FcaAllocationRepository;
import com.mstiniofoodplant.mstone.repository.LiveChickenReceiptRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOrderRepository;
import com.mstiniofoodplant.mstone.repository.ProductionOutputRepository;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class BirdStockCustodyService {

    private static final AtomicLong MOVEMENT_SEQ_FALLBACK = new AtomicLong(1);

    private final BirdStockProductRepository productRepository;
    private final BirdStockLocationRepository locationRepository;
    private final BirdStockBalanceRepository balanceRepository;
    private final BirdStockMovementRepository movementRepository;
    private final BirdStockReceiptRepository receiptRepository;
    private final BirdStockReleaseRepository releaseRepository;
    private final BirdStockTransferRepository transferRepository;
    private final BirdStockCountRepository countRepository;
    private final BirdStockAdjustmentRepository adjustmentRepository;
    private final ProductionOrderRepository productionOrderRepository;
    private final ProductionOutputRepository productionOutputRepository;
    private final NotificationService notificationService;
    private final CurrentUserResolver currentUserResolver;
    private FcaAllocationRepository fcaAllocationRepository;
    private LiveChickenReceiptRepository liveChickenReceiptRepository;

    public BirdStockCustodyService(
            BirdStockProductRepository productRepository,
            BirdStockLocationRepository locationRepository,
            BirdStockBalanceRepository balanceRepository,
            BirdStockMovementRepository movementRepository,
            BirdStockReceiptRepository receiptRepository,
            BirdStockReleaseRepository releaseRepository,
            BirdStockTransferRepository transferRepository,
            BirdStockCountRepository countRepository,
            BirdStockAdjustmentRepository adjustmentRepository,
            ProductionOrderRepository productionOrderRepository,
            ProductionOutputRepository productionOutputRepository,
            NotificationService notificationService,
            CurrentUserResolver currentUserResolver) {
        this.productRepository = productRepository;
        this.locationRepository = locationRepository;
        this.balanceRepository = balanceRepository;
        this.movementRepository = movementRepository;
        this.receiptRepository = receiptRepository;
        this.releaseRepository = releaseRepository;
        this.transferRepository = transferRepository;
        this.countRepository = countRepository;
        this.adjustmentRepository = adjustmentRepository;
        this.productionOrderRepository = productionOrderRepository;
        this.productionOutputRepository = productionOutputRepository;
        this.notificationService = notificationService;
        this.currentUserResolver = currentUserResolver;
    }

    @Autowired(required = false)
    public void setFcaAllocationRepository(FcaAllocationRepository fcaAllocationRepository) {
        this.fcaAllocationRepository = fcaAllocationRepository;
    }

    @Autowired(required = false)
    public void setLiveChickenReceiptRepository(LiveChickenReceiptRepository liveChickenReceiptRepository) {
        this.liveChickenReceiptRepository = liveChickenReceiptRepository;
    }

    // =========================================================================
    // 1. MASTER DATA: PRODUCTS & LOCATIONS
    // =========================================================================

    @Transactional(readOnly = true)
    public List<BirdStockProductDto> getProducts(BirdStockCategory category, Boolean activeOnly, HttpServletRequest request) {
        currentUserResolver.requireCustodyViewAccess(request, "Viewing bird stock products");
        List<BirdStockProduct> products;
        if (category != null && Boolean.TRUE.equals(activeOnly)) {
            products = productRepository.findByStockCategoryAndIsActiveTrueOrderByProductNameAsc(category);
        } else if (Boolean.TRUE.equals(activeOnly)) {
            products = productRepository.findByIsActiveTrueOrderByStockCategoryAscProductNameAsc();
        } else {
            products = productRepository.findAllByOrderByStockCategoryAscProductNameAsc();
            if (category != null) {
                products = products.stream().filter(p -> p.getStockCategory() == category).collect(Collectors.toList());
            }
        }
        return products.stream().map(this::toProductDto).collect(Collectors.toList());
    }

    @Transactional
    public BirdStockProductDto createProduct(BirdStockProductDto dto, HttpServletRequest request) {
        currentUserResolver.requireCustodyOperateAccess(request, "Creating bird stock product");
        String code = dto.getProductCode().trim().toUpperCase();
        if (productRepository.existsByProductCodeIgnoreCase(code)) {
            throw new IllegalArgumentException("Bird stock product code already exists: " + code);
        }
        BirdStockProduct p = new BirdStockProduct();
        p.setProductCode(code);
        p.setProductName(dto.getProductName().trim());
        p.setStockCategory(dto.getStockCategory());
        p.setClassification(dto.getClassification() != null ? dto.getClassification().trim().toUpperCase() : null);
        p.setUnitOfMeasure(dto.getUnitOfMeasure() != null && !dto.getUnitOfMeasure().isBlank() ? dto.getUnitOfMeasure().trim() : "HEADS_AND_KG");
        p.setTrackHeads(dto.getTrackHeads() != null ? dto.getTrackHeads() : true);
        p.setTrackWeight(dto.getTrackWeight() != null ? dto.getTrackWeight() : true);
        p.setDescription(dto.getDescription());
        p.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        return toProductDto(productRepository.save(p));
    }

    @Transactional
    public BirdStockProductDto updateProduct(UUID id, BirdStockProductDto dto, HttpServletRequest request) {
        currentUserResolver.requireCustodyOperateAccess(request, "Updating bird stock product");
        BirdStockProduct p = productRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Bird stock product not found: " + id));
        if (dto.getProductName() != null && !dto.getProductName().isBlank()) p.setProductName(dto.getProductName().trim());
        if (dto.getStockCategory() != null) p.setStockCategory(dto.getStockCategory());
        if (dto.getClassification() != null) p.setClassification(dto.getClassification().trim().toUpperCase());
        if (dto.getUnitOfMeasure() != null) p.setUnitOfMeasure(dto.getUnitOfMeasure().trim());
        if (dto.getTrackHeads() != null) p.setTrackHeads(dto.getTrackHeads());
        if (dto.getTrackWeight() != null) p.setTrackWeight(dto.getTrackWeight());
        if (dto.getDescription() != null) p.setDescription(dto.getDescription());
        if (dto.getIsActive() != null) p.setIsActive(dto.getIsActive());
        return toProductDto(productRepository.save(p));
    }

    @Transactional(readOnly = true)
    public List<BirdStockLocationDto> getLocations(BirdStockLocationType type, Boolean activeOnly, HttpServletRequest request) {
        currentUserResolver.requireCustodyViewAccess(request, "Viewing bird stock locations");
        List<BirdStockLocation> locations;
        if (type != null && Boolean.TRUE.equals(activeOnly)) {
            locations = locationRepository.findByLocationTypeAndIsActiveTrueOrderByLocationNameAsc(type);
        } else if (Boolean.TRUE.equals(activeOnly)) {
            locations = locationRepository.findByIsActiveTrueOrderByLocationTypeAscLocationNameAsc();
        } else {
            locations = locationRepository.findAllByOrderByLocationTypeAscLocationNameAsc();
            if (type != null) {
                locations = locations.stream().filter(l -> l.getLocationType() == type).collect(Collectors.toList());
            }
        }
        return locations.stream().map(this::toLocationDto).collect(Collectors.toList());
    }

    @Transactional
    public BirdStockLocationDto createLocation(BirdStockLocationDto dto, HttpServletRequest request) {
        currentUserResolver.requireCustodyOperateAccess(request, "Creating bird stock storage location");
        String code = dto.getLocationCode().trim().toUpperCase();
        if (locationRepository.existsByLocationCodeIgnoreCase(code)) {
            throw new IllegalArgumentException("Bird stock location code already exists: " + code);
        }
        BirdStockLocation loc = new BirdStockLocation();
        loc.setLocationCode(code);
        loc.setLocationName(dto.getLocationName().trim());
        loc.setLocationType(dto.getLocationType());
        loc.setTemperatureZone(dto.getTemperatureZone());
        loc.setCapacityHeads(dto.getCapacityHeads());
        loc.setCapacityWeightKg(dto.getCapacityWeightKg());
        loc.setDescription(dto.getDescription());
        loc.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        return toLocationDto(locationRepository.save(loc));
    }

    @Transactional
    public BirdStockLocationDto updateLocation(UUID id, BirdStockLocationDto dto, HttpServletRequest request) {
        currentUserResolver.requireCustodyOperateAccess(request, "Updating bird stock storage location");
        BirdStockLocation loc = locationRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Bird stock location not found: " + id));
        if (dto.getLocationName() != null && !dto.getLocationName().isBlank()) loc.setLocationName(dto.getLocationName().trim());
        if (dto.getLocationType() != null) loc.setLocationType(dto.getLocationType());
        if (dto.getTemperatureZone() != null) loc.setTemperatureZone(dto.getTemperatureZone());
        if (dto.getCapacityHeads() != null) loc.setCapacityHeads(dto.getCapacityHeads());
        if (dto.getCapacityWeightKg() != null) loc.setCapacityWeightKg(dto.getCapacityWeightKg());
        if (dto.getDescription() != null) loc.setDescription(dto.getDescription());
        if (dto.getIsActive() != null) loc.setIsActive(dto.getIsActive());
        return toLocationDto(locationRepository.save(loc));
    }

    // =========================================================================
    // 2. STOCK BALANCES & LEDGER MOVEMENTS (READ-ONLY — NEVER DIRECTLY EDITABLE)
    // =========================================================================

    @Transactional(readOnly = true)
    public List<BirdStockBalanceResponse> getBalances(
            BirdStockCategory category,
            UUID productId,
            UUID locationId,
            Boolean nonZeroOnly,
            HttpServletRequest request) {
        currentUserResolver.requireCustodyViewAccess(request, "Viewing bird stock custody balances");
        List<BirdStockBalance> balances = balanceRepository.findAll();
        return balances.stream()
                .filter(b -> category == null || (b.getProduct() != null && b.getProduct().getStockCategory() == category))
                .filter(b -> productId == null || (b.getProduct() != null && productId.equals(b.getProduct().getId())))
                .filter(b -> locationId == null || (b.getLocation() != null && locationId.equals(b.getLocation().getId())))
                .filter(b -> !Boolean.TRUE.equals(nonZeroOnly) ||
                        safeInt(b.getHeadsOnHand()) > 0 ||
                        safeDec(b.getWeightKgOnHand()).compareTo(BigDecimal.ZERO) > 0)
                .map(this::toBalanceResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BirdStockMovementResponse> getMovements(
            LocalDate startDate,
            LocalDate endDate,
            BirdStockCategory category,
            UUID productId,
            UUID locationId,
            BirdStockMovementType movementType,
            HttpServletRequest request) {
        currentUserResolver.requireCustodyViewAccess(request, "Viewing bird stock custody ledger movements");
        List<BirdStockMovement> movements;
        if (startDate != null && endDate != null) {
            movements = movementRepository.findByMovementDateBetweenOrderByMovementDateDescCreatedAtDesc(
                    startDate.atStartOfDay(), endDate.atTime(23, 59, 59));
        } else {
            movements = movementRepository.findAllByOrderByMovementDateDescCreatedAtDesc();
        }
        return movements.stream()
                .filter(m -> startDate == null || !m.getMovementDate().toLocalDate().isBefore(startDate))
                .filter(m -> endDate == null || !m.getMovementDate().toLocalDate().isAfter(endDate))
                .filter(m -> category == null || (m.getProduct() != null && m.getProduct().getStockCategory() == category))
                .filter(m -> productId == null || (m.getProduct() != null && productId.equals(m.getProduct().getId())))
                .filter(m -> locationId == null || (m.getLocation() != null && locationId.equals(m.getLocation().getId())))
                .filter(m -> movementType == null || m.getMovementType() == movementType)
                .map(this::toMovementResponse)
                .collect(Collectors.toList());
    }

    // =========================================================================
    // 3. PRODUCTION-TO-CUSTODY HANDOVER & STOCK RECEIVING
    // =========================================================================

    @Transactional(readOnly = true)
    public List<EligibleHandoverOrderDto> getEligibleOrdersForHandover(HttpServletRequest request) {
        currentUserResolver.requireCustodyViewAccess(request, "Viewing validated production orders eligible for custody handover");
        List<ProductionOrder> validatedOrders = productionOrderRepository.findByStatusIn(
                Arrays.asList(ProductionOrderStatus.VALIDATED, ProductionOrderStatus.CLOSED));

        List<EligibleHandoverOrderDto> eligible = new ArrayList<>();
        for (ProductionOrder order : validatedOrders) {
            boolean alreadyHandedOver = receiptRepository.existsByProductionOrderIdAndStatusIn(
                    order.getId(),
                    Arrays.asList(BirdStockReceiptStatus.PENDING_CONFIRMATION, BirdStockReceiptStatus.CONFIRMED));
            if (alreadyHandedOver) {
                continue;
            }
            Optional<ProductionOutput> outputOpt = productionOutputRepository.findByProductionOrderId(order.getId());
            if (outputOpt.isEmpty()) {
                continue;
            }
            ProductionOutput out = outputOpt.get();
            EligibleHandoverOrderDto dto = new EligibleHandoverOrderDto();
            dto.setProductionOrderId(order.getId());
            dto.setOrderNumber(order.getOrderNumber());
            dto.setProductionDate(order.getProductionDate());
            dto.setStatus(order.getStatus());
            dto.setOutputNumber(out.getOutputNumber());
            dto.setRegularWholeHeads(safeInt(out.getRegularWholeHeads()));
            dto.setRegularWholeWeightKg(safeDec(out.getRegularWholeWeightKg()));
            dto.setFcbHeads(safeInt(out.getFcbHeads()));
            dto.setFcbWeightKg(safeDec(out.getFcbWeightKg()));
            dto.setFccHeads(safeInt(out.getFccHeads()));
            dto.setFccRecoveredWeightKg(safeDec(out.getFccRecoveredWeightKg()));
            dto.setTotalSaleableWeightKg(safeDec(out.getRegularWholeWeightKg())
                    .add(safeDec(out.getFcbWeightKg()))
                    .add(safeDec(out.getFccRecoveredWeightKg())));
            dto.setValidatedAt(order.getValidatedAt());
            dto.setValidatedByName(formatEmployeeName(order.getValidatedBy()));
            eligible.add(dto);
        }
        return eligible;
    }

    /**
     * Step 1 of Dressed Chicken Custody Handover:
     * Production Supervisor (or Custodian) initiates a handover from a VALIDATED / CLOSED production order.
     * Creates a PENDING_CONFIRMATION custody receipt pre-populated with expected output quantities/weights.
     * Stock balance is NOT updated until the Stock Custodian confirms physical receipt.
     */
    @Transactional
    public BirdStockReceiptResponse initiateProductionHandover(
            ProductionHandoverInitiateRequest req,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireCustodyHandoverInitiateAccess(httpRequest, "Initiating production-to-custody handover");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        ProductionOrder order = productionOrderRepository.findById(req.getProductionOrderId())
                .orElseThrow(() -> new NoSuchElementException("Production order not found: " + req.getProductionOrderId()));

        if (order.getStatus() != ProductionOrderStatus.VALIDATED && order.getStatus() != ProductionOrderStatus.CLOSED) {
            throw new IllegalStateException(
                    "Production order " + order.getOrderNumber() + " cannot be handed over to custody until it is VALIDATED. Current status: " + order.getStatus());
        }

        if (receiptRepository.existsByProductionOrderIdAndStatusIn(
                order.getId(),
                Arrays.asList(BirdStockReceiptStatus.PENDING_CONFIRMATION, BirdStockReceiptStatus.CONFIRMED))) {
            throw new IllegalStateException("A custody handover receipt already exists for production order " + order.getOrderNumber());
        }

        ProductionOutput output = productionOutputRepository.findByProductionOrderId(order.getId())
                .orElseThrow(() -> new IllegalStateException("Production order " + order.getOrderNumber() + " has no recorded daily production output."));

        int outputDressedAndClassified = safeInt(output.getRegularWholeHeads())
                + safeInt(output.getFcbHeads())
                + safeInt(output.getFccHeads())
                + safeInt(output.getFullyCondemnedHeads());
        int totalHandoverOrProcessed = Math.max(safeInt(output.getHeadsProcessed()), outputDressedAndClassified);
        validateDressedHeadsExcludeDoaAndDaa(order.getId(), totalHandoverOrProcessed, true);

        BirdStockLocation destLocation = locationRepository.findById(req.getDestinationLocationId())
                .orElseThrow(() -> new NoSuchElementException("Destination storage location not found: " + req.getDestinationLocationId()));

        BirdStockReceipt receipt = new BirdStockReceipt();
        receipt.setReceiptNumber(generateReceiptNumber());
        receipt.setReceiptType(BirdStockReceiptType.PRODUCTION_HANDOVER);
        receipt.setStatus(BirdStockReceiptStatus.PENDING_CONFIRMATION);
        receipt.setReceiptDate(LocalDate.now());
        receipt.setProductionOrder(order);
        receipt.setDestinationLocation(destLocation);
        receipt.setInitiatedBy(currentEmployee);
        receipt.setInitiatedAt(LocalDateTime.now());
        receipt.setRemarks(req.getRemarks() != null ? req.getRemarks() : "Handover from validated production order " + order.getOrderNumber());

        // Map Regular Whole
        addHandoverDetailIfPositive(receipt, destLocation, "REGULAR_WHOLE", "DRS-REG-WHOLE",
                safeInt(output.getRegularWholeHeads()), safeDec(output.getRegularWholeWeightKg()), "Regular Whole Dressed Chicken");
        // Map FCB
        addHandoverDetailIfPositive(receipt, destLocation, "FCB", "DRS-FCB",
                safeInt(output.getFcbHeads()), safeDec(output.getFcbWeightKg()), "FCB Dressed Chicken");
        // Map FCC Recovered Parts
        addHandoverDetailIfPositive(receipt, destLocation, "FCC_RECOVERED", "DRS-FCC-REC",
                safeInt(output.getFccHeads()), safeDec(output.getFccRecoveredWeightKg()), "FCC Recovered Parts");

        if (receipt.getDetails().isEmpty()) {
            throw new IllegalStateException("Production output for order " + order.getOrderNumber() + " has no positive saleable stock to hand over.");
        }

        BirdStockReceipt saved = receiptRepository.save(receipt);

        // Notify Stock Custodian that physical receipt confirmation is required
        sendRoleNotificationSafely(
                "STOCK_CUSTODIAN",
                "Production Handover Ready for Confirmation",
                "Validated Production Order " + order.getOrderNumber() + " (" + saved.getReceiptNumber() + ") is ready for physical receipt confirmation at " + destLocation.getLocationName() + ".",
                "PRODUCTION_HANDOVER_READY",
                "HIGH",
                "/bird-custody/receiving",
                saved.getId() != null ? saved.getId().toString() : null,
                "BIRD_STOCK_RECEIPT"
        );

        return toReceiptResponse(saved);
    }

    /**
     * General Custody Receipt (Live Delivery, Opening Balance, External Source).
     */
    @Transactional
    public BirdStockReceiptResponse createReceipt(BirdStockReceiptRequest req, HttpServletRequest httpRequest) {
        currentUserResolver.requireCustodyOperateAccess(httpRequest, "Recording bird stock custody receipt");
        if (req.getReceiptType() == BirdStockReceiptType.PRODUCTION_HANDOVER) {
            throw new IllegalArgumentException("Use the production handover endpoint to receive stock from validated production orders.");
        }
        if (req.getReceiptType() == BirdStockReceiptType.FCA_HANDOVER) {
            throw new IllegalArgumentException("Use the FCA allocation endpoint to initiate FCA handovers into custody holding rooms.");
        }
        if (req.getDeliveryReference() != null && !req.getDeliveryReference().isBlank()
                && receiptRepository.existsByDeliveryReferenceIgnoreCaseAndStatusNot(
                        req.getDeliveryReference().trim(), BirdStockReceiptStatus.CANCELLED)) {
            throw new IllegalStateException("Duplicate delivery reference detected (already received): " + req.getDeliveryReference().trim());
        }

        Employees currentEmployee = resolveEmployeeSilently(httpRequest);
        BirdStockLocation defaultLoc = locationRepository.findById(req.getDestinationLocationId())
                .orElseThrow(() -> new NoSuchElementException("Destination location not found: " + req.getDestinationLocationId()));

        BirdStockReceipt receipt = new BirdStockReceipt();
        receipt.setReceiptNumber(generateReceiptNumber());
        receipt.setReceiptType(req.getReceiptType());
        receipt.setReceiptDate(req.getReceiptDate() != null ? req.getReceiptDate() : LocalDate.now());
        receipt.setDestinationLocation(defaultLoc);
        receipt.setSupplierName(req.getSupplierName());
        receipt.setTruckPlateNumber(req.getTruckPlateNumber());
        receipt.setDeliveryReference(req.getDeliveryReference());
        receipt.setInitiatedBy(currentEmployee);
        receipt.setInitiatedAt(LocalDateTime.now());
        receipt.setRemarks(req.getRemarks());

        boolean confirmNow = req.getConfirmImmediately() == null || Boolean.TRUE.equals(req.getConfirmImmediately());
        receipt.setStatus(confirmNow ? BirdStockReceiptStatus.CONFIRMED : BirdStockReceiptStatus.PENDING_CONFIRMATION);
        if (confirmNow) {
            receipt.setConfirmedBy(currentEmployee);
            receipt.setConfirmedAt(LocalDateTime.now());
        }

        boolean hasDiscrepancy = false;
        List<String> discrepancyNotes = new ArrayList<>();

        for (BirdStockReceiptRequest.DetailItem item : req.getDetails()) {
            BirdStockProduct product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new NoSuchElementException("Bird stock product not found: " + item.getProductId()));
            BirdStockLocation lineLoc = item.getLocationId() != null
                    ? locationRepository.findById(item.getLocationId())
                    .orElseThrow(() -> new NoSuchElementException("Location not found: " + item.getLocationId()))
                    : defaultLoc;

            int receivedHeads = safeInt(item.getReceivedHeads() != null ? item.getReceivedHeads() : item.getExpectedHeads());
            BigDecimal receivedWeight = safeDec(item.getReceivedWeightKg() != null ? item.getReceivedWeightKg() : item.getExpectedWeightKg());
            int expectedHeads = safeInt(item.getExpectedHeads() != null ? item.getExpectedHeads() : receivedHeads);
            BigDecimal expectedWeight = safeDec(item.getExpectedWeightKg() != null ? item.getExpectedWeightKg() : receivedWeight);

            if (receivedHeads < 0 || receivedWeight.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Received heads and weight cannot be negative.");
            }
            if (receivedHeads == 0 && receivedWeight.compareTo(BigDecimal.ZERO) == 0) {
                throw new IllegalArgumentException("Receipt line for " + product.getProductName() + " must have positive heads or weight.");
            }

            BirdStockReceiptDetail detail = new BirdStockReceiptDetail();
            detail.setProduct(product);
            detail.setLocation(lineLoc);
            detail.setExpectedHeads(expectedHeads);
            detail.setExpectedWeightKg(expectedWeight);
            detail.setReceivedHeads(confirmNow ? receivedHeads : 0);
            detail.setReceivedWeightKg(confirmNow ? receivedWeight : BigDecimal.ZERO);
            detail.setVarianceHeads(confirmNow ? (receivedHeads - expectedHeads) : 0);
            detail.setVarianceWeightKg(confirmNow ? receivedWeight.subtract(expectedWeight) : BigDecimal.ZERO);
            detail.setRemarks(item.getRemarks());
            receipt.addDetail(detail);

            if (confirmNow && (detail.getVarianceHeads() != 0 || detail.getVarianceWeightKg().compareTo(BigDecimal.ZERO) != 0)) {
                hasDiscrepancy = true;
                discrepancyNotes.add(product.getProductName() + ": heads var " + detail.getVarianceHeads() + ", weight var " + detail.getVarianceWeightKg() + " kg");
            }
        }

        receipt.setHasDiscrepancy(hasDiscrepancy);
        if (hasDiscrepancy) {
            receipt.setDiscrepancySummary(String.join("; ", discrepancyNotes));
        }

        BirdStockReceipt saved = receiptRepository.save(receipt);

        if (confirmNow) {
            BirdStockMovementType movType = mapReceiptMovementType(saved.getReceiptType());
            for (BirdStockReceiptDetail detail : saved.getDetails()) {
                postLedgerMovement(
                        detail.getProduct(),
                        detail.getLocation(),
                        movType,
                        "IN",
                        detail.getReceivedHeads(),
                        detail.getReceivedWeightKg(),
                        "BIRD_STOCK_RECEIPT",
                        saved.getId(),
                        saved.getReceiptNumber(),
                        saved.getProductionOrder(),
                        currentEmployee,
                        detail.getRemarks() != null ? detail.getRemarks() : saved.getRemarks()
                );
            }
            if (hasDiscrepancy) {
                fireDiscrepancyAlerts(
                        "Bird Stock Receipt Discrepancy (" + saved.getReceiptNumber() + ")",
                        "Discrepancy recorded on receipt " + saved.getReceiptNumber() + ": " + saved.getDiscrepancySummary(),
                        saved.getId() != null ? saved.getId().toString() : null,
                        "BIRD_STOCK_RECEIPT"
                );
            }
        }

        return toReceiptResponse(saved);
    }

    /**
     * Step 2 of Production Handover (or any Pending Receipt):
     * Stock Custodian confirms actual physical heads & weights received.
     * Posts confirmed quantities to bird_stock_movements & updates balances.
     * Automatically flags discrepancies and notifies Production Supervisor, COO, and CEO.
     */
    @Transactional
    public BirdStockReceiptResponse confirmReceipt(
            UUID receiptId,
            BirdStockReceiptConfirmRequest confirmRequest,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireCustodyOperateAccess(httpRequest, "Confirming physical receipt into bird stock custody");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        BirdStockReceipt receipt = receiptRepository.findById(receiptId)
                .orElseThrow(() -> new NoSuchElementException("Bird stock receipt not found: " + receiptId));

        if (receipt.getStatus() != BirdStockReceiptStatus.PENDING_CONFIRMATION) {
            throw new IllegalStateException("Only PENDING_CONFIRMATION receipts can be confirmed. Current status: " + receipt.getStatus());
        }

        Map<UUID, BirdStockReceiptConfirmRequest.ConfirmedLine> byDetailId = new HashMap<>();
        Map<UUID, BirdStockReceiptConfirmRequest.ConfirmedLine> byProductId = new HashMap<>();
        if (confirmRequest != null && confirmRequest.getDetails() != null) {
            for (BirdStockReceiptConfirmRequest.ConfirmedLine line : confirmRequest.getDetails()) {
                if (line.getDetailId() != null) byDetailId.put(line.getDetailId(), line);
                if (line.getProductId() != null) byProductId.put(line.getProductId(), line);
            }
        }

        if (receipt.getReceiptType() == BirdStockReceiptType.PRODUCTION_HANDOVER && receipt.getProductionOrder() != null) {
            int totalConfirmedDressedHeads = 0;
            for (BirdStockReceiptDetail detail : receipt.getDetails()) {
                BirdStockReceiptConfirmRequest.ConfirmedLine override = detail.getId() != null
                        ? byDetailId.get(detail.getId())
                        : null;
                if (override == null && detail.getProduct() != null) {
                    override = byProductId.get(detail.getProduct().getId());
                }
                int actualHeads = (override != null && override.getReceivedHeads() != null)
                        ? override.getReceivedHeads()
                        : safeInt(detail.getExpectedHeads());
                if (actualHeads > 0) {
                    totalConfirmedDressedHeads += actualHeads;
                }
            }
            validateDressedHeadsExcludeDoaAndDaa(receipt.getProductionOrder().getId(), totalConfirmedDressedHeads, false);
        }

        boolean hasDiscrepancy = false;
        List<String> discrepancyNotes = new ArrayList<>();
        BirdStockMovementType movType = mapReceiptMovementType(receipt.getReceiptType());

        for (BirdStockReceiptDetail detail : receipt.getDetails()) {
            BirdStockReceiptConfirmRequest.ConfirmedLine override = detail.getId() != null
                    ? byDetailId.get(detail.getId())
                    : null;
            if (override == null && detail.getProduct() != null) {
                override = byProductId.get(detail.getProduct().getId());
            }

            int actualHeads = (override != null && override.getReceivedHeads() != null)
                    ? override.getReceivedHeads()
                    : safeInt(detail.getExpectedHeads());
            BigDecimal actualWeight = (override != null && override.getReceivedWeightKg() != null)
                    ? override.getReceivedWeightKg()
                    : safeDec(detail.getExpectedWeightKg());

            if (actualHeads < 0 || actualWeight.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Confirmed heads and weight cannot be negative.");
            }

            if (override != null && override.getLocationId() != null) {
                UUID targetLocId = override.getLocationId();
                BirdStockLocation targetLoc = locationRepository.findById(targetLocId)
                        .orElseThrow(() -> new NoSuchElementException("Storage location not found: " + targetLocId));
                detail.setLocation(targetLoc);
            }
            if (override != null && override.getRemarks() != null) {
                detail.setRemarks(override.getRemarks());
            }

            detail.setReceivedHeads(actualHeads);
            detail.setReceivedWeightKg(actualWeight);
            int varHeads = actualHeads - safeInt(detail.getExpectedHeads());
            BigDecimal varWeight = actualWeight.subtract(safeDec(detail.getExpectedWeightKg()));
            detail.setVarianceHeads(varHeads);
            detail.setVarianceWeightKg(varWeight);

            if (varHeads != 0 || varWeight.compareTo(BigDecimal.ZERO) != 0) {
                hasDiscrepancy = true;
                discrepancyNotes.add(detail.getProduct().getProductName()
                        + " (Expected: " + detail.getExpectedHeads() + " hd / " + detail.getExpectedWeightKg() + " kg, "
                        + "Received: " + actualHeads + " hd / " + actualWeight + " kg, "
                        + "Var: " + varHeads + " hd / " + varWeight + " kg)");
            }

            if (actualHeads > 0 || actualWeight.compareTo(BigDecimal.ZERO) > 0) {
                postLedgerMovement(
                        detail.getProduct(),
                        detail.getLocation(),
                        movType,
                        "IN",
                        actualHeads,
                        actualWeight,
                        "BIRD_STOCK_RECEIPT",
                        receipt.getId(),
                        receipt.getReceiptNumber(),
                        receipt.getProductionOrder(),
                        currentEmployee,
                        detail.getRemarks() != null ? detail.getRemarks() : receipt.getRemarks()
                );
            }
        }

        receipt.setStatus(BirdStockReceiptStatus.CONFIRMED);
        receipt.setConfirmedBy(currentEmployee);
        receipt.setConfirmedAt(LocalDateTime.now());
        receipt.setHasDiscrepancy(hasDiscrepancy);
        if (hasDiscrepancy) {
            receipt.setDiscrepancySummary(String.join("; ", discrepancyNotes));
        }
        if (confirmRequest != null && confirmRequest.getRemarks() != null && !confirmRequest.getRemarks().isBlank()) {
            receipt.setRemarks(confirmRequest.getRemarks());
        }

        BirdStockReceipt saved = receiptRepository.save(receipt);

        if (saved.getReceiptType() == BirdStockReceiptType.FCA_HANDOVER && fcaAllocationRepository != null && saved.getId() != null) {
            fcaAllocationRepository.findByHandoverReceiptId(saved.getId()).ifPresent(alloc -> {
                alloc.setStatus(FcaAllocationStatus.CONFIRMED_IN_CUSTODY);
                fcaAllocationRepository.save(alloc);
            });
        }

        if (hasDiscrepancy) {
            String orderInfo = saved.getProductionOrder() != null ? " for Order " + saved.getProductionOrder().getOrderNumber() : "";
            fireDiscrepancyAlerts(
                    "Bird Stock Handover Discrepancy (" + saved.getReceiptNumber() + ")",
                    "Physical custody confirmation" + orderInfo + " recorded a discrepancy: " + saved.getDiscrepancySummary(),
                    saved.getId() != null ? saved.getId().toString() : null,
                    "BIRD_STOCK_RECEIPT"
            );
        }

        return toReceiptResponse(saved);
    }

    @Transactional
    public BirdStockReceiptResponse cancelReceipt(UUID receiptId, String reason, HttpServletRequest httpRequest) {
        currentUserResolver.requireCustodyOperateAccess(httpRequest, "Cancelling pending bird stock receipt");
        BirdStockReceipt receipt = receiptRepository.findById(receiptId)
                .orElseThrow(() -> new NoSuchElementException("Bird stock receipt not found: " + receiptId));
        if (receipt.getStatus() != BirdStockReceiptStatus.PENDING_CONFIRMATION) {
            throw new IllegalStateException("Only PENDING_CONFIRMATION receipts can be cancelled. Confirmed receipts must be adjusted via approved stock adjustments.");
        }
        receipt.setStatus(BirdStockReceiptStatus.CANCELLED);
        if (reason != null && !reason.isBlank()) {
            receipt.setRemarks((receipt.getRemarks() != null ? receipt.getRemarks() + " | " : "") + "Cancelled: " + reason.trim());
        }
        return toReceiptResponse(receiptRepository.save(receipt));
    }

    @Transactional(readOnly = true)
    public List<BirdStockReceiptResponse> getReceipts(
            BirdStockReceiptStatus status,
            BirdStockReceiptType type,
            LocalDate startDate,
            LocalDate endDate,
            HttpServletRequest request) {
        currentUserResolver.requireCustodyViewAccess(request, "Viewing bird stock receipts");
        List<BirdStockReceipt> list = (startDate != null && endDate != null)
                ? receiptRepository.findByReceiptDateBetweenOrderByReceiptDateDescInitiatedAtDesc(startDate, endDate)
                : receiptRepository.findAllByOrderByInitiatedAtDesc();
        return list.stream()
                .filter(r -> status == null || r.getStatus() == status)
                .filter(r -> type == null || r.getReceiptType() == type)
                .map(this::toReceiptResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BirdStockReceiptResponse getReceiptById(UUID id, HttpServletRequest request) {
        currentUserResolver.requireCustodyViewAccess(request, "Viewing bird stock receipt details");
        BirdStockReceipt receipt = receiptRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Bird stock receipt not found: " + id));
        return toReceiptResponse(receipt);
    }

    // =========================================================================
    // 4. RELEASES & DISPATCHES (INCLUDING LIVE ISSUE TO PRODUCTION)
    // =========================================================================

    @Transactional
    public BirdStockReleaseResponse createRelease(BirdStockReleaseRequest req, HttpServletRequest httpRequest) {
        currentUserResolver.requireCustodyOperateAccess(httpRequest, "Recording bird stock release / dispatch");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        if (req.getDispatchReference() != null && !req.getDispatchReference().isBlank()
                && releaseRepository.existsByDispatchReferenceIgnoreCaseAndStatusNot(
                        req.getDispatchReference().trim(), BirdStockReleaseStatus.CANCELLED)) {
            throw new IllegalStateException("Duplicate dispatch reference detected (already dispatched): " + req.getDispatchReference().trim());
        }

        BirdStockLocation defaultSource = locationRepository.findById(req.getSourceLocationId())
                .orElseThrow(() -> new NoSuchElementException("Source location not found: " + req.getSourceLocationId()));

        ProductionOrder productionOrder = null;
        if (req.getProductionOrderId() != null) {
            productionOrder = productionOrderRepository.findById(req.getProductionOrderId())
                    .orElseThrow(() -> new NoSuchElementException("Production order not found: " + req.getProductionOrderId()));
        }

        BirdStockRelease release = new BirdStockRelease();
        release.setReleaseNumber(generateReleaseNumber());
        release.setReleaseType(req.getReleaseType());
        release.setStatus(BirdStockReleaseStatus.POSTED);
        release.setReleaseDate(req.getReleaseDate() != null ? req.getReleaseDate() : LocalDate.now());
        release.setSourceLocation(defaultSource);
        release.setProductionOrder(productionOrder);
        release.setRecipientName(req.getRecipientName());
        release.setDestination(req.getDestination());
        release.setTruckPlateNumber(req.getTruckPlateNumber());
        release.setDispatchReference(req.getDispatchReference() != null ? req.getDispatchReference().trim() : null);
        release.setAuthorizedBy(req.getAuthorizedBy());
        release.setReleasedBy(currentEmployee);
        release.setReleasedAt(LocalDateTime.now());
        release.setRemarks(req.getRemarks());

        for (BirdStockReleaseRequest.DetailItem item : req.getDetails()) {
            BirdStockProduct product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new NoSuchElementException("Bird stock product not found: " + item.getProductId()));
            BirdStockLocation lineLoc = item.getLocationId() != null
                    ? locationRepository.findById(item.getLocationId())
                    .orElseThrow(() -> new NoSuchElementException("Location not found: " + item.getLocationId()))
                    : defaultSource;

            if (req.getReleaseType() == BirdStockReleaseType.ISSUE_TO_PRODUCTION
                    && product.getStockCategory() != BirdStockCategory.LIVE_CHICKEN) {
                throw new IllegalArgumentException("Only LIVE_CHICKEN stocks can be issued to production.");
            }

            int heads = safeInt(item.getHeadsReleased());
            BigDecimal weight = safeDec(item.getWeightKgReleased());
            if (heads < 0 || weight.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Released heads and weight cannot be negative.");
            }
            if (heads == 0 && weight.compareTo(BigDecimal.ZERO) == 0) {
                throw new IllegalArgumentException("Release line for " + product.getProductName() + " must have positive heads or weight.");
            }

            BirdStockReleaseDetail detail = new BirdStockReleaseDetail();
            detail.setProduct(product);
            detail.setLocation(lineLoc);
            detail.setHeadsReleased(heads);
            detail.setWeightKgReleased(weight);
            detail.setRemarks(item.getRemarks());
            release.addDetail(detail);
        }

        BirdStockRelease saved = releaseRepository.save(release);

        BirdStockMovementType movType = mapReleaseMovementType(saved.getReleaseType());
        int totalDispatchedHeads = 0;
        BigDecimal totalDispatchedWeight = BigDecimal.ZERO;
        for (BirdStockReleaseDetail detail : saved.getDetails()) {
            postLedgerMovement(
                    detail.getProduct(),
                    detail.getLocation(),
                    movType,
                    "OUT",
                    -detail.getHeadsReleased(),
                    detail.getWeightKgReleased().negate(),
                    "BIRD_STOCK_RELEASE",
                    saved.getId(),
                    saved.getReleaseNumber(),
                    saved.getProductionOrder(),
                    currentEmployee,
                    detail.getRemarks() != null ? detail.getRemarks() : saved.getRemarks()
            );
            totalDispatchedHeads += safeInt(detail.getHeadsReleased());
            totalDispatchedWeight = totalDispatchedWeight.add(safeDec(detail.getWeightKgReleased()));
        }

        if (saved.getReleaseType() == BirdStockReleaseType.CUSTOMER_DISPATCH) {
            String title = "Dispatch Completed: " + saved.getReleaseNumber();
            String recipient = saved.getRecipientName() != null ? saved.getRecipientName() : "Customer";
            String msg = "Dispatch " + saved.getReleaseNumber() + " to " + recipient
                    + " (" + totalDispatchedHeads + " heads / " + totalDispatchedWeight + " kg)"
                    + (saved.getDispatchReference() != null ? " [Ref: " + saved.getDispatchReference() + "]" : "")
                    + " has been posted from " + defaultSource.getLocationName() + ".";
            String refId = saved.getId() != null ? saved.getId().toString() : null;
            sendRoleNotificationSafely("COO", title, msg, "DISPATCH_COMPLETED", "MEDIUM", "/bird-custody/releases", refId, "BIRD_STOCK_RELEASE");
            sendRoleNotificationSafely("CEO", title, msg, "DISPATCH_COMPLETED", "MEDIUM", "/bird-custody/releases", refId, "BIRD_STOCK_RELEASE");
            sendRoleNotificationSafely("PRODUCTION_SUPERVISOR", title, msg, "DISPATCH_COMPLETED", "MEDIUM", "/bird-custody/releases", refId, "BIRD_STOCK_RELEASE");
        }

        return toReleaseResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<BirdStockReleaseResponse> getReleases(
            BirdStockReleaseType type,
            LocalDate startDate,
            LocalDate endDate,
            HttpServletRequest request) {
        currentUserResolver.requireCustodyViewAccess(request, "Viewing bird stock releases and dispatches");
        List<BirdStockRelease> list = (startDate != null && endDate != null)
                ? releaseRepository.findByReleaseDateBetweenOrderByReleaseDateDescReleasedAtDesc(startDate, endDate)
                : releaseRepository.findAllByOrderByReleasedAtDesc();
        return list.stream()
                .filter(r -> type == null || r.getReleaseType() == type)
                .map(this::toReleaseResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BirdStockReleaseResponse getReleaseById(UUID id, HttpServletRequest request) {
        currentUserResolver.requireCustodyViewAccess(request, "Viewing bird stock release details");
        BirdStockRelease release = releaseRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Bird stock release not found: " + id));
        return toReleaseResponse(release);
    }

    // =========================================================================
    // 5. LOCATION TRANSFERS
    // =========================================================================

    @Transactional
    public BirdStockTransferResponse createTransfer(BirdStockTransferRequest req, HttpServletRequest httpRequest) {
        currentUserResolver.requireCustodyOperateAccess(httpRequest, "Transferring bird stock between custody locations");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        if (req.getFromLocationId().equals(req.getToLocationId())) {
            throw new IllegalArgumentException("Source and destination locations must be different.");
        }

        BirdStockProduct product = productRepository.findById(req.getProductId())
                .orElseThrow(() -> new NoSuchElementException("Bird stock product not found: " + req.getProductId()));
        BirdStockLocation fromLoc = locationRepository.findById(req.getFromLocationId())
                .orElseThrow(() -> new NoSuchElementException("Source location not found: " + req.getFromLocationId()));
        BirdStockLocation toLoc = locationRepository.findById(req.getToLocationId())
                .orElseThrow(() -> new NoSuchElementException("Destination location not found: " + req.getToLocationId()));

        int heads = safeInt(req.getHeadsTransferred());
        BigDecimal weight = safeDec(req.getWeightKgTransferred());
        if (heads < 0 || weight.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Transferred heads and weight cannot be negative.");
        }
        if (heads == 0 && weight.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("Transfer must specify positive heads or weight.");
        }

        BirdStockTransfer transfer = new BirdStockTransfer();
        transfer.setTransferNumber(generateTransferNumber());
        transfer.setProduct(product);
        transfer.setFromLocation(fromLoc);
        transfer.setToLocation(toLoc);
        transfer.setHeadsTransferred(heads);
        transfer.setWeightKgTransferred(weight);
        transfer.setStatus("COMPLETED");
        transfer.setTransferredBy(currentEmployee);
        transfer.setTransferredAt(LocalDateTime.now());
        transfer.setRemarks(req.getRemarks());

        BirdStockTransfer saved = transferRepository.save(transfer);

        // Atomic paired ledger movements: OUT from source, IN to destination
        postLedgerMovement(
                product, fromLoc, BirdStockMovementType.TRANSFER_OUT, "OUT",
                -heads, weight.negate(),
                "BIRD_STOCK_TRANSFER", saved.getId(), saved.getTransferNumber(),
                null, currentEmployee,
                "Transfer to " + toLoc.getLocationName() + (req.getRemarks() != null ? " - " + req.getRemarks() : "")
        );
        postLedgerMovement(
                product, toLoc, BirdStockMovementType.TRANSFER_IN, "IN",
                heads, weight,
                "BIRD_STOCK_TRANSFER", saved.getId(), saved.getTransferNumber(),
                null, currentEmployee,
                "Transfer from " + fromLoc.getLocationName() + (req.getRemarks() != null ? " - " + req.getRemarks() : "")
        );

        return toTransferResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<BirdStockTransferResponse> getTransfers(HttpServletRequest request) {
        currentUserResolver.requireCustodyViewAccess(request, "Viewing bird stock transfers");
        return transferRepository.findAllByOrderByTransferredAtDesc().stream()
                .map(this::toTransferResponse)
                .collect(Collectors.toList());
    }

    // =========================================================================
    // 6. PHYSICAL STOCK COUNTS & RECONCILIATION
    // =========================================================================

    @Transactional
    public BirdStockCountResponse startStockCount(BirdStockCountRequest req, HttpServletRequest httpRequest) {
        currentUserResolver.requireCustodyOperateAccess(httpRequest, "Starting physical bird stock count session");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        String categoryScope = (req != null && req.getStockCategory() != null && !req.getStockCategory().isBlank())
                ? req.getStockCategory().trim().toUpperCase()
                : "ALL";
        if (!Arrays.asList("ALL", "LIVE_CHICKEN", "DRESSED_CHICKEN", "FCA_MARINATED").contains(categoryScope)) {
            throw new IllegalArgumentException("Invalid stock category scope: " + categoryScope);
        }

        BirdStockLocation filterLoc = null;
        if (req != null && req.getLocationId() != null) {
            filterLoc = locationRepository.findById(req.getLocationId())
                    .orElseThrow(() -> new NoSuchElementException("Location not found: " + req.getLocationId()));
        }

        BirdStockCount count = new BirdStockCount();
        count.setCountNumber(generateCountNumber());
        count.setCountDate(req != null && req.getCountDate() != null ? req.getCountDate() : LocalDate.now());
        count.setStockCategory(categoryScope);
        count.setLocation(filterLoc);
        count.setStatus(BirdStockCountStatus.IN_PROGRESS);
        count.setCountedBy(currentEmployee);
        count.setRemarks(req != null ? req.getRemarks() : null);

        final UUID locId = filterLoc != null ? filterLoc.getId() : null;
        List<BirdStockBalance> balances = balanceRepository.findAll().stream()
                .filter(b -> "ALL".equals(categoryScope) ||
                        (b.getProduct() != null && b.getProduct().getStockCategory().name().equals(categoryScope)))
                .filter(b -> locId == null || (b.getLocation() != null && locId.equals(b.getLocation().getId())))
                .collect(Collectors.toList());

        for (BirdStockBalance bal : balances) {
            BirdStockCountDetail detail = new BirdStockCountDetail();
            detail.setProduct(bal.getProduct());
            detail.setLocation(bal.getLocation());
            detail.setSystemHeads(safeInt(bal.getHeadsOnHand()));
            detail.setSystemWeightKg(safeDec(bal.getWeightKgOnHand()));
            detail.setCountedHeads(safeInt(bal.getHeadsOnHand()));
            detail.setCountedWeightKg(safeDec(bal.getWeightKgOnHand()));
            detail.setVarianceHeads(0);
            detail.setVarianceWeightKg(BigDecimal.ZERO);
            count.addDetail(detail);
        }

        return toCountResponse(countRepository.save(count), 0);
    }

    @Transactional
    public BirdStockCountResponse updateStockCountDetails(
            UUID countId,
            BirdStockCountUpdateRequest req,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireCustodyOperateAccess(httpRequest, "Recording physical bird stock count quantities");
        BirdStockCount count = countRepository.findById(countId)
                .orElseThrow(() -> new NoSuchElementException("Physical stock count session not found: " + countId));

        if (count.getStatus() != BirdStockCountStatus.IN_PROGRESS) {
            throw new IllegalStateException("Cannot update a stock count session that is " + count.getStatus());
        }

        applyCountUpdates(count, req);
        return toCountResponse(countRepository.save(count), 0);
    }

    @Transactional
    public BirdStockCountResponse finalizeStockCount(
            UUID countId,
            BirdStockCountUpdateRequest req,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireCustodyOperateAccess(httpRequest, "Finalizing physical bird stock count session");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        BirdStockCount count = countRepository.findById(countId)
                .orElseThrow(() -> new NoSuchElementException("Physical stock count session not found: " + countId));

        if (count.getStatus() != BirdStockCountStatus.IN_PROGRESS) {
            throw new IllegalStateException("Only IN_PROGRESS stock counts can be finalized. Current status: " + count.getStatus());
        }

        if (req != null && req.getDetails() != null && !req.getDetails().isEmpty()) {
            applyCountUpdates(count, req);
        }

        int totalVarHeads = 0;
        BigDecimal totalVarWeight = BigDecimal.ZERO;
        boolean hasDiscrepancy = false;
        List<String> discrepancyLines = new ArrayList<>();

        for (BirdStockCountDetail d : count.getDetails()) {
            int vh = safeInt(d.getCountedHeads()) - safeInt(d.getSystemHeads());
            BigDecimal vw = safeDec(d.getCountedWeightKg()).subtract(safeDec(d.getSystemWeightKg()));
            d.setVarianceHeads(vh);
            d.setVarianceWeightKg(vw);
            totalVarHeads += vh;
            totalVarWeight = totalVarWeight.add(vw);
            if (vh != 0 || vw.compareTo(BigDecimal.ZERO) != 0) {
                hasDiscrepancy = true;
                discrepancyLines.add(d.getProduct().getProductName() + " @ " + d.getLocation().getLocationName()
                        + " (Var: " + vh + " hd / " + vw + " kg)");
            }
        }

        count.setStatus(BirdStockCountStatus.FINALIZED);
        count.setFinalizedAt(LocalDateTime.now());
        count.setHasDiscrepancy(hasDiscrepancy);
        count.setTotalVarianceHeads(totalVarHeads);
        count.setTotalVarianceWeightKg(totalVarWeight);
        if (req != null && req.getRemarks() != null) {
            count.setRemarks(req.getRemarks());
        }

        BirdStockCount saved = countRepository.save(count);

        int generatedAdjustments = 0;
        boolean autoCreateAdj = req == null || req.getCreateAdjustmentsOnFinalize() == null
                || Boolean.TRUE.equals(req.getCreateAdjustmentsOnFinalize());

        if (hasDiscrepancy && autoCreateAdj) {
            for (BirdStockCountDetail d : saved.getDetails()) {
                if (safeInt(d.getVarianceHeads()) != 0 || safeDec(d.getVarianceWeightKg()).compareTo(BigDecimal.ZERO) != 0) {
                    BirdStockAdjustment adj = new BirdStockAdjustment();
                    adj.setAdjustmentNumber(generateAdjustmentNumber());
                    adj.setProduct(d.getProduct());
                    adj.setLocation(d.getLocation());
                    adj.setAdjustmentReason(BirdStockAdjustmentReason.PHYSICAL_COUNT_VARIANCE);
                    adj.setHeadsAdjustment(d.getVarianceHeads());
                    adj.setWeightKgAdjustment(d.getVarianceWeightKg());
                    adj.setStatus(BirdStockAdjustmentStatus.PENDING_APPROVAL);
                    adj.setReferenceCount(saved);
                    adj.setRequestedBy(currentEmployee);
                    adj.setRequestedAt(LocalDateTime.now());
                    adj.setReasonDetails("Auto-generated from Physical Count " + saved.getCountNumber()
                            + (d.getRemarks() != null ? " - " + d.getRemarks() : ""));
                    adjustmentRepository.save(adj);
                    generatedAdjustments++;
                }
            }
        }

        if (hasDiscrepancy) {
            fireDiscrepancyAlerts(
                    "Physical Bird Stock Count Discrepancy (" + saved.getCountNumber() + ")",
                    "Physical count " + saved.getCountNumber() + " finalized with variances: " + String.join("; ", discrepancyLines)
                            + (generatedAdjustments > 0 ? ". " + generatedAdjustments + " pending adjustment(s) created for approval." : ""),
                    saved.getId() != null ? saved.getId().toString() : null,
                    "BIRD_STOCK_COUNT"
            );
        }

        return toCountResponse(saved, generatedAdjustments);
    }

    @Transactional(readOnly = true)
    public List<BirdStockCountResponse> getStockCounts(BirdStockCountStatus status, HttpServletRequest request) {
        currentUserResolver.requireCustodyViewAccess(request, "Viewing physical bird stock counts");
        List<BirdStockCount> counts = status != null
                ? countRepository.findByStatusOrderByCountDateDescCreatedAtDesc(status)
                : countRepository.findAllByOrderByCountDateDescCreatedAtDesc();
        return counts.stream()
                .map(c -> toCountResponse(c, adjustmentRepository.findByReferenceCountId(c.getId()).size()))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BirdStockCountResponse getStockCountById(UUID id, HttpServletRequest request) {
        currentUserResolver.requireCustodyViewAccess(request, "Viewing physical bird stock count details");
        BirdStockCount count = countRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Physical stock count session not found: " + id));
        return toCountResponse(count, adjustmentRepository.findByReferenceCountId(count.getId()).size());
    }

    // =========================================================================
    // 7. STOCK ADJUSTMENTS & APPROVAL WORKFLOW (SEGREGATION OF DUTIES)
    // =========================================================================

    @Transactional
    public BirdStockAdjustmentResponse createAdjustment(BirdStockAdjustmentRequest req, HttpServletRequest httpRequest) {
        currentUserResolver.requireCustodyOperateAccess(httpRequest, "Submitting bird stock custody adjustment");
        Employees currentEmployee = resolveEmployeeSilently(httpRequest);

        BirdStockProduct product = productRepository.findById(req.getProductId())
                .orElseThrow(() -> new NoSuchElementException("Bird stock product not found: " + req.getProductId()));
        BirdStockLocation location = locationRepository.findById(req.getLocationId())
                .orElseThrow(() -> new NoSuchElementException("Bird stock location not found: " + req.getLocationId()));

        int headsAdj = safeInt(req.getHeadsAdjustment());
        BigDecimal weightAdj = safeDec(req.getWeightKgAdjustment());
        if (headsAdj == 0 && weightAdj.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("Adjustment must specify a non-zero heads or weight delta.");
        }

        // Loss reasons (mortality, condemnation, spoilage, shrinkage) should always be negative deductions
        if ((req.getAdjustmentReason() == BirdStockAdjustmentReason.LIVE_MORTALITY
                || req.getAdjustmentReason() == BirdStockAdjustmentReason.CONDEMNATION
                || req.getAdjustmentReason() == BirdStockAdjustmentReason.SPOILAGE_LOSS
                || req.getAdjustmentReason() == BirdStockAdjustmentReason.WEIGHT_SHRINKAGE)
                && (headsAdj > 0 || weightAdj.compareTo(BigDecimal.ZERO) > 0)) {
            headsAdj = -Math.abs(headsAdj);
            weightAdj = weightAdj.abs().negate();
        }

        BirdStockCount refCount = null;
        if (req.getReferenceCountId() != null) {
            refCount = countRepository.findById(req.getReferenceCountId())
                    .orElseThrow(() -> new NoSuchElementException("Reference stock count not found: " + req.getReferenceCountId()));
        }

        BirdStockAdjustment adj = new BirdStockAdjustment();
        adj.setAdjustmentNumber(generateAdjustmentNumber());
        adj.setProduct(product);
        adj.setLocation(location);
        adj.setAdjustmentReason(req.getAdjustmentReason());
        adj.setHeadsAdjustment(headsAdj);
        adj.setWeightKgAdjustment(weightAdj);
        adj.setStatus(BirdStockAdjustmentStatus.PENDING_APPROVAL);
        adj.setReferenceCount(refCount);
        adj.setRequestedBy(currentEmployee);
        adj.setRequestedAt(LocalDateTime.now());
        adj.setReasonDetails(req.getReasonDetails());

        BirdStockAdjustment saved = adjustmentRepository.save(adj);

        String msg = "Custody adjustment " + saved.getAdjustmentNumber() + " (" + saved.getAdjustmentReason() + ") for "
                + product.getProductName() + " at " + location.getLocationName()
                + " (Heads: " + headsAdj + ", Weight: " + weightAdj + " kg) requires authorization.";
        sendRoleNotificationSafely("PRODUCTION_SUPERVISOR", "Bird Stock Adjustment Pending Approval", msg,
                "CUSTODY_ADJUSTMENT_PENDING", "HIGH", "/bird-custody/adjustments",
                saved.getId() != null ? saved.getId().toString() : null, "BIRD_STOCK_ADJUSTMENT");
        sendRoleNotificationSafely("COO", "Bird Stock Adjustment Pending Approval", msg,
                "CUSTODY_ADJUSTMENT_PENDING", "HIGH", "/bird-custody/adjustments",
                saved.getId() != null ? saved.getId().toString() : null, "BIRD_STOCK_ADJUSTMENT");

        return toAdjustmentResponse(saved);
    }

    @Transactional
    public BirdStockAdjustmentResponse approveAdjustment(
            UUID adjustmentId,
            BirdStockAdjustmentDecisionRequest decision,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireCustodyAdjustmentApproveAccess(httpRequest, "Approving bird stock custody adjustment");
        Employees approver = resolveEmployeeSilently(httpRequest);

        BirdStockAdjustment adj = adjustmentRepository.findById(adjustmentId)
                .orElseThrow(() -> new NoSuchElementException("Bird stock adjustment not found: " + adjustmentId));

        if (adj.getStatus() != BirdStockAdjustmentStatus.PENDING_APPROVAL) {
            throw new IllegalStateException("Only PENDING_APPROVAL adjustments can be approved. Current status: " + adj.getStatus());
        }

        // Strict segregation of duties: requester cannot approve their own adjustment
        if (!currentUserResolver.isSuperUser(httpRequest)
                && approver != null && adj.getRequestedBy() != null
                && approver.getId().equals(adj.getRequestedBy().getId())) {
            throw new AccessDeniedException("Permission denied: You cannot approve your own bird stock adjustment request.");
        }

        boolean isIncrease = safeInt(adj.getHeadsAdjustment()) > 0
                || (safeInt(adj.getHeadsAdjustment()) == 0 && safeDec(adj.getWeightKgAdjustment()).compareTo(BigDecimal.ZERO) > 0);
        BirdStockMovementType movType = mapAdjustmentMovementType(adj.getAdjustmentReason(), isIncrease);

        postLedgerMovement(
                adj.getProduct(),
                adj.getLocation(),
                movType,
                isIncrease ? "IN" : "OUT",
                safeInt(adj.getHeadsAdjustment()),
                safeDec(adj.getWeightKgAdjustment()),
                "BIRD_STOCK_ADJUSTMENT",
                adj.getId(),
                adj.getAdjustmentNumber(),
                null,
                approver,
                "Approved " + adj.getAdjustmentReason() + (adj.getReasonDetails() != null ? ": " + adj.getReasonDetails() : "")
        );

        adj.setStatus(BirdStockAdjustmentStatus.APPROVED);
        adj.setApprovedBy(approver);
        adj.setApprovedAt(LocalDateTime.now());
        adj.setApprovalComments(decision != null ? decision.getComments() : null);

        BirdStockAdjustment saved = adjustmentRepository.save(adj);

        if (saved.getRequestedBy() != null) {
            sendEmployeeNotificationSafely(
                    saved.getRequestedBy().getId(),
                    "Bird Stock Adjustment Approved",
                    "Adjustment " + saved.getAdjustmentNumber() + " for " + saved.getProduct().getProductName() + " has been approved and posted to the custody ledger.",
                    "CUSTODY_ADJUSTMENT_APPROVED",
                    "MEDIUM",
                    "/bird-custody/adjustments",
                    saved.getId() != null ? saved.getId().toString() : null,
                    "BIRD_STOCK_ADJUSTMENT"
            );
        }

        return toAdjustmentResponse(saved);
    }

    @Transactional
    public BirdStockAdjustmentResponse rejectAdjustment(
            UUID adjustmentId,
            BirdStockAdjustmentDecisionRequest decision,
            HttpServletRequest httpRequest) {
        currentUserResolver.requireCustodyAdjustmentApproveAccess(httpRequest, "Rejecting bird stock custody adjustment");
        Employees approver = resolveEmployeeSilently(httpRequest);

        BirdStockAdjustment adj = adjustmentRepository.findById(adjustmentId)
                .orElseThrow(() -> new NoSuchElementException("Bird stock adjustment not found: " + adjustmentId));

        if (adj.getStatus() != BirdStockAdjustmentStatus.PENDING_APPROVAL) {
            throw new IllegalStateException("Only PENDING_APPROVAL adjustments can be rejected. Current status: " + adj.getStatus());
        }

        if (!currentUserResolver.isSuperUser(httpRequest)
                && approver != null && adj.getRequestedBy() != null
                && approver.getId().equals(adj.getRequestedBy().getId())) {
            throw new AccessDeniedException("Permission denied: You cannot reject your own bird stock adjustment request.");
        }

        adj.setStatus(BirdStockAdjustmentStatus.REJECTED);
        adj.setApprovedBy(approver);
        adj.setApprovedAt(LocalDateTime.now());
        adj.setApprovalComments(decision != null ? decision.getComments() : null);

        BirdStockAdjustment saved = adjustmentRepository.save(adj);

        if (saved.getRequestedBy() != null) {
            sendEmployeeNotificationSafely(
                    saved.getRequestedBy().getId(),
                    "Bird Stock Adjustment Rejected",
                    "Adjustment " + saved.getAdjustmentNumber() + " was rejected." +
                            (saved.getApprovalComments() != null ? " Reason: " + saved.getApprovalComments() : ""),
                    "CUSTODY_ADJUSTMENT_REJECTED",
                    "MEDIUM",
                    "/bird-custody/adjustments",
                    saved.getId() != null ? saved.getId().toString() : null,
                    "BIRD_STOCK_ADJUSTMENT"
            );
        }

        return toAdjustmentResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<BirdStockAdjustmentResponse> getAdjustments(BirdStockAdjustmentStatus status, HttpServletRequest request) {
        currentUserResolver.requireCustodyViewAccess(request, "Viewing bird stock custody adjustments");
        List<BirdStockAdjustment> list = status != null
                ? adjustmentRepository.findByStatusOrderByRequestedAtDesc(status)
                : adjustmentRepository.findAllByOrderByRequestedAtDesc();
        return list.stream().map(this::toAdjustmentResponse).collect(Collectors.toList());
    }

    // =========================================================================
    // CENTRAL LEDGER ENGINE (ONLY WAY BALANCES CAN CHANGE)
    // =========================================================================

    @Transactional
    public BirdStockReceipt createPendingFcaHandoverReceipt(
            ProductionOrder order,
            BirdStockProduct product,
            BirdStockLocation holdingRoom,
            int expectedHeads,
            BigDecimal expectedWeightKg,
            Employees initiatedBy,
            String remarks) {
        BirdStockReceipt receipt = new BirdStockReceipt();
        receipt.setReceiptNumber(generateReceiptNumber());
        receipt.setReceiptType(BirdStockReceiptType.FCA_HANDOVER);
        receipt.setStatus(BirdStockReceiptStatus.PENDING_CONFIRMATION);
        receipt.setReceiptDate(LocalDate.now());
        receipt.setProductionOrder(order);
        receipt.setDestinationLocation(holdingRoom);
        receipt.setInitiatedBy(initiatedBy);
        receipt.setInitiatedAt(LocalDateTime.now());
        receipt.setRemarks(remarks);

        BirdStockReceiptDetail detail = new BirdStockReceiptDetail();
        detail.setProduct(product);
        detail.setLocation(holdingRoom);
        detail.setExpectedHeads(expectedHeads);
        detail.setExpectedWeightKg(safeDec(expectedWeightKg));
        detail.setReceivedHeads(0);
        detail.setReceivedWeightKg(BigDecimal.ZERO);
        detail.setVarianceHeads(0);
        detail.setVarianceWeightKg(BigDecimal.ZERO);
        detail.setRemarks(remarks);
        receipt.addDetail(detail);

        return receiptRepository.save(receipt);
    }

    public BirdStockMovement postLedgerMovement(
            BirdStockProduct product,
            BirdStockLocation location,
            BirdStockMovementType movementType,
            String direction,
            int headsDelta,
            BigDecimal weightDelta,
            String referenceType,
            UUID referenceId,
            String referenceNumber,
            ProductionOrder productionOrder,
            Employees performedBy,
            String remarks) {

        BirdStockBalance balance = balanceRepository.findByProductIdAndLocationId(product.getId(), location.getId())
                .orElseGet(() -> new BirdStockBalance(product, location));

        int newHeads = safeInt(balance.getHeadsOnHand()) + headsDelta;
        BigDecimal newWeight = safeDec(balance.getWeightKgOnHand()).add(safeDec(weightDelta)).setScale(3, RoundingMode.HALF_UP);

        if (newHeads < 0) {
            throw new IllegalStateException("Insufficient stock heads for " + product.getProductName()
                    + " at " + location.getLocationName() + ". Available: " + safeInt(balance.getHeadsOnHand())
                    + ", Requested change: " + headsDelta);
        }
        if (newWeight.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException("Insufficient stock weight (kg) for " + product.getProductName()
                    + " at " + location.getLocationName() + ". Available: " + safeDec(balance.getWeightKgOnHand())
                    + " kg, Requested change: " + weightDelta + " kg");
        }

        LocalDateTime now = LocalDateTime.now();
        balance.setHeadsOnHand(newHeads);
        balance.setWeightKgOnHand(newWeight);
        balance.setLastMovementAt(now);
        balanceRepository.save(balance);

        BirdStockMovement mov = new BirdStockMovement();
        mov.setMovementNumber(generateMovementNumber());
        mov.setProduct(product);
        mov.setLocation(location);
        mov.setMovementType(movementType);
        mov.setDirection(direction);
        mov.setHeadsDelta(headsDelta);
        mov.setWeightKgDelta(safeDec(weightDelta).setScale(3, RoundingMode.HALF_UP));
        mov.setBalanceHeadsAfter(newHeads);
        mov.setBalanceWeightKgAfter(newWeight);
        mov.setReferenceType(referenceType);
        mov.setReferenceId(referenceId);
        mov.setReferenceNumber(referenceNumber);
        mov.setProductionOrder(productionOrder);
        mov.setPerformedBy(performedBy);
        mov.setMovementDate(now);
        mov.setRemarks(remarks);

        return movementRepository.save(mov);
    }

    // =========================================================================
    // HELPERS & MAPPERS
    // =========================================================================

    private void addHandoverDetailIfPositive(
            BirdStockReceipt receipt,
            BirdStockLocation destLocation,
            String classification,
            String fallbackCode,
            int expectedHeads,
            BigDecimal expectedWeight,
            String label) {
        if (expectedHeads <= 0 && expectedWeight.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        BirdStockProduct product = productRepository.findFirstByClassificationIgnoreCaseAndIsActiveTrue(classification)
                .or(() -> productRepository.findByProductCodeIgnoreCase(fallbackCode))
                .orElseThrow(() -> new IllegalStateException("Bird stock product master not configured for classification: " + classification));

        BirdStockReceiptDetail detail = new BirdStockReceiptDetail();
        detail.setProduct(product);
        detail.setLocation(destLocation);
        detail.setExpectedHeads(expectedHeads);
        detail.setExpectedWeightKg(expectedWeight);
        detail.setReceivedHeads(0);
        detail.setReceivedWeightKg(BigDecimal.ZERO);
        detail.setVarianceHeads(0);
        detail.setVarianceWeightKg(BigDecimal.ZERO);
        detail.setRemarks(label);
        receipt.addDetail(detail);
    }

    private void applyCountUpdates(BirdStockCount count, BirdStockCountUpdateRequest req) {
        if (req.getRemarks() != null) {
            count.setRemarks(req.getRemarks());
        }
        Map<UUID, BirdStockCountDetail> byId = new HashMap<>();
        Map<String, BirdStockCountDetail> byProdLoc = new HashMap<>();
        for (BirdStockCountDetail d : count.getDetails()) {
            if (d.getId() != null) byId.put(d.getId(), d);
            if (d.getProduct() != null && d.getLocation() != null) {
                byProdLoc.put(d.getProduct().getId() + "|" + d.getLocation().getId(), d);
            }
        }

        for (BirdStockCountUpdateRequest.CountLine line : req.getDetails()) {
            BirdStockCountDetail target = line.getDetailId() != null ? byId.get(line.getDetailId()) : null;
            if (target == null && line.getProductId() != null && line.getLocationId() != null) {
                target = byProdLoc.get(line.getProductId() + "|" + line.getLocationId());
            }
            if (target == null && line.getProductId() != null && line.getLocationId() != null) {
                // Allow adding an unrecorded stock item physically found during count
                BirdStockProduct p = productRepository.findById(line.getProductId())
                        .orElseThrow(() -> new NoSuchElementException("Product not found: " + line.getProductId()));
                BirdStockLocation l = locationRepository.findById(line.getLocationId())
                        .orElseThrow(() -> new NoSuchElementException("Location not found: " + line.getLocationId()));
                target = new BirdStockCountDetail();
                target.setProduct(p);
                target.setLocation(l);
                target.setSystemHeads(0);
                target.setSystemWeightKg(BigDecimal.ZERO);
                count.addDetail(target);
            }
            if (target != null) {
                int ch = safeInt(line.getCountedHeads());
                BigDecimal cw = safeDec(line.getCountedWeightKg());
                if (ch < 0 || cw.compareTo(BigDecimal.ZERO) < 0) {
                    throw new IllegalArgumentException("Counted heads and weight cannot be negative.");
                }
                target.setCountedHeads(ch);
                target.setCountedWeightKg(cw);
                target.setVarianceHeads(ch - safeInt(target.getSystemHeads()));
                target.setVarianceWeightKg(cw.subtract(safeDec(target.getSystemWeightKg())));
                if (line.getRemarks() != null) target.setRemarks(line.getRemarks());
            }
        }
    }

    private void fireDiscrepancyAlerts(String title, String message, String refId, String refType) {
        sendRoleNotificationSafely("PRODUCTION_SUPERVISOR", title, message, "BIRD_STOCK_DISCREPANCY", "HIGH", "/bird-custody/reconciliation", refId, refType);
        sendRoleNotificationSafely("COO", title, message, "BIRD_STOCK_DISCREPANCY", "HIGH", "/bird-custody/reconciliation", refId, refType);
        sendRoleNotificationSafely("CEO", title, message, "BIRD_STOCK_DISCREPANCY", "HIGH", "/bird-custody/reconciliation", refId, refType);
    }

    private void sendRoleNotificationSafely(String role, String title, String message, String type, String priority, String url, String refId, String refType) {
        if (notificationService == null) return;
        try {
            notificationService.sendRoleNotification(role, title, message, type, priority, url, refId, refType);
        } catch (Exception ignored) {
        }
    }

    private void sendEmployeeNotificationSafely(UUID empId, String title, String message, String type, String priority, String url, String refId, String refType) {
        if (notificationService == null || empId == null) return;
        try {
            notificationService.sendEmployeeNotification(empId, title, message, type, priority, url, refId, refType);
        } catch (Exception ignored) {
        }
    }

    private BirdStockMovementType mapReceiptMovementType(BirdStockReceiptType type) {
        return switch (type) {
            case PRODUCTION_HANDOVER -> BirdStockMovementType.PRODUCTION_HANDOVER_IN;
            case FCA_HANDOVER -> BirdStockMovementType.FCA_HANDOVER_IN;
            case LIVE_DELIVERY -> BirdStockMovementType.LIVE_RECEIPT;
            case OPENING_BALANCE -> BirdStockMovementType.OPENING_BALANCE;
            case EXTERNAL_SOURCE -> BirdStockMovementType.EXTERNAL_RECEIPT;
        };
    }

    private BirdStockMovementType mapReleaseMovementType(BirdStockReleaseType type) {
        return switch (type) {
            case ISSUE_TO_PRODUCTION -> BirdStockMovementType.ISSUE_TO_PRODUCTION;
            case CUSTOMER_DISPATCH -> BirdStockMovementType.CUSTOMER_DISPATCH;
            case MARINATION_RELEASE -> BirdStockMovementType.MARINATION_RELEASE_OUT;
            case QA_SAMPLE -> BirdStockMovementType.QA_SAMPLE_RELEASE;
            case OTHER_RELEASE -> BirdStockMovementType.OTHER_RELEASE;
        };
    }

    private BirdStockMovementType mapAdjustmentMovementType(BirdStockAdjustmentReason reason, boolean isIncrease) {
        if (reason == BirdStockAdjustmentReason.LIVE_MORTALITY) return BirdStockMovementType.LIVE_MORTALITY;
        if (reason == BirdStockAdjustmentReason.CONDEMNATION) return BirdStockMovementType.CONDEMNATION;
        return isIncrease ? BirdStockMovementType.ADJUSTMENT_IN : BirdStockMovementType.ADJUSTMENT_OUT;
    }

    private Employees resolveEmployeeSilently(HttpServletRequest request) {
        try {
            return currentUserResolver.resolveCurrentEmployee(request);
        } catch (Exception ignored) {
            return null;
        }
    }

    private String generateReceiptNumber() {
        String prefix = "BSR-" + Year.now().getValue() + "-";
        return nextSequence(prefix, receiptRepository.findTopReceiptNumbersByPrefix(prefix));
    }

    private String generateReleaseNumber() {
        String prefix = "BSD-" + Year.now().getValue() + "-";
        return nextSequence(prefix, releaseRepository.findTopReleaseNumbersByPrefix(prefix));
    }

    private String generateTransferNumber() {
        String prefix = "BST-" + Year.now().getValue() + "-";
        return nextSequence(prefix, transferRepository.findTopTransferNumbersByPrefix(prefix));
    }

    private String generateCountNumber() {
        String prefix = "BSC-" + Year.now().getValue() + "-";
        return nextSequence(prefix, countRepository.findTopCountNumbersByPrefix(prefix));
    }

    private String generateAdjustmentNumber() {
        String prefix = "BSA-" + Year.now().getValue() + "-";
        return nextSequence(prefix, adjustmentRepository.findTopAdjustmentNumbersByPrefix(prefix));
    }

    private String generateMovementNumber() {
        String prefix = "BSM-" + Year.now().getValue() + "-";
        List<String> tops = movementRepository.findTopMovementNumbersByPrefix(prefix);
        long next = 1;
        if (tops != null && !tops.isEmpty()) {
            try {
                next = Long.parseLong(tops.get(0).substring(prefix.length())) + 1;
            } catch (Exception ignored) {
            }
        }
        long candidate = Math.max(next, MOVEMENT_SEQ_FALLBACK.getAndIncrement());
        MOVEMENT_SEQ_FALLBACK.set(candidate + 1);
        return prefix + String.format("%06d", candidate);
    }

    private String nextSequence(String prefix, List<String> topNumbers) {
        int next = 1;
        if (topNumbers != null && !topNumbers.isEmpty()) {
            try {
                next = Integer.parseInt(topNumbers.get(0).substring(prefix.length())) + 1;
            } catch (Exception ignored) {
            }
        }
        return prefix + String.format("%04d", next);
    }

    private int safeInt(Integer v) { return v != null ? v : 0; }
    private BigDecimal safeDec(BigDecimal v) { return v != null ? v : BigDecimal.ZERO; }
    private String formatEmployeeName(Employees e) {
        if (e == null) return null;
        return ((e.getFirstName() != null ? e.getFirstName() : "") + " " + (e.getLastName() != null ? e.getLastName() : "")).trim();
    }

    // --- Public Mappers (also reused by BirdStockCustodyReportService) ---

    public BirdStockProductDto toProductDto(BirdStockProduct p) {
        BirdStockProductDto dto = new BirdStockProductDto();
        dto.setId(p.getId());
        dto.setProductCode(p.getProductCode());
        dto.setProductName(p.getProductName());
        dto.setStockCategory(p.getStockCategory());
        dto.setClassification(p.getClassification());
        dto.setUnitOfMeasure(p.getUnitOfMeasure());
        dto.setTrackHeads(p.getTrackHeads());
        dto.setTrackWeight(p.getTrackWeight());
        dto.setDescription(p.getDescription());
        dto.setIsActive(p.getIsActive());
        dto.setCreatedAt(p.getCreatedAt());
        dto.setUpdatedAt(p.getUpdatedAt());
        return dto;
    }

    public BirdStockLocationDto toLocationDto(BirdStockLocation l) {
        BirdStockLocationDto dto = new BirdStockLocationDto();
        dto.setId(l.getId());
        dto.setLocationCode(l.getLocationCode());
        dto.setLocationName(l.getLocationName());
        dto.setLocationType(l.getLocationType());
        dto.setTemperatureZone(l.getTemperatureZone());
        dto.setCapacityHeads(l.getCapacityHeads());
        dto.setCapacityWeightKg(l.getCapacityWeightKg());
        dto.setDescription(l.getDescription());
        dto.setIsActive(l.getIsActive());
        dto.setCreatedAt(l.getCreatedAt());
        dto.setUpdatedAt(l.getUpdatedAt());
        return dto;
    }

    public BirdStockBalanceResponse toBalanceResponse(BirdStockBalance b) {
        BirdStockBalanceResponse r = new BirdStockBalanceResponse();
        r.setId(b.getId());
        if (b.getProduct() != null) {
            r.setProductId(b.getProduct().getId());
            r.setProductCode(b.getProduct().getProductCode());
            r.setProductName(b.getProduct().getProductName());
            r.setStockCategory(b.getProduct().getStockCategory());
            r.setClassification(b.getProduct().getClassification());
        }
        if (b.getLocation() != null) {
            r.setLocationId(b.getLocation().getId());
            r.setLocationCode(b.getLocation().getLocationCode());
            r.setLocationName(b.getLocation().getLocationName());
            r.setLocationType(b.getLocation().getLocationType());
            r.setTemperatureZone(b.getLocation().getTemperatureZone());
        }
        int heads = safeInt(b.getHeadsOnHand());
        BigDecimal wt = safeDec(b.getWeightKgOnHand());
        r.setHeadsOnHand(heads);
        r.setWeightKgOnHand(wt);
        r.setAverageWeightPerHeadKg(heads > 0 ? wt.divide(BigDecimal.valueOf(heads), 3, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        r.setLastMovementAt(b.getLastMovementAt());
        return r;
    }

    public BirdStockMovementResponse toMovementResponse(BirdStockMovement m) {
        BirdStockMovementResponse r = new BirdStockMovementResponse();
        r.setId(m.getId());
        r.setMovementNumber(m.getMovementNumber());
        if (m.getProduct() != null) {
            r.setProductId(m.getProduct().getId());
            r.setProductCode(m.getProduct().getProductCode());
            r.setProductName(m.getProduct().getProductName());
            r.setStockCategory(m.getProduct().getStockCategory());
        }
        if (m.getLocation() != null) {
            r.setLocationId(m.getLocation().getId());
            r.setLocationCode(m.getLocation().getLocationCode());
            r.setLocationName(m.getLocation().getLocationName());
        }
        r.setMovementType(m.getMovementType());
        r.setDirection(m.getDirection());
        r.setHeadsDelta(m.getHeadsDelta());
        r.setWeightKgDelta(m.getWeightKgDelta());
        r.setBalanceHeadsAfter(m.getBalanceHeadsAfter());
        r.setBalanceWeightKgAfter(m.getBalanceWeightKgAfter());
        r.setReferenceType(m.getReferenceType());
        r.setReferenceId(m.getReferenceId());
        r.setReferenceNumber(m.getReferenceNumber());
        if (m.getProductionOrder() != null) {
            r.setProductionOrderId(m.getProductionOrder().getId());
            r.setProductionOrderNumber(m.getProductionOrder().getOrderNumber());
        }
        if (m.getPerformedBy() != null) {
            r.setPerformedById(m.getPerformedBy().getId());
            r.setPerformedByName(formatEmployeeName(m.getPerformedBy()));
        }
        r.setMovementDate(m.getMovementDate());
        r.setRemarks(m.getRemarks());
        return r;
    }

    public BirdStockReceiptResponse toReceiptResponse(BirdStockReceipt rec) {
        BirdStockReceiptResponse r = new BirdStockReceiptResponse();
        r.setId(rec.getId());
        r.setReceiptNumber(rec.getReceiptNumber());
        r.setReceiptType(rec.getReceiptType());
        r.setStatus(rec.getStatus());
        r.setReceiptDate(rec.getReceiptDate());
        if (rec.getProductionOrder() != null) {
            r.setProductionOrderId(rec.getProductionOrder().getId());
            r.setProductionOrderNumber(rec.getProductionOrder().getOrderNumber());
        }
        if (rec.getDestinationLocation() != null) {
            r.setDestinationLocationId(rec.getDestinationLocation().getId());
            r.setDestinationLocationCode(rec.getDestinationLocation().getLocationCode());
            r.setDestinationLocationName(rec.getDestinationLocation().getLocationName());
        }
        r.setSupplierName(rec.getSupplierName());
        r.setTruckPlateNumber(rec.getTruckPlateNumber());
        r.setDeliveryReference(rec.getDeliveryReference());
        if (rec.getInitiatedBy() != null) {
            r.setInitiatedById(rec.getInitiatedBy().getId());
            r.setInitiatedByName(formatEmployeeName(rec.getInitiatedBy()));
        }
        r.setInitiatedAt(rec.getInitiatedAt());
        if (rec.getConfirmedBy() != null) {
            r.setConfirmedById(rec.getConfirmedBy().getId());
            r.setConfirmedByName(formatEmployeeName(rec.getConfirmedBy()));
        }
        r.setConfirmedAt(rec.getConfirmedAt());
        r.setHasDiscrepancy(rec.getHasDiscrepancy());
        r.setDiscrepancySummary(rec.getDiscrepancySummary());
        r.setRemarks(rec.getRemarks());

        int expH = 0, recH = 0, varH = 0;
        BigDecimal expW = BigDecimal.ZERO, recW = BigDecimal.ZERO, varW = BigDecimal.ZERO;
        List<BirdStockReceiptResponse.DetailResponse> dets = new ArrayList<>();
        if (rec.getDetails() != null) {
            for (BirdStockReceiptDetail d : rec.getDetails()) {
                BirdStockReceiptResponse.DetailResponse dr = new BirdStockReceiptResponse.DetailResponse();
                dr.setId(d.getId());
                if (d.getProduct() != null) {
                    dr.setProductId(d.getProduct().getId());
                    dr.setProductCode(d.getProduct().getProductCode());
                    dr.setProductName(d.getProduct().getProductName());
                    dr.setStockCategory(d.getProduct().getStockCategory());
                }
                if (d.getLocation() != null) {
                    dr.setLocationId(d.getLocation().getId());
                    dr.setLocationName(d.getLocation().getLocationName());
                }
                dr.setExpectedHeads(safeInt(d.getExpectedHeads()));
                dr.setExpectedWeightKg(safeDec(d.getExpectedWeightKg()));
                dr.setReceivedHeads(safeInt(d.getReceivedHeads()));
                dr.setReceivedWeightKg(safeDec(d.getReceivedWeightKg()));
                dr.setVarianceHeads(safeInt(d.getVarianceHeads()));
                dr.setVarianceWeightKg(safeDec(d.getVarianceWeightKg()));
                dr.setRemarks(d.getRemarks());
                dets.add(dr);

                expH += dr.getExpectedHeads();
                expW = expW.add(dr.getExpectedWeightKg());
                recH += dr.getReceivedHeads();
                recW = recW.add(dr.getReceivedWeightKg());
                varH += dr.getVarianceHeads();
                varW = varW.add(dr.getVarianceWeightKg());
            }
        }
        r.setTotalExpectedHeads(expH);
        r.setTotalExpectedWeightKg(expW);
        r.setTotalReceivedHeads(recH);
        r.setTotalReceivedWeightKg(recW);
        r.setTotalVarianceHeads(varH);
        r.setTotalVarianceWeightKg(varW);
        r.setDetails(dets);
        return r;
    }

    public BirdStockReleaseResponse toReleaseResponse(BirdStockRelease rel) {
        BirdStockReleaseResponse r = new BirdStockReleaseResponse();
        r.setId(rel.getId());
        r.setReleaseNumber(rel.getReleaseNumber());
        r.setReleaseType(rel.getReleaseType());
        r.setStatus(rel.getStatus());
        r.setReleaseDate(rel.getReleaseDate());
        if (rel.getSourceLocation() != null) {
            r.setSourceLocationId(rel.getSourceLocation().getId());
            r.setSourceLocationCode(rel.getSourceLocation().getLocationCode());
            r.setSourceLocationName(rel.getSourceLocation().getLocationName());
        }
        if (rel.getProductionOrder() != null) {
            r.setProductionOrderId(rel.getProductionOrder().getId());
            r.setProductionOrderNumber(rel.getProductionOrder().getOrderNumber());
        }
        r.setRecipientName(rel.getRecipientName());
        r.setDestination(rel.getDestination());
        r.setTruckPlateNumber(rel.getTruckPlateNumber());
        r.setDispatchReference(rel.getDispatchReference());
        r.setAuthorizedBy(rel.getAuthorizedBy());
        if (rel.getReleasedBy() != null) {
            r.setReleasedById(rel.getReleasedBy().getId());
            r.setReleasedByName(formatEmployeeName(rel.getReleasedBy()));
        }
        r.setReleasedAt(rel.getReleasedAt());
        r.setRemarks(rel.getRemarks());

        int totalH = 0;
        BigDecimal totalW = BigDecimal.ZERO;
        List<BirdStockReleaseResponse.DetailResponse> dets = new ArrayList<>();
        if (rel.getDetails() != null) {
            for (BirdStockReleaseDetail d : rel.getDetails()) {
                BirdStockReleaseResponse.DetailResponse dr = new BirdStockReleaseResponse.DetailResponse();
                dr.setId(d.getId());
                if (d.getProduct() != null) {
                    dr.setProductId(d.getProduct().getId());
                    dr.setProductCode(d.getProduct().getProductCode());
                    dr.setProductName(d.getProduct().getProductName());
                    dr.setStockCategory(d.getProduct().getStockCategory());
                }
                if (d.getLocation() != null) {
                    dr.setLocationId(d.getLocation().getId());
                    dr.setLocationName(d.getLocation().getLocationName());
                }
                dr.setHeadsReleased(safeInt(d.getHeadsReleased()));
                dr.setWeightKgReleased(safeDec(d.getWeightKgReleased()));
                dr.setRemarks(d.getRemarks());
                dets.add(dr);
                totalH += dr.getHeadsReleased();
                totalW = totalW.add(dr.getWeightKgReleased());
            }
        }
        r.setTotalHeadsReleased(totalH);
        r.setTotalWeightKgReleased(totalW);
        r.setDetails(dets);
        return r;
    }

    public BirdStockTransferResponse toTransferResponse(BirdStockTransfer t) {
        BirdStockTransferResponse r = new BirdStockTransferResponse();
        r.setId(t.getId());
        r.setTransferNumber(t.getTransferNumber());
        if (t.getProduct() != null) {
            r.setProductId(t.getProduct().getId());
            r.setProductCode(t.getProduct().getProductCode());
            r.setProductName(t.getProduct().getProductName());
            r.setStockCategory(t.getProduct().getStockCategory());
        }
        if (t.getFromLocation() != null) {
            r.setFromLocationId(t.getFromLocation().getId());
            r.setFromLocationName(t.getFromLocation().getLocationName());
        }
        if (t.getToLocation() != null) {
            r.setToLocationId(t.getToLocation().getId());
            r.setToLocationName(t.getToLocation().getLocationName());
        }
        r.setHeadsTransferred(t.getHeadsTransferred());
        r.setWeightKgTransferred(t.getWeightKgTransferred());
        r.setStatus(t.getStatus());
        if (t.getTransferredBy() != null) {
            r.setTransferredById(t.getTransferredBy().getId());
            r.setTransferredByName(formatEmployeeName(t.getTransferredBy()));
        }
        r.setTransferredAt(t.getTransferredAt());
        r.setRemarks(t.getRemarks());
        return r;
    }

    public BirdStockCountResponse toCountResponse(BirdStockCount c, int generatedAdjustments) {
        BirdStockCountResponse r = new BirdStockCountResponse();
        r.setId(c.getId());
        r.setCountNumber(c.getCountNumber());
        r.setCountDate(c.getCountDate());
        r.setStockCategory(c.getStockCategory());
        if (c.getLocation() != null) {
            r.setLocationId(c.getLocation().getId());
            r.setLocationName(c.getLocation().getLocationName());
        }
        r.setStatus(c.getStatus());
        if (c.getCountedBy() != null) {
            r.setCountedById(c.getCountedBy().getId());
            r.setCountedByName(formatEmployeeName(c.getCountedBy()));
        }
        r.setFinalizedAt(c.getFinalizedAt());
        r.setHasDiscrepancy(c.getHasDiscrepancy());
        r.setTotalVarianceHeads(c.getTotalVarianceHeads());
        r.setTotalVarianceWeightKg(c.getTotalVarianceWeightKg());
        r.setRemarks(c.getRemarks());
        r.setGeneratedAdjustmentsCount(generatedAdjustments);

        List<BirdStockCountResponse.DetailResponse> dets = new ArrayList<>();
        if (c.getDetails() != null) {
            for (BirdStockCountDetail d : c.getDetails()) {
                BirdStockCountResponse.DetailResponse dr = new BirdStockCountResponse.DetailResponse();
                dr.setId(d.getId());
                if (d.getProduct() != null) {
                    dr.setProductId(d.getProduct().getId());
                    dr.setProductCode(d.getProduct().getProductCode());
                    dr.setProductName(d.getProduct().getProductName());
                    dr.setStockCategory(d.getProduct().getStockCategory());
                }
                if (d.getLocation() != null) {
                    dr.setLocationId(d.getLocation().getId());
                    dr.setLocationName(d.getLocation().getLocationName());
                }
                dr.setSystemHeads(d.getSystemHeads());
                dr.setSystemWeightKg(d.getSystemWeightKg());
                dr.setCountedHeads(d.getCountedHeads());
                dr.setCountedWeightKg(d.getCountedWeightKg());
                dr.setVarianceHeads(d.getVarianceHeads());
                dr.setVarianceWeightKg(d.getVarianceWeightKg());
                dr.setRemarks(d.getRemarks());
                dets.add(dr);
            }
        }
        r.setDetails(dets);
        return r;
    }

    public BirdStockAdjustmentResponse toAdjustmentResponse(BirdStockAdjustment a) {
        BirdStockAdjustmentResponse r = new BirdStockAdjustmentResponse();
        r.setId(a.getId());
        r.setAdjustmentNumber(a.getAdjustmentNumber());
        if (a.getProduct() != null) {
            r.setProductId(a.getProduct().getId());
            r.setProductCode(a.getProduct().getProductCode());
            r.setProductName(a.getProduct().getProductName());
            r.setStockCategory(a.getProduct().getStockCategory());
        }
        if (a.getLocation() != null) {
            r.setLocationId(a.getLocation().getId());
            r.setLocationName(a.getLocation().getLocationName());
        }
        r.setAdjustmentReason(a.getAdjustmentReason());
        r.setHeadsAdjustment(a.getHeadsAdjustment());
        r.setWeightKgAdjustment(a.getWeightKgAdjustment());
        r.setStatus(a.getStatus());
        if (a.getReferenceCount() != null) {
            r.setReferenceCountId(a.getReferenceCount().getId());
            r.setReferenceCountNumber(a.getReferenceCount().getCountNumber());
        }
        if (a.getRequestedBy() != null) {
            r.setRequestedById(a.getRequestedBy().getId());
            r.setRequestedByName(formatEmployeeName(a.getRequestedBy()));
        }
        r.setRequestedAt(a.getRequestedAt());
        if (a.getApprovedBy() != null) {
            r.setApprovedById(a.getApprovedBy().getId());
            r.setApprovedByName(formatEmployeeName(a.getApprovedBy()));
        }
        r.setApprovedAt(a.getApprovedAt());
        r.setApprovalComments(a.getApprovalComments());
        r.setReasonDetails(a.getReasonDetails());
        return r;
    }

    private void validateDressedHeadsExcludeDoaAndDaa(UUID productionOrderId, int dressedOrProcessedHeads, boolean throwIllegalState) {
        if (productionOrderId == null || dressedOrProcessedHeads <= 0 || liveChickenReceiptRepository == null) {
            return;
        }
        List<LiveChickenReceipt> receipts = liveChickenReceiptRepository.findByProductionOrderId(productionOrderId);
        if (receipts == null || receipts.isEmpty()) {
            return;
        }

        int totalDelivered = 0;
        int totalDoa = 0;
        int totalDaa = 0;
        int totalAvailable = 0;
        for (LiveChickenReceipt r : receipts) {
            int delivered = safeInt(r.getDeliveredHeads());
            int doa = safeInt(r.getActualDoa());
            int daa = safeInt(r.getActualDaa());
            int computedAvailable = Math.max(0, delivered - doa - daa);
            int available = r.getAvailableHeads() != null
                    ? Math.min(r.getAvailableHeads(), computedAvailable)
                    : computedAvailable;
            totalDelivered += delivered;
            totalDoa += doa;
            totalDaa += daa;
            totalAvailable += available;
        }

        if (dressedOrProcessedHeads > totalAvailable) {
            String msg = "Dressed/processed heads (" + dressedOrProcessedHeads +
                    ") cannot exceed available live birds for processing (" + totalAvailable +
                    " out of " + totalDelivered + " delivered). DOA (" + totalDoa +
                    ") and DAA (" + totalDaa + ") birds must not be processed or dressed.";
            if (throwIllegalState) {
                throw new IllegalStateException(msg);
            }
            throw new IllegalArgumentException(msg);
        }
    }
}
