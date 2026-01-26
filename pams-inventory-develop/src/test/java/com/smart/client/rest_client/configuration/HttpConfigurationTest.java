package com.smart.client.rest_client.configuration;

import com.smart.client.exceptions.ForbiddenException;
import com.smart.client.exceptions.ThirdPartyServiceException;
import com.smart.client.i18n.I18n;
import com.smart.client.rest_client.HttpConnPoolProperties;
import com.smart.client.utils.JsonUtil;
import com.smart.client.utils.ResponseData;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HttpConfigurationTest {

    @Mock
    private HttpConnPoolProperties httpConnPoolProperties;

    @InjectMocks
    private HttpConfiguration httpConfiguration;

    @Test
    void testHttpConnPoolPropertiesBean() {
        // When
        HttpConnPoolProperties properties = httpConfiguration.httpConnPoolProperties();

        // Then
        assertNotNull(properties);
        assertInstanceOf(HttpConnPoolProperties.class, properties);
    }

    @Test
    void testConnectionManagerBean() {
        // Given
        when(httpConnPoolProperties.getConnectTimeout()).thenReturn(30000);
        when(httpConnPoolProperties.getSocketTimeout()).thenReturn(60000);
        when(httpConnPoolProperties.getTtl()).thenReturn(120000);
        when(httpConnPoolProperties.getInactiveValidationTime()).thenReturn(5000);
        when(httpConnPoolProperties.getMaxConnections()).thenReturn(100);
        when(httpConnPoolProperties.getMaxPerConnections()).thenReturn(20);

        // When
        PoolingHttpClientConnectionManager connectionManager = httpConfiguration.connectionManager(httpConnPoolProperties);

        // Then
        assertNotNull(connectionManager);
        verify(httpConnPoolProperties).getConnectTimeout();
        verify(httpConnPoolProperties).getSocketTimeout();
        verify(httpConnPoolProperties).getTtl();
        verify(httpConnPoolProperties).getInactiveValidationTime();
        verify(httpConnPoolProperties).getMaxConnections();
        verify(httpConnPoolProperties).getMaxPerConnections();
    }

    @Test
    void testHttpComponentsClientHttpRequestFactoryBean() {
        // Given
        PoolingHttpClientConnectionManager connectionManager = mock(PoolingHttpClientConnectionManager.class);

        when(httpConnPoolProperties.getLeaseRequestTimeout()).thenReturn(10000);
        when(httpConnPoolProperties.getMaxIdleTime()).thenReturn(30000);
        when(httpConnPoolProperties.getRetryLimit()).thenReturn(3);
        when(httpConnPoolProperties.getRetryWaitTimeMillis()).thenReturn(1000);
        // Sử dụng Integer[] thay vì Class[]
        when(httpConnPoolProperties.getRetryException()).thenReturn(new Integer[0]);
        when(httpConnPoolProperties.isEvictExpiredConnections()).thenReturn(true);
        when(httpConnPoolProperties.isEvictIdleConnections()).thenReturn(true);

        // When
        HttpComponentsClientHttpRequestFactory factory = httpConfiguration
                .httpComponentsClientHttpRequestFactory(httpConnPoolProperties, connectionManager);

        // Then
        assertNotNull(factory);
        // Sử dụng times(1) để xác định số lần gọi chính xác
        verify(httpConnPoolProperties, times(1)).getLeaseRequestTimeout();
        verify(httpConnPoolProperties, times(1)).getMaxIdleTime();
        verify(httpConnPoolProperties, times(1)).getRetryLimit();
        verify(httpConnPoolProperties, times(1)).getRetryWaitTimeMillis();
        verify(httpConnPoolProperties, times(1)).getRetryException();
        verify(httpConnPoolProperties, times(1)).isEvictExpiredConnections();
        verify(httpConnPoolProperties, times(1)).isEvictIdleConnections();
    }

    @Test
    void testHttpComponentsClientHttpRequestFactoryBean_WithZeroValues() {
        // Given
        PoolingHttpClientConnectionManager connectionManager = mock(PoolingHttpClientConnectionManager.class);

        when(httpConnPoolProperties.getLeaseRequestTimeout()).thenReturn(0);
        when(httpConnPoolProperties.getMaxIdleTime()).thenReturn(0);
        when(httpConnPoolProperties.getRetryLimit()).thenReturn(0);
        when(httpConnPoolProperties.getRetryWaitTimeMillis()).thenReturn(0);
        // Không stub getRetryException() vì retryLimit = 0 nên không được gọi
        when(httpConnPoolProperties.isEvictExpiredConnections()).thenReturn(false);
        when(httpConnPoolProperties.isEvictIdleConnections()).thenReturn(false);

        // When
        HttpComponentsClientHttpRequestFactory factory = httpConfiguration
                .httpComponentsClientHttpRequestFactory(httpConnPoolProperties, connectionManager);

        // Then
        assertNotNull(factory);
        verify(httpConnPoolProperties, times(1)).getLeaseRequestTimeout();
        verify(httpConnPoolProperties, times(1)).getMaxIdleTime();
        verify(httpConnPoolProperties, times(1)).getRetryLimit();
        verify(httpConnPoolProperties, times(1)).getRetryWaitTimeMillis();
        // Không verify getRetryException() vì không được gọi khi retryLimit = 0
        verify(httpConnPoolProperties, times(1)).isEvictExpiredConnections();
        verify(httpConnPoolProperties, times(1)).isEvictIdleConnections();
    }

    @Test
    void testHttpComponentsClientHttpRequestFactoryBean_WithoutRetry() {
        // Given - Test khi retryLimit = 0 (không retry)
        PoolingHttpClientConnectionManager connectionManager = mock(PoolingHttpClientConnectionManager.class);

        when(httpConnPoolProperties.getLeaseRequestTimeout()).thenReturn(10000);
        when(httpConnPoolProperties.getMaxIdleTime()).thenReturn(30000);
        when(httpConnPoolProperties.getRetryLimit()).thenReturn(0); // Không retry
        when(httpConnPoolProperties.getRetryWaitTimeMillis()).thenReturn(0);
        // Không cần stub getRetryException() vì retryLimit = 0
        when(httpConnPoolProperties.isEvictExpiredConnections()).thenReturn(true);
        when(httpConnPoolProperties.isEvictIdleConnections()).thenReturn(true);

        // When
        HttpComponentsClientHttpRequestFactory factory = httpConfiguration
                .httpComponentsClientHttpRequestFactory(httpConnPoolProperties, connectionManager);

        // Then
        assertNotNull(factory);
        verify(httpConnPoolProperties, times(1)).getRetryLimit();
        verify(httpConnPoolProperties, times(1)).getRetryWaitTimeMillis();
        // Không verify getRetryException() vì không được gọi khi retryLimit = 0
    }

    @Test
    void testHttpComponentsClientHttpRequestFactoryBean_WithRetryExceptions() {
        // Given
        PoolingHttpClientConnectionManager connectionManager = mock(PoolingHttpClientConnectionManager.class);

        when(httpConnPoolProperties.getLeaseRequestTimeout()).thenReturn(10000);
        when(httpConnPoolProperties.getMaxIdleTime()).thenReturn(30000);
        when(httpConnPoolProperties.getRetryLimit()).thenReturn(3);
        when(httpConnPoolProperties.getRetryWaitTimeMillis()).thenReturn(1000);
        // Sử dụng Integer[] với các giá trị cụ thể
        when(httpConnPoolProperties.getRetryException()).thenReturn(new Integer[]{500, 503});
        when(httpConnPoolProperties.isEvictExpiredConnections()).thenReturn(true);
        when(httpConnPoolProperties.isEvictIdleConnections()).thenReturn(true);

        // When
        HttpComponentsClientHttpRequestFactory factory = httpConfiguration
                .httpComponentsClientHttpRequestFactory(httpConnPoolProperties, connectionManager);

        // Then
        assertNotNull(factory);
        verify(httpConnPoolProperties, times(1)).getRetryException();
    }


    @Test
    void testRestClientErrorHandler_Forbidden() throws IOException {
        // Given
        RestClientFactory restClientFactory = mock(RestClientFactory.class);
        ClientHttpResponse response = mock(ClientHttpResponse.class);

        when(response.getStatusCode()).thenReturn(HttpStatus.FORBIDDEN);
        when(restClientFactory.createRestClient(any(), any())).thenAnswer(invocation -> {
            // Lấy error handler từ invocation và gọi nó
            RestClient.ResponseSpec.ErrorHandler errorHandler = invocation.getArgument(1);
            errorHandler.handle(null, response);
            return mock(RestClient.class);
        });

        // When & Then
        assertThrows(ForbiddenException.class, () -> {
            httpConfiguration.restClient(restClientFactory);
        });

        verify(response).getStatusCode();
    }

    @Test
    void testRestClientErrorHandler_WithResponseBodyMessage() throws IOException {
        // Given
        RestClientFactory restClientFactory = mock(RestClientFactory.class);
        ClientHttpResponse response = mock(ClientHttpResponse.class);

        ResponseData responseData = new ResponseData();
        responseData.setMessage("Custom error message from API");
        String responseBody = JsonUtil.toJson(responseData);

        when(response.getStatusCode()).thenReturn(HttpStatus.BAD_REQUEST);
        when(response.getBody()).thenReturn(new ByteArrayInputStream(responseBody.getBytes(StandardCharsets.UTF_8)));

        when(restClientFactory.createRestClient(any(), any())).thenAnswer(invocation -> {
            RestClient.ResponseSpec.ErrorHandler errorHandler = invocation.getArgument(1);
            errorHandler.handle(null, response);
            return mock(RestClient.class);
        });

        // When & Then
        ThirdPartyServiceException exception = assertThrows(ThirdPartyServiceException.class, () -> {
            httpConfiguration.restClient(restClientFactory);
        });

        assertEquals("Custom error message from API", exception.getMessage());
        verify(response).getStatusCode();
        verify(response).getBody();
    }

    @Test
    void testRestClientErrorHandler_WithEmptyResponseBodyMessage() throws IOException {
        // Given
        RestClientFactory restClientFactory = mock(RestClientFactory.class);
        ClientHttpResponse response = mock(ClientHttpResponse.class);

        ResponseData responseData = new ResponseData();
        responseData.setMessage(""); // Empty message
        String responseBody = JsonUtil.toJson(responseData);

        when(response.getStatusCode()).thenReturn(HttpStatus.BAD_REQUEST);
        when(response.getBody()).thenReturn(new ByteArrayInputStream(responseBody.getBytes(StandardCharsets.UTF_8)));

        when(restClientFactory.createRestClient(any(), any())).thenAnswer(invocation -> {
            RestClient.ResponseSpec.ErrorHandler errorHandler = invocation.getArgument(1);
            errorHandler.handle(null, response);
            return mock(RestClient.class);
        });

        // When & Then
        ThirdPartyServiceException exception = assertThrows(ThirdPartyServiceException.class, () -> {
            httpConfiguration.restClient(restClientFactory);
        });

        assertEquals(I18n.COMMON_ERROR_EXECUTE_THIRTY_SERVICE, exception.getMessage());
        verify(response).getStatusCode();
        verify(response).getBody();
    }

    @Test
    void testRestClientErrorHandler_WithNullResponseBodyMessage() throws IOException {
        // Given
        RestClientFactory restClientFactory = mock(RestClientFactory.class);
        ClientHttpResponse response = mock(ClientHttpResponse.class);

        ResponseData responseData = new ResponseData();
        // message is null by default
        String responseBody = JsonUtil.toJson(responseData);

        when(response.getStatusCode()).thenReturn(HttpStatus.BAD_REQUEST);
        when(response.getBody()).thenReturn(new ByteArrayInputStream(responseBody.getBytes(StandardCharsets.UTF_8)));

        when(restClientFactory.createRestClient(any(), any())).thenAnswer(invocation -> {
            RestClient.ResponseSpec.ErrorHandler errorHandler = invocation.getArgument(1);
            errorHandler.handle(null, response);
            return mock(RestClient.class);
        });

        // When & Then
        ThirdPartyServiceException exception = assertThrows(ThirdPartyServiceException.class, () -> {
            httpConfiguration.restClient(restClientFactory);
        });

        assertEquals(I18n.COMMON_ERROR_EXECUTE_THIRTY_SERVICE, exception.getMessage());
        verify(response).getStatusCode();
        verify(response).getBody();
    }

    @Test
    void testRestClientErrorHandler_WithJsonParseException() throws IOException {
        // Given
        RestClientFactory restClientFactory = mock(RestClientFactory.class);
        ClientHttpResponse response = mock(ClientHttpResponse.class);

        String invalidJson = "invalid json content";

        when(response.getStatusCode()).thenReturn(HttpStatus.BAD_REQUEST);
        when(response.getBody()).thenReturn(new ByteArrayInputStream(invalidJson.getBytes(StandardCharsets.UTF_8)));

        when(restClientFactory.createRestClient(any(), any())).thenAnswer(invocation -> {
            RestClient.ResponseSpec.ErrorHandler errorHandler = invocation.getArgument(1);
            errorHandler.handle(null, response);
            return mock(RestClient.class);
        });

        // When & Then
        ThirdPartyServiceException exception = assertThrows(ThirdPartyServiceException.class, () -> {
            httpConfiguration.restClient(restClientFactory);
        });

        assertEquals(I18n.COMMON_ERROR_EXECUTE_THIRTY_SERVICE, exception.getMessage());
        verify(response).getStatusCode();
        verify(response).getBody();
    }

    @Test
    void testRestClientErrorHandler_WithIOException() throws IOException {
        // Given
        RestClientFactory restClientFactory = mock(RestClientFactory.class);
        ClientHttpResponse response = mock(ClientHttpResponse.class);

        when(response.getStatusCode()).thenReturn(HttpStatus.BAD_REQUEST);
        when(response.getBody()).thenThrow(new IOException("Failed to read response body"));

        when(restClientFactory.createRestClient(any(), any())).thenAnswer(invocation -> {
            RestClient.ResponseSpec.ErrorHandler errorHandler = invocation.getArgument(1);
            errorHandler.handle(null, response);
            return mock(RestClient.class);
        });

        // When & Then
        ThirdPartyServiceException exception = assertThrows(ThirdPartyServiceException.class, () -> {
            httpConfiguration.restClient(restClientFactory);
        });

        assertEquals(I18n.COMMON_ERROR_EXECUTE_THIRTY_SERVICE, exception.getMessage());
        verify(response).getStatusCode();
        verify(response).getBody();
    }

    @Test
    void testRestClientErrorHandler_WithNullResponseBody() throws IOException {
        // Given
        RestClientFactory restClientFactory = mock(RestClientFactory.class);
        ClientHttpResponse response = mock(ClientHttpResponse.class);

        when(response.getStatusCode()).thenReturn(HttpStatus.BAD_REQUEST);
        when(response.getBody()).thenReturn(null); // Null body

        when(restClientFactory.createRestClient(any(), any())).thenAnswer(invocation -> {
            RestClient.ResponseSpec.ErrorHandler errorHandler = invocation.getArgument(1);
            errorHandler.handle(null, response);
            return mock(RestClient.class);
        });

        // When & Then
        ThirdPartyServiceException exception = assertThrows(ThirdPartyServiceException.class, () -> {
            httpConfiguration.restClient(restClientFactory);
        });

        assertEquals(I18n.COMMON_ERROR_EXECUTE_THIRTY_SERVICE, exception.getMessage());
        verify(response).getStatusCode();
        verify(response).getBody();
    }
}
