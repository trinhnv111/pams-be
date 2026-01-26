package com.smart.client.validate.constraint;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConvertNullToZeroTest {

    @Mock
    private JsonParser jsonParser;

    @Mock
    private DeserializationContext deserializationContext;

    private final ConvertNullToZero converter = new ConvertNullToZero();

    @Test
    void testDeserialize_WithNonNullValue_ShouldReturnSameValue() throws IOException {
        // Given
        Integer expectedValue = 42;
        when(jsonParser.readValueAs(Integer.class)).thenReturn(expectedValue);

        // When
        Integer result = converter.deserialize(jsonParser, deserializationContext);

        // Then
        assertEquals(expectedValue, result);
        verify(jsonParser).readValueAs(Integer.class);
    }

    @Test
    void testDeserialize_WithNullValue_ShouldReturnZero() throws IOException {
        // Given
        when(jsonParser.readValueAs(Integer.class)).thenReturn(null);

        // When
        Integer result = converter.deserialize(jsonParser, deserializationContext);

        // Then
        assertEquals(0, result);
        verify(jsonParser).readValueAs(Integer.class);
    }

    @Test
    void testDeserialize_WithIOException_ShouldPropagateException() throws IOException {
        // Given
        when(jsonParser.readValueAs(Integer.class)).thenThrow(new IOException("Test IO Exception"));

        // When & Then
        assertThrows(IOException.class, () -> {
            converter.deserialize(jsonParser, deserializationContext);
        });
        verify(jsonParser).readValueAs(Integer.class);
    }

    @Test
    void testDeserialize_WithJsonProcessingException_ShouldPropagateException() throws IOException {
        // Given
        when(jsonParser.readValueAs(Integer.class))
                .thenThrow(new RuntimeException("JSON processing error",
                        new JsonProcessingException("Invalid JSON") {}));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            converter.deserialize(jsonParser, deserializationContext);
        });
        verify(jsonParser).readValueAs(Integer.class);
    }

    @Test
    void testDeserialize_WithZeroValue_ShouldReturnZero() throws IOException {
        // Given
        Integer expectedValue = 0;
        when(jsonParser.readValueAs(Integer.class)).thenReturn(expectedValue);

        // When
        Integer result = converter.deserialize(jsonParser, deserializationContext);

        // Then
        assertEquals(expectedValue, result);
        verify(jsonParser).readValueAs(Integer.class);
    }

    @Test
    void testDeserialize_WithNegativeValue_ShouldReturnSameValue() throws IOException {
        // Given
        Integer expectedValue = -100;
        when(jsonParser.readValueAs(Integer.class)).thenReturn(expectedValue);

        // When
        Integer result = converter.deserialize(jsonParser, deserializationContext);

        // Then
        assertEquals(expectedValue, result);
        verify(jsonParser).readValueAs(Integer.class);
    }
}