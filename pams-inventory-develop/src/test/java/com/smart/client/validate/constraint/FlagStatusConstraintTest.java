package com.smart.client.validate.constraint;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.smart.client.validate.annotation.ValidFlagStatus;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FlagStatusConstraintTest {

    private FlagStatusConstraint validator;

    @Mock
    private ValidFlagStatus validFlagStatus;

    @Mock
    private ConstraintValidatorContext constraintValidatorContext;

    @BeforeEach
    void setUp() {
        validator = new FlagStatusConstraint();
        validator.initialize(validFlagStatus);
    }

    @Test
    void testIsValid_WhenValueIsNull_ShouldReturnTrue() {
        // Given
        Long value = null;

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void testIsValid_WhenValueIsZero_ShouldReturnTrue() {
        // Given
        Long value = 0L;

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void testIsValid_WhenValueIsOne_ShouldReturnTrue() {
        // Given
        Long value = 1L;

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void testIsValid_WhenValueIsInvalid_ShouldReturnFalse() {
        // Given
        Long value = 2L;

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void testIsValid_WhenValueIsNegative_ShouldReturnFalse() {
        // Given
        Long value = -1L;

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void testIsValid_WhenValueIsLargeNumber_ShouldReturnFalse() {
        // Given
        Long value = 999L;

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void testInitialize_ShouldInitializeSuccessfully() {
        // Given
        FlagStatusConstraint newValidator = new FlagStatusConstraint();

        // When & Then - Should not throw exception
        assertDoesNotThrow(() -> newValidator.initialize(validFlagStatus));
    }
}