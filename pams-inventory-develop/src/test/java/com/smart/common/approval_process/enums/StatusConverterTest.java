package com.smart.common.approval_process.enums;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class StatusConverterTest {

    private final StatusConverter converter = new StatusConverter();

    @Test
    public void testConvertToDatabaseColumnNull() {
        Integer result = converter.convertToDatabaseColumn(null);
        assertNull(result);
    }

    @Test
    public void testConvertToDatabaseColumn() {
        if (Status.values().length == 0) {
            // No enum values to test, skip
            return;
        }
        Status status = Status.values()[0];
        Integer expected = status.getValue();
        Integer result = converter.convertToDatabaseColumn(status);
        assertEquals(expected, result);
    }

    @Test
    public void testConvertToEntityAttributeNull() {
        Status result = converter.convertToEntityAttribute(null);
        assertNull(result);
    }

    @Test
    public void testConvertToEntityAttribute() {
        if (Status.values().length == 0) {
            // No enum values to test, skip
            return;
        }
        Status expectedStatus = Status.values()[0];
        Integer value = expectedStatus.getValue();
        Status result = converter.convertToEntityAttribute(value);
        assertEquals(expectedStatus, result);
    }
}