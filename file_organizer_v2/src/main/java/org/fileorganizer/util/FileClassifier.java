package org.fileorganizer.util;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 文件类型分类工具类
 * 用于根据文件扩展名分类文件类型
 */
public class FileClassifier {

    private static final Map<String, String> EXTENSION_MAP = new HashMap<>();

    static {
        // 图片类型
        EXTENSION_MAP.put("jpg", "图片");
        EXTENSION_MAP.put("jpeg", "图片");
        EXTENSION_MAP.put("png", "图片");
        EXTENSION_MAP.put("gif", "图片");
        EXTENSION_MAP.put("bmp", "图片");
        EXTENSION_MAP.put("tiff", "图片");
        EXTENSION_MAP.put("webp", "图片");
        EXTENSION_MAP.put("svg", "图片");
        EXTENSION_MAP.put("ico", "图片");

        // 视频类型
        EXTENSION_MAP.put("mp4", "视频");
        EXTENSION_MAP.put("mov", "视频");
        EXTENSION_MAP.put("avi", "视频");
        EXTENSION_MAP.put("mkv", "视频");
        EXTENSION_MAP.put("flv", "视频");
        EXTENSION_MAP.put("wmv", "视频");
        EXTENSION_MAP.put("webm", "视频");
        EXTENSION_MAP.put("m4v", "视频");

        // 音频类型
        EXTENSION_MAP.put("mp3", "音频");
        EXTENSION_MAP.put("wav", "音频");
        EXTENSION_MAP.put("flac", "音频");
        EXTENSION_MAP.put("aac", "音频");
        EXTENSION_MAP.put("ogg", "音频");
        EXTENSION_MAP.put("wma", "音频");
        EXTENSION_MAP.put("m4a", "音频");

        // 文档类型
        EXTENSION_MAP.put("pdf", "文档");
        EXTENSION_MAP.put("doc", "文档");
        EXTENSION_MAP.put("docx", "文档");
        EXTENSION_MAP.put("xls", "文档");
        EXTENSION_MAP.put("xlsx", "文档");
        EXTENSION_MAP.put("ppt", "文档");
        EXTENSION_MAP.put("pptx", "文档");
        EXTENSION_MAP.put("txt", "文档");
        EXTENSION_MAP.put("rtf", "文档");
        EXTENSION_MAP.put("odt", "文档");
        EXTENSION_MAP.put("ods", "文档");
        EXTENSION_MAP.put("odp", "文档");

        // 压缩文件类型
        EXTENSION_MAP.put("zip", "压缩");
        EXTENSION_MAP.put("rar", "压缩");
        EXTENSION_MAP.put("7z", "压缩");
        EXTENSION_MAP.put("tar", "压缩");
        EXTENSION_MAP.put("gz", "压缩");
        EXTENSION_MAP.put("bz2", "压缩");

        // 其他类型
        EXTENSION_MAP.put("exe", "程序");
        EXTENSION_MAP.put("msi", "程序");
        EXTENSION_MAP.put("apk", "程序");
        EXTENSION_MAP.put("dmg", "程序");
        EXTENSION_MAP.put("jar", "程序");

        EXTENSION_MAP.put("html", "网页");
        EXTENSION_MAP.put("htm", "网页");
        EXTENSION_MAP.put("css", "代码");
        EXTENSION_MAP.put("js", "代码");
        EXTENSION_MAP.put("java", "代码");
        EXTENSION_MAP.put("py", "代码");
        EXTENSION_MAP.put("c", "代码");
        EXTENSION_MAP.put("cpp", "代码");
        EXTENSION_MAP.put("h", "代码");
        EXTENSION_MAP.put("php", "代码");
    }

    /**
     * 根据文件扩展名获取文件类型
     *
     * @param fileName 文件名
     * @return 文件类型（如"图片"、"视频"、"文档"等）
     */
    public static String classify(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "未知";
        }

        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex == -1 || lastDotIndex == fileName.length() - 1) {
            return "未知";
        }

        String extension = fileName.substring(lastDotIndex + 1).toLowerCase(Locale.ROOT);
        return EXTENSION_MAP.getOrDefault(extension, "其他");
    }

    /**
     * 判断文件是否为图片类型
     */
    public static boolean isImage(String fileName) {
        return "图片".equals(classify(fileName));
    }

    /**
     * 判断文件是否为视频类型
     */
    public static boolean isVideo(String fileName) {
        return "视频".equals(classify(fileName));
    }

    /**
     * 判断文件是否为文档类型
     */
    public static boolean isDocument(String fileName) {
        return "文档".equals(classify(fileName));
    }

    /**
     * 判断文件是否为音频类型
     */
    public static boolean isAudio(String fileName) {
        return "音频".equals(classify(fileName));
    }

    /**
     * 获取所有支持的文件类型
     */
    public static java.util.Set<String> getAllTypes() {
        return new java.util.HashSet<>(EXTENSION_MAP.values());
    }

    /**
     * 获取特定类型下的所有扩展名
     */
    public static java.util.List<String> getExtensionsByType(String type) {
        return EXTENSION_MAP.entrySet().stream()
                .filter(entry -> entry.getValue().equals(type))
                .map(Map.Entry::getKey)
                .sorted()
                .collect(java.util.stream.Collectors.toList());
    }
}