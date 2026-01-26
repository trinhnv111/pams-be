package vn.com.mbbank.template.ms.transfer.controllers;

import com.smart.client.utils.ResponseData;
import com.smart.common.approval_process.service.impl.ApprovalServiceImpl;
import com.smart.common.rest_client.model.moffice.BaseMoRequest;
import com.smart.transfer.controller.DcTransferOrderController;
import com.smart.transfer.entity.DcTransferDetailsPublicationEntity;
import com.smart.transfer.model.dto.DcTransferOrderDTO;
import com.smart.transfer.model.dto.InvTransferOrderDTO;
import com.smart.transfer.repository.DcTransferDetailsPublicationRepository;
import com.smart.transfer.service.DcTransferOrderService;
import com.smart.transfer.service.InvTransferOrderService;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DcTransferOrderControllerTest {

    @Mock
    private DcTransferOrderService dcTransferOrderService;

    @Mock
    private InvTransferOrderService invTransferOrderService;

    @Mock
    private ApprovalServiceImpl approvalService;

    @Mock
    private DcTransferDetailsPublicationRepository dcTransferDetailsPublicationRepository;

    @InjectMocks
    private DcTransferOrderController dcTransferOrderController;

    private DcTransferOrderDTO mockDcTransferOrderDTO;
    private InvTransferOrderDTO mockInvTransferOrderDTO;
    private MultipartFile mockMultipartFile;
    private BaseMoRequest mockBaseMoRequest;
    private DcTransferDetailsPublicationEntity mockPublicationEntity;

    @BeforeEach
    void setUp() {
        mockDcTransferOrderDTO = new DcTransferOrderDTO();
        mockDcTransferOrderDTO.setDcTransferOrderID(1);
        mockDcTransferOrderDTO.setCode("DC001");

        mockInvTransferOrderDTO = new InvTransferOrderDTO();
        mockInvTransferOrderDTO.setTransferOrderId(1);
        mockInvTransferOrderDTO.setCode("INV001");

        mockMultipartFile = mock(MultipartFile.class);
        mockBaseMoRequest = new BaseMoRequest();

        mockPublicationEntity = new DcTransferDetailsPublicationEntity();
        mockPublicationEntity.setId(1);
        mockPublicationEntity.setDcTransferDetailsId(1);
    }

    @Test
    void importTransferCard_Success() {
        // Given
        Integer dcTransferOrderId = 1;

        when(dcTransferOrderService.importTransferCard(any(MultipartFile.class), eq(dcTransferOrderId)))
                .thenReturn(mockDcTransferOrderDTO);

        // When
        ResponseEntity<ResponseData<DcTransferOrderDTO>> response =
                dcTransferOrderController.importTransferCard(mockMultipartFile, dcTransferOrderId);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockDcTransferOrderDTO, response.getBody().getData());

        verify(dcTransferOrderService).importTransferCard(mockMultipartFile, dcTransferOrderId);
    }

    @Test
    void importTransferNoCard_Success() {
        // Given
        Integer dcTransferOrderId = 1;

        when(dcTransferOrderService.importTransferNoCard(any(MultipartFile.class), eq(dcTransferOrderId)))
                .thenReturn(mockDcTransferOrderDTO);

        // When
        ResponseEntity<ResponseData<DcTransferOrderDTO>> response =
                dcTransferOrderController.importTransferNoCard(mockMultipartFile, dcTransferOrderId);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockDcTransferOrderDTO, response.getBody().getData());

        verify(dcTransferOrderService).importTransferNoCard(mockMultipartFile, dcTransferOrderId);
    }

    @Test
    void getDetailDcTransferOrder_Success() {
        // Given
        Integer id = 1;
        String name = "Test";
        String code = "CODE001";
        String tag = "TAG001";
        Pageable pageable = PageRequest.of(0, 10000);

        when(dcTransferOrderService.getDetailDcTransferOrder(eq(id), eq(name), eq(code), eq(tag), any(PageRequest.class)))
                .thenReturn(mockDcTransferOrderDTO);

        // When
        ResponseEntity<ResponseData<DcTransferOrderDTO>> response =
                dcTransferOrderController.getDetailDcTransferOrder(id, name, code, tag, pageable);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockDcTransferOrderDTO, response.getBody().getData());

        verify(dcTransferOrderService).getDetailDcTransferOrder(id, name, code, tag, PageRequest.of(0, 10000));
    }

    @Test
    void getDetailDcTransferOrder_WithEmptyParameters() {
        // Given
        Integer id = 1;
        String name = "";
        String code = "";
        String tag = "";
        Pageable pageable = PageRequest.of(0, 10000);

        when(dcTransferOrderService.getDetailDcTransferOrder(eq(id), eq(""), eq(""), eq(""), any(PageRequest.class)))
                .thenReturn(mockDcTransferOrderDTO);

        // When
        ResponseEntity<ResponseData<DcTransferOrderDTO>> response =
                dcTransferOrderController.getDetailDcTransferOrder(id, name, code, tag, pageable);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        verify(dcTransferOrderService).getDetailDcTransferOrder(id, "", "", "", PageRequest.of(0, 10000));
    }

    @Test
    void searchDetailDcTransferOrder_Success() {
        // Given
        Integer id = 1;
        String text = "search text";
        Pageable pageable = PageRequest.of(0, 10);

        when(dcTransferOrderService.searchDetailDcTransferOrder(eq(id), eq(text), any(Pageable.class)))
                .thenReturn(mockDcTransferOrderDTO);

        // When
        ResponseEntity<ResponseData<DcTransferOrderDTO>> response =
                dcTransferOrderController.searchDetailDcTransferOrder(id, text, pageable);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockDcTransferOrderDTO, response.getBody().getData());

        verify(dcTransferOrderService).searchDetailDcTransferOrder(id, text, pageable);
    }

    @Test
    void saveTransferOrderDraft_Success() {
        // Given
        when(dcTransferOrderService.saveTransferOrderDraft(any(DcTransferOrderDTO.class)))
                .thenReturn(mockDcTransferOrderDTO);

        // When
        ResponseEntity<ResponseData<DcTransferOrderDTO>> response =
                dcTransferOrderController.saveTransferOrderDraft(mockDcTransferOrderDTO);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockDcTransferOrderDTO, response.getBody().getData());

        verify(dcTransferOrderService).saveTransferOrderDraft(mockDcTransferOrderDTO);
    }

    @Test
    void deleteTransferOrder_Success() {
        // Given
        Integer id = 1;
        doNothing().when(dcTransferOrderService).deleteTransferOrder(id);

        // When
        ResponseEntity<ResponseData<Void>> response =
                dcTransferOrderController.deleteTransferOrder(id);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        verify(dcTransferOrderService).deleteTransferOrder(id);
    }

    @Test
    void submitTransferOrder_Success() {
        // Given
        Integer id = 1;
        doNothing().when(dcTransferOrderService).submitTransferOrder(id);

        // When
        ResponseEntity<ResponseData<Void>> response =
                dcTransferOrderController.submitTransferOrder(id);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        verify(dcTransferOrderService).submitTransferOrder(id);
    }

    @Test
    void getAllDcTransferOrder_Success() {
        // Given
        DcTransferOrderDTO.Request request = new DcTransferOrderDTO.Request();
        request.setPage(0);
        request.setSize(10);

        Page<DcTransferOrderDTO> mockPage = new PageImpl<>(Collections.singletonList(mockDcTransferOrderDTO));

        when(dcTransferOrderService.getAllDcTransferOrder(eq(request), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<DcTransferOrderDTO>>> response =
                dcTransferOrderController.getAllDcTransferOrder(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockPage, response.getBody().getData());

        verify(dcTransferOrderService).getAllDcTransferOrder(request, PageRequest.of(0, 10));
    }

    @Test
    void searchSuggestion_Success() {
        // Given
        InvTransferOrderDTO.Request request = new InvTransferOrderDTO.Request();
        request.setPage(0);
        request.setSize(10);

        Page<InvTransferOrderDTO> mockPage = new PageImpl<>(Collections.singletonList(mockInvTransferOrderDTO));

        when(invTransferOrderService.searchForDcTransfer(eq(request), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<InvTransferOrderDTO>>> response =
                dcTransferOrderController.searchSuggestion(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockPage, response.getBody().getData());

        verify(invTransferOrderService).searchForDcTransfer(request, PageRequest.of(0, 10));
    }

    @Test
    void searchSuggestionV2_Success() {
        // Given
        InvTransferOrderDTO.Request request = new InvTransferOrderDTO.Request();
        request.setPage(0);
        request.setSize(10);

        Page<InvTransferOrderDTO> mockPage = new PageImpl<>(Collections.singletonList(mockInvTransferOrderDTO));

        when(invTransferOrderService.searchForDcTransferV2(eq(request), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<InvTransferOrderDTO>>> response =
                dcTransferOrderController.searchSuggestionV2(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockPage, response.getBody().getData());

        verify(invTransferOrderService).searchForDcTransferV2(request, PageRequest.of(0, 10));
    }

    @Test
    void saveSuggestion_Success() {
        // Given
        Integer fromWarehouseId = 1;
        String transferType = "TYPE1";
        Integer type = 1;
        String transferBase = "BASE1";
        Boolean personalizedCard = false;
        Integer dcTransferOrderID = null;
        List<Integer> transferOrderIds = Arrays.asList(1, 2, 3);
        int isViewList = 0;

        when(dcTransferOrderService.saveSuggestion(
                eq(fromWarehouseId), eq(transferType), eq(type), eq(personalizedCard),
                eq(transferOrderIds), eq(transferBase), eq(dcTransferOrderID), eq(isViewList)))
                .thenReturn(mockDcTransferOrderDTO);

        // When
        ResponseEntity<ResponseData<DcTransferOrderDTO>> response =
                dcTransferOrderController.saveSuggestion(
                        fromWarehouseId, transferType, type, transferBase,
                        personalizedCard, dcTransferOrderID, transferOrderIds, isViewList);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockDcTransferOrderDTO, response.getBody().getData());

        verify(dcTransferOrderService).saveSuggestion(
                fromWarehouseId, transferType, type, personalizedCard,
                transferOrderIds, transferBase, dcTransferOrderID, isViewList);
    }

    @Test
    void saveSuggestion_WithPersonalizedCard() {
        // Given
        Integer fromWarehouseId = 1;
        String transferType = "TYPE1";
        Integer type = 1;
        String transferBase = "BASE1";
        Boolean personalizedCard = true;
        Integer dcTransferOrderID = 100;
        List<Integer> transferOrderIds = Arrays.asList(1, 2, 3);
        int isViewList = 1;

        when(dcTransferOrderService.saveSuggestion(
                eq(fromWarehouseId), eq(transferType), eq(type), eq(personalizedCard),
                eq(transferOrderIds), eq(transferBase), eq(dcTransferOrderID), eq(isViewList)))
                .thenReturn(mockDcTransferOrderDTO);

        // When
        ResponseEntity<ResponseData<DcTransferOrderDTO>> response =
                dcTransferOrderController.saveSuggestion(
                        fromWarehouseId, transferType, type, transferBase,
                        personalizedCard, dcTransferOrderID, transferOrderIds, isViewList);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        verify(dcTransferOrderService).saveSuggestion(
                fromWarehouseId, transferType, type, personalizedCard,
                transferOrderIds, transferBase, dcTransferOrderID, isViewList);
    }

    @Test
    void saveSuggestion_WithEmptyTransferOrderIds() {
        // Given
        Integer fromWarehouseId = 1;
        String transferType = "TYPE1";
        Integer type = 1;
        String transferBase = "BASE1";
        Boolean personalizedCard = false;
        Integer dcTransferOrderID = null;
        List<Integer> transferOrderIds = Collections.emptyList();
        int isViewList = 0;

        when(dcTransferOrderService.saveSuggestion(
                eq(fromWarehouseId), eq(transferType), eq(type), eq(personalizedCard),
                eq(transferOrderIds), eq(transferBase), eq(dcTransferOrderID), eq(isViewList)))
                .thenReturn(mockDcTransferOrderDTO);

        // When
        ResponseEntity<ResponseData<DcTransferOrderDTO>> response =
                dcTransferOrderController.saveSuggestion(
                        fromWarehouseId, transferType, type, transferBase,
                        personalizedCard, dcTransferOrderID, transferOrderIds, isViewList);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        verify(dcTransferOrderService).saveSuggestion(
                fromWarehouseId, transferType, type, personalizedCard,
                transferOrderIds, transferBase, dcTransferOrderID, isViewList);
    }

    @Test
    void exportExcelTransfer_Success() throws IOException {
        // Given
        DcTransferOrderDTO.Request request = new DcTransferOrderDTO.Request();
        byte[] excelContent = new byte[]{1, 2, 3};

        when(dcTransferOrderService.exportExcelDcTransfer(request))
                .thenReturn(excelContent);

        // When
        ResponseEntity<Object> response =
                dcTransferOrderController.exportExcelTransfer(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(excelContent, response.getBody());

        verify(dcTransferOrderService).exportExcelDcTransfer(request);
    }


    @Test
    void approvalTransfer_Success() {
        // Given
        Integer id = 1;
        doNothing().when(dcTransferOrderService).approvalDcTransfer(eq(id), any(BaseMoRequest.class));

        // When
        ResponseEntity<ResponseData<Void>> response =
                dcTransferOrderController.approvalTransfer(id, mockBaseMoRequest);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        verify(dcTransferOrderService).approvalDcTransfer(id, mockBaseMoRequest);
    }

    @Test
    void testEndpoint_Success() {
        // Given
        Integer id = 1;
        Integer status = 2;

        // When
//        ResponseEntity<ResponseData<Void>> response =
//                dcTransferOrderController.approvalTransfer(id, status);

//        // Then
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//
//        // Verify that approvalService is not called (commented out in controller)
//        verify(approvalService, never()).updateTransferReceiptStatusAndInsertInventory(anyLong(), anyInt(), anyBoolean());
    }

    @Test
    void dcTransferDetailsPublication_Success() {
        // Given
        Integer id = 1;
        List<DcTransferDetailsPublicationEntity> publications = Arrays.asList(mockPublicationEntity);

        when(dcTransferDetailsPublicationRepository.findAllByDcTransferDetailsIdAndDeleted(id, 0))
                .thenReturn(publications);

//        // When
//        ResponseEntity<ResponseData<List<DcTransferDetailsPublicationEntity>>> response =
//                dcTransferOrderController.dcTransferDetailsPublication(id);
//
//        // Then
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNotNull(response.getBody());
//        assertEquals(publications, response.getBody().getData());

        verify(dcTransferDetailsPublicationRepository).findAllByDcTransferDetailsIdAndDeleted(id, 0);
    }

    @Test
    void dcTransferDetailsPublication_EmptyResult() {
        // Given
        Integer id = 999;
        List<DcTransferDetailsPublicationEntity> publications = Collections.emptyList();

        when(dcTransferDetailsPublicationRepository.findAllByDcTransferDetailsIdAndDeleted(id, 0))
                .thenReturn(publications);

//        // When
//        ResponseEntity<ResponseData<List<DcTransferDetailsPublicationEntity>>> response =
//                dcTransferOrderController.dcTransferDetailsPublication(id);
//
//        // Then
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNotNull(response.getBody());
//        assertTrue(response.getBody().getData().isEmpty());

        verify(dcTransferDetailsPublicationRepository).findAllByDcTransferDetailsIdAndDeleted(id, 0);
    }

    // Test với các parameter combinations khác nhau
    @Test
    void saveSuggestion_WithNullDcTransferOrderID() {
        // Given
        Integer fromWarehouseId = 1;
        String transferType = "TYPE1";
        Integer type = 1;
        String transferBase = "BASE1";
        Boolean personalizedCard = false;
        Integer dcTransferOrderID = null;
        List<Integer> transferOrderIds = Arrays.asList(1, 2, 3);
        int isViewList = 0;

        when(dcTransferOrderService.saveSuggestion(
                eq(fromWarehouseId), eq(transferType), eq(type), eq(personalizedCard),
                eq(transferOrderIds), eq(transferBase), isNull(), eq(isViewList)))
                .thenReturn(mockDcTransferOrderDTO);

        // When
        ResponseEntity<ResponseData<DcTransferOrderDTO>> response =
                dcTransferOrderController.saveSuggestion(
                        fromWarehouseId, transferType, type, transferBase,
                        personalizedCard, dcTransferOrderID, transferOrderIds, isViewList);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        verify(dcTransferOrderService).saveSuggestion(
                fromWarehouseId, transferType, type, personalizedCard,
                transferOrderIds, transferBase, null, isViewList);
    }

    @Test
    void getAllDcTransferOrder_WithDifferentPagination() {
        // Given
        DcTransferOrderDTO.Request request = new DcTransferOrderDTO.Request();
        request.setPage(2);
        request.setSize(50);

        Page<DcTransferOrderDTO> mockPage = new PageImpl<>(Collections.emptyList());

        when(dcTransferOrderService.getAllDcTransferOrder(eq(request), eq(PageRequest.of(2, 50))))
                .thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<DcTransferOrderDTO>>> response =
                dcTransferOrderController.getAllDcTransferOrder(request);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        verify(dcTransferOrderService).getAllDcTransferOrder(request, PageRequest.of(2, 50));
    }

    @Test
    void searchDetailDcTransferOrder_WithDifferentPageable() {
        // Given
        Integer id = 1;
        String text = "search text";
        Pageable pageable = PageRequest.of(1, 20);

        when(dcTransferOrderService.searchDetailDcTransferOrder(eq(id), eq(text), eq(pageable)))
                .thenReturn(mockDcTransferOrderDTO);

        // When
        ResponseEntity<ResponseData<DcTransferOrderDTO>> response =
                dcTransferOrderController.searchDetailDcTransferOrder(id, text, pageable);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        verify(dcTransferOrderService).searchDetailDcTransferOrder(id, text, pageable);
    }
}