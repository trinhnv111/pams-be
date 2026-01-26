package com.smart.client.rest_client.response;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PermissionResponseTest {

    @Test
    @DisplayName("Test all args constructor")
    void testAllArgsConstructor() {
        // Given
        Boolean typeAll = true;
        List<Long> lsIdOrg = Arrays.asList(1L, 2L, 3L);

        // When
        PermissionResponse response = new PermissionResponse(typeAll, lsIdOrg);

        // Then
        assertEquals(typeAll, response.getTypeAll());
        assertEquals(lsIdOrg, response.getLsIdOrg());
    }

    @Test
    @DisplayName("Test all args constructor with null values")
    void testAllArgsConstructorWithNullValues() {
        // When
        PermissionResponse response = new PermissionResponse(null, null);

        // Then
        assertNull(response.getTypeAll());
        assertNull(response.getLsIdOrg());
    }

    @Test
    @DisplayName("Test setters and getters")
    void testSettersAndGetters() {
        // Given
        PermissionResponse response = new PermissionResponse(false, Collections.emptyList());
        Boolean newTypeAll = true;
        List<Long> newLsIdOrg = Arrays.asList(4L, 5L, 6L);

        // When
        response.setTypeAll(newTypeAll);
        response.setLsIdOrg(newLsIdOrg);

        // Then
        assertEquals(newTypeAll, response.getTypeAll());
        assertEquals(newLsIdOrg, response.getLsIdOrg());
    }

    @Test
    @DisplayName("Test with empty list")
    void testWithEmptyList() {
        // Given
        List<Long> emptyList = Collections.emptyList();

        // When
        PermissionResponse response = new PermissionResponse(false, emptyList);

        // Then
        assertFalse(response.getTypeAll());
        assertNotNull(response.getLsIdOrg());
        assertTrue(response.getLsIdOrg().isEmpty());
    }

    @Test
    @DisplayName("Test with null typeAll")
    void testWithNullTypeAll() {
        // When
        PermissionResponse response = new PermissionResponse(null, Arrays.asList(1L, 2L));

        // Then
        assertNull(response.getTypeAll());
        assertNotNull(response.getLsIdOrg());
        assertEquals(2, response.getLsIdOrg().size());
    }

    @Test
    @DisplayName("Test with null lsIdOrg")
    void testWithNullLsIdOrg() {
        // When
        PermissionResponse response = new PermissionResponse(true, null);

        // Then
        assertTrue(response.getTypeAll());
        assertNull(response.getLsIdOrg());
    }

    @Test
    @DisplayName("Test equals method")
    void testEqualsMethod() {
        // Given
        PermissionResponse response1 = new PermissionResponse(true, Arrays.asList(1L, 2L));
        PermissionResponse response2 = new PermissionResponse(true, Arrays.asList(1L, 2L));
        PermissionResponse response3 = new PermissionResponse(false, Arrays.asList(1L, 2L));
        PermissionResponse response4 = new PermissionResponse(true, Arrays.asList(3L, 4L));
        PermissionResponse response5 = new PermissionResponse(null, Arrays.asList(1L, 2L));
        PermissionResponse response6 = new PermissionResponse(true, null);

        // Then
        assertEquals(response1, response2);
        assertNotEquals(response1, response3);
        assertNotEquals(response1, response4);
        assertNotEquals(response1, response5);
        assertNotEquals(response1, response6);
        assertNotEquals(response1, null);
        assertNotEquals(response1, new Object());
    }

    @Test
    @DisplayName("Test hashCode method")
    void testHashCodeMethod() {
        // Given
        PermissionResponse response1 = new PermissionResponse(true, Arrays.asList(1L, 2L));
        PermissionResponse response2 = new PermissionResponse(true, Arrays.asList(1L, 2L));
        PermissionResponse response3 = new PermissionResponse(false, Arrays.asList(1L, 2L));

        // Then
        assertEquals(response1.hashCode(), response2.hashCode());
        assertNotEquals(response1.hashCode(), response3.hashCode());
    }

    @Test
    @DisplayName("Test hashCode with null values")
    void testHashCodeWithNullValues() {
        // Given
        PermissionResponse response1 = new PermissionResponse(null, null);
        PermissionResponse response2 = new PermissionResponse(null, null);
        PermissionResponse response3 = new PermissionResponse(true, null);

        // Then
        assertEquals(response1.hashCode(), response2.hashCode());
        assertNotEquals(response1.hashCode(), response3.hashCode());
    }

    @Test
    @DisplayName("Test toString method")
    void testToStringMethod() {
        // Given
        PermissionResponse response = new PermissionResponse(true, Arrays.asList(10L, 20L, 30L));

        // When
        String toStringResult = response.toString();

        // Then
        assertNotNull(toStringResult);
        assertTrue(toStringResult.contains("typeAll=true"));
        assertTrue(toStringResult.contains("lsIdOrg"));
        assertTrue(toStringResult.contains("10"));
        assertTrue(toStringResult.contains("20"));
        assertTrue(toStringResult.contains("30"));
    }

    @Test
    @DisplayName("Test toString with null values")
    void testToStringWithNullValues() {
        // Given
        PermissionResponse response = new PermissionResponse(null, null);

        // When
        String toStringResult = response.toString();

        // Then
        assertNotNull(toStringResult);
        assertTrue(toStringResult.contains("typeAll=null"));
        assertTrue(toStringResult.contains("lsIdOrg=null"));
    }

    @Test
    @DisplayName("Test with large list of IDs")
    void testWithLargeListOfIds() {
        // Given
        List<Long> largeList = Arrays.asList(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L);

        // When
        PermissionResponse response = new PermissionResponse(false, largeList);

        // Then
        assertFalse(response.getTypeAll());
        assertNotNull(response.getLsIdOrg());
        assertEquals(10, response.getLsIdOrg().size());
        assertEquals(1L, response.getLsIdOrg().get(0));
        assertEquals(10L, response.getLsIdOrg().get(9));
    }

    @Test
    @DisplayName("Test with single element list")
    void testWithSingleElementList() {
        // Given
        List<Long> singleList = Collections.singletonList(999L);

        // When
        PermissionResponse response = new PermissionResponse(true, singleList);

        // Then
        assertTrue(response.getTypeAll());
        assertNotNull(response.getLsIdOrg());
        assertEquals(1, response.getLsIdOrg().size());
        assertEquals(999L, response.getLsIdOrg().get(0));
    }

    @Test
    @DisplayName("Test modifying list after construction")
    void testModifyingListAfterConstruction() {
        // Given
        List<Long> originalList = Arrays.asList(1L, 2L, 3L);
        PermissionResponse response = new PermissionResponse(false, originalList);

        // When - modify the original list
        originalList.add(4L);

        // Then - response should reflect the changes (since it's the same list reference)
        assertEquals(4, response.getLsIdOrg().size());
        assertTrue(response.getLsIdOrg().contains(4L));
    }

    @Test
    @DisplayName("Test Boolean typeAll with all possible values")
    void testBooleanTypeAllWithAllPossibleValues() {
        // Test with true
        PermissionResponse response1 = new PermissionResponse(true, Arrays.asList(1L));
        assertTrue(response1.getTypeAll());

        // Test with false
        PermissionResponse response2 = new PermissionResponse(false, Arrays.asList(1L));
        assertFalse(response2.getTypeAll());

        // Test with null
        PermissionResponse response3 = new PermissionResponse(null, Arrays.asList(1L));
        assertNull(response3.getTypeAll());
    }

    @Test
    @DisplayName("Test edge cases for lsIdOrg")
    void testEdgeCasesForLsIdOrg() {
        // Test with very large numbers
        List<Long> largeNumbers = Arrays.asList(Long.MAX_VALUE, Long.MIN_VALUE, 0L);
        PermissionResponse response1 = new PermissionResponse(true, largeNumbers);

        assertEquals(3, response1.getLsIdOrg().size());
        assertTrue(response1.getLsIdOrg().contains(Long.MAX_VALUE));
        assertTrue(response1.getLsIdOrg().contains(Long.MIN_VALUE));
        assertTrue(response1.getLsIdOrg().contains(0L));

        // Test with duplicate values
        List<Long> duplicates = Arrays.asList(1L, 1L, 2L, 2L, 3L);
        PermissionResponse response2 = new PermissionResponse(false, duplicates);

        assertEquals(5, response2.getLsIdOrg().size());
        assertEquals(1L, response2.getLsIdOrg().get(0));
        assertEquals(1L, response2.getLsIdOrg().get(1));
    }

    @Test
    @DisplayName("Test Lombok @Data annotation functionality")
    void testLombokDataAnnotation() {
        // This test verifies that all Lombok-generated methods work correctly
        PermissionResponse response1 = new PermissionResponse(true, Arrays.asList(1L, 2L));
        PermissionResponse response2 = new PermissionResponse(true, Arrays.asList(1L, 2L));

        // Test getters
        assertTrue(response1.getTypeAll());
        assertEquals(Arrays.asList(1L, 2L), response1.getLsIdOrg());

        // Test setters
        response1.setTypeAll(false);
        response1.setLsIdOrg(Arrays.asList(3L));
        assertFalse(response1.getTypeAll());
        assertEquals(Arrays.asList(3L), response1.getLsIdOrg());

        // Reset for equals test
        response1.setTypeAll(true);
        response1.setLsIdOrg(Arrays.asList(1L, 2L));

        // Test equals
        assertEquals(response1, response2);

        // Test hashCode
        assertEquals(response1.hashCode(), response2.hashCode());

        // Test toString
        String toString = response1.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("typeAll=true"));
        assertTrue(toString.contains("lsIdOrg"));
        assertTrue(toString.contains("1"));
        assertTrue(toString.contains("2"));
    }

    @Test
    @DisplayName("Test different scenarios for permission responses")
    void testDifferentScenariosForPermissionResponses() {
        // Scenario 1: Full access (typeAll = true) with empty org list
        PermissionResponse fullAccess = new PermissionResponse(true, Collections.emptyList());
        assertTrue(fullAccess.getTypeAll());
        assertTrue(fullAccess.getLsIdOrg().isEmpty());

        // Scenario 2: Limited access (typeAll = false) with specific org IDs
        PermissionResponse limitedAccess = new PermissionResponse(false, Arrays.asList(100L, 200L, 300L));
        assertFalse(limitedAccess.getTypeAll());
        assertEquals(3, limitedAccess.getLsIdOrg().size());

        // Scenario 3: No access defined (both null)
        PermissionResponse undefinedAccess = new PermissionResponse(null, null);
        assertNull(undefinedAccess.getTypeAll());
        assertNull(undefinedAccess.getLsIdOrg());

        // Scenario 4: Mixed - typeAll false but no org IDs
        PermissionResponse mixedAccess = new PermissionResponse(false, null);
        assertFalse(mixedAccess.getTypeAll());
        assertNull(mixedAccess.getLsIdOrg());
    }
}