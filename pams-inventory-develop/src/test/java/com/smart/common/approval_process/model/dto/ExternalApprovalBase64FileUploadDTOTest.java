package com.smart.common.approval_process.model.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExternalApprovalBase64FileUploadDTOTest {

    @Test
    void testNoArgsConstructor() {
        ExternalApprovalBase64FileUploadDTO dto = new ExternalApprovalBase64FileUploadDTO();
        assertNotNull(dto);
        assertNull(dto.getFileName());
        assertNull(dto.getContentType());
        assertNull(dto.getBase64FileContent());
        assertNull(dto.getOther());
    }

    @Test
    void testAllArgsConstructor() {
        ExternalApprovalBase64FileUploadDTO dto = new ExternalApprovalBase64FileUploadDTO(
                "document.pdf", "application/pdf", "base64content", false
        );

        assertEquals("document.pdf", dto.getFileName());
        assertEquals("application/pdf", dto.getContentType());
        assertEquals("base64content", dto.getBase64FileContent());
        assertFalse(dto.getOther());
    }

    @Test
    void testBuilder() {
        ExternalApprovalBase64FileUploadDTO dto = ExternalApprovalBase64FileUploadDTO.builder()
                .fileName("image.png")
                .contentType("image/png")
                .base64FileContent("base64data")
                .other(true)
                .build();

        assertEquals("image.png", dto.getFileName());
        assertEquals("image/png", dto.getContentType());
        assertEquals("base64data", dto.getBase64FileContent());
        assertTrue(dto.getOther());
    }

    @Test
    void testSettersAndGetters() {
        ExternalApprovalBase64FileUploadDTO dto = new ExternalApprovalBase64FileUploadDTO();

        dto.setFileName("test.txt");
        dto.setContentType("text/plain");
        dto.setBase64FileContent("testcontent");
        dto.setOther(false);

        assertEquals("test.txt", dto.getFileName());
        assertEquals("text/plain", dto.getContentType());
        assertEquals("testcontent", dto.getBase64FileContent());
        assertFalse(dto.getOther());
    }

    @Test
    void testBooleanField() {
        ExternalApprovalBase64FileUploadDTO dto = new ExternalApprovalBase64FileUploadDTO();

        dto.setOther(true);
        assertTrue(dto.getOther());

        dto.setOther(false);
        assertFalse(dto.getOther());

        dto.setOther(null);
        assertNull(dto.getOther());
    }
}