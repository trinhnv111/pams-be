package com.smart.client.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

class ResponseDataTest {

    @Test
    @DisplayName("Test constructor mặc định")
    void testDefaultConstructor() {
        // When
        ResponseData<String> response = new ResponseData<>();

        // Then
        assertNotNull(response.getTimestamp());
        assertNull(response.getClientMessageId());
        assertNull(response.getTransactionId());
        assertNull(response.getPath());
        assertEquals(0, response.getCode());
        assertEquals("Successful!", response.getMessage());
        assertEquals(200, response.getStatus());
        assertNull(response.getData());

        // Verify timestamp format
        assertDoesNotThrow(() ->
                LocalDateTime.parse(response.getTimestamp(),
                        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"))
        );
    }

    @Test
    @DisplayName("Test constructor với tham số")
    void testParameterizedConstructor() {
        // Given
        String clientMessageId = "client-123";
        String transactionId = "trans-456";
        String path = "/api/test";

        // When
        ResponseData<String> response = new ResponseData<>(clientMessageId, transactionId, path);

        // Then
        assertNotNull(response.getTimestamp());
        assertEquals(clientMessageId, response.getClientMessageId());
        assertEquals(transactionId, response.getTransactionId());
        assertEquals(path, response.getPath());
        assertEquals(0, response.getCode());
        assertEquals("Successful!", response.getMessage());
        assertEquals(200, response.getStatus());
        assertNull(response.getData());
    }

    @Nested
    @DisplayName("Test method success")
    class SuccessMethodTests {

        @Test
        @DisplayName("Success với dữ liệu hợp lệ")
        void testSuccessWithValidData() {
            // Given
            ResponseData<String> response = new ResponseData<>();
            String testData = "Test Data";

            // When
            ResponseData<String> result = response.success(testData);

            // Then
            assertSame(response, result); // Kiểm tra fluent interface
            assertEquals(testData, response.getData());
            assertEquals("Successful!", response.getMessage());
            assertEquals(0, response.getCode());
            assertEquals(200, response.getStatus());
        }

        @Test
        @DisplayName("Success với null data")
        void testSuccessWithNullData() {
            // Given
            ResponseData<String> response = new ResponseData<>();

            // When
            ResponseData<String> result = response.success(null);

            // Then
            assertSame(response, result);
            assertNull(response.getData());
        }

        @Test
        @DisplayName("Success với complex object")
        void testSuccessWithComplexObject() {
            // Given
            ResponseData<TestObject> response = new ResponseData<>();
            TestObject testObject = new TestObject("test", 123);

            // When
            ResponseData<TestObject> result = response.success(testObject);

            // Then
            assertSame(response, result);
            assertEquals(testObject, response.getData());
            assertEquals("test", response.getData().getName());
            assertEquals(123, response.getData().getValue());
        }
    }

    @Nested
    @DisplayName("Test method error")
    class ErrorMethodTests {

        @Test
        @DisplayName("Error với code, message và status")
        void testErrorWithCodeMessageStatus() {
            // Given
            ResponseData<String> response = new ResponseData<>();
            int errorCode = 404;
            String errorMessage = "Not Found";
            int status = 404;

            // When
            ResponseData<String> result = response.error(errorCode, errorMessage, status);

            // Then
            assertSame(response, result);
            assertEquals(errorCode, response.getCode());
            assertEquals(errorMessage, response.getMessage());
            assertEquals(status, response.getStatus());
            assertNull(response.getData()); // Data không bị ảnh hưởng
        }

        @Test
        @DisplayName("Error với code, message, data và status")
        void testErrorWithCodeMessageDataStatus() {
            // Given
            ResponseData<String> response = new ResponseData<>();
            int errorCode = 500;
            String errorMessage = "Internal Server Error";
            String errorData = "Error Details";
            int status = 500;

            // When
            ResponseData<String> result = response.error(errorCode, errorMessage, errorData, status);

            // Then
            assertSame(response, result);
            assertEquals(errorCode, response.getCode());
            assertEquals(errorMessage, response.getMessage());
            assertEquals(errorData, response.getData());
            assertEquals(status, response.getStatus());
        }

        @Test
        @DisplayName("Error với null data")
        void testErrorWithNullData() {
            // Given
            ResponseData<String> response = new ResponseData<>();

            // When
            ResponseData<String> result = response.error(400, "Bad Request", null, 400);

            // Then
            assertSame(response, result);
            assertEquals(400, response.getCode());
            assertEquals("Bad Request", response.getMessage());
            assertNull(response.getData());
            assertEquals(400, response.getStatus());
        }
    }

    @Test
    @DisplayName("Test setData method")
    void testSetData() {
        // Given
        ResponseData<Integer> response = new ResponseData<>();
        Integer testData = 42;

        // When
        response.setData(testData);

        // Then
        assertEquals(testData, response.getData());
    }


    @Test
    @DisplayName("Test timestamp format và giá trị")
    void testTimestamp() {
        // Given
        ResponseData<String> response1 = new ResponseData<>();

        // Đợi một chút để đảm bảo timestamp khác nhau
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        ResponseData<String> response2 = new ResponseData<>();

        // Then
        assertNotNull(response1.getTimestamp());
        assertNotNull(response2.getTimestamp());
        assertNotEquals(response1.getTimestamp(), response2.getTimestamp());

        // Verify format
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        assertDoesNotThrow(() -> LocalDateTime.parse(response1.getTimestamp(), formatter));
        assertDoesNotThrow(() -> LocalDateTime.parse(response2.getTimestamp(), formatter));
    }

    // Helper class for testing complex objects
    static class TestObject {
        private String name;
        private int value;

        public TestObject(String name, int value) {
            this.name = name;
            this.value = value;
        }

        public String getName() { return name; }
        public int getValue() { return value; }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            TestObject that = (TestObject) obj;
            return value == that.value && name.equals(that.name);
        }
    }
}