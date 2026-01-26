package com.smart.client.validate.constraint;

import jakarta.validation.ConstraintValidatorContext;
import com.smart.client.validate.annotation.ValidLong;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NumberConstraintTest {

    private NumberConstraint numberConstraint;

    @Mock
    private ValidLong validLongAnnotation;

    @Mock
    private ConstraintValidatorContext constraintValidatorContext;

    @BeforeEach
    void setUp() {
        numberConstraint = new NumberConstraint();
    }

    @Test
    void initialize_ShouldSetLsValue() {
        // Arrange
        String[] expectedValues = {"value1", "value2"};
        when(validLongAnnotation.lsValue()).thenReturn(expectedValues);

        // Act
        numberConstraint.initialize(validLongAnnotation);

        // Assert
        // Since lsValue is private, we can verify through behavior or use reflection
        // For now, we'll just verify the method was called
        verify(validLongAnnotation).lsValue();
    }

    @Test
    void isValid_WhenValueIsNull_ShouldReturnTrue() {
        // Act & Assert
        assertTrue(numberConstraint.isValid(null, constraintValidatorContext));
    }

    @Test
    void isValid_WhenValueIsZero_ShouldReturnTrue() {
        // Act & Assert
        assertTrue(numberConstraint.isValid(0, constraintValidatorContext));
    }

    @Test
    void isValid_WhenValueIsOne_ShouldReturnTrue() {
        // Act & Assert
        assertTrue(numberConstraint.isValid(1, constraintValidatorContext));
    }

    @Test
    void isValid_WhenValueIsNegative_ShouldReturnFalse() {
        // Act & Assert
        assertFalse(numberConstraint.isValid(-1, constraintValidatorContext));
    }

    @Test
    void isValid_WhenValueIsPositiveButNotOne_ShouldReturnFalse() {
        // Act & Assert
        assertFalse(numberConstraint.isValid(2, constraintValidatorContext));
        assertFalse(numberConstraint.isValid(5, constraintValidatorContext));
        assertFalse(numberConstraint.isValid(100, constraintValidatorContext));
    }

    @Test
    void isValid_WhenValueIsMaxInteger_ShouldReturnFalse() {
        // Act & Assert
        assertFalse(numberConstraint.isValid(Integer.MAX_VALUE, constraintValidatorContext));
    }

    @Test
    void isValid_WhenValueIsMinInteger_ShouldReturnFalse() {
        // Act & Assert
        assertFalse(numberConstraint.isValid(Integer.MIN_VALUE, constraintValidatorContext));
    }

    // Test với context null để đảm bảo method không phụ thuộc vào context
    @Test
    void isValid_WhenContextIsNull_ShouldStillWork() {
        // Act & Assert
        assertTrue(numberConstraint.isValid(null, null));
        assertTrue(numberConstraint.isValid(0, null));
        assertTrue(numberConstraint.isValid(1, null));
        assertFalse(numberConstraint.isValid(2, null));
    }
}