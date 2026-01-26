package com.smart.client.rest_client.utils;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.rest_client.payload.ResponseData;
import com.smart.client.security.KeycloakSecurity;

import java.net.URI;
import java.util.Map;

@Slf4j
@Component
public class BaseRestClientImpl implements BaseRestClient {

    private final RestClient restClient;
    private final KeycloakSecurity keycloakSecurity;

    @Autowired
    public BaseRestClientImpl(RestClient restClient, KeycloakSecurity keycloakSecurity) {
        this.restClient = restClient;
        this.keycloakSecurity = keycloakSecurity;
    }

    @Override
    public <T> T get(String uri, Map<String, String> queryParams, Class<T> resultType, Map<String, String> httpHeader, Object... uriVariables) {
        var header = RestClientUtils.mapToConsumer(httpHeader);
        URI builder = RestClientUtils.methodUri(uri, queryParams, uriVariables);
        return restClient.get()
                .uri(builder)
                .headers(header)
                .retrieve()
                .body(resultType);
    }

    @Override
    public <T> T post(String uri, Object body, Class<T> resultType, Map<String, String> httpHeader) {
        var header = RestClientUtils.mapToConsumer(httpHeader);
        return restClient.post().uri(uri).headers(header).body(body).retrieve().body(resultType);
    }

    public <T> T post(String uri, Object body, TypeReference<T> typeReference, Map<String, String> httpHeader) {
        var header = RestClientUtils.mapToConsumer(httpHeader);
        try {
            var responseData = restClient.post()
                    .uri(uri)
                    .headers(header)
                    .body(body)
                    .retrieve()
                    .body(new ParameterizedTypeReference<ResponseData<String>>() {});
            assert responseData != null;
            return JSON.parseObject(RestClientUtils.getData(responseData), typeReference);
        } catch (Exception e) {
            log.error("Failed to make POST request {}", e.getMessage(), e);
            throw new ApplicationException();
        }
    }

    @Override
    public <T> T put(String uri, Object body, Class<T> resultType, Map<String, String> httpHeader) {
        var header = RestClientUtils.mapToConsumer(httpHeader);
        return restClient.put().headers(header).body(body).retrieve().body(resultType);
    }

    @Override
    public <T> T delete(String uri, Class<T> resultType, Map<String, String> httpHeader, Object... uriVariables) {
        var header = RestClientUtils.mapToConsumer(httpHeader);
        URI builder = RestClientUtils.methodUri(uri, null, uriVariables);
        return restClient
                .delete()
                .uri(builder)
                .headers(header)
                .retrieve()
                .body(resultType);
    }

}
