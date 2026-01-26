package com.smart.client.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class BaseResponseFileTest {

    @Test
    @DisplayName("Should create BaseResponseFile with correct values")
    void testConstructorAndGetters() {
        // Given
        byte[] bytes = "test content".getBytes();
        String fileName = "test.txt";
        String mineType = "text/plain";

        // When
        BaseResponseFile responseFile = new BaseResponseFile(bytes, fileName, mineType);

        // Then
        assertArrayEquals(bytes, responseFile.bytes());
        assertEquals(fileName, responseFile.fileName());
        assertEquals(mineType, responseFile.mineType());
    }

    @Test
    @DisplayName("Should return true for equal objects")
    void testEquals_SameObject() {
        // Given
        byte[] bytes = "content".getBytes();
        BaseResponseFile file1 = new BaseResponseFile(bytes, "file.txt", "text/plain");

        // When & Then
        assertTrue(file1.equals(file1));
    }

    @Test
    @DisplayName("Should return true for objects with same values")
    void testEquals_EqualObjects() {
        // Given
        byte[] bytes1 = "content".getBytes();
        byte[] bytes2 = "content".getBytes();
        BaseResponseFile file1 = new BaseResponseFile(bytes1, "file.txt", "text/plain");
        BaseResponseFile file2 = new BaseResponseFile(bytes2, "file.txt", "text/plain");

        // When & Then
        assertTrue(file1.equals(file2));
        assertTrue(file2.equals(file1));
    }

    @Test
    @DisplayName("Should return false for null object")
    void testEquals_NullObject() {
        // Given
        byte[] bytes = "content".getBytes();
        BaseResponseFile file = new BaseResponseFile(bytes, "file.txt", "text/plain");

        // When & Then
        assertFalse(file.equals(null));
    }

    @Test
    @DisplayName("Should return false for different class")
    void testEquals_DifferentClass() {
        // Given
        byte[] bytes = "content".getBytes();
        BaseResponseFile file = new BaseResponseFile(bytes, "file.txt", "text/plain");
        String differentObject = "not a BaseResponseFile";

        // When & Then
        assertFalse(file.equals(differentObject));
    }

    @Test
    @DisplayName("Should return false when bytes are different")
    void testEquals_DifferentBytes() {
        // Given
        byte[] bytes1 = "content1".getBytes();
        byte[] bytes2 = "content2".getBytes();
        BaseResponseFile file1 = new BaseResponseFile(bytes1, "file.txt", "text/plain");
        BaseResponseFile file2 = new BaseResponseFile(bytes2, "file.txt", "text/plain");

        // When & Then
        assertFalse(file1.equals(file2));
    }

    @Test
    @DisplayName("Should return false when fileName is different")
    void testEquals_DifferentFileName() {
        // Given
        byte[] bytes = "content".getBytes();
        BaseResponseFile file1 = new BaseResponseFile(bytes, "file1.txt", "text/plain");
        BaseResponseFile file2 = new BaseResponseFile(bytes, "file2.txt", "text/plain");

        // When & Then
        assertFalse(file1.equals(file2));
    }

    @Test
    @DisplayName("Should return false when mineType is different")
    void testEquals_DifferentMineType() {
        // Given
        byte[] bytes = "content".getBytes();
        BaseResponseFile file1 = new BaseResponseFile(bytes, "file.txt", "text/plain");
        BaseResponseFile file2 = new BaseResponseFile(bytes, "file.txt", "application/pdf");

        // When & Then
        assertFalse(file1.equals(file2));
    }

    @Test
    @DisplayName("Should return false when all fields are different")
    void testEquals_AllFieldsDifferent() {
        // Given
        byte[] bytes1 = "content1".getBytes();
        byte[] bytes2 = "content2".getBytes();
        BaseResponseFile file1 = new BaseResponseFile(bytes1, "file1.txt", "text/plain");
        BaseResponseFile file2 = new BaseResponseFile(bytes2, "file2.txt", "application/pdf");

        // When & Then
        assertFalse(file1.equals(file2));
    }

    @Test
    @DisplayName("Should return true when both bytes arrays are null")
    void testEquals_BothBytesNull() {
        // Given
        BaseResponseFile file1 = new BaseResponseFile(null, "file.txt", "text/plain");
        BaseResponseFile file2 = new BaseResponseFile(null, "file.txt", "text/plain");

        // When & Then
        assertTrue(file1.equals(file2));
    }

    @Test
    @DisplayName("Should return false when one bytes array is null and other is not")
    void testEquals_OneBytesNull() {
        // Given
        byte[] bytes = "content".getBytes();
        BaseResponseFile file1 = new BaseResponseFile(null, "file.txt", "text/plain");
        BaseResponseFile file2 = new BaseResponseFile(bytes, "file.txt", "text/plain");

        // When & Then
        assertFalse(file1.equals(file2));
        assertFalse(file2.equals(file1));
    }

    @Test
    @DisplayName("Should return true when both fileNames are null")
    void testEquals_BothFileNamesNull() {
        // Given
        byte[] bytes = "content".getBytes();
        BaseResponseFile file1 = new BaseResponseFile(bytes, null, "text/plain");
        BaseResponseFile file2 = new BaseResponseFile(bytes, null, "text/plain");

        // When & Then
        assertTrue(file1.equals(file2));
    }

    @Test
    @DisplayName("Should return false when one fileName is null and other is not")
    void testEquals_OneFileNameNull() {
        // Given
        byte[] bytes = "content".getBytes();
        BaseResponseFile file1 = new BaseResponseFile(bytes, null, "text/plain");
        BaseResponseFile file2 = new BaseResponseFile(bytes, "file.txt", "text/plain");

        // When & Then
        assertFalse(file1.equals(file2));
        assertFalse(file2.equals(file1));
    }

    @Test
    @DisplayName("Should return true when both mineTypes are null")
    void testEquals_BothMineTypesNull() {
        // Given
        byte[] bytes = "content".getBytes();
        BaseResponseFile file1 = new BaseResponseFile(bytes, "file.txt", null);
        BaseResponseFile file2 = new BaseResponseFile(bytes, "file.txt", null);

        // When & Then
        assertTrue(file1.equals(file2));
    }

    @Test
    @DisplayName("Should return false when one mineType is null and other is not")
    void testEquals_OneMineTypeNull() {
        // Given
        byte[] bytes = "content".getBytes();
        BaseResponseFile file1 = new BaseResponseFile(bytes, "file.txt", null);
        BaseResponseFile file2 = new BaseResponseFile(bytes, "file.txt", "text/plain");

        // When & Then
        assertFalse(file1.equals(file2));
        assertFalse(file2.equals(file1));
    }

    @Test
    @DisplayName("Should generate same hashCode for equal objects")
    void testHashCode_EqualObjects() {
        // Given
        byte[] bytes1 = "content".getBytes();
        byte[] bytes2 = "content".getBytes();
        BaseResponseFile file1 = new BaseResponseFile(bytes1, "file.txt", "text/plain");
        BaseResponseFile file2 = new BaseResponseFile(bytes2, "file.txt", "text/plain");

        // When & Then
        assertEquals(file1.hashCode(), file2.hashCode());
    }

    @Test
    @DisplayName("Should generate different hashCode for different bytes")
    void testHashCode_DifferentBytes() {
        // Given
        byte[] bytes1 = "content1".getBytes();
        byte[] bytes2 = "content2".getBytes();
        BaseResponseFile file1 = new BaseResponseFile(bytes1, "file.txt", "text/plain");
        BaseResponseFile file2 = new BaseResponseFile(bytes2, "file.txt", "text/plain");

        // When & Then
        assertNotEquals(file1.hashCode(), file2.hashCode());
    }

    @Test
    @DisplayName("Should generate different hashCode for different fileName")
    void testHashCode_DifferentFileName() {
        // Given
        byte[] bytes = "content".getBytes();
        BaseResponseFile file1 = new BaseResponseFile(bytes, "file1.txt", "text/plain");
        BaseResponseFile file2 = new BaseResponseFile(bytes, "file2.txt", "text/plain");

        // When & Then
        assertNotEquals(file1.hashCode(), file2.hashCode());
    }

    @Test
    @DisplayName("Should generate different hashCode for different mineType")
    void testHashCode_DifferentMineType() {
        // Given
        byte[] bytes = "content".getBytes();
        BaseResponseFile file1 = new BaseResponseFile(bytes, "file.txt", "text/plain");
        BaseResponseFile file2 = new BaseResponseFile(bytes, "file.txt", "application/pdf");

        // When & Then
        assertNotEquals(file1.hashCode(), file2.hashCode());
    }

    @Test
    @DisplayName("Should generate hashCode with null bytes")
    void testHashCode_NullBytes() {
        // Given
        BaseResponseFile file = new BaseResponseFile(null, "file.txt", "text/plain");

        // When
        int hashCode = file.hashCode();

        // Then
        assertDoesNotThrow(() -> file.hashCode());
        // Should not throw NPE and return some value
        assertNotNull(Integer.valueOf(hashCode));
    }

    @Test
    @DisplayName("Should generate hashCode with null fileName")
    void testHashCode_NullFileName() {
        // Given
        byte[] bytes = "content".getBytes();
        BaseResponseFile file = new BaseResponseFile(bytes, null, "text/plain");

        // When
        int hashCode = file.hashCode();

        // Then
        assertDoesNotThrow(() -> file.hashCode());
        assertNotNull(Integer.valueOf(hashCode));
    }

    @Test
    @DisplayName("Should generate hashCode with null mineType")
    void testHashCode_NullMineType() {
        // Given
        byte[] bytes = "content".getBytes();
        BaseResponseFile file = new BaseResponseFile(bytes, "file.txt", null);

        // When
        int hashCode = file.hashCode();

        // Then
        assertDoesNotThrow(() -> file.hashCode());
        assertNotNull(Integer.valueOf(hashCode));
    }

    @Test
    @DisplayName("Should generate hashCode with all null fields")
    void testHashCode_AllNullFields() {
        // Given
        BaseResponseFile file = new BaseResponseFile(null, null, null);

        // When
        int hashCode = file.hashCode();

        // Then
        assertDoesNotThrow(() -> file.hashCode());
        assertNotNull(Integer.valueOf(hashCode));
    }

    @Test
    @DisplayName("Should return formatted string without showing bytes content")
    void testToString() {
        // Given
        byte[] bytes = "sensitive content".getBytes();
        String fileName = "document.pdf";
        String mineType = "application/pdf";
        BaseResponseFile file = new BaseResponseFile(bytes, fileName, mineType);

        // When
        String result = file.toString();

        // Then
        assertNotNull(result);
        assertTrue(result.contains("BaseResponseFile{"));
        assertTrue(result.contains("bytes=notShow"));
        assertTrue(result.contains("fileName='document.pdf'"));
        assertTrue(result.contains("mimeType='application/pdf'"));
        assertFalse(result.contains("sensitive content")); // Ensure bytes content is not shown
    }

    @Test
    @DisplayName("Should handle toString with null values")
    void testToString_WithNullValues() {
        // Given
        BaseResponseFile file = new BaseResponseFile(null, null, null);

        // When
        String result = file.toString();

        // Then
        assertNotNull(result);
        assertTrue(result.contains("BaseResponseFile{"));
        assertTrue(result.contains("bytes=notShow"));
        assertTrue(result.contains("fileName='null'"));
        assertTrue(result.contains("mimeType='null'"));
    }

    @Test
    @DisplayName("Should handle toString with empty values")
    void testToString_WithEmptyValues() {
        // Given
        byte[] bytes = new byte[0];
        BaseResponseFile file = new BaseResponseFile(bytes, "", "");

        // When
        String result = file.toString();

        // Then
        assertNotNull(result);
        assertTrue(result.contains("BaseResponseFile{"));
        assertTrue(result.contains("bytes=notShow"));
        assertTrue(result.contains("fileName=''"));
        assertTrue(result.contains("mimeType=''"));
    }

    @Test
    @DisplayName("Should maintain hashCode and equals contract")
    void testHashCodeEqualsContract() {
        // Given
        byte[] bytes1 = "content".getBytes();
        byte[] bytes2 = "content".getBytes();
        BaseResponseFile file1 = new BaseResponseFile(bytes1, "file.txt", "text/plain");
        BaseResponseFile file2 = new BaseResponseFile(bytes2, "file.txt", "text/plain");
        BaseResponseFile file3 = new BaseResponseFile(bytes1, "file.txt", "text/plain");

        // Reflexive
        assertEquals(file1, file1);
        assertEquals(file1.hashCode(), file1.hashCode());

        // Symmetric
        assertEquals(file1, file2);
        assertEquals(file2, file1);
        assertEquals(file1.hashCode(), file2.hashCode());

        // Transitive
        assertEquals(file1, file2);
        assertEquals(file2, file3);
        assertEquals(file1, file3);
        assertEquals(file1.hashCode(), file3.hashCode());

        // Consistent
        assertEquals(file1, file2);
        assertEquals(file1, file2); // Multiple calls should return same result
        assertEquals(file1.hashCode(), file2.hashCode());
        assertEquals(file1.hashCode(), file2.hashCode()); // Multiple calls should return same hash
    }

    @Nested
    @DisplayName("Record-specific behavior tests")
    class RecordSpecificTests {

        @Test
        @DisplayName("Should have generated component methods")
        void testRecordComponents() {
            // Given
            byte[] bytes = "test".getBytes();
            String fileName = "test.txt";
            String mineType = "text/plain";

            // When
            BaseResponseFile file = new BaseResponseFile(bytes, fileName, mineType);

            // Then - Verify record automatically generates accessor methods
            assertArrayEquals(bytes, file.bytes());
            assertEquals(fileName, file.fileName());
            assertEquals(mineType, file.mineType());
        }

        @Test
        @DisplayName("Should create copy with constructor")
        void testRecordConstructorCopy() {
            // Given
            byte[] originalBytes = "original".getBytes();
            BaseResponseFile original = new BaseResponseFile(originalBytes, "original.txt", "text/plain");

            // When - Create a new instance with same values
            BaseResponseFile copy = new BaseResponseFile(originalBytes, "original.txt", "text/plain");

            // Then
            assertEquals(original, copy);
            assertNotSame(original, copy);
        }
    }

    @Test
    @DisplayName("Should handle large byte arrays")
    void testLargeByteArray() {
        // Given
        byte[] largeBytes = new byte[10000];
        Arrays.fill(largeBytes, (byte) 1); // Fill with some data
        BaseResponseFile file = new BaseResponseFile(largeBytes, "large.bin", "application/octet-stream");

        // When & Then
        assertArrayEquals(largeBytes, file.bytes());
        assertEquals("large.bin", file.fileName());
        assertEquals("application/octet-stream", file.mineType());

        // Test equals with same large array
        byte[] largeBytesCopy = Arrays.copyOf(largeBytes, largeBytes.length);
        BaseResponseFile file2 = new BaseResponseFile(largeBytesCopy, "large.bin", "application/octet-stream");
        assertTrue(file.equals(file2));

        // Test hashCode consistency
        assertEquals(file.hashCode(), file2.hashCode());
    }

    @Test
    @DisplayName("Should handle special characters in fileName and mineType")
    void testSpecialCharacters() {
        // Given
        byte[] bytes = "content".getBytes();
        String fileName = "file with spaces & special-chars_123.txt";
        String mineType = "application/vnd.ms-excel; charset=utf-8";

        // When
        BaseResponseFile file = new BaseResponseFile(bytes, fileName, mineType);

        // Then
        assertEquals(fileName, file.fileName());
        assertEquals(mineType, file.mineType());

        // Test equals
        BaseResponseFile file2 = new BaseResponseFile(bytes, fileName, mineType);
        assertTrue(file.equals(file2));
    }
}