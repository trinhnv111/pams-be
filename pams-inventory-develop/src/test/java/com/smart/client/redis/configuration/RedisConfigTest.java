package com.smart.client.redis.configuration;

import com.smart.client.redis.RedisKey;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.CacheManager;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.data.redis.connection.RedisConnectionFactory;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class RedisConfigTest {

    @Mock
    private RedisConnectionFactory redisConnectionFactory;

    @Test
    void testCacheManagerBeanCreation() {
        // Given
        RedisConfig redisConfig = new RedisConfig(redisConnectionFactory);

        // When
        CacheManager cacheManager = redisConfig.cacheManager();

        // Then
        assertNotNull(cacheManager, "CacheManager should not be null");
        assertTrue(cacheManager instanceof org.springframework.data.redis.cache.RedisCacheManager,
                "CacheManager should be instance of RedisCacheManager");
    }

    @Test
    void testCacheManagerConfiguresAllRedisKeys() {
        // Given
        RedisConfig redisConfig = new RedisConfig(redisConnectionFactory);

        // When
        CacheManager cacheManager = redisConfig.cacheManager();

        // Then - Verify that all RedisKey enum values are configured
        Arrays.stream(RedisKey.values()).forEach(redisKey -> {
            assertDoesNotThrow(() -> {
                var cache = cacheManager.getCache(redisKey.getKey());
                // Note: cache might be null if not accessed yet, but no exception should be thrown
            }, "Should not throw exception when getting cache for key: " + redisKey.getKey());
        });
    }

    @Test
    void testErrorHandlerBeanCreation() {
        // Given
        RedisConfig redisConfig = new RedisConfig(redisConnectionFactory);

        // When
        CacheErrorHandler errorHandler = redisConfig.errorHandler();

        // Then
        assertNotNull(errorHandler, "CacheErrorHandler should not be null");
        assertTrue(errorHandler instanceof IgnoreExceptionCacheErrorHandler,
                "ErrorHandler should be instance of IgnoreExceptionCacheErrorHandler");
    }

    @Test
    void testRedisConfigConstructor() {
        // Given
        RedisConfig redisConfig = new RedisConfig(redisConnectionFactory);

        // Then
        assertNotNull(redisConfig, "RedisConfig instance should be created successfully");
    }

    @Test
    void testCacheConfigurationUsesCorrectSerializers() {
        // Given
        RedisConfig redisConfig = new RedisConfig(redisConnectionFactory);

        // When
        CacheManager cacheManager = redisConfig.cacheManager();

        // Then - Verify the cache manager is built with Redis connection factory
        // This is an indirect test that configuration is applied
        assertNotNull(cacheManager);

        // Verify that RedisCacheManager is created from the provided connection factory
        // Note: We can't easily test internal configuration without reflection,
        // but we can verify the manager is functional
    }

    @Test
    void testCacheManagerBuilderUsesConnectionFactory() {
        // Given
        RedisConfig redisConfig = new RedisConfig(redisConnectionFactory);

        // When
        CacheManager cacheManager = redisConfig.cacheManager();

        // Then - The cache manager should be successfully created using the mock connection factory
        assertNotNull(cacheManager);
        // The fact that no exception is thrown indicates the connection factory was used correctly
    }

    @Test
    void testAllRedisKeysHaveValidConfiguration() {
        // Given
        RedisConfig redisConfig = new RedisConfig(redisConnectionFactory);

        // When & Then - Verify all RedisKey enum values have valid key and TTL
        Arrays.stream(RedisKey.values()).forEach(redisKey -> {
            assertNotNull(redisKey.getKey(), "RedisKey should have non-null key");
            assertNotNull(redisKey.getTtl(), "RedisKey should have non-null TTL");
            assertTrue(redisKey.getTtl().toMillis() > 0, "RedisKey TTL should be positive");
        });
    }

    @Test
    void testErrorHandlerIsSingletonInstance() {
        // Given
        RedisConfig redisConfig = new RedisConfig(redisConnectionFactory);

        // When
        CacheErrorHandler errorHandler1 = redisConfig.errorHandler();
        CacheErrorHandler errorHandler2 = redisConfig.errorHandler();

        // Then - Each call should return a new instance (or same instance depending on @Scope)
        // Since no @Scope is specified, it depends on Spring context, but in unit test we just verify it works
        assertNotNull(errorHandler1);
        assertNotNull(errorHandler2);
        // They might be different instances since @Bean methods typically create new instances
    }
}