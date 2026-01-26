package com.smart.common.approval_process.model.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CentralizedEmailBase64FileDTOTest {

    private static final String DATA = "SGVsbG8gV29ybGQ="; // Base64 for "Hello World"
    private static final String FILENAME = "test.txt";

    @Test
    void testNoArgsConstructor() {
        CentralizedEmailBase64FileDTO dto = new CentralizedEmailBase64FileDTO();
        assertNull(dto.getData());
        assertNull(dto.getFilename());
    }

    @Test
    void testAllArgsConstructor() {
        CentralizedEmailBase64FileDTO dto = new CentralizedEmailBase64FileDTO(DATA, FILENAME);
        assertEquals(DATA, dto.getData());
        assertEquals(FILENAME, dto.getFilename());
    }

    @Test
    void testBuilder() {
        CentralizedEmailBase64FileDTO dto = CentralizedEmailBase64FileDTO.builder()
                .data(DATA)
                .filename(FILENAME)
                .build();

        assertEquals(DATA, dto.getData());
        assertEquals(FILENAME, dto.getFilename());
    }

    @Test
    void testEqualsAndHashCode() {
        CentralizedEmailBase64FileDTO dto1 = CentralizedEmailBase64FileDTO.builder()
                .data(DATA)
                .filename(FILENAME)
                .build();

        CentralizedEmailBase64FileDTO dto2 = CentralizedEmailBase64FileDTO.builder()
                .data(DATA)
                .filename(FILENAME)
                .build();

        CentralizedEmailBase64FileDTO dto3 = CentralizedEmailBase64FileDTO.builder()
                .data("different")
                .filename(FILENAME)
                .build();

        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertNotEquals(dto1, dto3);
        assertNotEquals(dto1.hashCode(), dto3.hashCode());
    }

    @Test
    void testSetters() {
        CentralizedEmailBase64FileDTO dto = new CentralizedEmailBase64FileDTO();
        dto.setData(DATA);
        dto.setFilename(FILENAME);

        assertEquals(DATA, dto.getData());
        assertEquals(FILENAME, dto.getFilename());
    }
}