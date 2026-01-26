package vn.com.mbbank.template.ms.receipt.services;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.smart.constants.Constant;
import com.smart.receipt.data.dto.InputSyncGoodReceiptDTO;
import com.smart.receipt.data.entity.inv.*;
import com.smart.receipt.data.repository.inv.*;
import com.smart.receipt.service.inv.sync.SyncReceiptNoteService;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SyncReceiptNoteServiceTest {

    @Mock
    private InvGoodsReceiptNoteRepository invGoodsReceiptNoteRepository;

    @Mock
    private InvGoodsReceiptNoteDetailRepository invGoodsReceiptNoteDetailRepository;

    @Mock
    private InvInventoryRepository invInventoryRepository;

    @Mock
    private InvAssignmentProductRepository invAssignmentProductRepository;

    @InjectMocks
    private SyncReceiptNoteService syncReceiptNoteService;

    private InvGoodsReceiptNote note;
    private InvGoodsReceiptNoteDetail detail;
    private InvAssignmentProduct assignment;
    private InvInventory inventory;

    @BeforeEach
    void setUp() {
        // Setup GoodsReceiptNote
        note = new InvGoodsReceiptNote();
        note.setId(1L);
        note.setCode("GRN001");
        note.setWarehouseID(100L);
        note.setStatus(Constant.InvGoodsReceiptStatus.INV_STATUS_11_RECEIPT_SUCCESS.getStatus());

        // Setup GoodsReceiptNoteDetail
        detail = new InvGoodsReceiptNoteDetail();
        detail.setGoodsReceiptNoteID(1L);
        detail.setAssignmentProductId(101L);

        // Setup AssignmentProduct
        assignment = new InvAssignmentProduct();
        assignment.setAssignmentProductId(101L);
        assignment.setCommodityCodeL1("C1");
        assignment.setCommodityCodeL2("C2");
        assignment.setCommodityTypeCategoryIDL1(11L);
        assignment.setCommodityTypeCategoryIDL2(22L);
        assignment.setCommodityNameL1("NameL1");
        assignment.setCommodityNameL2("NameL2");
//        assignment.setQuantity(BigDecimal.valueOf(5));
        assignment.setUnitPrice(BigDecimal.TEN);
        assignment.setTotalQuantity(BigDecimal.valueOf(50));

        // Setup Inventory
        inventory = InvInventory.builder()
                .inventoryParentId("INV_PARENT_001")
                .commodityTypeCategoryID(22L)
                .build();
    }

    // ==================== TEST getDataWaitingSync ====================

    @Test
    void testGetDataWaitingSync_shouldReturnEmptyList_whenNoDataFound() {
        // Given
        when(invGoodsReceiptNoteRepository.findAllByStatusInAndDeleted(anyList(), eq(0)))
                .thenReturn(Collections.emptyList());

        // When
        List<String> result = syncReceiptNoteService.getDataWaitingSync();

        // Then
        assertTrue(result.isEmpty());
        verify(invGoodsReceiptNoteRepository).findAllByStatusInAndDeleted(anyList(), eq(0));
    }

    @Test
    void testGetDataWaitingSync_shouldReturnCodes_whenDataExists() {
        // Given
        InvGoodsReceiptNote note2 = new InvGoodsReceiptNote();
        note2.setCode("GRN002");

        when(invGoodsReceiptNoteRepository.findAllByStatusInAndDeleted(anyList(), eq(0)))
                .thenReturn(List.of(note, note2));

        // When
        List<String> result = syncReceiptNoteService.getDataWaitingSync();

        // Then
        assertEquals(2, result.size());
        assertTrue(result.contains("GRN001"));
        assertTrue(result.contains("GRN002"));
    }

    @Test
    void testGetDataWaitingSync_shouldQueryWithCorrectStatuses() {
        // Given
        ArgumentCaptor<List<Integer>> statusCaptor = ArgumentCaptor.forClass(List.class);
        when(invGoodsReceiptNoteRepository.findAllByStatusInAndDeleted(anyList(), eq(0)))
                .thenReturn(Collections.emptyList());

        // When
        syncReceiptNoteService.getDataWaitingSync();

        // Then
        verify(invGoodsReceiptNoteRepository).findAllByStatusInAndDeleted(statusCaptor.capture(), eq(0));
        List<Integer> capturedStatuses = statusCaptor.getValue();

        // Verify all expected statuses are included
        assertTrue(capturedStatuses.contains(Constant.InvGoodsReceiptStatus.INV_STATUS_5_WAITING_ACCOUNTING.getStatus()));
        assertTrue(capturedStatuses.contains(Constant.InvGoodsReceiptStatus.INV_STATUS_11_RECEIPT_SUCCESS.getStatus()));
        assertEquals(7, capturedStatuses.size());
    }

    // ==================== TEST updateStatusGoodsReceiptSync ====================

    @Test
    void testUpdateStatusGoodsReceiptSync_shouldReturnEarly_whenEmptyInput() {
        // When
        syncReceiptNoteService.updateStatusGoodsReceiptSync(Collections.emptyList());

        // Then
        verify(invGoodsReceiptNoteRepository, never()).findAllByCodeIn(any());
        verify(invGoodsReceiptNoteRepository, never()).saveAll(any());
    }

    @Test
    void testUpdateStatusGoodsReceiptSync_shouldReturnEarly_whenNoMatchingNotes() {
        // Given
        InputSyncGoodReceiptDTO dto = new InputSyncGoodReceiptDTO();
        dto.setGoodReceiptCode("GRN001");
        dto.setStatus(Constant.InvGoodsReceiptStatus.INV_STATUS_11_RECEIPT_SUCCESS.getStatus());

        when(invGoodsReceiptNoteRepository.findAllByCodeIn(anySet()))
                .thenReturn(Collections.emptyList());

        // When
        syncReceiptNoteService.updateStatusGoodsReceiptSync(List.of(dto));

        // Then
        verify(invGoodsReceiptNoteRepository).findAllByCodeIn(anySet());
        verify(invGoodsReceiptNoteRepository, never()).saveAll(any());
        verify(invInventoryRepository, never()).saveAll(any());
    }

    @Test
    void testUpdateStatusGoodsReceiptSync_shouldUpdateStatus_whenMatchFound() {
        // Given
        int newStatus = Constant.InvGoodsReceiptStatus.INV_STATUS_12_RECEIPT_CANCEL.getStatus();
        InputSyncGoodReceiptDTO dto = new InputSyncGoodReceiptDTO();
        dto.setGoodReceiptCode("GRN001");
        dto.setStatus(newStatus);

        note.setStatus(Constant.InvGoodsReceiptStatus.INV_STATUS_11_RECEIPT_SUCCESS.getStatus());

        when(invGoodsReceiptNoteRepository.findAllByCodeIn(anySet()))
                .thenReturn(List.of(note));
        when(invGoodsReceiptNoteDetailRepository.findByGoodsReceiptNoteIDIn(anyList()))
                .thenReturn(List.of(detail));
        when(invAssignmentProductRepository.findByAssignmentIdIn(anySet()))
                .thenReturn(List.of(assignment));
        when(invInventoryRepository.findFirstByCommodityTypeCategoryIDAndInventoryParentIdNotNull(anyLong()))
                .thenReturn(Optional.of(inventory));

        // When
        syncReceiptNoteService.updateStatusGoodsReceiptSync(List.of(dto));

        // Then
        ArgumentCaptor<List<InvGoodsReceiptNote>> noteCaptor = ArgumentCaptor.forClass(List.class);
        verify(invGoodsReceiptNoteRepository).saveAll(noteCaptor.capture());

        List<InvGoodsReceiptNote> savedNotes = noteCaptor.getValue();
        assertEquals(1, savedNotes.size());
        assertEquals(newStatus, savedNotes.get(0).getStatus());
    }

    @Test
    void testUpdateStatusGoodsReceiptSync_shouldHandleDuplicateCodes() {
        // Given - 2 DTOs with same code, different status
        InputSyncGoodReceiptDTO dto1 = new InputSyncGoodReceiptDTO();
        dto1.setGoodReceiptCode("GRN001");
        dto1.setStatus(5);

        InputSyncGoodReceiptDTO dto2 = new InputSyncGoodReceiptDTO();
        dto2.setGoodReceiptCode("GRN001");
        dto2.setStatus(6);

        when(invGoodsReceiptNoteRepository.findAllByCodeIn(anySet()))
                .thenReturn(List.of(note));
        when(invGoodsReceiptNoteDetailRepository.findByGoodsReceiptNoteIDIn(anyList()))
                .thenReturn(Collections.emptyList());

        // When
        syncReceiptNoteService.updateStatusGoodsReceiptSync(List.of(dto1, dto2));

        // Then - should use first DTO's status (r1 in merge function)
        ArgumentCaptor<List<InvGoodsReceiptNote>> noteCaptor = ArgumentCaptor.forClass(List.class);
        verify(invGoodsReceiptNoteRepository).saveAll(noteCaptor.capture());

        assertEquals(5, noteCaptor.getValue().get(0).getStatus());
    }

    // ==================== TEST insertInventory ====================

    @Test
    void testUpdateStatusGoodsReceiptSync_shouldNotInsertInventory_whenStatusIsNotCancel() {
        // Given - status is NOT INV_STATUS_12_RECEIPT_CANCEL
        InputSyncGoodReceiptDTO dto = new InputSyncGoodReceiptDTO();
        dto.setGoodReceiptCode("GRN001");
        dto.setStatus(Constant.InvGoodsReceiptStatus.INV_STATUS_11_RECEIPT_SUCCESS.getStatus());

        note.setStatus(Constant.InvGoodsReceiptStatus.INV_STATUS_11_RECEIPT_SUCCESS.getStatus());

        when(invGoodsReceiptNoteRepository.findAllByCodeIn(anySet()))
                .thenReturn(List.of(note));
        when(invGoodsReceiptNoteDetailRepository.findByGoodsReceiptNoteIDIn(anyList()))
                .thenReturn(List.of(detail));

        // When
        syncReceiptNoteService.updateStatusGoodsReceiptSync(List.of(dto));

        // Then - after status update, note status is 11, not 12 (cancel)
        ArgumentCaptor<List<InvInventory>> inventoryCaptor = ArgumentCaptor.forClass(List.class);
        verify(invInventoryRepository).saveAll(inventoryCaptor.capture());

        // Should save empty list because status condition not met
        assertTrue(inventoryCaptor.getValue().isEmpty());
    }

    @Test
    void testUpdateStatusGoodsReceiptSync_shouldInsertInventory_whenStatusIsCancel_andParentExists() {
        // Given
        InputSyncGoodReceiptDTO dto = new InputSyncGoodReceiptDTO();
        dto.setGoodReceiptCode("GRN001");
        dto.setStatus(Constant.InvGoodsReceiptStatus.INV_STATUS_12_RECEIPT_CANCEL.getStatus());

        note.setStatus(Constant.InvGoodsReceiptStatus.INV_STATUS_11_RECEIPT_SUCCESS.getStatus());

        when(invGoodsReceiptNoteRepository.findAllByCodeIn(anySet()))
                .thenReturn(List.of(note));
        when(invGoodsReceiptNoteDetailRepository.findByGoodsReceiptNoteIDIn(anyList()))
                .thenReturn(List.of(detail));
        when(invAssignmentProductRepository.findByAssignmentIdIn(anySet()))
                .thenReturn(List.of(assignment));
        when(invInventoryRepository.findFirstByCommodityTypeCategoryIDAndInventoryParentIdNotNull(anyLong()))
                .thenReturn(Optional.of(inventory));

        // When
        syncReceiptNoteService.updateStatusGoodsReceiptSync(List.of(dto));

        // Then
        ArgumentCaptor<List<InvInventory>> inventoryCaptor = ArgumentCaptor.forClass(List.class);
        verify(invInventoryRepository).saveAll(inventoryCaptor.capture());

        List<InvInventory> savedInventories = inventoryCaptor.getValue();
        assertEquals(1, savedInventories.size());

        InvInventory savedInventory = savedInventories.get(0);
        assertEquals("C1", savedInventory.getCommodityCodeL1());
        assertEquals("C2", savedInventory.getCommodityCodeL2());
        assertEquals(22L, savedInventory.getCommodityTypeCategoryID());
        assertEquals(100L, savedInventory.getWareHouseID());
        assertEquals(1L, savedInventory.getGoodsReceiptNoteDetailID());
        assertEquals(11L, savedInventory.getCommodityTypeCategoryIDL1());
        assertEquals(22L, savedInventory.getCommodityTypeCategoryIDL2());
        assertEquals("NameL1", savedInventory.getCommodityNameL1());
        assertEquals("NameL2", savedInventory.getCommodityNameL2());
        assertEquals("INV_PARENT_001", savedInventory.getInventoryParentId());
        assertEquals(BigDecimal.TEN, savedInventory.getUnitPrice());
        assertEquals(BigDecimal.valueOf(5), savedInventory.getQuantity());
        assertEquals(BigDecimal.valueOf(50), savedInventory.getTotalAmount());
        assertEquals(0, savedInventory.getDeleted());
        assertNotNull(savedInventory.getCreatedDTG());
    }

    @Test
    void testUpdateStatusGoodsReceiptSync_shouldSetNullInventoryParentId_whenNoParentFound() {
        // Given
        InputSyncGoodReceiptDTO dto = new InputSyncGoodReceiptDTO();
        dto.setGoodReceiptCode("GRN001");
        dto.setStatus(Constant.InvGoodsReceiptStatus.INV_STATUS_12_RECEIPT_CANCEL.getStatus());

        when(invGoodsReceiptNoteRepository.findAllByCodeIn(anySet()))
                .thenReturn(List.of(note));
        when(invGoodsReceiptNoteDetailRepository.findByGoodsReceiptNoteIDIn(anyList()))
                .thenReturn(List.of(detail));
        when(invAssignmentProductRepository.findByAssignmentIdIn(anySet()))
                .thenReturn(List.of(assignment));
        when(invInventoryRepository.findFirstByCommodityTypeCategoryIDAndInventoryParentIdNotNull(anyLong()))
                .thenReturn(Optional.empty());

        // When
        syncReceiptNoteService.updateStatusGoodsReceiptSync(List.of(dto));

        // Then
        ArgumentCaptor<List<InvInventory>> inventoryCaptor = ArgumentCaptor.forClass(List.class);
        verify(invInventoryRepository).saveAll(inventoryCaptor.capture());

        List<InvInventory> savedInventories = inventoryCaptor.getValue();
        assertEquals(1, savedInventories.size());
        assertNull(savedInventories.get(0).getInventoryParentId());
    }

    @Test
    void testUpdateStatusGoodsReceiptSync_shouldSkipInventory_whenAssignmentProductNotFound() {
        // Given
        InputSyncGoodReceiptDTO dto = new InputSyncGoodReceiptDTO();
        dto.setGoodReceiptCode("GRN001");
        dto.setStatus(Constant.InvGoodsReceiptStatus.INV_STATUS_12_RECEIPT_CANCEL.getStatus());

        when(invGoodsReceiptNoteRepository.findAllByCodeIn(anySet()))
                .thenReturn(List.of(note));
        when(invGoodsReceiptNoteDetailRepository.findByGoodsReceiptNoteIDIn(anyList()))
                .thenReturn(List.of(detail));
        when(invAssignmentProductRepository.findByAssignmentIdIn(anySet()))
                .thenReturn(Collections.emptyList()); // No assignment product found

        // When
        syncReceiptNoteService.updateStatusGoodsReceiptSync(List.of(dto));

        // Then
        ArgumentCaptor<List<InvInventory>> inventoryCaptor = ArgumentCaptor.forClass(List.class);
        verify(invInventoryRepository).saveAll(inventoryCaptor.capture());

        // Should save empty list because assignment product not found
        assertTrue(inventoryCaptor.getValue().isEmpty());
    }

    @Test
    void testUpdateStatusGoodsReceiptSync_shouldHandleMultipleNotes() {
        // Given
        InvGoodsReceiptNote note2 = new InvGoodsReceiptNote();
        note2.setId(2L);
        note2.setCode("GRN002");
        note2.setWarehouseID(200L);
        note2.setStatus(Constant.InvGoodsReceiptStatus.INV_STATUS_11_RECEIPT_SUCCESS.getStatus());

        InvGoodsReceiptNoteDetail detail2 = new InvGoodsReceiptNoteDetail();
        detail2.setGoodsReceiptNoteID(2L);
        detail2.setAssignmentProductId(102L);

        InvAssignmentProduct assignment2 = new InvAssignmentProduct();
        assignment2.setAssignmentProductId(102L);
        assignment2.setCommodityCodeL1("C3");
        assignment2.setCommodityCodeL2("C4");
        assignment2.setCommodityTypeCategoryIDL2(33L);
        assignment2.setCommodityTypeCategoryIDL1(44L);
        assignment2.setCommodityNameL1("NameL3");
        assignment2.setCommodityNameL2("NameL4");
//        assignment2.setQuantity(BigDecimal.valueOf(3));
        assignment2.setUnitPrice(BigDecimal.valueOf(20));
        assignment2.setTotalQuantity(BigDecimal.valueOf(60));

        InputSyncGoodReceiptDTO dto1 = new InputSyncGoodReceiptDTO();
        dto1.setGoodReceiptCode("GRN001");
        dto1.setStatus(Constant.InvGoodsReceiptStatus.INV_STATUS_12_RECEIPT_CANCEL.getStatus());

        InputSyncGoodReceiptDTO dto2 = new InputSyncGoodReceiptDTO();
        dto2.setGoodReceiptCode("GRN002");
        dto2.setStatus(Constant.InvGoodsReceiptStatus.INV_STATUS_12_RECEIPT_CANCEL.getStatus());

        when(invGoodsReceiptNoteRepository.findAllByCodeIn(anySet()))
                .thenReturn(List.of(note, note2));
        when(invGoodsReceiptNoteDetailRepository.findByGoodsReceiptNoteIDIn(anyList()))
                .thenReturn(List.of(detail, detail2));
        when(invAssignmentProductRepository.findByAssignmentIdIn(anySet()))
                .thenReturn(List.of(assignment, assignment2));
        when(invInventoryRepository.findFirstByCommodityTypeCategoryIDAndInventoryParentIdNotNull(anyLong()))
                .thenReturn(Optional.of(inventory));

        // When
        syncReceiptNoteService.updateStatusGoodsReceiptSync(List.of(dto1, dto2));

        // Then
        ArgumentCaptor<List<InvInventory>> inventoryCaptor = ArgumentCaptor.forClass(List.class);
        verify(invInventoryRepository).saveAll(inventoryCaptor.capture());

        List<InvInventory> savedInventories = inventoryCaptor.getValue();
        assertEquals(2, savedInventories.size());
    }

    @Test
    void testUpdateStatusGoodsReceiptSync_shouldHandleNullDetail() {
        // Given
        InputSyncGoodReceiptDTO dto = new InputSyncGoodReceiptDTO();
        dto.setGoodReceiptCode("GRN001");
        dto.setStatus(Constant.InvGoodsReceiptStatus.INV_STATUS_12_RECEIPT_CANCEL.getStatus());

        when(invGoodsReceiptNoteRepository.findAllByCodeIn(anySet()))
                .thenReturn(List.of(note));
        when(invGoodsReceiptNoteDetailRepository.findByGoodsReceiptNoteIDIn(anyList()))
                .thenReturn(Collections.emptyList()); // No details

        // When
        syncReceiptNoteService.updateStatusGoodsReceiptSync(List.of(dto));

        // Then
        ArgumentCaptor<List<InvInventory>> inventoryCaptor = ArgumentCaptor.forClass(List.class);
        verify(invInventoryRepository).saveAll(inventoryCaptor.capture());

        assertTrue(inventoryCaptor.getValue().isEmpty());
    }

    @Test
    void testUpdateStatusGoodsReceiptSync_shouldVerifyRepositoryInteractions() {
        // Given
        InputSyncGoodReceiptDTO dto = new InputSyncGoodReceiptDTO();
        dto.setGoodReceiptCode("GRN001");
        dto.setStatus(Constant.InvGoodsReceiptStatus.INV_STATUS_12_RECEIPT_CANCEL.getStatus());

        when(invGoodsReceiptNoteRepository.findAllByCodeIn(anySet()))
                .thenReturn(List.of(note));
        when(invGoodsReceiptNoteDetailRepository.findByGoodsReceiptNoteIDIn(anyList()))
                .thenReturn(List.of(detail));
        when(invAssignmentProductRepository.findByAssignmentIdIn(anySet()))
                .thenReturn(List.of(assignment));
        when(invInventoryRepository.findFirstByCommodityTypeCategoryIDAndInventoryParentIdNotNull(anyLong()))
                .thenReturn(Optional.of(inventory));

        // When
        syncReceiptNoteService.updateStatusGoodsReceiptSync(List.of(dto));

        // Then - Verify all repository interactions in order
        verify(invGoodsReceiptNoteRepository).findAllByCodeIn(argThat(set -> set.contains("GRN001")));
        verify(invGoodsReceiptNoteRepository).saveAll(any());
        verify(invGoodsReceiptNoteDetailRepository).findByGoodsReceiptNoteIDIn(argThat(list -> list.contains(1L)));
        verify(invInventoryRepository).findFirstByCommodityTypeCategoryIDAndInventoryParentIdNotNull(22L);
        verify(invInventoryRepository).saveAll(any());
    }

    @Test
    void testUpdateStatusGoodsReceiptSync_shouldSkipInventory_whenAssignmentProductIsNull() {
        // Given
        InputSyncGoodReceiptDTO dto = new InputSyncGoodReceiptDTO();
        dto.setGoodReceiptCode("GRN001");
        dto.setStatus(Constant.InvGoodsReceiptStatus.INV_STATUS_12_RECEIPT_CANCEL.getStatus());

        note.setStatus(Constant.InvGoodsReceiptStatus.INV_STATUS_12_RECEIPT_CANCEL.getStatus());

        when(invGoodsReceiptNoteRepository.findAllByCodeIn(anySet()))
                .thenReturn(List.of(note));
        when(invGoodsReceiptNoteDetailRepository.findByGoodsReceiptNoteIDIn(anyList()))
                .thenReturn(List.of(detail));
        when(invAssignmentProductRepository.findByAssignmentIdIn(anySet()))
                .thenReturn(Collections.emptyList());

        // When
        syncReceiptNoteService.updateStatusGoodsReceiptSync(List.of(dto));

        // Then
        ArgumentCaptor<List<InvInventory>> inventoryCaptor = ArgumentCaptor.forClass(List.class);
        verify(invInventoryRepository).saveAll(inventoryCaptor.capture());
        assertTrue(inventoryCaptor.getValue().isEmpty());
    }

    @Test
    void testUpdateStatusGoodsReceiptSync_shouldNotInsertInventory_whenNoDetails() {
        // Given
        InputSyncGoodReceiptDTO dto = new InputSyncGoodReceiptDTO();
        dto.setGoodReceiptCode("GRN001");
        dto.setStatus(Constant.InvGoodsReceiptStatus.INV_STATUS_12_RECEIPT_CANCEL.getStatus());

        note.setStatus(Constant.InvGoodsReceiptStatus.INV_STATUS_12_RECEIPT_CANCEL.getStatus());

        when(invGoodsReceiptNoteRepository.findAllByCodeIn(anySet()))
                .thenReturn(List.of(note));
        when(invGoodsReceiptNoteDetailRepository.findByGoodsReceiptNoteIDIn(anyList()))
                .thenReturn(Collections.emptyList());

        // When
        syncReceiptNoteService.updateStatusGoodsReceiptSync(List.of(dto));

        // Then
        ArgumentCaptor<List<InvInventory>> inventoryCaptor = ArgumentCaptor.forClass(List.class);
        verify(invInventoryRepository).saveAll(inventoryCaptor.capture());
        assertTrue(inventoryCaptor.getValue().isEmpty());
    }
}