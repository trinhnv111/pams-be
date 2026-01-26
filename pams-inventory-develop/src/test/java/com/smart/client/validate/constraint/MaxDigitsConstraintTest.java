package com.smart.client.validate.constraint;

import jakarta.validation.ConstraintValidatorContext;
import com.smart.client.validate.annotation.ValidMaxDigits;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MaxDigitsConstraintTest {

    @Mock
    private ValidMaxDigits validMaxDigits;

    @Mock
    private ConstraintValidatorContext constraintValidatorContext;

    @Mock
    private ConstraintValidatorContext.ConstraintViolationBuilder violationBuilder;

    private MaxDigitsConstraint validator;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        validator = new MaxDigitsConstraint();

        when(constraintValidatorContext.buildConstraintViolationWithTemplate(anyString()))
                .thenReturn(violationBuilder);
    }

    @Test
    void initialize_ShouldSetMaxSize() {
        // Given
        when(validMaxDigits.maxSize()).thenReturn(3);

        // When
        validator.initialize(validMaxDigits);

        // Then
        // Verify that maxSize is set correctly (we can test this indirectly through isValid)
        assertTrue(validator.isValid(999L, constraintValidatorContext)); // 3 digits - valid
        assertFalse(validator.isValid(1000L, constraintValidatorContext)); // 4 digits - invalid
    }

    @ParameterizedTest
    @CsvSource({
            "1, 0, true",    // 1 digit max, value 0 (0 digits) - valid
            "1, 9, true",    // 1 digit max, value 9 (1 digit) - valid
            "1, 10, false",  // 1 digit max, value 10 (2 digits) - invalid
            "2, 99, true",   // 2 digits max, value 99 - valid
            "2, 100, false", // 2 digits max, value 100 - invalid
            "3, 999, true",  // 3 digits max, value 999 - valid
            "3, 1000, false" // 3 digits max, value 1000 - invalid
    })
    void isValid_WithVariousMaxSizesAndValues_ShouldReturnExpectedResult(
            int maxSize, long value, boolean expected) {
        // Given
        when(validMaxDigits.maxSize()).thenReturn((int) maxSize);
        validator.initialize(validMaxDigits);

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertEquals(expected, result);
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, 5L, 9L, 99L, 100L, 999L, 1000L})
    void isValid_WithMaxSize3_ShouldAllowUpTo3Digits(long value) {
        // Given
        when(validMaxDigits.maxSize()).thenReturn(3);
        validator.initialize(validMaxDigits);

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        boolean expected = value <= 999L; // 10^3 - 1 = 999
        assertEquals(expected, result,
                String.format("Value %d should be %s for maxSize 3", value, expected ? "valid" : "invalid"));
    }

    @Test
    void isValid_WithNullValue_ShouldReturnTrue() {
        // Given
        when(validMaxDigits.maxSize()).thenReturn(3);
        validator.initialize(validMaxDigits);

        // When
        boolean result = validator.isValid(null, constraintValidatorContext);

        // Then
        assertTrue(result, "Null values should be considered valid");
    }

    @Test
    void isValid_WithNegativeValue_ShouldReturnFalse() {
        // Given
        when(validMaxDigits.maxSize()).thenReturn(3);
        validator.initialize(validMaxDigits);

        // When
        boolean result = validator.isValid(-1L, constraintValidatorContext);

        // Then
        assertFalse(result, "Negative values should be invalid");
    }

    @Test
    void isValid_WithMaxSize1_ShouldAllow0To9() {
        // Given
        when(validMaxDigits.maxSize()).thenReturn(1);
        validator.initialize(validMaxDigits);

        // Test valid values
        assertTrue(validator.isValid(0L, constraintValidatorContext));
        assertTrue(validator.isValid(5L, constraintValidatorContext));
        assertTrue(validator.isValid(9L, constraintValidatorContext));

        // Test invalid values
        assertFalse(validator.isValid(10L, constraintValidatorContext));
        assertFalse(validator.isValid(-1L, constraintValidatorContext));
    }

    @Test
    void isValid_WithMaxSize0_ShouldAllowOnly0() {
        // Given
        when(validMaxDigits.maxSize()).thenReturn(0);
        validator.initialize(validMaxDigits);

        // When & Then
        assertTrue(validator.isValid(0L, constraintValidatorContext));
        assertFalse(validator.isValid(1L, constraintValidatorContext));
        assertFalse(validator.isValid(-1L, constraintValidatorContext));
    }

    @Test
    void isValid_WithLargeMaxSize_ShouldHandleCorrectly() {
        // Given
        when(validMaxDigits.maxSize()).thenReturn(10);
        validator.initialize(validMaxDigits);

        long maxAllowedValue = (long) Math.pow(10, 10) - 1; // 9999999999

        // When & Then
        assertTrue(validator.isValid(maxAllowedValue, constraintValidatorContext));
        assertFalse(validator.isValid(maxAllowedValue + 1, constraintValidatorContext));
        assertTrue(validator.isValid(0L, constraintValidatorContext));
    }
}