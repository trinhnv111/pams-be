package com.smart.inventory.utils;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.smart.constants.Constant;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;

public class DeserializeDateHandler extends StdDeserializer<LocalDateTime> {
    /**
     *
     */
    private static final long serialVersionUID = 1L;
    private static final Logger logger = LogManager.getLogger(DeserializeDateHandler.class);

    public DeserializeDateHandler() {
        this(null);
    }

    public DeserializeDateHandler(Class<Object> clazz) {
        super(clazz);
    }

    @Override
    public LocalDateTime deserialize(JsonParser jsonparser, DeserializationContext context) {
        try {
            String date = jsonparser.getText();
            SimpleDateFormat sdf = new SimpleDateFormat(Constant.FORMART_DATE_YYYY_MM_DD_T_HH_MM_SS);
            return new java.sql.Timestamp(sdf.parse(date).getTime()).toLocalDateTime();
        } catch (Exception e) {
            DeserializeDateHandler.logger.error(e.getMessage(), e);
            return null;
        }
    }
}
