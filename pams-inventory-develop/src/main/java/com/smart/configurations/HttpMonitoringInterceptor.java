package com.smart.configurations;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.*;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;
import jakarta.validation.constraints.NotNull;
import org.slf4j.MDC;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;
import com.smart.client.utils.Const;
import com.smart.client.utils.JsonUtil;

import java.lang.reflect.Type;
import java.util.Date;
import java.util.Map;


@ControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class HttpMonitoringInterceptor extends RequestBodyAdviceAdapter implements HandlerInterceptor, ResponseBodyAdvice<Object> {

    private static String getFullURL(HttpServletRequest request) {
        var requestURL = new StringBuilder(request.getRequestURL().toString());
        var queryString = request.getQueryString();
        return queryString == null
                ? requestURL.toString()
                : requestURL.append('?').append(queryString).toString();
    }

    private static ServiceHeader createServiceHeader(HttpServletRequest httpRequest) {
        var servicePath = httpRequest.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
        var xForwardedFor = httpRequest.getHeader(Const.HttpMonitoringInterceptor.X_FORWARDED_FOR);

        String currentUser = null;
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) currentUser = String.valueOf(auth.getPrincipal());

        return ServiceHeader.builder()
                .messageTimeStamp(new Date())
                .servicePath(servicePath != null ? servicePath.toString() : null)
                .sourceAppIp(xForwardedFor == null ? httpRequest.getRemoteHost() : xForwardedFor)
                .destAppIp(httpRequest.getLocalAddr())
                .destAppPort(httpRequest.getLocalPort())
                .httpMethod(httpRequest.getMethod())
                .httpPath(getFullURL(httpRequest))
                .clientMessageId(MDC.get(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID))
                .transactionId(MDC.get(Const.HttpMonitoringInterceptor.TRANSACTION_ID))
                .authorization(httpRequest.getHeader(HttpHeaders.AUTHORIZATION))
                .authenticationUser(currentUser)
                .build();
    }

    @Override
    public boolean preHandle(@NotNull HttpServletRequest httpServletRequest, @NonNull HttpServletResponse response, @NonNull Object handler) {
        var serviceHeader = createServiceHeader(httpServletRequest);
        MDC.put(Const.HttpMonitoringInterceptor.SERVICE_MESSAGE_ID, serviceHeader.getServiceMessageId());
        MDC.put(Const.HttpMonitoringInterceptor.SERVICE_HEADER, serviceHeader.toString());
        MDC.put(Const.HttpMonitoringInterceptor.AUTHORIZATION, serviceHeader.authorization);
        MDC.put(Const.HttpMonitoringInterceptor.URL, serviceHeader.getHttpPath());
        MDC.put(Const.HttpMonitoringInterceptor.SERVICE_PATH, serviceHeader.getServicePath());
        return true;
    }

    @Override
    public boolean supports(@NonNull MethodParameter methodParameter, @NonNull Type targetType, @NonNull Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public boolean supports(
            @NonNull MethodParameter returnType,
            @NonNull Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(
            Object body,
            @NonNull MethodParameter returnType,
            @NonNull MediaType selectedContentType,
            @NonNull Class<? extends HttpMessageConverter<?>> selectedConverterType,
            @NonNull ServerHttpRequest request,
            @NonNull ServerHttpResponse response) {
        return body;
    }

    @Override
    public void afterCompletion(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull Object handler, @Nullable Exception ex) {
    }

    @Data
    @SuperBuilder
    @AllArgsConstructor
    @NoArgsConstructor
    private static class BaseServiceHeader {

        protected String sourceAppIp;


        protected String destAppIp;


        protected int destAppPort;


        protected String httpPath;


        protected String httpMethod;
    }

    @EqualsAndHashCode(callSuper = true)
    @Data
    @SuperBuilder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class HttpMessageObject extends BaseServiceHeader {

        private int responseCode;

        private Map<String, String> header;

        private String body;

        @Override
        public String toString() {
            return JsonUtil.toJson(this);
        }
    }

    @EqualsAndHashCode(callSuper = true)
    @Data
    @SuperBuilder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ServiceHeader extends BaseServiceHeader {
        @Setter
        @Getter
        private String servicePath;
        @Setter
        @Getter
        private String clientMessageId;
        @Setter
        private String transactionId;
        @Setter(AccessLevel.NONE)
        private String serviceMessageId;
        @Setter
        @Getter
        private Date messageTimeStamp;
        @Setter
        @Getter
        private String sourceAppId;
        @Setter
        @Getter
        private String authenticationUser;
        @JsonIgnore
        private String authorization;

        public String getServiceMessageId() {
            return (sourceAppId != null || clientMessageId != null)
                    ? String.format("%s-%s", sourceAppId, clientMessageId)
                    : null;
        }

        @Override
        public String toString() {
            return JsonUtil.toJson(this);
        }
    }
}
