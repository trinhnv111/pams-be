package vn.com.mbbank.template.ms.warehouse.services;

import com.smart.common.print_material.repository.PrintMaterialCommodityConfigDetailRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.client.utils.Utils;
import com.smart.common.enums.Status;
import com.smart.common.print_material.model.dto.PMCommodityConfigDetailDto;
import com.smart.disposal_usage.repository.DisposalInventoryRepository;
import com.smart.warehouse.entity.*;
import com.smart.warehouse.mapper.GoodsReceiptNoteMapper;
import com.smart.warehouse.mapper.InvoiceMapper;
import com.smart.warehouse.model.contanst.GlobalConstant;
import com.smart.warehouse.model.dto.GoodsReceiptNoteDTO;
import com.smart.warehouse.repository.*;
import com.smart.warehouse.services.impl.GoodsReceiptNoteServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GoodsReceiptNoteServiceImplTest {

    @Mock
    private GoodsReceiptNoteRepository goodsReceiptNoteRepository;

    @Mock
    private GoodsReceiptNoteDetailRepository goodsReceiptNoteDetailRepository;

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private WarehouseRepository warehouseRepository;

    @Mock
    private GoodsReceiptNoteMapper goodsReceiptNoteMapper;

    @Mock
    private InvoiceMapper invoiceMapper;

    @Mock
    private AssignmentProductRepository assignmentProductRepository;

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private HistoryRepository historyRepository;

    @Mock
    private CommodityTypeCategoryRepository commodityTypeCategoryRepository;

    @Mock
    private PrintMaterialCommodityConfigDetailRepository printMaterialCommodityConfigDetailRepository;

    @Mock
    private DisposalInventoryRepository disposalInventoryRepository;

    @InjectMocks
    private GoodsReceiptNoteServiceImpl goodsReceiptNoteService;

    private WhGoodsReceiptNoteEntity goodsReceiptNoteEntity;
    private WhWarehouseEntity warehouseEntity;
    private GoodsReceiptNoteDTO goodsReceiptNoteDTO;
    private WhGoodsReceiptNoteDetailEntity detailEntity;
    private WhInvoiceEntity invoiceEntity;
    private WhAssignmentEntity assignmentEntity;
    private WhAssignmentProductEntity assignmentProductEntity;
    private WhCommodityTypeCategoryEntity commodityTypeCategoryEntity;

    @BeforeEach
    void setUp() {
        // Setup test data
        goodsReceiptNoteEntity = new WhGoodsReceiptNoteEntity();
        goodsReceiptNoteEntity.setGoodsReceiptNoteId(1);
        goodsReceiptNoteEntity.setWarehouseId(1);
        goodsReceiptNoteEntity.setContractId(100);
        goodsReceiptNoteEntity.setCreatedBy("user1");
        goodsReceiptNoteEntity.setCreatedFullName("User One");
        goodsReceiptNoteEntity.setApproverBy("approver1");
        goodsReceiptNoteEntity.setApproverFullName("Approver One");
        goodsReceiptNoteEntity.setApproverDTG(LocalDateTime.now());
        goodsReceiptNoteEntity.setCode("GRN001");
        goodsReceiptNoteEntity.setStatus(Status.CREATED);

        warehouseEntity = new WhWarehouseEntity();
        warehouseEntity.setWarehouseId(1);
        warehouseEntity.setCode("WH001");
        warehouseEntity.setName("Warehouse One");

        goodsReceiptNoteDTO = new GoodsReceiptNoteDTO();
        goodsReceiptNoteDTO.setGoodsReceiptNoteId(1);
        goodsReceiptNoteDTO.setWarehouseCode("WH001");
        goodsReceiptNoteDTO.setWarehouseName("Warehouse One");

        detailEntity = new WhGoodsReceiptNoteDetailEntity();
        detailEntity.setGoodsReceiptNoteId(1);
        detailEntity.setAssignmentId(500);
        detailEntity.setAssignmentProductId(1000);
        detailEntity.setQuantityReceived(10);
        detailEntity.setUnitPriceReceived(new BigDecimal("100000"));
        detailEntity.setTotalAmount(new BigDecimal("1000000"));
        detailEntity.setGoodsReceiptNoteDetailId(1);

        invoiceEntity = new WhInvoiceEntity();
        invoiceEntity.setGoodsReceiptNoteId(1);
        invoiceEntity.setInvoiceId(1);

        assignmentEntity = new WhAssignmentEntity();
        assignmentEntity.setId(1L);
        assignmentEntity.setAssignmentId(500L);
        assignmentEntity.setDeleted(GlobalConstant.NOT_DELETE);

        assignmentProductEntity = new WhAssignmentProductEntity();
        assignmentProductEntity.setId(1L);
        assignmentProductEntity.setAssignmentId(500);
        assignmentProductEntity.setDeleted(GlobalConstant.NOT_DELETE);
        assignmentProductEntity.setAssignmentProductId(1000L);
        assignmentProductEntity.setCommodityCodeL2("COMM001");
        assignmentProductEntity.setCommodityCodeL1("COMM001-L1");
        assignmentProductEntity.setCommodityNameL1("Commodity L1");
        assignmentProductEntity.setCommodityNameL2("Commodity L2");
        assignmentProductEntity.setCommodityTypeCategoryIdL1(1L);
        assignmentProductEntity.setCommodityTypeCategoryIdL2(2L);

        commodityTypeCategoryEntity = new WhCommodityTypeCategoryEntity();
        commodityTypeCategoryEntity.setCommodityTypeCategoryId(1L);
        commodityTypeCategoryEntity.setCode("CODE001");
        commodityTypeCategoryEntity.setNameCardPortal("Name Card Portal");
        commodityTypeCategoryEntity.setParentId(0L);
    }

    // Existing tests...

    @Test
    void testSaveInventoryWithInactive_Success() {
        // Given
        Long refId = 1L;
        when(goodsReceiptNoteRepository.findById(refId.intValue()))
                .thenReturn(Optional.of(goodsReceiptNoteEntity));
        when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(1))
                .thenReturn(Arrays.asList(detailEntity));
        when(assignmentProductRepository.findLatestByAssignmentProductIdIn(anyList()))
                .thenReturn(Arrays.asList(assignmentProductEntity));
        when(printMaterialCommodityConfigDetailRepository.findByCommodityCodesAndPrintLocation(anyList(), anyString()))
                .thenReturn(Collections.emptyList());
        when(commodityTypeCategoryRepository.findByIdIn(anyList()))
                .thenReturn(Arrays.asList(commodityTypeCategoryEntity));
        when(commodityTypeCategoryRepository.findByCodeAndDeletedAndStatusAndApprovalStatus(anyString(), anyInt(), any(), any()))
                .thenReturn(Optional.of(commodityTypeCategoryEntity));
        when(disposalInventoryRepository.saveAll(anyList())).thenReturn(Collections.emptyList());

        // When
        ReflectionTestUtils.invokeMethod(goodsReceiptNoteService, "saveInventoryWithInactive", refId);

        // Then
        verify(goodsReceiptNoteRepository, times(1)).findById(refId.intValue());
        verify(goodsReceiptNoteDetailRepository, times(1)).findByGoodsReceiptNoteId(1);
        verify(assignmentProductRepository, times(1)).findLatestByAssignmentProductIdIn(anyList());
        verify(disposalInventoryRepository, times(1)).saveAll(anyList());
    }

    @Test
    void testSaveInventoryWithInactive_WithNullRefId() {
        // Given
        Long refId = null;

        // When
        ReflectionTestUtils.invokeMethod(goodsReceiptNoteService, "saveInventoryWithInactive", refId);

        // Then - Should not throw exception and exit early
        verify(goodsReceiptNoteRepository, never()).findById(anyInt());
    }

    @Test
    void testSaveInventoryWithInactive_GoodsReceiptNoteNotFound() {
        // Given
        Long refId = 1L;
        when(goodsReceiptNoteRepository.findById(refId.intValue()))
                .thenReturn(Optional.empty());

        // When
        ReflectionTestUtils.invokeMethod(goodsReceiptNoteService, "saveInventoryWithInactive", refId);

        // Then
        verify(goodsReceiptNoteRepository, times(1)).findById(refId.intValue());
        verify(goodsReceiptNoteDetailRepository, never()).findByGoodsReceiptNoteId(anyInt());
    }

    @Test
    void testSaveInventoryWithInactive_NoDetailsFound() {
        // Given
        Long refId = 1L;
        when(goodsReceiptNoteRepository.findById(refId.intValue()))
                .thenReturn(Optional.of(goodsReceiptNoteEntity));
        when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(1))
                .thenReturn(Collections.emptyList());

        // When
        ReflectionTestUtils.invokeMethod(goodsReceiptNoteService, "saveInventoryWithInactive", refId);

        // Then
        verify(goodsReceiptNoteRepository, times(1)).findById(refId.intValue());
        verify(goodsReceiptNoteDetailRepository, times(1)).findByGoodsReceiptNoteId(1);
        verify(assignmentProductRepository, never()).findLatestByAssignmentProductIdIn(anyList());
    }

    @Test
    void testSaveInventoryWithInactive_WithNullAssignmentProductId() {
        // Given
        Long refId = 1L;
        detailEntity.setAssignmentProductId(null);
        when(goodsReceiptNoteRepository.findById(refId.intValue()))
                .thenReturn(Optional.of(goodsReceiptNoteEntity));
        when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(1))
                .thenReturn(Arrays.asList(detailEntity));

        // When
        ReflectionTestUtils.invokeMethod(goodsReceiptNoteService, "saveInventoryWithInactive", refId);

        // Then
        verify(goodsReceiptNoteRepository, times(1)).findById(refId.intValue());
        verify(goodsReceiptNoteDetailRepository, times(1)).findByGoodsReceiptNoteId(1);
        verify(assignmentProductRepository, times(1)).findLatestByAssignmentProductIdIn(Collections.emptyList());
    }

    @Test
    void testSaveInventoryWithInactive_AssignmentProductNotFound() {
        // Given
        Long refId = 1L;
        when(goodsReceiptNoteRepository.findById(refId.intValue()))
                .thenReturn(Optional.of(goodsReceiptNoteEntity));
        when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(1))
                .thenReturn(Arrays.asList(detailEntity));
        when(assignmentProductRepository.findLatestByAssignmentProductIdIn(anyList()))
                .thenReturn(Collections.emptyList());

        // When
        ReflectionTestUtils.invokeMethod(goodsReceiptNoteService, "saveInventoryWithInactive", refId);

        // Then
        verify(goodsReceiptNoteRepository, times(1)).findById(refId.intValue());
        verify(goodsReceiptNoteDetailRepository, times(1)).findByGoodsReceiptNoteId(1);
        verify(assignmentProductRepository, times(1)).findLatestByAssignmentProductIdIn(anyList());
        verify(disposalInventoryRepository, never()).saveAll(anyList());
    }

    @Test
    void testSaveInventoryWithInactive_WithCommodityConfigDetails() {
        // Given
        Long refId = 1L;
        PMCommodityConfigDetailDto configDetail = new PMCommodityConfigDetailDto();
        configDetail.setCommodityCode("COMM001");
        configDetail.setCommondityConfigCode("CONFIG001");

        when(goodsReceiptNoteRepository.findById(refId.intValue()))
                .thenReturn(Optional.of(goodsReceiptNoteEntity));
        when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(1))
                .thenReturn(Arrays.asList(detailEntity));
        when(assignmentProductRepository.findLatestByAssignmentProductIdIn(anyList()))
                .thenReturn(Arrays.asList(assignmentProductEntity));
        when(printMaterialCommodityConfigDetailRepository.findByCommodityCodesAndPrintLocation(anyList(), anyString()))
                .thenReturn(Arrays.asList(configDetail));
        when(commodityTypeCategoryRepository.findByIdIn(anyList()))
                .thenReturn(Arrays.asList(commodityTypeCategoryEntity));
        when(commodityTypeCategoryRepository.findByCodeAndDeletedAndStatusAndApprovalStatus(anyString(), anyInt(), any(), any()))
                .thenReturn(Optional.of(commodityTypeCategoryEntity));
        when(disposalInventoryRepository.saveAll(anyList())).thenReturn(Collections.emptyList());

        // When
        ReflectionTestUtils.invokeMethod(goodsReceiptNoteService, "saveInventoryWithInactive", refId);

        // Then
        verify(goodsReceiptNoteRepository, times(1)).findById(refId.intValue());
        verify(printMaterialCommodityConfigDetailRepository, atLeastOnce()).findByCommodityCodesAndPrintLocation(anyList(), anyString());
        verify(disposalInventoryRepository, times(1)).saveAll(anyList());
    }

    @Test
    void testSaveInventoryWithInactive_CommodityTypeCategoryNotFound() {
        // Given
        Long refId = 1L;
        when(goodsReceiptNoteRepository.findById(refId.intValue()))
                .thenReturn(Optional.of(goodsReceiptNoteEntity));
        when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(1))
                .thenReturn(Arrays.asList(detailEntity));
        when(assignmentProductRepository.findLatestByAssignmentProductIdIn(anyList()))
                .thenReturn(Arrays.asList(assignmentProductEntity));
        when(printMaterialCommodityConfigDetailRepository.findByCommodityCodesAndPrintLocation(anyList(), anyString()))
                .thenReturn(Collections.emptyList());
        when(commodityTypeCategoryRepository.findByIdIn(anyList()))
                .thenReturn(Arrays.asList(commodityTypeCategoryEntity));
        when(commodityTypeCategoryRepository.findByCodeAndDeletedAndStatusAndApprovalStatus(anyString(), anyInt(), any(), any()))
                .thenReturn(Optional.empty());
        when(disposalInventoryRepository.saveAll(anyList())).thenReturn(Collections.emptyList());

        // When
        ReflectionTestUtils.invokeMethod(goodsReceiptNoteService, "saveInventoryWithInactive", refId);

        // Then
        verify(goodsReceiptNoteRepository, times(1)).findById(refId.intValue());
        verify(commodityTypeCategoryRepository, times(1)).findByCodeAndDeletedAndStatusAndApprovalStatus(anyString(), anyInt(), any(), any());
        verify(disposalInventoryRepository, times(1)).saveAll(anyList());
    }

    @Test
    void testSaveInventoryWithInactive_SaveAllException() {
        // Given
        Long refId = 1L;
        when(goodsReceiptNoteRepository.findById(refId.intValue()))
                .thenReturn(Optional.of(goodsReceiptNoteEntity));
        when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(1))
                .thenReturn(Arrays.asList(detailEntity));
        when(assignmentProductRepository.findLatestByAssignmentProductIdIn(anyList()))
                .thenReturn(Arrays.asList(assignmentProductEntity));
        when(printMaterialCommodityConfigDetailRepository.findByCommodityCodesAndPrintLocation(anyList(), anyString()))
                .thenReturn(Collections.emptyList());
        when(commodityTypeCategoryRepository.findByIdIn(anyList()))
                .thenReturn(Arrays.asList(commodityTypeCategoryEntity));
        when(commodityTypeCategoryRepository.findByCodeAndDeletedAndStatusAndApprovalStatus(anyString(), anyInt(), any(), any()))
                .thenReturn(Optional.of(commodityTypeCategoryEntity));
        when(disposalInventoryRepository.saveAll(anyList())).thenThrow(new RuntimeException("Database error"));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> ReflectionTestUtils.invokeMethod(goodsReceiptNoteService, "saveInventoryWithInactive", refId));

        assertTrue(exception.getMessage().contains("Lỗi khi lưu danh sách DisposalInventory"));
        verify(disposalInventoryRepository, times(1)).saveAll(anyList());
    }

    @Test
    void testGetDetail_WithInvoices() {
        // Given
        WhGoodsReceiptNoteEntity invoiceEntityWithInvoices = new WhGoodsReceiptNoteEntity();
        invoiceEntityWithInvoices.setGoodsReceiptNoteId(1);
        invoiceEntityWithInvoices.setInvoices(Arrays.asList(invoiceEntity));

        when(goodsReceiptNoteRepository.findByIdAndDetailsFetched(1))
                .thenReturn(Optional.of(goodsReceiptNoteEntity));
        when(goodsReceiptNoteMapper.toDto(goodsReceiptNoteEntity)).thenReturn(goodsReceiptNoteDTO);
        when(warehouseRepository.findById(1)).thenReturn(Optional.of(warehouseEntity));
        when(goodsReceiptNoteRepository.calculateTotalContractQuantity(100)).thenReturn(1000);
        when(goodsReceiptNoteRepository.calculateTotalImportedQuantity(100, Status.CLOSED)).thenReturn(600);
        when(goodsReceiptNoteRepository.findByIdAndInvoicesFetched(1))
                .thenReturn(Optional.of(invoiceEntityWithInvoices));
        when(invoiceMapper.toDto(invoiceEntity)).thenReturn(new com.smart.warehouse.model.dto.InvoiceDTO());
        when(goodsReceiptNoteRepository.calculateTotalInvoiceAmount(1)).thenReturn(new BigDecimal("5000000"));
        when(goodsReceiptNoteRepository.calculateTotalReceivedQuantity(1)).thenReturn(400);

        // When
        GoodsReceiptNoteDTO result = goodsReceiptNoteService.getDetail(1);

        // Then
        assertNotNull(result);
        verify(goodsReceiptNoteRepository, times(1)).findByIdAndInvoicesFetched(1);
        verify(invoiceMapper, times(1)).toDto(invoiceEntity);
    }

    @Test
    void testGetDetail_WithNullCreatedBy() {
        // Given
        goodsReceiptNoteEntity.setCreatedBy(null);
        goodsReceiptNoteEntity.setCreatedFullName(null);

        when(goodsReceiptNoteRepository.findByIdAndDetailsFetched(1))
                .thenReturn(Optional.of(goodsReceiptNoteEntity));
        when(goodsReceiptNoteMapper.toDto(goodsReceiptNoteEntity)).thenReturn(goodsReceiptNoteDTO);
        when(warehouseRepository.findById(1)).thenReturn(Optional.of(warehouseEntity));
        when(goodsReceiptNoteRepository.calculateTotalContractQuantity(100)).thenReturn(1000);
        when(goodsReceiptNoteRepository.calculateTotalImportedQuantity(100, Status.CLOSED)).thenReturn(600);
        when(goodsReceiptNoteRepository.findByIdAndInvoicesFetched(1))
                .thenReturn(Optional.of(goodsReceiptNoteEntity));
        when(goodsReceiptNoteRepository.calculateTotalInvoiceAmount(1)).thenReturn(new BigDecimal("5000000"));
        when(goodsReceiptNoteRepository.calculateTotalReceivedQuantity(1)).thenReturn(400);

        // When
        GoodsReceiptNoteDTO result = goodsReceiptNoteService.getDetail(1);

        // Then
        assertNotNull(result);
        // Should not throw exception when createdBy is null
    }

    @Test
    void testGetDetail_WithNullApproverBy() {
        // Given
        goodsReceiptNoteEntity.setApproverBy(null);
        goodsReceiptNoteEntity.setApproverFullName(null);
        goodsReceiptNoteEntity.setApproverDTG(null);

        when(goodsReceiptNoteRepository.findByIdAndDetailsFetched(1))
                .thenReturn(Optional.of(goodsReceiptNoteEntity));
        when(goodsReceiptNoteMapper.toDto(goodsReceiptNoteEntity)).thenReturn(goodsReceiptNoteDTO);
        when(warehouseRepository.findById(1)).thenReturn(Optional.of(warehouseEntity));
        when(goodsReceiptNoteRepository.calculateTotalContractQuantity(100)).thenReturn(1000);
        when(goodsReceiptNoteRepository.calculateTotalImportedQuantity(100, Status.CLOSED)).thenReturn(600);
        when(goodsReceiptNoteRepository.findByIdAndInvoicesFetched(1))
                .thenReturn(Optional.of(goodsReceiptNoteEntity));
        when(goodsReceiptNoteRepository.calculateTotalInvoiceAmount(1)).thenReturn(new BigDecimal("5000000"));
        when(goodsReceiptNoteRepository.calculateTotalReceivedQuantity(1)).thenReturn(400);

        // When
        GoodsReceiptNoteDTO result = goodsReceiptNoteService.getDetail(1);

        // Then
        assertNotNull(result);
        // Should not throw exception when approverBy is null
    }

    @Test
    void testDelete_WithEmptyAssignmentData() {
        // Given
        when(goodsReceiptNoteRepository.findById(1)).thenReturn(Optional.of(goodsReceiptNoteEntity));
        when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(1))
                .thenReturn(Arrays.asList(detailEntity));
        when(assignmentRepository.findAllByAssignmentIdAndDeleted(500L, GlobalConstant.NOT_DELETE))
                .thenReturn(Collections.emptyList());
        when(assignmentProductRepository.findByAssignmentIdAndDeletedIs(500, GlobalConstant.NOT_DELETE))
                .thenReturn(Collections.emptyList());
        when(invoiceRepository.findAllByGoodsReceiptNoteId(1)).thenReturn(Arrays.asList(invoiceEntity));

        // When
        goodsReceiptNoteService.delete(1);

        // Then
        verify(goodsReceiptNoteRepository, times(1)).markAsDeleted(1);
        verify(goodsReceiptNoteDetailRepository, times(1)).markDetailsAsDeleted(1);
        verify(assignmentRepository, never()).saveAll(anyList());
        verify(assignmentProductRepository, never()).saveAll(anyList());
    }

    @Test
    void testHandleUpdateStatus_WithStatus4AndValidCurrentStatus() {
        // Given
        Long goodsReceiptNoteId = 1L;
        int status = 4;
        goodsReceiptNoteEntity.setStatus(Status.CREATED); // Status = 1

        when(goodsReceiptNoteRepository.findByGoodsReceiptNoteIdAndDeleted(1, 0))
                .thenReturn(Optional.of(goodsReceiptNoteEntity));
        when(goodsReceiptNoteRepository.updateStatusForGoodsReceiptNote(goodsReceiptNoteId, status)).thenReturn(1);
        when(goodsReceiptNoteDetailRepository.updateStatusForGoodsReceiptNoteDetail(goodsReceiptNoteId, status)).thenReturn(1);
        when(invoiceRepository.updateStatusForInvoice(goodsReceiptNoteId, status)).thenReturn(1);
        when(assignmentProductRepository.updateStatusForAssignmentProduct(goodsReceiptNoteId, status)).thenReturn(1);

        // Mock the private method saveInventoryWithInactive
        // We'll verify this through the history creation and status updates

        // When
        goodsReceiptNoteService.handleUpdateStatus(goodsReceiptNoteId, status);

        // Then
        verify(goodsReceiptNoteRepository, times(1)).updateStatusForGoodsReceiptNote(goodsReceiptNoteId, status);
        verify(historyRepository, times(1)).save(any(WhHistory.class));
    }

    @Test
    void testHandleUpdateStatus_WithInvalidCurrentStatus() {
        // Given
        Long goodsReceiptNoteId = 1L;
        int status = 13;
        goodsReceiptNoteEntity.setStatus(Status.CLOSED); // Status = 2 (not 1, 3, or 5)

        when(goodsReceiptNoteRepository.findByGoodsReceiptNoteIdAndDeleted(1, 0))
                .thenReturn(Optional.of(goodsReceiptNoteEntity));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> goodsReceiptNoteService.handleUpdateStatus(goodsReceiptNoteId, status));

        assertEquals("Trạng thái phiếu không hợp lệ để thực hiện hành động này", exception.getMessage());
        verify(goodsReceiptNoteRepository, never()).updateStatusForGoodsReceiptNote(anyLong(), anyInt());
    }

    @Test
    void testHandleUpdateStatus_CreatesTransferHistory() {
        // Given
        Long goodsReceiptNoteId = 1L;
        int status = 13;

        when(goodsReceiptNoteRepository.findByGoodsReceiptNoteIdAndDeleted(1, 0))
                .thenReturn(Optional.of(goodsReceiptNoteEntity));
        when(goodsReceiptNoteRepository.updateStatusForGoodsReceiptNote(goodsReceiptNoteId, status)).thenReturn(1);
        when(goodsReceiptNoteDetailRepository.updateStatusForGoodsReceiptNoteDetail(goodsReceiptNoteId, status)).thenReturn(1);
        when(invoiceRepository.updateStatusForInvoice(goodsReceiptNoteId, status)).thenReturn(1);
        when(assignmentProductRepository.updateStatusForAssignmentProduct(goodsReceiptNoteId, status)).thenReturn(1);

        // Mock static utility method
        try (var mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(Utils::currentUserId).thenReturn("testUser");

            // When
            goodsReceiptNoteService.handleUpdateStatus(goodsReceiptNoteId, status);

            // Then - Verify that history was created
            verify(historyRepository, times(1)).save(any(WhHistory.class));
        }
    }

    // Xóa test case gây lỗi và thay thế bằng:

    @Test
    void testCreateTransferHistory_ThroughReflection() {
        // Given
        String code = "GRN001";
        String description = "Test description";
        Integer status = 1;

        // Mock static utility method
        try (var mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(Utils::currentUserId).thenReturn("testUser");

            // When - Sử dụng ReflectionTestUtils để gọi private method
            ReflectionTestUtils.invokeMethod(goodsReceiptNoteService, "createTransferHistory", code, description, status);

            // Then
            verify(historyRepository, times(1)).save(any(WhHistory.class));

            // Có thể verify thêm các thuộc tính của WhHistory nếu cần
            ArgumentCaptor<WhHistory> historyCaptor = ArgumentCaptor.forClass(WhHistory.class);
            verify(historyRepository).save(historyCaptor.capture());

            WhHistory savedHistory = historyCaptor.getValue();
            assertEquals(code, savedHistory.getRecordId());
            assertEquals(description, savedHistory.getDescription());
            assertEquals(status, savedHistory.getStatus());
            assertEquals("testUser", savedHistory.getChangeBy());
            assertNotNull(savedHistory.getChangeDate());
        }
    }

    @Test
    void testHandleUpdateStatus_VerifyHistoryCreation() {
        // Test cả việc tạo history thông qua handleUpdateStatus
        Long goodsReceiptNoteId = 1L;
        int status = 13;

        when(goodsReceiptNoteRepository.findByGoodsReceiptNoteIdAndDeleted(1, 0))
                .thenReturn(Optional.of(goodsReceiptNoteEntity));
        when(goodsReceiptNoteRepository.updateStatusForGoodsReceiptNote(goodsReceiptNoteId, status)).thenReturn(1);
        when(goodsReceiptNoteDetailRepository.updateStatusForGoodsReceiptNoteDetail(goodsReceiptNoteId, status)).thenReturn(1);
        when(invoiceRepository.updateStatusForInvoice(goodsReceiptNoteId, status)).thenReturn(1);
        when(assignmentProductRepository.updateStatusForAssignmentProduct(goodsReceiptNoteId, status)).thenReturn(1);

        try (var mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(Utils::currentUserId).thenReturn("testUser");

            goodsReceiptNoteService.handleUpdateStatus(goodsReceiptNoteId, status);

            // Verify history được tạo
            verify(historyRepository, times(1)).save(any(WhHistory.class));
        }
    }

    @Test
    void testGetDetail_ApplicationException() {
        // Given
        when(goodsReceiptNoteRepository.findByIdAndDetailsFetched(1))
                .thenThrow(new ApplicationException("Specific application error"));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> goodsReceiptNoteService.getDetail(1));

        assertEquals("Specific application error", exception.getMessage());
        verify(goodsReceiptNoteRepository, times(1)).findByIdAndDetailsFetched(1);
    }

    @Test
    void testGetDetail_GeneralException() {
        // Given
        when(goodsReceiptNoteRepository.findByIdAndDetailsFetched(1))
                .thenThrow(new RuntimeException("Database connection failed"));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> goodsReceiptNoteService.getDetail(1));

        assertEquals(I18n.COMMON_ERROR_SERVER_ERROR, exception.getMessage());
        verify(goodsReceiptNoteRepository, times(1)).findByIdAndDetailsFetched(1);
    }

    @Test
    void testDelete_WithDataCloneDelete() {
        // Given
        when(goodsReceiptNoteRepository.findById(1)).thenReturn(Optional.of(goodsReceiptNoteEntity));
        when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(1))
                .thenReturn(Arrays.asList(detailEntity));
        when(assignmentRepository.findAllByAssignmentIdAndDeleted(500L, GlobalConstant.NOT_DELETE))
                .thenReturn(Arrays.asList(assignmentEntity));
        when(assignmentProductRepository.findByAssignmentIdAndDeletedIs(500, GlobalConstant.NOT_DELETE))
                .thenReturn(Collections.emptyList());
        when(invoiceRepository.findAllByGoodsReceiptNoteId(1)).thenReturn(Arrays.asList(invoiceEntity));

        // When
        goodsReceiptNoteService.delete(1);

        // Then
        verify(goodsReceiptNoteRepository, times(1)).markAsDeleted(1);
        verify(goodsReceiptNoteDetailRepository, times(1)).markDetailsAsDeleted(1);
        verify(assignmentRepository, times(1)).saveAll(anyList());

        // Verify that assignment entities are marked as deleted
        ArgumentCaptor<List<WhAssignmentEntity>> assignmentCaptor = ArgumentCaptor.forClass(List.class);
        verify(assignmentRepository).saveAll(assignmentCaptor.capture());
        List<WhAssignmentEntity> savedAssignments = assignmentCaptor.getValue();
        assertEquals(1, savedAssignments.size());
        assertEquals(GlobalConstant.IS_DELETE, savedAssignments.get(0).getDeleted());
    }

    @Test
    void testDelete_WithDataProductCloneDelete() {
        // Given
        when(goodsReceiptNoteRepository.findById(1)).thenReturn(Optional.of(goodsReceiptNoteEntity));
        when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(1))
                .thenReturn(Arrays.asList(detailEntity));
        when(assignmentRepository.findAllByAssignmentIdAndDeleted(500L, GlobalConstant.NOT_DELETE))
                .thenReturn(Collections.emptyList());
        when(assignmentProductRepository.findByAssignmentIdAndDeletedIs(500, GlobalConstant.NOT_DELETE))
                .thenReturn(Arrays.asList(assignmentProductEntity));
        when(invoiceRepository.findAllByGoodsReceiptNoteId(1)).thenReturn(Arrays.asList(invoiceEntity));

        // When
        goodsReceiptNoteService.delete(1);

        // Then
        verify(goodsReceiptNoteRepository, times(1)).markAsDeleted(1);
        verify(goodsReceiptNoteDetailRepository, times(1)).markDetailsAsDeleted(1);
        verify(assignmentProductRepository, times(1)).saveAll(anyList());

        // Verify that assignment product entities are marked as deleted
        ArgumentCaptor<List<WhAssignmentProductEntity>> productCaptor = ArgumentCaptor.forClass(List.class);
        verify(assignmentProductRepository).saveAll(productCaptor.capture());
        List<WhAssignmentProductEntity> savedProducts = productCaptor.getValue();
        assertEquals(1, savedProducts.size());
        assertEquals(GlobalConstant.IS_DELETE, savedProducts.get(0).getDeleted());
    }

    @Test
    void testDelete_WithBothDataCloneAndProductClone() {
        // Given
        when(goodsReceiptNoteRepository.findById(1)).thenReturn(Optional.of(goodsReceiptNoteEntity));
        when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(1))
                .thenReturn(Arrays.asList(detailEntity));
        when(assignmentRepository.findAllByAssignmentIdAndDeleted(500L, GlobalConstant.NOT_DELETE))
                .thenReturn(Arrays.asList(assignmentEntity));
        when(assignmentProductRepository.findByAssignmentIdAndDeletedIs(500, GlobalConstant.NOT_DELETE))
                .thenReturn(Arrays.asList(assignmentProductEntity));
        when(invoiceRepository.findAllByGoodsReceiptNoteId(1)).thenReturn(Arrays.asList(invoiceEntity));

        // When
        goodsReceiptNoteService.delete(1);

        // Then
        verify(goodsReceiptNoteRepository, times(1)).markAsDeleted(1);
        verify(goodsReceiptNoteDetailRepository, times(1)).markDetailsAsDeleted(1);
        verify(assignmentRepository, times(1)).saveAll(anyList());
        verify(assignmentProductRepository, times(1)).saveAll(anyList());
        verify(invoiceRepository, times(1)).markInvoicesAsDeleted(1);
    }

    @Test
    void testDelete_ExceptionThrown() {
        // Given
        when(goodsReceiptNoteRepository.findById(1))
                .thenThrow(new RuntimeException("Database connection error"));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> goodsReceiptNoteService.delete(1));

        assertEquals("Error when deleting goods receipt note", exception.getMessage());
        verify(goodsReceiptNoteRepository, never()).markAsDeleted(anyInt());
    }

    @Test
    void testDelete_WithInvoiceExceptionButContinue() {
        // Given
        when(goodsReceiptNoteRepository.findById(1)).thenReturn(Optional.of(goodsReceiptNoteEntity));
        when(goodsReceiptNoteDetailRepository.findByGoodsReceiptNoteId(1))
                .thenReturn(Arrays.asList(detailEntity));
        when(assignmentRepository.findAllByAssignmentIdAndDeleted(500L, GlobalConstant.NOT_DELETE))
                .thenReturn(Arrays.asList(assignmentEntity));
        when(assignmentProductRepository.findByAssignmentIdAndDeletedIs(500, GlobalConstant.NOT_DELETE))
                .thenReturn(Arrays.asList(assignmentProductEntity));
        when(invoiceRepository.findAllByGoodsReceiptNoteId(1))
                .thenThrow(new RuntimeException("Invoice repository error"));

        // When - Should not throw exception for invoice error
        goodsReceiptNoteService.delete(1);

        // Then
        verify(goodsReceiptNoteRepository, times(1)).markAsDeleted(1);
        verify(goodsReceiptNoteDetailRepository, times(1)).markDetailsAsDeleted(1);
        // Should continue with other operations even if invoice fails
        verify(assignmentRepository, times(1)).saveAll(anyList());
        verify(assignmentProductRepository, times(1)).saveAll(anyList());
    }
}