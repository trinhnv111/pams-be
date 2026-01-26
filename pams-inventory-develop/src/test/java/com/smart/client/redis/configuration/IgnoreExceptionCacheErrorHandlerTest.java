package com.smart.client.redis.configuration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IgnoreExceptionCacheErrorHandlerTest {

    @Mock
    private Cache cache;

    @Mock
    private RuntimeException exception;

    private IgnoreExceptionCacheErrorHandler errorHandler = new IgnoreExceptionCacheErrorHandler();

    @Test
    void testHandleCacheGetError() {
        // Given
        Object key = "testKey";
        when(exception.getMessage()).thenReturn("Cache get error");

        // When
        errorHandler.handleCacheGetError(exception, cache, key);

        // Then - Verify that exception.getMessage() was called
        verify(exception, times(1)).getMessage();
        // The method should log the error but not re-throw the exception
    }

    @Test
    void testHandleCachePutError() {
        // Given
        Object key = "testKey";
        Object value = "testValue";
        when(exception.getMessage()).thenReturn("Cache put error");

        // When
        errorHandler.handleCachePutError(exception, cache, key, value);

        // Then - Verify that exception.getMessage() was called
        verify(exception, times(1)).getMessage();
        // The method should log the error but not re-throw the exception
    }

    @Test
    void testHandleCacheEvictError() {
        // Given
        Object key = "testKey";
        when(exception.getMessage()).thenReturn("Cache evict error");

        // When
        errorHandler.handleCacheEvictError(exception, cache, key);

        // Then - Verify that exception.getMessage() was called
        verify(exception, times(1)).getMessage();
        // The method should log the error but not re-throw the exception
    }

    @Test
    void testHandleCacheClearError() {
        // Given
        when(exception.getMessage()).thenReturn("Cache clear error");

        // When
        errorHandler.handleCacheClearError(exception, cache);

        // Then - Verify that exception.getMessage() was called
        verify(exception, times(1)).getMessage();
        // The method should log the error but not re-throw the exception
    }

    @Test
    void testConstructor() {
        // When
        IgnoreExceptionCacheErrorHandler handler = new IgnoreExceptionCacheErrorHandler();

        // Then - Should create instance without throwing exception
        assert handler != null;
    }
}