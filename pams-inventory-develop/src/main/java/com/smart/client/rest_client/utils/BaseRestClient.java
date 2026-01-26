package com.smart.client.rest_client.utils;

import com.alibaba.fastjson2.TypeReference;

import java.util.Map;

public interface BaseRestClient {
    <T> T get(String uri, Map<String, String> queryParams, Class<T> resultType, Map<String, String> httpHeader, Object... uriVariables);

    <T> T post(String uri, Object body, Class<T> resultType, Map<String, String> httpHeader);

    <T> T post(String uri, Object body, TypeReference<T> typeReference, Map<String, String> httpHeader);

    <T> T put(String uri, Object body, Class<T> resultType, Map<String, String> httpHeader);

    <T> T delete(String uri, Class<T> resultType, Map<String, String> httpHeader, Object... uriVariables);

}
