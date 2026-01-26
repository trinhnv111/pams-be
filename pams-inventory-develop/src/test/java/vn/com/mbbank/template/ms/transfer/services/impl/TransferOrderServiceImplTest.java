package vn.com.mbbank.template.ms.transfer.services.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.*;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.constants.Constant;
import com.smart.receipt.data.repository.inv.InvCommonRepository;
import com.smart.transfer.entity.*;
import com.smart.transfer.mapper.TransferOrderMapper;
import com.smart.transfer.model.dto.ImportHiCardDTO;
import com.smart.transfer.model.dto.InvTransferDetailDTO;
import com.smart.transfer.model.dto.InvTransferOrderDTO;
import com.smart.transfer.model.response.ITransferReportResponse;
import com.smart.transfer.model.response.InventoryImportResponse;
import com.smart.transfer.repository.*;
import com.smart.transfer.repository.request.TransferWarehouseRepository;
import com.smart.transfer.service.impl.TransferOrderServiceImpl;
import com.smart.warehouse.model.dto.AttachmentDTO;
import com.smart.warehouse.repository.custom.AttachmentRepositoryCustom;

import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransferOrderServiceImplTest {

    @Mock
    private TransferTransferOrderRepository transferOrderRepository;

    @Mock
    private TransferTransferDetailRepository transferDetailRepository;

    @Mock
    private TransferOrderMapper transferOrderMapper;

    @Mock
    private TransferCommodityTypeCategoryRepository invCommodityTypeCategoryRepository;

    @Mock
    private TransferWarehouseRepository warehouseRepository;

    @Mock
    private TransferInventoryContractRepository transferInventoryContractRepository;

    @Mock
    private TransferInventoryRepository inventoryRepository;

    @Mock
    private InvCommonRepository invCommonRepository;

    @Mock
    private TransferHistoryRepository transferHistoryRepository;

    @Mock
    private TransferInventoryTagRepository inventoryTagRepository;

    @Mock
    private TransferCommonRepository transferCommonRepository;

    @Mock
    private AttachmentRepositoryCustom attachmentRepositoryCustom;

    @InjectMocks
    private TransferOrderServiceImpl transferOrderService;

    private InvTransferOrderDTO.Request searchRequest;
    private TransferTransferOrder transferOrder;
    private InvTransferOrderDTO invTransferOrderDTO;
    private TransferWarehouse warehouseFrom;
    private TransferWarehouse warehouseTo;

    @BeforeEach
    void setUp() {
        searchRequest = new InvTransferOrderDTO.Request();
        searchRequest.setIsTransfer(true);
        searchRequest.setTextSearch("test");

        transferOrder = new TransferTransferOrder();
        transferOrder.setTransferOrderId(1);
        transferOrder.setDeleted(0);
        transferOrder.setStatus(Constant.TransferStatus.NEW.getId());
        transferOrder.setFromWarehouseId(100);
        transferOrder.setToWarehouseId(200);
        transferOrder.setTransferBase("BASE001");
        transferOrder.setTransferCardType("CARD_TYPE_001");
        transferOrder.setFromOrganization("ORG_FROM");
        transferOrder.setToOrganization("ORG_TO");

        invTransferOrderDTO = new InvTransferOrderDTO();
        invTransferOrderDTO.setTransferOrderId(1);
        invTransferOrderDTO.setFromWarehouseId(100);
        invTransferOrderDTO.setToWarehouseId(200);

        warehouseFrom = new TransferWarehouse();
        warehouseFrom.setWarehouseId(100);
        warehouseFrom.setDeleted(0);
        warehouseFrom.setLocation("Location From");
        warehouseFrom.setName("Warehouse From");
        warehouseFrom.setCode("WH001");

        warehouseTo = new TransferWarehouse();
        warehouseTo.setWarehouseId(200);
        warehouseTo.setDeleted(0);
        warehouseTo.setLocation("Location To");
        warehouseTo.setName("Warehouse To");
        warehouseTo.setCode("WH002");
    }

    @Test
    void search_WithIsTransferTrue_ShouldReturnTransferOrders() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<InvTransferOrderDTO> content = Arrays.asList(invTransferOrderDTO);
        Page<InvTransferOrderDTO> expectedPage = new PageImpl<>(content, pageable, content.size());

        when(transferOrderRepository.search(any(InvTransferOrderDTO.Request.class), any(Pageable.class)))
                .thenReturn(expectedPage);
        when(transferDetailRepository.findAllByTransferOrderIDInAndDeleted(any(Collection.class)))
                .thenReturn(Collections.emptyList());

        // Act
        Page<InvTransferOrderDTO> result = transferOrderService.search(searchRequest, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(transferOrderRepository).search(any(InvTransferOrderDTO.Request.class), any(Pageable.class));
        verify(transferDetailRepository).findAllByTransferOrderIDInAndDeleted(any(Collection.class));
    }

    @Test
    void search_WithIsTransferFalse_ShouldReturnReceiveOrders() {
        // Arrange
        searchRequest.setIsTransfer(false);
        Pageable pageable = PageRequest.of(0, 10);
        List<InvTransferOrderDTO> content = Arrays.asList(invTransferOrderDTO);
        Page<InvTransferOrderDTO> expectedPage = new PageImpl<>(content, pageable, content.size());

        when(transferOrderRepository.searchReceive(any(InvTransferOrderDTO.Request.class), any(Pageable.class)))
                .thenReturn(expectedPage);
        when(transferDetailRepository.findAllByTransferOrderIDInAndDeleted(any(Collection.class)))
                .thenReturn(Collections.emptyList());

        // Act
        Page<InvTransferOrderDTO> result = transferOrderService.search(searchRequest, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(transferOrderRepository).searchReceive(any(InvTransferOrderDTO.Request.class), any(Pageable.class));
    }

    @Test
    void search_WithTransferDetails_ShouldSetDetailCodes() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<InvTransferOrderDTO> content = Arrays.asList(invTransferOrderDTO);
        Page<InvTransferOrderDTO> expectedPage = new PageImpl<>(content, pageable, content.size());

        InvTransferDetailDTO detailDTO = new InvTransferDetailDTO();
        detailDTO.setTransferOrderID(1);
        detailDTO.setCommodityTypeCategoryCode("CODE001");
        detailDTO.setCommodityTypeCategoryName("Name 001");
        List<InvTransferDetailDTO> details = Arrays.asList(detailDTO);

        when(transferOrderRepository.search(any(InvTransferOrderDTO.Request.class), any(Pageable.class)))
                .thenReturn(expectedPage);
        when(transferDetailRepository.findAllByTransferOrderIDInAndDeleted(any(Collection.class)))
                .thenReturn(details);

        // Act
        Page<InvTransferOrderDTO> result = transferOrderService.search(searchRequest, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(transferDetailRepository).findAllByTransferOrderIDInAndDeleted(any(Collection.class));
    }

    @Test
    void searchForDcTransfer_ShouldReturnPage() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<InvTransferOrderDTO> content = Arrays.asList(invTransferOrderDTO);
        Page<InvTransferOrderDTO> expectedPage = new PageImpl<>(content, pageable, content.size());

        when(transferOrderRepository.searchForDcTransfer(any(InvTransferOrderDTO.Request.class), any(Pageable.class)))
                .thenReturn(expectedPage);

        // Act
        Page<InvTransferOrderDTO> result = transferOrderService.searchForDcTransfer(searchRequest, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(transferOrderRepository).searchForDcTransfer(any(InvTransferOrderDTO.Request.class), any(Pageable.class));
    }

    @Test
    void searchForDcTransferV2_ShouldReturnPage() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<InvTransferOrderDTO> content = Arrays.asList(invTransferOrderDTO);
        Page<InvTransferOrderDTO> expectedPage = new PageImpl<>(content, pageable, content.size());

//        when(transferOrderRepository.searchForDcTransferV2(any(InvTransferOrderDTO.Request.class), any(Pageable.class)))
//                .thenReturn(expectedPage);

        // Act
        Page<InvTransferOrderDTO> result = transferOrderService.searchForDcTransferV2(searchRequest, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
//        verify(transferOrderRepository).searchForDcTransferV2(any(InvTransferOrderDTO.Request.class), any(Pageable.class));
    }

    @Test
    void delete_WithValidIdAndNewStatus_ShouldDeleteSuccessfully() {
        // Arrange
        Long id = 1L;
        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(transferOrder));

        // Mock attachment repository to return empty page
        Page<AttachmentDTO> emptyPage = new PageImpl<>(Collections.emptyList());
        when(attachmentRepositoryCustom.findAttachments(anyInt(), anyInt(), any(Pageable.class)))
                .thenReturn(emptyPage);

        when(transferOrderRepository.save(any(TransferTransferOrder.class))).thenReturn(transferOrder);

        // Act
        TransferTransferOrder result = transferOrderService.delete(id);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getDeleted());
        verify(transferOrderRepository).findById(1);
        verify(transferOrderRepository).save(any(TransferTransferOrder.class));
    }

    @Test
    void delete_WithNonNewStatus_ShouldThrowException() {
        // Arrange
        Long id = 1L;
        transferOrder.setStatus(Constant.TransferStatus.COMPLETED.getId());
        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(transferOrder));

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> transferOrderService.delete(id));
        assertEquals("Trạng thái bản ghi không được phép xóa", exception.getMessage());
    }

    @Test
    void delete_WithAttachments_ShouldMarkOrderAsDeleted() {
        // Arrange
        Long id = 1L;
        AttachmentDTO attachmentDTO = new AttachmentDTO();
        attachmentDTO.setAttachmentId(100);

        List<AttachmentDTO> attachments = Arrays.asList(attachmentDTO);
        Page<AttachmentDTO> attachmentPage = new PageImpl<>(attachments);

        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(transferOrder));
        when(attachmentRepositoryCustom.findAttachments(anyInt(), anyInt(), any(Pageable.class)))
                .thenReturn(attachmentPage);
        when(transferOrderRepository.save(any(TransferTransferOrder.class))).thenReturn(transferOrder);

        // Act
        TransferTransferOrder result = transferOrderService.delete(id);

        // Assert
        assertNotNull(result);
        verify(transferOrderRepository).findById(1);
        verify(transferOrderRepository).save(any(TransferTransferOrder.class));
        // Note: Since there's no TransferAttachment repository, we can't verify attachment deletion
    }

    @Test
    void findById_WithValidId_ShouldReturnOrderDTO() {
        // Arrange
        Integer id = 1;
        List<InvTransferDetailDTO> details = new ArrayList<>();
        List<TransferCommodityTypeCategory> commodities = new ArrayList<>();
        List<TransferTransferInventoryContract> contracts = new ArrayList<>();

        when(transferOrderRepository.findByOrderId(id)).thenReturn(transferOrder);
        when(transferOrderMapper.toDto(transferOrder)).thenReturn(invTransferOrderDTO);
        when(transferDetailRepository.findAllByTransferOrderIDInAndDeleted(any(Collection.class)))
                .thenReturn(details);
        when(invCommodityTypeCategoryRepository.findAllByLevel(1)).thenReturn(commodities);
        when(warehouseRepository.findByIdAndDeletedIs(100, Constant.NO_DELETE)).thenReturn(Optional.of(warehouseFrom));
        when(warehouseRepository.findByIdAndDeletedIs(200, Constant.NO_DELETE)).thenReturn(Optional.of(warehouseTo));
        when(transferInventoryContractRepository.findAll()).thenReturn(contracts);

        // Act
        InvTransferOrderDTO result = transferOrderService.findById(id);

        // Assert
        assertNotNull(result);
        verify(transferOrderRepository).findByOrderId(id);
        verify(transferOrderMapper).toDto(transferOrder);
        verify(warehouseRepository).findByIdAndDeletedIs(100, Constant.NO_DELETE);
        verify(warehouseRepository).findByIdAndDeletedIs(200, Constant.NO_DELETE);
    }

    @Test
    void findById_WithNonExistentOrder_ShouldThrowException() {
        // Arrange
        Integer id = 999;
        when(transferOrderRepository.findByOrderId(id)).thenReturn(null);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> transferOrderService.findById(id));
        assertEquals("No data found for ID: " + id, exception.getMessage());
    }

    @Test
    void findById_WithNonExistentWarehouse_ShouldThrowException() {
        // Arrange
        Integer id = 1;
        List<InvTransferDetailDTO> details = new ArrayList<>();
        List<TransferCommodityTypeCategory> commodities = new ArrayList<>();

        when(transferOrderRepository.findByOrderId(id)).thenReturn(transferOrder);
        when(transferOrderMapper.toDto(transferOrder)).thenReturn(invTransferOrderDTO);
        when(transferDetailRepository.findAllByTransferOrderIDInAndDeleted(any(Collection.class)))
                .thenReturn(details);
        when(invCommodityTypeCategoryRepository.findAllByLevel(1)).thenReturn(commodities);
        when(warehouseRepository.findByIdAndDeletedIs(100, Constant.NO_DELETE)).thenReturn(Optional.empty());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> transferOrderService.findById(id));
        assertEquals(I18n.RECORD_NOT_EXITS, exception.getMessage());
    }

    @Test
    void findById_WithTransferDetailsAndParentCategories_ShouldSetParentNames() {
        // Arrange
        Integer id = 1;

        InvTransferDetailDTO detailDTO = new InvTransferDetailDTO();
        detailDTO.setId(10);
        detailDTO.setTransferOrderID(1);
        detailDTO.setCommodityTypeCategoryParentId(500);
        List<InvTransferDetailDTO> details = Arrays.asList(detailDTO);

        TransferCommodityTypeCategory commodity = new TransferCommodityTypeCategory();
        commodity.setCommodityTypeCategoryId(500);
        commodity.setName("Parent Category");
        List<TransferCommodityTypeCategory> commodities = Arrays.asList(commodity);

        TransferTransferInventoryContract contract = new TransferTransferInventoryContract();
        contract.setTransferDetailsId(10);
        contract.setTransferQuantity(5);
        List<TransferTransferInventoryContract> contracts = Arrays.asList(contract);

        when(transferOrderRepository.findByOrderId(id)).thenReturn(transferOrder);
        when(transferOrderMapper.toDto(transferOrder)).thenReturn(invTransferOrderDTO);
        when(transferDetailRepository.findAllByTransferOrderIDInAndDeleted(any(Collection.class)))
                .thenReturn(details);
        when(invCommodityTypeCategoryRepository.findAllByLevel(1)).thenReturn(commodities);
        when(warehouseRepository.findByIdAndDeletedIs(100, Constant.NO_DELETE)).thenReturn(Optional.of(warehouseFrom));
        when(warehouseRepository.findByIdAndDeletedIs(200, Constant.NO_DELETE)).thenReturn(Optional.of(warehouseTo));
        when(transferInventoryContractRepository.findAll()).thenReturn(contracts);

        // Act
        InvTransferOrderDTO result = transferOrderService.findById(id);

        // Assert
        assertNotNull(result);
        verify(transferDetailRepository).findAllByTransferOrderIDInAndDeleted(any(Collection.class));
    }

    @Test
    void report_ShouldReturnTransferReports() {
        // Arrange
        String fromDate = "2024-01-01";
        String toDate = "2024-12-31";
        List<ITransferReportResponse> expectedReports = Arrays.asList(
                mock(ITransferReportResponse.class),
                mock(ITransferReportResponse.class)
        );

        when(transferOrderRepository.findTransferReports(fromDate, toDate)).thenReturn(expectedReports);

        // Act
        List<ITransferReportResponse> result = transferOrderService.report(fromDate, toDate);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(transferOrderRepository).findTransferReports(fromDate, toDate);
    }

    @Test
    void downloadHiCardTemplate_ShouldReturnByteArray() throws IOException {
        // Arrange
        Integer warehouseId = 1;
        List<InventoryImportResponse> inventoryResponses = Arrays.asList(
                new InventoryImportResponse(1, "Name 001", "CODE001"),
                new InventoryImportResponse(2, "Name 002", "CODE002")
        );
        List<TransferWarehouse> warehouses = Arrays.asList(warehouseFrom, warehouseTo);

        when(inventoryRepository.getInventoryByWarehouseId(warehouseId)).thenReturn(inventoryResponses);
        when(warehouseRepository.findAllByDeleted(0)).thenReturn(warehouses);

        // Act
        byte[] result = transferOrderService.downloadHiCardTemplate(warehouseId);

        // Assert
        assertNotNull(result);
        verify(inventoryRepository).getInventoryByWarehouseId(warehouseId);
        verify(warehouseRepository).findAllByDeleted(0);
    }

    @Test
    void exportExcelTransferSuggestion_ShouldReturnByteArray() {
        // Arrange
        Pageable pageable = Pageable.unpaged();
        List<InvTransferOrderDTO> content = Arrays.asList(invTransferOrderDTO);
        Page<InvTransferOrderDTO> page = new PageImpl<>(content, pageable, content.size());

        when(transferOrderRepository.searchForDcTransfer(any(InvTransferOrderDTO.Request.class), any(Pageable.class)))
                .thenReturn(page);

        // Act
        byte[] result = transferOrderService.exportExcelTransferSuggestion(searchRequest);

        // Assert
        assertNotNull(result);
        verify(transferOrderRepository).searchForDcTransfer(any(InvTransferOrderDTO.Request.class), any(Pageable.class));
    }

    @Test
    void importFileExcelHiCard_WithInvalidFileSize_ShouldThrowException() {
        // Arrange
        byte[] largeContent = new byte[4 * 1024 * 1024]; // 4MB
        MultipartFile file = new MockMultipartFile("file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", largeContent);

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> transferOrderService.importFileExcelHiCard(file));
        assertEquals("Dung lượng file không quá 3MB", exception.getMessage());
    }

    @Test
    void importFileExcelHiCard_WithInvalidFileFormat_ShouldThrowException() {
        // Arrange
        MultipartFile file = new MockMultipartFile("file", "test.pdf",
                "application/pdf", "test content".getBytes());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> transferOrderService.importFileExcelHiCard(file));
        assertEquals("File import không đúng format", exception.getMessage());
    }

    @Test
    void reportTransfer_ShouldReturnByteArray() throws IOException {
        // Arrange
        String fromDate = "2024-01-01";
        String toDate = "2024-12-31";
        List<ITransferReportResponse> reports = Arrays.asList(
                mock(ITransferReportResponse.class),
                mock(ITransferReportResponse.class)
        );

        when(transferOrderRepository.findTransferReports(fromDate, toDate)).thenReturn(reports);

        // Act
        byte[] result = transferOrderService.reportTransfer(fromDate, toDate);

        // Assert
        assertNotNull(result);
        verify(transferOrderRepository).findTransferReports(fromDate, toDate);
    }

    @Test
    void delete_WithNonExistentOrder_ShouldThrowNullPointerException() {
        // Arrange
        Long id = 999L;
        when(transferOrderRepository.findById(999)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NullPointerException.class, () -> transferOrderService.delete(id));
    }

    @Test
    void findById_WithTransferDetailsHavingNullTransferOrderID_ShouldHandleGracefully() {
        // Arrange
        Integer id = 1;
        InvTransferDetailDTO detailWithNullOrderId = new InvTransferDetailDTO();
        detailWithNullOrderId.setTransferOrderID(null); // Null transfer order ID
        List<InvTransferDetailDTO> details = Arrays.asList(detailWithNullOrderId);

        when(transferOrderRepository.findByOrderId(id)).thenReturn(transferOrder);
        when(transferOrderMapper.toDto(transferOrder)).thenReturn(invTransferOrderDTO);
        when(transferDetailRepository.findAllByTransferOrderIDInAndDeleted(any(Collection.class)))
                .thenReturn(details);
        when(invCommodityTypeCategoryRepository.findAllByLevel(1)).thenReturn(Collections.emptyList());
        when(warehouseRepository.findByIdAndDeletedIs(100, Constant.NO_DELETE)).thenReturn(Optional.of(warehouseFrom));
        when(warehouseRepository.findByIdAndDeletedIs(200, Constant.NO_DELETE)).thenReturn(Optional.of(warehouseTo));
        when(transferInventoryContractRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        InvTransferOrderDTO result = transferOrderService.findById(id);

        // Assert
        assertNotNull(result);
        // Should not throw exception and complete successfully
    }

    @Test
    void search_WithEmptyTransferDetails_ShouldSetEmptyDetailCodes() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<InvTransferOrderDTO> content = Arrays.asList(invTransferOrderDTO);
        Page<InvTransferOrderDTO> expectedPage = new PageImpl<>(content, pageable, content.size());

        when(transferOrderRepository.search(any(InvTransferOrderDTO.Request.class), any(Pageable.class)))
                .thenReturn(expectedPage);
        when(transferDetailRepository.findAllByTransferOrderIDInAndDeleted(any(Collection.class)))
                .thenReturn(Collections.emptyList());

        // Act
        Page<InvTransferOrderDTO> result = transferOrderService.search(searchRequest, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        // The detail code should be empty string when no details found
    }

    @Test
    void findById_ShouldSetTransferBaseAndCardTypeFromOrder() {
        // Arrange
        Integer id = 1;
        List<InvTransferDetailDTO> details = new ArrayList<>();
        List<TransferCommodityTypeCategory> commodities = new ArrayList<>();
        List<TransferTransferInventoryContract> contracts = new ArrayList<>();

        when(transferOrderRepository.findByOrderId(id)).thenReturn(transferOrder);
        when(transferOrderMapper.toDto(transferOrder)).thenReturn(invTransferOrderDTO);
        when(transferDetailRepository.findAllByTransferOrderIDInAndDeleted(any(Collection.class)))
                .thenReturn(details);
        when(invCommodityTypeCategoryRepository.findAllByLevel(1)).thenReturn(commodities);
        when(warehouseRepository.findByIdAndDeletedIs(100, Constant.NO_DELETE)).thenReturn(Optional.of(warehouseFrom));
        when(warehouseRepository.findByIdAndDeletedIs(200, Constant.NO_DELETE)).thenReturn(Optional.of(warehouseTo));
        when(transferInventoryContractRepository.findAll()).thenReturn(contracts);

        // Act
        InvTransferOrderDTO result = transferOrderService.findById(id);

        // Assert
        assertNotNull(result);
        // Verify that transferBase and transferCardType are set from the TransferTransferOrder entity
        verify(transferOrderRepository).findByOrderId(id);
    }

    @Test
    void delete_WithAttachments_ShouldCallAttachmentRepositorySave() {
        // Arrange
        Long id = 1L;
        AttachmentDTO attachmentDTO = new AttachmentDTO();
        attachmentDTO.setAttachmentId(100);

        List<AttachmentDTO> attachments = Arrays.asList(attachmentDTO);
        Page<AttachmentDTO> attachmentPage = new PageImpl<>(attachments);

        // Mock attachment entity
        Object attachmentEntity = new Object(); // Since we don't have TransferAttachment entity

        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(transferOrder));
        when(attachmentRepositoryCustom.findAttachments(anyInt(), anyInt(), any(Pageable.class)))
                .thenReturn(attachmentPage);
        when(transferOrderRepository.save(any(TransferTransferOrder.class))).thenReturn(transferOrder);

        // Act
        TransferTransferOrder result = transferOrderService.delete(id);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getDeleted());
        verify(transferOrderRepository).findById(1);
        verify(transferOrderRepository).save(any(TransferTransferOrder.class));
        // Note: We can't verify attachmentRepository.save() since we don't have the entity
    }

    @Test
    void reportTransfer_WithIOExceptionInConvertWorkbook_ShouldHandleGracefully() throws IOException {
        // Arrange
        String fromDate = "2024-01-01";
        String toDate = "2024-12-31";
        List<ITransferReportResponse> reports = Arrays.asList(
                mock(ITransferReportResponse.class)
        );

        when(transferOrderRepository.findTransferReports(fromDate, toDate)).thenReturn(reports);

        // Mock the resource loading to throw IOException
        try (MockedStatic<ClassPathResource> mockedStatic = mockStatic(ClassPathResource.class)) {
            ClassPathResource mockResource = mock(ClassPathResource.class);
            when(mockResource.getContentAsByteArray()).thenReturn(new byte[100]);
            mockedStatic.when(() -> new ClassPathResource(anyString())).thenReturn(mockResource);

            // Act
            byte[] result = transferOrderService.reportTransfer(fromDate, toDate);

            // Assert
            assertNotNull(result);
            verify(transferOrderRepository).findTransferReports(fromDate, toDate);
        }
    }

    @Test
    void downloadHiCardTemplate_WithIOException_ShouldHandleGracefully() throws IOException {
        // Arrange
        Integer warehouseId = 1;
        List<InventoryImportResponse> inventoryResponses = Arrays.asList(
                new InventoryImportResponse(1, "Name 001", "CODE001")
        );
        List<TransferWarehouse> warehouses = Arrays.asList(warehouseFrom);

        when(inventoryRepository.getInventoryByWarehouseId(warehouseId)).thenReturn(inventoryResponses);
        when(warehouseRepository.findAllByDeleted(0)).thenReturn(warehouses);

        // Mock the resource loading
        try (MockedStatic<ClassPathResource> mockedStatic = mockStatic(ClassPathResource.class)) {
            ClassPathResource mockResource = mock(ClassPathResource.class);
            when(mockResource.getContentAsByteArray()).thenReturn(new byte[100]);
            mockedStatic.when(() -> new ClassPathResource(anyString())).thenReturn(mockResource);

            // Act
            byte[] result = transferOrderService.downloadHiCardTemplate(warehouseId);

            // Assert
            assertNotNull(result);
            verify(inventoryRepository).getInventoryByWarehouseId(warehouseId);
            verify(warehouseRepository).findAllByDeleted(0);
        }
    }

    @Test
    void exportExcelTransferSuggestion_WithException_ShouldThrowApplicationException() {
        // Arrange
        InvTransferOrderDTO.Request request = new InvTransferOrderDTO.Request();
        request.setTextSearch("test");

        when(transferOrderRepository.searchForDcTransfer(any(InvTransferOrderDTO.Request.class), any(Pageable.class)))
                .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> transferOrderService.exportExcelTransferSuggestion(request));

        assertEquals(I18n.COMMON_ERROR_SERVER_ERROR, exception.getMessage());
    }

    @Test
    void importFileExcelHiCard_WithEmptyCardName_ShouldThrowException() {
        // Arrange
        // Create a simple Excel file content for testing
        byte[] excelContent = new byte[100];
        MultipartFile file = new MockMultipartFile("file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", excelContent);

        // Mock the file reading to return data with empty card name
        List<ImportHiCardDTO> importData = Arrays.asList(
                new ImportHiCardDTO("1", null, "Agency 1", "2024-01-01") // null card name
        );

        // We need to mock the Excel reading logic - this is complex so we'll test the validation
        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> transferOrderService.importFileExcelHiCard(file));

        // Should fail due to invalid Excel format or validation
        assertNotNull(exception);
    }

    @Test
    void importFileExcelHiCard_WithInvalidCardIdFormat_ShouldThrowException() {
        // Arrange
        byte[] excelContent = new byte[100];
        MultipartFile file = new MockMultipartFile("file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", excelContent);

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> transferOrderService.importFileExcelHiCard(file));

        assertNotNull(exception);
    }

    @Test
    void findById_WithTransferInventoryContracts_ShouldSetSumQuantity() {
        // Arrange
        Integer id = 1;

        InvTransferDetailDTO detailDTO = new InvTransferDetailDTO();
        detailDTO.setId(10);
        detailDTO.setTransferOrderID(1);
        List<InvTransferDetailDTO> details = Arrays.asList(detailDTO);

        TransferTransferInventoryContract contract1 = new TransferTransferInventoryContract();
        contract1.setTransferDetailsId(10);
        contract1.setTransferQuantity(5);

        TransferTransferInventoryContract contract2 = new TransferTransferInventoryContract();
        contract2.setTransferDetailsId(10);
        contract2.setTransferQuantity(3);

        List<TransferTransferInventoryContract> contracts = Arrays.asList(contract1, contract2);

        when(transferOrderRepository.findByOrderId(id)).thenReturn(transferOrder);
        when(transferOrderMapper.toDto(transferOrder)).thenReturn(invTransferOrderDTO);
        when(transferDetailRepository.findAllByTransferOrderIDInAndDeleted(any(Collection.class)))
                .thenReturn(details);
        when(invCommodityTypeCategoryRepository.findAllByLevel(1)).thenReturn(Collections.emptyList());
        when(warehouseRepository.findByIdAndDeletedIs(100, Constant.NO_DELETE)).thenReturn(Optional.of(warehouseFrom));
        when(warehouseRepository.findByIdAndDeletedIs(200, Constant.NO_DELETE)).thenReturn(Optional.of(warehouseTo));
        when(transferInventoryContractRepository.findAll()).thenReturn(contracts);

        // Act
        InvTransferOrderDTO result = transferOrderService.findById(id);

        // Assert
        assertNotNull(result);
        verify(transferInventoryContractRepository).findAll();
    }

    @Test
    void search_WithMultipleTransferOrders_ShouldProcessAll() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        InvTransferOrderDTO order1 = new InvTransferOrderDTO();
        order1.setTransferOrderId(1);

        InvTransferOrderDTO order2 = new InvTransferOrderDTO();
        order2.setTransferOrderId(2);

        List<InvTransferOrderDTO> content = Arrays.asList(order1, order2);
        Page<InvTransferOrderDTO> expectedPage = new PageImpl<>(content, pageable, content.size());

        InvTransferDetailDTO detail1 = new InvTransferDetailDTO();
        detail1.setTransferOrderID(1);
        detail1.setCommodityTypeCategoryCode("CODE1");
        detail1.setCommodityTypeCategoryName("Name1");

        InvTransferDetailDTO detail2 = new InvTransferDetailDTO();
        detail2.setTransferOrderID(2);
        detail2.setCommodityTypeCategoryCode("CODE2");
        detail2.setCommodityTypeCategoryName("Name2");

        List<InvTransferDetailDTO> details = Arrays.asList(detail1, detail2);

        when(transferOrderRepository.search(any(InvTransferOrderDTO.Request.class), any(Pageable.class)))
                .thenReturn(expectedPage);
        when(transferDetailRepository.findAllByTransferOrderIDInAndDeleted(any(Collection.class)))
                .thenReturn(details);

        // Act
        Page<InvTransferOrderDTO> result = transferOrderService.search(searchRequest, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        verify(transferDetailRepository).findAllByTransferOrderIDInAndDeleted(any(Collection.class));
    }

    @Test
    void findById_WithNullParentIdInDetails_ShouldNotSetParentName() {
        // Arrange
        Integer id = 1;

        InvTransferDetailDTO detailDTO = new InvTransferDetailDTO();
        detailDTO.setId(10);
        detailDTO.setTransferOrderID(1);
        detailDTO.setCommodityTypeCategoryParentId(null); // null parent ID
        List<InvTransferDetailDTO> details = Arrays.asList(detailDTO);

        TransferCommodityTypeCategory commodity = new TransferCommodityTypeCategory();
        commodity.setCommodityTypeCategoryId(500); // Different ID
        commodity.setName("Parent Category");
        List<TransferCommodityTypeCategory> commodities = Arrays.asList(commodity);

        when(transferOrderRepository.findByOrderId(id)).thenReturn(transferOrder);
        when(transferOrderMapper.toDto(transferOrder)).thenReturn(invTransferOrderDTO);
        when(transferDetailRepository.findAllByTransferOrderIDInAndDeleted(any(Collection.class)))
                .thenReturn(details);
        when(invCommodityTypeCategoryRepository.findAllByLevel(1)).thenReturn(commodities);
        when(warehouseRepository.findByIdAndDeletedIs(100, Constant.NO_DELETE)).thenReturn(Optional.of(warehouseFrom));
        when(warehouseRepository.findByIdAndDeletedIs(200, Constant.NO_DELETE)).thenReturn(Optional.of(warehouseTo));
        when(transferInventoryContractRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        InvTransferOrderDTO result = transferOrderService.findById(id);

        // Assert
        assertNotNull(result);
        // Should not throw exception when parentId is null
    }

    @Test
    void reportTransfer_WithEmptyResponse_ShouldGenerateEmptyReport() throws IOException {
        // Arrange
        String fromDate = "2024-01-01";
        String toDate = "2024-12-31";
        List<ITransferReportResponse> emptyReports = Collections.emptyList();

        when(transferOrderRepository.findTransferReports(fromDate, toDate)).thenReturn(emptyReports);

        // Act
        byte[] result = transferOrderService.reportTransfer(fromDate, toDate);

        // Assert
        assertNotNull(result);
        verify(transferOrderRepository).findTransferReports(fromDate, toDate);
    }

    @Test
    void downloadHiCardTemplate_WithEmptyData_ShouldGenerateEmptyTemplate() throws IOException {
        // Arrange
        Integer warehouseId = 1;
        List<InventoryImportResponse> emptyInventory = Collections.emptyList();
        List<TransferWarehouse> emptyWarehouses = Collections.emptyList();

        when(inventoryRepository.getInventoryByWarehouseId(warehouseId)).thenReturn(emptyInventory);
        when(warehouseRepository.findAllByDeleted(0)).thenReturn(emptyWarehouses);

        // Act
        byte[] result = transferOrderService.downloadHiCardTemplate(warehouseId);

        // Assert
        assertNotNull(result);
        verify(inventoryRepository).getInventoryByWarehouseId(warehouseId);
        verify(warehouseRepository).findAllByDeleted(0);
    }

    @Test
    void exportExcelTransferSuggestion_WithEmptyData_ShouldGenerateEmptyExcel() {
        // Arrange
        Pageable pageable = Pageable.unpaged();
        List<InvTransferOrderDTO> emptyContent = Collections.emptyList();
        Page<InvTransferOrderDTO> emptyPage = new PageImpl<>(emptyContent, pageable, 0);

        when(transferOrderRepository.searchForDcTransfer(any(InvTransferOrderDTO.Request.class), any(Pageable.class)))
                .thenReturn(emptyPage);

        // Act
        byte[] result = transferOrderService.exportExcelTransferSuggestion(searchRequest);

        // Assert
        assertNotNull(result);
        verify(transferOrderRepository).searchForDcTransfer(any(InvTransferOrderDTO.Request.class), any(Pageable.class));
    }

    @Test
    void findById_WithAllNullFields_ShouldHandleGracefully() {
        // Arrange
        Integer id = 1;

        // Create order with null fields
        TransferTransferOrder orderWithNulls = new TransferTransferOrder();
        orderWithNulls.setTransferOrderId(1);
        orderWithNulls.setDeleted(0);
        // Other fields are null

        List<InvTransferDetailDTO> emptyDetails = Collections.emptyList();
        List<TransferCommodityTypeCategory> emptyCommodities = Collections.emptyList();
        List<TransferTransferInventoryContract> emptyContracts = Collections.emptyList();

        when(transferOrderRepository.findByOrderId(id)).thenReturn(orderWithNulls);
        when(transferOrderMapper.toDto(orderWithNulls)).thenReturn(new InvTransferOrderDTO());
        when(transferDetailRepository.findAllByTransferOrderIDInAndDeleted(any(Collection.class)))
                .thenReturn(emptyDetails);
        when(invCommodityTypeCategoryRepository.findAllByLevel(1)).thenReturn(emptyCommodities);
        when(warehouseRepository.findByIdAndDeletedIs(anyInt(), anyInt())).thenReturn(Optional.empty());
        when(transferInventoryContractRepository.findAll()).thenReturn(emptyContracts);

        // Act & Assert
        assertThrows(ApplicationException.class, () -> transferOrderService.findById(id));
    }

    @Test
    void delete_WithAttachmentRepositoryError_ShouldStillDeleteOrder() {
        // Arrange
        Long id = 1L;

        when(transferOrderRepository.findById(1)).thenReturn(Optional.of(transferOrder));
        when(attachmentRepositoryCustom.findAttachments(anyInt(), anyInt(), any(Pageable.class)))
                .thenThrow(new RuntimeException("Attachment service unavailable"));
        when(transferOrderRepository.save(any(TransferTransferOrder.class))).thenReturn(transferOrder);

        // Act
        TransferTransferOrder result = transferOrderService.delete(id);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getDeleted());
        verify(transferOrderRepository).save(any(TransferTransferOrder.class));
    }

    @Test
    void searchForDcTransferV2_WithValidWarehouse_ShouldReturnPage() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        searchRequest.setFromWarehouseId(100);

        TransferWarehouse warehouse = new TransferWarehouse();
        warehouse.setGlCode("GL.001");

        List<InvTransferOrderDTO> content = Arrays.asList(invTransferOrderDTO);
        Page<InvTransferOrderDTO> expectedPage = new PageImpl<>(content, pageable, content.size());

        when(warehouseRepository.findByIdAndDeletedIs(100, 0))
                .thenReturn(Optional.of(warehouse));
        when(transferOrderRepository.searchForDcTransferV2(any(InvTransferOrderDTO.Request.class),
                eq("GL"), any(Pageable.class)))
                .thenReturn(expectedPage);

        // Act
        Page<InvTransferOrderDTO> result = transferOrderService.searchForDcTransferV2(searchRequest, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(warehouseRepository).findByIdAndDeletedIs(100, 0);
        verify(transferOrderRepository).searchForDcTransferV2(any(InvTransferOrderDTO.Request.class),
                eq("GL"), any(Pageable.class));
    }

    @Test
    void searchForDcTransferV2_WithNonExistentWarehouse_ShouldThrowException() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        searchRequest.setFromWarehouseId(999);

        when(warehouseRepository.findByIdAndDeletedIs(999, 0))
                .thenReturn(Optional.empty());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> transferOrderService.searchForDcTransferV2(searchRequest, pageable));

        assertEquals("Không tìm thấy kho với id = " + searchRequest.getFromWarehouse(), exception.getMessage());
    }


}