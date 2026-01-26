package com.smart.client.validate.constraint;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.smart.client.validate.annotation.ValidInteger;

import jakarta.validation.ConstraintValidatorContext;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ValidIntegerConstraintTest {

    private ValidIntegerConstraint validator;

    @Mock
    private ConstraintValidatorContext constraintValidatorContext;

    @Mock
    private ValidInteger validIntegerAnnotation;

    @BeforeEach
    void setUp() {
        validator = new ValidIntegerConstraint();
    }

    @Test
    void isValid_WhenListContainsInvalidNumber_ShouldThrowException() {
        // Given
        when(validIntegerAnnotation.lsValue()).thenReturn(new String[]{"1", "abc", "3"});
        validator.initialize(validIntegerAnnotation);
        Integer value = 1;

        // When & Then
        assertThrows(NumberFormatException.class, () -> {
            validator.isValid(value, constraintValidatorContext);
        });
    }

    @Test
    void isValid_WhenValueIsNull_ShouldReturnTrue() {
        // Given
        setupValidatorWithValues("1", "2", "3");
        Integer value = null;

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValueIsInAllowedList_ShouldReturnTrue() {
        // Given
        setupValidatorWithValues("1", "2", "3", "10");
        Integer value = 2;

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValueIsNotInAllowedList_ShouldReturnFalse() {
        // Given
        setupValidatorWithValues("1", "2", "3");
        Integer value = 5;

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenValueIsFirstInList_ShouldReturnTrue() {
        // Given
        setupValidatorWithValues("10", "20", "30");
        Integer value = 10;

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValueIsLastInList_ShouldReturnTrue() {
        // Given
        setupValidatorWithValues("10", "20", "30");
        Integer value = 30;

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenListContainsNegativeNumbers_ShouldWorkCorrectly() {
        // Given
        setupValidatorWithValues("-1", "0", "1");
        Integer value = -1;

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenListIsEmpty_ShouldReturnFalseForAnyValue() {
        // Given
        setupValidatorWithValues();
        Integer value = 1;

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenValueIsZero_ShouldWorkCorrectly() {
        // Given
        setupValidatorWithValues("0", "1", "2");
        Integer value = 0;

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenListContainsLargeNumbers_ShouldWorkCorrectly() {
        // Given
        setupValidatorWithValues("1000", "2000", "3000");
        Integer value = 2000;

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValueIsStringRepresentation_ShouldParseCorrectly() {
        // Given
        setupValidatorWithValues("001", "002"); // Test với leading zeros
        Integer value = 1;

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result); // "001" sẽ được parse thành 1
    }

    private void setupValidatorWithValues(String... values) {
        when(validIntegerAnnotation.lsValue()).thenReturn(values);
        validator.initialize(validIntegerAnnotation);
    }
}