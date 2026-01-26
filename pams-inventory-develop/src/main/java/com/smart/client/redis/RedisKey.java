package com.smart.client.redis;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;

@AllArgsConstructor
@Getter
@Slf4j
public enum RedisKey {
    MS_GLOBAL_CLIENT_ID_OF_KEYCLOAK(CacheConst.MS_GLOBAL_CLIENT_ID_OF_KEYCLOAK, Duration.ofMinutes(5)),
    MS_CORE_PAMS_PERMISSION_CACHE(CacheConst.MS_CORE_PAMS_PERMISSION_CACHE, Duration.ofMinutes(1)),
    MS_CORE_PAMS_GET_PERMISSION_CACHE(CacheConst.MS_CORE_PAMS_GET_PERMISSION_CACHE, Duration.ofMinutes(1));

    private final String key;
    private final Duration ttl;

}
