package com.smart.common.approval_process.model.request;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;

class MofficeResultsRequestTest {

    private static final Long REF_ID = 1L;
    private static final Long REF_TYPE = 2L;
    private static final String APPROVE_TYPE = "APPROVE";
    private static final Long APPROVE_STATUS = 1L;
    private static final String APPROVER = "approver";
    private static final Date APPROVED_DATE = new Date(123456789L);
    private static final String COMMENT = "Test comment";
    private static final Long ID_MO = 100L;

    @Test
    void testNoArgsConstructor() {
        MofficeResultsRequest request = new MofficeResultsRequest();
        assertNull(request.getRefId());
        assertNull(request.getRefType());
        assertNull(request.getApproveType());
        assertNull(request.getApproveStatus());
        assertNull(request.getApprover());
        assertNull(request.getApprovedDate());
        assertNull(request.getComment());
        assertNull(request.getIdMO());
    }

    @Test
    void testAllArgsConstructor() {
        MofficeResultsRequest request = new MofficeResultsRequest(
                REF_ID, REF_TYPE, APPROVE_TYPE, APPROVE_STATUS, APPROVER,
                APPROVED_DATE, COMMENT, ID_MO
        );
        assertEquals(REF_ID, request.getRefId());
        assertEquals(REF_TYPE, request.getRefType());
        assertEquals(APPROVE_TYPE, request.getApproveType());
        assertEquals(APPROVE_STATUS, request.getApproveStatus());
        assertEquals(APPROVER, request.getApprover());
        assertEquals(APPROVED_DATE, request.getApprovedDate());
        assertEquals(COMMENT, request.getComment());
        assertEquals(ID_MO, request.getIdMO());
    }

    @Test
    void testBuilder() {
        MofficeResultsRequest request = MofficeResultsRequest.builder()
                .refId(REF_ID)
                .refType(REF_TYPE)
                .approveType(APPROVE_TYPE)
                .approveStatus(APPROVE_STATUS)
                .approver(APPROVER)
                .approvedDate(APPROVED_DATE)
                .comment(COMMENT)
                .idMO(ID_MO)
                .build();

        assertEquals(REF_ID, request.getRefId());
        assertEquals(REF_TYPE, request.getRefType());
        assertEquals(APPROVE_TYPE, request.getApproveType());
        assertEquals(APPROVE_STATUS, request.getApproveStatus());
        assertEquals(APPROVER, request.getApprover());
        assertEquals(APPROVED_DATE, request.getApprovedDate());
        assertEquals(COMMENT, request.getComment());
        assertEquals(ID_MO, request.getIdMO());
    }

    @Test
    void testEqualsAndHashCode() {
        MofficeResultsRequest request1 = MofficeResultsRequest.builder()
                .refId(REF_ID)
                .refType(REF_TYPE)
                .approveType(APPROVE_TYPE)
                .approveStatus(APPROVE_STATUS)
                .build();

        MofficeResultsRequest request2 = MofficeResultsRequest.builder()
                .refId(REF_ID)
                .refType(REF_TYPE)
                .approveType(APPROVE_TYPE)
                .approveStatus(APPROVE_STATUS)
                .build();

        MofficeResultsRequest request3 = MofficeResultsRequest.builder()
                .refId(3L)
                .refType(REF_TYPE)
                .approveType(APPROVE_TYPE)
                .approveStatus(APPROVE_STATUS)
                .build();

        assertEquals(request1, request2);
        assertEquals(request1.hashCode(), request2.hashCode());
        assertNotEquals(request1, request3);
        assertNotEquals(request1.hashCode(), request3.hashCode());
    }

    @Test
    void testSetters() {
        MofficeResultsRequest request = new MofficeResultsRequest();
        request.setRefId(REF_ID);
        request.setRefType(REF_TYPE);
        request.setApproveType(APPROVE_TYPE);
        request.setApproveStatus(APPROVE_STATUS);
        request.setApprover(APPROVER);
        request.setApprovedDate(APPROVED_DATE);
        request.setComment(COMMENT);
        request.setIdMO(ID_MO);

        assertEquals(REF_ID, request.getRefId());
        assertEquals(REF_TYPE, request.getRefType());
        assertEquals(APPROVE_TYPE, request.getApproveType());
        assertEquals(APPROVE_STATUS, request.getApproveStatus());
        assertEquals(APPROVER, request.getApprover());
        assertEquals(APPROVED_DATE, request.getApprovedDate());
        assertEquals(COMMENT, request.getComment());
        assertEquals(ID_MO, request.getIdMO());
    }
}