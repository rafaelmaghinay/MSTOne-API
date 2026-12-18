package com.mstiniofoodplant.mstone.service;

import com.mstiniofoodplant.mstone.dto.inventory.ItemAssetCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.ItemAssetResponse;
import com.mstiniofoodplant.mstone.dto.inventory.ItemCategoryRequest;
import com.mstiniofoodplant.mstone.dto.inventory.ItemCategoryResponse;
import com.mstiniofoodplant.mstone.dto.inventory.ItemCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.ItemResponse;
import com.mstiniofoodplant.mstone.dto.inventory.OpeningStockRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StorageLocationRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StorageLocationResponse;
import com.mstiniofoodplant.mstone.dto.inventory.UnitOfMeasureRequest;
import com.mstiniofoodplant.mstone.dto.inventory.UnitOfMeasureResponse;
import com.mstiniofoodplant.mstone.dto.inventory.WarehouseRequest;
import com.mstiniofoodplant.mstone.dto.inventory.WarehouseResponse;
import com.mstiniofoodplant.mstone.enums.AssetCondition;
import com.mstiniofoodplant.mstone.enums.AssetStatus;
import com.mstiniofoodplant.mstone.enums.TrackingType;
import com.mstiniofoodplant.mstone.model.Employees;
import com.mstiniofoodplant.mstone.model.Department;
import com.mstiniofoodplant.mstone.model.InventoryBalance;
import com.mstiniofoodplant.mstone.model.InventoryMovement;
import com.mstiniofoodplant.mstone.model.Item;
import com.mstiniofoodplant.mstone.model.ItemAsset;
import com.mstiniofoodplant.mstone.model.ItemCategory;
import com.mstiniofoodplant.mstone.model.StorageLocation;
import com.mstiniofoodplant.mstone.model.UnitOfMeasure;
import com.mstiniofoodplant.mstone.model.Warehouse;
import com.mstiniofoodplant.mstone.dto.inventory.StockReceiptCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockReceiptItemRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockReceiptResponse;
import com.mstiniofoodplant.mstone.dto.inventory.StockReceiptUpdateRequest;
import com.mstiniofoodplant.mstone.enums.StockReceiptStatus;
import com.mstiniofoodplant.mstone.model.StockReceipt;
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
import com.mstiniofoodplant.mstone.dto.inventory.StockIssuanceCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockIssuanceItemRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockIssuanceResponse;
import com.mstiniofoodplant.mstone.dto.inventory.StockReturnCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockReturnItemRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockReturnResponse;
import com.mstiniofoodplant.mstone.enums.StockIssuanceStatus;
import com.mstiniofoodplant.mstone.model.StockIssuance;
import com.mstiniofoodplant.mstone.model.StockIssuanceItem;
import com.mstiniofoodplant.mstone.model.StockReturn;
import com.mstiniofoodplant.mstone.repository.DepartmentRepository;
import com.mstiniofoodplant.mstone.repository.InventoryAdjustmentItemRepository;
import com.mstiniofoodplant.mstone.repository.InventoryAdjustmentRepository;
import com.mstiniofoodplant.mstone.repository.StockIssuanceItemRepository;
import com.mstiniofoodplant.mstone.repository.StockIssuanceRepository;
import com.mstiniofoodplant.mstone.repository.StockReturnItemRepository;
import com.mstiniofoodplant.mstone.repository.StockReturnRepository;
import com.mstiniofoodplant.mstone.repository.StockTransferItemRepository;
import com.mstiniofoodplant.mstone.repository.StockTransferRepository;
import com.mstiniofoodplant.mstone.dto.inventory.InventoryAdjustmentCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.InventoryAdjustmentItemRequest;
import com.mstiniofoodplant.mstone.dto.inventory.InventoryAdjustmentResponse;
import com.mstiniofoodplant.mstone.dto.inventory.StockTransferCreateRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockTransferItemRequest;
import com.mstiniofoodplant.mstone.dto.inventory.StockTransferResponse;
import com.mstiniofoodplant.mstone.enums.AdjustmentReason;
import com.mstiniofoodplant.mstone.enums.AdjustmentStatus;
import com.mstiniofoodplant.mstone.enums.StockTransferStatus;
import com.mstiniofoodplant.mstone.model.InventoryAdjustment;
import com.mstiniofoodplant.mstone.model.InventoryAdjustmentItem;
import com.mstiniofoodplant.mstone.model.StockTransfer;
import com.mstiniofoodplant.mstone.model.StockTransferItem;
import com.mstiniofoodplant.mstone.dto.PagedResponse;
import com.mstiniofoodplant.mstone.dto.inventory.AssetAccountabilityReportResponse;
import com.mstiniofoodplant.mstone.dto.inventory.InventoryDashboardResponse;
import com.mstiniofoodplant.mstone.dto.inventory.InventoryValuationResponse;
import com.mstiniofoodplant.mstone.dto.inventory.LowStockAlertItemResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private ItemCategoryRepository itemCategoryRepository;

    @Mock
    private UnitOfMeasureRepository unitOfMeasureRepository;

    @Mock
    private WarehouseRepository warehouseRepository;

    @Mock
    private StorageLocationRepository storageLocationRepository;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ItemAssetRepository itemAssetRepository;

    @Mock
    private InventoryBalanceRepository inventoryBalanceRepository;

    @Mock
    private InventoryMovementRepository inventoryMovementRepository;

    @Mock
    private EmployeesRepository employeesRepository;

    @Mock
    private StockReceiptRepository stockReceiptRepository;

    @Mock
    private StockReceiptItemRepository stockReceiptItemRepository;

    @Mock
    private StockReceiptAssetRepository stockReceiptAssetRepository;

    @Mock
    private StockIssuanceRepository stockIssuanceRepository;

    @Mock
    private StockIssuanceItemRepository stockIssuanceItemRepository;

    @Mock
    private StockReturnRepository stockReturnRepository;

    @Mock
    private StockReturnItemRepository stockReturnItemRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private StockTransferRepository stockTransferRepository;

    @Mock
    private StockTransferItemRepository stockTransferItemRepository;

    @Mock
    private InventoryAdjustmentRepository inventoryAdjustmentRepository;

    @Mock
    private InventoryAdjustmentItemRepository inventoryAdjustmentItemRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private UUID categoryId;
    private UUID unitId;
    private UUID warehouseId;
    private UUID locationId;
    private UUID itemId;
    private UUID assetId;
    private Employees employee;

    @BeforeEach
    void setUp() {
        categoryId = UUID.randomUUID();
        unitId = UUID.randomUUID();
        warehouseId = UUID.randomUUID();
        locationId = UUID.randomUUID();
        itemId = UUID.randomUUID();
        assetId = UUID.randomUUID();

        employee = new Employees();
        employee.setId(UUID.randomUUID());
        employee.setFirstName("Juan");
        employee.setLastName("Dela Cruz");
    }

    @Test
    void getStockIssuanceLookups_ReturnsEmployeeAndDepartmentOptions() {
        employee.setEmployeeNumber("EMP-001");
        Department department = new Department();
        department.setId(UUID.randomUUID());
        department.setDeptName("Production");
        when(employeesRepository.findAll()).thenReturn(List.of(employee));
        when(departmentRepository.findAll()).thenReturn(List.of(department));

        var response = inventoryService.getStockIssuanceLookups();

        assertEquals(1, response.employees().size());
        assertEquals(employee.getId(), response.employees().get(0).id());
        assertEquals("EMP-001", response.employees().get(0).employeeNumber());
        assertEquals("Juan", response.employees().get(0).firstName());
        assertEquals("Dela Cruz", response.employees().get(0).lastName());
        assertEquals(1, response.departments().size());
        assertEquals(department.getId(), response.departments().get(0).id());
        assertEquals("Production", response.departments().get(0).deptName());
    }

    @Test
    void createCategory_Success() {
        ItemCategoryRequest request = new ItemCategoryRequest();
        request.setCategoryCode("CONSUMABLES");
        request.setCategoryName("Consumables");
        request.setDescription("Sanitizing supplies");

        when(itemCategoryRepository.existsByCategoryCodeIgnoreCase("CONSUMABLES")).thenReturn(false);
        when(itemCategoryRepository.save(any(ItemCategory.class))).thenAnswer(inv -> {
            ItemCategory c = inv.getArgument(0);
            c.setId(categoryId);
            return c;
        });

        ItemCategoryResponse response = inventoryService.createCategory(request);
        assertNotNull(response);
        assertEquals("CONSUMABLES", response.getCategoryCode());
        assertEquals("Consumables", response.getCategoryName());
    }

    @Test
    void createCategory_DuplicateCode_ThrowsException() {
        ItemCategoryRequest request = new ItemCategoryRequest();
        request.setCategoryCode("CONSUMABLES");
        request.setCategoryName("Consumables");

        when(itemCategoryRepository.existsByCategoryCodeIgnoreCase("CONSUMABLES")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> inventoryService.createCategory(request));
    }

    @Test
    void createUnit_Success() {
        UnitOfMeasureRequest request = new UnitOfMeasureRequest();
        request.setUnitCode("BOX");
        request.setUnitName("Box");
        request.setDescription("Box packaging");

        when(unitOfMeasureRepository.existsByUnitCodeIgnoreCase("BOX")).thenReturn(false);
        when(unitOfMeasureRepository.save(any(UnitOfMeasure.class))).thenAnswer(inv -> {
            UnitOfMeasure u = inv.getArgument(0);
            u.setId(unitId);
            return u;
        });

        UnitOfMeasureResponse response = inventoryService.createUnit(request);
        assertNotNull(response);
        assertEquals("BOX", response.getUnitCode());
    }

    @Test
    void createWarehouseAndLocation_Success() {
        WarehouseRequest whRequest = new WarehouseRequest();
        whRequest.setWarehouseCode("WH-MAIN");
        whRequest.setWarehouseName("Main Warehouse");

        Warehouse wh = new Warehouse("WH-MAIN", "Main Warehouse", "General storage");
        wh.setId(warehouseId);

        when(warehouseRepository.existsByWarehouseCodeIgnoreCase("WH-MAIN")).thenReturn(false);
        when(warehouseRepository.save(any(Warehouse.class))).thenReturn(wh);

        WarehouseResponse whResponse = inventoryService.createWarehouse(whRequest);
        assertNotNull(whResponse);
        assertEquals("WH-MAIN", whResponse.getWarehouseCode());

        StorageLocationRequest locRequest = new StorageLocationRequest();
        locRequest.setWarehouseId(warehouseId);
        locRequest.setLocationCode("LOC-RM-A");
        locRequest.setLocationName("Storage Room A");

        when(warehouseRepository.findById(warehouseId)).thenReturn(Optional.of(wh));
        when(storageLocationRepository.existsByLocationCodeIgnoreCase("LOC-RM-A")).thenReturn(false);
        when(storageLocationRepository.save(any(StorageLocation.class))).thenAnswer(inv -> {
            StorageLocation loc = inv.getArgument(0);
            loc.setId(locationId);
            return loc;
        });

        StorageLocationResponse locResponse = inventoryService.createLocation(locRequest);
        assertNotNull(locResponse);
        assertEquals("LOC-RM-A", locResponse.getLocationCode());
        assertEquals("WH-MAIN", locResponse.getWarehouseCode());
    }

    @Test
    void createItem_Success() {
        ItemCategory category = new ItemCategory("CONSUMABLES", "Consumables", "Cleaning supplies");
        category.setId(categoryId);
        UnitOfMeasure unit = new UnitOfMeasure("BOX", "Box", "Box unit");
        unit.setId(unitId);

        when(itemCategoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
        when(unitOfMeasureRepository.findById(unitId)).thenReturn(Optional.of(unit));
        when(itemRepository.existsByItemCodeIgnoreCase("ITM-GLV-001")).thenReturn(false);
        when(itemRepository.save(any(Item.class))).thenAnswer(inv -> {
            Item item = inv.getArgument(0);
            item.setId(itemId);
            return item;
        });

        ItemCreateRequest request = new ItemCreateRequest();
        request.setItemCode("ITM-GLV-001");
        request.setItemName("Disposable Gloves");
        request.setCategoryId(categoryId);
        request.setUnitId(unitId);
        request.setTrackingType(TrackingType.QUANTITY);
        request.setMinimumStock(new BigDecimal("20.00"));
        request.setReorderQuantity(new BigDecimal("50.00"));
        request.setUnitCost(new BigDecimal("150.00"));

        ItemResponse response = inventoryService.createItem(request);
        assertNotNull(response);
        assertEquals("ITM-GLV-001", response.getItemCode());
        assertEquals("Disposable Gloves", response.getItemName());
        assertEquals(TrackingType.QUANTITY, response.getTrackingType());
    }

    @Test
    void createAsset_Success() {
        Item item = new Item();
        item.setId(itemId);
        item.setItemCode("ITM-SCALE-001");
        item.setItemName("Digital Weighing Scale");
        item.setTrackingType(TrackingType.INDIVIDUAL);

        StorageLocation loc = new StorageLocation();
        loc.setId(locationId);
        loc.setLocationCode("LOC-EQ-STORAGE");

        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));
        when(itemAssetRepository.existsByAssetTagIgnoreCase("AST-2026-0015")).thenReturn(false);
        when(storageLocationRepository.findById(locationId)).thenReturn(Optional.of(loc));
        when(itemAssetRepository.save(any(ItemAsset.class))).thenAnswer(inv -> {
            ItemAsset a = inv.getArgument(0);
            a.setId(assetId);
            return a;
        });

        ItemAssetCreateRequest request = new ItemAssetCreateRequest();
        request.setItemId(itemId);
        request.setAssetTag("AST-2026-0015");
        request.setSerialNumber("SN-987654321");
        request.setBrand("CAS");
        request.setModel("SW-1");
        request.setCondition(AssetCondition.GOOD);
        request.setAssetStatus(AssetStatus.AVAILABLE);
        request.setCurrentLocationId(locationId);

        ItemAssetResponse response = inventoryService.createAsset(request);
        assertNotNull(response);
        assertEquals("AST-2026-0015", response.getAssetTag());
        assertEquals(AssetStatus.AVAILABLE, response.getAssetStatus());
    }

    @Test
    void initializeOpeningStock_UpdatesBalanceAndRecordsMovement() {
        Item item = new Item();
        item.setId(itemId);
        item.setItemCode("ITM-GLV-001");
        item.setItemName("Disposable Gloves");
        item.setUnitCost(new BigDecimal("150.00"));

        StorageLocation loc = new StorageLocation();
        loc.setId(locationId);
        loc.setLocationCode("LOC-RM-A");

        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));
        when(storageLocationRepository.findById(locationId)).thenReturn(Optional.of(loc));
        when(inventoryBalanceRepository.findByItemIdAndLocationId(itemId, locationId)).thenReturn(Optional.empty());
        when(inventoryBalanceRepository.save(any(InventoryBalance.class))).thenAnswer(inv -> inv.getArgument(0));

        OpeningStockRequest request = new OpeningStockRequest();
        request.setItemId(itemId);
        request.setLocationId(locationId);
        request.setQuantity(new BigDecimal("100.00"));
        request.setUnitCost(new BigDecimal("150.00"));
        request.setRemarks("Initial opening balance");

        Employees employee = new Employees();
        employee.setId(UUID.randomUUID());
        employee.setFirstName("Warehouse");
        employee.setLastName("Officer");

        var response = inventoryService.initializeOpeningStock(request, employee);

        assertNotNull(response);
        assertEquals(new BigDecimal("100.00"), response.getQuantityOnHand());
        assertEquals(new BigDecimal("100.00"), response.getQuantityAvailable());

        verify(inventoryBalanceRepository).save(any(InventoryBalance.class));
        verify(inventoryMovementRepository).save(any(InventoryMovement.class));
    }

    @Test
    void createStockReceipt_CreatesDraftWithoutUpdatingBalances() {
        Warehouse wh = new Warehouse();
        wh.setId(warehouseId);
        wh.setWarehouseCode("WH-MAIN");

        Item item = new Item();
        item.setId(itemId);
        item.setItemCode("ITM-GLV-001");
        item.setTrackingType(TrackingType.QUANTITY);

        StorageLocation loc = new StorageLocation();
        loc.setId(locationId);
        loc.setLocationCode("LOC-RM-A");

        when(warehouseRepository.findById(warehouseId)).thenReturn(Optional.of(wh));
        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));
        when(storageLocationRepository.findById(locationId)).thenReturn(Optional.of(loc));
        when(stockReceiptRepository.save(any(StockReceipt.class))).thenAnswer(inv -> {
            StockReceipt r = inv.getArgument(0);
            r.setId(UUID.randomUUID());
            return r;
        });

        StockReceiptCreateRequest request = new StockReceiptCreateRequest();
        request.setSupplierName("ABC Trading");
        request.setWarehouseId(warehouseId);
        request.setDeliveryDate(LocalDate.now());

        StockReceiptItemRequest itemReq = new StockReceiptItemRequest();
        itemReq.setItemId(itemId);
        itemReq.setLocationId(locationId);
        itemReq.setOrderedQuantity(new BigDecimal("100.00"));
        itemReq.setDeliveredQuantity(new BigDecimal("95.00"));
        itemReq.setAcceptedQuantity(new BigDecimal("90.00"));
        itemReq.setRejectedQuantity(new BigDecimal("5.00"));
        itemReq.setUnitCost(new BigDecimal("150.00"));
        request.setItems(List.of(itemReq));

        StockReceiptResponse response = inventoryService.createStockReceipt(request);

        assertNotNull(response);
        assertEquals("ABC Trading", response.getSupplierName());
        assertEquals(StockReceiptStatus.DRAFT, response.getStatus());
        assertEquals(new BigDecimal("13500.00"), response.getTotalAmount()); // 90 * 150 = 13500

        // Balances must NOT be updated upon creating draft
        verify(inventoryBalanceRepository, never()).save(any());
        verify(inventoryMovementRepository, never()).save(any());
    }

    @Test
    void confirmStockReceipt_UpdatesBalancesAndRecordsMovement() {
        StockReceipt receipt = new StockReceipt();
        receipt.setId(UUID.randomUUID());
        receipt.setReceiptNumber("GRN-2026-0001");
        receipt.setSupplierName("ABC Trading");
        receipt.setStatus(StockReceiptStatus.DRAFT);
        receipt.setDeliveryDate(LocalDate.now());

        Item item = new Item();
        item.setId(itemId);
        item.setItemCode("ITM-GLV-001");
        item.setTrackingType(TrackingType.QUANTITY);

        StorageLocation loc = new StorageLocation();
        loc.setId(locationId);
        loc.setLocationCode("LOC-RM-A");

        StockReceiptItem receiptItem = new StockReceiptItem();
        receiptItem.setId(UUID.randomUUID());
        receiptItem.setItem(item);
        receiptItem.setLocation(loc);
        receiptItem.setDeliveredQuantity(new BigDecimal("100.00"));
        receiptItem.setAcceptedQuantity(new BigDecimal("100.00"));
        receiptItem.setRejectedQuantity(BigDecimal.ZERO);
        receiptItem.setUnitCost(new BigDecimal("120.00"));
        receipt.addItem(receiptItem);

        when(stockReceiptRepository.findById(receipt.getId())).thenReturn(Optional.of(receipt));
        when(inventoryBalanceRepository.findByItemIdAndLocationId(itemId, locationId)).thenReturn(Optional.empty());
        when(inventoryBalanceRepository.save(any(InventoryBalance.class))).thenAnswer(inv -> inv.getArgument(0));
        when(stockReceiptRepository.save(any(StockReceipt.class))).thenAnswer(inv -> inv.getArgument(0));

        Employees employee = new Employees();
        employee.setId(UUID.randomUUID());
        employee.setFirstName("Juan");
        employee.setLastName("Dela Cruz");

        StockReceiptResponse response = inventoryService.confirmStockReceipt(receipt.getId(), employee);

        assertNotNull(response);
        assertEquals(StockReceiptStatus.RECEIVED, response.getStatus());
        assertNotNull(response.getConfirmedAt());

        ArgumentCaptor<InventoryBalance> balanceCaptor = ArgumentCaptor.forClass(InventoryBalance.class);
        verify(inventoryBalanceRepository).save(balanceCaptor.capture());
        assertEquals(new BigDecimal("100.00"), balanceCaptor.getValue().getQuantityOnHand());
        verify(inventoryMovementRepository).save(any(InventoryMovement.class));
    }

    @Test
    void cancelStockReceipt_CancelsDraft() {
        StockReceipt receipt = new StockReceipt();
        receipt.setId(UUID.randomUUID());
        receipt.setStatus(StockReceiptStatus.DRAFT);

        when(stockReceiptRepository.findById(receipt.getId())).thenReturn(Optional.of(receipt));
        when(stockReceiptRepository.save(any(StockReceipt.class))).thenAnswer(inv -> inv.getArgument(0));

        StockReceiptResponse response = inventoryService.cancelStockReceipt(receipt.getId(), "Wrong delivery");
        assertNotNull(response);
        assertEquals(StockReceiptStatus.CANCELLED, response.getStatus());
    }

    @Test
    void cancelStockReceipt_AlreadyConfirmed_ThrowsException() {
        StockReceipt receipt = new StockReceipt();
        receipt.setId(UUID.randomUUID());
        receipt.setStatus(StockReceiptStatus.RECEIVED);

        when(stockReceiptRepository.findById(receipt.getId())).thenReturn(Optional.of(receipt));

        assertThrows(IllegalArgumentException.class, () ->
                inventoryService.cancelStockReceipt(receipt.getId(), "Try cancel"));
    }

    @Test
    void searchStockReceipts_ReturnsReceiptsList() {
        StockReceipt receipt = new StockReceipt();
        receipt.setId(UUID.randomUUID());
        receipt.setReceiptNumber("GRN-2026-0001");
        receipt.setSupplierName("ABC Trading");
        receipt.setStatus(StockReceiptStatus.DRAFT);
        receipt.setDeliveryDate(LocalDate.now());

        when(stockReceiptRepository.searchReceipts(null, null, null, null, null, null))
                .thenReturn(List.of(receipt));

        List<StockReceiptResponse> result = inventoryService.searchStockReceipts(null, null, null, null, null, null);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("GRN-2026-0001", result.get(0).getReceiptNumber());
    }

    @Test
    void searchItems_ReturnsItemsList() {
        Item item = new Item();
        item.setId(UUID.randomUUID());
        item.setItemCode("ITM-GLV-001");
        item.setItemName("Nitrile Gloves");
        item.setTrackingType(TrackingType.QUANTITY);
        item.setIsActive(true);

        when(itemRepository.searchItems(null, null, null, null)).thenReturn(List.of(item));
        when(inventoryBalanceRepository.getTotalOnHandByItemId(item.getId())).thenReturn(BigDecimal.valueOf(100));
        when(inventoryBalanceRepository.getTotalReservedByItemId(item.getId())).thenReturn(BigDecimal.ZERO);

        List<ItemResponse> result = inventoryService.searchItems(null, null, null, null, null);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("ITM-GLV-001", result.get(0).getItemCode());
    }

    @Test
    void searchAssets_ReturnsAssetsList() {
        Item item = new Item();
        item.setId(UUID.randomUUID());
        item.setItemCode("ITM-SCL-001");
        item.setItemName("Scale");

        ItemAsset asset = new ItemAsset();
        asset.setId(UUID.randomUUID());
        asset.setItem(item);
        asset.setAssetTag("AST-001");
        asset.setAssetStatus(AssetStatus.AVAILABLE);

        when(itemAssetRepository.searchAssets(null, null, null, null, null)).thenReturn(List.of(asset));

        List<ItemAssetResponse> result = inventoryService.searchAssets(null, null, null, null, null);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("AST-001", result.get(0).getAssetTag());
    }

    @Test
    void createStockIssuance_CreatesDraftWithoutUpdatingBalances() {
        Employees employee = new Employees();
        employee.setId(UUID.randomUUID());
        employee.setFirstName("Pedro");
        employee.setLastName("Penduko");

        Item item = new Item();
        item.setId(itemId);
        item.setItemCode("ITM-GLV-001");
        item.setItemName("Nitrile Gloves");
        item.setTrackingType(TrackingType.QUANTITY);

        StorageLocation location = new StorageLocation();
        location.setId(locationId);
        location.setLocationCode("LOC-A");

        InventoryBalance balance = new InventoryBalance();
        balance.setQuantityOnHand(new BigDecimal("100.00"));
        balance.setQuantityReserved(BigDecimal.ZERO);

        when(employeesRepository.findById(employee.getId())).thenReturn(Optional.of(employee));
        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));
        when(storageLocationRepository.findById(locationId)).thenReturn(Optional.of(location));
        when(inventoryBalanceRepository.findByItemIdAndLocationId(itemId, locationId)).thenReturn(Optional.of(balance));
        when(stockIssuanceRepository.save(any(StockIssuance.class))).thenAnswer(inv -> inv.getArgument(0));

        StockIssuanceCreateRequest request = new StockIssuanceCreateRequest();
        request.setIssuedToEmployeeId(employee.getId());
        request.setIssuanceDate(LocalDate.now());
        request.setPurpose("Production Line 1 daily operations");

        StockIssuanceItemRequest itemReq = new StockIssuanceItemRequest();
        itemReq.setItemId(itemId);
        itemReq.setLocationId(locationId);
        itemReq.setQuantityIssued(new BigDecimal("10.00"));
        request.setItems(List.of(itemReq));

        StockIssuanceResponse response = inventoryService.createStockIssuance(request, employee);

        assertNotNull(response);
        assertEquals(StockIssuanceStatus.DRAFT, response.getStatus());
        assertEquals("Pedro Penduko", response.getIssuedToEmployeeName());

        // Balance should NOT be updated on draft creation
        verify(inventoryBalanceRepository, never()).save(any());
        verify(inventoryMovementRepository, never()).save(any());
    }

    @Test
    void confirmStockIssuance_DeductsBalanceAndRecordsMovement() {
        Employees employee = new Employees();
        employee.setId(UUID.randomUUID());
        employee.setFirstName("Pedro");
        employee.setLastName("Penduko");

        Item item = new Item();
        item.setId(itemId);
        item.setItemCode("ITM-GLV-001");
        item.setItemName("Nitrile Gloves");
        item.setUnitCost(new BigDecimal("280.00"));

        StorageLocation location = new StorageLocation();
        location.setId(locationId);

        StockIssuance issuance = new StockIssuance();
        issuance.setId(UUID.randomUUID());
        issuance.setIssuanceNumber("ISS-2026-0001");
        issuance.setIssuedTo(employee);
        issuance.setIssuedBy(employee);
        issuance.setStatus(StockIssuanceStatus.DRAFT);

        StockIssuanceItem issuanceItem = new StockIssuanceItem();
        issuanceItem.setItem(item);
        issuanceItem.setLocation(location);
        issuanceItem.setQuantityIssued(new BigDecimal("10.00"));
        issuance.addItem(issuanceItem);

        InventoryBalance balance = new InventoryBalance();
        balance.setItem(item);
        balance.setLocation(location);
        balance.setQuantityOnHand(new BigDecimal("100.00"));
        balance.setQuantityReserved(BigDecimal.ZERO);

        when(stockIssuanceRepository.findById(issuance.getId())).thenReturn(Optional.of(issuance));
        when(inventoryBalanceRepository.findByItemIdAndLocationId(itemId, locationId)).thenReturn(Optional.of(balance));
        when(inventoryBalanceRepository.save(any(InventoryBalance.class))).thenAnswer(inv -> inv.getArgument(0));
        when(stockIssuanceRepository.save(any(StockIssuance.class))).thenAnswer(inv -> inv.getArgument(0));

        StockIssuanceResponse response = inventoryService.confirmStockIssuance(issuance.getId(), employee);

        assertNotNull(response);
        assertEquals(StockIssuanceStatus.ISSUED, response.getStatus());
        assertEquals(new BigDecimal("90.00"), balance.getQuantityOnHand());

        verify(inventoryBalanceRepository).save(balance);
        verify(inventoryMovementRepository).save(any());
    }

    @Test
    void createStockReturn_IncreasesBalanceAndRecordsReturnMovement() {
        Employees employee = new Employees();
        employee.setId(UUID.randomUUID());
        employee.setFirstName("Pedro");
        employee.setLastName("Penduko");

        Item item = new Item();
        item.setId(itemId);
        item.setItemCode("ITM-GLV-001");
        item.setUnitCost(new BigDecimal("280.00"));

        StorageLocation location = new StorageLocation();
        location.setId(locationId);

        InventoryBalance balance = new InventoryBalance();
        balance.setItem(item);
        balance.setLocation(location);
        balance.setQuantityOnHand(new BigDecimal("90.00"));

        when(employeesRepository.findById(employee.getId())).thenReturn(Optional.of(employee));
        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));
        when(storageLocationRepository.findById(locationId)).thenReturn(Optional.of(location));
        when(inventoryBalanceRepository.findByItemIdAndLocationId(itemId, locationId)).thenReturn(Optional.of(balance));
        when(inventoryBalanceRepository.save(any(InventoryBalance.class))).thenAnswer(inv -> inv.getArgument(0));
        when(stockReturnRepository.save(any(StockReturn.class))).thenAnswer(inv -> inv.getArgument(0));

        StockReturnCreateRequest request = new StockReturnCreateRequest();
        request.setReturnedByEmployeeId(employee.getId());
        request.setReturnDate(LocalDate.now());

        StockReturnItemRequest itemReq = new StockReturnItemRequest();
        itemReq.setItemId(itemId);
        itemReq.setLocationId(locationId);
        itemReq.setQuantityReturned(new BigDecimal("5.00"));
        itemReq.setAcceptedBackToInventory(true);
        request.setItems(List.of(itemReq));

        StockReturnResponse response = inventoryService.createStockReturn(request, employee);

        assertNotNull(response);
        assertEquals(new BigDecimal("95.00"), balance.getQuantityOnHand());

        verify(inventoryBalanceRepository).save(balance);
        verify(inventoryMovementRepository).save(any());
    }

    // =========================================================================
    // PHASE 4 TESTS: STOCK TRANSFERS & INVENTORY ADJUSTMENTS
    // =========================================================================

    @Test
    void testCreateStockTransfer_Success() {
        UUID srcWhId = UUID.randomUUID();
        UUID destWhId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        UUID fromLocId = UUID.randomUUID();
        UUID toLocId = UUID.randomUUID();

        Warehouse srcWh = new Warehouse();
        srcWh.setId(srcWhId);
        srcWh.setWarehouseName("Raw Materials Warehouse");

        Warehouse destWh = new Warehouse();
        destWh.setId(destWhId);
        destWh.setWarehouseName("Packaging Warehouse");

        Item item = new Item();
        item.setId(itemId);
        item.setItemName("Packaging Tape");
        item.setTrackingType(TrackingType.QUANTITY);
        item.setUnitCost(new BigDecimal("50.00"));

        StorageLocation fromLoc = new StorageLocation();
        fromLoc.setId(fromLocId);
        fromLoc.setLocationName("Aisle 1");
        fromLoc.setWarehouse(srcWh);

        StorageLocation toLoc = new StorageLocation();
        toLoc.setId(toLocId);
        toLoc.setLocationName("Rack B");
        toLoc.setWarehouse(destWh);

        InventoryBalance balance = new InventoryBalance();
        balance.setItem(item);
        balance.setLocation(fromLoc);
        balance.setQuantityOnHand(new BigDecimal("100.00"));

        when(warehouseRepository.findById(srcWhId)).thenReturn(Optional.of(srcWh));
        when(warehouseRepository.findById(destWhId)).thenReturn(Optional.of(destWh));
        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));
        when(storageLocationRepository.findById(fromLocId)).thenReturn(Optional.of(fromLoc));
        when(storageLocationRepository.findById(toLocId)).thenReturn(Optional.of(toLoc));
        when(inventoryBalanceRepository.findByItemIdAndLocationId(itemId, fromLocId)).thenReturn(Optional.of(balance));
        when(stockTransferRepository.save(any(StockTransfer.class))).thenAnswer(inv -> inv.getArgument(0));

        StockTransferCreateRequest request = new StockTransferCreateRequest();
        request.setSourceWarehouseId(srcWhId);
        request.setDestinationWarehouseId(destWhId);
        request.setTransferDate(LocalDate.now());

        StockTransferItemRequest itemReq = new StockTransferItemRequest();
        itemReq.setItemId(itemId);
        itemReq.setFromLocationId(fromLocId);
        itemReq.setToLocationId(toLocId);
        itemReq.setQuantity(new BigDecimal("25.00"));
        request.setItems(List.of(itemReq));

        StockTransferResponse response = inventoryService.createStockTransfer(request, employee);

        assertNotNull(response);
        assertEquals(StockTransferStatus.DRAFT, response.getStatus());
        assertEquals(1, response.getItems().size());
        assertEquals(new BigDecimal("25.00"), response.getItems().get(0).getQuantity());

        // Draft transfers must NOT modify balances
        verify(inventoryBalanceRepository, never()).save(any(InventoryBalance.class));
        verify(inventoryMovementRepository, never()).save(any());
    }

    @Test
    void testConfirmStockTransfer_Success() {
        UUID transferId = UUID.randomUUID();
        UUID srcWhId = UUID.randomUUID();
        UUID destWhId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        UUID fromLocId = UUID.randomUUID();
        UUID toLocId = UUID.randomUUID();

        Warehouse srcWh = new Warehouse();
        srcWh.setId(srcWhId);
        Warehouse destWh = new Warehouse();
        destWh.setId(destWhId);

        Item item = new Item();
        item.setId(itemId);
        item.setItemName("Packaging Tape");
        item.setUnitCost(new BigDecimal("50.00"));

        StorageLocation fromLoc = new StorageLocation();
        fromLoc.setId(fromLocId);
        fromLoc.setLocationName("Aisle 1");

        StorageLocation toLoc = new StorageLocation();
        toLoc.setId(toLocId);
        toLoc.setLocationName("Rack B");

        StockTransfer transfer = new StockTransfer();
        transfer.setId(transferId);
        transfer.setTransferNumber("TRN-2026-0001");
        transfer.setSourceWarehouse(srcWh);
        transfer.setDestinationWarehouse(destWh);
        transfer.setStatus(StockTransferStatus.DRAFT);
        transfer.setTransferredBy(employee);

        StockTransferItem transferItem = new StockTransferItem();
        transferItem.setItem(item);
        transferItem.setFromLocation(fromLoc);
        transferItem.setToLocation(toLoc);
        transferItem.setQuantity(new BigDecimal("20.00"));
        transfer.addItem(transferItem);

        InventoryBalance srcBalance = new InventoryBalance();
        srcBalance.setItem(item);
        srcBalance.setLocation(fromLoc);
        srcBalance.setQuantityOnHand(new BigDecimal("50.00"));

        InventoryBalance destBalance = new InventoryBalance();
        destBalance.setItem(item);
        destBalance.setLocation(toLoc);
        destBalance.setQuantityOnHand(new BigDecimal("10.00"));

        when(stockTransferRepository.findById(transferId)).thenReturn(Optional.of(transfer));
        when(inventoryBalanceRepository.findByItemIdAndLocationId(itemId, fromLocId)).thenReturn(Optional.of(srcBalance));
        when(inventoryBalanceRepository.findByItemIdAndLocationId(itemId, toLocId)).thenReturn(Optional.of(destBalance));
        when(inventoryBalanceRepository.save(any(InventoryBalance.class))).thenAnswer(inv -> inv.getArgument(0));
        when(stockTransferRepository.save(any(StockTransfer.class))).thenAnswer(inv -> inv.getArgument(0));

        StockTransferResponse response = inventoryService.confirmStockTransfer(transferId, employee);

        assertNotNull(response);
        assertEquals(StockTransferStatus.COMPLETED, response.getStatus());
        assertEquals(new BigDecimal("30.00"), srcBalance.getQuantityOnHand());
        assertEquals(new BigDecimal("30.00"), destBalance.getQuantityOnHand());

        verify(inventoryBalanceRepository).save(srcBalance);
        verify(inventoryBalanceRepository).save(destBalance);
        verify(inventoryMovementRepository).save(any());
    }

    @Test
    void testCreateInventoryAdjustment_Success() {
        UUID whId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        UUID locId = UUID.randomUUID();

        Warehouse wh = new Warehouse();
        wh.setId(whId);
        wh.setWarehouseName("Main Plant");

        Item item = new Item();
        item.setId(itemId);
        item.setItemName("Nitrile Gloves");
        item.setUnitCost(new BigDecimal("120.00"));

        StorageLocation loc = new StorageLocation();
        loc.setId(locId);
        loc.setLocationName("Storage Bin 3");
        loc.setWarehouse(wh);

        InventoryBalance balance = new InventoryBalance();
        balance.setItem(item);
        balance.setLocation(loc);
        balance.setQuantityOnHand(new BigDecimal("40.00"));

        when(warehouseRepository.findById(whId)).thenReturn(Optional.of(wh));
        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));
        when(storageLocationRepository.findById(locId)).thenReturn(Optional.of(loc));
        when(inventoryBalanceRepository.findByItemIdAndLocationId(itemId, locId)).thenReturn(Optional.of(balance));
        when(inventoryAdjustmentRepository.save(any(InventoryAdjustment.class))).thenAnswer(inv -> inv.getArgument(0));

        InventoryAdjustmentCreateRequest request = new InventoryAdjustmentCreateRequest();
        request.setWarehouseId(whId);
        request.setReason(AdjustmentReason.PHYSICAL_COUNT);
        request.setAdjustmentDate(LocalDate.now());

        InventoryAdjustmentItemRequest itemReq = new InventoryAdjustmentItemRequest();
        itemReq.setItemId(itemId);
        itemReq.setLocationId(locId);
        itemReq.setPhysicalQuantity(new BigDecimal("35.00"));
        request.setItems(List.of(itemReq));

        InventoryAdjustmentResponse response = inventoryService.createInventoryAdjustment(request, employee);

        assertNotNull(response);
        assertEquals(AdjustmentStatus.DRAFT, response.getStatus());
        assertEquals(1, response.getItems().size());
        assertEquals(new BigDecimal("40.00"), response.getItems().get(0).getBookQuantity());
        assertEquals(new BigDecimal("35.00"), response.getItems().get(0).getPhysicalQuantity());
        assertEquals(new BigDecimal("-5.00"), response.getItems().get(0).getDiscrepancyQuantity());

        // Draft adjustment must NOT modify balances
        verify(inventoryBalanceRepository, never()).save(any(InventoryBalance.class));
        verify(inventoryMovementRepository, never()).save(any());
    }

    @Test
    void testApproveInventoryAdjustment_Success() {
        UUID adjId = UUID.randomUUID();
        UUID whId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        UUID locId = UUID.randomUUID();

        Warehouse wh = new Warehouse();
        wh.setId(whId);

        Item item = new Item();
        item.setId(itemId);
        item.setItemName("Nitrile Gloves");
        item.setUnitCost(new BigDecimal("120.00"));

        StorageLocation loc = new StorageLocation();
        loc.setId(locId);
        loc.setLocationName("Storage Bin 3");

        InventoryAdjustment adjustment = new InventoryAdjustment();
        adjustment.setId(adjId);
        adjustment.setAdjustmentNumber("ADJ-2026-0001");
        adjustment.setWarehouse(wh);
        adjustment.setStatus(AdjustmentStatus.DRAFT);
        adjustment.setReason(AdjustmentReason.SHRINKAGE);
        adjustment.setAdjustedBy(employee);

        InventoryAdjustmentItem adjItem = new InventoryAdjustmentItem();
        adjItem.setItem(item);
        adjItem.setLocation(loc);
        adjItem.setBookQuantity(new BigDecimal("40.00"));
        adjItem.setPhysicalQuantity(new BigDecimal("35.00"));
        adjItem.setDiscrepancyQuantity(new BigDecimal("-5.00"));
        adjItem.setUnitCost(new BigDecimal("120.00"));
        adjustment.addItem(adjItem);

        InventoryBalance balance = new InventoryBalance();
        balance.setItem(item);
        balance.setLocation(loc);
        balance.setQuantityOnHand(new BigDecimal("40.00"));

        when(inventoryAdjustmentRepository.findById(adjId)).thenReturn(Optional.of(adjustment));
        when(inventoryBalanceRepository.findByItemIdAndLocationId(itemId, locId)).thenReturn(Optional.of(balance));
        when(inventoryBalanceRepository.save(any(InventoryBalance.class))).thenAnswer(inv -> inv.getArgument(0));
        when(inventoryAdjustmentRepository.save(any(InventoryAdjustment.class))).thenAnswer(inv -> inv.getArgument(0));

        InventoryAdjustmentResponse response = inventoryService.approveInventoryAdjustment(adjId, employee);

        assertNotNull(response);
        assertEquals(AdjustmentStatus.APPROVED, response.getStatus());
        assertEquals(new BigDecimal("35.00"), balance.getQuantityOnHand());

        verify(inventoryBalanceRepository).save(balance);
        verify(inventoryMovementRepository).save(any());
    }

    // =========================================================================
    // PHASE 5 TESTS: DASHBOARD, REPORTS & EXPORTS
    // =========================================================================

    @Test
    void testGetInventoryDashboard_Success() {
        Item item1 = new Item();
        item1.setId(UUID.randomUUID());
        item1.setItemCode("ITM-001");
        item1.setItemName("Item One");
        item1.setUnitCost(new BigDecimal("100.00"));
        item1.setMinimumStock(new BigDecimal("10.00"));

        Item item2 = new Item();
        item2.setId(UUID.randomUUID());
        item2.setItemCode("ITM-002");
        item2.setItemName("Item Two");
        item2.setUnitCost(new BigDecimal("50.00"));
        item2.setMinimumStock(new BigDecimal("5.00"));

        StorageLocation loc = new StorageLocation();
        loc.setId(UUID.randomUUID());
        loc.setLocationName("Main Storage");

        InventoryBalance b1 = new InventoryBalance(item1, loc, new BigDecimal("8.00"));
        InventoryBalance b2 = new InventoryBalance(item2, loc, BigDecimal.ZERO);

        java.time.YearMonth currentYm = java.time.YearMonth.now();

        when(itemRepository.findAllByIsActive(true)).thenReturn(List.of(item1, item2));
        when(inventoryBalanceRepository.getTotalsForAllActiveItems()).thenReturn(List.of(
                new Object[]{item1.getId(), new BigDecimal("8.00"), BigDecimal.ZERO},
                new Object[]{item2.getId(), BigDecimal.ZERO, BigDecimal.ZERO}
        ));
        when(inventoryBalanceRepository.findAllWithLocationByItemIdIn(List.of(item1.getId(), item2.getId())))
                .thenReturn(List.of(b1, b2));
        when(itemAssetRepository.getAssetSummaryCounts())
                .thenReturn(Collections.singletonList(new Object[]{10L, 6L, 4L, 0L, 1L}));
        when(inventoryMovementRepository.findRecentMovements(any(Pageable.class)))
                .thenReturn(Collections.emptyList());
        when(stockReceiptRepository.aggregateMonthlyReceipts(any(), any()))
                .thenReturn(Collections.singletonList(new Object[]{currentYm.getYear(), currentYm.getMonthValue(), 3L, new BigDecimal("1500.00")}));
        when(stockReceiptItemRepository.aggregateMonthlyAcceptedQuantities(any(), any()))
                .thenReturn(Collections.singletonList(new Object[]{currentYm.getYear(), currentYm.getMonthValue(), new BigDecimal("45.00")}));
        when(stockIssuanceRepository.aggregateMonthlyIssuanceCounts(any(), any()))
                .thenReturn(Collections.singletonList(new Object[]{currentYm.getYear(), currentYm.getMonthValue(), 2L}));
        when(stockIssuanceItemRepository.aggregateMonthlyIssuanceQuantitiesAndAmounts(any(), any()))
                .thenReturn(Collections.singletonList(new Object[]{currentYm.getYear(), currentYm.getMonthValue(), new BigDecimal("12.00"), new BigDecimal("600.00")}));

        InventoryDashboardResponse dashboard = inventoryService.getInventoryDashboard();

        assertNotNull(dashboard);
        assertEquals(2, dashboard.getTotalActiveItems());
        assertEquals(new BigDecimal("8.00"), dashboard.getTotalStockOnHand());
        assertEquals(new BigDecimal("800.00"), dashboard.getTotalInventoryValuation());
        assertEquals(1, dashboard.getLowStockItemCount());
        assertEquals(1, dashboard.getOutOfStockItemCount());
        assertEquals(10, dashboard.getTotalCompanyAssets());
        assertEquals(6, dashboard.getAvailableAssetCount());
        assertEquals(4, dashboard.getIssuedAssetCount());
        assertEquals(1, dashboard.getDamagedAssetCount());
        assertEquals(2, dashboard.getLowStockAlerts().size());
        assertEquals(1, dashboard.getLowStockAlerts().get(0).getLocations().size());

        var latestReceivingTrend = dashboard.getMonthlyReceivingTrends().get(5);
        assertEquals(currentYm.toString(), latestReceivingTrend.getMonth());
        assertEquals(3L, latestReceivingTrend.getTransactionCount());
        assertEquals(new BigDecimal("45.00"), latestReceivingTrend.getTotalQuantity());
        assertEquals(new BigDecimal("1500.00"), latestReceivingTrend.getTotalAmount());

        var latestIssuanceTrend = dashboard.getMonthlyIssuanceTrends().get(5);
        assertEquals(2L, latestIssuanceTrend.getTransactionCount());
        assertEquals(new BigDecimal("12.00"), latestIssuanceTrend.getTotalQuantity());
        assertEquals(new BigDecimal("600.00"), latestIssuanceTrend.getTotalAmount());

        // Verify zero N+1 or full-table scan queries are executed
        verify(inventoryBalanceRepository, never()).findAllByItemId(any());
        verify(inventoryMovementRepository, never()).findAll(any(Sort.class));
        verify(stockReceiptRepository, never()).searchReceipts(any(), any(), any(), any(), any(), any());
        verify(stockIssuanceRepository, never()).searchIssuances(any(), any(), any(), any(), any(), any());
    }

    @Test
    void testGetLowStockAlerts_FiltersCorrectly() {
        Item item1 = new Item();
        item1.setId(UUID.randomUUID());
        item1.setItemCode("GLOVES");
        item1.setItemName("Gloves");
        item1.setMinimumStock(new BigDecimal("20.00"));

        Item item2 = new Item();
        item2.setId(UUID.randomUUID());
        item2.setItemCode("TAPE");
        item2.setItemName("Tape");
        item2.setMinimumStock(new BigDecimal("10.00"));

        StorageLocation loc = new StorageLocation();
        loc.setId(UUID.randomUUID());

        InventoryBalance b1 = new InventoryBalance(item1, loc, new BigDecimal("15.00"));
        InventoryBalance b2 = new InventoryBalance(item2, loc, BigDecimal.ZERO);

        when(itemRepository.findAllByIsActive(true)).thenReturn(List.of(item1, item2));
        when(inventoryBalanceRepository.getTotalsForAllActiveItems()).thenReturn(List.of(
                new Object[]{item1.getId(), new BigDecimal("15.00"), BigDecimal.ZERO},
                new Object[]{item2.getId(), BigDecimal.ZERO, BigDecimal.ZERO}
        ));
        when(inventoryBalanceRepository.findAllWithLocationByItemIdIn(List.of(item1.getId(), item2.getId())))
                .thenReturn(List.of(b1, b2));
        when(inventoryBalanceRepository.findAllWithLocationByItemIdIn(List.of(item2.getId())))
                .thenReturn(List.of(b2));

        List<LowStockAlertItemResponse> allAlerts = inventoryService.getLowStockAlerts(null);
        assertEquals(2, allAlerts.size());

        List<LowStockAlertItemResponse> criticalOnly = inventoryService.getLowStockAlerts("CRITICAL");
        assertEquals(1, criticalOnly.size());
        assertEquals("CRITICAL", criticalOnly.get(0).getAlertLevel());
        assertEquals("TAPE", criticalOnly.get(0).getItemCode());
        verify(inventoryBalanceRepository, never()).findAllByItemId(any());
    }

    @Test
    void testGetInventoryValuationReport_Success() {
        ItemCategory category = new ItemCategory();
        category.setId(UUID.randomUUID());
        category.setCategoryName("Packaging");

        Item item = new Item();
        item.setId(UUID.randomUUID());
        item.setItemCode("BOX-001");
        item.setItemName("Corrugated Box");
        item.setCategory(category);
        item.setUnitCost(new BigDecimal("25.00"));

        when(itemRepository.findAllByIsActive(true)).thenReturn(List.of(item));
        when(inventoryBalanceRepository.getTotalOnHandByItemId(item.getId())).thenReturn(new BigDecimal("100.00"));

        InventoryValuationResponse val = inventoryService.getInventoryValuationReport();

        assertNotNull(val);
        assertEquals(1, val.getTotalItems());
        assertEquals(new BigDecimal("100.00"), val.getTotalQuantityOnHand());
        assertEquals(new BigDecimal("2500.00"), val.getTotalValuation());
        assertEquals(1, val.getCategories().size());
        assertEquals("Packaging", val.getCategories().get(0).getCategoryName());
    }

    @Test
    void testExportValuationCsv_ReturnsCsvBytes() {
        Item item = new Item();
        item.setId(UUID.randomUUID());
        item.setItemCode("BOX-001");
        item.setItemName("Box, \"Large\"");
        item.setUnitCost(new BigDecimal("25.00"));

        when(itemRepository.findAllByIsActive(true)).thenReturn(List.of(item));
        when(inventoryBalanceRepository.getTotalOnHandByItemId(item.getId())).thenReturn(new BigDecimal("10.00"));

        byte[] csv = inventoryService.exportValuationCsv();

        assertNotNull(csv);
        assertTrue(csv.length > 0);
        String csvContent = new String(csv, java.nio.charset.StandardCharsets.UTF_8);
        assertTrue(csvContent.contains("Item Code,Item Name,Category,Unit,Quantity On Hand,Unit Cost,Total Valuation"));
        assertTrue(csvContent.contains("BOX-001"));
        assertTrue(csvContent.contains("\"Box, \"\"Large\"\"\""));
    }

    @Test
    void searchItemsPaged_DefaultsToSize50AndUsesBatchedBalanceTotals() {
        Item item1 = new Item();
        item1.setId(UUID.randomUUID());
        item1.setItemCode("ITM-001");
        item1.setItemName("Safety Gloves");
        item1.setTrackingType(TrackingType.QUANTITY);
        item1.setMinimumStock(new BigDecimal("20.00"));
        item1.setIsActive(true);

        Item item2 = new Item();
        item2.setId(UUID.randomUUID());
        item2.setItemCode("ITM-002");
        item2.setItemName("Hairnet");
        item2.setTrackingType(TrackingType.QUANTITY);
        item2.setMinimumStock(new BigDecimal("50.00"));
        item2.setIsActive(true);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        when(itemRepository.searchItemsPaged(
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                pageableCaptor.capture()))
                .thenAnswer(inv -> {
                    Pageable p = inv.getArgument(5);
                    return new PageImpl<>(List.of(item1, item2), p, 2000L);
                });

        when(inventoryBalanceRepository.getTotalsByItemIds(List.of(item1.getId(), item2.getId())))
                .thenReturn(List.of(
                        new Object[]{item1.getId(), new BigDecimal("15.00"), new BigDecimal("5.00")},
                        new Object[]{item2.getId(), new BigDecimal("100.00"), BigDecimal.ZERO}
                ));

        PagedResponse<ItemResponse> response = inventoryService.searchItemsPaged(
                null, null, null, null, null, null, null, null, null);

        Pageable usedPageable = pageableCaptor.getValue();
        assertEquals(0, usedPageable.getPageNumber());
        assertEquals(50, usedPageable.getPageSize());
        assertEquals(Sort.Direction.ASC, usedPageable.getSort().getOrderFor("itemCode").getDirection());

        assertEquals(2, response.getContent().size());
        assertEquals(0, response.getPage());
        assertEquals(50, response.getSize());
        assertEquals(2000L, response.getTotalElements());
        assertEquals(40, response.getTotalPages());
        assertTrue(response.isFirst());
        assertTrue(response.isHasNext());

        assertEquals(new BigDecimal("15.00"), response.getContent().get(0).getTotalOnHand());
        assertEquals(new BigDecimal("10.00"), response.getContent().get(0).getTotalAvailable());
        assertTrue(Boolean.TRUE.equals(response.getContent().get(0).getIsLowStock()));
        assertEquals(new BigDecimal("100.00"), response.getContent().get(1).getTotalOnHand());
        verify(inventoryBalanceRepository, never()).getTotalOnHandByItemId(any());
    }

    @Test
    void searchItemsPaged_ClampsMaxSizeTo100AndAppliesServerSortingWithTieBreaker() {
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        when(itemRepository.searchItemsPaged(
                org.mockito.ArgumentMatchers.eq(categoryId),
                org.mockito.ArgumentMatchers.eq(TrackingType.QUANTITY),
                org.mockito.ArgumentMatchers.eq(true),
                org.mockito.ArgumentMatchers.eq("gloves"),
                org.mockito.ArgumentMatchers.eq(true),
                pageableCaptor.capture()))
                .thenAnswer(inv -> Page.empty(inv.getArgument(5)));

        PagedResponse<ItemResponse> response = inventoryService.searchItemsPaged(
                categoryId, TrackingType.QUANTITY, true, "  gloves  ", true, -3, 500, "unitCost", "desc");

        Pageable usedPageable = pageableCaptor.getValue();
        assertEquals(0, usedPageable.getPageNumber());
        assertEquals(100, usedPageable.getPageSize());
        assertEquals(Sort.Direction.DESC, usedPageable.getSort().getOrderFor("unitCost").getDirection());
        assertEquals(Sort.Direction.ASC, usedPageable.getSort().getOrderFor("itemCode").getDirection());
        assertEquals("unitCost", response.getSortBy());
        assertEquals("desc", response.getSortDir());
    }

    @Test
    void searchStockReceiptsPaged_DefaultsToSize50AndUsesBatchedItemCountsWithoutHydratingItems() {
        Warehouse wh = new Warehouse();
        wh.setId(warehouseId);
        wh.setWarehouseName("Main Warehouse");

        UUID receipt1Id = UUID.randomUUID();
        StockReceipt receipt1 = org.mockito.Mockito.spy(new StockReceipt());
        receipt1.setId(receipt1Id);
        receipt1.setReceiptNumber("GRN-2026-0010");
        receipt1.setSupplierName("San Miguel Packaging");
        receipt1.setWarehouse(wh);
        receipt1.setReceivedBy(employee);
        receipt1.setStatus(StockReceiptStatus.RECEIVED);
        receipt1.setDeliveryDate(LocalDate.of(2026, 12, 16));
        receipt1.setTotalAmount(new BigDecimal("4500.00"));

        UUID receipt2Id = UUID.randomUUID();
        StockReceipt receipt2 = org.mockito.Mockito.spy(new StockReceipt());
        receipt2.setId(receipt2Id);
        receipt2.setReceiptNumber("GRN-2026-0009");
        receipt2.setSupplierName("ABC Trading");
        receipt2.setWarehouse(wh);
        receipt2.setStatus(StockReceiptStatus.DRAFT);
        receipt2.setDeliveryDate(LocalDate.of(2026, 12, 15));
        receipt2.setTotalAmount(new BigDecimal("1200.00"));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        when(stockReceiptRepository.searchReceiptsPaged(
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                pageableCaptor.capture()))
                .thenAnswer(inv -> {
                    Pageable p = inv.getArgument(6);
                    return new PageImpl<>(List.of(receipt1, receipt2), p, 1250L);
                });

        when(stockReceiptItemRepository.countItemsByReceiptIds(List.of(receipt1Id, receipt2Id)))
                .thenReturn(List.of(
                        new Object[]{receipt1Id, 5L},
                        new Object[]{receipt2Id, 2L}
                ));

        PagedResponse<StockReceiptResponse> response = inventoryService.searchStockReceiptsPaged(
                null, null, null, null, null, null, null, null, null, null);

        Pageable usedPageable = pageableCaptor.getValue();
        assertEquals(0, usedPageable.getPageNumber());
        assertEquals(50, usedPageable.getPageSize());
        assertEquals(Sort.Direction.DESC, usedPageable.getSort().getOrderFor("deliveryDate").getDirection());
        assertEquals(Sort.Direction.DESC, usedPageable.getSort().getOrderFor("createdAt").getDirection());

        assertEquals(2, response.getContent().size());
        assertEquals(0, response.getPage());
        assertEquals(50, response.getSize());
        assertEquals(1250L, response.getTotalElements());
        assertEquals(25, response.getTotalPages());
        assertTrue(response.isFirst());
        assertTrue(response.isHasNext());

        assertEquals("GRN-2026-0010", response.getContent().get(0).getReceiptNumber());
        assertEquals(5, response.getContent().get(0).getItemCount());
        assertTrue(response.getContent().get(0).getItems().isEmpty());
        assertEquals(2, response.getContent().get(1).getItemCount());
        assertTrue(response.getContent().get(1).getItems().isEmpty());

        // Crucial N+1 check: summary mapping must NOT touch lazy receipt.getItems()
        verify(receipt1, never()).getItems();
        verify(receipt2, never()).getItems();
    }

    @Test
    void searchStockReceiptsPaged_ClampsMaxSizeTo100AndAppliesServerSortingWithTieBreaker() {
        LocalDate start = LocalDate.of(2026, 12, 1);
        LocalDate end = LocalDate.of(2026, 12, 31);
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        when(stockReceiptRepository.searchReceiptsPaged(
                org.mockito.ArgumentMatchers.eq(StockReceiptStatus.DRAFT),
                org.mockito.ArgumentMatchers.eq(warehouseId),
                org.mockito.ArgumentMatchers.eq("ABC"),
                org.mockito.ArgumentMatchers.eq(start),
                org.mockito.ArgumentMatchers.eq(end),
                org.mockito.ArgumentMatchers.eq("PO-1044"),
                pageableCaptor.capture()))
                .thenAnswer(inv -> Page.empty(inv.getArgument(6)));

        PagedResponse<StockReceiptResponse> response = inventoryService.searchStockReceiptsPaged(
                StockReceiptStatus.DRAFT, warehouseId, "  ABC  ", start, end, "  PO-1044  ",
                -2, 500, "warehouseName", "asc");

        Pageable usedPageable = pageableCaptor.getValue();
        assertEquals(0, usedPageable.getPageNumber());
        assertEquals(100, usedPageable.getPageSize());
        assertEquals(Sort.Direction.ASC, usedPageable.getSort().getOrderFor("warehouse.warehouseName").getDirection());
        assertEquals(Sort.Direction.DESC, usedPageable.getSort().getOrderFor("createdAt").getDirection());
        assertEquals("warehouseName", response.getSortBy());
        assertEquals("asc", response.getSortDir());
        verify(stockReceiptItemRepository, never()).countItemsByReceiptIds(any());
    }

    @Test
    void searchItemsPaged_SupportsQuantityAvailableAndUpdatedAtSorting() {
        ArgumentCaptor<Pageable> availPageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        when(itemRepository.searchItemsPagedByAvailableQuantity(
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.eq(true),
                availPageableCaptor.capture()))
                .thenAnswer(inv -> Page.empty(inv.getArgument(6)));

        PagedResponse<ItemResponse> availRes = inventoryService.searchItemsPaged(
                null, null, null, null, null, 0, 50, "quantityAvailable", "desc");

        assertEquals("quantityAvailable", availRes.getSortBy());
        assertEquals("desc", availRes.getSortDir());
        assertTrue(availPageableCaptor.getValue().getSort().isUnsorted());

        ArgumentCaptor<Pageable> updatedPageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        when(itemRepository.searchItemsPaged(
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                updatedPageableCaptor.capture()))
                .thenAnswer(inv -> Page.empty(inv.getArgument(5)));

        PagedResponse<ItemResponse> updatedRes = inventoryService.searchItemsPaged(
                null, null, null, null, null, 0, 50, "updatedAt", "desc");

        assertEquals("updatedAt", updatedRes.getSortBy());
        assertEquals("desc", updatedRes.getSortDir());
        assertEquals(Sort.Direction.DESC, updatedPageableCaptor.getValue().getSort().getOrderFor("updatedAt").getDirection());

        when(itemRepository.searchItemsPagedByLastStockAdded(
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.eq(true),
                any(Pageable.class)))
                .thenAnswer(inv -> Page.empty(inv.getArgument(6)));

        PagedResponse<ItemResponse> addedStockRes = inventoryService.searchItemsPaged(
                null, null, null, null, null, 0, 50, "lastStockAddedAt", "desc");
        assertEquals("lastStockAddedAt", addedStockRes.getSortBy());
        assertEquals("desc", addedStockRes.getSortDir());

        when(itemRepository.searchItemsPagedByOnHandQuantity(
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.eq(true),
                any(Pageable.class)))
                .thenAnswer(inv -> Page.empty(inv.getArgument(6)));

        PagedResponse<ItemResponse> onHandRes = inventoryService.searchItemsPaged(
                null, null, null, null, null, 0, 50, "quantityOnHand", "desc");
        assertEquals("quantityOnHand", onHandRes.getSortBy());
        assertEquals("desc", onHandRes.getSortDir());
    }
}
