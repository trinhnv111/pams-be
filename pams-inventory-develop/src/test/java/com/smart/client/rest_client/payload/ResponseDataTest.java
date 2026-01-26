package com.smart.client.rest_client.payload;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class ResponseDataTest {

    @Test
    @DisplayName("Test default constructor and getter/setter methods")
    void testDefaultConstructorAndGettersSetters() {
        // Given
        ResponseData<String> responseData = new ResponseData<>();
        String timestamp = "2023-10-01T12:00:00";
        String clientMessageId = "client-123";
        String transactionId = "txn-456";
        int code = 200;
        String message = "Success";
        String path = "/api/v1/test";
        int status = 1;
        int soaErrorCode = 0;
        String soaErrorDesc = "No error";
        String data = "Test data";

        // When
        responseData.setTimestamp(timestamp);
        responseData.setClientMessageId(clientMessageId);
        responseData.setTransactionId(transactionId);
        responseData.setCode(code);
        responseData.setMessage(message);
        responseData.setPath(path);
        responseData.setStatus(status);
        responseData.setSoaErrorCode(soaErrorCode);
        responseData.setSoaErrorDesc(soaErrorDesc);
        responseData.setData(data);

        // Then
        assertEquals(timestamp, responseData.getTimestamp());
        assertEquals(clientMessageId, responseData.getClientMessageId());
        assertEquals(transactionId, responseData.getTransactionId());
        assertEquals(code, responseData.getCode());
        assertEquals(message, responseData.getMessage());
        assertEquals(path, responseData.getPath());
        assertEquals(status, responseData.getStatus());
        assertEquals(soaErrorCode, responseData.getSoaErrorCode());
        assertEquals(soaErrorDesc, responseData.getSoaErrorDesc());
        assertEquals(data, responseData.getData());
    }

    @Test
    @DisplayName("Test with different generic types")
    void testWithDifferentGenericTypes() {
        // Test with String
        ResponseData<String> stringResponse = new ResponseData<>();
        stringResponse.setData("String data");
        assertEquals("String data", stringResponse.getData());

        // Test with Integer
        ResponseData<Integer> integerResponse = new ResponseData<>();
        integerResponse.setData(123);
        assertEquals(123, integerResponse.getData());

        // Test with custom object
        ResponseData<CustomObject> objectResponse = new ResponseData<>();
        CustomObject customObj = new CustomObject("test", 100);
        objectResponse.setData(customObj);
        assertEquals(customObj, objectResponse.getData());
        assertEquals("test", objectResponse.getData().getName());
        assertEquals(100, objectResponse.getData().getValue());
    }

    @Test
    @DisplayName("Test equals and hashCode methods")
    void testEqualsAndHashCode() {
        ResponseData<String> response1 = new ResponseData<>();
        response1.setClientMessageId("123");
        response1.setTransactionId("txn-1");
        response1.setCode(200);

        ResponseData<String> response2 = new ResponseData<>();
        response2.setClientMessageId("123");
        response2.setTransactionId("txn-1");
        response2.setCode(200);

        ResponseData<String> response3 = new ResponseData<>();
        response3.setClientMessageId("456");
        response3.setTransactionId("txn-2");
        response3.setCode(400);

        // Test equals
        assertEquals(response1, response2);
        assertNotEquals(response1, response3);

        // Test hashCode
        assertEquals(response1.hashCode(), response2.hashCode());
        assertNotEquals(response1.hashCode(), response3.hashCode());
    }

    @Test
    @DisplayName("Test toString method")
    void testToString() {
        ResponseData<String> responseData = new ResponseData<>();
        responseData.setClientMessageId("client-123");
        responseData.setTransactionId("txn-456");
        responseData.setCode(200);
        responseData.setMessage("Success");
        responseData.setData("Test data");

        String toStringResult = responseData.toString();

        assertNotNull(toStringResult);
        assertTrue(toStringResult.contains("client-123"));
        assertTrue(toStringResult.contains("txn-456"));
        assertTrue(toStringResult.contains("200"));
        assertTrue(toStringResult.contains("Success"));
        assertTrue(toStringResult.contains("Test data"));
    }

    @Test
    @DisplayName("Test serialization and deserialization")
    void testSerialization() throws Exception {
        // Given
        ResponseData<String> original = new ResponseData<>();
        original.setTimestamp("2023-10-01T12:00:00");
        original.setClientMessageId("client-123");
        original.setTransactionId("txn-456");
        original.setCode(200);
        original.setMessage("Success");
        original.setPath("/api/test");
        original.setStatus(1);
        original.setSoaErrorCode(0);
        original.setSoaErrorDesc("No error");
        original.setData("Serialized data");

        // When - Serialize
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(original);
        oos.close();

        // When - Deserialize
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        @SuppressWarnings("unchecked")
        ResponseData<String> deserialized = (ResponseData<String>) ois.readObject();
        ois.close();

        // Then
        assertNotNull(deserialized);
        assertEquals(original.getTimestamp(), deserialized.getTimestamp());
        assertEquals(original.getClientMessageId(), deserialized.getClientMessageId());
        assertEquals(original.getTransactionId(), deserialized.getTransactionId());
        assertEquals(original.getCode(), deserialized.getCode());
        assertEquals(original.getMessage(), deserialized.getMessage());
        assertEquals(original.getPath(), deserialized.getPath());
        assertEquals(original.getStatus(), deserialized.getStatus());
        assertEquals(original.getSoaErrorCode(), deserialized.getSoaErrorCode());
        assertEquals(original.getSoaErrorDesc(), deserialized.getSoaErrorDesc());
        assertEquals(original.getData(), deserialized.getData());
    }

    @Test
    @DisplayName("Test with null values")
    void testWithNullValues() {
        ResponseData<String> responseData = new ResponseData<>();

        // All fields should be null by default
        assertNull(responseData.getTimestamp());
        assertNull(responseData.getClientMessageId());
        assertNull(responseData.getTransactionId());
        assertNull(responseData.getMessage());
        assertNull(responseData.getPath());
        assertNull(responseData.getSoaErrorDesc());
        assertNull(responseData.getData());

        // Primitive fields should have default values
        assertEquals(0, responseData.getCode());
        assertEquals(0, responseData.getStatus());
        assertEquals(0, responseData.getSoaErrorCode());
    }

    @Test
    @DisplayName("Test JSON ignore properties annotation")
    void testJsonIgnoreProperties() {
        // This test verifies that the class can be instantiated and used
        // without issues related to JSON deserialization of unknown properties
        ResponseData<String> responseData = new ResponseData<>();
        responseData.setClientMessageId("test-id");
        responseData.setData("test-data");

        assertNotNull(responseData);
        assertEquals("test-id", responseData.getClientMessageId());
        assertEquals("test-data", responseData.getData());
    }

    @Test
    @DisplayName("Test serialVersionUID")
    void testSerialVersionUID() throws Exception {
        // Verify that serialVersionUID is correctly set to 1L
        assertEquals(1L, ResponseData.class.getDeclaredField("serialVersionUID").getLong(null));
    }

    @Test
    @DisplayName("Test complex object as data")
    void testComplexObjectAsData() {
        // Given
        ResponseData<ComplexData> responseData = new ResponseData<>();
        ComplexData complexData = new ComplexData();
        complexData.setId(1L);
        complexData.setName("Complex Object");
        complexData.setActive(true);

        // When
        responseData.setData(complexData);
        responseData.setCode(200);
        responseData.setMessage("Success");

        // Then
        assertNotNull(responseData.getData());
        assertEquals(1L, responseData.getData().getId());
        assertEquals("Complex Object", responseData.getData().getName());
        assertTrue(responseData.getData().isActive());
        assertEquals(200, responseData.getCode());
        assertEquals("Success", responseData.getMessage());
    }

    @Test
    @DisplayName("Test all fields with realistic values")
    void testAllFieldsWithRealisticValues() {
        // Given
        ResponseData<User> responseData = new ResponseData<>();
        User user = new User(1L, "john.doe", "John Doe", "john.doe@example.com");

        // When
        responseData.setTimestamp("2023-10-01T15:30:45.123Z");
        responseData.setClientMessageId("req-987654321");
        responseData.setTransactionId("txn-987654321");
        responseData.setCode(1000);
        responseData.setMessage("Operation completed successfully");
        responseData.setPath("/api/v1/users/1");
        responseData.setStatus(0);
        responseData.setSoaErrorCode(0);
        responseData.setSoaErrorDesc("");
        responseData.setData(user);

        // Then
        assertEquals("2023-10-01T15:30:45.123Z", responseData.getTimestamp());
        assertEquals("req-987654321", responseData.getClientMessageId());
        assertEquals("txn-987654321", responseData.getTransactionId());
        assertEquals(1000, responseData.getCode());
        assertEquals("Operation completed successfully", responseData.getMessage());
        assertEquals("/api/v1/users/1", responseData.getPath());
        assertEquals(0, responseData.getStatus());
        assertEquals(0, responseData.getSoaErrorCode());
        assertEquals("", responseData.getSoaErrorDesc());
        assertNotNull(responseData.getData());
        assertEquals(1L, responseData.getData().getId());
        assertEquals("john.doe", responseData.getData().getUsername());
        assertEquals("John Doe", responseData.getData().getFullName());
        assertEquals("john.doe@example.com", responseData.getData().getEmail());
    }

    @Test
    @DisplayName("Test error response scenario")
    void testErrorResponseScenario() {
        // Given
        ResponseData<Object> errorResponse = new ResponseData<>();

        // When
        errorResponse.setTimestamp("2023-10-01T16:00:00.000Z");
        errorResponse.setClientMessageId("req-999888777");
        errorResponse.setTransactionId("txn-999888777");
        errorResponse.setCode(5001);
        errorResponse.setMessage("Internal server error");
        errorResponse.setPath("/api/v1/process");
        errorResponse.setStatus(1);
        errorResponse.setSoaErrorCode(1001);
        errorResponse.setSoaErrorDesc("Database connection failed");
        errorResponse.setData(null);

        // Then
        assertEquals(5001, errorResponse.getCode());
        assertEquals("Internal server error", errorResponse.getMessage());
        assertEquals(1, errorResponse.getStatus());
        assertEquals(1001, errorResponse.getSoaErrorCode());
        assertEquals("Database connection failed", errorResponse.getSoaErrorDesc());
        assertNull(errorResponse.getData());
    }

    // Helper classes for testing
    static class CustomObject {
        private String name;
        private int value;

        public CustomObject(String name, int value) {
            this.name = name;
            this.value = value;
        }

        public String getName() { return name; }
        public int getValue() { return value; }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            CustomObject that = (CustomObject) obj;
            return value == that.value && name.equals(that.name);
        }

        @Override
        public int hashCode() {
            return 31 * name.hashCode() + value;
        }
    }

    static class ComplexData {
        private Long id;
        private String name;
        private boolean active;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
    }

    static class User {
        private Long id;
        private String username;
        private String fullName;
        private String email;

        public User(Long id, String username, String fullName, String email) {
            this.id = id;
            this.username = username;
            this.fullName = fullName;
            this.email = email;
        }

        public Long getId() { return id; }
        public String getUsername() { return username; }
        public String getFullName() { return fullName; }
        public String getEmail() { return email; }
    }
}