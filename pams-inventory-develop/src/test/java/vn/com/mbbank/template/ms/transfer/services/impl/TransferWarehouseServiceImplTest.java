package vn.com.mbbank.template.ms.transfer.services.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.smart.transfer.entity.TransferWarehouse;
import com.smart.transfer.repository.request.TransferWarehouseRepository;
import com.smart.transfer.service.impl.TransferWarehouseServiceImpl;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TransferWarehouseServiceImplTest {

    @Mock
    private TransferWarehouseRepository transferWarehouseRepository;

    @InjectMocks
    private TransferWarehouseServiceImpl transferWarehouseService;

    private TransferWarehouse warehouse1;
    private TransferWarehouse warehouse2;
    private List<TransferWarehouse> expectedWarehouses;

    @BeforeEach
    void setUp() {
        // Initialize test data
        warehouse1 = new TransferWarehouse();
        warehouse1.setWarehouseId(1);
        warehouse1.setName("Warehouse 1");

        warehouse2 = new TransferWarehouse();
        warehouse2.setWarehouseId(2);
        warehouse2.setName("Warehouse 2");

        expectedWarehouses = Arrays.asList(warehouse1, warehouse2);
    }

    @Test
    void testGetListWarehouse_Success() {

        // When
        List<TransferWarehouse> actualWarehouses = transferWarehouseService.getListWarehouse();

        // Then
        assertNotNull(actualWarehouses);
        assertEquals(2, actualWarehouses.size());
        assertEquals(expectedWarehouses, actualWarehouses);

    }

    @Test
    void testGetListWarehouse_EmptyList() {


        // When
        List<TransferWarehouse> actualWarehouses = transferWarehouseService.getListWarehouse();

        // Then
        assertNotNull(actualWarehouses);
        assertTrue(actualWarehouses.isEmpty());
    }

    @Test
    void testGetListWarehouse_NullCheck() {

        // When
        List<TransferWarehouse> actualWarehouses = transferWarehouseService.getListWarehouse();

        // Then
        assertNull(actualWarehouses);
    }

    @Test
    void testGetListWarehouse_VerifyGlobalConstantValue() {

        // When
        List<TransferWarehouse> actualWarehouses = transferWarehouseService.getListWarehouse();

        // Then
        assertNotNull(actualWarehouses);
    }
}