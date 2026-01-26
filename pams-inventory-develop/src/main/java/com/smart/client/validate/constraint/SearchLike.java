package com.smart.client.validate.constraint;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import com.smart.client.utils.Const;

import java.io.IOException;

@Slf4j
public class SearchLike extends JsonDeserializer<String> {
    @Override
    public String deserialize(JsonParser p, DeserializationContext ctx) throws IOException {
        String value = StringUtils.trimToEmpty(p.getText()).toUpperCase();
        if (StringUtils.isBlank(value)) return null;
        return Const.CHARACTER_PERCENT + value + Const.CHARACTER_PERCENT;
    }
}