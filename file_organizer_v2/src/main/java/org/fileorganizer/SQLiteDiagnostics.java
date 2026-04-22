package org.fileorganizer;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.*;

/**
 * 简化的SQLite异常诊断工具
 * 用于诊断和修复SQLite相关问题
 */
public class SQLiteDiagnostics {

    private static final String DB_FILE = "file_organizer.db";
    private static final String LOG_FILE = "sqlite_diagnostics.log";
    private static PrintWriter logWriter;

    public static void main(String[] args) {
        System.out.println("=================================");
        System.out.println("  SQLite异常诊断工具");
        System.out.println("=================================");
        System.out.println("");

        try {
            // 初始化日志
            initLogger();

            // 诊断步骤
            checkDatabaseFile();
            checkSQLiteDriver();
            simpleTableCheck();
            printRecommendations();

            System.out.println("\n===================================");
            System.out.println("  诊断完成!");
            System.out.println("===================================");
            System.out.println("");
            System.out.println("日志文件: " + LOG_FILE);
            System.out.println("如需查看详细诊断信息，请查看日志文件");

        } catch (Exception e) {
            System.err.println("诊断过程发生错误: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeLogger();
        }
    }

    private static void initLogger() throws IOException {
        try {
            logWriter = new PrintWriter(new FileWriter(LOG_FILE, true));
            logWriter.println("=== SQLite诊断日志 [" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "] ===");
            logWriter.flush();
        } catch (IOException e) {
            System.err.println("无法创建日志文件: " + e.getMessage());
            logWriter = null; // 设置为null避免后续错误
        }
    }

    private static void closeLogger() {
        if (logWriter != null) {
            logWriter.println("=== 诊断日志结束 ===");
            logWriter.close();
        }
    }

    private static void log(String message) {
        System.out.println(message);
        if (logWriter != null) {
            logWriter.println(message);
            logWriter.flush();
        }
    }

    private static void log(String message, Exception e) {
        log(message);
        if (logWriter != null) {
            e.printStackTrace(logWriter);
            logWriter.flush();
        }
    }

    private static void checkDatabaseFile() {
        log("【检查1: 数据库文件】");

        File dbFile = new File(DB_FILE);
        if (dbFile.exists()) {
            log("  ✓ 数据库文件存在");
            log("  文件大小: " + dbFile.length() + " bytes");
            log("  最后修改: " + new Date(dbFile.lastModified()));
        } else {
            log("  ✗ 数据库文件不存在（这是正常的，首次运行时会创建）");
        }
    }

    private static void checkSQLiteDriver() {
        log("【检查2: SQLite驱动】");

        try {
            Class.forName("org.sqlite.JDBC");
            log("  ✓ SQLite JDBC驱动类已加载");
        } catch (ClassNotFoundException e) {
            log("  ✗ SQLite JDBC驱动未找到", e);
            log("  解决方案: 确保 lib/sqlite-jdbc.jar 文件存在");
        }
    }

    private static void simpleTableCheck() {
        log("【检查3: 表结构检查】");

        if (!new File(DB_FILE).exists()) {
            log("  ✗ 数据库文件不存在，跳过表结构检查");
            return;
        }

        try {
            java.sql.Connection conn = java.sql.DriverManager.getConnection("jdbc:sqlite:" + DB_FILE);
            java.sql.Statement stmt = conn.createStatement();
            
            // 检查表是否存在
            java.sql.ResultSet tables = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='file_records'");
            
            if (tables.next()) {
                String tableName = tables.getString("name");
                log("  ✓ 找到表: " + tableName);
                
                // 获取表的CREATE语句
                java.sql.ResultSet createTable = stmt.executeQuery("SELECT sql FROM sqlite_master WHERE type='table' AND name='file_records'");
                
                if (createTable.next()) {
                    String createSQL = createTable.getString("sql");
                    log("  表结构SQL: " + createSQL);
                    
                    // 检查是否包含新字段
                    boolean hasDuplicateCount = createSQL.contains("duplicate_count");
                    boolean hasDuplicateInfo = createSQL.contains("duplicate_info");
                    boolean hasIsShortest = createSQL.contains("is_shortest");
                    
                    log("  检查新字段:");
                    log("    - duplicate_count: " + (hasDuplicateCount ? "✓ 存在" : "✗ 缺失"));
                    log("    - duplicate_info: " + (hasDuplicateInfo ? "✓ 存在" : "✗ 缺失"));
                    log("    - is_shortest: " + (hasIsShortest ? "✓ 存在" : "✗ 缺失"));
                    
                    if (hasDuplicateCount && hasDuplicateInfo && hasIsShortest) {
                        log("  ✓ 数据库表结构正确（使用新字段）");
                    } else {
                        log("  ✗ 数据库表结构不完整或使用旧结构");
                        log("  这可能导致扫描时的SQLite异常");
                        log("  解决方案：删除数据库文件，让程序重新创建");
                    }
                }
                
                createTable.close();
            } else {
                log("  ✗ 未找到file_records表");
            }
            
            tables.close();
            stmt.close();
            conn.close();
            
        } catch (Exception e) {
            log("  ✗ 表结构检查失败", e);
            log("  错误类型: " + e.getClass().getName());
        }
    }

    private static void printRecommendations() {
        System.out.println("\n===================================");
        System.out.println("  诊断建议");
        System.out.println("===================================");
        System.out.println("");
        System.out.println("根据诊断结果，推荐以下解决方案：");
        System.out.println("");
        System.out.println("【解决方案1】重新初始化数据库（推荐）");
        System.out.println("  1. 删除旧数据库文件:");
        System.out.println("     rm " + DB_FILE);
        System.out.println("");
        System.out.println("  2. 重新启动GUI（将创建新数据库）:");
        System.out.println("     ./start.sh --gui");
        System.out.println("");
        System.out.println("  这会强制程序创建新的表结构");
        System.out.println("");
        System.out.println("【解决方案2】检查SQLite驱动");
        System.out.println("  1. 检查驱动文件:");
        System.out.println("     ls -lh lib/sqlite-jdbc.jar");
        System.out.println("");
        System.out.println("  2. 如果驱动不存在，重新编译:");
        System.out.println("     ./build.sh");
        System.out.println("");
        System.out.println("【解决方案3】查看详细日志");
        System.out.println("  日志文件: " + LOG_FILE);
        System.out.println("  查看详细错误: cat " + LOG_FILE);
    }
}