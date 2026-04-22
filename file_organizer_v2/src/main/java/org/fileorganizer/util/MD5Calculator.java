package org.fileorganizer.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5计算工具类
 * 用于计算文件的MD5哈希值
 */
public class MD5Calculator {

    private static final int BUFFER_SIZE = 8192;
    private static final String MD5_ALGORITHM = "MD5";

    /**
     * 计算文件的MD5哈希值
     *
     * @param filePath 文件路径
     * @return MD5哈希值的十六进制字符串表示
     * @throws IOException 如果文件读取失败
     */
    public static String calculateMD5(Path filePath) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance(MD5_ALGORITHM);
            
            try (InputStream is = Files.newInputStream(filePath)) {
                byte[] buffer = new byte[BUFFER_SIZE];
                int bytesRead;
                
                while ((bytesRead = is.read(buffer)) != -1) {
                    md.update(buffer, 0, bytesRead);
                }
            }
            
            byte[] hashBytes = md.digest();
            return bytesToHex(hashBytes);
            
        } catch (NoSuchAlgorithmException e) {
            throw new IOException("MD5算法不可用", e);
        }
    }

    /**
     * 计算文件的MD5哈希值（重载方法）
     *
     * @param filePath 文件路径字符串
     * @return MD5哈希值的十六进制字符串表示
     * @throws IOException 如果文件读取失败
     */
    public static String calculateMD5(String filePath) throws IOException {
        return calculateMD5(Path.of(filePath));
    }

    /**
     * 将字节数组转换为十六进制字符串
     *
     * @param bytes 字节数组
     * @return 十六进制字符串
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        
        return hexString.toString();
    }

    /**
     * 验证MD5哈希值是否匹配
     *
     * @param filePath 文件路径
     * @param expectedMD5 期望的MD5值
     * @return 如果匹配返回true，否则返回false
     */
    public static boolean verifyMD5(Path filePath, String expectedMD5) throws IOException {
        String actualMD5 = calculateMD5(filePath);
        return actualMD5.equalsIgnoreCase(expectedMD5);
    }

    /**
     * 验证MD5哈希值是否匹配（重载方法）
     *
     * @param filePath 文件路径字符串
     * @param expectedMD5 期望的MD5值
     * @return 如果匹配返回true，否则返回false
     */
    public static boolean verifyMD5(String filePath, String expectedMD5) throws IOException {
        return verifyMD5(Path.of(filePath), expectedMD5);
    }
}