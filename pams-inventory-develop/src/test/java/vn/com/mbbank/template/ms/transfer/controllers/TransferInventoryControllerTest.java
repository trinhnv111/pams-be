package vn.com.mbbank.template.ms.transfer.controllers;

import com.smart.client.utils.ResponseData;
import com.smart.transfer.controller.TransferInventoryController;
import com.smart.transfer.entity.TransferInventory;
import com.smart.transfer.model.response.InventoryDto;
import com.smart.transfer.service.TransferInventoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferInventoryControllerTest {

    @Mock
    private TransferInventoryService transferInventoryService;

    @InjectMocks
    private TransferInventoryController transferInventoryController;

    private TransferInventory mockTransferInventory;
    private InventoryDto.InventoryResponseFinal mockInventoryResponseFinal;

    @BeforeEach
    void setUp() {
        // Setup mock TransferInventory
        mockTransferInventory = TransferInventory.builder()
                .inventoryId(1)
                .wareHouseID(1)
                .commodityCodeL2("COMM001")
                .commodityNameL2("Commodity Name")
                .quantity(100)
                .unitPrice(BigDecimal.valueOf(1000))
                .totalAmount(BigDecimal.valueOf(100000))
                .build();

        // Setup mock InventoryResponseFinal (extends TransferInventory)
        mockInventoryResponseFinal = new InventoryDto.InventoryResponseFinal();
        mockInventoryResponseFinal.setInventoryId(1);
        mockInventoryResponseFinal.setWareHouseID(1);
        mockInventoryResponseFinal.setCommodityCodeL2("COMM001");
        mockInventoryResponseFinal.setCommodityNameL2("Commodity Name");
        mockInventoryResponseFinal.setQuantity(100);
        mockInventoryResponseFinal.setUnitPrice(BigDecimal.valueOf(1000));
        mockInventoryResponseFinal.setTotalAmount(BigDecimal.valueOf(100000));
        mockInventoryResponseFinal.setSupplierName("Supplier Name");
    }

    @Test
    void getListGoodsByWarehouseId_Success() {
        // Given
        Integer warehouseId = 1;
        String tag = "TAG001";
        List<TransferInventory> inventoryList = Arrays.asList(mockTransferInventory);

        when(transferInventoryService.getListInventoryByWarehouseId(warehouseId, tag))
                .thenReturn(inventoryList);

        // When
        ResponseEntity<ResponseData<List<TransferInventory>>> response =
                transferInventoryController.getListGoodsByWarehouseId(warehouseId, tag);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(inventoryList, response.getBody().getData());
        assertEquals(0, response.getBody().getCode());
        assertEquals("Successful!", response.getBody().getMessage());
        assertEquals(200, response.getBody().getStatus());

        verify(transferInventoryService).getListInventoryByWarehouseId(warehouseId, tag);
    }

    @Test
    void getListGoodsByWarehouseId_WithEmptyTag() {
        // Given
        Integer warehouseId = 1;
        String tag = "";
        List<TransferInventory> inventoryList = Arrays.asList(mockTransferInventory);

        when(transferInventoryService.getListInventoryByWarehouseId(warehouseId, ""))
                .thenReturn(inventoryList);

        // When
        ResponseEntity<ResponseData<List<TransferInventory>>> response =
                transferInventoryController.getListGoodsByWarehouseId(warehouseId, tag);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(inventoryList, response.getBody().getData());

        verify(transferInventoryService).getListInventoryByWarehouseId(warehouseId, "");
    }

    @Test
    void getListGoodsByWarehouseId_WithNullTag() {
        // Given
        Integer warehouseId = 1;
        String tag = null;
        List<TransferInventory> inventoryList = Arrays.asList(mockTransferInventory);

        when(transferInventoryService.getListInventoryByWarehouseId(warehouseId, null))
                .thenReturn(inventoryList);

        // When
        ResponseEntity<ResponseData<List<TransferInventory>>> response =
                transferInventoryController.getListGoodsByWarehouseId(warehouseId, tag);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(inventoryList, response.getBody().getData());

        verify(transferInventoryService).getListInventoryByWarehouseId(warehouseId, null);
    }

    @Test
    void getListGoodsByWarehouseId_EmptyResult() {
        // Given
        Integer warehouseId = 999;
        String tag = "NON_EXISTENT_TAG";
        List<TransferInventory> emptyList = Collections.emptyList();

        when(transferInventoryService.getListInventoryByWarehouseId(warehouseId, tag))
                .thenReturn(emptyList);

        // When
        ResponseEntity<ResponseData<List<TransferInventory>>> response =
                transferInventoryController.getListGoodsByWarehouseId(warehouseId, tag);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getData().isEmpty());
        assertEquals(0, response.getBody().getCode());
        assertEquals("Successful!", response.getBody().getMessage());

        verify(transferInventoryService).getListInventoryByWarehouseId(warehouseId, tag);
    }

    @Test
    void getListGoodsByWarehouseId_MultipleResults() {
        // Given
        Integer warehouseId = 1;
        String tag = "";

        TransferInventory inventory1 = TransferInventory.builder()
                .inventoryId(1)
                .wareHouseID(1)
                .commodityCodeL2("COMM001")
                .commodityNameL2("Commodity 1")
                .quantity(100)
                .build();

        TransferInventory inventory2 = TransferInventory.builder()
                .inventoryId(2)
                .wareHouseID(1)
                .commodityCodeL2("COMM002")
                .commodityNameL2("Commodity 2")
                .quantity(200)
                .build();

        List<TransferInventory> inventoryList = Arrays.asList(inventory1, inventory2);

        when(transferInventoryService.getListInventoryByWarehouseId(warehouseId, ""))
                .thenReturn(inventoryList);

        // When
        ResponseEntity<ResponseData<List<TransferInventory>>> response =
                transferInventoryController.getListGoodsByWarehouseId(warehouseId, "");

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().getData().size());
        assertEquals("COMM001", response.getBody().getData().get(0).getCommodityCodeL2());
        assertEquals("COMM002", response.getBody().getData().get(1).getCommodityCodeL2());

        verify(transferInventoryService).getListInventoryByWarehouseId(warehouseId, "");
    }

    @Test
    void getListGoodsByWarehouseIdV2_Success() {
        // Given
        Integer warehouseId = 1;
        String tag = "TAG001";
        Integer isView = 0;
        List<InventoryDto.InventoryResponseFinal> inventoryList = Arrays.asList(mockInventoryResponseFinal);

        when(transferInventoryService.getListInventoryByWarehouseIdV2(warehouseId, tag, isView))
                .thenReturn(inventoryList);

        // When
        ResponseEntity<ResponseData<List<InventoryDto.InventoryResponseFinal>>> response =
                transferInventoryController.getListGoodsByWarehouseIdV2(warehouseId, tag, isView);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(inventoryList, response.getBody().getData());
        assertEquals(0, response.getBody().getCode());
        assertEquals("Successful!", response.getBody().getMessage());
        assertEquals(200, response.getBody().getStatus());

        // Verify that InventoryResponseFinal contains both TransferInventory fields and SupplierName
        InventoryDto.InventoryResponseFinal resultItem = response.getBody().getData().get(0);
        assertEquals(1, resultItem.getInventoryId());
        assertEquals("COMM001", resultItem.getCommodityCodeL2());
        assertEquals("Supplier Name", resultItem.getSupplierName());

        verify(transferInventoryService).getListInventoryByWarehouseIdV2(warehouseId, tag, isView);
    }

    @Test
    void getListGoodsByWarehouseIdV2_WithEmptyTag() {
        // Given
        Integer warehouseId = 1;
        String tag = "";
        Integer isView = 0;
        List<InventoryDto.InventoryResponseFinal> inventoryList = Arrays.asList(mockInventoryResponseFinal);

        when(transferInventoryService.getListInventoryByWarehouseIdV2(warehouseId, "", isView))
                .thenReturn(inventoryList);

        // When
        ResponseEntity<ResponseData<List<InventoryDto.InventoryResponseFinal>>> response =
                transferInventoryController.getListGoodsByWarehouseIdV2(warehouseId, tag, isView);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(inventoryList, response.getBody().getData());

        verify(transferInventoryService).getListInventoryByWarehouseIdV2(warehouseId, "", isView);
    }

    @Test
    void getListGoodsByWarehouseIdV2_WithNullTag() {
        // Given
        Integer warehouseId = 1;
        String tag = null;
        Integer isView = 0;
        List<InventoryDto.InventoryResponseFinal> inventoryList = Arrays.asList(mockInventoryResponseFinal);

        when(transferInventoryService.getListInventoryByWarehouseIdV2(warehouseId, null, isView))
                .thenReturn(inventoryList);

        // When
        ResponseEntity<ResponseData<List<InventoryDto.InventoryResponseFinal>>> response =
                transferInventoryController.getListGoodsByWarehouseIdV2(warehouseId, tag, isView);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(inventoryList, response.getBody().getData());

        verify(transferInventoryService).getListInventoryByWarehouseIdV2(warehouseId, null, isView);
    }

    @Test
    void getListGoodsByWarehouseIdV2_WithIsView1() {
        // Given
        Integer warehouseId = 1;
        String tag = "TAG001";
        Integer isView = 1;
        List<InventoryDto.InventoryResponseFinal> inventoryList = Arrays.asList(mockInventoryResponseFinal);

        when(transferInventoryService.getListInventoryByWarehouseIdV2(warehouseId, tag, isView))
                .thenReturn(inventoryList);

        // When
        ResponseEntity<ResponseData<List<InventoryDto.InventoryResponseFinal>>> response =
                transferInventoryController.getListGoodsByWarehouseIdV2(warehouseId, tag, isView);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(inventoryList, response.getBody().getData());

        verify(transferInventoryService).getListInventoryByWarehouseIdV2(warehouseId, tag, isView);
    }

    @Test
    void getListGoodsByWarehouseIdV2_WithIsView2() {
        // Given
        Integer warehouseId = 1;
        String tag = "TAG001";
        Integer isView = 2;
        List<InventoryDto.InventoryResponseFinal> inventoryList = Arrays.asList(mockInventoryResponseFinal);

        when(transferInventoryService.getListInventoryByWarehouseIdV2(warehouseId, tag, isView))
                .thenReturn(inventoryList);

        // When
        ResponseEntity<ResponseData<List<InventoryDto.InventoryResponseFinal>>> response =
                transferInventoryController.getListGoodsByWarehouseIdV2(warehouseId, tag, isView);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(inventoryList, response.getBody().getData());

        verify(transferInventoryService).getListInventoryByWarehouseIdV2(warehouseId, tag, isView);
    }

    @Test
    void getListGoodsByWarehouseIdV2_WithNegativeIsView() {
        // Given
        Integer warehouseId = 1;
        String tag = "TAG001";
        Integer isView = -1;
        List<InventoryDto.InventoryResponseFinal> inventoryList = Arrays.asList(mockInventoryResponseFinal);

        when(transferInventoryService.getListInventoryByWarehouseIdV2(warehouseId, tag, isView))
                .thenReturn(inventoryList);

        // When
        ResponseEntity<ResponseData<List<InventoryDto.InventoryResponseFinal>>> response =
                transferInventoryController.getListGoodsByWarehouseIdV2(warehouseId, tag, isView);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(inventoryList, response.getBody().getData());

        verify(transferInventoryService).getListInventoryByWarehouseIdV2(warehouseId, tag, isView);
    }

    @Test
    void getListGoodsByWarehouseIdV2_EmptyResult() {
        // Given
        Integer warehouseId = 999;
        String tag = "NON_EXISTENT_TAG";
        Integer isView = 0;
        List<InventoryDto.InventoryResponseFinal> emptyList = Collections.emptyList();

        when(transferInventoryService.getListInventoryByWarehouseIdV2(warehouseId, tag, isView))
                .thenReturn(emptyList);

        // When
        ResponseEntity<ResponseData<List<InventoryDto.InventoryResponseFinal>>> response =
                transferInventoryController.getListGoodsByWarehouseIdV2(warehouseId, tag, isView);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getData().isEmpty());

        verify(transferInventoryService).getListInventoryByWarehouseIdV2(warehouseId, tag, isView);
    }

    @Test
    void getListGoodsByWarehouseIdV2_MultipleResults() {
        // Given
        Integer warehouseId = 1;
        String tag = "";
        Integer isView = 0;

        InventoryDto.InventoryResponseFinal response1 = new InventoryDto.InventoryResponseFinal();
        response1.setInventoryId(1);
        response1.setWareHouseID(1);
        response1.setCommodityCodeL2("COMM001");
        response1.setCommodityNameL2("Commodity 1");
        response1.setQuantity(100);
        response1.setSupplierName("Supplier 1");

        InventoryDto.InventoryResponseFinal response2 = new InventoryDto.InventoryResponseFinal();
        response2.setInventoryId(2);
        response2.setWareHouseID(1);
        response2.setCommodityCodeL2("COMM002");
        response2.setCommodityNameL2("Commodity 2");
        response2.setQuantity(200);
        response2.setSupplierName("Supplier 2");

        List<InventoryDto.InventoryResponseFinal> inventoryList = Arrays.asList(response1, response2);

        when(transferInventoryService.getListInventoryByWarehouseIdV2(warehouseId, "", isView))
                .thenReturn(inventoryList);

        // When
        ResponseEntity<ResponseData<List<InventoryDto.InventoryResponseFinal>>> response =
                transferInventoryController.getListGoodsByWarehouseIdV2(warehouseId, "", isView);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().getData().size());

        // Verify first item
        assertEquals("COMM001", response.getBody().getData().get(0).getCommodityCodeL2());
        assertEquals("Supplier 1", response.getBody().getData().get(0).getSupplierName());
        assertEquals(100, response.getBody().getData().get(0).getQuantity());

        // Verify second item
        assertEquals("COMM002", response.getBody().getData().get(1).getCommodityCodeL2());
        assertEquals("Supplier 2", response.getBody().getData().get(1).getSupplierName());
        assertEquals(200, response.getBody().getData().get(1).getQuantity());

        verify(transferInventoryService).getListInventoryByWarehouseIdV2(warehouseId, "", isView);
    }

    @Test
    void getListGoodsByWarehouseIdV2_WithNullWarehouseId() {
        // Given
        Integer warehouseId = null;
        String tag = "TAG001";
        Integer isView = 0;
        List<InventoryDto.InventoryResponseFinal> inventoryList = Collections.emptyList();

        when(transferInventoryService.getListInventoryByWarehouseIdV2(warehouseId, tag, isView))
                .thenReturn(inventoryList);

        // When
        ResponseEntity<ResponseData<List<InventoryDto.InventoryResponseFinal>>> response =
                transferInventoryController.getListGoodsByWarehouseIdV2(warehouseId, tag, isView);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getData().isEmpty());

        verify(transferInventoryService).getListInventoryByWarehouseIdV2(warehouseId, tag, isView);
    }

    @Test
    void getListGoodsByWarehouseId_WithNullWarehouseId() {
        // Given
        Integer warehouseId = null;
        String tag = "TAG001";
        List<TransferInventory> inventoryList = Collections.emptyList();

        when(transferInventoryService.getListInventoryByWarehouseId(warehouseId, tag))
                .thenReturn(inventoryList);

        // When
        ResponseEntity<ResponseData<List<TransferInventory>>> response =
                transferInventoryController.getListGoodsByWarehouseId(warehouseId, tag);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getData().isEmpty());

        verify(transferInventoryService).getListInventoryByWarehouseId(warehouseId, tag);
    }

    @Test
    void getListGoodsByWarehouseIdV2_WithSpecialCharactersInTag() {
        // Given
        Integer warehouseId = 1;
        String tag = "TAG-001_SPECIAL@123";
        Integer isView = 0;
        List<InventoryDto.InventoryResponseFinal> inventoryList = Arrays.asList(mockInventoryResponseFinal);

        when(transferInventoryService.getListInventoryByWarehouseIdV2(warehouseId, tag, isView))
                .thenReturn(inventoryList);

        // When
        ResponseEntity<ResponseData<List<InventoryDto.InventoryResponseFinal>>> response =
                transferInventoryController.getListGoodsByWarehouseIdV2(warehouseId, tag, isView);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(inventoryList, response.getBody().getData());

        verify(transferInventoryService).getListInventoryByWarehouseIdV2(warehouseId, tag, isView);
    }

    @Test
    void getListGoodsByWarehouseId_WithSpecialCharactersInTag() {
        // Given
        Integer warehouseId = 1;
        String tag = "TAG-001_SPECIAL@123";
        List<TransferInventory> inventoryList = Arrays.asList(mockTransferInventory);

        when(transferInventoryService.getListInventoryByWarehouseId(warehouseId, tag))
                .thenReturn(inventoryList);

        // When
        ResponseEntity<ResponseData<List<TransferInventory>>> response =
                transferInventoryController.getListGoodsByWarehouseId(warehouseId, tag);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(inventoryList, response.getBody().getData());

        verify(transferInventoryService).getListInventoryByWarehouseId(warehouseId, tag);
    }

    @Test
    void getListGoodsByWarehouseIdV2_WithSupplierNameNull() {
        // Given
        Integer warehouseId = 1;
        String tag = "TAG001";
        Integer isView = 0;

        InventoryDto.InventoryResponseFinal responseWithNullSupplier = new InventoryDto.InventoryResponseFinal();
        responseWithNullSupplier.setInventoryId(1);
        responseWithNullSupplier.setWareHouseID(1);
        responseWithNullSupplier.setCommodityCodeL2("COMM001");
        responseWithNullSupplier.setCommodityNameL2("Commodity Name");
        responseWithNullSupplier.setQuantity(100);
        responseWithNullSupplier.setSupplierName(null); // Null supplier name

        List<InventoryDto.InventoryResponseFinal> inventoryList = Arrays.asList(responseWithNullSupplier);

        when(transferInventoryService.getListInventoryByWarehouseIdV2(warehouseId, tag, isView))
                .thenReturn(inventoryList);

        // When
        ResponseEntity<ResponseData<List<InventoryDto.InventoryResponseFinal>>> response =
                transferInventoryController.getListGoodsByWarehouseIdV2(warehouseId, tag, isView);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        assertNull(response.getBody().getData().get(0).getSupplierName());

        verify(transferInventoryService).getListInventoryByWarehouseIdV2(warehouseId, tag, isView);
    }

    @Test
    void getListGoodsByWarehouseIdV2_WithEmptySupplierName() {
        // Given
        Integer warehouseId = 1;
        String tag = "TAG001";
        Integer isView = 0;

        InventoryDto.InventoryResponseFinal responseWithEmptySupplier = new InventoryDto.InventoryResponseFinal();
        responseWithEmptySupplier.setInventoryId(1);
        responseWithEmptySupplier.setWareHouseID(1);
        responseWithEmptySupplier.setCommodityCodeL2("COMM001");
        responseWithEmptySupplier.setCommodityNameL2("Commodity Name");
        responseWithEmptySupplier.setQuantity(100);
        responseWithEmptySupplier.setSupplierName(""); // Empty supplier name

        List<InventoryDto.InventoryResponseFinal> inventoryList = Arrays.asList(responseWithEmptySupplier);

        when(transferInventoryService.getListInventoryByWarehouseIdV2(warehouseId, tag, isView))
                .thenReturn(inventoryList);

        // When
        ResponseEntity<ResponseData<List<InventoryDto.InventoryResponseFinal>>> response =
                transferInventoryController.getListGoodsByWarehouseIdV2(warehouseId, tag, isView);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("", response.getBody().getData().get(0).getSupplierName());

        verify(transferInventoryService).getListInventoryByWarehouseIdV2(warehouseId, tag, isView);
    }
}