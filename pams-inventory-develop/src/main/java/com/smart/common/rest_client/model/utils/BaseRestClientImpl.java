package com.smart.common.rest_client.model.utils;//package vn.com.mbbank.pams.ms.common.rest_client.model.utils;
//
//import lombok.extern.slf4j.Slf4j;
//import org.keycloak.OAuth2Constants;
//import org.keycloak.admin.client.Keycloak;
//import org.keycloak.admin.client.KeycloakBuilder;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//import org.springframework.web.client.RestClient;
//import vn.com.mbbank.pams.moffice.client.security.model.KeycloakProperties;
//
//import java.net.URI;
//import java.util.Map;
//
//@Slf4j
//@Component
//public class BaseRestClientImpl implements BaseRestClient {
//
//    private final RestClient restClient;
//    private final KeycloakProperties properties;
//
//    @Autowired
//    public BaseRestClientImpl(RestClient restClient, KeycloakProperties properties) {
//        this.restClient = restClient;
//        this.properties = properties;
//    }
//
//    @Override
//    public <T> T get(String uri, Map<String, String> queryParams, Class<T> resultType, Map<String, String> httpHeader, Object... uriVariables) {
//        var header = RestClientUtils.mapToConsumer(httpHeader);
//        URI builder = RestClientUtils.methodUri(uri, queryParams, uriVariables);
//        return restClient.get()
//                .uri(builder)
//                .headers(header)
//                .retrieve()
//                .body(resultType);
//    }
//
//    @Override
//    public <T> T post(String uri, Object body, Class<T> resultType, Map<String, String> httpHeader) {
//        var header = RestClientUtils.mapToConsumer(httpHeader);
//        return restClient.post().headers(header).body(body).retrieve().body(resultType);
//    }
//
//    @Override
//    public <T> T put(String uri, Object body, Class<T> resultType, Map<String, String> httpHeader) {
//        var header = RestClientUtils.mapToConsumer(httpHeader);
//        return restClient.put().headers(header).body(body).retrieve().body(resultType);
//    }
//
//    @Override
//    public <T> T delete(String uri, Class<T> resultType, Map<String, String> httpHeader, Object... uriVariables) {
//        var header = RestClientUtils.mapToConsumer(httpHeader);
//        URI builder = RestClientUtils.methodUri(uri, null, uriVariables);
//        return restClient
//                .delete()
//                .uri(builder)
//                .headers(header)
//                .retrieve()
//                .body(resultType);
//    }
//
//    @Override
//    public Keycloak getServiceAccountKeycloak() {
//        return KeycloakBuilder.builder()
//                .grantType(OAuth2Constants.CLIENT_CREDENTIALS)
//                .clientId(properties.getClientId())
//                .serverUrl(properties.getServerUrl())
//                .realm(properties.getRealm())
//                .clientSecret(properties.getClientSecret())
//                .build();
//    }
//
//
//}
