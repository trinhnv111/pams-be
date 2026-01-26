package vn.com.mbbank.template.ms.warehouse.controllers;

import com.smart.client.utils.BaseResponseFile;
import com.smart.client.utils.ResponseData;
import com.smart.warehouse.controllers.AttachmentController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.transfer.model.dto.DcTransferOrderDTO;
import com.smart.transfer.service.DcTransferOrderService;
import com.smart.warehouse.model.dto.AttachmentDTO;
import com.smart.warehouse.model.request.FileNameRequest;
import com.smart.warehouse.services.AttachmentService;
import com.smart.warehouse.services.TemplateService;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttachmentControllerTest {

    @Mock
    private AttachmentService attachmentService;

    @Mock
    private TemplateService templateService;

    @Mock
    private DcTransferOrderService dcTransferOrderService;

    @InjectMocks
    private AttachmentController attachmentController;

    private MultipartFile mockFile;
    private AttachmentDTO mockAttachmentDTO;
    private Page<AttachmentDTO> mockPage;

    @BeforeEach
    void setUp() {
        mockFile = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "test content".getBytes()
        );

        mockAttachmentDTO = new AttachmentDTO();
        mockAttachmentDTO.setAttachmentId(1);
        mockAttachmentDTO.setFileName("test.txt");

        mockPage = new PageImpl<>(Collections.singletonList(mockAttachmentDTO));
    }

    @Test
    void uploadAttachment_Success() {
        // Given
        Long goodsReceiptNoteId = 1L;
        when(attachmentService.uploadSupplementaryDocument(eq(1), eq(goodsReceiptNoteId), any(MultipartFile.class)))
                .thenReturn(mockAttachmentDTO);

        // When
        ResponseEntity<ResponseData<AttachmentDTO>> response =
                attachmentController.uploadAttachment(goodsReceiptNoteId, mockFile);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(mockAttachmentDTO, response.getBody().getData());

        verify(attachmentService).uploadSupplementaryDocument(1, goodsReceiptNoteId, mockFile);
    }

    @Test
    void getAttachments_Success() {
        // Given
        Integer refId = 1;
        Integer page = 0;
        Integer size = 10;
        when(attachmentService.getAttachmentByRefId(eq(1), eq(refId), eq(page), eq(size)))
                .thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<AttachmentDTO>>> response =
                attachmentController.getAttachments(refId, page, size);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(mockPage, response.getBody().getData());

        verify(attachmentService).getAttachmentByRefId(1, refId, page, size);
    }

    @Test
    void downloadTemplates_Success() throws Exception {
        // Given
        Integer goodsReceiptNoteId = 1;
        Resource mockResource = new ByteArrayResource("template content".getBytes());
        when(templateService.generateTemplates(goodsReceiptNoteId)).thenReturn(mockResource);

        // When
        ResponseEntity<Object> response =
                attachmentController.downloadTemplates(goodsReceiptNoteId);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        verify(templateService).generateTemplates(goodsReceiptNoteId);
    }

    @Test
    void downloadTemplates_Exception() throws Exception {
        // Given
        Integer goodsReceiptNoteId = 1;
        when(templateService.generateTemplates(goodsReceiptNoteId))
                .thenThrow(new RuntimeException("Template generation failed"));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> attachmentController.downloadTemplates(goodsReceiptNoteId));

        verify(templateService).generateTemplates(goodsReceiptNoteId);
    }

    @Test
    void deleteAttachment_Success() {
        // Given
        Long attachmentId = 1L;
        doNothing().when(attachmentService).deleteAttachment(attachmentId);

        // When
        ResponseEntity<ResponseData<Void>> response =
                attachmentController.deleteAttachment(attachmentId);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        verify(attachmentService).deleteAttachment(attachmentId);
    }

    @Test
    void uploadFileAttachment_Success() {
        // Given
        Long transferOrderId = 1L;
        when(attachmentService.uploadSupplementaryDocument(eq(2), eq(transferOrderId), any(MultipartFile.class)))
                .thenReturn(mockAttachmentDTO);

        // When
        ResponseEntity<ResponseData<AttachmentDTO>> response =
                attachmentController.uploadFileAttachment(transferOrderId, mockFile);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(mockAttachmentDTO, response.getBody().getData());

        verify(attachmentService).uploadSupplementaryDocument(2, transferOrderId, mockFile);
    }

    @Test
    void getAttachmentsTransferCreate_Success() {
        // Given
        Integer refId = 1;
        Integer page = 0;
        Integer size = 10;
        when(attachmentService.getAttachmentByRefId(eq(2), eq(refId), eq(page), eq(size)))
                .thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<AttachmentDTO>>> response =
                attachmentController.getAttachmentsTransferCreate(refId, page, size);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(mockPage, response.getBody().getData());

        verify(attachmentService).getAttachmentByRefId(2, refId, page, size);
    }

    @Test
    void uploadFileAttachmentForReImport_Success() {
        // Given
        Long returnReceiptId = 1L;
        when(attachmentService.uploadSupplementaryDocument(eq(4), eq(returnReceiptId), any(MultipartFile.class)))
                .thenReturn(mockAttachmentDTO);

        // When
        ResponseEntity<ResponseData<AttachmentDTO>> response =
                attachmentController.uploadFileAttachmentForReImport(returnReceiptId, mockFile);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(mockAttachmentDTO, response.getBody().getData());

        verify(attachmentService).uploadSupplementaryDocument(4, returnReceiptId, mockFile);
    }

    @Test
    void getAttachmentsForReImport_Success() {
        // Given
        Integer refId = 1;
        Integer page = 0;
        Integer size = 10;
        when(attachmentService.getAttachmentByRefId(eq(4), eq(refId), eq(page), eq(size)))
                .thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<AttachmentDTO>>> response =
                attachmentController.getAttachmentsForReImport(refId, page, size);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(mockPage, response.getBody().getData());

        verify(attachmentService).getAttachmentByRefId(4, refId, page, size);
    }

    @Test
    void getAttachmentsForDc_Success() {
        // Given
        Integer refId = 1;
        Integer page = 0;
        Integer size = 10;
        when(attachmentService.getAttachmentByRefId(eq(3), eq(refId), eq(page), eq(size)))
                .thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<AttachmentDTO>>> response =
                attachmentController.getAttachmentsForDc(refId, page, size);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(mockPage, response.getBody().getData());

        verify(attachmentService).getAttachmentByRefId(3, refId, page, size);
    }

    @Test
    void getAttachmentsForDcV2_Success() {
        // Given
        DcTransferOrderDTO.FileRequest request = new DcTransferOrderDTO.FileRequest();
        request.setDcTransferOrderId(1);
        request.setPage(0);
        request.setSize(10);

        when(dcTransferOrderService.getListFileTransferOrder(request)).thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<AttachmentDTO>>> response =
                attachmentController.getAttachmentsForDcV2(request);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(mockPage, response.getBody().getData());

        verify(dcTransferOrderService).getListFileTransferOrder(request);
    }

    @Test
    void downloadAttachment_Success() {
        // Given
        Long attachmentId = 1L;
        BaseResponseFile mockResponseFile = new BaseResponseFile(
                "content".getBytes(),
                "test.txt",
                "text/plain"
        );
        when(attachmentService.downloadAttachment(attachmentId)).thenReturn(mockResponseFile);

        // When
        ResponseEntity<Object> response =
                attachmentController.downloadAttachment(attachmentId);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        verify(attachmentService).downloadAttachment(attachmentId);
    }

    @Test
    void checkExistFileName_Success() {
        // Given
        FileNameRequest request = new FileNameRequest();
        request.setFileName("test.txt");

        when(attachmentService.checkExistFileName(request)).thenReturn(true);

        // When
        ResponseEntity<ResponseData<Boolean>> response =
                attachmentController.checkExistFileName(request);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getData());

        verify(attachmentService).checkExistFileName(request);
    }

    @Test
    void uploadFileAttachmentForDC_Success() {
        // Given
        Long dcTransferOrderId = 1L;
        when(attachmentService.uploadSupplementaryDocument(eq(3), eq(dcTransferOrderId), any(MultipartFile.class)))
                .thenReturn(mockAttachmentDTO);

        // When
        ResponseEntity<ResponseData<AttachmentDTO>> response =
                attachmentController.uploadFileAttachmentForDC(dcTransferOrderId, mockFile);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(mockAttachmentDTO, response.getBody().getData());

        verify(attachmentService).uploadSupplementaryDocument(3, dcTransferOrderId, mockFile);
    }

    @Test
    void uploadFileAttachmentForCommodityTypeCategory_Success() {
        // Given
        Long commodityTypeCategoryId = 1L;
        when(attachmentService.uploadSupplementaryDocument(eq(5), eq(commodityTypeCategoryId), any(MultipartFile.class)))
                .thenReturn(mockAttachmentDTO);

        // When
        ResponseEntity<ResponseData<AttachmentDTO>> response =
                attachmentController.uploadFileAttachmentForCommodityTypeCategory(commodityTypeCategoryId, mockFile);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(mockAttachmentDTO, response.getBody().getData());

        verify(attachmentService).uploadSupplementaryDocument(5, commodityTypeCategoryId, mockFile);
    }

    @Test
    void getAttachments_WithCustomParameters() {
        // Given
        Integer refId = 1;
        Integer page = 2;
        Integer size = 20;
        when(attachmentService.getAttachmentByRefId(eq(1), eq(refId), eq(page), eq(size)))
                .thenReturn(mockPage);

        // When - call with custom page and size parameters
        ResponseEntity<ResponseData<Page<AttachmentDTO>>> response =
                attachmentController.getAttachments(refId, page, size);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        verify(attachmentService).getAttachmentByRefId(1, refId, page, size);
    }
}