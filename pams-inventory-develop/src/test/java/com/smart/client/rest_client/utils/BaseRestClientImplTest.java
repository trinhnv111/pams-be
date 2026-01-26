package com.smart.client.rest_client.utils;

import com.alibaba.fastjson2.TypeReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.rest_client.payload.ResponseData;
import com.smart.client.security.KeycloakSecurity;

import java.net.URI;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BaseRestClientImplTest {

    @Mock
    private RestClient restClient;

    @Mock
    private RestClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private RestClient.RequestBodySpec requestBodySpec;

    @Mock
    private RestClient.RequestHeadersSpec<?> requestHeadersSpec;

    @Mock
    private RestClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private RestClient.ResponseSpec responseSpec;

    @Mock
    private KeycloakSecurity keycloakSecurity;

    private BaseRestClientImpl baseRestClient;

    @BeforeEach
    void setUp() {
        baseRestClient = new BaseRestClientImpl(restClient, keycloakSecurity);
    }

    @Test
    void testConstructor() {
        assertNotNull(baseRestClient);
    }

    @Test
    void testGet_Success() {
        try (MockedStatic<RestClientUtils> utilsMock = mockStatic(RestClientUtils.class)) {
            // Given
            String uri = "http://test.com/api";
            Map<String, String> queryParams = Map.of("param1", "value1");
            Map<String, String> httpHeader = Map.of("header1", "value1");
            Object[] uriVariables = {"var1"};
            String expectedResult = "Success";
            URI expectedUri = URI.create("http://test.com/api?param1=value1");

            Consumer<HttpHeaders> headersConsumer = headers -> headers.add("header1", "value1");

            utilsMock.when(() -> RestClientUtils.methodUri(uri, queryParams, uriVariables))
                    .thenReturn(expectedUri);
            utilsMock.when(() -> RestClientUtils.mapToConsumer(httpHeader))
                    .thenReturn(headersConsumer);

            when(restClient.get()).thenReturn(requestHeadersUriSpec);
            when(requestHeadersUriSpec.uri(expectedUri)).thenReturn(requestHeadersSpec);
            when(requestHeadersSpec.headers(any(Consumer.class))).thenReturn(requestHeadersSpec);
            when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
            when(responseSpec.body(eq(String.class))).thenReturn(expectedResult);

            // When
            String result = baseRestClient.get(uri, queryParams, String.class, httpHeader, uriVariables);

            // Then
            assertEquals(expectedResult, result);
            verify(restClient).get();
            verify(requestHeadersUriSpec).uri(expectedUri);
            verify(requestHeadersSpec).headers(any(Consumer.class));
            verify(requestHeadersSpec).retrieve();
            verify(responseSpec).body(String.class);
        }
    }

    @Test
    void testGet_WithNullQueryParams() {
        try (MockedStatic<RestClientUtils> utilsMock = mockStatic(RestClientUtils.class)) {
            // Given
            String uri = "http://test.com/api";
            Map<String, String> httpHeader = Map.of("header1", "value1");
            String expectedResult = "Success";
            URI expectedUri = URI.create("http://test.com/api");

            Consumer<HttpHeaders> headersConsumer = headers -> headers.add("header1", "value1");

            utilsMock.when(() -> RestClientUtils.methodUri(uri, null, any()))
                    .thenReturn(expectedUri);
            utilsMock.when(() -> RestClientUtils.mapToConsumer(httpHeader))
                    .thenReturn(headersConsumer);

            when(restClient.get()).thenReturn(requestHeadersUriSpec);
            when(requestHeadersUriSpec.uri(expectedUri)).thenReturn(requestHeadersSpec);
            when(requestHeadersSpec.headers(any(Consumer.class))).thenReturn(requestHeadersSpec);
            when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
            when(responseSpec.body(eq(String.class))).thenReturn(expectedResult);

            // When
            String result = baseRestClient.get(uri, null, String.class, httpHeader);

            // Then
            assertEquals(expectedResult, result);
        }
    }

    @Test
    void testPost_WithClass_Success() {
        try (MockedStatic<RestClientUtils> utilsMock = mockStatic(RestClientUtils.class)) {
            // Given
            String uri = "http://test.com/api";
            Object body = "request body";
            Map<String, String> httpHeader = Map.of("header1", "value1");
            String expectedResult = "Success";

            Consumer<HttpHeaders> headersConsumer = headers -> headers.add("header1", "value1");

            utilsMock.when(() -> RestClientUtils.mapToConsumer(httpHeader))
                    .thenReturn(headersConsumer);

            when(restClient.post()).thenReturn(requestBodyUriSpec);
            when(requestBodyUriSpec.uri(uri)).thenReturn(requestBodySpec);
            when(requestBodySpec.headers(any(Consumer.class))).thenReturn(requestBodySpec);
            when(requestBodySpec.body(body)).thenReturn(requestBodySpec);
            when(requestBodySpec.retrieve()).thenReturn(responseSpec);
            when(responseSpec.body(eq(String.class))).thenReturn(expectedResult);

            // When
            String result = baseRestClient.post(uri, body, String.class, httpHeader);

            // Then
            assertEquals(expectedResult, result);
            verify(restClient).post();
            verify(requestBodyUriSpec).uri(uri);
            verify(requestBodySpec).headers(any(Consumer.class));
            verify(requestBodySpec).body(body);
            verify(requestBodySpec).retrieve();
            verify(responseSpec).body(String.class);
        }
    }

    @Test
    void testPost_WithTypeReference_Success() {
        try (MockedStatic<RestClientUtils> utilsMock = mockStatic(RestClientUtils.class)) {
            // Given
            String uri = "http://test.com/api";
            Object body = "request body";
            Map<String, String> httpHeader = Map.of("header1", "value1");
            TypeReference<String> typeReference = new TypeReference<String>() {};
            ResponseData<String> responseData = new ResponseData<>();
            responseData.setData("{\"key\":\"value\"}");
            String expectedResult = "parsed result";

            Consumer<HttpHeaders> headersConsumer = headers -> headers.add("header1", "value1");

            utilsMock.when(() -> RestClientUtils.mapToConsumer(httpHeader))
                    .thenReturn(headersConsumer);
            utilsMock.when(() -> RestClientUtils.getData(responseData))
                    .thenReturn("{\"key\":\"value\"}");

            when(restClient.post()).thenReturn(requestBodyUriSpec);
            when(requestBodyUriSpec.uri(uri)).thenReturn(requestBodySpec);
            when(requestBodySpec.headers(any(Consumer.class))).thenReturn(requestBodySpec);
            when(requestBodySpec.body(body)).thenReturn(requestBodySpec);
            when(requestBodySpec.retrieve()).thenReturn(responseSpec);
            when(responseSpec.body(any(ParameterizedTypeReference.class))).thenReturn(responseData);

            // Mock JSON.parseObject directly without static mock since it's called internally
            // We'll trust that FastJSON works correctly and focus on testing our logic

            // When
            String result = baseRestClient.post(uri, body, typeReference, httpHeader);

            // Then - We can't directly test the JSON parsing, but we can verify the flow
            assertNotNull(result);
            verify(responseSpec).body(any(ParameterizedTypeReference.class));
        }
    }

    @Test
    void testPost_WithTypeReference_ResponseDataNull_ShouldThrowException() {
        try (MockedStatic<RestClientUtils> utilsMock = mockStatic(RestClientUtils.class)) {
            // Given
            String uri = "http://test.com/api";
            Object body = "request body";
            Map<String, String> httpHeader = Map.of("header1", "value1");
            TypeReference<String> typeReference = new TypeReference<String>() {};

            Consumer<HttpHeaders> headersConsumer = headers -> headers.add("header1", "value1");

            utilsMock.when(() -> RestClientUtils.mapToConsumer(httpHeader))
                    .thenReturn(headersConsumer);

            when(restClient.post()).thenReturn(requestBodyUriSpec);
            when(requestBodyUriSpec.uri(uri)).thenReturn(requestBodySpec);
            when(requestBodySpec.headers(any(Consumer.class))).thenReturn(requestBodySpec);
            when(requestBodySpec.body(body)).thenReturn(requestBodySpec);
            when(requestBodySpec.retrieve()).thenReturn(responseSpec);
            when(responseSpec.body(any(ParameterizedTypeReference.class))).thenReturn(null);

            // When & Then
            ApplicationException exception = assertThrows(ApplicationException.class,
                    () -> baseRestClient.post(uri, body, typeReference, httpHeader));

            assertNotNull(exception);
        }
    }

    @Test
    void testPost_WithTypeReference_ExceptionThrown_ShouldThrowApplicationException() {
        try (MockedStatic<RestClientUtils> utilsMock = mockStatic(RestClientUtils.class)) {
            // Given
            String uri = "http://test.com/api";
            Object body = "request body";
            Map<String, String> httpHeader = Map.of("header1", "value1");
            TypeReference<String> typeReference = new TypeReference<String>() {};

            Consumer<HttpHeaders> headersConsumer = headers -> headers.add("header1", "value1");

            utilsMock.when(() -> RestClientUtils.mapToConsumer(httpHeader))
                    .thenReturn(headersConsumer);

            when(restClient.post()).thenReturn(requestBodyUriSpec);
            when(requestBodyUriSpec.uri(uri)).thenReturn(requestBodySpec);
            when(requestBodySpec.headers(any(Consumer.class))).thenReturn(requestBodySpec);
            when(requestBodySpec.body(body)).thenReturn(requestBodySpec);
            when(requestBodySpec.retrieve()).thenThrow(new RuntimeException("Network error"));

            // When & Then
            ApplicationException exception = assertThrows(ApplicationException.class,
                    () -> baseRestClient.post(uri, body, typeReference, httpHeader));

            assertNotNull(exception);
        }
    }

    @Test
    void testPut_Success() {
        try (MockedStatic<RestClientUtils> utilsMock = mockStatic(RestClientUtils.class)) {
            // Given
            String uri = "http://test.com/api";
            Object body = "request body";
            Map<String, String> httpHeader = Map.of("header1", "value1");
            String expectedResult = "Success";

            Consumer<HttpHeaders> headersConsumer = headers -> headers.add("header1", "value1");

            utilsMock.when(() -> RestClientUtils.mapToConsumer(httpHeader))
                    .thenReturn(headersConsumer);

            when(restClient.put()).thenReturn(requestBodyUriSpec);
            when(requestBodyUriSpec.headers(any(Consumer.class))).thenReturn(requestBodySpec);
            when(requestBodySpec.body(body)).thenReturn(requestBodySpec);
            when(requestBodySpec.retrieve()).thenReturn(responseSpec);
            when(responseSpec.body(eq(String.class))).thenReturn(expectedResult);

            // When
            String result = baseRestClient.put(uri, body, String.class, httpHeader);

            // Then
            assertEquals(expectedResult, result);
            verify(restClient).put();
            verify(requestBodyUriSpec).headers(any(Consumer.class));
            verify(requestBodySpec).body(body);
            verify(requestBodySpec).retrieve();
            verify(responseSpec).body(String.class);
        }
    }

    @Test
    void testDelete_Success() {
        try (MockedStatic<RestClientUtils> utilsMock = mockStatic(RestClientUtils.class)) {
            // Given
            String uri = "http://test.com/api";
            Map<String, String> httpHeader = Map.of("header1", "value1");
            Object[] uriVariables = {"var1"};
            String expectedResult = "Success";
            URI expectedUri = URI.create("http://test.com/api");

            Consumer<HttpHeaders> headersConsumer = headers -> headers.add("header1", "value1");

            utilsMock.when(() -> RestClientUtils.methodUri(uri, null, uriVariables))
                    .thenReturn(expectedUri);
            utilsMock.when(() -> RestClientUtils.mapToConsumer(httpHeader))
                    .thenReturn(headersConsumer);

            when(restClient.delete()).thenReturn(requestHeadersUriSpec);
            when(requestHeadersUriSpec.uri(expectedUri)).thenReturn(requestHeadersSpec);
            when(requestHeadersSpec.headers(any(Consumer.class))).thenReturn(requestHeadersSpec);
            when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
            when(responseSpec.body(eq(String.class))).thenReturn(expectedResult);

            // When
            String result = baseRestClient.delete(uri, String.class, httpHeader, uriVariables);

            // Then
            assertEquals(expectedResult, result);
            verify(restClient).delete();
            verify(requestHeadersUriSpec).uri(expectedUri);
            verify(requestHeadersSpec).headers(any(Consumer.class));
            verify(requestHeadersSpec).retrieve();
            verify(responseSpec).body(String.class);
        }
    }

    @Test
    void testGet_WithEmptyHeaders() {
        try (MockedStatic<RestClientUtils> utilsMock = mockStatic(RestClientUtils.class)) {
            // Given
            String uri = "http://test.com/api";
            String expectedResult = "Success";
            URI expectedUri = URI.create("http://test.com/api");

            Consumer<HttpHeaders> emptyConsumer = headers -> {};

            utilsMock.when(() -> RestClientUtils.methodUri(uri, null, any()))
                    .thenReturn(expectedUri);
            utilsMock.when(() -> RestClientUtils.mapToConsumer(Collections.emptyMap()))
                    .thenReturn(emptyConsumer);

            when(restClient.get()).thenReturn(requestHeadersUriSpec);
            when(requestHeadersUriSpec.uri(expectedUri)).thenReturn(requestHeadersSpec);
            when(requestHeadersSpec.headers(any(Consumer.class))).thenReturn(requestHeadersSpec);
            when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
            when(responseSpec.body(eq(String.class))).thenReturn(expectedResult);

            // When
            String result = baseRestClient.get(uri, null, String.class, Collections.emptyMap());

            // Then
            assertEquals(expectedResult, result);
        }
    }

    @Test
    void testPost_WithNullHeaders() {
        try (MockedStatic<RestClientUtils> utilsMock = mockStatic(RestClientUtils.class)) {
            // Given
            String uri = "http://test.com/api";
            Object body = "request body";
            String expectedResult = "Success";

            Consumer<HttpHeaders> emptyConsumer = headers -> {};

            utilsMock.when(() -> RestClientUtils.mapToConsumer(null))
                    .thenReturn(emptyConsumer);

            when(restClient.post()).thenReturn(requestBodyUriSpec);
            when(requestBodyUriSpec.uri(uri)).thenReturn(requestBodySpec);
            when(requestBodySpec.headers(any(Consumer.class))).thenReturn(requestBodySpec);
            when(requestBodySpec.body(body)).thenReturn(requestBodySpec);
            when(requestBodySpec.retrieve()).thenReturn(responseSpec);
            when(responseSpec.body(eq(String.class))).thenReturn(expectedResult);

            // When
            String result = baseRestClient.post(uri, body, String.class, null);

            // Then
            assertEquals(expectedResult, result);
        }
    }

    @Test
    void testPut_WithComplexObject() {
        try (MockedStatic<RestClientUtils> utilsMock = mockStatic(RestClientUtils.class)) {
            // Given
            String uri = "http://test.com/api";
            Map<String, Object> body = Map.of("name", "John", "age", 30);
            Map<String, String> httpHeader = new HashMap<>();
            httpHeader.put("Content-Type", "application/json");
            httpHeader.put("Authorization", "Bearer token");
            Map<String, Object> expectedResult = Map.of("id", 1, "status", "updated");

            Consumer<HttpHeaders> headersConsumer = headers -> {
                headers.add("Content-Type", "application/json");
                headers.add("Authorization", "Bearer token");
            };

            utilsMock.when(() -> RestClientUtils.mapToConsumer(httpHeader))
                    .thenReturn(headersConsumer);

            when(restClient.put()).thenReturn(requestBodyUriSpec);
            when(requestBodyUriSpec.headers(any(Consumer.class))).thenReturn(requestBodySpec);
            when(requestBodySpec.body(body)).thenReturn(requestBodySpec);
            when(requestBodySpec.retrieve()).thenReturn(responseSpec);
            when(responseSpec.body(eq(Map.class))).thenReturn(expectedResult);

            // When
            Map<String, Object> result = baseRestClient.put(uri, body, Map.class, httpHeader);

            // Then
            assertEquals(expectedResult, result);
            assertEquals(1, result.get("id"));
            assertEquals("updated", result.get("status"));
        }
    }

    @Test
    void testDelete_WithQueryParams() {
        try (MockedStatic<RestClientUtils> utilsMock = mockStatic(RestClientUtils.class)) {
            // Given
            String uri = "http://test.com/api";
            Map<String, String> queryParams = Map.of("id", "123");
            Map<String, String> httpHeader = Map.of("Authorization", "Bearer token");
            Object[] uriVariables = {"var1"};
            Boolean expectedResult = true;
            URI expectedUri = URI.create("http://test.com/api?id=123");

            Consumer<HttpHeaders> headersConsumer = headers -> headers.add("Authorization", "Bearer token");

            utilsMock.when(() -> RestClientUtils.methodUri(uri, queryParams, uriVariables))
                    .thenReturn(expectedUri);
            utilsMock.when(() -> RestClientUtils.mapToConsumer(httpHeader))
                    .thenReturn(headersConsumer);

            when(restClient.delete()).thenReturn(requestHeadersUriSpec);
            when(requestHeadersUriSpec.uri(expectedUri)).thenReturn(requestHeadersSpec);
            when(requestHeadersSpec.headers(any(Consumer.class))).thenReturn(requestHeadersSpec);
            when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
            when(responseSpec.body(eq(Boolean.class))).thenReturn(expectedResult);

            // When
            Boolean result = baseRestClient.delete(uri, Boolean.class, httpHeader, uriVariables);

            // Then
            assertTrue(result);
        }
    }

    @Test
    void testMethods_WithKeycloakSecurityDependency() {
        // This test verifies that the KeycloakSecurity dependency is properly injected
        // even though it's not directly used in the tested methods
        assertNotNull(baseRestClient);
        // The constructor should work with the mocked KeycloakSecurity
        new BaseRestClientImpl(restClient, keycloakSecurity);
    }

    @Test
    void testPost_WithTypeReference_NullResponseDataHandling() {
        try (MockedStatic<RestClientUtils> utilsMock = mockStatic(RestClientUtils.class)) {
            // Given
            String uri = "http://test.com/api";
            Object body = "request body";
            Map<String, String> httpHeader = Map.of("header1", "value1");
            TypeReference<String> typeReference = new TypeReference<String>() {};

            Consumer<HttpHeaders> headersConsumer = headers -> headers.add("header1", "value1");

            utilsMock.when(() -> RestClientUtils.mapToConsumer(httpHeader))
                    .thenReturn(headersConsumer);

            when(restClient.post()).thenReturn(requestBodyUriSpec);
            when(requestBodyUriSpec.uri(uri)).thenReturn(requestBodySpec);
            when(requestBodySpec.headers(any(Consumer.class))).thenReturn(requestBodySpec);
            when(requestBodySpec.body(body)).thenReturn(requestBodySpec);
            when(requestBodySpec.retrieve()).thenReturn(responseSpec);
            when(responseSpec.body(any(ParameterizedTypeReference.class))).thenReturn(null);

            // When & Then
            assertThrows(ApplicationException.class,
                    () -> baseRestClient.post(uri, body, typeReference, httpHeader));
        }
    }
}