package com.smart.common.utils;

import com.smart.client.utils.Const;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ReflectionUtils;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.client.utils.Utils;
import com.smart.common.approval_process.model.request.BaseRequest;

import java.lang.reflect.Field;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.function.BiConsumer;

@Repository
@Slf4j
public class CardSchemaBaseRepository {

    private static final String CREATED_BY = "CreatedBy";
    private static final String CREATE_DATE = "CreatedDTG";
    private static final String LAST_UPDATED_BY = "UpdatedBy";
    private static final String LAST_UPDATE_DATE = "UpdatedDTG";
    private static final String DELETED = "Deleted";
    private static final String VERSION = "Version";

    @Autowired
    @Qualifier("cardJdbcClient")
    protected JdbcClient jdbcClient;

    @Autowired
    @Qualifier("cardJdbcTemplate")
    protected JdbcTemplate jdbcTemplate;

    @Autowired
    @Qualifier("cardNamedJdbcTemplate")
    protected NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Autowired
    @Qualifier("virtualThreadCustom")
    private ExecutorService virtualThreadCustom;

    @Value("${app.jdbc.batch-size}")
    protected int batchSize;

    public static <T> String genSqlWhereIn(String field, List<T> lsFinal, Map<String, Object> params) {
        List<List<T>> listPartition = Utils.partition(lsFinal, 999);
        StringBuilder stringBuilder = new StringBuilder();
        long date = new Date().getTime();
        for (int i = 0; i < listPartition.size(); i++) {
            if (i == 0) {
                stringBuilder.append(" and (");
                stringBuilder.append(field);
                stringBuilder.append(" in ( SELECT value FROM OPENJSON( ");
                String key = "key" + field + i + date;
                stringBuilder.append(":").append(key);
                params.put(key, listPartition.get(i).toString());
                stringBuilder.append(" ) ");
            } else {
                stringBuilder.append(" or ");
                stringBuilder.append(field);
                stringBuilder.append(" in ( SELECT value FROM OPENJSON( ");
                String key = "key" + field + i + date;
                stringBuilder.append(":").append(key);
                params.put(key, listPartition.get(i).toString());
                stringBuilder.append(" ) ");
            }
            stringBuilder.append(" )");
            if (i == listPartition.size() - 1) stringBuilder.append(" )");
        }
        return stringBuilder.toString();
    }

    @SneakyThrows
    public PageRequest getPage(Object object) {
        BaseRequest baseRequest = (BaseRequest) object;
        log.info("PageRequest page {} size {}", baseRequest.getPage(), baseRequest.getSize());
        return getPage(baseRequest);
    }

    public Map<String, Object> callProcedure(String procedureName, SqlParameterSource params) {
        SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName(procedureName);
        return simpleJdbcCall.execute(params);
    }

    public PageRequest getPage(BaseRequest baseRequest) {
        var page = baseRequest.getPage();
        var size = baseRequest.getSize();
        if (page == null) page = Const.PAGE_DEFAULT;
        if (size == null) size = Const.SIZE_DEFAULT;
//        if (size > Const.SIZE_MAX) size = Const.SIZE_MAX;
        if (StringUtils.isNotBlank(baseRequest.getSortBy())) {
            return PageRequest.of(page, size).withSort(Sort.by(baseRequest.getSortBy()));
        }
        return PageRequest.of(page, size);
    }

    protected String appendLikeExpressionById(String value) {
        return Const.CHARACTER_PERCENT + String.format(",%s,", value.trim()) + Const.CHARACTER_PERCENT;
    }

    protected String appendLikeExpression(String value) {
        return Const.CHARACTER_PERCENT + String.format("%s", value.trim()) + Const.CHARACTER_PERCENT;
    }

    protected String appendLikeEscapee(String value) {
        if (StringUtils.isNotBlank(value)) {
            value = value.replaceAll("([%_!\\[\\]])", "!" + "$1");
        }
        return Const.CHARACTER_PERCENT + String.format("%s", value.trim()) + Const.CHARACTER_PERCENT;
    }

    protected <T> T getFirstData(String queryString, Map<String, Object> mapParam, Class<T> className) {
        return Optional.of(jdbcClient.sql(queryString).paramSource(mapParam).query(className).single()).orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS));
    }

    public <T> List<T> getList(String queryString, Map<String, Object> mapParams, Class<T> className) {
        log.info("param method [getList] {}", mapParams);
        return jdbcClient.sql(queryString).paramSource(mapParams).query(className).list();
    }

    public <T> Page<T> getListPagination(String queryString, Map<String, Object> mapParams, Object o, Class<T> className, String... order) {
        try {
            var pageable = getPage(o);
            String sqlPage = " SELECT * FROM ( " + queryString;
            if (order != null && order.length > 0) {
                sqlPage += " ) a ORDER BY " + String.join(", ", Arrays.asList(order));
            } else {
                sqlPage += " ) a ORDER BY (SELECT NULL)";
            }
            sqlPage += String.format(" OFFSET %d ROWS FETCH NEXT %d ROWS ONLY ", pageable.getOffset(), pageable.getPageSize());
            String finalSqlPage = sqlPage;
            CompletableFuture<Long> records = CompletableFuture.supplyAsync(Utils.withMdc(() -> getTotalRow(queryString, mapParams)), virtualThreadCustom);
            CompletableFuture<List<T>> resultQuery = CompletableFuture.supplyAsync(Utils.withMdc(() -> jdbcClient.sql(finalSqlPage).paramSource(mapParams).query(className).list()), virtualThreadCustom);
            CompletableFuture.allOf(records, resultQuery).join();
            return new PageImpl<>(resultQuery.join(), pageable, records.join());
        } catch (NumberFormatException e) {
            log.error("Error [getListPagination] {} {}", e, e.getMessage());
            return null;
        }
    }

    public Long getTotalRow(String queryString, Map<String, Object> mapParams) {
        log.info("param method [getTotalRow] {}", mapParams);
        String sqlCount = "SELECT COUNT(1) FROM (" + queryString + ") temp_table";
        return jdbcClient.sql(sqlCount).paramSource(mapParams).query(Long.class).optional().orElseThrow(() -> new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR));
    }

    public int updateList(String queryString, Map<String, Object> mapParams) {
        log.info("param method [updateList] {}", mapParams);
        var rs = jdbcClient.sql(queryString).paramSource(mapParams).update();
        log.info("result method [updateList] {}", rs);
        return rs;
    }

    private <T> Map<String, Object>[] buildBatchInputs(List<T> list, List<Field> fields, String idColumnName) throws IllegalAccessException {
        Map<String, Object>[] batchOfInputs = new HashMap[list.size()];
        int count = 0;
        for (T object : list) {
            Map<String, Object> mapParam = new HashMap<>();
            for (Field field : fields) {
                ReflectionUtils.makeAccessible(field);
                String columnName = getColumnName(field);
                if (Objects.isNull(columnName)) columnName = StringUtils.EMPTY;
                if (StringUtils.isNotBlank(columnName) && !columnName.equalsIgnoreCase(idColumnName)) {
                    mapParam.put(field.getName(), field.get(object));
                }
            }
            batchOfInputs[count++] = mapParam;
        }
        return batchOfInputs;
    }

    private int executeBatchUpdate(String sql, Map<String, Object>[] batchOfInputs) {
        int successRecord = 0;
        int[] result = namedParameterJdbcTemplate.batchUpdate(sql, batchOfInputs);
        for (int i = 0; i < result.length; i++) {
            if (result[i] == 1) {
                successRecord++;
            } else {
                log.info("INSERT FAIL|sqlInsert= {} |value={}", sql, batchOfInputs[i]);
            }
        }
        return successRecord;
    }

    public <T> int insertBatch(Class<T> className, List<T> listObject) {
        try {
            if (CollectionUtils.isEmpty(listObject)) return 0;

            String userName = Utils.getCurrentUserName();

            List<Field> fields = Utils.getFieldsFilterExcludeField(className);
            String tableName = getSQLTableName(className);
            String idColumnName = getIdColumnName(fields);

            StringBuilder insertTemplate = new StringBuilder("INSERT INTO " + tableName + "(");
            StringBuilder valueTemplate = new StringBuilder(" VALUES(");
            for (Field field : fields) {
                ReflectionUtils.makeAccessible(field);

                String columnName = getColumnName(field);
                if (Objects.isNull(columnName)) columnName = StringUtils.EMPTY;

                if (StringUtils.isNotBlank(columnName) && !columnName.equalsIgnoreCase(idColumnName)) {
                    insertTemplate.append(columnName).append(Const.COMMA);
                    if (columnName.equalsIgnoreCase(CREATED_BY) || columnName.equalsIgnoreCase(LAST_UPDATED_BY)) {
                        valueTemplate.append(Const.SINGLE_QUOTE).append(userName).append(Const.SINGLE_QUOTE).append(Const.COMMA);
                    } else if (columnName.equalsIgnoreCase(CREATE_DATE) || columnName.equalsIgnoreCase(LAST_UPDATE_DATE)) {
                        valueTemplate.append("sysdatetime()").append(Const.COMMA);
                    } else if (columnName.equalsIgnoreCase(DELETED) || columnName.equalsIgnoreCase(VERSION)) {
                        valueTemplate.append("0").append(Const.COMMA);
                    } else {
                        valueTemplate.append(Const.DEFAULT_COLON).append(field.getName()).append(Const.COMMA);
                    }
                }
            }
            String sqlInsert = insertTemplate.toString();
            sqlInsert = sqlInsert.substring(0, sqlInsert.length() - 1) + ")";
            String values = valueTemplate.toString();
            values = values.substring(0, values.length() - 1) + ")";
            List<List<T>> listPartition = Utils.partition(listObject, batchSize);
            int successRecord = 0;

            for (List<T> list : listPartition) {
                Map<String, Object>[] batchOfInputs = buildBatchInputs(list, fields, idColumnName);
                log.info("sql [insertBatchImpl]: {}", sqlInsert + values);
                successRecord += executeBatchUpdate(sqlInsert + values, batchOfInputs);
            }
            return successRecord;
        } catch (IllegalAccessException ex) {
            log.error("ERROR [insertBatch] {} {}", ex.getMessage(), ex);
            return 0;
        }
    }

    private String getColumnName(Field f) {
        Column column = f.getAnnotation(Column.class);
        if (column != null) {
            return column.name();
        } else {
            return null;
        }
    }

    private String getIdColumnName(List<Field> fields) {
        for (Field f : fields) {
            Id id = f.getAnnotation(Id.class);
            if (id != null) {
                Column column = f.getAnnotation(Column.class);
                return column.name();
            }
        }
        return null;
    }

    private String getSQLTableName(Class<?> className) {
        Table table = className.getAnnotation(Table.class);
        if (table == null) {
            return className.getSimpleName();
        }

        if (!table.schema().isEmpty()) {
            return table.schema() + "." + table.name(); // thêm schema nếu đã khai báo ở entity
        } else {
            return "card." + table.name(); // thêm schema card (Hard code cố định)
        }
    }

    public String getSeqGenerateCode(String dataKey, String paramValue) {
        if (StringUtils.isBlank(dataKey)) {
            log.error("dataKey is empty");
            throw new ApplicationException();
        }
        log.info("dataKey {}", dataKey);
        try {
            MapSqlParameterSource parameters = new MapSqlParameterSource();
            parameters.addValue("DataType", paramValue);
            parameters.addValue("DataKey", dataKey);
            Object rs = callProcedure("SP_GENERATENEWSEQ", parameters).get("Seq");
            return rs.toString();
        } catch (Exception ex) {
            log.error("error getSeqGenerateBucketCode: {}", ex.getMessage());
            throw new ApplicationException();
        }
    }

    public <T> int executeBatchUpdate(
            List<T> items,
            BatchUpdateSpec<T> spec) {
        if (CollectionUtils.isEmpty(items)) {
            return 0;
        }
        int success = 0;
        int[][] results = jdbcTemplate.batchUpdate(spec.getSql(), items,
                batchSize, spec.getStatementSetter());
        for (int[] batch : results) {
            for (int r : batch) {
                if (r > 0 || r == Statement.SUCCESS_NO_INFO) {
                    success++;
                }
            }
        }
        return success;
    }
}
