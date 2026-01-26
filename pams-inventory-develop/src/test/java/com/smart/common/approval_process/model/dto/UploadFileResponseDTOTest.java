package com.smart.common.approval_process.model.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UploadFileResponseDTOTest {

    @Test
    void testNoArgsConstructor() {
        UploadFileResponseDTO dto = new UploadFileResponseDTO();
        assertNotNull(dto);
        assertNull(dto.getFileId());
        assertNull(dto.getFileName());
        assertNull(dto.getTransactionId());
    }

    @Test
    void testAllArgsConstructor() {
        UploadFileResponseDTO dto = new UploadFileResponseDTO("file123", "document.pdf", "trans456");

        assertEquals("file123", dto.getFileId());
        assertEquals("document.pdf", dto.getFileName());
        assertEquals("trans456", dto.getTransactionId());
    }

    @Test
    void testBuilder() {
        UploadFileResponseDTO dto = UploadFileResponseDTO.builder()
                .fileId("builder123")
                .fileName("report.docx")
                .transactionId("builderTrans")
                .build();

        assertEquals("builder123", dto.getFileId());
        assertEquals("report.docx", dto.getFileName());
        assertEquals("builderTrans", dto.getTransactionId());
    }

    @Test
    void testSettersAndGetters() {
        UploadFileResponseDTO dto = new UploadFileResponseDTO();

        dto.setFileId("setter123");
        dto.setFileName("invoice.pdf");
        dto.setTransactionId("setterTrans");

        assertEquals("setter123", dto.getFileId());
        assertEquals("invoice.pdf", dto.getFileName());
        assertEquals("setterTrans", dto.getTransactionId());
    }

    @Test
    void testNullValues() {
        UploadFileResponseDTO dto = new UploadFileResponseDTO();

        dto.setFileId(null);
        dto.setFileName(null);
        dto.setTransactionId(null);

        assertNull(dto.getFileId());
        assertNull(dto.getFileName());
        assertNull(dto.getTransactionId());
    }

    @Test
    void testEmptyStrings() {
        UploadFileResponseDTO dto = new UploadFileResponseDTO();

        dto.setFileId("");
        dto.setFileName("");
        dto.setTransactionId("");

        assertEquals("", dto.getFileId());
        assertEquals("", dto.getFileName());
        assertEquals("", dto.getTransactionId());
    }

    @Test
    void testEqualsAndHashCode() {
        UploadFileResponseDTO dto1 = new UploadFileResponseDTO("file1", "doc1.pdf", "trans1");
        UploadFileResponseDTO dto2 = new UploadFileResponseDTO("file1", "doc1.pdf", "trans1");
        UploadFileResponseDTO dto3 = new UploadFileResponseDTO("file2", "doc2.pdf", "trans2");

        assertEquals(dto1, dto2);
        assertNotEquals(dto1, dto3);
        assertEquals(dto1.hashCode(), dto2.hashCode());
    }

    @Test
    void testToString() {
        UploadFileResponseDTO dto = new UploadFileResponseDTO("test123", "test.pdf", "testTrans");

        String toString = dto.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("test123"));
        assertTrue(toString.contains("test.pdf"));
        assertTrue(toString.contains("testTrans"));
    }

    @Test
    void testPartialBuilder() {
        UploadFileResponseDTO dto = UploadFileResponseDTO.builder()
                .fileId("partial123")
                .build();

        assertEquals("partial123", dto.getFileId());
        assertNull(dto.getFileName());
        assertNull(dto.getTransactionId());
    }

    @Test
    void testFieldUpdates() {
        UploadFileResponseDTO dto = new UploadFileResponseDTO("old123", "old.pdf", "oldTrans");

        dto.setFileId("new123");
        dto.setFileName("new.pdf");
        dto.setTransactionId("newTrans");

        assertEquals("new123", dto.getFileId());
        assertEquals("new.pdf", dto.getFileName());
        assertEquals("newTrans", dto.getTransactionId());
    }

    @Test
    void testDifferentFileTypes() {
        UploadFileResponseDTO pdf = new UploadFileResponseDTO("pdf123", "document.pdf", "trans1");
        UploadFileResponseDTO jpg = new UploadFileResponseDTO("jpg123", "image.jpg", "trans2");
        UploadFileResponseDTO docx = new UploadFileResponseDTO("docx123", "report.docx", "trans3");

        assertEquals("document.pdf", pdf.getFileName());
        assertEquals("image.jpg", jpg.getFileName());
        assertEquals("report.docx", docx.getFileName());
    }

    @Test
    void testFileIdFormats() {
        UploadFileResponseDTO dto = new UploadFileResponseDTO();

        dto.setFileId("FILE-001");
        assertEquals("FILE-001", dto.getFileId());

        dto.setFileId("123e4567-e89b-12d3-a456-426614174000");
        assertEquals("123e4567-e89b-12d3-a456-426614174000", dto.getFileId());

        dto.setFileId("upload_2024_001");
        assertEquals("upload_2024_001", dto.getFileId());
    }

    @Test
    void testTransactionIdFormats() {
        UploadFileResponseDTO dto = new UploadFileResponseDTO();

        dto.setTransactionId("TRANS-001");
        assertEquals("TRANS-001", dto.getTransactionId());

        dto.setTransactionId("TXN-2024-001");
        assertEquals("TXN-2024-001", dto.getTransactionId());

        dto.setTransactionId("transaction_12345");
        assertEquals("transaction_12345", dto.getTransactionId());
    }

    @Test
    void testFileNameWithSpaces() {
        UploadFileResponseDTO dto = new UploadFileResponseDTO();

        dto.setFileName("My Document.pdf");
        assertEquals("My Document.pdf", dto.getFileName());

        dto.setFileName("Quarterly Report Q1 2024.docx");
        assertEquals("Quarterly Report Q1 2024.docx", dto.getFileName());
    }

    @Test
    void testFileNameWithSpecialCharacters() {
        UploadFileResponseDTO dto = new UploadFileResponseDTO();

        dto.setFileName("document_v1.2.pdf");
        assertEquals("document_v1.2.pdf", dto.getFileName());

        dto.setFileName("report-final_draft.docx");
        assertEquals("report-final_draft.docx", dto.getFileName());
    }

    @Test
    void testOnlyFileId() {
        UploadFileResponseDTO dto = UploadFileResponseDTO.builder()
                .fileId("onlyFileId")
                .build();

        assertEquals("onlyFileId", dto.getFileId());
        assertNull(dto.getFileName());
        assertNull(dto.getTransactionId());
    }

    @Test
    void testOnlyFileName() {
        UploadFileResponseDTO dto = UploadFileResponseDTO.builder()
                .fileName("onlyFileName.pdf")
                .build();

        assertEquals("onlyFileName.pdf", dto.getFileName());
        assertNull(dto.getFileId());
        assertNull(dto.getTransactionId());
    }

    @Test
    void testOnlyTransactionId() {
        UploadFileResponseDTO dto = UploadFileResponseDTO.builder()
                .transactionId("onlyTrans")
                .build();

        assertEquals("onlyTrans", dto.getTransactionId());
        assertNull(dto.getFileId());
        assertNull(dto.getFileName());
    }
}