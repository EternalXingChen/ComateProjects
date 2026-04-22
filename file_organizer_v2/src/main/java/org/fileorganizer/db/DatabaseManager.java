package org.fileorganizer.db;

import org.fileorganizer.model.FileRecord;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * SQLite 数据库管理类
 * 负责数据库的连接、查询、更新等核心操作
 */
public class DatabaseManager {

    private Connection connection;
    private final String dbPath;

    /**
     * 构造函数
     * @param dbPath 数据库文件路径
     */
    public DatabaseManager(String dbPath) {
        this.dbPath = dbPath;
    }

    /**
     * 建立数据库连接
     */
    public void connect() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        }
    }

    /**
     * 关闭数据库连接
     */
    public void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("关闭数据库连接失败: " + e.getMessage());
        }
    }

    /**
     * 检查表是否存在
     */
    public boolean tableExists(String tableName) throws SQLException {
        String sql = "SELECT name FROM sqlite_master WHERE type='table' AND name=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, tableName);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * 执行更新操作（INSERT, UPDATE, DELETE）
     */
    public int executeUpdate(String sql) throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            return stmt.executeUpdate(sql);
        }
    }

    /**
     * 执行更新操作（带参数）
     */
    public int executeUpdate(String sql, Object... params) throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            setParameters(stmt, params);
            return stmt.executeUpdate();
        }
    }

    /**
     * 查询单个FileRecord
     */
    public FileRecord queryFileRecord(String sql, Object... params) throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            setParameters(stmt, params);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return extractFileRecord(rs);
                }
                return null;
            }
        }
    }

    /**
     * 查询FileRecord列表
     */
    public List<FileRecord> queryFileRecords(String sql, Object... params) throws SQLException {
        List<FileRecord> records = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            setParameters(stmt, params);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(extractFileRecord(rs));
                }
            }
        }
        return records;
    }

    /**
     * 保存文件记录
     */
    public int saveFileRecord(FileRecord record) throws SQLException {
        String sql = "INSERT INTO file_records (file_path, file_name, file_size, md5_hash, file_type, processed_time, moved, target_path, duplicate_count, duplicate_info, is_shortest) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                     "ON CONFLICT(file_path, file_name) DO UPDATE SET " +
                     "file_size = excluded.file_size, " +
                     "md5_hash = excluded.md5_hash, " +
                     "file_type = excluded.file_type, " +
                     "processed_time = excluded.processed_time, " +
                     "moved = excluded.moved, " +
                     "target_path = excluded.target_path, " +
                     "duplicate_count = excluded.duplicate_count, " +
                     "duplicate_info = excluded.duplicate_info, " +
                     "is_shortest = excluded.is_shortest";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, record.getFilePath());
            stmt.setString(2, record.getFileName());
            stmt.setLong(3, record.getFileSize());
            stmt.setString(4, record.getMd5Hash());
            stmt.setString(5, record.getFileType());
            stmt.setTimestamp(6, Timestamp.valueOf(record.getProcessedTime()));
            stmt.setBoolean(7, record.isMoved());
            stmt.setString(8, record.getTargetPath());
            stmt.setInt(9, record.getDuplicateCount());
            stmt.setString(10, record.getDuplicateInfo());
            stmt.setBoolean(11, record.isShortest());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        record.setId(rs.getInt(1));
                    }
                }
                return affectedRows;
            }
            return 0;
        }
    }

    /**
     * 根据MD5查询文件记录
     */
    public List<FileRecord> findByMd5(String md5Hash) throws SQLException {
        String sql = "SELECT * FROM file_records WHERE md5_hash = ?";
        return queryFileRecords(sql, md5Hash);
    }

    /**
     * 根据文件路径查询记录
     */
    public FileRecord findByPath(String filePath, String fileName) throws SQLException {
        String sql = "SELECT * FROM file_records WHERE file_path = ? AND file_name = ?";
        return queryFileRecord(sql, filePath, fileName);
    }

    /**
     * 条件查询文件记录
     */
    public List<FileRecord> searchRecords(String fileName, String fileType, Boolean moved) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM file_records WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (fileName != null && !fileName.isEmpty()) {
            sql.append(" AND file_name LIKE ?");
            params.add("%" + fileName + "%");
        }

        if (fileType != null && !fileType.isEmpty()) {
            sql.append(" AND file_type = ?");
            params.add(fileType);
        }

        if (moved != null) {
            sql.append(" AND moved = ?");
            params.add(moved);
        }

        sql.append(" ORDER BY processed_time DESC");

        return queryFileRecords(sql.toString(), params.toArray());
    }

    /**
     * 获取统计信息
     */
    public Statistics getStatistics() throws SQLException {
        Statistics stats = new Statistics();

        // 总文件数
        String totalSql = "SELECT COUNT(*) FROM file_records";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(totalSql)) {
            if (rs.next()) {
                stats.totalFiles = rs.getInt(1);
            }
        }

        // 已移动文件数
        String movedSql = "SELECT COUNT(*) FROM file_records WHERE moved = 1";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(movedSql)) {
            if (rs.next()) {
                stats.movedFiles = rs.getInt(1);
            }
        }

        // 重复文件数（相同MD5的文件数减去唯一MD5数）
        String duplicateSql = "SELECT COUNT(*) - COUNT(DISTINCT md5_hash) FROM file_records";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(duplicateSql)) {
            if (rs.next()) {
                stats.duplicateFiles = rs.getInt(1);
            }
        }

        // 按类型统计
        String typeSql = "SELECT file_type, COUNT(*) as count FROM file_records GROUP BY file_type";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(typeSql)) {
            while (rs.next()) {
                stats.filesByType.put(rs.getString("file_type"), rs.getInt("count"));
            }
        }

        return stats;
    }

    /**
     * 删除记录
     */
    public boolean deleteRecord(int id) throws SQLException {
        String sql = "DELETE FROM file_records WHERE id = ?";
        return executeUpdate(sql, id) > 0;
    }

    /**
     * 清空所有记录
     */
    public int clearAllRecords() throws SQLException {
        String sql = "DELETE FROM file_records";
        return executeUpdate(sql);
    }

    /**
     * 从ResultSet中提取FileRecord对象
     */
    private FileRecord extractFileRecord(ResultSet rs) throws SQLException {
        FileRecord record = new FileRecord();
        record.setId(rs.getInt("id"));
        record.setFilePath(rs.getString("file_path"));
        record.setFileName(rs.getString("file_name"));
        record.setFileSize(rs.getLong("file_size"));
        record.setMd5Hash(rs.getString("md5_hash"));
        record.setFileType(rs.getString("file_type"));
        record.setProcessedTime(rs.getTimestamp("processed_time").toLocalDateTime());
        record.setMoved(rs.getBoolean("moved"));
        record.setTargetPath(rs.getString("target_path"));
        
        // 新增字段
        record.setDuplicateCount(rs.getInt("duplicate_count"));
        record.setDuplicateInfo(rs.getString("duplicate_info"));
        record.setShortest(rs.getBoolean("is_shortest"));
        
        return record;
    }

    /**
     * 设置PreparedStatement参数
     */
    private void setParameters(PreparedStatement stmt, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
    }

    /**
     * 统计信息内部类
     */
    public static class Statistics {
        public int totalFiles;
        public int movedFiles;
        public int duplicateFiles;
        public java.util.Map<String, Integer> filesByType = new java.util.HashMap<>();

        @Override
        public String toString() {
            return "Statistics{" +
                    "totalFiles=" + totalFiles +
                    ", movedFiles=" + movedFiles +
                    ", duplicateFiles=" + duplicateFiles +
                    ", filesByType=" + filesByType +
                    '}';
        }
    }
}