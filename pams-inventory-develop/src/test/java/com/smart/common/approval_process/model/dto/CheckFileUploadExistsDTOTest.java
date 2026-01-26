package com.smart.common.approval_process.model.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SimpleCheckFileUploadExistsDTOTest {

    @Test
    void testBasicFunctionality() {
        // Setup
        CheckFileUploadExistsDTO dto = new CheckFileUploadExistsDTO();

        // Test setter and getter
        dto.setUploadedPath("/test/path/document.pdf");
        assertEquals("/test/path/document.pdf", dto.getUploadedPath());

        // Test equals
        CheckFileUploadExistsDTO dto2 = new CheckFileUploadExistsDTO();
        dto2.setUploadedPath("/test/path/document.pdf");
        assertEquals(dto, dto2);

        // Test toString contains important information
        String toString = dto.toString();
        assertTrue(toString.contains("uploadedPath"));
        assertTrue(toString.contains("/test/path/document.pdf"));
    }

    @Test
    void testNullHandling() {
        CheckFileUploadExistsDTO dto = new CheckFileUploadExistsDTO();

        // Should be able to set null (validation will handle this separately)
        dto.setUploadedPath(null);
        assertNull(dto.getUploadedPath());
    }
}