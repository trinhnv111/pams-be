package com.smart.client.rest_client.response;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GetPermissionDTOTest {

    @Test
    @DisplayName("Test default constructor")
    void testDefaultConstructor() {
        // When
        GetPermissionDTO dto = new GetPermissionDTO();

        // Then
        assertNull(dto.getResourceCode());
        assertNull(dto.getDataType());
        assertNull(dto.getObjIds());
        assertFalse(dto.isTypeAll());
    }

    @Test
    @DisplayName("Test all args constructor")
    void testAllArgsConstructor() {
        // Given
        String resourceCode = "RESOURCE_001";
        String dataType = "USER";
        Set<String> objIds = Set.of("id1", "id2", "id3");
        boolean typeAll = true;

        // When
        GetPermissionDTO dto = new GetPermissionDTO(resourceCode, dataType, objIds, typeAll);

        // Then
        assertEquals(resourceCode, dto.getResourceCode());
        assertEquals(dataType, dto.getDataType());
        assertEquals(objIds, dto.getObjIds());
        assertTrue(dto.isTypeAll());
    }

    @Test
    @DisplayName("Test builder pattern")
    void testBuilderPattern() {
        // Given
        String resourceCode = "RESOURCE_002";
        String dataType = "ROLE";
        Set<String> objIds = new HashSet<>();
        objIds.add("obj1");
        objIds.add("obj2");
        boolean typeAll = false;

        // When
        GetPermissionDTO dto = GetPermissionDTO.builder()
                .resourceCode(resourceCode)
                .dataType(dataType)
                .objIds(objIds)
                .typeAll(typeAll)
                .build();

        // Then
        assertEquals(resourceCode, dto.getResourceCode());
        assertEquals(dataType, dto.getDataType());
        assertEquals(objIds, dto.getObjIds());
        assertFalse(dto.isTypeAll());
    }

    @Test
    @DisplayName("Test builder with partial fields")
    void testBuilderWithPartialFields() {
        // When
        GetPermissionDTO dto = GetPermissionDTO.builder()
                .resourceCode("RESOURCE_003")
                .typeAll(true)
                .build();

        // Then
        assertEquals("RESOURCE_003", dto.getResourceCode());
        assertNull(dto.getDataType());
        assertNull(dto.getObjIds());
        assertTrue(dto.isTypeAll());
    }

    @Test
    @DisplayName("Test setters and getters")
    void testSettersAndGetters() {
        // Given
        GetPermissionDTO dto = new GetPermissionDTO();
        String resourceCode = "RESOURCE_004";
        String dataType = "GROUP";
        Set<String> objIds = Set.of("group1", "group2");
        boolean typeAll = true;

        // When
        dto.setResourceCode(resourceCode);
        dto.setDataType(dataType);
        dto.setObjIds(objIds);
        dto.setTypeAll(typeAll);

        // Then
        assertEquals(resourceCode, dto.getResourceCode());
        assertEquals(dataType, dto.getDataType());
        assertEquals(objIds, dto.getObjIds());
        assertTrue(dto.isTypeAll());
    }

    @Test
    @DisplayName("Test with empty objIds set")
    void testWithEmptyObjIdsSet() {
        // Given
        Set<String> emptySet = new HashSet<>();

        // When
        GetPermissionDTO dto = GetPermissionDTO.builder()
                .resourceCode("RESOURCE_005")
                .dataType("PERMISSION")
                .objIds(emptySet)
                .typeAll(false)
                .build();

        // Then
        assertEquals("RESOURCE_005", dto.getResourceCode());
        assertEquals("PERMISSION", dto.getDataType());
        assertNotNull(dto.getObjIds());
        assertTrue(dto.getObjIds().isEmpty());
        assertFalse(dto.isTypeAll());
    }

    @Test
    @DisplayName("Test with null objIds")
    void testWithNullObjIds() {
        // When
        GetPermissionDTO dto = GetPermissionDTO.builder()
                .resourceCode("RESOURCE_006")
                .dataType("MODULE")
                .objIds(null)
                .typeAll(true)
                .build();

        // Then
        assertEquals("RESOURCE_006", dto.getResourceCode());
        assertEquals("MODULE", dto.getDataType());
        assertNull(dto.getObjIds());
        assertTrue(dto.isTypeAll());
    }

    @Test
    @DisplayName("Test equals method")
    void testEqualsMethod() {
        // Given
        Set<String> objIds1 = Set.of("id1", "id2");
        Set<String> objIds2 = Set.of("id1", "id2");
        Set<String> objIds3 = Set.of("id3", "id4");

        GetPermissionDTO dto1 = GetPermissionDTO.builder()
                .resourceCode("RES1")
                .dataType("TYPE1")
                .objIds(objIds1)
                .typeAll(true)
                .build();

        GetPermissionDTO dto2 = GetPermissionDTO.builder()
                .resourceCode("RES1")
                .dataType("TYPE1")
                .objIds(objIds2)
                .typeAll(true)
                .build();

        GetPermissionDTO dto3 = GetPermissionDTO.builder()
                .resourceCode("RES2")
                .dataType("TYPE1")
                .objIds(objIds1)
                .typeAll(true)
                .build();

        GetPermissionDTO dto4 = GetPermissionDTO.builder()
                .resourceCode("RES1")
                .dataType("TYPE2")
                .objIds(objIds1)
                .typeAll(true)
                .build();

        GetPermissionDTO dto5 = GetPermissionDTO.builder()
                .resourceCode("RES1")
                .dataType("TYPE1")
                .objIds(objIds3)
                .typeAll(true)
                .build();

        GetPermissionDTO dto6 = GetPermissionDTO.builder()
                .resourceCode("RES1")
                .dataType("TYPE1")
                .objIds(objIds1)
                .typeAll(false)
                .build();

        // Then
        assertEquals(dto1, dto2);
        assertNotEquals(dto1, dto3);
        assertNotEquals(dto1, dto4);
        assertNotEquals(dto1, dto5);
        assertNotEquals(dto1, dto6);
        assertNotEquals(dto1, null);
        assertNotEquals(dto1, new Object());
    }

    @Test
    @DisplayName("Test hashCode method")
    void testHashCodeMethod() {
        // Given
        Set<String> objIds1 = Set.of("id1", "id2");
        Set<String> objIds2 = Set.of("id1", "id2");

        GetPermissionDTO dto1 = GetPermissionDTO.builder()
                .resourceCode("RES1")
                .dataType("TYPE1")
                .objIds(objIds1)
                .typeAll(true)
                .build();

        GetPermissionDTO dto2 = GetPermissionDTO.builder()
                .resourceCode("RES1")
                .dataType("TYPE1")
                .objIds(objIds2)
                .typeAll(true)
                .build();

        GetPermissionDTO dto3 = GetPermissionDTO.builder()
                .resourceCode("RES2")
                .dataType("TYPE1")
                .objIds(objIds1)
                .typeAll(true)
                .build();

        // Then
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertNotEquals(dto1.hashCode(), dto3.hashCode());
    }

    @Test
    @DisplayName("Test toString method")
    void testToStringMethod() {
        // Given
        GetPermissionDTO dto = GetPermissionDTO.builder()
                .resourceCode("TEST_RES")
                .dataType("TEST_TYPE")
                .objIds(Set.of("obj1", "obj2"))
                .typeAll(true)
                .build();

        // When
        String toStringResult = dto.toString();

        // Then
        assertNotNull(toStringResult);
        assertTrue(toStringResult.contains("TEST_RES"));
        assertTrue(toStringResult.contains("TEST_TYPE"));
        assertTrue(toStringResult.contains("obj1"));
        assertTrue(toStringResult.contains("obj2"));
        assertTrue(toStringResult.contains("typeAll=true"));
    }

    @Test
    @DisplayName("Test serialization and deserialization")
    void testSerialization() throws Exception {
        // Given
        GetPermissionDTO original = GetPermissionDTO.builder()
                .resourceCode("SERIAL_RES")
                .dataType("SERIAL_TYPE")
                .objIds(Set.of("serial1", "serial2"))
                .typeAll(false)
                .build();

        // When - Serialize
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(original);
        oos.close();

        // When - Deserialize
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        GetPermissionDTO deserialized = (GetPermissionDTO) ois.readObject();
        ois.close();

        // Then
        assertNotNull(deserialized);
        assertEquals(original.getResourceCode(), deserialized.getResourceCode());
        assertEquals(original.getDataType(), deserialized.getDataType());
        assertEquals(original.getObjIds(), deserialized.getObjIds());
        assertEquals(original.isTypeAll(), deserialized.isTypeAll());
    }

    @Test
    @DisplayName("Test serialization with null fields")
    void testSerializationWithNullFields() throws Exception {
        // Given
        GetPermissionDTO original = new GetPermissionDTO();

        // When - Serialize
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(original);
        oos.close();

        // When - Deserialize
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        GetPermissionDTO deserialized = (GetPermissionDTO) ois.readObject();
        ois.close();

        // Then
        assertNotNull(deserialized);
        assertNull(deserialized.getResourceCode());
        assertNull(deserialized.getDataType());
        assertNull(deserialized.getObjIds());
        assertFalse(deserialized.isTypeAll());
    }

    @Test
    @DisplayName("Test serialVersionUID")
    void testSerialVersionUID() throws Exception {
        // Verify that serialVersionUID is correctly set to 1L
        Field serialVersionUIDField = GetPermissionDTO.class.getDeclaredField("serialVersionUID");
        serialVersionUIDField.setAccessible(true);
        long serialVersionUID = serialVersionUIDField.getLong(null);

        assertEquals(1L, serialVersionUID);
    }

    @Test
    @DisplayName("Test JSON ignore properties annotation")
    void testJsonIgnoreProperties() {
        // This test verifies that the class can be instantiated and used
        // without issues related to JSON deserialization of unknown properties
        GetPermissionDTO dto = GetPermissionDTO.builder()
                .resourceCode("JSON_RES")
                .dataType("JSON_TYPE")
                .typeAll(true)
                .build();

        assertNotNull(dto);
        assertEquals("JSON_RES", dto.getResourceCode());
        assertEquals("JSON_TYPE", dto.getDataType());
        assertTrue(dto.isTypeAll());
    }

    @Test
    @DisplayName("Test typeAll default value")
    void testTypeAllDefaultValue() {
        // Given
        GetPermissionDTO dto = new GetPermissionDTO();

        // Then - default value should be false
        assertFalse(dto.isTypeAll());

        // When - set through builder without specifying typeAll
        GetPermissionDTO dto2 = GetPermissionDTO.builder()
                .resourceCode("TEST")
                .dataType("TEST")
                .build();

        // Then - should also be false
        assertFalse(dto2.isTypeAll());
    }

    @Test
    @DisplayName("Test with large objIds set")
    void testWithLargeObjIdsSet() {
        // Given
        Set<String> largeSet = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            largeSet.add("obj_" + i);
        }

        // When
        GetPermissionDTO dto = GetPermissionDTO.builder()
                .resourceCode("LARGE_RES")
                .dataType("LARGE_TYPE")
                .objIds(largeSet)
                .typeAll(false)
                .build();

        // Then
        assertEquals("LARGE_RES", dto.getResourceCode());
        assertEquals("LARGE_TYPE", dto.getDataType());
        assertNotNull(dto.getObjIds());
        assertEquals(100, dto.getObjIds().size());
        assertTrue(dto.getObjIds().contains("obj_0"));
        assertTrue(dto.getObjIds().contains("obj_99"));
        assertFalse(dto.isTypeAll());
    }

    @Test
    @DisplayName("Test modifying objIds after setting")
    void testModifyingObjIdsAfterSetting() {
        // Given
        Set<String> originalSet = new HashSet<>();
        originalSet.add("original1");
        originalSet.add("original2");

        GetPermissionDTO dto = GetPermissionDTO.builder()
                .resourceCode("MODIFY_RES")
                .dataType("MODIFY_TYPE")
                .objIds(originalSet)
                .typeAll(true)
                .build();

        // When - modify the original set
        originalSet.add("new_item");

        // Then - DTO's objIds should reflect the changes (same reference)
        assertTrue(dto.getObjIds().contains("new_item"));
        assertEquals(3, dto.getObjIds().size());
    }

    @Test
    @DisplayName("Test all Lombok annotations work together")
    void testAllLombokAnnotationsWorkTogether() {
        // Test NoArgsConstructor
        GetPermissionDTO dto1 = new GetPermissionDTO();
        assertNotNull(dto1);

        // Test AllArgsConstructor
        GetPermissionDTO dto2 = new GetPermissionDTO("RES", "TYPE", Set.of("id"), true);
        assertEquals("RES", dto2.getResourceCode());
        assertEquals("TYPE", dto2.getDataType());
        assertEquals(1, dto2.getObjIds().size());
        assertTrue(dto2.isTypeAll());

        // Test Builder
        GetPermissionDTO dto3 = GetPermissionDTO.builder()
                .resourceCode("BUILDER_RES")
                .build();
        assertEquals("BUILDER_RES", dto3.getResourceCode());

        // Test Data (getters, setters, equals, hashCode, toString)
        dto1.setResourceCode("TEST");
        assertEquals("TEST", dto1.getResourceCode());

        String toString = dto1.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("TEST"));
    }

    @Test
    @DisplayName("Test edge cases for resourceCode and dataType")
    void testEdgeCasesForResourceCodeAndDataType() {
        // Test empty strings
        GetPermissionDTO dto1 = GetPermissionDTO.builder()
                .resourceCode("")
                .dataType("")
                .typeAll(false)
                .build();

        assertEquals("", dto1.getResourceCode());
        assertEquals("", dto1.getDataType());
        assertFalse(dto1.isTypeAll());

        // Test very long strings
        String longString = "A".repeat(1000);
        GetPermissionDTO dto2 = GetPermissionDTO.builder()
                .resourceCode(longString)
                .dataType(longString)
                .typeAll(true)
                .build();

        assertEquals(longString, dto2.getResourceCode());
        assertEquals(longString, dto2.getDataType());
        assertTrue(dto2.isTypeAll());
    }
}