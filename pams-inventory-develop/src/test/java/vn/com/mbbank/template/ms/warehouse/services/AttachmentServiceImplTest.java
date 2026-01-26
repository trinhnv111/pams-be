package vn.com.mbbank.template.ms.warehouse.services;

import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.client.utils.BaseResponseFile;
import com.smart.common.enums.AttachmentType;
import com.smart.common.enums.Status;
import com.smart.common.utils.FileSevices;
import com.smart.transfer.entity.TransferDCTransferOrder;
import com.smart.transfer.entity.TransferTransferOrder;
import com.smart.transfer.repository.DcTransferOrderRepository;
import com.smart.transfer.repository.request.TransferOrderRequestRepository;
import com.smart.warehouse.entity.WhAttachmentEntity;
import com.smart.warehouse.entity.WhGoodsReceiptNoteEntity;
import com.smart.warehouse.mapper.AttachmentMapper;
import com.smart.warehouse.model.dto.AttachmentDTO;
import com.smart.warehouse.model.request.AttachmentRequest;
import com.smart.warehouse.model.request.FileNameRequest;
import com.smart.warehouse.repository.AttachmentRepository;
import com.smart.warehouse.repository.CommodityTypeCategoryRepository;
import com.smart.warehouse.repository.GoodsReceiptNoteRepository;
import com.smart.warehouse.repository.custom.AttachmentRepositoryCustom;
import com.smart.warehouse.services.impl.AttachmentServiceImpl;
import com.smart.warehouse_return.entity.RrReturnReceipt;
import com.smart.warehouse_return.repository.RrReturnReceiptRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class AttachmentServiceImplTest {

    @Mock
    private AttachmentRepository attachmentRepository;

    @Mock
    private AttachmentRepositoryCustom attachmentRepositoryCustom;

    @Mock
    private AttachmentMapper attachmentMapper;

    @Mock
    private TransferOrderRequestRepository transferOrderRepository;

    @Mock
    private FileSevices fileSevices;

    @Mock
    private GoodsReceiptNoteRepository goodsReceiptNoteRepository;

    @Mock
    private DcTransferOrderRepository dcTransferOrderRepository;

    @Mock
    private CommodityTypeCategoryRepository commodityTypeCategoryRepository;

    @Mock
    private RrReturnReceiptRepository rrReturnReceiptRepository;

    @InjectMocks
    private AttachmentServiceImpl attachmentService;

    private WhAttachmentEntity mockAttachmentEntity;
    private AttachmentDTO mockAttachmentDTO;
    private MultipartFile mockMultipartFile;
    private AttachmentRequest mockAttachmentRequest;

    @BeforeEach
    void setUp() {
        mockAttachmentEntity = new WhAttachmentEntity();
        mockAttachmentEntity.setAttachmentId(1);
        mockAttachmentEntity.setFileName("test.txt");
        mockAttachmentEntity.setFileNameECM("test_ecm.txt");
        mockAttachmentEntity.setMimeType("text/plain");
        mockAttachmentEntity.setAdmAttachmentId(1);
        mockAttachmentEntity.setType(AttachmentType.SUPPLEMENTARY_DOCUMENT);
        mockAttachmentEntity.setDeleted(0);

        mockAttachmentDTO = new AttachmentDTO();
        mockAttachmentDTO.setAttachmentId(1);
        mockAttachmentDTO.setFileName("test.txt");

        mockMultipartFile = Mockito.mock(MultipartFile.class);

        mockAttachmentRequest = AttachmentRequest.builder()
                .refId(1L)
                .file(mockMultipartFile)
                .type(AttachmentType.SUPPLEMENTARY_DOCUMENT)
                .build();
    }

    @Test
    void uploadSupplementaryDocument_Success() {
        // Given
        Integer type = 1;
        Long refId = 1L;

        WhGoodsReceiptNoteEntity goodsReceiptNote = new WhGoodsReceiptNoteEntity();
        goodsReceiptNote.setCode("GRN001");
        goodsReceiptNote.setStatus(Status.CREATED); // Thêm status hợp lệ

        Mockito.when(goodsReceiptNoteRepository.findByGoodsReceiptNoteIdAndDeleted(refId.intValue(), 0))
                .thenReturn(Optional.of(goodsReceiptNote));

        Mockito.when(fileSevices.saveAttachment(ArgumentMatchers.eq("GRN001"), ArgumentMatchers.isNull(), ArgumentMatchers.eq(310L), ArgumentMatchers.eq(Status.CREATED), ArgumentMatchers.any(AttachmentRequest.class)))
                .thenReturn(mockAttachmentDTO);

        // When
        AttachmentDTO result = attachmentService.uploadSupplementaryDocument(type, refId, mockMultipartFile);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(mockAttachmentDTO, result);
        Mockito.verify(goodsReceiptNoteRepository, Mockito.times(2)).findByGoodsReceiptNoteIdAndDeleted(refId.intValue(), 0);
        Mockito.verify(fileSevices).saveAttachment(ArgumentMatchers.eq("GRN001"), ArgumentMatchers.isNull(), ArgumentMatchers.eq(310L), ArgumentMatchers.eq(Status.CREATED), ArgumentMatchers.any(AttachmentRequest.class));
    }

    @Test
    void uploadSupplementaryDocument_InvalidStatus_ShouldThrowException() {
        // Given
        Integer type = 1;
        Long refId = 1L;

        WhGoodsReceiptNoteEntity goodsReceiptNote = new WhGoodsReceiptNoteEntity();
        goodsReceiptNote.setStatus(Status.WAITING_APPROVAL); // Status không cho phép upload

        Mockito.when(goodsReceiptNoteRepository.findByGoodsReceiptNoteIdAndDeleted(refId.intValue(), 0))
                .thenReturn(Optional.of(goodsReceiptNote));

        // When & Then
        ApplicationException exception = Assertions.assertThrows(ApplicationException.class,
                () -> attachmentService.uploadSupplementaryDocument(type, refId, mockMultipartFile));

        Assertions.assertEquals("Trạng thái phiếu không được upload file", exception.getMessage());
        Mockito.verify(goodsReceiptNoteRepository).findByGoodsReceiptNoteIdAndDeleted(refId.intValue(), 0);
    }


    @Test
    void getAttachmentByRefId_WithValidParameters() {
        // Given
        Integer type = 1;
        Integer refId = 1;
        Integer page = 0;
        Integer size = 10;
        Page<AttachmentDTO> mockPage = new PageImpl<>(Collections.singletonList(mockAttachmentDTO));

        Mockito.when(attachmentRepositoryCustom.findAttachments(type, refId, PageRequest.of(page, size)))
                .thenReturn(mockPage);

        // When
        Page<AttachmentDTO> result = attachmentService.getAttachmentByRefId(type, refId, page, size);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(1, result.getContent().size());
        Mockito.verify(attachmentRepositoryCustom).findAttachments(type, refId, PageRequest.of(page, size));
    }

    @Test
    void getAttachmentByRefId_Type2_RecordNotFound() {
        // Given
        Integer type = 2;
        Integer refId = 1;
        Integer page = 0;
        Integer size = 10;

        Mockito.when(transferOrderRepository.findByTransferOrderIdAndDeleted(refId, 0))
                .thenReturn(Optional.empty());

        // When & Then
        ApplicationException exception = Assertions.assertThrows(ApplicationException.class,
                () -> attachmentService.getAttachmentByRefId(type, refId, page, size));
    }

    @Test
    void getAttachmentByRefId_Type2_RecordExists_Success() {
        // Given
        Integer type = 2;
        Integer refId = 1;
        Integer page = 0;
        Integer size = 10;
        TransferTransferOrder transferOrder = new TransferTransferOrder();
        Page<AttachmentDTO> mockPage = new PageImpl<>(Collections.singletonList(mockAttachmentDTO));

        Mockito.when(transferOrderRepository.findByTransferOrderIdAndDeleted(refId, 0))
                .thenReturn(Optional.of(transferOrder));
        Mockito.when(attachmentRepositoryCustom.findAttachments(type, refId, PageRequest.of(page, size)))
                .thenReturn(mockPage);

        // When
        Page<AttachmentDTO> result = attachmentService.getAttachmentByRefId(type, refId, page, size);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(1, result.getContent().size());
        Mockito.verify(transferOrderRepository).findByTransferOrderIdAndDeleted(refId, 0);
        Mockito.verify(attachmentRepositoryCustom).findAttachments(type, refId, PageRequest.of(page, size));
    }

    @Test
    void getAttachmentByRefId_GeneralException_ShouldThrowServerError() {
        // Given
        Integer type = 1;
        Integer refId = 1;
        Integer page = 0;
        Integer size = 10;

        Mockito.when(attachmentRepositoryCustom.findAttachments(type, refId, PageRequest.of(page, size)))
                .thenThrow(new RuntimeException("Database error"));

        // When & Then
        ApplicationException exception = Assertions.assertThrows(ApplicationException.class,
                () -> attachmentService.getAttachmentByRefId(type, refId, page, size));

        Assertions.assertEquals(I18n.COMMON_ERROR_SERVER_ERROR, exception.getMessage());
        Mockito.verify(attachmentRepositoryCustom).findAttachments(type, refId, PageRequest.of(page, size));
    }

    @Test
    void saveAttachment_Type1_Success() {
        // Given
        Integer type = 1;
        WhGoodsReceiptNoteEntity goodsReceiptNote = new WhGoodsReceiptNoteEntity();
        goodsReceiptNote.setCode("GRN001");

        Mockito.when(goodsReceiptNoteRepository.findByGoodsReceiptNoteIdAndDeleted(mockAttachmentRequest.getRefId().intValue(), 0))
                .thenReturn(Optional.of(goodsReceiptNote));
        Mockito.when(fileSevices.saveAttachment(ArgumentMatchers.eq("GRN001"), ArgumentMatchers.isNull(), ArgumentMatchers.eq(310L), ArgumentMatchers.eq(Status.CREATED), ArgumentMatchers.eq(mockAttachmentRequest)))
                .thenReturn(mockAttachmentDTO);

        // When
        AttachmentDTO result = attachmentService.saveAttachment(type, mockAttachmentRequest);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(mockAttachmentDTO, result);
        Mockito.verify(goodsReceiptNoteRepository).findByGoodsReceiptNoteIdAndDeleted(mockAttachmentRequest.getRefId().intValue(), 0);
        Mockito.verify(fileSevices).saveAttachment(ArgumentMatchers.eq("GRN001"), ArgumentMatchers.isNull(), ArgumentMatchers.eq(310L), ArgumentMatchers.eq(Status.CREATED), ArgumentMatchers.eq(mockAttachmentRequest));
    }

    @Test
    void saveAttachment_Type2_Success() {
        // Given
        Integer type = 2;
        TransferTransferOrder transferOrder = new TransferTransferOrder();
        transferOrder.setCode("TRANS001");

        Mockito.when(transferOrderRepository.findByTransferOrderIdAndDeleted(mockAttachmentRequest.getRefId().intValue(), 0))
                .thenReturn(Optional.of(transferOrder));
        Mockito.when(fileSevices.saveAttachment(ArgumentMatchers.eq("TRANS001"), ArgumentMatchers.isNull(), ArgumentMatchers.eq(311L), ArgumentMatchers.eq(Status.CREATED), ArgumentMatchers.eq(mockAttachmentRequest)))
                .thenReturn(mockAttachmentDTO);

        // When
        AttachmentDTO result = attachmentService.saveAttachment(type, mockAttachmentRequest);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(mockAttachmentDTO, result);
        Mockito.verify(transferOrderRepository).findByTransferOrderIdAndDeleted(mockAttachmentRequest.getRefId().intValue(), 0);
        Mockito.verify(fileSevices).saveAttachment(ArgumentMatchers.eq("TRANS001"), ArgumentMatchers.isNull(), ArgumentMatchers.eq(311L), ArgumentMatchers.eq(Status.CREATED), ArgumentMatchers.eq(mockAttachmentRequest));
    }

    @Test
    void saveAttachment_Type3_Success() {
        // Given
        Integer type = 3;
        TransferDCTransferOrder dcTransferOrder = new TransferDCTransferOrder();
        dcTransferOrder.setCode("DC001");
        dcTransferOrder.setDeleted(0);
        dcTransferOrder.setStatus(1);

        Mockito.when(dcTransferOrderRepository.findByDcTransferOrderID(mockAttachmentRequest.getRefId().intValue()))
                .thenReturn(dcTransferOrder);
        Mockito.when(fileSevices.saveAttachment(ArgumentMatchers.eq("DC001"), ArgumentMatchers.isNull(), ArgumentMatchers.eq(312L), ArgumentMatchers.eq(Status.CREATED), ArgumentMatchers.eq(mockAttachmentRequest)))
                .thenReturn(mockAttachmentDTO);

        // When
        AttachmentDTO result = attachmentService.saveAttachment(type, mockAttachmentRequest);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(mockAttachmentDTO, result);
        Mockito.verify(dcTransferOrderRepository).findByDcTransferOrderID(mockAttachmentRequest.getRefId().intValue());
        Mockito.verify(fileSevices).saveAttachment(ArgumentMatchers.eq("DC001"), ArgumentMatchers.isNull(), ArgumentMatchers.eq(312L), ArgumentMatchers.eq(Status.CREATED), ArgumentMatchers.eq(mockAttachmentRequest));
    }

    @Test
    void saveAttachment_Type4_Success() {
        // Given
        Integer type = 4;
        RrReturnReceipt returnReceipt = new RrReturnReceipt();
        returnReceipt.setCode("RETURN001");

        Mockito.when(rrReturnReceiptRepository.findByIdAndDeleted(mockAttachmentRequest.getRefId().intValue(), 0))
                .thenReturn(Optional.of(returnReceipt));
        Mockito.when(fileSevices.saveAttachment(ArgumentMatchers.eq("RETURN001"), ArgumentMatchers.isNull(), ArgumentMatchers.eq(313L), ArgumentMatchers.eq(Status.CREATED), ArgumentMatchers.eq(mockAttachmentRequest)))
                .thenReturn(mockAttachmentDTO);

        // When
        AttachmentDTO result = attachmentService.saveAttachment(type, mockAttachmentRequest);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(mockAttachmentDTO, result);
        Mockito.verify(rrReturnReceiptRepository).findByIdAndDeleted(mockAttachmentRequest.getRefId().intValue(), 0);
        Mockito.verify(fileSevices).saveAttachment(ArgumentMatchers.eq("RETURN001"), ArgumentMatchers.isNull(), ArgumentMatchers.eq(313L), ArgumentMatchers.eq(Status.CREATED), ArgumentMatchers.eq(mockAttachmentRequest));
    }

    @Test
    void saveAttachment_Type1_RecordNotFound() {
        // Given
        Integer type = 1;

        Mockito.when(goodsReceiptNoteRepository.findByGoodsReceiptNoteIdAndDeleted(mockAttachmentRequest.getRefId().intValue(), 0))
                .thenReturn(Optional.empty());

        // When & Then
        ApplicationException exception = Assertions.assertThrows(ApplicationException.class,
                () -> attachmentService.saveAttachment(type, mockAttachmentRequest));

        Assertions.assertEquals(I18n.RECORD_NOT_EXITS, exception.getMessage());
        Mockito.verify(goodsReceiptNoteRepository).findByGoodsReceiptNoteIdAndDeleted(mockAttachmentRequest.getRefId().intValue(), 0);
    }

    @Test
    void saveAttachment_Type2_RecordNotFound() {
        // Given
        Integer type = 2;

        Mockito.when(transferOrderRepository.findByTransferOrderIdAndDeleted(mockAttachmentRequest.getRefId().intValue(), 0))
                .thenReturn(Optional.empty());

        // When & Then
        ApplicationException exception = Assertions.assertThrows(ApplicationException.class,
                () -> attachmentService.saveAttachment(type, mockAttachmentRequest));

        Assertions.assertEquals(I18n.RECORD_NOT_EXITS, exception.getMessage());
        Mockito.verify(transferOrderRepository).findByTransferOrderIdAndDeleted(mockAttachmentRequest.getRefId().intValue(), 0);
    }

    @Test
    void saveAttachment_Type3_RecordNotFound() {
        // Given
        Integer type = 3;

        Mockito.when(dcTransferOrderRepository.findByDcTransferOrderID(mockAttachmentRequest.getRefId().intValue()))
                .thenReturn(null);

        // When & Then
        ApplicationException exception = Assertions.assertThrows(ApplicationException.class,
                () -> attachmentService.saveAttachment(type, mockAttachmentRequest));

        Assertions.assertEquals(I18n.RECORD_NOT_EXITS, exception.getMessage());
        Mockito.verify(dcTransferOrderRepository).findByDcTransferOrderID(mockAttachmentRequest.getRefId().intValue());
    }

    @Test
    void saveAttachment_Type4_RecordNotFound() {
        // Given
        Integer type = 4;

        Mockito.when(rrReturnReceiptRepository.findByIdAndDeleted(mockAttachmentRequest.getRefId().intValue(), 0))
                .thenReturn(Optional.empty());

        // When & Then
        ApplicationException exception = Assertions.assertThrows(ApplicationException.class,
                () -> attachmentService.saveAttachment(type, mockAttachmentRequest));

        Assertions.assertEquals(I18n.RECORD_NOT_EXITS, exception.getMessage());
        Mockito.verify(rrReturnReceiptRepository).findByIdAndDeleted(mockAttachmentRequest.getRefId().intValue(), 0);
    }

    @Test
    void saveAttachment_Type5_RecordNotFound() {
        // Given
        Integer type = 5;

        Mockito.when(commodityTypeCategoryRepository.findByCommodityTypeCategoryIdAndDeleted(Math.toIntExact(mockAttachmentRequest.getRefId()), 0))
                .thenReturn(Optional.empty());

        // When & Then
        ApplicationException exception = Assertions.assertThrows(ApplicationException.class,
                () -> attachmentService.saveAttachment(type, mockAttachmentRequest));

        Assertions.assertEquals(I18n.RECORD_NOT_EXITS, exception.getMessage());
        Mockito.verify(commodityTypeCategoryRepository).findByCommodityTypeCategoryIdAndDeleted(Math.toIntExact(mockAttachmentRequest.getRefId()), 0);
    }

    @Test
    void saveAttachment_Type3_InvalidStatus_ShouldThrowException() {
        // Given
        Integer type = 3;
        TransferDCTransferOrder dcTransferOrder = new TransferDCTransferOrder();
        dcTransferOrder.setCode("DC001");
        dcTransferOrder.setDeleted(0);
        dcTransferOrder.setStatus(2); // Invalid status

        Mockito.when(dcTransferOrderRepository.findByDcTransferOrderID(mockAttachmentRequest.getRefId().intValue()))
                .thenReturn(dcTransferOrder);

        // When & Then
        ApplicationException exception = Assertions.assertThrows(ApplicationException.class,
                () -> attachmentService.saveAttachment(type, mockAttachmentRequest));

        Assertions.assertEquals(I18n.RECORD_NOT_EXITS, exception.getMessage());
        Mockito.verify(dcTransferOrderRepository).findByDcTransferOrderID(mockAttachmentRequest.getRefId().intValue());
    }

    @Test
    void saveAttachment_InvalidType_ShouldThrowException() {
        // Given
        Integer type = 999; // Invalid type

        // When & Then
        ApplicationException exception = Assertions.assertThrows(ApplicationException.class,
                () -> attachmentService.saveAttachment(type, mockAttachmentRequest));

        Assertions.assertEquals(I18n.COMMON_ERROR_SERVER_ERROR, exception.getMessage());
    }

    @Test
    void saveAttachment_GeneralException_ShouldThrowServerError() {
        // Given
        Integer type = 1;

        Mockito.when(goodsReceiptNoteRepository.findByGoodsReceiptNoteIdAndDeleted(mockAttachmentRequest.getRefId().intValue(), 0))
                .thenThrow(new RuntimeException("Database error"));

        // When & Then
        ApplicationException exception = Assertions.assertThrows(ApplicationException.class,
                () -> attachmentService.saveAttachment(type, mockAttachmentRequest));

        Assertions.assertEquals(I18n.COMMON_ERROR_SERVER_ERROR, exception.getMessage());
        Mockito.verify(goodsReceiptNoteRepository).findByGoodsReceiptNoteIdAndDeleted(mockAttachmentRequest.getRefId().intValue(), 0);
    }

    @Test
    void deleteAttachment_RecordNotFound() {
        // Given
        Long attachmentId = 1L;

        Mockito.when(attachmentRepository.findById(attachmentId))
                .thenReturn(Optional.empty());

        // When & Then
        ApplicationException exception = Assertions.assertThrows(ApplicationException.class,
                () -> attachmentService.deleteAttachment(attachmentId));

        Assertions.assertEquals(I18n.RECORD_NOT_EXITS, exception.getMessage());
        Mockito.verify(attachmentRepository).findById(attachmentId);
    }

    @Test
    void deleteAttachment_HandoverRecord_ShouldThrowException() {
        // Given
        Long attachmentId = 1L;
        WhAttachmentEntity handoverAttachment = new WhAttachmentEntity();
        handoverAttachment.setType(AttachmentType.HANDOVER_RECORD);
        handoverAttachment.setDeleted(0);

        Mockito.when(attachmentRepository.findById(attachmentId))
                .thenReturn(Optional.of(handoverAttachment));

        // When & Then
        ApplicationException exception = Assertions.assertThrows(ApplicationException.class,
                () -> attachmentService.deleteAttachment(attachmentId));

        Assertions.assertEquals("Không thể xóa biên bản ban giao", exception.getMessage());
        Mockito.verify(attachmentRepository).findById(attachmentId);
    }

    @Test
    void deleteAttachment_SystemFile_ShouldThrowException() {
        // Given
        Long attachmentId = 1L;
        WhAttachmentEntity systemFileAttachment = new WhAttachmentEntity();
        systemFileAttachment.setType(AttachmentType.SUPPLEMENTARY_DOCUMENT);
        systemFileAttachment.setStatus(Status.SYSTEM_FILE.getValue());
        systemFileAttachment.setDeleted(0);

        Mockito.when(attachmentRepository.findById(attachmentId))
                .thenReturn(Optional.of(systemFileAttachment));

        // When & Then
        ApplicationException exception = Assertions.assertThrows(ApplicationException.class,
                () -> attachmentService.deleteAttachment(attachmentId));

        Assertions.assertEquals("Không thể xóa tài liệu được sinh ra từ hệ thống", exception.getMessage());
        Mockito.verify(attachmentRepository).findById(attachmentId);
    }

    @Test
    void deleteAttachment_WithNullCode_ShouldSuccess() {
        // Given
        Long attachmentId = 1L;
        WhAttachmentEntity attachment = new WhAttachmentEntity();
        attachment.setType(AttachmentType.SUPPLEMENTARY_DOCUMENT);
        attachment.setStatus(Status.CREATED.getValue());
        attachment.setCode(null); // Code is null
        attachment.setRefId(1);
        attachment.setDeleted(0);

        Mockito.when(attachmentRepository.findById(attachmentId))
                .thenReturn(Optional.of(attachment));

        // When
        attachmentService.deleteAttachment(attachmentId);

        // Then
        Mockito.verify(attachmentRepository).save(attachment);
        Assertions.assertEquals(1, attachment.getDeleted());
    }

    @Test
    void deleteAttachment_GeneralException_ShouldThrowServerError() {
        // Given
        Long attachmentId = 1L;

        Mockito.when(attachmentRepository.findById(attachmentId))
                .thenThrow(new RuntimeException("Database error"));

        // When & Then
        ApplicationException exception = Assertions.assertThrows(ApplicationException.class,
                () -> attachmentService.deleteAttachment(attachmentId));

        Assertions.assertEquals(I18n.COMMON_ERROR_SERVER_ERROR, exception.getMessage());
        Mockito.verify(attachmentRepository).findById(attachmentId);
    }

    @Test
    void downloadAttachment_Success() {
        // Given
        Long attachmentId = 1L;
        byte[] fileBytes = "file content".getBytes();

        Mockito.when(attachmentRepository.findByIdAndExistsInMainFlow(attachmentId))
                .thenReturn(Optional.of(mockAttachmentEntity));
        Mockito.when(fileSevices.downloadFileEcm(mockAttachmentEntity.getAdmAttachmentId()))
                .thenReturn(fileBytes);

        // When
        BaseResponseFile result = attachmentService.downloadAttachment(attachmentId);

        // Then
        Assertions.assertNotNull(result);
        Mockito.verify(attachmentRepository).findByIdAndExistsInMainFlow(attachmentId);
        Mockito.verify(fileSevices).downloadFileEcm(mockAttachmentEntity.getAdmAttachmentId());
    }

    @Test
    void downloadAttachment_RecordNotFound() {
        // Given
        Long attachmentId = 1L;

        Mockito.when(attachmentRepository.findByIdAndExistsInMainFlow(attachmentId))
                .thenReturn(Optional.empty());

        // When & Then
        ApplicationException exception = Assertions.assertThrows(ApplicationException.class,
                () -> attachmentService.downloadAttachment(attachmentId));

        Assertions.assertEquals("Không tìm thấy tệp đính kèm hoặc bản ghi chính đã bị xóa", exception.getMessage());
        Mockito.verify(attachmentRepository).findByIdAndExistsInMainFlow(attachmentId);
    }

    @Test
    void checkExistFileName_Success_FileExists() {
        // Given
        FileNameRequest request = new FileNameRequest();
        request.setFileName("test.txt");
        request.setCode("GRN001");

        Mockito.when(attachmentRepository.countByFileNameAndCodeAndDeleted("test.txt", "GRN001", 0))
                .thenReturn(1L);

        // When
        Boolean result = attachmentService.checkExistFileName(request);

        // Then
        Assertions.assertTrue(result);
        Mockito.verify(attachmentRepository).countByFileNameAndCodeAndDeleted("test.txt", "GRN001", 0);
    }

    @Test
    void checkExistFileName_FileNotExists() {
        // Given
        FileNameRequest request = new FileNameRequest();
        request.setFileName("nonexistent.txt");
        request.setCode("GRN001");

        Mockito.when(attachmentRepository.countByFileNameAndCodeAndDeleted("nonexistent.txt", "GRN001", 0))
                .thenReturn(0L);

        // When
        Boolean result = attachmentService.checkExistFileName(request);

        // Then
        Assertions.assertFalse(result);
        Mockito.verify(attachmentRepository).countByFileNameAndCodeAndDeleted("nonexistent.txt", "GRN001", 0);
    }

    @Test
    void checkExistFileName_BlankFileName_ShouldReturnFalse() {
        // Given
        FileNameRequest request = new FileNameRequest();
        request.setFileName("   ");
        request.setCode("GRN001");

        // When
        Boolean result = attachmentService.checkExistFileName(request);

        // Then
        Assertions.assertFalse(result);
        Mockito.verify(attachmentRepository, Mockito.never()).countByFileNameAndCodeAndDeleted(ArgumentMatchers.anyString(), ArgumentMatchers.anyString(), ArgumentMatchers.anyInt());
    }

    @Test
    void checkExistFileName_NullFileName_ShouldReturnFalse() {
        // Given
        FileNameRequest request = new FileNameRequest();
        request.setFileName(null);
        request.setCode("GRN001");

        // When
        Boolean result = attachmentService.checkExistFileName(request);

        // Then
        Assertions.assertFalse(result);
        Mockito.verify(attachmentRepository, Mockito.never()).countByFileNameAndCodeAndDeleted(ArgumentMatchers.anyString(), ArgumentMatchers.anyString(), ArgumentMatchers.anyInt());
    }

    @Test
    void checkExistFileName_Exception_ShouldReturnFalse() {
        // Given
        FileNameRequest request = new FileNameRequest();
        request.setFileName("test.txt");
        request.setCode("GRN001");

        Mockito.when(attachmentRepository.countByFileNameAndCodeAndDeleted("test.txt", "GRN001", 0))
                .thenThrow(new RuntimeException("Database error"));

        // When
        Boolean result = attachmentService.checkExistFileName(request);

        // Then
        Assertions.assertFalse(result);
        Mockito.verify(attachmentRepository).countByFileNameAndCodeAndDeleted("test.txt", "GRN001", 0);
    }


}