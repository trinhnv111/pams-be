package com.smart.client.validate.constraint;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UncapitalizeTest {

    private Uncapitalize uncapitalize = new Uncapitalize();

    @Mock
    private JsonParser jsonParser;

    @Mock
    private DeserializationContext deserializationContext;

    @Test
    void deserialize_WhenNullInput_ShouldReturnNull() throws IOException {
        // Given
        when(jsonParser.getText()).thenReturn(null);

        // When
        String result = uncapitalize.deserialize(jsonParser, deserializationContext);

        // Then
        assertNull(result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenEmptyString_ShouldReturnNull() throws IOException {
        // Given
        when(jsonParser.getText()).thenReturn("");

        // When
        String result = uncapitalize.deserialize(jsonParser, deserializationContext);

        // Then
        assertNull(result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenBlankString_ShouldReturnNull() throws IOException {
        // Given
        when(jsonParser.getText()).thenReturn("   ");

        // When
        String result = uncapitalize.deserialize(jsonParser, deserializationContext);

        // Then
        assertNull(result);
        verify(jsonParser).getText();
    }

    @ParameterizedTest
    @MethodSource("provideUncapitalizeTestCases")
    void deserialize_WhenValidInput_ShouldUncapitalizeAndTrim(String input, String expected) throws IOException {
        // Given
        when(jsonParser.getText()).thenReturn(input);

        // When
        String result = uncapitalize.deserialize(jsonParser, deserializationContext);

        // Then
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    private static Stream<Arguments> provideUncapitalizeTestCases() {
        return Stream.of(
                // Basic uncapitalize cases
                Arguments.of("Hello", "hello"),
                Arguments.of("HELLO", "hELLO"),
                Arguments.of("hello", "hello"),
                Arguments.of("hELLO", "hELLO"),

                // With spaces - should trim and uncapitalize
                Arguments.of("  Hello  ", "hello"),
                Arguments.of("  HELLO  ", "hELLO"),
                Arguments.of("  hello  ", "hello"),

                // Single character
                Arguments.of("A", "a"),
                Arguments.of("a", "a"),

                // Mixed cases
                Arguments.of("HelloWorld", "helloWorld"),
                Arguments.of("HTTPRequest", "hTTPRequest"),
                Arguments.of("XMLParser", "xMLParser"),

                // Numbers and special characters
                Arguments.of("Hello123", "hello123"),
                Arguments.of("Hello World", "hello world"),
                Arguments.of("Hello-World", "hello-world"),
                Arguments.of("Hello_World", "hello_world"),

                // Already uncapitalized with spaces
                Arguments.of("  helloWorld  ", "helloWorld"),
                Arguments.of("  alreadyuncapitalized  ", "alreadyuncapitalized")
        );
    }

    @Test
    void deserialize_WhenStringStartsWithNonLetter_ShouldReturnSameString() throws IOException {
        // Given
        when(jsonParser.getText()).thenReturn("123Hello");

        // When
        String result = uncapitalize.deserialize(jsonParser, deserializationContext);

        // Then
        assertEquals("123Hello", result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenStringWithLeadingSpacesAndCapital_ShouldTrimAndUncapitalize() throws IOException {
        // Given
        when(jsonParser.getText()).thenReturn("   TestString");

        // When
        String result = uncapitalize.deserialize(jsonParser, deserializationContext);

        // Then
        assertEquals("testString", result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenStringWithTrailingSpaces_ShouldTrim() throws IOException {
        // Given
        when(jsonParser.getText()).thenReturn("TestString   ");

        // When
        String result = uncapitalize.deserialize(jsonParser, deserializationContext);

        // Then
        assertEquals("testString", result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenStringWithSpacesBothSides_ShouldTrimAndUncapitalize() throws IOException {
        // Given
        when(jsonParser.getText()).thenReturn("   TestString   ");

        // When
        String result = uncapitalize.deserialize(jsonParser, deserializationContext);

        // Then
        assertEquals("testString", result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenOnlySpaces_ShouldReturnNull() throws IOException {
        // Given
        when(jsonParser.getText()).thenReturn("     ");

        // When
        String result = uncapitalize.deserialize(jsonParser, deserializationContext);

        // Then
        assertNull(result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenTabCharacters_ShouldTreatAsBlank() throws IOException {
        // Given
        when(jsonParser.getText()).thenReturn("\t\t");

        // When
        String result = uncapitalize.deserialize(jsonParser, deserializationContext);

        // Then
        assertNull(result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenNewlineCharacters_ShouldTreatAsBlank() throws IOException {
        // Given
        when(jsonParser.getText()).thenReturn("\n\n");

        // When
        String result = uncapitalize.deserialize(jsonParser, deserializationContext);

        // Then
        assertNull(result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenMixedWhitespace_ShouldTreatAsBlank() throws IOException {
        // Given
        when(jsonParser.getText()).thenReturn(" \t\n ");

        // When
        String result = uncapitalize.deserialize(jsonParser, deserializationContext);

        // Then
        assertNull(result);
        verify(jsonParser).getText();
    }
}