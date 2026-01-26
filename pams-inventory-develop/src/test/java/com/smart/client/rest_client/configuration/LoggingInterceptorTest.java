package com.smart.client.rest_client.configuration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpResponse;
import com.smart.client.exceptions.ThirdPartyServiceException;
import com.smart.client.rest_client.utils.RestClientUtils;
import com.smart.client.utils.Const;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoggingInterceptorTest {

    @Mock
    private HttpRequest request;

    @Mock
    private ClientHttpRequestExecution execution;

    @Mock
    private ClientHttpResponse response;

    private LoggingInterceptor loggingInterceptor;
    private HttpHeaders headers;
    private byte[] body;

    @BeforeEach
    void setUp() {
        loggingInterceptor = new LoggingInterceptor();
        headers = new HttpHeaders();
        body = "test body".getBytes();

        when(request.getHeaders()).thenReturn(headers);
    }

    @Test
    void intercept_SuccessfulExecution_ShouldReturnResponse() throws IOException {
        // Arrange
        when(execution.execute(request, body)).thenReturn(response);

        // Act
        ClientHttpResponse result = loggingInterceptor.intercept(request, body, execution);

        // Assert
        assertNotNull(result);
        assertEquals(response, result);
        verify(execution).execute(request, body);
    }

    @Test
    void intercept_ExecutionThrowsException_ShouldThrowThirdPartyServiceException() throws IOException {
        // Arrange
        IOException originalException = new IOException("Network error");
        when(execution.execute(request, body)).thenThrow(originalException);

        // Act & Assert
        ThirdPartyServiceException exception = assertThrows(ThirdPartyServiceException.class,
                () -> loggingInterceptor.intercept(request, body, execution));

        assertNotNull(exception);
        verify(execution).execute(request, body);
    }

    @Test
    void logRequest_WithAllHeadersInMDC_ShouldSetAllHeaders() {
        try (MockedStatic<MDC> mdcMock = mockStatic(MDC.class);
             MockedStatic<RestClientUtils> utilsMock = mockStatic(RestClientUtils.class)) {

            // Arrange
            String clientMessageId = "client-123";
            String serviceMessageId = "service-456";
            String resourceCode = "RESOURCE_001";
            String token = "Bearer token123";

            mdcMock.when(() -> MDC.get(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID))
                    .thenReturn(clientMessageId);
            mdcMock.when(() -> MDC.get(Const.HttpMonitoringInterceptor.SERVICE_MESSAGE_ID))
                    .thenReturn(serviceMessageId);
            mdcMock.when(() -> MDC.get(Const.HttpMonitoringInterceptor.RESOURCE_CODE))
                    .thenReturn(resourceCode);

            utilsMock.when(() -> RestClientUtils.getHeader(headers, Const.HttpMonitoringInterceptor.RESOURCE_CODE))
                    .thenReturn(null);
            utilsMock.when(() -> RestClientUtils.getHeader(headers, Const.HttpMonitoringInterceptor.AUTHORIZATION))
                    .thenReturn(null);
            utilsMock.when(() -> RestClientUtils.getBearerTokenHeader())
                    .thenReturn(token);

            // Act
            loggingInterceptor.intercept(request, body, execution);

            // Assert
            verify(request, atLeastOnce()).getHeaders();
            assertEquals(clientMessageId, headers.getFirst(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID));
            assertEquals(serviceMessageId, headers.getFirst(Const.HttpMonitoringInterceptor.SERVICE_MESSAGE_ID));
            assertEquals(resourceCode, headers.getFirst(Const.HttpMonitoringInterceptor.RESOURCE_CODE));
            assertEquals(token, headers.getFirst(Const.HttpMonitoringInterceptor.AUTHORIZATION));
        }
    }

    @Test
    void logRequest_WithResourceCodeInHeaders_ShouldUseHeaderValue() {
        try (MockedStatic<MDC> mdcMock = mockStatic(MDC.class);
             MockedStatic<RestClientUtils> utilsMock = mockStatic(RestClientUtils.class)) {

            // Arrange
            String headerResourceCode = "HEADER_RESOURCE_CODE";
            String mdcResourceCode = "MDC_RESOURCE_CODE";

            mdcMock.when(() -> MDC.get(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID))
                    .thenReturn("client-123");
            mdcMock.when(() -> MDC.get(Const.HttpMonitoringInterceptor.SERVICE_MESSAGE_ID))
                    .thenReturn("service-456");
            mdcMock.when(() -> MDC.get(Const.HttpMonitoringInterceptor.RESOURCE_CODE))
                    .thenReturn(mdcResourceCode);

            utilsMock.when(() -> RestClientUtils.getHeader(headers, Const.HttpMonitoringInterceptor.RESOURCE_CODE))
                    .thenReturn(headerResourceCode);
            utilsMock.when(() -> RestClientUtils.getHeader(headers, Const.HttpMonitoringInterceptor.AUTHORIZATION))
                    .thenReturn(null);
            utilsMock.when(() -> RestClientUtils.getBearerTokenHeader())
                    .thenReturn("token");

            // Act
            loggingInterceptor.intercept(request, body, execution);

            // Assert
            assertEquals(headerResourceCode, headers.getFirst(Const.HttpMonitoringInterceptor.RESOURCE_CODE));
        }
    }

    @Test
    void logRequest_WithAuthorizationInHeaders_ShouldUseHeaderToken() {
        try (MockedStatic<MDC> mdcMock = mockStatic(MDC.class);
             MockedStatic<RestClientUtils> utilsMock = mockStatic(RestClientUtils.class)) {

            // Arrange
            String headerToken = "Bearer header-token";
            String bearerToken = "Bearer utils-token";

            mdcMock.when(() -> MDC.get(anyString())).thenReturn("test-value");

            utilsMock.when(() -> RestClientUtils.getHeader(headers, Const.HttpMonitoringInterceptor.RESOURCE_CODE))
                    .thenReturn(null);
            utilsMock.when(() -> RestClientUtils.getHeader(headers, Const.HttpMonitoringInterceptor.AUTHORIZATION))
                    .thenReturn(headerToken);
            // getBearerTokenHeader should not be called when header has token
            utilsMock.when(() -> RestClientUtils.getBearerTokenHeader())
                    .thenReturn(bearerToken);

            // Act
            loggingInterceptor.intercept(request, body, execution);

            // Assert
            assertEquals(headerToken, headers.getFirst(Const.HttpMonitoringInterceptor.AUTHORIZATION));
            // Verify getBearerTokenHeader was not called since header already had token
            utilsMock.verify(() -> RestClientUtils.getBearerTokenHeader(), never());
        }
    }

    @Test
    void logRequest_WithoutToken_ShouldLogInfo() {
        try (MockedStatic<MDC> mdcMock = mockStatic(MDC.class);
             MockedStatic<RestClientUtils> utilsMock = mockStatic(RestClientUtils.class)) {

            // Arrange
            mdcMock.when(() -> MDC.get(anyString())).thenReturn("test-value");

            utilsMock.when(() -> RestClientUtils.getHeader(headers, Const.HttpMonitoringInterceptor.RESOURCE_CODE))
                    .thenReturn(null);
            utilsMock.when(() -> RestClientUtils.getHeader(headers, Const.HttpMonitoringInterceptor.AUTHORIZATION))
                    .thenReturn(null);
            utilsMock.when(() -> RestClientUtils.getBearerTokenHeader())
                    .thenReturn(null);

            // Act
            loggingInterceptor.intercept(request, body, execution);

            // Assert
            // The test passes if no exception is thrown and the method completes
            // We can verify that the header doesn't contain authorization
            assertNull(headers.getFirst(Const.HttpMonitoringInterceptor.AUTHORIZATION));
        }
    }

    @Test
    void logRequest_WithEmptyMDCValues_ShouldHandleGracefully() {
        try (MockedStatic<MDC> mdcMock = mockStatic(MDC.class);
             MockedStatic<RestClientUtils> utilsMock = mockStatic(RestClientUtils.class)) {

            // Arrange
            mdcMock.when(() -> MDC.get(anyString())).thenReturn(null);

            utilsMock.when(() -> RestClientUtils.getHeader(headers, Const.HttpMonitoringInterceptor.RESOURCE_CODE))
                    .thenReturn(null);
            utilsMock.when(() -> RestClientUtils.getHeader(headers, Const.HttpMonitoringInterceptor.AUTHORIZATION))
                    .thenReturn(null);
            utilsMock.when(() -> RestClientUtils.getBearerTokenHeader())
                    .thenReturn(null);

            // Act & Assert
            assertDoesNotThrow(() -> loggingInterceptor.intercept(request, body, execution));

            // Verify headers are set with null values
            assertNull(headers.getFirst(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID));
            assertNull(headers.getFirst(Const.HttpMonitoringInterceptor.SERVICE_MESSAGE_ID));
            assertNull(headers.getFirst(Const.HttpMonitoringInterceptor.RESOURCE_CODE));
            assertNull(headers.getFirst(Const.HttpMonitoringInterceptor.AUTHORIZATION));
        }
    }
}