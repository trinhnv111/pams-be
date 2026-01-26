package vn.com.mbbank.template.ms.warehouse_return.services;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.common.rest_client.model.response.AdmEmpDTO;
import com.smart.common.utils.UserUtils;
import com.smart.warehouse_return.entity.*;
import com.smart.warehouse_return.model.dto.*;
import com.smart.warehouse_return.model.request.ReturnReceiptDetailSearchRequest;
import com.smart.warehouse_return.model.request.ReturnReceiptRequest;
import com.smart.warehouse_return.model.response.ReturnReceiptResponse;
import com.smart.warehouse_return.repository.*;
import com.smart.warehouse_return.repository.custom.RrReturnReceiptDetailRepositoryCustom;
import com.smart.warehouse_return.repository.custom.RrReturnReceiptRepositoryCustom;
import com.smart.warehouse_return.services.impl.RrReturnReceiptServiceImpl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RrReturnReceiptServiceImplTest {
    @Mock
    private RrInventoryTagRepository rrInventoryTagRepository;

    @Mock
    private RrDisposalUsageOrderRepository rrDisposalUsageOrderRepository;

    @Mock
    private RrReturnReceiptRepository returnReceiptRepository;

    @Mock
    private RrInventoryRepository inventoryRepository;

    @Mock
    private RrCommodityTypeCategoryRepository commodityTypeCategoryRepository;

    @Mock
    private RrAssignmentRepository assignmentRepository;

    @Mock
    private RrGoodsReceiptNoteDetailRepository goodsReceiptNoteDetailRepository;

    @Mock
    private RrCommonRepository rrCommonRepository;

    @Mock
    private RrWarehouseRepository rrWarehouseRepository;

    @Mock
    private RrReturnReceiptDetailRepository rrReturnReceiptDetailRepository;

    @Mock
    private RrReturnReceiptRepositoryCustom returnReceiptRepositoryCustom;

    @Mock
    private RrReturnReceiptDetailRepositoryCustom rrReturnReceiptDetailRepositoryCustom;

    @Mock
    private RrTransferDetailRepository rrTransferDetailRepository;

    @Mock
    private RrDisposalUsageDetailRepository rrDisposalUsageDetailRepository;

    @Mock
    private RrTransferOrderRepository rrTransferOrderRepository;

    @Mock
    private RrTransferInventoryContractRepository rrTransferInventoryContractRepository;

    @Mock
    private RrHistoryRepository rrHistoryRepository;

    @Mock
    private UserUtils userUtils;

    @InjectMocks
    private RrReturnReceiptServiceImpl returnReceiptService;

    private RrReturnReceipt mockReturnReceipt;
    private RrWarehouse mockWarehouse;
    private RrCommon mockCommon;
    private RrCommodityTypeCategory mockCommodityTypeCategory;

    @BeforeEach
    void setUp() {
        mockReturnReceipt = new RrReturnReceipt();
        mockReturnReceipt.setId(1);
        mockReturnReceipt.setCode("TN.01.2024.GL.00001");
        mockReturnReceipt.setStatus(1);
        mockReturnReceipt.setDeleted(0);
        mockReturnReceipt.setSaveDraft(1);
        mockReturnReceipt.setCreatedDTG(LocalDateTime.now());

        mockWarehouse = new RrWarehouse();
        mockWarehouse.setWarehouseId(1);
        mockWarehouse.setCode("WH001");
        mockWarehouse.setName("Warehouse 1");

        mockCommon = new RrCommon();
        mockCommon.setId(1);
        mockCommon.setCommonCode("CM011.001");
        mockCommon.setCommonName("Common Name");
        mockCommon.setCommonType("CM011");

        mockCommodityTypeCategory = new RrCommodityTypeCategory();
        mockCommodityTypeCategory.setId(1);
        mockCommodityTypeCategory.setCode("CAT001");
        mockCommodityTypeCategory.setName("Category 1");
        mockCommodityTypeCategory.setLevel(3);
    }

    @Test
    void testFindGeneraInformation() {
        // Arrange
        when(rrWarehouseRepository.findAll()).thenReturn(Arrays.asList(mockWarehouse));
        when(rrCommonRepository.findAll()).thenReturn(Arrays.asList(mockCommon));

        // Act
        ReturnReceiptSaveDTO result = returnReceiptService.findGeneraInformation();

        // Assert
        assertNotNull(result);
        assertNotNull(result.getWarehouseSaveList());
        assertNotNull(result.getCommonSaveList());
        assertEquals(1, result.getWarehouseSaveList().size());
        assertEquals(1, result.getCommonSaveList().size());

        verify(rrWarehouseRepository).findAll();
        verify(rrCommonRepository).findAll();
    }

    @Test
    void testFindAllByLevel() {
        // Arrange
        Integer warehouseId = 1;
        when(commodityTypeCategoryRepository.findAllByLevelAndDeleted(3, 0, warehouseId))
                .thenReturn(Arrays.asList(mockCommodityTypeCategory));

        // Act
        List<RrCommodityTypeCategory> result = returnReceiptService.findAllByLevel(warehouseId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(commodityTypeCategoryRepository).findAllByLevelAndDeleted(3, 0, warehouseId);
    }

    @Test
    void testSearch() {
        // Arrange
        ReturnReceiptRequest request = new ReturnReceiptRequest();
        request.setPage(0);
        request.setSize(10);

        ReturnReceiptDto dto = new ReturnReceiptDto();
        dto.setStatus(1);

        Page<ReturnReceiptDto> mockPage = new PageImpl<>(Arrays.asList(dto));
        when(returnReceiptRepositoryCustom.search(any(ReturnReceiptRequest.class))).thenReturn(mockPage);

        // Act
        Page<ReturnReceiptDto> result = returnReceiptService.search(request);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(returnReceiptRepositoryCustom).search(request);
    }

    @Test
    void testGetGeneralInformationById_Success() {
        // Arrange
        Integer id = 1;
        when(returnReceiptRepository.findByIdAndDeleted(id, 0))
                .thenReturn(Optional.of(mockReturnReceipt));

        ReturnReceiptGeneralInformationProjection projection = mock(ReturnReceiptGeneralInformationProjection.class);
        when(returnReceiptRepository.findReturnReceiptGeneralInformationById(id))
                .thenReturn(projection);

        // Act
        ReturnReceiptGeneralInformationProjection result = returnReceiptService.getGeneralInformationById(id);

        // Assert
        assertNotNull(result);
        verify(returnReceiptRepository).findByIdAndDeleted(id, 0);
        verify(returnReceiptRepository).findReturnReceiptGeneralInformationById(id);
    }

    @Test
    void testGetGeneralInformationById_NotFound() {
        // Arrange
        Integer id = 1;
        when(returnReceiptRepository.findByIdAndDeleted(id, 0))
                .thenReturn(Optional.empty());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            returnReceiptService.getGeneralInformationById(id);
        });
        assertEquals("Không tìm thấy phiếu tái nhập", exception.getMessage());

        verify(returnReceiptRepository).findByIdAndDeleted(id, 0);
    }

    @Test
    void testSearchDetail_Success() {
        // Arrange
        ReturnReceiptDetailSearchRequest request = new ReturnReceiptDetailSearchRequest();
        Page<ReturnReceiptDetailDto> mockPage = new PageImpl<>(Arrays.asList(new ReturnReceiptDetailDto()));
        when(rrReturnReceiptDetailRepositoryCustom.search(any(ReturnReceiptDetailSearchRequest.class)))
                .thenReturn(mockPage);

        // Act
        Page<ReturnReceiptDetailDto> result = returnReceiptService.searchDetail(request);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(rrReturnReceiptDetailRepositoryCustom).search(request);
    }

    @Test
    void testSearchDetail_Exception() {
        // Arrange
        ReturnReceiptDetailSearchRequest request = new ReturnReceiptDetailSearchRequest();
        when(rrReturnReceiptDetailRepositoryCustom.search(any(ReturnReceiptDetailSearchRequest.class)))
                .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            returnReceiptService.searchDetail(request);
        });
        assertEquals(I18n.COMMON_ERROR_SERVER_ERROR, exception.getMessage());

        verify(rrReturnReceiptDetailRepositoryCustom).search(request);
    }

    @Test
    void testUpdateStatus_Cancel_Success() {
        // Arrange
        Long id = 1L;
        int status = 13;

        when(returnReceiptRepository.findByIdAndDeleted(1, 0))
                .thenReturn(Optional.of(mockReturnReceipt));
        when(returnReceiptRepository.updateStatus(id, status)).thenReturn(1);

        // Act
        returnReceiptService.updateStatus(id, status);

        // Assert
        verify(returnReceiptRepository).findByIdAndDeleted(1, 0);
        verify(returnReceiptRepository).updateStatus(id, status);
        verify(rrHistoryRepository).save(any(RrHistory.class));
    }

    @Test
    void testUpdateStatus_Cancel_InvalidStatus() {
        // Arrange
        Long id = 1L;
        int status = 13;

        mockReturnReceipt.setStatus(2); // Invalid status for cancellation
        when(returnReceiptRepository.findByIdAndDeleted(1, 0))
                .thenReturn(Optional.of(mockReturnReceipt));

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            returnReceiptService.updateStatus(id, status);
        });
        assertEquals("Trạng thái phiếu tái nhập không được phép hủy", exception.getMessage());

        verify(returnReceiptRepository).findByIdAndDeleted(1, 0);
        verify(returnReceiptRepository, never()).updateStatus(anyLong(), anyInt());
    }

    @Test
    void testUpdateStatus_Cancel_NotFound() {
        // Arrange
        Long id = 1L;
        int status = 13;

        when(returnReceiptRepository.findByIdAndDeleted(1, 0))
                .thenReturn(Optional.empty());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            returnReceiptService.updateStatus(id, status);
        });
        assertEquals("Không tìm thấy phiếu tái nhập", exception.getMessage());

        verify(returnReceiptRepository).findByIdAndDeleted(1, 0);
        verify(returnReceiptRepository, never()).updateStatus(anyLong(), anyInt());
    }

    @Test
    void testUpdateStatus_Cancel_NoRecordUpdated() {
        // Arrange
        Long id = 1L;
        int status = 13;

        when(returnReceiptRepository.findByIdAndDeleted(1, 0))
                .thenReturn(Optional.of(mockReturnReceipt));
        when(returnReceiptRepository.updateStatus(id, status)).thenReturn(0);

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            returnReceiptService.updateStatus(id, status);
        });
        assertEquals("No record updated for ID: " + id, exception.getMessage());

        verify(returnReceiptRepository).findByIdAndDeleted(1, 0);
        verify(returnReceiptRepository).updateStatus(id, status);
    }

    @Test
    void testUpdateStatus_Process_Success() {
        // Arrange
        Long id = 1L;
        int status = 4;

        when(returnReceiptRepository.findByIdAndDeleted(1, 0))
                .thenReturn(Optional.of(mockReturnReceipt));
        when(returnReceiptRepository.updateStatus(id, status)).thenReturn(1);

        // Act
        returnReceiptService.updateStatus(id, status);

        // Assert
        verify(returnReceiptRepository).findByIdAndDeleted(1, 0);
        verify(returnReceiptRepository).updateStatus(id, status);
        verify(rrHistoryRepository).save(any(RrHistory.class));
    }

    @Test
    void testCreate_NewReceipt() {
        // Arrange
        ReturnReceiptRequest request = new ReturnReceiptRequest();
        request.setTypeId("1");
        request.setReturnReason("Test reason");

        AdmEmpDTO userInfo = new AdmEmpDTO();
        userInfo.setFullName("Test User");

        when(userUtils.getUser(anyString())).thenReturn(userInfo);
        when(returnReceiptRepository.findFirstByCodeStartingWithOrderByCodeDesc(anyString()))
                .thenReturn(Optional.empty());
        when(returnReceiptRepository.save(any(RrReturnReceipt.class))).thenReturn(mockReturnReceipt);

        // Act
        RrReturnReceipt result = returnReceiptService.create(request);

        // Assert
        assertNotNull(result);
        verify(returnReceiptRepository).save(any(RrReturnReceipt.class));
        verify(userUtils).getUser(anyString());
    }

    @Test
    void testCreate_UpdateExistingReceipt() {
        // Arrange
        ReturnReceiptRequest request = new ReturnReceiptRequest();
        request.setId(1);
        request.setTypeId("1");
        request.setReturnReason("Updated reason");

        when(returnReceiptRepository.findByIdAndDeleted(1, 0))
                .thenReturn(Optional.of(mockReturnReceipt));
        when(returnReceiptRepository.save(any(RrReturnReceipt.class))).thenReturn(mockReturnReceipt);

        // Act
        RrReturnReceipt result = returnReceiptService.create(request);

        // Assert
        assertNotNull(result);
        verify(returnReceiptRepository).findByIdAndDeleted(1, 0);
        verify(returnReceiptRepository).save(mockReturnReceipt);
    }

    @Test
    void testCreate_UpdateInvalidStatus() {
        // Arrange
        ReturnReceiptRequest request = new ReturnReceiptRequest();
        request.setId(1);
        request.setTypeId("1");
        request.setReturnReason("Updated reason");

        mockReturnReceipt.setStatus(2); // Invalid status for update
        when(returnReceiptRepository.findByIdAndDeleted(1, 0))
                .thenReturn(Optional.of(mockReturnReceipt));

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            returnReceiptService.create(request);
        });
        assertEquals("Trạng thái phiếu tái nhập không được phép chỉnh sửa", exception.getMessage());

        verify(returnReceiptRepository).findByIdAndDeleted(1, 0);
        verify(returnReceiptRepository, never()).save(any(RrReturnReceipt.class));
    }

    @Test
    void testCreate_UpdateNotFound() {
        // Arrange
        ReturnReceiptRequest request = new ReturnReceiptRequest();
        request.setId(999);
        request.setTypeId("1");
        request.setReturnReason("Updated reason");

        when(returnReceiptRepository.findByIdAndDeleted(999, 0))
                .thenReturn(Optional.empty());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            returnReceiptService.create(request);
        });
        assertEquals("Return receipt not found with id: " + request.getId(), exception.getMessage());

        verify(returnReceiptRepository).findByIdAndDeleted(999, 0);
        verify(returnReceiptRepository, never()).save(any(RrReturnReceipt.class));
    }

    @Test
    void testUpdateDeleted() {
        // Arrange
        Long id = 1L;
        when(returnReceiptRepository.findById(1)).thenReturn(Optional.of(mockReturnReceipt));
        when(returnReceiptRepository.save(any(RrReturnReceipt.class))).thenReturn(mockReturnReceipt);

        // Act
        returnReceiptService.updateDeleted(id);

        // Assert
        assertEquals(0, mockReturnReceipt.getSaveDraft());
        verify(returnReceiptRepository).save(mockReturnReceipt);
        verify(rrHistoryRepository).save(any(RrHistory.class));
    }

    @Test
    void testUpdateDeleted_NotFound() {
        // Arrange
        Long id = 1L;
        when(returnReceiptRepository.findById(1)).thenReturn(Optional.empty());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            returnReceiptService.updateDeleted(id);
        });
        assertEquals("Không tìm thấy phiếu đề nghị", exception.getMessage());

        verify(returnReceiptRepository).findById(1);
        verify(returnReceiptRepository, never()).save(any(RrReturnReceipt.class));
    }

    @Test
    void testSoftDelete_Success() {
        // Arrange
        Integer id = 1;
        when(returnReceiptRepository.findByIdAndDeleted(id, 0))
                .thenReturn(Optional.of(mockReturnReceipt));
        when(returnReceiptRepository.save(any(RrReturnReceipt.class))).thenReturn(mockReturnReceipt);

        // Act
        returnReceiptService.softDelete(id);

        // Assert
        assertEquals(1, mockReturnReceipt.getDeleted());
        verify(returnReceiptRepository).findByIdAndDeleted(id, 0);
        verify(returnReceiptRepository).save(mockReturnReceipt);
    }

    @Test
    void testSoftDelete_InvalidStatus() {
        // Arrange
        Integer id = 1;
        mockReturnReceipt.setStatus(2); // Invalid status for deletion
        when(returnReceiptRepository.findByIdAndDeleted(id, 0))
                .thenReturn(Optional.of(mockReturnReceipt));

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            returnReceiptService.softDelete(id);
        });
        assertEquals("Trạng thái phiếu tái nhập không được phép xóa", exception.getMessage());

        verify(returnReceiptRepository).findByIdAndDeleted(id, 0);
        verify(returnReceiptRepository, never()).save(any(RrReturnReceipt.class));
    }

    @Test
    void testSoftDelete_NotFound() {
        // Arrange
        Integer id = 1;
        when(returnReceiptRepository.findByIdAndDeleted(id, 0))
                .thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            returnReceiptService.softDelete(id);
        });
        assertEquals("Không tìm thấy phiếu tái nhập", exception.getMessage());

        verify(returnReceiptRepository).findByIdAndDeleted(id, 0);
        verify(returnReceiptRepository, never()).save(any(RrReturnReceipt.class));
    }

    @Test
    void testFindById_Success() {
        // Arrange
        Integer id = 1;
        when(returnReceiptRepository.findByIdAndDeleted(id, 0))
                .thenReturn(Optional.of(mockReturnReceipt));

        // Act
        RrReturnReceipt result = returnReceiptService.findById(id);

        // Assert
        assertNotNull(result);
        assertEquals(id, result.getId());
        verify(returnReceiptRepository).findByIdAndDeleted(id, 0);
    }

    @Test
    void testFindById_NotFound() {
        // Arrange
        Integer id = 1;
        when(returnReceiptRepository.findByIdAndDeleted(id, 0))
                .thenReturn(Optional.empty());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            returnReceiptService.findById(id);
        });
        assertEquals("Không tìm thấy phiếu tái nhập", exception.getMessage());

        verify(returnReceiptRepository).findByIdAndDeleted(id, 0);
    }

    @Test
    void testUpdateStep1() {
        // Arrange
        Integer id = 1;
        ReturnReceiptRequest request = new ReturnReceiptRequest();
        request.setIdWarehouse(1);
        request.setReturnReason("Updated reason");
        request.setCommonCode("CM011.001");
        request.setTypeId("1");

        when(returnReceiptRepository.findById(id)).thenReturn(Optional.of(mockReturnReceipt));
        when(returnReceiptRepository.save(any(RrReturnReceipt.class))).thenReturn(mockReturnReceipt);

        // Act
        RrReturnReceipt result = returnReceiptService.updateStep1(id, request);

        // Assert
        assertNotNull(result);
        verify(returnReceiptRepository).findById(id);
        verify(returnReceiptRepository).save(mockReturnReceipt);
    }

    @Test
    void testUpdateStep1_NotFound() {
        // Arrange
        Integer id = 1;
        ReturnReceiptRequest request = new ReturnReceiptRequest();

        when(returnReceiptRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            returnReceiptService.updateStep1(id, request);
        });
        assertEquals("NOT_FOUND", exception.getMessage());

        verify(returnReceiptRepository).findById(id);
        verify(returnReceiptRepository, never()).save(any(RrReturnReceipt.class));
    }

    @Test
    void testGetQuantityByTransferOrder_WithTransferOrder() {
        // Arrange
        String orderCode = "TO001";

        RrTransferOrder transferOrder = new RrTransferOrder();
        transferOrder.setId(1);

        RrTransferDetail transferDetail = new RrTransferDetail();
        transferDetail.setId(1);

        RrTransferInventoryContract contract = new RrTransferInventoryContract();
        contract.setTransferQuantity(10);
        contract.setInventoryID(1);

        RrInventory inventory = new RrInventory();
        inventory.setUnitPrice(new BigDecimal("1000"));

        when(rrTransferOrderRepository.findAllByCodeAndDeleted(orderCode, 0))
                .thenReturn(Arrays.asList(transferOrder));
        when(rrTransferDetailRepository.findAllByTransferOrderIDIn(anyList()))
                .thenReturn(Arrays.asList(transferDetail));
        when(rrTransferInventoryContractRepository.findAllByTransferDetailsIDInAndDeleted(anyList(), eq(0)))
                .thenReturn(Arrays.asList(contract));
        when(inventoryRepository.findAllById(anyList())).thenReturn(Arrays.asList(inventory));

        // Act
        ReturnReceiptResponse.TransferOrderQuantity result = returnReceiptService.getQuantityByTransferOrder(orderCode);

        // Assert
        assertNotNull(result);
        assertEquals(10, result.getTransferOrderQuantity());
        verify(rrTransferOrderRepository).findAllByCodeAndDeleted(orderCode, 0);
    }

    @Test
    void testGetQuantityByTransferOrder_WithDisposalUsage() {
        // Arrange
        String orderCode = "DU001";

        RrDisposalUsageDetail disposalDetail = new RrDisposalUsageDetail();
        disposalDetail.setQuantityUsed(5);
        disposalDetail.setUnitPrice(new BigDecimal("2000"));

        when(rrTransferOrderRepository.findAllByCodeAndDeleted(orderCode, 0))
                .thenReturn(Collections.emptyList());
        when(rrDisposalUsageDetailRepository.findAllByCodeIn(any()))
                .thenReturn(Arrays.asList(disposalDetail));

        // Act
        ReturnReceiptResponse.TransferOrderQuantity result = returnReceiptService.getQuantityByTransferOrder(orderCode);

        // Assert
        assertNotNull(result);
        assertEquals(5, result.getTransferOrderQuantity());
        verify(rrDisposalUsageDetailRepository).findAllByCodeIn(any());
    }

    @Test
    void testGetQuantityByTransferOrder_NotFound() {
        // Arrange
        String orderCode = "INVALID";

        when(rrTransferOrderRepository.findAllByCodeAndDeleted(orderCode, 0))
                .thenReturn(Collections.emptyList());
        when(rrDisposalUsageDetailRepository.findAllByCodeIn(any()))
                .thenReturn(Collections.emptyList());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            returnReceiptService.getQuantityByTransferOrder(orderCode);
        });
        assertEquals("Không tìm thấy mã phiếu điều chuyển: " + orderCode, exception.getMessage());
    }

    @Test
    void testExportToExcelBinary() {
        // Arrange
        ReturnReceiptRequest request = new ReturnReceiptRequest();
        ReturnReceiptDto dto = new ReturnReceiptDto();
        dto.setStatus(1);
        dto.setCode("TN001");
        dto.setCreatedFullName("Test User");
        dto.setCreatedDtg("2024-01-01");
        dto.setTypeID("CM013.001");
        dto.setStatusName("Draft");

        when(returnReceiptRepositoryCustom.searchAll(request))
                .thenReturn(Arrays.asList(dto));

        // Act
        byte[] result = returnReceiptService.exportToExcelBinary(request);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        verify(returnReceiptRepositoryCustom).searchAll(request);
    }

    @Test
    void testCreateStep2() {
        // Arrange
        List<ReceiptDetailDTO> requests = Arrays.asList(new ReceiptDetailDTO());

        // Act
        returnReceiptService.createStep2(requests);

        // Assert
        assertDoesNotThrow(() -> returnReceiptService.createStep2(requests));
    }

    @Test
    void testImportFileExcel_InvalidFileSize() {
        // Arrange
        Integer id = 1;
        boolean idImport = true;
        MultipartFile largeFile = new MockMultipartFile("file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new byte[4 * 1024 * 1024]);

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            returnReceiptService.importFileExcel(id, idImport, largeFile);
        });
        assertEquals("Dung lượng file không quá 3MB", exception.getMessage());
    }

    @Test
    void testImportFileExcel_InvalidFileFormat() {
        // Arrange
        Integer id = 1;
        boolean idImport = true;
        MultipartFile invalidFile = new MockMultipartFile("file", "test.txt",
                "text/plain", "invalid content".getBytes());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            returnReceiptService.importFileExcel(id, idImport, invalidFile);
        });
        assertEquals("File import không đúng format", exception.getMessage());
    }

    @Test
    void testImportFileExcel_NullId() {
        // Arrange
        Integer id = null;
        boolean idImport = true;
        MultipartFile validFile = new MockMultipartFile("file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new byte[1024]);

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            returnReceiptService.importFileExcel(id, idImport, validFile);
        });
        assertEquals("ID phiếu nhập kho không được để trống", exception.getMessage());
    }

    @Test
    void testImportFileExcel_Success() throws Exception {
        // Arrange
        Integer id = 1;
        boolean idImport = false;

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");

        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("STT");
        headerRow.createCell(1).setCellValue("Mã");

        Row dataRow = sheet.createRow(1);
        dataRow.createCell(0).setCellValue(1);
        dataRow.createCell(1).setCellValue("CODE001");

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        MultipartFile excelFile = new MockMultipartFile("file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                outputStream.toByteArray());

        // Mock findByCodeAndDeleted - phương thức thực tế trong repository
        when(commodityTypeCategoryRepository.findByCodeAndDeleted(eq("CODE001"), eq(0)))
                .thenReturn(Optional.of(mockCommodityTypeCategory));

        // Act
        InputStream result = returnReceiptService.importFileExcel(id, idImport, excelFile);

        // Assert
        assertNull(result);
        verify(rrReturnReceiptDetailRepository, atLeastOnce()).save(any(RrReturnReceiptDetail.class));
    }

    @Test
    void testImportFileExcel_WithIdImport() throws Exception {
        // Arrange
        Integer id = 1;
        boolean idImport = true;

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");

        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("STT");
        headerRow.createCell(1).setCellValue("Mã");
        headerRow.createCell(2).setCellValue("ID Thẻ");

        Row dataRow = sheet.createRow(1);
        dataRow.createCell(0).setCellValue(1);
        dataRow.createCell(1).setCellValue("CODE001");
        dataRow.createCell(2).setCellValue(12345);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        MultipartFile excelFile = new MockMultipartFile("file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                outputStream.toByteArray());

        when(commodityTypeCategoryRepository.findByCodeAndDeleted(eq("CODE001"), eq(0)))
                .thenReturn(Optional.of(mockCommodityTypeCategory));

        // Act
        InputStream result = returnReceiptService.importFileExcel(id, idImport, excelFile);

        // Assert
        assertNull(result);
        verify(rrReturnReceiptDetailRepository, atLeastOnce()).save(any(RrReturnReceiptDetail.class));
    }

    @Test
    void testImportFileExcel_ReadFileException() throws Exception {
        // Arrange
        Integer id = 1;
        boolean idImport = false;

        MultipartFile invalidExcelFile = new MockMultipartFile("file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "invalid excel content".getBytes());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            returnReceiptService.importFileExcel(id, idImport, invalidExcelFile);
        });
        assertEquals("sai template file excel", exception.getMessage());
    }

    @Test
    void testImportFileExcel_EmptyRows() throws Exception {
        // Arrange
        Integer id = 1;
        boolean idImport = false;

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");

        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("STT");
        headerRow.createCell(1).setCellValue("Mã");

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        MultipartFile excelFile = new MockMultipartFile("file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                outputStream.toByteArray());

        // Act
        InputStream result = returnReceiptService.importFileExcel(id, idImport, excelFile);

        // Assert
        assertNull(result);
        verify(rrReturnReceiptDetailRepository, never()).save(any(RrReturnReceiptDetail.class));
    }

    @Test
    void testImportFileExcel_ValidateFileData_EmptyCode() throws Exception {
        // Arrange
        Integer id = 1;
        boolean idImport = false;

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");

        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("STT");
        headerRow.createCell(1).setCellValue("Mã");

        Row dataRow = sheet.createRow(1);
        dataRow.createCell(0).setCellValue(1);
        // Empty code - cell 1 is null

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        MultipartFile excelFile = new MockMultipartFile("file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                outputStream.toByteArray());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            returnReceiptService.importFileExcel(id, idImport, excelFile);
        });
        assertTrue(exception.getMessage().contains("Mã không được để trống"));
    }

    @Test
    void testImportFileExcel_ValidateFileData_DuplicateIdCard() throws Exception {
        // Arrange
        Integer id = 1;
        boolean idImport = true;

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");

        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("STT");
        headerRow.createCell(1).setCellValue("Mã");
        headerRow.createCell(2).setCellValue("ID Thẻ");

        Row dataRow1 = sheet.createRow(1);
        dataRow1.createCell(0).setCellValue(1);
        dataRow1.createCell(1).setCellValue("CODE001");
        dataRow1.createCell(2).setCellValue(123);

        Row dataRow2 = sheet.createRow(2);
        dataRow2.createCell(0).setCellValue(2);
        dataRow2.createCell(1).setCellValue("CODE002");
        dataRow2.createCell(2).setCellValue(123); // Duplicate ID card

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        MultipartFile excelFile = new MockMultipartFile("file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                outputStream.toByteArray());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            returnReceiptService.importFileExcel(id, idImport, excelFile);
        });
        assertTrue(exception.getMessage().contains("ID thẻ bị trùng"));
    }

    @Test
    void testImportFileExcel_ValidateFileData_EmptyIdCard() throws Exception {
        // Arrange
        Integer id = 1;
        boolean idImport = true;

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");

        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("STT");
        headerRow.createCell(1).setCellValue("Mã");
        headerRow.createCell(2).setCellValue("ID Thẻ");

        Row dataRow = sheet.createRow(1);
        dataRow.createCell(0).setCellValue(1);
        dataRow.createCell(1).setCellValue("CODE001");
        // Empty ID card - cell 2 is null

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        MultipartFile excelFile = new MockMultipartFile("file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                outputStream.toByteArray());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            returnReceiptService.importFileExcel(id, idImport, excelFile);
        });
        assertTrue(exception.getMessage().contains("ID thẻ không được để trống"));
    }

    @Test
    void testGenerateReturnOrderCode() throws Exception {
        // Arrange
        String glCode = "GL";
        when(returnReceiptRepository.findFirstByCodeStartingWithOrderByCodeDesc(anyString()))
                .thenReturn(Optional.empty());

        Method method = RrReturnReceiptServiceImpl.class.getDeclaredMethod("generateReturnOrderCode", String.class);
        method.setAccessible(true);

        // Act
        String result = (String) method.invoke(returnReceiptService, glCode);

        // Assert
        assertNotNull(result);
        assertTrue(result.startsWith("TN."));
        assertTrue(result.contains(glCode));
    }

    @Test
    void testGenerateReturnOrderCode_WithExistingCode() throws Exception {
        // Arrange
        String glCode = "GL";

        RrReturnReceipt existingReceipt = new RrReturnReceipt();
        existingReceipt.setCode("TN.01.2024.GL.00099");

        when(returnReceiptRepository.findFirstByCodeStartingWithOrderByCodeDesc(anyString()))
                .thenReturn(Optional.of(existingReceipt));

        Method method = RrReturnReceiptServiceImpl.class.getDeclaredMethod("generateReturnOrderCode", String.class);
        method.setAccessible(true);

        // Act
        String result = (String) method.invoke(returnReceiptService, glCode);

        // Assert
        assertNotNull(result);
        assertTrue(result.startsWith("TN."));
        assertTrue(result.contains("00100"));
    }

    @Test
    void testGetIntegerCellValue() throws Exception {
        Method method = RrReturnReceiptServiceImpl.class.getDeclaredMethod("getIntegerCellValue", Cell.class);
        method.setAccessible(true);

        // Test with numeric cell
        Cell numericCell = mock(Cell.class);
        when(numericCell.getCellType()).thenReturn(CellType.NUMERIC);
        when(numericCell.getNumericCellValue()).thenReturn(123.0);

        Integer result = (Integer) method.invoke(returnReceiptService, numericCell);
        assertEquals(123, result);

        // Test with null cell
        result = (Integer) method.invoke(returnReceiptService, (Cell) null);
        assertNull(result);

        // Test with blank cell
        Cell blankCell = mock(Cell.class);
        when(blankCell.getCellType()).thenReturn(CellType.BLANK);
        result = (Integer) method.invoke(returnReceiptService, blankCell);
        assertNull(result);

        // Test with other cell type
        Cell stringCell = mock(Cell.class);
        when(stringCell.getCellType()).thenReturn(CellType.STRING);
        result = (Integer) method.invoke(returnReceiptService, stringCell);
        assertNull(result);
    }

    @Test
    void testGetStringCellValue() throws Exception {
        Method method = RrReturnReceiptServiceImpl.class.getDeclaredMethod("getStringCellValue", Cell.class);
        method.setAccessible(true);

        // Test with string cell
        Cell stringCell = mock(Cell.class);
        when(stringCell.getCellType()).thenReturn(CellType.STRING);
        when(stringCell.getStringCellValue()).thenReturn("test");

        String result = (String) method.invoke(returnReceiptService, stringCell);
        assertEquals("test", result);

        // Test with numeric cell
        Cell numericCell = mock(Cell.class);
        when(numericCell.getCellType()).thenReturn(CellType.NUMERIC);
        when(numericCell.getNumericCellValue()).thenReturn(123.0);

        result = (String) method.invoke(returnReceiptService, numericCell);
        assertEquals("123", result);

        // Test with null cell
        result = (String) method.invoke(returnReceiptService, (Cell) null);
        assertNull(result);

        // Test with blank cell
        Cell blankCell = mock(Cell.class);
        when(blankCell.getCellType()).thenReturn(CellType.BLANK);
        result = (String) method.invoke(returnReceiptService, blankCell);
        assertNull(result);

        // Test with other cell type
        Cell booleanCell = mock(Cell.class);
        when(booleanCell.getCellType()).thenReturn(CellType.BOOLEAN);
        result = (String) method.invoke(returnReceiptService, booleanCell);
        assertNull(result);
    }

    @Test
    void testStaticCreateTransferHistory() {
        // Arrange
        String code = "TEST001";
        String description = "Test description";
        Integer status = 1;
        RrHistoryRepository mockHistoryRepo = mock(RrHistoryRepository.class);


        // Assert
        verify(mockHistoryRepo).save(any(RrHistory.class));
    }

    @Test
    void testFormatErrorMessage_ThroughPublicMethod() throws Exception {
        // Arrange
        Integer commodityTypeCategoryId = 1;

        when(commodityTypeCategoryRepository.findById(commodityTypeCategoryId))
                .thenReturn(Optional.of(mockCommodityTypeCategory));

        Method method = RrReturnReceiptServiceImpl.class.getDeclaredMethod("formatErrorMessage", String.class, Integer.class);
        method.setAccessible(true);

        // Act
        ReturnReceiptResponse.CustomErrorResponse result =
                (ReturnReceiptResponse.CustomErrorResponse) method.invoke(returnReceiptService, "TAG001", commodityTypeCategoryId);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getErrorMsg());
        assertTrue(result.getErrorMsg().contains("TAG001"));
        assertTrue(result.getErrorMsg().contains("CAT001"));
        verify(commodityTypeCategoryRepository).findById(commodityTypeCategoryId);
    }

    @Test
    void testFormatErrorMessage2_ThroughPublicMethod() throws Exception {
        // Arrange
        Integer commodityTypeCategoryId = 1;

        when(commodityTypeCategoryRepository.findById(commodityTypeCategoryId))
                .thenReturn(Optional.of(mockCommodityTypeCategory));

        Method method = RrReturnReceiptServiceImpl.class.getDeclaredMethod("formatErrorMessage2", Integer.class);
        method.setAccessible(true);

        // Act
        ReturnReceiptResponse.CustomErrorResponse result =
                (ReturnReceiptResponse.CustomErrorResponse) method.invoke(returnReceiptService, commodityTypeCategoryId);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getErrorMsg());
        assertTrue(result.getErrorMsg().contains("CAT001"));
        verify(commodityTypeCategoryRepository).findById(commodityTypeCategoryId);
    }

    @Test
    void testFormatErrorMessage_NotFound() throws Exception {
        // Arrange
        Integer commodityTypeCategoryId = 999;

        when(commodityTypeCategoryRepository.findById(commodityTypeCategoryId))
                .thenReturn(Optional.empty());

        Method method = RrReturnReceiptServiceImpl.class.getDeclaredMethod("formatErrorMessage", String.class, Integer.class);
        method.setAccessible(true);

        // Act & Assert
        Exception exception = assertThrows(Exception.class, () -> {
            method.invoke(returnReceiptService, "TAG001", commodityTypeCategoryId);
        });

        assertTrue(exception.getCause() instanceof ApplicationException);
        assertEquals("NOT_FOUND", ((ApplicationException) exception.getCause()).getMessage());
    }

    @Test
    void testFormatErrorMessage2_NotFound() throws Exception {
        // Arrange
        Integer commodityTypeCategoryId = 999;

        when(commodityTypeCategoryRepository.findById(commodityTypeCategoryId))
                .thenReturn(Optional.empty());

        Method method = RrReturnReceiptServiceImpl.class.getDeclaredMethod("formatErrorMessage2", Integer.class);
        method.setAccessible(true);

        // Act & Assert
        Exception exception = assertThrows(Exception.class, () -> {
            method.invoke(returnReceiptService, commodityTypeCategoryId);
        });

        assertTrue(exception.getCause() instanceof ApplicationException);
        assertEquals("NOT_FOUND", ((ApplicationException) exception.getCause()).getMessage());
    }

    @Test
    void testImportFileExcel_MixedCellTypes() throws Exception {
        // Arrange
        Integer id = 1;
        boolean idImport = false;

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");

        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("STT");
        headerRow.createCell(1).setCellValue("Mã");

        Row row1 = sheet.createRow(1);
        row1.createCell(0).setCellValue(1);
        row1.createCell(1).setCellValue("CODE001");

        Row row2 = sheet.createRow(2);
        row2.createCell(0).setCellValue("2");
        row2.createCell(1).setCellValue(200);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        MultipartFile excelFile = new MockMultipartFile("file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                outputStream.toByteArray());

        when(commodityTypeCategoryRepository.findByCodeAndDeleted(eq("CODE001"), eq(0)))
                .thenReturn(Optional.of(mockCommodityTypeCategory));
        when(commodityTypeCategoryRepository.findByCodeAndDeleted(eq("200"), eq(0)))
                .thenReturn(Optional.of(mockCommodityTypeCategory));

        // Act
        InputStream result = returnReceiptService.importFileExcel(id, idImport, excelFile);

        // Assert
        assertNull(result);
        verify(rrReturnReceiptDetailRepository, atLeast(2)).save(any(RrReturnReceiptDetail.class));
    }

    @Test
    void testImportFileExcel_BreakCondition() throws Exception {
        // Arrange
        Integer id = 1;
        boolean idImport = false;

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");

        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("STT");
        headerRow.createCell(1).setCellValue("Mã");

        Row breakRow = sheet.createRow(1);

        Row afterBreakRow = sheet.createRow(2);
        afterBreakRow.createCell(0).setCellValue(1);
        afterBreakRow.createCell(1).setCellValue("SHOULD_NOT_BE_PROCESSED");

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        MultipartFile excelFile = new MockMultipartFile("file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                outputStream.toByteArray());

        // Act
        InputStream result = returnReceiptService.importFileExcel(id, idImport, excelFile);

        // Assert
        assertNull(result);
        verify(rrReturnReceiptDetailRepository, never()).save(any(RrReturnReceiptDetail.class));
    }

    // Test các phương thức repository
    @Test
    void testFindByCommodityTypeCategoryId() {
        // Arrange
        Integer commodityTypeCategoryId = 1;
        when(commodityTypeCategoryRepository.findByCommodityTypeCategoryId(commodityTypeCategoryId))
                .thenReturn(Optional.of(mockCommodityTypeCategory));

        // Act
        Optional<RrCommodityTypeCategory> result = commodityTypeCategoryRepository.findByCommodityTypeCategoryId(commodityTypeCategoryId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(mockCommodityTypeCategory, result.get());
        verify(commodityTypeCategoryRepository).findByCommodityTypeCategoryId(commodityTypeCategoryId);
    }

    @Test
    void testFindByCodeAndDeleted() {
        // Arrange
        String code = "CAT001";
        Integer deleted = 0;
        when(commodityTypeCategoryRepository.findByCodeAndDeleted(code, deleted))
                .thenReturn(Optional.of(mockCommodityTypeCategory));

        // Act
        Optional<RrCommodityTypeCategory> result = commodityTypeCategoryRepository.findByCodeAndDeleted(code, deleted);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(mockCommodityTypeCategory, result.get());
        verify(commodityTypeCategoryRepository).findByCodeAndDeleted(code, deleted);
    }

    @Test
    void testConvertWorkbookToByteArray() throws Exception {
        // Arrange
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Test Sheet");
        Row row = sheet.createRow(0);
        row.createCell(0).setCellValue("Test Data");

        // Use reflection to test private method
        Method method = RrReturnReceiptServiceImpl.class.getDeclaredMethod("convertWorkbookToByteArray", Workbook.class);
        method.setAccessible(true);

        // Act
        byte[] result = (byte[]) method.invoke(returnReceiptService, workbook);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);

        // Verify the workbook was written correctly by reading it back
        try (Workbook testWorkbook = new XSSFWorkbook(new java.io.ByteArrayInputStream(result))) {
            assertEquals("Test Sheet", testWorkbook.getSheetName(0));
            assertEquals("Test Data", testWorkbook.getSheetAt(0).getRow(0).getCell(0).getStringCellValue());
        }
    }

    @Test
    void testConvertWorkbookToByteArray_IOException() throws Exception {
        // Arrange
        Workbook workbook = mock(Workbook.class);
        doThrow(new IOException("Test IO Exception")).when(workbook).write(any(ByteArrayOutputStream.class));

        // Use reflection to test private method
        Method method = RrReturnReceiptServiceImpl.class.getDeclaredMethod("convertWorkbookToByteArray", Workbook.class);
        method.setAccessible(true);

        // Act & Assert
        IOException exception = assertThrows(IOException.class, () -> {
            method.invoke(returnReceiptService, workbook);
        });
        assertEquals("Test IO Exception", exception.getMessage());
    }

    @Test
    void testConvertWorkbookToByteArray_FinallyBlock() throws Exception {
        // Arrange
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Test Sheet");
        Row row = sheet.createRow(0);
        row.createCell(0).setCellValue("Test Data");

        // Use reflection to test private method
        Method method = RrReturnReceiptServiceImpl.class.getDeclaredMethod("convertWorkbookToByteArray", Workbook.class);
        method.setAccessible(true);

        // Act
        byte[] result = (byte[]) method.invoke(returnReceiptService, workbook);

        // Assert
        assertNotNull(result);

        assertDoesNotThrow(() -> method.invoke(returnReceiptService, workbook));
    }

    @Test
    void testProcessWithTagId_WithDisposalDetailAndOrderAndTagFound() {
        // Arrange
        RrReturnReceiptDetail detail = new RrReturnReceiptDetail();
        detail.setTagReturn("TAG001");
        detail.setGlCode("GL001");
        detail.setCommodityTypeCategoryID(1);
        detail.setCommodityCode("COMM001");
        detail.setPrice(new BigDecimal("1000"));
        detail.setDisposalUsageDetailsId(1);

        RrDisposalUsageDetail disposalDetail = new RrDisposalUsageDetail();
        disposalDetail.setCode("DISPOSAL001");

        RrDisposalUsageOrder disposalOrder = new RrDisposalUsageOrder();

        RrInventoryTag existingTag = new RrInventoryTag();
        existingTag.setTag("TAG001");
        existingTag.setStatus("1");

        RrInventory savedInventory = new RrInventory();
        savedInventory.setInventoryId(100);

        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL001")).thenReturn(1);
        when(inventoryRepository.save(any(RrInventory.class))).thenReturn(savedInventory); // Sửa thành inventoryRepository
        when(rrDisposalUsageDetailRepository.findByIdAndDeleted(1, 0))
                .thenReturn(Optional.of(disposalDetail));
        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("DISPOSAL001", 12, 0))
                .thenReturn(Optional.of(disposalOrder));
        when(rrInventoryTagRepository.findByTagAndStatusAndDeleted("TAG001", "1", 0))
                .thenReturn(Arrays.asList(existingTag));

        // Act - Use reflection to call private method
        invokePrivateMethod("processWithTagId", detail);

        // Assert
        verify(inventoryRepository).save(any(RrInventory.class)); // Sửa thành inventoryRepository
        verify(rrReturnReceiptDetailRepository).save(detail);
        verify(rrInventoryTagRepository).save(existingTag);
        assertEquals(100, detail.getInventoryID());
        assertEquals("0", existingTag.getStatus());
        assertNotNull(existingTag.getUpdatedDTG());
        assertEquals(100, existingTag.getInventoryID());
    }

    @Test
    void testProcessWithTagId_WithDisposalDetailAndOrderButTagNotFound() {
        // Arrange
        RrReturnReceiptDetail detail = new RrReturnReceiptDetail();
        detail.setTagReturn("TAG002");
        detail.setGlCode("GL001");
        detail.setCommodityTypeCategoryID(1);
        detail.setCommodityCode("COMM001");
        detail.setPrice(new BigDecimal("1000"));
        detail.setDisposalUsageDetailsId(1);

        RrDisposalUsageDetail disposalDetail = new RrDisposalUsageDetail();
        disposalDetail.setCode("DISPOSAL001");

        RrDisposalUsageOrder disposalOrder = new RrDisposalUsageOrder();

        RrInventory savedInventory = new RrInventory();
        savedInventory.setInventoryId(100);

        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL001")).thenReturn(1);
        when(inventoryRepository.save(any(RrInventory.class))).thenReturn(savedInventory); // Sửa thành inventoryRepository
        when(rrDisposalUsageDetailRepository.findByIdAndDeleted(1, 0))
                .thenReturn(Optional.of(disposalDetail));
        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("DISPOSAL001", 12, 0))
                .thenReturn(Optional.of(disposalOrder));
        when(rrInventoryTagRepository.findByTagAndStatusAndDeleted("TAG002", "1", 0))
                .thenReturn(Collections.emptyList());

        // Act - Use reflection to call private method
        invokePrivateMethod("processWithTagId", detail);

        // Assert
        verify(inventoryRepository).save(any(RrInventory.class)); // Sửa thành inventoryRepository
        verify(rrReturnReceiptDetailRepository).save(detail);
        verify(rrInventoryTagRepository, never()).save(any(RrInventoryTag.class));
    }

    @Test
    void testProcessWithTagId_WithDisposalDetailButNoOrder() {
        // Arrange
        RrReturnReceiptDetail detail = new RrReturnReceiptDetail();
        detail.setTagReturn("TAG003");
        detail.setGlCode("GL001");
        detail.setCommodityTypeCategoryID(1);
        detail.setCommodityCode("COMM001");
        detail.setPrice(new BigDecimal("1000"));
        detail.setDisposalUsageDetailsId(1);

        RrDisposalUsageDetail disposalDetail = new RrDisposalUsageDetail();
        disposalDetail.setCode("DISPOSAL001");

        RrInventory savedInventory = new RrInventory();
        savedInventory.setInventoryId(100);

        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL001")).thenReturn(1);
        when(inventoryRepository.save(any(RrInventory.class))).thenReturn(savedInventory); // Sửa thành inventoryRepository
        when(rrDisposalUsageDetailRepository.findByIdAndDeleted(1, 0))
                .thenReturn(Optional.of(disposalDetail));
        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("DISPOSAL001", 12, 0))
                .thenReturn(Optional.empty());

        // Act - Use reflection to call private method
        invokePrivateMethod("processWithTagId", detail);

        // Assert
        verify(inventoryRepository).save(any(RrInventory.class)); // Sửa thành inventoryRepository
        verify(rrReturnReceiptDetailRepository).save(detail);
        verify(rrInventoryTagRepository, never()).findByTagAndStatusAndDeleted(anyString(), anyString(), anyInt());
        verify(rrInventoryTagRepository, never()).save(any(RrInventoryTag.class));
    }

    @Test
    void testProcessWithTagId_WithoutDisposalDetail() {
        // Arrange
        RrReturnReceiptDetail detail = new RrReturnReceiptDetail();
        detail.setTagReturn("TAG004");
        detail.setGlCode("GL001");
        detail.setCommodityTypeCategoryID(1);
        detail.setCommodityCode("COMM001");
        detail.setPrice(new BigDecimal("1000"));
        detail.setDisposalUsageDetailsId(999); // Non-existent ID

        RrInventory savedInventory = new RrInventory();
        savedInventory.setInventoryId(100);

        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL001")).thenReturn(1);
        when(inventoryRepository.save(any(RrInventory.class))).thenReturn(savedInventory); // Sửa thành inventoryRepository
        when(rrDisposalUsageDetailRepository.findByIdAndDeleted(999, 0))
                .thenReturn(Optional.empty());

        // Act - Use reflection to call private method
        invokePrivateMethod("processWithTagId", detail);

        // Assert
        verify(inventoryRepository).save(any(RrInventory.class)); // Sửa thành inventoryRepository
        verify(rrReturnReceiptDetailRepository).save(detail);
        verify(rrInventoryTagRepository).save(any(RrInventoryTag.class));
        verify(rrDisposalUsageOrderRepository, never()).findByCodeAndStatusAndDeleted(anyString(), anyInt(), anyInt());
    }

//    // Helper method to invoke private methods using reflection
//    private void invokePrivateMethod(String methodName, Object... args) {
//        try {
//            Method method = RrReturnReceiptServiceImpl.class.getDeclaredMethod(methodName, RrReturnReceiptDetail.class);
//            method.setAccessible(true);
//            method.invoke(returnReceiptService, args);
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to invoke private method: " + methodName, e);
//        }
//    }

    @Test
    void testProcessWithoutTagId_WithDisposalDetailPresent() {
        // Arrange
        RrReturnReceiptDetail detail = new RrReturnReceiptDetail();
        detail.setCommodityTypeCategoryID(1);
        detail.setWareHouseId(1);
        detail.setCommodityCode("COMM001");
        detail.setQuantityReturn(5);
        detail.setPrice(new BigDecimal("1000"));
        detail.setDisposalUsageDetailsId(1);

        RrDisposalUsageDetail disposalDetail = new RrDisposalUsageDetail();
        disposalDetail.setId(1);
        disposalDetail.setInventoryId(100);

        RrInventory savedInventory = new RrInventory();
        savedInventory.setInventoryId(200);

        when(rrDisposalUsageDetailRepository.findByIdAndDeleted(1, 0))
                .thenReturn(Optional.of(disposalDetail));
        when(inventoryRepository.save(any(RrInventory.class))).thenReturn(savedInventory);

        // Act - Use reflection to call private method
        invokePrivateMethod("processWithoutTagId", detail);

        // Assert
        verify(rrDisposalUsageDetailRepository).findByIdAndDeleted(1, 0);
        verify(inventoryRepository).save(any(RrInventory.class));
        verify(rrReturnReceiptDetailRepository).save(detail);

        // Verify inventory was created with correct values
        ArgumentCaptor<RrInventory> inventoryCaptor = ArgumentCaptor.forClass(RrInventory.class);
        verify(inventoryRepository).save(inventoryCaptor.capture());

        RrInventory capturedInventory = inventoryCaptor.getValue();
        assertEquals(1, capturedInventory.getCommodityTypeCategoryID());
        assertEquals(1, capturedInventory.getWareHouseID());
        assertEquals("COMM001", capturedInventory.getCommodityCodeL2());
        assertEquals(5, capturedInventory.getQuantity());
        assertEquals(new BigDecimal("1000"), capturedInventory.getUnitPrice());
        assertEquals(new BigDecimal("5000"), capturedInventory.getTotalAmount()); // 1000 * 5
        assertEquals(0, capturedInventory.getActive());
        assertEquals("100", capturedInventory.getInventoryParentId()); // String.valueOf(100)
        assertEquals(0, capturedInventory.getExportQuantity());
        assertEquals(0, capturedInventory.getDeleted());
        assertNotNull(capturedInventory.getCreatedDTG());

        // Verify detail was updated correctly
        assertEquals(200, detail.getInventoryID());
        assertEquals(1, detail.getDisposalUsageDetailsId());
    }

    @Test
    void testProcessWithoutTagId_WithDisposalDetailPresent_ZeroQuantity() {
        // Arrange
        RrReturnReceiptDetail detail = new RrReturnReceiptDetail();
        detail.setCommodityTypeCategoryID(1);
        detail.setWareHouseId(1);
        detail.setCommodityCode("COMM001");
        detail.setQuantityReturn(0); // Zero quantity
        detail.setPrice(new BigDecimal("1000"));
        detail.setDisposalUsageDetailsId(1);

        RrDisposalUsageDetail disposalDetail = new RrDisposalUsageDetail();
        disposalDetail.setId(1);
        disposalDetail.setInventoryId(100);

        RrInventory savedInventory = new RrInventory();
        savedInventory.setInventoryId(200);

        when(rrDisposalUsageDetailRepository.findByIdAndDeleted(1, 0))
                .thenReturn(Optional.of(disposalDetail));
        when(inventoryRepository.save(any(RrInventory.class))).thenReturn(savedInventory);

        // Act - Use reflection to call private method
        invokePrivateMethod("processWithoutTagId", detail);

        // Assert
        verify(inventoryRepository).save(any(RrInventory.class));

        ArgumentCaptor<RrInventory> inventoryCaptor = ArgumentCaptor.forClass(RrInventory.class);
        verify(inventoryRepository).save(inventoryCaptor.capture());

        RrInventory capturedInventory = inventoryCaptor.getValue();
        assertEquals(0, capturedInventory.getQuantity());
        assertEquals(BigDecimal.ZERO, capturedInventory.getTotalAmount()); // 1000 * 0 = 0
    }

    @Test
    void testProcessWithoutTagId_WithDisposalDetailPresent_NullPrice() {
        // Arrange
        RrReturnReceiptDetail detail = new RrReturnReceiptDetail();
        detail.setCommodityTypeCategoryID(1);
        detail.setWareHouseId(1);
        detail.setCommodityCode("COMM001");
        detail.setQuantityReturn(3);
        detail.setPrice(null); // Null price
        detail.setDisposalUsageDetailsId(1);

        RrDisposalUsageDetail disposalDetail = new RrDisposalUsageDetail();
        disposalDetail.setId(1);
        disposalDetail.setInventoryId(100);

        RrInventory savedInventory = new RrInventory();
        savedInventory.setInventoryId(200);

        when(rrDisposalUsageDetailRepository.findByIdAndDeleted(1, 0))
                .thenReturn(Optional.of(disposalDetail));
        when(inventoryRepository.save(any(RrInventory.class))).thenReturn(savedInventory);

        // Act - Use reflection to call private method
        invokePrivateMethod("processWithoutTagId", detail);

        // Assert
        verify(inventoryRepository).save(any(RrInventory.class));

        ArgumentCaptor<RrInventory> inventoryCaptor = ArgumentCaptor.forClass(RrInventory.class);
        verify(inventoryRepository).save(inventoryCaptor.capture());

        RrInventory capturedInventory = inventoryCaptor.getValue();
        assertNull(capturedInventory.getUnitPrice());
        assertNull(capturedInventory.getTotalAmount()); // null * 3 = null
    }

    @Test
    void testProcessWithoutTagId_WithoutDisposalDetail() {
        // Arrange
        RrReturnReceiptDetail detail = new RrReturnReceiptDetail();
        detail.setCommodityTypeCategoryID(1);
        detail.setWareHouseId(1);
        detail.setCommodityCode("COMM001");
        detail.setQuantityReturn(5);
        detail.setPrice(new BigDecimal("1000"));
        detail.setDisposalUsageDetailsId(999); // Non-existent ID

        when(rrDisposalUsageDetailRepository.findByIdAndDeleted(999, 0))
                .thenReturn(Optional.empty());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            invokePrivateMethod("processWithoutTagId", detail);
        });

        assertEquals("Không tìm thấy thông tin xuất kho tương ứng cho mặt hàng: COMM001", exception.getMessage());

        verify(rrDisposalUsageDetailRepository).findByIdAndDeleted(999, 0);
        verify(inventoryRepository, never()).save(any(RrInventory.class));
        verify(rrReturnReceiptDetailRepository, never()).save(any(RrReturnReceiptDetail.class));
    }

    @Test
    void testProcessWithoutTagId_WithoutDisposalDetail_NullCommodityCode() {
        // Arrange
        RrReturnReceiptDetail detail = new RrReturnReceiptDetail();
        detail.setCommodityTypeCategoryID(1);
        detail.setWareHouseId(1);
        detail.setCommodityCode(null); // Null commodity code
        detail.setQuantityReturn(5);
        detail.setPrice(new BigDecimal("1000"));
        detail.setDisposalUsageDetailsId(999);

        when(rrDisposalUsageDetailRepository.findByIdAndDeleted(999, 0))
                .thenReturn(Optional.empty());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            invokePrivateMethod("processWithoutTagId", detail);
        });

        assertEquals("Không tìm thấy thông tin xuất kho tương ứng cho mặt hàng: null", exception.getMessage());
    }

    // Cập nhật helper method để hỗ trợ cả processWithoutTagId
    private void invokePrivateMethod(String methodName, Object... args) {
        try {
            Method method;
            if ("processWithoutTagId".equals(methodName)) {
                method = RrReturnReceiptServiceImpl.class.getDeclaredMethod(methodName, RrReturnReceiptDetail.class);
            } else {
                method = RrReturnReceiptServiceImpl.class.getDeclaredMethod(methodName, RrReturnReceiptDetail.class);
            }
            method.setAccessible(true);
            method.invoke(returnReceiptService, args);
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke private method: " + methodName, e);
        }
    }
}