package vn.com.mbbank.template.ms.transfer.services.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.smart.client.exceptions.ApplicationException;
import com.smart.transfer.entity.TransferInventory;
import com.smart.transfer.entity.TransferTransferDetail;
import com.smart.transfer.entity.TransferTransferInventoryContract;
import com.smart.transfer.entity.TransferTransferOrder;
import com.smart.transfer.model.request.TransferDetailRequest;
import com.smart.transfer.model.request.TransferInventoryRequest;
import com.smart.transfer.model.request.TransferSaveRequest;
import com.smart.transfer.repository.TransferInventoryRepository;
import com.smart.transfer.repository.TransferTransferDetailRepository;
import com.smart.transfer.repository.TransferInventoryContractRepository;
import com.smart.transfer.repository.TransferOrderRepository;
import com.smart.transfer.service.impl.ReceivingTransfersServiceImpl;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReceivingTransfersServiceImplTest {

    @Mock
    private TransferOrderRepository transferOrderRepository;

    @Mock
    private TransferTransferDetailRepository transferDetailRepository;

    @Mock
    private TransferInventoryRepository inventoryRepository;

    @Mock
    private TransferInventoryContractRepository transferInventoryContractRepository;

    @InjectMocks
    private ReceivingTransfersServiceImpl receivingTransfersService;

    private TransferSaveRequest validRequest;
    private TransferTransferOrder validTransferOrder;
    private TransferTransferDetail validTransferDetail;
    private TransferInventory validInventory;
    private TransferTransferInventoryContract validContract;

    @BeforeEach
    void setUp() {
        // Setup valid transfer order
        validTransferOrder = new TransferTransferOrder();
        validTransferOrder.setTransferOrderId(1);
        validTransferOrder.setDeleted(0);
        validTransferOrder.setFromWarehouseId(100);
        validTransferOrder.setToWarehouseId(200);

        // Setup valid transfer detail
        validTransferDetail = new TransferTransferDetail();
        validTransferDetail.setTransferDetailsId(10);
        validTransferDetail.setDeleted(0);
        validTransferDetail.setQuantityOrder(100);

        // Setup valid inventory
        validInventory = new TransferInventory();
        validInventory.setInventoryId(1000);
        validInventory.setDeleted(0);
        validInventory.setWareHouseID(100);
        validInventory.setQuantity(50);
        validInventory.setCommodityTypeCategoryID(500);
        validInventory.setGoodsReceiptNoteDetailID(600);
        validInventory.setVersion(1);

        // Setup valid contract
        validContract = new TransferTransferInventoryContract();
        validContract.setTransferDetailsId(10);
        validContract.setInventoryId(1000);
        validContract.setContractNo("CONTRACT001");
        validContract.setAssignmentCode("ASSIGN001");
        validContract.setTransferQuantity(10);
        validContract.setDeleted(0);
        validContract.setVersion(1);

        // Setup valid request
        TransferInventoryRequest inventoryRequest = new TransferInventoryRequest();
        inventoryRequest.setInventoryId(1000);
        inventoryRequest.setTransferQuantity(20);
        inventoryRequest.setContractNo("CONTRACT001");
        inventoryRequest.setAssignmentCode("ASSIGN001");

        TransferDetailRequest detailRequest = new TransferDetailRequest();
        detailRequest.setTransferDetailsId(10);
        detailRequest.setIncludePrintedMaterials(false);
        detailRequest.setInventoryTransfers(Arrays.asList(inventoryRequest));

        validRequest = new TransferSaveRequest();
        validRequest.setTransferOrderId(1);
        validRequest.setDetails(Arrays.asList(detailRequest));
    }

    @Test
    void saveReceivingTransfers_WithValidRequest_ShouldProcessSuccessfully() {
        // Arrange
        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(validTransferOrder));
        when(transferDetailRepository.findById(10)).thenReturn(Optional.of(validTransferDetail));
        when(transferInventoryContractRepository.findExistingContract(10, 1000, "CONTRACT001", "ASSIGN001"))
                .thenReturn(Optional.of(validContract));
        when(inventoryRepository.findById(1000)).thenReturn(Optional.of(validInventory));
        when(inventoryRepository.findByCommodityAndWarehouseAndGRN(500, 200, 600))
                .thenReturn(Optional.empty());
        when(inventoryRepository.save(any(TransferInventory.class))).thenReturn(validInventory);
        when(transferInventoryContractRepository.save(any(TransferTransferInventoryContract.class)))
                .thenReturn(validContract);

        // Act & Assert
        assertDoesNotThrow(() -> receivingTransfersService.saveReceivingTransfers(validRequest));

        // Verify
        verify(transferOrderRepository, times(1)).findById(1);
        verify(transferDetailRepository, times(1)).findById(10);
        verify(transferInventoryContractRepository, times(1)).findExistingContract(10, 1000, "CONTRACT001", "ASSIGN001");
        verify(inventoryRepository, atLeastOnce()).save(any(TransferInventory.class));
        verify(transferInventoryContractRepository, times(1)).save(any(TransferTransferInventoryContract.class));
    }

    @Test
    void saveReceivingTransfers_WithTransferOrderNotFound_ShouldThrowException() {
        // Arrange
        when(transferOrderRepository.findById(1)).thenReturn(Optional.empty());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> receivingTransfersService.saveReceivingTransfers(validRequest));
        assertEquals("Transfer order not found", exception.getMessage());
    }

    @Test
    void saveReceivingTransfers_WithDeletedTransferOrder_ShouldThrowException() {
        // Arrange
        validTransferOrder.setDeleted(1);
        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(validTransferOrder));

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> receivingTransfersService.saveReceivingTransfers(validRequest));
        assertEquals("Transfer order has been deleted", exception.getMessage());
    }

    @Test
    void saveReceivingTransfers_WithTransferDetailNotFound_ShouldThrowException() {
        // Arrange
        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(validTransferOrder));
        when(transferDetailRepository.findById(10)).thenReturn(Optional.empty());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> receivingTransfersService.saveReceivingTransfers(validRequest));
        assertEquals("Transfer detail not found", exception.getMessage());
    }

    @Test
    void saveReceivingTransfers_WithDeletedTransferDetail_ShouldThrowException() {
        // Arrange
        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(validTransferOrder));
        validTransferDetail.setDeleted(1);
        when(transferDetailRepository.findById(10)).thenReturn(Optional.of(validTransferDetail));

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> receivingTransfersService.saveReceivingTransfers(validRequest));
        assertEquals("Transfer detail has been deleted", exception.getMessage());
    }

    @Test
    void saveReceivingTransfers_WithExceededTransferQuantity_ShouldThrowException() {
        // Arrange
        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(validTransferOrder));
        when(transferDetailRepository.findById(10)).thenReturn(Optional.of(validTransferDetail));

        // Create request with quantity exceeding order quantity
        TransferInventoryRequest inventoryRequest = new TransferInventoryRequest();
        inventoryRequest.setInventoryId(1000);
        inventoryRequest.setTransferQuantity(150); // Exceeds 100

        TransferDetailRequest detailRequest = new TransferDetailRequest();
        detailRequest.setTransferDetailsId(10);
        detailRequest.setIncludePrintedMaterials(false);
        detailRequest.setInventoryTransfers(Arrays.asList(inventoryRequest));

        TransferSaveRequest request = new TransferSaveRequest();
        request.setTransferOrderId(1);
        request.setDetails(Arrays.asList(detailRequest));

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> receivingTransfersService.saveReceivingTransfers(request));
        assertTrue(exception.getMessage().contains("Total transfer quantity (150) exceeds order quantity (100)"));
    }

    @Test
    void saveReceivingTransfers_WithZeroTransferQuantity_ShouldSkipProcessing() {
        // Arrange
        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(validTransferOrder));
        when(transferDetailRepository.findById(10)).thenReturn(Optional.of(validTransferDetail));

        // Create request with zero transfer quantity
        TransferInventoryRequest inventoryRequest = new TransferInventoryRequest();
        inventoryRequest.setInventoryId(1000);
        inventoryRequest.setTransferQuantity(0); // Zero quantity

        TransferDetailRequest detailRequest = new TransferDetailRequest();
        detailRequest.setTransferDetailsId(10);
        detailRequest.setIncludePrintedMaterials(false);
        detailRequest.setInventoryTransfers(Arrays.asList(inventoryRequest));

        TransferSaveRequest request = new TransferSaveRequest();
        request.setTransferOrderId(1);
        request.setDetails(Arrays.asList(detailRequest));

        // Act & Assert
        assertDoesNotThrow(() -> receivingTransfersService.saveReceivingTransfers(request));

        // Verify that contract operations are not called for zero quantity
        verify(transferInventoryContractRepository, never()).findExistingContract(anyInt(), anyInt(), anyString(), anyString());
    }

    @Test
    void saveReceivingTransfers_WithContractNotFound_ShouldThrowException() {
        // Arrange
        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(validTransferOrder));
        when(transferDetailRepository.findById(10)).thenReturn(Optional.of(validTransferDetail));
        when(transferInventoryContractRepository.findExistingContract(10, 1000, "CONTRACT001", "ASSIGN001"))
                .thenReturn(Optional.empty());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> receivingTransfersService.saveReceivingTransfers(validRequest));
        assertEquals("Contract not found", exception.getMessage());
    }

    @Test
    void saveReceivingTransfers_WithInventoryNotFound_ShouldThrowException() {
        // Arrange
        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(validTransferOrder));
        when(transferDetailRepository.findById(10)).thenReturn(Optional.of(validTransferDetail));
        when(transferInventoryContractRepository.findExistingContract(10, 1000, "CONTRACT001", "ASSIGN001"))
                .thenReturn(Optional.of(validContract));
        when(inventoryRepository.findById(1000)).thenReturn(Optional.empty());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> receivingTransfersService.saveReceivingTransfers(validRequest));
        assertEquals("Inventory not found or invalid", exception.getMessage());
    }

    @Test
    void saveReceivingTransfers_WithInsufficientInventory_ShouldThrowException() {
        // Arrange
        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(validTransferOrder));
        when(transferDetailRepository.findById(10)).thenReturn(Optional.of(validTransferDetail));
        when(transferInventoryContractRepository.findExistingContract(10, 1000, "CONTRACT001", "ASSIGN001"))
                .thenReturn(Optional.of(validContract));

        // Set up inventory with insufficient quantity
        validInventory.setQuantity(5); // Only 5 available
        when(inventoryRepository.findById(1000)).thenReturn(Optional.of(validInventory));

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> receivingTransfersService.saveReceivingTransfers(validRequest));
        assertTrue(exception.getMessage().contains("Not enough inventory quantity"));
    }

    @Test
    void saveReceivingTransfers_WithIncludePrintedMaterials_ShouldProcessPrintedMaterials() {
        // Arrange
        validRequest.getDetails().get(0).setIncludePrintedMaterials(true);

        // Setup main inventory with parent IDs
        validInventory.setInventoryParentId("2000,2001");

        // Setup printed material inventories
        TransferInventory printedMaterial1 = new TransferInventory();
        printedMaterial1.setInventoryId(2000);
        printedMaterial1.setDeleted(0);
        printedMaterial1.setWareHouseID(100);
        printedMaterial1.setQuantity(30);
        printedMaterial1.setCommodityTypeCategoryID(501);
        printedMaterial1.setGoodsReceiptNoteDetailID(601);

        TransferInventory printedMaterial2 = new TransferInventory();
        printedMaterial2.setInventoryId(2001);
        printedMaterial2.setDeleted(0);
        printedMaterial2.setWareHouseID(100);
        printedMaterial2.setQuantity(30);
        printedMaterial2.setCommodityTypeCategoryID(502);
        printedMaterial2.setGoodsReceiptNoteDetailID(602);

        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(validTransferOrder));
        when(transferDetailRepository.findById(10)).thenReturn(Optional.of(validTransferDetail));
        when(transferInventoryContractRepository.findExistingContract(10, 1000, "CONTRACT001", "ASSIGN001"))
                .thenReturn(Optional.of(validContract));
        when(inventoryRepository.findById(1000)).thenReturn(Optional.of(validInventory));
        when(inventoryRepository.findById(2000)).thenReturn(Optional.of(printedMaterial1));
        when(inventoryRepository.findById(2001)).thenReturn(Optional.of(printedMaterial2));
        when(inventoryRepository.findByCommodityAndWarehouseAndGRN(anyInt(), anyInt(), anyInt()))
                .thenReturn(Optional.empty());
        when(inventoryRepository.save(any(TransferInventory.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(transferInventoryContractRepository.save(any(TransferTransferInventoryContract.class)))
                .thenReturn(validContract);

        // Act & Assert
        assertDoesNotThrow(() -> receivingTransfersService.saveReceivingTransfers(validRequest));

        // Verify that printed materials are processed
        verify(inventoryRepository, times(1)).findById(2000);
        verify(inventoryRepository, times(1)).findById(2001);
        verify(inventoryRepository, atLeast(3)).save(any(TransferInventory.class));
    }

    @Test
    void saveReceivingTransfers_WithExistingDestinationInventory_ShouldUpdateQuantity() {
        // Arrange
        TransferInventory existingDestinationInventory = new TransferInventory();
        existingDestinationInventory.setInventoryId(3000);
        existingDestinationInventory.setQuantity(15);
        existingDestinationInventory.setVersion(2);

        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(validTransferOrder));
        when(transferDetailRepository.findById(10)).thenReturn(Optional.of(validTransferDetail));
        when(transferInventoryContractRepository.findExistingContract(10, 1000, "CONTRACT001", "ASSIGN001"))
                .thenReturn(Optional.of(validContract));
        when(inventoryRepository.findById(1000)).thenReturn(Optional.of(validInventory));
        when(inventoryRepository.findByCommodityAndWarehouseAndGRN(500, 200, 600))
                .thenReturn(Optional.of(existingDestinationInventory));
        when(inventoryRepository.save(any(TransferInventory.class))).thenReturn(existingDestinationInventory);
        when(transferInventoryContractRepository.save(any(TransferTransferInventoryContract.class)))
                .thenReturn(validContract);

        // Act & Assert
        assertDoesNotThrow(() -> receivingTransfersService.saveReceivingTransfers(validRequest));

        // Verify that existing inventory is updated
        verify(inventoryRepository, times(1)).save(existingDestinationInventory);
    }

    @Test
    void saveTransferInventoryContract_WithValidData_ShouldProcessSuccessfully() {
        // Arrange
        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(validTransferOrder));
        when(transferOrderRepository.updateStatus(1L, 15)).thenReturn(1);
        when(transferDetailRepository.findTransferDetailIdsByTransferOrderId(1))
                .thenReturn(Arrays.asList(10, 11));

        List<Object[]> inventoryData = Arrays.asList(
                new Object[]{10, 1000, "CONTRACT001", "ASSIGN001"},
                new Object[]{10, 1001, "CONTRACT002", "ASSIGN002"}
        );
        when(transferInventoryContractRepository.findTransferInventoryContractData(10))
                .thenReturn(inventoryData);
        when(transferInventoryContractRepository.findTransferInventoryContractData(11))
                .thenReturn(Collections.emptyList());
        when(transferInventoryContractRepository.saveAll(anyList())).thenReturn(Collections.emptyList());

        // Act & Assert
        assertDoesNotThrow(() -> receivingTransfersService.saveTransferInventoryContract(1));

        // Verify
        verify(transferOrderRepository, times(1)).findById(1);
        verify(transferOrderRepository, times(1)).updateStatus(1L, 15);
        verify(transferDetailRepository, times(1)).findTransferDetailIdsByTransferOrderId(1);
        verify(transferInventoryContractRepository, times(1)).saveAll(anyList());
    }

    @Test
    void saveTransferInventoryContract_WithTransferOrderNotFound_ShouldThrowException() {
        // Arrange
        when(transferOrderRepository.findById(1)).thenReturn(Optional.empty());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> receivingTransfersService.saveTransferInventoryContract(1));
        assertEquals("Transfer order not found", exception.getMessage());
    }

    @Test
    void saveTransferInventoryContract_WithNoInventoryData_ShouldSkipSaving() {
        // Arrange
        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(validTransferOrder));
        when(transferOrderRepository.updateStatus(1L, 15)).thenReturn(1);
        when(transferDetailRepository.findTransferDetailIdsByTransferOrderId(1))
                .thenReturn(Arrays.asList(10));
        when(transferInventoryContractRepository.findTransferInventoryContractData(10))
                .thenReturn(Collections.emptyList());

        // Act & Assert
        assertDoesNotThrow(() -> receivingTransfersService.saveTransferInventoryContract(1));

        // Verify that saveAll is not called when no data
        verify(transferInventoryContractRepository, never()).saveAll(anyList());
    }

    @Test
    void saveReceivingTransfers_WithMultipleDetails_ShouldProcessAll() {
        // Arrange
        TransferInventoryRequest inventoryRequest2 = new TransferInventoryRequest();
        inventoryRequest2.setInventoryId(1001);
        inventoryRequest2.setTransferQuantity(15);
        inventoryRequest2.setContractNo("CONTRACT002");
        inventoryRequest2.setAssignmentCode("ASSIGN002");

        TransferDetailRequest detailRequest2 = new TransferDetailRequest();
        detailRequest2.setTransferDetailsId(11);
        detailRequest2.setIncludePrintedMaterials(false);
        detailRequest2.setInventoryTransfers(Arrays.asList(inventoryRequest2));

        validRequest.getDetails().add(detailRequest2);

        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(validTransferOrder));
        when(transferDetailRepository.findById(10)).thenReturn(Optional.of(validTransferDetail));

        TransferTransferDetail transferDetail2 = new TransferTransferDetail();
        transferDetail2.setTransferDetailsId(11);
        transferDetail2.setDeleted(0);
        transferDetail2.setQuantityOrder(50);
        when(transferDetailRepository.findById(11)).thenReturn(Optional.of(transferDetail2));

        when(transferInventoryContractRepository.findExistingContract(anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(Optional.of(validContract));
        when(inventoryRepository.findById(anyInt())).thenReturn(Optional.of(validInventory));
        when(inventoryRepository.findByCommodityAndWarehouseAndGRN(anyInt(), anyInt(), anyInt()))
                .thenReturn(Optional.empty());
        when(inventoryRepository.save(any(TransferInventory.class))).thenReturn(validInventory);
        when(transferInventoryContractRepository.save(any(TransferTransferInventoryContract.class)))
                .thenReturn(validContract);

        // Act & Assert
        assertDoesNotThrow(() -> receivingTransfersService.saveReceivingTransfers(validRequest));

        // Verify both details are processed
        verify(transferDetailRepository, times(1)).findById(10);
        verify(transferDetailRepository, times(1)).findById(11);
        verify(transferInventoryContractRepository, times(2)).findExistingContract(anyInt(), anyInt(), anyString(), anyString());
    }

    @Test
    void saveReceivingTransfers_WithNoQuantityDifference_ShouldSkipInventoryUpdates() {
        // Arrange
        // Set transfer quantity equal to current contract quantity (no difference)
        validRequest.getDetails().get(0).getInventoryTransfers().get(0).setTransferQuantity(10);

        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(validTransferOrder));
        when(transferDetailRepository.findById(10)).thenReturn(Optional.of(validTransferDetail));
        when(transferInventoryContractRepository.findExistingContract(10, 1000, "CONTRACT001", "ASSIGN001"))
                .thenReturn(Optional.of(validContract));

        // Act & Assert
        assertDoesNotThrow(() -> receivingTransfersService.saveReceivingTransfers(validRequest));

        // Verify that inventory operations are skipped when no quantity difference
        verify(inventoryRepository, never()).findById(1000);
        verify(inventoryRepository, never()).save(any(TransferInventory.class));

        // But contract should still be saved
        verify(transferInventoryContractRepository, times(1)).save(any(TransferTransferInventoryContract.class));
    }

    @Test
    void saveReceivingTransfers_WithBlankParentId_ShouldSkipPrintedMaterials() {
        // Arrange
        validRequest.getDetails().get(0).setIncludePrintedMaterials(true);
        validInventory.setInventoryParentId(null); // Blank parent ID

        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(validTransferOrder));
        when(transferDetailRepository.findById(10)).thenReturn(Optional.of(validTransferDetail));
        when(transferInventoryContractRepository.findExistingContract(10, 1000, "CONTRACT001", "ASSIGN001"))
                .thenReturn(Optional.of(validContract));
        when(inventoryRepository.findById(1000)).thenReturn(Optional.of(validInventory));
        when(inventoryRepository.findByCommodityAndWarehouseAndGRN(anyInt(), anyInt(), anyInt()))
                .thenReturn(Optional.empty());
        when(inventoryRepository.save(any(TransferInventory.class))).thenReturn(validInventory);
        when(transferInventoryContractRepository.save(any(TransferTransferInventoryContract.class)))
                .thenReturn(validContract);

        // Act & Assert
        assertDoesNotThrow(() -> receivingTransfersService.saveReceivingTransfers(validRequest));

        // Verify that printed materials processing is skipped
        verify(inventoryRepository, times(1)).findById(1000); // Only main inventory
        verify(inventoryRepository, times(1)).save(any(TransferInventory.class)); // Only main inventory save
    }
}