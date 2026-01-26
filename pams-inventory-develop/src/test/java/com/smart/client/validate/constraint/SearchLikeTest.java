package com.smart.client.validate.constraint;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchLikeTest {

    private SearchLike searchLike;

    @Mock
    private JsonParser jsonParser;

    @Mock
    private DeserializationContext deserializationContext;

    @BeforeEach
    void setUp() {
        searchLike = new SearchLike();
    }

    @Test
    void deserialize_WhenValueIsNull_ShouldReturnNull() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn(null);

        // Act
        String result = searchLike.deserialize(jsonParser, deserializationContext);

        // Assert
        assertNull(result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueIsEmpty_ShouldReturnNull() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn("");

        // Act
        String result = searchLike.deserialize(jsonParser, deserializationContext);

        // Assert
        assertNull(result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueIsBlank_ShouldReturnNull() throws IOException {
        // Arrange
        when(jsonParser.getText()).thenReturn("   ");

        // Act
        String result = searchLike.deserialize(jsonParser, deserializationContext);

        // Assert
        assertNull(result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueHasNormalText_ShouldReturnFormattedString() throws IOException {
        // Arrange
        String input = "hello world";
        String expected = "%HELLO WORLD%";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = searchLike.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueHasLeadingTrailingSpaces_ShouldTrimAndFormat() throws IOException {
        // Arrange
        String input = "  test value  ";
        String expected = "%TEST VALUE%";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = searchLike.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueIsAlreadyUpperCase_ShouldReturnFormattedString() throws IOException {
        // Arrange
        String input = "ALREADY UPPER";
        String expected = "%ALREADY UPPER%";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = searchLike.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueHasMixedCase_ShouldConvertToUpperCase() throws IOException {
        // Arrange
        String input = "MiXeD CaSe";
        String expected = "%MIXED CASE%";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = searchLike.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueHasSpecialCharacters_ShouldPreserveAndFormat() throws IOException {
        // Arrange
        String input = "test@123#special";
        String expected = "%TEST@123#SPECIAL%";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = searchLike.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenValueIsSingleCharacter_ShouldReturnFormattedString() throws IOException {
        // Arrange
        String input = "a";
        String expected = "%A%";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = searchLike.deserialize(jsonParser, deserializationContext);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }

    @Test
    void deserialize_WhenContextIsNull_ShouldStillWork() throws IOException {
        // Arrange
        String input = "test";
        String expected = "%TEST%";
        when(jsonParser.getText()).thenReturn(input);

        // Act
        String result = searchLike.deserialize(jsonParser, null);

        // Assert
        assertEquals(expected, result);
        verify(jsonParser).getText();
    }
}