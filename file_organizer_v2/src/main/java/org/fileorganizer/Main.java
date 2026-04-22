package org.fileorganizer;

import org.fileorganizer.db.DatabaseInitializer;
import org.fileorganizer.db.DatabaseManager;
import org.fileorganizer.model.FileRecord;
import org.fileorganizer.util.FileClassifier;
import org.fileorganizer.util.MD5Calculator;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * 文件整理及去重工具 - 主程序入口
 * 新版本v2：基于SQLite数据库的版本
 */
public class Main {

    private static final String DATABASE_FILE = "file_organizer.db";

    public static void main(String[] args) {
        System.out.println("===================================");
        System.out.println("  文件整理及去重工具 v2 (数据库版)");
        System.out.println("===================================\n");

        // 1. 初始化数据库
        System.out.println("步骤1: 初始化数据库...");
        DatabaseManager dbManager = new DatabaseManager(DATABASE_FILE);

        try {
            dbManager.connect();

            DatabaseInitializer initializer = new DatabaseInitializer(dbManager);
            if (!initializer.isInitialized()) {
                initializer.initialize();
                System.out.println("✓ 数据库初始化完成");
            } else {
                System.out.println("✓ 数据库已存在");
            }

            // 2. 测试数据库功能
            System.out.println("\n步骤2: 测试数据库功能...");

            // 插入测试记录
            FileRecord testRecord = new FileRecord(
                    "/test/path",
                    "test.jpg",
                    1024,
                    "d41d8cd98f00b204e9800998ecf8427e",
                    "图片"
            );
            testRecord.setMoved(true);
            testRecord.setTargetPath("/test/target/test.jpg");

            int saved = dbManager.saveFileRecord(testRecord);
            System.out.println("✓ 保存测试记录: " + saved + " 条");

            // 查询测试
            FileRecord found = dbManager.findByPath("/test/path", "test.jpg");
            System.out.println("✓ 查询记录: " + (found != null ? found.getFileName() : "未找到"));

            // MD5查询测试
            List<FileRecord> byMd5 = dbManager.findByMd5("d41d8cd98f00b204e9800998ecf8427e");
            System.out.println("✓ MD5查询: 找到 " + byMd5.size() + " 条记录");

            // 条件查询测试
            List<FileRecord> searchResult = dbManager.searchRecords("test", "图片", true);
            System.out.println("✓ 条件查询: 找到 " + searchResult.size() + " 条记录");

            // 统计信息
            System.out.println("\n步骤3: 数据库统计信息...");
            DatabaseManager.Statistics stats = dbManager.getStatistics();
            System.out.println("✓ " + stats);

            // 3. 测试文件分类功能
            System.out.println("\n步骤4: 测试文件分类功能...");
            String[] testFiles = {"photo.jpg", "movie.mp4", "document.pdf", "music.mp3", "code.java", "unknown.xyz"};
            for (String file : testFiles) {
                String type = FileClassifier.classify(file);
                System.out.println("  " + file + " -> " + type);
            }

            // 4. 测试MD5计算功能
            System.out.println("\n步骤5: 测试MD5计算功能...");
            testMD5Calculation();

            // 5. 如果提供了源目录参数，扫描并处理文件
            if (args.length >= 1) {
                System.out.println("\n步骤6: 扫描指定目录...");
                processDirectory(args[0], dbManager);
            } else {
                System.out.println("\n步骤6: 目录扫描跳过（需要提供源目录参数）");
                System.out.println("使用方法: java org.fileorganizer.Main <源目录>");
            }

            System.out.println("\n===================================");
            System.out.println("测试完成!");
            System.out.println("===================================");

        } catch (Exception e) {
            System.err.println("发生错误: " + e.getMessage());
            e.printStackTrace();
        } finally {
            dbManager.disconnect();
        }
    }

    /**
     * 测试MD5计算功能
     */
    private static void testMD5Calculation() throws IOException {
        // 创建临时测试文件
        Path testFile = Paths.get("temp_test_file.txt");
        try {
            // 写入测试内容
            java.nio.file.Files.write(testFile, "Hello, World!".getBytes());

            // 计算MD5
            String md5 = MD5Calculator.calculateMD5(testFile);
            System.out.println("  测试文件MD5: " + md5);

            // 验证MD5
            boolean verified = MD5Calculator.verifyMD5(testFile, md5);
            System.out.println("  MD5验证: " + (verified ? "成功" : "失败"));

        } finally {
            // 删除测试文件
            java.nio.file.Files.deleteIfExists(testFile);
        }
    }

    /**
     * 处理指定目录
     */
    private static void processDirectory(String sourcePath, DatabaseManager dbManager) throws Exception {
        Path sourceDir = Paths.get(sourcePath);

        if (!java.nio.file.Files.exists(sourceDir)) {
            System.err.println("源目录不存在: " + sourcePath);
            return;
        }

        if (!java.nio.file.Files.isDirectory(sourceDir)) {
            System.err.println("路径不是目录: " + sourcePath);
            return;
        }

        // 扫描目录（递归）
        org.fileorganizer.service.FileScanner scanner = new org.fileorganizer.service.FileScanner();
        List<FileRecord> files = scanner.scanDirectory(sourceDir, true);

        System.out.println("  扫描到 " + files.size() + " 个文件");

        // 显示前10个文件
        int displayCount = Math.min(10, files.size());
        for (int i = 0; i < displayCount; i++) {
            FileRecord file = files.get(i);
            System.out.println("  [" + (i + 1) + "] " + file.getFileName() + " (" + file.getFileSize() + " bytes)");

            // 计算MD5
            String md5 = MD5Calculator.calculateMD5(sourceDir.resolve(file.getFilePath()).resolve(file.getFileName()));
            file.setMd5Hash(md5);

            // 分类文件类型
            String fileType = FileClassifier.classify(file.getFileName());
            file.setFileType(fileType);

            // 检查是否已存在
            List<FileRecord> existing = dbManager.findByMd5(md5);
            if (existing.isEmpty()) {
                System.out.println("      -> 新文件，类型: " + fileType);
                dbManager.saveFileRecord(file);
            } else {
                System.out.println("      -> 重复文件（" + existing.size() + " 个相同文件）");
            }
        }

        if (files.size() > displayCount) {
            System.out.println("  ... 还有 " + (files.size() - displayCount) + " 个文件");
        }
    }
}