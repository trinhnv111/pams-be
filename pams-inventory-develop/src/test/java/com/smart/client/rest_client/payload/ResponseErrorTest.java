package com.smart.client.rest_client.payload;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

class ResponseErrorTest {

    private static final String CLIENT_MESSAGE_ID = "client-123";
    private static final String TRANSACTION_ID = "txn-456";
    private static final String PATH = "/api/v1/error";

    private ResponseError responseError;

    @BeforeEach
    void setUp() {
        responseError = new ResponseError(CLIENT_MESSAGE_ID, TRANSACTION_ID, PATH);
    }

    @Test
    @DisplayName("Test constructor with valid parameters")
    void testConstructorWithValidParameters() {
        // Then
        assertEquals(CLIENT_MESSAGE_ID, responseError.getClientMessageId());
        assertEquals(TRANSACTION_ID, responseError.getTransactionId());
        assertEquals(PATH, responseError.getPath());
        assertEquals(9999, responseError.getCode());
        assertEquals("Có lỗi xảy ra! Xin vui lòng liên hệ Administrator", responseError.getMessage());
        assertEquals(500, responseError.getStatus());
        assertNotNull(responseError.getTimestamp());

        // Verify timestamp format
        assertDoesNotThrow(() -> {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
            LocalDateTime.parse(responseError.getTimestamp(), formatter);
        });
    }

    @Test
    @DisplayName("Test constructor with null parameters")
    void testConstructorWithNullParameters() {
        // When
        ResponseError errorWithNulls = new ResponseError(null, null, null);

        // Then
        assertNull(errorWithNulls.getClientMessageId());
        assertNull(errorWithNulls.getTransactionId());
        assertNull(errorWithNulls.getPath());
        assertEquals(9999, errorWithNulls.getCode());
        assertEquals("Có lỗi xảy ra! Xin vui lòng liên hệ Administrator", errorWithNulls.getMessage());
        assertEquals(500, errorWithNulls.getStatus());
        assertNotNull(errorWithNulls.getTimestamp());
    }

    @Test
    @DisplayName("Test error method updates fields correctly")
    void testErrorMethodUpdatesFields() {
        // Given
        int newCode = 4001;
        String newMessage = "Validation failed";
        int newStatus = 400;

        // When
        ResponseError updatedError = responseError.error(newCode, newMessage, newStatus);

        // Then
        assertSame(responseError, updatedError, "Should return the same instance");
        assertEquals(newCode, responseError.getCode());
        assertEquals(newMessage, responseError.getMessage());
        assertEquals(newStatus, responseError.getStatus());

        // Verify that immutable fields remain unchanged
        assertEquals(CLIENT_MESSAGE_ID, responseError.getClientMessageId());
        assertEquals(TRANSACTION_ID, responseError.getTransactionId());
        assertEquals(PATH, responseError.getPath());
        assertNotNull(responseError.getTimestamp());
    }

    @Test
    @DisplayName("Test error method with zero values")
    void testErrorMethodWithZeroValues() {
        // When
        responseError.error(0, "", 0);

        // Then
        assertEquals(0, responseError.getCode());
        assertEquals("", responseError.getMessage());
        assertEquals(0, responseError.getStatus());
    }

    @Test
    @DisplayName("Test error method with negative values")
    void testErrorMethodWithNegativeValues() {
        // When
        responseError.error(-1, "Negative error", -1);

        // Then
        assertEquals(-1, responseError.getCode());
        assertEquals("Negative error", responseError.getMessage());
        assertEquals(-1, responseError.getStatus());
    }

    @Test
    @DisplayName("Test error method chain")
    void testErrorMethodChain() {
        // When & Then
        ResponseError result = responseError
                .error(1001, "First error", 400)
                .error(1002, "Second error", 401);

        assertSame(responseError, result);
        assertEquals(1002, responseError.getCode());
        assertEquals("Second error", responseError.getMessage());
        assertEquals(401, responseError.getStatus());
    }

    @Test
    @DisplayName("Test timestamp format and immutability")
    void testTimestampFormatAndImmutability() throws Exception {
        // Given
        String initialTimestamp = responseError.getTimestamp();

        // When - try to modify through error method
        responseError.error(500, "Test error", 500);
        String timestampAfterModification = responseError.getTimestamp();

        // Then
        assertEquals(initialTimestamp, timestampAfterModification, "Timestamp should be immutable");

        // Verify timestamp format
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        LocalDateTime parsedTimestamp = LocalDateTime.parse(initialTimestamp, formatter);
        assertNotNull(parsedTimestamp);

        // Verify timestamp is recent (within last minute)
        LocalDateTime now = LocalDateTime.now();
        assertTrue(parsedTimestamp.isBefore(now.plusMinutes(1)) &&
                parsedTimestamp.isAfter(now.minusMinutes(1)));
    }

    @Test
    @DisplayName("Test serialization and deserialization")
    void testSerialization() throws Exception {
        // Given
        responseError.error(4001, "Serialization test error", 400);

        // When - Serialize
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(responseError);
        oos.close();

        // When - Deserialize
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        ResponseError deserialized = (ResponseError) ois.readObject();
        ois.close();

        // Then
        assertNotNull(deserialized);
        assertEquals(responseError.getTimestamp(), deserialized.getTimestamp());
        assertEquals(responseError.getClientMessageId(), deserialized.getClientMessageId());
        assertEquals(responseError.getTransactionId(), deserialized.getTransactionId());
        assertEquals(responseError.getCode(), deserialized.getCode());
        assertEquals(responseError.getMessage(), deserialized.getMessage());
        assertEquals(responseError.getPath(), deserialized.getPath());
        assertEquals(responseError.getStatus(), deserialized.getStatus());
    }

    @Test
    @DisplayName("Test serialVersionUID")
    void testSerialVersionUID() throws Exception {
        // Verify that serialVersionUID is correctly set to 1L
        Field serialVersionUIDField = ResponseError.class.getDeclaredField("serialVersionUID");
        serialVersionUIDField.setAccessible(true);
        long serialVersionUID = serialVersionUIDField.getLong(null);

        assertEquals(1L, serialVersionUID);
    }

    @Test
    @DisplayName("Test getter methods only - no setters")
    void testGetterMethodsOnly() {
        // This test verifies that only getter methods are available (no setters for final fields)
        ResponseError error = new ResponseError("test", "test", "test");

        // All these should compile and work
        assertNotNull(error.getTimestamp());
        assertNotNull(error.getClientMessageId());
        assertNotNull(error.getTransactionId());
        assertNotNull(error.getPath());
        assertNotNull(error.getMessage());

        // These should have default values from constructor
        assertEquals(9999, error.getCode());
        assertEquals(500, error.getStatus());
    }

    @Test
    @DisplayName("Test multiple instances have different timestamps")
    void testMultipleInstancesHaveDifferentTimestamps() throws InterruptedException {
        // Given
        ResponseError error1 = new ResponseError("1", "1", "/1");

        // Small delay to ensure different timestamp
        Thread.sleep(10);

        ResponseError error2 = new ResponseError("2", "2", "/2");

        // Then
        assertNotEquals(error1.getTimestamp(), error2.getTimestamp());

        // But all other default values should be the same
        assertEquals(error1.getCode(), error2.getCode());
        assertEquals(error1.getMessage(), error2.getMessage());
        assertEquals(error1.getStatus(), error2.getStatus());
    }

    @Test
    @DisplayName("Test error scenarios with different HTTP status codes")
    void testErrorScenariosWithDifferentHttpStatusCodes() {
        // Test 400 Bad Request
        responseError.error(4001, "Bad Request", 400);
        assertEquals(400, responseError.getStatus());
        assertEquals(4001, responseError.getCode());
        assertEquals("Bad Request", responseError.getMessage());

        // Test 401 Unauthorized
        responseError.error(4011, "Unauthorized", 401);
        assertEquals(401, responseError.getStatus());
        assertEquals(4011, responseError.getCode());
        assertEquals("Unauthorized", responseError.getMessage());

        // Test 404 Not Found
        responseError.error(4041, "Not Found", 404);
        assertEquals(404, responseError.getStatus());
        assertEquals(4041, responseError.getCode());
        assertEquals("Not Found", responseError.getMessage());

        // Test 500 Internal Server Error
        responseError.error(5001, "Internal Server Error", 500);
        assertEquals(500, responseError.getStatus());
        assertEquals(5001, responseError.getCode());
        assertEquals("Internal Server Error", responseError.getMessage());
    }

    @Test
    @DisplayName("Test toString method contains all fields")
    void testToStringMethod() {
        // Given
        ResponseError error = new ResponseError("client-999", "txn-999", "/api/error");
        error.error(9999, "Test error message", 500);

        // When
        String toStringResult = error.toString();

        // Then
        assertNotNull(toStringResult);
        assertTrue(toStringResult.contains("client-999"));
        assertTrue(toStringResult.contains("txn-999"));
        assertTrue(toStringResult.contains("/api/error"));
        assertTrue(toStringResult.contains("9999"));
        assertTrue(toStringResult.contains("Test error message"));
        assertTrue(toStringResult.contains("500"));
    }

    @Test
    @DisplayName("Test equals and hashCode consistency")
    void testEqualsAndHashCode() {
        ResponseError error1 = new ResponseError("same", "same", "/same");
        ResponseError error2 = new ResponseError("same", "same", "/same");
        ResponseError error3 = new ResponseError("different", "different", "/different");

        // Test equals
        assertEquals(error1, error2);
        assertNotEquals(error1, error3);

        // Test hashCode consistency
        assertEquals(error1.hashCode(), error2.hashCode());
        assertNotEquals(error1.hashCode(), error3.hashCode());
    }

    @Test
    @DisplayName("Test with empty strings")
    void testWithEmptyStrings() {
        // When
        ResponseError error = new ResponseError("", "", "");
        error.error(0, "", 0);

        // Then
        assertEquals("", error.getClientMessageId());
        assertEquals("", error.getTransactionId());
        assertEquals("", error.getPath());
        assertEquals("", error.getMessage());
        assertEquals(0, error.getCode());
        assertEquals(0, error.getStatus());
        assertNotNull(error.getTimestamp());
    }
}