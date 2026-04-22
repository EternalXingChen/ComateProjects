package org.fileorganizer.db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

/**
 * 数据库初始化类
 * 负责读取SQL脚本并初始化数据库表结构
 */
public class DatabaseInitializer {

    private final DatabaseManager dbManager;

    public DatabaseInitializer(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    /**
     * 初始化数据库
     * 读取并执行schema.sql脚本
     */
    public void initialize() throws SQLException, IOException {
        String sqlSchema = readSchemaSql();
        executeSchemaSql(sqlSchema);
    }

    /**
     * 从资源文件中读取SQL脚本
     */
    private String readSchemaSql() throws IOException {
        try (InputStream inputStream = getClass().getClassLoader()
                .getResourceAsStream("database/schema.sql")) {
            if (inputStream == null) {
                throw new IOException("无法找到schema.sql文件");
            }
            // 兼容Java 11的读取方式
            StringBuilder stringBuilder = new StringBuilder();
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                stringBuilder.append(new String(buffer, 0, bytesRead, StandardCharsets.UTF_8));
            }
            return stringBuilder.toString();
        }
    }

    /**
     * 执行SQL脚本
     * 将脚本按分号分割成多个SQL语句执行
     */
    private void executeSchemaSql(String sqlSchema) throws SQLException {
        // 按分号分割SQL语句
        String[] statements = sqlSchema.split(";");

        for (String statement : statements) {
            String trimmedStatement = statement.trim();
            if (!trimmedStatement.isEmpty()) {
                dbManager.executeUpdate(trimmedStatement);
            }
        }
    }

    /**
     * 检查数据库是否已初始化
     */
    public boolean isInitialized() throws SQLException {
        return dbManager.tableExists("file_records");
    }
}