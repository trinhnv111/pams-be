package com.smart.common.approval_process.enums;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class BaseDTOTest {

    private ObjectMapper objectMapper;
    private LocalDateTime fixedDateTime;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        fixedDateTime = LocalDateTime.of(2023, 1, 1, 12, 0, 0);
    }

    @Test
    void testNoArgsConstructor() {
        BaseDTO dto = new BaseDTO();
        assertNull(dto.getDeleted());
        assertNull(dto.getVersion());
        assertNull(dto.getCreatedBy());
        assertNull(dto.getCreatedDTG());
        assertNull(dto.getUpdatedBy());
        assertNull(dto.getUpdatedDTG());
    }

    @Test
    void testBuilder() {
        BaseDTO dto = BaseDTO.builder()
                .deleted(1)
                .version(2)
                .createdBy("creator")
                .createdDTG(fixedDateTime)
                .updatedBy("updater")
                .updatedDTG(fixedDateTime)
                .build();

        assertEquals(1, dto.getDeleted());
        assertEquals(2, dto.getVersion());
        assertEquals("creator", dto.getCreatedBy());
        assertEquals(fixedDateTime, dto.getCreatedDTG());
        assertEquals("updater", dto.getUpdatedBy());
        assertEquals(fixedDateTime, dto.getUpdatedDTG());
    }

    @Test
    void testSerializationDeserialization() throws Exception {
        BaseDTO original = BaseDTO.builder()
                .deleted(1)
                .version(2)
                .createdBy("creator")
                .createdDTG(fixedDateTime)
                .updatedBy("updater")
                .updatedDTG(fixedDateTime)
                .build();

        String json = objectMapper.writeValueAsString(original);
        assertNotNull(json);
        assertTrue(json.contains("\"createdBy\":\"creator\""));
        assertFalse(json.contains("\"createdDTG\":\"2023-01-01T12:00:00\""));

        BaseDTO deserialized = objectMapper.readValue(json, BaseDTO.class);

        assertEquals(original.getDeleted(), deserialized.getDeleted());
        assertEquals(original.getVersion(), deserialized.getVersion());
        assertEquals(original.getCreatedBy(), deserialized.getCreatedBy());
        assertEquals(original.getCreatedDTG(), deserialized.getCreatedDTG());
        assertEquals(original.getUpdatedBy(), deserialized.getUpdatedBy());
        assertEquals(original.getUpdatedDTG(), deserialized.getUpdatedDTG());
    }

    @Test
    void testNullFieldsSerializationDeserialization() throws Exception {
        BaseDTO original = new BaseDTO();
        String json = objectMapper.writeValueAsString(original);
        assertNotNull(json);

        BaseDTO deserialized = objectMapper.readValue(json, BaseDTO.class);

        assertNull(deserialized.getDeleted());
        assertNull(deserialized.getVersion());
        assertNull(deserialized.getCreatedBy());
        assertNull(deserialized.getCreatedDTG());
        assertNull(deserialized.getUpdatedBy());
        assertNull(deserialized.getUpdatedDTG());
    }

    @Test
    void testEqualsAndHashCode() {
        BaseDTO dto1 = BaseDTO.builder()
                .deleted(1)
                .version(2)
                .createdBy("creator")
                .createdDTG(fixedDateTime)
                .updatedBy("updater")
                .updatedDTG(fixedDateTime)
                .build();

        BaseDTO dto2 = BaseDTO.builder()
                .deleted(1)
                .version(2)
                .createdBy("creator")
                .createdDTG(fixedDateTime)
                .updatedBy("updater")
                .updatedDTG(fixedDateTime)
                .build();

        BaseDTO dto3 = BaseDTO.builder()
                .deleted(3)
                .version(2)
                .createdBy("creator")
                .createdDTG(fixedDateTime)
                .updatedBy("updater")
                .updatedDTG(fixedDateTime)
                .build();

        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertNotEquals(dto1, dto3);
        assertNotEquals(dto1.hashCode(), dto3.hashCode());
    }
}