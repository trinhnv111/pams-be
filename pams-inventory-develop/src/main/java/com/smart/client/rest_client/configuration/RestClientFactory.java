package com.smart.client.rest_client.configuration;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.zalando.logbook.spring.LogbookClientHttpRequestInterceptor;

import java.util.function.Consumer;
import java.util.function.Predicate;

@Component
public class RestClientFactory {

    private final HttpComponentsClientHttpRequestFactory httpComponentsClientHttpRequestFactory;
    private final LogbookClientHttpRequestInterceptor logbookClientHttpRequestInterceptor;

    public RestClientFactory(HttpComponentsClientHttpRequestFactory httpComponentsClientHttpRequestFactory, LogbookClientHttpRequestInterceptor logbookClientHttpRequestInterceptor) {
        this.httpComponentsClientHttpRequestFactory = httpComponentsClientHttpRequestFactory;
        this.logbookClientHttpRequestInterceptor = logbookClientHttpRequestInterceptor;
    }

    public RestClient createRestClient(Predicate<HttpStatusCode> statusPredicate, RestClient.ResponseSpec.ErrorHandler errorHandler) {
        return RestClient.builder()
                .requestInterceptor(new LoggingInterceptor())
                .requestInterceptor(logbookClientHttpRequestInterceptor)
                .requestFactory(httpComponentsClientHttpRequestFactory)
                .defaultHeaders(getDefaultHttpHeaders())
                .defaultStatusHandler(statusPredicate, errorHandler)
                .build();
    }

    private Consumer<HttpHeaders> getDefaultHttpHeaders() {
        return headers -> headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
    }
}