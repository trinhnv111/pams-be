package vn.com.mbbank.template.ms.transfer.controllers;

import com.smart.client.utils.BaseResponseFile;
import com.smart.client.utils.ResponseData;
import com.smart.transfer.controller.TransferController;
import com.smart.transfer.model.dto.*;
import com.smart.transfer.model.request.TransferDetailSearchRequest;
import com.smart.transfer.model.request.TransferSaveRequest;
import com.smart.transfer.model.response.GeneralInfoDetailResponse;
import com.smart.transfer.model.response.GeneralInfoResponse;
import com.smart.transfer.model.response.TransferDetailDTO;
import com.smart.transfer.service.ReceivingTransfersService;
import com.smart.transfer.service.TransferService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferControllerTest {

    @Mock
    private TransferService transferService;

    @Mock
    private ReceivingTransfersService receivingTransfersService;

    @InjectMocks
    private TransferController transferController;

    private TransferDetailDTO transferDetailDTO;
    private CommodityTypeDTO commodityTypeDTO;
    private AccessoryDTO accessoryDTO;
    private InventoryContractDTO inventoryContractDTO;
    private InvHistoryDTO invHistoryDTO;

    @BeforeEach
    void setUp() {
        transferDetailDTO = new TransferDetailDTO();
        transferDetailDTO.setId(1);

        commodityTypeDTO = new CommodityTypeDTO();
        commodityTypeDTO.setId(1);

        // Tạo mock cho AccessoryDTO interface
        accessoryDTO = new AccessoryDTO() {
            @Override
            public Long getCommodityTypeCategoryId() {
                return 1L;
            }

            @Override
            public String getName() {
                return "Test Accessory";
            }

            @Override
            public String getCode() {
                return "ACC001";
            }

            @Override
            public String getBreadCrumbCode() {
                return "BREAD001";
            }

            @Override
            public Integer getInventoryQuantity() {
                return 10;
            }

            @Override
            public String getInventoryIds() {
                return "1,2,3";
            }

            @Override
            public Integer getTransferDetailsId() {
                return 1;
            }
        };

        // Tạo mock cho InventoryContractDTO interface
        inventoryContractDTO = new InventoryContractDTO() {
            @Override
            public String getContractNo() {
                return "CONTRACT001";
            }

            @Override
            public BigDecimal getUnitPrice() {
                return new BigDecimal("1000000.50");
            }

            @Override
            public Integer getQuantity() {
                return 100;
            }

            @Override
            public LocalDateTime getReceiptDate() {
                return LocalDateTime.of(2024, 1, 1, 10, 0);
            }

            @Override
            public String getAssignmentCode() {
                return "ASSIGN001";
            }

            @Override
            public Integer getInventoryId() {
                return 1;
            }

            @Override
            public Integer getTransferQuantity() {
                return 50;
            }
        };

        invHistoryDTO = new InvHistoryDTO();
        invHistoryDTO.setHistoryId(1);
    }

    @Test
    void testGetAll() {
        // Given
        Integer id = 1;
        int page = 0;
        int size = 10;
        Pageable pageable = PageRequest.of(page, size);
        Page<TransferDetailDTO> mockPage = new PageImpl<>(Arrays.asList(transferDetailDTO), pageable, 1);

        when(transferService.getAllTransferDetails(id, pageable)).thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<TransferDetailDTO>>> response =
                transferController.getAll(id, page, size);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().getTotalElements());
        verify(transferService, times(1)).getAllTransferDetails(id, pageable);
    }

    @Test
    void testGetGeneralInfo() {
        // Given
        GeneralInfoResponse mockResponse = new GeneralInfoResponse();
        when(transferService.getGeneralInfo()).thenReturn(mockResponse);

        // When
        ResponseEntity<ResponseData<GeneralInfoResponse>> response =
                transferController.getGeneralInfo();

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(mockResponse, response.getBody().getData());
        verify(transferService, times(1)).getGeneralInfo();
    }

    @Test
    void testSaveInventoryTags() {
        // Given
        List<TransferDetailDTO> input = Arrays.asList(transferDetailDTO);

        // When
        ResponseEntity<ResponseData<Void>> response =
                transferController.saveInventoryTags(input);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        verify(transferService, times(1)).saveInventoryTags(true, input);
    }

    @Test
    void testUpdateInventoryTags() {
        // Given
        List<TransferDetailDTO> input = Arrays.asList(transferDetailDTO);

        // When
        ResponseEntity<ResponseData<Void>> response =
                transferController.updateInventoryTags(input);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        verify(transferService, times(1)).saveInventoryTags(false, input);
    }

    @Test
    void testGetDetailTransferOrder() {
        // Given
        Integer id = 1;
        GeneralInfoDetailResponse mockResponse = new GeneralInfoDetailResponse();
        when(transferService.getDetailTransferOrder(id)).thenReturn(mockResponse);

        // When
        ResponseEntity<ResponseData<GeneralInfoDetailResponse>> response =
                transferController.getDetailTransferOrder(id);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(mockResponse, response.getBody().getData());
        verify(transferService, times(1)).getDetailTransferOrder(id);
    }

    @Test
    void testDelete() {
        // Given
        Integer id = 1;

        // When
        ResponseEntity<ResponseData<Void>> response = transferController.delete(id);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        verify(transferService, times(1)).deleteTransfer(id);
    }

    @Test
    void testFindAllCommodityType() {
        // Given
        List<CommodityTypeDTO> mockList = Arrays.asList(commodityTypeDTO);
        when(transferService.findAllCommodityType()).thenReturn(mockList);

        // When
        ResponseEntity<ResponseData<List<CommodityTypeDTO>>> response =
                transferController.findAllCommodityType();

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        verify(transferService, times(1)).findAllCommodityType();
    }

    @Test
    void testCommodityTypeSearch() {
        // Given
        String breadCrumbCode = "TEST_CODE";
        List<CommodityTypeDTO> mockList = Arrays.asList(commodityTypeDTO);
        when(transferService.commodityTypeSearch(breadCrumbCode)).thenReturn(mockList);

        // When
        ResponseEntity<ResponseData<List<CommodityTypeDTO>>> response =
                transferController.commodityTypeSearch(breadCrumbCode);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        verify(transferService, times(1)).commodityTypeSearch(breadCrumbCode);
    }

    @Test
    void testSaveTransfersDetail() {
        // Given
        Integer id = 1;
        List<CommodityTypeDTO> input = Arrays.asList(commodityTypeDTO);

        // When
        ResponseEntity<ResponseData<Void>> response =
                transferController.saveTransfersDetail(id, input);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        verify(transferService, times(1)).saveTransferDetail(false, id, input);
    }

    @Test
    void testGetDetail() {
        // Given
        Integer id = 1;
        TransferOrderGeneralInformationDTO mockDTO = new TransferOrderGeneralInformationDTO() {
            @Override
            public Integer getStatus() {
                return null;
            }

            @Override
            public String getTransferType() {
                return null;
            }

            @Override
            public String getTransferBaseCommon() {
                return null;
            }

            @Override
            public String getTransferBase() {
                return null;
            }

            @Override
            public String getTransferCode() {
                return null;
            }

            @Override
            public String getTransferReason() {
                return null;
            }

            @Override
            public LocalDateTime getCreatedDTG() {
                return null;
            }

            @Override
            public String getOrganizationName() {
                return null;
            }

            @Override
            public String getFromWarehouseName() {
                return null;
            }

            @Override
            public String getToWarehouseName() {
                return null;
            }

            @Override
            public String getTransferCardType() {
                return null;
            }

            @Override
            public String getTransferCardTypeName() {
                return null;
            }

            @Override
            public String getToOrganization() {
                return null;
            }

            @Override
            public String getFromOrganization() {
                return null;
            }

            @Override
            public String getCreatedFullName() {
                return null;
            }

            @Override
            public LocalDateTime getTransferOrderDTG() {
                return null;
            }

            @Override
            public String getRequestForIssuanceUser() {
                return null;
            }

            @Override
            public String getControlledByUser() {
                return null;
            }

            @Override
            public String getDeptManagerOperationsSupportUser() {
                return null;
            }

            @Override
            public String getIssuingPartyUser() {
                return null;
            }

            @Override
            public String getReceivingPartyUser() {
                return null;
            }

            @Override
            public String getPlatformMerchantManagerUser() {
                return null;
            }

            @Override
            public String getExecutiveBoardDigitalOpsCardCenterUser() {
                return null;
            }

            @Override
            public Integer getImportFileStatus() {
                return null;
            }

            @Override
            public String getLogError() {
                return null;
            }
        };
        when(transferService.getGeneralInformationById(id)).thenReturn(mockDTO);

        // When
        ResponseEntity<ResponseData<TransferOrderGeneralInformationDTO>> response =
                transferController.getDetail(id);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(mockDTO, response.getBody().getData());
        verify(transferService, times(1)).getGeneralInformationById(id);
    }

    @Test
    void testSearch() {
        // Given
        TransferDetailSearchRequest request = new TransferDetailSearchRequest();
        Page<TransferDetailGeneralInformationDTO> mockPage = new PageImpl<>(Collections.emptyList());
        when(transferService.search(request)).thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<TransferDetailGeneralInformationDTO>>> response =
                transferController.search(request);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        verify(transferService, times(1)).search(request);
    }

    @Test
    void testDeleteTransferOrder() {
        // Given
        Integer id = 1;

        // When
        ResponseEntity<ResponseData<Void>> response = transferController.deleteTransferOrder(id);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        verify(transferService, times(1)).deleteTransferOrder(id);
    }

    @Test
    void testCancelTransferOrder() {
        // Given
        Integer id = 1;

        // When
        ResponseEntity<ResponseData<Void>> response = transferController.cancelTransferOrder(id);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        verify(transferService, times(1)).cancelTransferOrder(id);
    }

    @Test
    void testSendTCKTTransfer() {
        // Given
        Integer id = 1;

        // When
        ResponseEntity<ResponseData<Void>> response = transferController.sendTCKTTransfer(id);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        verify(transferService, times(1)).sendTCKTTransfer(id);
    }

    @Test
    void testSendTCKTTransferDC() {
        // Given
        Integer id = 1;

        // When
        ResponseEntity<ResponseData<Void>> response = transferController.sendTCKTTransferDC(id);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        verify(transferService, times(1)).sendTCKTTransferDC(id);
    }

    @Test
    void testCancelTransferOrderDc() {
        // Given
        Integer id = 1;

        // When
        ResponseEntity<ResponseData<Void>> response = transferController.cancelTransferOrderDc(id);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        verify(transferService, times(1)).cancelTransferOrderDc(id);
    }

    @Test
    void testGetCommodityAccessories() {
        // Given
        Integer id = 1;
        List<AccessoryDTO> mockList = Arrays.asList(accessoryDTO);
        when(transferService.getCommodityAccessories(id)).thenReturn(mockList);

        // When
        ResponseEntity<ResponseData<List<AccessoryDTO>>> response =
                transferController.getCommodityAccessories(id);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        verify(transferService, times(1)).getCommodityAccessories(id);
    }

    @Test
    void testGetInventoryContracts() {
        // Given
        Integer transferDetailId = 1;
        List<InventoryContractDTO> mockList = Arrays.asList(inventoryContractDTO);
        when(transferService.getInventoryContracts(transferDetailId)).thenReturn(mockList);

        // When
        ResponseEntity<ResponseData<List<InventoryContractDTO>>> response =
                transferController.getInventoryContracts(transferDetailId);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        verify(transferService, times(1)).getInventoryContracts(transferDetailId);
    }

    @Test
    void testSaveTransfer() {
        // Given
        TransferSaveRequest request = new TransferSaveRequest();

        // When
        ResponseEntity<ResponseData<Void>> response = transferController.saveTransfer(request);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        verify(receivingTransfersService, times(1)).saveReceivingTransfers(request);
    }

    @Test
    void testSaveTransferInventoryContract() {
        // Given
        Integer transferOrderId = 1;

        // When
        ResponseEntity<ResponseData<Void>> response =
                transferController.saveTransferInventoryContract(transferOrderId);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        verify(receivingTransfersService, times(1)).saveTransferInventoryContract(transferOrderId);
    }

    @Test
    void testGetListHistory() {
        // Given
        Long id = 1L;
        int page = 0;
        int size = 10;
        Pageable pageable = PageRequest.of(page, size);
        Page<InvHistoryDTO> mockPage = new PageImpl<>(Arrays.asList(invHistoryDTO), pageable, 1);

        when(transferService.getListHistory(id, pageable)).thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<InvHistoryDTO>>> response =
                transferController.getListHistory(id, page, size);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().getTotalElements());
        verify(transferService, times(1)).getListHistory(id, pageable);
    }

    @Test
    void testGetListHistoryForDc() {
        // Given
        Long id = 1L;
        int page = 0;
        int size = 10;
        Pageable pageable = PageRequest.of(page, size);
        Page<InvHistoryDTO> mockPage = new PageImpl<>(Arrays.asList(invHistoryDTO), pageable, 1);

        when(transferService.getListHistoryForDc(id, pageable)).thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<InvHistoryDTO>>> response =
                transferController.getListHistoryForDc(id, page, size);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().getTotalElements());
        verify(transferService, times(1)).getListHistoryForDc(id, pageable);
    }

    @Test
    void testExportExcel_WithNullSearchText() {
        // Given
        Integer id = 1;
        Boolean status = false;
        byte[] excelContent = new byte[]{1, 2, 3};

        when(transferService.exportExcel(id, null, status)).thenReturn(excelContent);

        // When
        ResponseEntity<Object> response = transferController.exportExcel(id, null, status);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        verify(transferService, times(1)).exportExcel(id, null, status);
    }

    @Test
    void testGetAll_WithDifferentPageSize() {
        // Given
        Integer id = 1;
        int page = 1;
        int size = 5;
        Pageable pageable = PageRequest.of(page, size);
        Page<TransferDetailDTO> mockPage = new PageImpl<>(Collections.emptyList(), pageable, 0);

        when(transferService.getAllTransferDetails(id, pageable)).thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<TransferDetailDTO>>> response =
                transferController.getAll(id, page, size);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        verify(transferService, times(1)).getAllTransferDetails(id, pageable);
    }

    @Test
    void testCommodityTypeSearch_WithEmptyResult() {
        // Given
        String breadCrumbCode = "INVALID_CODE";
        when(transferService.commodityTypeSearch(breadCrumbCode)).thenReturn(Collections.emptyList());

        // When
        ResponseEntity<ResponseData<List<CommodityTypeDTO>>> response =
                transferController.commodityTypeSearch(breadCrumbCode);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getData().isEmpty());
        verify(transferService, times(1)).commodityTypeSearch(breadCrumbCode);
    }

    @Test
    void testBaseResponseFile_EqualsAndHashCode() {
        // Given
        byte[] bytes1 = new byte[]{1, 2, 3};
        byte[] bytes2 = new byte[]{1, 2, 3};
        BaseResponseFile file1 = new BaseResponseFile(bytes1, "test.xlsx", "application/test");
        BaseResponseFile file2 = new BaseResponseFile(bytes2, "test.xlsx", "application/test");

        // When & Then
        assertEquals(file1, file2);
        assertEquals(file1.hashCode(), file2.hashCode());
    }

    @Test
    void testAccessoryDTO_Methods() {
        // Given - Using the mock created in setUp

        // When
        Long commodityTypeCategoryId = accessoryDTO.getCommodityTypeCategoryId();
        String name = accessoryDTO.getName();
        String code = accessoryDTO.getCode();
        String breadCrumbCode = accessoryDTO.getBreadCrumbCode();
        Integer inventoryQuantity = accessoryDTO.getInventoryQuantity();
        String inventoryIds = accessoryDTO.getInventoryIds();
        Integer transferDetailsId = accessoryDTO.getTransferDetailsId();

        // Then
        assertEquals(1L, commodityTypeCategoryId);
        assertEquals("Test Accessory", name);
        assertEquals("ACC001", code);
        assertEquals("BREAD001", breadCrumbCode);
        assertEquals(10, inventoryQuantity);
        assertEquals("1,2,3", inventoryIds);
        assertEquals(1, transferDetailsId);
    }

    @Test
    void testInventoryContractDTO_Methods() {
        // Given - Using the mock created in setUp

        // When
        String contractNo = inventoryContractDTO.getContractNo();
        BigDecimal unitPrice = inventoryContractDTO.getUnitPrice();
        Integer quantity = inventoryContractDTO.getQuantity();
        LocalDateTime receiptDate = inventoryContractDTO.getReceiptDate();
        String assignmentCode = inventoryContractDTO.getAssignmentCode();
        Integer inventoryId = inventoryContractDTO.getInventoryId();
        Integer transferQuantity = inventoryContractDTO.getTransferQuantity();

        // Then
        assertEquals("CONTRACT001", contractNo);
        assertEquals(new BigDecimal("1000000.50"), unitPrice);
        assertEquals(100, quantity);
        assertEquals(LocalDateTime.of(2024, 1, 1, 10, 0), receiptDate);
        assertEquals("ASSIGN001", assignmentCode);
        assertEquals(1, inventoryId);
        assertEquals(50, transferQuantity);
    }
}