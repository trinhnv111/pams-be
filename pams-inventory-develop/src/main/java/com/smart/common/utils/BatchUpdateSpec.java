package com.smart.common.utils;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.jdbc.core.ParameterizedPreparedStatementSetter;

import java.sql.PreparedStatement;
import java.util.function.BiConsumer;

@Getter
@AllArgsConstructor
public class BatchUpdateSpec<T> {

    private final String sql;
    private final ParameterizedPreparedStatementSetter<T> statementSetter;
}