package com.smart.client.validate.constraint;

import jakarta.validation.ConstraintValidatorContext;
import com.smart.client.validate.annotation.ValidSizeFile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SizeFileConstraintTest {

    private SizeFileConstraint sizeFileConstraint;

    @Mock
    private ValidSizeFile validSizeFileAnnotation;

    @Mock
    private MultipartFile multipartFile;

    @Mock
    private ConstraintValidatorContext constraintValidatorContext;

    @BeforeEach
    void setUp() {
        sizeFileConstraint = new SizeFileConstraint();
    }

    @Test
    void initialize_ShouldConvertMaxSizeToBytes() {
        // Arrange
        long maxSizeInMB = 5L;
        long expectedMaxSizeInBytes = 5L * 1024L * 1024L;
        when(validSizeFileAnnotation.maxSize()).thenReturn((int) maxSizeInMB);

        // Act
        sizeFileConstraint.initialize(validSizeFileAnnotation);

        // Assert
        // Verify the conversion using reflection to access private field
        // Or test through the behavior in isValid method
        verify(validSizeFileAnnotation).maxSize();

        // Test the behavior by calling isValid with a file of specific size
        when(multipartFile.getSize()).thenReturn(expectedMaxSizeInBytes);
        assertTrue(sizeFileConstraint.isValid(multipartFile, constraintValidatorContext));
    }

    @Test
    void initialize_WithZeroMaxSize_ShouldSetZero() {
        // Arrange
        when(validSizeFileAnnotation.maxSize()).thenReturn(0);

        // Act
        sizeFileConstraint.initialize(validSizeFileAnnotation);

        // Assert
        verify(validSizeFileAnnotation).maxSize();

        // Test behavior
        when(multipartFile.getSize()).thenReturn(0L);
        assertTrue(sizeFileConstraint.isValid(multipartFile, constraintValidatorContext));

        when(multipartFile.getSize()).thenReturn(1L);
        assertFalse(sizeFileConstraint.isValid(multipartFile, constraintValidatorContext));
    }

    @Test
    void initialize_WithLargeMaxSize_ShouldConvertCorrectly() {
        // Arrange
        long maxSizeInMB = 100L;
        long expectedMaxSizeInBytes = 100L * 1024L * 1024L;
        when(validSizeFileAnnotation.maxSize()).thenReturn((int) maxSizeInMB);

        // Act
        sizeFileConstraint.initialize(validSizeFileAnnotation);

        // Assert
        verify(validSizeFileAnnotation).maxSize();

        // Test behavior
        when(multipartFile.getSize()).thenReturn(expectedMaxSizeInBytes);
        assertTrue(sizeFileConstraint.isValid(multipartFile, constraintValidatorContext));
    }

    @Test
    void isValid_WhenFileSizeIsLessThanMaxSize_ShouldReturnTrue() {
        // Arrange
        when(validSizeFileAnnotation.maxSize()).thenReturn(5); // 5MB
        sizeFileConstraint.initialize(validSizeFileAnnotation);

        long fileSize = 3L * 1024L * 1024L; // 3MB
        when(multipartFile.getSize()).thenReturn(fileSize);

        // Act
        boolean result = sizeFileConstraint.isValid(multipartFile, constraintValidatorContext);

        // Assert
        assertTrue(result);
        verify(multipartFile).getSize();
    }

    @Test
    void isValid_WhenFileSizeEqualsMaxSize_ShouldReturnTrue() {
        // Arrange
        when(validSizeFileAnnotation.maxSize()).thenReturn(5); // 5MB
        sizeFileConstraint.initialize(validSizeFileAnnotation);

        long fileSize = 5L * 1024L * 1024L; // 5MB
        when(multipartFile.getSize()).thenReturn(fileSize);

        // Act
        boolean result = sizeFileConstraint.isValid(multipartFile, constraintValidatorContext);

        // Assert
        assertTrue(result);
        verify(multipartFile).getSize();
    }

    @Test
    void isValid_WhenFileSizeIsGreaterThanMaxSize_ShouldReturnFalse() {
        // Arrange
        when(validSizeFileAnnotation.maxSize()).thenReturn(5); // 5MB
        sizeFileConstraint.initialize(validSizeFileAnnotation);

        long fileSize = 6L * 1024L * 1024L; // 6MB
        when(multipartFile.getSize()).thenReturn(fileSize);

        // Act
        boolean result = sizeFileConstraint.isValid(multipartFile, constraintValidatorContext);

        // Assert
        assertFalse(result);
        verify(multipartFile).getSize();
    }

    @Test
    void isValid_WhenFileSizeIsZero_ShouldReturnTrue() {
        // Arrange
        when(validSizeFileAnnotation.maxSize()).thenReturn(5); // 5MB
        sizeFileConstraint.initialize(validSizeFileAnnotation);

        when(multipartFile.getSize()).thenReturn(0L);

        // Act
        boolean result = sizeFileConstraint.isValid(multipartFile, constraintValidatorContext);

        // Assert
        assertTrue(result);
        verify(multipartFile).getSize();
    }

    @Test
    void isValid_WhenFileIsNull_ShouldHandleGracefully() {
        // Arrange
        when(validSizeFileAnnotation.maxSize()).thenReturn(5); // 5MB
        sizeFileConstraint.initialize(validSizeFileAnnotation);

        // Act
        boolean result = sizeFileConstraint.isValid(null, constraintValidatorContext);

        assertFalse(result);
    }

    @Test
    void isValid_WhenGetSizeThrowsException_ShouldReturnFalse() {
        // Arrange
        when(validSizeFileAnnotation.maxSize()).thenReturn(5); // 5MB
        sizeFileConstraint.initialize(validSizeFileAnnotation);

        when(multipartFile.getSize()).thenThrow(new RuntimeException("File access error"));

        // Act
        boolean result = sizeFileConstraint.isValid(multipartFile, constraintValidatorContext);

        // Assert
        assertFalse(result);
        verify(multipartFile).getSize();
    }

    @Test
    void isValid_WithContextNull_ShouldStillWork() {
        // Arrange
        when(validSizeFileAnnotation.maxSize()).thenReturn(5); // 5MB
        sizeFileConstraint.initialize(validSizeFileAnnotation);

        long fileSize = 4L * 1024L * 1024L; // 4MB
        when(multipartFile.getSize()).thenReturn(fileSize);

        // Act
        boolean result = sizeFileConstraint.isValid(multipartFile, null);

        // Assert
        assertTrue(result);
        verify(multipartFile).getSize();
    }

    @Test
    void isValid_WithVeryLargeFile_ShouldHandleCorrectly() {
        // Arrange
        when(validSizeFileAnnotation.maxSize()).thenReturn(1024); // 1GB
        sizeFileConstraint.initialize(validSizeFileAnnotation);

        long fileSize = 1024L * 1024L * 1024L; // 1GB
        when(multipartFile.getSize()).thenReturn(fileSize);

        // Act
        boolean result = sizeFileConstraint.isValid(multipartFile, constraintValidatorContext);

        // Assert
        assertTrue(result);
        verify(multipartFile).getSize();
    }
}