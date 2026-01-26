package com.smart.client.validate.constraint;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.smart.client.validate.annotation.ValidVersion;

import jakarta.validation.ConstraintValidatorContext;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ValidVersionConstraintTest {

    private ValidVersionConstraint validator;

    @Mock
    private ConstraintValidatorContext constraintValidatorContext;

    @Mock
    private ValidVersion validVersionAnnotation;

    @BeforeEach
    void setUp() {
        validator = new ValidVersionConstraint();
        validator.initialize(validVersionAnnotation);
    }

    @Test
    void initialize_ShouldNotThrowException() {
        // Given
        ValidVersionConstraint newValidator = new ValidVersionConstraint();

        // When & Then
        assertDoesNotThrow(() -> newValidator.initialize(validVersionAnnotation));
    }

    @Test
    void isValid_WhenValidVersionFormat_ShouldReturnTrue() {
        // Given
        String version = "1.0.0";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenVersionStartsWithOne_ShouldReturnTrue() {
        // Given
        String version = "1.2.3";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenVersionWithSingleDigitMinor_ShouldReturnTrue() {
        // Given
        String version = "1.5.0";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenVersionWithSingleDigitPatch_ShouldReturnTrue() {
        // Given
        String version = "1.0.9";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenVersionWithMultiDigitMinor_ShouldReturnTrue() {
        // Given
        String version = "1.10.0";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenVersionWithMultiDigitPatch_ShouldReturnTrue() {
        // Given
        String version = "1.0.15";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenVersionStartsWithNine_ShouldReturnTrue() {
        // Given
        String version = "9.8.7";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenVersionIsNull_ShouldReturnFalse() {
        // Given
        String version = null;

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenVersionIsEmpty_ShouldReturnFalse() {
        // Given
        String version = "";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenVersionIsBlank_ShouldReturnFalse() {
        // Given
        String version = "   ";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenVersionStartsWithZero_ShouldReturnFalse() {
        // Given
        String version = "0.1.2";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenVersionMissingPatch_ShouldReturnFalse() {
        // Given
        String version = "1.0";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenVersionMissingMinorAndPatch_ShouldReturnFalse() {
        // Given
        String version = "1";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenVersionHasFourParts_ShouldReturnFalse() {
        // Given
        String version = "1.2.3.4";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenVersionHasLeadingZeros_ShouldReturnFalse() {
        // Given
        String version = "01.2.3";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenVersionHasLetters_ShouldReturnFalse() {
        // Given
        String version = "1.a.3";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenVersionHasSpecialCharacters_ShouldReturnFalse() {
        // Given
        String version = "1.2.3-beta";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenVersionHasSpaces_ShouldReturnFalse() {
        // Given
        String version = "1 .2.3";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenVersionHasNegativeNumbers_ShouldReturnFalse() {
        // Given
        String version = "1.-2.3";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenVersionStartsWithMultipleDigits_ShouldReturnFalse() {
        // Given
        String version = "10.0.0";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertFalse(result); // Chỉ cho phép 1 chữ số ở phần major (1-9)
    }

    @Test
    void isValid_WhenVersionWithTrailingDot_ShouldReturnFalse() {
        // Given
        String version = "1.2.3.";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenVersionWithLeadingDot_ShouldReturnFalse() {
        // Given
        String version = ".1.2.3";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenVersionWithDifferentSeparators_ShouldReturnFalse() {
        // Given
        String version = "1-2-3";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenVersionWithMultipleDots_ShouldReturnFalse() {
        // Given
        String version = "1..2..3";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenMaximumValidVersion_ShouldReturnTrue() {
        // Given
        String version = "9.9.9";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenMinimumValidVersion_ShouldReturnTrue() {
        // Given
        String version = "1.0.0";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenVersionWithLargeNumbers_ShouldReturnTrue() {
        // Given
        String version = "1.99.999";

        // When
        boolean result = validator.isValid(version, constraintValidatorContext);

        // Then
        assertTrue(result); // Minor và patch có thể có nhiều chữ số
    }
}