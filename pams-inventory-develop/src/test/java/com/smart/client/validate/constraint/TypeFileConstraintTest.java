package com.smart.client.validate.constraint;

import com.smart.client.validate.annotation.ValidTypeFile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TypeFileConstraintTest {

    private TypeFileConstraint validator;

    @Mock
    private ValidTypeFile validTypeFileAnnotation;

    @Mock
    private ConstraintValidatorContext constraintValidatorContext;

    @Mock
    private MultipartFile multipartFile1;

    @Mock
    private MultipartFile multipartFile2;

    @BeforeEach
    void setUp() {
        validator = new TypeFileConstraint();

        // Mock annotation configuration
        when(validTypeFileAnnotation.types()).thenReturn(new String[]{"PDF", "DOC", "JPG"});
        when(validTypeFileAnnotation.maxSize()).thenReturn(5); // 5MB
        when(validTypeFileAnnotation.maxLength()).thenReturn(3);

        validator.initialize(validTypeFileAnnotation);
    }

    @Test
    void isValid_WhenFileListIsNull_ShouldReturnTrue() {
        // When & Then
        assertTrue(validator.isValid(null, constraintValidatorContext));
    }

    @Test
    void isValid_WhenFileListIsEmpty_ShouldReturnTrue() {
        // When & Then
        assertTrue(validator.isValid(Collections.emptyList(), constraintValidatorContext));
    }

    @Test
    void isValid_WhenFileListExceedsMaxLength_ShouldReturnFalse() {
        // Given
        List<MultipartFile> files = Arrays.asList(multipartFile1, multipartFile1, multipartFile1, multipartFile1);

        // When & Then
        assertFalse(validator.isValid(files, constraintValidatorContext));
    }

    @Test
    void isValid_WhenFileHasValidTypeAndSize_ShouldReturnTrue() {
        // Given
        List<MultipartFile> files = Collections.singletonList(multipartFile1);

        when(multipartFile1.getOriginalFilename()).thenReturn("document.pdf");
        when(multipartFile1.getContentType()).thenReturn("application/pdf");
        when(multipartFile1.getSize()).thenReturn(1024 * 1024L); // 1MB

        // When & Then
        assertTrue(validator.isValid(files, constraintValidatorContext));
    }

    @Test
    void isValid_WhenFileHasInvalidExtension_ShouldReturnFalse() {
        // Given
        List<MultipartFile> files = Collections.singletonList(multipartFile1);

        when(multipartFile1.getOriginalFilename()).thenReturn("document.xyz");
        when(multipartFile1.getContentType()).thenReturn("application/xyz");

        // When & Then
        assertFalse(validator.isValid(files, constraintValidatorContext));
    }

    @Test
    void isValid_WhenFileHasBlankFilename_ShouldReturnFalse() {
        // Given
        List<MultipartFile> files = Collections.singletonList(multipartFile1);

        when(multipartFile1.getOriginalFilename()).thenReturn("");
        when(multipartFile1.getContentType()).thenReturn("");

        // When & Then
        assertFalse(validator.isValid(files, constraintValidatorContext));
    }

    @Test
    void isValid_WhenFileHasNullFilename_ShouldReturnFalse() {
        // Given
        List<MultipartFile> files = Collections.singletonList(multipartFile1);

        when(multipartFile1.getOriginalFilename()).thenReturn(null);
        when(multipartFile1.getContentType()).thenReturn(null);

        // When & Then
        assertFalse(validator.isValid(files, constraintValidatorContext));
    }

    @Test
    void isValid_WhenFileHasNoExtension_ShouldReturnFalse() {
        // Given
        List<MultipartFile> files = Collections.singletonList(multipartFile1);

        when(multipartFile1.getOriginalFilename()).thenReturn("document");
        when(multipartFile1.getContentType()).thenReturn("application/octet-stream");

        // When & Then
        assertFalse(validator.isValid(files, constraintValidatorContext));
    }

    @Test
    void isValid_WhenFileExceedsMaxSize_ShouldReturnFalse() {
        // Given
        List<MultipartFile> files = Collections.singletonList(multipartFile1);

        when(multipartFile1.getOriginalFilename()).thenReturn("large.pdf");
        when(multipartFile1.getContentType()).thenReturn("application/pdf");
        when(multipartFile1.getSize()).thenReturn(6 * 1024 * 1024L); // 6MB > 5MB limit

        // When & Then
        assertFalse(validator.isValid(files, constraintValidatorContext));
    }

    @Test
    void isValid_WhenMultipleFilesAllValid_ShouldReturnTrue() {
        // Given
        List<MultipartFile> files = Arrays.asList(multipartFile1, multipartFile2);

        when(multipartFile1.getOriginalFilename()).thenReturn("doc1.pdf");
        when(multipartFile1.getContentType()).thenReturn("application/pdf");
        when(multipartFile1.getSize()).thenReturn(2 * 1024 * 1024L); // 2MB

        when(multipartFile2.getOriginalFilename()).thenReturn("doc2.doc");
        when(multipartFile2.getContentType()).thenReturn("application/doc");
        when(multipartFile2.getSize()).thenReturn(1 * 1024 * 1024L); // 1MB

        // When & Then
        assertTrue(validator.isValid(files, constraintValidatorContext));
    }

    @Test
    void isValid_WhenMultipleFilesOneInvalid_ShouldReturnFalse() {
        // Given
        List<MultipartFile> files = Arrays.asList(multipartFile1, multipartFile2);

        when(multipartFile1.getOriginalFilename()).thenReturn("doc1.pdf");
        when(multipartFile1.getContentType()).thenReturn("application/pdf");
        when(multipartFile1.getSize()).thenReturn(2 * 1024 * 1024L);

        when(multipartFile2.getOriginalFilename()).thenReturn("doc2.xyz");
        when(multipartFile2.getContentType()).thenReturn("application/xyz");
        when(multipartFile2.getSize()).thenReturn(1 * 1024 * 1024L);

        // When & Then
        assertFalse(validator.isValid(files, constraintValidatorContext));
    }

    @Test
    void getFileExtension_WithValidFileName_ShouldReturnCorrectExtension() {
        // When & Then
        assertEquals("application/pdf", TypeFileConstraint.getFileExtension("document.pdf"));
        assertEquals("application/jpg", TypeFileConstraint.getFileExtension("image.jpg"));
        assertEquals("application/doc", TypeFileConstraint.getFileExtension("file.doc"));
    }

    @Test
    void getFileExtension_WithBlankFileName_ShouldReturnEmptyString() {
        // When & Then
        assertEquals("", TypeFileConstraint.getFileExtension(""));
        assertEquals("", TypeFileConstraint.getFileExtension("   "));
    }

    @Test
    void getFileExtension_WithNullFileName_ShouldReturnEmptyString() {
        // When & Then
        assertEquals("", TypeFileConstraint.getFileExtension(null));
    }

    @Test
    void getFileExtension_WithFileNameNoExtension_ShouldReturnEmptyString() {
        // When & Then
        assertEquals("", TypeFileConstraint.getFileExtension("document"));
        assertEquals("", TypeFileConstraint.getFileExtension("file."));
    }

    @Test
    void getFileExtension_WithComplexFileName_ShouldReturnCorrectExtension() {
        // When & Then
        assertEquals("application/pdf", TypeFileConstraint.getFileExtension("my.document.pdf"));
        assertEquals("application/jpg", TypeFileConstraint.getFileExtension("image.final.jpg"));
    }
}