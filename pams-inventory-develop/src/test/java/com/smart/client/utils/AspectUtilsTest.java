package com.smart.client.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.reflect.CodeSignature;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AspectUtilsTest {

    @Mock
    private JoinPoint joinPoint;

    @Mock
    private MethodSignature methodSignature;

    @Mock
    private CodeSignature codeSignature;

    private AspectUtils aspectUtils;

    @BeforeEach
    void setUp() {
        aspectUtils = new AspectUtils();
    }

    @Test
    void testGetKeyVal_WithUseArgsHashTrue() {
        // Given
        String value = "testValue";
        String key = "testKey";
        boolean useArgsHash = true;
        Object[] args = new Object[]{"arg1", "arg2"};

        when(joinPoint.getSignature()).thenReturn(codeSignature);
        when(codeSignature.getParameterNames()).thenReturn(new String[]{"param1", "param2"});
        when(joinPoint.getArgs()).thenReturn(args);

        // When
        String result = aspectUtils.getKeyVal(joinPoint, value, key, useArgsHash);

        // Then
        assertNotNull(result);
        assertTrue(result.startsWith("testValue::arg1,arg2"));
        assertTrue(result.contains("_"));
    }

    @Test
    void testGetKeyVal_WithUseArgsHashFalse() {
        // Given
        String value = "testValue";
        String key = "testKey";
        boolean useArgsHash = false;
        Object[] args = new Object[]{"arg1", "arg2"};

        when(joinPoint.getSignature()).thenReturn(codeSignature);
        when(codeSignature.getParameterNames()).thenReturn(new String[]{"param1", "param2"});
        when(joinPoint.getArgs()).thenReturn(args);

        // When
        String result = aspectUtils.getKeyVal(joinPoint, value, key, useArgsHash);

        // Then
        assertNotNull(result);
        assertEquals("testValue::arg1,arg2", result);
        assertFalse(result.contains("_"));
    }

    @Test
    void testGetMethod() {
        // Given
        Method expectedMethod = mock(Method.class);

        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(expectedMethod);

        // When
        Method result = aspectUtils.getMethod(joinPoint);

        // Then
        assertNotNull(result);
        assertEquals(expectedMethod, result);
    }

    @Test
    void testGetMethodActualReturnType() throws NoSuchMethodException {
        // Given
        // Create a method with generic return type for testing
        Method method = TestClass.class.getMethod("getStringList");

        // When
        Type result = aspectUtils.getMethodActualReturnType(method);

        // Then
        assertNotNull(result);
        assertEquals(String.class, result);
    }

    @Test
    void testGetTypeReference() throws NoSuchMethodException {
        // Given
        Method method = TestClass.class.getMethod("getStringList");

        // When
        TypeReference<?> typeReference = aspectUtils.getTypeReference(method);

        // Then
        assertNotNull(typeReference);
        assertEquals(String.class, typeReference.getType());
    }

    @Test
    void testResolveValue_WithValueAndParameters() {
        // Given
        String value = "cachePrefix";
        String key = "defaultKey";
        String[] parameterNames = new String[]{"param1", "param2"};
        Object[] args = new Object[]{"value1", "value2"};

        when(joinPoint.getSignature()).thenReturn(codeSignature);
        when(codeSignature.getParameterNames()).thenReturn(parameterNames);
        when(joinPoint.getArgs()).thenReturn(args);

        // When
        String result = aspectUtils.getKeyVal(joinPoint, value, key, false);

        // Then
        assertNotNull(result);
        assertEquals("cachePrefix::value1,value2", result);
    }

    @Test
    void testResolveValue_WithValueAndNoParameters() {
        // Given
        String value = "cachePrefix";
        String key = "defaultKey";
        String[] parameterNames = new String[]{};
        Object[] args = new Object[]{};

        when(joinPoint.getSignature()).thenReturn(codeSignature);
        when(codeSignature.getParameterNames()).thenReturn(parameterNames);
        when(joinPoint.getArgs()).thenReturn(args);

        // When
        String result = aspectUtils.getKeyVal(joinPoint, value, key, false);

        // Then
        assertNotNull(result);
        assertEquals("cachePrefix::defaultKey", result);
    }

    @Test
    void testResolveValue_WithEmptyValue() {
        // Given
        String value = "";
        String key = "defaultKey";

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> aspectUtils.getKeyVal(joinPoint, value, key, false));

        assertEquals("RedisReactiveCache annotation missing key", exception.getMessage());
    }

    @Test
    void testResolveValue_WithNullValue() {
        // Given
        String value = null;
        String key = "defaultKey";

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> aspectUtils.getKeyVal(joinPoint, value, key, false));

        assertEquals("RedisReactiveCache annotation missing key", exception.getMessage());
    }

    @Test
    void testResolveValue_WithBlankValue() {
        // Given
        String value = "   ";
        String key = "defaultKey";

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> aspectUtils.getKeyVal(joinPoint, value, key, false));

        assertEquals("RedisReactiveCache annotation missing key", exception.getMessage());
    }

    @Test
    void testResolveValue_WithNullArgs() {
        // Given
        String value = "cachePrefix";
        String key = "defaultKey";
        String[] parameterNames = new String[]{"param1"};
        Object[] args = new Object[]{null};

        when(joinPoint.getSignature()).thenReturn(codeSignature);
        when(codeSignature.getParameterNames()).thenReturn(parameterNames);
        when(joinPoint.getArgs()).thenReturn(args);

        // When
        String result = aspectUtils.getKeyVal(joinPoint, value, key, false);

        // Then
        assertNotNull(result);
        assertEquals("cachePrefix::null", result);
    }

    @Test
    void testGetKeyVal_WithArgsHashCalculation() {
        // Given
        String value = "testValue";
        String key = "testKey";
        boolean useArgsHash = true;
        Object[] args = new Object[]{"arg1", 123};

        when(joinPoint.getSignature()).thenReturn(codeSignature);
        when(codeSignature.getParameterNames()).thenReturn(new String[]{"param1", "param2"});
        when(joinPoint.getArgs()).thenReturn(args);

        // When
        String result = aspectUtils.getKeyVal(joinPoint, value, key, useArgsHash);

        // Then
        assertNotNull(result);
        String[] parts = result.split("_");
        assertEquals(2, parts.length);
        assertEquals("testValue::arg1,123", parts[0]);

        // Verify the hash part is a valid integer
        assertDoesNotThrow(() -> Integer.parseInt(parts[1]));
    }

    @Test
    void testGetKeyVal_WithEmptyArgsAndUseArgsHash() {
        // Given
        String value = "testValue";
        String key = "testKey";
        boolean useArgsHash = true;
        Object[] args = new Object[]{};

        when(joinPoint.getSignature()).thenReturn(codeSignature);
        when(codeSignature.getParameterNames()).thenReturn(new String[]{});
        when(joinPoint.getArgs()).thenReturn(args);

        // When
        String result = aspectUtils.getKeyVal(joinPoint, value, key, useArgsHash);

        // Then
        assertNotNull(result);
        assertTrue(result.startsWith("testValue::"));
        assertTrue(result.contains("_"));
    }

    @Test
    void testGetParamNames() throws NoSuchMethodException {
        // Given
        String[] expectedParamNames = new String[]{"param1", "param2"};
        Object[] args = new Object[]{"arg1", "arg2"};

        when(joinPoint.getSignature()).thenReturn(codeSignature);
        when(codeSignature.getParameterNames()).thenReturn(expectedParamNames);
        when(joinPoint.getArgs()).thenReturn(args);

        // This is testing the private method indirectly through public method usage
        String result = aspectUtils.getKeyVal(joinPoint, "test", "key", false);

        // Then
        assertNotNull(result);
        // Verify the parameter names were accessed
        verify(codeSignature).getParameterNames();
    }

    @Test
    void testGetMethodActualReturnType_WithNonParameterizedType() throws NoSuchMethodException {
        // Given
        Method method = TestClass.class.getMethod("getString");

        // When & Then
        // This should throw ClassCastException since getGenericReturnType() returns Class, not ParameterizedType
        assertThrows(ClassCastException.class, () -> aspectUtils.getMethodActualReturnType(method));
    }

    @Test
    void testGetTypeReference_WithNonParameterizedType() throws NoSuchMethodException {
        // Given
        Method method = TestClass.class.getMethod("getString");

        // When & Then
        // This should throw ClassCastException in getMethodActualReturnType
        assertThrows(ClassCastException.class, () -> aspectUtils.getTypeReference(method));
    }

    @Test
    void testComponentAnnotation() {
        // Verify that the class has @Component annotation
        var componentAnnotation = AspectUtils.class.getAnnotation(org.springframework.stereotype.Component.class);
        assertNotNull(componentAnnotation);
    }

    @Test
    void testComplexScenario_MultipleParametersWithDifferentTypes() {
        // Given
        String value = "userCache";
        String key = "userId";
        boolean useArgsHash = false;
        String[] parameterNames = new String[]{"userId", "userName", "age"};
        Object[] args = new Object[]{12345L, "John Doe", 30};

        when(joinPoint.getSignature()).thenReturn(codeSignature);
        when(codeSignature.getParameterNames()).thenReturn(parameterNames);
        when(joinPoint.getArgs()).thenReturn(args);

        // When
        String result = aspectUtils.getKeyVal(joinPoint, value, key, useArgsHash);

        // Then
        assertNotNull(result);
        assertEquals("userCache::12345,John Doe,30", result);
    }

    @Test
    void testEdgeCase_SpecialCharactersInArgs() {
        // Given
        String value = "specialCache";
        String key = "default";
        boolean useArgsHash = false;
        String[] parameterNames = new String[]{"text"};
        Object[] args = new Object[]{"test,with,commas"};

        when(joinPoint.getSignature()).thenReturn(codeSignature);
        when(codeSignature.getParameterNames()).thenReturn(parameterNames);
        when(joinPoint.getArgs()).thenReturn(args);

        // When
        String result = aspectUtils.getKeyVal(joinPoint, value, key, useArgsHash);

        // Then
        assertNotNull(result);
        assertEquals("specialCache::test,with,commas", result);
    }

    @Test
    void testStringUtilsImport() {
        // Verify StringUtils is available and working
        assertTrue(StringUtils.hasText("test"));
        assertFalse(StringUtils.hasText(""));
        assertFalse(StringUtils.hasText("   "));
        assertFalse(StringUtils.hasText(null));
    }

    // Helper test class for method reflection tests
    static class TestClass {
        public List<String> getStringList() {
            return Arrays.asList("test1", "test2");
        }

        public String getString() {
            return "test";
        }

        public void methodWithParams(String param1, Integer param2) {
            // Test method
        }
    }
}