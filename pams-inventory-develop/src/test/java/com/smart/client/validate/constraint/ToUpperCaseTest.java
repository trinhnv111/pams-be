package com.smart.client.validate.constraint;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ToUpperCaseTest {

    private ToUpperCase toUpperCase;

    @Mock
    private JsonParser jsonParser;

    @Mock
    private DeserializationContext deserializationContext;

    @BeforeEach
    void setUp() {
        toUpperCase = new ToUpperCase();
    }

    @Test
    void deserialize_WhenValueIsNull_ShouldReturnNull() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn(null);

        // Act
        String result = toUpperCase.deserialize(jsonParser, deserializationContext);

        // Assert
        assertNull(result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueIsEmpty_ShouldReturnNull() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn("");

        // Act
        String result = toUpperCase.deserialize(jsonParser, deserializationContext);

        // Assert
        assertNull(result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueIsBlank_ShouldReturnNull() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn("   ");

        // Act
        String result = toUpperCase.deserialize(jsonParser, deserializationContext);

        // Assert
        assertNull(result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueHasNormalText_ShouldReturnUpperCase() throws IOException {
        // Arrange
        String input = "hello world";
        String expected = "HELLO WORLD";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = toUpperCase.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueHasLeadingTrailingSpaces_ShouldTrimAndUpperCase() throws IOException {
        // Arrange
        String input = "  test value  ";
        String expected = "TEST VALUE";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = toUpperCase.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueIsAlreadyUpperCase_ShouldReturnSameValue() throws IOException {
        // Arrange
        String input = "ALREADY UPPER";
        String expected = "ALREADY UPPER";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = toUpperCase.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueHasMixedCase_ShouldConvertToUpperCase() throws IOException {
        // Arrange
        String input = "MiXeD CaSe";
        String expected = "MIXED CASE";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = toUpperCase.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueHasSpecialCharacters_ShouldPreserveAndUpperCase() throws IOException {
        // Arrange
        String input = "test@123#special";
        String expected = "TEST@123#SPECIAL";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = toUpperCase.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueHasUnicodeCharacters_ShouldConvertToUpperCase() throws IOException {
        // Arrange
        String input = "café naïve";
        String expected = "CAFÉ NAÏVE";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = toUpperCase.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueIsSingleCharacter_ShouldReturnUpperCase() throws IOException {
        // Arrange
        String input = "a";
        String expected = "A";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = toUpperCase.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueHasMultipleSpaces_ShouldTrimAndPreserveInternalSpaces() throws IOException {
        // Arrange
        String input = "  multiple    spaces  ";
        String expected = "MULTIPLE    SPACES";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = toUpperCase.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenContextIsNull_ShouldStillWork() throws IOException {
        // Arrange
        String input = "test";
        String expected = "TEST";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = toUpperCase.deserialize(jsonParser, null);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @MethodSource("blankValuesProvider")
    void deserialize_WhenValueIsBlank_ShouldReturnNull(String input) throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = toUpperCase.deserialize(jsonParser, deserializationContext);

        // Assert
        assertNull(result);
    }

    @ParameterizedTest
    @MethodSource("validValuesProvider")
    void deserialize_WhenValueIsValid_ShouldReturnUpperCaseAndTrimmed(String input, String expected) throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = toUpperCase.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
    }

    private static Stream<Arguments> blankValuesProvider() {
        return Stream.of(
                Arguments.of((String) null),
                Arguments.of(""),
                Arguments.of("   "),
                Arguments.of("\t"),
                Arguments.of("\n"),
                Arguments.of("\r"),
                Arguments.of(" \t\n\r ")
        );
    }

    private static Stream<Arguments> validValuesProvider() {
        return Stream.of(
                Arguments.of("hello", "HELLO"),
                Arguments.of("HELLO", "HELLO"),
                Arguments.of("  hello  ", "HELLO"),
                Arguments.of("Hello World", "HELLO WORLD"),
                Arguments.of("test@123", "TEST@123"),
                Arguments.of("a", "A"),
                Arguments.of("multiple    spaces", "MULTIPLE    SPACES"),
                Arguments.of("lowercase", "LOWERCASE"),
                Arguments.of("UPPERCASE", "UPPERCASE"),
                Arguments.of("MixedCase", "MIXEDCASE"),
                Arguments.of("with numbers 123", "WITH NUMBERS 123"),
                Arguments.of("  leading and trailing  ", "LEADING AND TRAILING")
        );
    }

    // Test edge case: very long string
    @Test
    void deserialize_WhenValueIsVeryLong_ShouldHandleCorrectly() throws IOException {
        // Arrange
        String longString = "a".repeat(1000);
        String expected = "A".repeat(1000);
        when(jsonParser.getText()).thenReturn(longString);

        // Act
        String result = toUpperCase.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    // Test Turkish locale specific case (if applicable)
    @Test
    void deserialize_WhenValueHasTurkishCharacters_ShouldConvertToUpperCase() throws IOException {
        // Arrange
        String input = "ışık"; // Turkish characters
        String expected = "IŞIK"; // Turkish uppercase
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = toUpperCase.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }
}