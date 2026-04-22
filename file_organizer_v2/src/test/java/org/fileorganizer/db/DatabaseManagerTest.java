package org.fileorganizer.db;

import org.fileorganizer.model.FileRecord;
import org.junit.jupiter.api.*;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DatabaseManager 单元测试类
 * 测试数据库管理类的各项功能
 */
class DatabaseManagerTest {

    private static final String TEST_DB_FILE = "test_file_organizer.db";
    private DatabaseManager dbManager;
    private DatabaseInitializer initializer;

    @BeforeEach
    void setUp() throws Exception {
        dbManager = new DatabaseManager(TEST_DB_FILE);
        dbManager.connect();

        initializer = new DatabaseInitializer(dbManager);
        if (!initializer.isInitialized()) {
            initializer.initialize();
        }

        // 清空测试数据
        dbManager.clearAllRecords();
    }

    @AfterEach
    void tearDown() {
        dbManager.disconnect();
        // 删除测试数据库文件
        java.io.File dbFile = new java.io.File(TEST_DB_FILE);
        if (dbFile.exists()) {
            dbFile.delete();
        }
    }

    @Test
    void testConnection() throws SQLException {
        assertNotNull(dbManager, "DatabaseManager should not be null");
        assertFalse(dbManager.tableExists("nonexistent_table"), "Nonexistent table should not exist");
        assertTrue(dbManager.tableExists("file_records"), "File records table should exist");
    }

    @Test
    void testSaveFileRecord() throws SQLException {
        FileRecord record = new FileRecord(
                "/test/path",
                "test.jpg",
                1024L,
                "test_md5_hash",
                "图片"
        );
        record.setMoved(true);
        record.setTargetPath("/target/path/test.jpg");

        int result = dbManager.saveFileRecord(record);

        assertEquals(1, result, "Should save 1 record");
        assertTrue(record.getId() > 0, "Record should have a valid ID");
    }

    @Test
    void testFindByIdentifier() throws SQLException {
        // 先保存一条记录
        FileRecord record = new FileRecord(
                "/test/path",
                "unique_name.txt",
                2048L,
                "unique_md5",
                "文档"
        );
        dbManager.saveFileRecord(record);

        // 查询记录
        FileRecord found = dbManager.findByPath("/test/path", "unique_name.txt");

        assertNotNull(found, "Should find the saved record");
        assertEquals("/test/path", found.getFilePath());
        assertEquals("unique_name.txt", found.getFileName());
        assertEquals(2048L, found.getFileSize());
        assertEquals("unique_md5", found.getMd5Hash());
    }

    @Test
    void testFindByMd5() throws SQLException {
        // 保存多条记录，部分具有相同的MD5
        FileRecord record1 = new FileRecord("/path1", "file1.jpg", 100, "same_md5", "图片");
        FileRecord record2 = new FileRecord("/path2", "file2.jpg", 100, "same_md5", "图片");
        FileRecord record3 = new FileRecord("/path3", "file3.jpg", 100, "different_md5", "图片");

        dbManager.saveFileRecord(record1);
        dbManager.saveFileRecord(record2);
        dbManager.saveFileRecord(record3);

        // 查询相同MD5的记录
        List<FileRecord> sameMd5Records = dbManager.findByMd5("same_md5");

        assertEquals(2, sameMd5Records.size(), "Should find 2 records with same MD5");
    }

    @Test
    void testSearchRecords() throws SQLException {
        // 保存多条测试记录
        FileRecord record1 = new FileRecord("/path1", "test_image.jpg", 100, "md5_1", "图片");
        FileRecord record2 = new FileRecord("/path2", "test_video.mp4", 200, "md5_2", "视频");
        FileRecord record3 = new FileRecord("/path3", "other_file.pdf", 300, "md5_3", "文档");

        record1.setMoved(true);
        record2.setMoved(false);
        record3.setMoved(true);

        dbManager.saveFileRecord(record1);
        dbManager.saveFileRecord(record2);
        dbManager.saveFileRecord(record3);

        // 测试按文件名搜索
        List<FileRecord> byName = dbManager.searchRecords("test", null, null);
        assertEquals(2, byName.size(), "Should find 2 records containing 'test'");

        // 测试按类型搜索
        List<FileRecord> byType = dbManager.searchRecords(null, "图片", null);
        assertEquals(1, byType.size(), "Should find 1 record with type '图片'");

        // 测试按移动状态搜索
        List<FileRecord> byMoved = dbManager.searchRecords(null, null, true);
        assertEquals(2, byMoved.size(), "Should find 2 moved records");

        // 组合搜索
        List<FileRecord> combined = dbManager.searchRecords("test", "图片", true);
        assertEquals(1, combined.size(), "Should find 1 record matching all criteria");
    }

    @Test
    void testUpdateRecord() throws SQLException {
        // 保存初始记录
        FileRecord record = new FileRecord("/path", "file.txt", 100, "md5_old", "文档");
        dbManager.saveFileRecord(record);
        int originalId = record.getId();

        // 更新记录（使用相同的路径和文件名触发更新）
        FileRecord updated = new FileRecord("/path", "file.txt", 200, "md5_new", "文档");
        updated.setMoved(true);
        updated.setTargetPath("/new/path/file.txt");
        dbManager.saveFileRecord(updated);

        // 验证更新
        FileRecord found = dbManager.findByPath("/path", "file.txt");
        assertEquals(originalId, found.getId(), "ID should remain the same");
        assertEquals(200L, found.getFileSize(), "File size should be updated");
        assertEquals("md5_new", found.getMd5Hash(), "MD5 should be updated");
        assertTrue(found.isMoved(), "Moved status should be updated");
    }

    @Test
    void testDeleteRecord() throws SQLException {
        // 保存记录
        FileRecord record = new FileRecord("/path", "file.txt", 100, "md5", "文档");
        dbManager.saveFileRecord(record);
        int id = record.getId();

        // 删除记录
        boolean deleted = dbManager.deleteRecord(id);

        assertTrue(deleted, "Delete should return true");

        // 验证删除
        FileRecord found = dbManager.findByPath("/path", "file.txt");
        assertNull(found, "Record should be deleted");
    }

    @Test
    void testClearAllRecords() throws SQLException {
        // 保存多条记录
        for (int i = 0; i < 5; i++) {
            FileRecord record = new FileRecord("/path" + i, "file" + i + ".txt", 100, "md5" + i, "文档");
            dbManager.saveFileRecord(record);
        }

        // 清空所有记录
        int cleared = dbManager.clearAllRecords();

        assertEquals(5, cleared, "Should clear 5 records");

        // 验证清空
        DatabaseManager.Statistics stats = dbManager.getStatistics();
        assertEquals(0, stats.totalFiles, "Should have 0 files after clearing");
    }

    @Test
    void testGetStatistics() throws SQLException {
        // 保存测试数据
        FileRecord record1 = new FileRecord("/path1", "file1.jpg", 100, "md5_1", "图片");
        FileRecord record2 = new FileRecord("/path2", "file2.jpg", 100, "md5_1", "图片"); // 重复MD5
        FileRecord record3 = new FileRecord("/path3", "file3.mp4", 200, "md5_2", "视频");

        record1.setMoved(true);
        record2.setMoved(false);
        record3.setMoved(true);

        dbManager.saveFileRecord(record1);
        dbManager.saveFileRecord(record2);
        dbManager.saveFileRecord(record3);

        // 获取统计信息
        DatabaseManager.Statistics stats = dbManager.getStatistics();

        assertEquals(3, stats.totalFiles, "Total files should be 3");
        assertEquals(2, stats.movedFiles, "Moved files should be 2");
        assertTrue(stats.duplicateFiles > 0, "Should have duplicate files");
        assertEquals(2, stats.filesByType.getOrDefault("图片", 0), "Should have 2 image files");
        assertEquals(1, stats.filesByType.getOrDefault("视频", 0), "Should have 1 video file");
    }

    @Test
    void testEmptyResults() throws SQLException {
        // 测试空结果情况
        FileRecord found = dbManager.findByPath("/nonexistent", "file.txt");
        assertNull(found, "Should return null for non-existent record");

        List<FileRecord> list = dbManager.findByMd5("nonexistent_md5");
        assertTrue(list.isEmpty(), "Should return empty list for non-existent MD5");

        List<FileRecord> search = dbManager.searchRecords("nonexistent", null, null);
        assertTrue(search.isEmpty(), "Should return empty list for non-matching search");
    }

    @Test
    void testRecordTimestamp() throws SQLException {
        // 保存记录并验证时间戳
        FileRecord record = new FileRecord("/path", "file.txt", 100, "md5", "文档");
        LocalDateTime beforeSave = LocalDateTime.now().minusSeconds(1);

        dbManager.saveFileRecord(record);

        LocalDateTime afterSave = LocalDateTime.now().plusSeconds(1);

        FileRecord found = dbManager.findByPath("/path", "file.txt");
        assertNotNull(found.getProcessedTime(), "Processed time should not be null");
        assertTrue(found.getProcessedTime().isAfter(beforeSave) && 
                   found.getProcessedTime().isBefore(afterSave),
                   "Processed time should be within expected range");
    }

    @Test
    void testSpecialCharactersInPaths() throws SQLException {
        // 测试特殊字符处理
        String specialPath = "/path with spaces/sub dir";
        String specialName = "file with 特殊 chars.jpg";

        FileRecord record = new FileRecord(specialPath, specialName, 100, "md5", "图片");
        int saved = dbManager.saveFileRecord(record);

        assertEquals(1, saved, "Should save record with special characters");

        FileRecord found = dbManager.findByPath(specialPath, specialName);
        assertNotNull(found, "Should find record with special characters");
        assertEquals(specialPath, found.getFilePath());
        assertEquals(specialName, found.getFileName());
    }

    @Test
    void testLargeFileSize() throws SQLException {
        // 测试大文件大小处理
        long largeSize = Long.MAX_VALUE;
        FileRecord record = new FileRecord("/path", "large_file.bin", largeSize, "md5", "其他");

        int saved = dbManager.saveFileRecord(record);
        assertEquals(1, saved, "Should save record with large file size");

        FileRecord found = dbManager.findByPath("/path", "large_file.bin");
        assertEquals(largeSize, found.getFileSize(), "File size should be preserved");
    }
}