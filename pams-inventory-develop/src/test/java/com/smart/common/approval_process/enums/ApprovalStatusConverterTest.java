package com.smart.common.approval_process.enums;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class ApprovalStatusConverterTest {

    private final ApprovalStatusConverter converter = new ApprovalStatusConverter();

    @Test
    public void testConvertToDatabaseColumnNull() {
        Integer result = converter.convertToDatabaseColumn(null);
        assertNull(result);
    }

    @Test
    public void testConvertToDatabaseColumnApproved() {
        Integer expected = 1; // Assuming APPROVED.getValue() == 1
        Integer result = converter.convertToDatabaseColumn(ApprovalStatus.APPROVED);
        assertEquals(expected, result);
    }

    @Test
    public void testConvertToEntityAttributeNull() {
        ApprovalStatus result = converter.convertToEntityAttribute(null);
        assertNull(result);
    }

    @Test
    public void testConvertToEntityAttributeApproved() {
        ApprovalStatus expected = ApprovalStatus.APPROVED;
        ApprovalStatus result = converter.convertToEntityAttribute(1); // Assuming fromValue(1) == APPROVED
        assertEquals(expected, result);
    }
}