package com.smart.common.approval_process.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UploadFileDTOBuilderTest {

    private static final String FILE_NAME = "testFile.txt";
    private static final String CONTENT_TYPE = "text/plain";
    private static final byte[] ARRAY_BYTE = {1, 2, 3, 4, 5};

    @Test
    void testNoArgsConstructor() {
        UploadFileDTO dto = new UploadFileDTO();
        assertNull(dto.getFileName());
        assertNull(dto.getContentType());
        assertNull(dto.getArrayByte());
    }

    @Test
    void testAllArgsConstructor() {
        UploadFileDTO dto = new UploadFileDTO(FILE_NAME, CONTENT_TYPE, ARRAY_BYTE);
        assertEquals(FILE_NAME, dto.getFileName());
        assertEquals(CONTENT_TYPE, dto.getContentType());
        assertArrayEquals(ARRAY_BYTE, dto.getArrayByte());
    }

    @Test
    void testBuilder() {
        UploadFileDTO dto = UploadFileDTO.builder()
                .fileName(FILE_NAME)
                .contentType(CONTENT_TYPE)
                .arrayByte(ARRAY_BYTE)
                .build();

        assertEquals(FILE_NAME, dto.getFileName());
        assertEquals(CONTENT_TYPE, dto.getContentType());
        assertArrayEquals(ARRAY_BYTE, dto.getArrayByte());
    }

    @Test
    void testEqualsAndHashCode() {
        UploadFileDTO dto1 = UploadFileDTO.builder()
                .fileName(FILE_NAME)
                .contentType(CONTENT_TYPE)
                .arrayByte(ARRAY_BYTE)
                .build();

        UploadFileDTO dto2 = UploadFileDTO.builder()
                .fileName(FILE_NAME)
                .contentType(CONTENT_TYPE)
                .arrayByte(ARRAY_BYTE)
                .build();

        UploadFileDTO dto3 = UploadFileDTO.builder()
                .fileName("different.txt")
                .contentType(CONTENT_TYPE)
                .arrayByte(ARRAY_BYTE)
                .build();

        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertNotEquals(dto1, dto3);
        assertNotEquals(dto1.hashCode(), dto3.hashCode());
    }

    @Test
    void testSetters() {
        UploadFileDTO dto = new UploadFileDTO();
        dto.setFileName(FILE_NAME);
        dto.setContentType(CONTENT_TYPE);
        dto.setArrayByte(ARRAY_BYTE);

        assertEquals(FILE_NAME, dto.getFileName());
        assertEquals(CONTENT_TYPE, dto.getContentType());
        assertArrayEquals(ARRAY_BYTE, dto.getArrayByte());
    }
}