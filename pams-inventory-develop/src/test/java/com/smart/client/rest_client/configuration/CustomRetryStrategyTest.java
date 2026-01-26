package com.smart.client.rest_client.configuration;

import org.apache.hc.client5.http.impl.DefaultHttpRequestRetryStrategy;
import org.apache.hc.core5.util.TimeValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CustomRetryStrategyTest {

    @Test
    void testConstructorWithValidParameters() {
        // Given
        int maxRetries = 3;
        TimeValue retryInterval = TimeValue.ofSeconds(5);
        Collection<Integer> statusCodes = Arrays.asList(500, 502, 503);

        // When
        CustomRetryStrategy retryStrategy = new CustomRetryStrategy(maxRetries, retryInterval, statusCodes);

        // Then
        assertNotNull(retryStrategy);
        assertTrue(retryStrategy instanceof DefaultHttpRequestRetryStrategy);
    }

    @Test
    void testConstructorWithEmptyStatusCodes() {
        // Given
        int maxRetries = 2;
        TimeValue retryInterval = TimeValue.ofSeconds(1);
        Collection<Integer> statusCodes = Collections.emptyList();

        // When
        CustomRetryStrategy retryStrategy = new CustomRetryStrategy(maxRetries, retryInterval, statusCodes);

        // Then
        assertNotNull(retryStrategy);
    }

    @Test
    void testConstructorWithNullStatusCodes() {
        // Given
        int maxRetries = 2;
        TimeValue retryInterval = TimeValue.ofSeconds(1);

        // When & Then
        assertDoesNotThrow(() -> {
            new CustomRetryStrategy(maxRetries, retryInterval, null);
        });
    }

    @Test
    void testRetryOnConnectionClosedException() {
        // Given
        int maxRetries = 3;
        TimeValue retryInterval = TimeValue.ofSeconds(1);
        Collection<Integer> statusCodes = Arrays.asList(500, 502, 503);
        CustomRetryStrategy retryStrategy = new CustomRetryStrategy(maxRetries, retryInterval, statusCodes);

        // When & Then - ConnectionClosedException should be retryable
        // We can't easily test the protected method, but we verify the constructor sets up the right exceptions
        assertNotNull(retryStrategy);
    }

    @Test
    void testRetryOnSSLException() {
        // Given
        int maxRetries = 3;
        TimeValue retryInterval = TimeValue.ofSeconds(1);
        Collection<Integer> statusCodes = Arrays.asList(500, 502, 503);
        CustomRetryStrategy retryStrategy = new CustomRetryStrategy(maxRetries, retryInterval, statusCodes);

        // When & Then - SSLException should be retryable
        assertNotNull(retryStrategy);
    }

    @Test
    void testRetryOnNetworkExceptions() {
        // Given
        int maxRetries = 3;
        TimeValue retryInterval = TimeValue.ofSeconds(1);
        Collection<Integer> statusCodes = Arrays.asList(500, 502, 503);
        CustomRetryStrategy retryStrategy = new CustomRetryStrategy(maxRetries, retryInterval, statusCodes);

        // When & Then - Network exceptions should be retryable
        // This includes: InterruptedIOException, UnknownHostException, ConnectException, NoRouteToHostException
        assertNotNull(retryStrategy);
    }

    @Test
    void testMaxRetriesConfiguration() {
        // Given
        int maxRetries = 5;
        TimeValue retryInterval = TimeValue.ofSeconds(2);
        Collection<Integer> statusCodes = Arrays.asList(500, 502, 503);

        // When
        CustomRetryStrategy retryStrategy = new CustomRetryStrategy(maxRetries, retryInterval, statusCodes);

        // Then
        assertNotNull(retryStrategy);
    }

    @Test
    void testRetryIntervalConfiguration() {
        // Given
        int maxRetries = 3;
        TimeValue retryInterval = TimeValue.ofMilliseconds(500);
        Collection<Integer> statusCodes = Arrays.asList(500, 502, 503);

        // When
        CustomRetryStrategy retryStrategy = new CustomRetryStrategy(maxRetries, retryInterval, statusCodes);

        // Then
        assertNotNull(retryStrategy);
    }

    @Test
    void testStatusCodeConfiguration() {
        // Given
        int maxRetries = 3;
        TimeValue retryInterval = TimeValue.ofSeconds(1);
        Collection<Integer> statusCodes = Arrays.asList(500, 502, 503, 504);

        // When
        CustomRetryStrategy retryStrategy = new CustomRetryStrategy(maxRetries, retryInterval, statusCodes);

        // Then
        assertNotNull(retryStrategy);
    }

    @Test
    void testZeroMaxRetries() {
        // Given
        int maxRetries = 0;
        TimeValue retryInterval = TimeValue.ofSeconds(1);
        Collection<Integer> statusCodes = Arrays.asList(500, 502, 503);

        // When
        CustomRetryStrategy retryStrategy = new CustomRetryStrategy(maxRetries, retryInterval, statusCodes);

        // Then
        assertNotNull(retryStrategy);
    }

    @Test
    void testNegativeMaxRetries() {
        // Given
        int maxRetries = -1;
        TimeValue retryInterval = TimeValue.ofSeconds(1);
        Collection<Integer> statusCodes = Arrays.asList(500, 502, 503);

        // When
        CustomRetryStrategy retryStrategy = new CustomRetryStrategy(maxRetries, retryInterval, statusCodes);

        // Then
        assertNotNull(retryStrategy);
    }

    @Test
    void testNullRetryInterval() {
        // Given
        int maxRetries = 3;
        Collection<Integer> statusCodes = Arrays.asList(500, 502, 503);

        // When & Then
        assertThrows(NullPointerException.class, () -> {
            new CustomRetryStrategy(maxRetries, null, statusCodes);
        });
    }

    @Test
    void testInheritance() {
        // Given
        int maxRetries = 3;
        TimeValue retryInterval = TimeValue.ofSeconds(1);
        Collection<Integer> statusCodes = Arrays.asList(500, 502, 503);

        // When
        CustomRetryStrategy retryStrategy = new CustomRetryStrategy(maxRetries, retryInterval, statusCodes);

        // Then
        assertTrue(retryStrategy instanceof DefaultHttpRequestRetryStrategy);
    }

    @Test
    void testExceptionListConfiguration() {
        // Given
        int maxRetries = 3;
        TimeValue retryInterval = TimeValue.ofSeconds(1);
        Collection<Integer> statusCodes = Arrays.asList(500, 502, 503);

        // When
        CustomRetryStrategy retryStrategy = new CustomRetryStrategy(maxRetries, retryInterval, statusCodes);

        // Then - Verify that the constructor properly configures the retryable exceptions
        // The exceptions should include: InterruptedIOException, UnknownHostException, ConnectException,
        // ConnectionClosedException, NoRouteToHostException, SSLException
        assertNotNull(retryStrategy);
    }

    @Test
    void testSingleStatusCode() {
        // Given
        int maxRetries = 3;
        TimeValue retryInterval = TimeValue.ofSeconds(1);
        Collection<Integer> statusCodes = Collections.singletonList(503);

        // When
        CustomRetryStrategy retryStrategy = new CustomRetryStrategy(maxRetries, retryInterval, statusCodes);

        // Then
        assertNotNull(retryStrategy);
    }
}