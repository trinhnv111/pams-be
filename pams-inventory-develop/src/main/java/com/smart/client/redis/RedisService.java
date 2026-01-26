package com.smart.client.redis;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Set;

@Getter
@Component
@Slf4j
@RequiredArgsConstructor
public class RedisService {
    private static final Duration DEFAULT_EXPIRE_TIME = Duration.ofHours(1L);
    private final StringRedisTemplate redisTemplate;

    public String get(String key) {
        String value = redisTemplate.opsForValue().get(key);
        log.info("GET redis - Key: {}, Value: {}", key, value);
        return value;
    }

    public String get(RedisKey redisKey, String key) {
        var keyFinal = redisKey.getKey() + key;
        String value = redisTemplate.opsForValue().get(keyFinal);
        log.info("GET redis - Key: {}, Value: {}", keyFinal, value);
        return value;
    }

    public void set(String key, String value, Duration duration) {
        log.info("SET redis - Key: {}, Value: {}", key, value);
        redisTemplate.opsForValue().set(key, value, duration);
        log.info("SET redis success - Key: {}, Value: {}", key, value);
    }

    public void set(String key, String value) {
        log.info("SET redis (default TTL) - Key: {}, Value: {}", key, value);
        set(key, value, DEFAULT_EXPIRE_TIME);
        log.info("SET redis (default TTL) success - Key: {}, Value: {}", key, value);
    }

    public void set(RedisKey redisKey, String value) {
        log.info("SET redis (RedisKey) - Key: {}, Value: {}, TTL: {}", redisKey.getKey(), value, redisKey.getTtl());
        set(redisKey.getKey(), value, redisKey.getTtl());
        log.info("SET redis (RedisKey) success - Key: {}, Value: {}, TTL: {}", redisKey.getKey(), value, redisKey.getTtl());
    }

    public void set(RedisKey redisKey, String key, String value) {
        var keyFinal = redisKey.getKey() + key;
        log.info("SET redis (RedisKey) - Key: {}, Value: {}, TTL: {}", keyFinal, value, redisKey.getTtl());
        set(keyFinal, value, redisKey.getTtl());
        log.info("SET redis (RedisKey) success - Key: {}, Value: {}, TTL: {}", keyFinal, value, redisKey.getTtl());
    }

    public Boolean delete(String key) {
        log.info("before DELETE redis - Key: {}", key);
        Boolean result = redisTemplate.delete(key);
        log.info("DELETE action - Key: {}, Result: {}", key, result);
        return result;
    }

    public Boolean delete(RedisKey redisKey, String key) {
        var keyFinal = redisKey.getKey() + key;
        log.info("before DELETE redis - Key: {}", keyFinal);
        Boolean result = redisTemplate.delete(keyFinal);
        log.info("DELETE action - Key: {}, Result: {}", keyFinal, result);
        return result;
    }


    public void clearAllKeys() {
        Set<String> keys = redisTemplate.keys("*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
            log.info("CLEAR ALL KEYS action - Keys cleared: {}", keys);
        } else {
            log.info("CLEAR ALL KEYS action - No keys to clear");
        }
    }

}
