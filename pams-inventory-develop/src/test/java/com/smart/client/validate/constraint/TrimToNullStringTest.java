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
class TrimToNullStringTest {

    private TrimToNullString trimToNullString;

    @Mock
    private JsonParser jsonParser;

    @Mock
    private DeserializationContext deserializationContext;

    @BeforeEach
    void setUp() {
        trimToNullString = new TrimToNullString();
    }

    @Test
    void deserialize_WhenValueIsNull_ShouldReturnNull() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn(null);

        // Act
        String result = trimToNullString.deserialize(jsonParser, deserializationContext);

        // Assert
        assertNull(result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueIsEmpty_ShouldReturnNull() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn("");

        // Act
        String result = trimToNullString.deserialize(jsonParser, deserializationContext);

        // Assert
        assertNull(result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueIsBlank_ShouldReturnNull() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn("   ");

        // Act
        String result = trimToNullString.deserialize(jsonParser, deserializationContext);

        // Assert
        assertNull(result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueHasNormalText_ShouldReturnSameValue() throws IOException {
        // Arrange
        String input = "hello world";
        String expected = "hello world";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = trimToNullString.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueHasLeadingSpaces_ShouldTrimAndReturn() throws IOException {
        // Arrange
        String input = "  test value";
        String expected = "test value";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = trimToNullString.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueHasTrailingSpaces_ShouldTrimAndReturn() throws IOException {
        // Arrange
        String input = "test value  ";
        String expected = "test value";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = trimToNullString.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueHasLeadingAndTrailingSpaces_ShouldTrimAndReturn() throws IOException {
        // Arrange
        String input = "  test value  ";
        String expected = "test value";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = trimToNullString.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueHasTabs_ShouldTrimAndReturnNull() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn("\t");

        // Act
        String result = trimToNullString.deserialize(jsonParser, deserializationContext);

        // Assert
        assertNull(result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueHasNewlines_ShouldTrimAndReturnNull() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn("\n");

        // Act
        String result = trimToNullString.deserialize(jsonParser, deserializationContext);

        // Assert
        assertNull(result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueHasMixedWhitespace_ShouldTrimAndReturnNull() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn(" \t\n\r ");

        // Act
        String result = trimToNullString.deserialize(jsonParser, deserializationContext);

        // Assert
        assertNull(result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueHasInternalSpaces_ShouldPreserveInternalSpaces() throws IOException {
        // Arrange
        String input = "test    value";
        String expected = "test    value";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = trimToNullString.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueHasSpecialCharacters_ShouldPreserveThem() throws IOException {
        // Arrange
        String input = "  test@123#special  ";
        String expected = "test@123#special";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = trimToNullString.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueHasUnicodeCharacters_ShouldPreserveThem() throws IOException {
        // Arrange
        String input = "  café naïve  ";
        String expected = "café naïve";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = trimToNullString.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueIsSingleCharacter_ShouldReturnIt() throws IOException {
        // Arrange
        String input = " a ";
        String expected = "a";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = trimToNullString.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenContextIsNull_ShouldStillWork() throws IOException {
        // Arrange
        String input = "  test  ";
        String expected = "test";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = trimToNullString.deserialize(jsonParser, null);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueIsVeryLong_ShouldHandleCorrectly() throws IOException {
        // Arrange
        String longString = "  " + "a".repeat(1000) + "  ";
        String expected = "a".repeat(1000);
        when(jsonParser.getText()).thenReturn(longString);

        // Act
        String result = trimToNullString.deserialize(jsonParser, deserializationContext);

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
        String result = trimToNullString.deserialize(jsonParser, deserializationContext);

        // Assert
        assertNull(result);
    }

    @ParameterizedTest
    @MethodSource("validValuesProvider")
    void deserialize_WhenValueIsValid_ShouldTrimAndReturn(String input, String expected) throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = trimToNullString.deserialize(jsonParser, deserializationContext);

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
                Arguments.of(" \t "),
                Arguments.of(" \n "),
                Arguments.of(" \t\n\r "),
                Arguments.of("    ")
        );
    }

    private static Stream<Arguments> validValuesProvider() {
        return Stream.of(
                Arguments.of("hello", "hello"),
                Arguments.of("  hello", "hello"),
                Arguments.of("hello  ", "hello"),
                Arguments.of("  hello  ", "hello"),
                Arguments.of("hello world", "hello world"),
                Arguments.of("  hello world  ", "hello world"),
                Arguments.of("test@123", "test@123"),
                Arguments.of("  test@123  ", "test@123"),
                Arguments.of("a", "a"),
                Arguments.of(" a ", "a"),
                Arguments.of("multiple    spaces", "multiple    spaces"),
                Arguments.of("  multiple    spaces  ", "multiple    spaces"),
                Arguments.of("with numbers 123", "with numbers 123"),
                Arguments.of("  leading and trailing  ", "leading and trailing"),
                Arguments.of("no-spaces", "no-spaces"),
                Arguments.of("café", "café"),
                Arguments.of("  café  ", "café")
        );
    }
}