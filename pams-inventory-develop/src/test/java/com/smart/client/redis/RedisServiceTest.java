package com.smart.client.redis;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RedisServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private RedisService redisService;

    @Test
    void testGetWithKeyOnly() {
        // Given
        String key = "testKey";
        String expectedValue = "testValue";
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(key)).thenReturn(expectedValue);

        // When
        String result = redisService.get(key);

        // Then
        assertEquals(expectedValue, result);
        verify(valueOperations).get(key);
    }

    @Test
    void testGetWithRedisKeyAndKey() {
        // Given
        RedisKey redisKey = RedisKey.MS_CORE_PAMS_PERMISSION_CACHE;
        String subKey = "subKey";
        String expectedValue = "testValue";
        String finalKey = redisKey.getKey() + subKey;

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(finalKey)).thenReturn(expectedValue);

        // When
        String result = redisService.get(redisKey, subKey);

        // Then
        assertEquals(expectedValue, result);
        verify(valueOperations).get(finalKey);
    }

    @Test
    void testSetWithKeyValueAndDuration() {
        // Given
        String key = "testKey";
        String value = "testValue";
        Duration duration = Duration.ofMinutes(30);

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        // When
        redisService.set(key, value, duration);

        // Then
        verify(valueOperations).set(key, value, duration);
    }

    @Test
    void testSetWithKeyValueOnly() {
        // Given
        String key = "testKey";
        String value = "testValue";

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        // When
        redisService.set(key, value);

        // Then
        verify(valueOperations).set(key, value, Duration.ofHours(1L));
    }

    @Test
    void testSetWithRedisKeyAndValue() {
        // Given
        RedisKey redisKey = RedisKey.MS_CORE_PAMS_PERMISSION_CACHE;
        String value = "testValue";

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        // When
        redisService.set(redisKey, value);

        // Then
        verify(valueOperations).set(redisKey.getKey(), value, redisKey.getTtl());
    }

    @Test
    void testSetWithRedisKeySubKeyAndValue() {
        // Given
        RedisKey redisKey = RedisKey.MS_CORE_PAMS_PERMISSION_CACHE;
        String subKey = "subKey";
        String value = "testValue";
        String finalKey = redisKey.getKey() + subKey;

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        // When
        redisService.set(redisKey, subKey, value);

        // Then
        verify(valueOperations).set(finalKey, value, redisKey.getTtl());
    }

    @Test
    void testDeleteWithKeyOnly() {
        // Given
        String key = "testKey";
        when(redisTemplate.delete(key)).thenReturn(true);

        // When
        Boolean result = redisService.delete(key);

        // Then
        assertTrue(result);
        verify(redisTemplate).delete(key);
    }

    @Test
    void testDeleteWithRedisKeyAndKey() {
        // Given
        RedisKey redisKey = RedisKey.MS_CORE_PAMS_PERMISSION_CACHE;
        String subKey = "subKey";
        String finalKey = redisKey.getKey() + subKey;
        when(redisTemplate.delete(finalKey)).thenReturn(true);

        // When
        Boolean result = redisService.delete(redisKey, subKey);

        // Then
        assertTrue(result);
        verify(redisTemplate).delete(finalKey);
    }

    @Test
    void testClearAllKeysWithKeysPresent() {
        // Given
        Set<String> keys = new HashSet<>();
        keys.add("key1");
        keys.add("key2");
        keys.add("key3");

        when(redisTemplate.keys("*")).thenReturn(keys);

        // When
        redisService.clearAllKeys();

        // Then
        verify(redisTemplate).keys("*");
        verify(redisTemplate).delete(keys);
    }

    @Test
    void testClearAllKeysWithNoKeys() {
        // Given
        when(redisTemplate.keys("*")).thenReturn(null);

        // When
        redisService.clearAllKeys();

        // Then
        verify(redisTemplate).keys("*");
        verify(redisTemplate, never()).delete(anySet());
    }

    @Test
    void testClearAllKeysWithEmptyKeys() {
        // Given
        Set<String> keys = new HashSet<>();
        when(redisTemplate.keys("*")).thenReturn(keys);

        // When
        redisService.clearAllKeys();

        // Then
        verify(redisTemplate).keys("*");
        verify(redisTemplate, never()).delete(anySet());
    }

    @Test
    void testGetRedisTemplate() {
        // When
        StringRedisTemplate result = redisService.getRedisTemplate();

        // Then
        assertEquals(redisTemplate, result);
    }

    @Test
    void testDefaultExpireTime() {
        // This test verifies that the default expiration time is set correctly
        // Since it's a private constant, we test it indirectly through the set method
        String key = "testKey";
        String value = "testValue";

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        // When
        redisService.set(key, value);

        // Then - Verify that default expiration (1 hour) is used
        verify(valueOperations).set(key, value, Duration.ofHours(1L));
    }

    @Test
    void testDeleteReturnsFalse() {
        // Given
        String key = "testKey";
        when(redisTemplate.delete(key)).thenReturn(false);

        // When
        Boolean result = redisService.delete(key);

        // Then
        assertFalse(result);
        verify(redisTemplate).delete(key);
    }

    @Test
    void testGetReturnsNull() {
        // Given
        String key = "nonExistentKey";
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(key)).thenReturn(null);

        // When
        String result = redisService.get(key);

        // Then
        assertNull(result);
        verify(valueOperations).get(key);
    }
}