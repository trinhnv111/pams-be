package com.smart.common.approval_process.model.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TransferOrderEmailDTOTest {

    @Test
    void testNoArgsConstructor() {
        TransferOrderEmailDTO dto = new TransferOrderEmailDTO();
        assertNotNull(dto);
        assertNull(dto.getCode());
        assertNull(dto.getTransferBase());
        assertNull(dto.getDcQuantityTransfer());
    }

    @Test
    void testAllArgsConstructor() {
        TransferOrderEmailDTO dto = new TransferOrderEmailDTO("CODE123", "Base A", 100L);

        assertEquals("CODE123", dto.getCode());
        assertEquals("Base A", dto.getTransferBase());
        assertEquals(100L, dto.getDcQuantityTransfer());
    }

    @Test
    void testBuilder() {
        TransferOrderEmailDTO dto = TransferOrderEmailDTO.builder()
                .code("BUILDER_CODE")
                .transferBase("Builder Base")
                .dcQuantityTransfer(200L)
                .build();

        assertEquals("BUILDER_CODE", dto.getCode());
        assertEquals("Builder Base", dto.getTransferBase());
        assertEquals(200L, dto.getDcQuantityTransfer());
    }

    @Test
    void testSettersAndGetters() {
        TransferOrderEmailDTO dto = new TransferOrderEmailDTO();

        dto.setCode("SETTER_CODE");
        dto.setTransferBase("Setter Base");
        dto.setDcQuantityTransfer(300L);

        assertEquals("SETTER_CODE", dto.getCode());
        assertEquals("Setter Base", dto.getTransferBase());
        assertEquals(300L, dto.getDcQuantityTransfer());
    }

    @Test
    void testNullValues() {
        TransferOrderEmailDTO dto = new TransferOrderEmailDTO();

        dto.setCode(null);
        dto.setTransferBase(null);
        dto.setDcQuantityTransfer(null);

        assertNull(dto.getCode());
        assertNull(dto.getTransferBase());
        assertNull(dto.getDcQuantityTransfer());
    }

    @Test
    void testEmptyStrings() {
        TransferOrderEmailDTO dto = new TransferOrderEmailDTO();

        dto.setCode("");
        dto.setTransferBase("");

        assertEquals("", dto.getCode());
        assertEquals("", dto.getTransferBase());
    }

    @Test
    void testLongBoundaryValues() {
        TransferOrderEmailDTO dto = new TransferOrderEmailDTO();

        dto.setDcQuantityTransfer(Long.MAX_VALUE);
        assertEquals(Long.MAX_VALUE, dto.getDcQuantityTransfer());

        dto.setDcQuantityTransfer(Long.MIN_VALUE);
        assertEquals(Long.MIN_VALUE, dto.getDcQuantityTransfer());

        dto.setDcQuantityTransfer(0L);
        assertEquals(0L, dto.getDcQuantityTransfer());
    }

    @Test
    void testEqualsAndHashCode() {
        TransferOrderEmailDTO dto1 = new TransferOrderEmailDTO("CODE1", "Base1", 100L);
        TransferOrderEmailDTO dto2 = new TransferOrderEmailDTO("CODE1", "Base1", 100L);
        TransferOrderEmailDTO dto3 = new TransferOrderEmailDTO("CODE2", "Base2", 200L);

        assertEquals(dto1, dto2);
        assertNotEquals(dto1, dto3);
        assertEquals(dto1.hashCode(), dto2.hashCode());
    }

    @Test
    void testToString() {
        TransferOrderEmailDTO dto = new TransferOrderEmailDTO("TEST_CODE", "Test Base", 150L);

        String toString = dto.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("TEST_CODE"));
        assertTrue(toString.contains("Test Base"));
        assertTrue(toString.contains("150"));
    }

    @Test
    void testPartialBuilder() {
        TransferOrderEmailDTO dto = TransferOrderEmailDTO.builder()
                .code("PARTIAL_CODE")
                .build();

        assertEquals("PARTIAL_CODE", dto.getCode());
        assertNull(dto.getTransferBase());
        assertNull(dto.getDcQuantityTransfer());
    }

    @Test
    void testFieldUpdates() {
        TransferOrderEmailDTO dto = new TransferOrderEmailDTO("OLD_CODE", "Old Base", 50L);

        dto.setCode("NEW_CODE");
        dto.setTransferBase("New Base");
        dto.setDcQuantityTransfer(75L);

        assertEquals("NEW_CODE", dto.getCode());
        assertEquals("New Base", dto.getTransferBase());
        assertEquals(75L, dto.getDcQuantityTransfer());
    }

    @Test
    void testDifferentQuantityValues() {
        TransferOrderEmailDTO dto1 = new TransferOrderEmailDTO("CODE_A", "Base A", 0L);
        TransferOrderEmailDTO dto2 = new TransferOrderEmailDTO("CODE_B", "Base B", 1L);
        TransferOrderEmailDTO dto3 = new TransferOrderEmailDTO("CODE_C", "Base C", 999999L);

        assertEquals(0L, dto1.getDcQuantityTransfer());
        assertEquals(1L, dto2.getDcQuantityTransfer());
        assertEquals(999999L, dto3.getDcQuantityTransfer());
    }

    @Test
    void testCodeFormats() {
        TransferOrderEmailDTO dto = new TransferOrderEmailDTO();

        dto.setCode("TRANS-001");
        assertEquals("TRANS-001", dto.getCode());

        dto.setCode("ORDER_2024");
        assertEquals("ORDER_2024", dto.getCode());

        dto.setCode("TO-12345");
        assertEquals("TO-12345", dto.getCode());
    }

    @Test
    void testTransferBaseVariations() {
        TransferOrderEmailDTO dto = new TransferOrderEmailDTO();

        dto.setTransferBase("Warehouse A");
        assertEquals("Warehouse A", dto.getTransferBase());

        dto.setTransferBase("Distribution Center");
        assertEquals("Distribution Center", dto.getTransferBase());

        dto.setTransferBase("Main Storage");
        assertEquals("Main Storage", dto.getTransferBase());
    }
}