package com.smart.common.approval_process.model.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;

class AdmAttachmentDTOTest {

    private static final Long ATTACHMENT_ID = 1L;
    private static final String FILE_NAME = "testFile.txt";
    private static final Long REF_ID = 100L;
    private static final Long REF_TYPE = 1L;
    private static final Long STATUS = 0L;
    private static final String DESCRIPTION = "Test description";
    private static final String CREATED_BY = "creator";
    private static final Date CREATED_DTG = new Date(123456789L);
    private static final String UPDATED_BY = "updater";
    private static final Date UPDATED_DTG = new Date(987654321L);
    private static final String REF_CODE = "REF001";
    private static final Long FILE_SIZE = 1024L;
    private static final String DISPLAY_NAME = "Test Display";
    private static final String CONTENT_TYPE = "text/plain";
    private static final String ECM_ITEM_ID = "ECM123";
    private static final String CUSTOMER_ID_CARD = "123456789";
    private static final Long STATUS_OCR = 1L;
    private static final String ID_REQUEST_OCR = "REQ_OCR_001";
    private static final String ID_RESPONSE_OCR = "RESP_OCR_001";
    private static final String ORIGINAL_ECM_ITEM_ID = "ORIG_ECM123";
    private static final String ATTACHMENT_TYPE = "PDF";

    @Test
    void testNoArgsConstructor() {
        AdmAttachmentDTO dto = new AdmAttachmentDTO();
        assertNull(dto.getAttachmentId());
        assertNull(dto.getFileName());
        assertNull(dto.getRefId());
        assertNull(dto.getRefType());
        assertNull(dto.getStatus());
        assertNull(dto.getDescription());
        assertNull(dto.getCreatedBy());
        assertNull(dto.getCreatedDtg());
        assertNull(dto.getUpdatedBy());
        assertNull(dto.getUpdatedDtg());
        assertNull(dto.getRefCode());
        assertNull(dto.getFileSize());
        assertNull(dto.getDisplayName());
        assertNull(dto.getContentType());
        assertNull(dto.getEcmItemId());
        assertNull(dto.getCustomerIdCard());
        assertNull(dto.getStatusOcr());
        assertNull(dto.getIdRequestOcr());
        assertNull(dto.getIdResponseOcr());
        assertNull(dto.getOriginalEcmItemId());
        assertNull(dto.getAttachmentType());
    }

    @Test
    void testAllArgsConstructor() {
        AdmAttachmentDTO dto = new AdmAttachmentDTO(
                ATTACHMENT_ID, FILE_NAME, REF_ID, REF_TYPE, STATUS, DESCRIPTION,
                CREATED_BY, CREATED_DTG, UPDATED_BY, UPDATED_DTG, REF_CODE,
                FILE_SIZE, DISPLAY_NAME, CONTENT_TYPE, ECM_ITEM_ID, CUSTOMER_ID_CARD,
                STATUS_OCR, ID_REQUEST_OCR, ID_RESPONSE_OCR, ORIGINAL_ECM_ITEM_ID, ATTACHMENT_TYPE
        );

        assertEquals(ATTACHMENT_ID, dto.getAttachmentId());
        assertEquals(FILE_NAME, dto.getFileName());
        assertEquals(REF_ID, dto.getRefId());
        assertEquals(REF_TYPE, dto.getRefType());
        assertEquals(STATUS, dto.getStatus());
        assertEquals(DESCRIPTION, dto.getDescription());
        assertEquals(CREATED_BY, dto.getCreatedBy());
        assertEquals(CREATED_DTG, dto.getCreatedDtg());
        assertEquals(UPDATED_BY, dto.getUpdatedBy());
        assertEquals(UPDATED_DTG, dto.getUpdatedDtg());
        assertEquals(REF_CODE, dto.getRefCode());
        assertEquals(FILE_SIZE, dto.getFileSize());
        assertEquals(DISPLAY_NAME, dto.getDisplayName());
        assertEquals(CONTENT_TYPE, dto.getContentType());
        assertEquals(ECM_ITEM_ID, dto.getEcmItemId());
        assertEquals(CUSTOMER_ID_CARD, dto.getCustomerIdCard());
        assertEquals(STATUS_OCR, dto.getStatusOcr());
        assertEquals(ID_REQUEST_OCR, dto.getIdRequestOcr());
        assertEquals(ID_RESPONSE_OCR, dto.getIdResponseOcr());
        assertEquals(ORIGINAL_ECM_ITEM_ID, dto.getOriginalEcmItemId());
        assertEquals(ATTACHMENT_TYPE, dto.getAttachmentType());
    }

    @Test
    void testBuilder() {
        AdmAttachmentDTO dto = AdmAttachmentDTO.builder()
                .attachmentId(ATTACHMENT_ID)
                .fileName(FILE_NAME)
                .refId(REF_ID)
                .refType(REF_TYPE)
                .status(STATUS)
                .description(DESCRIPTION)
                .createdBy(CREATED_BY)
                .createdDtg(CREATED_DTG)
                .updatedBy(UPDATED_BY)
                .updatedDtg(UPDATED_DTG)
                .refCode(REF_CODE)
                .fileSize(FILE_SIZE)
                .displayName(DISPLAY_NAME)
                .contentType(CONTENT_TYPE)
                .ecmItemId(ECM_ITEM_ID)
                .customerIdCard(CUSTOMER_ID_CARD)
                .statusOcr(STATUS_OCR)
                .IdRequestOcr(ID_REQUEST_OCR)
                .IdResponseOcr(ID_RESPONSE_OCR)
                .originalEcmItemId(ORIGINAL_ECM_ITEM_ID)
                .attachmentType(ATTACHMENT_TYPE)
                .build();

        assertEquals(ATTACHMENT_ID, dto.getAttachmentId());
        assertEquals(FILE_NAME, dto.getFileName());
        assertEquals(REF_ID, dto.getRefId());
        assertEquals(REF_TYPE, dto.getRefType());
        assertEquals(STATUS, dto.getStatus());
        assertEquals(DESCRIPTION, dto.getDescription());
        assertEquals(CREATED_BY, dto.getCreatedBy());
        assertEquals(CREATED_DTG, dto.getCreatedDtg());
        assertEquals(UPDATED_BY, dto.getUpdatedBy());
        assertEquals(UPDATED_DTG, dto.getUpdatedDtg());
        assertEquals(REF_CODE, dto.getRefCode());
        assertEquals(FILE_SIZE, dto.getFileSize());
        assertEquals(DISPLAY_NAME, dto.getDisplayName());
        assertEquals(CONTENT_TYPE, dto.getContentType());
        assertEquals(ECM_ITEM_ID, dto.getEcmItemId());
        assertEquals(CUSTOMER_ID_CARD, dto.getCustomerIdCard());
        assertEquals(STATUS_OCR, dto.getStatusOcr());
        assertEquals(ID_REQUEST_OCR, dto.getIdRequestOcr());
        assertEquals(ID_RESPONSE_OCR, dto.getIdResponseOcr());
        assertEquals(ORIGINAL_ECM_ITEM_ID, dto.getOriginalEcmItemId());
        assertEquals(ATTACHMENT_TYPE, dto.getAttachmentType());
    }

    @Test
    void testEqualsAndHashCode() {
        AdmAttachmentDTO dto1 = AdmAttachmentDTO.builder()
                .attachmentId(ATTACHMENT_ID)
                .fileName(FILE_NAME)
                .build();

        AdmAttachmentDTO dto2 = AdmAttachmentDTO.builder()
                .attachmentId(ATTACHMENT_ID)
                .fileName(FILE_NAME)
                .build();

        AdmAttachmentDTO dto3 = AdmAttachmentDTO.builder()
                .attachmentId(2L)
                .fileName(FILE_NAME)
                .build();

        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertNotEquals(dto1, dto3);
        assertNotEquals(dto1.hashCode(), dto3.hashCode());
    }

    @Test
    void testSetters() {
        AdmAttachmentDTO dto = new AdmAttachmentDTO();
        dto.setAttachmentId(ATTACHMENT_ID);
        dto.setFileName(FILE_NAME);
        dto.setRefId(REF_ID);
        dto.setRefType(REF_TYPE);
        dto.setStatus(STATUS);
        dto.setDescription(DESCRIPTION);
        dto.setCreatedBy(CREATED_BY);
        dto.setCreatedDtg(CREATED_DTG);
        dto.setUpdatedBy(UPDATED_BY);
        dto.setUpdatedDtg(UPDATED_DTG);
        dto.setRefCode(REF_CODE);
        dto.setFileSize(FILE_SIZE);
        dto.setDisplayName(DISPLAY_NAME);
        dto.setContentType(CONTENT_TYPE);
        dto.setEcmItemId(ECM_ITEM_ID);
        dto.setCustomerIdCard(CUSTOMER_ID_CARD);
        dto.setStatusOcr(STATUS_OCR);
        dto.setIdRequestOcr(ID_REQUEST_OCR);
        dto.setIdResponseOcr(ID_RESPONSE_OCR);
        dto.setOriginalEcmItemId(ORIGINAL_ECM_ITEM_ID);
        dto.setAttachmentType(ATTACHMENT_TYPE);

        assertEquals(ATTACHMENT_ID, dto.getAttachmentId());
        assertEquals(FILE_NAME, dto.getFileName());
        assertEquals(REF_ID, dto.getRefId());
        assertEquals(REF_TYPE, dto.getRefType());
        assertEquals(STATUS, dto.getStatus());
        assertEquals(DESCRIPTION, dto.getDescription());
        assertEquals(CREATED_BY, dto.getCreatedBy());
        assertEquals(CREATED_DTG, dto.getCreatedDtg());
        assertEquals(UPDATED_BY, dto.getUpdatedBy());
        assertEquals(UPDATED_DTG, dto.getUpdatedDtg());
        assertEquals(REF_CODE, dto.getRefCode());
        assertEquals(FILE_SIZE, dto.getFileSize());
        assertEquals(DISPLAY_NAME, dto.getDisplayName());
        assertEquals(CONTENT_TYPE, dto.getContentType());
        assertEquals(ECM_ITEM_ID, dto.getEcmItemId());
        assertEquals(CUSTOMER_ID_CARD, dto.getCustomerIdCard());
        assertEquals(STATUS_OCR, dto.getStatusOcr());
        assertEquals(ID_REQUEST_OCR, dto.getIdRequestOcr());
        assertEquals(ID_RESPONSE_OCR, dto.getIdResponseOcr());
        assertEquals(ORIGINAL_ECM_ITEM_ID, dto.getOriginalEcmItemId());
        assertEquals(ATTACHMENT_TYPE, dto.getAttachmentType());
    }
}