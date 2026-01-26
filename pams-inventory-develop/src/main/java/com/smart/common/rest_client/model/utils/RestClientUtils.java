package com.smart.common.rest_client.model.utils;//package vn.com.mbbank.pams.ms.common.rest_client.model.utils;
//
//import jakarta.servlet.http.HttpServletRequest;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.StringUtils;
//import org.slf4j.MDC;
//import org.springframework.http.HttpHeaders;
//import org.springframework.web.context.request.RequestContextHolder;
//import org.springframework.web.context.request.ServletRequestAttributes;
//import org.springframework.web.util.UriComponentsBuilder;
//import vn.com.mbbank.pams.moffice.client.utils.Const;
//import com.smart.client.utils.ResponseData;
//
//import java.net.URI;
//import java.util.Enumeration;
//import java.util.List;
//import java.util.Map;
//import java.util.function.Consumer;
//
//@Slf4j
//public class RestClientUtils {
//
//    public static String getHeader(HttpHeaders headers, String key) {
//        List<String> requestIdHeaders = headers.get(key);
//        return requestIdHeaders == null || requestIdHeaders.isEmpty() ? "" : requestIdHeaders.get(0);
//    }
//
//    public static String getBearerTokenHeader() {
//        try {
//            var info = RequestContextHolder.getRequestAttributes();
//            if(info == null) {
//                return MDC.get(Const.HttpMonitoringInterceptor.AUTHORIZATION);
//            } else {
//                return ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest().getHeader(Const.HttpMonitoringInterceptor.AUTHORIZATION);
//            }
//        } catch (Exception ex) {
//            log.error("error get getBearerTokenHeader default request {} {}", ex, ex.getMessage());
//            return StringUtils.EMPTY;
//        }
//    }
//
//    public static <T> T getData(ResponseData<T> responseData) {
//       if(responseData.getData() == null) {
//           return null;
//       }
//       return responseData.getData();
//    }
//
//
//    public static String extractBearerToken(HttpServletRequest request) {
//        Enumeration<String> authorizationHeaderValues = request.getHeaders(Const.HttpMonitoringInterceptor.AUTHORIZATION);
//
//        while(authorizationHeaderValues.hasMoreElements()) {
//            String value = authorizationHeaderValues.nextElement();
//            String[] parts = value.trim().split("\\s+");
//            if (parts.length == 2) {
//                String bearer = parts[0];
//                if (bearer.equalsIgnoreCase("Bearer")) {
//                    return parts[1];
//                }
//            }
//        }
//
//        return null;
//    }
//
//    public static Consumer<HttpHeaders> mapToConsumer(Map<String, String> headerMap) {
//        return headers -> {
//            if (headerMap != null) {
//                headerMap.forEach(headers::set);
//            }
//        };
//    }
//
//    public static URI methodUri(String url, Map<String, String> queryParams, Object... uriVariables) {
//        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url);
//        if (queryParams != null && !queryParams.isEmpty()) {
//            for (Map.Entry<String, String> entry : queryParams.entrySet()) {
//                builder.queryParam(entry.getKey(), entry.getValue());
//            }
//        }
//        if (uriVariables != null && uriVariables.length > 0) {
//            return builder.buildAndExpand(uriVariables).encode().toUri();
//        }
//        return builder.build(false).toUri();
//    }
//}
