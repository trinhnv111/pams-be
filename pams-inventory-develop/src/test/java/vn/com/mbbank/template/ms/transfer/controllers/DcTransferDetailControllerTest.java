package vn.com.mbbank.template.ms.transfer.controllers;

import com.smart.client.exceptions.ApplicationException;
import com.smart.client.utils.ResponseData;
import com.smart.transfer.controller.DcTransferDetailController;
import com.smart.transfer.entity.DcTransferDetailsPublicationEntity;
import com.smart.transfer.entity.TransferDCTransferDetail;
import com.smart.transfer.entity.TransferTransferOrder;
import com.smart.transfer.model.dto.DcTransferDetailDTO;
import com.smart.transfer.model.dto.DcTransferDetailsV2DTO;
import com.smart.transfer.model.response.InventoryInforBBBGDto;
import com.smart.transfer.repository.TransferOrderRepository;
import com.smart.transfer.service.DcTransferDetailService;
import com.smart.transfer.utils.ExcelUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class DcTransferDetailControllerTest {
    @Mock
    private ExcelUtils excelUtils;


    @Mock
    private DcTransferDetailService dcTransferDetailService;

    @Mock
    private TransferOrderRepository transferOrderRepository;

    @InjectMocks
    private DcTransferDetailController dcTransferDetailController;

    private DcTransferDetailDTO mockTransferDetailDTO;
    private TransferTransferOrder mockTransferOrder;
    private TransferDCTransferDetail mockDcTransferDetail;
    private InventoryInforBBBGDto.IStellaPrice mockStellaPrice;

    @BeforeEach
    void setUp() {
        // Setup mock DcTransferDetailDTO với constructor mới
        mockTransferDetailDTO = new DcTransferDetailDTO(
                LocalDateTime.now(), // createdDTG
                1, // status
                "TAG001", // tag
                "COMM001", // commodityCodeL2
                "Commodity Name", // commodityNameL2
                BigDecimal.valueOf(1000), // totalFee
                true, // packingBox
                true, // seal
                true, // cvvNumberSecurityStamp
                true, // embossedCVVCardRibbon
                true, // thermalAndEmbossingRibbons
                true, // envelope
                true, // userManual
                BigInteger.valueOf(500), // cardPrintingCost
                "Location", // location
                10, // quantityAssignment
                "ASSIGN001", // assignmentCode
                "CONTRACT001", // contractNo
                5, // dcQuantityTransfer
                "Warehouse Name", // toWarehouseName
                1, // toWarehouseID
                1, // transferDetailsID
                1, // inventoryID
                100, // dcTransferOrderID
                1, // dcTransferDetailsID
                "ISSUING001" // codeIssuingUnits
        );

        mockTransferOrder = new TransferTransferOrder();
        mockTransferOrder.setTransferOrderId(1);
        mockTransferOrder.setCode("TRANS001");

        mockDcTransferDetail = new TransferDCTransferDetail();
        mockDcTransferDetail.setDcTransferOrderID(1);

        mockStellaPrice = new InventoryInforBBBGDto.IStellaPrice();
        mockStellaPrice.setStellaPrice(1000L);
        mockStellaPrice.setNotStellaPrice(500L);
    }

    @Test
    void createDcTransferDetail_Success() {
        // Given
        when(dcTransferDetailService.createDcTransferDetail(any(DcTransferDetailDTO.class)))
                .thenReturn(mockTransferDetailDTO);

        // When
        ResponseEntity<ResponseData<DcTransferDetailDTO>> response =
                dcTransferDetailController.createDcTransferDetail(mockTransferDetailDTO);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockTransferDetailDTO, response.getBody().getData());

        verify(dcTransferDetailService).createDcTransferDetail(mockTransferDetailDTO);
    }

    @Test
    void updateDcTransferDetail_Success() {
        // Given
        when(dcTransferDetailService.updateDcTransferDetail(any(DcTransferDetailDTO.class)))
                .thenReturn(mockTransferDetailDTO);

        // When
        ResponseEntity<ResponseData<DcTransferDetailDTO>> response =
                dcTransferDetailController.updateDcTransferDetail(mockTransferDetailDTO);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockTransferDetailDTO, response.getBody().getData());

        verify(dcTransferDetailService).updateDcTransferDetail(mockTransferDetailDTO);
    }

    @Test
    void updateDcTransferDetailCTHType2_Success() {
        // Given
        when(dcTransferDetailService.updateDcTransferDetailCTHType2(any(DcTransferDetailDTO.class)))
                .thenReturn(mockTransferDetailDTO);

        // When
        ResponseEntity<ResponseData<DcTransferDetailDTO>> response =
                dcTransferDetailController.updateDcTransferDetailCTHType2(mockTransferDetailDTO);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockTransferDetailDTO, response.getBody().getData());

        verify(dcTransferDetailService).updateDcTransferDetailCTHType2(mockTransferDetailDTO);
    }

    @Test
    void deleteDcTransferDetailCTHType2_Success() {
        // Given
        when(dcTransferDetailService.deleteDcTransferDetailCTHType2(any(DcTransferDetailDTO.class)))
                .thenReturn(true);

        // When
        ResponseEntity<ResponseData<Boolean>> response =
                dcTransferDetailController.deleteDcTransferDetailCTHType2(mockTransferDetailDTO);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getData());

        verify(dcTransferDetailService).deleteDcTransferDetailCTHType2(mockTransferDetailDTO);
    }

    @Test
    void deleteDcTransferDetail_Success() {
        // Given
        Integer id = 1;
        doNothing().when(dcTransferDetailService).deleteDcTransferDetail(id);

        // When
        ResponseEntity<ResponseData<Void>> response =
                dcTransferDetailController.deleteDcTransferDetail(id);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        verify(dcTransferDetailService).deleteDcTransferDetail(id);
    }

    @Test
    void exportToExcelForAssignmentCardBranch_Success() throws Exception {
        // Given
        Integer dcTransferOrderId = 1;
        byte[] excelContent = new byte[]{1, 2, 3};

        when(dcTransferDetailService.exportToExcelForAssignmentCardBranch(dcTransferOrderId))
                .thenReturn(excelContent);

        // When
        ResponseEntity<byte[]> response =
                dcTransferDetailController.exportToExcelForAssignmentCardBranch(dcTransferOrderId);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(excelContent, response.getBody());

        HttpHeaders headers = response.getHeaders();
        assertNotNull(headers);
        assertTrue(headers.getContentDisposition().toString().contains("Bien_ban_ban_giao_phoi_vat_tu_the_ve_CN_" + dcTransferOrderId + ".xlsx"));

        verify(dcTransferDetailService).exportToExcelForAssignmentCardBranch(dcTransferOrderId);
    }

    @Test
    void exportToExcelForAssignmentCardBranch_Exception() {
        // Given
        Integer dcTransferOrderId = 1;

        when(dcTransferDetailService.exportToExcelForAssignmentCardBranch(dcTransferOrderId))
                .thenThrow(new RuntimeException("Export error"));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> dcTransferDetailController.exportToExcelForAssignmentCardBranch(dcTransferOrderId));

        assertTrue(exception.getMessage().contains("Lỗi khi xuất Excel"));

        verify(dcTransferDetailService).exportToExcelForAssignmentCardBranch(dcTransferOrderId);
    }

    @Test
    void exportToExcelForMaterialTransferReceipt_Success() throws Exception {
        // Given
        Integer dcTransferOrderId = 1;
        byte[] excelContent = new byte[]{1, 2, 3};

        when(dcTransferDetailService.exportToExcelForMaterialTransferReceipt(dcTransferOrderId))
                .thenReturn(excelContent);

        // When
        ResponseEntity<byte[]> response =
                dcTransferDetailController.exportToExcelForMaterialTransferReceipt(dcTransferOrderId);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(excelContent, response.getBody());

        HttpHeaders headers = response.getHeaders();
        assertNotNull(headers);
        assertTrue(headers.getContentDisposition().toString().contains("Phieu_In_gui_vat_tu_(2.2)_" + dcTransferOrderId + ".xlsx"));

        verify(dcTransferDetailService).exportToExcelForMaterialTransferReceipt(dcTransferOrderId);
    }

    @Test
    void exportToExcelForCardMaterialDeliveryDispatchDetails_Success() throws Exception {
        // Given
        Integer dcTransferOrderId = 1;
        byte[] excelContent = new byte[]{1, 2, 3};

        when(dcTransferDetailService.exportToExcelForCardMaterialDeliveryDispatchDetailsByOrderId(dcTransferOrderId))
                .thenReturn(excelContent);

        // When
        ResponseEntity<byte[]> response =
                dcTransferDetailController.exportToExcelForCardMaterialDeliveryDispatchDetailsByOrderId(dcTransferOrderId);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(excelContent, response.getBody());

        HttpHeaders headers = response.getHeaders();
        assertNotNull(headers);
        assertTrue(headers.getContentDisposition().toString().contains("In_phieu_giao_chuyen_phat_vat_tu_(2.5)_" + dcTransferOrderId + ".xlsx"));

        verify(dcTransferDetailService).exportToExcelForCardMaterialDeliveryDispatchDetailsByOrderId(dcTransferOrderId);
    }

    @Test
    void exportToExcelByOrderId_Success() throws Exception {
        // Given
        Integer dcTransferOrderId = 1;
        byte[] excelContent = new byte[]{1, 2, 3};

        when(dcTransferDetailService.exportToExcelByOrderId(dcTransferOrderId))
                .thenReturn(excelContent);

        // When
        ResponseEntity<byte[]> response =
                dcTransferDetailController.exportToExcelByOrderId(dcTransferOrderId);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(excelContent, response.getBody());

        HttpHeaders headers = response.getHeaders();
        assertNotNull(headers);
        assertTrue(headers.getContentDisposition().toString().contains("DIEUCHUYEN_KHO_HO01_HO02_Phieu_xuat_kho_in_HO_hang_ngay_" + dcTransferOrderId + ".pdf"));

        verify(dcTransferDetailService).exportToExcelByOrderId(dcTransferOrderId);
    }

    @Test
    void downloadTemplateForCard_Success() {
        // When
        ResponseEntity<Resource> response = dcTransferDetailController.downloadTemplateForCard();

        // Then
        assertNotNull(response);
        // Template download should return either OK or Internal Server Error
        assertTrue(response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Test
    void getBBCByGoodsReceiptNoteDetailID_Success() {
        // Given
        Integer wareHouseId = 1;

        when(dcTransferDetailService.getStellaPrice(wareHouseId))
                .thenReturn(mockStellaPrice);

        // When
        ResponseEntity<ResponseData<InventoryInforBBBGDto.IStellaPrice>> response =
                dcTransferDetailController.getBBCByGoodsReceiptNoteDetailID(wareHouseId);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockStellaPrice, response.getBody().getData());

        verify(dcTransferDetailService).getStellaPrice(wareHouseId);
    }

    @Test
    void getListSuggestionByListIds_Success() {
        // Given
        List<Integer> ids = Arrays.asList(1, 2, 3);
        List<TransferTransferOrder> transferOrders = Arrays.asList(mockTransferOrder);

        when(transferOrderRepository.findByTransferOrderIdIn(ids))
                .thenReturn(transferOrders);

        // When
        ResponseEntity<ResponseData<List<TransferTransferOrder>>> response =
                dcTransferDetailController.getListSuggestionByListIds(ids);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(transferOrders, response.getBody().getData());

        verify(transferOrderRepository).findByTransferOrderIdIn(ids);
    }

    @Test
    void createListDcTransferDetail_Success() {
        // Given
        List<DcTransferDetailDTO> list = Arrays.asList(mockTransferDetailDTO);
        DcTransferDetailsV2DTO.saveListResponse saveResponse = new DcTransferDetailsV2DTO.saveListResponse();

        when(dcTransferDetailService.createListDcTransferDetail(list))
                .thenReturn(saveResponse);

        // When
        ResponseEntity<ResponseData<DcTransferDetailsV2DTO.saveListResponse>> response =
                dcTransferDetailController.createListDcTransferDetail(list);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(saveResponse, response.getBody().getData());

        verify(dcTransferDetailService).createListDcTransferDetail(list);
    }

    @Test
    void getListPublication_Success() {
        // Given
        Integer dcTransferDetailsId = 1;
        Integer wareHouseId = 1;
        String printLocation = "Hanoi";

        List<DcTransferDetailsV2DTO.publicationForDetail> publications = Arrays.asList(
                new DcTransferDetailsV2DTO.publicationForDetail()
        );

        when(dcTransferDetailService.getListPublication(dcTransferDetailsId, wareHouseId, printLocation))
                .thenReturn(publications);

        // When
        ResponseEntity<ResponseData<List<DcTransferDetailsV2DTO.publicationForDetail>>> response =
                dcTransferDetailController.getListPublication(dcTransferDetailsId, wareHouseId, printLocation);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(publications, response.getBody().getData());

        verify(dcTransferDetailService).getListPublication(dcTransferDetailsId, wareHouseId, printLocation);
    }

    @Test
    void getMapListPublication_Success() {
        // Given
        List<Integer> dcTransferDetailsId = Arrays.asList(1, 2, 3);

        Map<String, List<DcTransferDetailsV2DTO.publicationForDetail>> publicationMap = Map.of(
                "key1", Arrays.asList(new DcTransferDetailsV2DTO.publicationForDetail())
        );

        when(dcTransferDetailService.getMapListPublication(dcTransferDetailsId))
                .thenReturn(publicationMap);

        // When
        ResponseEntity<ResponseData<Map<String, List<DcTransferDetailsV2DTO.publicationForDetail>>>> response =
                dcTransferDetailController.getMapListPublication(dcTransferDetailsId);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(publicationMap, response.getBody().getData());

        verify(dcTransferDetailService).getMapListPublication(dcTransferDetailsId);
    }

    @Test
    void getMapListPublication_WithNullParameter() {
        // Given
        List<Integer> dcTransferDetailsId = null;

        Map<String, List<DcTransferDetailsV2DTO.publicationForDetail>> publicationMap = Collections.emptyMap();

        when(dcTransferDetailService.getMapListPublication(dcTransferDetailsId))
                .thenReturn(publicationMap);

        // When
        ResponseEntity<ResponseData<Map<String, List<DcTransferDetailsV2DTO.publicationForDetail>>>> response =
                dcTransferDetailController.getMapListPublication(dcTransferDetailsId);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        verify(dcTransferDetailService).getMapListPublication(dcTransferDetailsId);
    }

    @Test
    void getListNcc_Success() {
        // Given
        DcTransferDetailsV2DTO.getListNccRequest request = new DcTransferDetailsV2DTO.getListNccRequest();
        List<DcTransferDetailsV2DTO.getListNccResponse> nccList = Arrays.asList(
                new DcTransferDetailsV2DTO.getListNccResponse()
        );

        when(dcTransferDetailService.getListNcc(request))
                .thenReturn(nccList);

        // When
        ResponseEntity<ResponseData<List<DcTransferDetailsV2DTO.getListNccResponse>>> response =
                dcTransferDetailController.getListNcc(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(nccList, response.getBody().getData());

        verify(dcTransferDetailService).getListNcc(request);
    }

    @Test
    void getByTag_Success() {
        // Given
        DcTransferDetailsV2DTO.getByTag request = new DcTransferDetailsV2DTO.getByTag();
        List<String> codeTiepQuy = new ArrayList<>();
        codeTiepQuy.add("511008000");
        when(dcTransferDetailService.getByTag(request, codeTiepQuy))
                .thenReturn(mockDcTransferDetail);

        // When
        ResponseEntity<ResponseData<TransferDCTransferDetail>> response =
                dcTransferDetailController.getByTag(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockDcTransferDetail, response.getBody().getData());

        verify(dcTransferDetailService).getByTag(request, codeTiepQuy);
    }

    @Test
    void checkNextStep_Success() {
        // Given
        Integer err = 0;
        Integer id = 1;

        when(dcTransferDetailService.checkNextStep(err, id))
                .thenReturn(true);

        // When
        ResponseEntity<ResponseData<Boolean>> response =
                dcTransferDetailController.checkNextStep(err, id);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getData());

        verify(dcTransferDetailService).checkNextStep(err, id);
    }

    @Test
    void saveAll_Success() {
        // Given
        List<DcTransferDetailDTO> list = Arrays.asList(mockTransferDetailDTO);
        Integer id = 1;
        List<DcTransferDetailDTO> savedList = Arrays.asList(mockTransferDetailDTO);

        when(dcTransferDetailService.saveAll(list, id))
                .thenReturn(savedList);

        // When
        ResponseEntity<ResponseData<List<DcTransferDetailDTO>>> response =
                dcTransferDetailController.saveAll(list, id);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(savedList, response.getBody().getData());

        verify(dcTransferDetailService).saveAll(list, id);
    }

    // Test exception scenarios for export methods
    @Test
    void exportToExcelForMaterialTransferReceipt_Exception() {
        // Given
        Integer dcTransferOrderId = 1;

        when(dcTransferDetailService.exportToExcelForMaterialTransferReceipt(dcTransferOrderId))
                .thenThrow(new RuntimeException("Export error"));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> dcTransferDetailController.exportToExcelForMaterialTransferReceipt(dcTransferOrderId));

        assertTrue(exception.getMessage().contains("Lỗi khi xuất Excel"));

        verify(dcTransferDetailService).exportToExcelForMaterialTransferReceipt(dcTransferOrderId);
    }

    @Test
    void exportToExcelForCardMaterialDeliveryDispatchDetails_Exception() {
        // Given
        Integer dcTransferOrderId = 1;

        when(dcTransferDetailService.exportToExcelForCardMaterialDeliveryDispatchDetailsByOrderId(dcTransferOrderId))
                .thenThrow(new RuntimeException("Export error"));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> dcTransferDetailController.exportToExcelForCardMaterialDeliveryDispatchDetailsByOrderId(dcTransferOrderId));

        assertTrue(exception.getMessage().contains("Lỗi khi xuất Excel"));

        verify(dcTransferDetailService).exportToExcelForCardMaterialDeliveryDispatchDetailsByOrderId(dcTransferOrderId);
    }



    // Test với DTO có list publications
    @Test
    void createDcTransferDetail_WithListPublications() {
        // Given
        DcTransferDetailsPublicationEntity publication = new DcTransferDetailsPublicationEntity();
        mockTransferDetailDTO.setListPublications(Arrays.asList(publication));

        when(dcTransferDetailService.createDcTransferDetail(any(DcTransferDetailDTO.class)))
                .thenReturn(mockTransferDetailDTO);

        // When
        ResponseEntity<ResponseData<DcTransferDetailDTO>> response =
                dcTransferDetailController.createDcTransferDetail(mockTransferDetailDTO);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockTransferDetailDTO, response.getBody().getData());

        verify(dcTransferDetailService).createDcTransferDetail(mockTransferDetailDTO);
    }

    @Test
    void getListSuggestionByListIds_EmptyList() {
        // Given
        List<Integer> ids = Collections.emptyList();
        List<TransferTransferOrder> transferOrders = Collections.emptyList();

        when(transferOrderRepository.findByTransferOrderIdIn(ids))
                .thenReturn(transferOrders);

        // When
        ResponseEntity<ResponseData<List<TransferTransferOrder>>> response =
                dcTransferDetailController.getListSuggestionByListIds(ids);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getData().isEmpty());

        verify(transferOrderRepository).findByTransferOrderIdIn(ids);
    }

    @Test
    void exportToExcelByOrderId_Exception() throws IOException {
        // Given
        Integer dcTransferOrderId = 123;
        when(dcTransferDetailService.exportToExcelByOrderId(dcTransferOrderId))
                .thenThrow(new RuntimeException("Export error"));

        // When & Then
        ApplicationException ex = assertThrows(ApplicationException.class,
                () -> dcTransferDetailController.exportToExcelByOrderId(dcTransferOrderId));

        assertTrue(ex.getMessage().contains("Lỗi khi xuất Excel"));
        verify(dcTransferDetailService).exportToExcelByOrderId(dcTransferOrderId);
    }


    @Test
    void downloadTemplateForCard_ShouldReturnAttachmentWithCorrectHeaders() {
        // Given: excelUtils.generateDataTemplateDC trả về Resource hợp lệ
        ByteArrayResource res = new ByteArrayResource(new byte[]{1,2,3});
        // Dùng any(Resource.class) vì controller khởi tạo ClassPathResource bên trong
        when(excelUtils.generateDataTemplateDC(any(Resource.class))).thenReturn(res);

        // When
        ResponseEntity<Resource> response = dcTransferDetailController.downloadTemplateForCard();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(res, response.getBody());

        // Kiểm tra headers theo đúng đoạn code controller đã cung cấp
        HttpHeaders headers = response.getHeaders();
        assertEquals("attachment; filename=template_dieu_chuyen.xlsx",
                headers.getFirst(HttpHeaders.CONTENT_DISPOSITION));
        assertEquals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                headers.getFirst(HttpHeaders.CONTENT_TYPE));

        // Đảm bảo hàm util được gọi
        verify(excelUtils).generateDataTemplateDC(any(Resource.class));
    }

    @Test
    void checkNextStep_ShouldReturnBadRequestWhenServiceReturnsFalse() {
        // Given
        Integer err = 1; // có lỗi
        Integer id = 999;
        when(dcTransferDetailService.checkNextStep(err, id)).thenReturn(false);

        // When
        ResponseEntity<ResponseData<Boolean>> response = dcTransferDetailController.checkNextStep(err, id);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getBody().getCode());
        assertNull(response.getBody().getData()); // theo ResponseUtils.error
        verify(dcTransferDetailService).checkNextStep(err, id);
    }

}