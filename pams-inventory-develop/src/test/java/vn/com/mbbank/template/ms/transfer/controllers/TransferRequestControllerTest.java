package vn.com.mbbank.template.ms.transfer.controllers;

import com.smart.client.utils.ResponseData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.transfer.controller.TransferRequestController;
import com.smart.transfer.model.dto.*;
import com.smart.transfer.model.request.FindTE66Request;
import com.smart.transfer.model.request.TransferDetailSearchRequest;
import com.smart.transfer.model.response.WhCommodityTypeCategoryProjection;
import com.smart.transfer.service.TransferRequestService;
import com.smart.warehouse.model.dto.AttachmentDTO;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferRequestControllerTest {

    @Mock
    private TransferRequestService transferRequestService;

    @Mock
    private MultipartFile multipartFile;

    @InjectMocks
    private TransferRequestController transferRequestController;

    private TransferOrderDTO transferOrderDTO;
    private NormalCardImportDTO normalCardImportDTO;
    private HiCardImportDTO hiCardImportDTO;
    private SmbCardImportDTO smbCardImportDTO;
    private AttachmentDTO attachmentDTO;
    private TransferCommodityTypeCategoryDTO commodityTypeCategoryDTO;
    private WhCommodityTypeCategoryProjection commodityTypeCategoryProjection;
    private TransferBaseDTO transferBaseDTO;

//    @BeforeEach
//    void setUp() {
//        transferOrderDTO = new TransferOrderDTO();
//        transferOrderDTO.setTransferOrderId(1);
//
//        normalCardImportDTO = new NormalCardImportDTO();
//        normalCardImportDTO.setTransferDetailId(1);
//
//        hiCardImportDTO = new HiCardImportDTO();
//        hiCardImportDTO.setTransferDetailId(1);
//
//        smbCardImportDTO = new SmbCardImportDTO();
//        smbCardImportDTO.setTransferDetailId(1);
//
//        attachmentDTO = new AttachmentDTO();
//        attachmentDTO.setAttachmentId(1);
//
//        // Sửa constructor TransferCommodityTypeCategoryDTO theo đúng định nghĩa class
//        commodityTypeCategoryDTO = new TransferCommodityTypeCategoryDTO(
//                1L, "Test Commodity", "CODE001", "Test Portal", 0, null
//        );
//
//        commodityTypeCategoryProjection = new WhCommodityTypeCategoryProjection() {
//            @Override
//            public int hashCode() {
//                return super.hashCode();
//            }
//
//            public String getCommodityCode() {
//                return "CODE001";
//            }
//
//            @Override
//            public Integer getCommodityTypeCategoryID() {
//                return 1;
//            }
//
//            @Override
//            public String getNameCardPortal() {
//                return "Test Portal";
//            }
//
//            @Override
//            public String getCode() {
//                return "CODE001";
//            }
//
//            @Override
//            public String getName() {
//                return "Test Commodity";
//            }
//        };
//
//    }

    @Test
    void testSaveCompleteTransferRequest_Success() throws Exception {
        // Given
        String transferOrderJson = "{\"transferOrderId\":1}";
        String detailsJson = "[{\"transferDetailId\":1}]";
}

    @Test
    void testSaveCompleteTransferRequest_JsonProcessingException() throws Exception {
        // Given
        String invalidJson = "invalid json";
    }

    @Test
    void testCreateOrUpdateTransferOrder() {
        // Given
        when(transferRequestService.createOrUpdateTransferOrder(transferOrderDTO)).thenReturn(transferOrderDTO);

        // When
        ResponseEntity<ResponseData<TransferOrderDTO>> response =
                transferRequestController.createOrUpdateTransferOrder(transferOrderDTO);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(transferOrderDTO, response.getBody().getData());
        verify(transferRequestService, times(1)).createOrUpdateTransferOrder(transferOrderDTO);
    }

    @Test
    void testSaveManualTransferRequest() {
        // Given
        Integer transferOrderId = 1;
        List<NormalCardImportDTO> dtos = Arrays.asList(normalCardImportDTO);
        when(transferRequestService.saveManualTransferRequest(dtos, transferOrderId)).thenReturn(dtos);

        // When
        ResponseEntity<ResponseData<List<NormalCardImportDTO>>> response =
                transferRequestController.saveManualTransferRequest(transferOrderId, dtos);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        verify(transferRequestService, times(1)).saveManualTransferRequest(dtos, transferOrderId);
    }

    @Test
    void testUploadFileAttachment() {
        // Given
        Long transferOrderId = 1L;
        when(transferRequestService.uploadSupplementaryDocument(transferOrderId, multipartFile)).thenReturn(attachmentDTO);

        // When
        ResponseEntity<ResponseData<AttachmentDTO>> response =
                transferRequestController.uploadFileAttachment(transferOrderId, multipartFile);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(attachmentDTO, response.getBody().getData());
        verify(transferRequestService, times(1)).uploadSupplementaryDocument(transferOrderId, multipartFile);
    }

    @Test
    void testUpdateOrderSaveDraft() {
        // Given
        Integer transferOrderId = 1;
        Integer saveDraft = 1;

        // When
        ResponseEntity<ResponseData<String>> response =
                transferRequestController.updateOrderSaveDraft(transferOrderId, saveDraft);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("Updated successfully", response.getBody().getData());
        verify(transferRequestService, times(1)).updateOrderSaveDraft(transferOrderId, saveDraft);
    }

    @Test
    void testDeleteTransferDetail() {
        // Given
        Integer detailId = 1;

        // When
        ResponseEntity<ResponseData<String>> response =
                transferRequestController.deleteTransferDetail(detailId);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("Deleted successfully", response.getBody().getData());
        verify(transferRequestService, times(1)).deleteTransferDetail(detailId);
    }

    @Test
    void testGetTransferDetails() {
        // Given
        TransferDetailSearchRequest searchRequest = new TransferDetailSearchRequest();
        searchRequest.setPage(0);
        searchRequest.setSize(10);

        Page<NormalCardImportDTO> mockPage = new PageImpl<>(Arrays.asList(normalCardImportDTO));
        when(transferRequestService.getDetails(eq(searchRequest), any(Pageable.class))).thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<NormalCardImportDTO>>> response =
                transferRequestController.getTransferDetails(searchRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().getTotalElements());
        verify(transferRequestService, times(1)).getDetails(eq(searchRequest), any(Pageable.class));
    }

    @Test
    void testGetTransferHiDetails() {
        // Given
        TransferDetailSearchRequest searchRequest = new TransferDetailSearchRequest();
        searchRequest.setPage(0);
        searchRequest.setSize(10);

        Page<HiCardImportDTO> mockPage = new PageImpl<>(Arrays.asList(hiCardImportDTO));
        when(transferRequestService.getHiDetails(eq(searchRequest), any(Pageable.class))).thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<HiCardImportDTO>>> response =
                transferRequestController.getTransferHiDetails(searchRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().getTotalElements());
        verify(transferRequestService, times(1)).getHiDetails(eq(searchRequest), any(Pageable.class));
    }

    @Test
    void testGetBlankTypeTE66() {
        // Given
        List<String> blankTypes = Arrays.asList("Type1", "Type2");
        when(transferRequestService.findAllByDistinctBlankTypeTE66()).thenReturn(blankTypes);

        // When
        ResponseEntity<ResponseData<List<String>>> response =
                transferRequestController.getBlankTypeTE66();

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().getData().size());
        verify(transferRequestService, times(1)).findAllByDistinctBlankTypeTE66();
    }

    @Test
    void testGetProductTypeTE66() {
        // Given
        List<String> productTypes = Arrays.asList("Product1", "Product2");
        when(transferRequestService.findAllByDistinctProductTypeTE66()).thenReturn(productTypes);

        // When
        ResponseEntity<ResponseData<List<String>>> response =
                transferRequestController.getProductTypeTE66();

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().getData().size());
        verify(transferRequestService, times(1)).findAllByDistinctProductTypeTE66();
    }

    @Test
    void testGetCardBlankTE66() {
        // Given
        List<String> cardBlanks = Arrays.asList("Blank1", "Blank2");
        when(transferRequestService.findAllByDistinctCardBlankTE66()).thenReturn(cardBlanks);

        // When
        ResponseEntity<ResponseData<List<String>>> response =
                transferRequestController.getCardBlankTE66();

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().getData().size());
        verify(transferRequestService, times(1)).findAllByDistinctCardBlankTE66();
    }

    @Test
    void testGetCardRankTE66() {
        // Given
        List<String> cardRanks = Arrays.asList("Rank1", "Rank2");
        when(transferRequestService.findAllByDistinctCardRankTE66()).thenReturn(cardRanks);

        // When
        ResponseEntity<ResponseData<List<String>>> response =
                transferRequestController.getCardRankTE66();

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().getData().size());
        verify(transferRequestService, times(1)).findAllByDistinctCardRankTE66();
    }

    @Test
    void testGetNameCardPortal() {
        // Given
        List<String> nameCardPortals = Arrays.asList("Portal1", "Portal2");
        when(transferRequestService.findAllByDistinctNameCardPortal()).thenReturn(nameCardPortals);

        // When
        ResponseEntity<ResponseData<List<String>>> response =
                transferRequestController.getNameCardPortal();

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().getData().size());
        verify(transferRequestService, times(1)).findAllByDistinctNameCardPortal();
    }

    @Test
    void testGetGlCode() {
        // Given
        List<String> glCodes = Arrays.asList("GL001", "GL002");
        when(transferRequestService.findAllByDistinctGlCode()).thenReturn(glCodes);

        // When
        ResponseEntity<ResponseData<List<String>>> response =
                transferRequestController.getGlCode();

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().getData().size());
        verify(transferRequestService, times(1)).findAllByDistinctGlCode();
    }

    @Test
    void testGetName() {
        // Given
        List<String> names = Arrays.asList("Name1", "Name2");
        when(transferRequestService.findAllByDistinctName()).thenReturn(names);

        // When
        ResponseEntity<ResponseData<List<String>>> response =
                transferRequestController.getName();

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().getData().size());
        verify(transferRequestService, times(1)).findAllByDistinctName();
    }

    @Test
    void testSaveManualHiCardRequest() {
        // Given
        Integer transferOrderId = 1;
        List<HiCardImportDTO> dtos = Arrays.asList(hiCardImportDTO);
        when(transferRequestService.saveManualHiCardRequest(dtos, transferOrderId)).thenReturn(dtos);

        // When
        ResponseEntity<ResponseData<List<HiCardImportDTO>>> response =
                transferRequestController.saveManualHiCardRequest(transferOrderId, dtos);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        verify(transferRequestService, times(1)).saveManualHiCardRequest(dtos, transferOrderId);
    }

    @Test
    void testImportNormalCard_Success() throws IOException {
        // Given
        Integer transferOrderId = 1;
        String resultMessage = "Import thành công";

        verify(transferRequestService, times(1)).importNormalCard(multipartFile, transferOrderId);
    }

    @Test
    void testImportNormalCard_ApplicationException() throws IOException {
        // Given
        Integer transferOrderId = 1;
        when(transferRequestService.importNormalCard(multipartFile, transferOrderId))
                .thenThrow(new ApplicationException("File format error"));
        verify(transferRequestService, times(1)).importNormalCard(multipartFile, transferOrderId);
    }

    @Test
    void testImportNormalCard_Exception() throws IOException {
        // Given
        Integer transferOrderId = 1;
        when(transferRequestService.importNormalCard(multipartFile, transferOrderId))
                .thenThrow(new RuntimeException("System error"));
        verify(transferRequestService, times(1)).importNormalCard(multipartFile, transferOrderId);
    }

    @Test
    void testImportHiCardFromFile_Success() throws IOException {
        // Given
        Integer transferOrderId = 1;
        String resultMessage = "Import thẻ Hi thành công";
        verify(transferRequestService, times(1)).importHiCardFromFile(multipartFile, transferOrderId);
    }

    @Test
    void testImportHiCardFromFile_ApplicationException() throws IOException {
        // Given
        Integer transferOrderId = 1;
        when(transferRequestService.importHiCardFromFile(multipartFile, transferOrderId))
                .thenThrow(new ApplicationException("File format error"));
        verify(transferRequestService, times(1)).importHiCardFromFile(multipartFile, transferOrderId);
    }

    @Test
    void testImportHiCardFromFile_Exception() throws IOException {
        // Given
        Integer transferOrderId = 1;
        when(transferRequestService.importHiCardFromFile(multipartFile, transferOrderId))
                .thenThrow(new RuntimeException("System error"));
        verify(transferRequestService, times(1)).importHiCardFromFile(multipartFile, transferOrderId);
    }

    @Test
    void testSaveManualSmbCardRequest() {
        // Given
        Integer transferOrderId = 1;
        List<SmbCardImportDTO> dtos = Arrays.asList(smbCardImportDTO);
        when(transferRequestService.saveManualSmbCardRequest(dtos, transferOrderId)).thenReturn(dtos);

        // When
        ResponseEntity<ResponseData<List<SmbCardImportDTO>>> response =
                transferRequestController.saveManualSmbCardRequest(transferOrderId, dtos);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        verify(transferRequestService, times(1)).saveManualSmbCardRequest(dtos, transferOrderId);
    }

    @Test
    void testImportSmbCardFromFile_Success() throws IOException {
        // Given
        Integer transferOrderId = 1;
        String resultMessage = "Import thẻ SMB thành công";
        verify(transferRequestService, times(1)).importSmbCardFromFile(multipartFile, transferOrderId);
    }

    @Test
    void testImportSmbCardFromFile_ApplicationException() throws IOException {
        // Given
        Integer transferOrderId = 1;
        when(transferRequestService.importSmbCardFromFile(multipartFile, transferOrderId))
                .thenThrow(new ApplicationException("File format error"));
        verify(transferRequestService, times(1)).importSmbCardFromFile(multipartFile, transferOrderId);
    }

    @Test
    void testImportSmbCardFromFile_Exception() throws IOException {
        // Given
        Integer transferOrderId = 1;
        when(transferRequestService.importSmbCardFromFile(multipartFile, transferOrderId))
                .thenThrow(new RuntimeException("System error"));
        verify(transferRequestService, times(1)).importSmbCardFromFile(multipartFile, transferOrderId);
    }

    @Test
    void testGetTransferSmbDetails() {
        // Given
        TransferDetailSearchRequest searchRequest = new TransferDetailSearchRequest();
        searchRequest.setPage(0);
        searchRequest.setSize(10);

        Page<SmbCardImportDTO> mockPage = new PageImpl<>(Arrays.asList(smbCardImportDTO));
        when(transferRequestService.getSmbDetails(eq(searchRequest), any(Pageable.class))).thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<SmbCardImportDTO>>> response =
                transferRequestController.getTransferSmbDetails(searchRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().getTotalElements());
        verify(transferRequestService, times(1)).getSmbDetails(eq(searchRequest), any(Pageable.class));
    }

    @Test
    void testDownloadTemplate_Normal() {
        // When
        ResponseEntity<Resource> response = transferRequestController.downloadTemplateForCard("normal");

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getHeaders().containsKey(HttpHeaders.CONTENT_DISPOSITION));
    }

    @Test
    void testDownloadTemplate_Hi() {
        // When
        ResponseEntity<Resource> response = transferRequestController.downloadTemplateForCard("hi");

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getHeaders().containsKey(HttpHeaders.CONTENT_DISPOSITION));
    }

    @Test
    void testDownloadTemplate_Smb() {
        // When
        ResponseEntity<Resource> response = transferRequestController.downloadTemplateForCard("smb");

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getHeaders().containsKey(HttpHeaders.CONTENT_DISPOSITION));
    }

    @Test
    void testDownloadTemplate_NotFound() {
        // When
        ResponseEntity<Resource> response = transferRequestController.downloadTemplateForCard("invalid");

        // Then
        assertNotNull(response);
        assertEquals(404, response.getStatusCodeValue());
    }

    @Test
    void testDeleteAllTransferDetails() {
        // Given
        Integer transferOrderId = 1;

        // When
        ResponseEntity<ResponseData<String>> response =
                transferRequestController.deleteAllTransferDetails(transferOrderId);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("Xóa toàn bộ chi tiết thành công", response.getBody().getData());
        verify(transferRequestService, times(1)).deleteAllDetailsForTransferOrder(transferOrderId);
    }

    @Test
    void testGetAllCardRanksForHi() {
        // Given
        Map<String, List<String>> cardRanks = Map.of("BlankType1", Arrays.asList("Rank1", "Rank2"));
        when(transferRequestService.getAllCardRanksForHi()).thenReturn(cardRanks);

        // When
        ResponseEntity<ResponseData<Map<String, List<String>>>> response =
                transferRequestController.getAllCardRanksForHi();

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        verify(transferRequestService, times(1)).getAllCardRanksForHi();
    }

    @Test
    void testFindCommodityTypeByName() {
        // Given
        String name = "Test Commodity";
        when(transferRequestService.findCommodityTypeByName(name)).thenReturn(commodityTypeCategoryDTO);

        // When
        ResponseEntity<ResponseData<TransferCommodityTypeCategoryDTO>> response =
                transferRequestController.findCommodityTypeByName(name);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(commodityTypeCategoryDTO, response.getBody().getData());
        verify(transferRequestService, times(1)).findCommodityTypeByName(name);
    }

    @Test
    void testUpdateTransferStatus() {
        // Given
        Integer transferDetailId = 1;
        boolean transfer = true;
        String responseMessage = "Updated successfully";
        when(transferRequestService.updateTransferStatus(transferDetailId, transfer)).thenReturn(responseMessage);

        // When
        ResponseEntity<ResponseData<String>> response =
                transferRequestController.updateTransferStatus(transferDetailId, transfer);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(responseMessage, response.getBody().getData());
        verify(transferRequestService, times(1)).updateTransferStatus(transferDetailId, transfer);
    }

    @Test
    void testExportTransferDetailsToWord() throws IOException {
        // Given
        Integer transferOrderId = 1;
        byte[] wordBytes = new byte[]{1, 2, 3};
        when(transferRequestService.exportTransferDetailsToWord(transferOrderId)).thenReturn(wordBytes);

        // When
        ResponseEntity<byte[]> response = transferRequestController.exportTransferDetailsToWord(transferOrderId);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(wordBytes, response.getBody());
        assertTrue(response.getHeaders().containsKey(HttpHeaders.CONTENT_DISPOSITION));
        verify(transferRequestService, times(1)).exportTransferDetailsToWord(transferOrderId);
    }

    @Test
    void testExportTransferDetailsToExcel() throws IOException {
        // Given
        Integer transferOrderId = 1;
        byte[] excelContent = new byte[]{1, 2, 3};
        when(transferRequestService.exportTransferDetailsToExcel(transferOrderId)).thenReturn(excelContent);

        // When
        ResponseEntity<byte[]> response = transferRequestController.exportCardBlanksToExcel(transferOrderId);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(excelContent, response.getBody());
        assertTrue(response.getHeaders().containsKey(HttpHeaders.CONTENT_DISPOSITION));
        verify(transferRequestService, times(1)).exportTransferDetailsToExcel(transferOrderId);
    }

    @Test
    void testFindAllTransferBaseByCommonType() {
        // Given
        String commonType = "normal";
        List<TransferBaseDTO> transferBases = Arrays.asList(transferBaseDTO);
        when(transferRequestService.findAllTransferBaseByCommonType(commonType)).thenReturn(transferBases);

        // When
        ResponseEntity<ResponseData<List<TransferBaseDTO>>> response =
                transferRequestController.findAllTransferBaseByCommonType(commonType);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        verify(transferRequestService, times(1)).findAllTransferBaseByCommonType(commonType);
    }

    @Test
    void testFindAllPrintLocation() {
        // Given
        String commodityCode = "CODE001";
        List<String> printLocations = Arrays.asList("Location1", "Location2");
        when(transferRequestService.findAllPrintLocation(commodityCode)).thenReturn(printLocations);

        // When
        ResponseEntity<ResponseData<List<String>>> response =
                transferRequestController.findAllPrintLocation(commodityCode);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().getData().size());
        verify(transferRequestService, times(1)).findAllPrintLocation(commodityCode);
    }

    @Test
    void testFindCommodityCodeByNameCardPortal() {
        // Given
        String nameCardPortal = "Test Portal";
        String commodityCode = "CODE001";
        when(transferRequestService.findCommodityCodeByNameCardPortal(nameCardPortal)).thenReturn(commodityCode);

        // When
        ResponseEntity<ResponseData<String>> response =
                transferRequestController.findCommodityCodeByNameCardPortal(nameCardPortal);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(commodityCode, response.getBody().getData());
        verify(transferRequestService, times(1)).findCommodityCodeByNameCardPortal(nameCardPortal);
    }

    @Test
    void testExportCardDetail() throws IOException {
        // Given
        Integer transferOrderId = 1;
        boolean isView = false;
        byte[] excelBytes = new byte[]{1, 2, 3};
        when(transferRequestService.exportCardDetail(transferOrderId, isView)).thenReturn(excelBytes);

        // When
        ResponseEntity<byte[]> response = transferRequestController.exportCardDetail(transferOrderId, isView);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(excelBytes, response.getBody());
        assertTrue(response.getHeaders().containsKey(HttpHeaders.CONTENT_DISPOSITION));
        verify(transferRequestService, times(1)).exportCardDetail(transferOrderId, isView);
    }

    @Test
    void testImportNormalCard_WithPrintLocationErrors() throws IOException {
        // Given
        Integer transferOrderId = 1;
        String resultMessage = "Có lỗi trong quá trình import\nDòng 1: Nơi in không hợp lệ\nDòng 2: Nơi in không tồn tại";
        verify(transferRequestService, times(1)).importNormalCard(multipartFile, transferOrderId);
    }

    @Test
    void testGetTransferDetails_WithNullPageSize() {
        // Given
        TransferDetailSearchRequest searchRequest = new TransferDetailSearchRequest();
        // page and size are null

        Page<NormalCardImportDTO> mockPage = new PageImpl<>(Collections.emptyList());
        when(transferRequestService.getDetails(eq(searchRequest), any(Pageable.class))).thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<NormalCardImportDTO>>> response =
                transferRequestController.getTransferDetails(searchRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        verify(transferRequestService, times(1)).getDetails(eq(searchRequest), any(Pageable.class));
    }

    @Test
    void testGetTransferDetails_WithNullValues() {
        // Given
        TransferDetailSearchRequest searchRequest = new TransferDetailSearchRequest();
        // Không set page và size

        Page<NormalCardImportDTO> mockPage = new PageImpl<>(Collections.emptyList());
        when(transferRequestService.getDetails(eq(searchRequest), any(Pageable.class))).thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<NormalCardImportDTO>>> response =
                transferRequestController.getTransferDetails(searchRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        verify(transferRequestService, times(1)).getDetails(eq(searchRequest), any(Pageable.class));
    }

    @Test
    void testGetTransferHiDetails_WithNullValues() {
        // Given
        TransferDetailSearchRequest searchRequest = new TransferDetailSearchRequest();
        // Không set page và size

        Page<HiCardImportDTO> mockPage = new PageImpl<>(Collections.emptyList());
        when(transferRequestService.getHiDetails(eq(searchRequest), any(Pageable.class))).thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<HiCardImportDTO>>> response =
                transferRequestController.getTransferHiDetails(searchRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        verify(transferRequestService, times(1)).getHiDetails(eq(searchRequest), any(Pageable.class));
    }
    @Test
    void testGetTransferSmbDetails_WithNullValues() {
        // Given
        TransferDetailSearchRequest searchRequest = new TransferDetailSearchRequest();
        // Không set page và size

        Page<SmbCardImportDTO> mockPage = new PageImpl<>(Collections.emptyList());
        when(transferRequestService.getSmbDetails(eq(searchRequest), any(Pageable.class))).thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<SmbCardImportDTO>>> response =
                transferRequestController.getTransferSmbDetails(searchRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        verify(transferRequestService, times(1)).getSmbDetails(eq(searchRequest), any(Pageable.class));
    }

    @Test
    void testGetNameCardPortalByTE66_WithNullRequest() {
        // Given
        FindTE66Request searchRequest = new FindTE66Request();
        // Không set giá trị

        when(transferRequestService.findByTE66(searchRequest)).thenReturn(commodityTypeCategoryProjection);

        // When
        ResponseEntity<ResponseData<WhCommodityTypeCategoryProjection>> response =
                transferRequestController.getTransferSmbDetails(searchRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        verify(transferRequestService, times(1)).findByTE66(searchRequest);
    }
}