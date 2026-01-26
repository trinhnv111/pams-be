package com.smart.common.approval_process.model.dto;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MailRequestDTOTest {

    @Test
    void testNoArgsConstructor() {
        MailRequestDTO dto = new MailRequestDTO();
        assertNotNull(dto);
        assertNull(dto.getRequestedRefId());
        assertNull(dto.getLink());
        assertNull(dto.getEmailTemplateCode());
        assertNull(dto.getMailUser());
        assertNull(dto.getMailPassword());
        assertNull(dto.getToAddress());
        assertNull(dto.getCcAddress());
        assertNull(dto.getBccAddress());
        assertNull(dto.getNotiLink());
        assertNull(dto.getSubject());
        assertNull(dto.getContent());
        assertNull(dto.getShortContent());
        assertNull(dto.getImage());
        assertNull(dto.getParams());
        assertNull(dto.getBase64files());
        assertNull(dto.getUploadedFilesId());
    }

    @Test
    void testAllArgsConstructor() {
        Map<String, String> params = new HashMap<>();
        params.put("key1", "value1");

        List<CentralizedEmailBase64FileDTO> base64Files = Arrays.asList(
                CentralizedEmailBase64FileDTO.builder().filename("file1.pdf").build()
        );

        List<UploadFileResponseDTO> uploadedFiles = Arrays.asList(
                UploadFileResponseDTO.builder().fileId("123").build()
        );

        MailRequestDTO dto = new MailRequestDTO(
                "ref123", "http://link", "TEMPLATE_01", "user", "pass",
                "to@test.com", "cc@test.com", "bcc@test.com", "http://noti",
                "Test Subject", "Test Content", "Short Content", "image.jpg",
                params, base64Files, uploadedFiles
        );

        assertEquals("ref123", dto.getRequestedRefId());
        assertEquals("http://link", dto.getLink());
        assertEquals("TEMPLATE_01", dto.getEmailTemplateCode());
        assertEquals("user", dto.getMailUser());
        assertEquals("pass", dto.getMailPassword());
        assertEquals("to@test.com", dto.getToAddress());
        assertEquals("cc@test.com", dto.getCcAddress());
        assertEquals("bcc@test.com", dto.getBccAddress());
        assertEquals("http://noti", dto.getNotiLink());
        assertEquals("Test Subject", dto.getSubject());
        assertEquals("Test Content", dto.getContent());
        assertEquals("Short Content", dto.getShortContent());
        assertEquals("image.jpg", dto.getImage());
        assertEquals(params, dto.getParams());
        assertEquals(base64Files, dto.getBase64files());
        assertEquals(uploadedFiles, dto.getUploadedFilesId());
    }

    @Test
    void testBuilderWithAllFields() {
        Map<String, String> params = new HashMap<>();
        params.put("param1", "value1");

        List<CentralizedEmailBase64FileDTO> base64Files = Arrays.asList(
                CentralizedEmailBase64FileDTO.builder().filename("file1.pdf").build()
        );

        List<UploadFileResponseDTO> uploadedFiles = Arrays.asList(
                UploadFileResponseDTO.builder().fileId("file123").build()
        );

        MailRequestDTO dto = MailRequestDTO.builder()
                .requestedRefId("ref456")
                .link("http://example.com")
                .emailTemplateCode("TEMPLATE_02")
                .mailUser("testuser")
                .mailPassword("testpass")
                .toAddress("to@example.com")
                .ccAddress("cc@example.com")
                .bccAddress("bcc@example.com")
                .notiLink("http://notification.com")
                .subject("Test Subject")
                .content("Test Content")
                .shortContent("Short")
                .image("test.jpg")
                .params(params)
                .base64files(base64Files)
                .uploadedFilesId(uploadedFiles)
                .build();

        assertEquals("ref456", dto.getRequestedRefId());
        assertEquals("http://example.com", dto.getLink());
        assertEquals("TEMPLATE_02", dto.getEmailTemplateCode());
        assertEquals("testuser", dto.getMailUser());
        assertEquals("testpass", dto.getMailPassword());
        assertEquals("to@example.com", dto.getToAddress());
        assertEquals("cc@example.com", dto.getCcAddress());
        assertEquals("bcc@example.com", dto.getBccAddress());
        assertEquals("http://notification.com", dto.getNotiLink());
        assertEquals("Test Subject", dto.getSubject());
        assertEquals("Test Content", dto.getContent());
        assertEquals("Short", dto.getShortContent());
        assertEquals("test.jpg", dto.getImage());
        assertEquals(params, dto.getParams());
        assertEquals(base64Files, dto.getBase64files());
        assertEquals(uploadedFiles, dto.getUploadedFilesId());
    }

    @Test
    void testSettersAndGetters() {
        MailRequestDTO dto = new MailRequestDTO();

        // Set all fields
        dto.setRequestedRefId("ref789");
        dto.setLink("http://test.com");
        dto.setEmailTemplateCode("TEMPLATE_03");
        dto.setMailUser("mailuser");
        dto.setMailPassword("mailpass");
        dto.setToAddress("to@test.com");
        dto.setCcAddress("cc@test.com");
        dto.setBccAddress("bcc@test.com");
        dto.setNotiLink("http://noti.test.com");
        dto.setSubject("Setter Subject");
        dto.setContent("Setter Content");
        dto.setShortContent("Setter Short");
        dto.setImage("setter.jpg");

        Map<String, String> params = new HashMap<>();
        params.put("setterKey", "setterValue");
        dto.setParams(params);

        List<CentralizedEmailBase64FileDTO> base64Files = Arrays.asList(
                CentralizedEmailBase64FileDTO.builder().filename("setterFile.pdf").build()
        );
        dto.setBase64files(base64Files);

        List<UploadFileResponseDTO> uploadedFiles = Arrays.asList(
                UploadFileResponseDTO.builder().fileId("setterFileId").build()
        );
        dto.setUploadedFilesId(uploadedFiles);

        // Verify all fields
        assertEquals("ref789", dto.getRequestedRefId());
        assertEquals("http://test.com", dto.getLink());
        assertEquals("TEMPLATE_03", dto.getEmailTemplateCode());
        assertEquals("mailuser", dto.getMailUser());
        assertEquals("mailpass", dto.getMailPassword());
        assertEquals("to@test.com", dto.getToAddress());
        assertEquals("cc@test.com", dto.getCcAddress());
        assertEquals("bcc@test.com", dto.getBccAddress());
        assertEquals("http://noti.test.com", dto.getNotiLink());
        assertEquals("Setter Subject", dto.getSubject());
        assertEquals("Setter Content", dto.getContent());
        assertEquals("Setter Short", dto.getShortContent());
        assertEquals("setter.jpg", dto.getImage());
        assertEquals(params, dto.getParams());
        assertEquals(base64Files, dto.getBase64files());
        assertEquals(uploadedFiles, dto.getUploadedFilesId());
    }

    @Test
    void testNullAndEmptyCollections() {
        MailRequestDTO dto = new MailRequestDTO();

        dto.setRequestedRefId("ref999");
        dto.setParams(null);
        dto.setBase64files(null);
        dto.setUploadedFilesId(null);

        assertNull(dto.getParams());
        assertNull(dto.getBase64files());
        assertNull(dto.getUploadedFilesId());

        // Test empty collections
        dto.setParams(new HashMap<>());
        dto.setBase64files(Arrays.asList());
        dto.setUploadedFilesId(Arrays.asList());

        assertNotNull(dto.getParams());
        assertTrue(dto.getParams().isEmpty());
        assertNotNull(dto.getBase64files());
        assertTrue(dto.getBase64files().isEmpty());
        assertNotNull(dto.getUploadedFilesId());
        assertTrue(dto.getUploadedFilesId().isEmpty());
    }

    @Test
    void testEqualsAndHashCode() {
        MailRequestDTO dto1 = MailRequestDTO.builder()
                .requestedRefId("ref1")
                .emailTemplateCode("TEMPLATE_1")
                .build();

        MailRequestDTO dto2 = MailRequestDTO.builder()
                .requestedRefId("ref1")
                .emailTemplateCode("TEMPLATE_1")
                .build();

        MailRequestDTO dto3 = MailRequestDTO.builder()
                .requestedRefId("ref2")
                .emailTemplateCode("TEMPLATE_2")
                .build();

        assertEquals(dto1, dto2);
        assertNotEquals(dto1, dto3);
        assertEquals(dto1.hashCode(), dto2.hashCode());
    }

    @Test
    void testToString() {
        MailRequestDTO dto = MailRequestDTO.builder()
                .requestedRefId("ref123")
                .emailTemplateCode("TEMPLATE_01")
                .toAddress("test@example.com")
                .build();

        String toString = dto.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("ref123"));
        assertTrue(toString.contains("TEMPLATE_01"));
        assertTrue(toString.contains("test@example.com"));
    }

    @Test
    void testMultipleFiles() {
        List<CentralizedEmailBase64FileDTO> base64Files = Arrays.asList(
                CentralizedEmailBase64FileDTO.builder().filename("file1.pdf").build(),
                CentralizedEmailBase64FileDTO.builder().filename("file2.jpg").build(),
                CentralizedEmailBase64FileDTO.builder().filename("file3.docx").build()
        );

        List<UploadFileResponseDTO> uploadedFiles = Arrays.asList(
                UploadFileResponseDTO.builder().fileId("id1").fileName("upload1.pdf").build(),
                UploadFileResponseDTO.builder().fileId("id2").fileName("upload2.jpg").build()
        );

        MailRequestDTO dto = MailRequestDTO.builder()
                .base64files(base64Files)
                .uploadedFilesId(uploadedFiles)
                .build();

        assertEquals(3, dto.getBase64files().size());
        assertEquals(2, dto.getUploadedFilesId().size());
        assertEquals("file1.pdf", dto.getBase64files().get(0).getFilename());
        assertEquals("id1", dto.getUploadedFilesId().get(0).getFileId());
    }

    @Test
    void testMultipleEmailAddresses() {
        MailRequestDTO dto = MailRequestDTO.builder()
                .toAddress("user1@test.com,user2@test.com")
                .ccAddress("cc1@test.com;cc2@test.com")
                .bccAddress("bcc1@test.com bcc2@test.com")
                .build();

        assertEquals("user1@test.com,user2@test.com", dto.getToAddress());
        assertEquals("cc1@test.com;cc2@test.com", dto.getCcAddress());
        assertEquals("bcc1@test.com bcc2@test.com", dto.getBccAddress());
    }

    @Test
    void testComplexParams() {
        Map<String, String> params = new HashMap<>();
        params.put("userName", "John Doe");
        params.put("orderId", "ORD-12345");
        params.put("amount", "1000.50");
        params.put("date", "2024-01-15");

        MailRequestDTO dto = MailRequestDTO.builder()
                .params(params)
                .build();

        assertEquals(4, dto.getParams().size());
        assertEquals("John Doe", dto.getParams().get("userName"));
        assertEquals("ORD-12345", dto.getParams().get("orderId"));
        assertEquals("1000.50", dto.getParams().get("amount"));
        assertEquals("2024-01-15", dto.getParams().get("date"));
    }

    @Test
    void testPartialBuilder() {
        MailRequestDTO dto = MailRequestDTO.builder()
                .requestedRefId("partialRef")
                .emailTemplateCode("PARTIAL_TEMPLATE")
                .subject("Partial Subject")
                .build();

        assertEquals("partialRef", dto.getRequestedRefId());
        assertEquals("PARTIAL_TEMPLATE", dto.getEmailTemplateCode());
        assertEquals("Partial Subject", dto.getSubject());
        assertNull(dto.getLink());
        assertNull(dto.getMailUser());
        assertNull(dto.getToAddress());
    }

    @Test
    void testFieldUpdates() {
        MailRequestDTO dto = new MailRequestDTO();
        dto.setRequestedRefId("initialRef");
        dto.setSubject("Initial Subject");

        // Update fields
        dto.setRequestedRefId("updatedRef");
        dto.setSubject("Updated Subject");
        dto.setContent("Updated Content");

        assertEquals("updatedRef", dto.getRequestedRefId());
        assertEquals("Updated Subject", dto.getSubject());
        assertEquals("Updated Content", dto.getContent());
    }

    @Test
    void testEmptyStrings() {
        MailRequestDTO dto = new MailRequestDTO();
        dto.setRequestedRefId("");
        dto.setSubject("");
        dto.setContent("");
        dto.setShortContent("");

        assertEquals("", dto.getRequestedRefId());
        assertEquals("", dto.getSubject());
        assertEquals("", dto.getContent());
        assertEquals("", dto.getShortContent());
    }

    @Test
    void testOnlyRequiredFields() {
        MailRequestDTO dto = MailRequestDTO.builder()
                .requestedRefId("requiredRef")
                .emailTemplateCode("REQUIRED_TEMPLATE")
                .toAddress("required@test.com")
                .build();

        assertEquals("requiredRef", dto.getRequestedRefId());
        assertEquals("REQUIRED_TEMPLATE", dto.getEmailTemplateCode());
        assertEquals("required@test.com", dto.getToAddress());
        assertNull(dto.getCcAddress());
        assertNull(dto.getBccAddress());
        assertNull(dto.getSubject());
        assertNull(dto.getContent());
    }

    @Test
    void testWithOnlyFiles() {
        List<CentralizedEmailBase64FileDTO> base64Files = Arrays.asList(
                CentralizedEmailBase64FileDTO.builder().filename("onlyfile.pdf").build()
        );

        MailRequestDTO dto = MailRequestDTO.builder()
                .requestedRefId("fileOnlyRef")
                .base64files(base64Files)
                .build();

        assertEquals("fileOnlyRef", dto.getRequestedRefId());
        assertEquals(1, dto.getBase64files().size());
        assertEquals("onlyfile.pdf", dto.getBase64files().get(0).getFilename());
        assertNull(dto.getUploadedFilesId());
    }

    @Test
    void testWithOnlyUploadedFiles() {
        List<UploadFileResponseDTO> uploadedFiles = Arrays.asList(
                UploadFileResponseDTO.builder().fileId("uploadOnlyId").build()
        );

        MailRequestDTO dto = MailRequestDTO.builder()
                .requestedRefId("uploadOnlyRef")
                .uploadedFilesId(uploadedFiles)
                .build();

        assertEquals("uploadOnlyRef", dto.getRequestedRefId());
        assertEquals(1, dto.getUploadedFilesId().size());
        assertEquals("uploadOnlyId", dto.getUploadedFilesId().get(0).getFileId());
        assertNull(dto.getBase64files());
    }

    @Test
    void testWithBothFileTypes() {
        List<CentralizedEmailBase64FileDTO> base64Files = Arrays.asList(
                CentralizedEmailBase64FileDTO.builder().filename("base64file.pdf").build()
        );

        List<UploadFileResponseDTO> uploadedFiles = Arrays.asList(
                UploadFileResponseDTO.builder().fileId("uploadedId").build()
        );

        MailRequestDTO dto = MailRequestDTO.builder()
                .requestedRefId("bothFilesRef")
                .base64files(base64Files)
                .uploadedFilesId(uploadedFiles)
                .build();

        assertEquals("bothFilesRef", dto.getRequestedRefId());
        assertEquals(1, dto.getBase64files().size());
        assertEquals(1, dto.getUploadedFilesId().size());
        assertEquals("base64file.pdf", dto.getBase64files().get(0).getFilename());
        assertEquals("uploadedId", dto.getUploadedFilesId().get(0).getFileId());
    }
}