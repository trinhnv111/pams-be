package com.smart.client.utils;

import com.smart.client.exceptions.ApplicationException;
import com.smart.client.rest_client.payload.ResponseError;
import com.smart.configurations.HttpMonitoringInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.http.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
public class ResponseUtils {

    private ResponseUtils() {
        throw new IllegalStateException("ResponseUtils");
    }

    public static <T> ResponseEntity<ResponseData<T>> success() {
        var serviceHeader = extractServiceHeader();
        return ResponseEntity.ok(new ResponseData<>(serviceHeader.getClientMessageId(),
                serviceHeader.getTransactionId(), serviceHeader.getHttpPath()));
    }

    public static <T> ResponseEntity<ResponseData<T>> success(T o) {
        var serviceHeader = extractServiceHeader();
        return ResponseEntity.ok(new ResponseData<T>(serviceHeader.getClientMessageId(),
                serviceHeader.getTransactionId(), serviceHeader.getHttpPath())
                .success(o));
    }


    public static <T> ResponseEntity<ResponseData<T>> created() {
        var serviceHeader = extractServiceHeader();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ResponseData<>(serviceHeader.getClientMessageId(),
                        serviceHeader.getTransactionId(), serviceHeader.getHttpPath()));
    }

    public static <T> ResponseEntity<ResponseData<T>> created(T o) {
        var serviceHeader = extractServiceHeader();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ResponseData<T>(serviceHeader.getClientMessageId(),
                        serviceHeader.getTransactionId(), serviceHeader.getHttpPath())
                        .success(o));
    }

    public static ResponseEntity<Object> getResponseStreamingFile(BaseResponseFile baseResponseFile) {
        try {
            var filenameFinal = URLEncoder.encode(baseResponseFile.fileName(), StandardCharsets.UTF_8).replace("\\+", "%20");
            HttpHeaders headers = new HttpHeaders();
            headers.setAccessControlExposeHeaders(List.of("Content-Disposition"));
            headers.setContentDisposition(ContentDisposition.builder("attachment").filename(filenameFinal).build());
            var contentType = baseResponseFile.mineType();
            MediaType mediaType = StringUtils.isNotBlank(contentType) ? MediaType.valueOf(contentType) : MediaType.APPLICATION_OCTET_STREAM;
            headers.setContentType(mediaType);
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(baseResponseFile.bytes());
        } catch (Exception ex) {
            log.error("[ResponseUtils getResponseLargeFileEntity] has error {} {}", ex, ex.getMessage());
            throw new ApplicationException(ex.getMessage());
        }
    }

    public static <T> ResponseEntity<ResponseData<T>> error(int code, String message, HttpStatus status) {
        return ResponseEntity.status(status).body(getResponseDataError(code, message, null, status.value()));
    }

    public static <T> ResponseEntity<Object> error(int code, String message, T data, HttpStatus status) {
        return ResponseEntity.status(status).body(getResponseDataError(code, message, data, status.value()));
    }

    public static <T> ResponseData<T> getResponseDataError(int code, String message, T data, int status) {
        var serviceHeader = extractServiceHeader();
        return new ResponseData<T>(serviceHeader.getClientMessageId(), serviceHeader.getTransactionId(), serviceHeader.getHttpPath())
                .error(code, message, data, status);
    }

    public static ResponseError getResponseError(int code, String message, int status) {
        var serviceHeader = extractServiceHeader();
        return new ResponseError(serviceHeader.getClientMessageId(), serviceHeader.getTransactionId(), serviceHeader.getHttpPath())
                .error(code, message, status);
    }

    public static HttpMonitoringInterceptor.ServiceHeader extractServiceHeader() {
        try {
            var str = MDC.get("serviceHeader");
            var serviceHeader = JsonUtil.fromJson(str, HttpMonitoringInterceptor.ServiceHeader.class);
            return serviceHeader == null ? new HttpMonitoringInterceptor.ServiceHeader() : serviceHeader;
        } catch (Exception e) {
            return new HttpMonitoringInterceptor.ServiceHeader();
        }
    }

}