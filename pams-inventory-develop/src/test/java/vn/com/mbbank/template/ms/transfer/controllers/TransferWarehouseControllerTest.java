package vn.com.mbbank.template.ms.transfer.controllers;

import com.smart.client.utils.ResponseData;
import com.smart.common.enums.Status;
import com.smart.transfer.controller.TransferWarehouseController;
import com.smart.transfer.entity.TransferWarehouse;
import com.smart.transfer.service.TransferWarehouseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferWarehouseControllerTest {

    @Mock
    private TransferWarehouseService transferWarehouseService;

    @InjectMocks
    private TransferWarehouseController transferWarehouseController;

    private TransferWarehouse mockWarehouse1;
    private TransferWarehouse mockWarehouse2;

    @BeforeEach
    void setUp() {
        // Setup mock TransferWarehouse objects với các field thực tế từ entity
        mockWarehouse1 = TransferWarehouse.builder()
                .warehouseId(1)
                .code("WH001")
                .name("Main Warehouse")
                .organizationId(100)
                .parentId(null)
                .location("123 Main Street, District 1")
                .warehouseType("MAIN")
                .warehouseManagerId(500)
                .status(Status.IS_ACTIVE) // Sử dụng IS_ACTIVE thay vì ACTIVE
                .glCode("GL_WH001")
                .inputCode("INPUT_WH001")
                .build();

        mockWarehouse2 = TransferWarehouse.builder()
                .warehouseId(2)
                .code("WH002")
                .name("Branch Warehouse")
                .organizationId(100)
                .parentId(1)
                .location("456 Branch Street, District 2")
                .warehouseType("BRANCH")
                .warehouseManagerId(501)
                .status(Status.IS_ACTIVE) // Sử dụng IS_ACTIVE thay vì ACTIVE
                .glCode("GL_WH002")
                .inputCode("INPUT_WH002")
                .build();
    }

    @Test
    void getListWarehouse_SuccessWithMultipleItems() {
        // Given
        List<TransferWarehouse> warehouseList = Arrays.asList(mockWarehouse1, mockWarehouse2);
        when(transferWarehouseService.getListWarehouse()).thenReturn(warehouseList);

        // When
        ResponseEntity<ResponseData<List<TransferWarehouse>>> response =
                transferWarehouseController.getListWarehouse();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        ResponseData<List<TransferWarehouse>> responseBody = response.getBody();
        assertNotNull(responseBody.getData());
        assertEquals(2, responseBody.getData().size());
        assertEquals(0, responseBody.getCode());
        assertEquals("Successful!", responseBody.getMessage());
        assertEquals(200, responseBody.getStatus());

        // Verify warehouse data với các field thực tế
        TransferWarehouse firstWarehouse = responseBody.getData().get(0);
        assertEquals(1, firstWarehouse.getWarehouseId());
        assertEquals("WH001", firstWarehouse.getCode());
        assertEquals("Main Warehouse", firstWarehouse.getName());
        assertEquals(100, firstWarehouse.getOrganizationId());
        assertNull(firstWarehouse.getParentId());
        assertEquals("123 Main Street, District 1", firstWarehouse.getLocation());
        assertEquals("MAIN", firstWarehouse.getWarehouseType());
        assertEquals(500, firstWarehouse.getWarehouseManagerId());
        assertEquals(Status.IS_ACTIVE, firstWarehouse.getStatus());
        assertEquals("GL_WH001", firstWarehouse.getGlCode());
        assertEquals("INPUT_WH001", firstWarehouse.getInputCode());

        TransferWarehouse secondWarehouse = responseBody.getData().get(1);
        assertEquals(2, secondWarehouse.getWarehouseId());
        assertEquals("WH002", secondWarehouse.getCode());
        assertEquals("Branch Warehouse", secondWarehouse.getName());
        assertEquals(1, secondWarehouse.getParentId());
        assertEquals("BRANCH", secondWarehouse.getWarehouseType());
        assertEquals(Status.IS_ACTIVE, secondWarehouse.getStatus());

        verify(transferWarehouseService).getListWarehouse();
    }

    @Test
    void getListWarehouse_SuccessWithSingleItem() {
        // Given
        List<TransferWarehouse> warehouseList = Collections.singletonList(mockWarehouse1);
        when(transferWarehouseService.getListWarehouse()).thenReturn(warehouseList);

        // When
        ResponseEntity<ResponseData<List<TransferWarehouse>>> response =
                transferWarehouseController.getListWarehouse();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        ResponseData<List<TransferWarehouse>> responseBody = response.getBody();
        assertNotNull(responseBody.getData());
        assertEquals(1, responseBody.getData().size());
        assertEquals(0, responseBody.getCode());
        assertEquals("Successful!", responseBody.getMessage());
        assertEquals(200, responseBody.getStatus());

        TransferWarehouse resultWarehouse = responseBody.getData().get(0);
        assertEquals(1, resultWarehouse.getWarehouseId());
        assertEquals("WH001", resultWarehouse.getCode());
        assertEquals("Main Warehouse", resultWarehouse.getName());
        assertEquals(Status.IS_ACTIVE, resultWarehouse.getStatus());

        verify(transferWarehouseService).getListWarehouse();
    }

    @Test
    void getListWarehouse_SuccessWithEmptyList() {
        // Given
        List<TransferWarehouse> emptyList = Collections.emptyList();
        when(transferWarehouseService.getListWarehouse()).thenReturn(emptyList);

        // When
        ResponseEntity<ResponseData<List<TransferWarehouse>>> response =
                transferWarehouseController.getListWarehouse();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        ResponseData<List<TransferWarehouse>> responseBody = response.getBody();
        assertNotNull(responseBody.getData());
        assertTrue(responseBody.getData().isEmpty());
        assertEquals(0, responseBody.getCode());
        assertEquals("Successful!", responseBody.getMessage());
        assertEquals(200, responseBody.getStatus());

        verify(transferWarehouseService).getListWarehouse();
    }

    @Test
    void getListWarehouse_SuccessWithInactiveStatus() {
        // Given
        TransferWarehouse inactiveWarehouse = TransferWarehouse.builder()
                .warehouseId(3)
                .code("WH003")
                .name("Inactive Warehouse")
                .organizationId(100)
                .status(Status.IN_ACTIVE) // Sử dụng IN_ACTIVE thay vì INACTIVE
                .warehouseType("STORAGE")
                .glCode("GL_WH003")
                .inputCode("INPUT_WH003")
                .build();

        List<TransferWarehouse> warehouseList = Collections.singletonList(inactiveWarehouse);
        when(transferWarehouseService.getListWarehouse()).thenReturn(warehouseList);

        // When
        ResponseEntity<ResponseData<List<TransferWarehouse>>> response =
                transferWarehouseController.getListWarehouse();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        ResponseData<List<TransferWarehouse>> responseBody = response.getBody();
        assertEquals(1, responseBody.getData().size());
        assertEquals(Status.IN_ACTIVE, responseBody.getData().get(0).getStatus());
        assertEquals("Inactive Warehouse", responseBody.getData().get(0).getName());

        verify(transferWarehouseService).getListWarehouse();
    }

    @Test
    void getListWarehouse_SuccessWithDifferentStatuses() {
        // Given - Test nhiều trạng thái khác nhau
        TransferWarehouse draftWarehouse = TransferWarehouse.builder()
                .warehouseId(4)
                .code("WH_DRAFT")
                .name("Draft Warehouse")
                .status(Status.DRAFT)
                .build();

        TransferWarehouse createdWarehouse = TransferWarehouse.builder()
                .warehouseId(5)
                .code("WH_CREATED")
                .name("Created Warehouse")
                .status(Status.CREATED)
                .build();

        TransferWarehouse cancelledWarehouse = TransferWarehouse.builder()
                .warehouseId(6)
                .code("WH_CANCELLED")
                .name("Cancelled Warehouse")
                .status(Status.CANCELLED)
                .build();

        List<TransferWarehouse> warehouseList = Arrays.asList(draftWarehouse, createdWarehouse, cancelledWarehouse);
        when(transferWarehouseService.getListWarehouse()).thenReturn(warehouseList);

        // When
        ResponseEntity<ResponseData<List<TransferWarehouse>>> response =
                transferWarehouseController.getListWarehouse();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        ResponseData<List<TransferWarehouse>> responseBody = response.getBody();
        assertEquals(3, responseBody.getData().size());

        // Verify các status khác nhau
        assertEquals(Status.DRAFT, responseBody.getData().get(0).getStatus());
        assertEquals(Status.CREATED, responseBody.getData().get(1).getStatus());
        assertEquals(Status.CANCELLED, responseBody.getData().get(2).getStatus());

        verify(transferWarehouseService).getListWarehouse();
    }

    @Test
    void getListWarehouse_SuccessWithTransferStatuses() {
        // Given - Test các status liên quan đến điều chuyển
        TransferWarehouse transferringWarehouse = TransferWarehouse.builder()
                .warehouseId(7)
                .code("WH_TRANSFERRING")
                .name("Transferring Warehouse")
                .status(Status.TRANSFERRING)
                .build();

        TransferWarehouse receivedWarehouse = TransferWarehouse.builder()
                .warehouseId(8)
                .code("WH_RECEIVED")
                .name("Received Warehouse")
                .status(Status.RECEIVED)
                .build();

        List<TransferWarehouse> warehouseList = Arrays.asList(transferringWarehouse, receivedWarehouse);
        when(transferWarehouseService.getListWarehouse()).thenReturn(warehouseList);

        // When
        ResponseEntity<ResponseData<List<TransferWarehouse>>> response =
                transferWarehouseController.getListWarehouse();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        ResponseData<List<TransferWarehouse>> responseBody = response.getBody();
        assertEquals(2, responseBody.getData().size());

        assertEquals(Status.TRANSFERRING, responseBody.getData().get(0).getStatus());
        assertEquals(Status.RECEIVED, responseBody.getData().get(1).getStatus());

        verify(transferWarehouseService).getListWarehouse();
    }

    @Test
    void getListWarehouse_SuccessWithNullFields() {
        // Given
        TransferWarehouse warehouseWithNullFields = TransferWarehouse.builder()
                .warehouseId(9)
                .code(null)
                .name(null)
                .organizationId(null)
                .parentId(null)
                .location(null)
                .warehouseType(null)
                .warehouseManagerId(null)
                .status(null)
                .glCode(null)
                .inputCode(null)
                .build();

        List<TransferWarehouse> warehouseList = Collections.singletonList(warehouseWithNullFields);
        when(transferWarehouseService.getListWarehouse()).thenReturn(warehouseList);

        // When
        ResponseEntity<ResponseData<List<TransferWarehouse>>> response =
                transferWarehouseController.getListWarehouse();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        ResponseData<List<TransferWarehouse>> responseBody = response.getBody();
        assertNotNull(responseBody.getData());
        assertEquals(1, responseBody.getData().size());

        TransferWarehouse resultWarehouse = responseBody.getData().get(0);
        assertEquals(9, resultWarehouse.getWarehouseId());
        assertNull(resultWarehouse.getCode());
        assertNull(resultWarehouse.getName());
        assertNull(resultWarehouse.getOrganizationId());
        assertNull(resultWarehouse.getParentId());
        assertNull(resultWarehouse.getLocation());
        assertNull(resultWarehouse.getWarehouseType());
        assertNull(resultWarehouse.getWarehouseManagerId());
        assertNull(resultWarehouse.getStatus());
        assertNull(resultWarehouse.getGlCode());
        assertNull(resultWarehouse.getInputCode());

        verify(transferWarehouseService).getListWarehouse();
    }

    @Test
    void getListWarehouse_VerifyServiceCalledExactlyOnce() {
        // Given
        List<TransferWarehouse> warehouseList = Arrays.asList(mockWarehouse1, mockWarehouse2);
        when(transferWarehouseService.getListWarehouse()).thenReturn(warehouseList);

        // When
        ResponseEntity<ResponseData<List<TransferWarehouse>>> response =
                transferWarehouseController.getListWarehouse();

        // Then
        assertNotNull(response);

        // Verify service method was called exactly once
        verify(transferWarehouseService, times(1)).getListWarehouse();
        verifyNoMoreInteractions(transferWarehouseService);
    }

    @Test
    void getListWarehouse_ResponseStructureValidation() {
        // Given
        List<TransferWarehouse> warehouseList = Collections.singletonList(mockWarehouse1);
        when(transferWarehouseService.getListWarehouse()).thenReturn(warehouseList);

        // When
        ResponseEntity<ResponseData<List<TransferWarehouse>>> response =
                transferWarehouseController.getListWarehouse();

        // Then - Validate complete response structure
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        ResponseData<List<TransferWarehouse>> responseBody = response.getBody();
        assertNotNull(responseBody);

        // Validate response metadata
        assertEquals(0, responseBody.getCode());
        assertEquals("Successful!", responseBody.getMessage());
        assertEquals(200, responseBody.getStatus());

        // Validate data content
        assertNotNull(responseBody.getData());
        assertEquals(1, responseBody.getData().size());

        TransferWarehouse result = responseBody.getData().get(0);
        assertEquals(mockWarehouse1.getWarehouseId(), result.getWarehouseId());
        assertEquals(mockWarehouse1.getCode(), result.getCode());
        assertEquals(mockWarehouse1.getName(), result.getName());
        assertEquals(mockWarehouse1.getStatus(), result.getStatus());

        verify(transferWarehouseService).getListWarehouse();
    }

    @Test
    void getListWarehouse_WithVariousWarehouseTypes() {
        // Given - Create warehouses với các type khác nhau
        TransferWarehouse mainWarehouse = TransferWarehouse.builder()
                .warehouseId(10)
                .code("WH_MAIN")
                .name("Central Warehouse")
                .warehouseType("CENTRAL")
                .status(Status.IS_ACTIVE)
                .organizationId(200)
                .build();

        TransferWarehouse storageWarehouse = TransferWarehouse.builder()
                .warehouseId(11)
                .code("WH_STORAGE")
                .name("Cold Storage")
                .warehouseType("COLD_STORAGE")
                .status(Status.IS_ACTIVE)
                .organizationId(200)
                .build();

        TransferWarehouse retailWarehouse = TransferWarehouse.builder()
                .warehouseId(12)
                .code("WH_RETAIL")
                .name("Retail Point")
                .warehouseType("RETAIL")
                .status(Status.IS_ACTIVE)
                .organizationId(200)
                .build();

        List<TransferWarehouse> warehouseList = Arrays.asList(mainWarehouse, storageWarehouse, retailWarehouse);
        when(transferWarehouseService.getListWarehouse()).thenReturn(warehouseList);

        // When
        ResponseEntity<ResponseData<List<TransferWarehouse>>> response =
                transferWarehouseController.getListWarehouse();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        ResponseData<List<TransferWarehouse>> responseBody = response.getBody();
        assertEquals(3, responseBody.getData().size());

        // Verify various warehouse types
        assertEquals("CENTRAL", responseBody.getData().get(0).getWarehouseType());
        assertEquals("COLD_STORAGE", responseBody.getData().get(1).getWarehouseType());
        assertEquals("RETAIL", responseBody.getData().get(2).getWarehouseType());

        verify(transferWarehouseService).getListWarehouse();
    }

    @Test
    void getListWarehouse_WithParentChildRelationship() {
        // Given - Tạo warehouse có quan hệ parent-child
        TransferWarehouse parentWarehouse = TransferWarehouse.builder()
                .warehouseId(1)
                .code("WH_PARENT")
                .name("Parent Warehouse")
                .parentId(null)
                .status(Status.IS_ACTIVE)
                .build();

        TransferWarehouse childWarehouse = TransferWarehouse.builder()
                .warehouseId(2)
                .code("WH_CHILD")
                .name("Child Warehouse")
                .parentId(1)
                .status(Status.IS_ACTIVE)
                .build();

        List<TransferWarehouse> warehouseList = Arrays.asList(parentWarehouse, childWarehouse);
        when(transferWarehouseService.getListWarehouse()).thenReturn(warehouseList);

        // When
        ResponseEntity<ResponseData<List<TransferWarehouse>>> response =
                transferWarehouseController.getListWarehouse();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        ResponseData<List<TransferWarehouse>> responseBody = response.getBody();
        assertEquals(2, responseBody.getData().size());

        // Verify parent-child relationship
        assertNull(responseBody.getData().get(0).getParentId()); // Parent
        assertEquals(1, responseBody.getData().get(1).getParentId()); // Child

        verify(transferWarehouseService).getListWarehouse();
    }
}