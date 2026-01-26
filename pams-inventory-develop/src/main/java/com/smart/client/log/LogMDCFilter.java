package com.smart.client.log;

import com.smart.client.utils.Const;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.boot.autoconfigure.security.SecurityProperties;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;


@Order(SecurityProperties.DEFAULT_FILTER_ORDER - 1)
@Component
@Slf4j
public class LogMDCFilter extends OncePerRequestFilter {

    private String getId(HttpServletRequest httpRequest) {
        var id = httpRequest.getHeader(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID);
        return id == null ? UUID.randomUUID().toString() : id;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        MDC.clear();
        long startTime = System.nanoTime();
        request.setAttribute(Const.HttpMonitoringInterceptor.START_TIME, startTime);
        var clientMessageId = "random-" + UUID.randomUUID();
        try {
            clientMessageId = getId(request);
            var transactionId = UUID.randomUUID().toString();
            var resourceCode = request.getHeader(Const.HttpMonitoringInterceptor.RESOURCE_CODE);
            MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
            MDC.put(Const.HttpMonitoringInterceptor.TRANSACTION_ID, transactionId);
            MDC.put(Const.HttpMonitoringInterceptor.RESOURCE_CODE, resourceCode);
            MDC.put(Const.HttpMonitoringInterceptor.LOG_TYPE, Const.HttpMonitoringInterceptor.HTTP_REQUEST);
            log.info("start api {} and clientMessId {} and transaction {} and resourceCode {}", request.getRequestURI(), clientMessageId, transactionId, resourceCode);
            MDC.remove(Const.HttpMonitoringInterceptor.LOG_TYPE);
            filterChain.doFilter(request, response);
        } finally {

            long endTime = System.nanoTime();
            long duration = endTime - startTime;
            var status = response.getStatus();
            String time = String.format("%.3f", duration / 1000000.0D);
            MDC.put(Const.HttpMonitoringInterceptor.DURATION, time);
            MDC.put(Const.HttpMonitoringInterceptor.RESPONSE_CODE, String.valueOf(status));
            MDC.put(Const.HttpMonitoringInterceptor.LOG_TYPE, Const.HttpMonitoringInterceptor.HTTP_RESPONSE);
            log.info("Response from server: {}  || api : {} || clientMessId : {} || duration: {} ms", status, request.getRequestURI(), clientMessageId, time);
            MDC.remove(Const.HttpMonitoringInterceptor.LOG_TYPE);
        }
    }

}
