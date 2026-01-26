package com.smart.client.validate.constraint;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.smart.client.validate.annotation.ValidErrorExcel;

import jakarta.validation.ConstraintValidatorContext;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ValidErrorExcelValidatorTest {

    private ValidErrorExcelValidator validator;

    @Mock
    private ConstraintValidatorContext constraintValidatorContext;

    @Mock
    private ConstraintValidatorContext.ConstraintViolationBuilder constraintViolationBuilder;

    @BeforeEach
    void setUp() {
        validator = new ValidErrorExcelValidator();
        validator.initialize(mock(ValidErrorExcel.class));
    }

    @Test
    void isValid_WhenValueIsNull_ShouldReturnTrue() {
        // Given
        String value = null;

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValueIsEmpty_ShouldReturnTrue() {
        // Given
        String value = "";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValueIsBlank_ShouldReturnTrue() {
        // Given
        String value = "   ";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValueIsValidString_ShouldReturnTrue() {
        // Given
        String value = "Valid Excel Data";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValueIsRefError_ShouldReturnFalse() {
        // Given
        String value = "#REF!";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenValueIsValueError_ShouldReturnFalse() {
        // Given
        String value = "#VALUE!";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenValueContainsErrorButNotExactMatch_ShouldReturnTrue() {
        // Given
        String value = "Error: #REF! found";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValueIsCaseSensitiveError_ShouldReturnTrue() {
        // Given
        String value = "#ref!";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void initialize_ShouldNotThrowException() {
        // Given
        ValidErrorExcel annotation = mock(ValidErrorExcel.class);

        // When & Then
        assertDoesNotThrow(() -> validator.initialize(annotation));
    }
}