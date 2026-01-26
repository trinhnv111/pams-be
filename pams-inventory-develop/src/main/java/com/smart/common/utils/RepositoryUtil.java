package com.smart.common.utils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class RepositoryUtil<T> {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Bulk insert with PreparedStatement, auto-detect value and column name
     * @param entities
     * @param clazz
     * @param batchSize
     */
    @Transactional
    public void bulkInsertWithJdbc(List<T> entities, Class<T> clazz, int batchSize) {
        if (entities == null || entities.isEmpty()) {
            return;
        }

        // Lấy tên bảng từ @Table annotation (nếu có)
        String tableName = clazz.getSimpleName().toLowerCase();
        if (clazz.isAnnotationPresent(Table.class)) {
            Table tableAnnotation = clazz.getAnnotation(Table.class);
            tableName = tableAnnotation.name();
        }

        // Lấy danh sách các cột từ các trường (fields) của lớp T
        List<String> columnNames = new ArrayList<>();
        List<String> valuesPlaceholders = new ArrayList<>();
        List<String> columnTypes = new ArrayList<>();

        // Duyệt qua tất cả các trường (fields) của lớp T
        for (Field field : clazz.getDeclaredFields()) {
            // Cho phép truy cập private fields
            field.setAccessible(true);
            // Bỏ qua các trường @Transient
            if (field.getAnnotation(Transient.class) == null) {
                columnNames.add(field.getName());
                valuesPlaceholders.add("?");
                columnTypes.add(field.getType().getName());
            }
        }

        // build SQL Query
        StringBuilder sql = new StringBuilder("INSERT INTO ");
        sql.append(tableName).append(" (");

        // Thêm các tên cột vào câu lệnh SQL
        for (String column : columnNames) {
            sql.append(column).append(", ");
        }

        // Loại bỏ dấu phẩy cuối cùng và thêm VALUES
        sql.setLength(sql.length() - 2);
        sql.append(") VALUES (");

        // Thêm các dấu ? vào VALUES (Placeholder cho các tham số)
        for (int i = 0; i < columnNames.size(); i++) {
            sql.append("?, ");
        }

        sql.setLength(sql.length() - 2); // Loại bỏ dấu phẩy cuối cùng
        sql.append(")");

        // Câu lệnh SQL đã hoàn chỉnh
        try (Connection connection = entityManager.unwrap(Connection.class);
             PreparedStatement preparedStatement = connection.prepareStatement(sql.toString())) {

            int count = 0;

            // Duyệt qua các entities và chèn từng entity vào cơ sở dữ liệu
            for (T entity : entities) {
                int paramIndex = 1;
                for (int i = 0; i < columnNames.size(); i++) {
                    String columnName = columnNames.get(i);
                    Object columnValue = getColumnValue(entity, columnName);

                    // Nếu giá trị là null, không chèn cột vào
                    if (columnValue != null) {
                        preparedStatement.setObject(paramIndex++, columnValue);
                    } else {
                        preparedStatement.setNull(paramIndex++, getSqlTypeForJavaType(columnTypes.get(i)));
                    }
                }

                preparedStatement.addBatch();
                count++;

                // Nếu đạt đến batch size, thực thi batch
                if (count % batchSize == 0) {
                    preparedStatement.executeBatch();
                }
            }

            // Thực thi batch còn lại
            preparedStatement.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Bulk insert failed", e);
        }
    }

    /**
     * get entity's values from reflection
     * @param entity
     * @param columnName
     * @return
     */
    private Object getColumnValue(T entity, String columnName) {
        try {
            Field field = entity.getClass().getDeclaredField(columnName);
            field.setAccessible(true);
            return field.get(entity);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Error getting column value for " + columnName, e);
        }
    }
    /**
     * Declare data type mapping for insert
     * @param javaType
     * @return
     */
    private int getSqlTypeForJavaType(String javaType) {
        switch (javaType) {
            case "java.lang.String":
                return java.sql.Types.VARCHAR;
            case "java.lang.Integer":
                return java.sql.Types.INTEGER;
            case "java.lang.Long":
                return java.sql.Types.BIGINT;
            case "java.lang.Double":
                return java.sql.Types.DOUBLE;
            case "java.lang.Float":
                return java.sql.Types.FLOAT;
            case "java.lang.Boolean":
                return java.sql.Types.BOOLEAN;
            case "java.sql.Date":
                return java.sql.Types.DATE;
            case "java.sql.Timestamp":
                return java.sql.Types.TIMESTAMP;
            default:
                return java.sql.Types.OTHER;
        }
    }
}
