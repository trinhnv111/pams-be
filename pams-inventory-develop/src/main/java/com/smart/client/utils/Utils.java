package com.smart.client.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.smart.client.validate.annotation.ExcludeField;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.slf4j.MDC;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;

import java.lang.management.ManagementFactory;
import com.sun.management.OperatingSystemMXBean;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Slf4j
public class Utils {
    public static final String TOKEN_CLAIM_NAME = "preferred_username";

    public static final String RESOURCE_ACCESS = "resource_access";

    public static Map<String, Object> convertDtoToMap(Object dto) {
        return getFields(dto.getClass()).stream().peek(field -> field.setAccessible(true)).filter(field -> !field.isAnnotationPresent(ExcludeField.class)).collect(Collectors.toMap(Field::getName, field -> {
            try {
                Object value = field.get(dto);
                return value != null ? value : StringUtils.EMPTY;
            } catch (IllegalAccessException e) {
                log.error("Error [convertDtoToMap] {} {}", e, e.getMessage());
                throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
            }
        }));
    }

    public static Keycloak getServiceAccountKeycloak(String clientId, String sererUrl, String realm, String clientSecret) {
        return KeycloakBuilder.builder()
                .grantType(OAuth2Constants.CLIENT_CREDENTIALS)
                .clientId(clientId)
                .serverUrl(sererUrl)
                .realm(realm)
                .clientSecret(clientSecret)
                .build();
    }

    @SneakyThrows
    public static <T> T convertMapToObj(Map<String, Object> map, Class<T> valueType) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper.convertValue(map, valueType);
    }

    public static String currentUserId() {
        try {
            var authToken = SecurityContextHolder.getContext().getAuthentication();
            if (authToken == null || !authToken.isAuthenticated()) {
                return "SYSTEM USER";   // tránh lỗi
            }
            Map<String, Object> attributes = ((JwtAuthenticationToken) authToken).getTokenAttributes();
            return (String) attributes.get(TOKEN_CLAIM_NAME);
        } catch (Exception e) {
            log.error("Error [currentUserId] {} {}", e, e.getMessage());
            return StringUtils.EMPTY;
        }
    }

    public static String getCurrentUserName() {
        return getUserName();
    }

    public static String getUserName() {
        var userName = currentUserId();
        if (StringUtils.isBlank(userName)) {
            log.error("user is empty");
            throw new ApplicationException();
        }
        return userName;
    }

    public static List<String> getCurrentUserRoles(String clientId) {
        try {
            var authToken = SecurityContextHolder.getContext().getAuthentication();
            Map<String, Object> attributes = ((JwtAuthenticationToken) authToken).getTokenAttributes();

            Map<String, Object> resourceAccesses = (Map<String, Object>) attributes.get(RESOURCE_ACCESS);

            Map<String, Object> clientIds = (Map<String, Object>) resourceAccesses.get(clientId);

            List<String> roles = (List<String>) clientIds.get("roles");

            return roles;
        } catch (Exception e) {
            log.error("Error [currentUserId] {} {}", e, e.getMessage());
            return new ArrayList<>();
        }
    }

    public static <T> Predicate<T> distinctByKeys(Function<T, ?>... keyExtractors) {

        final Map<List<?>, Boolean> seen = new ConcurrentHashMap<>();

        return t -> {

            final List<?> keys = Arrays.stream(keyExtractors).map(ke -> ke.apply(t)).toList();

            return seen.putIfAbsent(keys, Boolean.TRUE) == null;
        };
    }

    public static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
        Set<Object> seen = ConcurrentHashMap.newKeySet();
        return t -> seen.add(keyExtractor.apply(t));
    }

    public static <T> List<Field> getFields(Class<T> clazz) {
        List<Field> fields = new ArrayList<>();
        while (clazz != Object.class) {
            fields.addAll(Arrays.asList(clazz.getDeclaredFields()));
            clazz = (Class<T>) clazz.getSuperclass();
        }
        return fields;
    }

    public static <T> List<Field> getFieldsFilterExcludeField(Class<T> clazz) {
        return getFields(clazz).stream().filter(field -> !field.isAnnotationPresent(ExcludeField.class)).toList();
    }

    public static Runnable withMdc(Runnable runnable) {
        Map<String, String> mdc = MDC.getCopyOfContextMap();
        return () -> {
            MDC.setContextMap(mdc);
            runnable.run();
        };
    }

    public static <U> Supplier<U> withMdc(Supplier<U> supplier) {
        Map<String, String> mdc = MDC.getCopyOfContextMap();
        return () -> {
            MDC.setContextMap(mdc);
            return supplier.get();
        };
    }

    private static Throwable getThrowable(CompletableFuture<?> f) {
        return f.<Throwable>thenApply(value -> null)
                .exceptionally(throwable -> throwable).join();
    }

    public static <T> List<List<T>> partition(List<T> list, int size) {
        if (list == null) {
            throw new NullPointerException("'list' must not be null");
        }
        if (size < 1) {
            throw new IllegalArgumentException("'size' must be greater than 0");
        }
        return new Partition<>(list, size);
    }

    public static String splitString(String text, String value) {
        log.info("value {} and text {}", value, text);
        try {
            if (StringUtils.isNotBlank(value) && StringUtils.isNotBlank(text)) {
                String[] parts = value.split(text);
                log.info("list parts {}", String.join("", parts));
                return parts[0];
            }
        } catch (Exception e) {
            log.error("Error [splitString] {}", e.getMessage());
        }
        return StringUtils.EMPTY;
    }

    public static String splitStringLast(String text, String value) {
        log.info("value {} and text {}", value, text);
        try {
            if (StringUtils.isNotBlank(value) && StringUtils.isNotBlank(text)) {
                String[] parts = value.split(text);
                log.info("list parts {}", String.join("", parts));
                if (parts.length > 0) {
                    return parts[parts.length - 1];
                }
                return StringUtils.EMPTY;
            }
        } catch (Exception e) {
            log.error("Error [splitString] {}", e.getMessage());
        }
        return StringUtils.EMPTY;
    }

    public static void normalizeNullString(Object obj) {
        if (obj == null) return;
        Class<?> clazz = obj.getClass();
        while (clazz != null && clazz != Object.class) {
            for (Field field : clazz.getDeclaredFields()) {
                // chỉ xử lý String
                if (!String.class.equals(field.getType())) {
                    continue;
                }
                field.setAccessible(true);
                try {
                    Object value = field.get(obj);
                    if (value != null
                            && ("null".equalsIgnoreCase(value.toString().trim())
                                || Strings.isBlank(value.toString().trim()))) {
                        field.set(obj, null);
                    }
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
            clazz = clazz.getSuperclass();
        }
    }

    public static void logMemory(String codeLocation, String clientMessageId) {
        Runtime runtime = Runtime.getRuntime();
        OperatingSystemMXBean osBean =
                (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

        long usedMem = (runtime.totalMemory() - runtime.freeMemory()) / 1024 / 1024;

        log.info("""
        [{}] SYSTEM USAGE:
        - Used RAM: {} MB
        - Process CPU: {} %
        - System CPU: {} %
        """,
                codeLocation,
                usedMem,
                String.format("%.2f", osBean.getProcessCpuLoad() * 100),
                String.format("%.2f", osBean.getSystemCpuLoad() * 100)
        );
    }

}

class Partition<T> extends AbstractList<List<T>> {

    final List<T> list;
    final int size;

    Partition(List<T> list, int size) {
        this.list = list;
        this.size = size;
    }

    @Override
    public List<T> get(int index) {
        int listSize = size();
        if (index < 0) {
            throw new IndexOutOfBoundsException("index " + index + " must not be negative");
        }
        if (index >= listSize) {
            throw new IndexOutOfBoundsException("index " + index + " must be less than size " + listSize);
        }
        int start = index * size;
        int end = Math.min(start + size, list.size());
        return list.subList(start, end);
    }

    @Override
    public int size() {
        return (list.size() + size - 1) / size;
    }

    @Override
    public boolean isEmpty() {
        return list.isEmpty();
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}

