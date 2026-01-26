package com.smart.common.approval_process.model.dto;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SendMailRequestDTOTest {

    @Test
    void testNoArgsConstructor() {
        SendMailRequestDTO dto = new SendMailRequestDTO();
        assertNotNull(dto);
        assertNull(dto.getEmailTemplateCode());
        assertNull(dto.getToAddress());
        assertNull(dto.getMailCC());
        assertNull(dto.getParams());
        assertNull(dto.getUploadedFilesId());
    }

    @Test
    void testAllArgsConstructor() {
        SendMailRequestDTO.Params params = new SendMailRequestDTO.Params("CODE123", "Base1", "100");
        List<SendMailRequestDTO.UploadedFile> uploadedFiles = Arrays.asList(
                new SendMailRequestDTO.UploadedFile("file1", "document.pdf", "trans123")
        );

        SendMailRequestDTO dto = new SendMailRequestDTO(
                "TEMPLATE_01", "to@test.com", "cc@test.com", params, uploadedFiles
        );

        assertEquals("TEMPLATE_01", dto.getEmailTemplateCode());
        assertEquals("to@test.com", dto.getToAddress());
        assertEquals("cc@test.com", dto.getMailCC());
        assertEquals(params, dto.getParams());
        assertEquals(uploadedFiles, dto.getUploadedFilesId());
    }

    @Test
    void testBuilder() {
        SendMailRequestDTO dto = SendMailRequestDTO.builder()
                .emailTemplateCode("TEMPLATE_02")
                .toAddress("user@example.com")
                .mailCC("cc@example.com")
                .build();

        assertEquals("TEMPLATE_02", dto.getEmailTemplateCode());
        assertEquals("user@example.com", dto.getToAddress());
        assertEquals("cc@example.com", dto.getMailCC());
        assertNull(dto.getParams());
        assertNull(dto.getUploadedFilesId());
    }

    @Test
    void testBuilderWithAllFields() {
        SendMailRequestDTO.Params params = SendMailRequestDTO.Params.builder()
                .Code("CODE456")
                .TransferBase("Base2")
                .DCQuantityTransfer("200")
                .build();

        List<SendMailRequestDTO.UploadedFile> uploadedFiles = Arrays.asList(
                SendMailRequestDTO.UploadedFile.builder()
                        .fileId("file123")
                        .fileName("report.pdf")
                        .transactionId("trans456")
                        .build()
        );

        SendMailRequestDTO dto = SendMailRequestDTO.builder()
                .emailTemplateCode("TEMPLATE_03")
                .toAddress("recipient@test.com")
                .mailCC("carbon@test.com")
                .params(params)
                .uploadedFilesId(uploadedFiles)
                .build();

        assertEquals("TEMPLATE_03", dto.getEmailTemplateCode());
        assertEquals("recipient@test.com", dto.getToAddress());
        assertEquals("carbon@test.com", dto.getMailCC());
        assertEquals(params, dto.getParams());
        assertEquals(uploadedFiles, dto.getUploadedFilesId());
    }

    @Test
    void testSettersAndGetters() {
        SendMailRequestDTO dto = new SendMailRequestDTO();
        SendMailRequestDTO.Params params = new SendMailRequestDTO.Params();
        params.setCode("SETTER_CODE");
        params.setTransferBase("Setter Base");
        params.setDCQuantityTransfer("300");

        List<SendMailRequestDTO.UploadedFile> uploadedFiles = Arrays.asList(
                new SendMailRequestDTO.UploadedFile("setterFile", "setter.pdf", "setterTrans")
        );

        dto.setEmailTemplateCode("SETTER_TEMPLATE");
        dto.setToAddress("setter@test.com");
        dto.setMailCC("settercc@test.com");
        dto.setParams(params);
        dto.setUploadedFilesId(uploadedFiles);

        assertEquals("SETTER_TEMPLATE", dto.getEmailTemplateCode());
        assertEquals("setter@test.com", dto.getToAddress());
        assertEquals("settercc@test.com", dto.getMailCC());
        assertEquals(params, dto.getParams());
        assertEquals(uploadedFiles, dto.getUploadedFilesId());
    }

    @Test
    void testParamsClass() {
        SendMailRequestDTO.Params params = new SendMailRequestDTO.Params();
        assertNotNull(params);
        assertNull(params.getCode());
        assertNull(params.getTransferBase());
        assertNull(params.getDCQuantityTransfer());

        params.setCode("PARAM_CODE");
        params.setTransferBase("Param Base");
        params.setDCQuantityTransfer("150");

        assertEquals("PARAM_CODE", params.getCode());
        assertEquals("Param Base", params.getTransferBase());
        assertEquals("150", params.getDCQuantityTransfer());

        // Test Params builder
        SendMailRequestDTO.Params builtParams = SendMailRequestDTO.Params.builder()
                .Code("BUILT_CODE")
                .TransferBase("Built Base")
                .DCQuantityTransfer("250")
                .build();

        assertEquals("BUILT_CODE", builtParams.getCode());
        assertEquals("Built Base", builtParams.getTransferBase());
        assertEquals("250", builtParams.getDCQuantityTransfer());

        // Test Params all args constructor
        SendMailRequestDTO.Params argsParams = new SendMailRequestDTO.Params("ARGS_CODE", "Args Base", "350");
        assertEquals("ARGS_CODE", argsParams.getCode());
        assertEquals("Args Base", argsParams.getTransferBase());
        assertEquals("350", argsParams.getDCQuantityTransfer());
    }

    @Test
    void testUploadedFileClass() {
        SendMailRequestDTO.UploadedFile file = new SendMailRequestDTO.UploadedFile();
        assertNotNull(file);
        assertNull(file.getFileId());
        assertNull(file.getFileName());
        assertNull(file.getTransactionId());

        file.setFileId("FILE_001");
        file.setFileName("document.docx");
        file.setTransactionId("TRANS_001");

        assertEquals("FILE_001", file.getFileId());
        assertEquals("document.docx", file.getFileName());
        assertEquals("TRANS_001", file.getTransactionId());

        // Test UploadedFile builder
        SendMailRequestDTO.UploadedFile builtFile = SendMailRequestDTO.UploadedFile.builder()
                .fileId("BUILT_FILE")
                .fileName("built.pdf")
                .transactionId("BUILT_TRANS")
                .build();

        assertEquals("BUILT_FILE", builtFile.getFileId());
        assertEquals("built.pdf", builtFile.getFileName());
        assertEquals("BUILT_TRANS", builtFile.getTransactionId());

        // Test UploadedFile all args constructor
        SendMailRequestDTO.UploadedFile argsFile = new SendMailRequestDTO.UploadedFile("ARGS_FILE", "args.xlsx", "ARGS_TRANS");
        assertEquals("ARGS_FILE", argsFile.getFileId());
        assertEquals("args.xlsx", argsFile.getFileName());
        assertEquals("ARGS_TRANS", argsFile.getTransactionId());
    }

    @Test
    void testMultipleUploadedFiles() {
        List<SendMailRequestDTO.UploadedFile> uploadedFiles = Arrays.asList(
                SendMailRequestDTO.UploadedFile.builder().fileId("file1").fileName("doc1.pdf").transactionId("trans1").build(),
                SendMailRequestDTO.UploadedFile.builder().fileId("file2").fileName("doc2.jpg").transactionId("trans2").build(),
                SendMailRequestDTO.UploadedFile.builder().fileId("file3").fileName("doc3.docx").transactionId("trans3").build()
        );

        SendMailRequestDTO dto = SendMailRequestDTO.builder()
                .emailTemplateCode("MULTI_FILE_TEMPLATE")
                .uploadedFilesId(uploadedFiles)
                .build();

        assertEquals(3, dto.getUploadedFilesId().size());
        assertEquals("file1", dto.getUploadedFilesId().get(0).getFileId());
        assertEquals("doc2.jpg", dto.getUploadedFilesId().get(1).getFileName());
        assertEquals("trans3", dto.getUploadedFilesId().get(2).getTransactionId());
    }

    @Test
    void testNullAndEmptyCollections() {
        SendMailRequestDTO dto = new SendMailRequestDTO();
        dto.setEmailTemplateCode("NULL_TEST");
        dto.setUploadedFilesId(null);

        assertNull(dto.getUploadedFilesId());

        dto.setUploadedFilesId(Arrays.asList());
        assertNotNull(dto.getUploadedFilesId());
        assertTrue(dto.getUploadedFilesId().isEmpty());
    }

    @Test
    void testEqualsAndHashCode() {
        SendMailRequestDTO.Params params1 = SendMailRequestDTO.Params.builder().Code("CODE1").build();
        SendMailRequestDTO.Params params2 = SendMailRequestDTO.Params.builder().Code("CODE1").build();

        SendMailRequestDTO dto1 = SendMailRequestDTO.builder()
                .emailTemplateCode("TEMPLATE_A")
                .toAddress("same@test.com")
                .params(params1)
                .build();

        SendMailRequestDTO dto2 = SendMailRequestDTO.builder()
                .emailTemplateCode("TEMPLATE_A")
                .toAddress("same@test.com")
                .params(params2)
                .build();

        SendMailRequestDTO dto3 = SendMailRequestDTO.builder()
                .emailTemplateCode("TEMPLATE_B")
                .toAddress("different@test.com")
                .build();

        assertEquals(dto1, dto2);
        assertNotEquals(dto1, dto3);
        assertEquals(dto1.hashCode(), dto2.hashCode());
    }

    @Test
    void testToString() {
        SendMailRequestDTO dto = SendMailRequestDTO.builder()
                .emailTemplateCode("TEST_TEMPLATE")
                .toAddress("test@example.com")
                .build();

        String toString = dto.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("TEST_TEMPLATE"));
        assertTrue(toString.contains("test@example.com"));
    }

    @Test
    void testPartialData() {
        // Test with only template and to address
        SendMailRequestDTO minimalDto = SendMailRequestDTO.builder()
                .emailTemplateCode("MINIMAL")
                .toAddress("minimal@test.com")
                .build();

        assertEquals("MINIMAL", minimalDto.getEmailTemplateCode());
        assertEquals("minimal@test.com", minimalDto.getToAddress());
        assertNull(minimalDto.getMailCC());
        assertNull(minimalDto.getParams());
        assertNull(minimalDto.getUploadedFilesId());

        // Test with only params
        SendMailRequestDTO.Params params = SendMailRequestDTO.Params.builder()
                .Code("PARAM_ONLY")
                .build();

        SendMailRequestDTO paramsOnlyDto = SendMailRequestDTO.builder()
                .params(params)
                .build();

        assertNotNull(paramsOnlyDto.getParams());
        assertEquals("PARAM_ONLY", paramsOnlyDto.getParams().getCode());
        assertNull(paramsOnlyDto.getEmailTemplateCode());
        assertNull(paramsOnlyDto.getToAddress());
    }

    @Test
    void testFieldUpdates() {
        SendMailRequestDTO dto = new SendMailRequestDTO();
        dto.setEmailTemplateCode("OLD_TEMPLATE");
        dto.setToAddress("old@test.com");

        // Update fields
        dto.setEmailTemplateCode("NEW_TEMPLATE");
        dto.setToAddress("new@test.com");
        dto.setMailCC("updated@test.com");

        assertEquals("NEW_TEMPLATE", dto.getEmailTemplateCode());
        assertEquals("new@test.com", dto.getToAddress());
        assertEquals("updated@test.com", dto.getMailCC());
    }

    @Test
    void testEmptyStrings() {
        SendMailRequestDTO dto = new SendMailRequestDTO();
        dto.setEmailTemplateCode("");
        dto.setToAddress("");
        dto.setMailCC("");

        assertEquals("", dto.getEmailTemplateCode());
        assertEquals("", dto.getToAddress());
        assertEquals("", dto.getMailCC());

        SendMailRequestDTO.Params params = new SendMailRequestDTO.Params();
        params.setCode("");
        params.setTransferBase("");
        params.setDCQuantityTransfer("");

        assertEquals("", params.getCode());
        assertEquals("", params.getTransferBase());
        assertEquals("", params.getDCQuantityTransfer());
    }

    @Test
    void testParamsFieldNames() {
        SendMailRequestDTO.Params params = new SendMailRequestDTO.Params("TEST_CODE", "TEST_BASE", "TEST_QTY");

        // Verify field names match the class definition
        assertEquals("TEST_CODE", params.getCode());
        assertEquals("TEST_BASE", params.getTransferBase());
        assertEquals("TEST_QTY", params.getDCQuantityTransfer());
    }

    @Test
    void testUploadedFileFieldNames() {
        SendMailRequestDTO.UploadedFile file = new SendMailRequestDTO.UploadedFile("TEST_ID", "TEST_NAME", "TEST_TRANS");

        // Verify field names match the class definition
        assertEquals("TEST_ID", file.getFileId());
        assertEquals("TEST_NAME", file.getFileName());
        assertEquals("TEST_TRANS", file.getTransactionId());
    }
}