package com.smart.common.approval_process.model.dto;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExternalApprovalRequestDTOTest {

    @Test
    void testNoArgsConstructor() {
        ExternalApprovalRequestDTO dto = new ExternalApprovalRequestDTO();
        assertNotNull(dto);
        assertNull(dto.getRefId());
        assertNull(dto.getRefType());
        assertNull(dto.getListApprover());
        assertNull(dto.getComment());
        assertNull(dto.getFiles());
    }

    @Test
    void testAllArgsConstructor() {
        List<String> approvers = Arrays.asList("user1", "user2");
        List<ExternalApprovalBase64FileUploadDTO> files = Arrays.asList(
                ExternalApprovalBase64FileUploadDTO.builder().fileName("file1.pdf").build()
        );

        ExternalApprovalRequestDTO dto = new ExternalApprovalRequestDTO(
                123L, 1L, approvers, "test comment", files
        );

        assertEquals(123L, dto.getRefId());
        assertEquals(1L, dto.getRefType());
        assertEquals(approvers, dto.getListApprover());
        assertEquals("test comment", dto.getComment());
        assertEquals(files, dto.getFiles());
    }

    @Test
    void testBuilder() {
        ExternalApprovalRequestDTO dto = ExternalApprovalRequestDTO.builder()
                .refId(456L)
                .refType(2L)
                .listApprover(Arrays.asList("approver1"))
                .comment("builder comment")
                .build();

        assertEquals(456L, dto.getRefId());
        assertEquals(2L, dto.getRefType());
        assertEquals(1, dto.getListApprover().size());
        assertEquals("builder comment", dto.getComment());
    }

    @Test
    void testSettersAndGetters() {
        ExternalApprovalRequestDTO dto = new ExternalApprovalRequestDTO();

        dto.setRefId(789L);
        dto.setRefType(3L);
        dto.setListApprover(Arrays.asList("userA", "userB"));
        dto.setComment("setter comment");

        assertEquals(789L, dto.getRefId());
        assertEquals(3L, dto.getRefType());
        assertEquals(2, dto.getListApprover().size());
        assertEquals("setter comment", dto.getComment());
    }

    @Test
    void testFilesList() {
        List<ExternalApprovalBase64FileUploadDTO> files = Arrays.asList(
                ExternalApprovalBase64FileUploadDTO.builder().fileName("doc1.pdf").build(),
                ExternalApprovalBase64FileUploadDTO.builder().fileName("doc2.pdf").build()
        );

        ExternalApprovalRequestDTO dto = new ExternalApprovalRequestDTO();
        dto.setFiles(files);

        assertEquals(2, dto.getFiles().size());
        assertEquals("doc1.pdf", dto.getFiles().get(0).getFileName());
        assertEquals("doc2.pdf", dto.getFiles().get(1).getFileName());
    }

    @Test
    void testNullLists() {
        ExternalApprovalRequestDTO dto = new ExternalApprovalRequestDTO();
        dto.setRefId(999L);
        dto.setRefType(4L);

        assertNull(dto.getListApprover());
        assertNull(dto.getFiles());
    }
}