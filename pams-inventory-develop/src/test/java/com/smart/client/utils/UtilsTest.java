package com.smart.client.utils;

import com.smart.client.exceptions.ApplicationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.slf4j.MDC;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UtilsTest {

    // Test DTO class với constructor mặc định và getter/setter
    static class TestDto {
        private String name;
        private String value;

        @com.smart.client.validate.annotation.ExcludeField
        private String excludedField;

        // Constructor mặc định cần thiết cho Jackson
        public TestDto() {
        }

        public TestDto(String name, String value, String excludedField) {
            this.name = name;
            this.value = value;
            this.excludedField = excludedField;
        }

        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getValue() { return value; }
        public void setValue(String value) { this.value = value; }

        public String getExcludedField() { return excludedField; }
        public void setExcludedField(String excludedField) { this.excludedField = excludedField; }
    }

    @Test
    void testConvertDtoToMap_Success() {
        // Given
        TestDto dto = new TestDto("testName", "testValue", "excludeThis");

        // When
        Map<String, Object> result = Utils.convertDtoToMap(dto);

        // Then
        assertNotNull(result);
        assertEquals("testName", result.get("name"));
        assertEquals("testValue", result.get("value"));
        assertFalse(result.containsKey("excludedField"));
    }

    @Test
    void testConvertDtoToMap_WithNullValues() {
        // Given
        TestDto dto = new TestDto(null, null, null);

        // When
        Map<String, Object> result = Utils.convertDtoToMap(dto);

        // Then
        assertNotNull(result);
        assertEquals("", result.get("name"));
        assertEquals("", result.get("value"));
    }

    @Test
    void testConvertMapToObj_Success() {
        // Given
        Map<String, Object> map = new HashMap<>();
        map.put("name", "testName");
        map.put("value", "testValue");

        // When
        TestDto result = Utils.convertMapToObj(map, TestDto.class);

        // Then
        assertNotNull(result);
        assertEquals("testName", result.getName());
        assertEquals("testValue", result.getValue());
    }

    @Test
    void testCurrentUserId_Success() {
        // Setup authentication context trực tiếp
        Map<String, Object> claims = Map.of(Utils.TOKEN_CLAIM_NAME, "testUser");
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claims(c -> c.putAll(claims))
                .build();

        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt, null, "user");

        try (MockedStatic<SecurityContextHolder> securityContextHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            securityContextHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            // When
            String result = Utils.currentUserId();

            // Then
            assertEquals("testUser", result);
        }
    }

    @Test
    void testCurrentUserId_Exception() {
        try (MockedStatic<SecurityContextHolder> securityContextHolder = mockStatic(SecurityContextHolder.class)) {
            // Given
            securityContextHolder.when(SecurityContextHolder::getContext).thenThrow(new RuntimeException("Test error"));

            // When
            String result = Utils.currentUserId();

            // Then
            assertEquals("", result);
        }
    }

    @Test
    void testGetCurrentUserName_Success() {
        // Setup authentication context
        Map<String, Object> claims = Map.of(Utils.TOKEN_CLAIM_NAME, "testUser");
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claims(c -> c.putAll(claims))
                .build();

        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt, null, "user");

        try (MockedStatic<SecurityContextHolder> securityContextHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            securityContextHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            // When
            String result = Utils.getCurrentUserName();

            // Then
            assertEquals("testUser", result);
        }
    }

    @Test
    void testGetCurrentUserName_Empty() {
        // Setup authentication với empty user
        Map<String, Object> claims = Map.of(Utils.TOKEN_CLAIM_NAME, "");
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claims(c -> c.putAll(claims))
                .build();

        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt, null, "user");

        try (MockedStatic<SecurityContextHolder> securityContextHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            securityContextHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            // When
            String result = Utils.getCurrentUserName();

            // Then
            assertEquals("SYSTEM_EMPTY", result);
        }
    }

    @Test
    void testGetUserName_Success() {
        // Setup authentication context
        Map<String, Object> claims = Map.of(Utils.TOKEN_CLAIM_NAME, "testUser");
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claims(c -> c.putAll(claims))
                .build();

        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt, null, "user");

        try (MockedStatic<SecurityContextHolder> securityContextHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            securityContextHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            // When
            String result = Utils.getUserName();

            // Then
            assertEquals("testUser", result);
        }
    }

    @Test
    void testGetUserName_Empty() {
        // Setup authentication với empty user
        Map<String, Object> claims = Map.of(Utils.TOKEN_CLAIM_NAME, "");
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claims(c -> c.putAll(claims))
                .build();

        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt, null, "user");

        try (MockedStatic<SecurityContextHolder> securityContextHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            securityContextHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            // When & Then
            assertThrows(ApplicationException.class, Utils::getUserName);
        }
    }

    @Test
    void testGetCurrentUserRoles_Success() {
        // Setup authentication với roles
        String clientId = "testClient";

        Map<String, Object> clientIds = new HashMap<>();
        clientIds.put("roles", Arrays.asList("ROLE_ADMIN", "ROLE_USER"));

        Map<String, Object> resourceAccesses = new HashMap<>();
        resourceAccesses.put(clientId, clientIds);

        Map<String, Object> claims = new HashMap<>();
        claims.put(Utils.RESOURCE_ACCESS, resourceAccesses);

        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claims(c -> c.putAll(claims))
                .build();

        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt, null, "user");

        try (MockedStatic<SecurityContextHolder> securityContextHolder = mockStatic(SecurityContextHolder.class)) {
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            securityContextHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            // When
            List<String> result = Utils.getCurrentUserRoles(clientId);

            // Then
            assertNotNull(result);
            assertEquals(2, result.size());
            assertTrue(result.contains("ROLE_ADMIN"));
            assertTrue(result.contains("ROLE_USER"));
        }
    }

    @Test
    void testGetCurrentUserRoles_Exception() {
        try (MockedStatic<SecurityContextHolder> securityContextHolder = mockStatic(SecurityContextHolder.class)) {
            // Given
            securityContextHolder.when(SecurityContextHolder::getContext).thenThrow(new RuntimeException("Test error"));

            // When
            List<String> result = Utils.getCurrentUserRoles("testClient");

            // Then
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    @Test
    void testGetCurrentUserRoles_NoAuthentication() {
        try (MockedStatic<SecurityContextHolder> securityContextHolder = mockStatic(SecurityContextHolder.class)) {
            // Given
            SecurityContext securityContext = mock(SecurityContext.class);
            when(securityContext.getAuthentication()).thenReturn(null);
            securityContextHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            // When
            List<String> result = Utils.getCurrentUserRoles("testClient");

            // Then
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    @Test
    void testDistinctByKey() {
        // Given
        List<String> items = Arrays.asList("a", "b", "a", "c", "b");

        // When
        List<String> distinctItems = items.stream()
                .filter(Utils.distinctByKey(Function.identity()))
                .toList();

        // Then
        assertEquals(3, distinctItems.size());
        assertTrue(distinctItems.containsAll(Arrays.asList("a", "b", "c")));
    }

    @Test
    void testDistinctByKeys() {
        // Given
        List<TestDto> items = Arrays.asList(
                new TestDto("name1", "value1", "exclude1"),
                new TestDto("name1", "value2", "exclude2"),
                new TestDto("name2", "value1", "exclude3")
        );

        // When
        List<TestDto> distinctItems = items.stream()
                .filter(Utils.distinctByKeys(TestDto::getName))
                .toList();

        // Then
        assertEquals(2, distinctItems.size());
    }

    @Test
    void testGetFields() {
        // When
        List<Field> fields = Utils.getFields(TestDto.class);

        // Then
        assertNotNull(fields);
        assertTrue(fields.size() >= 3); // name, value, excludedField + possible fields from parent
    }

    @Test
    void testGetFieldsFilterExcludeField() {
        // When
        List<Field> fields = Utils.getFieldsFilterExcludeField(TestDto.class);

        // Then
        assertNotNull(fields);
        // Should not contain fields with @ExcludeField annotation
        boolean hasExcludedField = fields.stream()
                .anyMatch(field -> field.getName().equals("excludedField"));
        assertFalse(hasExcludedField);
    }

    @Test
    void testWithMdc_Runnable() {
        // Given
        Map<String, String> originalMdc = new HashMap<>();
        originalMdc.put("key", "value");

        try (MockedStatic<MDC> mdcMock = mockStatic(MDC.class)) {
            mdcMock.when(MDC::getCopyOfContextMap).thenReturn(originalMdc);

            boolean[] wasExecuted = {false};
            Runnable runnable = () -> wasExecuted[0] = true;

            // When
            Runnable wrappedRunnable = Utils.withMdc(runnable);
            wrappedRunnable.run();

            // Then
            assertTrue(wasExecuted[0]);
            mdcMock.verify(() -> MDC.setContextMap(originalMdc), times(1));
        }
    }

    @Test
    void testWithMdc_Supplier() {
        // Given
        Map<String, String> originalMdc = new HashMap<>();
        originalMdc.put("key", "value");

        try (MockedStatic<MDC> mdcMock = mockStatic(MDC.class)) {
            mdcMock.when(MDC::getCopyOfContextMap).thenReturn(originalMdc);

            Supplier<String> supplier = () -> "testResult";

            // When
            Supplier<String> wrappedSupplier = Utils.withMdc(supplier);
            String result = wrappedSupplier.get();

            // Then
            assertEquals("testResult", result);
            mdcMock.verify(() -> MDC.setContextMap(originalMdc), times(1));
        }
    }

    @Test
    void testPartition() {
        // Given
        List<Integer> list = Arrays.asList(1, 2, 3, 4, 5, 6, 7);
        int size = 3;

        // When
        List<List<Integer>> partitions = Utils.partition(list, size);

        // Then
        assertNotNull(partitions);
        assertEquals(3, partitions.size());
        assertEquals(Arrays.asList(1, 2, 3), partitions.get(0));
        assertEquals(Arrays.asList(4, 5, 6), partitions.get(1));
        assertEquals(Arrays.asList(7), partitions.get(2));
    }

    @Test
    void testPartition_NullList() {
        // When & Then
        assertThrows(NullPointerException.class, () -> Utils.partition(null, 3));
    }

    @Test
    void testPartition_InvalidSize() {
        // Given
        List<Integer> list = Arrays.asList(1, 2, 3);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> Utils.partition(list, 0));
        assertThrows(IllegalArgumentException.class, () -> Utils.partition(list, -1));
    }

    @Test
    void testSplitString_Success() {
        // Given
        String text = ",";
        String value = "part1,part2,part3";

        // When
        String result = Utils.splitString(text, value);

        // Then
        assertEquals("part1", result);
    }

    @Test
    void testSplitString_EmptyInput() {
        // When
        String result1 = Utils.splitString(",", "");
        String result2 = Utils.splitString("", "test");
        String result3 = Utils.splitString("", "");

        // Then
        assertEquals("", result1);
        assertEquals("", result2);
        assertEquals("", result3);
    }

    @Test
    void testSplitStringLast_Success() {
        // Given
        String text = ",";
        String value = "part1,part2,part3";

        // When
        String result = Utils.splitStringLast(text, value);

        // Then
        assertEquals("part3", result);
    }

    @Test
    void testSplitStringLast_SinglePart() {
        // Given
        String text = ",";
        String value = "singlepart";

        // When
        String result = Utils.splitStringLast(text, value);

        // Then
        assertEquals("singlepart", result);
    }

    @Test
    void testSplitStringLast_EmptyInput() {
        // When
        String result = Utils.splitStringLast(",", "");

        // Then
        assertEquals("", result);
    }

    @Test
    void testGetServiceAccountKeycloak() {
        // Given
        String clientId = "test-client";
        String serverUrl = "http://localhost:8080";
        String realm = "test-realm";
        String clientSecret = "test-secret";

        // When
        Object keycloak = Utils.getServiceAccountKeycloak(clientId, serverUrl, realm, clientSecret);

        // Then
        assertNotNull(keycloak);
    }
}

// Test class for Partition
class PartitionTest {

    @Test
    void testPartitionGet() {
        // Given
        List<Integer> list = Arrays.asList(1, 2, 3, 4, 5);
        Partition<Integer> partition = new Partition<>(list, 2);

        // When & Then
        assertEquals(Arrays.asList(1, 2), partition.get(0));
        assertEquals(Arrays.asList(3, 4), partition.get(1));
        assertEquals(Arrays.asList(5), partition.get(2));
    }

    @Test
    void testPartitionSize() {
        // Given
        List<Integer> list = Arrays.asList(1, 2, 3, 4, 5);
        Partition<Integer> partition = new Partition<>(list, 2);

        // When
        int size = partition.size();

        // Then
        assertEquals(3, size);
    }

    @Test
    void testPartitionIsEmpty() {
        // Given
        List<Integer> emptyList = new ArrayList<>();
        Partition<Integer> emptyPartition = new Partition<>(emptyList, 2);

        List<Integer> nonEmptyList = Arrays.asList(1, 2, 3);
        Partition<Integer> nonEmptyPartition = new Partition<>(nonEmptyList, 2);

        // When & Then
        assertTrue(emptyPartition.isEmpty());
        assertFalse(nonEmptyPartition.isEmpty());
    }

    @Test
    void testPartitionGet_InvalidIndex() {
        // Given
        List<Integer> list = Arrays.asList(1, 2, 3);
        Partition<Integer> partition = new Partition<>(list, 2);

        // When & Then
        assertThrows(IndexOutOfBoundsException.class, () -> partition.get(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> partition.get(2));
    }
}