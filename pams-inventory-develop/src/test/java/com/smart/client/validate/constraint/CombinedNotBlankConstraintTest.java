package com.smart.client.validate.constraint;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.smart.client.validate.annotation.CombinedNotBlank;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CombinedNotBlankConstraintTest {

    @Mock
    private CombinedNotBlank combinedNotBlank;

    @Mock
    private ConstraintValidatorContext context;

    @Mock
    private ConstraintValidatorContext.ConstraintViolationBuilder builder;

    @Mock
    private ConstraintValidatorContext.ConstraintViolationBuilder.NodeBuilderCustomizableContext nodeBuilder;

    private CombinedNotBlankConstraint validator;

    @BeforeEach
    void setUp() {
        validator = new CombinedNotBlankConstraint();

        // Sử dụng lenient() để tránh UnnecessaryStubbingException
        lenient().when(combinedNotBlank.fields()).thenReturn(new String[]{"field1", "field2", "field3"});
        lenient().when(combinedNotBlank.message()).thenReturn("At least one field must not be blank");

        validator.initialize(combinedNotBlank);
    }

    // Test class for validation
    private static class TestObject {
        private String field1;
        private String field2;
        private String field3;

        public TestObject(String field1, String field2, String field3) {
            this.field1 = field1;
            this.field2 = field2;
            this.field3 = field3;
        }

        public String getField1() { return field1; }
        public String getField2() { return field2; }
        public String getField3() { return field3; }
    }

    private void setupConstraintViolationMocks() {
        when(context.buildConstraintViolationWithTemplate(anyString())).thenReturn(builder);
        when(builder.addPropertyNode(anyString())).thenReturn(nodeBuilder);
        when(nodeBuilder.addConstraintViolation()).thenReturn(context);
    }

    @Test
    void testIsValid_AllFieldsNotEmpty_ShouldReturnTrue() {
        // Given
        TestObject testObject = new TestObject("value1", "value2", "value3");

        // When
        boolean result = validator.isValid(testObject, context);

        // Then
        assertTrue(result);
        verify(context, never()).disableDefaultConstraintViolation();
        verify(context, never()).buildConstraintViolationWithTemplate(anyString());
    }

    @Test
    void testIsValid_OneFieldEmptyOthersNotEmpty_ShouldReturnTrue() {
        // Given
        TestObject testObject = new TestObject("", "value2", "value3");

        // When
        boolean result = validator.isValid(testObject, context);

        // Then
        assertTrue(result);
        verify(context, never()).disableDefaultConstraintViolation();
        verify(context, never()).buildConstraintViolationWithTemplate(anyString());
    }

    @Test
    void testIsValid_TwoFieldsEmptyOneNotEmpty_ShouldReturnTrue() {
        // Given
        TestObject testObject = new TestObject("", "", "value3");

        // When
        boolean result = validator.isValid(testObject, context);

        // Then
        assertTrue(result);
        verify(context, never()).disableDefaultConstraintViolation();
        verify(context, never()).buildConstraintViolationWithTemplate(anyString());
    }

    @Test
    void testIsValid_AllFieldsNull_ShouldReturnFalseAndAddConstraintViolation() {
        // Given
        TestObject testObject = new TestObject(null, null, null);
        setupConstraintViolationMocks();

        // When
        boolean result = validator.isValid(testObject, context);

        // Then
        assertFalse(result);
        verify(context).disableDefaultConstraintViolation();
        verify(context).buildConstraintViolationWithTemplate("At least one field must not be blank");
        verify(builder).addPropertyNode("field3"); // Last field that was checked
        verify(nodeBuilder).addConstraintViolation();
    }

    @Test
    void testIsValid_AllFieldsEmpty_ShouldReturnFalseAndAddConstraintViolation() {
        // Given
        TestObject testObject = new TestObject("", "", "");
        setupConstraintViolationMocks();

        // When
        boolean result = validator.isValid(testObject, context);

        // Then
        assertFalse(result);
        verify(context).disableDefaultConstraintViolation();
        verify(context).buildConstraintViolationWithTemplate("At least one field must not be blank");
        verify(builder).addPropertyNode("field3");
        verify(nodeBuilder).addConstraintViolation();
    }

    @Test
    void testIsValid_AllFieldsBlank_ShouldReturnFalseAndAddConstraintViolation() {
        // Given
        TestObject testObject = new TestObject("   ", "   ", "   ");
        setupConstraintViolationMocks();

        // When
        boolean result = validator.isValid(testObject, context);

        // Then
        assertFalse(result);
        verify(context).disableDefaultConstraintViolation();
        verify(context).buildConstraintViolationWithTemplate("At least one field must not be blank");
        verify(builder).addPropertyNode("field3");
        verify(nodeBuilder).addConstraintViolation();
    }



    @Test
    void testIsValid_MixedEmptyAndValidValues_ShouldReturnTrue() {
        // Given
        TestObject testObject = new TestObject(null, "valid", "");

        // When
        boolean result = validator.isValid(testObject, context);

        // Then
        assertTrue(result);
        verify(context, never()).disableDefaultConstraintViolation();
        verify(context, never()).buildConstraintViolationWithTemplate(anyString());
    }

    @Test
    void testIsValid_NullObject_ShouldReturnTrue() {
        // When
        boolean result = validator.isValid(null, context);

        // Then
        assertTrue(result);
        verify(context, never()).disableDefaultConstraintViolation();
        verify(context, never()).buildConstraintViolationWithTemplate(anyString());
    }

    @Test
    void testIsValid_EmptyFieldsArray_ShouldReturnTrue() {
        // Given
        when(combinedNotBlank.fields()).thenReturn(new String[]{});
        when(combinedNotBlank.message()).thenReturn("At least one field must not be blank");
        validator.initialize(combinedNotBlank);

        TestObject testObject = new TestObject(null, null, null);

        // When
        boolean result = validator.isValid(testObject, context);

        // Then
        assertTrue(result);
        verify(context, never()).disableDefaultConstraintViolation();
        verify(context, never()).buildConstraintViolationWithTemplate(anyString());
    }

    @Test
    void testIsValid_NullFieldsArray_ShouldReturnTrue() {
        // Given
        when(combinedNotBlank.fields()).thenReturn(null);
        when(combinedNotBlank.message()).thenReturn("At least one field must not be blank");
        validator.initialize(combinedNotBlank);

        TestObject testObject = new TestObject(null, null, null);

        // When
        boolean result = validator.isValid(testObject, context);

        // Then
        assertTrue(result);
        verify(context, never()).disableDefaultConstraintViolation();
        verify(context, never()).buildConstraintViolationWithTemplate(anyString());
    }

    @Test
    void testIsValid_WithNonStringFields_ShouldHandleCorrectly() {
        // Test class with different field types
        class MixedTypeObject {
            private Integer intField;
            private Boolean boolField;
            private Object objField;

            public MixedTypeObject(Integer intField, Boolean boolField, Object objField) {
                this.intField = intField;
                this.boolField = boolField;
                this.objField = objField;
            }

            public Integer getIntField() { return intField; }
            public Boolean getBoolField() { return boolField; }
            public Object getObjField() { return objField; }
        }

        // Given - setup validator with mixed type fields
        when(combinedNotBlank.fields()).thenReturn(new String[]{"intField", "boolField", "objField"});
        when(combinedNotBlank.message()).thenReturn("At least one field must not be blank");
        validator.initialize(combinedNotBlank);
        setupConstraintViolationMocks();

        // Test with all null values
        MixedTypeObject allNull = new MixedTypeObject(null, null, null);
        boolean result = validator.isValid(allNull, context);

        // Then
        assertFalse(result);
        verify(context).disableDefaultConstraintViolation();
        verify(context).buildConstraintViolationWithTemplate("At least one field must not be blank");
    }

    @Test
    void testIsValid_OneFieldWithValueOthersNull_ShouldReturnTrue() {
        // Given
        TestObject testObject = new TestObject(null, "validValue", null);

        // When
        boolean result = validator.isValid(testObject, context);

        // Then
        assertTrue(result);
        verify(context, never()).disableDefaultConstraintViolation();
        verify(context, never()).buildConstraintViolationWithTemplate(anyString());
    }

    @Test
    void testIsValid_AllFieldsWithEmptyArray_ShouldReturnFalse() {
        // Given
        TestObject testObject = new TestObject("[]", "[]", "[]");
        setupConstraintViolationMocks();

        // When
        boolean result = validator.isValid(testObject, context);

        // Then
        assertFalse(result);
        verify(context).disableDefaultConstraintViolation();
        verify(context).buildConstraintViolationWithTemplate("At least one field must not be blank");
    }
}