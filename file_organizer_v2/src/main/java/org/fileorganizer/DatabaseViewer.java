package org.fileorganizer;

import org.fileorganizer.db.DatabaseManager;

import java.util.List;

/**
 * 数据库查看工具
 * 用于查看文件整理数据库中的记录
 */
public class DatabaseViewer {

    public static void main(String[] args) {
        System.out.println("===================================");
        System.out.println("  数据库记录查看工具");
        System.out.println("===================================\n");

        DatabaseManager dbManager = new DatabaseManager("file_organizer.db");

        try {
            dbManager.connect();

            // 显示统计信息
            System.out.println("【统计信息】");
            DatabaseManager.Statistics stats = dbManager.getStatistics();
            System.out.println("  总文件数: " + stats.totalFiles);
            System.out.println("  已移动: " + stats.movedFiles);
            System.out.println("  重复文件: " + stats.duplicateFiles);
            System.out.println("  文件分类:");
            for (String type : stats.filesByType.keySet()) {
                System.out.println("    " + type + ": " + stats.filesByType.get(type) + " 个");
            }

            // 显示所有记录
            System.out.println("\n【文件记录】");
            List<org.fileorganizer.model.FileRecord> allRecords = dbManager.searchRecords(null, null, null);

            if (allRecords.isEmpty()) {
                System.out.println("  暂无记录");
            } else {
                System.out.println("  共 " + allRecords.size() + " 条记录:\n");

                for (int i = 0; i < allRecords.size(); i++) {
                    org.fileorganizer.model.FileRecord record = allRecords.get(i);
                    System.out.println("  [" + (i + 1) + "] ID: " + record.getId());
                    System.out.println("      文件名: " + record.getFileName());
                    System.out.println("      路径: " + record.getFilePath());
                    System.out.println("      大小: " + record.getFileSize() + " bytes");
                    System.out.println("      MD5: " + record.getMd5Hash());
                    System.out.println("      类型: " + record.getFileType());
                    System.out.println("      状态: " + (record.isMoved() ? "已移动" : "未移动"));
                    if (record.getTargetPath() != null) {
                        System.out.println("      目标: " + record.getTargetPath());
                    }
                    System.out.println("      时间: " + record.getProcessedTime());
                    System.out.println();
                }
            }

            // 显示相同MD5的文件组
            System.out.println("\n【重复文件分析】");
            java.util.Map<String, Integer> md5Count = new java.util.HashMap<>();
            for (org.fileorganizer.model.FileRecord record : allRecords) {
                String md5 = record.getMd5Hash();
                md5Count.put(md5, md5Count.getOrDefault(md5, 0) + 1);
            }

            int duplicateCount = 0;
            for (String md5 : md5Count.keySet()) {
                if (md5Count.get(md5) > 1) {
                    duplicateCount++;
                    System.out.println("  MD5: " + md5);
                    System.out.println("  重复次数: " + md5Count.get(md5));
                    for (org.fileorganizer.model.FileRecord record : allRecords) {
                        if (record.getMd5Hash().equals(md5)) {
                            System.out.println("    - " + record.getFileName() + " (" + record.getFilePath() + ")");
                        }
                    }
                    System.out.println();
                }
            }

            if (duplicateCount == 0) {
                System.out.println("  没有发现重复文件");
            }

            System.out.println("===================================");
            System.out.println("  查看完成!");
            System.out.println("===================================");

        } catch (Exception e) {
            System.err.println("发生错误: " + e.getMessage());
            e.printStackTrace();
        } finally {
            dbManager.disconnect();
        }
    }
}