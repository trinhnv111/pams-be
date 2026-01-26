package com.smart.client.rest_client.configuration;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.util.TimeValue;
import org.apache.hc.core5.util.Timeout;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.RestClient;
import com.smart.client.exceptions.ForbiddenException;
import com.smart.client.exceptions.ThirdPartyServiceException;
import com.smart.client.i18n.I18n;
import com.smart.client.rest_client.HttpConnPoolProperties;
import com.smart.client.rest_client.payload.ResponseData;
import com.smart.client.utils.JsonUtil;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

@Configuration
@Slf4j
@AllArgsConstructor
public class HttpConfiguration {

    @Bean
    @ConfigurationProperties(prefix = "http-client.connection-pool")
    public HttpConnPoolProperties httpConnPoolProperties() {
        return new HttpConnPoolProperties();
    }

    @Bean
    PoolingHttpClientConnectionManager connectionManager(HttpConnPoolProperties connPoolProperties) {
        log.info("Creating PoolingHttpClientConnectionManager with properties: {}", connPoolProperties);

        ConnectionConfig connectionConfig =
                ConnectionConfig.custom()
                        .setConnectTimeout(connPoolProperties.getConnectTimeout(), TimeUnit.MILLISECONDS) // Thời gian kết nối đến server đích
                        .setSocketTimeout(connPoolProperties.getSocketTimeout(), TimeUnit.MILLISECONDS) // Thời gian đọc dữ liệu
                        .setTimeToLive(connPoolProperties.getTtl(), TimeUnit.MILLISECONDS) // Thời gian sống tối đa của 1 connection
                        .setValidateAfterInactivity(connPoolProperties.getInactiveValidationTime(), TimeUnit.MILLISECONDS)
                        .build();

        return PoolingHttpClientConnectionManagerBuilder.create()
                .setDefaultConnectionConfig(connectionConfig)
                .setMaxConnTotal(connPoolProperties.getMaxConnections()) // Tổng số kết nối tối đa trong pool
                .setMaxConnPerRoute(connPoolProperties.getMaxPerConnections()) // Tổng số kết nối tối đa trên từng route
                .build();
    }

    @Bean
    public HttpComponentsClientHttpRequestFactory httpComponentsClientHttpRequestFactory(HttpConnPoolProperties connPoolProperties, PoolingHttpClientConnectionManager connectionManager) {
        log.info("Creating RestClient with properties: {}", connPoolProperties);

        HttpClientBuilder httpClientBuilder = HttpClients.custom().setConnectionManager(connectionManager);

        RequestConfig.Builder requestConfigBuilder = RequestConfig.custom();
        if (connPoolProperties.getLeaseRequestTimeout() > 0) {
            requestConfigBuilder.setConnectionRequestTimeout(Timeout.ofMilliseconds(connPoolProperties.getLeaseRequestTimeout()));
        }
        if (connPoolProperties.getMaxIdleTime() > 0) {
            requestConfigBuilder.setConnectionKeepAlive(TimeValue.ofMilliseconds(connPoolProperties.getMaxIdleTime())); // Thời gian tồn tại trong pool nếu không sử dụng
        }
        httpClientBuilder.setDefaultRequestConfig(requestConfigBuilder.build());

        if (connPoolProperties.getRetryLimit() > 0 || connPoolProperties.getRetryWaitTimeMillis() > 0) {
            int retryLimit = connPoolProperties.getRetryLimit() > 0 ? connPoolProperties.getRetryLimit() : 1;
            int retryWaitTimeMillis = connPoolProperties.getRetryWaitTimeMillis() > 0 ? connPoolProperties.getRetryWaitTimeMillis() : 750;
            httpClientBuilder.setRetryStrategy(new CustomRetryStrategy(retryLimit, TimeValue.ofMilliseconds(retryWaitTimeMillis), new ArrayList<>(Arrays.asList(connPoolProperties.getRetryException()))));
        }
        requestConfigBuilder.setResponseTimeout(1000, TimeUnit.MILLISECONDS);

        if (connPoolProperties.isEvictExpiredConnections()) {
            // Enables a background thread to proactively remove expired connections
            httpClientBuilder.evictExpiredConnections();
        }

        if (connPoolProperties.isEvictIdleConnections() && connPoolProperties.getMaxIdleTime() > 0) {
            // Enables a background thread to proactively evict idle connections exceeding the time limit
            httpClientBuilder.evictIdleConnections(TimeValue.ofMilliseconds(connPoolProperties.getMaxIdleTime()));
        }

        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
        factory.setHttpClient(httpClientBuilder.build());
        return factory;
    }

    @Bean
    RestClient restClient(RestClientFactory restClientFactory) {
        return restClientFactory.createRestClient(HttpStatusCode::isError, (request, response) -> {
            if (HttpStatus.FORBIDDEN.equals(response.getStatusCode())) {
                log.error("call api check permission not permission");
                throw new ForbiddenException();
            }
            String mess = I18n.COMMON_ERROR_EXECUTE_THIRTY_SERVICE;
            try {
                String bodyString = StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8);
                var bodyError = JsonUtil.fromJson(bodyString, ResponseData.class);
                if (StringUtils.isNotBlank(bodyError.getMessage())) {
                    mess = bodyError.getMessage();
                }
                log.error("error {}", bodyString);
            } catch (Exception e) {
                log.error("error get body error {}", e.getMessage(), e);
            }
            throw new ThirdPartyServiceException(mess);
        });
    }

}
