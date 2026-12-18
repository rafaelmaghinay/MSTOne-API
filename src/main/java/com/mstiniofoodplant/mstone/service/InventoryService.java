package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.PagedResponse;
import com.mstiniofoodplant.mstone.dto.inventory.InventoryBalanceResponse;
import com.mstiniofoodplant.mstone.dto.inventory.InventoryMovementResponse;
import com.mstiniofoodplant.mstone.dto.inventory.ItemAssetCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.ItemAssetResponse;
import com.mstiniofoodplant.mstone.dto.inventory.ItemAssetUpdateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.ItemCategoryRequest;
import com.mstiniofoodplant.mstone.dto.inventory.ItemCategoryResponse;
import com.mstiniofoodplant.mstone.dto.inventory.ItemCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.ItemResponse;
import com.mstiniofoodplant.mstone.dto.inventory.ItemUpdateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.OpeningStockRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StorageLocationRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StorageLocationResponse;
import com.mstiniofoodplant.mstone.dto.inventory.UnitOfMeasureRequest;
import com.mstiniofoodplant.mstone.dto.inventory.UnitOfMeasureResponse;
import com.mstiniofoodplant.mstone.dto.inventory.WarehouseRequest;
import com.mstiniofoodplant.mstone.dto.inventory.WarehouseResponse;
import com.mstiniofoodplant.mstone.enums.AssetStatus;
import com.mstiniofoodplant.mstone.enums.InventoryMovementType;
import com.mstiniofoodplant.mstone.enums.TrackingType;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.InventoryBalance;
import com.mstiniofoodplant.mstone.model.InventoryMovement;
import com.mstiniofoodplant.mstone.model.Item;
import com.mstiniofoodplant.mstone.model.ItemAsset;
import com.mstiniofoodplant.mstone.model.ItemCategory;
import com.mstiniofoodplant.mstone.model.StorageLocation;
import com.mstiniofoodplant.mstone.model.UnitOfMeasure;
import com.mstiniofoodplant.mstone.model.Warehouse;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.InventoryBalanceRepository;
import com.mstiniofoodplant.mstone.repository.InventoryMovementRepository;
import com.mstiniofoodplant.mstone.dto.inventory.StockReceiptAssetRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockReceiptCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockReceiptItemRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockReceiptResponse;
import com.mstiniofoodplant.mstone.dto.inventory.StockReceiptUpdateRequest;
import com.mstiniofoodplant.mstone.enums.StockReceiptStatus;
import com.mstiniofoodplant.mstone.model.StockReceipt;
import com.mstiniofoodplant.mstone.model.StockReceiptAsset;
import com.mstiniofoodplant.mstone.model.StockReceiptItem;
import com.mstiniofoodplant.mstone.repository.EmployeesRepository;
import com.mstiniofoodplant.mstone.repository.InventoryBalanceRepository;
import com.mstiniofoodplant.mstone.repository.InventoryMovementRepository;
import com.mstiniofoodplant.mstone.repository.ItemAssetRepository;
import com.mstiniofoodplant.mstone.repository.ItemCategoryRepository;
import com.mstiniofoodplant.mstone.repository.ItemRepository;
import com.mstiniofoodplant.mstone.repository.StockReceiptAssetRepository;
import com.mstiniofoodplant.mstone.repository.StockReceiptItemRepository;
import com.mstiniofoodplant.mstone.repository.StockReceiptRepository;
import com.mstiniofoodplant.mstone.repository.StorageLocationRepository;
import com.mstiniofoodplant.mstone.repository.UnitOfMeasureRepository;
import com.mstiniofoodplant.mstone.repository.WarehouseRepository;
import com.mstiniofoodplant.mstone.dto.inventory.InventoryAdjustmentCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.InventoryAdjustmentItemRequest;
import com.mstiniofoodplant.mstone.dto.inventory.InventoryAdjustmentItemResponse;
import com.mstiniofoodplant.mstone.dto.inventory.InventoryAdjustmentResponse;
import com.mstiniofoodplant.mstone.dto.inventory.InventoryAdjustmentUpdateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockIssuanceCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockIssuanceItemRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockIssuanceItemResponse;
import com.mstiniofoodplant.mstone.dto.inventory.StockIssuanceLookupsResponse;
import com.mstiniofoodplant.mstone.dto.inventory.StockIssuanceResponse;
import com.mstiniofoodplant.mstone.dto.inventory.StockIssuanceUpdateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockReturnCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockReturnItemRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockReturnItemResponse;
import com.mstiniofoodplant.mstone.dto.inventory.StockReturnResponse;
import com.mstiniofoodplant.mstone.dto.inventory.StockTransferCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockTransferItemRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockTransferItemResponse;
import com.mstiniofoodplant.mstone.dto.inventory.StockTransferResponse;
import com.mstiniofoodplant.mstone.dto.inventory.StockTransferUpdateRequest;
import com.mstiniofoodplant.mstone.enums.AdjustmentReason;
import com.mstiniofoodplant.mstone.enums.AdjustmentStatus;
import com.mstiniofoodplant.mstone.enums.AssetCondition;
import com.mstiniofoodplant.mstone.enums.StockIssuanceStatus;
import com.mstiniofoodplant.mstone.enums.StockTransferStatus;
import com.mstiniofoodplant.mstone.model.Department;
import com.mstiniofoodplant.mstone.model.InventoryAdjustment;
import com.mstiniofoodplant.mstone.model.InventoryAdjustmentItem;
import com.mstiniofoodplant.mstone.model.StockIssuance;
import com.mstiniofoodplant.mstone.model.StockIssuanceItem;
import com.mstiniofoodplant.mstone.model.StockReturn;
import com.mstiniofoodplant.mstone.model.StockReturnItem;
import com.mstiniofoodplant.mstone.model.StockTransfer;
import com.mstiniofoodplant.mstone.model.StockTransferItem;
import com.mstiniofoodplant.mstone.repository.DepartmentRepository;
import com.mstiniofoodplant.mstone.repository.InventoryAdjustmentItemRepository;
import com.mstiniofoodplant.mstone.repository.InventoryAdjustmentRepository;
import com.mstiniofoodplant.mstone.repository.StockIssuanceItemRepository;
import com.mstiniofoodplant.mstone.repository.StockIssuanceRepository;
import com.mstiniofoodplant.mstone.repository.StockReturnItemRepository;
import com.mstiniofoodplant.mstone.repository.StockReturnRepository;
import com.mstiniofoodplant.mstone.repository.StockTransferItemRepository;
import com.mstiniofoodplant.mstone.repository.StockTransferRepository;
import com.mstiniofoodplant.mstone.dto.inventory.AssetAccountabilityReportResponse;
import com.mstiniofoodplant.mstone.dto.inventory.InventoryDashboardResponse;
import com.mstiniofoodplant.mstone.dto.inventory.InventoryValuationResponse;
import com.mstiniofoodplant.mstone.dto.inventory.LowStockAlertItemResponse;
import com.mstiniofoodplant.mstone.dto.inventory.MonthlyTrendResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class InventoryService {

    private final ItemCategoryRepository itemCategoryRepository;
    private final UnitOfMeasureRepository unitOfMeasureRepository;
    private final WarehouseRepository warehouseRepository;
    private final StorageLocationRepository storageLocationRepository;
    private final ItemRepository itemRepository;
    private final ItemAssetRepository itemAssetRepository;
    private final InventoryBalanceRepository inventoryBalanceRepository;
    private final InventoryMovementRepository inventoryMovementRepository;
    private final EmployeesRepository employeesRepository;
    private final StockReceiptRepository stockReceiptRepository;
    private final StockReceiptItemRepository stockReceiptItemRepository;
    private final StockReceiptAssetRepository stockReceiptAssetRepository;
    private final StockIssuanceRepository stockIssuanceRepository;
    private final StockIssuanceItemRepository stockIssuanceItemRepository;
    private final StockReturnRepository stockReturnRepository;
    private final StockReturnItemRepository stockReturnItemRepository;
    private final DepartmentRepository departmentRepository;
    private final StockTransferRepository stockTransferRepository;
    private final StockTransferItemRepository stockTransferItemRepository;
    private final InventoryAdjustmentRepository inventoryAdjustmentRepository;
    private final InventoryAdjustmentItemRepository inventoryAdjustmentItemRepository;
    private NotificationService notificationService;

    public InventoryService(
            ItemCategoryRepository itemCategoryRepository,
            UnitOfMeasureRepository unitOfMeasureRepository,
            WarehouseRepository warehouseRepository,
            StorageLocationRepository storageLocationRepository,
            ItemRepository itemRepository,
            ItemAssetRepository itemAssetRepository,
            InventoryBalanceRepository inventoryBalanceRepository,
            InventoryMovementRepository inventoryMovementRepository,
            EmployeesRepository employeesRepository,
            StockReceiptRepository stockReceiptRepository,
            StockReceiptItemRepository stockReceiptItemRepository,
            StockReceiptAssetRepository stockReceiptAssetRepository,
            StockIssuanceRepository stockIssuanceRepository,
            StockIssuanceItemRepository stockIssuanceItemRepository,
            StockReturnRepository stockReturnRepository,
            StockReturnItemRepository stockReturnItemRepository,
            DepartmentRepository departmentRepository,
            StockTransferRepository stockTransferRepository,
            StockTransferItemRepository stockTransferItemRepository,
            InventoryAdjustmentRepository inventoryAdjustmentRepository,
            InventoryAdjustmentItemRepository inventoryAdjustmentItemRepository) {
        this.itemCategoryRepository = itemCategoryRepository;
        this.unitOfMeasureRepository = unitOfMeasureRepository;
        this.warehouseRepository = warehouseRepository;
        this.storageLocationRepository = storageLocationRepository;
        this.itemRepository = itemRepository;
        this.itemAssetRepository = itemAssetRepository;
        this.inventoryBalanceRepository = inventoryBalanceRepository;
        this.inventoryMovementRepository = inventoryMovementRepository;
        this.employeesRepository = employeesRepository;
        this.stockReceiptRepository = stockReceiptRepository;
        this.stockReceiptItemRepository = stockReceiptItemRepository;
        this.stockReceiptAssetRepository = stockReceiptAssetRepository;
        this.stockIssuanceRepository = stockIssuanceRepository;
        this.stockIssuanceItemRepository = stockIssuanceItemRepository;
        this.stockReturnRepository = stockReturnRepository;
        this.stockReturnItemRepository = stockReturnItemRepository;
        this.departmentRepository = departmentRepository;
        this.stockTransferRepository = stockTransferRepository;
        this.stockTransferItemRepository = stockTransferItemRepository;
        this.inventoryAdjustmentRepository = inventoryAdjustmentRepository;
        this.inventoryAdjustmentItemRepository = inventoryAdjustmentItemRepository;
    }

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    public void setNotificationService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    private void checkAndNotifyLowStock(Item item) {
        if (notificationService == null || item == null) return;
        BigDecimal minStock = item.getMinimumStock();
        if (minStock == null || minStock.compareTo(BigDecimal.ZERO) <= 0) return;
        try {
            BigDecimal totalOnHand = inventoryBalanceRepository.getTotalOnHandByItemId(item.getId());
            if (totalOnHand == null) totalOnHand = BigDecimal.ZERO;
            if (totalOnHand.compareTo(minStock) <= 0) {
                boolean outOfStock = totalOnHand.compareTo(BigDecimal.ZERO) <= 0;
                String title = outOfStock
                        ? "Out of Stock Alert: " + item.getItemName()
                        : "Low Stock Alert: " + item.getItemName();
                String msg = "Item " + item.getItemCode() + " (" + item.getItemName() + ") is at " + totalOnHand
                        + " (Minimum reorder level: " + minStock + "). Please initiate replenishment.";
                String priority = outOfStock ? "URGENT" : "HIGH";
                notificationService.sendRoleNotification("INVENTORY", title, msg, "STOCK_ALERT", priority,
                        "/inventory/items", item.getId() != null ? item.getId().toString() : null, "INVENTORY_ITEM");
                notificationService.sendRoleNotification("COO", title, msg, "STOCK_ALERT", priority,
                        "/inventory/items", item.getId() != null ? item.getId().toString() : null, "INVENTORY_ITEM");
            }
        } catch (Exception ignored) {
        }
    }

    // =========================================================================
    // 1. ITEM CATEGORIES
    // =========================================================================

    @Transactional(readOnly = true)
    public List<ItemCategoryResponse> getAllCategories(Boolean activeOnly) {
        List<ItemCategory> list = (activeOnly != null && activeOnly)
                ? itemCategoryRepository.findAllByIsActiveOrderByCategoryNameAsc(true)
                : itemCategoryRepository.findAllByOrderByCategoryNameAsc();
        return list.stream().map(ItemCategoryResponse::fromEntity).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ItemCategoryResponse getCategoryById(UUID id) {
        ItemCategory category = itemCategoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item category not found with id: " + id));
        return ItemCategoryResponse.fromEntity(category);
    }

    @Transactional
    public ItemCategoryResponse createCategory(ItemCategoryRequest request) {
        String code = request.getCategoryCode().trim().toUpperCase();
        if (itemCategoryRepository.existsByCategoryCodeIgnoreCase(code)) {
            throw new IllegalArgumentException("Item category code already exists: " + code);
        }
        ItemCategory category = new ItemCategory(code, request.getCategoryName().trim(), request.getDescription());
        if (request.getIsActive() != null) {
            category.setIsActive(request.getIsActive());
        }
        return ItemCategoryResponse.fromEntity(itemCategoryRepository.save(category));
    }

    @Transactional
    public ItemCategoryResponse updateCategory(UUID id, ItemCategoryRequest request) {
        ItemCategory category = itemCategoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item category not found with id: " + id));

        String newCode = request.getCategoryCode().trim().toUpperCase();
        if (!category.getCategoryCode().equalsIgnoreCase(newCode) && itemCategoryRepository.existsByCategoryCodeIgnoreCase(newCode)) {
            throw new IllegalArgumentException("Item category code already exists: " + newCode);
        }
        category.setCategoryCode(newCode);
        category.setCategoryName(request.getCategoryName().trim());
        category.setDescription(request.getDescription());
        if (request.getIsActive() != null) {
            category.setIsActive(request.getIsActive());
        }
        return ItemCategoryResponse.fromEntity(itemCategoryRepository.save(category));
    }

    @Transactional
    public void deleteCategory(UUID id) {
        ItemCategory category = itemCategoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item category not found with id: " + id));
        if (!itemRepository.findAllByCategoryId(id).isEmpty()) {
            throw new IllegalArgumentException("Cannot delete category because active items are assigned to it. Deactivate instead.");
        }
        itemCategoryRepository.delete(category);
    }

    // =========================================================================
    // 2. UNITS OF MEASURE
    // =========================================================================

    @Transactional(readOnly = true)
    public List<UnitOfMeasureResponse> getAllUnits(Boolean activeOnly) {
        List<UnitOfMeasure> list = (activeOnly != null && activeOnly)
                ? unitOfMeasureRepository.findAllByIsActiveOrderByUnitNameAsc(true)
                : unitOfMeasureRepository.findAllByOrderByUnitNameAsc();
        return list.stream().map(UnitOfMeasureResponse::fromEntity).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UnitOfMeasureResponse getUnitById(UUID id) {
        UnitOfMeasure unit = unitOfMeasureRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Unit of measure not found with id: " + id));
        return UnitOfMeasureResponse.fromEntity(unit);
    }

    @Transactional
    public UnitOfMeasureResponse createUnit(UnitOfMeasureRequest request) {
        String code = request.getUnitCode().trim().toUpperCase();
        if (unitOfMeasureRepository.existsByUnitCodeIgnoreCase(code)) {
            throw new IllegalArgumentException("Unit of measure code already exists: " + code);
        }
        UnitOfMeasure unit = new UnitOfMeasure(code, request.getUnitName().trim(), request.getDescription());
        if (request.getIsActive() != null) {
            unit.setIsActive(request.getIsActive());
        }
        return UnitOfMeasureResponse.fromEntity(unitOfMeasureRepository.save(unit));
    }

    @Transactional
    public UnitOfMeasureResponse updateUnit(UUID id, UnitOfMeasureRequest request) {
        UnitOfMeasure unit = unitOfMeasureRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Unit of measure not found with id: " + id));

        String newCode = request.getUnitCode().trim().toUpperCase();
        if (!unit.getUnitCode().equalsIgnoreCase(newCode) && unitOfMeasureRepository.existsByUnitCodeIgnoreCase(newCode)) {
            throw new IllegalArgumentException("Unit of measure code already exists: " + newCode);
        }
        unit.setUnitCode(newCode);
        unit.setUnitName(request.getUnitName().trim());
        unit.setDescription(request.getDescription());
        if (request.getIsActive() != null) {
            unit.setIsActive(request.getIsActive());
        }
        return UnitOfMeasureResponse.fromEntity(unitOfMeasureRepository.save(unit));
    }

    @Transactional
    public void deleteUnit(UUID id) {
        UnitOfMeasure unit = unitOfMeasureRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Unit of measure not found with id: " + id));
        unitOfMeasureRepository.delete(unit);
    }

    // =========================================================================
    // 3. WAREHOUSES & STORAGE LOCATIONS
    // =========================================================================

    @Transactional(readOnly = true)
    public List<WarehouseResponse> getAllWarehouses(Boolean activeOnly) {
        List<Warehouse> list = (activeOnly != null && activeOnly)
                ? warehouseRepository.findAllByIsActiveOrderByWarehouseNameAsc(true)
                : warehouseRepository.findAllByOrderByWarehouseNameAsc();
        return list.stream().map(WarehouseResponse::fromEntity).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public WarehouseResponse getWarehouseById(UUID id) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Warehouse not found with id: " + id));
        return WarehouseResponse.fromEntity(warehouse);
    }

    @Transactional
    public WarehouseResponse createWarehouse(WarehouseRequest request) {
        String code = request.getWarehouseCode().trim().toUpperCase();
        if (warehouseRepository.existsByWarehouseCodeIgnoreCase(code)) {
            throw new IllegalArgumentException("Warehouse code already exists: " + code);
        }
        Warehouse warehouse = new Warehouse(code, request.getWarehouseName().trim(), request.getDescription());
        if (request.getIsActive() != null) {
            warehouse.setIsActive(request.getIsActive());
        }
        return WarehouseResponse.fromEntity(warehouseRepository.save(warehouse));
    }

    @Transactional
    public WarehouseResponse updateWarehouse(UUID id, WarehouseRequest request) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Warehouse not found with id: " + id));

        String newCode = request.getWarehouseCode().trim().toUpperCase();
        if (!warehouse.getWarehouseCode().equalsIgnoreCase(newCode) && warehouseRepository.existsByWarehouseCodeIgnoreCase(newCode)) {
            throw new IllegalArgumentException("Warehouse code already exists: " + newCode);
        }
        warehouse.setWarehouseCode(newCode);
        warehouse.setWarehouseName(request.getWarehouseName().trim());
        warehouse.setDescription(request.getDescription());
        if (request.getIsActive() != null) {
            warehouse.setIsActive(request.getIsActive());
        }
        return WarehouseResponse.fromEntity(warehouseRepository.save(warehouse));
    }

    @Transactional
    public void deleteWarehouse(UUID id) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Warehouse not found with id: " + id));
        warehouseRepository.delete(warehouse);
    }

    @Transactional(readOnly = true)
    public List<StorageLocationResponse> getAllLocations(UUID warehouseId, Boolean activeOnly) {
        List<StorageLocation> list;
        if (warehouseId != null) {
            list = (activeOnly != null && activeOnly)
                    ? storageLocationRepository.findAllByWarehouseIdAndIsActive(warehouseId, true)
                    : storageLocationRepository.findAllByWarehouseId(warehouseId);
        } else {
            list = (activeOnly != null && activeOnly)
                    ? storageLocationRepository.findAllByIsActiveOrderByLocationNameAsc(true)
                    : storageLocationRepository.findAllByOrderByLocationNameAsc();
        }
        return list.stream().map(StorageLocationResponse::fromEntity).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public StorageLocationResponse getLocationById(UUID id) {
        StorageLocation location = storageLocationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Storage location not found with id: " + id));
        return StorageLocationResponse.fromEntity(location);
    }

    @Transactional
    public StorageLocationResponse createLocation(StorageLocationRequest request) {
        Warehouse warehouse = warehouseRepository.findById(request.getWarehouseId())
                .orElseThrow(() -> new IllegalArgumentException("Warehouse not found with id: " + request.getWarehouseId()));

        String code = request.getLocationCode().trim().toUpperCase();
        if (storageLocationRepository.existsByLocationCodeIgnoreCase(code)) {
            throw new IllegalArgumentException("Location code already exists: " + code);
        }
        StorageLocation location = new StorageLocation(warehouse, code, request.getLocationName().trim(), request.getDescription());
        if (request.getIsActive() != null) {
            location.setIsActive(request.getIsActive());
        }
        return StorageLocationResponse.fromEntity(storageLocationRepository.save(location));
    }

    @Transactional
    public StorageLocationResponse updateLocation(UUID id, StorageLocationRequest request) {
        StorageLocation location = storageLocationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Storage location not found with id: " + id));

        if (!location.getWarehouse().getId().equals(request.getWarehouseId())) {
            Warehouse newWarehouse = warehouseRepository.findById(request.getWarehouseId())
                    .orElseThrow(() -> new IllegalArgumentException("Warehouse not found with id: " + request.getWarehouseId()));
            location.setWarehouse(newWarehouse);
        }

        String newCode = request.getLocationCode().trim().toUpperCase();
        if (!location.getLocationCode().equalsIgnoreCase(newCode) && storageLocationRepository.existsByLocationCodeIgnoreCase(newCode)) {
            throw new IllegalArgumentException("Location code already exists: " + newCode);
        }
        location.setLocationCode(newCode);
        location.setLocationName(request.getLocationName().trim());
        location.setDescription(request.getDescription());
        if (request.getIsActive() != null) {
            location.setIsActive(request.getIsActive());
        }
        return StorageLocationResponse.fromEntity(storageLocationRepository.save(location));
    }

    @Transactional
    public void deleteLocation(UUID id) {
        StorageLocation location = storageLocationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Storage location not found with id: " + id));
        storageLocationRepository.delete(location);
    }

    // =========================================================================
    // 4. ITEM MASTERLIST
    // =========================================================================

    public static final int DEFAULT_PAGE_SIZE = 50;
    public static final int MAX_PAGE_SIZE = 100;

    @Transactional(readOnly = true)
    public PagedResponse<ItemResponse> searchItemsPaged(
            UUID categoryId,
            TrackingType trackingType,
            Boolean isActive,
            String search,
            Boolean lowStockOnly,
            Integer page,
            Integer size,
            String sortBy,
            String sortDir) {
        int safePage = (page == null || page < 0) ? 0 : page;
        int safeSize = (size == null || size <= 0) ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);

        String resolvedSortKey = normalizeItemSortKey(sortBy);
        String resolvedSortDir = ("desc".equalsIgnoreCase(sortDir)) ? "desc" : "asc";
        String trimmedSearch = (search != null && !search.trim().isEmpty()) ? search.trim() : null;

        Page<Item> itemsPage;
        if ("quantityAvailable".equals(resolvedSortKey)) {
            Pageable unsortedPageable = PageRequest.of(safePage, safeSize);
            itemsPage = itemRepository.searchItemsPagedByAvailableQuantity(
                    categoryId,
                    trackingType,
                    isActive,
                    trimmedSearch,
                    lowStockOnly,
                    "desc".equalsIgnoreCase(resolvedSortDir),
                    unsortedPageable);
        } else if ("quantityOnHand".equals(resolvedSortKey)) {
            Pageable unsortedPageable = PageRequest.of(safePage, safeSize);
            itemsPage = itemRepository.searchItemsPagedByOnHandQuantity(
                    categoryId,
                    trackingType,
                    isActive,
                    trimmedSearch,
                    lowStockOnly,
                    "desc".equalsIgnoreCase(resolvedSortDir),
                    unsortedPageable);
        } else if ("lastStockAddedAt".equals(resolvedSortKey)) {
            Pageable unsortedPageable = PageRequest.of(safePage, safeSize);
            itemsPage = itemRepository.searchItemsPagedByLastStockAdded(
                    categoryId,
                    trackingType,
                    isActive,
                    trimmedSearch,
                    lowStockOnly,
                    "desc".equalsIgnoreCase(resolvedSortDir),
                    unsortedPageable);
        } else {
            Sort sort = buildItemSort(resolvedSortKey, resolvedSortDir);
            Pageable pageable = PageRequest.of(safePage, safeSize, sort);
            itemsPage = itemRepository.searchItemsPaged(
                    categoryId,
                    trackingType,
                    isActive,
                    trimmedSearch,
                    lowStockOnly,
                    pageable);
        }

        List<Item> pageItems = itemsPage.getContent();
        Map<UUID, BigDecimal[]> totalsByItemId = loadBalanceTotalsBatch(pageItems);

        List<ItemResponse> content = pageItems.stream()
                .map(item -> {
                    BigDecimal[] totals = totalsByItemId.get(item.getId());
                    BigDecimal onHand = totals != null ? totals[0] : BigDecimal.ZERO;
                    BigDecimal reserved = totals != null ? totals[1] : BigDecimal.ZERO;
                    return ItemResponse.fromEntity(item, onHand, reserved);
                })
                .collect(Collectors.toList());

        return PagedResponse.fromPage(itemsPage, content, resolvedSortKey, resolvedSortDir);
    }

    private Map<UUID, BigDecimal[]> loadBalanceTotalsBatch(List<Item> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyMap();
        }
        List<UUID> itemIds = items.stream()
                .map(Item::getId)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());
        if (itemIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Object[]> rows = inventoryBalanceRepository.getTotalsByItemIds(itemIds);
        if (rows == null || rows.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<UUID, BigDecimal[]> totalsMap = new HashMap<>();
        for (Object[] row : rows) {
            if (row != null && row.length >= 3 && row[0] instanceof UUID id) {
                BigDecimal onHand = row[1] instanceof BigDecimal bd ? bd : BigDecimal.ZERO;
                BigDecimal reserved = row[2] instanceof BigDecimal bd ? bd : BigDecimal.ZERO;
                totalsMap.put(id, new BigDecimal[]{onHand, reserved});
            }
        }
        return totalsMap;
    }

    private String normalizeItemSortKey(String sortBy) {
        if (sortBy == null || sortBy.trim().isEmpty()) {
            return "itemCode";
        }
        return switch (sortBy.trim()) {
            case "itemCode", "itemName", "categoryName", "unitName", "trackingType",
                 "quantityOnHand", "quantityAvailable", "lastStockAddedAt",
                 "minimumStock", "reorderQuantity", "unitCost",
                 "isActive", "createdAt", "updatedAt" -> sortBy.trim();
            default -> "itemCode";
        };
    }

    private Sort buildItemSort(String sortKey, String sortDir) {
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        String entityProperty = switch (sortKey) {
            case "categoryName" -> "category.categoryName";
            case "unitName" -> "unit.unitName";
            default -> sortKey;
        };
        if ("itemCode".equals(entityProperty)) {
            return Sort.by(new Sort.Order(direction, "itemCode"));
        }
        return Sort.by(
                new Sort.Order(direction, entityProperty),
                new Sort.Order(Sort.Direction.ASC, "itemCode")
        );
    }

    @Transactional(readOnly = true)
    public List<ItemResponse> searchItems(
            UUID categoryId,
            TrackingType trackingType,
            Boolean isActive,
            String search,
            Boolean lowStockOnly) {
        List<Item> items = itemRepository.searchItems(
                categoryId,
                trackingType,
                isActive,
                (search != null && !search.trim().isEmpty()) ? search.trim() : null);

        return items.stream()
                .map(item -> {
                    BigDecimal onHand = inventoryBalanceRepository.getTotalOnHandByItemId(item.getId());
                    BigDecimal reserved = inventoryBalanceRepository.getTotalReservedByItemId(item.getId());
                    return ItemResponse.fromEntity(item, onHand, reserved);
                })
                .filter(res -> {
                    if (lowStockOnly != null && lowStockOnly) {
                        return Boolean.TRUE.equals(res.getIsLowStock());
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ItemResponse getItemById(UUID id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item not found with id: " + id));
        BigDecimal onHand = inventoryBalanceRepository.getTotalOnHandByItemId(item.getId());
        BigDecimal reserved = inventoryBalanceRepository.getTotalReservedByItemId(item.getId());
        return ItemResponse.fromEntity(item, onHand, reserved);
    }

    @Transactional
    public ItemResponse createItem(ItemCreateRequest request) {
        ItemCategory category = itemCategoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + request.getCategoryId()));
        UnitOfMeasure unit = unitOfMeasureRepository.findById(request.getUnitId())
                .orElseThrow(() -> new IllegalArgumentException("Unit of measure not found with id: " + request.getUnitId()));

        String itemCode;
        if (request.getItemCode() != null && !request.getItemCode().trim().isEmpty()) {
            itemCode = request.getItemCode().trim().toUpperCase();
        } else {
            String prefix = category.getCategoryCode().length() >= 3
                    ? category.getCategoryCode().substring(0, 3)
                    : category.getCategoryCode();
            itemCode = "ITM-" + prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }

        if (itemRepository.existsByItemCodeIgnoreCase(itemCode)) {
            throw new IllegalArgumentException("Item code already exists: " + itemCode);
        }

        Item item = new Item();
        item.setItemCode(itemCode);
        item.setItemName(request.getItemName().trim());
        item.setDescription(request.getDescription());
        item.setCategory(category);
        item.setUnit(unit);
        if (request.getTrackingType() != null) {
            item.setTrackingType(request.getTrackingType());
        }
        if (request.getMinimumStock() != null) {
            item.setMinimumStock(request.getMinimumStock());
        }
        if (request.getReorderQuantity() != null) {
            item.setReorderQuantity(request.getReorderQuantity());
        }
        if (request.getUnitCost() != null) {
            item.setUnitCost(request.getUnitCost());
        }
        if (request.getIsActive() != null) {
            item.setIsActive(request.getIsActive());
        }

        item = itemRepository.save(item);
        return ItemResponse.fromEntity(item, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    @Transactional
    public ItemResponse updateItem(UUID id, ItemUpdateRequest request) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item not found with id: " + id));

        ItemCategory category = itemCategoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + request.getCategoryId()));
        UnitOfMeasure unit = unitOfMeasureRepository.findById(request.getUnitId())
                .orElseThrow(() -> new IllegalArgumentException("Unit of measure not found with id: " + request.getUnitId()));

        item.setItemName(request.getItemName().trim());
        item.setDescription(request.getDescription());
        item.setCategory(category);
        item.setUnit(unit);
        if (request.getTrackingType() != null) {
            item.setTrackingType(request.getTrackingType());
        }
        if (request.getMinimumStock() != null) {
            item.setMinimumStock(request.getMinimumStock());
        }
        if (request.getReorderQuantity() != null) {
            item.setReorderQuantity(request.getReorderQuantity());
        }
        if (request.getUnitCost() != null) {
            item.setUnitCost(request.getUnitCost());
        }
        if (request.getIsActive() != null) {
            item.setIsActive(request.getIsActive());
        }

        item = itemRepository.save(item);
        BigDecimal onHand = inventoryBalanceRepository.getTotalOnHandByItemId(item.getId());
        BigDecimal reserved = inventoryBalanceRepository.getTotalReservedByItemId(item.getId());
        return ItemResponse.fromEntity(item, onHand, reserved);
    }

    @Transactional
    public void deleteItem(UUID id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item not found with id: " + id));
        item.setIsActive(false);
        itemRepository.save(item);
    }

    // =========================================================================
    // 5. ITEM ASSETS (INDIVIDUAL ASSETS & EQUIPMENT)
    // =========================================================================

    @Transactional(readOnly = true)
    public List<ItemAssetResponse> searchAssets(
            UUID itemId,
            AssetStatus status,
            UUID employeeId,
            UUID locationId,
            String search) {
        List<ItemAsset> list = itemAssetRepository.searchAssets(
                itemId,
                status,
                employeeId,
                locationId,
                (search != null && !search.trim().isEmpty()) ? search.trim() : null);
        return list.stream().map(ItemAssetResponse::fromEntity).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ItemAssetResponse getAssetById(UUID id) {
        ItemAsset asset = itemAssetRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item asset not found with id: " + id));
        return ItemAssetResponse.fromEntity(asset);
    }

    @Transactional
    public ItemAssetResponse createAsset(ItemAssetCreateRequest request) {
        Item item = itemRepository.findById(request.getItemId())
                .orElseThrow(() -> new IllegalArgumentException("Item not found with id: " + request.getItemId()));

        String assetTag = request.getAssetTag().trim().toUpperCase();
        if (itemAssetRepository.existsByAssetTagIgnoreCase(assetTag)) {
            throw new IllegalArgumentException("Asset tag already exists: " + assetTag);
        }

        StorageLocation location = null;
        if (request.getCurrentLocationId() != null) {
            location = storageLocationRepository.findById(request.getCurrentLocationId())
                    .orElseThrow(() -> new IllegalArgumentException("Location not found with id: " + request.getCurrentLocationId()));
        }

        Employees employee = null;
        if (request.getAssignedToEmployeeId() != null) {
            employee = employeesRepository.findById(request.getAssignedToEmployeeId())
                    .orElseThrow(() -> new IllegalArgumentException("Employee not found with id: " + request.getAssignedToEmployeeId()));
        }

        ItemAsset asset = new ItemAsset();
        asset.setItem(item);
        asset.setAssetTag(assetTag);
        asset.setSerialNumber(request.getSerialNumber() != null ? request.getSerialNumber().trim() : null);
        asset.setBrand(request.getBrand() != null ? request.getBrand().trim() : null);
        asset.setModel(request.getModel() != null ? request.getModel().trim() : null);
        asset.setAcquisitionDate(request.getAcquisitionDate());
        asset.setAcquisitionCost(request.getAcquisitionCost());
        if (request.getCondition() != null) {
            asset.setCondition(request.getCondition());
        }
        if (request.getAssetStatus() != null) {
            asset.setAssetStatus(request.getAssetStatus());
        }
        asset.setCurrentLocation(location);
        asset.setAssignedToEmployee(employee);
        asset.setRemarks(request.getRemarks());

        return ItemAssetResponse.fromEntity(itemAssetRepository.save(asset));
    }

    @Transactional
    public ItemAssetResponse updateAsset(UUID id, ItemAssetUpdateRequest request) {
        ItemAsset asset = itemAssetRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item asset not found with id: " + id));

        StorageLocation location = null;
        if (request.getCurrentLocationId() != null) {
            location = storageLocationRepository.findById(request.getCurrentLocationId())
                    .orElseThrow(() -> new IllegalArgumentException("Location not found with id: " + request.getCurrentLocationId()));
        }

        Employees employee = null;
        if (request.getAssignedToEmployeeId() != null) {
            employee = employeesRepository.findById(request.getAssignedToEmployeeId())
                    .orElseThrow(() -> new IllegalArgumentException("Employee not found with id: " + request.getAssignedToEmployeeId()));
        }

        if (request.getSerialNumber() != null) {
            asset.setSerialNumber(request.getSerialNumber().trim());
        }
        if (request.getBrand() != null) {
            asset.setBrand(request.getBrand().trim());
        }
        if (request.getModel() != null) {
            asset.setModel(request.getModel().trim());
        }
        if (request.getAcquisitionDate() != null) {
            asset.setAcquisitionDate(request.getAcquisitionDate());
        }
        if (request.getAcquisitionCost() != null) {
            asset.setAcquisitionCost(request.getAcquisitionCost());
        }
        if (request.getCondition() != null) {
            asset.setCondition(request.getCondition());
        }
        if (request.getAssetStatus() != null) {
            asset.setAssetStatus(request.getAssetStatus());
        }
        asset.setCurrentLocation(location);
        asset.setAssignedToEmployee(employee);
        if (request.getRemarks() != null) {
            asset.setRemarks(request.getRemarks());
        }

        return ItemAssetResponse.fromEntity(itemAssetRepository.save(asset));
    }

    @Transactional
    public void deleteAsset(UUID id) {
        ItemAsset asset = itemAssetRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item asset not found with id: " + id));
        itemAssetRepository.delete(asset);
    }

    // =========================================================================
    // 6. INVENTORY BALANCES & OPENING STOCK MOVEMENTS
    // =========================================================================

    @Transactional(readOnly = true)
    public List<InventoryBalanceResponse> searchBalances(UUID itemId, UUID locationId, UUID warehouseId) {
        return inventoryBalanceRepository.searchBalances(itemId, locationId, warehouseId)
                .stream()
                .map(InventoryBalanceResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<InventoryBalanceResponse> getLowStockBalances() {
        return inventoryBalanceRepository.findAll()
                .stream()
                .map(InventoryBalanceResponse::fromEntity)
                .filter(b -> Boolean.TRUE.equals(b.getIsLowStock()))
                .collect(Collectors.toList());
    }

    /**
     * Initializes opening stock for an item at a specific location,
     * maintaining inventory_balances and recording an audit entry in inventory_movements.
     */
    @Transactional
    public InventoryBalanceResponse initializeOpeningStock(OpeningStockRequest request, Employees performedBy) {
        Item item = itemRepository.findById(request.getItemId())
                .orElseThrow(() -> new IllegalArgumentException("Item not found with id: " + request.getItemId()));
        StorageLocation location = storageLocationRepository.findById(request.getLocationId())
                .orElseThrow(() -> new IllegalArgumentException("Storage location not found with id: " + request.getLocationId()));

        if (request.getQuantity() == null || request.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Opening stock quantity must be positive");
        }

        InventoryBalance balance = inventoryBalanceRepository.findByItemIdAndLocationId(item.getId(), location.getId())
                .orElseGet(() -> new InventoryBalance(item, location, BigDecimal.ZERO));

        balance.setQuantityOnHand(balance.getQuantityOnHand().add(request.getQuantity()));
        balance = inventoryBalanceRepository.save(balance);

        // Record opening stock movement
        InventoryMovement movement = new InventoryMovement();
        movement.setItem(item);
        movement.setToLocation(location);
        movement.setMovementType(InventoryMovementType.OPENING_STOCK);
        movement.setQuantity(request.getQuantity());
        movement.setUnitCost(request.getUnitCost() != null ? request.getUnitCost() : item.getUnitCost());
        movement.setPerformedBy(performedBy);
        movement.setMovementDate(LocalDateTime.now());
        movement.setReferenceNumber("OPN-" + item.getItemCode() + "-" + System.currentTimeMillis());
        movement.setRemarks(request.getRemarks() != null ? request.getRemarks() : "Initial opening stock");
        inventoryMovementRepository.save(movement);

        return InventoryBalanceResponse.fromEntity(balance);
    }

    @Transactional(readOnly = true)
    public List<InventoryMovementResponse> searchMovements(
            UUID itemId,
            InventoryMovementType movementType,
            LocalDateTime startDate,
            LocalDateTime endDate) {
        return inventoryMovementRepository.searchMovements(itemId, movementType, startDate, endDate)
                .stream()
                .map(InventoryMovementResponse::fromEntity)
                .collect(Collectors.toList());
    }

    // =========================================================================
    // 7. STOCK RECEIVING MODULE (PHASE 2)
    // =========================================================================

    @Transactional(readOnly = true)
    public List<StockReceiptResponse> searchStockReceipts(
            StockReceiptStatus status,
            UUID warehouseId,
            String supplierName,
            LocalDate startDate,
            LocalDate endDate,
            String search) {
        return stockReceiptRepository.searchReceipts(status, warehouseId, supplierName, startDate, endDate, search)
                .stream()
                .map(StockReceiptResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PagedResponse<StockReceiptResponse> searchStockReceiptsPaged(
            StockReceiptStatus status,
            UUID warehouseId,
            String supplierName,
            LocalDate startDate,
            LocalDate endDate,
            String search,
            Integer page,
            Integer size,
            String sortBy,
            String sortDir) {
        int safePage = (page == null || page < 0) ? 0 : page;
        int safeSize = (size == null || size <= 0) ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);

        String trimmedSupplier = (supplierName != null && !supplierName.trim().isEmpty()) ? supplierName.trim() : null;
        String trimmedSearch = (search != null && !search.trim().isEmpty()) ? search.trim() : null;

        String requestedSortKey = (sortBy != null && !sortBy.isBlank()) ? sortBy.trim() : "deliveryDate";
        String mappedSortField = switch (requestedSortKey) {
            case "receiptNumber" -> "receiptNumber";
            case "supplierName" -> "supplierName";
            case "warehouseName" -> "warehouse.warehouseName";
            case "totalAmount" -> "totalAmount";
            case "status" -> "status";
            case "createdAt" -> "createdAt";
            default -> {
                requestedSortKey = "deliveryDate";
                yield "deliveryDate";
            }
        };

        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String safeSortDir = direction == Sort.Direction.ASC ? "asc" : "desc";

        Sort sort = "createdAt".equals(mappedSortField)
                ? Sort.by(new Sort.Order(direction, "createdAt"))
                : Sort.by(
                        new Sort.Order(direction, mappedSortField),
                        new Sort.Order(Sort.Direction.DESC, "createdAt")
                );

        Pageable pageable = PageRequest.of(safePage, safeSize, sort);
        Page<StockReceipt> receiptPage = stockReceiptRepository.searchReceiptsPaged(
                status, warehouseId, trimmedSupplier, startDate, endDate, trimmedSearch, pageable);

        List<StockReceipt> pageEntities = receiptPage.getContent();
        Map<UUID, Integer> itemCountsByReceiptId = new HashMap<>();
        if (!pageEntities.isEmpty()) {
            List<UUID> receiptIds = pageEntities.stream()
                    .map(StockReceipt::getId)
                    .filter(java.util.Objects::nonNull)
                    .collect(Collectors.toList());
            if (!receiptIds.isEmpty()) {
                List<Object[]> rows = stockReceiptItemRepository.countItemsByReceiptIds(receiptIds);
                if (rows != null) {
                    for (Object[] row : rows) {
                        if (row != null && row.length >= 2 && row[0] instanceof UUID id && row[1] instanceof Number cnt) {
                            itemCountsByReceiptId.put(id, cnt.intValue());
                        }
                    }
                }
            }
        }

        List<StockReceiptResponse> content = pageEntities.stream()
                .map(r -> StockReceiptResponse.fromEntitySummary(r, itemCountsByReceiptId.getOrDefault(r.getId(), 0)))
                .collect(Collectors.toList());

        return PagedResponse.fromPage(receiptPage, content, requestedSortKey, safeSortDir);
    }

    @Transactional(readOnly = true)
    public StockReceiptResponse getStockReceiptById(UUID id) {
        StockReceipt receipt = stockReceiptRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock receipt not found with id: " + id));
        return StockReceiptResponse.fromEntity(receipt);
    }

    /**
     * Creates a new stock receiving transaction in DRAFT status.
     * Does NOT update inventory balance until confirmed.
     */
    @Transactional
    public StockReceiptResponse createStockReceipt(StockReceiptCreateRequest request) {
        Warehouse warehouse = warehouseRepository.findById(request.getWarehouseId())
                .orElseThrow(() -> new IllegalArgumentException("Warehouse not found with id: " + request.getWarehouseId()));

        Employees receivedBy = null;
        if (request.getReceivedByEmployeeId() != null) {
            receivedBy = employeesRepository.findById(request.getReceivedByEmployeeId())
                    .orElseThrow(() -> new IllegalArgumentException("Receiver employee not found with id: " + request.getReceivedByEmployeeId()));
        }

        Employees purchasedBy = null;
        if (request.getPurchasedByEmployeeId() != null) {
            purchasedBy = employeesRepository.findById(request.getPurchasedByEmployeeId())
                    .orElseThrow(() -> new IllegalArgumentException("Purchaser employee not found with id: " + request.getPurchasedByEmployeeId()));
        }

        String receiptNumber = request.getReceiptNumber();
        if (receiptNumber == null || receiptNumber.trim().isEmpty()) {
            int year = request.getDeliveryDate() != null ? request.getDeliveryDate().getYear() : LocalDate.now().getYear();
            long count = stockReceiptRepository.countByReceiptNumberStartingWith("GRN-" + year) + 1;
            receiptNumber = String.format("GRN-%d-%04d", year, count);
            while (stockReceiptRepository.existsByReceiptNumberIgnoreCase(receiptNumber)) {
                count++;
                receiptNumber = String.format("GRN-%d-%04d", year, count);
            }
        } else {
            receiptNumber = receiptNumber.trim().toUpperCase();
            if (stockReceiptRepository.existsByReceiptNumberIgnoreCase(receiptNumber)) {
                throw new IllegalArgumentException("Stock receipt number already exists: " + receiptNumber);
            }
        }

        StockReceipt receipt = new StockReceipt();
        receipt.setReceiptNumber(receiptNumber);
        receipt.setSupplierName(request.getSupplierName().trim());
        receipt.setSupplierId(request.getSupplierId());
        receipt.setPurchaseOrderId(request.getPurchaseOrderId());
        receipt.setPurchaseOrderNumber(request.getPurchaseOrderNumber() != null ? request.getPurchaseOrderNumber().trim() : null);
        receipt.setDeliveryDate(request.getDeliveryDate() != null ? request.getDeliveryDate() : LocalDate.now());
        receipt.setDeliveryReceiptNumber(request.getDeliveryReceiptNumber() != null ? request.getDeliveryReceiptNumber().trim() : null);
        receipt.setInvoiceNumber(request.getInvoiceNumber() != null ? request.getInvoiceNumber().trim() : null);
        receipt.setReceivedBy(receivedBy);
        receipt.setPurchasedBy(purchasedBy);
        receipt.setWarehouse(warehouse);
        receipt.setStatus(StockReceiptStatus.DRAFT);
        receipt.setRemarks(request.getRemarks());

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (StockReceiptItemRequest itemReq : request.getItems()) {
            Item item = itemRepository.findById(itemReq.getItemId())
                    .orElseThrow(() -> new IllegalArgumentException("Item not found with id: " + itemReq.getItemId()));
            StorageLocation location = storageLocationRepository.findById(itemReq.getLocationId())
                    .orElseThrow(() -> new IllegalArgumentException("Location not found with id: " + itemReq.getLocationId()));

            validateQuantities(itemReq.getDeliveredQuantity(), itemReq.getAcceptedQuantity(), itemReq.getRejectedQuantity());

            StockReceiptItem receiptItem = new StockReceiptItem();
            receiptItem.setItem(item);
            receiptItem.setLocation(location);
            receiptItem.setOrderedQuantity(itemReq.getOrderedQuantity());
            receiptItem.setDeliveredQuantity(itemReq.getDeliveredQuantity());
            receiptItem.setAcceptedQuantity(itemReq.getAcceptedQuantity());
            receiptItem.setRejectedQuantity(itemReq.getRejectedQuantity() != null ? itemReq.getRejectedQuantity() : BigDecimal.ZERO);
            receiptItem.setUnitCost(itemReq.getUnitCost() != null ? itemReq.getUnitCost() : BigDecimal.ZERO);
            receiptItem.setRemarks(itemReq.getRemarks());

            // Check if individual asset items were passed
            if (itemReq.getAssets() != null && !itemReq.getAssets().isEmpty()) {
                for (StockReceiptAssetRequest assetReq : itemReq.getAssets()) {
                    String tag = assetReq.getAssetTag().trim().toUpperCase();
                    if (itemAssetRepository.existsByAssetTagIgnoreCase(tag) || stockReceiptAssetRepository.existsByAssetTagIgnoreCase(tag)) {
                        throw new IllegalArgumentException("Asset tag already exists: " + tag);
                    }
                    StockReceiptAsset asset = new StockReceiptAsset();
                    asset.setAssetTag(tag);
                    asset.setSerialNumber(assetReq.getSerialNumber() != null ? assetReq.getSerialNumber().trim() : null);
                    asset.setBrand(assetReq.getBrand() != null ? assetReq.getBrand().trim() : null);
                    asset.setModel(assetReq.getModel() != null ? assetReq.getModel().trim() : null);
                    if (assetReq.getCondition() != null) {
                        asset.setCondition(assetReq.getCondition());
                    }
                    receiptItem.addAsset(asset);
                }
            }

            BigDecimal cost = receiptItem.getUnitCost() != null ? receiptItem.getUnitCost() : BigDecimal.ZERO;
            BigDecimal lineTotal = receiptItem.getAcceptedQuantity().multiply(cost).setScale(2, RoundingMode.HALF_UP);
            totalAmount = totalAmount.add(lineTotal);

            receipt.addItem(receiptItem);
        }

        receipt.setTotalAmount(totalAmount.setScale(2, RoundingMode.HALF_UP));
        receipt = stockReceiptRepository.save(receipt);

        return StockReceiptResponse.fromEntity(receipt);
    }

    /**
     * Updates a stock receiving transaction in DRAFT status.
     */
    @Transactional
    public StockReceiptResponse updateStockReceipt(UUID id, StockReceiptUpdateRequest request) {
        StockReceipt receipt = stockReceiptRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock receipt not found with id: " + id));

        if (receipt.getStatus() != StockReceiptStatus.DRAFT) {
            throw new IllegalArgumentException("Only DRAFT stock receipts can be modified. Current status: " + receipt.getStatus());
        }

        Warehouse warehouse = warehouseRepository.findById(request.getWarehouseId())
                .orElseThrow(() -> new IllegalArgumentException("Warehouse not found with id: " + request.getWarehouseId()));

        Employees receivedBy = null;
        if (request.getReceivedByEmployeeId() != null) {
            receivedBy = employeesRepository.findById(request.getReceivedByEmployeeId())
                    .orElseThrow(() -> new IllegalArgumentException("Receiver employee not found with id: " + request.getReceivedByEmployeeId()));
        }

        Employees purchasedBy = null;
        if (request.getPurchasedByEmployeeId() != null) {
            purchasedBy = employeesRepository.findById(request.getPurchasedByEmployeeId())
                    .orElseThrow(() -> new IllegalArgumentException("Purchaser employee not found with id: " + request.getPurchasedByEmployeeId()));
        }

        receipt.setSupplierName(request.getSupplierName().trim());
        receipt.setSupplierId(request.getSupplierId());
        receipt.setPurchaseOrderId(request.getPurchaseOrderId());
        receipt.setPurchaseOrderNumber(request.getPurchaseOrderNumber() != null ? request.getPurchaseOrderNumber().trim() : null);
        receipt.setDeliveryDate(request.getDeliveryDate());
        receipt.setDeliveryReceiptNumber(request.getDeliveryReceiptNumber() != null ? request.getDeliveryReceiptNumber().trim() : null);
        receipt.setInvoiceNumber(request.getInvoiceNumber() != null ? request.getInvoiceNumber().trim() : null);
        receipt.setReceivedBy(receivedBy);
        receipt.setPurchasedBy(purchasedBy);
        receipt.setWarehouse(warehouse);
        receipt.setRemarks(request.getRemarks());

        // Replace line items
        receipt.getItems().clear();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (StockReceiptItemRequest itemReq : request.getItems()) {
            Item item = itemRepository.findById(itemReq.getItemId())
                    .orElseThrow(() -> new IllegalArgumentException("Item not found with id: " + itemReq.getItemId()));
            StorageLocation location = storageLocationRepository.findById(itemReq.getLocationId())
                    .orElseThrow(() -> new IllegalArgumentException("Location not found with id: " + itemReq.getLocationId()));

            validateQuantities(itemReq.getDeliveredQuantity(), itemReq.getAcceptedQuantity(), itemReq.getRejectedQuantity());

            StockReceiptItem receiptItem = new StockReceiptItem();
            receiptItem.setItem(item);
            receiptItem.setLocation(location);
            receiptItem.setOrderedQuantity(itemReq.getOrderedQuantity());
            receiptItem.setDeliveredQuantity(itemReq.getDeliveredQuantity());
            receiptItem.setAcceptedQuantity(itemReq.getAcceptedQuantity());
            receiptItem.setRejectedQuantity(itemReq.getRejectedQuantity() != null ? itemReq.getRejectedQuantity() : BigDecimal.ZERO);
            receiptItem.setUnitCost(itemReq.getUnitCost() != null ? itemReq.getUnitCost() : BigDecimal.ZERO);
            receiptItem.setRemarks(itemReq.getRemarks());

            if (itemReq.getAssets() != null && !itemReq.getAssets().isEmpty()) {
                for (StockReceiptAssetRequest assetReq : itemReq.getAssets()) {
                    String tag = assetReq.getAssetTag().trim().toUpperCase();
                    StockReceiptAsset asset = new StockReceiptAsset();
                    asset.setAssetTag(tag);
                    asset.setSerialNumber(assetReq.getSerialNumber() != null ? assetReq.getSerialNumber().trim() : null);
                    asset.setBrand(assetReq.getBrand() != null ? assetReq.getBrand().trim() : null);
                    asset.setModel(assetReq.getModel() != null ? assetReq.getModel().trim() : null);
                    if (assetReq.getCondition() != null) {
                        asset.setCondition(assetReq.getCondition());
                    }
                    receiptItem.addAsset(asset);
                }
            }

            BigDecimal cost = receiptItem.getUnitCost() != null ? receiptItem.getUnitCost() : BigDecimal.ZERO;
            BigDecimal lineTotal = receiptItem.getAcceptedQuantity().multiply(cost).setScale(2, RoundingMode.HALF_UP);
            totalAmount = totalAmount.add(lineTotal);

            receipt.addItem(receiptItem);
        }

        receipt.setTotalAmount(totalAmount.setScale(2, RoundingMode.HALF_UP));
        receipt = stockReceiptRepository.save(receipt);
        return StockReceiptResponse.fromEntity(receipt);
    }

    /**
     * Confirms the receiving transaction:
     * 1. Marks status as RECEIVED.
     * 2. Transactionally adds accepted quantities to inventory_balances (on-hand stock).
     * 3. For INDIVIDUAL tracked items, automatically creates item_assets with tag and serial number.
     * 4. Writes complete audit records into inventory_movements with type RECEIPT.
     */
    @Transactional
    public StockReceiptResponse confirmStockReceipt(UUID id, Employees confirmingEmployee) {
        StockReceipt receipt = stockReceiptRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock receipt not found with id: " + id));

        if (receipt.getStatus() == StockReceiptStatus.RECEIVED) {
            throw new IllegalArgumentException("Stock receipt has already been confirmed as RECEIVED.");
        }
        if (receipt.getStatus() == StockReceiptStatus.CANCELLED) {
            throw new IllegalArgumentException("Cannot confirm a CANCELLED stock receipt.");
        }

        LocalDateTime now = LocalDateTime.now();
        Employees actor = confirmingEmployee != null ? confirmingEmployee : receipt.getReceivedBy();

        for (StockReceiptItem receiptItem : receipt.getItems()) {
            BigDecimal accepted = receiptItem.getAcceptedQuantity() != null ? receiptItem.getAcceptedQuantity() : BigDecimal.ZERO;
            if (accepted.compareTo(BigDecimal.ZERO) > 0) {
                Item item = receiptItem.getItem();
                StorageLocation location = receiptItem.getLocation();

                // 1. Update Inventory Balances
                InventoryBalance balance = inventoryBalanceRepository.findByItemIdAndLocationId(item.getId(), location.getId())
                        .orElseGet(() -> new InventoryBalance(item, location, BigDecimal.ZERO));

                balance.setQuantityOnHand(balance.getQuantityOnHand().add(accepted));
                inventoryBalanceRepository.save(balance);

                // 2. Create ItemAssets if individual tracking
                if (item.getTrackingType() == TrackingType.INDIVIDUAL && receiptItem.getAssets() != null) {
                    for (StockReceiptAsset receiptAsset : receiptItem.getAssets()) {
                        if (receiptAsset.getCreatedAsset() == null) {
                            ItemAsset itemAsset = new ItemAsset();
                            itemAsset.setItem(item);
                            itemAsset.setAssetTag(receiptAsset.getAssetTag());
                            itemAsset.setSerialNumber(receiptAsset.getSerialNumber());
                            itemAsset.setBrand(receiptAsset.getBrand());
                            itemAsset.setModel(receiptAsset.getModel());
                            itemAsset.setAcquisitionDate(receipt.getDeliveryDate());
                            itemAsset.setAcquisitionCost(receiptItem.getUnitCost());
                            itemAsset.setCondition(receiptAsset.getCondition());
                            itemAsset.setAssetStatus(AssetStatus.AVAILABLE);
                            itemAsset.setCurrentLocation(location);
                            itemAsset.setRemarks("Received via " + receipt.getReceiptNumber() + " from " + receipt.getSupplierName());
                            itemAsset = itemAssetRepository.save(itemAsset);

                            receiptAsset.setCreatedAsset(itemAsset);
                        }
                    }
                }

                // 3. Record Inventory Movement Ledger entry
                InventoryMovement movement = new InventoryMovement();
                movement.setItem(item);
                movement.setToLocation(location);
                movement.setMovementType(InventoryMovementType.RECEIPT);
                movement.setQuantity(accepted);
                movement.setUnitCost(receiptItem.getUnitCost());
                movement.setReferenceId(receipt.getId());
                movement.setReferenceNumber(receipt.getReceiptNumber());
                movement.setPerformedBy(actor);
                movement.setMovementDate(now);
                movement.setRemarks("Delivery receipt from supplier: " + receipt.getSupplierName()
                        + (receipt.getDeliveryReceiptNumber() != null ? " (DR: " + receipt.getDeliveryReceiptNumber() + ")" : ""));
                inventoryMovementRepository.save(movement);
            }
        }

        receipt.setStatus(StockReceiptStatus.RECEIVED);
        receipt.setConfirmedAt(now);
        receipt = stockReceiptRepository.save(receipt);

        return StockReceiptResponse.fromEntity(receipt);
    }

    /**
     * Cancels a DRAFT receiving transaction.
     */
    @Transactional
    public StockReceiptResponse cancelStockReceipt(UUID id, String reason) {
        StockReceipt receipt = stockReceiptRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock receipt not found with id: " + id));

        if (receipt.getStatus() == StockReceiptStatus.RECEIVED) {
            throw new IllegalArgumentException("Cannot cancel a confirmed RECEIVED stock receipt. Use inventory adjustments for corrections.");
        }
        if (receipt.getStatus() == StockReceiptStatus.CANCELLED) {
            throw new IllegalArgumentException("Stock receipt is already cancelled.");
        }

        receipt.setStatus(StockReceiptStatus.CANCELLED);
        if (reason != null && !reason.trim().isEmpty()) {
            String updatedRemarks = (receipt.getRemarks() != null ? receipt.getRemarks() + " | Cancellation reason: " : "Cancellation reason: ") + reason.trim();
            receipt.setRemarks(updatedRemarks);
        }
        receipt = stockReceiptRepository.save(receipt);
        return StockReceiptResponse.fromEntity(receipt);
    }

    /**
     * Deletes a stock receipt and all line items/assets inside it.
     * If the receipt was already confirmed (RECEIVED), reverses the accepted quantities
     * from inventory balances, deletes its RECEIPT movement entries, and deletes any
     * individual ItemAssets created when the receipt was confirmed.
     */
    @Transactional
    public void deleteStockReceipt(UUID id) {
        StockReceipt receipt = stockReceiptRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock receipt not found with id: " + id));

        List<ItemAsset> createdAssetsToDelete = new ArrayList<>();

        if (receipt.getStatus() == StockReceiptStatus.RECEIVED) {
            for (StockReceiptItem receiptItem : receipt.getItems()) {
                BigDecimal accepted = receiptItem.getAcceptedQuantity() != null
                        ? receiptItem.getAcceptedQuantity()
                        : BigDecimal.ZERO;

                if (accepted.compareTo(BigDecimal.ZERO) > 0
                        && receiptItem.getItem() != null
                        && receiptItem.getLocation() != null) {
                    inventoryBalanceRepository
                            .findByItemIdAndLocationId(receiptItem.getItem().getId(), receiptItem.getLocation().getId())
                            .ifPresent(balance -> {
                                BigDecimal updatedOnHand = balance.getQuantityOnHand().subtract(accepted);
                                if (updatedOnHand.compareTo(BigDecimal.ZERO) < 0) {
                                    updatedOnHand = BigDecimal.ZERO;
                                }
                                balance.setQuantityOnHand(updatedOnHand);
                                inventoryBalanceRepository.save(balance);
                            });
                }

                if (receiptItem.getAssets() != null) {
                    for (StockReceiptAsset receiptAsset : receiptItem.getAssets()) {
                        if (receiptAsset.getCreatedAsset() != null) {
                            createdAssetsToDelete.add(receiptAsset.getCreatedAsset());
                            receiptAsset.setCreatedAsset(null);
                        }
                    }
                }
            }

            inventoryMovementRepository.deleteByReferenceIdAndMovementType(
                    receipt.getId(), InventoryMovementType.RECEIPT);
        }

        // Cascades to delete all stock_receipt_items and stock_receipt_assets inside this receipt
        stockReceiptRepository.delete(receipt);
        stockReceiptRepository.flush();

        if (!createdAssetsToDelete.isEmpty()) {
            itemAssetRepository.deleteAll(createdAssetsToDelete);
        }
    }

    private void validateQuantities(BigDecimal delivered, BigDecimal accepted, BigDecimal rejected) {
        if (delivered == null || delivered.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Delivered quantity cannot be negative");
        }
        if (accepted == null || accepted.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Accepted quantity cannot be negative");
        }
        BigDecimal rej = rejected != null ? rejected : BigDecimal.ZERO;
        if (rej.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Rejected quantity cannot be negative");
        }
        if (accepted.add(rej).compareTo(delivered) > 0) {
            throw new IllegalArgumentException("Accepted quantity (" + accepted + ") + Rejected quantity (" + rej
                    + ") cannot exceed Delivered quantity (" + delivered + ")");
        }
    }

    // =========================================================================
    // 8. STOCK ISSUANCES & EQUIPMENT ACCOUNTABILITY (PHASE 3)
    // =========================================================================

    @Transactional(readOnly = true)
    public StockIssuanceLookupsResponse getStockIssuanceLookups() {
        List<StockIssuanceLookupsResponse.EmployeeOption> employees = employeesRepository.findAll().stream()
                .map(employee -> new StockIssuanceLookupsResponse.EmployeeOption(
                        employee.getId(),
                        employee.getEmployeeNumber(),
                        employee.getFirstName(),
                        employee.getLastName()))
                .collect(Collectors.toList());
        List<StockIssuanceLookupsResponse.DepartmentOption> departments = departmentRepository.findAll().stream()
                .map(department -> new StockIssuanceLookupsResponse.DepartmentOption(
                        department.getId(),
                        department.getDeptName()))
                .collect(Collectors.toList());
        return new StockIssuanceLookupsResponse(employees, departments);
    }

    @Transactional(readOnly = true)
    public List<StockIssuanceResponse> searchStockIssuances(
            StockIssuanceStatus status,
            UUID employeeId,
            UUID departmentId,
            LocalDate startDate,
            LocalDate endDate,
            String search) {
        return stockIssuanceRepository.searchIssuances(status, employeeId, departmentId, startDate, endDate, search)
                .stream()
                .map(StockIssuanceResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public StockIssuanceResponse getStockIssuanceById(UUID id) {
        StockIssuance issuance = stockIssuanceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock issuance not found with id: " + id));
        return StockIssuanceResponse.fromEntity(issuance);
    }

    @Transactional
    public StockIssuanceResponse createStockIssuance(StockIssuanceCreateRequest request, Employees issuer) {
        Employees issuedTo = employeesRepository.findById(request.getIssuedToEmployeeId())
                .orElseThrow(() -> new IllegalArgumentException("Recipient employee not found with id: " + request.getIssuedToEmployeeId()));

        Department department = null;
        if (request.getDepartmentId() != null) {
            department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new IllegalArgumentException("Department not found with id: " + request.getDepartmentId()));
        }

        String issuanceNumber = request.getIssuanceNumber();
        if (issuanceNumber == null || issuanceNumber.trim().isEmpty()) {
            int year = request.getIssuanceDate() != null ? request.getIssuanceDate().getYear() : LocalDate.now().getYear();
            long count = stockIssuanceRepository.countByIssuanceNumberStartingWith("ISS-" + year) + 1;
            issuanceNumber = String.format("ISS-%d-%04d", year, count);
            while (stockIssuanceRepository.existsByIssuanceNumberIgnoreCase(issuanceNumber)) {
                count++;
                issuanceNumber = String.format("ISS-%d-%04d", year, count);
            }
        } else {
            issuanceNumber = issuanceNumber.trim().toUpperCase();
            if (stockIssuanceRepository.existsByIssuanceNumberIgnoreCase(issuanceNumber)) {
                throw new IllegalArgumentException("Issuance number already exists: " + issuanceNumber);
            }
        }

        StockIssuance issuance = new StockIssuance();
        issuance.setIssuanceNumber(issuanceNumber);
        issuance.setIssuedTo(issuedTo);
        issuance.setIssuedBy(issuer != null ? issuer : issuedTo);
        issuance.setDepartment(department);
        issuance.setIssuanceDate(request.getIssuanceDate() != null ? request.getIssuanceDate() : LocalDate.now());
        issuance.setPurpose(request.getPurpose() != null ? request.getPurpose().trim() : null);
        issuance.setRemarks(request.getRemarks() != null ? request.getRemarks().trim() : null);
        issuance.setStatus(StockIssuanceStatus.DRAFT);

        populateIssuanceItems(issuance, request.getItems());

        issuance = stockIssuanceRepository.save(issuance);
        return StockIssuanceResponse.fromEntity(issuance);
    }

    @Transactional
    public StockIssuanceResponse updateStockIssuance(UUID id, StockIssuanceUpdateRequest request) {
        StockIssuance issuance = stockIssuanceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock issuance not found with id: " + id));

        if (issuance.getStatus() != StockIssuanceStatus.DRAFT) {
            throw new IllegalArgumentException("Cannot update an issuance that is already " + issuance.getStatus() + ". Only DRAFT issuances can be updated.");
        }

        Employees issuedTo = employeesRepository.findById(request.getIssuedToEmployeeId())
                .orElseThrow(() -> new IllegalArgumentException("Recipient employee not found with id: " + request.getIssuedToEmployeeId()));

        Department department = null;
        if (request.getDepartmentId() != null) {
            department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new IllegalArgumentException("Department not found with id: " + request.getDepartmentId()));
        }

        issuance.setIssuedTo(issuedTo);
        issuance.setDepartment(department);
        if (request.getIssuanceDate() != null) {
            issuance.setIssuanceDate(request.getIssuanceDate());
        }
        issuance.setPurpose(request.getPurpose() != null ? request.getPurpose().trim() : null);
        issuance.setRemarks(request.getRemarks() != null ? request.getRemarks().trim() : null);

        issuance.getItems().clear();
        populateIssuanceItems(issuance, request.getItems());

        issuance = stockIssuanceRepository.save(issuance);
        return StockIssuanceResponse.fromEntity(issuance);
    }

    private void populateIssuanceItems(StockIssuance issuance, List<StockIssuanceItemRequest> itemRequests) {
        if (itemRequests == null || itemRequests.isEmpty()) {
            throw new IllegalArgumentException("Issuance must contain at least one item");
        }

        for (StockIssuanceItemRequest itemReq : itemRequests) {
            Item item = itemRepository.findById(itemReq.getItemId())
                    .orElseThrow(() -> new IllegalArgumentException("Item not found with id: " + itemReq.getItemId()));

            StorageLocation location = storageLocationRepository.findById(itemReq.getLocationId())
                    .orElseThrow(() -> new IllegalArgumentException("Location not found with id: " + itemReq.getLocationId()));

            if (itemReq.getQuantityIssued() == null || itemReq.getQuantityIssued().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Quantity issued must be greater than zero");
            }

            // Check stock available at location
            InventoryBalance balance = inventoryBalanceRepository.findByItemIdAndLocationId(item.getId(), location.getId())
                    .orElse(null);
            BigDecimal available = balance != null ? balance.getQuantityAvailable() : BigDecimal.ZERO;
            if (available.compareTo(itemReq.getQuantityIssued()) < 0) {
                throw new IllegalArgumentException("Insufficient available stock for item '" + item.getItemName()
                        + "' at location '" + location.getLocationName() + "'. Available: " + available
                        + ", Requested: " + itemReq.getQuantityIssued());
            }

            ItemAsset asset = null;
            if (itemReq.getAssetId() != null) {
                asset = itemAssetRepository.findById(itemReq.getAssetId())
                        .orElseThrow(() -> new IllegalArgumentException("Asset not found with id: " + itemReq.getAssetId()));

                if (!asset.getItem().getId().equals(item.getId())) {
                    throw new IllegalArgumentException("Asset '" + asset.getAssetTag() + "' does not belong to item '" + item.getItemName() + "'");
                }
                if (asset.getAssetStatus() != AssetStatus.AVAILABLE) {
                    throw new IllegalArgumentException("Asset '" + asset.getAssetTag() + "' is currently " + asset.getAssetStatus()
                            + " and cannot be issued.");
                }
            } else if (item.getTrackingType() == TrackingType.INDIVIDUAL) {
                throw new IllegalArgumentException("Asset selection is required for individually tracked item: " + item.getItemName());
            }

            StockIssuanceItem issuanceItem = new StockIssuanceItem();
            issuanceItem.setItem(item);
            issuanceItem.setAsset(asset);
            issuanceItem.setLocation(location);
            issuanceItem.setQuantityIssued(itemReq.getQuantityIssued());
            issuanceItem.setQuantityReturned(BigDecimal.ZERO);
            issuanceItem.setConditionOnRelease(itemReq.getConditionOnRelease() != null ? itemReq.getConditionOnRelease() : AssetCondition.GOOD);
            issuanceItem.setRemarks(itemReq.getRemarks());

            issuance.addItem(issuanceItem);
        }
    }

    /**
     * Confirms the issuance:
     * 1. Deducts physical on-hand inventory balances at source location.
     * 2. Sets individual equipment assets to ISSUED and assigns custodian.
     * 3. Writes ISSUE audit entries in inventory_movements.
     */
    @Transactional
    public StockIssuanceResponse confirmStockIssuance(UUID id, Employees confirmer) {
        StockIssuance issuance = stockIssuanceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock issuance not found with id: " + id));

        if (issuance.getStatus() != StockIssuanceStatus.DRAFT) {
            throw new IllegalArgumentException("Cannot confirm an issuance that is already " + issuance.getStatus());
        }

        Employees performingEmployee = confirmer != null ? confirmer : issuance.getIssuedBy();
        String recipientName = issuance.getIssuedTo() != null
                ? (issuance.getIssuedTo().getFirstName() + " " + issuance.getIssuedTo().getLastName()).trim()
                : "Employee";

        for (StockIssuanceItem item : issuance.getItems()) {
            InventoryBalance balance = inventoryBalanceRepository.findByItemIdAndLocationId(
                    item.getItem().getId(), item.getLocation().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Inventory balance record not found for item '"
                            + item.getItem().getItemName() + "' at location '" + item.getLocation().getLocationName() + "'"));

            if (balance.getQuantityOnHand().compareTo(item.getQuantityIssued()) < 0) {
                throw new IllegalArgumentException("Insufficient on-hand stock for item '" + item.getItem().getItemName()
                        + "' at location '" + item.getLocation().getLocationName() + "'. On-hand: " + balance.getQuantityOnHand()
                        + ", Requested: " + item.getQuantityIssued());
            }

            balance.setQuantityOnHand(balance.getQuantityOnHand().subtract(item.getQuantityIssued()));
            inventoryBalanceRepository.save(balance);

            if (item.getAsset() != null) {
                ItemAsset asset = item.getAsset();
                asset.setAssetStatus(AssetStatus.ISSUED);
                asset.setAssignedToEmployee(issuance.getIssuedTo());
                asset.setCurrentLocation(item.getLocation());
                asset.setCondition(item.getConditionOnRelease());
                itemAssetRepository.save(asset);
            }

            InventoryMovement movement = new InventoryMovement();
            movement.setItem(item.getItem());
            movement.setFromLocation(item.getLocation());
            movement.setToLocation(null);
            movement.setMovementType(InventoryMovementType.ISSUE);
            movement.setReferenceId(issuance.getId());
            movement.setReferenceNumber(issuance.getIssuanceNumber());
            movement.setQuantity(item.getQuantityIssued());
            movement.setUnitCost(item.getItem().getUnitCost());
            movement.setPerformedBy(performingEmployee);
            movement.setMovementDate(LocalDateTime.now());
            movement.setRemarks("Issued to " + recipientName + (issuance.getPurpose() != null ? " (" + issuance.getPurpose() + ")" : ""));
            inventoryMovementRepository.save(movement);

            checkAndNotifyLowStock(item.getItem());
        }

        issuance.setStatus(StockIssuanceStatus.ISSUED);
        issuance.setConfirmedAt(LocalDateTime.now());
        issuance = stockIssuanceRepository.save(issuance);

        if (notificationService != null && issuance.getIssuedTo() != null) {
            try {
                notificationService.sendEmployeeNotification(
                        issuance.getIssuedTo().getId(),
                        "Inventory Items Issued (" + issuance.getIssuanceNumber() + ")",
                        issuance.getItems().size() + " inventory item(s) have been issued to you under reference " + issuance.getIssuanceNumber() + ".",
                        "STOCK_ISSUANCE",
                        "LOW",
                        "/inventory/issuance",
                        issuance.getId() != null ? issuance.getId().toString() : null,
                        "STOCK_ISSUANCE");
            } catch (Exception ignored) {
            }
        }

        return StockIssuanceResponse.fromEntity(issuance);
    }

    @Transactional
    public StockIssuanceResponse cancelStockIssuance(UUID id, String reason) {
        StockIssuance issuance = stockIssuanceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock issuance not found with id: " + id));

        if (issuance.getStatus() != StockIssuanceStatus.DRAFT) {
            throw new IllegalArgumentException("Cannot cancel an issuance that is already " + issuance.getStatus() + ". Only DRAFT issuances can be cancelled.");
        }

        issuance.setStatus(StockIssuanceStatus.CANCELLED);
        if (reason != null && !reason.trim().isEmpty()) {
            String updatedRemarks = (issuance.getRemarks() != null ? issuance.getRemarks() + " | Cancellation reason: " : "Cancellation reason: ") + reason.trim();
            issuance.setRemarks(updatedRemarks);
        }

        issuance = stockIssuanceRepository.save(issuance);
        return StockIssuanceResponse.fromEntity(issuance);
    }

    @Transactional
    public void deleteStockIssuance(UUID id) {
        StockIssuance issuance = stockIssuanceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock issuance not found with id: " + id));

        if (issuance.getStatus() != StockIssuanceStatus.DRAFT) {
            throw new IllegalArgumentException("Cannot delete an issuance that is already " + issuance.getStatus() + ". Only DRAFT issuances can be deleted.");
        }

        stockIssuanceRepository.delete(issuance);
    }

    // =========================================================================
    // 9. STOCK RETURNS & CONDITION MONITORING (PHASE 3)
    // =========================================================================

    @Transactional(readOnly = true)
    public List<StockReturnResponse> searchStockReturns(
            UUID issuanceId,
            UUID returnedByEmployeeId,
            LocalDate startDate,
            LocalDate endDate,
            String search) {
        return stockReturnRepository.searchReturns(issuanceId, returnedByEmployeeId, startDate, endDate, search)
                .stream()
                .map(StockReturnResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public StockReturnResponse getStockReturnById(UUID id) {
        StockReturn stockReturn = stockReturnRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock return not found with id: " + id));
        return StockReturnResponse.fromEntity(stockReturn);
    }

    @Transactional
    public StockReturnResponse createStockReturn(StockReturnCreateRequest request, Employees receiver) {
        Employees returnedBy = employeesRepository.findById(request.getReturnedByEmployeeId())
                .orElseThrow(() -> new IllegalArgumentException("Returning employee not found with id: " + request.getReturnedByEmployeeId()));

        StockIssuance issuance = null;
        if (request.getIssuanceId() != null) {
            issuance = stockIssuanceRepository.findById(request.getIssuanceId())
                    .orElseThrow(() -> new IllegalArgumentException("Original stock issuance not found with id: " + request.getIssuanceId()));
        }

        String returnNumber = request.getReturnNumber();
        if (returnNumber == null || returnNumber.trim().isEmpty()) {
            int year = request.getReturnDate() != null ? request.getReturnDate().getYear() : LocalDate.now().getYear();
            long count = stockReturnRepository.countByReturnNumberStartingWith("RET-" + year) + 1;
            returnNumber = String.format("RET-%d-%04d", year, count);
            while (stockReturnRepository.existsByReturnNumberIgnoreCase(returnNumber)) {
                count++;
                returnNumber = String.format("RET-%d-%04d", year, count);
            }
        } else {
            returnNumber = returnNumber.trim().toUpperCase();
            if (stockReturnRepository.existsByReturnNumberIgnoreCase(returnNumber)) {
                throw new IllegalArgumentException("Return number already exists: " + returnNumber);
            }
        }

        StockReturn stockReturn = new StockReturn();
        stockReturn.setReturnNumber(returnNumber);
        stockReturn.setIssuance(issuance);
        stockReturn.setReturnedBy(returnedBy);
        stockReturn.setReceivedBy(receiver != null ? receiver : returnedBy);
        stockReturn.setReturnDate(request.getReturnDate() != null ? request.getReturnDate() : LocalDate.now());
        stockReturn.setRemarks(request.getRemarks() != null ? request.getRemarks().trim() : null);

        String returnerName = (returnedBy.getFirstName() + " " + returnedBy.getLastName()).trim();

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Stock return must contain at least one item");
        }

        for (StockReturnItemRequest itemReq : request.getItems()) {
            Item item = itemRepository.findById(itemReq.getItemId())
                    .orElseThrow(() -> new IllegalArgumentException("Item not found with id: " + itemReq.getItemId()));

            StorageLocation location = storageLocationRepository.findById(itemReq.getLocationId())
                    .orElseThrow(() -> new IllegalArgumentException("Destination location not found with id: " + itemReq.getLocationId()));

            if (itemReq.getQuantityReturned() == null || itemReq.getQuantityReturned().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Quantity returned must be greater than zero");
            }

            StockIssuanceItem issuanceItem = null;
            if (itemReq.getIssuanceItemId() != null) {
                issuanceItem = stockIssuanceItemRepository.findById(itemReq.getIssuanceItemId())
                        .orElseThrow(() -> new IllegalArgumentException("Issuance item not found with id: " + itemReq.getIssuanceItemId()));

                BigDecimal alreadyReturned = issuanceItem.getQuantityReturned() != null ? issuanceItem.getQuantityReturned() : BigDecimal.ZERO;
                BigDecimal newTotalReturned = alreadyReturned.add(itemReq.getQuantityReturned());
                if (newTotalReturned.compareTo(issuanceItem.getQuantityIssued()) > 0) {
                    throw new IllegalArgumentException("Cannot return " + itemReq.getQuantityReturned()
                            + " for item '" + item.getItemName() + "'. Total returned (" + newTotalReturned
                            + ") would exceed issued quantity (" + issuanceItem.getQuantityIssued() + ")");
                }

                issuanceItem.setQuantityReturned(newTotalReturned);
                stockIssuanceItemRepository.save(issuanceItem);
            }

            ItemAsset asset = null;
            if (itemReq.getAssetId() != null) {
                asset = itemAssetRepository.findById(itemReq.getAssetId())
                        .orElseThrow(() -> new IllegalArgumentException("Asset not found with id: " + itemReq.getAssetId()));

                asset.setAssignedToEmployee(null);
                asset.setCurrentLocation(location);
                asset.setCondition(itemReq.getConditionOnReturn() != null ? itemReq.getConditionOnReturn() : AssetCondition.GOOD);
                if (itemReq.getConditionOnReturn() == AssetCondition.DAMAGED || itemReq.getConditionOnReturn() == AssetCondition.UNDER_MAINTENANCE) {
                    asset.setAssetStatus(AssetStatus.UNDER_REPAIR);
                } else {
                    asset.setAssetStatus(AssetStatus.AVAILABLE);
                }
                itemAssetRepository.save(asset);
            }

            // If accepted back into inventory, increase stock balance & write movement
            if (Boolean.TRUE.equals(itemReq.getAcceptedBackToInventory())) {
                InventoryBalance balance = inventoryBalanceRepository.findByItemIdAndLocationId(item.getId(), location.getId())
                        .orElseGet(() -> {
                            InventoryBalance newBalance = new InventoryBalance();
                            newBalance.setItem(item);
                            newBalance.setLocation(location);
                            newBalance.setQuantityOnHand(BigDecimal.ZERO);
                            newBalance.setQuantityReserved(BigDecimal.ZERO);
                            return newBalance;
                        });

                balance.setQuantityOnHand(balance.getQuantityOnHand().add(itemReq.getQuantityReturned()));
                inventoryBalanceRepository.save(balance);

                InventoryMovement movement = new InventoryMovement();
                movement.setItem(item);
                movement.setFromLocation(null);
                movement.setToLocation(location);
                movement.setMovementType(InventoryMovementType.RETURN);
                movement.setReferenceId(stockReturn.getId());
                movement.setReferenceNumber(stockReturn.getReturnNumber());
                movement.setQuantity(itemReq.getQuantityReturned());
                movement.setUnitCost(item.getUnitCost());
                movement.setPerformedBy(stockReturn.getReceivedBy());
                movement.setMovementDate(LocalDateTime.now());
                movement.setRemarks("Returned by " + returnerName + (itemReq.getRemarks() != null ? " (" + itemReq.getRemarks() + ")" : ""));
                inventoryMovementRepository.save(movement);
            }

            StockReturnItem returnItem = new StockReturnItem();
            returnItem.setItem(item);
            returnItem.setIssuanceItem(issuanceItem);
            returnItem.setAsset(asset);
            returnItem.setLocation(location);
            returnItem.setQuantityReturned(itemReq.getQuantityReturned());
            returnItem.setConditionOnReturn(itemReq.getConditionOnReturn() != null ? itemReq.getConditionOnReturn() : AssetCondition.GOOD);
            returnItem.setAcceptedBackToInventory(itemReq.getAcceptedBackToInventory() != null ? itemReq.getAcceptedBackToInventory() : true);
            returnItem.setRemarks(itemReq.getRemarks());

            stockReturn.addItem(returnItem);
        }

        // If linked to an issuance, update issuance status (RETURNED vs PARTIALLY_RETURNED)
        if (issuance != null) {
            boolean allReturned = true;
            boolean anyReturned = false;
            for (StockIssuanceItem it : issuance.getItems()) {
                BigDecimal ret = it.getQuantityReturned() != null ? it.getQuantityReturned() : BigDecimal.ZERO;
                if (ret.compareTo(it.getQuantityIssued()) < 0) {
                    allReturned = false;
                }
                if (ret.compareTo(BigDecimal.ZERO) > 0) {
                    anyReturned = true;
                }
            }

            if (allReturned) {
                issuance.setStatus(StockIssuanceStatus.RETURNED);
            } else if (anyReturned) {
                issuance.setStatus(StockIssuanceStatus.PARTIALLY_RETURNED);
            }
            stockIssuanceRepository.save(issuance);
        }

        stockReturn = stockReturnRepository.save(stockReturn);
        return StockReturnResponse.fromEntity(stockReturn);
    }

    // =========================================================================
    // 10. EMPLOYEE ASSET ACCOUNTABILITY
    // =========================================================================

    @Transactional(readOnly = true)
    public List<ItemAssetResponse> getActiveAssetsByEmployee(UUID employeeId) {
        return itemAssetRepository.searchAssets(null, AssetStatus.ISSUED, employeeId, null, null)
                .stream()
                .map(ItemAssetResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StockIssuanceResponse> getIssuanceHistoryByEmployee(UUID employeeId) {
        return stockIssuanceRepository.findAllByIssuedToIdOrderByIssuanceDateDescCreatedAtDesc(employeeId)
                .stream()
                .map(StockIssuanceResponse::fromEntity)
                .collect(Collectors.toList());
    }

    // =========================================================================
    // 11. STOCK TRANSFERS (PHASE 4)
    // =========================================================================

    @Transactional(readOnly = true)
    public List<StockTransferResponse> searchStockTransfers(
            StockTransferStatus status,
            UUID sourceWarehouseId,
            UUID destinationWarehouseId,
            LocalDate startDate,
            LocalDate endDate,
            String search) {
        return stockTransferRepository.searchTransfers(status, sourceWarehouseId, destinationWarehouseId, startDate, endDate, search)
                .stream()
                .map(StockTransferResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public StockTransferResponse getStockTransferById(UUID id) {
        StockTransfer transfer = stockTransferRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock transfer not found with id: " + id));
        return StockTransferResponse.fromEntity(transfer);
    }

    @Transactional
    public StockTransferResponse createStockTransfer(StockTransferCreateRequest request, Employees creator) {
        if (request.getSourceWarehouseId().equals(request.getDestinationWarehouseId())) {
            throw new IllegalArgumentException("Source and destination warehouses cannot be the same");
        }

        Warehouse sourceWarehouse = warehouseRepository.findById(request.getSourceWarehouseId())
                .orElseThrow(() -> new IllegalArgumentException("Source warehouse not found with id: " + request.getSourceWarehouseId()));
        Warehouse destinationWarehouse = warehouseRepository.findById(request.getDestinationWarehouseId())
                .orElseThrow(() -> new IllegalArgumentException("Destination warehouse not found with id: " + request.getDestinationWarehouseId()));

        Employees requestedBy = null;
        if (request.getRequestedByEmployeeId() != null) {
            requestedBy = employeesRepository.findById(request.getRequestedByEmployeeId())
                    .orElseThrow(() -> new IllegalArgumentException("Requested by employee not found with id: " + request.getRequestedByEmployeeId()));
        } else {
            requestedBy = creator;
        }

        String transferNumber = request.getTransferNumber();
        if (transferNumber == null || transferNumber.trim().isEmpty()) {
            int year = request.getTransferDate() != null ? request.getTransferDate().getYear() : LocalDate.now().getYear();
            long count = stockTransferRepository.countByTransferNumberStartingWith("TRN-" + year) + 1;
            transferNumber = String.format("TRN-%d-%04d", year, count);
            while (stockTransferRepository.existsByTransferNumberIgnoreCase(transferNumber)) {
                count++;
                transferNumber = String.format("TRN-%d-%04d", year, count);
            }
        } else {
            transferNumber = transferNumber.trim().toUpperCase();
            if (stockTransferRepository.existsByTransferNumberIgnoreCase(transferNumber)) {
                throw new IllegalArgumentException("Transfer number already exists: " + transferNumber);
            }
        }

        StockTransfer transfer = new StockTransfer();
        transfer.setTransferNumber(transferNumber);
        transfer.setSourceWarehouse(sourceWarehouse);
        transfer.setDestinationWarehouse(destinationWarehouse);
        transfer.setTransferDate(request.getTransferDate() != null ? request.getTransferDate() : LocalDate.now());
        transfer.setRequestedBy(requestedBy);
        transfer.setTransferredBy(creator);
        transfer.setStatus(StockTransferStatus.DRAFT);
        transfer.setPurpose(request.getPurpose() != null ? request.getPurpose().trim() : null);
        transfer.setRemarks(request.getRemarks() != null ? request.getRemarks().trim() : null);

        populateTransferItems(transfer, request.getItems());

        transfer = stockTransferRepository.save(transfer);
        return StockTransferResponse.fromEntity(transfer);
    }

    @Transactional
    public StockTransferResponse updateStockTransfer(UUID id, StockTransferUpdateRequest request) {
        StockTransfer transfer = stockTransferRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock transfer not found with id: " + id));

        if (transfer.getStatus() != StockTransferStatus.DRAFT) {
            throw new IllegalArgumentException("Cannot update a transfer that is already " + transfer.getStatus() + ". Only DRAFT transfers can be updated.");
        }

        if (request.getSourceWarehouseId().equals(request.getDestinationWarehouseId())) {
            throw new IllegalArgumentException("Source and destination warehouses cannot be the same");
        }

        Warehouse sourceWarehouse = warehouseRepository.findById(request.getSourceWarehouseId())
                .orElseThrow(() -> new IllegalArgumentException("Source warehouse not found with id: " + request.getSourceWarehouseId()));
        Warehouse destinationWarehouse = warehouseRepository.findById(request.getDestinationWarehouseId())
                .orElseThrow(() -> new IllegalArgumentException("Destination warehouse not found with id: " + request.getDestinationWarehouseId()));

        Employees requestedBy = null;
        if (request.getRequestedByEmployeeId() != null) {
            requestedBy = employeesRepository.findById(request.getRequestedByEmployeeId())
                    .orElseThrow(() -> new IllegalArgumentException("Requested by employee not found with id: " + request.getRequestedByEmployeeId()));
        }

        transfer.setSourceWarehouse(sourceWarehouse);
        transfer.setDestinationWarehouse(destinationWarehouse);
        if (request.getTransferDate() != null) {
            transfer.setTransferDate(request.getTransferDate());
        }
        if (requestedBy != null) {
            transfer.setRequestedBy(requestedBy);
        }
        transfer.setPurpose(request.getPurpose() != null ? request.getPurpose().trim() : null);
        transfer.setRemarks(request.getRemarks() != null ? request.getRemarks().trim() : null);

        transfer.getItems().clear();
        populateTransferItems(transfer, request.getItems());

        transfer = stockTransferRepository.save(transfer);
        return StockTransferResponse.fromEntity(transfer);
    }

    private void populateTransferItems(StockTransfer transfer, List<StockTransferItemRequest> itemRequests) {
        if (itemRequests == null || itemRequests.isEmpty()) {
            throw new IllegalArgumentException("Stock transfer must contain at least one item");
        }

        for (StockTransferItemRequest itemReq : itemRequests) {
            Item item = itemRepository.findById(itemReq.getItemId())
                    .orElseThrow(() -> new IllegalArgumentException("Item not found with id: " + itemReq.getItemId()));

            StorageLocation fromLocation = storageLocationRepository.findById(itemReq.getFromLocationId())
                    .orElseThrow(() -> new IllegalArgumentException("Source location not found with id: " + itemReq.getFromLocationId()));

            StorageLocation toLocation = storageLocationRepository.findById(itemReq.getToLocationId())
                    .orElseThrow(() -> new IllegalArgumentException("Destination location not found with id: " + itemReq.getToLocationId()));

            if (fromLocation.getId().equals(toLocation.getId())) {
                throw new IllegalArgumentException("Source location and destination location cannot be the same for item: " + item.getItemName());
            }

            if (!fromLocation.getWarehouse().getId().equals(transfer.getSourceWarehouse().getId())) {
                throw new IllegalArgumentException("Source location '" + fromLocation.getLocationName() + "' does not belong to source warehouse '" + transfer.getSourceWarehouse().getWarehouseName() + "'");
            }

            if (!toLocation.getWarehouse().getId().equals(transfer.getDestinationWarehouse().getId())) {
                throw new IllegalArgumentException("Destination location '" + toLocation.getLocationName() + "' does not belong to destination warehouse '" + transfer.getDestinationWarehouse().getWarehouseName() + "'");
            }

            if (itemReq.getQuantity() == null || itemReq.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Transfer quantity must be greater than zero");
            }

            InventoryBalance balance = inventoryBalanceRepository.findByItemIdAndLocationId(item.getId(), fromLocation.getId())
                    .orElse(null);
            BigDecimal available = balance != null ? balance.getQuantityAvailable() : BigDecimal.ZERO;
            if (available.compareTo(itemReq.getQuantity()) < 0) {
                throw new IllegalArgumentException("Insufficient available stock for item '" + item.getItemName()
                        + "' at source location '" + fromLocation.getLocationName() + "'. Available: " + available
                        + ", Requested: " + itemReq.getQuantity());
            }

            ItemAsset asset = null;
            if (itemReq.getAssetId() != null) {
                asset = itemAssetRepository.findById(itemReq.getAssetId())
                        .orElseThrow(() -> new IllegalArgumentException("Asset not found with id: " + itemReq.getAssetId()));

                if (!asset.getItem().getId().equals(item.getId())) {
                    throw new IllegalArgumentException("Asset '" + asset.getAssetTag() + "' does not belong to item '" + item.getItemName() + "'");
                }
                if (asset.getAssetStatus() != AssetStatus.AVAILABLE) {
                    throw new IllegalArgumentException("Asset '" + asset.getAssetTag() + "' is currently " + asset.getAssetStatus() + " and cannot be transferred.");
                }
                if (asset.getCurrentLocation() != null && !asset.getCurrentLocation().getId().equals(fromLocation.getId())) {
                    throw new IllegalArgumentException("Asset '" + asset.getAssetTag() + "' is currently at location '" + asset.getCurrentLocation().getLocationName() + "', not at source location '" + fromLocation.getLocationName() + "'");
                }
            } else if (item.getTrackingType() == TrackingType.INDIVIDUAL) {
                throw new IllegalArgumentException("Asset selection is required for individually tracked item: " + item.getItemName());
            }

            StockTransferItem transferItem = new StockTransferItem();
            transferItem.setItem(item);
            transferItem.setFromLocation(fromLocation);
            transferItem.setToLocation(toLocation);
            transferItem.setAsset(asset);
            transferItem.setQuantity(itemReq.getQuantity());
            transferItem.setRemarks(itemReq.getRemarks());

            transfer.addItem(transferItem);
        }
    }

    @Transactional
    public StockTransferResponse confirmStockTransfer(UUID id, Employees confirmer) {
        StockTransfer transfer = stockTransferRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock transfer not found with id: " + id));

        if (transfer.getStatus() != StockTransferStatus.DRAFT) {
            throw new IllegalArgumentException("Cannot confirm a transfer that is already " + transfer.getStatus());
        }

        Employees performingEmployee = confirmer != null ? confirmer : transfer.getTransferredBy();

        for (StockTransferItem item : transfer.getItems()) {
            InventoryBalance sourceBalance = inventoryBalanceRepository.findByItemIdAndLocationId(
                    item.getItem().getId(), item.getFromLocation().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Inventory balance record not found for item '"
                            + item.getItem().getItemName() + "' at source location '" + item.getFromLocation().getLocationName() + "'"));

            if (sourceBalance.getQuantityOnHand().compareTo(item.getQuantity()) < 0) {
                throw new IllegalArgumentException("Insufficient on-hand stock for item '" + item.getItem().getItemName()
                        + "' at source location '" + item.getFromLocation().getLocationName() + "'. On-hand: " + sourceBalance.getQuantityOnHand()
                        + ", Transfer quantity: " + item.getQuantity());
            }

            sourceBalance.setQuantityOnHand(sourceBalance.getQuantityOnHand().subtract(item.getQuantity()));
            inventoryBalanceRepository.save(sourceBalance);

            InventoryBalance destBalance = inventoryBalanceRepository.findByItemIdAndLocationId(
                    item.getItem().getId(), item.getToLocation().getId())
                    .orElseGet(() -> {
                        InventoryBalance nb = new InventoryBalance();
                        nb.setItem(item.getItem());
                        nb.setLocation(item.getToLocation());
                        nb.setQuantityOnHand(BigDecimal.ZERO);
                        nb.setQuantityReserved(BigDecimal.ZERO);
                        return nb;
                    });
            destBalance.setQuantityOnHand(destBalance.getQuantityOnHand().add(item.getQuantity()));
            inventoryBalanceRepository.save(destBalance);

            if (item.getAsset() != null) {
                ItemAsset asset = item.getAsset();
                asset.setCurrentLocation(item.getToLocation());
                itemAssetRepository.save(asset);
            }

            InventoryMovement movement = new InventoryMovement();
            movement.setItem(item.getItem());
            movement.setFromLocation(item.getFromLocation());
            movement.setToLocation(item.getToLocation());
            movement.setMovementType(InventoryMovementType.TRANSFER);
            movement.setReferenceId(transfer.getId());
            movement.setReferenceNumber(transfer.getTransferNumber());
            movement.setQuantity(item.getQuantity());
            movement.setUnitCost(item.getItem().getUnitCost());
            movement.setPerformedBy(performingEmployee);
            movement.setMovementDate(LocalDateTime.now());
            movement.setRemarks("Transferred from " + item.getFromLocation().getLocationName() + " to " + item.getToLocation().getLocationName()
                    + (transfer.getPurpose() != null ? " (" + transfer.getPurpose() + ")" : ""));
            inventoryMovementRepository.save(movement);
        }

        transfer.setStatus(StockTransferStatus.COMPLETED);
        transfer.setApprovedBy(performingEmployee);
        transfer.setReceivedBy(performingEmployee);
        transfer.setConfirmedAt(LocalDateTime.now());

        transfer = stockTransferRepository.save(transfer);
        return StockTransferResponse.fromEntity(transfer);
    }

    @Transactional
    public StockTransferResponse cancelStockTransfer(UUID id, String reason) {
        StockTransfer transfer = stockTransferRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock transfer not found with id: " + id));

        if (transfer.getStatus() != StockTransferStatus.DRAFT) {
            throw new IllegalArgumentException("Cannot cancel a transfer that is already " + transfer.getStatus() + ". Only DRAFT transfers can be cancelled.");
        }

        transfer.setStatus(StockTransferStatus.CANCELLED);
        if (reason != null && !reason.trim().isEmpty()) {
            String updatedRemarks = (transfer.getRemarks() != null ? transfer.getRemarks() + " | Cancellation reason: " : "Cancellation reason: ") + reason.trim();
            transfer.setRemarks(updatedRemarks);
        }

        transfer = stockTransferRepository.save(transfer);
        return StockTransferResponse.fromEntity(transfer);
    }

    @Transactional
    public void deleteStockTransfer(UUID id) {
        StockTransfer transfer = stockTransferRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock transfer not found with id: " + id));

        if (transfer.getStatus() != StockTransferStatus.DRAFT) {
            throw new IllegalArgumentException("Cannot delete a transfer that is already " + transfer.getStatus() + ". Only DRAFT transfers can be deleted.");
        }

        stockTransferRepository.delete(transfer);
    }

    // =========================================================================
    // 12. INVENTORY ADJUSTMENTS & PHYSICAL COUNT (PHASE 4)
    // =========================================================================

    @Transactional(readOnly = true)
    public List<InventoryAdjustmentResponse> searchInventoryAdjustments(
            AdjustmentStatus status,
            UUID warehouseId,
            AdjustmentReason reason,
            LocalDate startDate,
            LocalDate endDate,
            String search) {
        return inventoryAdjustmentRepository.searchAdjustments(status, warehouseId, reason, startDate, endDate, search)
                .stream()
                .map(InventoryAdjustmentResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public InventoryAdjustmentResponse getInventoryAdjustmentById(UUID id) {
        InventoryAdjustment adjustment = inventoryAdjustmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Inventory adjustment not found with id: " + id));
        return InventoryAdjustmentResponse.fromEntity(adjustment);
    }

    @Transactional
    public InventoryAdjustmentResponse createInventoryAdjustment(InventoryAdjustmentCreateRequest request, Employees creator) {
        Warehouse warehouse = warehouseRepository.findById(request.getWarehouseId())
                .orElseThrow(() -> new IllegalArgumentException("Warehouse not found with id: " + request.getWarehouseId()));

        String adjustmentNumber = request.getAdjustmentNumber();
        if (adjustmentNumber == null || adjustmentNumber.trim().isEmpty()) {
            int year = request.getAdjustmentDate() != null ? request.getAdjustmentDate().getYear() : LocalDate.now().getYear();
            long count = inventoryAdjustmentRepository.countByAdjustmentNumberStartingWith("ADJ-" + year) + 1;
            adjustmentNumber = String.format("ADJ-%d-%04d", year, count);
            while (inventoryAdjustmentRepository.existsByAdjustmentNumberIgnoreCase(adjustmentNumber)) {
                count++;
                adjustmentNumber = String.format("ADJ-%d-%04d", year, count);
            }
        } else {
            adjustmentNumber = adjustmentNumber.trim().toUpperCase();
            if (inventoryAdjustmentRepository.existsByAdjustmentNumberIgnoreCase(adjustmentNumber)) {
                throw new IllegalArgumentException("Adjustment number already exists: " + adjustmentNumber);
            }
        }

        InventoryAdjustment adjustment = new InventoryAdjustment();
        adjustment.setAdjustmentNumber(adjustmentNumber);
        adjustment.setWarehouse(warehouse);
        adjustment.setAdjustmentDate(request.getAdjustmentDate() != null ? request.getAdjustmentDate() : LocalDate.now());
        adjustment.setAdjustedBy(creator);
        adjustment.setReason(request.getReason());
        adjustment.setStatus(AdjustmentStatus.DRAFT);
        adjustment.setRemarks(request.getRemarks() != null ? request.getRemarks().trim() : null);

        populateAdjustmentItems(adjustment, request.getItems());

        adjustment = inventoryAdjustmentRepository.save(adjustment);
        notifyInventoryAdjustmentSubmitted(adjustment);
        return InventoryAdjustmentResponse.fromEntity(adjustment);
    }

    private void notifyInventoryAdjustmentSubmitted(InventoryAdjustment adjustment) {
        if (notificationService == null || adjustment == null) return;
        try {
            String title = "Inventory Adjustment Submitted: " + adjustment.getAdjustmentNumber();
            String msg = "Inventory adjustment " + adjustment.getAdjustmentNumber()
                    + " (" + (adjustment.getReason() != null ? adjustment.getReason() : "ADJUSTMENT")
                    + ") for warehouse '" + (adjustment.getWarehouse() != null ? adjustment.getWarehouse().getWarehouseName() : "")
                    + "' has been submitted for approval.";
            String refId = adjustment.getId() != null ? adjustment.getId().toString() : null;
            notificationService.sendRoleNotification("COO", title, msg, "INVENTORY_ADJUSTMENT_SUBMITTED", "MEDIUM",
                    "/inventory/adjustments", refId, "INVENTORY_ADJUSTMENT");
            notificationService.sendRoleNotification("SUPERVISOR", title, msg, "INVENTORY_ADJUSTMENT_SUBMITTED", "MEDIUM",
                    "/inventory/adjustments", refId, "INVENTORY_ADJUSTMENT");
        } catch (Exception ignored) {
        }
    }

    @Transactional
    public InventoryAdjustmentResponse updateInventoryAdjustment(UUID id, InventoryAdjustmentUpdateRequest request) {
        InventoryAdjustment adjustment = inventoryAdjustmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Inventory adjustment not found with id: " + id));

        if (adjustment.getStatus() != AdjustmentStatus.DRAFT) {
            throw new IllegalArgumentException("Cannot update an adjustment that is already " + adjustment.getStatus() + ". Only DRAFT adjustments can be updated.");
        }

        Warehouse warehouse = warehouseRepository.findById(request.getWarehouseId())
                .orElseThrow(() -> new IllegalArgumentException("Warehouse not found with id: " + request.getWarehouseId()));

        adjustment.setWarehouse(warehouse);
        if (request.getAdjustmentDate() != null) {
            adjustment.setAdjustmentDate(request.getAdjustmentDate());
        }
        if (request.getReason() != null) {
            adjustment.setReason(request.getReason());
        }
        adjustment.setRemarks(request.getRemarks() != null ? request.getRemarks().trim() : null);

        adjustment.getItems().clear();
        populateAdjustmentItems(adjustment, request.getItems());

        adjustment = inventoryAdjustmentRepository.save(adjustment);
        return InventoryAdjustmentResponse.fromEntity(adjustment);
    }

    private void populateAdjustmentItems(InventoryAdjustment adjustment, List<InventoryAdjustmentItemRequest> itemRequests) {
        if (itemRequests == null || itemRequests.isEmpty()) {
            throw new IllegalArgumentException("Inventory adjustment must contain at least one item");
        }

        for (InventoryAdjustmentItemRequest itemReq : itemRequests) {
            Item item = itemRepository.findById(itemReq.getItemId())
                    .orElseThrow(() -> new IllegalArgumentException("Item not found with id: " + itemReq.getItemId()));

            StorageLocation location = storageLocationRepository.findById(itemReq.getLocationId())
                    .orElseThrow(() -> new IllegalArgumentException("Location not found with id: " + itemReq.getLocationId()));

            if (!location.getWarehouse().getId().equals(adjustment.getWarehouse().getId())) {
                throw new IllegalArgumentException("Location '" + location.getLocationName() + "' does not belong to warehouse '" + adjustment.getWarehouse().getWarehouseName() + "'");
            }

            if (itemReq.getPhysicalQuantity() == null || itemReq.getPhysicalQuantity().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Physical quantity cannot be negative");
            }

            InventoryBalance balance = inventoryBalanceRepository.findByItemIdAndLocationId(item.getId(), location.getId())
                    .orElse(null);
            BigDecimal bookQty = balance != null && balance.getQuantityOnHand() != null ? balance.getQuantityOnHand() : BigDecimal.ZERO;
            BigDecimal physicalQty = itemReq.getPhysicalQuantity();
            BigDecimal discrepancyQty = physicalQty.subtract(bookQty);
            BigDecimal unitCost = itemReq.getUnitCost() != null ? itemReq.getUnitCost() : (item.getUnitCost() != null ? item.getUnitCost() : BigDecimal.ZERO);

            ItemAsset asset = null;
            if (itemReq.getAssetId() != null) {
                asset = itemAssetRepository.findById(itemReq.getAssetId())
                        .orElseThrow(() -> new IllegalArgumentException("Asset not found with id: " + itemReq.getAssetId()));

                if (!asset.getItem().getId().equals(item.getId())) {
                    throw new IllegalArgumentException("Asset '" + asset.getAssetTag() + "' does not belong to item '" + item.getItemName() + "'");
                }
            }

            InventoryAdjustmentItem adjItem = new InventoryAdjustmentItem();
            adjItem.setItem(item);
            adjItem.setLocation(location);
            adjItem.setAsset(asset);
            adjItem.setBookQuantity(bookQty);
            adjItem.setPhysicalQuantity(physicalQty);
            adjItem.setDiscrepancyQuantity(discrepancyQty);
            adjItem.setUnitCost(unitCost);
            adjItem.setNotes(itemReq.getNotes());

            adjustment.addItem(adjItem);
        }
    }

    @Transactional
    public InventoryAdjustmentResponse approveInventoryAdjustment(UUID id, Employees approver) {
        InventoryAdjustment adjustment = inventoryAdjustmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Inventory adjustment not found with id: " + id));

        if (adjustment.getStatus() != AdjustmentStatus.DRAFT) {
            throw new IllegalArgumentException("Cannot approve an adjustment that is already " + adjustment.getStatus() + ". Only DRAFT adjustments can be approved.");
        }

        Employees performingEmployee = approver != null ? approver : adjustment.getAdjustedBy();

        for (InventoryAdjustmentItem item : adjustment.getItems()) {
            InventoryBalance balance = inventoryBalanceRepository.findByItemIdAndLocationId(
                    item.getItem().getId(), item.getLocation().getId())
                    .orElseGet(() -> {
                        InventoryBalance nb = new InventoryBalance();
                        nb.setItem(item.getItem());
                        nb.setLocation(item.getLocation());
                        nb.setQuantityOnHand(BigDecimal.ZERO);
                        nb.setQuantityReserved(BigDecimal.ZERO);
                        return nb;
                    });

            BigDecimal currentBookQty = balance.getQuantityOnHand() != null ? balance.getQuantityOnHand() : BigDecimal.ZERO;
            BigDecimal physicalQty = item.getPhysicalQuantity();
            BigDecimal discrepancy = physicalQty.subtract(currentBookQty);

            // Update discrepancy on the item to accurately reflect the state at approval time
            item.setBookQuantity(currentBookQty);
            item.setDiscrepancyQuantity(discrepancy);

            // Update physical on-hand to match physical counted stock
            balance.setQuantityOnHand(physicalQty);
            inventoryBalanceRepository.save(balance);

            if (item.getAsset() != null) {
                ItemAsset asset = item.getAsset();
                if (adjustment.getReason() == AdjustmentReason.DAMAGED) {
                    asset.setCondition(AssetCondition.DAMAGED);
                    asset.setAssetStatus(AssetStatus.UNDER_REPAIR);
                } else if (adjustment.getReason() == AdjustmentReason.EXPIRED || adjustment.getReason() == AdjustmentReason.SHRINKAGE) {
                    asset.setAssetStatus(AssetStatus.DISPOSED);
                }
                itemAssetRepository.save(asset);
            }

            if (discrepancy.compareTo(BigDecimal.ZERO) != 0) {
                InventoryMovement movement = new InventoryMovement();
                movement.setItem(item.getItem());
                if (discrepancy.compareTo(BigDecimal.ZERO) > 0) {
                    movement.setFromLocation(null);
                    movement.setToLocation(item.getLocation());
                    movement.setQuantity(discrepancy);
                } else {
                    movement.setFromLocation(item.getLocation());
                    movement.setToLocation(null);
                    movement.setQuantity(discrepancy.abs());
                }
                movement.setMovementType(InventoryMovementType.ADJUSTMENT);
                movement.setReferenceId(adjustment.getId());
                movement.setReferenceNumber(adjustment.getAdjustmentNumber());
                movement.setUnitCost(item.getUnitCost());
                movement.setPerformedBy(performingEmployee);
                movement.setMovementDate(LocalDateTime.now());
                movement.setRemarks("Adjustment (" + adjustment.getReason() + "): Book=" + currentBookQty + ", Physical=" + physicalQty
                        + (item.getNotes() != null ? " (" + item.getNotes() + ")" : ""));
                inventoryMovementRepository.save(movement);

                if (discrepancy.compareTo(BigDecimal.ZERO) < 0) {
                    checkAndNotifyLowStock(item.getItem());
                }
            }
        }

        adjustment.setStatus(AdjustmentStatus.APPROVED);
        adjustment.setApprovedBy(performingEmployee);
        adjustment.setApprovedAt(LocalDateTime.now());

        adjustment = inventoryAdjustmentRepository.save(adjustment);
        return InventoryAdjustmentResponse.fromEntity(adjustment);
    }

    @Transactional
    public InventoryAdjustmentResponse cancelInventoryAdjustment(UUID id, String reason) {
        InventoryAdjustment adjustment = inventoryAdjustmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Inventory adjustment not found with id: " + id));

        if (adjustment.getStatus() != AdjustmentStatus.DRAFT) {
            throw new IllegalArgumentException("Cannot cancel an adjustment that is already " + adjustment.getStatus() + ". Only DRAFT adjustments can be cancelled.");
        }

        adjustment.setStatus(AdjustmentStatus.CANCELLED);
        if (reason != null && !reason.trim().isEmpty()) {
            String updatedRemarks = (adjustment.getRemarks() != null ? adjustment.getRemarks() + " | Cancellation reason: " : "Cancellation reason: ") + reason.trim();
            adjustment.setRemarks(updatedRemarks);
        }

        adjustment = inventoryAdjustmentRepository.save(adjustment);
        return InventoryAdjustmentResponse.fromEntity(adjustment);
    }

    @Transactional
    public void deleteInventoryAdjustment(UUID id) {
        InventoryAdjustment adjustment = inventoryAdjustmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Inventory adjustment not found with id: " + id));

        if (adjustment.getStatus() != AdjustmentStatus.DRAFT) {
            throw new IllegalArgumentException("Cannot delete an adjustment that is already " + adjustment.getStatus() + ". Only DRAFT adjustments can be deleted.");
        }

        inventoryAdjustmentRepository.delete(adjustment);
    }

    // =========================================================================
    // 13. DASHBOARD & REPORTING (PHASE 5)
    // =========================================================================

    @Transactional(readOnly = true)
    public InventoryDashboardResponse getInventoryDashboard() {
        List<Item> activeItems = itemRepository.findAllByIsActive(true);
        long totalActive = activeItems.size();
        Map<UUID, BigDecimal[]> totalsByItemId = loadActiveItemBalanceTotals();

        BigDecimal totalAvailableStock = BigDecimal.ZERO;
        BigDecimal totalStockOnHand = BigDecimal.ZERO;
        BigDecimal totalValuation = BigDecimal.ZERO;
        long outOfStockCount = 0;
        long lowStockCount = 0;

        List<LowStockAlertItemResponse> topAlerts = new ArrayList<>(10);
        List<UUID> topAlertItemIds = new ArrayList<>(10);

        for (Item item : activeItems) {
            BigDecimal[] totals = totalsByItemId.get(item.getId());
            BigDecimal itemOnHand = totals != null ? totals[0] : BigDecimal.ZERO;
            BigDecimal itemReserved = totals != null ? totals[1] : BigDecimal.ZERO;
            BigDecimal itemAvailable = itemOnHand.subtract(itemReserved);

            totalStockOnHand = totalStockOnHand.add(itemOnHand);
            totalAvailableStock = totalAvailableStock.add(itemAvailable);

            BigDecimal unitCost = item.getUnitCost() != null ? item.getUnitCost() : BigDecimal.ZERO;
            totalValuation = totalValuation.add(itemOnHand.multiply(unitCost));

            BigDecimal minStock = item.getMinimumStock() != null ? item.getMinimumStock() : BigDecimal.ZERO;

            String alertLevel = null;
            if (itemAvailable.compareTo(BigDecimal.ZERO) <= 0) {
                outOfStockCount++;
                alertLevel = "CRITICAL";
            } else if (itemAvailable.compareTo(minStock) <= 0) {
                lowStockCount++;
                alertLevel = "LOW";
            }

            if (alertLevel != null && topAlerts.size() < 10) {
                topAlertItemIds.add(item.getId());
                topAlerts.add(LowStockAlertItemResponse.builder()
                        .itemId(item.getId())
                        .itemCode(item.getItemCode())
                        .itemName(item.getItemName())
                        .categoryName(item.getCategory() != null ? item.getCategory().getCategoryName() : null)
                        .unitAbbreviation(item.getUnit() != null ? item.getUnit().getUnitCode() : null)
                        .availableQuantity(itemAvailable)
                        .minimumStock(minStock)
                        .reorderQuantity(item.getReorderQuantity())
                        .alertLevel(alertLevel)
                        .locations(new ArrayList<>())
                        .build());
            }
        }

        // Batch-load location summaries ONLY for the top 10 alert items shown on the dashboard
        if (!topAlertItemIds.isEmpty()) {
            Map<UUID, List<LowStockAlertItemResponse.LocationStockSummary>> locationsByItemId =
                    loadLocationSummariesByItemIds(topAlertItemIds);
            for (LowStockAlertItemResponse alert : topAlerts) {
                alert.setLocations(locationsByItemId.getOrDefault(alert.getItemId(), Collections.emptyList()));
            }
        }

        // Company assets metrics (single aggregated query instead of 5 COUNT queries)
        long totalAssets = 0L;
        long availableAssets = 0L;
        long issuedAssets = 0L;
        long underRepairAssets = 0L;
        long damagedAssets = 0L;
        List<Object[]> assetSummaryRows = itemAssetRepository.getAssetSummaryCounts();
        if (assetSummaryRows != null && !assetSummaryRows.isEmpty() && assetSummaryRows.get(0) != null) {
            Object[] row = assetSummaryRows.get(0);
            if (row.length >= 5) {
                totalAssets = toLong(row[0]);
                availableAssets = toLong(row[1]);
                issuedAssets = toLong(row[2]);
                underRepairAssets = toLong(row[3]);
                damagedAssets = toLong(row[4]);
            }
        }

        // Recent 10 activities (true SQL LIMIT 10 with EntityGraph instead of loading full table)
        List<InventoryMovement> recentMovementEntities =
                inventoryMovementRepository.findRecentMovements(PageRequest.of(0, 10));
        List<InventoryMovementResponse> recentMovements = (recentMovementEntities != null ? recentMovementEntities : Collections.<InventoryMovement>emptyList())
                .stream()
                .map(InventoryMovementResponse::fromEntity)
                .collect(Collectors.toList());

        // Monthly receiving and issuance trends (past 6 months via SQL GROUP BY)
        LocalDate pastDate = LocalDate.now().minusMonths(5).withDayOfMonth(1);
        List<MonthlyTrendResponse> receivingTrends = computeReceivingTrends(pastDate);
        List<MonthlyTrendResponse> issuanceTrends = computeIssuanceTrends(pastDate);

        return InventoryDashboardResponse.builder()
                .totalActiveItems(totalActive)
                .totalAvailableStock(totalAvailableStock.setScale(2, RoundingMode.HALF_UP))
                .totalStockOnHand(totalStockOnHand.setScale(2, RoundingMode.HALF_UP))
                .totalInventoryValuation(totalValuation.setScale(2, RoundingMode.HALF_UP))
                .lowStockItemCount(lowStockCount)
                .outOfStockItemCount(outOfStockCount)
                .totalCompanyAssets(totalAssets)
                .availableAssetCount(availableAssets)
                .issuedAssetCount(issuedAssets)
                .underRepairAssetCount(underRepairAssets)
                .damagedAssetCount(damagedAssets)
                .lowStockAlerts(topAlerts)
                .recentActivities(recentMovements)
                .monthlyReceivingTrends(receivingTrends)
                .monthlyIssuanceTrends(issuanceTrends)
                .build();
    }

    private Map<UUID, BigDecimal[]> loadActiveItemBalanceTotals() {
        List<Object[]> rows = inventoryBalanceRepository.getTotalsForAllActiveItems();
        if (rows == null || rows.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<UUID, BigDecimal[]> totalsMap = new HashMap<>(rows.size() * 2);
        for (Object[] row : rows) {
            if (row != null && row.length >= 3 && row[0] instanceof UUID id) {
                totalsMap.put(id, new BigDecimal[]{toBigDecimal(row[1]), toBigDecimal(row[2])});
            }
        }
        return totalsMap;
    }

    private Map<UUID, List<LowStockAlertItemResponse.LocationStockSummary>> loadLocationSummariesByItemIds(
            List<UUID> itemIds) {
        if (itemIds == null || itemIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<InventoryBalance> balances = inventoryBalanceRepository.findAllWithLocationByItemIdIn(itemIds);
        if (balances == null || balances.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<UUID, List<LowStockAlertItemResponse.LocationStockSummary>> map = new HashMap<>();
        for (InventoryBalance b : balances) {
            if (b.getItem() == null || b.getItem().getId() == null) {
                continue;
            }
            BigDecimal bOnHand = b.getQuantityOnHand() != null ? b.getQuantityOnHand() : BigDecimal.ZERO;
            BigDecimal bReserved = b.getQuantityReserved() != null ? b.getQuantityReserved() : BigDecimal.ZERO;
            map.computeIfAbsent(b.getItem().getId(), k -> new ArrayList<>())
                    .add(LowStockAlertItemResponse.LocationStockSummary.builder()
                            .locationId(b.getLocation() != null ? b.getLocation().getId() : null)
                            .locationName(b.getLocation() != null ? b.getLocation().getLocationName() : null)
                            .warehouseName(b.getLocation() != null && b.getLocation().getWarehouse() != null
                                    ? b.getLocation().getWarehouse().getWarehouseName() : null)
                            .quantityOnHand(bOnHand)
                            .quantityAvailable(bOnHand.subtract(bReserved))
                            .build());
        }
        return map;
    }

    private long toLong(Object value) {
        return value instanceof Number n ? n.longValue() : 0L;
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value instanceof BigDecimal bd) {
            return bd;
        }
        if (value instanceof Number n) {
            return BigDecimal.valueOf(n.doubleValue());
        }
        return BigDecimal.ZERO;
    }

    private List<MonthlyTrendResponse> computeReceivingTrends(LocalDate fromDate) {
        Map<YearMonth, MonthlyTrendResponse> trendMap = new TreeMap<>();
        YearMonth currentYm = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = currentYm.minusMonths(i);
            trendMap.put(ym, new MonthlyTrendResponse(ym.toString(), 0L, BigDecimal.ZERO, BigDecimal.ZERO));
        }

        List<Object[]> receiptRows = stockReceiptRepository.aggregateMonthlyReceipts(StockReceiptStatus.RECEIVED, fromDate);
        if (receiptRows != null) {
            for (Object[] row : receiptRows) {
                if (row != null && row.length >= 4 && row[0] instanceof Number y && row[1] instanceof Number m) {
                    YearMonth ym = YearMonth.of(y.intValue(), m.intValue());
                    MonthlyTrendResponse trend = trendMap.get(ym);
                    if (trend != null) {
                        trend.setTransactionCount(toLong(row[2]));
                        trend.setTotalAmount(toBigDecimal(row[3]).setScale(2, RoundingMode.HALF_UP));
                    }
                }
            }
        }

        List<Object[]> qtyRows = stockReceiptItemRepository.aggregateMonthlyAcceptedQuantities(StockReceiptStatus.RECEIVED, fromDate);
        if (qtyRows != null) {
            for (Object[] row : qtyRows) {
                if (row != null && row.length >= 3 && row[0] instanceof Number y && row[1] instanceof Number m) {
                    YearMonth ym = YearMonth.of(y.intValue(), m.intValue());
                    MonthlyTrendResponse trend = trendMap.get(ym);
                    if (trend != null) {
                        trend.setTotalQuantity(toBigDecimal(row[2]).setScale(2, RoundingMode.HALF_UP));
                    }
                }
            }
        }

        return new ArrayList<>(trendMap.values());
    }

    private List<MonthlyTrendResponse> computeIssuanceTrends(LocalDate fromDate) {
        Map<YearMonth, MonthlyTrendResponse> trendMap = new TreeMap<>();
        YearMonth currentYm = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = currentYm.minusMonths(i);
            trendMap.put(ym, new MonthlyTrendResponse(ym.toString(), 0L, BigDecimal.ZERO, BigDecimal.ZERO));
        }

        List<StockIssuanceStatus> excludedStatuses = List.of(StockIssuanceStatus.DRAFT, StockIssuanceStatus.CANCELLED);

        List<Object[]> countRows = stockIssuanceRepository.aggregateMonthlyIssuanceCounts(excludedStatuses, fromDate);
        if (countRows != null) {
            for (Object[] row : countRows) {
                if (row != null && row.length >= 3 && row[0] instanceof Number y && row[1] instanceof Number m) {
                    YearMonth ym = YearMonth.of(y.intValue(), m.intValue());
                    MonthlyTrendResponse trend = trendMap.get(ym);
                    if (trend != null) {
                        trend.setTransactionCount(toLong(row[2]));
                    }
                }
            }
        }

        List<Object[]> itemRows = stockIssuanceItemRepository.aggregateMonthlyIssuanceQuantitiesAndAmounts(excludedStatuses, fromDate);
        if (itemRows != null) {
            for (Object[] row : itemRows) {
                if (row != null && row.length >= 4 && row[0] instanceof Number y && row[1] instanceof Number m) {
                    YearMonth ym = YearMonth.of(y.intValue(), m.intValue());
                    MonthlyTrendResponse trend = trendMap.get(ym);
                    if (trend != null) {
                        trend.setTotalQuantity(toBigDecimal(row[2]).setScale(2, RoundingMode.HALF_UP));
                        trend.setTotalAmount(toBigDecimal(row[3]).setScale(2, RoundingMode.HALF_UP));
                    }
                }
            }
        }

        return new ArrayList<>(trendMap.values());
    }

    @Transactional(readOnly = true)
    public List<LowStockAlertItemResponse> getLowStockAlerts(String alertLevel) {
        List<Item> activeItems = itemRepository.findAllByIsActive(true);
        Map<UUID, BigDecimal[]> totalsByItemId = loadActiveItemBalanceTotals();
        List<LowStockAlertItemResponse> results = new ArrayList<>();
        List<UUID> matchedItemIds = new ArrayList<>();

        for (Item item : activeItems) {
            BigDecimal[] totals = totalsByItemId.get(item.getId());
            BigDecimal itemOnHand = totals != null ? totals[0] : BigDecimal.ZERO;
            BigDecimal itemReserved = totals != null ? totals[1] : BigDecimal.ZERO;
            BigDecimal itemAvailable = itemOnHand.subtract(itemReserved);
            BigDecimal minStock = item.getMinimumStock() != null ? item.getMinimumStock() : BigDecimal.ZERO;

            String level = null;
            if (itemAvailable.compareTo(BigDecimal.ZERO) <= 0) {
                level = "CRITICAL";
            } else if (itemAvailable.compareTo(minStock) <= 0) {
                level = "LOW";
            }

            if (level != null) {
                if (alertLevel == null || alertLevel.trim().isEmpty() || alertLevel.equalsIgnoreCase(level)) {
                    matchedItemIds.add(item.getId());
                    results.add(LowStockAlertItemResponse.builder()
                            .itemId(item.getId())
                            .itemCode(item.getItemCode())
                            .itemName(item.getItemName())
                            .categoryName(item.getCategory() != null ? item.getCategory().getCategoryName() : null)
                            .unitAbbreviation(item.getUnit() != null ? item.getUnit().getUnitCode() : null)
                            .availableQuantity(itemAvailable)
                            .minimumStock(minStock)
                            .reorderQuantity(item.getReorderQuantity())
                            .alertLevel(level)
                            .locations(new ArrayList<>())
                            .build());
                }
            }
        }

        if (!matchedItemIds.isEmpty()) {
            Map<UUID, List<LowStockAlertItemResponse.LocationStockSummary>> locationsByItemId =
                    loadLocationSummariesByItemIds(matchedItemIds);
            for (LowStockAlertItemResponse alert : results) {
                alert.setLocations(locationsByItemId.getOrDefault(alert.getItemId(), Collections.emptyList()));
            }
        }

        return results;
    }

    @Transactional(readOnly = true)
    public InventoryValuationResponse getInventoryValuationReport() {
        List<Item> items = itemRepository.findAllByIsActive(true);

        BigDecimal grandTotalValuation = BigDecimal.ZERO;
        BigDecimal grandTotalQuantity = BigDecimal.ZERO;

        Map<UUID, InventoryValuationResponse.CategoryValuation> categoryMap = new HashMap<>();
        List<InventoryValuationResponse.ItemValuation> itemValuations = new ArrayList<>();

        for (Item item : items) {
            BigDecimal onHand = inventoryBalanceRepository.getTotalOnHandByItemId(item.getId());
            if (onHand == null) onHand = BigDecimal.ZERO;

            BigDecimal unitCost = item.getUnitCost() != null ? item.getUnitCost() : BigDecimal.ZERO;
            BigDecimal itemTotalValuation = onHand.multiply(unitCost).setScale(2, RoundingMode.HALF_UP);

            grandTotalQuantity = grandTotalQuantity.add(onHand);
            grandTotalValuation = grandTotalValuation.add(itemTotalValuation);

            ItemCategory cat = item.getCategory();
            UUID catId = cat != null ? cat.getId() : UUID.nameUUIDFromBytes("UNCATEGORIZED".getBytes(StandardCharsets.UTF_8));
            String catName = cat != null ? cat.getCategoryName() : "Uncategorized";

            InventoryValuationResponse.CategoryValuation catVal = categoryMap.computeIfAbsent(catId, k ->
                    InventoryValuationResponse.CategoryValuation.builder()
                            .categoryId(catId)
                            .categoryName(catName)
                            .itemCount(0L)
                            .totalQuantity(BigDecimal.ZERO)
                            .totalValuation(BigDecimal.ZERO)
                            .build());

            catVal.setItemCount(catVal.getItemCount() + 1);
            catVal.setTotalQuantity(catVal.getTotalQuantity().add(onHand).setScale(2, RoundingMode.HALF_UP));
            catVal.setTotalValuation(catVal.getTotalValuation().add(itemTotalValuation).setScale(2, RoundingMode.HALF_UP));

            itemValuations.add(InventoryValuationResponse.ItemValuation.builder()
                    .itemId(item.getId())
                    .itemCode(item.getItemCode())
                    .itemName(item.getItemName())
                    .categoryName(catName)
                    .unitAbbreviation(item.getUnit() != null ? item.getUnit().getUnitCode() : null)
                    .quantityOnHand(onHand.setScale(2, RoundingMode.HALF_UP))
                    .unitCost(unitCost.setScale(2, RoundingMode.HALF_UP))
                    .totalValue(itemTotalValuation)
                    .build());
        }

        itemValuations.sort(Comparator.comparing(InventoryValuationResponse.ItemValuation::getItemCode, Comparator.nullsLast(String::compareTo)));

        return InventoryValuationResponse.builder()
                .totalValuation(grandTotalValuation.setScale(2, RoundingMode.HALF_UP))
                .totalItems(items.size())
                .totalQuantityOnHand(grandTotalQuantity.setScale(2, RoundingMode.HALF_UP))
                .categories(new ArrayList<>(categoryMap.values()))
                .items(itemValuations)
                .build();
    }

    @Transactional(readOnly = true)
    public List<AssetAccountabilityReportResponse> getAssetAccountabilityReport(UUID departmentId) {
        List<ItemAsset> assignedAssets = itemAssetRepository.findAllByAssetStatus(AssetStatus.ISSUED);
        Map<UUID, AssetAccountabilityReportResponse> reportMap = new HashMap<>();

        for (ItemAsset asset : assignedAssets) {
            Employees employee = asset.getAssignedToEmployee();
            if (employee == null) continue;

            if (departmentId != null) {
                if (employee.getDepartment() == null || !employee.getDepartment().getId().equals(departmentId)) {
                    continue;
                }
            }

            AssetAccountabilityReportResponse empReport = reportMap.computeIfAbsent(employee.getId(), k -> {
                String empName = (employee.getFirstName() + " " + employee.getLastName()).trim();
                String deptName = employee.getDepartment() != null ? employee.getDepartment().getDeptName() : "No Department";
                return AssetAccountabilityReportResponse.builder()
                        .employeeId(employee.getId())
                        .employeeName(empName)
                        .departmentName(deptName)
                        .assignedAssetCount(0)
                        .assets(new ArrayList<>())
                        .build();
            });

            empReport.setAssignedAssetCount(empReport.getAssignedAssetCount() + 1);
            empReport.getAssets().add(ItemAssetResponse.fromEntity(asset));
        }

        List<AssetAccountabilityReportResponse> list = new ArrayList<>(reportMap.values());
        list.sort(Comparator.comparing(AssetAccountabilityReportResponse::getEmployeeName, Comparator.nullsLast(String::compareTo)));
        return list;
    }

    // =========================================================================
    // 14. EXCEL / CSV EXPORTS (PHASE 5)
    // =========================================================================

    public byte[] exportValuationCsv() {
        InventoryValuationResponse val = getInventoryValuationReport();
        StringBuilder sb = new StringBuilder();
        // UTF-8 BOM for Microsoft Excel seamless detection
        sb.append("\uFEFF");
        sb.append("Item Code,Item Name,Category,Unit,Quantity On Hand,Unit Cost,Total Valuation\n");

        for (InventoryValuationResponse.ItemValuation item : val.getItems()) {
            sb.append(escapeCsv(item.getItemCode())).append(",")
              .append(escapeCsv(item.getItemName())).append(",")
              .append(escapeCsv(item.getCategoryName())).append(",")
              .append(escapeCsv(item.getUnitAbbreviation())).append(",")
              .append(item.getQuantityOnHand()).append(",")
              .append(item.getUnitCost()).append(",")
              .append(item.getTotalValue()).append("\n");
        }

        sb.append("\n");
        sb.append("Total Items,").append(val.getTotalItems()).append("\n");
        sb.append("Total Quantity On Hand,").append(val.getTotalQuantityOnHand()).append("\n");
        sb.append("Grand Total Valuation,").append(val.getTotalValuation()).append("\n");

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] exportMovementsCsv(LocalDate startDate, LocalDate endDate, InventoryMovementType movementType) {
        LocalDateTime startDt = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime endDt = endDate != null ? endDate.atTime(23, 59, 59) : null;
        List<InventoryMovement> movements = inventoryMovementRepository.searchMovements(null, movementType, startDt, endDt);

        StringBuilder sb = new StringBuilder();
        sb.append("\uFEFF");
        sb.append("Date,Movement Type,Reference Number,Item Code,Item Name,From Location,To Location,Quantity,Unit Cost,Total Value,Performed By,Remarks\n");

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        for (InventoryMovement m : movements) {
            String performer = m.getPerformedBy() != null
                    ? (m.getPerformedBy().getFirstName() + " " + m.getPerformedBy().getLastName()).trim() : "";
            BigDecimal qty = m.getQuantity() != null ? m.getQuantity() : BigDecimal.ZERO;
            BigDecimal cost = m.getUnitCost() != null ? m.getUnitCost() : BigDecimal.ZERO;
            BigDecimal totalVal = qty.multiply(cost).setScale(2, RoundingMode.HALF_UP);

            sb.append(m.getMovementDate() != null ? m.getMovementDate().format(dtf) : "").append(",")
              .append(m.getMovementType()).append(",")
              .append(escapeCsv(m.getReferenceNumber())).append(",")
              .append(escapeCsv(m.getItem() != null ? m.getItem().getItemCode() : "")).append(",")
              .append(escapeCsv(m.getItem() != null ? m.getItem().getItemName() : "")).append(",")
              .append(escapeCsv(m.getFromLocation() != null ? m.getFromLocation().getLocationName() : "")).append(",")
              .append(escapeCsv(m.getToLocation() != null ? m.getToLocation().getLocationName() : "")).append(",")
              .append(qty).append(",")
              .append(cost).append(",")
              .append(totalVal).append(",")
              .append(escapeCsv(performer)).append(",")
              .append(escapeCsv(m.getRemarks())).append("\n");
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] exportReceivingCsv(LocalDate startDate, LocalDate endDate) {
        List<StockReceipt> receipts = stockReceiptRepository.searchReceipts(null, null, null, startDate, endDate, null);

        StringBuilder sb = new StringBuilder();
        sb.append("\uFEFF");
        sb.append("Receipt Number,Delivery Date,Supplier Name,DR Number,Invoice Number,Warehouse,Status,Total Amount,Item Count,Remarks\n");

        for (StockReceipt r : receipts) {
            sb.append(escapeCsv(r.getReceiptNumber())).append(",")
              .append(r.getDeliveryDate() != null ? r.getDeliveryDate().toString() : "").append(",")
              .append(escapeCsv(r.getSupplierName())).append(",")
              .append(escapeCsv(r.getDeliveryReceiptNumber())).append(",")
              .append(escapeCsv(r.getInvoiceNumber())).append(",")
              .append(escapeCsv(r.getWarehouse() != null ? r.getWarehouse().getWarehouseName() : "")).append(",")
              .append(r.getStatus()).append(",")
              .append(r.getTotalAmount() != null ? r.getTotalAmount() : BigDecimal.ZERO).append(",")
              .append(r.getItems() != null ? r.getItems().size() : 0).append(",")
              .append(escapeCsv(r.getRemarks())).append("\n");
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] exportIssuanceCsv(LocalDate startDate, LocalDate endDate) {
        List<StockIssuance> issuances = stockIssuanceRepository.searchIssuances(null, null, null, startDate, endDate, null);

        StringBuilder sb = new StringBuilder();
        sb.append("\uFEFF");
        sb.append("Issuance Number,Issuance Date,Issued To,Department,Issued By,Status,Item Count,Purpose,Remarks\n");

        for (StockIssuance iss : issuances) {
            String recipient = iss.getIssuedTo() != null
                    ? (iss.getIssuedTo().getFirstName() + " " + iss.getIssuedTo().getLastName()).trim() : "";
            String issuer = iss.getIssuedBy() != null
                    ? (iss.getIssuedBy().getFirstName() + " " + iss.getIssuedBy().getLastName()).trim() : "";
            String dept = iss.getDepartment() != null ? iss.getDepartment().getDeptName() : "";

            sb.append(escapeCsv(iss.getIssuanceNumber())).append(",")
              .append(iss.getIssuanceDate() != null ? iss.getIssuanceDate().toString() : "").append(",")
              .append(escapeCsv(recipient)).append(",")
              .append(escapeCsv(dept)).append(",")
              .append(escapeCsv(issuer)).append(",")
              .append(iss.getStatus()).append(",")
              .append(iss.getItems() != null ? iss.getItems().size() : 0).append(",")
              .append(escapeCsv(iss.getPurpose())).append(",")
              .append(escapeCsv(iss.getRemarks())).append("\n");
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
