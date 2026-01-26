package vn.com.mbbank.template.ms.transfer.services.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.smart.transfer.entity.TransferInventory;
import com.smart.transfer.model.response.InventoryDto;
import com.smart.transfer.repository.TransferInventoryRepository;
import com.smart.transfer.service.impl.TransferInventoryServiceImpl;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferInventoryServiceImplTest {

    @Mock
    private TransferInventoryRepository transferInventoryRepository;

    @InjectMocks
    private TransferInventoryServiceImpl transferInventoryService;

    private TransferInventory inventory1;
    private TransferInventory inventory2;
    private InventoryDto.InventoryResponse inventoryResponse1;
    private InventoryDto.InventoryResponse inventoryResponse2;

    @BeforeEach
    void setUp() {
        // Initialize test data for TransferInventory with actual fields
        inventory1 = new TransferInventory();
        inventory1.setInventoryId(1);
        inventory1.setCommodityTypeCategoryID(100);
        inventory1.setWareHouseID(1);
        inventory1.setGoodsReceiptNoteDetailID(500);
        inventory1.setCommodityTypeCategoryIDL1("CAT_L1_001");
        inventory1.setCommodityNameL1("Commodity Level 1 - Type A");
        inventory1.setCommodityCodeL1("CODE_L1_A");
        inventory1.setCommodityTypeCategoryIDL2("CAT_L2_001");
        inventory1.setCommodityNameL2("Commodity Level 2 - Subtype A");
        inventory1.setCommodityCodeL2("CODE_L2_A");
        inventory1.setQuantity(150);
        inventory1.setUnitPrice(new BigDecimal("250000.50"));
        inventory1.setTotalAmount(new BigDecimal("37500075.00"));
        inventory1.setInventoryParentId("PARENT_001");
        inventory1.setExportQuantity(50);
        inventory1.setActive(1);
        inventory1.setNameCardPortal("Card Portal A");

        inventory2 = new TransferInventory();
        inventory2.setInventoryId(2);
        inventory2.setCommodityTypeCategoryID(200);
        inventory2.setWareHouseID(1);
        inventory2.setGoodsReceiptNoteDetailID(600);
        inventory2.setCommodityTypeCategoryIDL1("CAT_L1_002");
        inventory2.setCommodityNameL1("Commodity Level 1 - Type B");
        inventory2.setCommodityCodeL1("CODE_L1_B");
        inventory2.setCommodityTypeCategoryIDL2("CAT_L2_002");
        inventory2.setCommodityNameL2("Commodity Level 2 - Subtype B");
        inventory2.setCommodityCodeL2("CODE_L2_B");
        inventory2.setQuantity(200);
        inventory2.setUnitPrice(new BigDecimal("180000.75"));
        inventory2.setTotalAmount(new BigDecimal("36000150.00"));
        inventory2.setInventoryParentId("PARENT_002");
        inventory2.setExportQuantity(75);
        inventory2.setActive(1);
        inventory2.setNameCardPortal("Card Portal B");

        // Initialize test data for InventoryResponse
        inventoryResponse1 = new InventoryDto.InventoryResponse();
        inventoryResponse1.setTransferInventory(inventory1);
        inventoryResponse1.setSupplierName("Supplier Corporation A");

        inventoryResponse2 = new InventoryDto.InventoryResponse();
        inventoryResponse2.setTransferInventory(inventory2);
        inventoryResponse2.setSupplierName("Supplier Corporation B");
    }

    @Test
    void testGetListInventoryByWarehouseId_Success() {
        // Given
        Integer warehouseId = 1;
        String tag = "available";
        List<TransferInventory> expectedInventories = Arrays.asList(inventory1, inventory2);

        when(transferInventoryRepository.getListInventory(warehouseId, tag))
                .thenReturn(expectedInventories);

        // When
        List<TransferInventory> actualInventories = transferInventoryService.getListInventoryByWarehouseId(warehouseId, tag);

        // Then
        assertNotNull(actualInventories);
        assertEquals(2, actualInventories.size());
        assertEquals(expectedInventories, actualInventories);

        verify(transferInventoryRepository, times(1))
                .getListInventory(warehouseId, tag);
    }

    @Test
    void testGetListInventoryByWarehouseId_EmptyList() {
        // Given
        Integer warehouseId = 1;
        String tag = "available";

        when(transferInventoryRepository.getListInventory(warehouseId, tag))
                .thenReturn(Collections.emptyList());

        // When
        List<TransferInventory> actualInventories = transferInventoryService.getListInventoryByWarehouseId(warehouseId, tag);

        // Then
        assertNotNull(actualInventories);
        assertTrue(actualInventories.isEmpty());

        verify(transferInventoryRepository, times(1))
                .getListInventory(warehouseId, tag);
    }

    @Test
    void testGetListInventoryByWarehouseId_NullResult() {
        // Given
        Integer warehouseId = 1;
        String tag = "available";

        when(transferInventoryRepository.getListInventory(warehouseId, tag))
                .thenReturn(null);

        // When
        List<TransferInventory> actualInventories = transferInventoryService.getListInventoryByWarehouseId(warehouseId, tag);

        // Then
        assertNull(actualInventories);

        verify(transferInventoryRepository, times(1))
                .getListInventory(warehouseId, tag);
    }

    @Test
    void testGetListInventoryByWarehouseIdV2_Success() {
        // Given
        Integer warehouseId = 1;
        String tag = "available";
        Integer isView = 1;
        List<InventoryDto.InventoryResponse> repositoryResponse = Arrays.asList(inventoryResponse1, inventoryResponse2);

        when(transferInventoryRepository.getListInventoryV2(warehouseId, tag, isView))
                .thenReturn(repositoryResponse);

        // When
        List<InventoryDto.InventoryResponseFinal> result = transferInventoryService.getListInventoryByWarehouseIdV2(warehouseId, tag, isView);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());

        // Verify first item - all properties should be copied by BeanUtils
        InventoryDto.InventoryResponseFinal item1 = result.get(0);
        assertEquals(inventory1.getInventoryId(), item1.getInventoryId());
        assertEquals(inventory1.getCommodityTypeCategoryID(), item1.getCommodityTypeCategoryID());
        assertEquals(inventory1.getWareHouseID(), item1.getWareHouseID());
        assertEquals(inventory1.getGoodsReceiptNoteDetailID(), item1.getGoodsReceiptNoteDetailID());
        assertEquals(inventory1.getCommodityTypeCategoryIDL1(), item1.getCommodityTypeCategoryIDL1());
        assertEquals(inventory1.getCommodityNameL1(), item1.getCommodityNameL1());
        assertEquals(inventory1.getCommodityCodeL1(), item1.getCommodityCodeL1());
        assertEquals(inventory1.getCommodityTypeCategoryIDL2(), item1.getCommodityTypeCategoryIDL2());
        assertEquals(inventory1.getCommodityNameL2(), item1.getCommodityNameL2());
        assertEquals(inventory1.getCommodityCodeL2(), item1.getCommodityCodeL2());
        assertEquals(inventory1.getQuantity(), item1.getQuantity());
        assertEquals(inventory1.getUnitPrice(), item1.getUnitPrice());
        assertEquals(inventory1.getTotalAmount(), item1.getTotalAmount());
        assertEquals(inventory1.getInventoryParentId(), item1.getInventoryParentId());
        assertEquals(inventory1.getExportQuantity(), item1.getExportQuantity());
        assertEquals(inventory1.getActive(), item1.getActive());
        assertEquals(inventory1.getNameCardPortal(), item1.getNameCardPortal());
        assertEquals("Supplier Corporation A", item1.getSupplierName());

        // Verify second item
        InventoryDto.InventoryResponseFinal item2 = result.get(1);
        assertEquals(inventory2.getInventoryId(), item2.getInventoryId());
        assertEquals("Supplier Corporation B", item2.getSupplierName());

        verify(transferInventoryRepository, times(1))
                .getListInventoryV2(warehouseId, tag, isView);
    }

    @Test
    void testGetListInventoryByWarehouseIdV2_EmptyList() {
        // Given
        Integer warehouseId = 1;
        String tag = "available";
        Integer isView = 1;

        when(transferInventoryRepository.getListInventoryV2(warehouseId, tag, isView))
                .thenReturn(Collections.emptyList());

        // When
        List<InventoryDto.InventoryResponseFinal> result = transferInventoryService.getListInventoryByWarehouseIdV2(warehouseId, tag, isView);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(transferInventoryRepository, times(1))
                .getListInventoryV2(warehouseId, tag, isView);
    }

    @Test
    void testGetListInventoryByWarehouseIdV2_SingleItem() {
        // Given
        Integer warehouseId = 1;
        String tag = "available";
        Integer isView = 1;
        List<InventoryDto.InventoryResponse> repositoryResponse = Collections.singletonList(inventoryResponse1);

        when(transferInventoryRepository.getListInventoryV2(warehouseId, tag, isView))
                .thenReturn(repositoryResponse);

        // When
        List<InventoryDto.InventoryResponseFinal> result = transferInventoryService.getListInventoryByWarehouseIdV2(warehouseId, tag, isView);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        InventoryDto.InventoryResponseFinal item = result.get(0);
        assertEquals(inventory1.getInventoryId(), item.getInventoryId());
        assertEquals(inventory1.getCommodityNameL1(), item.getCommodityNameL1());
        assertEquals(inventory1.getQuantity(), item.getQuantity());
        assertEquals("Supplier Corporation A", item.getSupplierName());

        verify(transferInventoryRepository, times(1))
                .getListInventoryV2(warehouseId, tag, isView);
    }

    @Test
    void testGetListInventoryByWarehouseIdV2_WithDifferentWarehouseIds() {
        // Given
        Integer warehouseId = 2;
        String tag = "reserved";
        Integer isView = 0;

        // Create inventory for different warehouse
        TransferInventory inventoryForWarehouse2 = new TransferInventory();
        inventoryForWarehouse2.setInventoryId(3);
        inventoryForWarehouse2.setWareHouseID(2);
        inventoryForWarehouse2.setCommodityNameL1("Commodity for Warehouse 2");
        inventoryForWarehouse2.setQuantity(75);

        InventoryDto.InventoryResponse response = new InventoryDto.InventoryResponse();
        response.setTransferInventory(inventoryForWarehouse2);
        response.setSupplierName("Supplier for Warehouse 2");

        List<InventoryDto.InventoryResponse> repositoryResponse = Collections.singletonList(response);

        when(transferInventoryRepository.getListInventoryV2(warehouseId, tag, isView))
                .thenReturn(repositoryResponse);

        // When
        List<InventoryDto.InventoryResponseFinal> result = transferInventoryService.getListInventoryByWarehouseIdV2(warehouseId, tag, isView);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        InventoryDto.InventoryResponseFinal item = result.get(0);
        assertEquals(3, item.getInventoryId());
        assertEquals(2, item.getWareHouseID());
        assertEquals("Commodity for Warehouse 2", item.getCommodityNameL1());
        assertEquals(75, item.getQuantity());
        assertEquals("Supplier for Warehouse 2", item.getSupplierName());

        verify(transferInventoryRepository, times(1))
                .getListInventoryV2(warehouseId, tag, isView);
    }

    @Test
    void testGetListInventoryByWarehouseIdV2_BeanUtilsCopyPropertiesComprehensive() {
        // Given
        Integer warehouseId = 1;
        String tag = "test";
        Integer isView = 1;

        // Create a comprehensive TransferInventory with all fields populated
        TransferInventory comprehensiveInventory = new TransferInventory();
        comprehensiveInventory.setInventoryId(999);
        comprehensiveInventory.setCommodityTypeCategoryID(300);
        comprehensiveInventory.setWareHouseID(3);
        comprehensiveInventory.setGoodsReceiptNoteDetailID(700);
        comprehensiveInventory.setCommodityTypeCategoryIDL1("CAT_L1_COMP");
        comprehensiveInventory.setCommodityNameL1("Comprehensive Commodity L1");
        comprehensiveInventory.setCommodityCodeL1("CODE_COMP_L1");
        comprehensiveInventory.setCommodityTypeCategoryIDL2("CAT_L2_COMP");
        comprehensiveInventory.setCommodityNameL2("Comprehensive Commodity L2");
        comprehensiveInventory.setCommodityCodeL2("CODE_COMP_L2");
        comprehensiveInventory.setQuantity(999);
        comprehensiveInventory.setUnitPrice(new BigDecimal("999999.99"));
        comprehensiveInventory.setTotalAmount(new BigDecimal("998999001.00"));
        comprehensiveInventory.setInventoryParentId("PARENT_COMP");
        comprehensiveInventory.setExportQuantity(99);
        comprehensiveInventory.setActive(0);
        comprehensiveInventory.setNameCardPortal("Comprehensive Card Portal");

        InventoryDto.InventoryResponse comprehensiveResponse = new InventoryDto.InventoryResponse();
        comprehensiveResponse.setTransferInventory(comprehensiveInventory);
        comprehensiveResponse.setSupplierName("Comprehensive Supplier");

        List<InventoryDto.InventoryResponse> repositoryResponse = Collections.singletonList(comprehensiveResponse);

        when(transferInventoryRepository.getListInventoryV2(warehouseId, tag, isView))
                .thenReturn(repositoryResponse);

        // When
        List<InventoryDto.InventoryResponseFinal> result = transferInventoryService.getListInventoryByWarehouseIdV2(warehouseId, tag, isView);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        InventoryDto.InventoryResponseFinal item = result.get(0);
        // Verify that BeanUtils.copyProperties copied ALL properties from TransferInventory
        assertEquals(comprehensiveInventory.getInventoryId(), item.getInventoryId());
        assertEquals(comprehensiveInventory.getCommodityTypeCategoryID(), item.getCommodityTypeCategoryID());
        assertEquals(comprehensiveInventory.getWareHouseID(), item.getWareHouseID());
        assertEquals(comprehensiveInventory.getGoodsReceiptNoteDetailID(), item.getGoodsReceiptNoteDetailID());
        assertEquals(comprehensiveInventory.getCommodityTypeCategoryIDL1(), item.getCommodityTypeCategoryIDL1());
        assertEquals(comprehensiveInventory.getCommodityNameL1(), item.getCommodityNameL1());
        assertEquals(comprehensiveInventory.getCommodityCodeL1(), item.getCommodityCodeL1());
        assertEquals(comprehensiveInventory.getCommodityTypeCategoryIDL2(), item.getCommodityTypeCategoryIDL2());
        assertEquals(comprehensiveInventory.getCommodityNameL2(), item.getCommodityNameL2());
        assertEquals(comprehensiveInventory.getCommodityCodeL2(), item.getCommodityCodeL2());
        assertEquals(comprehensiveInventory.getQuantity(), item.getQuantity());
        assertEquals(comprehensiveInventory.getUnitPrice(), item.getUnitPrice());
        assertEquals(comprehensiveInventory.getTotalAmount(), item.getTotalAmount());
        assertEquals(comprehensiveInventory.getInventoryParentId(), item.getInventoryParentId());
        assertEquals(comprehensiveInventory.getExportQuantity(), item.getExportQuantity());
        assertEquals(comprehensiveInventory.getActive(), item.getActive());
        assertEquals(comprehensiveInventory.getNameCardPortal(), item.getNameCardPortal());
        assertEquals("Comprehensive Supplier", item.getSupplierName());

        verify(transferInventoryRepository, times(1))
                .getListInventoryV2(warehouseId, tag, isView);
    }
}