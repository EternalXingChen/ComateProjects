package org.fileorganizer.service;

import org.fileorganizer.model.FileRecord;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件扫描服务
 * 负责扫描目录中的文件，支持递归扫描
 */
public class FileScanner {

    /**
     * 扫描目录中的所有文件（不递归）
     *
     * @param directory 要扫描的目录
     * @return 文件记录列表
     * @throws IOException 如果IO操作失败
     */
    public List<FileRecord> scanDirectory(Path directory) throws IOException {
        return scanDirectory(directory, false);
    }

    /**
     * 扫描目录中的所有文件
     *
     * @param directory 要扫描的目录
     * @param recursive 是否递归扫描子目录
     * @return 文件记录列表
     * @throws IOException 如果IO操作失败
     */
    public List<FileRecord> scanDirectory(Path directory, boolean recursive) throws IOException {
        List<FileRecord> fileRecords = new ArrayList<>();

        if (!Files.exists(directory)) {
            throw new IOException("目录不存在: " + directory);
        }

        if (!Files.isDirectory(directory)) {
            throw new IOException("路径不是目录: " + directory);
        }

        if (recursive) {
            // 递归扫描
            Files.walkFileTree(directory, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    if (shouldProcessFile(file)) {
                        try {
                            FileRecord record = createFileRecord(file, directory);
                            fileRecords.add(record);
                        } catch (IOException e) {
                            System.err.println("处理文件失败: " + file + " - " + e.getMessage());
                        }
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path file, IOException exc) {
                    System.err.println("访问文件失败: " + file + " - " + exc.getMessage());
                    return FileVisitResult.CONTINUE;
                }
            });
        } else {
            // 只扫描当前目录
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(directory)) {
                for (Path file : stream) {
                    if (Files.isRegularFile(file) && shouldProcessFile(file)) {
                        FileRecord record = createFileRecord(file, directory);
                        fileRecords.add(record);
                    }
                }
            }
        }

        return fileRecords;
    }

    /**
     * 判断文件是否需要处理
     * 跳过隐藏文件和空文件
     */
    private boolean shouldProcessFile(Path file) {
        String fileName = file.getFileName().toString();

        // 跳过隐藏文件
        if (fileName.startsWith(".")) {
            return false;
        }

        // 跳过零字节文件
        try {
            if (Files.size(file) == 0) {
                return false;
            }
        } catch (IOException e) {
            System.err.println("获取文件大小失败: " + file + " - " + e.getMessage());
            return false;
        }

        return true;
    }

    /**
     * 创建文件记录
     *
     * @param file 文件路径
     * @param baseDirectory 基础目录（用于计算相对路径）
     * @return 文件记录对象
     * @throws IOException 如果IO操作失败
     */
    private FileRecord createFileRecord(Path file, Path baseDirectory) throws IOException {
        FileRecord record = new FileRecord();

        // 计算相对路径
        Path relativePath = baseDirectory.relativize(file.getParent());
        String filePath = relativePath.toString();

        record.setFilePath(filePath);
        record.setFileName(file.getFileName().toString());
        record.setFileSize(Files.size(file));

        return record;
    }

    /**
     * 扫描目录中的所有文件（字符串路径重载）
     *
     * @param directoryPath 目录路径字符串
     * @return 文件记录列表
     * @throws IOException 如果IO操作失败
     */
    public List<FileRecord> scanDirectory(String directoryPath) throws IOException {
        return scanDirectory(Path.of(directoryPath), false);
    }

    /**
     * 扫描目录中的所有文件（字符串路径重载）
     *
     * @param directoryPath 目录路径字符串
     * @param recursive 是否递归扫描子目录
     * @return 文件记录列表
     * @throws IOException 如果IO操作失败
     */
    public List<FileRecord> scanDirectory(String directoryPath, boolean recursive) throws IOException {
        return scanDirectory(Path.of(directoryPath), recursive);
    }

    /**
     * 统计目录信息
     *
     * @param directory 目录路径
     * @param recursive 是否递归统计
     * @return 目录信息统计对象
     * @throws IOException 如果IO操作失败
     */
    public DirectoryInfo getDirectoryInfo(Path directory, boolean recursive) throws IOException {
        DirectoryInfo info = new DirectoryInfo();
        info.directory = directory;
        info.fileCount = 0;
        info.totalSize = 0;
        info.directoryCount = 0;

        if (!Files.exists(directory) || !Files.isDirectory(directory)) {
            return info;
        }

        if (recursive) {
            Files.walkFileTree(directory, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    if (shouldProcessFile(file)) {
                        try {
                            info.fileCount++;
                            info.totalSize += Files.size(file);
                        } catch (IOException e) {
                            System.err.println("获取文件大小失败: " + file);
                        }
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                    if (!dir.equals(directory)) {
                        info.directoryCount++;
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        } else {
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(directory)) {
                for (Path path : stream) {
                    if (Files.isRegularFile(path) && shouldProcessFile(path)) {
                        info.fileCount++;
                        info.totalSize += Files.size(path);
                    } else if (Files.isDirectory(path)) {
                        info.directoryCount++;
                    }
                }
            }
        }

        return info;
    }

    /**
     * 目录信息统计类
     */
    public static class DirectoryInfo {
        public Path directory;
        public int fileCount;
        public int directoryCount;
        public long totalSize;

        @Override
        public String toString() {
            return String.format("DirectoryInfo{path=%s, files=%d, directories=%d, size=%d bytes}",
                    directory, fileCount, directoryCount, totalSize);
        }
    }
}