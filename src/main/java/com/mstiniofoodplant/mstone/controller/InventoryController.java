package com.mstiniofoodplant.mstone.controller;

import com.mstiniofoodplant.mstone.dto.ApiResponse;
import com.mstiniofoodplant.mstone.dto.inventory.ItemAssetCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.ItemAssetUpdateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.ItemCategoryRequest;
import com.mstiniofoodplant.mstone.dto.inventory.ItemCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.ItemUpdateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.OpeningStockRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StorageLocationRequest;
import com.mstiniofoodplant.mstone.dto.inventory.UnitOfMeasureRequest;
import com.mstiniofoodplant.mstone.dto.inventory.WarehouseRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockReceiptCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockReceiptUpdateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockIssuanceCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockIssuanceLookupsResponse;
import com.mstiniofoodplant.mstone.dto.inventory.StockIssuanceUpdateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockReturnCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockTransferCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockTransferUpdateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.InventoryAdjustmentCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.InventoryAdjustmentUpdateRequest;
import com.mstiniofoodplant.mstone.enums.AdjustmentReason;
import com.mstiniofoodplant.mstone.enums.AdjustmentStatus;
import com.mstiniofoodplant.mstone.enums.AssetStatus;
import com.mstiniofoodplant.mstone.enums.InventoryMovementType;
import com.mstiniofoodplant.mstone.enums.StockIssuanceStatus;
import com.mstiniofoodplant.mstone.enums.StockReceiptStatus;
import com.mstiniofoodplant.mstone.enums.StockTransferStatus;
import com.mstiniofoodplant.mstone.enums.TrackingType;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.security.CurrentUserResolver;
import com.mstiniofoodplant.mstone.service.InventoryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;
    private final CurrentUserResolver currentUserResolver;

    public InventoryController(InventoryService inventoryService, CurrentUserResolver currentUserResolver) {
        this.inventoryService = inventoryService;
        this.currentUserResolver = currentUserResolver;
    }

    // =========================================================================
    // 1. ITEM CATEGORIES
    // =========================================================================

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse> getCategories(
            HttpServletRequest request,
            @RequestParam(required = false) Boolean activeOnly) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing item categories");
            return ResponseEntity.ok(new ApiResponse(true, "Item categories retrieved successfully",
                    inventoryService.getAllCategories(activeOnly)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/categories/{id}")
    public ResponseEntity<ApiResponse> getCategory(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing category details");
            return ResponseEntity.ok(new ApiResponse(true, "Item category retrieved successfully",
                    inventoryService.getCategoryById(id)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/categories")
    public ResponseEntity<ApiResponse> createCategory(
            HttpServletRequest request,
            @Valid @RequestBody ItemCategoryRequest categoryRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Creating item category");
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(true, "Item category created successfully",
                    inventoryService.createCategory(categoryRequest)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<ApiResponse> updateCategory(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody ItemCategoryRequest categoryRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Updating item category");
            return ResponseEntity.ok(new ApiResponse(true, "Item category updated successfully",
                    inventoryService.updateCategory(id, categoryRequest)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<ApiResponse> deleteCategory(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Deleting item category");
            inventoryService.deleteCategory(id);
            return ResponseEntity.ok(new ApiResponse(true, "Item category deleted successfully", null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    // =========================================================================
    // 2. UNITS OF MEASURE
    // =========================================================================

    @GetMapping("/units")
    public ResponseEntity<ApiResponse> getUnits(
            HttpServletRequest request,
            @RequestParam(required = false) Boolean activeOnly) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing units of measure");
            return ResponseEntity.ok(new ApiResponse(true, "Units of measure retrieved successfully",
                    inventoryService.getAllUnits(activeOnly)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/units/{id}")
    public ResponseEntity<ApiResponse> getUnit(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing unit of measure");
            return ResponseEntity.ok(new ApiResponse(true, "Unit of measure retrieved successfully",
                    inventoryService.getUnitById(id)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/units")
    public ResponseEntity<ApiResponse> createUnit(
            HttpServletRequest request,
            @Valid @RequestBody UnitOfMeasureRequest unitRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Creating unit of measure");
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(true, "Unit of measure created successfully",
                    inventoryService.createUnit(unitRequest)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/units/{id}")
    public ResponseEntity<ApiResponse> updateUnit(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody UnitOfMeasureRequest unitRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Updating unit of measure");
            return ResponseEntity.ok(new ApiResponse(true, "Unit of measure updated successfully",
                    inventoryService.updateUnit(id, unitRequest)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @DeleteMapping("/units/{id}")
    public ResponseEntity<ApiResponse> deleteUnit(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Deleting unit of measure");
            inventoryService.deleteUnit(id);
            return ResponseEntity.ok(new ApiResponse(true, "Unit of measure deleted successfully", null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    // =========================================================================
    // 3. WAREHOUSES & LOCATIONS
    // =========================================================================

    @GetMapping("/warehouses")
    public ResponseEntity<ApiResponse> getWarehouses(
            HttpServletRequest request,
            @RequestParam(required = false) Boolean activeOnly) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing warehouses");
            return ResponseEntity.ok(new ApiResponse(true, "Warehouses retrieved successfully",
                    inventoryService.getAllWarehouses(activeOnly)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/warehouses/{id}")
    public ResponseEntity<ApiResponse> getWarehouse(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing warehouse");
            return ResponseEntity.ok(new ApiResponse(true, "Warehouse retrieved successfully",
                    inventoryService.getWarehouseById(id)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/warehouses")
    public ResponseEntity<ApiResponse> createWarehouse(
            HttpServletRequest request,
            @Valid @RequestBody WarehouseRequest warehouseRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Creating warehouse");
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(true, "Warehouse created successfully",
                    inventoryService.createWarehouse(warehouseRequest)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/warehouses/{id}")
    public ResponseEntity<ApiResponse> updateWarehouse(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody WarehouseRequest warehouseRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Updating warehouse");
            return ResponseEntity.ok(new ApiResponse(true, "Warehouse updated successfully",
                    inventoryService.updateWarehouse(id, warehouseRequest)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @DeleteMapping("/warehouses/{id}")
    public ResponseEntity<ApiResponse> deleteWarehouse(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Deleting warehouse");
            inventoryService.deleteWarehouse(id);
            return ResponseEntity.ok(new ApiResponse(true, "Warehouse deleted successfully", null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/locations")
    public ResponseEntity<ApiResponse> getLocations(
            HttpServletRequest request,
            @RequestParam(required = false) UUID warehouseId,
            @RequestParam(required = false) Boolean activeOnly) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing storage locations");
            return ResponseEntity.ok(new ApiResponse(true, "Storage locations retrieved successfully",
                    inventoryService.getAllLocations(warehouseId, activeOnly)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/locations/{id}")
    public ResponseEntity<ApiResponse> getLocation(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing storage location");
            return ResponseEntity.ok(new ApiResponse(true, "Storage location retrieved successfully",
                    inventoryService.getLocationById(id)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/locations")
    public ResponseEntity<ApiResponse> createLocation(
            HttpServletRequest request,
            @Valid @RequestBody StorageLocationRequest locationRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Creating storage location");
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(true, "Storage location created successfully",
                    inventoryService.createLocation(locationRequest)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/locations/{id}")
    public ResponseEntity<ApiResponse> updateLocation(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody StorageLocationRequest locationRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Updating storage location");
            return ResponseEntity.ok(new ApiResponse(true, "Storage location updated successfully",
                    inventoryService.updateLocation(id, locationRequest)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @DeleteMapping("/locations/{id}")
    public ResponseEntity<ApiResponse> deleteLocation(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Deleting storage location");
            inventoryService.deleteLocation(id);
            return ResponseEntity.ok(new ApiResponse(true, "Storage location deleted successfully", null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    // =========================================================================
    // 4. ITEM MASTERLIST
    // =========================================================================

    @GetMapping("/items")
    public ResponseEntity<ApiResponse> getItems(
            HttpServletRequest request,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) TrackingType trackingType,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean lowStockOnly) {
        try {
            currentUserResolver.requireInventoryItemMasterlistReadAccess(request, "Listing inventory items");
            return ResponseEntity.ok(new ApiResponse(true, "Inventory items retrieved successfully",
                    inventoryService.searchItems(categoryId, trackingType, isActive, search, lowStockOnly)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/items/paged")
    public ResponseEntity<ApiResponse> getItemsPaged(
            HttpServletRequest request,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) TrackingType trackingType,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean lowStockOnly,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "50") Integer size,
            @RequestParam(defaultValue = "itemCode") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        try {
            currentUserResolver.requireInventoryItemMasterlistReadAccess(request, "Listing inventory items");
            return ResponseEntity.ok(new ApiResponse(true, "Inventory items retrieved successfully",
                    inventoryService.searchItemsPaged(
                            categoryId, trackingType, isActive, search, lowStockOnly, page, size, sortBy, sortDir)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/items/{id}")
    public ResponseEntity<ApiResponse> getItem(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryItemMasterlistReadAccess(request, "Viewing inventory item");
            return ResponseEntity.ok(new ApiResponse(true, "Inventory item retrieved successfully",
                    inventoryService.getItemById(id)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/items")
    public ResponseEntity<ApiResponse> createItem(
            HttpServletRequest request,
            @Valid @RequestBody ItemCreateRequest createRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Creating inventory item");
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(true, "Inventory item created successfully",
                    inventoryService.createItem(createRequest)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/items/{id}")
    public ResponseEntity<ApiResponse> updateItem(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody ItemUpdateRequest updateRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Updating inventory item");
            return ResponseEntity.ok(new ApiResponse(true, "Inventory item updated successfully",
                    inventoryService.updateItem(id, updateRequest)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<ApiResponse> deleteItem(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Deleting inventory item");
            inventoryService.deleteItem(id);
            return ResponseEntity.ok(new ApiResponse(true, "Inventory item deactivated successfully", null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    // =========================================================================
    // 5. ITEM ASSETS (INDIVIDUAL ASSETS & EQUIPMENT)
    // =========================================================================

    @GetMapping("/assets")
    public ResponseEntity<ApiResponse> getAssets(
            HttpServletRequest request,
            @RequestParam(required = false) UUID itemId,
            @RequestParam(required = false) AssetStatus status,
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) UUID locationId,
            @RequestParam(required = false) String search) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Listing item assets");
            return ResponseEntity.ok(new ApiResponse(true, "Item assets retrieved successfully",
                    inventoryService.searchAssets(itemId, status, employeeId, locationId, search)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/assets/{id}")
    public ResponseEntity<ApiResponse> getAsset(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing item asset");
            return ResponseEntity.ok(new ApiResponse(true, "Item asset retrieved successfully",
                    inventoryService.getAssetById(id)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/assets")
    public ResponseEntity<ApiResponse> createAsset(
            HttpServletRequest request,
            @Valid @RequestBody ItemAssetCreateRequest assetRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Creating item asset");
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(true, "Item asset created successfully",
                    inventoryService.createAsset(assetRequest)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/assets/{id}")
    public ResponseEntity<ApiResponse> updateAsset(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody ItemAssetUpdateRequest assetRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Updating item asset");
            return ResponseEntity.ok(new ApiResponse(true, "Item asset updated successfully",
                    inventoryService.updateAsset(id, assetRequest)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @DeleteMapping("/assets/{id}")
    public ResponseEntity<ApiResponse> deleteAsset(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Deleting item asset");
            inventoryService.deleteAsset(id);
            return ResponseEntity.ok(new ApiResponse(true, "Item asset deleted successfully", null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    // =========================================================================
    // 6. INVENTORY BALANCES & STOCK MOVEMENTS
    // =========================================================================

    @GetMapping("/balances")
    public ResponseEntity<ApiResponse> getBalances(
            HttpServletRequest request,
            @RequestParam(required = false) UUID itemId,
            @RequestParam(required = false) UUID locationId,
            @RequestParam(required = false) UUID warehouseId) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing inventory balances");
            return ResponseEntity.ok(new ApiResponse(true, "Inventory balances retrieved successfully",
                    inventoryService.searchBalances(itemId, locationId, warehouseId)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/balances/low-stock")
    public ResponseEntity<ApiResponse> getLowStockAlerts(HttpServletRequest request) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing low stock alerts");
            return ResponseEntity.ok(new ApiResponse(true, "Low stock items retrieved successfully",
                    inventoryService.getLowStockBalances()));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/balances/opening-stock")
    public ResponseEntity<ApiResponse> initializeOpeningStock(
            HttpServletRequest request,
            @Valid @RequestBody OpeningStockRequest stockRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Initializing opening stock");
            Employees currentEmployee = null;
            try {
                currentEmployee = currentUserResolver.resolveCurrentEmployee(request);
            } catch (Exception ignored) {
                // Allows superuser or service account if no employee linked
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(true, "Opening stock recorded successfully",
                    inventoryService.initializeOpeningStock(stockRequest, currentEmployee)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/movements")
    public ResponseEntity<ApiResponse> getMovements(
            HttpServletRequest request,
            @RequestParam(required = false) UUID itemId,
            @RequestParam(required = false) InventoryMovementType movementType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing stock movements");
            return ResponseEntity.ok(new ApiResponse(true, "Inventory movements retrieved successfully",
                    inventoryService.searchMovements(itemId, movementType, startDate, endDate)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    // =========================================================================
    // 7. STOCK RECEIVING (PHASE 2)
    // =========================================================================

    @GetMapping("/receipts")
    public ResponseEntity<ApiResponse> getReceipts(
            HttpServletRequest request,
            @RequestParam(required = false) StockReceiptStatus status,
            @RequestParam(required = false) UUID warehouseId,
            @RequestParam(required = false) String supplierName,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String search) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing stock receipts");
            return ResponseEntity.ok(new ApiResponse(true, "Stock receipts retrieved successfully",
                    inventoryService.searchStockReceipts(status, warehouseId, supplierName, startDate, endDate, search)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/receipts/paged")
    public ResponseEntity<ApiResponse> getReceiptsPaged(
            HttpServletRequest request,
            @RequestParam(required = false) StockReceiptStatus status,
            @RequestParam(required = false) UUID warehouseId,
            @RequestParam(required = false) String supplierName,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "deliveryDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing stock receipts");
            return ResponseEntity.ok(new ApiResponse(true, "Stock receipts retrieved successfully",
                    inventoryService.searchStockReceiptsPaged(
                            status, warehouseId, supplierName, startDate, endDate, search,
                            page, size, sortBy, sortDir)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/receipts/{id}")
    public ResponseEntity<ApiResponse> getReceipt(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing stock receipt details");
            return ResponseEntity.ok(new ApiResponse(true, "Stock receipt retrieved successfully",
                    inventoryService.getStockReceiptById(id)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/receipts")
    public ResponseEntity<ApiResponse> createReceipt(
            HttpServletRequest request,
            @Valid @RequestBody StockReceiptCreateRequest createRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Creating stock receipt");
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(true, "Stock receipt created successfully as draft",
                    inventoryService.createStockReceipt(createRequest)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/receipts/{id}")
    public ResponseEntity<ApiResponse> updateReceipt(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody StockReceiptUpdateRequest updateRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Updating stock receipt");
            return ResponseEntity.ok(new ApiResponse(true, "Stock receipt updated successfully",
                    inventoryService.updateStockReceipt(id, updateRequest)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/receipts/{id}/confirm")
    public ResponseEntity<ApiResponse> confirmReceipt(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Confirming stock receipt");
            Employees confirmingEmployee = null;
            try {
                confirmingEmployee = currentUserResolver.resolveCurrentEmployee(request);
            } catch (Exception ignored) {
            }
            return ResponseEntity.ok(new ApiResponse(true, "Stock receipt confirmed and inventory balances updated successfully",
                    inventoryService.confirmStockReceipt(id, confirmingEmployee)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/receipts/{id}/cancel")
    public ResponseEntity<ApiResponse> cancelReceipt(
            HttpServletRequest request,
            @PathVariable UUID id,
            @RequestParam(required = false) String reason) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Cancelling stock receipt");
            return ResponseEntity.ok(new ApiResponse(true, "Stock receipt cancelled successfully",
                    inventoryService.cancelStockReceipt(id, reason)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @DeleteMapping("/receipts/{id}")
    public ResponseEntity<ApiResponse> deleteReceipt(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Deleting stock receipt");
            inventoryService.deleteStockReceipt(id);
            return ResponseEntity.ok(new ApiResponse(true, "Stock receipt deleted successfully", null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    // =========================================================================
    // 8. STOCK ISSUANCE & EMPLOYEE ACCOUNTABILITY (PHASE 3)
    // =========================================================================

    @GetMapping("/issuances/lookups")
    public ResponseEntity<ApiResponse> getStockIssuanceLookups(HttpServletRequest request) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing stock issuance employee and department options");
            StockIssuanceLookupsResponse lookups = inventoryService.getStockIssuanceLookups();
            return ResponseEntity.ok(new ApiResponse(true, "Stock issuance options retrieved successfully", lookups));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/issuances")
    public ResponseEntity<ApiResponse> getIssuances(
            HttpServletRequest request,
            @RequestParam(required = false) StockIssuanceStatus status,
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String search) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing stock issuances");
            return ResponseEntity.ok(new ApiResponse(true, "Stock issuances retrieved successfully",
                    inventoryService.searchStockIssuances(status, employeeId, departmentId, startDate, endDate, search)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/issuances/{id}")
    public ResponseEntity<ApiResponse> getIssuance(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing stock issuance details");
            return ResponseEntity.ok(new ApiResponse(true, "Stock issuance retrieved successfully",
                    inventoryService.getStockIssuanceById(id)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/issuances")
    public ResponseEntity<ApiResponse> createIssuance(
            HttpServletRequest request,
            @Valid @RequestBody StockIssuanceCreateRequest createRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Creating stock issuance");
            Employees issuer = null;
            try {
                issuer = currentUserResolver.resolveCurrentEmployee(request);
            } catch (Exception ignored) {
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(true, "Stock issuance draft created successfully",
                    inventoryService.createStockIssuance(createRequest, issuer)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/issuances/{id}")
    public ResponseEntity<ApiResponse> updateIssuance(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody StockIssuanceUpdateRequest updateRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Updating stock issuance");
            return ResponseEntity.ok(new ApiResponse(true, "Stock issuance updated successfully",
                    inventoryService.updateStockIssuance(id, updateRequest)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/issuances/{id}/confirm")
    public ResponseEntity<ApiResponse> confirmIssuance(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Confirming stock issuance");
            Employees confirmer = null;
            try {
                confirmer = currentUserResolver.resolveCurrentEmployee(request);
            } catch (Exception ignored) {
            }
            return ResponseEntity.ok(new ApiResponse(true, "Stock issuance confirmed, stock deducted, and assets assigned successfully",
                    inventoryService.confirmStockIssuance(id, confirmer)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/issuances/{id}/cancel")
    public ResponseEntity<ApiResponse> cancelIssuance(
            HttpServletRequest request,
            @PathVariable UUID id,
            @RequestParam(required = false) String reason) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Cancelling stock issuance");
            return ResponseEntity.ok(new ApiResponse(true, "Stock issuance cancelled successfully",
                    inventoryService.cancelStockIssuance(id, reason)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @DeleteMapping("/issuances/{id}")
    public ResponseEntity<ApiResponse> deleteIssuance(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Deleting stock issuance");
            inventoryService.deleteStockIssuance(id);
            return ResponseEntity.ok(new ApiResponse(true, "Draft stock issuance deleted successfully", null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    // =========================================================================
    // 9. STOCK RETURNS & CONDITION MONITORING (PHASE 3)
    // =========================================================================

    @GetMapping("/returns")
    public ResponseEntity<ApiResponse> getReturns(
            HttpServletRequest request,
            @RequestParam(required = false) UUID issuanceId,
            @RequestParam(required = false) UUID returnedByEmployeeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String search) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing stock returns");
            return ResponseEntity.ok(new ApiResponse(true, "Stock returns retrieved successfully",
                    inventoryService.searchStockReturns(issuanceId, returnedByEmployeeId, startDate, endDate, search)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/returns/{id}")
    public ResponseEntity<ApiResponse> getReturn(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing stock return details");
            return ResponseEntity.ok(new ApiResponse(true, "Stock return retrieved successfully",
                    inventoryService.getStockReturnById(id)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/returns")
    public ResponseEntity<ApiResponse> createReturn(
            HttpServletRequest request,
            @Valid @RequestBody StockReturnCreateRequest createRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Recording stock return");
            Employees receiver = null;
            try {
                receiver = currentUserResolver.resolveCurrentEmployee(request);
            } catch (Exception ignored) {
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(true, "Stock return processed successfully",
                    inventoryService.createStockReturn(createRequest, receiver)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    // =========================================================================
    // 10. EMPLOYEE ASSET ACCOUNTABILITY (PHASE 3)
    // =========================================================================

    @GetMapping("/issuances/employee/{employeeId}/active-assets")
    public ResponseEntity<ApiResponse> getEmployeeActiveAssets(
            HttpServletRequest request,
            @PathVariable UUID employeeId) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing employee active equipment assignments");
            return ResponseEntity.ok(new ApiResponse(true, "Active employee assets retrieved successfully",
                    inventoryService.getActiveAssetsByEmployee(employeeId)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/issuances/employee/{employeeId}/history")
    public ResponseEntity<ApiResponse> getEmployeeIssuanceHistory(
            HttpServletRequest request,
            @PathVariable UUID employeeId) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing employee issuance history");
            return ResponseEntity.ok(new ApiResponse(true, "Employee issuance history retrieved successfully",
                    inventoryService.getIssuanceHistoryByEmployee(employeeId)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    // =========================================================================
    // 11. STOCK TRANSFERS (PHASE 4)
    // =========================================================================

    @GetMapping("/transfers")
    public ResponseEntity<ApiResponse> getTransfers(
            HttpServletRequest request,
            @RequestParam(required = false) StockTransferStatus status,
            @RequestParam(required = false) UUID sourceWarehouseId,
            @RequestParam(required = false) UUID destinationWarehouseId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String search) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing stock transfers");
            return ResponseEntity.ok(new ApiResponse(true, "Stock transfers retrieved successfully",
                    inventoryService.searchStockTransfers(status, sourceWarehouseId, destinationWarehouseId, startDate, endDate, search)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/transfers/{id}")
    public ResponseEntity<ApiResponse> getTransfer(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing stock transfer details");
            return ResponseEntity.ok(new ApiResponse(true, "Stock transfer retrieved successfully",
                    inventoryService.getStockTransferById(id)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/transfers")
    public ResponseEntity<ApiResponse> createTransfer(
            HttpServletRequest request,
            @Valid @RequestBody StockTransferCreateRequest createRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Creating stock transfer");
            Employees creator = null;
            try {
                creator = currentUserResolver.resolveCurrentEmployee(request);
            } catch (Exception ignored) {
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(true, "Stock transfer draft created successfully",
                    inventoryService.createStockTransfer(createRequest, creator)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/transfers/{id}")
    public ResponseEntity<ApiResponse> updateTransfer(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody StockTransferUpdateRequest updateRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Updating stock transfer");
            return ResponseEntity.ok(new ApiResponse(true, "Stock transfer updated successfully",
                    inventoryService.updateStockTransfer(id, updateRequest)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/transfers/{id}/confirm")
    public ResponseEntity<ApiResponse> confirmTransfer(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Confirming stock transfer");
            Employees confirmer = null;
            try {
                confirmer = currentUserResolver.resolveCurrentEmployee(request);
            } catch (Exception ignored) {
            }
            return ResponseEntity.ok(new ApiResponse(true, "Stock transfer confirmed and inventory moved successfully",
                    inventoryService.confirmStockTransfer(id, confirmer)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/transfers/{id}/cancel")
    public ResponseEntity<ApiResponse> cancelTransfer(
            HttpServletRequest request,
            @PathVariable UUID id,
            @RequestParam(required = false) String reason) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Cancelling stock transfer");
            return ResponseEntity.ok(new ApiResponse(true, "Stock transfer cancelled successfully",
                    inventoryService.cancelStockTransfer(id, reason)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @DeleteMapping("/transfers/{id}")
    public ResponseEntity<ApiResponse> deleteTransfer(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Deleting stock transfer");
            inventoryService.deleteStockTransfer(id);
            return ResponseEntity.ok(new ApiResponse(true, "Draft stock transfer deleted successfully", null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    // =========================================================================
    // 12. INVENTORY ADJUSTMENTS & PHYSICAL COUNT (PHASE 4)
    // =========================================================================

    @GetMapping("/adjustments")
    public ResponseEntity<ApiResponse> getAdjustments(
            HttpServletRequest request,
            @RequestParam(required = false) AdjustmentStatus status,
            @RequestParam(required = false) UUID warehouseId,
            @RequestParam(required = false) AdjustmentReason reason,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String search) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing inventory adjustments");
            return ResponseEntity.ok(new ApiResponse(true, "Inventory adjustments retrieved successfully",
                    inventoryService.searchInventoryAdjustments(status, warehouseId, reason, startDate, endDate, search)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/adjustments/{id}")
    public ResponseEntity<ApiResponse> getAdjustment(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing inventory adjustment details");
            return ResponseEntity.ok(new ApiResponse(true, "Inventory adjustment retrieved successfully",
                    inventoryService.getInventoryAdjustmentById(id)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/adjustments")
    public ResponseEntity<ApiResponse> createAdjustment(
            HttpServletRequest request,
            @Valid @RequestBody InventoryAdjustmentCreateRequest createRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Creating inventory adjustment");
            Employees creator = null;
            try {
                creator = currentUserResolver.resolveCurrentEmployee(request);
            } catch (Exception ignored) {
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse(true, "Inventory adjustment draft created successfully",
                    inventoryService.createInventoryAdjustment(createRequest, creator)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/adjustments/{id}")
    public ResponseEntity<ApiResponse> updateAdjustment(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody InventoryAdjustmentUpdateRequest updateRequest) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Updating inventory adjustment");
            return ResponseEntity.ok(new ApiResponse(true, "Inventory adjustment updated successfully",
                    inventoryService.updateInventoryAdjustment(id, updateRequest)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/adjustments/{id}/approve")
    public ResponseEntity<ApiResponse> approveAdjustment(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Approving inventory adjustment");
            Employees approver = null;
            try {
                approver = currentUserResolver.resolveCurrentEmployee(request);
            } catch (Exception ignored) {
            }
            return ResponseEntity.ok(new ApiResponse(true, "Inventory adjustment approved and balances reconciled successfully",
                    inventoryService.approveInventoryAdjustment(id, approver)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/adjustments/{id}/cancel")
    public ResponseEntity<ApiResponse> cancelAdjustment(
            HttpServletRequest request,
            @PathVariable UUID id,
            @RequestParam(required = false) String reason) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Cancelling inventory adjustment");
            return ResponseEntity.ok(new ApiResponse(true, "Inventory adjustment cancelled successfully",
                    inventoryService.cancelInventoryAdjustment(id, reason)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @DeleteMapping("/adjustments/{id}")
    public ResponseEntity<ApiResponse> deleteAdjustment(
            HttpServletRequest request,
            @PathVariable UUID id) {
        try {
            currentUserResolver.requireInventoryManageAccess(request, "Deleting inventory adjustment");
            inventoryService.deleteInventoryAdjustment(id);
            return ResponseEntity.ok(new ApiResponse(true, "Draft inventory adjustment deleted successfully", null));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    // =========================================================================
    // 13. DASHBOARD & REPORTS (PHASE 5)
    // =========================================================================

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse> getDashboard(HttpServletRequest request) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing inventory dashboard");
            return ResponseEntity.ok(new ApiResponse(true, "Inventory dashboard data retrieved successfully",
                    inventoryService.getInventoryDashboard()));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/dashboard/low-stock-alerts")
    public ResponseEntity<ApiResponse> getLowStockAlerts(
            HttpServletRequest request,
            @RequestParam(required = false) String alertLevel) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing low stock alerts");
            return ResponseEntity.ok(new ApiResponse(true, "Low stock alerts retrieved successfully",
                    inventoryService.getLowStockAlerts(alertLevel)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/reports/valuation")
    public ResponseEntity<ApiResponse> getValuationReport(HttpServletRequest request) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing inventory valuation report");
            return ResponseEntity.ok(new ApiResponse(true, "Inventory valuation report retrieved successfully",
                    inventoryService.getInventoryValuationReport()));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/reports/accountability")
    public ResponseEntity<ApiResponse> getAssetAccountabilityReport(
            HttpServletRequest request,
            @RequestParam(required = false) UUID departmentId) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Viewing asset accountability report");
            return ResponseEntity.ok(new ApiResponse(true, "Asset accountability report retrieved successfully",
                    inventoryService.getAssetAccountabilityReport(departmentId)));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    // =========================================================================
    // 14. EXCEL / CSV EXPORTS (PHASE 5)
    // =========================================================================

    @GetMapping("/reports/export/valuation")
    public ResponseEntity<?> exportValuationReport(HttpServletRequest request) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Exporting inventory valuation report");
            byte[] csvBytes = inventoryService.exportValuationCsv();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"inventory-valuation.csv\"")
                    .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                    .body(csvBytes);
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/reports/export/movements")
    public ResponseEntity<?> exportMovementsReport(
            HttpServletRequest request,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) InventoryMovementType movementType) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Exporting inventory movements report");
            byte[] csvBytes = inventoryService.exportMovementsCsv(startDate, endDate, movementType);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"inventory-movements.csv\"")
                    .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                    .body(csvBytes);
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/reports/export/receiving")
    public ResponseEntity<?> exportReceivingReport(
            HttpServletRequest request,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Exporting receiving report");
            byte[] csvBytes = inventoryService.exportReceivingCsv(startDate, endDate);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"receiving-report.csv\"")
                    .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                    .body(csvBytes);
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/reports/export/issuance")
    public ResponseEntity<?> exportIssuanceReport(
            HttpServletRequest request,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        try {
            currentUserResolver.requireInventoryViewAccess(request, "Exporting issuance report");
            byte[] csvBytes = inventoryService.exportIssuanceCsv(startDate, endDate);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"issuance-report.csv\"")
                    .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                    .body(csvBytes);
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse(false, e.getMessage()));
        }
    }
}
