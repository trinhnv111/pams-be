package com.smart.client.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.reflect.CodeSignature;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.stream.Collectors;

@Component
public class AspectUtils {

    private final ExpressionParser expressionParser = new SpelExpressionParser();

    public String getKeyVal(JoinPoint joinPoint, String value, String key, boolean useArgsHash) {
        String cacheKey = resolveValue(joinPoint, value, key);
        if (useArgsHash)
            return cacheKey + "_" + Arrays.hashCode(joinPoint.getArgs());
        else
            return cacheKey;

    }

    public Method getMethod(JoinPoint joinPoint) {
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        return methodSignature.getMethod();
    }

    public Type getMethodActualReturnType(Method method) {
        return ((ParameterizedType) method.getGenericReturnType()).getActualTypeArguments()[0];
    }

    public TypeReference getTypeReference(Method method) {
        return new TypeReference<Object>() {
            @Override
            public Type getType() {
                return getMethodActualReturnType(method);
            }
        };
    }

    private String[] getParamNames(JoinPoint joinPoint) {
        CodeSignature codeSignature = (CodeSignature) joinPoint.getSignature();
        return codeSignature.getParameterNames();
    }

    private String resolveValue(JoinPoint joinPoint, String value, String key) {
        if (StringUtils.hasText(value)) {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append(value);
            stringBuilder.append("::");
            String[] parameterNames = getParamNames(joinPoint);
            Object[] args = joinPoint.getArgs();
            if (parameterNames.length > 0 && args.length > 0) {
                stringBuilder.append(Arrays.stream(args).toList().stream().map(Object::toString).collect(Collectors.joining(",")));
                return stringBuilder.toString();
            }
            stringBuilder.append(key);
            return stringBuilder.toString();
        }
        throw new RuntimeException("RedisReactiveCache annotation missing key");
    }

}