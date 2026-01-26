package com.smart.client.log;

import com.smart.client.utils.Const;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.MDC;
import org.zalando.logbook.Correlation;
import org.zalando.logbook.Precorrelation;

import java.time.Duration;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CustomHttpLogWriterTest {

    private CustomHttpLogWriter customHttpLogWriter = new CustomHttpLogWriter();

    @Test
    void testWritePrecorrelationCallsGetId() {
        // Given
        Precorrelation precorrelation = mock(Precorrelation.class);
        String request = "HTTP Request";
        String correlationId = "test-id";

        when(precorrelation.getId()).thenReturn(correlationId);

        // When
        customHttpLogWriter.write(precorrelation, request);

        // Then
        verify(precorrelation).getId();
    }

    @Test
    void testWriteCorrelationCallsGetIdAndGetDuration() {
        // Given
        Correlation correlation = mock(Correlation.class);
        String response = "HTTP Response";
        String correlationId = "test-id";
        Duration duration = Duration.ofMillis(100L);

        when(correlation.getId()).thenReturn(correlationId);
        when(correlation.getDuration()).thenReturn(duration);

        // When
        customHttpLogWriter.write(correlation, response);

        // Then
        verify(correlation).getId();
        verify(correlation).getDuration();
    }

    @Test
    void testWriteCorrelationHandlesException() {
        // Given
        Correlation correlation = mock(Correlation.class);
        String response = "HTTP Response";
        String correlationId = "test-id";

        when(correlation.getId()).thenReturn(correlationId);
        when(correlation.getDuration()).thenThrow(new RuntimeException("Test exception"));

        // When & Then - should not throw exception
        assertDoesNotThrow(() -> customHttpLogWriter.write(correlation, response));
    }

    @Test
    void testWriteCorrelationWithMDC() {
        // Given
        Correlation correlation = mock(Correlation.class);
        String response = "HTTP Response";
        String correlationId = "test-id";
        Duration duration = Duration.ofMillis(150L);

        when(correlation.getId()).thenReturn(correlationId);
        when(correlation.getDuration()).thenReturn(duration);

        try (MockedStatic<MDC> mdcMock = mockStatic(MDC.class)) {
            // When
            customHttpLogWriter.write(correlation, response);

            // Then
            mdcMock.verify(() -> MDC.put(Const.HttpMonitoringInterceptor.DURATION, "150"));
            mdcMock.verify(() -> MDC.remove(Const.HttpMonitoringInterceptor.DURATION));
        }
    }

    @Test
    void testWritePrecorrelationWithNullThrowsException() {
        assertThrows(NullPointerException.class, () ->
                customHttpLogWriter.write((Precorrelation) null, "request"));
    }

    @Test
    void testWriteCorrelationWithNullThrowsException() {
        assertThrows(NullPointerException.class, () ->
                customHttpLogWriter.write((Correlation) null, "response"));
    }

    @Test
    void testWritePrecorrelationWithNullRequestThrowsException() {
        Precorrelation precorrelation = mock(Precorrelation.class);
        assertThrows(NullPointerException.class, () ->
                customHttpLogWriter.write(precorrelation, null));
    }

    @Test
    void testWriteCorrelationWithNullResponseThrowsException() {
        Correlation correlation = mock(Correlation.class);
        assertThrows(NullPointerException.class, () ->
                customHttpLogWriter.write(correlation, null));
    }
}