package com.smart.client.utils;

import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public final class JsonUtil {

    private JsonUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static String toJson(Object object) {
        return JSON.toJSONString(object);
    }

    public static <T> T fromJson(String json, Class<T> valueType) {
        return JSON.parseObject(json, valueType);
    }

    public static <T> List<T> fromJsonToList(String json, Class<T> valueType) {
        return JSON.parseArray(json, valueType);
    }

}
