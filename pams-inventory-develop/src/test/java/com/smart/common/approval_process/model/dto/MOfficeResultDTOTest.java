package com.smart.common.approval_process.model.dto;

import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class MOfficeResultDTOTest {

    @Test
    void testNoArgsConstructor() {
        MOfficeResultDTO dto = new MOfficeResultDTO();
        assertNotNull(dto);
        assertNull(dto.getRefId());
        assertNull(dto.getRefType());
        assertNull(dto.getApproveType());
        assertNull(dto.getApproveStatus());
        assertNull(dto.getApprover());
        assertNull(dto.getApprovedDate());
        assertNull(dto.getComment());
        assertNull(dto.getIdMO());
        assertNull(dto.getAttachmentIdSignature());
        assertNull(dto.getAttachmentSignature());
    }

    @Test
    void testAllArgsConstructor() {
        Date approvedDate = new Date();
        AdmAttachmentDTO attachment = AdmAttachmentDTO.builder().build();

        MOfficeResultDTO dto = new MOfficeResultDTO(
                123L, 1L, "APPROVE", 2L, "john.doe",
                approvedDate, "Approved comment", 456L, 789L, attachment
        );

        assertEquals(123L, dto.getRefId());
        assertEquals(1L, dto.getRefType());
        assertEquals("APPROVE", dto.getApproveType());
        assertEquals(2L, dto.getApproveStatus());
        assertEquals("john.doe", dto.getApprover());
        assertEquals(approvedDate, dto.getApprovedDate());
        assertEquals("Approved comment", dto.getComment());
        assertEquals(456L, dto.getIdMO());
        assertEquals(789L, dto.getAttachmentIdSignature());
        assertEquals(attachment, dto.getAttachmentSignature());
    }

    @Test
    void testBuilder() {
        Date approvedDate = new Date();

        MOfficeResultDTO dto = MOfficeResultDTO.builder()
                .refId(456L)
                .refType(2L)
                .approveType("REJECT")
                .approveStatus(3L)
                .approver("jane.smith")
                .approvedDate(approvedDate)
                .comment("Rejected comment")
                .idMO(789L)
                .attachmentIdSignature(999L)
                .build();

        assertEquals(456L, dto.getRefId());
        assertEquals(2L, dto.getRefType());
        assertEquals("REJECT", dto.getApproveType());
        assertEquals(3L, dto.getApproveStatus());
        assertEquals("jane.smith", dto.getApprover());
        assertEquals(approvedDate, dto.getApprovedDate());
        assertEquals("Rejected comment", dto.getComment());
        assertEquals(789L, dto.getIdMO());
        assertEquals(999L, dto.getAttachmentIdSignature());
        assertNull(dto.getAttachmentSignature());
    }

    @Test
    void testBuilderWithAllFields() {
        Date approvedDate = new Date();
        AdmAttachmentDTO attachment = AdmAttachmentDTO.builder().build();

        MOfficeResultDTO dto = MOfficeResultDTO.builder()
                .refId(111L)
                .refType(3L)
                .approveType("REVIEW")
                .approveStatus(1L)
                .approver("reviewer@company.com")
                .approvedDate(approvedDate)
                .comment("Needs review")
                .idMO(222L)
                .attachmentIdSignature(333L)
                .attachmentSignature(attachment)
                .build();

        assertEquals(111L, dto.getRefId());
        assertEquals(3L, dto.getRefType());
        assertEquals("REVIEW", dto.getApproveType());
        assertEquals(1L, dto.getApproveStatus());
        assertEquals("reviewer@company.com", dto.getApprover());
        assertEquals(approvedDate, dto.getApprovedDate());
        assertEquals("Needs review", dto.getComment());
        assertEquals(222L, dto.getIdMO());
        assertEquals(333L, dto.getAttachmentIdSignature());
        assertEquals(attachment, dto.getAttachmentSignature());
    }

    @Test
    void testSettersAndGetters() {
        MOfficeResultDTO dto = new MOfficeResultDTO();
        Date approvedDate = new Date();
        AdmAttachmentDTO attachment = AdmAttachmentDTO.builder().build();

        dto.setRefId(444L);
        dto.setRefType(4L);
        dto.setApproveType("FINAL_APPROVE");
        dto.setApproveStatus(4L);
        dto.setApprover("final.approver");
        dto.setApprovedDate(approvedDate);
        dto.setComment("Final approval");
        dto.setIdMO(666L);
        dto.setAttachmentIdSignature(777L);
        dto.setAttachmentSignature(attachment);

        assertEquals(444L, dto.getRefId());
        assertEquals(4L, dto.getRefType());
        assertEquals("FINAL_APPROVE", dto.getApproveType());
        assertEquals(4L, dto.getApproveStatus());
        assertEquals("final.approver", dto.getApprover());
        assertEquals(approvedDate, dto.getApprovedDate());
        assertEquals("Final approval", dto.getComment());
        assertEquals(666L, dto.getIdMO());
        assertEquals(777L, dto.getAttachmentIdSignature());
        assertEquals(attachment, dto.getAttachmentSignature());
    }

    @Test
    void testNullValues() {
        MOfficeResultDTO dto = new MOfficeResultDTO();

        dto.setRefId(null);
        dto.setRefType(null);
        dto.setApproveType(null);
        dto.setApproveStatus(null);
        dto.setApprover(null);
        dto.setApprovedDate(null);
        dto.setComment(null);
        dto.setIdMO(null);
        dto.setAttachmentIdSignature(null);
        dto.setAttachmentSignature(null);

        assertNull(dto.getRefId());
        assertNull(dto.getRefType());
        assertNull(dto.getApproveType());
        assertNull(dto.getApproveStatus());
        assertNull(dto.getApprover());
        assertNull(dto.getApprovedDate());
        assertNull(dto.getComment());
        assertNull(dto.getIdMO());
        assertNull(dto.getAttachmentIdSignature());
        assertNull(dto.getAttachmentSignature());
    }

    @Test
    void testEmptyStrings() {
        MOfficeResultDTO dto = new MOfficeResultDTO();

        dto.setApproveType("");
        dto.setApprover("");
        dto.setComment("");

        assertEquals("", dto.getApproveType());
        assertEquals("", dto.getApprover());
        assertEquals("", dto.getComment());
    }

    @Test
    void testEqualsAndHashCode() {
        Date date1 = new Date();
        Date date2 = new Date(date1.getTime() + 1000);

        MOfficeResultDTO dto1 = MOfficeResultDTO.builder()
                .refId(100L)
                .refType(1L)
                .approveType("APPROVE")
                .approveStatus(2L)
                .approver("user1")
                .approvedDate(date1)
                .comment("comment1")
                .idMO(200L)
                .attachmentIdSignature(300L)
                .build();

        MOfficeResultDTO dto2 = MOfficeResultDTO.builder()
                .refId(100L)
                .refType(1L)
                .approveType("APPROVE")
                .approveStatus(2L)
                .approver("user1")
                .approvedDate(date1)
                .comment("comment1")
                .idMO(200L)
                .attachmentIdSignature(300L)
                .build();

        MOfficeResultDTO dto3 = MOfficeResultDTO.builder()
                .refId(101L)
                .refType(2L)
                .approveType("REJECT")
                .approveStatus(3L)
                .approver("user2")
                .approvedDate(date2)
                .comment("comment2")
                .idMO(201L)
                .attachmentIdSignature(301L)
                .build();

        assertEquals(dto1, dto2);
        assertNotEquals(dto1, dto3);
        assertEquals(dto1.hashCode(), dto2.hashCode());
    }

    @Test
    void testToString() {
        MOfficeResultDTO dto = MOfficeResultDTO.builder()
                .refId(999L)
                .refType(5L)
                .approveType("TEST")
                .approver("test.user")
                .comment("Test comment")
                .build();

        String toString = dto.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("999"));
        assertTrue(toString.contains("TEST"));
        assertTrue(toString.contains("test.user"));
        assertTrue(toString.contains("Test comment"));
    }

    @Test
    void testWithAttachmentSignature() {
        AdmAttachmentDTO attachment = AdmAttachmentDTO.builder().build();

        MOfficeResultDTO dto = MOfficeResultDTO.builder()
                .refId(777L)
                .attachmentSignature(attachment)
                .build();

        assertEquals(777L, dto.getRefId());
        assertNotNull(dto.getAttachmentSignature());
        assertEquals(attachment, dto.getAttachmentSignature());
    }

    @Test
    void testDifferentApproveTypes() {
        MOfficeResultDTO approveDto = MOfficeResultDTO.builder()
                .approveType("APPROVE")
                .approveStatus(2L)
                .build();

        MOfficeResultDTO rejectDto = MOfficeResultDTO.builder()
                .approveType("REJECT")
                .approveStatus(3L)
                .build();

        MOfficeResultDTO reviewDto = MOfficeResultDTO.builder()
                .approveType("REVIEW")
                .approveStatus(1L)
                .build();

        assertEquals("APPROVE", approveDto.getApproveType());
        assertEquals(2L, approveDto.getApproveStatus());
        assertEquals("REJECT", rejectDto.getApproveType());
        assertEquals(3L, rejectDto.getApproveStatus());
        assertEquals("REVIEW", reviewDto.getApproveType());
        assertEquals(1L, reviewDto.getApproveStatus());
    }

    @Test
    void testFieldUpdates() {
        MOfficeResultDTO dto = new MOfficeResultDTO();
        dto.setRefId(100L);
        dto.setApproveType("PENDING");

        // Update fields
        dto.setRefId(200L);
        dto.setApproveType("APPROVED");
        dto.setApproveStatus(2L);

        assertEquals(200L, dto.getRefId());
        assertEquals("APPROVED", dto.getApproveType());
        assertEquals(2L, dto.getApproveStatus());
    }

    @Test
    void testPartialData() {
        // Test with only required fields
        MOfficeResultDTO minimalDto = MOfficeResultDTO.builder()
                .refId(111L)
                .refType(1L)
                .build();

        assertEquals(111L, minimalDto.getRefId());
        assertEquals(1L, minimalDto.getRefType());
        assertNull(minimalDto.getApproveType());
        assertNull(minimalDto.getApprover());
        assertNull(minimalDto.getComment());

        // Test with only approval data
        MOfficeResultDTO approvalDto = MOfficeResultDTO.builder()
                .approveType("APPROVE")
                .approver("approver@company.com")
                .comment("Looks good")
                .build();

        assertEquals("APPROVE", approvalDto.getApproveType());
        assertEquals("approver@company.com", approvalDto.getApprover());
        assertEquals("Looks good", approvalDto.getComment());
        assertNull(approvalDto.getRefId());
        assertNull(approvalDto.getRefType());
    }

    @Test
    void testWithNullAttachment() {
        MOfficeResultDTO dto = MOfficeResultDTO.builder()
                .refId(333L)
                .attachmentIdSignature(444L)
                .attachmentSignature(null)
                .build();

        assertEquals(333L, dto.getRefId());
        assertEquals(444L, dto.getAttachmentIdSignature());
        assertNull(dto.getAttachmentSignature());
    }

    @Test
    void testLongBoundaryValues() {
        MOfficeResultDTO dto = new MOfficeResultDTO();

        dto.setRefId(Long.MAX_VALUE);
        dto.setRefType(Long.MIN_VALUE);
        dto.setApproveStatus(Long.MAX_VALUE);
        dto.setIdMO(Long.MIN_VALUE);
        dto.setAttachmentIdSignature(Long.MAX_VALUE);

        assertEquals(Long.MAX_VALUE, dto.getRefId());
        assertEquals(Long.MIN_VALUE, dto.getRefType());
        assertEquals(Long.MAX_VALUE, dto.getApproveStatus());
        assertEquals(Long.MIN_VALUE, dto.getIdMO());
        assertEquals(Long.MAX_VALUE, dto.getAttachmentIdSignature());
    }

    @Test
    void testDateField() {
        Date now = new Date();
        MOfficeResultDTO dto = new MOfficeResultDTO();
        dto.setApprovedDate(now);

        assertEquals(now, dto.getApprovedDate());

        // Test with null date
        dto.setApprovedDate(null);
        assertNull(dto.getApprovedDate());
    }

    @Test
    void testCommentLength() {
        MOfficeResultDTO dto = new MOfficeResultDTO();

        // Test short comment
        dto.setComment("OK");
        assertEquals("OK", dto.getComment());

        // Test long comment
        String longComment = "This is a very long comment that might contain detailed explanations " +
                "about why the approval was granted or rejected with additional context.";
        dto.setComment(longComment);
        assertEquals(longComment, dto.getComment());

        // Test null comment
        dto.setComment(null);
        assertNull(dto.getComment());
    }

    @Test
    void testApproverFormats() {
        MOfficeResultDTO dto = new MOfficeResultDTO();

        // Test email format
        dto.setApprover("user@company.com");
        assertEquals("user@company.com", dto.getApprover());

        // Test username format
        dto.setApprover("john.doe");
        assertEquals("john.doe", dto.getApprover());

        // Test user ID format
        dto.setApprover("USER123");
        assertEquals("USER123", dto.getApprover());
    }

    @Test
    void testApproveStatusValues() {
        MOfficeResultDTO dto = new MOfficeResultDTO();

        // Test different status values
        dto.setApproveStatus(0L); // Pending
        assertEquals(0L, dto.getApproveStatus());

        dto.setApproveStatus(1L); // Approved
        assertEquals(1L, dto.getApproveStatus());

        dto.setApproveStatus(2L); // Rejected
        assertEquals(2L, dto.getApproveStatus());

        dto.setApproveStatus(3L); // Cancelled
        assertEquals(3L, dto.getApproveStatus());
    }

    @Test
    void testRefTypeValues() {
        MOfficeResultDTO dto = new MOfficeResultDTO();

        // Test different reference types
        dto.setRefType(1L); // Document
        assertEquals(1L, dto.getRefType());

        dto.setRefType(2L); // Request
        assertEquals(2L, dto.getRefType());

        dto.setRefType(3L); // Approval
        assertEquals(3L, dto.getRefType());
    }
}