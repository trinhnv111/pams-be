package com.smart.component;

import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.client.rest_client.PamsAdminClient;
import com.smart.client.security.GlobalConfig;
import com.smart.client.security.model.CheckPermission;
import com.smart.client.utils.Const;
import com.smart.client.utils.Utils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.Objects;

@Slf4j
@Aspect
@Component
public class PermissionAspect {
    private static final String APP_ID = "appId";
    private static final String RESOURCE_ID = "resourceId";
    private static final String RESOURCE_CODE = "resourceCode";

    private final PamsAdminClient pamsAdminClient;
    private final GlobalConfig globalConfig;

    @Autowired
    public PermissionAspect(PamsAdminClient pamsAdminClient, GlobalConfig globalConfig) {
        this.pamsAdminClient = pamsAdminClient;
        this.globalConfig = globalConfig;
    }

    @SneakyThrows
    @Around("@annotation(com.smart.client.security.model.CheckPermission)")
    public Object beforeCheckPermission(ProceedingJoinPoint joinPoint) {
        log.info("CheckPermission before called " + joinPoint.toString());

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        CheckPermission myAnnotation = method.getAnnotation(CheckPermission.class);
        var uri = myAnnotation.uri();
        var scope = myAnnotation.scope();

        HttpServletResponse response = ((ServletRequestAttributes) Objects.requireNonNull(RequestContextHolder.getRequestAttributes())).getResponse();

        log.info("uri {} scope {}", uri, scope);

        if (globalConfig != null && globalConfig.getData() != null && globalConfig.getData().isPermissionApiByPass()) {
            try {
                Object proceed = joinPoint.proceed();
                Objects.requireNonNull(response).setHeader(Const.ATT_SCOPE, scope);
                return proceed;
            } catch (Throwable throwable) {
                log.error("Error checkPermissionAspect {}", throwable.getMessage());
                throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
            }
        }

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String tokenRequest = request.getHeader(HttpHeaders.AUTHORIZATION);
            String appCode = request.getHeader(APP_ID);
            String resourceId = request.getHeader(RESOURCE_ID);
            String resourceCode = request.getHeader(RESOURCE_CODE);

            if (StringUtils.isNotBlank(uri) && StringUtils.isNotBlank(scope) && StringUtils.isNotBlank(tokenRequest) && StringUtils.isNotBlank(resourceCode)) {
                var userName = Utils.currentUserId();
                pamsAdminClient.checkPermission(tokenRequest, resourceId, resourceCode, uri, scope, userName, appCode);
                log.info("[beforeCheckPermission] Có quyền với uri: {} scope: {}", uri, scope);
                Object proceed = joinPoint.proceed();
                Objects.requireNonNull(response).setHeader(Const.ATT_SCOPE, scope);
                return proceed;
            } else {
                throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
            }
        } else {
            // Xử lý khi không có request hiện tại
            log.error("No request context available");
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }
}
