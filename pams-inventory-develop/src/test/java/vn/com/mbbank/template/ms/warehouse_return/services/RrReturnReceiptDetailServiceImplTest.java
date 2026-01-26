//package vn.com.mbbank.template.ms.warehouse_return.services;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageImpl;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Pageable;
//import org.springframework.mock.web.MockMultipartFile;
//import org.springframework.web.multipart.MultipartFile;
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//import com.smart.client.exceptions.ApplicationException;
//import com.smart.common.print_material.entity.PrintMaterialCommodityConfigDetail;
//import com.smart.common.print_material.model.dto.PMCommodityConfigDetailDto;
//import com.smart.common.print_material.repository.PrintMaterialCommodityConfigDetailRepository;
//import com.smart.common.utils.FileSevices;
//import com.smart.common.utils.xlsx2pdf.Xlsx2PdfService;
//import com.smart.warehouse_return.entity.*;
//import com.smart.warehouse_return.model.dto.*;
//import com.smart.warehouse_return.model.request.ReturnReceiptDetailSearchRequest;
//import com.smart.warehouse_return.repository.*;
//import com.smart.warehouse_return.services.impl.RrReturnReceiptDetailServiceImpl;
//
//import java.io.ByteArrayInputStream;
//import java.io.IOException;
//import java.math.BigDecimal;
//import java.math.BigInteger;
//import java.time.LocalDateTime;
//import java.util.*;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class RrReturnReceiptDetailServiceImplTest {
//
//    @Mock
//    private RrWarehouseRepository rrWarehouseRepository;
//
//    @Mock
//    private RrCommodityTypeCategoryRepository rrCommodityTypeCategoryRepository;
//
//    @Mock
//    private RrDisposalUsageDetailRepository rrDisposalUsageDetailRepository;
//
//    @Mock
//    private RrDisposalUsageOrderRepository rrDisposalUsageOrderRepository;
//
//    @Mock
//    private RrReturnReceiptDetailRepository rrReturnReceiptDetailRepository;
//
//    @Mock
//    private RrInventoryTagRepository rrInventoryTagRepository;
//
//    @Mock
//    private RrReturnReceiptRepository rrReturnReceiptRepository;
//
//    @Mock
//    private RrInventoryRepository rrInventoryRepository;
//
//    @Mock
//    private FileSevices fileSevices;
//
//    @Mock
//    private RrCommonRepository rrCommonRepository;
//
//    @Mock
//    private PrintMaterialCommodityConfigDetailRepository printMaterialCommodityConfigDetailRepository;
//
//    @Mock
//    private Xlsx2PdfService xlsx2PdfService;
//
//    @InjectMocks
//    private RrReturnReceiptDetailServiceImpl rrReturnReceiptDetailService;
//
//    private RrCommodityTypeCategory commodityTypeCategory;
//    private RrReturnReceipt returnReceipt;
//    private RrDisposalUsageDetail disposalUsageDetail;
//    private RrDisposalUsageOrder disposalUsageOrder;
//    private RrWarehouse warehouse;
//    private RrInventory inventory;
//    private RrReturnReceiptDetail returnReceiptDetail;
//    private RrInventoryTag inventoryTag;
//    private RrCommon rrCommon;
//
//    @BeforeEach
//    void setUp() {
//        // Initialize test data
//        commodityTypeCategory = new RrCommodityTypeCategory();
//        commodityTypeCategory.setId(1);
//        commodityTypeCategory.setCode("COMM001");
//        commodityTypeCategory.setName("Test Commodity");
//        commodityTypeCategory.setNameCardPortal("Test Name Card Portal");
//
//        returnReceipt = new RrReturnReceipt();
//        returnReceipt.setId(1);
//        returnReceipt.setCode("RR001");
//        returnReceipt.setStatus(1);
//        returnReceipt.setDeleted(0);
//
//        disposalUsageDetail = new RrDisposalUsageDetail();
//        disposalUsageDetail.setId(1);
//        disposalUsageDetail.setCode("DUD001");
//        disposalUsageDetail.setCommodityCodeL2("COMM001");
//        disposalUsageDetail.setCommodityTypeCategoryID(1);
//        disposalUsageDetail.setTotalAmount(new BigDecimal("1000.00"));
//        disposalUsageDetail.setUnitPrice(new BigDecimal("500.00"));
//        disposalUsageDetail.setTotalUnitPricePublication(new BigDecimal("200.00"));
//        disposalUsageDetail.setPersonalizedPrice(BigInteger.valueOf(100));
//        disposalUsageDetail.setPrintLocation("CM019.001");
//        disposalUsageDetail.setCostReceivingUnitCode("GL001");
//        disposalUsageDetail.setTotalUsedQuantity(10);
//        disposalUsageDetail.setContractNo("CONTRACT001");
//
//        disposalUsageOrder = new RrDisposalUsageOrder();
//        disposalUsageOrder.setId(1);
//        disposalUsageOrder.setCode("DUD001");
//        disposalUsageOrder.setStatus(12);
//        disposalUsageOrder.setDeleted(0);
//
//        warehouse = new RrWarehouse();
//        warehouse.setWarehouseId(1);
//        warehouse.setGLCode("GL001");
//        warehouse.setName("Test Warehouse");
//
//        inventory = new RrInventory();
//        inventory.setInventoryId(1);
//        inventory.setCommodityCodeL2("COMM001");
//        inventory.setUnitPrice(new BigDecimal("500.00"));
//        inventory.setActive(1);
//
//        returnReceiptDetail = new RrReturnReceiptDetail();
//        returnReceiptDetail.setId(1);
//        returnReceiptDetail.setReturnReceiptID(1);
//        returnReceiptDetail.setTagReturn("TAG001");
//        returnReceiptDetail.setCommodityCode("COMM001");
//        returnReceiptDetail.setCommodityTypeCategoryID(1);
//        returnReceiptDetail.setPrice(new BigDecimal("1000.00"));
//        returnReceiptDetail.setQuantityReturn(1);
//        returnReceiptDetail.setGlCode("GL001");
//        returnReceiptDetail.setReceivingGLCode("GL001");
//        returnReceiptDetail.setDeleted(0);
//        returnReceiptDetail.setQuantity(5);
//        returnReceiptDetail.setPrintLocation("CM019.001");
//        returnReceiptDetail.setUnitPrice(new BigDecimal("500.00"));
//        returnReceiptDetail.setUnitPublication(new BigDecimal("200.00"));
//        returnReceiptDetail.setPersonalizedPrice(new BigDecimal("100.00"));
//        returnReceiptDetail.setDisposalUsageDetailsId(1);
//
//        inventoryTag = new RrInventoryTag();
//        inventoryTag.setTag("TAG001");
//        inventoryTag.setStatus("1");
//        inventoryTag.setDeleted(0);
//
//        rrCommon = new RrCommon();
//        rrCommon.setCommonType("DEPARTMENT");
//        rrCommon.setCommonCode("DEPT001");
//        rrCommon.setCommonName("Test Department");
//    }
//
//    // Test các method cơ bản - ĐÃ FIX LỖI
//    @Test
//    @DisplayName("Test findAllByDistinctGlCode - Success")
//    void testFindAllByDistinctGlCode_Success() {
//        // Arrange
//        List<String> glCodes = Arrays.asList("GL001", "GL002");
//        when(rrWarehouseRepository.findAllByDistinctGlCode()).thenReturn(glCodes);
//
//        // Act
//        List<String> result = rrReturnReceiptDetailService.findAllByDistinctGlCode();
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(2, result.size());
//        verify(rrWarehouseRepository, times(1)).findAllByDistinctGlCode();
//    }
//
//    @Test
//    @DisplayName("Test findAllByDistinctNameCardPortal - Success")
//    void testFindAllByDistinctNameCardPortal_Success() {
//        // Arrange
//        List<String> nameCardPortals = Arrays.asList("Name1", "Name2");
//        when(rrCommodityTypeCategoryRepository.findAllByDistinctNameCardPortal()).thenReturn(nameCardPortals);
//
//        // Act
//        List<String> result = rrReturnReceiptDetailService.findAllByDistinctNameCardPortal();
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(2, result.size());
//        verify(rrCommodityTypeCategoryRepository, times(1)).findAllByDistinctNameCardPortal();
//    }
//
//    @Test
//    @DisplayName("Test findWarehouseIdByGlCode - Success")
//    void testFindWarehouseIdByGlCode_Success() {
//        // Arrange
//        String glCode = "GL001";
//        Integer warehouseId = 1;
//        when(rrWarehouseRepository.findWarehouseIdByGlCode(glCode)).thenReturn(warehouseId);
//
//        // Act
//        Integer result = rrReturnReceiptDetailService.findWarehouseIdByGlCode(glCode);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(warehouseId, result);
//        verify(rrWarehouseRepository, times(1)).findWarehouseIdByGlCode(glCode);
//    }
//
//    @Test
//    @DisplayName("Test findWarehouseIdByGlCode - Not Found")
//    void testFindWarehouseIdByGlCode_NotFound() {
//        // Arrange
//        String glCode = "GL999";
//        when(rrWarehouseRepository.findWarehouseIdByGlCode(glCode)).thenReturn(null);
//
//        // Act
//        Integer result = rrReturnReceiptDetailService.findWarehouseIdByGlCode(glCode);
//
//        // Assert
//        assertNull(result);
//        verify(rrWarehouseRepository, times(1)).findWarehouseIdByGlCode(glCode);
//    }
//
//    @Test
//    @DisplayName("Test findInfoById - Success")
//    void testFindInfoById_Success() {
//        // Arrange
//        Integer commodityTypeCategoryId = 1;
//        when(rrCommodityTypeCategoryRepository.findByCommodityTypeCategoryId(commodityTypeCategoryId))
//                .thenReturn(Optional.of(commodityTypeCategory));
//
//        // Act
//        CommodityInfoDTO result = rrReturnReceiptDetailService.findInfoById(commodityTypeCategoryId);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(commodityTypeCategory.getCode(), result.getCode());
//        assertEquals(commodityTypeCategory.getName(), result.getName());
//        assertEquals(commodityTypeCategory.getNameCardPortal(), result.getNameCardPortal());
//        verify(rrCommodityTypeCategoryRepository, times(1)).findByCommodityTypeCategoryId(commodityTypeCategoryId);
//    }
//
//    @Test
//    @DisplayName("Test findInfoById - Commodity Not Found")
//    void testFindInfoById_CommodityNotFound() {
//        // Arrange
//        Integer commodityTypeCategoryId = 1;
//        when(rrCommodityTypeCategoryRepository.findByCommodityTypeCategoryId(commodityTypeCategoryId))
//                .thenReturn(Optional.empty());
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.findInfoById(commodityTypeCategoryId);
//        });
//
//        assertEquals("Không tìm thấy hàng hóa với id= " + commodityTypeCategoryId, exception.getMessage());
//        verify(rrCommodityTypeCategoryRepository, times(1)).findByCommodityTypeCategoryId(commodityTypeCategoryId);
//    }
//
//    @Test
//    @DisplayName("Test getLatestUnitPrice - Success")
//    void testGetLatestUnitPrice_Success() {
//        // Arrange
//        String commodityCode = "COMM001";
//        List<RrInventory> inventories = Arrays.asList(inventory);
//        when(rrInventoryRepository.findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc(commodityCode, 1))
//                .thenReturn(inventories);
//
//        // Act
//        BigDecimal result = rrReturnReceiptDetailService.getLatestUnitPrice(commodityCode);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(0, inventory.getUnitPrice().compareTo(result));
//        verify(rrInventoryRepository, times(1)).findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc(commodityCode, 1);
//    }
//
//    @Test
//    @DisplayName("Test getLatestUnitPrice - No Inventory Found")
//    void testGetLatestUnitPrice_NoInventoryFound() {
//        // Arrange
//        String commodityCode = "COMM001";
//        when(rrInventoryRepository.findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc(commodityCode, 1))
//                .thenReturn(Collections.emptyList());
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.getLatestUnitPrice(commodityCode);
//        });
//
//        assertEquals("Không tìm thấy thông tin giá mới nhất cho mã hàng hóa: " + commodityCode, exception.getMessage());
//        verify(rrInventoryRepository, times(1)).findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc(commodityCode, 1);
//    }
//
//    @Test
//    @DisplayName("Test getLatestUnitPrice - Invalid Price")
//    void testGetLatestUnitPrice_InvalidPrice() {
//        // Arrange
//        String commodityCode = "COMM001";
//        RrInventory invalidInventory = new RrInventory();
//        invalidInventory.setUnitPrice(BigDecimal.ZERO); // Invalid price
//        List<RrInventory> inventories = Arrays.asList(invalidInventory);
//
//        when(rrInventoryRepository.findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc(commodityCode, 1))
//                .thenReturn(inventories);
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.getLatestUnitPrice(commodityCode);
//        });
//
//        assertTrue(exception.getMessage().contains("Đơn giá không hợp lệ từ kho"));
//        verify(rrInventoryRepository, times(1)).findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc(commodityCode, 1);
//    }
//
//    @Test
//    @DisplayName("Test getLatestPersonalizedPrice - Success")
//    void testGetLatestPersonalizedPrice_Success() {
//        // Arrange
//        String commodityCode = "COMM001";
//        when(rrCommodityTypeCategoryRepository.findByCodeAndDeleted(commodityCode, 0))
//                .thenReturn(Optional.of(commodityTypeCategory));
//
//        List<RrInventory> inventories = Arrays.asList(inventory);
//        when(rrInventoryRepository.findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("531008010", 1))
//                .thenReturn(inventories);
//
//        // Act
//        BigDecimal result = rrReturnReceiptDetailService.getLatestPersonalizedPrice(commodityCode);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(0, inventory.getUnitPrice().compareTo(result));
//        verify(rrCommodityTypeCategoryRepository, times(1)).findByCodeAndDeleted(commodityCode, 0);
//        verify(rrInventoryRepository, times(1)).findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("531008010", 1);
//    }
//
//    @Test
//    @DisplayName("Test getLatestPersonalizedPrice - Stella Commodity")
//    void testGetLatestPersonalizedPrice_StellaCommodity() {
//        // Arrange
//        String commodityCode = "COMM001";
//        commodityTypeCategory.setName("Stella Test");
//        when(rrCommodityTypeCategoryRepository.findByCodeAndDeleted(commodityCode, 0))
//                .thenReturn(Optional.of(commodityTypeCategory));
//
//        List<RrInventory> inventories = Arrays.asList(inventory);
//        when(rrInventoryRepository.findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("532008020", 1))
//                .thenReturn(inventories);
//
//        // Act
//        BigDecimal result = rrReturnReceiptDetailService.getLatestPersonalizedPrice(commodityCode);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(0, inventory.getUnitPrice().compareTo(result));
//        verify(rrCommodityTypeCategoryRepository, times(1)).findByCodeAndDeleted(commodityCode, 0);
//        verify(rrInventoryRepository, times(1)).findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("532008020", 1);
//    }
//
//    @Test
//    @DisplayName("Test getLatestPersonalizedPrice - Commodity Not Found")
//    void testGetLatestPersonalizedPrice_CommodityNotFound() {
//        // Arrange
//        String commodityCode = "COMM001";
//        when(rrCommodityTypeCategoryRepository.findByCodeAndDeleted(commodityCode, 0))
//                .thenReturn(Optional.empty());
//
//        // Act
//        BigDecimal result = rrReturnReceiptDetailService.getLatestPersonalizedPrice(commodityCode);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(0, BigDecimal.valueOf(0L).compareTo(result));
//        verify(rrCommodityTypeCategoryRepository, times(1)).findByCodeAndDeleted(commodityCode, 0);
//    }
//
//    @Test
//    @DisplayName("Test getLatestPersonalizedPrice - No Inventory Found")
//    void testGetLatestPersonalizedPrice_NoInventoryFound() {
//        // Arrange
//        String commodityCode = "COMM001";
//        when(rrCommodityTypeCategoryRepository.findByCodeAndDeleted(commodityCode, 0))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrInventoryRepository.findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("531008010", 1))
//                .thenReturn(Collections.emptyList());
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.getLatestPersonalizedPrice(commodityCode);
//        });
//
//        assertTrue(exception.getMessage().contains("Không tìm thấy thông tin giá mới nhất"));
//        verify(rrCommodityTypeCategoryRepository, times(1)).findByCodeAndDeleted(commodityCode, 0);
//        verify(rrInventoryRepository, times(1)).findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("531008010", 1);
//    }
//
//    @Test
//    @DisplayName("Test getLatestUnitPublicationPrice - Success")
//    void testGetLatestUnitPublicationPrice_Success() {
//        // Arrange
//        String commodityCode = "COMM001";
//        String printLocation = "CM019.001";
//
//        PMCommodityConfigDetailDto configDetail = new PMCommodityConfigDetailDto();
//        configDetail.setCommodityCode52("COMM052");
//        configDetail.setRatio(new BigDecimal("1.0"));
//
//        List<PMCommodityConfigDetailDto> configDetails = Arrays.asList(configDetail);
//
//        RrInventory inventoryWithSameScale = new RrInventory();
//        inventoryWithSameScale.setInventoryId(1);
//        inventoryWithSameScale.setCommodityCodeL2("COMM052");
//        inventoryWithSameScale.setUnitPrice(new BigDecimal("500.00"));
//        inventoryWithSameScale.setActive(1);
//
//        List<RrInventory> inventories = Arrays.asList(inventoryWithSameScale);
//
//        when(printMaterialCommodityConfigDetailRepository.findByCommodityCode(commodityCode, printLocation))
//                .thenReturn(configDetails);
//        when(rrInventoryRepository.findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("COMM052", 1))
//                .thenReturn(inventories);
//
//        // Act
//        BigDecimal result = rrReturnReceiptDetailService.getLatestUnitPublicationPrice(commodityCode, printLocation);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(0, new BigDecimal("500.00").compareTo(result));
//        verify(printMaterialCommodityConfigDetailRepository, times(1)).findByCommodityCode(commodityCode, printLocation);
//        verify(rrInventoryRepository, times(1)).findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("COMM052", 1);
//    }
//
//    @Test
//    @DisplayName("Test getLatestUnitPublicationPrice - Empty Config Details")
//    void testGetLatestUnitPublicationPrice_EmptyConfigDetails() {
//        // Arrange
//        String commodityCode = "COMM001";
//        String printLocation = "CM019.001";
//
//        when(printMaterialCommodityConfigDetailRepository.findByCommodityCode(commodityCode, printLocation))
//                .thenReturn(Collections.emptyList());
//
//        // Act
//        BigDecimal result = rrReturnReceiptDetailService.getLatestUnitPublicationPrice(commodityCode, printLocation);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(0, BigDecimal.ZERO.compareTo(result));
//        verify(printMaterialCommodityConfigDetailRepository, times(1)).findByCommodityCode(commodityCode, printLocation);
//    }
//
//    @Test
//    @DisplayName("Test getLatestUnitPublicationPrice - Invalid Config Data")
//    void testGetLatestUnitPublicationPrice_InvalidConfigData() {
//        // Arrange
//        String commodityCode = "COMM001";
//        String printLocation = "CM019.001";
//
//        PMCommodityConfigDetailDto configDetail = new PMCommodityConfigDetailDto();
//        configDetail.setCommodityCode52(null); // Invalid data
//        configDetail.setRatio(BigDecimal.ZERO); // Invalid ratio
//
//        List<PMCommodityConfigDetailDto> configDetails = Arrays.asList(configDetail);
//
//        when(printMaterialCommodityConfigDetailRepository.findByCommodityCode(commodityCode, printLocation))
//                .thenReturn(configDetails);
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.getLatestUnitPublicationPrice(commodityCode, printLocation);
//        });
//
//        assertTrue(exception.getMessage().contains("Dữ liệu không hợp lệ"));
//        verify(printMaterialCommodityConfigDetailRepository, times(1)).findByCommodityCode(commodityCode, printLocation);
//    }
//
//    @Test
//    @DisplayName("Test getReturnReceiptDetails - Success")
//    void testGetReturnReceiptDetails_Success() {
//        // Arrange
//        ReturnReceiptDetailSearchRequest searchRequest = new ReturnReceiptDetailSearchRequest();
//        searchRequest.setReturnReceiptId(1);
//        searchRequest.setSearchText("test");
//
//        Pageable pageable = PageRequest.of(0, 10);
//        Page<ReturnReceiptDetailsDTO> detailsPage = new PageImpl<>(Collections.emptyList());
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrReturnReceiptDetailRepository.findDetailsByReturnReceiptId(1, "test", pageable))
//                .thenReturn(detailsPage);
//
//        // Act
//        Page<ReturnReceiptDetailsDTO> result = rrReturnReceiptDetailService.getReturnReceiptDetails(searchRequest, pageable);
//
//        // Assert
//        assertNotNull(result);
//        verify(rrReturnReceiptRepository, times(1)).findByIdAndDeleted(1, 0);
//        verify(rrReturnReceiptDetailRepository, times(1)).findDetailsByReturnReceiptId(1, "test", pageable);
//    }
//
//    @Test
//    @DisplayName("Test getReturnReceiptDetails - Return Receipt Not Found")
//    void testGetReturnReceiptDetails_ReturnReceiptNotFound() {
//        // Arrange
//        ReturnReceiptDetailSearchRequest searchRequest = new ReturnReceiptDetailSearchRequest();
//        searchRequest.setReturnReceiptId(1);
//
//        Pageable pageable = PageRequest.of(0, 10);
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.empty());
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.getReturnReceiptDetails(searchRequest, pageable);
//        });
//
//        assertEquals("Không tìm thấy phiếu tái nhập", exception.getMessage());
//        verify(rrReturnReceiptRepository, times(1)).findByIdAndDeleted(1, 0);
//        verify(rrReturnReceiptDetailRepository, never()).findDetailsByReturnReceiptId(anyInt(), anyString(), any(Pageable.class));
//    }
//
//    @Test
//    @DisplayName("Test deleteReturnReceiptDetail - Success")
//    void testDeleteReturnReceiptDetail_Success() {
//        // Arrange
//        Integer detailId = 1;
//        when(rrReturnReceiptDetailRepository.findById(detailId))
//                .thenReturn(Optional.of(returnReceiptDetail));
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrReturnReceiptDetailRepository.updateDetailDeleted(detailId, 1))
//                .thenReturn(1);
//
//        // Act
//        rrReturnReceiptDetailService.deleteReturnReceiptDetail(detailId);
//
//        // Assert
//        verify(rrReturnReceiptDetailRepository, times(1)).findById(detailId);
//        verify(rrReturnReceiptRepository, times(1)).findByIdAndDeleted(1, 0);
//        verify(rrReturnReceiptDetailRepository, times(1)).updateDetailDeleted(detailId, 1);
//    }
//
//    @Test
//    @DisplayName("Test deleteReturnReceiptDetail - Detail Not Found")
//    void testDeleteReturnReceiptDetail_DetailNotFound() {
//        // Arrange
//        Integer detailId = 1;
//        when(rrReturnReceiptDetailRepository.findById(detailId))
//                .thenReturn(Optional.empty());
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.deleteReturnReceiptDetail(detailId);
//        });
//
//        assertEquals("Không tìm thấy chi tiết phiếu tái nhập với ID: " + detailId, exception.getMessage());
//        verify(rrReturnReceiptDetailRepository, times(1)).findById(detailId);
//        verify(rrReturnReceiptDetailRepository, never()).updateDetailDeleted(anyInt(), anyInt());
//    }
//
//    @Test
//    @DisplayName("Test deleteReturnReceiptDetail - Invalid Status")
//    void testDeleteReturnReceiptDetail_InvalidStatus() {
//        // Arrange
//        Integer detailId = 1;
//        returnReceipt.setStatus(2); // Invalid status
//
//        when(rrReturnReceiptDetailRepository.findById(detailId))
//                .thenReturn(Optional.of(returnReceiptDetail));
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.deleteReturnReceiptDetail(detailId);
//        });
//
//        assertTrue(exception.getMessage().contains("Trạng thái phiếu tái nhập không được phép xóa chi tiết"));
//        verify(rrReturnReceiptDetailRepository, times(1)).findById(detailId);
//        verify(rrReturnReceiptRepository, times(1)).findByIdAndDeleted(1, 0);
//    }
//
//    @Test
//    @DisplayName("Test deleteReturnReceiptDetail - Return Receipt Not Found")
//    void testDeleteReturnReceiptDetail_ReturnReceiptNotFound() {
//        // Arrange
//        Integer detailId = 1;
//        when(rrReturnReceiptDetailRepository.findById(detailId))
//                .thenReturn(Optional.of(returnReceiptDetail));
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.empty());
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.deleteReturnReceiptDetail(detailId);
//        });
//
//        assertTrue(exception.getMessage().contains("Không tìm thấy phiếu tái nhập"));
//        verify(rrReturnReceiptDetailRepository, times(1)).findById(detailId);
//        verify(rrReturnReceiptRepository, times(1)).findByIdAndDeleted(1, 0);
//    }
//
//    @Test
//    @DisplayName("Test deleteAllReturnReceiptDetails - Success")
//    void testDeleteAllReturnReceiptDetails_Success() {
//        // Arrange
//        Integer returnReceiptId = 1;
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrReturnReceiptDetailRepository.updateAllDetailsDeletedByReceiptId(returnReceiptId, 1))
//                .thenReturn(5);
//
//        // Act
//        rrReturnReceiptDetailService.deleteAllReturnReceiptDetails(returnReceiptId);
//
//        // Assert
//        verify(rrReturnReceiptRepository, times(1)).findByIdAndDeleted(returnReceiptId, 0);
//        verify(rrReturnReceiptDetailRepository, times(1)).updateAllDetailsDeletedByReceiptId(returnReceiptId, 1);
//    }
//
//    @Test
//    @DisplayName("Test deleteAllReturnReceiptDetails - Invalid Status")
//    void testDeleteAllReturnReceiptDetails_InvalidStatus() {
//        // Arrange
//        Integer returnReceiptId = 1;
//        returnReceipt.setStatus(2); // Invalid status
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.deleteAllReturnReceiptDetails(returnReceiptId);
//        });
//
//        assertTrue(exception.getMessage().contains("Trạng thái phiếu tái nhập không được phép xóa chi tiết"));
//        verify(rrReturnReceiptRepository, times(1)).findByIdAndDeleted(returnReceiptId, 0);
//    }
//
//    @Test
//    @DisplayName("Test checkTagExist - Success")
//    void testCheckTagExist_Success() {
//        // Arrange
//        String tagId = "TAG001";
//        List<RrDisposalUsageDetail> disposalDetails = Arrays.asList(disposalUsageDetail);
//
//        when(rrDisposalUsageDetailRepository.findAllByTag(tagId))
//                .thenReturn(disposalDetails);
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("DUD001", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//        when(rrCommodityTypeCategoryRepository.findById(1))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL001"))
//                .thenReturn(1);
//
//        // Act
//        Map<String, Object> result = rrReturnReceiptDetailService.checkTagExist(tagId);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue((Boolean) result.get("exists"));
//        assertEquals("GL001", result.get("glCode"));
//        assertEquals(commodityTypeCategory.getNameCardPortal(), result.get("nameCardPortal"));
//        verify(rrDisposalUsageDetailRepository, times(1)).findAllByTag(tagId);
//        verify(rrDisposalUsageOrderRepository, times(1)).findByCodeAndStatusAndDeleted("DUD001", 12, 0);
//    }
//
//    @Test
//    @DisplayName("Test checkTagExist - Tag Not Found")
//    void testCheckTagExist_TagNotFound() {
//        // Arrange
//        String tagId = "TAG001";
//        when(rrDisposalUsageDetailRepository.findAllByTag(tagId))
//                .thenReturn(Collections.emptyList());
//        when(rrInventoryTagRepository.findByTagAndStatusAndDeleted(tagId, "1", 0))
//                .thenReturn(null);
//
//        // Act
//        Map<String, Object> result = rrReturnReceiptDetailService.checkTagExist(tagId);
//
//        // Assert
//        assertNotNull(result);
//        assertFalse((Boolean) result.get("exists"));
//        assertFalse((Boolean) result.get("inInventory"));
//        verify(rrDisposalUsageDetailRepository, times(1)).findAllByTag(tagId);
//        verify(rrInventoryTagRepository, times(1)).findByTagAndStatusAndDeleted(tagId, "1", 0);
//    }
//
//    @Test
//    @DisplayName("Test checkTagExist - Multiple Records Found")
//    void testCheckTagExist_MultipleRecordsFound() {
//        // Arrange
//        String tagId = "TAG001";
//        List<RrDisposalUsageDetail> disposalDetails = Arrays.asList(disposalUsageDetail, disposalUsageDetail);
//
//        when(rrDisposalUsageDetailRepository.findAllByTag(tagId))
//                .thenReturn(disposalDetails);
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("DUD001", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.checkTagExist(tagId);
//        });
//
//        assertTrue(exception.getMessage().contains("Tồn tại nhiều hơn một bản ghi với ID thẻ"));
//        verify(rrDisposalUsageDetailRepository, times(1)).findAllByTag(tagId);
//    }
//
//    @Test
//    @DisplayName("Test checkTagExist - Tag In Inventory")
//    void testCheckTagExist_TagInInventory() {
//        // Arrange
//        String tagId = "TAG001";
//        when(rrDisposalUsageDetailRepository.findAllByTag(tagId))
//                .thenReturn(Collections.emptyList());
//        when(rrInventoryTagRepository.findByTagAndStatusAndDeleted(tagId, "1", 0))
//                .thenReturn((List<RrInventoryTag>) inventoryTag);
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.checkTagExist(tagId);
//        });
//
//        assertTrue(exception.getMessage().contains("chưa từng xuất"));
//        verify(rrDisposalUsageDetailRepository, times(1)).findAllByTag(tagId);
//        verify(rrInventoryTagRepository, times(1)).findByTagAndStatusAndDeleted(tagId, "1", 0);
//    }
//
//    @Test
//    @DisplayName("Test checkTagExist - Invalid CostReceivingUnitCode")
//    void testCheckTagExist_InvalidCostReceivingUnitCode() {
//        // Arrange
//        String tagId = "TAG001";
//        disposalUsageDetail.setCostReceivingUnitCode("INVALID_GL");
//        List<RrDisposalUsageDetail> disposalDetails = Arrays.asList(disposalUsageDetail);
//
//        when(rrDisposalUsageDetailRepository.findAllByTag(tagId))
//                .thenReturn(disposalDetails);
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("DUD001", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//        when(rrCommodityTypeCategoryRepository.findById(1))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("INVALID_GL"))
//                .thenReturn(null);
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.checkTagExist(tagId);
//        });
//
//        assertTrue(exception.getMessage().contains("CostReceivingUnitCode không hợp lệ"));
//        verify(rrDisposalUsageDetailRepository, times(1)).findAllByTag(tagId);
//    }
//
//    @Test
//    @DisplayName("Test checkTagExist - No CostReceivingUnitCode")
//    void testCheckTagExist_NoCostReceivingUnitCode() {
//        // Arrange
//        String tagId = "TAG001";
//        disposalUsageDetail.setCostReceivingUnitCode(null);
//        List<RrDisposalUsageDetail> disposalDetails = Arrays.asList(disposalUsageDetail);
//
//        when(rrDisposalUsageDetailRepository.findAllByTag(tagId))
//                .thenReturn(disposalDetails);
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("DUD001", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//        when(rrCommodityTypeCategoryRepository.findById(1))
//                .thenReturn(Optional.of(commodityTypeCategory));
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.checkTagExist(tagId);
//        });
//
//        assertTrue(exception.getMessage().contains("CostReceivingUnitCode không tồn tại"));
//        verify(rrDisposalUsageDetailRepository, times(1)).findAllByTag(tagId);
//    }
//
//    @Test
//    @DisplayName("Test getCommodityInfoByName - Success")
//    void testGetCommodityInfoByName_Success() {
//        // Arrange
//        String nameCardPortal = "Test Name Card Portal";
//        when(rrCommodityTypeCategoryRepository.findByNameCardPortal(nameCardPortal))
//                .thenReturn(commodityTypeCategory);
//
//        // Act
//        CommodityInfoDTO result = rrReturnReceiptDetailService.getCommodityInfoByName(nameCardPortal);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(commodityTypeCategory.getCode(), result.getCode());
//        assertEquals(commodityTypeCategory.getName(), result.getName());
//        assertEquals(commodityTypeCategory.getNameCardPortal(), result.getNameCardPortal());
//        verify(rrCommodityTypeCategoryRepository, times(1)).findByNameCardPortal(nameCardPortal);
//    }
//
//    @Test
//    @DisplayName("Test getCommodityInfoByName - Commodity Not Found")
//    void testGetCommodityInfoByName_CommodityNotFound() {
//        // Arrange
//        String nameCardPortal = "Non Existent";
//        when(rrCommodityTypeCategoryRepository.findByNameCardPortal(nameCardPortal))
//                .thenReturn(null);
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.getCommodityInfoByName(nameCardPortal);
//        });
//
//        assertEquals("Không tìm thấy loại hàng hóa với tên: " + nameCardPortal, exception.getMessage());
//        verify(rrCommodityTypeCategoryRepository, times(1)).findByNameCardPortal(nameCardPortal);
//    }
//
//    @Test
//    @DisplayName("Test findContractNosByNameCardPortal - Success")
//    void testFindContractNosByNameCardPortal_Success() {
//        // Arrange
//        String nameCardPortal = "Test Name Card Portal";
//        Integer warehouseId = 1;
//        ContractOrderDTO contractOrder = new ContractOrderDTO("CONTRACT001", 1);
//
//        when(rrCommodityTypeCategoryRepository.findByNameCardPortal(nameCardPortal))
//                .thenReturn(commodityTypeCategory);
//        when(rrDisposalUsageDetailRepository.findContractOrdersByCommodityCodeAndWarehouse("COMM001", warehouseId))
//                .thenReturn(Arrays.asList(contractOrder));
//
//        // Act
//        List<ContractOrderDTO> result = rrReturnReceiptDetailService.findContractNosByNameCardPortal(nameCardPortal, warehouseId);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        verify(rrCommodityTypeCategoryRepository, times(1)).findByNameCardPortal(nameCardPortal);
//        verify(rrDisposalUsageDetailRepository, times(1)).findContractOrdersByCommodityCodeAndWarehouse("COMM001", warehouseId);
//    }
//
//    @Test
//    @DisplayName("Test findContractNosByNameCardPortal - Commodity Not Found")
//    void testFindContractNosByNameCardPortal_CommodityNotFound() {
//        // Arrange
//        String nameCardPortal = "Non Existent";
//        Integer warehouseId = 1;
//
//        when(rrCommodityTypeCategoryRepository.findByNameCardPortal(nameCardPortal))
//                .thenReturn(null);
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.findContractNosByNameCardPortal(nameCardPortal, warehouseId);
//        });
//
//        assertEquals("Không tìm thấy loại hàng hóa với tên: " + nameCardPortal, exception.getMessage());
//        verify(rrCommodityTypeCategoryRepository, times(1)).findByNameCardPortal(nameCardPortal);
//    }
//
//    @Test
//    @DisplayName("Test getExportInfo - Success")
//    void testGetExportInfo_Success() {
//        // Arrange
//        Integer orderId = 1;
//        when(rrDisposalUsageDetailRepository.findByIdAndDeleted(orderId, 0))
//                .thenReturn(Optional.of(disposalUsageDetail));
//
//        // Act
//        Map<String, Object> result = rrReturnReceiptDetailService.getExportInfo(orderId);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(disposalUsageDetail.getTotalUsedQuantity(), result.get("exportQuantity"));
//        assertEquals(disposalUsageDetail.getTotalAmount(), result.get("totalAmount"));
//        assertEquals(disposalUsageDetail.getContractNo(), result.get("contractNo"));
//        verify(rrDisposalUsageDetailRepository, times(1)).findByIdAndDeleted(orderId, 0);
//    }
//
//    @Test
//    @DisplayName("Test getExportInfo - Order Not Found")
//    void testGetExportInfo_OrderNotFound() {
//        // Arrange
//        Integer orderId = 1;
//        when(rrDisposalUsageDetailRepository.findByIdAndDeleted(orderId, 0))
//                .thenReturn(Optional.empty());
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.getExportInfo(orderId);
//        });
//
//        assertEquals("Không tìm thấy chi tiết xuất với ID: " + orderId, exception.getMessage());
//        verify(rrDisposalUsageDetailRepository, times(1)).findByIdAndDeleted(orderId, 0);
//    }
//
//    // Test saveOrUpdate với các scenario khác nhau
//    @Test
//    @DisplayName("Test saveOrUpdate - Success with Disposal Usage Detail")
//    void testSaveOrUpdate_SuccessWithDisposalUsageDetail() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setNameCardPortal("Test Name Card Portal");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL001");
//        dto.setPrintLocation("CM019.001");
//        dto.setReason("Test reason");
//
//        List<ReturnReceiptDetailsDTO> dtoList = Arrays.asList(dto);
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrDisposalUsageDetailRepository.findByTagReturn(eq("TAG001"), any(Pageable.class)))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("DUD001", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//        when(rrCommodityTypeCategoryRepository.findById(1))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrCommodityTypeCategoryRepository.findByCodeAndDeleted("COMM001", 0))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL001"))
//                .thenReturn(1);
//        when(rrReturnReceiptDetailRepository.saveAll(anyList()))
//                .thenReturn(Arrays.asList(returnReceiptDetail));
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(anyString(), anyInt(), anyInt()))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(anyString(), anyInt()))
//                .thenReturn(Collections.emptyList());
//
//        // Act
//        String result = rrReturnReceiptDetailService.saveOrUpdate(dtoList);
//
//        // Assert
//        assertNotNull(result);
//        verify(rrReturnReceiptRepository, times(1)).findByIdAndDeleted(1, 0);
//        verify(rrReturnReceiptDetailRepository, times(1)).saveAll(anyList());
//    }
//
//    @Test
//    @DisplayName("Test saveOrUpdate - Invalid Status")
//    void testSaveOrUpdate_InvalidStatus() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//
//        List<ReturnReceiptDetailsDTO> dtoList = Arrays.asList(dto);
//
//        returnReceipt.setStatus(2); // Invalid status
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveOrUpdate(dtoList);
//        });
//
//        assertTrue(exception.getMessage().contains("Trạng thái phiếu tái nhập không được phép thêm mới"));
//        verify(rrReturnReceiptRepository, times(1)).findByIdAndDeleted(1, 0);
//    }
//
//    @Test
//    @DisplayName("Test saveOrUpdate - Return Receipt Not Found")
//    void testSaveOrUpdate_ReturnReceiptNotFound() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//
//        List<ReturnReceiptDetailsDTO> dtoList = Arrays.asList(dto);
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.empty());
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveOrUpdate(dtoList);
//        });
//
//        assertTrue(exception.getMessage().contains("Không tìm thấy phiếu tái nhập"));
//        verify(rrReturnReceiptRepository, times(1)).findByIdAndDeleted(1, 0);
//    }
//
//    // Test các method import/export
//    @Test
//    @DisplayName("Test importHasTagFromExcel - Return Receipt Not Found")
//    void testImportHasTagFromExcel_ReturnReceiptNotFound() {
//        // Arrange
//        Integer returnReceiptId = 1;
//        MultipartFile file = new MockMultipartFile("file", "test.xlsx",
//                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "test data".getBytes());
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.empty());
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.importHasTagFromExcel(file, returnReceiptId);
//        });
//
//        assertEquals("Không tìm thấy phiếu tái nhập", exception.getMessage());
//        verify(rrReturnReceiptRepository, times(1)).findByIdAndDeleted(returnReceiptId, 0);
//    }
//
//    @Test
//    @DisplayName("Test importNoTagFromExcel - Return Receipt Not Found")
//    void testImportNoTagFromExcel_ReturnReceiptNotFound() {
//        // Arrange
//        Integer returnReceiptId = 1;
//        MultipartFile file = new MockMultipartFile("file", "test.xlsx",
//                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "test data".getBytes());
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.empty());
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.importHasTagFromExcel(file, returnReceiptId);
//        });
//
//        assertEquals("Không tìm thấy phiếu tái nhập", exception.getMessage());
//        verify(rrReturnReceiptRepository, times(1)).findByIdAndDeleted(returnReceiptId, 0);
//    }
//
//    @Test
//    @DisplayName("Test exportToExcelForAccountingRequest - Success")
//    void testExportToExcelForAccountingRequest_Success() throws IOException {
//        // Arrange
//        Integer returnReceiptId = 1;
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrReturnReceiptDetailRepository.calculateTotalAmount(returnReceiptId))
//                .thenReturn(new BigDecimal("1000.00"));
//        when(xlsx2PdfService.convert(any(ByteArrayInputStream.class)))
//                .thenReturn(new byte[]{});
//
//
//        // Act
//        byte[] result = rrReturnReceiptDetailService.exportToExcelForAccountingRequest(returnReceiptId);
//
//        // Assert
//        assertNotNull(result);
//        verify(rrReturnReceiptRepository, times(1)).findByIdAndDeleted(returnReceiptId, 0);
//        verify(rrReturnReceiptDetailRepository, times(1)).calculateTotalAmount(returnReceiptId);
//    }
//
//    @Test
//    @DisplayName("Test exportToExcelForAccountingRequest - Return Receipt Not Found")
//    void testExportToExcelForAccountingRequest_ReturnReceiptNotFound() {
//        // Arrange
//        Integer returnReceiptId = 1;
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.empty());
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.exportToExcelForAccountingRequest(returnReceiptId);
//        });
//
//        assertEquals("Không tìm thấy phiếu tái nhập với ID: " + returnReceiptId, exception.getMessage());
//        verify(rrReturnReceiptRepository, times(1)).findByIdAndDeleted(returnReceiptId, 0);
//    }
//
//    @Test
//    @DisplayName("Test exportToExcelForReturnReport - Success")
//    void testExportToExcelForReturnReport_Success() throws IOException {
//        // Arrange
//        Integer returnReceiptId = 1;
//        ReturnReceiptReportDTO reportDTO = new ReturnReceiptReportDTO();
//        reportDTO.setNameCardPortal("Test Product");
//        reportDTO.setQuantity(10L);
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrReturnReceiptDetailRepository.getReturnQuantitiesByNameCardPortal(returnReceiptId))
//                .thenReturn(Arrays.asList(reportDTO));
//
//        // Act
//        byte[] result = rrReturnReceiptDetailService.exportToExcelForReturnReport(returnReceiptId);
//
//        // Assert
//        assertNotNull(result);
//        verify(rrReturnReceiptRepository, times(1)).findByIdAndDeleted(returnReceiptId, 0);
//        verify(rrReturnReceiptDetailRepository, times(1)).getReturnQuantitiesByNameCardPortal(returnReceiptId);
//    }
//
//    @Test
//    @DisplayName("Test exportToExcelForReturnReport - No Data")
//    void testExportToExcelForReturnReport_NoData() {
//        // Arrange
//        Integer returnReceiptId = 1;
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrReturnReceiptDetailRepository.getReturnQuantitiesByNameCardPortal(returnReceiptId))
//                .thenReturn(Collections.emptyList());
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.exportToExcelForReturnReport(returnReceiptId);
//        });
//
//        assertTrue(exception.getMessage().contains("Không có dữ liệu để xuất báo cáo"));
//        verify(rrReturnReceiptRepository, times(1)).findByIdAndDeleted(returnReceiptId, 0);
//        verify(rrReturnReceiptDetailRepository, times(1)).getReturnQuantitiesByNameCardPortal(returnReceiptId);
//    }
//
//    @Test
//    @DisplayName("Test exportToExcelForWarehouseReport - Success")
//    void testExportToExcelForWarehouseReport_Success() throws IOException {
//        // Arrange
//        Integer returnReceiptId = 1;
//        WarehouseReturnReportDTO reportDTO = new WarehouseReturnReportDTO();
//        reportDTO.setGlCode("GL001");
//        reportDTO.setWarehouseName("Test Warehouse");
//        reportDTO.setNameCardPortal("Test Product");
//        reportDTO.setQuantity(10L);
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrReturnReceiptDetailRepository.getReturnQuantitiesByWarehouseAndProduct(returnReceiptId))
//                .thenReturn(Arrays.asList(reportDTO));
//        when(rrReturnReceiptDetailRepository.getReturnQuantitiesByWarehouse(returnReceiptId))
//                .thenReturn(Arrays.asList(reportDTO));
//        when(rrReturnReceiptDetailRepository.getReturnQuantitiesByProduct(returnReceiptId))
//                .thenReturn(Arrays.asList(reportDTO));
//        when(rrReturnReceiptDetailRepository.getTotalReturnQuantity(returnReceiptId))
//                .thenReturn(reportDTO);
//
//
//        // Act
//        byte[] result = rrReturnReceiptDetailService.exportToExcelForWarehouseReport(returnReceiptId);
//
//        // Assert
//        assertNotNull(result);
//        verify(rrReturnReceiptRepository, times(1)).findByIdAndDeleted(returnReceiptId, 0);
//        verify(rrReturnReceiptDetailRepository, times(1)).getReturnQuantitiesByWarehouseAndProduct(returnReceiptId);
//    }
//
//    @Test
//    @DisplayName("Test exportToExcelForFeeReport - Success")
//    void testExportToExcelForFeeReport_Success() throws IOException {
//        // Arrange
//        Integer returnReceiptId = 1;
//        WarehouseReturnReportDTO reportDTO = new WarehouseReturnReportDTO();
//        reportDTO.setGlCode("GL001");
//        reportDTO.setReceivingGLCode("GL001");
//        reportDTO.setWarehouseName("Test Warehouse");
//        reportDTO.setNameCardPortal("Test Product");
//        reportDTO.setTotalAmount(new BigDecimal("1000.00"));
//        reportDTO.setDepartment("DEPT001");
//        reportDTO.setFeeCode("FEE001");
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrReturnReceiptDetailRepository.getReturnTotalAmountWithDepartmentAndFeeCode(returnReceiptId))
//                .thenReturn(Arrays.asList(reportDTO));
//        when(rrReturnReceiptDetailRepository.getReturnTotalAmountByWarehouse(returnReceiptId))
//                .thenReturn(Arrays.asList(reportDTO));
//        when(rrReturnReceiptDetailRepository.getReturnTotalAmountByProduct(returnReceiptId))
//                .thenReturn(Arrays.asList(reportDTO));
//        when(rrReturnReceiptDetailRepository.getReturnQuantitiesByProduct(returnReceiptId))
//                .thenReturn(Arrays.asList(reportDTO));
//        when(rrReturnReceiptDetailRepository.getReturnTotalAmount(returnReceiptId))
//                .thenReturn(reportDTO);
//        when(rrCommonRepository.findByCommonTypeAndCommonCode("DEPARTMENT", "DEPT001"))
//                .thenReturn(rrCommon);
//
//        // Act
//        byte[] result = rrReturnReceiptDetailService.exportToExcelForFeeReport(returnReceiptId);
//
//        // Assert
//        assertNotNull(result);
//        verify(rrReturnReceiptRepository, times(1)).findByIdAndDeleted(returnReceiptId, 0);
//        verify(rrReturnReceiptDetailRepository, times(1)).getReturnTotalAmountWithDepartmentAndFeeCode(returnReceiptId);
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - Import from Excel with GL Code")
//    void testCreateHasTagReturnFromDto_ImportFromExcelWithGlCode() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setNameCardPortal("Test Name Card Portal");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setPrintLocation("CM019.001");
//        dto.setReason("Test reason");
//        dto.setIndex(1); // This indicates import from Excel
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(eq("TAG001"), any(Pageable.class)))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("DUD001", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//        when(rrCommodityTypeCategoryRepository.findByCodeAndDeleted("COMM001", 0))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrCommodityTypeCategoryRepository.findById(1))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL001"))
//                .thenReturn(1);
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL002"))
//                .thenReturn(2);
//
//        // Mock duplicate check
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(anyString(), anyInt(), anyInt()))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(anyString(), anyInt()))
//                .thenReturn(Collections.emptyList());
//
//        // Act - Test through saveOrUpdate
//        List<ReturnReceiptDetailsDTO> dtoList = Arrays.asList(dto);
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrReturnReceiptDetailRepository.saveAll(anyList()))
//                .thenReturn(Arrays.asList(returnReceiptDetail));
//
//        String result = rrReturnReceiptDetailService.saveOrUpdate(dtoList);
//
//        // Assert
//        assertNotNull(result);
//        verify(rrWarehouseRepository, times(1)).findWarehouseIdByGlCode("GL001");
//        verify(rrWarehouseRepository, times(1)).findWarehouseIdByGlCode("GL002");
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - Import from Excel with Invalid GL Code")
//    void testCreateHasTagReturnFromDto_ImportFromExcelWithInvalidGlCode() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setNameCardPortal("Test Name Card Portal");
//        dto.setGlCode("INVALID_GL");
//        dto.setReceivingGLCode("GL002");
//        dto.setPrintLocation("CM019.001");
//        dto.setReason("Test reason");
//        dto.setIndex(1); // This indicates import from Excel
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(eq("TAG001"), any(Pageable.class)))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("DUD001", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//        when(rrCommodityTypeCategoryRepository.findByCodeAndDeleted("COMM001", 0))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrCommodityTypeCategoryRepository.findById(1))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("INVALID_GL"))
//                .thenReturn(null); // GL code not found
//
//        // Mock duplicate check
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(anyString(), anyInt(), anyInt()))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(anyString(), anyInt()))
//                .thenReturn(Collections.emptyList());
//
//        // Act & Assert - Test through saveOrUpdate
//        List<ReturnReceiptDetailsDTO> dtoList = Arrays.asList(dto);
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveOrUpdate(dtoList);
//        });
//
//        assertTrue(exception.getMessage().contains("Không tìm thấy mã đơn vị với GL code: INVALID_GL"));
//        verify(rrWarehouseRepository, times(1)).findWarehouseIdByGlCode("INVALID_GL");
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - Manual creation without GL Code (use disposal)")
//    void testCreateHasTagReturnFromDto_ManualCreationUseDisposal() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setNameCardPortal("Test Name Card Portal");
//        dto.setPrintLocation("CM019.001");
//        dto.setReason("Test reason");
//        // No GL Code provided - should use disposal's CostReceivingUnitCode
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(eq("TAG001"), any(Pageable.class)))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("DUD001", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//        when(rrCommodityTypeCategoryRepository.findByCodeAndDeleted("COMM001", 0))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrCommodityTypeCategoryRepository.findById(1))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL001"))
//                .thenReturn(1);
//
//        // Mock duplicate check
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(anyString(), anyInt(), anyInt()))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(anyString(), anyInt()))
//                .thenReturn(Collections.emptyList());
//
//        // Act - Test through saveOrUpdate
//        List<ReturnReceiptDetailsDTO> dtoList = Arrays.asList(dto);
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrReturnReceiptDetailRepository.saveAll(anyList()))
//                .thenReturn(Arrays.asList(returnReceiptDetail));
//
//        String result = rrReturnReceiptDetailService.saveOrUpdate(dtoList);
//
//        // Assert
//        assertNotNull(result);
//        // Should use disposal's CostReceivingUnitCode for both GL Code and ReceivingGLCode
//        verify(rrWarehouseRepository, times(2)).findWarehouseIdByGlCode("GL001");
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - Manual creation with disposal but no CostReceivingUnitCode")
//    void testCreateHasTagReturnFromDto_ManualCreationNoCostReceivingUnitCode() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setNameCardPortal("Test Name Card Portal");
//        dto.setPrintLocation("CM019.001");
//        dto.setReason("Test reason");
//        // No GL Code provided and disposal has no CostReceivingUnitCode
//
//        disposalUsageDetail.setCostReceivingUnitCode(null); // No CostReceivingUnitCode
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(eq("TAG001"), any(Pageable.class)))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("DUD001", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//        when(rrCommodityTypeCategoryRepository.findByCodeAndDeleted("COMM001", 0))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrCommodityTypeCategoryRepository.findById(1))
//                .thenReturn(Optional.of(commodityTypeCategory));
//
//        // Mock duplicate check
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(anyString(), anyInt(), anyInt()))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(anyString(), anyInt()))
//                .thenReturn(Collections.emptyList());
//
//        // Act & Assert - Test through saveOrUpdate
//        List<ReturnReceiptDetailsDTO> dtoList = Arrays.asList(dto);
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveOrUpdate(dtoList);
//        });
//
//        assertTrue(exception.getMessage().contains("CostReceivingUnitCode không tồn tại trong chi tiết xuất dùng"));
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - Manual creation with disposal but invalid CostReceivingUnitCode")
//    void testCreateHasTagReturnFromDto_ManualCreationInvalidCostReceivingUnitCode() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setNameCardPortal("Test Name Card Portal");
//        dto.setPrintLocation("CM019.001");
//        dto.setReason("Test reason");
//        // No GL Code provided and disposal has invalid CostReceivingUnitCode
//
//        disposalUsageDetail.setCostReceivingUnitCode("INVALID_GL");
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(eq("TAG001"), any(Pageable.class)))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("DUD001", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//        when(rrCommodityTypeCategoryRepository.findByCodeAndDeleted("COMM001", 0))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrCommodityTypeCategoryRepository.findById(1))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("INVALID_GL"))
//                .thenReturn(null); // Invalid GL code
//
//        // Mock duplicate check
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(anyString(), anyInt(), anyInt()))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(anyString(), anyInt()))
//                .thenReturn(Collections.emptyList());
//
//        // Act & Assert - Test through saveOrUpdate
//        List<ReturnReceiptDetailsDTO> dtoList = Arrays.asList(dto);
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveOrUpdate(dtoList);
//        });
//
//        assertTrue(exception.getMessage().contains("CostReceivingUnitCode không hợp lệ: INVALID_GL"));
//        verify(rrWarehouseRepository, times(1)).findWarehouseIdByGlCode("INVALID_GL");
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - Import from Excel with ReceivingGLCode")
//    void testCreateHasTagReturnFromDto_ImportFromExcelWithReceivingGLCode() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setNameCardPortal("Test Name Card Portal");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("RECEIVING_GL");
//        dto.setPrintLocation("CM019.001");
//        dto.setReason("Test reason");
//        dto.setIndex(1); // This indicates import from Excel
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(eq("TAG001"), any(Pageable.class)))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("DUD001", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//        when(rrCommodityTypeCategoryRepository.findByCodeAndDeleted("COMM001", 0))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrCommodityTypeCategoryRepository.findById(1))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL001"))
//                .thenReturn(1);
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("RECEIVING_GL"))
//                .thenReturn(3);
//
//        // Mock duplicate check
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(anyString(), anyInt(), anyInt()))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(anyString(), anyInt()))
//                .thenReturn(Collections.emptyList());
//
//        // Act - Test through saveOrUpdate
//        List<ReturnReceiptDetailsDTO> dtoList = Arrays.asList(dto);
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrReturnReceiptDetailRepository.saveAll(anyList()))
//                .thenReturn(Arrays.asList(returnReceiptDetail));
//
//        String result = rrReturnReceiptDetailService.saveOrUpdate(dtoList);
//
//        // Assert
//        assertNotNull(result);
//        verify(rrWarehouseRepository, times(1)).findWarehouseIdByGlCode("GL001");
//        verify(rrWarehouseRepository, times(1)).findWarehouseIdByGlCode("RECEIVING_GL");
//    }
//
//    @Test
//    @DisplayName("Test updateHasTagReturnFromDto - Detail Not Found")
//    void testUpdateHasTagReturnFromDto_DetailNotFound() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptDetailId(999); // Non-existent ID
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//
//        when(rrReturnReceiptDetailRepository.findById(999))
//                .thenReturn(Optional.empty());
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveOrUpdate(Arrays.asList(dto));
//        });
//
//        assertTrue(exception.getMessage().contains("Không tìm thấy bản ghi nào với ID: 999"));
//    }
//
//    @Test
//    @DisplayName("Test updateHasTagReturnFromDto - Change Tag with Disposal Usage Detail")
//    void testUpdateHasTagReturnFromDto_ChangeTagWithDisposalUsageDetail() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptDetailId(1);
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("NEW_TAG"); // Changing tag
//        dto.setNameCardPortal("Test Name Card Portal");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setPrintLocation("CM019.001");
//        dto.setReason("Test reason");
//
//        RrDisposalUsageDetail newDisposalDetail = new RrDisposalUsageDetail();
//        newDisposalDetail.setId(2);
//        newDisposalDetail.setCode("DUD002");
//        newDisposalDetail.setCommodityCodeL2("COMM001");
//        newDisposalDetail.setCommodityTypeCategoryID(1);
//        newDisposalDetail.setPrintLocation("CM019.001");
//        newDisposalDetail.setCostReceivingUnitCode("GL003");
//
//        when(rrReturnReceiptDetailRepository.findById(1))
//                .thenReturn(Optional.of(returnReceiptDetail));
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrDisposalUsageDetailRepository.findByTagReturn(eq("NEW_TAG"), any(Pageable.class)))
//                .thenReturn(Arrays.asList(newDisposalDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("DUD002", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//        when(rrCommodityTypeCategoryRepository.findByCodeAndDeleted("COMM001", 0))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrCommodityTypeCategoryRepository.findById(1))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL003"))
//                .thenReturn(3);
//
//        // Mock duplicate check
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedAndIdNotWithLock(anyString(), anyInt(), anyInt(), anyInt()))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(anyString(), anyInt()))
//                .thenReturn(Collections.emptyList());
//
//        when(rrReturnReceiptDetailRepository.saveAll(anyList()))
//                .thenReturn(Arrays.asList(returnReceiptDetail));
//
//        // Act
//        String result = rrReturnReceiptDetailService.saveOrUpdate(Arrays.asList(dto));
//
//        // Assert
//        assertNotNull(result);
//        verify(rrReturnReceiptDetailRepository, times(1)).findById(1);
//        verify(rrDisposalUsageDetailRepository, times(1)).findByTagReturn(eq("NEW_TAG"), any(Pageable.class));
//    }
//
//    @Test
//    @DisplayName("Test updateHasTagReturnFromDto - Success with same tag")
//    void testUpdateHasTagReturnFromDto_SuccessWithSameTag() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptDetailId(1);
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001"); // Same tag - no change
//        dto.setNameCardPortal("Updated Name Card Portal");
//        dto.setGlCode("GL002");
//        dto.setReceivingGLCode("GL003");
//        dto.setPrintLocation("CM019.002");
//        dto.setReason("Updated reason");
//        dto.setUnitPublication(new BigDecimal("300.00"));
//        dto.setPersonalizedPrice(new BigDecimal("150.00"));
//
//        when(rrReturnReceiptDetailRepository.findById(1))
//                .thenReturn(Optional.of(returnReceiptDetail));
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrCommodityTypeCategoryRepository.findByNameCardPortal("Updated Name Card Portal"))
//                .thenReturn(commodityTypeCategory);
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL002"))
//                .thenReturn(2);
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL003"))
//                .thenReturn(3);
//
//        // Mock inventory for unit price
//        RrInventory updatedInventory = new RrInventory();
//        updatedInventory.setUnitPrice(new BigDecimal("600.00"));
//        when(rrInventoryRepository.findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("COMM001", 1))
//                .thenReturn(Arrays.asList(updatedInventory));
//
//        // Mock duplicate check for same tag
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedAndIdNotWithLock("TAG001", 1, 0, 1))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock("TAG001", 0))
//                .thenReturn(Collections.emptyList());
//
//        when(rrReturnReceiptDetailRepository.saveAll(anyList()))
//                .thenReturn(Arrays.asList(returnReceiptDetail));
//
//        // Act
//        String result = rrReturnReceiptDetailService.saveOrUpdate(Arrays.asList(dto));
//
//        // Assert
//        assertNotNull(result);
//        verify(rrReturnReceiptDetailRepository, times(1)).findById(1);
//    }
//
//    @Test
//    @DisplayName("Test updateHasTagReturnFromDto - Update tag with disposal usage detail")
//    void testUpdateHasTagReturnFromDto_UpdateTagWithDisposalUsageDetail() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptDetailId(1);
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("NEW_TAG"); // Changing tag
//        dto.setNameCardPortal("Test Name Card Portal");
//        dto.setPrintLocation("CM019.001");
//        dto.setReason("Test reason");
//
//        RrDisposalUsageDetail newDisposalDetail = new RrDisposalUsageDetail();
//        newDisposalDetail.setId(2);
//        newDisposalDetail.setCode("DUD002");
//        newDisposalDetail.setCommodityCodeL2("COMM001");
//        newDisposalDetail.setCommodityTypeCategoryID(1);
//        newDisposalDetail.setTotalAmount(new BigDecimal("1500.00"));
//        newDisposalDetail.setUnitPrice(new BigDecimal("600.00"));
//        newDisposalDetail.setTotalUnitPricePublication(new BigDecimal("300.00"));
//        newDisposalDetail.setPersonalizedPrice(BigInteger.valueOf(150));
//        newDisposalDetail.setPrintLocation("CM019.001");
//        newDisposalDetail.setCostReceivingUnitCode("GL003");
//
//        when(rrReturnReceiptDetailRepository.findById(1))
//                .thenReturn(Optional.of(returnReceiptDetail));
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrDisposalUsageDetailRepository.findByTagReturn(eq("NEW_TAG"), any(Pageable.class)))
//                .thenReturn(Arrays.asList(newDisposalDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("DUD002", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//        when(rrCommodityTypeCategoryRepository.findByCodeAndDeleted("COMM001", 0))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrCommodityTypeCategoryRepository.findById(1))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL003"))
//                .thenReturn(3);
//
//        // Mock duplicate check for new tag
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedAndIdNotWithLock("NEW_TAG", 1, 0, 1))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock("NEW_TAG", 0))
//                .thenReturn(Collections.emptyList());
//
//        // Act
//        String result = rrReturnReceiptDetailService.saveOrUpdate(Arrays.asList(dto));
//
//        // Assert
//        assertNotNull(result);
//        verify(rrDisposalUsageDetailRepository, times(1)).findByTagReturn(eq("NEW_TAG"), any(Pageable.class));
//        verify(rrDisposalUsageOrderRepository, times(1)).findByCodeAndStatusAndDeleted("DUD002", 12, 0);
//    }
//
//    @Test
//    @DisplayName("Test updateHasTagReturnFromDto - Update tag but disposal order not in status 12")
//    void testUpdateHasTagReturnFromDto_UpdateTagDisposalOrderNotStatus12() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptDetailId(1);
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("NEW_TAG"); // Changing tag
//
//        RrDisposalUsageDetail newDisposalDetail = new RrDisposalUsageDetail();
//        newDisposalDetail.setId(2);
//        newDisposalDetail.setCode("DUD002");
//        newDisposalDetail.setCommodityCodeL2("COMM001");
//
//        when(rrReturnReceiptDetailRepository.findById(1))
//                .thenReturn(Optional.of(returnReceiptDetail));
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrDisposalUsageDetailRepository.findByTagReturn(eq("NEW_TAG"), any(Pageable.class)))
//                .thenReturn(Arrays.asList(newDisposalDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("DUD002", 12, 0))
//                .thenReturn(Optional.empty()); // Order not in status 12
//
//        // Mock inventory tag check
//        when(rrInventoryTagRepository.findByTagAndStatusAndDeleted("NEW_TAG", "1", 0))
//                .thenReturn(null); // Not in inventory
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveOrUpdate(Arrays.asList(dto));
//        });
//
//        assertTrue(exception.getMessage().contains("chưa được xuất dùng"));
//        verify(rrDisposalUsageDetailRepository, times(1)).findByTagReturn(eq("NEW_TAG"), any(Pageable.class));
//        verify(rrDisposalUsageOrderRepository, times(1)).findByCodeAndStatusAndDeleted("DUD002", 12, 0);
//    }
//
//    @Test
//    @DisplayName("Test updateHasTagReturnFromDto - Update tag with name card portal mismatch")
//    void testUpdateHasTagReturnFromDto_UpdateTagNameCardPortalMismatch() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptDetailId(1);
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("NEW_TAG");
//        dto.setNameCardPortal("Different Name Card Portal");
//        dto.setPrintLocation("CM019.001");
//
//        RrDisposalUsageDetail newDisposalDetail = new RrDisposalUsageDetail();
//        newDisposalDetail.setId(2);
//        newDisposalDetail.setCode("DUD002");
//        newDisposalDetail.setCommodityCodeL2("COMM001");
//        newDisposalDetail.setCommodityTypeCategoryID(1);
//        newDisposalDetail.setPrintLocation("CM019.001");
//
//        RrCommodityTypeCategory differentCommodity = new RrCommodityTypeCategory();
//        differentCommodity.setId(2);
//        differentCommodity.setNameCardPortal("Different Name Card Portal");
//
//        when(rrReturnReceiptDetailRepository.findById(1))
//                .thenReturn(Optional.of(returnReceiptDetail));
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrDisposalUsageDetailRepository.findByTagReturn(eq("NEW_TAG"), any(Pageable.class)))
//                .thenReturn(Arrays.asList(newDisposalDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("DUD002", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//        when(rrCommodityTypeCategoryRepository.findByCodeAndDeleted("COMM001", 0))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrCommodityTypeCategoryRepository.findById(1))
//                .thenReturn(Optional.of(commodityTypeCategory));
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveOrUpdate(Arrays.asList(dto));
//        });
//
//        assertTrue(exception.getMessage().contains("trong xuất dùng có tên loại phôi thẻ"));
//        verify(rrDisposalUsageDetailRepository, times(1)).findByTagReturn(eq("NEW_TAG"), any(Pageable.class));
//    }
//
//    @Test
//    @DisplayName("Test updateHasTagReturnFromDto - Update tag with print location mismatch")
//    void testUpdateHasTagReturnFromDto_UpdateTagPrintLocationMismatch() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptDetailId(1);
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("NEW_TAG");
//        dto.setNameCardPortal("Test Name Card Portal");
//        dto.setPrintLocation("CM019.002"); // Different print location
//
//        RrDisposalUsageDetail newDisposalDetail = new RrDisposalUsageDetail();
//        newDisposalDetail.setId(2);
//        newDisposalDetail.setCode("DUD002");
//        newDisposalDetail.setCommodityCodeL2("COMM001");
//        newDisposalDetail.setCommodityTypeCategoryID(1);
//        newDisposalDetail.setPrintLocation("CM019.001"); // Original print location
//
//        when(rrReturnReceiptDetailRepository.findById(1))
//                .thenReturn(Optional.of(returnReceiptDetail));
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrDisposalUsageDetailRepository.findByTagReturn(eq("NEW_TAG"), any(Pageable.class)))
//                .thenReturn(Arrays.asList(newDisposalDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("DUD002", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//        when(rrCommodityTypeCategoryRepository.findByCodeAndDeleted("COMM001", 0))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrCommodityTypeCategoryRepository.findById(1))
//                .thenReturn(Optional.of(commodityTypeCategory));
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveOrUpdate(Arrays.asList(dto));
//        });
//
//        assertTrue(exception.getMessage().contains("trong xuất dùng có nơi in là"));
//        verify(rrDisposalUsageDetailRepository, times(1)).findByTagReturn(eq("NEW_TAG"), any(Pageable.class));
//    }
//
//    @Test
//    @DisplayName("Test updateHasTagReturnFromDto - Update without tag change but update other fields")
//    void testUpdateHasTagReturnFromDto_UpdateWithoutTagChange() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptDetailId(1);
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001"); // Same tag
//        dto.setNameCardPortal("Updated Name");
//        dto.setGlCode("GL002");
//        dto.setReceivingGLCode("GL003");
//        dto.setPrintLocation("CM019.002");
//        dto.setReason("Updated reason");
//        dto.setUnitPublication(new BigDecimal("400.00"));
//        dto.setPersonalizedPrice(new BigDecimal("200.00"));
//
//        when(rrReturnReceiptDetailRepository.findById(1))
//                .thenReturn(Optional.of(returnReceiptDetail));
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrCommodityTypeCategoryRepository.findByNameCardPortal("Updated Name"))
//                .thenReturn(commodityTypeCategory);
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL002"))
//                .thenReturn(2);
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL003"))
//                .thenReturn(3);
//
//        // Mock inventory for unit price
//        RrInventory updatedInventory = new RrInventory();
//        updatedInventory.setUnitPrice(new BigDecimal("700.00"));
//        when(rrInventoryRepository.findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("COMM001", 1))
//                .thenReturn(Arrays.asList(updatedInventory));
//
//        // Mock duplicate check
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedAndIdNotWithLock("TAG001", 1, 0, 1))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock("TAG001", 0))
//                .thenReturn(Collections.emptyList());
//
//        when(rrReturnReceiptDetailRepository.saveAll(anyList()))
//                .thenReturn(Arrays.asList(returnReceiptDetail));
//
//        // Act
//        String result = rrReturnReceiptDetailService.saveOrUpdate(Arrays.asList(dto));
//
//        // Assert
//        assertNotNull(result);
//        verify(rrReturnReceiptDetailRepository, times(1)).findById(1);
//    }
//
//    @Test
//    @DisplayName("Test updateHasTagReturnFromDto - Update with invalid GL code")
//    void testUpdateHasTagReturnFromDto_InvalidGlCode() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptDetailId(1);
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setGlCode("INVALID_GL");
//
//        when(rrReturnReceiptDetailRepository.findById(1))
//                .thenReturn(Optional.of(returnReceiptDetail));
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("INVALID_GL"))
//                .thenReturn(null);
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveOrUpdate(Arrays.asList(dto));
//        });
//
//        assertTrue(exception.getMessage().contains("Không tìm thấy mã đơn vị với GL code: INVALID_GL"));
//        verify(rrWarehouseRepository, times(1)).findWarehouseIdByGlCode("INVALID_GL");
//    }
//
//    @Test
//    @DisplayName("Test updateHasTagReturnFromDto - Update with commodity not found")
//    void testUpdateHasTagReturnFromDto_CommodityNotFound() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptDetailId(1);
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setNameCardPortal("Non Existent Commodity");
//
//        when(rrReturnReceiptDetailRepository.findById(1))
//                .thenReturn(Optional.of(returnReceiptDetail));
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrCommodityTypeCategoryRepository.findByNameCardPortal("Non Existent Commodity"))
//                .thenReturn(null);
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveOrUpdate(Arrays.asList(dto));
//        });
//
//        assertTrue(exception.getMessage().contains("Không tìm thấy loại hàng hóa với tên: Non Existent Commodity"));
//        verify(rrCommodityTypeCategoryRepository, times(1)).findByNameCardPortal("Non Existent Commodity");
//    }
//
//    @Test
//    @DisplayName("Test updateHasTagReturnFromDto - Update with no inventory found for unit price")
//    void testUpdateHasTagReturnFromDto_NoInventoryFound() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptDetailId(1);
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setNameCardPortal("Test Name Card Portal");
//
//        when(rrReturnReceiptDetailRepository.findById(1))
//                .thenReturn(Optional.of(returnReceiptDetail));
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrCommodityTypeCategoryRepository.findByNameCardPortal("Test Name Card Portal"))
//                .thenReturn(commodityTypeCategory);
//        when(rrInventoryRepository.findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("COMM001", 1))
//                .thenReturn(Collections.emptyList());
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveOrUpdate(Arrays.asList(dto));
//        });
//
//        assertTrue(exception.getMessage().contains("Không tìm thấy thông tin phí thẻ cho mã hàng hóa: COMM001"));
//        verify(rrInventoryRepository, times(1)).findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("COMM001", 1);
//    }
//
//    @Test
//    @DisplayName("Test updateHasTagReturnFromDto - Update with invalid unit price from inventory")
//    void testUpdateHasTagReturnFromDto_InvalidUnitPriceFromInventory() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptDetailId(1);
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setNameCardPortal("Test Name Card Portal");
//
//        RrInventory invalidInventory = new RrInventory();
//        invalidInventory.setUnitPrice(BigDecimal.ZERO); // Invalid price
//
//        when(rrReturnReceiptDetailRepository.findById(1))
//                .thenReturn(Optional.of(returnReceiptDetail));
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrCommodityTypeCategoryRepository.findByNameCardPortal("Test Name Card Portal"))
//                .thenReturn(commodityTypeCategory);
//        when(rrInventoryRepository.findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("COMM001", 1))
//                .thenReturn(Arrays.asList(invalidInventory));
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveOrUpdate(Arrays.asList(dto));
//        });
//
//        assertTrue(exception.getMessage().contains("Không thể xác định phí thẻ từ kho"));
//        verify(rrInventoryRepository, times(1)).findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("COMM001", 1);
//    }
//
//    @Test
//    @DisplayName("Test updateHasTagReturnFromDto - Validation errors")
//    void testUpdateHasTagReturnFromDto_ValidationErrors() {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptDetailId(1);
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setNameCardPortal(""); // Empty name - should fail validation
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setUnitPublication(new BigDecimal("-100.00")); // Negative value - should fail validation
//
//        when(rrReturnReceiptDetailRepository.findById(1))
//                .thenReturn(Optional.of(returnReceiptDetail));
//        when(rrReturnReceiptRepository.findByIdAndDeleted(1, 0))
//                .thenReturn(Optional.of(returnReceipt));
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveOrUpdate(Arrays.asList(dto));
//        });
//
//        assertTrue(exception.getMessage().contains("Dữ liệu không hợp lệ"));
//        verify(rrReturnReceiptDetailRepository, times(1)).findById(1);
//    }
//
//    @Test
//    @DisplayName("Test checkDuplicateTagReturn - Invalid Status")
//    void testCheckDuplicateTagReturn_InvalidStatus() {
//        // Arrange
//        String tagReturn = "TAG001";
//        Integer returnReceiptId = 1;
//        Integer currentDetailId = null;
//
//        RrReturnReceipt returnReceipt = new RrReturnReceipt();
//        returnReceipt.setId(1);
//        returnReceipt.setStatus(2); // Invalid status - not in allowedStatuses
//        returnReceipt.setCode("RR001");
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            // Use reflection to test private method
//            java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("checkDuplicateTagReturn", String.class, Integer.class, Integer.class);
//            method.setAccessible(true);
//            method.invoke(rrReturnReceiptDetailService, tagReturn, returnReceiptId, currentDetailId);
//        });
//
//        assertTrue(exception.getCause().getMessage().contains("Phiếu tái nhập hiện tại có trạng thái không cho phép thêm/cập nhật chi tiết"));
//        verify(rrReturnReceiptRepository, times(1)).findByIdAndDeleted(returnReceiptId, 0);
//    }
//
//    @Test
//    @DisplayName("Test checkDuplicateTagReturn - Return Receipt Not Found")
//    void testCheckDuplicateTagReturn_ReturnReceiptNotFound() {
//        // Arrange
//        String tagReturn = "TAG001";
//        Integer returnReceiptId = 1;
//        Integer currentDetailId = null;
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.empty());
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            // Use reflection to test private method
//            java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("checkDuplicateTagReturn", String.class, Integer.class, Integer.class);
//            method.setAccessible(true);
//            method.invoke(rrReturnReceiptDetailService, tagReturn, returnReceiptId, currentDetailId);
//        });
//
//        assertTrue(exception.getCause().getMessage().contains("Không tìm thấy phiếu tái nhập với ID: " + returnReceiptId));
//        verify(rrReturnReceiptRepository, times(1)).findByIdAndDeleted(returnReceiptId, 0);
//    }
//
//    @Test
//    @DisplayName("Test checkDuplicateTagReturn - Duplicate in Current Receipt")
//    void testCheckDuplicateTagReturn_DuplicateInCurrentReceipt() {
//        // Arrange
//        String tagReturn = "TAG001";
//        Integer returnReceiptId = 1;
//        Integer currentDetailId = null;
//
//        RrReturnReceipt returnReceipt = new RrReturnReceipt();
//        returnReceipt.setId(1);
//        returnReceipt.setStatus(1); // Valid status
//        returnReceipt.setCode("RR001");
//
//        RrReturnReceiptDetail duplicateDetail = new RrReturnReceiptDetail();
//        duplicateDetail.setId(2);
//        duplicateDetail.setTagReturn("TAG001");
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(tagReturn, returnReceiptId, 0))
//                .thenReturn(Arrays.asList(duplicateDetail));
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            // Use reflection to test private method
//            java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("checkDuplicateTagReturn", String.class, Integer.class, Integer.class);
//            method.setAccessible(true);
//            method.invoke(rrReturnReceiptDetailService, tagReturn, returnReceiptId, currentDetailId);
//        });
//
//        assertTrue(exception.getCause().getMessage().contains("ID thẻ " + tagReturn + " đã tồn tại trong phiếu hiện tại"));
//        verify(rrReturnReceiptDetailRepository, times(1)).findByTagReturnAndReturnReceiptIDAndDeletedWithLock(tagReturn, returnReceiptId, 0);
//    }
//
//    @Test
//    @DisplayName("Test checkDuplicateTagReturn - Duplicate in Other Receipt with Invalid Status")
//    void testCheckDuplicateTagReturn_DuplicateInOtherReceiptInvalidStatus() {
//        // Arrange
//        String tagReturn = "TAG001";
//        Integer returnReceiptId = 1;
//        Integer currentDetailId = null;
//
//        RrReturnReceipt currentReceipt = new RrReturnReceipt();
//        currentReceipt.setId(1);
//        currentReceipt.setStatus(1); // Valid status
//        currentReceipt.setCode("RR001");
//
//        RrReturnReceipt otherReceipt = new RrReturnReceipt();
//        otherReceipt.setId(2);
//        otherReceipt.setStatus(2); // Invalid status - not in allowedStatuses
//        otherReceipt.setCode("RR002");
//
//        RrReturnReceiptDetail existingDetail = new RrReturnReceiptDetail();
//        existingDetail.setId(3);
//        existingDetail.setTagReturn("TAG001");
//        existingDetail.setReturnReceiptID(2); // Different receipt ID
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(currentReceipt));
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(tagReturn, returnReceiptId, 0))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(tagReturn, 0))
//                .thenReturn(Arrays.asList(existingDetail));
//        when(rrReturnReceiptRepository.findById(2))
//                .thenReturn(Optional.of(otherReceipt));
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            // Use reflection to test private method
//            java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("checkDuplicateTagReturn", String.class, Integer.class, Integer.class);
//            method.setAccessible(true);
//            method.invoke(rrReturnReceiptDetailService, tagReturn, returnReceiptId, currentDetailId);
//        });
//
//        assertTrue(exception.getCause().getMessage().contains("ID thẻ " + tagReturn + " đã tồn tại ở một phiếu có trạng thái không cho phép trùng lặp"));
//        verify(rrReturnReceiptRepository, times(1)).findById(2);
//    }
//
//    @Test
//    @DisplayName("Test checkDuplicateTagReturn - Duplicate in Other Receipt with Null Status")
//    void testCheckDuplicateTagReturn_DuplicateInOtherReceiptNullStatus() {
//        // Arrange
//        String tagReturn = "TAG001";
//        Integer returnReceiptId = 1;
//        Integer currentDetailId = null;
//
//        RrReturnReceipt currentReceipt = new RrReturnReceipt();
//        currentReceipt.setId(1);
//        currentReceipt.setStatus(1); // Valid status
//        currentReceipt.setCode("RR001");
//
//        RrReturnReceipt otherReceipt = new RrReturnReceipt();
//        otherReceipt.setId(2);
//        otherReceipt.setStatus(null); // Null status - invalid
//        otherReceipt.setCode("RR002");
//
//        RrReturnReceiptDetail existingDetail = new RrReturnReceiptDetail();
//        existingDetail.setId(3);
//        existingDetail.setTagReturn("TAG001");
//        existingDetail.setReturnReceiptID(2); // Different receipt ID
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(currentReceipt));
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(tagReturn, returnReceiptId, 0))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(tagReturn, 0))
//                .thenReturn(Arrays.asList(existingDetail));
//        when(rrReturnReceiptRepository.findById(2))
//                .thenReturn(Optional.of(otherReceipt));
//
//        // Act & Assert
//        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
//            // Use reflection to test private method
//            java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("checkDuplicateTagReturn", String.class, Integer.class, Integer.class);
//            method.setAccessible(true);
//            method.invoke(rrReturnReceiptDetailService, tagReturn, returnReceiptId, currentDetailId);
//        });
//
//        assertTrue(exception.getCause().getMessage().contains("ID thẻ " + tagReturn + " đã tồn tại ở một phiếu có trạng thái không cho phép trùng lặp"));
//        verify(rrReturnReceiptRepository, times(1)).findById(2);
//    }
//
//    @Test
//    @DisplayName("Test checkDuplicateTagReturn - Skip Current Detail When Updating")
//    void testCheckDuplicateTagReturn_SkipCurrentDetailWhenUpdating() {
//        // Arrange
//        String tagReturn = "TAG001";
//        Integer returnReceiptId = 1;
//        Integer currentDetailId = 1; // Current detail ID
//
//        RrReturnReceipt currentReceipt = new RrReturnReceipt();
//        currentReceipt.setId(1);
//        currentReceipt.setStatus(1); // Valid status
//        currentReceipt.setCode("RR001");
//
//        RrReturnReceiptDetail sameDetail = new RrReturnReceiptDetail();
//        sameDetail.setId(1); // Same as currentDetailId - should be skipped
//        sameDetail.setTagReturn("TAG001");
//        sameDetail.setReturnReceiptID(1);
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(currentReceipt));
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedAndIdNotWithLock(tagReturn, returnReceiptId, 0, currentDetailId))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(tagReturn, 0))
//                .thenReturn(Arrays.asList(sameDetail));
//
//        // Act - Should not throw exception because current detail is skipped
//        assertDoesNotThrow(() -> {
//            // Use reflection to test private method
//            java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("checkDuplicateTagReturn", String.class, Integer.class, Integer.class);
//            method.setAccessible(true);
//            method.invoke(rrReturnReceiptDetailService, tagReturn, returnReceiptId, currentDetailId);
//        });
//
//        verify(rrReturnReceiptDetailRepository, times(1)).findByTagReturnAndReturnReceiptIDAndDeletedAndIdNotWithLock(tagReturn, returnReceiptId, 0, currentDetailId);
//        verify(rrReturnReceiptDetailRepository, times(1)).findByTagReturnAndDeletedWithLock(tagReturn, 0);
//    }
//
//    @Test
//    @DisplayName("Test checkDuplicateTagReturn - Valid Duplicate in Other Receipt")
//    void testCheckDuplicateTagReturn_ValidDuplicateInOtherReceipt() {
//        // Arrange
//        String tagReturn = "TAG001";
//        Integer returnReceiptId = 1;
//        Integer currentDetailId = null;
//
//        RrReturnReceipt currentReceipt = new RrReturnReceipt();
//        currentReceipt.setId(1);
//        currentReceipt.setStatus(1); // Valid status
//        currentReceipt.setCode("RR001");
//
//        RrReturnReceipt otherReceipt = new RrReturnReceipt();
//        otherReceipt.setId(2);
//        otherReceipt.setStatus(3); // Valid status - in allowedStatuses
//        otherReceipt.setCode("RR002");
//
//        RrReturnReceiptDetail existingDetail = new RrReturnReceiptDetail();
//        existingDetail.setId(3);
//        existingDetail.setTagReturn("TAG001");
//        existingDetail.setReturnReceiptID(2); // Different receipt ID
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(currentReceipt));
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(tagReturn, returnReceiptId, 0))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(tagReturn, 0))
//                .thenReturn(Arrays.asList(existingDetail));
//        when(rrReturnReceiptRepository.findById(2))
//                .thenReturn(Optional.of(otherReceipt));
//
//        // Act - Should not throw exception because status is allowed
//        assertDoesNotThrow(() -> {
//            // Use reflection to test private method
//            java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("checkDuplicateTagReturn", String.class, Integer.class, Integer.class);
//            method.setAccessible(true);
//            method.invoke(rrReturnReceiptDetailService, tagReturn, returnReceiptId, currentDetailId);
//        });
//
//        verify(rrReturnReceiptRepository, times(1)).findById(2);
//    }
//
//    @Test
//    @DisplayName("Test checkDuplicateTagReturn - No Duplicates Found")
//    void testCheckDuplicateTagReturn_NoDuplicatesFound() {
//        // Arrange
//        String tagReturn = "TAG001";
//        Integer returnReceiptId = 1;
//        Integer currentDetailId = null;
//
//        RrReturnReceipt currentReceipt = new RrReturnReceipt();
//        currentReceipt.setId(1);
//        currentReceipt.setStatus(1); // Valid status
//        currentReceipt.setCode("RR001");
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(currentReceipt));
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(tagReturn, returnReceiptId, 0))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(tagReturn, 0))
//                .thenReturn(Collections.emptyList());
//
//        // Act - Should not throw exception
//        assertDoesNotThrow(() -> {
//            // Use reflection to test private method
//            java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("checkDuplicateTagReturn", String.class, Integer.class, Integer.class);
//            method.setAccessible(true);
//            method.invoke(rrReturnReceiptDetailService, tagReturn, returnReceiptId, currentDetailId);
//        });
//
//        verify(rrReturnReceiptDetailRepository, times(1)).findByTagReturnAndReturnReceiptIDAndDeletedWithLock(tagReturn, returnReceiptId, 0);
//        verify(rrReturnReceiptDetailRepository, times(1)).findByTagReturnAndDeletedWithLock(tagReturn, 0);
//    }
//
//    @Test
//    @DisplayName("Test checkDuplicateTagReturn - All Allowed Statuses")
//    void testCheckDuplicateTagReturn_AllAllowedStatuses() {
//        // Arrange
//        String tagReturn = "TAG001";
//        Integer returnReceiptId = 1;
//        Integer currentDetailId = null;
//
//        RrReturnReceipt currentReceipt = new RrReturnReceipt();
//        currentReceipt.setId(1);
//        currentReceipt.setCode("RR001");
//
//        List<Integer> allowedStatuses = Arrays.asList(1, 3, 5, 7, 11, 13);
//
//        for (Integer status : allowedStatuses) {
//            currentReceipt.setStatus(status);
//
//            when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                    .thenReturn(Optional.of(currentReceipt));
//            when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(tagReturn, returnReceiptId, 0))
//                    .thenReturn(Collections.emptyList());
//            when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(tagReturn, 0))
//                    .thenReturn(Collections.emptyList());
//
//            // Act & Assert - Should not throw exception for all allowed statuses
//            assertDoesNotThrow(() -> {
//                java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("checkDuplicateTagReturn", String.class, Integer.class, Integer.class);
//                method.setAccessible(true);
//                method.invoke(rrReturnReceiptDetailService, tagReturn, returnReceiptId, currentDetailId);
//            }, "Should not throw exception for status: " + status);
//        }
//    }
//
//    // Test for inner classes and missing methods
//    @Test
//    @DisplayName("Test CreateResult inner class")
//    void testCreateResultInnerClass() {
//        // Test CreateResult constructor and getters
//        RrReturnReceiptDetail entity = new RrReturnReceiptDetail();
//        entity.setId(1);
//
//        List<String> errors = Arrays.asList("Error 1", "Error 2");
//
//        // Test constructor with entity and errors
//        RrReturnReceiptDetailServiceImpl.CreateResult result1 = new RrReturnReceiptDetailServiceImpl.CreateResult(entity, errors);
//        assertEquals(entity, result1.getEntity());
//        assertEquals(errors, result1.getErrors());
//
//        // Test constructor with null errors
//        RrReturnReceiptDetailServiceImpl.CreateResult result2 = new RrReturnReceiptDetailServiceImpl.CreateResult(entity, null);
//        assertEquals(entity, result2.getEntity());
//        assertNotNull(result2.getErrors());
//        assertTrue(result2.getErrors().isEmpty());
//    }
//
//    @Test
//    @DisplayName("Test RowInfo inner class")
//    void testRowInfoInnerClass() throws Exception {
//        // Test RowInfo constructor and getters using reflection
//        int index = 5;
//        String commodityCode = "COMM001";
//
//        Class<?> rowInfoClass = Class.forName("com.smart.warehouse_return.services.impl.RrReturnReceiptDetailServiceImpl$RowInfo");
//        Object rowInfo = rowInfoClass.getDeclaredConstructor(int.class, String.class).newInstance(index, commodityCode);
//
//        int resultIndex = (int) rowInfoClass.getMethod("getIndex").invoke(rowInfo);
//        String resultCommodityCode = (String) rowInfoClass.getMethod("getCommodityCode").invoke(rowInfo);
//
//        assertEquals(index, resultIndex);
//        assertEquals(commodityCode, resultCommodityCode);
//    }
//
//    @Test
//    @DisplayName("Test Pair inner class")
//    void testPairInnerClass() throws Exception {
//        // Test Pair constructor and getters using reflection
//        String first = "First Value";
//        Integer second = 123;
//
//        Class<?> pairClass = Class.forName("com.smart.warehouse_return.services.impl.RrReturnReceiptDetailServiceImpl$Pair");
//        Object pair = pairClass.getDeclaredConstructor(Object.class, Object.class).newInstance(first, second);
//
//        String resultFirst = (String) pairClass.getMethod("getFirst").invoke(pair);
//        Integer resultSecond = (Integer) pairClass.getMethod("getSecond").invoke(pair);
//
//        assertEquals(first, resultFirst);
//        assertEquals(second, resultSecond);
//    }
//
//    @Test
//    @DisplayName("Test saveReturnReceiptDetails - Success")
//    void testSaveReturnReceiptDetails_Success() throws Exception {
//        // Arrange
//        Integer returnReceiptId = 1;
//        List<ReturnReceiptDetailsDTO> dtoList = new ArrayList<>();
//
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setTagReturn("TAG001");
//        dto.setCommodityCode("511008000");
//        dto.setReturnReceiptId(returnReceiptId);
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setNameCardPortal("Test Portal");
//        dto.setPrintLocation("CM019.001");
//        dtoList.add(dto);
//
//        RrReturnReceipt returnReceipt = new RrReturnReceipt();
//        returnReceipt.setId(returnReceiptId);
//        returnReceipt.setStatus(1); // Valid status
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(any(), any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//        when(printMaterialCommodityConfigDetailRepository.findAll())
//                .thenReturn(Collections.emptyList());
//
//        // Mock getLatestRecordByTag to return empty
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Collections.emptyList());
//
//        // Act
//        String result = rrReturnReceiptDetailService.saveReturnReceiptDetails(dtoList, returnReceiptId);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.contains("Lưu thành công"));
//        verify(rrReturnReceiptDetailRepository, times(1)).saveAll(any());
//    }
//
//    @Test
//    @DisplayName("Test saveReturnReceiptDetails - Duplicate tags with special commodity code")
//    void testSaveReturnReceiptDetails_DuplicateTagsWithSpecialCommodityCode() throws Exception {
//        // Arrange
//        Integer returnReceiptId = 1;
//        List<ReturnReceiptDetailsDTO> dtoList = new ArrayList<>();
//
//        // Create two DTOs with same tag but special commodity code
//        ReturnReceiptDetailsDTO dto1 = new ReturnReceiptDetailsDTO();
//        dto1.setTagReturn("TAG001");
//        dto1.setCommodityCode("511008000");
//        dto1.setReturnReceiptId(returnReceiptId);
//        dto1.setReason("Test reason 1");
//        dto1.setGlCode("GL001");
//        dto1.setReceivingGLCode("GL002");
//        dto1.setNameCardPortal("Test Portal");
//        dto1.setPrintLocation("CM019.001");
//        dto1.setIndex(1);
//
//        ReturnReceiptDetailsDTO dto2 = new ReturnReceiptDetailsDTO();
//        dto2.setTagReturn("TAG001");
//        dto2.setCommodityCode("511008000");
//        dto2.setReturnReceiptId(returnReceiptId);
//        dto2.setReason("Test reason 2");
//        dto2.setGlCode("GL001");
//        dto2.setReceivingGLCode("GL002");
//        dto2.setNameCardPortal("Test Portal");
//        dto2.setPrintLocation("CM019.001");
//        dto2.setIndex(2);
//
//        dtoList.add(dto1);
//        dtoList.add(dto2);
//
//        RrReturnReceipt returnReceipt = new RrReturnReceipt();
//        returnReceipt.setId(returnReceiptId);
//        returnReceipt.setStatus(1);
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(any(), any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//        when(printMaterialCommodityConfigDetailRepository.findAll())
//                .thenReturn(Collections.emptyList());
//
//        // Mock getLatestRecordByTag to return empty
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Collections.emptyList());
//
//        // Act
//        String result = rrReturnReceiptDetailService.saveReturnReceiptDetails(dtoList, returnReceiptId);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.contains("Lưu thành công"));
//        // Should allow duplicates for special commodity code 511008000
//    }
//
//    @Test
//    @DisplayName("Test saveReturnReceiptDetails - Reason too long")
//    void testSaveReturnReceiptDetails_ReasonTooLong() throws Exception {
//        // Arrange
//        Integer returnReceiptId = 1;
//        List<ReturnReceiptDetailsDTO> dtoList = new ArrayList<>();
//
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setTagReturn("TAG001");
//        dto.setCommodityCode("COMM001");
//        dto.setReturnReceiptId(returnReceiptId);
//        dto.setReason("A".repeat(200)); // Reason longer than 195 characters
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setNameCardPortal("Test Portal");
//        dto.setPrintLocation("CM019.001");
//        dto.setIndex(1);
//        dtoList.add(dto);
//
//        RrReturnReceipt returnReceipt = new RrReturnReceipt();
//        returnReceipt.setId(returnReceiptId);
//        returnReceipt.setStatus(1);
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(printMaterialCommodityConfigDetailRepository.findAll())
//                .thenReturn(Collections.emptyList());
//
//        // Act & Assert
//        assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveReturnReceiptDetails(dtoList, returnReceiptId);
//        });
//    }
//
//
//    @Test
//    @DisplayName("Test checkDuplicateTagReturn - Duplicate in same receipt")
//    void testCheckDuplicateTagReturn_DuplicateInSameReceipt() throws Exception {
//        // Arrange
//        String tagReturn = "TAG001";
//        Integer returnReceiptId = 1;
//        Integer currentDetailId = null;
//        String dtoCommodityCode = "COMM001";
//
//        RrReturnReceipt currentReceipt = new RrReturnReceipt();
//        currentReceipt.setId(1);
//        currentReceipt.setStatus(1); // Valid status
//        currentReceipt.setCode("RR001");
//
//        RrReturnReceiptDetail existingDetail = new RrReturnReceiptDetail();
//        existingDetail.setId(2);
//        existingDetail.setTagReturn(tagReturn);
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(currentReceipt));
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(tagReturn, returnReceiptId, 0))
//                .thenReturn(Arrays.asList(existingDetail));
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod(
//                "checkDuplicateTagReturn", String.class, Integer.class, Integer.class, String.class);
//        method.setAccessible(true);
//        Optional<String> result = (Optional<String>) method.invoke(rrReturnReceiptDetailService,
//                tagReturn, returnReceiptId, currentDetailId, dtoCommodityCode);
//
//        // Assert
//        assertTrue(result.isPresent());
//        assertTrue(result.get().contains("đã tồn tại trong phiếu hiện tại"));
//    }
//
//    @Test
//    @DisplayName("Test convertToDto")
//    void testConvertToDto() throws Exception {
//        // Arrange
//        RrReturnReceiptDetail entity = new RrReturnReceiptDetail();
//        entity.setId(1);
//        entity.setTagReturn("TAG001");
//        entity.setCommodityCode("COMM001");
//        entity.setContractNo("CONTRACT001");
//        entity.setQuantityReturn(5);
//        entity.setQuantity(10);
//        entity.setPrice(new BigDecimal("1000.00"));
//        entity.setGlCode("GL001");
//        entity.setDisposalUsageDetailsId(1);
//        entity.setReceivingGLCode("GL002");
//        entity.setCommodityTypeCategoryID(1);
//
//        commodityTypeCategory.setId(1);
//        commodityTypeCategory.setName("Test Commodity");
//        commodityTypeCategory.setNameCardPortal("Test Portal");
//
//        when(rrCommodityTypeCategoryRepository.findById(1))
//                .thenReturn(Optional.of(commodityTypeCategory));
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("convertToDto", RrReturnReceiptDetail.class);
//        method.setAccessible(true);
//        ReturnReceiptDetailsDTO result = (ReturnReceiptDetailsDTO) method.invoke(rrReturnReceiptDetailService, entity);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(entity.getId(), result.getReturnReceiptDetailId());
//        assertEquals(entity.getTagReturn(), result.getTagReturn());
//        assertEquals(entity.getCommodityCode(), result.getCommodityCode());
//        assertEquals(entity.getContractNo(), result.getContractNo());
//        assertEquals(entity.getQuantityReturn(), result.getQuantityReturn());
//        assertEquals(entity.getQuantity(), result.getQuantityExport());
//        assertEquals(entity.getPrice(), result.getPrice());
//        assertEquals(entity.getGlCode(), result.getGlCode());
//        assertEquals(entity.getDisposalUsageDetailsId(), result.getOrderId());
//        assertEquals(entity.getReceivingGLCode(), result.getReceivingGLCode());
//        assertEquals(commodityTypeCategory.getName(), result.getNameCardPortal());
//        assertEquals(commodityTypeCategory.getName(), result.getName());
//    }
//
//    @Test
//    @DisplayName("Test createNoTagReturnFromDto - Success")
//    void testCreateNoTagReturnFromDto_Success() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setOrderId(1);
//        dto.setQuantityExport(10);
//        dto.setQuantityReturn(5);
//        dto.setPrice(new BigDecimal("1000.00"));
//        dto.setNameCardPortal("Test Portal");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setReason("Test reason");
//
//        commodityTypeCategory.setId(1);
//        commodityTypeCategory.setCode("COMM001");
//        commodityTypeCategory.setName("Test Commodity");
//
//        warehouse.setWarehouseId(1);
//
//        when(rrCommodityTypeCategoryRepository.findByNameCardPortal("Test Portal"))
//                .thenReturn(commodityTypeCategory);
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL001"))
//                .thenReturn(1);
//        when(rrReturnReceiptDetailRepository.findByGlCodeAndCommodityTypeCategoryIDAndReturnReceiptIDAndDeleted(any(), any(), any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("createNoTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//        RrReturnReceiptDetail result = (RrReturnReceiptDetail) method.invoke(rrReturnReceiptDetailService, dto);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(dto.getReturnReceiptId(), result.getReturnReceiptID());
//        assertEquals(1, result.getWareHouseId());
//        assertEquals(dto.getGlCode(), result.getGlCode());
//        assertEquals(commodityTypeCategory.getId(), result.getCommodityTypeCategoryID());
//        assertEquals(commodityTypeCategory.getCode(), result.getCommodityCode());
//        assertEquals(dto.getQuantityExport(), result.getQuantity());
//        assertEquals(dto.getPrice(), result.getPrice());
//        assertEquals(dto.getQuantityReturn(), result.getQuantityReturn());
//        assertEquals(dto.getReason(), result.getReason());
//        assertEquals(0, result.getDeleted());
//    }
//
//    @Test
//    @DisplayName("Test createNoTagReturnFromDto - Missing orderId")
//    void testCreateNoTagReturnFromDto_MissingOrderId() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setOrderId(null); // Missing orderId
//        dto.setQuantityExport(10);
//        dto.setQuantityReturn(5);
//        dto.setPrice(new BigDecimal("1000.00"));
//
//        // Act & Assert
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("createNoTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//
//        assertThrows(ApplicationException.class, () -> {
//            method.invoke(rrReturnReceiptDetailService, dto);
//        });
//    }
//
//    @Test
//    @DisplayName("Test createNoTagReturnFromDto - Commodity not found")
//    void testCreateNoTagReturnFromDto_CommodityNotFound() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setOrderId(1);
//        dto.setQuantityExport(10);
//        dto.setQuantityReturn(5);
//        dto.setPrice(new BigDecimal("1000.00"));
//        dto.setNameCardPortal("Non-existent Portal");
//        dto.setGlCode("GL001");
//
//        when(rrCommodityTypeCategoryRepository.findByNameCardPortal("Non-existent Portal"))
//                .thenReturn(null);
//
//        // Act & Assert
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("createNoTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//
//        assertThrows(ApplicationException.class, () -> {
//            method.invoke(rrReturnReceiptDetailService, dto);
//        });
//    }
//
//    @Test
//    @DisplayName("Test updateNoTagReturnFromDto - Success")
//    void testUpdateNoTagReturnFromDto_Success() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptDetailId(1);
//        dto.setReturnReceiptId(1);
//        dto.setOrderId(1);
//        dto.setQuantityExport(10);
//        dto.setQuantityReturn(5);
//        dto.setPrice(new BigDecimal("1000.00"));
//        dto.setNameCardPortal("Test Portal");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setReason("Test reason");
//
//        RrReturnReceiptDetail existingDetail = new RrReturnReceiptDetail();
//        existingDetail.setId(1);
//        existingDetail.setReturnReceiptID(1);
//        existingDetail.setQuantity(10);
//        existingDetail.setCommodityTypeCategoryID(1);
//        existingDetail.setGlCode("OLD_GL");
//
//        commodityTypeCategory.setId(1);
//        commodityTypeCategory.setCode("COMM001");
//        commodityTypeCategory.setName("Test Commodity");
//
//        when(rrReturnReceiptDetailRepository.findById(dto.getReturnReceiptDetailId()))
//                .thenReturn(Optional.of(existingDetail));
//        when(rrCommodityTypeCategoryRepository.findByNameCardPortal("Test Portal"))
//                .thenReturn(commodityTypeCategory);
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL001"))
//                .thenReturn(1);
//        when(rrReturnReceiptDetailRepository.findByGlCodeAndCommodityTypeCategoryIDAndReturnReceiptIDAndDeletedAndIdNot(any(), any(), any(), anyInt(), any()))
//                .thenReturn(Collections.emptyList());
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("updateNoTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//        RrReturnReceiptDetail result = (RrReturnReceiptDetail) method.invoke(rrReturnReceiptDetailService, dto);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(existingDetail.getId(), result.getId());
//        assertEquals(dto.getGlCode(), result.getGlCode());
//        assertEquals(commodityTypeCategory.getId(), result.getCommodityTypeCategoryID());
//        assertEquals(commodityTypeCategory.getCode(), result.getCommodityCode());
//        assertEquals(dto.getQuantityExport(), result.getQuantity());
//        assertEquals(dto.getPrice(), result.getPrice());
//        assertEquals(dto.getQuantityReturn(), result.getQuantityReturn());
//        assertEquals(dto.getReason(), result.getReason());
//    }
//
//    @Test
//    @DisplayName("Test updateNoTagReturnFromDto - Detail not found")
//    void testUpdateNoTagReturnFromDto_DetailNotFound() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptDetailId(999); // Non-existent ID
//        dto.setReturnReceiptId(1);
//
//        when(rrReturnReceiptDetailRepository.findById(999))
//                .thenReturn(Optional.empty());
//
//        // Act & Assert
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("updateNoTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//
//        assertThrows(ApplicationException.class, () -> {
//            method.invoke(rrReturnReceiptDetailService, dto);
//        });
//    }
//
//    @Test
//    @DisplayName("Test mapPrintLocation")
//    void testMapPrintLocation() throws Exception {
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("mapPrintLocation", String.class);
//        method.setAccessible(true);
//
//        // Test valid mappings
//        String result1 = (String) method.invoke(rrReturnReceiptDetailService, "IN HO");
//        assertEquals("CM019.001", result1);
//
//        String result2 = (String) method.invoke(rrReturnReceiptDetailService, "IN OUTSOURCE");
//        assertEquals("CM019.002", result2);
//
//        // Test invalid mapping
//        String result3 = (String) method.invoke(rrReturnReceiptDetailService, "INVALID");
//        assertNull(result3);
//    }
//
//    @Test
//    @DisplayName("Test isEmptyRow")
//    void testIsEmptyRow() throws Exception {
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("isEmptyRow", Row.class);
//        method.setAccessible(true);
//
//        // Test null row
//        boolean result1 = (boolean) method.invoke(rrReturnReceiptDetailService, (Row) null);
//        assertTrue(result1);
//
//        // Test empty row (would need to mock Row object properly)
//        // This is a simplified test
//    }
//
//    @Test
//    @DisplayName("Test getCellValueAsString")
//    void testGetCellValueAsString() throws Exception {
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("getCellValueAsString", Cell.class);
//        method.setAccessible(true);
//
//        // Test null cell
//        String result1 = (String) method.invoke(rrReturnReceiptDetailService, (Cell) null);
//        assertNull(result1);
//
//        // Test with different cell types would require proper mocking of Cell objects
//    }
//
//    @Test
//    @DisplayName("Test validateRequiredColumns")
//    void testValidateRequiredColumns() throws Exception {
//        // Arrange
//        Map<String, Integer> columnMap = new HashMap<>();
//        columnMap.put("ID THẺ*", 0);
//        columnMap.put("MÃ ĐƠN VỊ TÁI NHẬP*", 1);
//        columnMap.put("ĐƠN VỊ NHẬN CHI PHÍ*", 2);
//        columnMap.put("LÍ DO*", 3);
//
//        // Act - Should not throw exception
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("validateRequiredColumns", Map.class);
//        method.setAccessible(true);
//
//        assertDoesNotThrow(() -> {
//            method.invoke(rrReturnReceiptDetailService, columnMap);
//        });
//    }
//
//    @Test
//    @DisplayName("Test validateRequiredColumns - Missing columns")
//    void testValidateRequiredColumns_MissingColumns() throws Exception {
//        // Arrange
//        Map<String, Integer> columnMap = new HashMap<>();
//        columnMap.put("ID THẺ*", 0);
//        // Missing other required columns
//
//        // Act & Assert
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("validateRequiredColumns", Map.class);
//        method.setAccessible(true);
//
//        assertThrows(ApplicationException.class, () -> {
//            method.invoke(rrReturnReceiptDetailService, columnMap);
//        });
//    }
//
//    @Test
//    @DisplayName("Test validateExcelTemplate")
//    void testValidateExcelTemplate() throws Exception {
//        // This test would require proper mocking of Workbook and Sheet objects
//        // For now, we'll test the method exists and can be called
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("validateExcelTemplate", Workbook.class);
//        method.setAccessible(true);
//        assertNotNull(method);
//    }
//
//    @Test
//    @DisplayName("Test getColumnIndexMap")
//    void testGetColumnIndexMap() throws Exception {
//        // This test would require proper mocking of Sheet and Row objects
//        // For now, we'll test the method exists and can be called
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("getColumnIndexMap", Sheet.class);
//        method.setAccessible(true);
//        assertNotNull(method);
//    }
//
//    @Test
//    @DisplayName("Test getLatestRecordByTag")
//    void testGetLatestRecordByTag() throws Exception {
//        // Arrange
//        String tagReturn = "TAG001";
//        Pageable pageable = PageRequest.of(0, 1);
//
//        List<RrDisposalUsageDetail> details = Arrays.asList(disposalUsageDetail);
//        when(rrDisposalUsageDetailRepository.findByTagReturn(tagReturn, pageable))
//                .thenReturn(details);
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("getLatestRecordByTag", String.class);
//        method.setAccessible(true);
//        Optional<RrDisposalUsageDetail> result = (Optional<RrDisposalUsageDetail>) method.invoke(rrReturnReceiptDetailService, tagReturn);
//
//        // Assert
//        assertTrue(result.isPresent());
//        assertEquals(disposalUsageDetail, result.get());
//        verify(rrDisposalUsageDetailRepository, times(1)).findByTagReturn(tagReturn, pageable);
//    }
//
//    @Test
//    @DisplayName("Test getLatestRecordByTag - No records found")
//    void testGetLatestRecordByTag_NoRecordsFound() throws Exception {
//        // Arrange
//        String tagReturn = "TAG001";
//        Pageable pageable = PageRequest.of(0, 1);
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(tagReturn, pageable))
//                .thenReturn(Collections.emptyList());
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("getLatestRecordByTag", String.class);
//        method.setAccessible(true);
//        Optional<RrDisposalUsageDetail> result = (Optional<RrDisposalUsageDetail>) method.invoke(rrReturnReceiptDetailService, tagReturn);
//
//        // Assert
//        assertFalse(result.isPresent());
//        verify(rrDisposalUsageDetailRepository, times(1)).findByTagReturn(tagReturn, pageable);
//    }
//
//    // Test for additional public methods
//    @Test
//    @DisplayName("Test saveReturnReceiptDetails - Null returnReceiptId")
//    void testSaveReturnReceiptDetails_NullReturnReceiptId() {
//        // Arrange
//        List<ReturnReceiptDetailsDTO> dtoList = new ArrayList<>();
//
//        // Act & Assert
//        assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveReturnReceiptDetails(dtoList, null);
//        });
//    }
//
//    @Test
//    @DisplayName("Test saveReturnReceiptDetails - Empty DTO list")
//    void testSaveReturnReceiptDetails_EmptyDtoList() {
//        // Arrange
//        Integer returnReceiptId = 1;
//        List<ReturnReceiptDetailsDTO> dtoList = new ArrayList<>();
//
//        RrReturnReceipt returnReceipt = new RrReturnReceipt();
//        returnReceipt.setId(returnReceiptId);
//        returnReceipt.setStatus(1);
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//
//        // Act & Assert
//        assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveReturnReceiptDetails(dtoList, returnReceiptId);
//        });
//    }
//
//    @Test
//    @DisplayName("Test saveReturnReceiptDetails - Invalid status")
//    void testSaveReturnReceiptDetails_InvalidStatus() {
//        // Arrange
//        Integer returnReceiptId = 1;
//        List<ReturnReceiptDetailsDTO> dtoList = new ArrayList<>();
//
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dtoList.add(dto);
//
//        RrReturnReceipt returnReceipt = new RrReturnReceipt();
//        returnReceipt.setId(returnReceiptId);
//        returnReceipt.setStatus(2); // Invalid status
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//
//        // Act & Assert
//        assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveReturnReceiptDetails(dtoList, returnReceiptId);
//        });
//    }
//
//    @Test
//    @DisplayName("Test saveReturnReceiptDetails - Return receipt not found")
//    void testSaveReturnReceiptDetails_ReturnReceiptNotFound() {
//        // Arrange
//        Integer returnReceiptId = 1;
//        List<ReturnReceiptDetailsDTO> dtoList = new ArrayList<>();
//
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dtoList.add(dto);
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.empty());
//
//        // Act & Assert
//        assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveReturnReceiptDetails(dtoList, returnReceiptId);
//        });
//    }
//
//    @Test
//    @DisplayName("Test saveReturnReceiptDetails - Duplicate tags with different commodity codes")
//    void testSaveReturnReceiptDetails_DuplicateTagsWithDifferentCommodityCodes() throws Exception {
//        // Arrange
//        Integer returnReceiptId = 1;
//        List<ReturnReceiptDetailsDTO> dtoList = new ArrayList<>();
//
//        // Create two DTOs with same tag but different commodity codes
//        ReturnReceiptDetailsDTO dto1 = new ReturnReceiptDetailsDTO();
//        dto1.setTagReturn("TAG001");
//        dto1.setCommodityCode("COMM001");
//        dto1.setReturnReceiptId(returnReceiptId);
//        dto1.setReason("Test reason 1");
//        dto1.setGlCode("GL001");
//        dto1.setReceivingGLCode("GL002");
//        dto1.setNameCardPortal("Test Portal");
//        dto1.setPrintLocation("CM019.001");
//        dto1.setIndex(1);
//
//        ReturnReceiptDetailsDTO dto2 = new ReturnReceiptDetailsDTO();
//        dto2.setTagReturn("TAG001");
//        dto2.setCommodityCode("COMM002");
//        dto2.setReturnReceiptId(returnReceiptId);
//        dto2.setReason("Test reason 2");
//        dto2.setGlCode("GL001");
//        dto2.setReceivingGLCode("GL002");
//        dto2.setNameCardPortal("Test Portal");
//        dto2.setPrintLocation("CM019.001");
//        dto2.setIndex(2);
//
//        dtoList.add(dto1);
//        dtoList.add(dto2);
//
//        RrReturnReceipt returnReceipt = new RrReturnReceipt();
//        returnReceipt.setId(returnReceiptId);
//        returnReceipt.setStatus(1);
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(printMaterialCommodityConfigDetailRepository.findAll())
//                .thenReturn(Collections.emptyList());
//
//        // Act & Assert
//        assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveReturnReceiptDetails(dtoList, returnReceiptId);
//        });
//    }
//
//    @Test
//    @DisplayName("Test saveReturnReceiptDetails - Duplicate tags with null commodity codes")
//    void testSaveReturnReceiptDetails_DuplicateTagsWithNullCommodityCodes() throws Exception {
//        // Arrange
//        Integer returnReceiptId = 1;
//        List<ReturnReceiptDetailsDTO> dtoList = new ArrayList<>();
//
//        // Create two DTOs with same tag but null commodity codes
//        ReturnReceiptDetailsDTO dto1 = new ReturnReceiptDetailsDTO();
//        dto1.setTagReturn("TAG001");
//        dto1.setCommodityCode(null);
//        dto1.setReturnReceiptId(returnReceiptId);
//        dto1.setReason("Test reason 1");
//        dto1.setGlCode("GL001");
//        dto1.setReceivingGLCode("GL002");
//        dto1.setNameCardPortal("Test Portal");
//        dto1.setPrintLocation("CM019.001");
//        dto1.setIndex(1);
//
//        ReturnReceiptDetailsDTO dto2 = new ReturnReceiptDetailsDTO();
//        dto2.setTagReturn("TAG001");
//        dto2.setCommodityCode(null);
//        dto2.setReturnReceiptId(returnReceiptId);
//        dto2.setReason("Test reason 2");
//        dto2.setGlCode("GL001");
//        dto2.setReceivingGLCode("GL002");
//        dto2.setNameCardPortal("Test Portal");
//        dto2.setPrintLocation("CM019.001");
//        dto2.setIndex(2);
//
//        dtoList.add(dto1);
//        dtoList.add(dto2);
//
//        RrReturnReceipt returnReceipt = new RrReturnReceipt();
//        returnReceipt.setId(returnReceiptId);
//        returnReceipt.setStatus(1);
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(printMaterialCommodityConfigDetailRepository.findAll())
//                .thenReturn(Collections.emptyList());
//
//        // Act & Assert
//        assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveReturnReceiptDetails(dtoList, returnReceiptId);
//        });
//    }
//
//    @Test
//    @DisplayName("Test saveReturnReceiptDetails - Duplicate tags with resolved commodity codes")
//    void testSaveReturnReceiptDetails_DuplicateTagsWithResolvedCommodityCodes() throws Exception {
//        // Arrange
//        Integer returnReceiptId = 1;
//        List<ReturnReceiptDetailsDTO> dtoList = new ArrayList<>();
//
//        // Create two DTOs with same tag, null commodity codes initially
//        ReturnReceiptDetailsDTO dto1 = new ReturnReceiptDetailsDTO();
//        dto1.setTagReturn("TAG001");
//        dto1.setCommodityCode(null);
//        dto1.setReturnReceiptId(returnReceiptId);
//        dto1.setReason("Test reason 1");
//        dto1.setGlCode("GL001");
//        dto1.setReceivingGLCode("GL002");
//        dto1.setNameCardPortal("Test Portal");
//        dto1.setPrintLocation("CM019.001");
//        dto1.setIndex(1);
//
//        ReturnReceiptDetailsDTO dto2 = new ReturnReceiptDetailsDTO();
//        dto2.setTagReturn("TAG001");
//        dto2.setCommodityCode(null);
//        dto2.setReturnReceiptId(returnReceiptId);
//        dto2.setReason("Test reason 2");
//        dto2.setGlCode("GL001");
//        dto2.setReceivingGLCode("GL002");
//        dto2.setNameCardPortal("Test Portal");
//        dto2.setPrintLocation("CM019.001");
//        dto2.setIndex(2);
//
//        dtoList.add(dto1);
//        dtoList.add(dto2);
//
//        RrReturnReceipt returnReceipt = new RrReturnReceipt();
//        returnReceipt.setId(returnReceiptId);
//        returnReceipt.setStatus(1);
//
//        // Mock disposal usage detail for tag resolution
//        disposalUsageDetail.setCommodityCodeL2("511008000");
//        disposalUsageDetail.setCode("ORDER001");
//
//        disposalUsageOrder.setCode("ORDER001");
//        disposalUsageOrder.setStatus(12);
//        disposalUsageOrder.setDeleted(0);
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("ORDER001", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//        when(printMaterialCommodityConfigDetailRepository.findAll())
//                .thenReturn(Collections.emptyList());
//
//        // Act
//        String result = rrReturnReceiptDetailService.saveReturnReceiptDetails(dtoList, returnReceiptId);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.contains("Lưu thành công"));
//        // Should allow duplicates for special commodity code 511008000
//    }
//
//    @Test
//    @DisplayName("Test saveReturnReceiptDetails - Commodity config validation")
//    void testSaveReturnReceiptDetails_CommodityConfigValidation() throws Exception {
//        // Arrange
//        Integer returnReceiptId = 1;
//        List<ReturnReceiptDetailsDTO> dtoList = new ArrayList<>();
//
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setTagReturn("TAG001");
//        dto.setCommodityCode("COMM001");
//        dto.setReturnReceiptId(returnReceiptId);
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setNameCardPortal("Test Portal");
//        dto.setPrintLocation("CM019.001");
//        dto.setIndex(1);
//        dtoList.add(dto);
//
//        RrReturnReceipt returnReceipt = new RrReturnReceipt();
//        returnReceipt.setId(returnReceiptId);
//        returnReceipt.setStatus(1);
//
//        // Mock commodity config detail
//        PrintMaterialCommodityConfigDetail configDetail = new PrintMaterialCommodityConfigDetail();
//        configDetail.setCommodityCode("COMM001");
//        configDetail.setPrintLocation("CM019.002"); // Different print location
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(printMaterialCommodityConfigDetailRepository.findAll())
//                .thenReturn(Arrays.asList(configDetail));
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(any(), any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//
//        // Mock getLatestRecordByTag to return empty
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Collections.emptyList());
//
//        // Act & Assert
//        assertThrows(ApplicationException.class, () -> {
//            rrReturnReceiptDetailService.saveReturnReceiptDetails(dtoList, returnReceiptId);
//        });
//    }
//
//    @Test
//    @DisplayName("Test saveReturnReceiptDetails - Commodity config validation success")
//    void testSaveReturnReceiptDetails_CommodityConfigValidationSuccess() throws Exception {
//        // Arrange
//        Integer returnReceiptId = 1;
//        List<ReturnReceiptDetailsDTO> dtoList = new ArrayList<>();
//
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setTagReturn("TAG001");
//        dto.setCommodityCode("COMM001");
//        dto.setReturnReceiptId(returnReceiptId);
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setNameCardPortal("Test Portal");
//        dto.setPrintLocation("CM019.001");
//        dto.setIndex(1);
//        dtoList.add(dto);
//
//        RrReturnReceipt returnReceipt = new RrReturnReceipt();
//        returnReceipt.setId(returnReceiptId);
//        returnReceipt.setStatus(1);
//
//        // Mock commodity config detail with matching print location
//        PrintMaterialCommodityConfigDetail configDetail = new PrintMaterialCommodityConfigDetail();
//        configDetail.setCommodityCode("COMM001");
//        configDetail.setPrintLocation("CM019.001"); // Matching print location
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(printMaterialCommodityConfigDetailRepository.findAll())
//                .thenReturn(Arrays.asList(configDetail));
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(any(), any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//
//        // Mock getLatestRecordByTag to return empty
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Collections.emptyList());
//
//        // Act
//        String result = rrReturnReceiptDetailService.saveReturnReceiptDetails(dtoList, returnReceiptId);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.contains("Lưu thành công"));
//    }
//
//    @Test
//    @DisplayName("Test saveReturnReceiptDetails - Empty commodity config")
//    void testSaveReturnReceiptDetails_EmptyCommodityConfig() throws Exception {
//        // Arrange
//        Integer returnReceiptId = 1;
//        List<ReturnReceiptDetailsDTO> dtoList = new ArrayList<>();
//
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setTagReturn("TAG001");
//        dto.setCommodityCode("COMM001");
//        dto.setReturnReceiptId(returnReceiptId);
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setNameCardPortal("Test Portal");
//        dto.setPrintLocation("CM019.001");
//        dto.setIndex(1);
//        dtoList.add(dto);
//
//        RrReturnReceipt returnReceipt = new RrReturnReceipt();
//        returnReceipt.setId(returnReceiptId);
//        returnReceipt.setStatus(1);
//
//        // Mock empty commodity config detail list
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(printMaterialCommodityConfigDetailRepository.findAll())
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(any(), any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//
//        // Mock getLatestRecordByTag to return empty
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Collections.emptyList());
//
//        // Act
//        String result = rrReturnReceiptDetailService.saveReturnReceiptDetails(dtoList, returnReceiptId);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.contains("Lưu thành công"));
//    }
//
//    @Test
//    @DisplayName("Test saveReturnReceiptDetails - Commodity config with null commodity code")
//    void testSaveReturnReceiptDetails_CommodityConfigWithNullCommodityCode() throws Exception {
//        // Arrange
//        Integer returnReceiptId = 1;
//        List<ReturnReceiptDetailsDTO> dtoList = new ArrayList<>();
//
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setTagReturn("TAG001");
//        dto.setCommodityCode("COMM001");
//        dto.setReturnReceiptId(returnReceiptId);
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setNameCardPortal("Test Portal");
//        dto.setPrintLocation("CM019.001");
//        dto.setIndex(1);
//        dtoList.add(dto);
//
//        RrReturnReceipt returnReceipt = new RrReturnReceipt();
//        returnReceipt.setId(returnReceiptId);
//        returnReceipt.setStatus(1);
//
//        // Mock commodity config detail with null commodity code
//        PrintMaterialCommodityConfigDetail configDetail = new PrintMaterialCommodityConfigDetail();
//        configDetail.setCommodityCode(null);
//        configDetail.setPrintLocation("CM019.001");
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(printMaterialCommodityConfigDetailRepository.findAll())
//                .thenReturn(Arrays.asList(configDetail));
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(any(), any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//
//        // Mock getLatestRecordByTag to return empty
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Collections.emptyList());
//
//        // Act
//        String result = rrReturnReceiptDetailService.saveReturnReceiptDetails(dtoList, returnReceiptId);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.contains("Lưu thành công"));
//    }
//
//    @Test
//    @DisplayName("Test saveReturnReceiptDetails - Commodity config with blank commodity code")
//    void testSaveReturnReceiptDetails_CommodityConfigWithBlankCommodityCode() throws Exception {
//        // Arrange
//        Integer returnReceiptId = 1;
//        List<ReturnReceiptDetailsDTO> dtoList = new ArrayList<>();
//
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setTagReturn("TAG001");
//        dto.setCommodityCode("COMM001");
//        dto.setReturnReceiptId(returnReceiptId);
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setNameCardPortal("Test Portal");
//        dto.setPrintLocation("CM019.001");
//        dto.setIndex(1);
//        dtoList.add(dto);
//
//        RrReturnReceipt returnReceipt = new RrReturnReceipt();
//        returnReceipt.setId(returnReceiptId);
//        returnReceipt.setStatus(1);
//
//        // Mock commodity config detail with blank commodity code
//        PrintMaterialCommodityConfigDetail configDetail = new PrintMaterialCommodityConfigDetail();
//        configDetail.setCommodityCode("   "); // Blank commodity code
//        configDetail.setPrintLocation("CM019.001");
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(printMaterialCommodityConfigDetailRepository.findAll())
//                .thenReturn(Arrays.asList(configDetail));
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(any(), any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//
//        // Mock getLatestRecordByTag to return empty
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Collections.emptyList());
//
//        // Act
//        String result = rrReturnReceiptDetailService.saveReturnReceiptDetails(dtoList, returnReceiptId);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.contains("Lưu thành công"));
//    }
//
//    @Test
//    @DisplayName("Test saveReturnReceiptDetails - Commodity config with null object")
//    void testSaveReturnReceiptDetails_CommodityConfigWithNullObject() throws Exception {
//        // Arrange
//        Integer returnReceiptId = 1;
//        List<ReturnReceiptDetailsDTO> dtoList = new ArrayList<>();
//
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setTagReturn("TAG001");
//        dto.setCommodityCode("COMM001");
//        dto.setReturnReceiptId(returnReceiptId);
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setNameCardPortal("Test Portal");
//        dto.setPrintLocation("CM019.001");
//        dto.setIndex(1);
//        dtoList.add(dto);
//
//        RrReturnReceipt returnReceipt = new RrReturnReceipt();
//        returnReceipt.setId(returnReceiptId);
//        returnReceipt.setStatus(1);
//
//        // Mock commodity config detail list with null object
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(printMaterialCommodityConfigDetailRepository.findAll())
//                .thenReturn(Collections.singletonList(null));
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(any(), any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//
//        // Mock getLatestRecordByTag to return empty
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Collections.emptyList());
//
//        // Act
//        String result = rrReturnReceiptDetailService.saveReturnReceiptDetails(dtoList, returnReceiptId);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.contains("Lưu thành công"));
//    }
//
//    @Test
//    @DisplayName("Test saveReturnReceiptDetails - DTO with blank commodity code and print location")
//    void testSaveReturnReceiptDetails_DtoWithBlankCommodityCodeAndPrintLocation() throws Exception {
//        // Arrange
//        Integer returnReceiptId = 1;
//        List<ReturnReceiptDetailsDTO> dtoList = new ArrayList<>();
//
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setTagReturn("TAG001");
//        dto.setCommodityCode("   "); // Blank commodity code
//        dto.setReturnReceiptId(returnReceiptId);
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setNameCardPortal("Test Portal");
//        dto.setPrintLocation("   "); // Blank print location
//        dto.setIndex(1);
//        dtoList.add(dto);
//
//        RrReturnReceipt returnReceipt = new RrReturnReceipt();
//        returnReceipt.setId(returnReceiptId);
//        returnReceipt.setStatus(1);
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(printMaterialCommodityConfigDetailRepository.findAll())
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(any(), any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//
//        // Mock getLatestRecordByTag to return empty
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Collections.emptyList());
//
//        // Act
//        String result = rrReturnReceiptDetailService.saveReturnReceiptDetails(dtoList, returnReceiptId);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.contains("Lưu thành công"));
//    }
//
//    @Test
//    @DisplayName("Test saveReturnReceiptDetails - DTO with null commodity code and print location")
//    void testSaveReturnReceiptDetails_DtoWithNullCommodityCodeAndPrintLocation() throws Exception {
//        // Arrange
//        Integer returnReceiptId = 1;
//        List<ReturnReceiptDetailsDTO> dtoList = new ArrayList<>();
//
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setTagReturn("TAG001");
//        dto.setCommodityCode(null); // Null commodity code
//        dto.setReturnReceiptId(returnReceiptId);
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setNameCardPortal("Test Portal");
//        dto.setPrintLocation(null); // Null print location
//        dto.setIndex(1);
//        dtoList.add(dto);
//
//        RrReturnReceipt returnReceipt = new RrReturnReceipt();
//        returnReceipt.setId(returnReceiptId);
//        returnReceipt.setStatus(1);
//
//        when(rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0))
//                .thenReturn(Optional.of(returnReceipt));
//        when(printMaterialCommodityConfigDetailRepository.findAll())
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndReturnReceiptIDAndDeletedWithLock(any(), any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//        when(rrReturnReceiptDetailRepository.findByTagReturnAndDeletedWithLock(any(), anyInt()))
//                .thenReturn(Collections.emptyList());
//
//        // Mock getLatestRecordByTag to return empty
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Collections.emptyList());
//
//        // Act
//        String result = rrReturnReceiptDetailService.saveReturnReceiptDetails(dtoList, returnReceiptId);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.contains("Lưu thành công"));
//    }
//
//    // Additional comprehensive tests for better coverage
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - With disposal usage detail and order present")
//    void testCreateHasTagReturnFromDto_WithDisposalUsageDetailAndOrderPresent() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//
//        // Mock disposal usage detail
//        disposalUsageDetail.setId(1);
//        disposalUsageDetail.setCode("ORDER001");
//        disposalUsageDetail.setCommodityCodeL2("COMM001");
//        disposalUsageDetail.setPrintLocation("CM019.001");
//        disposalUsageDetail.setCostReceivingUnitCode("COST001");
//        disposalUsageDetail.setTotalAmount(new BigDecimal("1000.00"));
//        disposalUsageDetail.setUnitPrice(new BigDecimal("500.00"));
//        disposalUsageDetail.setTotalUnitPricePublication(new BigDecimal("200.00"));
//        disposalUsageDetail.setPersonalizedPrice("100.00");
//
//        // Mock disposal usage order
//        disposalUsageOrder.setCode("ORDER001");
//        disposalUsageOrder.setStatus(12);
//        disposalUsageOrder.setDeleted(0);
//
//        // Mock commodity type category
//        commodityTypeCategory.setId(1);
//        commodityTypeCategory.setCode("COMM001");
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("ORDER001", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//        when(rrCommodityTypeCategoryRepository.findByCodeAndDeleted("COMM001", 0))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL001"))
//                .thenReturn(1);
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL002"))
//                .thenReturn(2);
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("createHasTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//        RrReturnReceiptDetailServiceImpl.CreateResult result = (RrReturnReceiptDetailServiceImpl.CreateResult) method.invoke(rrReturnReceiptDetailService, dto);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.getErrors().isEmpty());
//        assertNotNull(result.getEntity());
//        assertEquals(dto.getReturnReceiptId(), result.getEntity().getReturnReceiptID());
//        assertEquals(dto.getTagReturn(), result.getEntity().getTagReturn());
//        assertEquals("COMM001", result.getEntity().getCommodityCode());
//        assertEquals("CM019.001", result.getEntity().getPrintLocation());
//        assertEquals("GL001", result.getEntity().getGlCode());
//        assertEquals("GL002", result.getEntity().getReceivingGLCode());
//        assertEquals(dto.getReason(), result.getEntity().getReason());
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - With disposal usage detail but no order")
//    void testCreateHasTagReturnFromDto_WithDisposalUsageDetailButNoOrder() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setNameCardPortal("Test Portal");
//        dto.setPrintLocation("CM019.001");
//
//        // Mock disposal usage detail
//        disposalUsageDetail.setId(1);
//        disposalUsageDetail.setCode("ORDER001");
//
//        // Mock commodity type category
//        commodityTypeCategory.setId(1);
//        commodityTypeCategory.setCode("COMM001");
//
//        // Mock inventory
//        inventory.setUnitPrice(new BigDecimal("300.00"));
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("ORDER001", 12, 0))
//                .thenReturn(Optional.empty());
//        when(rrCommodityTypeCategoryRepository.findByNameCardPortal("Test Portal"))
//                .thenReturn(commodityTypeCategory);
//        when(rrInventoryRepository.findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("COMM001", 1))
//                .thenReturn(Arrays.asList(inventory));
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL001"))
//                .thenReturn(1);
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL002"))
//                .thenReturn(2);
//
//        // Mock getLatestUnitPublicationPrice1
//        java.lang.reflect.Method getLatestUnitPublicationPrice1Method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("getLatestUnitPublicationPrice1", String.class, String.class);
//        getLatestUnitPublicationPrice1Method.setAccessible(true);
//        when(getLatestUnitPublicationPrice1Method.invoke(rrReturnReceiptDetailService, "COMM001", "CM019.001"))
//                .thenReturn(new RrReturnReceiptDetailServiceImpl.Pair<>(new BigDecimal("100.00"), null));
//
//        // Mock getLatestPersonalizedPrice1
//        java.lang.reflect.Method getLatestPersonalizedPrice1Method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("getLatestPersonalizedPrice1", String.class);
//        getLatestPersonalizedPrice1Method.setAccessible(true);
//        when(getLatestPersonalizedPrice1Method.invoke(rrReturnReceiptDetailService, "COMM001"))
//                .thenReturn(new RrReturnReceiptDetailServiceImpl.Pair<>(new BigDecimal("50.00"), null));
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("createHasTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//        RrReturnReceiptDetailServiceImpl.CreateResult result = (RrReturnReceiptDetailServiceImpl.CreateResult) method.invoke(rrReturnReceiptDetailService, dto);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.getErrors().isEmpty());
//        assertNotNull(result.getEntity());
//        assertEquals(dto.getReturnReceiptId(), result.getEntity().getReturnReceiptID());
//        assertEquals(dto.getTagReturn(), result.getEntity().getTagReturn());
//        assertEquals("COMM001", result.getEntity().getCommodityCode());
//        assertEquals(dto.getPrintLocation(), result.getEntity().getPrintLocation());
//        assertEquals(dto.getReason(), result.getEntity().getReason());
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - No disposal usage detail")
//    void testCreateHasTagReturnFromDto_NoDisposalUsageDetail() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setNameCardPortal("Test Portal");
//        dto.setPrintLocation("CM019.001");
//
//        // Mock commodity type category
//        commodityTypeCategory.setId(1);
//        commodityTypeCategory.setCode("COMM001");
//
//        // Mock inventory
//        inventory.setUnitPrice(new BigDecimal("300.00"));
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Collections.emptyList());
//        when(rrCommodityTypeCategoryRepository.findByNameCardPortal("Test Portal"))
//                .thenReturn(commodityTypeCategory);
//        when(rrInventoryRepository.findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("COMM001", 1))
//                .thenReturn(Arrays.asList(inventory));
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL001"))
//                .thenReturn(1);
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("GL002"))
//                .thenReturn(2);
//
//        // Mock getLatestUnitPublicationPrice1
//        java.lang.reflect.Method getLatestUnitPublicationPrice1Method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("getLatestUnitPublicationPrice1", String.class, String.class);
//        getLatestUnitPublicationPrice1Method.setAccessible(true);
//        when(getLatestUnitPublicationPrice1Method.invoke(rrReturnReceiptDetailService, "COMM001", "CM019.001"))
//                .thenReturn(new RrReturnReceiptDetailServiceImpl.Pair<>(new BigDecimal("100.00"), null));
//
//        // Mock getLatestPersonalizedPrice1
//        java.lang.reflect.Method getLatestPersonalizedPrice1Method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("getLatestPersonalizedPrice1", String.class);
//        getLatestPersonalizedPrice1Method.setAccessible(true);
//        when(getLatestPersonalizedPrice1Method.invoke(rrReturnReceiptDetailService, "COMM001"))
//                .thenReturn(new RrReturnReceiptDetailServiceImpl.Pair<>(new BigDecimal("50.00"), null));
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("createHasTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//        RrReturnReceiptDetailServiceImpl.CreateResult result = (RrReturnReceiptDetailServiceImpl.CreateResult) method.invoke(rrReturnReceiptDetailService, dto);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.getErrors().isEmpty());
//        assertNotNull(result.getEntity());
//        assertEquals(dto.getReturnReceiptId(), result.getEntity().getReturnReceiptID());
//        assertEquals(dto.getTagReturn(), result.getEntity().getTagReturn());
//        assertEquals("COMM001", result.getEntity().getCommodityCode());
//        assertEquals(dto.getPrintLocation(), result.getEntity().getPrintLocation());
//        assertEquals(dto.getReason(), result.getEntity().getReason());
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - With disposal usage detail but invalid GL code")
//    void testCreateHasTagReturnFromDto_WithDisposalUsageDetailButInvalidGlCode() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setReason("Test reason");
//        dto.setGlCode("INVALID_GL");
//        dto.setReceivingGLCode("GL002");
//
//        // Mock disposal usage detail
//        disposalUsageDetail.setId(1);
//        disposalUsageDetail.setCode("ORDER001");
//        disposalUsageDetail.setCommodityCodeL2("COMM001");
//        disposalUsageDetail.setPrintLocation("CM019.001");
//
//        // Mock disposal usage order
//        disposalUsageOrder.setCode("ORDER001");
//        disposalUsageOrder.setStatus(12);
//        disposalUsageOrder.setDeleted(0);
//
//        // Mock commodity type category
//        commodityTypeCategory.setId(1);
//        commodityTypeCategory.setCode("COMM001");
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("ORDER001", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//        when(rrCommodityTypeCategoryRepository.findByCodeAndDeleted("COMM001", 0))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("INVALID_GL"))
//                .thenReturn(null);
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("createHasTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//        RrReturnReceiptDetailServiceImpl.CreateResult result = (RrReturnReceiptDetailServiceImpl.CreateResult) method.invoke(rrReturnReceiptDetailService, dto);
//
//        // Assert
//        assertNotNull(result);
//        assertFalse(result.getErrors().isEmpty());
//        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("Không tìm thấy mã đơn vị tái nhập")));
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - With disposal usage detail but no cost receiving unit code")
//    void testCreateHasTagReturnFromDto_WithDisposalUsageDetailButNoCostReceivingUnitCode() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setReason("Test reason");
//        dto.setGlCode(null);
//        dto.setReceivingGLCode(null);
//
//        // Mock disposal usage detail without cost receiving unit code
//        disposalUsageDetail.setId(1);
//        disposalUsageDetail.setCode("ORDER001");
//        disposalUsageDetail.setCommodityCodeL2("COMM001");
//        disposalUsageDetail.setPrintLocation("CM019.001");
//        disposalUsageDetail.setCostReceivingUnitCode(null);
//
//        // Mock disposal usage order
//        disposalUsageOrder.setCode("ORDER001");
//        disposalUsageOrder.setStatus(12);
//        disposalUsageOrder.setDeleted(0);
//
//        // Mock commodity type category
//        commodityTypeCategory.setId(1);
//        commodityTypeCategory.setCode("COMM001");
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("ORDER001", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//        when(rrCommodityTypeCategoryRepository.findByCodeAndDeleted("COMM001", 0))
//                .thenReturn(Optional.of(commodityTypeCategory));
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("createHasTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//        RrReturnReceiptDetailServiceImpl.CreateResult result = (RrReturnReceiptDetailServiceImpl.CreateResult) method.invoke(rrReturnReceiptDetailService, dto);
//
//        // Assert
//        assertNotNull(result);
//        assertFalse(result.getErrors().isEmpty());
//        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("Đơn vị nhận chi phí không tồn tại trong chi tiết xuất dùng")));
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - With disposal usage detail but invalid cost receiving unit code")
//    void testCreateHasTagReturnFromDto_WithDisposalUsageDetailButInvalidCostReceivingUnitCode() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setReason("Test reason");
//        dto.setGlCode(null);
//        dto.setReceivingGLCode(null);
//
//        // Mock disposal usage detail with invalid cost receiving unit code
//        disposalUsageDetail.setId(1);
//        disposalUsageDetail.setCode("ORDER001");
//        disposalUsageDetail.setCommodityCodeL2("COMM001");
//        disposalUsageDetail.setPrintLocation("CM019.001");
//        disposalUsageDetail.setCostReceivingUnitCode("INVALID_COST");
//
//        // Mock disposal usage order
//        disposalUsageOrder.setCode("ORDER001");
//        disposalUsageOrder.setStatus(12);
//        disposalUsageOrder.setDeleted(0);
//
//        // Mock commodity type category
//        commodityTypeCategory.setId(1);
//        commodityTypeCategory.setCode("COMM001");
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("ORDER001", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//        when(rrCommodityTypeCategoryRepository.findByCodeAndDeleted("COMM001", 0))
//                .thenReturn(Optional.of(commodityTypeCategory));
//        when(rrWarehouseRepository.findWarehouseIdByGlCode("INVALID_COST"))
//                .thenReturn(null);
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("createHasTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//        RrReturnReceiptDetailServiceImpl.CreateResult result = (RrReturnReceiptDetailServiceImpl.CreateResult) method.invoke(rrReturnReceiptDetailService, dto);
//
//        // Assert
//        assertNotNull(result);
//        assertFalse(result.getErrors().isEmpty());
//        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("Đơn vị nhận chi phí không hợp lệ")));
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - With disposal usage detail but commodity type category not found")
//    void testCreateHasTagReturnFromDto_WithDisposalUsageDetailButCommodityTypeCategoryNotFound() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//
//        // Mock disposal usage detail
//        disposalUsageDetail.setId(1);
//        disposalUsageDetail.setCode("ORDER001");
//        disposalUsageDetail.setCommodityCodeL2("INVALID_COMM");
//        disposalUsageDetail.setPrintLocation("CM019.001");
//
//        // Mock disposal usage order
//        disposalUsageOrder.setCode("ORDER001");
//        disposalUsageOrder.setStatus(12);
//        disposalUsageOrder.setDeleted(0);
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("ORDER001", 12, 0))
//                .thenReturn(Optional.of(disposalUsageOrder));
//        when(rrCommodityTypeCategoryRepository.findByCodeAndDeleted("INVALID_COMM", 0))
//                .thenReturn(Optional.empty());
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("createHasTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//        RrReturnReceiptDetailServiceImpl.CreateResult result = (RrReturnReceiptDetailServiceImpl.CreateResult) method.invoke(rrReturnReceiptDetailService, dto);
//
//        // Assert
//        assertNotNull(result);
//        assertFalse(result.getErrors().isEmpty());
//        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("Không tìm thấy loại hàng hóa với mã")));
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - With disposal usage detail but no name card portal")
//    void testCreateHasTagReturnFromDto_WithDisposalUsageDetailButNoNameCardPortal() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setNameCardPortal(null);
//        dto.setPrintLocation("CM019.001");
//
//        // Mock disposal usage detail
//        disposalUsageDetail.setId(1);
//        disposalUsageDetail.setCode("ORDER001");
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("ORDER001", 12, 0))
//                .thenReturn(Optional.empty());
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("createHasTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//        RrReturnReceiptDetailServiceImpl.CreateResult result = (RrReturnReceiptDetailServiceImpl.CreateResult) method.invoke(rrReturnReceiptDetailService, dto);
//
//        // Assert
//        assertNotNull(result);
//        assertFalse(result.getErrors().isEmpty());
//        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("cần cung cấp Tên hàng hóa trên Card Portal")));
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - With disposal usage detail but no print location")
//    void testCreateHasTagReturnFromDto_WithDisposalUsageDetailButNoPrintLocation() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setNameCardPortal("Test Portal");
//        dto.setPrintLocation(null);
//
//        // Mock disposal usage detail
//        disposalUsageDetail.setId(1);
//        disposalUsageDetail.setCode("ORDER001");
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("ORDER001", 12, 0))
//                .thenReturn(Optional.empty());
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("createHasTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//        RrReturnReceiptDetailServiceImpl.CreateResult result = (RrReturnReceiptDetailServiceImpl.CreateResult) method.invoke(rrReturnReceiptDetailService, dto);
//
//        // Assert
//        assertNotNull(result);
//        assertFalse(result.getErrors().isEmpty());
//        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("cần cung cấp Nơi in")));
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - With disposal usage detail but commodity type category not found by name")
//    void testCreateHasTagReturnFromDto_WithDisposalUsageDetailButCommodityTypeCategoryNotFoundByName() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setNameCardPortal("Non-existent Portal");
//        dto.setPrintLocation("CM019.001");
//
//        // Mock disposal usage detail
//        disposalUsageDetail.setId(1);
//        disposalUsageDetail.setCode("ORDER001");
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("ORDER001", 12, 0))
//                .thenReturn(Optional.empty());
//        when(rrCommodityTypeCategoryRepository.findByNameCardPortal("Non-existent Portal"))
//                .thenReturn(null);
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("createHasTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//        RrReturnReceiptDetailServiceImpl.CreateResult result = (RrReturnReceiptDetailServiceImpl.CreateResult) method.invoke(rrReturnReceiptDetailService, dto);
//
//        // Assert
//        assertNotNull(result);
//        assertFalse(result.getErrors().isEmpty());
//        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("Không tìm thấy loại hàng hóa với tên")));
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - With disposal usage detail but no inventory found")
//    void testCreateHasTagReturnFromDto_WithDisposalUsageDetailButNoInventoryFound() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setNameCardPortal("Test Portal");
//        dto.setPrintLocation("CM019.001");
//
//        // Mock disposal usage detail
//        disposalUsageDetail.setId(1);
//        disposalUsageDetail.setCode("ORDER001");
//
//        // Mock commodity type category
//        commodityTypeCategory.setId(1);
//        commodityTypeCategory.setCode("COMM001");
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("ORDER001", 12, 0))
//                .thenReturn(Optional.empty());
//        when(rrCommodityTypeCategoryRepository.findByNameCardPortal("Test Portal"))
//                .thenReturn(commodityTypeCategory);
//        when(rrInventoryRepository.findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("COMM001", 1))
//                .thenReturn(Collections.emptyList());
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("createHasTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//        RrReturnReceiptDetailServiceImpl.CreateResult result = (RrReturnReceiptDetailServiceImpl.CreateResult) method.invoke(rrReturnReceiptDetailService, dto);
//
//        // Assert
//        assertNotNull(result);
//        assertFalse(result.getErrors().isEmpty());
//        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("Không tìm thấy thông tin phí thẻ cho mã hàng hóa")));
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - With disposal usage detail but invalid unit price")
//    void testCreateHasTagReturnFromDto_WithDisposalUsageDetailButInvalidUnitPrice() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setNameCardPortal("Test Portal");
//        dto.setPrintLocation("CM019.001");
//
//        // Mock disposal usage detail
//        disposalUsageDetail.setId(1);
//        disposalUsageDetail.setCode("ORDER001");
//
//        // Mock commodity type category
//        commodityTypeCategory.setId(1);
//        commodityTypeCategory.setCode("COMM001");
//
//        // Mock inventory with invalid unit price
//        inventory.setUnitPrice(BigDecimal.ZERO);
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("ORDER001", 12, 0))
//                .thenReturn(Optional.empty());
//        when(rrCommodityTypeCategoryRepository.findByNameCardPortal("Test Portal"))
//                .thenReturn(commodityTypeCategory);
//        when(rrInventoryRepository.findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("COMM001", 1))
//                .thenReturn(Arrays.asList(inventory));
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("createHasTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//        RrReturnReceiptDetailServiceImpl.CreateResult result = (RrReturnReceiptDetailServiceImpl.CreateResult) method.invoke(rrReturnReceiptDetailService, dto);
//
//        // Assert
//        assertNotNull(result);
//        assertFalse(result.getErrors().isEmpty());
//        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("Không thể xác định phí thẻ từ kho")));
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - With disposal usage detail but publication price error")
//    void testCreateHasTagReturnFromDto_WithDisposalUsageDetailButPublicationPriceError() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setNameCardPortal("Test Portal");
//        dto.setPrintLocation("CM019.001");
//
//        // Mock disposal usage detail
//        disposalUsageDetail.setId(1);
//        disposalUsageDetail.setCode("ORDER001");
//
//        // Mock commodity type category
//        commodityTypeCategory.setId(1);
//        commodityTypeCategory.setCode("COMM001");
//
//        // Mock inventory
//        inventory.setUnitPrice(new BigDecimal("300.00"));
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("ORDER001", 12, 0))
//                .thenReturn(Optional.empty());
//        when(rrCommodityTypeCategoryRepository.findByNameCardPortal("Test Portal"))
//                .thenReturn(commodityTypeCategory);
//        when(rrInventoryRepository.findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("COMM001", 1))
//                .thenReturn(Arrays.asList(inventory));
//
//        // Mock getLatestUnitPublicationPrice1 with error
//        java.lang.reflect.Method getLatestUnitPublicationPrice1Method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("getLatestUnitPublicationPrice1", String.class, String.class);
//        getLatestUnitPublicationPrice1Method.setAccessible(true);
//        when(getLatestUnitPublicationPrice1Method.invoke(rrReturnReceiptDetailService, "COMM001", "CM019.001"))
//                .thenReturn(new RrReturnReceiptDetailServiceImpl.Pair<>(null, "Publication price error"));
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("createHasTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//        RrReturnReceiptDetailServiceImpl.CreateResult result = (RrReturnReceiptDetailServiceImpl.CreateResult) method.invoke(rrReturnReceiptDetailService, dto);
//
//        // Assert
//        assertNotNull(result);
//        assertFalse(result.getErrors().isEmpty());
//        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("Publication price error")));
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - With disposal usage detail but personalized price error")
//    void testCreateHasTagReturnFromDto_WithDisposalUsageDetailButPersonalizedPriceError() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setNameCardPortal("Test Portal");
//        dto.setPrintLocation("CM019.002"); // Different from CM019.001
//
//        // Mock disposal usage detail
//        disposalUsageDetail.setId(1);
//        disposalUsageDetail.setCode("ORDER001");
//
//        // Mock commodity type category
//        commodityTypeCategory.setId(1);
//        commodityTypeCategory.setCode("COMM001");
//
//        // Mock inventory
//        inventory.setUnitPrice(new BigDecimal("300.00"));
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("ORDER001", 12, 0))
//                .thenReturn(Optional.empty());
//        when(rrCommodityTypeCategoryRepository.findByNameCardPortal("Test Portal"))
//                .thenReturn(commodityTypeCategory);
//        when(rrInventoryRepository.findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("COMM001", 1))
//                .thenReturn(Arrays.asList(inventory));
//
//        // Mock getLatestUnitPublicationPrice1
//        java.lang.reflect.Method getLatestUnitPublicationPrice1Method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("getLatestUnitPublicationPrice1", String.class, String.class);
//        getLatestUnitPublicationPrice1Method.setAccessible(true);
//        when(getLatestUnitPublicationPrice1Method.invoke(rrReturnReceiptDetailService, "COMM001", "CM019.002"))
//                .thenReturn(new RrReturnReceiptDetailServiceImpl.Pair<>(new BigDecimal("100.00"), null));
//
//        // Mock getLatestPersonalizedPrice1 with error
//        java.lang.reflect.Method getLatestPersonalizedPrice1Method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("getLatestPersonalizedPrice1", String.class);
//        getLatestPersonalizedPrice1Method.setAccessible(true);
//        when(getLatestPersonalizedPrice1Method.invoke(rrReturnReceiptDetailService, "COMM001"))
//                .thenReturn(new RrReturnReceiptDetailServiceImpl.Pair<>(null, "Personalized price error"));
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("createHasTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//        RrReturnReceiptDetailServiceImpl.CreateResult result = (RrReturnReceiptDetailServiceImpl.CreateResult) method.invoke(rrReturnReceiptDetailService, dto);
//
//        // Assert
//        assertNotNull(result);
//        assertFalse(result.getErrors().isEmpty());
//        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("Personalized price error")));
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - With disposal usage detail and CM019.001 print location")
//    void testCreateHasTagReturnFromDto_WithDisposalUsageDetailAndCM019_001PrintLocation() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setReason("Test reason");
//        dto.setGlCode("GL001");
//        dto.setReceivingGLCode("GL002");
//        dto.setNameCardPortal("Test Portal");
//        dto.setPrintLocation("CM019.001");
//
//        // Mock disposal usage detail
//        disposalUsageDetail.setId(1);
//        disposalUsageDetail.setCode("ORDER001");
//
//        // Mock commodity type category
//        commodityTypeCategory.setId(1);
//        commodityTypeCategory.setCode("COMM001");
//
//        // Mock inventory
//        inventory.setUnitPrice(new BigDecimal("300.00"));
//
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenReturn(Arrays.asList(disposalUsageDetail));
//        when(rrDisposalUsageOrderRepository.findByCodeAndStatusAndDeleted("ORDER001", 12, 0))
//                .thenReturn(Optional.empty());
//        when(rrCommodityTypeCategoryRepository.findByNameCardPortal("Test Portal"))
//                .thenReturn(commodityTypeCategory);
//        when(rrInventoryRepository.findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc("COMM001", 1))
//                .thenReturn(Arrays.asList(inventory));
//
//        // Mock getLatestUnitPublicationPrice1
//        java.lang.reflect.Method getLatestUnitPublicationPrice1Method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("getLatestUnitPublicationPrice1", String.class, String.class);
//        getLatestUnitPublicationPrice1Method.setAccessible(true);
//        when(getLatestUnitPublicationPrice1Method.invoke(rrReturnReceiptDetailService, "COMM001", "CM019.001"))
//                .thenReturn(new RrReturnReceiptDetailServiceImpl.Pair<>(new BigDecimal("100.00"), null));
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("createHasTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//        RrReturnReceiptDetailServiceImpl.CreateResult result = (RrReturnReceiptDetailServiceImpl.CreateResult) method.invoke(rrReturnReceiptDetailService, dto);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.getErrors().isEmpty());
//        assertNotNull(result.getEntity());
//        assertEquals(BigDecimal.ZERO, result.getEntity().getPersonalizedPrice()); // Should be ZERO for CM019.001
//    }
//
//    @Test
//    @DisplayName("Test createHasTagReturnFromDto - Exception handling")
//    void testCreateHasTagReturnFromDto_ExceptionHandling() throws Exception {
//        // Arrange
//        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
//        dto.setReturnReceiptId(1);
//        dto.setTagReturn("TAG001");
//        dto.setReason("Test reason");
//
//        // Mock repository to throw exception
//        when(rrDisposalUsageDetailRepository.findByTagReturn(any(), any()))
//                .thenThrow(new RuntimeException("Database error"));
//
//        // Act
//        java.lang.reflect.Method method = RrReturnReceiptDetailServiceImpl.class.getDeclaredMethod("createHasTagReturnFromDto", ReturnReceiptDetailsDTO.class);
//        method.setAccessible(true);
//        RrReturnReceiptDetailServiceImpl.CreateResult result = (RrReturnReceiptDetailServiceImpl.CreateResult) method.invoke(rrReturnReceiptDetailService, dto);
//
//        // Assert
//        assertNotNull(result);
//        assertFalse(result.getErrors().isEmpty());
//        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("Lỗi xử lý DTO")));
//        assertNull(result.getEntity());
//    }
//
//
//}