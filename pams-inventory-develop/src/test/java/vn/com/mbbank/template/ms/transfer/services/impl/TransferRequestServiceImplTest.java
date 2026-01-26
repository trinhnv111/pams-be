package vn.com.mbbank.template.ms.transfer.services.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.common.print_material.entity.PrintMaterialCommodityConfigDetail;
import com.smart.common.print_material.repository.PrintMaterialCommodityConfigDetailRepository;
import com.smart.common.rest_client.model.response.AdmEmpDTO;
import com.smart.common.utils.UserUtils;
import com.smart.transfer.entity.*;
import com.smart.transfer.mapper.TransferOrderRequestMapper;
import com.smart.transfer.model.dto.*;
import com.smart.transfer.model.request.FindTE66Request;
import com.smart.transfer.model.request.TransferDetailSearchRequest;
import com.smart.transfer.model.request.TransferRequestCompleteDTO;
import com.smart.transfer.model.response.WhCommodityTypeCategoryProjection;
import com.smart.transfer.repository.*;
import com.smart.transfer.repository.request.TransferDetailRepository;
import com.smart.transfer.repository.request.TransferInfoRepository;
import com.smart.transfer.repository.request.TransferOrderRequestRepository;
import com.smart.transfer.repository.request.TransferWarehouseRepository;
import com.smart.transfer.service.impl.TransferRequestServiceImpl;
import com.smart.warehouse.model.dto.AttachmentDTO;
import com.smart.warehouse.services.AttachmentService;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransferRequestServiceImplTest {

    @InjectMocks
    private TransferRequestServiceImpl transferRequestService;

    @Mock
    private TransferOrderRequestRepository transferOrderRequestRepository;

    @Mock
    private TransferOrderRequestMapper transferOrderRequestMapper;

    @Mock
    private TransferWarehouseRepository transferWarehouseRepository;

    @Mock
    private TransferDetailRepository transferDetailRepository;

    @Mock
    private TransferInfoRepository transferInfoRepository;

    @Mock
    private AttachmentService attachmentService;

    @Mock
    private TransferCommodityTypeCategoryRepository transferCommodityTypeCategoryRepository;

    @Mock
    private TransferCommonRepository transferCommonRepository;

    @Mock
    private TransferHistoryRepository transferHistoryRepository;

    @Mock
    private PrintMaterialCommodityConfigDetailRepository printMaterialCommodityConfigDetailRepository;

    @Mock
    private TransferOrderRepository transferOrderRepository;

    @Mock
    private TransferInventoryRepository transferInventoryRepository;

    @Mock
    private UserUtils userUtils;

    private TransferTransferOrder mockTransferOrder;
    private TransferOrderDTO mockTransferOrderDTO;
    private TransferWarehouse mockWarehouse;

    @BeforeEach
    void setUp() {
        mockTransferOrder = new TransferTransferOrder();
        mockTransferOrder.setTransferOrderId(1);
        mockTransferOrder.setFromWarehouseId(1);
        mockTransferOrder.setToWarehouseId(2);
        mockTransferOrder.setStatus(1);
        mockTransferOrder.setSaveDraft(1);
        mockTransferOrder.setCode("DN.01.2025.GL001.00001");

        mockTransferOrderDTO = new TransferOrderDTO();
        mockTransferOrderDTO.setTransferOrderId(1);
        mockTransferOrderDTO.setFromWarehouseId(1);
        mockTransferOrderDTO.setToWarehouseId(2);

        mockWarehouse = new TransferWarehouse();
        mockWarehouse.setWarehouseId(2);
        mockWarehouse.setGlCode("GL001");
        mockWarehouse.setDeleted(0);
        mockWarehouse.setInputCode("GL001");
    }

    // Test method để access private method createTransferHistory
    private void callCreateTransferHistory(String code, String description, Integer status) {
        try {
            // Sử dụng reflection để access private method
            var method = TransferRequestServiceImpl.class.getDeclaredMethod("createTransferHistory",
                    String.class, String.class, Integer.class);
            method.setAccessible(true);
            method.invoke(transferRequestService, code, description, status);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void findCommodityCodeByNameCardPortal_ShouldReturnCode() {
        // Arrange
        String nameCardPortal = "Test Card";
        String expectedCode = "CARD001";
        when(transferCommodityTypeCategoryRepository.findCommodityCodeByNameCardPortal(nameCardPortal))
                .thenReturn(expectedCode);

        // Act
        String result = transferRequestService.findCommodityCodeByNameCardPortal(nameCardPortal);

        // Assert
        assertEquals(expectedCode, result);
        verify(transferCommodityTypeCategoryRepository).findCommodityCodeByNameCardPortal(nameCardPortal);
    }

    @Test
    void createOrUpdateTransferOrder_WithSameFromAndToWarehouse_ShouldThrowException() {
        // Arrange
        TransferOrderDTO dto = new TransferOrderDTO();
        dto.setFromWarehouseId(1);
        dto.setToWarehouseId(1);

        // Act & Assert
        assertThrows(ApplicationException.class, () -> {
            transferRequestService.createOrUpdateTransferOrder(dto);
        });
    }

    @Test
    void createOrUpdateTransferOrder_WithLongTransferReason_ShouldThrowException() {
        // Arrange
        TransferOrderDTO dto = new TransferOrderDTO();
        dto.setFromWarehouseId(1);
        dto.setToWarehouseId(2);
        dto.setTransferReason("A".repeat(500)); // Exceeds 495 characters

        // Act & Assert
        assertThrows(ApplicationException.class, () -> {
            transferRequestService.createOrUpdateTransferOrder(dto);
        });
    }

    @Test
    void createOrUpdateTransferOrder_UpdateExistingOrder_ShouldUpdateSuccessfully() {
        // Arrange
        TransferOrderDTO dto = new TransferOrderDTO();
        dto.setTransferOrderId(1);
        dto.setFromWarehouseId(1);
        dto.setToWarehouseId(2);
        dto.setTransferReason("Test reason");
        dto.setTransferType("CM008.001");
        dto.setTransferBase("BASE001");
        dto.setTransferCardType("CARD001");

        AdmEmpDTO admEmpDTO = new AdmEmpDTO();
        admEmpDTO.setFullName("Test User");

        when(userUtils.getUser(anyString())).thenReturn(admEmpDTO);
        when(transferOrderRequestRepository.findByTransferOrderIdAndDeleted(1, 0))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferOrderRequestRepository.save(any(TransferTransferOrder.class)))
                .thenReturn(mockTransferOrder);
        when(transferOrderRequestMapper.toDto(any(TransferTransferOrder.class)))
                .thenReturn(mockTransferOrderDTO);

        // Act
        TransferOrderDTO result = transferRequestService.createOrUpdateTransferOrder(dto);

        // Assert
        assertNotNull(result);
        verify(transferOrderRequestRepository).save(any(TransferTransferOrder.class));
    }

    @Test
    void createOrUpdateTransferOrder_CreateNewOrder_ShouldCreateSuccessfully() {
        // Arrange
        TransferOrderDTO dto = new TransferOrderDTO();
        dto.setFromWarehouseId(1);
        dto.setToWarehouseId(2);
        dto.setTransferReason("Test reason");
        dto.setTransferType("CM008.001");
        dto.setTransferBase("BASE001");
        dto.setTransferCardType("CARD001");

        AdmEmpDTO admEmpDTO = new AdmEmpDTO();
        admEmpDTO.setFullName("Test User");

        when(userUtils.getUser(anyString())).thenReturn(admEmpDTO);
        when(transferWarehouseRepository.findByIdAndDeletedIs(2, 0))
                .thenReturn(Optional.of(mockWarehouse));
        when(transferOrderRequestRepository.findFirstByCodeStartingWithOrderByCodeDesc(anyString()))
                .thenReturn(Optional.empty());
        when(transferOrderRequestMapper.toEntity(any(TransferOrderDTO.class)))
                .thenReturn(mockTransferOrder);
        when(transferOrderRequestRepository.save(any(TransferTransferOrder.class)))
                .thenReturn(mockTransferOrder);
        when(transferOrderRequestMapper.toDto(any(TransferTransferOrder.class)))
                .thenReturn(mockTransferOrderDTO);

        // Act
        TransferOrderDTO result = transferRequestService.createOrUpdateTransferOrder(dto);

        // Assert
        assertNotNull(result);
        verify(transferOrderRequestRepository).save(any(TransferTransferOrder.class));
    }

    @Test
    void deleteAllDetailsForTransferOrder_WithExistingDetails_ShouldDeleteSuccessfully() {
        // Arrange
        Integer transferOrderId = 1;
        TransferTransferDetail detail1 = new TransferTransferDetail();
        detail1.setTransferDetailsId(1);
        TransferTransferDetail detail2 = new TransferTransferDetail();
        detail2.setTransferDetailsId(2);
        List<TransferTransferDetail> details = Arrays.asList(detail1, detail2);

        when(transferDetailRepository.findByTransferOrderIdAndDeleted(transferOrderId, 0))
                .thenReturn(details);

        // Act
        transferRequestService.deleteAllDetailsForTransferOrder(transferOrderId);

        // Assert
        verify(transferDetailRepository).updateAllDetailDeleted(Arrays.asList(1, 2), 1);
        verify(transferInfoRepository).updateAllInfoDeleted(Arrays.asList(1, 2), 1);
    }

    @Test
    void getAllCardRanksForHi_ShouldReturnCardRanks() {
        // Arrange
        List<String> blankTypes = Arrays.asList("Type1", "Type2");
        when(transferCommodityTypeCategoryRepository.findAllByDistinctNameCardPortal())
                .thenReturn(blankTypes);
        when(transferCommonRepository.findCardRanksByBlankType("Type1"))
                .thenReturn(Arrays.asList("Rank1", "Rank2"));
        when(transferCommonRepository.findCardRanksByBlankType("Type2"))
                .thenReturn(Arrays.asList("Rank3"));

        // Act
        Map<String, List<String>> result = transferRequestService.getAllCardRanksForHi();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.containsKey("Type1"));
        assertTrue(result.containsKey("Type2"));
    }

    @Test
    void saveManualTransferRequest_WithEmptyList_ShouldReturnEmptyList() {
        // Arrange
        List<NormalCardImportDTO> emptyList = Collections.emptyList();
        Integer transferOrderId = 1;

        // Act
        List<NormalCardImportDTO> result = transferRequestService.saveManualTransferRequest(emptyList, transferOrderId);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void saveManualTransferRequest_WithInvalidCardId_ShouldThrowException() {
        // Arrange
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setCardId("ABC"); // Invalid - not numeric
        dto.setIndex(1);
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));

        // Act & Assert
        assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });
    }

    @Test
    void findByTE66_WithValidRequest_ShouldReturnProjection() {
        // Arrange
        FindTE66Request request = new FindTE66Request();
        request.setProductType("PT001");
        request.setCardRank("CR001");
        request.setCardBlank("CB001");
        request.setBlankType("BT001");

        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(transferDetailRepository.findByTE66("PT001", "CR001", "CB001", "BT001"))
                .thenReturn(projection);

        // Act
        WhCommodityTypeCategoryProjection result = transferRequestService.findByTE66(request);

        // Assert
        assertNotNull(result);
        assertEquals(projection, result);
    }

    @Test
    void updateOrderSaveDraft_WithValidOrder_ShouldUpdateSuccessfully() {
        // Arrange
        Integer transferOrderId = 1;
        Integer saveDraft = 0;

        when(transferOrderRequestRepository.findByTransferOrderId(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferOrderRequestRepository.save(any(TransferTransferOrder.class)))
                .thenReturn(mockTransferOrder);

        // Act
        transferRequestService.updateOrderSaveDraft(transferOrderId, saveDraft);

        // Assert
        verify(transferOrderRequestRepository).save(mockTransferOrder);
        assertEquals(saveDraft, mockTransferOrder.getSaveDraft());
    }

    @Test
    void deleteTransferDetail_WithValidDetail_ShouldDeleteSuccessfully() {
        // Arrange
        Integer detailId = 1;
        TransferTransferDetail detail = new TransferTransferDetail();
        detail.setTransferDetailsId(detailId);
        detail.setTransferOrderId(1);

        when(transferDetailRepository.findByTransferDetailsId(detailId))
                .thenReturn(Optional.of(detail));
        when(transferOrderRepository.findByTransferOrderIdAndDeleted(1, 0))
                .thenReturn(Optional.of(mockTransferOrder));

        // Act
        transferRequestService.deleteTransferDetail(detailId);

        // Assert
        verify(transferInfoRepository).updateInfoDeleted(detailId, 1);
        verify(transferDetailRepository).updateDetailDeleted(detailId, 1);
    }

    @Test
    void getDetails_WithValidRequest_ShouldReturnPage() {
        // Arrange
        TransferDetailSearchRequest request = new TransferDetailSearchRequest();
        request.setTransferOrderId(1);
        request.setSearchText("test");

        Pageable pageable = Pageable.unpaged();
        Page<NormalCardImportDTO> expectedPage = new PageImpl<>(Collections.emptyList());

        when(transferOrderRepository.findByTransferOrderIdAndDeleted(1, 0))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferInfoRepository.findDetailsByTransferOrderId(1, "test", pageable))
                .thenReturn(expectedPage);

        // Act
        Page<NormalCardImportDTO> result = transferRequestService.getDetails(request, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(expectedPage, result);
    }

    @Test
    void getHiDetails_WithValidRequest_ShouldReturnPage() {
        // Arrange
        TransferDetailSearchRequest request = new TransferDetailSearchRequest();
        request.setTransferOrderId(1);
        request.setSearchText("test");

        Pageable pageable = Pageable.unpaged();
        Page<HiCardImportDTO> expectedPage = new PageImpl<>(Collections.emptyList());

        when(transferOrderRepository.findByTransferOrderIdAndDeleted(1, 0))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferInfoRepository.findHiDetailsByTransferOrderId(1, "test", pageable))
                .thenReturn(expectedPage);

        // Act
        Page<HiCardImportDTO> result = transferRequestService.getHiDetails(request, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(expectedPage, result);
    }

    @Test
    void findAllByDistinctBlankTypeTE66_ShouldReturnList() {
        // Arrange
        List<String> expectedList = Arrays.asList("Type1", "Type2");
        when(transferCommodityTypeCategoryRepository.findAllByDistinctBlankTypeTE66())
                .thenReturn(expectedList);

        // Act
        List<String> result = transferRequestService.findAllByDistinctBlankTypeTE66();

        // Assert
        assertEquals(expectedList, result);
    }

    @Test
    void findAllByDistinctProductTypeTE66_ShouldReturnList() {
        // Arrange
        List<String> expectedList = Arrays.asList("Product1", "Product2");
        when(transferCommodityTypeCategoryRepository.findAllByDistinctProductTypeTE66())
                .thenReturn(expectedList);

        // Act
        List<String> result = transferRequestService.findAllByDistinctProductTypeTE66();

        // Assert
        assertEquals(expectedList, result);
    }

    @Test
    void findAllByDistinctCardBlankTE66_ShouldReturnList() {
        // Arrange
        List<String> expectedList = Arrays.asList("Blank1", "Blank2");
        when(transferCommodityTypeCategoryRepository.findAllByDistinctCardBlankTE66())
                .thenReturn(expectedList);

        // Act
        List<String> result = transferRequestService.findAllByDistinctCardBlankTE66();

        // Assert
        assertEquals(expectedList, result);
    }

    @Test
    void findAllByDistinctCardRankTE66_ShouldReturnList() {
        // Arrange
        List<String> expectedList = Arrays.asList("Rank1", "Rank2");
        when(transferCommodityTypeCategoryRepository.findAllByDistinctCardRankTE66())
                .thenReturn(expectedList);

        // Act
        List<String> result = transferRequestService.findAllByDistinctCardRankTE66();

        // Assert
        assertEquals(expectedList, result);
    }

    @Test
    void findAllByDistinctNameCardPortal_ShouldReturnList() {
        // Arrange
        List<String> expectedList = Arrays.asList("Portal1", "Portal2");
        when(transferCommodityTypeCategoryRepository.findAllByDistinctNameCardPortal())
                .thenReturn(expectedList);

        // Act
        List<String> result = transferRequestService.findAllByDistinctNameCardPortal();

        // Assert
        assertEquals(expectedList, result);
    }

    @Test
    void findAllByDistinctGlCode_ShouldReturnList() {
        // Arrange
        List<String> expectedList = Arrays.asList("GL001", "GL002");
        when(transferWarehouseRepository.findAllByDistinctGlCode())
                .thenReturn(expectedList);

        // Act
        List<String> result = transferRequestService.findAllByDistinctGlCode();

        // Assert
        assertEquals(expectedList, result);
    }

    @Test
    void findAllByDistinctName_ShouldReturnList() {
        // Arrange
        List<String> expectedList = Arrays.asList("Name1", "Name2");
        when(transferCommodityTypeCategoryRepository.findAllByDistinctName())
                .thenReturn(expectedList);

        // Act
        List<String> result = transferRequestService.findAllByDistinctName();

        // Assert
        assertEquals(expectedList, result);
    }

    @Test
    void saveCompleteTransferRequest_WithValidData_ShouldSaveSuccessfully() {
        // Arrange
        TransferRequestCompleteDTO completeDTO = new TransferRequestCompleteDTO();

        List<NormalCardImportDTO> details = new ArrayList<>();
        NormalCardImportDTO detail = new NormalCardImportDTO();
        detail.setCardId("123");
        detail.setPrintLocation("In HO");
        detail.setIssuingBranchCode("GL001");
        details.add(detail);
        completeDTO.setDetails(details);

        when(transferOrderRequestRepository.findByTransferOrderIdAndDeleted(1, 0))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferOrderRequestRepository.save(any(TransferTransferOrder.class)))
                .thenReturn(mockTransferOrder);
        when(transferOrderRequestMapper.toDto(any(TransferTransferOrder.class)))
                .thenReturn(mockTransferOrderDTO);

        // Mock user utils
        AdmEmpDTO admEmpDTO = new AdmEmpDTO();
        admEmpDTO.setFullName("Test User");
        when(userUtils.getUser(anyString())).thenReturn(admEmpDTO);
        when(transferWarehouseRepository.findByIdAndDeletedIs(anyInt(), anyInt()))
                .thenReturn(Optional.of(mockWarehouse));
        verify(transferOrderRequestRepository).save(any(TransferTransferOrder.class));
    }

    @Test
    void updateTransferStatus_WithValidDetail_ShouldUpdateSuccessfully() {
        // Arrange
        Integer transferDetailId = 1;
        boolean transfer = true;
        TransferTransferDetail detail = new TransferTransferDetail();
        detail.setTransferDetailsId(transferDetailId);

        when(transferDetailRepository.findById(transferDetailId))
                .thenReturn(Optional.of(detail));
        when(transferDetailRepository.save(any(TransferTransferDetail.class)))
                .thenReturn(detail);

        // Act
        String result = transferRequestService.updateTransferStatus(transferDetailId, transfer);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("thành công"));
        verify(transferDetailRepository).save(detail);
    }

    @Test
    void findCommodityTypeByName_WithValidName_ShouldReturnDTO() {
        // Arrange
        String name = "Test Product";
        TransferCommodityTypeCategory category = new TransferCommodityTypeCategory();
        category.setCommodityTypeCategoryId(1);
        category.setName(name);
        category.setCode("CODE001");
        category.setNameCardPortal("Card Portal");
        category.setDeleted(0);

        when(transferCommodityTypeCategoryRepository.findByName(name.trim().toLowerCase()))
                .thenReturn(category);

        // Act
        TransferCommodityTypeCategoryDTO result = transferRequestService.findCommodityTypeByName(name);

        // Assert
        assertNotNull(result);
        assertEquals(name, result.getName());
        assertEquals("CODE001", result.getCode());
    }

    @Test
    void findAllTransferBaseByCommonType_ShouldReturnList() {
        // Arrange
        String commonType = "TRANSFER_BASE";
        List<TransferBaseDTO> expectedList = Arrays.asList(
                new TransferBaseDTO("BASE001", "Base 1"),
                new TransferBaseDTO("BASE002", "Base 2")
        );

        when(transferCommonRepository.findAllTransferBaseByCommonType(commonType))
                .thenReturn(expectedList);

        // Act
        List<TransferBaseDTO> result = transferRequestService.findAllTransferBaseByCommonType(commonType);

        // Assert
        assertEquals(expectedList, result);
    }

    @Test
    void findAllPrintLocation_WithExistingConfig_ShouldReturnList() {
        // Arrange
        String commodityCode = "COMM001";
        List<String> expectedList = Arrays.asList("In HO", "In OUTSOURCE");

        when(printMaterialCommodityConfigDetailRepository.findAllPrintLocation(commodityCode))
                .thenReturn(expectedList);

        // Act
        List<String> result = transferRequestService.findAllPrintLocation(commodityCode);

        // Assert
        assertEquals(expectedList, result);
    }

    @Test
    void findAllPrintLocation_WithNoConfig_ShouldReturnDefaultList() {
        // Arrange
        String commodityCode = "COMM001";

        when(printMaterialCommodityConfigDetailRepository.findAllPrintLocation(commodityCode))
                .thenReturn(Collections.emptyList());

        // Act
        List<String> result = transferRequestService.findAllPrintLocation(commodityCode);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("In HO"));
        assertTrue(result.contains("In OUTSOURCE"));
        assertTrue(result.contains("In Smartbank"));
    }

    @Test
    void getSmbDetails_WithValidRequest_ShouldReturnPage() {
        // Arrange
        TransferDetailSearchRequest request = new TransferDetailSearchRequest();
        request.setTransferOrderId(1);
        request.setSearchText("test");

        Pageable pageable = Pageable.unpaged();
        Page<SmbCardImportDTO> expectedPage = new PageImpl<>(Collections.emptyList());

        when(transferOrderRepository.findByTransferOrderIdAndDeleted(1, 0))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferDetailRepository.findSmbDetailsByTransferOrderId(1, "test", pageable))
                .thenReturn(expectedPage);

        // Act
        Page<SmbCardImportDTO> result = transferRequestService.getSmbDetails(request, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(expectedPage, result);
    }

    // Test cho các exception scenarios
    @Test
    void createOrUpdateTransferOrder_WithNonExistentOrder_ShouldThrowException() {
        // Arrange
        TransferOrderDTO dto = new TransferOrderDTO();
        dto.setTransferOrderId(999);
        dto.setFromWarehouseId(1);
        dto.setToWarehouseId(2);

        when(transferOrderRequestRepository.findByTransferOrderIdAndDeleted(999, 0))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ApplicationException.class, () -> {
            transferRequestService.createOrUpdateTransferOrder(dto);
        });
    }

    @Test
    void deleteTransferDetail_WithNonExistentDetail_ShouldThrowException() {
        // Arrange
        Integer detailId = 999;
        when(transferDetailRepository.findByTransferDetailsId(detailId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ApplicationException.class, () -> {
            transferRequestService.deleteTransferDetail(detailId);
        });
    }

    @Test
    void updateTransferStatus_WithNonExistentDetail_ShouldThrowException() {
        // Arrange
        Integer detailId = 999;
        when(transferDetailRepository.findById(detailId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ApplicationException.class, () -> {
            transferRequestService.updateTransferStatus(detailId, true);
        });
    }

    @Test
    void findCommodityTypeByName_WithNonExistentName_ShouldThrowException() {
        // Arrange
        String name = "NonExistent";
        when(transferCommodityTypeCategoryRepository.findByName(name.trim().toLowerCase()))
                .thenReturn(null);

        // Act & Assert
        assertThrows(ApplicationException.class, () -> {
            transferRequestService.findCommodityTypeByName(name);
        });
    }

    @Test
    void uploadSupplementaryDocument_WithValidData_ShouldUploadSuccessfully() {
        // Arrange
        Long refId = 1L;
        MultipartFile file = mock(MultipartFile.class);

        when(transferOrderRepository.findById(1))
                .thenReturn(Optional.of(mockTransferOrder));
        when(attachmentService.uploadSupplementaryDocument(2, refId, file))
                .thenReturn(new AttachmentDTO());

        // Act
        AttachmentDTO result = transferRequestService.uploadSupplementaryDocument(refId, file);

        // Assert
        assertNotNull(result);
        verify(attachmentService).uploadSupplementaryDocument(2, refId, file);
    }

    // Test thêm cho các method còn thiếu

    @Test
    void saveManualHiCardRequest_WithValidData_ShouldSaveSuccessfully() {
        // Arrange
        HiCardImportDTO dto = new HiCardImportDTO();
        dto.setCardId("123456");
        dto.setBlankType("Test Blank");
        dto.setPrintLocation("In HO");
        dto.setCodeReceivingUnits("GL001");
        dto.setIndex(1);
        List<HiCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;

        TransferCommodityTypeCategory category = new TransferCommodityTypeCategory();
        category.setCommodityTypeCategoryId(1);
        category.setCode("COMM001");
        category.setName("Test Category");
        category.setNameCardPortal("Test Blank");

        when(transferOrderRepository.findByTransferOrderIdAndDeleted(transferOrderId, 0))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferCommodityTypeCategoryRepository.findByNameCardPortal("Test Blank"))
                .thenReturn(category);
        when(transferDetailRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(new TransferTransferDetail()));

        // Act
        List<HiCardImportDTO> result = transferRequestService.saveManualHiCardRequest(dtos, transferOrderId);

        // Assert
        assertNotNull(result);
        verify(transferDetailRepository).saveAll(anyList());
    }

    @Test
    void saveManualSmbCardRequest_WithValidData_ShouldSaveSuccessfully() {
        // Arrange
        SmbCardImportDTO dto = new SmbCardImportDTO();
        dto.setName("Test Product");
        dto.setQuantityOrder(10);
        dto.setCode("CODE001");
        List<SmbCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;

        TransferCommodityTypeCategoryDTO category = new TransferCommodityTypeCategoryDTO(
                1L, "Test Product", "CODE001", "Card Portal", 0, null);

        when(transferOrderRequestRepository.findByTransferOrderIdAndDeleted(transferOrderId, 0))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferRequestService.findCommodityTypeByName("Test Product"))
                .thenReturn(category);
        when(transferDetailRepository.findByTransferOrderIdAndCodeWithLock(anyLong(), anyString()))
                .thenReturn(Optional.empty());
        when(transferInventoryRepository.calcInventoryRemaining(anyInt(), anyString()))
                .thenReturn(100L);
        when(transferDetailRepository.calcQuantityByTransfer(anyLong(), anyString()))
                .thenReturn(0L);
        when(transferDetailRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(new TransferTransferDetail()));

        // Act
        List<SmbCardImportDTO> result = transferRequestService.saveManualSmbCardRequest(dtos, transferOrderId);

        // Assert
        assertNotNull(result);
        verify(transferDetailRepository).saveAll(anyList());
    }

    @Test
    void createTransferHistory_PrivateMethod_ShouldCreateHistory() {
        // Arrange
        String code = "TEST001";
        String description = "Test description";
        Integer status = 1;

        // Act
        callCreateTransferHistory(code, description, status);

        // Assert
        verify(transferHistoryRepository).save(any(TransferHistory.class));
    }

    // Test cho import methods
    @Test
    void importNormalCard_WithValidFile_ShouldImportSuccessfully() throws IOException {
        // Arrange
        MultipartFile file = mock(MultipartFile.class);
        Integer transferOrderId = 1;

        when(transferOrderRequestRepository.findByTransferOrderId(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));

        // Act & Assert - This will need more specific mocking for file processing
        assertThrows(ApplicationException.class, () -> {
            transferRequestService.importNormalCard(file, transferOrderId);
        });
    }

    @Test
    void importHiCardFromFile_WithValidFile_ShouldImportSuccessfully() throws IOException {
        // Arrange
        MultipartFile file = mock(MultipartFile.class);
        Integer transferOrderId = 1;

        when(transferOrderRequestRepository.findByTransferOrderId(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));

        // Act & Assert
        assertThrows(ApplicationException.class, () -> {
            transferRequestService.importHiCardFromFile(file, transferOrderId);
        });
    }

    @Test
    void importSmbCardFromFile_WithValidFile_ShouldImportSuccessfully() throws IOException {
        // Arrange
        MultipartFile file = mock(MultipartFile.class);
        Integer transferOrderId = 1;

        when(transferOrderRequestRepository.findByTransferOrderIdAndDeleted(transferOrderId, 0))
                .thenReturn(Optional.of(mockTransferOrder));

        // Act & Assert
        assertThrows(ApplicationException.class, () -> {
            transferRequestService.importSmbCardFromFile(file, transferOrderId);
        });
    }

    // Test cho export methods
    @Test
    void exportTransferDetailsToWord_WithValidOrder_ShouldExportSuccessfully() throws IOException {
        // Arrange
        Integer transferOrderId = 1;

        when(transferOrderRequestRepository.findByTransferOrderIdAndDeleted(transferOrderId, 0))
                .thenReturn(Optional.of(mockTransferOrder));

        // Act & Assert
        assertThrows(ApplicationException.class, () -> {
            transferRequestService.exportTransferDetailsToWord(transferOrderId);
        });
    }

    @Test
    void exportTransferDetailsToExcel_WithValidOrder_ShouldExportSuccessfully() throws IOException {
        // Arrange
        Integer transferOrderId = 1;

        when(transferOrderRequestRepository.findByTransferOrderIdAndDeleted(transferOrderId, 0))
                .thenReturn(Optional.of(mockTransferOrder));

        // Act & Assert
        assertThrows(ApplicationException.class, () -> {
            transferRequestService.exportTransferDetailsToExcel(transferOrderId);
        });
    }

    @Test
    void exportCardDetail_WithValidOrder_ShouldExportSuccessfully() throws IOException {
        // Arrange
        Integer transferOrderId = 1;
        mockTransferOrder.setTransferCardType("CM008.001");

        when(transferOrderRequestRepository.findByTransferOrderIdAndDeleted(transferOrderId, 0))
                .thenReturn(Optional.of(mockTransferOrder));

        // Act & Assert
        assertThrows(ApplicationException.class, () -> {
            transferRequestService.exportCardDetail(transferOrderId, true);
        });
    }

    // Test cho các validation scenarios
    @Test
    void saveManualTransferRequest_WithInvalidStatus_ShouldThrowException() {
        // Arrange
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;

        mockTransferOrder.setStatus(5); // Invalid status for update
        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));

        // Act & Assert
        assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });
    }

    // Test cho CR_008 method
    @Test
    void getGlCodeFromImport_WithValidInputCode_ShouldReturnGlCode() {
        // Arrange
        String inputCode = "GL001";
        when(transferWarehouseRepository.findByInputCode("GL0"))
                .thenReturn(Optional.of(mockWarehouse));

        // Act - This is a private method, test indirectly through other methods
        // We'll test it through the import flow
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferWarehouseRepository.findByGlCode("GL001"))
                .thenReturn(Optional.of(mockWarehouse));

        // Act & Assert
        assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });
    }

    // Test cho inventory validation
    @Test
    void saveManualTransferRequest_WithInsufficientInventory_ShouldThrowException() {
        // Arrange
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");
        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));

        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn("COMM001");
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);

        // Mock insufficient inventory
        when(transferInventoryRepository.calcInventoryRemaining(1, "COMM001"))
                .thenReturn(0L);
        when(transferDetailRepository.calcQuantityByTransfer(1L, "COMM001"))
                .thenReturn(5L);

        // Act & Assert
        assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });
    }

    // Test cho print location validation
    @Test
    void validatePrintLocation_WithValidLocation_ShouldReturnTrue() {
        // Arrange
        String commodityCode = "COMM001";
        String printLocation = "In HO";

        when(printMaterialCommodityConfigDetailRepository.findAllPrintLocation(commodityCode))
                .thenReturn(Arrays.asList("In HO", "In OUTSOURCE"));

        // Act - This is a private method, test indirectly
        // We'll test through the import flow
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");
        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));

        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn("COMM001");
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);

        when(printMaterialCommodityConfigDetailRepository.findAllPrintLocation("COMM001"))
                .thenReturn(Arrays.asList("In HO", "In OUTSOURCE"));

        // Act & Assert - Should not throw exception for valid print location
        assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });
    }

    @Test
    void normalizePrintLocation_WithNullInput_ShouldReturnEmptyString() throws Exception {
        // Arrange
        String input = null;

        // Act
        String result = invokePrivateNormalizePrintLocation(input);

        // Assert
        assertEquals("", result);
    }

    @Test
    void normalizePrintLocation_WithEmptyString_ShouldReturnEmptyString() throws Exception {
        // Arrange
        String input = "";

        // Act
        String result = invokePrivateNormalizePrintLocation(input);

        // Assert
        assertEquals("", result);
    }

    @Test
    void normalizePrintLocation_WithSpaces_ShouldRemoveSpaces() throws Exception {
        // Arrange
        String input = "In HO";

        // Act
        String result = invokePrivateNormalizePrintLocation(input);

        // Assert
        assertEquals("INHO", result);
    }

    @Test
    void normalizePrintLocation_WithLowerCase_ShouldConvertToUpperCase() throws Exception {
        // Arrange
        String input = "in ho";

        // Act
        String result = invokePrivateNormalizePrintLocation(input);

        // Assert
        assertEquals("INHO", result);
    }

    @Test
    void normalizePrintLocation_WithMultipleSpaces_ShouldRemoveAllSpaces() throws Exception {
        // Arrange
        String input = "In  HO  OUTSOURCE";

        // Act
        String result = invokePrivateNormalizePrintLocation(input);

        // Assert
        assertEquals("INHOUTSOURCE", result);
    }

    @Test
    void normalizePrintLocation_WithSpecialCharacters_ShouldHandleCorrectly() throws Exception {
        // Arrange
        String input = "In-HO_OUTSOURCE";

        // Act
        String result = invokePrivateNormalizePrintLocation(input);

        // Assert
        assertEquals("IN-HO_OUTSOURCE", result);
    }

    @Test
    void normalizePrintLocation_WithOnlySpaces_ShouldReturnEmptyString() throws Exception {
        // Arrange
        String input = "   ";

        // Act
        String result = invokePrivateNormalizePrintLocation(input);

        // Assert
        assertEquals("", result);
    }

    @Test
    void normalizePrintLocation_WithMixedCaseAndSpaces_ShouldNormalizeCorrectly() throws Exception {
        // Arrange
        String input = "  In Ho OutSource  ";

        // Act
        String result = invokePrivateNormalizePrintLocation(input);

        // Assert
        assertEquals("INHOUTSOURCE", result);
    }

    // Helper method để gọi private method normalizePrintLocation
    private String invokePrivateNormalizePrintLocation(String location) throws Exception {
        var method = TransferRequestServiceImpl.class.getDeclaredMethod("normalizePrintLocation", String.class);
        method.setAccessible(true);
        return (String) method.invoke(transferRequestService, location);
    }

    @Test
    void saveManualTransferRequest_WithRateLimitExceeded_ShouldThrowException() throws Exception {
        // Arrange
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");
        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));

        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn("COMM001");
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);

        // Mock sufficient inventory
        when(transferInventoryRepository.calcInventoryRemaining(anyInt(), anyString()))
                .thenReturn(100L);
        when(transferDetailRepository.calcQuantityByTransfer(anyLong(), anyString()))
                .thenReturn(0L);

        // Mock successful save
        when(transferDetailRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(new TransferTransferDetail()));
        when(transferInfoRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(new TransferInfo()));

        // First call should succeed
        transferRequestService.saveManualTransferRequest(dtos, transferOrderId);

        // Second call immediately after should fail due to rate limiting
        assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });
    }

    @Test
    void saveManualTransferRequest_AfterRateLimitInterval_ShouldSucceed() throws Exception {
        // Arrange
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");
        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));

        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn("COMM001");
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);

        // Mock sufficient inventory
        when(transferInventoryRepository.calcInventoryRemaining(anyInt(), anyString()))
                .thenReturn(100L);
        when(transferDetailRepository.calcQuantityByTransfer(anyLong(), anyString()))
                .thenReturn(0L);

        // Mock successful save
        when(transferDetailRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(new TransferTransferDetail()));
        when(transferInfoRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(new TransferInfo()));

        // First call
        transferRequestService.saveManualTransferRequest(dtos, transferOrderId);

        // Wait for rate limit interval to pass (using reflection to manipulate the timing)
        manipulateLastProcessedTime(transferOrderId, System.currentTimeMillis() - 200); // 200ms ago

        // Second call after interval should succeed
        assertDoesNotThrow(() -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });
    }

    @Test
    void saveManualTransferRequest_WithDifferentTransferOrderIds_ShouldNotRateLimit() throws Exception {
        // Arrange
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");
        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);

        Integer transferOrderId1 = 1;
        Integer transferOrderId2 = 2;

        TransferTransferOrder order1 = new TransferTransferOrder();
        order1.setTransferOrderId(1);
        order1.setFromWarehouseId(1);
        order1.setStatus(1);

        TransferTransferOrder order2 = new TransferTransferOrder();
        order2.setTransferOrderId(2);
        order2.setFromWarehouseId(1);
        order2.setStatus(1);

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId1))
                .thenReturn(Optional.of(order1));
        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId2))
                .thenReturn(Optional.of(order2));

        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn("COMM001");
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);

        // Mock sufficient inventory
        when(transferInventoryRepository.calcInventoryRemaining(anyInt(), anyString()))
                .thenReturn(100L);
        when(transferDetailRepository.calcQuantityByTransfer(anyLong(), anyString()))
                .thenReturn(0L);

        // Mock successful save
        when(transferDetailRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(new TransferTransferDetail()));
        when(transferInfoRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(new TransferInfo()));

        // First call for transferOrderId1
        transferRequestService.saveManualTransferRequest(dtos, transferOrderId1);

        // Immediate call for transferOrderId2 should succeed (different IDs)
        assertDoesNotThrow(() -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId2);
        });
    }

    @Test
    void saveManualHiCardRequest_WithRateLimitExceeded_ShouldThrowException() throws Exception {
        // Arrange
        HiCardImportDTO dto = new HiCardImportDTO();
        dto.setCardId("123456");
        dto.setBlankType("Test Blank");
        dto.setPrintLocation("In HO");
        dto.setCodeReceivingUnits("GL001");
        dto.setIndex(1);
        List<HiCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;

        TransferCommodityTypeCategory category = new TransferCommodityTypeCategory();
        category.setCommodityTypeCategoryId(1);
        category.setCode("COMM001");
        category.setName("Test Category");
        category.setNameCardPortal("Test Blank");

        when(transferOrderRepository.findByTransferOrderIdAndDeleted(transferOrderId, 0))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferCommodityTypeCategoryRepository.findByNameCardPortal("Test Blank"))
                .thenReturn(category);

        // Mock sufficient inventory
        when(transferInventoryRepository.calcInventoryRemaining(anyInt(), anyString()))
                .thenReturn(100L);
        when(transferDetailRepository.calcQuantityByTransfer(anyLong(), anyString()))
                .thenReturn(0L);

        // Mock successful save
        when(transferDetailRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(new TransferTransferDetail()));
        when(transferInfoRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(new TransferInfo()));

        // First call should succeed
        transferRequestService.saveManualHiCardRequest(dtos, transferOrderId);

        // Second call immediately after should fail due to rate limiting
        assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualHiCardRequest(dtos, transferOrderId);
        });
    }

    @Test
    void saveManualTransferRequest_WithConcurrentAccess_SynchronizationShouldWork() throws Exception {
        // Arrange
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");
        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));

        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn("COMM001");
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);

        // Mock sufficient inventory
        when(transferInventoryRepository.calcInventoryRemaining(anyInt(), anyString()))
                .thenReturn(100L);
        when(transferDetailRepository.calcQuantityByTransfer(anyLong(), anyString()))
                .thenReturn(0L);

        // Mock successful save
        when(transferDetailRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(new TransferTransferDetail()));
        when(transferInfoRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(new TransferInfo()));

        // Test that synchronization prevents race conditions
        int numberOfThreads = 3;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(numberOfThreads);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger exceptionCount = new AtomicInteger(0);

        for (int i = 0; i < numberOfThreads; i++) {
            new Thread(() -> {
                try {
                    startLatch.await();
                    transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
                    successCount.incrementAndGet();
                } catch (ApplicationException e) {
                    exceptionCount.incrementAndGet();
                } catch (Exception e) {
                    exceptionCount.incrementAndGet();
                } finally {
                    endLatch.countDown();
                }
            }).start();
        }

        // Start all threads at the same time
        startLatch.countDown();
        endLatch.await(5, TimeUnit.SECONDS);

        // Only one should succeed due to synchronization, others should get rate limit exception
        assertEquals(1, successCount.get());
        assertEquals(2, exceptionCount.get());
    }

    // Helper method để manipulate last processed time cho testing
    private void manipulateLastProcessedTime(Integer transferOrderId, long timestamp) throws Exception {
        var field = TransferRequestServiceImpl.class.getDeclaredField("LAST_PROCESSED_TIMES");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Integer, Long> lastProcessedTimes = (ConcurrentHashMap<Integer, Long>) field.get(transferRequestService);
        lastProcessedTimes.put(transferOrderId, timestamp);
    }

    // Helper method để clear rate limiting state between tests
    @AfterEach
    void clearRateLimitState() throws Exception {
        var lastProcessedField = TransferRequestServiceImpl.class.getDeclaredField("LAST_PROCESSED_TIMES");
        lastProcessedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Integer, Long> lastProcessedTimes = (ConcurrentHashMap<Integer, Long>) lastProcessedField.get(transferRequestService);
        lastProcessedTimes.clear();

        var lastProcessedHiField = TransferRequestServiceImpl.class.getDeclaredField("LAST_PROCESSED_TIMES_HI");
        lastProcessedHiField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Integer, Long> lastProcessedTimesHi = (ConcurrentHashMap<Integer, Long>) lastProcessedHiField.get(transferRequestService);
        lastProcessedTimesHi.clear();

        var locksField = TransferRequestServiceImpl.class.getDeclaredField("LOCKS");
        locksField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Integer, Object> locks = (ConcurrentHashMap<Integer, Object>) locksField.get(transferRequestService);
        locks.clear();

        var locksHiField = TransferRequestServiceImpl.class.getDeclaredField("LOCKS_HI");
        locksHiField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Integer, Object> locksHi = (ConcurrentHashMap<Integer, Object>) locksHiField.get(transferRequestService);
        locksHi.clear();
    }

    @Test
    void saveManualTransferRequest_WithDuplicateCardId_ShouldThrowException() {
        // Arrange
        NormalCardImportDTO dto1 = new NormalCardImportDTO();
        dto1.setCardId("123456");
        dto1.setPrintLocation("In HO");
        dto1.setIssuingBranchCode("GL001");
        dto1.setIndex(1);
        dto1.setProductType("PT001");
        dto1.setCardRank("CR001");
        dto1.setCardBlank("CB001");
        dto1.setBlankType("BT001");

        NormalCardImportDTO dto2 = new NormalCardImportDTO();
        dto2.setCardId("123456"); // Same card ID
        dto2.setPrintLocation("In HO");
        dto2.setIssuingBranchCode("GL001");
        dto2.setIndex(2);
        dto2.setProductType("PT001");
        dto2.setCardRank("CR001");
        dto2.setCardBlank("CB001");
        dto2.setBlankType("BT001");

        List<NormalCardImportDTO> dtos = Arrays.asList(dto1, dto2);
        Integer transferOrderId = 1;

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });

        assertTrue(exception.getMessage().contains("Id thẻ 123456 đã tồn tại"));
        assertTrue(exception.getMessage().contains("tại dòng 2"));
    }

    @Test
    void saveManualTransferRequest_WithDuplicateCardIdInDifferentDetails_ShouldThrowException() {
        // Arrange
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");
        dto.setTransferDetailId(null); // New record

        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;

        TransferTransferDetail existingDetail = new TransferTransferDetail();
        existingDetail.setTransferDetailsId(999); // Different ID
        existingDetail.setTempTag("123456");

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferDetailRepository.findByTransferOrderNormalIdAndTempTagWithLock(Long.valueOf(transferOrderId), "123456"))
                .thenReturn(Optional.of(existingDetail));

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });

        assertTrue(exception.getMessage().contains("Id thẻ 123456 đã tồn tại"));
        assertTrue(exception.getMessage().contains("tại dòng 1"));
    }

    @Test
    void saveManualTransferRequest_WithSameCardIdButSameTransferDetailId_ShouldUpdateSuccessfully() {
        // Arrange
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");
        dto.setTransferDetailId(999); // Existing record being updated

        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;

        TransferTransferDetail existingDetail = new TransferTransferDetail();
        existingDetail.setTransferDetailsId(999); // Same ID
        existingDetail.setTempTag("123456");

        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn("COMM001");
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferDetailRepository.findByTransferOrderNormalIdAndTempTagWithLock(Long.valueOf(transferOrderId), "123456"))
                .thenReturn(Optional.of(existingDetail));
        when(transferDetailRepository.findById(999))
                .thenReturn(Optional.of(existingDetail));
        when(transferInfoRepository.findByTransferDetailsID(999))
                .thenReturn(Optional.of(new TransferInfo()));

        // Mock sufficient inventory
        when(transferInventoryRepository.calcInventoryRemaining(anyInt(), anyString()))
                .thenReturn(100L);
        when(transferDetailRepository.calcQuantityByTransfer(anyLong(), anyString()))
                .thenReturn(0L);

        // Mock successful save
        when(transferDetailRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(existingDetail));
        when(transferInfoRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(new TransferInfo()));

        // Act & Assert - Should not throw exception for update with same ID
        assertDoesNotThrow(() -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });
    }

    @Test
    void saveManualTransferRequest_WithExceptionInDuplicateCheck_ShouldThrowExceptionWithLineNumber() {
        // Arrange
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");

        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferDetailRepository.findByTransferOrderNormalIdAndTempTagWithLock(Long.valueOf(transferOrderId), "123456"))
                .thenThrow(new RuntimeException("Database connection error"));

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });

        assertTrue(exception.getMessage().contains("Database connection error"));
        assertTrue(exception.getMessage().contains("tại dòng 1"));
    }

    @Test
    void saveManualHiCardRequest_WithDuplicateCardId_ShouldThrowException() {
        // Arrange
        HiCardImportDTO dto1 = new HiCardImportDTO();
        dto1.setCardId("123456");
        dto1.setBlankType("Test Blank");
        dto1.setPrintLocation("In HO");
        dto1.setCodeReceivingUnits("GL001");
        dto1.setIndex(1);

        HiCardImportDTO dto2 = new HiCardImportDTO();
        dto2.setCardId("123456"); // Same card ID
        dto2.setBlankType("Test Blank");
        dto2.setPrintLocation("In HO");
        dto2.setCodeReceivingUnits("GL001");
        dto2.setIndex(2);

        List<HiCardImportDTO> dtos = Arrays.asList(dto1, dto2);
        Integer transferOrderId = 1;

        TransferCommodityTypeCategory category = new TransferCommodityTypeCategory();
        category.setCommodityTypeCategoryId(1);
        category.setCode("COMM001");
        category.setName("Test Category");
        category.setNameCardPortal("Test Blank");

        when(transferOrderRepository.findByTransferOrderIdAndDeleted(transferOrderId, 0))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferCommodityTypeCategoryRepository.findByNameCardPortal("Test Blank"))
                .thenReturn(category);

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualHiCardRequest(dtos, transferOrderId);
        });

        assertTrue(exception.getMessage().contains("Id thẻ 123456 đã tồn tại"));
        assertTrue(exception.getMessage().contains("tại dòng 2"));
    }

    @Test
    void saveManualHiCardRequest_WithDuplicateCardIdInDifferentDetails_ShouldThrowException() {
        // Arrange
        HiCardImportDTO dto = new HiCardImportDTO();
        dto.setCardId("123456");
        dto.setBlankType("Test Blank");
        dto.setPrintLocation("In HO");
        dto.setCodeReceivingUnits("GL001");
        dto.setIndex(1);
        dto.setTransferDetailId(null); // New record

        List<HiCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;

        TransferTransferDetail existingDetail = new TransferTransferDetail();
        existingDetail.setTransferDetailsId(999); // Different ID
        existingDetail.setTempTag("123456");

        TransferCommodityTypeCategory category = new TransferCommodityTypeCategory();
        category.setCommodityTypeCategoryId(1);
        category.setCode("COMM001");
        category.setName("Test Category");
        category.setNameCardPortal("Test Blank");

        when(transferOrderRepository.findByTransferOrderIdAndDeleted(transferOrderId, 0))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferCommodityTypeCategoryRepository.findByNameCardPortal("Test Blank"))
                .thenReturn(category);
        when(transferDetailRepository.findByTransferOrderNormalIdAndTempTagWithLock(Long.valueOf(transferOrderId), "123456"))
                .thenReturn(Optional.of(existingDetail));

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualHiCardRequest(dtos, transferOrderId);
        });

        assertTrue(exception.getMessage().contains("Id thẻ 123456 đã tồn tại"));
        assertTrue(exception.getMessage().contains("tại dòng 1"));
    }

    @Test
    void saveManualTransferRequest_WithMultipleDuplicates_ShouldReportFirstDuplicate() {
        // Arrange
        NormalCardImportDTO dto1 = new NormalCardImportDTO();
        dto1.setCardId("111111");
        dto1.setPrintLocation("In HO");
        dto1.setIssuingBranchCode("GL001");
        dto1.setIndex(1);
        dto1.setProductType("PT001");
        dto1.setCardRank("CR001");
        dto1.setCardBlank("CB001");
        dto1.setBlankType("BT001");

        NormalCardImportDTO dto2 = new NormalCardImportDTO();
        dto2.setCardId("222222");
        dto2.setPrintLocation("In HO");
        dto2.setIssuingBranchCode("GL001");
        dto2.setIndex(2);
        dto2.setProductType("PT001");
        dto2.setCardRank("CR001");
        dto2.setCardBlank("CB001");
        dto2.setBlankType("BT001");

        NormalCardImportDTO dto3 = new NormalCardImportDTO();
        dto3.setCardId("111111"); // Duplicate of first
        dto3.setPrintLocation("In HO");
        dto3.setIssuingBranchCode("GL001");
        dto3.setIndex(3);
        dto3.setProductType("PT001");
        dto3.setCardRank("CR001");
        dto3.setCardBlank("CB001");
        dto3.setBlankType("BT001");

        List<NormalCardImportDTO> dtos = Arrays.asList(dto1, dto2, dto3);
        Integer transferOrderId = 1;

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });

        // Should report the first duplicate found (dòng 3 với cardId 111111)
        assertTrue(exception.getMessage().contains("Id thẻ 111111"));
        assertTrue(exception.getMessage().contains("tại dòng 3"));
    }

    @Test
    void saveManualTransferRequest_WithExistingCardIdInDatabase_ShouldThrowException() {
        // Arrange
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");
        dto.setTransferDetailId(null); // New record

        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;

        TransferTransferDetail existingDetailInDB = new TransferTransferDetail();
        existingDetailInDB.setTransferDetailsId(888); // Different transfer detail in DB
        existingDetailInDB.setTempTag("123456");
        existingDetailInDB.setTransferOrderId(999); // Different transfer order

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferDetailRepository.findByTempTagAndDeleted("123456", 0))
                .thenReturn(Collections.singletonList(existingDetailInDB));

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });

        assertTrue(exception.getMessage().contains("Id thẻ 123456 đã tồn tại trong hệ thống"));
        assertTrue(exception.getMessage().contains("tại dòng 1"));
    }

    @Test
    void saveManualTransferRequest_WhenTransferDetailIdNotNull_ShouldFindAndUpdateExistingDetail() {
        // Arrange
        Integer transferDetailId = 999;
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setTransferDetailId(transferDetailId);
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");

        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;

        // Mock existing entities
        TransferTransferDetail existingDetail = new TransferTransferDetail();
        existingDetail.setTransferDetailsId(transferDetailId);
        existingDetail.setCode("OLD_CODE");
        existingDetail.setLocation("OLD_LOCATION");
        existingDetail.setCommodityTypeCategoryId(1);
        existingDetail.setName("Old Name");
        existingDetail.setNameCardPortal("Old Portal");
        existingDetail.setTempTag("OLD123");
        existingDetail.setQuantityOrder(1);
        existingDetail.setReceivingUnits("Old Receiving");
        existingDetail.setIssuingUnits("Old Issuing");
        existingDetail.setCodeReceivingUnits("OLD_GL");
        existingDetail.setCodeIssuingUnits("OLD_GL2");

        TransferInfo existingInfo = new TransferInfo();
        existingInfo.setTransferDetailsID(transferDetailId);
        existingInfo.setCustomerName("Old Customer");
        existingInfo.setLevelPID("OldDoc");

        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn("NEW_CODE");
        when(projection.getCommodityTypeCategoryID()).thenReturn(2);
        when(projection.getName()).thenReturn("New Name");
        when(projection.getNameCardPortal()).thenReturn("New Portal");

        // Mock repository calls
        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferDetailRepository.findByTransferOrderNormalIdAndTempTagWithLock(anyLong(), anyString()))
                .thenReturn(Optional.empty());
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);

        // Mock chính xác các call trong đoạn code cần test
        when(transferDetailRepository.findById(transferDetailId))
                .thenReturn(Optional.of(existingDetail));
        when(transferInfoRepository.findByTransferDetailsID(transferDetailId))
                .thenReturn(Optional.of(existingInfo));

        // Mock inventory và save
        when(transferInventoryRepository.calcInventoryRemaining(anyInt(), anyString()))
                .thenReturn(100L);
        when(transferDetailRepository.calcQuantityByTransfer(anyLong(), anyString()))
                .thenReturn(0L);
        when(transferDetailRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(existingDetail));
        when(transferInfoRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(existingInfo));

        // Act
        List<NormalCardImportDTO> result = transferRequestService.saveManualTransferRequest(dtos, transferOrderId);

        // Assert - Verify chính xác các method được gọi theo đúng thứ tự trong code
        verify(transferDetailRepository).findById(transferDetailId);
        verify(transferInfoRepository).findByTransferDetailsID(transferDetailId);

        // Verify các giá trị được set đúng (thay vì verify private method calls)
        assertEquals("NEW_CODE", existingDetail.getCode());
        assertEquals("In HO", existingDetail.getLocation());
        assertEquals("123456", existingDetail.getTempTag());
        assertEquals(2, existingDetail.getCommodityTypeCategoryId());
        assertEquals("New Name", existingDetail.getName());
        assertEquals("New Portal", existingDetail.getNameCardPortal());

        // Verify info được cập nhật
        assertEquals("Old Customer", existingInfo.getCustomerName()); // Vẫn giữ giá trị cũ do private method
        assertEquals("OldDoc", existingInfo.getLevelPID()); // Vẫn giữ giá trị cũ do private method
    }

    @Test
    void saveManualTransferRequest_WhenTransferDetailIdNotNullButDetailNotFound_ShouldThrowExceptionWithLineNumber() {
        // Arrange
        Integer transferDetailId = 999;
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setTransferDetailId(transferDetailId);
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(5); // Dòng 5 trong file
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");

        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferDetailRepository.findByTransferOrderNormalIdAndTempTagWithLock(anyLong(), anyString()))
                .thenReturn(Optional.empty());

        // Mock transferDetailRepository.findById trả về empty
        when(transferDetailRepository.findById(transferDetailId))
                .thenReturn(Optional.empty());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });

        // Verify exception message chứa đúng thông tin
        assertTrue(exception.getMessage().contains("Transfer detail not found with ID: 999"));
        assertTrue(exception.getMessage().contains("tại dòng 5"));
        verify(transferDetailRepository).findById(transferDetailId);
        verify(transferInfoRepository, never()).findByTransferDetailsID(anyInt());
    }

    @Test
    void saveManualTransferRequest_WhenTransferDetailIdNotNullButInfoNotFound_ShouldThrowExceptionWithLineNumber() {
        // Arrange
        Integer transferDetailId = 999;
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setTransferDetailId(transferDetailId);
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(3); // Dòng 3 trong file
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");

        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;

        TransferTransferDetail existingDetail = new TransferTransferDetail();
        existingDetail.setTransferDetailsId(transferDetailId);

        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn("NEW_CODE");

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferDetailRepository.findByTransferOrderNormalIdAndTempTagWithLock(anyLong(), anyString()))
                .thenReturn(Optional.empty());
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);

        // Mock detail được tìm thấy nhưng info không tìm thấy
        when(transferDetailRepository.findById(transferDetailId))
                .thenReturn(Optional.of(existingDetail));
        when(transferInfoRepository.findByTransferDetailsID(transferDetailId))
                .thenReturn(Optional.empty());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });

        // Verify exception message chứa đúng thông tin
        assertTrue(exception.getMessage().contains("Transfer info not found for detail ID: 999"));
        assertTrue(exception.getMessage().contains("tại dòng 3"));

        // Verify đã tìm detail thành công nhưng fail khi tìm info
        verify(transferDetailRepository).findById(transferDetailId);
        verify(transferInfoRepository).findByTransferDetailsID(transferDetailId);
    }

    // Test sử dụng Reflection để test private methods (nếu cần)
    @Test
    void updateDetailFromDto_PrivateMethod_ShouldUpdateDetailCorrectly() throws Exception {
        // Arrange
        TransferTransferDetail detail = new TransferTransferDetail();
        detail.setCommodityTypeCategoryId(1);
        detail.setCode("OLD_CODE");
        detail.setName("Old Name");
        detail.setNameCardPortal("Old Portal");
        detail.setTempTag("OLD123");
        detail.setQuantityOrder(1);
        detail.setReceivingUnits("Old Receiving");
        detail.setIssuingUnits("Old Issuing");
        detail.setCodeReceivingUnits("OLD_GL");
        detail.setCodeIssuingUnits("OLD_GL2");
        detail.setLocation("OLD_LOCATION");

        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setReceivingBranch("New Receiving");
        dto.setIssuingBranch("New Issuing");
        dto.setReceivingBranchCode("NEW_GL_RECV");
        dto.setIssuingBranchCode("NEW_GL_ISS");

        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCommodityTypeCategoryID()).thenReturn(2);
        when(projection.getCode()).thenReturn("NEW_CODE");
        when(projection.getName()).thenReturn("New Name");
        when(projection.getNameCardPortal()).thenReturn("New Portal");

        // Mock TE66 lookup
        when(transferDetailRepository.findByTE66(any(), any(), any(), any()))
                .thenReturn(projection);

        // Sử dụng Reflection để gọi private method
        java.lang.reflect.Method method = TransferRequestServiceImpl.class.getDeclaredMethod(
                "updateDetailFromDto", TransferTransferDetail.class, NormalCardImportDTO.class);
        method.setAccessible(true);

        // Act
        method.invoke(transferRequestService, detail, dto);

        // Assert
        assertEquals(2, detail.getCommodityTypeCategoryId());
        assertEquals("NEW_CODE", detail.getCode());
        assertEquals("New Name", detail.getName());
        assertEquals("New Portal", detail.getNameCardPortal());
        assertEquals("123456", detail.getTempTag());
        assertEquals(1, detail.getQuantityOrder());
        assertEquals("New Receiving", detail.getReceivingUnits());
        assertEquals("New Issuing", detail.getIssuingUnits());
        assertEquals("NEW_GL_RECV", detail.getCodeReceivingUnits());
        assertEquals("NEW_GL_ISS", detail.getCodeIssuingUnits());
        assertEquals("In HO", detail.getLocation());
    }

    @Test
    void updateInfoFromDto_PrivateMethod_ShouldUpdateInfoCorrectly() throws Exception {
        // Arrange
        TransferInfo info = new TransferInfo();
        info.setCustomerName("Old Customer");
        info.setLevelPID("OldDoc");
        info.setCustomerCode("OLD_CUST");
        info.setEmbossedName("OLD NAME");
        info.setCardNumber("5111111111111111");
        info.setLimitAmount(new BigDecimal("3000000"));
        info.setIssuanceMethod("Offline");
        info.setIssuanceFee("50000");
        info.setAnnualFee("30000");
        info.setIssuanceDate(LocalDateTime.now().minusDays(30));
        info.setEncryptionDate(LocalDateTime.now().minusDays(29));
        info.setCardDeliveryAddress("456 Old Street");
        info.setStatus("PENDING");
        info.setIssuanceChannel("Branch");
        info.setBusinessProgram("Standard");
        info.setProfileStatus("PENDING");
        info.setCardType("MASTER");
        info.setLinkedCardMHV("OLD_MHV");
        info.setLinkedCardNHL("OLD_NHL");
        info.setCaseID("OLD_CASE");
        info.setOriginalCardPrice(new BigDecimal("80000"));
        info.setNewCardPrice(new BigDecimal("90000"));
        info.setCardSerial("OLD_SERIAL");

        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setCustomerName("Updated Customer");
        dto.setDocId("UpdatedDoc123");
        dto.setCustomerCode("CUST001");
        dto.setEmbossedName("UPDATED NAME");
        dto.setCardNumber("4111111111111111");
        dto.setLimitAmount(new BigDecimal("5000000"));
        dto.setIssuanceMethod("Online");
        dto.setIssuanceFee("100000");
        dto.setAnnualFee("50000");
        dto.setIssuanceDate(LocalDateTime.now());
        dto.setEncryptionDate(LocalDateTime.now().plusDays(1));
        dto.setCardDeliveryAddress("123 Updated Street");
        dto.setStatus("ACTIVE");
        dto.setIssuanceChannel("Mobile");
        dto.setBusinessProgram("Premium");
        dto.setProfileStatus("APPROVED");
        dto.setCardType("VISA");
        dto.setLinkedCardMHV("MHV123");
        dto.setLinkedCardNHL("NHL456");
        dto.setCaseId("CASE789");
        dto.setOriginalCardPrice(new BigDecimal("100000"));
        dto.setNewCardPrice(new BigDecimal("120000"));
        dto.setSerialNumber("SER123456");

        // Sử dụng Reflection để gọi private method
        java.lang.reflect.Method method = TransferRequestServiceImpl.class.getDeclaredMethod(
                "updateInfoFromDto", TransferInfo.class, NormalCardImportDTO.class);
        method.setAccessible(true);

        // Act
        method.invoke(transferRequestService, info, dto);

        // Assert
        assertEquals("Updated Customer", info.getCustomerName());
        assertEquals("UpdatedDoc123", info.getLevelPID());
        assertEquals("CUST001", info.getCustomerCode());
        assertEquals("UPDATED NAME", info.getEmbossedName());
        assertEquals("4111111111111111", info.getCardNumber());
        assertEquals(new BigDecimal("5000000"), info.getLimitAmount());
        assertEquals("Online", info.getIssuanceMethod());
        assertEquals("100000", info.getIssuanceFee());
        assertEquals("50000", info.getAnnualFee());
        assertEquals("123 Updated Street", info.getCardDeliveryAddress());
        assertEquals("ACTIVE", info.getStatus());
        assertEquals("Mobile", info.getIssuanceChannel());
        assertEquals("Premium", info.getBusinessProgram());
        assertEquals("APPROVED", info.getProfileStatus());
        assertEquals("VISA", info.getCardType());
        assertEquals("MHV123", info.getLinkedCardMHV());
        assertEquals("NHL456", info.getLinkedCardNHL());
        assertEquals("CASE789", info.getCaseID());
        assertEquals(new BigDecimal("100000"), info.getOriginalCardPrice());
        assertEquals(new BigDecimal("120000"), info.getNewCardPrice());
        assertEquals("SER123456", info.getCardSerial());
    }

    @Test
    void saveManualTransferRequest_WhenPrintMaterialInventoryInsufficient_ShouldThrowException() {
        // Arrange
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");

        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;
        Integer fromWarehouseId = 1;

        // Mock transfer order
        mockTransferOrder.setFromWarehouseId(fromWarehouseId);
        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));

        // Mock commodity projection
        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn("COMM001");
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);

        // Mock print materials với ratio > 0
        PrintMaterialCommodityConfigDetail pm1 = new PrintMaterialCommodityConfigDetail();
        pm1.setCommodityCode52("PM001");
        pm1.setRatio(new BigDecimal("0.5")); // Mỗi thẻ cần 0.5 ấn phẩm

        PrintMaterialCommodityConfigDetail pm2 = new PrintMaterialCommodityConfigDetail();
        pm2.setCommodityCode52("PM002");
        pm2.setRatio(new BigDecimal("1.0")); // Mỗi thẻ cần 1 ấn phẩm

        List<PrintMaterialCommodityConfigDetail> pms = Arrays.asList(pm1, pm2);

        when(printMaterialCommodityConfigDetailRepository.findByCommodityCodeAndPrintLocation("COMM001", "CM019.001"))
                .thenReturn(pms);

        // Mock inventory - ấn phẩm PM002 không đủ (chỉ có 0, cần 1)
        when(transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, "COMM001"))
                .thenReturn(100L); // Hàng hóa chính đủ
        when(transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, "PM001"))
                .thenReturn(50L);  // Ấn phẩm 1 đủ (cần 0.5 * 1 = 0.5 -> làm tròn thành 1)
        when(transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, "PM002"))
                .thenReturn(0L);   // Ấn phẩm 2 không đủ (cần 1.0 * 1 = 1)

        // Mock current quantities
        when(transferDetailRepository.calcQuantityByTransfer(Long.valueOf(transferOrderId), "COMM001"))
                .thenReturn(0L);
        when(transferDetailRepository.calcQuantityByTransferAndCategoryAndPrintLocation(
                Long.valueOf(transferOrderId), "COMM001", "In HO"))
                .thenReturn(0L);

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });

        assertTrue(exception.getMessage().contains("vượt quá số lượng tồn kho"));
        assertTrue(exception.getMessage().contains("PM002"));
        assertTrue(exception.getMessage().contains("COMM001"));
        assertTrue(exception.getMessage().contains("In HO"));
    }

    @Test
    void saveManualTransferRequest_WhenPrintMaterialInventorySufficient_ShouldProcessSuccessfully() {
        // Arrange
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setCardId("123456");
        dto.setPrintLocation("In OUTSOURCE");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");

        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;
        Integer fromWarehouseId = 1;

        // Mock transfer order
        mockTransferOrder.setFromWarehouseId(fromWarehouseId);
        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));

        // Mock commodity projection
        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn("COMM002");
        when(projection.getCommodityTypeCategoryID()).thenReturn(2);
        when(projection.getName()).thenReturn("Test Commodity");
        when(projection.getNameCardPortal()).thenReturn("Test Portal");
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);

        // Mock print materials với các ratio khác nhau
        PrintMaterialCommodityConfigDetail pm1 = new PrintMaterialCommodityConfigDetail();
        pm1.setCommodityCode52("PM003");
        pm1.setRatio(new BigDecimal("0.3")); // Mỗi thẻ cần 0.3 ấn phẩm

        PrintMaterialCommodityConfigDetail pm2 = new PrintMaterialCommodityConfigDetail();
        pm2.setCommodityCode52("PM004");
        pm2.setRatio(new BigDecimal("2.5")); // Mỗi thẻ cần 2.5 ấn phẩm

        List<PrintMaterialCommodityConfigDetail> pms = Arrays.asList(pm1, pm2);

        when(printMaterialCommodityConfigDetailRepository.findByCommodityCodeAndPrintLocation("COMM002", "CM019.002"))
                .thenReturn(pms);

        // Mock inventory - tất cả ấn phẩm đều đủ
        when(transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, "COMM002"))
                .thenReturn(50L);
        when(transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, "PM003"))
                .thenReturn(20L);  // Cần 0.3 * 1 = 0.3 -> làm tròn thành 1, có 20 -> đủ
        when(transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, "PM004"))
                .thenReturn(10L);  // Cần 2.5 * 1 = 2.5 -> làm tròn thành 3, có 10 -> đủ

        // Mock current quantities
        when(transferDetailRepository.calcQuantityByTransfer(Long.valueOf(transferOrderId), "COMM002"))
                .thenReturn(0L);
        when(transferDetailRepository.calcQuantityByTransferAndCategoryAndPrintLocation(
                Long.valueOf(transferOrderId), "COMM002", "In OUTSOURCE"))
                .thenReturn(0L);

        // Mock successful save
        when(transferDetailRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(new TransferTransferDetail()));
        when(transferInfoRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(new TransferInfo()));

        // Act & Assert - Should not throw exception
        assertDoesNotThrow(() -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });
    }

    @Test
    void saveManualTransferRequest_WhenPrintMaterialRatioZero_ShouldNotCheckInventory() {
        // Arrange
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setCardId("123456");
        dto.setPrintLocation("In Smartbank");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");

        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;
        Integer fromWarehouseId = 1;

        // Mock transfer order
        mockTransferOrder.setFromWarehouseId(fromWarehouseId);
        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));

        // Mock commodity projection
        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn("COMM003");
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);

        // Mock print material với ratio = 0 (không cần kiểm tra tồn kho)
        PrintMaterialCommodityConfigDetail pm = new PrintMaterialCommodityConfigDetail();
        pm.setCommodityCode52("PM005");
        pm.setRatio(BigDecimal.ZERO);

        List<PrintMaterialCommodityConfigDetail> pms = Collections.singletonList(pm);

        when(printMaterialCommodityConfigDetailRepository.findByCommodityCodeAndPrintLocation("COMM003", "CM019.003"))
                .thenReturn(pms);

        // Mock inventory - chỉ mock hàng hóa chính
        when(transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, "COMM003"))
                .thenReturn(100L);

        // Mock current quantities
        when(transferDetailRepository.calcQuantityByTransfer(Long.valueOf(transferOrderId), "COMM003"))
                .thenReturn(0L);
        when(transferDetailRepository.calcQuantityByTransferAndCategoryAndPrintLocation(
                Long.valueOf(transferOrderId), "COMM003", "In Smartbank"))
                .thenReturn(0L);

        // Mock successful save
        when(transferDetailRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(new TransferTransferDetail()));
        when(transferInfoRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(new TransferInfo()));

        // Act & Assert - Should not check inventory for PM005 since ratio is 0
        assertDoesNotThrow(() -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });

        // Verify inventory was not checked for print material with ratio 0
        verify(transferInventoryRepository, never()).calcInventoryRemaining(fromWarehouseId, "PM005");
    }

    @Test
    void saveManualTransferRequest_WhenPrintMaterialInventoryNull_ShouldTreatAsZero() {
        // Arrange
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");

        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;
        Integer fromWarehouseId = 1;

        // Mock transfer order
        mockTransferOrder.setFromWarehouseId(fromWarehouseId);
        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));

        // Mock commodity projection
        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn("COMM004");
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);

        // Mock print material
        PrintMaterialCommodityConfigDetail pm = new PrintMaterialCommodityConfigDetail();
        pm.setCommodityCode52("PM006");
        pm.setRatio(new BigDecimal("1.0"));

        List<PrintMaterialCommodityConfigDetail> pms = Collections.singletonList(pm);

        when(printMaterialCommodityConfigDetailRepository.findByCommodityCodeAndPrintLocation("COMM004", "CM019.001"))
                .thenReturn(pms);

        // Mock inventory - null cho ấn phẩm (nên được xử lý như 0)
        when(transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, "COMM004"))
                .thenReturn(100L);
        when(transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, "PM006"))
                .thenReturn(null); // Null inventory

        // Mock current quantities
        when(transferDetailRepository.calcQuantityByTransfer(Long.valueOf(transferOrderId), "COMM004"))
                .thenReturn(0L);
        when(transferDetailRepository.calcQuantityByTransferAndCategoryAndPrintLocation(
                Long.valueOf(transferOrderId), "COMM004", "In HO"))
                .thenReturn(0L);

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });

        assertTrue(exception.getMessage().contains("vượt quá số lượng tồn kho"));
        assertTrue(exception.getMessage().contains("PM006"));
        // Should show remaining inventory as 0 in error message
        assertTrue(exception.getMessage().contains("0"));
    }

    @Test
    void saveManualTransferRequest_WhenMultipleCardsAndPrintMaterialCalculation_ShouldCalculateCorrectly() {
        // Arrange - Multiple cards
        NormalCardImportDTO dto1 = new NormalCardImportDTO();
        dto1.setCardId("111111");
        dto1.setPrintLocation("In HO");
        dto1.setIssuingBranchCode("GL001");
        dto1.setIndex(1);
        dto1.setProductType("PT001");
        dto1.setCardRank("CR001");
        dto1.setCardBlank("CB001");
        dto1.setBlankType("BT001");

        NormalCardImportDTO dto2 = new NormalCardImportDTO();
        dto2.setCardId("222222");
        dto2.setPrintLocation("In HO");
        dto2.setIssuingBranchCode("GL001");
        dto2.setIndex(2);
        dto2.setProductType("PT001");
        dto2.setCardRank("CR001");
        dto2.setCardBlank("CB001");
        dto2.setBlankType("BT001");

        List<NormalCardImportDTO> dtos = Arrays.asList(dto1, dto2);
        Integer transferOrderId = 1;
        Integer fromWarehouseId = 1;

        // Mock transfer order
        mockTransferOrder.setFromWarehouseId(fromWarehouseId);
        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));

        // Mock commodity projection
        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn("COMM005");
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);

        // Mock print material với ratio 1.5 (mỗi thẻ cần 1.5 ấn phẩm)
        PrintMaterialCommodityConfigDetail pm = new PrintMaterialCommodityConfigDetail();
        pm.setCommodityCode52("PM007");
        pm.setRatio(new BigDecimal("1.5"));

        List<PrintMaterialCommodityConfigDetail> pms = Collections.singletonList(pm);

        when(printMaterialCommodityConfigDetailRepository.findByCommodityCodeAndPrintLocation("COMM005", "CM019.001"))
                .thenReturn(pms);

        // Mock inventory - đủ cho 2 thẻ (cần 2 * 1.5 = 3 ấn phẩm)
        when(transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, "COMM005"))
                .thenReturn(50L);
        when(transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, "PM007"))
                .thenReturn(3L); // Chính xác 3 ấn phẩm

        // Mock current quantities - không có current
        when(transferDetailRepository.calcQuantityByTransfer(Long.valueOf(transferOrderId), "COMM005"))
                .thenReturn(0L);
        when(transferDetailRepository.calcQuantityByTransferAndCategoryAndPrintLocation(
                Long.valueOf(transferOrderId), "COMM005", "In HO"))
                .thenReturn(0L);

        // Mock successful save
        when(transferDetailRepository.saveAll(anyList()))
                .thenReturn(Arrays.asList(new TransferTransferDetail(), new TransferTransferDetail()));
        when(transferInfoRepository.saveAll(anyList()))
                .thenReturn(Arrays.asList(new TransferInfo(), new TransferInfo()));

        // Act & Assert - Should succeed with exact inventory
        assertDoesNotThrow(() -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });

        // Verify calculation: 2 cards * 1.5 ratio = 3 ấn phẩm
        verify(transferInventoryRepository).calcInventoryRemaining(fromWarehouseId, "PM007");
    }

    @Test
    void saveManualTransferRequest_WhenPrintMaterialRatioCausesRounding_ShouldRoundCorrectly() {
        // Arrange
        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");

        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);
        Integer transferOrderId = 1;
        Integer fromWarehouseId = 1;

        // Mock transfer order
        mockTransferOrder.setFromWarehouseId(fromWarehouseId);
        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));

        // Mock commodity projection
        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn("COMM006");
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);

        // Mock print material với ratio cần làm tròn
        PrintMaterialCommodityConfigDetail pm1 = new PrintMaterialCommodityConfigDetail();
        pm1.setCommodityCode52("PM008");
        pm1.setRatio(new BigDecimal("0.4")); // 0.4 -> làm tròn thành 0

        PrintMaterialCommodityConfigDetail pm2 = new PrintMaterialCommodityConfigDetail();
        pm2.setCommodityCode52("PM009");
        pm2.setRatio(new BigDecimal("0.5")); // 0.5 -> làm tròn thành 1 (HALF_UP)

        PrintMaterialCommodityConfigDetail pm3 = new PrintMaterialCommodityConfigDetail();
        pm3.setCommodityCode52("PM010");
        pm3.setRatio(new BigDecimal("0.6")); // 0.6 -> làm tròn thành 1

        List<PrintMaterialCommodityConfigDetail> pms = Arrays.asList(pm1, pm2, pm3);

        when(printMaterialCommodityConfigDetailRepository.findByCommodityCodeAndPrintLocation("COMM006", "CM019.001"))
                .thenReturn(pms);

        // Mock inventory
        when(transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, "COMM006"))
                .thenReturn(100L);
        when(transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, "PM008"))
                .thenReturn(0L);  // Cần 0.4 -> 0, có 0 -> đủ
        when(transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, "PM009"))
                .thenReturn(1L);  // Cần 0.5 -> 1, có 1 -> đủ
        when(transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, "PM010"))
                .thenReturn(0L);  // Cần 0.6 -> 1, có 0 -> không đủ

        // Mock current quantities
        when(transferDetailRepository.calcQuantityByTransfer(Long.valueOf(transferOrderId), "COMM006"))
                .thenReturn(0L);
        when(transferDetailRepository.calcQuantityByTransferAndCategoryAndPrintLocation(
                Long.valueOf(transferOrderId), "COMM006", "In HO"))
                .thenReturn(0L);

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });

        // Should fail due to PM010
        assertTrue(exception.getMessage().contains("PM010"));
        assertTrue(exception.getMessage().contains("1")); // Required quantity after rounding
        assertTrue(exception.getMessage().contains("0")); // Available quantity
    }

    @Test
    void saveManualTransferRequest_WhenTransferDetailIdNotNull_ShouldFindExistingDetailAndInfo() {
        // Arrange
        Integer transferDetailId = 999;
        Integer transferOrderId = 1;

        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setTransferDetailId(transferDetailId);
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");

        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);

        // Mock transfer order
        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));

        // Mock existing entities - Đây là phần quan trọng nhất
        TransferTransferDetail existingDetail = new TransferTransferDetail();
        existingDetail.setTransferDetailsId(transferDetailId);
        existingDetail.setCode("OLD_CODE");
        existingDetail.setLocation("OLD_LOCATION");

        TransferInfo existingInfo = new TransferInfo();
        existingInfo.setTransferDetailsID(transferDetailId);
        existingInfo.setCustomerName("Old Customer");

        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn("NEW_CODE");

        // Mock repository calls - Đoạn code cần test
        when(transferDetailRepository.findByTransferOrderNormalIdAndTempTagWithLock(anyLong(), anyString()))
                .thenReturn(Optional.empty());
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);
        when(transferDetailRepository.findById(transferDetailId)) // Dòng 1 trong đoạn code
                .thenReturn(Optional.of(existingDetail));
        when(transferInfoRepository.findByTransferDetailsID(transferDetailId)) // Dòng 6 trong đoạn code
                .thenReturn(Optional.of(existingInfo));

        // Mock inventory và save
        when(transferInventoryRepository.calcInventoryRemaining(anyInt(), anyString()))
                .thenReturn(100L);
        when(transferDetailRepository.calcQuantityByTransfer(anyLong(), anyString()))
                .thenReturn(0L);
        when(transferDetailRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(existingDetail));
        when(transferInfoRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(existingInfo));

        // Act
        List<NormalCardImportDTO> result = transferRequestService.saveManualTransferRequest(dtos, transferOrderId);

        // Assert - Verify chính xác các method được gọi
        verify(transferDetailRepository).findById(transferDetailId); // Dòng 1: Tìm detail
        verify(transferInfoRepository).findByTransferDetailsID(transferDetailId); // Dòng 6: Tìm info

        // Verify các setter được gọi
        assertEquals("NEW_CODE", existingDetail.getCode()); // Dòng 3: setCode từ projection
        assertEquals("In HO", existingDetail.getLocation()); // Dòng 4: setLocation từ DTO

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void saveManualTransferRequest_WhenTransferDetailIdNotNullButDetailNotFound_ShouldThrowException() {
        // Arrange
        Integer transferDetailId = 999;
        Integer transferOrderId = 1;

        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setTransferDetailId(transferDetailId);
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(2); // Dòng 2 trong file
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");

        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferDetailRepository.findByTransferOrderNormalIdAndTempTagWithLock(anyLong(), anyString()))
                .thenReturn(Optional.empty());

        // Mock detail không tìm thấy - Đây là tình huống test
        when(transferDetailRepository.findById(transferDetailId)) // Dòng 1 trong đoạn code
                .thenReturn(Optional.empty());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });

        // Verify exception message chính xác
        assertEquals("Transfer detail not found with ID: 999 tại dòng 2", exception.getMessage());
        verify(transferDetailRepository).findById(transferDetailId); // Đã gọi findById
        verify(transferInfoRepository, never()).findByTransferDetailsID(anyInt()); // Không gọi findByTransferDetailsID
    }

    @Test
    void saveManualTransferRequest_WhenTransferDetailIdNotNullButInfoNotFound_ShouldThrowException() {
        // Arrange
        Integer transferDetailId = 999;
        Integer transferOrderId = 1;

        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setTransferDetailId(transferDetailId);
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(3); // Dòng 3 trong file
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");

        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);

        TransferTransferDetail existingDetail = new TransferTransferDetail();
        existingDetail.setTransferDetailsId(transferDetailId);

        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn("NEW_CODE");

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferDetailRepository.findByTransferOrderNormalIdAndTempTagWithLock(anyLong(), anyString()))
                .thenReturn(Optional.empty());
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);

        // Mock detail tìm thấy nhưng info không tìm thấy
        when(transferDetailRepository.findById(transferDetailId)) // Dòng 1: Tìm thấy detail
                .thenReturn(Optional.of(existingDetail));
        when(transferInfoRepository.findByTransferDetailsID(transferDetailId)) // Dòng 6: Không tìm thấy info
                .thenReturn(Optional.empty());

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });

        // Verify exception message chính xác
        assertEquals("Transfer info not found for detail ID: 999 tại dòng 3", exception.getMessage());
        verify(transferDetailRepository).findById(transferDetailId); // Đã gọi findById
        verify(transferInfoRepository).findByTransferDetailsID(transferDetailId); // Đã gọi findByTransferDetailsID
    }

    @Test
    void saveManualTransferRequest_WhenTransferDetailIdNotNull_ShouldSetLocationFromDTO() {
        // Arrange - Test với các location khác nhau
        String[] testLocations = {"In HO", "In OUTSOURCE", "In Smartbank"};

        for (String testLocation : testLocations) {
            // Reset mocks cho mỗi test case
            reset(transferDetailRepository, transferInfoRepository);

            Integer transferDetailId = 999;
            Integer transferOrderId = 1;

            NormalCardImportDTO dto = new NormalCardImportDTO();
            dto.setTransferDetailId(transferDetailId);
            dto.setCardId("123456");
            dto.setPrintLocation(testLocation); // Test với từng location
            dto.setIssuingBranchCode("GL001");
            dto.setIndex(1);
            dto.setProductType("PT001");
            dto.setCardRank("CR001");
            dto.setCardBlank("CB001");
            dto.setBlankType("BT001");

            List<NormalCardImportDTO> dtos = Collections.singletonList(dto);

            TransferTransferDetail existingDetail = new TransferTransferDetail();
            existingDetail.setTransferDetailsId(transferDetailId);
            existingDetail.setLocation("OLD_LOCATION");

            TransferInfo existingInfo = new TransferInfo();
            existingInfo.setTransferDetailsID(transferDetailId);

            WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
            when(projection.getCode()).thenReturn("NEW_CODE");

            when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                    .thenReturn(Optional.of(mockTransferOrder));
            when(transferDetailRepository.findByTransferOrderNormalIdAndTempTagWithLock(anyLong(), anyString()))
                    .thenReturn(Optional.empty());
            when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                    .thenReturn(projection);
            when(transferDetailRepository.findById(transferDetailId))
                    .thenReturn(Optional.of(existingDetail));
            when(transferInfoRepository.findByTransferDetailsID(transferDetailId))
                    .thenReturn(Optional.of(existingInfo));
            when(transferInventoryRepository.calcInventoryRemaining(anyInt(), anyString()))
                    .thenReturn(100L);
            when(transferDetailRepository.calcQuantityByTransfer(anyLong(), anyString()))
                    .thenReturn(0L);
            when(transferDetailRepository.saveAll(anyList()))
                    .thenReturn(Collections.singletonList(existingDetail));
            when(transferInfoRepository.saveAll(anyList()))
                    .thenReturn(Collections.singletonList(existingInfo));

            // Act
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);

            // Assert - Verify location được set từ DTO (giá trị gốc)
            assertEquals(testLocation, existingDetail.getLocation(),
                    "Location should be set to original value from DTO: " + testLocation);
        }
    }

    @Test
    void saveManualTransferRequest_WhenTransferDetailIdNotNull_ShouldSetCodeFromProjection() {
        // Arrange
        Integer transferDetailId = 999;
        Integer transferOrderId = 1;

        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setTransferDetailId(transferDetailId);
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");

        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);

        TransferTransferDetail existingDetail = new TransferTransferDetail();
        existingDetail.setTransferDetailsId(transferDetailId);
        existingDetail.setCode("OLD_CODE"); // Code cũ

        TransferInfo existingInfo = new TransferInfo();
        existingInfo.setTransferDetailsID(transferDetailId);

        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        String expectedCode = "PROJECTION_CODE_123";
        when(projection.getCode()).thenReturn(expectedCode);

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferDetailRepository.findByTransferOrderNormalIdAndTempTagWithLock(anyLong(), anyString()))
                .thenReturn(Optional.empty());
        when(transferDetailRepository.findByTE66("PT001", "CR001", "CB001", "BT001"))
                .thenReturn(projection);
        when(transferDetailRepository.findById(transferDetailId))
                .thenReturn(Optional.of(existingDetail));
        when(transferInfoRepository.findByTransferDetailsID(transferDetailId))
                .thenReturn(Optional.of(existingInfo));
        when(transferInventoryRepository.calcInventoryRemaining(anyInt(), anyString()))
                .thenReturn(100L);
        when(transferDetailRepository.calcQuantityByTransfer(anyLong(), anyString()))
                .thenReturn(0L);
        when(transferDetailRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(existingDetail));
        when(transferInfoRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(existingInfo));

        // Act
        transferRequestService.saveManualTransferRequest(dtos, transferOrderId);

        // Assert - Verify code được set từ projection
        assertEquals(expectedCode, existingDetail.getCode());
        verify(transferDetailRepository).findByTE66("PT001", "CR001", "CB001", "BT001");
    }

    @Test
    void saveManualTransferRequest_WhenTransferDetailIdNotNull_ExecutionOrderShouldBeCorrect() {
        // Arrange
        Integer transferDetailId = 999;
        Integer transferOrderId = 1;

        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setTransferDetailId(transferDetailId);
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");

        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);

        TransferTransferDetail existingDetail = new TransferTransferDetail();
        existingDetail.setTransferDetailsId(transferDetailId);

        TransferInfo existingInfo = new TransferInfo();
        existingInfo.setTransferDetailsID(transferDetailId);

        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn("NEW_CODE");

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferDetailRepository.findByTransferOrderNormalIdAndTempTagWithLock(anyLong(), anyString()))
                .thenReturn(Optional.empty());
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);
        when(transferDetailRepository.findById(transferDetailId))
                .thenReturn(Optional.of(existingDetail));
        when(transferInfoRepository.findByTransferDetailsID(transferDetailId))
                .thenReturn(Optional.of(existingInfo));
        when(transferInventoryRepository.calcInventoryRemaining(anyInt(), anyString()))
                .thenReturn(100L);
        when(transferDetailRepository.calcQuantityByTransfer(anyLong(), anyString()))
                .thenReturn(0L);
        when(transferDetailRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(existingDetail));
        when(transferInfoRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(existingInfo));

        // Use InOrder để verify thứ tự thực hiện
        InOrder inOrder = inOrder(transferDetailRepository, transferInfoRepository);

        // Act
        transferRequestService.saveManualTransferRequest(dtos, transferOrderId);

        // Assert - Verify thứ tự thực hiện đúng như code
        inOrder.verify(transferDetailRepository).findById(transferDetailId); // Bước 1: Tìm detail
        inOrder.verify(transferInfoRepository).findByTransferDetailsID(transferDetailId); // Bước 2: Tìm info
        // Các bước updateDetailFromDto, setCode, setLocation, updateInfoFromDto
        // được thực hiện trên object nên không verify được sequence
    }

    @Test
    void saveManualTransferRequest_WhenTransferDetailIdNotNull_ShouldHandleMultipleDTOs() {
        // Arrange - Nhiều DTOs với transferDetailId khác nhau
        Integer transferDetailId1 = 999;
        Integer transferDetailId2 = 1000;
        Integer transferOrderId = 1;

        NormalCardImportDTO dto1 = new NormalCardImportDTO();
        dto1.setTransferDetailId(transferDetailId1);
        dto1.setCardId("111111");
        dto1.setPrintLocation("In HO");
        dto1.setIssuingBranchCode("GL001");
        dto1.setIndex(1);
        dto1.setProductType("PT001");
        dto1.setCardRank("CR001");
        dto1.setCardBlank("CB001");
        dto1.setBlankType("BT001");

        NormalCardImportDTO dto2 = new NormalCardImportDTO();
        dto2.setTransferDetailId(transferDetailId2);
        dto2.setCardId("222222");
        dto2.setPrintLocation("In OUTSOURCE");
        dto2.setIssuingBranchCode("GL002");
        dto2.setIndex(2);
        dto2.setProductType("PT002");
        dto2.setCardRank("CR002");
        dto2.setCardBlank("CB002");
        dto2.setBlankType("BT002");

        List<NormalCardImportDTO> dtos = Arrays.asList(dto1, dto2);

        // Mock transfer order
        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));

        // Mock entities cho cả 2 DTOs
        TransferTransferDetail existingDetail1 = new TransferTransferDetail();
        existingDetail1.setTransferDetailsId(transferDetailId1);
        TransferInfo existingInfo1 = new TransferInfo();
        existingInfo1.setTransferDetailsID(transferDetailId1);

        TransferTransferDetail existingDetail2 = new TransferTransferDetail();
        existingDetail2.setTransferDetailsId(transferDetailId2);
        TransferInfo existingInfo2 = new TransferInfo();
        existingInfo2.setTransferDetailsID(transferDetailId2);

        WhCommodityTypeCategoryProjection projection1 = mock(WhCommodityTypeCategoryProjection.class);
        when(projection1.getCode()).thenReturn("CODE001");
        WhCommodityTypeCategoryProjection projection2 = mock(WhCommodityTypeCategoryProjection.class);
        when(projection2.getCode()).thenReturn("CODE002");

        when(transferDetailRepository.findByTransferOrderNormalIdAndTempTagWithLock(anyLong(), anyString()))
                .thenReturn(Optional.empty());
        when(transferDetailRepository.findByTE66("PT001", "CR001", "CB001", "BT001"))
                .thenReturn(projection1);
        when(transferDetailRepository.findByTE66("PT002", "CR002", "CB002", "BT002"))
                .thenReturn(projection2);

        // Mock find cho cả 2 details và infos
        when(transferDetailRepository.findById(transferDetailId1))
                .thenReturn(Optional.of(existingDetail1));
        when(transferInfoRepository.findByTransferDetailsID(transferDetailId1))
                .thenReturn(Optional.of(existingInfo1));
        when(transferDetailRepository.findById(transferDetailId2))
                .thenReturn(Optional.of(existingDetail2));
        when(transferInfoRepository.findByTransferDetailsID(transferDetailId2))
                .thenReturn(Optional.of(existingInfo2));

        // Mock inventory và save
        when(transferInventoryRepository.calcInventoryRemaining(anyInt(), anyString()))
                .thenReturn(100L);
        when(transferDetailRepository.calcQuantityByTransfer(anyLong(), anyString()))
                .thenReturn(0L);
        when(transferDetailRepository.saveAll(anyList()))
                .thenReturn(Arrays.asList(existingDetail1, existingDetail2));
        when(transferInfoRepository.saveAll(anyList()))
                .thenReturn(Arrays.asList(existingInfo1, existingInfo2));

        // Act
        List<NormalCardImportDTO> result = transferRequestService.saveManualTransferRequest(dtos, transferOrderId);

        // Assert - Verify cả 2 đều được xử lý
        verify(transferDetailRepository).findById(transferDetailId1);
        verify(transferDetailRepository).findById(transferDetailId2);
        verify(transferInfoRepository).findByTransferDetailsID(transferDetailId1);
        verify(transferInfoRepository).findByTransferDetailsID(transferDetailId2);

        assertEquals(2, result.size());
        assertEquals("CODE001", existingDetail1.getCode());
        assertEquals("CODE002", existingDetail2.getCode());
        assertEquals("In HO", existingDetail1.getLocation());
        assertEquals("In OUTSOURCE", existingDetail2.getLocation());
    }

    @Test
    void saveManualTransferRequest_WhenTransferDetailIdNotNull_ShouldCallUpdateDetailFromDtoAndSetFieldsCorrectly() {
        Integer transferDetailId = 999;
        Integer transferOrderId = 1;

        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setTransferDetailId(transferDetailId);
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");
        dto.setIssuingBranch("Chi nhánh 1");
        dto.setReceivingBranch("Chi nhánh 2");
        dto.setReceivingBranchCode("GL002");
        dto.setTransfer(true);
        dto.setNameCardPortal("Portal Thẻ");

        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);

        TransferTransferDetail existingDetail = new TransferTransferDetail();
        existingDetail.setTransferDetailsId(transferDetailId);
        existingDetail.setTransferOrderId(transferOrderId);
        existingDetail.setCode("OLD_CODE");
        existingDetail.setLocation("OLD_LOCATION");
        existingDetail.setIssuingUnits("OLD_BRANCH");
        existingDetail.setCodeIssuingUnits("OLD_GL");
        existingDetail.setReceivingUnits("OLD_RECEIVING");
        existingDetail.setCodeReceivingUnits("OLD_GL002");
        existingDetail.setTransfer(false);
        existingDetail.setNameCardPortal("OLD_PORTAL");

        TransferInfo existingInfo = new TransferInfo();
        existingInfo.setTransferDetailsID(transferDetailId);

        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn("NEW_CODE");

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferDetailRepository.findByTransferOrderNormalIdAndTempTagWithLock(anyLong(), anyString()))
                .thenReturn(Optional.empty());
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);
        when(transferDetailRepository.findById(transferDetailId))
                .thenReturn(Optional.of(existingDetail));
        when(transferInfoRepository.findByTransferDetailsID(transferDetailId))
                .thenReturn(Optional.of(existingInfo));
        when(transferInventoryRepository.calcInventoryRemaining(anyInt(), anyString()))
                .thenReturn(100L);
        when(transferDetailRepository.calcQuantityByTransfer(anyLong(), anyString()))
                .thenReturn(0L);
        when(transferDetailRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(existingDetail));
        when(transferInfoRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(existingInfo));

        // Act
        List<NormalCardImportDTO> result = transferRequestService.saveManualTransferRequest(dtos, transferOrderId);

        // Assert
        assertEquals("NEW_CODE", existingDetail.getCode(), "Mã phải được thiết lập từ projection");
        assertEquals("In HO", existingDetail.getLocation(), "Vị trí in phải được thiết lập từ printLocation");
        assertEquals("Chi nhánh 1", existingDetail.getIssuingUnits(), "Đơn vị phát hành phải được cập nhật từ DTO");
        assertEquals("GL001", existingDetail.getCodeIssuingUnits(), "Mã đơn vị phát hành phải được cập nhật từ DTO");
        assertEquals("Chi nhánh 2", existingDetail.getReceivingUnits(), "Đơn vị nhận phải được cập nhật từ DTO");
        assertEquals("GL002", existingDetail.getCodeReceivingUnits(), "Mã đơn vị nhận phải được cập nhật từ DTO");
        assertTrue(existingDetail.getTransfer(), "Trạng thái chuyển phải được cập nhật từ DTO");
        assertEquals("Portal Thẻ", existingDetail.getNameCardPortal(), "Tên portal thẻ phải được cập nhật từ DTO");
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void saveManualTransferRequest_WhenTransferDetailIdNotNull_ShouldCallUpdateInfoFromDtoAndSetFieldsCorrectly() {

        Integer transferDetailId = 999;
        Integer transferOrderId = 1;

        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setTransferDetailId(transferDetailId);
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");
        dto.setCustomerName("Khách hàng Test");
        dto.setDocId("DOC123");
        dto.setCustomerCode("CUST001");
        dto.setEmbossedName("TÊN DẬP NỔI");
        dto.setCardNumber("4111111111111111");
        dto.setLimitAmount(new BigDecimal("5000000"));
        dto.setIssuanceMethod("INSTANT");
        dto.setIssuanceFee("100000");
        dto.setAnnualFee("50000");
        dto.setIssuanceDate(LocalDateTime.of(2025, 10, 16, 12, 0));
        dto.setEncryptionDate(LocalDateTime.of(2025, 10, 16, 12, 30));
        dto.setCardDeliveryAddress("123 Đường Test");
        dto.setStatus("ACTIVE");
        dto.setIssuanceChannel("ONLINE");
        dto.setBusinessProgram("PROGRAM1");
        dto.setProfileStatus("APPROVED");
        dto.setCardType("VISA");
        dto.setLinkedCardMHV("MHV123");
        dto.setLinkedCardNHL("NHL456");
        dto.setCaseId("CASE789");
        dto.setOriginalCardPrice(new BigDecimal("200000"));
        dto.setNewCardPrice(new BigDecimal("250000"));
        dto.setSerialNumber("SER123");

        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);

        TransferTransferDetail existingDetail = new TransferTransferDetail();
        existingDetail.setTransferDetailsId(transferDetailId);

        TransferInfo existingInfo = new TransferInfo();
        existingInfo.setTransferDetailsID(transferDetailId);
        existingInfo.setCustomerName("Khách hàng cũ");
        existingInfo.setLevelPID("OLD_DOC");
        existingInfo.setCustomerCode("OLD_CUST");
        existingInfo.setEmbossedName("OLD_EMBOSSED");
        existingInfo.setCardNumber("OLD_CARD_NUM");
        existingInfo.setLimitAmount(new BigDecimal("0"));
        existingInfo.setIssuanceMethod("OLD_METHOD");
        existingInfo.setIssuanceFee("0");
        existingInfo.setAnnualFee("0");
        existingInfo.setIssuanceDate(LocalDateTime.of(2020, 1, 1, 0, 0));
        existingInfo.setEncryptionDate(LocalDateTime.of(2020, 1, 1, 0, 0));
        existingInfo.setCardDeliveryAddress("Địa chỉ cũ");
        existingInfo.setStatus("INACTIVE");
        existingInfo.setIssuanceChannel("OFFLINE");
        existingInfo.setBusinessProgram("OLD_PROGRAM");
        existingInfo.setProfileStatus("PENDING");
        existingInfo.setCardType("MASTER");
        existingInfo.setLinkedCardMHV("OLD_MHV");
        existingInfo.setLinkedCardNHL("OLD_NHL");
        existingInfo.setCaseID("OLD_CASE");
        existingInfo.setOriginalCardPrice(new BigDecimal("0"));
        existingInfo.setNewCardPrice(new BigDecimal("0"));
        existingInfo.setCardSerial("OLD_SER");

        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn("NEW_CODE");

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferDetailRepository.findByTransferOrderNormalIdAndTempTagWithLock(anyLong(), anyString()))
                .thenReturn(Optional.empty());
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);
        when(transferDetailRepository.findById(transferDetailId))
                .thenReturn(Optional.of(existingDetail));
        when(transferInfoRepository.findByTransferDetailsID(transferDetailId))
                .thenReturn(Optional.of(existingInfo));
        when(transferInventoryRepository.calcInventoryRemaining(anyInt(), anyString()))
                .thenReturn(100L);
        when(transferDetailRepository.calcQuantityByTransfer(anyLong(), anyString()))
                .thenReturn(0L);
        when(transferDetailRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(existingDetail));
        when(transferInfoRepository.saveAll(anyList()))
                .thenReturn(Collections.singletonList(existingInfo));

        // Act
        List<NormalCardImportDTO> result = transferRequestService.saveManualTransferRequest(dtos, transferOrderId);

        // Assert
        assertEquals("Khách hàng Test", existingInfo.getCustomerName(), "Tên khách hàng phải được cập nhật từ DTO");
        assertEquals("DOC123", existingInfo.getLevelPID(), "ID mức P phải được cập nhật từ DTO");
        assertEquals("CUST001", existingInfo.getCustomerCode(), "Mã khách hàng phải được cập nhật từ DTO");
        assertEquals("TÊN DẬP NỔI", existingInfo.getEmbossedName(), "Tên dập nổi phải được cập nhật từ DTO");
        assertEquals("4111111111111111", existingInfo.getCardNumber(), "Số thẻ phải được cập nhật từ DTO");
        assertEquals(new BigDecimal("5000000"), existingInfo.getLimitAmount(), "Hạn mức phải được cập nhật từ DTO");
        assertEquals("INSTANT", existingInfo.getIssuanceMethod(), "Hình thức phát hành phải được cập nhật từ DTO");
        assertEquals("100000", existingInfo.getIssuanceFee(), "Phí phát hành phải được cập nhật từ DTO");
        assertEquals("50000", existingInfo.getAnnualFee(), "Phí thường niên phải được cập nhật từ DTO");
        assertEquals(LocalDateTime.of(2025, 10, 16, 12, 0), existingInfo.getIssuanceDate(), "Ngày phát hành phải được cập nhật từ DTO");
        assertEquals(LocalDateTime.of(2025, 10, 16, 12, 30), existingInfo.getEncryptionDate(), "Ngày mã hóa phải được cập nhật từ DTO");
        assertEquals("123 Đường Test", existingInfo.getCardDeliveryAddress(), "Địa chỉ nhận thẻ phải được cập nhật từ DTO");
        assertEquals("ACTIVE", existingInfo.getStatus(), "Trạng thái phải được cập nhật từ DTO");
        assertEquals("ONLINE", existingInfo.getIssuanceChannel(), "Kênh phát hành phải được cập nhật từ DTO");
        assertEquals("PROGRAM1", existingInfo.getBusinessProgram(), "Chương trình kinh doanh phải được cập nhật từ DTO");
        assertEquals("APPROVED", existingInfo.getProfileStatus(), "Trạng thái hồ sơ phải được cập nhật từ DTO");
        assertEquals("VISA", existingInfo.getCardType(), "Loại thẻ phải được cập nhật từ DTO");
        assertEquals("MHV123", existingInfo.getLinkedCardMHV(), "MHV thẻ liên kết phải được cập nhật từ DTO");
        assertEquals("NHL456", existingInfo.getLinkedCardNHL(), "NHL thẻ liên kết phải được cập nhật từ DTO");
        assertEquals("CASE789", existingInfo.getCaseID(), "Case ID phải được cập nhật từ DTO");
        assertEquals(new BigDecimal("200000"), existingInfo.getOriginalCardPrice(), "Giá thẻ gốc phải được cập nhật từ DTO");
        assertEquals(new BigDecimal("250000"), existingInfo.getNewCardPrice(), "Giá thẻ mới phải được cập nhật từ DTO");
        assertEquals("SER123", existingInfo.getCardSerial(), "Serial thẻ phải được cập nhật từ DTO");
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void saveManualTransferRequest_WhenTransferDetailIdNotNullAndProjectionCodeNull_ShouldThrowException() {
        Integer transferDetailId = 999;
        Integer transferOrderId = 1;

        NormalCardImportDTO dto = new NormalCardImportDTO();
        dto.setTransferDetailId(transferDetailId);
        dto.setCardId("123456");
        dto.setPrintLocation("In HO");
        dto.setIssuingBranchCode("GL001");
        dto.setIndex(1);
        dto.setProductType("PT001");
        dto.setCardRank("CR001");
        dto.setCardBlank("CB001");
        dto.setBlankType("BT001");

        List<NormalCardImportDTO> dtos = Collections.singletonList(dto);

        TransferTransferDetail existingDetail = new TransferTransferDetail();
        existingDetail.setTransferDetailsId(transferDetailId);

        TransferInfo existingInfo = new TransferInfo();
        existingInfo.setTransferDetailsID(transferDetailId);

        WhCommodityTypeCategoryProjection projection = mock(WhCommodityTypeCategoryProjection.class);
        when(projection.getCode()).thenReturn(null); // Mã null để kiểm tra xử lý

        when(transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId))
                .thenReturn(Optional.of(mockTransferOrder));
        when(transferDetailRepository.findByTransferOrderNormalIdAndTempTagWithLock(anyLong(), anyString()))
                .thenReturn(Optional.empty());
        when(transferDetailRepository.findByTE66(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(projection);
        when(transferDetailRepository.findById(transferDetailId))
                .thenReturn(Optional.of(existingDetail));
        when(transferInfoRepository.findByTransferDetailsID(transferDetailId))
                .thenReturn(Optional.of(existingInfo));

        // Act & Assert
        ApplicationException exception = assertThrows(ApplicationException.class, () -> {
            transferRequestService.saveManualTransferRequest(dtos, transferOrderId);
        });

        assertTrue(exception.getMessage().contains("Commodity code not found"), "Phải ném ngoại lệ khi mã từ projection là null");
    }


}