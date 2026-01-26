package com.smart.client.validate.constraint;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.smart.client.validate.annotation.ValidList;

import jakarta.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ValidListConstraintTest {

    private ValidListConstraint validator;

    @Mock
    private ConstraintValidatorContext constraintValidatorContext;

    @Mock
    private ValidList validListAnnotation;

    @BeforeEach
    void setUp() {
        validator = new ValidListConstraint();
    }

    @Test
    void initialize_ShouldSetMaxSizeAndMinSizeFromAnnotation() {
        // Given
        long expectedMaxSize = 10L;
        long expectedMinSize = 2L;
        when(validListAnnotation.maxSize()).thenReturn((int) expectedMaxSize);
        when(validListAnnotation.minSize()).thenReturn((int) expectedMinSize);

        // When
        validator.initialize(validListAnnotation);

        // Then
        // Có thể thêm getter trong class chính để verify, hoặc test thông qua behavior
        assertDoesNotThrow(() -> validator.isValid(Arrays.asList("item1", "item2"), constraintValidatorContext));
    }

    @Test
    void isValid_WhenListIsNull_ShouldReturnTrue() {
        // Given
        setupValidatorWithSizes(1L, 5L);
        List<?> list = null;

        // When
        boolean result = validator.isValid(list, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenListSizeIsWithinRange_ShouldReturnTrue() {
        // Given
        setupValidatorWithSizes(2L, 4L);
        List<String> list = Arrays.asList("item1", "item2", "item3");

        // When
        boolean result = validator.isValid(list, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenListSizeEqualsMinSize_ShouldReturnTrue() {
        // Given
        setupValidatorWithSizes(2L, 5L);
        List<String> list = Arrays.asList("item1", "item2");

        // When
        boolean result = validator.isValid(list, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenListSizeEqualsMaxSize_ShouldReturnTrue() {
        // Given
        setupValidatorWithSizes(1L, 3L);
        List<String> list = Arrays.asList("item1", "item2", "item3");

        // When
        boolean result = validator.isValid(list, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenListSizeBelowMinSize_ShouldReturnFalse() {
        // Given
        setupValidatorWithSizes(3L, 5L);
        List<String> list = Arrays.asList("item1", "item2");

        // When
        boolean result = validator.isValid(list, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenListSizeAboveMaxSize_ShouldReturnFalse() {
        // Given
        setupValidatorWithSizes(1L, 2L);
        List<String> list = Arrays.asList("item1", "item2", "item3");

        // When
        boolean result = validator.isValid(list, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenListIsEmptyAndMinSizeIsZero_ShouldReturnTrue() {
        // Given
        setupValidatorWithSizes(0L, 5L);
        List<String> list = Collections.emptyList();

        // When
        boolean result = validator.isValid(list, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenListIsEmptyAndMinSizeIsGreaterThanZero_ShouldReturnFalse() {
        // Given
        setupValidatorWithSizes(1L, 5L);
        List<String> list = Collections.emptyList();

        // When
        boolean result = validator.isValid(list, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenMinSizeAndMaxSizeAreSame_ShouldWorkCorrectly() {
        // Given
        setupValidatorWithSizes(3L, 3L);
        List<String> exactSizeList = Arrays.asList("item1", "item2", "item3");
        List<String> smallerList = Arrays.asList("item1", "item2");
        List<String> largerList = Arrays.asList("item1", "item2", "item3", "item4");

        // When & Then
        assertTrue(validator.isValid(exactSizeList, constraintValidatorContext));
        assertFalse(validator.isValid(smallerList, constraintValidatorContext));
        assertFalse(validator.isValid(largerList, constraintValidatorContext));
    }

    @Test
    void isValid_WhenMinSizeIsZeroAndMaxSizeIsZero_ShouldOnlyAllowEmptyOrNull() {
        // Given
        setupValidatorWithSizes(0L, 0L);
        List<String> emptyList = Collections.emptyList();
        List<String> nonEmptyList = Arrays.asList("item1");

        // When & Then
        assertTrue(validator.isValid(null, constraintValidatorContext));
        assertTrue(validator.isValid(emptyList, constraintValidatorContext));
        assertFalse(validator.isValid(nonEmptyList, constraintValidatorContext));
    }

    @Test
    void isValid_WithLargeListSizes_ShouldHandleCorrectly() {
        // Given
        setupValidatorWithSizes(1000L, 5000L);
        List<Integer> largeList = Collections.nCopies(2500, 1); // List với 2500 phần tử

        // When
        boolean result = validator.isValid(largeList, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WithDifferentListTypes_ShouldWorkCorrectly() {
        // Given
        setupValidatorWithSizes(1L, 3L);
        List<Integer> integerList = Arrays.asList(1, 2, 3);
        List<Object> objectList = Arrays.asList("string", 123, new Object());
        List<List<String>> nestedList = Arrays.asList(
                Arrays.asList("a", "b"),
                Arrays.asList("c", "d")
        );

        // When & Then
        assertTrue(validator.isValid(integerList, constraintValidatorContext));
        assertTrue(validator.isValid(objectList, constraintValidatorContext));
        assertTrue(validator.isValid(nestedList, constraintValidatorContext));
    }

    @Test
    void isValid_WhenMinSizeIsGreaterThanMaxSize_ShouldReturnFalseForAllNonEmptyLists() {
        // Given - Trường hợp cấu hình không hợp lệ
        setupValidatorWithSizes(5L, 2L); // minSize > maxSize
        List<String> list = Arrays.asList("item1", "item2", "item3");

        // When
        boolean result = validator.isValid(list, constraintValidatorContext);

        // Then
        assertFalse(result); // Vì 3 >= 5 là false
    }

    @Test
    void isValid_WhenMinSizeIsGreaterThanMaxSizeAndListIsEmpty_ShouldReturnFalse() {
        // Given
        setupValidatorWithSizes(5L, 2L); // minSize > maxSize
        List<String> emptyList = Collections.emptyList();

        // When
        boolean result = validator.isValid(emptyList, constraintValidatorContext);

        // Then
        assertFalse(result); // Vì 0 >= 5 là false
    }

    private void setupValidatorWithSizes(long minSize, long maxSize) {
        when(validListAnnotation.minSize()).thenReturn((int) minSize);
        when(validListAnnotation.maxSize()).thenReturn((int) maxSize);
        validator.initialize(validListAnnotation);
    }
}