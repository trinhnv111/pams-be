package com.smart.client.validate.constraint;

import com.smart.client.validate.annotation.UniquePair;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UniquePairConstraintTest {

    private UniquePairConstraint validator;

    @Mock
    private UniquePair uniquePairAnnotation;

    @Mock
    private ConstraintValidatorContext constraintValidatorContext;

    @Mock
    private ConstraintValidatorContext.ConstraintViolationBuilder constraintViolationBuilder;

    @Mock
    private ConstraintValidatorContext.ConstraintViolationBuilder.NodeBuilderCustomizableContext nodeBuilderCustomizableContext;

    @BeforeEach
    void setUp() {
        validator = new UniquePairConstraint();
    }

    private void setupAnnotation(String[] fields, String message) {
        when(uniquePairAnnotation.fields()).thenReturn(fields);
        when(uniquePairAnnotation.message()).thenReturn(message);
        validator.initialize(uniquePairAnnotation);
    }

    @Test
    void initialize_ShouldSetFieldsAndMessage() {
        // Given
        when(uniquePairAnnotation.fields()).thenReturn(new String[]{"field1", "field2"});
        when(uniquePairAnnotation.message()).thenReturn("Fields must be unique");

        // When
        validator.initialize(uniquePairAnnotation);

        // Then
        verify(uniquePairAnnotation).fields();
        verify(uniquePairAnnotation).message();
    }

    @Test
    void isValid_WhenValueIsNull_ShouldReturnTrue() {
        // Given
        setupAnnotation(new String[]{"field1", "field2"}, "Fields must be unique");

        // When & Then
        assertTrue(validator.isValid(null, constraintValidatorContext));
    }

    @Test
    void isValid_WhenField1ValueIsNull_ShouldReturnTrue() {
        // Given
        setupAnnotation(new String[]{"field1", "field2"}, "Fields must be unique");
        TestObject testObject = new TestObject(null, "value2");

        // When & Then
        assertTrue(validator.isValid(testObject, constraintValidatorContext));
    }

    @Test
    void isValid_WhenField2ValueIsNull_ShouldReturnTrue() {
        // Given
        setupAnnotation(new String[]{"field1", "field2"}, "Fields must be unique");
        TestObject testObject = new TestObject("value1", null);

        // When & Then
        assertTrue(validator.isValid(testObject, constraintValidatorContext));
    }

    @Test
    void isValid_WhenBothFieldsAreNull_ShouldReturnTrue() {
        // Given
        setupAnnotation(new String[]{"field1", "field2"}, "Fields must be unique");
        TestObject testObject = new TestObject(null, null);

        // When & Then
        assertTrue(validator.isValid(testObject, constraintValidatorContext));
    }

    @Test
    void isValid_WhenFieldValuesAreDifferent_ShouldReturnTrue() {
        // Given
        setupAnnotation(new String[]{"field1", "field2"}, "Fields must be unique");
        TestObject testObject = new TestObject("value1", "value2");

        // When & Then
        assertTrue(validator.isValid(testObject, constraintValidatorContext));
    }

    @Test
    void isValid_WhenFieldValuesAreEqual_ShouldReturnFalseAndSetConstraintViolation() {
        // Given
        setupAnnotation(new String[]{"field1", "field2"}, "Fields must be unique");
        TestObject testObject = new TestObject("sameValue", "sameValue");

        when(constraintValidatorContext.buildConstraintViolationWithTemplate("Fields must be unique"))
                .thenReturn(constraintViolationBuilder);
        when(constraintViolationBuilder.addPropertyNode("field1"))
                .thenReturn(nodeBuilderCustomizableContext);
        when(nodeBuilderCustomizableContext.addConstraintViolation())
                .thenReturn(constraintValidatorContext);

        // When
        boolean result = validator.isValid(testObject, constraintValidatorContext);

        // Then
        assertFalse(result);
        verify(constraintValidatorContext).disableDefaultConstraintViolation();
        verify(constraintValidatorContext).buildConstraintViolationWithTemplate("Fields must be unique");
        verify(constraintViolationBuilder).addPropertyNode("field1");
        verify(nodeBuilderCustomizableContext).addConstraintViolation();
    }

    @ParameterizedTest
    @MethodSource("provideEqualValueTestCases")
    void isValid_WhenFieldValuesAreEqualWithDifferentDataTypes_ShouldReturnFalse(Object value1, Object value2) {
        // Given
        setupAnnotation(new String[]{"field1", "field2"}, "Fields must be unique");
        TestObject testObject = new TestObject(value1, value2);

        when(constraintValidatorContext.buildConstraintViolationWithTemplate(anyString()))
                .thenReturn(constraintViolationBuilder);
        when(constraintViolationBuilder.addPropertyNode(anyString()))
                .thenReturn(nodeBuilderCustomizableContext);
        when(nodeBuilderCustomizableContext.addConstraintViolation())
                .thenReturn(constraintValidatorContext);

        // When
        boolean result = validator.isValid(testObject, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    private static Stream<Arguments> provideEqualValueTestCases() {
        return Stream.of(
                Arguments.of("same", "same"),
                Arguments.of(123, 123),
                Arguments.of(45.67, 45.67),
                Arguments.of(true, true),
                Arguments.of("", "")
        );
    }

    @ParameterizedTest
    @MethodSource("provideDifferentValueTestCases")
    void isValid_WhenFieldValuesAreDifferentWithDifferentDataTypes_ShouldReturnTrue(Object value1, Object value2) {
        // Given
        setupAnnotation(new String[]{"field1", "field2"}, "Fields must be unique");
        TestObject testObject = new TestObject(value1, value2);

        // When & Then
        assertTrue(validator.isValid(testObject, constraintValidatorContext));
    }

    private static Stream<Arguments> provideDifferentValueTestCases() {
        return Stream.of(
                Arguments.of("value1", "value2"),
                Arguments.of(123, 456),
                Arguments.of(45.67, 89.01),
                Arguments.of(true, false),
                Arguments.of("value", ""),
                Arguments.of(null, "value"),
                Arguments.of("value", null)
        );
    }

    // Test classes
    public static class TestObject {
        private Object field1;
        private Object field2;

        public TestObject(Object field1, Object field2) {
            this.field1 = field1;
            this.field2 = field2;
        }

        public Object getField1() {
            return field1;
        }

        public Object getField2() {
            return field2;
        }
    }

    public static class ComplexTestObject {
        private String name;
        private String description;

        public ComplexTestObject(String name, String description) {
            this.name = name;
            this.description = description;
        }

        public String getName() {
            return name;
        }

        public String getDescription() {
            return description;
        }
    }
}