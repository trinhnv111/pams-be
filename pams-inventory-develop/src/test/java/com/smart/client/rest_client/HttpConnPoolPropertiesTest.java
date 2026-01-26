package com.smart.client.rest_client;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import static org.junit.jupiter.api.Assertions.*;

class HttpConnPoolPropertiesTest {

    @Test
    @DisplayName("Test constructor với giá trị mặc định")
    void testDefaultConstructor() {
        // When
        HttpConnPoolProperties properties = new HttpConnPoolProperties();

        // Then
        assertAll("Default values should be set correctly",
                () -> assertEquals(25, properties.getMaxConnections(), "Default maxConnections should be 25"),
                () -> assertEquals(25, properties.getMaxPerConnections(), "Default maxPerConnections should be 25"),
                () -> assertEquals(120000, properties.getTtl(), "Default ttl should be 120000"),
                () -> assertEquals(15000, properties.getConnectTimeout(), "Default connectTimeout should be 15000"),
                () -> assertEquals(60000, properties.getSocketTimeout(), "Default socketTimeout should be 60000"),
                () -> assertEquals(0, properties.getInactiveValidationTime(), "Default inactiveValidationTime should be 0"),
                () -> assertEquals(20000, properties.getMaxIdleTime(), "Default maxIdleTime should be 20000"),
                () -> assertEquals(60000, properties.getLeaseRequestTimeout(), "Default leaseRequestTimeout should be 60000"),
                () -> assertFalse(properties.isEvictExpiredConnections(), "Default evictExpiredConnections should be false"),
                () -> assertFalse(properties.isEvictIdleConnections(), "Default evictIdleConnections should be false"),
                () -> assertEquals(3, properties.getRetryLimit(), "Default retryLimit should be 3"),
                () -> assertEquals(750, properties.getRetryWaitTimeMillis(), "Default retryWaitTimeMillis should be 750"),
                () -> assertArrayEquals(new Integer[]{500, 502, 503, 504}, properties.getRetryException(),
                        "Default retryException should be [500, 502, 503, 504]")
        );
    }

    @Nested
    @DisplayName("Test setter và getter methods")
    class SetterGetterTests {

        @Test
        @DisplayName("Test setter và getter cho maxConnections")
        void testMaxConnections() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();
            int expectedValue = 100;

            // When
            properties.setMaxConnections(expectedValue);

            // Then
            assertEquals(expectedValue, properties.getMaxConnections());
        }

        @Test
        @DisplayName("Test setter và getter cho maxPerConnections")
        void testMaxPerConnections() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();
            int expectedValue = 50;

            // When
            properties.setMaxPerConnections(expectedValue);

            // Then
            assertEquals(expectedValue, properties.getMaxPerConnections());
        }

        @Test
        @DisplayName("Test setter và getter cho ttl")
        void testTtl() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();
            int expectedValue = 300000;

            // When
            properties.setTtl(expectedValue);

            // Then
            assertEquals(expectedValue, properties.getTtl());
        }

        @Test
        @DisplayName("Test setter và getter cho connectTimeout")
        void testConnectTimeout() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();
            int expectedValue = 30000;

            // When
            properties.setConnectTimeout(expectedValue);

            // Then
            assertEquals(expectedValue, properties.getConnectTimeout());
        }

        @Test
        @DisplayName("Test setter và getter cho socketTimeout")
        void testSocketTimeout() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();
            int expectedValue = 120000;

            // When
            properties.setSocketTimeout(expectedValue);

            // Then
            assertEquals(expectedValue, properties.getSocketTimeout());
        }

        @Test
        @DisplayName("Test setter và getter cho inactiveValidationTime")
        void testInactiveValidationTime() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();
            int expectedValue = 5000;

            // When
            properties.setInactiveValidationTime(expectedValue);

            // Then
            assertEquals(expectedValue, properties.getInactiveValidationTime());
        }

        @Test
        @DisplayName("Test setter và getter cho maxIdleTime")
        void testMaxIdleTime() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();
            int expectedValue = 30000;

            // When
            properties.setMaxIdleTime(expectedValue);

            // Then
            assertEquals(expectedValue, properties.getMaxIdleTime());
        }

        @Test
        @DisplayName("Test setter và getter cho leaseRequestTimeout")
        void testLeaseRequestTimeout() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();
            int expectedValue = 120000;

            // When
            properties.setLeaseRequestTimeout(expectedValue);

            // Then
            assertEquals(expectedValue, properties.getLeaseRequestTimeout());
        }

        @Test
        @DisplayName("Test setter và getter cho evictExpiredConnections")
        void testEvictExpiredConnections() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();

            // When
            properties.setEvictExpiredConnections(true);

            // Then
            assertTrue(properties.isEvictExpiredConnections());
        }

        @Test
        @DisplayName("Test setter và getter cho evictIdleConnections")
        void testEvictIdleConnections() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();

            // When
            properties.setEvictIdleConnections(true);

            // Then
            assertTrue(properties.isEvictIdleConnections());
        }

        @Test
        @DisplayName("Test setter và getter cho retryLimit")
        void testRetryLimit() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();
            int expectedValue = 5;

            // When
            properties.setRetryLimit(expectedValue);

            // Then
            assertEquals(expectedValue, properties.getRetryLimit());
        }

        @Test
        @DisplayName("Test setter và getter cho retryWaitTimeMillis")
        void testRetryWaitTimeMillis() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();
            int expectedValue = 1500;

            // When
            properties.setRetryWaitTimeMillis(expectedValue);

            // Then
            assertEquals(expectedValue, properties.getRetryWaitTimeMillis());
        }

        @Test
        @DisplayName("Test setter và getter cho retryException")
        void testRetryException() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();
            Integer[] expectedValue = {400, 401, 403, 404, 500};

            // When
            properties.setRetryException(expectedValue);

            // Then
            assertArrayEquals(expectedValue, properties.getRetryException());
        }

        @Test
        @DisplayName("Test setter và getter cho retryException với null")
        void testRetryExceptionWithNull() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();

            // When
            properties.setRetryException(null);

            // Then
            assertNull(properties.getRetryException());
        }

        @Test
        @DisplayName("Test setter và getter cho retryException với empty array")
        void testRetryExceptionWithEmptyArray() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();
            Integer[] expectedValue = {};

            // When
            properties.setRetryException(expectedValue);

            // Then
            assertArrayEquals(expectedValue, properties.getRetryException());
        }
    }

    @Nested
    @DisplayName("Test equals và hashCode methods")
    class EqualsAndHashCodeTests {

        @Test
        @DisplayName("Test equals với cùng object")
        void testEquals_SameObject() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();

            // When & Then
            assertEquals(properties, properties);
        }

        @Test
        @DisplayName("Test equals với object khác cùng giá trị")
        void testEquals_EqualObjects() {
            // Given
            HttpConnPoolProperties properties1 = new HttpConnPoolProperties();
            HttpConnPoolProperties properties2 = new HttpConnPoolProperties();

            // When & Then
            assertEquals(properties1, properties2);
        }

        @Test
        @DisplayName("Test equals với object khác giá trị")
        void testEquals_DifferentObjects() {
            // Given
            HttpConnPoolProperties properties1 = new HttpConnPoolProperties();
            HttpConnPoolProperties properties2 = new HttpConnPoolProperties();
            properties2.setMaxConnections(100);

            // When & Then
            assertNotEquals(properties1, properties2);
        }

        @Test
        @DisplayName("Test equals với null")
        void testEquals_Null() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();

            // When & Then
            assertNotEquals(null, properties);
        }

        @Test
        @DisplayName("Test equals với different class")
        void testEquals_DifferentClass() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();

            // When & Then
            assertNotEquals("string", properties);
        }

        @Test
        @DisplayName("Test hashCode consistency")
        void testHashCode_Consistency() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();
            int initialHashCode = properties.hashCode();

            // When & Then
            assertEquals(initialHashCode, properties.hashCode());
        }

        @Test
        @DisplayName("Test hashCode với equal objects")
        void testHashCode_EqualObjects() {
            // Given
            HttpConnPoolProperties properties1 = new HttpConnPoolProperties();
            HttpConnPoolProperties properties2 = new HttpConnPoolProperties();

            // When & Then
            assertEquals(properties1.hashCode(), properties2.hashCode());
        }
    }

    @Nested
    @DisplayName("Test toString method")
    class ToStringTests {

        @Test
        @DisplayName("Test toString method")
        void testToString() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();

            // When
            String toString = properties.toString();

            // Then
            assertNotNull(toString);
            assertTrue(toString.contains("HttpConnPoolProperties"));
            assertTrue(toString.contains("maxConnections=25"));
        }

        @Test
        @DisplayName("Test toString với custom values")
        void testToString_WithCustomValues() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();
            properties.setMaxConnections(100);
            properties.setConnectTimeout(30000);
            properties.setEvictExpiredConnections(true);

            // When
            String toString = properties.toString();

            // Then
            assertNotNull(toString);
            assertTrue(toString.contains("maxConnections=100"));
            assertTrue(toString.contains("connectTimeout=30000"));
            assertTrue(toString.contains("evictExpiredConnections=true"));
        }
    }

    @Nested
    @DisplayName("Test edge cases và boundary values")
    class EdgeCaseTests {

        @Test
        @DisplayName("Test với giá trị zero")
        void testWithZeroValues() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();

            // When
            properties.setMaxConnections(0);
            properties.setTtl(0);
            properties.setConnectTimeout(0);

            // Then
            assertEquals(0, properties.getMaxConnections());
            assertEquals(0, properties.getTtl());
            assertEquals(0, properties.getConnectTimeout());
        }

        @Test
        @DisplayName("Test với giá trị negative")
        void testWithNegativeValues() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();

            // When
            properties.setMaxConnections(-1);
            properties.setTtl(-100);
            properties.setConnectTimeout(-50);

            // Then
            assertEquals(-1, properties.getMaxConnections());
            assertEquals(-100, properties.getTtl());
            assertEquals(-50, properties.getConnectTimeout());
        }

        @Test
        @DisplayName("Test với giá trị lớn")
        void testWithLargeValues() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();

            // When
            properties.setMaxConnections(Integer.MAX_VALUE);
            properties.setTtl(Integer.MAX_VALUE);
            properties.setConnectTimeout(Integer.MAX_VALUE);

            // Then
            assertEquals(Integer.MAX_VALUE, properties.getMaxConnections());
            assertEquals(Integer.MAX_VALUE, properties.getTtl());
            assertEquals(Integer.MAX_VALUE, properties.getConnectTimeout());
        }

        @Test
        @DisplayName("Test với retryException array trống")
        void testWithEmptyRetryExceptionArray() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();
            Integer[] emptyArray = {};

            // When
            properties.setRetryException(emptyArray);

            // Then
            assertArrayEquals(emptyArray, properties.getRetryException());
        }

        @Test
        @DisplayName("Test với retryException array null")
        void testWithNullRetryExceptionArray() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();

            // When
            properties.setRetryException(null);

            // Then
            assertNull(properties.getRetryException());
        }
    }

    @Nested
    @DisplayName("Test data integrity")
    class DataIntegrityTests {

        @Test
        @DisplayName("Test tất cả properties có thể được set và get độc lập")
        void testAllPropertiesIndependently() {
            // Given
            HttpConnPoolProperties properties = new HttpConnPoolProperties();

            // When - Set all properties to unique values
            properties.setMaxConnections(1);
            properties.setMaxPerConnections(2);
            properties.setTtl(3);
            properties.setConnectTimeout(4);
            properties.setSocketTimeout(5);
            properties.setInactiveValidationTime(6);
            properties.setMaxIdleTime(7);
            properties.setLeaseRequestTimeout(8);
            properties.setEvictExpiredConnections(true);
            properties.setEvictIdleConnections(true);
            properties.setRetryLimit(9);
            properties.setRetryWaitTimeMillis(10);
            properties.setRetryException(new Integer[]{11, 12});

            // Then - Verify all values are stored and retrieved correctly
            assertAll("All properties should maintain their values independently",
                    () -> assertEquals(1, properties.getMaxConnections()),
                    () -> assertEquals(2, properties.getMaxPerConnections()),
                    () -> assertEquals(3, properties.getTtl()),
                    () -> assertEquals(4, properties.getConnectTimeout()),
                    () -> assertEquals(5, properties.getSocketTimeout()),
                    () -> assertEquals(6, properties.getInactiveValidationTime()),
                    () -> assertEquals(7, properties.getMaxIdleTime()),
                    () -> assertEquals(8, properties.getLeaseRequestTimeout()),
                    () -> assertTrue(properties.isEvictExpiredConnections()),
                    () -> assertTrue(properties.isEvictIdleConnections()),
                    () -> assertEquals(9, properties.getRetryLimit()),
                    () -> assertEquals(10, properties.getRetryWaitTimeMillis()),
                    () -> assertArrayEquals(new Integer[]{11, 12}, properties.getRetryException())
            );
        }
    }
}