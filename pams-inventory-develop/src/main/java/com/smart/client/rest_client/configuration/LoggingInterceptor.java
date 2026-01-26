package com.smart.client.rest_client.configuration;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import jakarta.validation.constraints.NotNull;
import org.slf4j.MDC;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import com.smart.client.exceptions.ThirdPartyServiceException;
import com.smart.client.rest_client.utils.RestClientUtils;
import com.smart.client.utils.Const;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class LoggingInterceptor implements ClientHttpRequestInterceptor {

    @NotNull
    @Override
    public ClientHttpResponse intercept(@NotNull HttpRequest request, @NotNull byte[] body, @NotNull ClientHttpRequestExecution execution) {
        try {
            logRequest(request);
            return execution.execute(request, body);
        } catch (Exception e) {
            log.error("Có lỗi trong quá trình call http: {}", e.getMessage(), e);
            throw new ThirdPartyServiceException();
        }
    }

    private void logRequest(HttpRequest request) {
        var header = request.getHeaders();
        Map<String, String> httpHeaders = new HashMap<>();
        httpHeaders.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, MDC.get(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID));
        httpHeaders.put(Const.HttpMonitoringInterceptor.SERVICE_MESSAGE_ID, MDC.get(Const.HttpMonitoringInterceptor.SERVICE_MESSAGE_ID));

        var responseCode = RestClientUtils.getHeader(header, Const.HttpMonitoringInterceptor.RESOURCE_CODE);
        if (StringUtils.isBlank(responseCode)) {
            log.info("response code is empty -> get response code from MDC");
            responseCode = MDC.get(Const.HttpMonitoringInterceptor.RESOURCE_CODE);
        }
        httpHeaders.put(Const.HttpMonitoringInterceptor.RESOURCE_CODE, responseCode);

        var token = RestClientUtils.getHeader(header, Const.HttpMonitoringInterceptor.AUTHORIZATION);
        if (StringUtils.isBlank(token)) {
            token = RestClientUtils.getBearerTokenHeader();
        }
        if (StringUtils.isNotBlank(token)) {
            httpHeaders.put(Const.HttpMonitoringInterceptor.AUTHORIZATION, token);
        } else {
            log.info("send request not token");
        }
        header.setAll(httpHeaders);
    }

}