package org.fileorganizer.model;

import java.time.LocalDateTime;

/**
 * 文件记录模型类
 * 用于存储文件的基本信息和处理状态
 */
public class FileRecord {
    private int id;
    private String filePath;
    private String fileName;
    private long fileSize;
    private String md5Hash;
    private String fileType;
    private LocalDateTime processedTime;
    private boolean moved;
    private String targetPath;
    private int tableRow; // 用于存储在表格中的行号
    private int duplicateCount; // 重复文件数量
    private String duplicateInfo; // 重复文件详细信息（JSON格式）
    private boolean isShortest; // 是否是名称最短的重复文件

    /**
     * 构造函数
     */
    public FileRecord() {
        this.processedTime = LocalDateTime.now();
        this.moved = false;
    }

    /**
     * 完整构造函数
     */
    public FileRecord(String filePath, String fileName, long fileSize, 
                      String md5Hash, String fileType) {
        this();
        this.filePath = filePath;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.md5Hash = md5Hash;
        this.fileType = fileType;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public String getMd5Hash() {
        return md5Hash;
    }

    public void setMd5Hash(String md5Hash) {
        this.md5Hash = md5Hash;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public LocalDateTime getProcessedTime() {
        return processedTime;
    }

    public void setProcessedTime(LocalDateTime processedTime) {
        this.processedTime = processedTime;
    }

    public boolean isMoved() {
        return moved;
    }

    public void setMoved(boolean moved) {
        this.moved = moved;
    }

    public String getTargetPath() {
        return targetPath;
    }

    public void setTargetPath(String targetPath) {
        this.targetPath = targetPath;
    }

    public int getTableRow() {
        return tableRow;
    }

    public void setTableRow(int tableRow) {
        this.tableRow = tableRow;
    }

    public int getDuplicateCount() {
        return duplicateCount;
    }

    public void setDuplicateCount(int duplicateCount) {
        this.duplicateCount = duplicateCount;
    }

    public String getDuplicateInfo() {
        return duplicateInfo;
    }

    public void setDuplicateInfo(String duplicateInfo) {
        this.duplicateInfo = duplicateInfo;
    }

    public boolean isShortest() {
        return isShortest;
    }

    public void setShortest(boolean shortest) {
        isShortest = shortest;
    }

    @Override
    public String toString() {
        return "FileRecord{" +
                "id=" + id +
                ", filePath='" + filePath + '\'' +
                ", fileName='" + fileName + '\'' +
                ", fileSize=" + fileSize +
                ", md5Hash='" + md5Hash + '\'' +
                ", fileType='" + fileType + '\'' +
                ", processedTime=" + processedTime +
                ", moved=" + moved +
                ", targetPath='" + targetPath + '\'' +
                ", tableRow=" + tableRow +
                ", duplicateCount=" + duplicateCount +
                ", duplicateInfo='" + duplicateInfo + '\'' +
                ", isShortest=" + isShortest +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FileRecord that = (FileRecord) o;
        return filePath.equals(that.filePath) && fileName.equals(that.fileName);
    }

    @Override
    public int hashCode() {
        return filePath.hashCode() + fileName.hashCode();
    }
}