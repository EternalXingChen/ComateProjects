import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 文件整理及去重工具 - Java版本
 * 
 * 功能说明：
 * 1. 扫描源目录中的所有文件
 * 2. 计算文件哈希值找出重复文件
 * 3. 重复文件：名称最短的移动到目标目录，其他保留在源目录
 * 4. 唯一文件：移动到目标目录
 * 5. 按文件扩展名分类存储
 */
public class FileOrganizer {
    
    private static final int MAX_FILES = 5000;
    private static final int MAX_GROUPS = 1000;
    
    /**
     * 文件信息类
     */
    static class FileInfo {
        String name;
        Path path;
        String hash;
        long size;
        
        FileInfo(String name, Path path, long size) {
            this.name = name;
            this.path = path;
            this.size = size;
            this.hash = "";
        }
    }
    
    /**
     * 重复文件组
     */
    static class DupGroup {
        List<Integer> fileIndices = new ArrayList<>();
        String hash;
    }
    
    /**
     * 主函数入口
     */
    public static void main(String[] args) {
        System.out.println("===================================");
        System.out.println("  文件整理及去重工具 (Java版)");
        System.out.println("===================================\n");
        
        Path srcDir;
        Path dstDir;
        
        // 使用命令行参数或交互式输入
        if (args.length >= 2) {
            srcDir = Paths.get(args[0]);
            dstDir = Paths.get(args[1]);
            System.out.println("使用命令行参数");
        } else {
            srcDir = selectDirectory("选择源目录");
            if (srcDir == null) {
                System.out.println("未选择源目录");
                return;
            }
            
            dstDir = selectDirectory("选择目标目录");
            if (dstDir == null) {
                System.out.println("未选择目标目录");
                return;
            }
        }
        
        System.out.println("源: " + srcDir);
        System.out.println("目标: " + dstDir + "\n");
        
        // 确认开始
        if (args.length < 2) {
            if (!confirm("源: " + srcDir + "\n目标: " + dstDir + "\n\n确认开始?")) {
                System.out.println("已取消");
                return;
            }
        }
        
        System.out.println("\n--- 开始处理 ---");
        
        // 扫描文件
        List<FileInfo> files = scanDirectory(srcDir);
        int total = files.size();
        System.out.println("扫描到 " + total + " 个文件");
        
        if (total == 0) {
            System.out.println("未找到文件");
            return;
        }
        
        System.out.println("分析文件...");
        
        // 找出需要计算hash的文件（有重复大小的）
        List<Integer> needHash = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            if (files.get(i).size == 0) continue;
            for (int j = 0; j < total; j++) {
                if (i != j && files.get(i).size == files.get(j).size) {
                    needHash.add(i);
                    break;
                }
            }
        }
        
        int needHashCount = needHash.size();
        System.out.println("需要计算Hash: " + needHashCount + " 个");
        
        // 计算hash
        if (needHashCount > 0) {
            for (int i = 0; i < needHashCount; i++) {
                int idx = needHash.get(i);
                files.get(idx).hash = calculateHash(files.get(idx).path);
                
                if ((i + 1) % 10 == 0 || i == needHashCount - 1) {
                    int pct = 10 + (i + 1) * 40 / needHashCount;
                    System.out.println("  Hash: " + (i + 1) + "/" + needHashCount);
                }
            }
        }
        
        // 标记大小唯一的文件
        for (FileInfo file : files) {
            if (file.hash.isEmpty()) {
                file.hash = "UNIQUE";
            }
        }
        
        // 找出重复组
        System.out.println("分析重复文件...");
        boolean[] processed = new boolean[total];
        List<DupGroup> groups = new ArrayList<>();
        
        for (int i = 0; i < total; i++) {
            if (processed[i]) continue;
            if ("UNIQUE".equals(files.get(i).hash) || "error".equals(files.get(i).hash)) {
                processed[i] = true;
                continue;
            }
            
            if (groups.size() >= MAX_GROUPS) break;
            
            DupGroup group = new DupGroup();
            group.hash = files.get(i).hash;
            
            for (int j = i; j < total; j++) {
                if (!processed[j] && files.get(i).hash.equals(files.get(j).hash)) {
                    String ext1 = getExtension(files.get(i).name);
                    String ext2 = getExtension(files.get(j).name);
                    boolean sameExt = ext1.equals(ext2);
                    
                    if (sameExt) {
                        group.fileIndices.add(j);
                        processed[j] = true;
                    }
                }
            }
            
            if (group.fileIndices.size() > 1) {
                groups.add(group);
            } else {
                processed[i] = false;
            }
        }
        
        int groupCount = groups.size();
        System.out.println("找到 " + groupCount + " 组重复");
        
        // 处理重复组
        int copied = 0;
        int deleted = 0;
        
        System.out.println("处理重复文件...");
        
        for (int g = 0; g < groupCount; g++) {
            DupGroup group = groups.get(g);
            if (group.fileIndices.isEmpty()) continue;
            
            int shortestIdx = findShortestInGroup(files, group.fileIndices);
            FileInfo shortestFile = files.get(shortestIdx);
            
            System.out.println("组" + (g + 1) + " (" + group.fileIndices.size() + "个): 保留 [" + shortestFile.name + "]");
            
            // 创建目标目录
            String ext = getExtension(shortestFile.name);
            String extDirName = ext.isEmpty() ? "no_extension" : ext.substring(1);
            Path extDir = dstDir.resolve(extDirName);
            try {
                Files.createDirectories(extDir);
            } catch (IOException e) {
                System.err.println("创建目录失败: " + extDir);
                continue;
            }
            
            // 移动最短名称的文件
            if (moveFile(shortestFile.path, extDir, shortestFile.name)) {
                copied++;
                System.out.println("  [移动] " + shortestFile.name + " | hash: " + shortestFile.hash);
            }
            
            // 源目录中的其他重复文件保留不动（作为多余重复）
            for (int idx : group.fileIndices) {
                if (idx == shortestIdx) continue;
                FileInfo file = files.get(idx);
                System.out.println("  [保留] " + file.name + " (多余重复)");
            }
        }
        
        // 处理唯一文件 - 移动到目标目录
        System.out.println("处理唯一文件...");
        for (int i = 0; i < total; i++) {
            if (!processed[i]) {
                FileInfo file = files.get(i);
                String ext = getExtension(file.name);
                String extDirName = ext.isEmpty() ? "no_extension" : ext.substring(1);
                Path extDir = dstDir.resolve(extDirName);
                
                try {
                    Files.createDirectories(extDir);
                } catch (IOException e) {
                    System.err.println("创建目录失败: " + extDir);
                    continue;
                }
                
                // 移动唯一文件到目标目录
                if (moveFile(file.path, extDir, file.name)) {
                    copied++;
                    System.out.println("  [移动] " + file.name + " | Hash: " + file.hash);
                    deleted++;
                }
                processed[i] = true;
            }
        }
        
        System.out.println("\n===================================");
        System.out.println("处理完成!");
        System.out.println("已移动到目标: " + copied);
        System.out.println("已删除源文件: " + deleted);
        System.out.println("===================================");
        
        showMessage("处理完成!\n\n已移动: " + copied + "\n已删除: " + deleted, "info");
    }
    
    /**
     * 选择目录（使用zenity或控制台输入）
     */
    private static Path selectDirectory(String title) {
        try {
            // 尝试使用zenity
            ProcessBuilder pb = new ProcessBuilder(
                "zenity", "--file-selection", "--directory", "--title=" + title
            );
            pb.redirectErrorStream(true);
            Process process = pb.start();
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String result = reader.readLine();
            process.waitFor();
            
            if (result != null && !result.trim().isEmpty()) {
                return Paths.get(result.trim());
            }
        } catch (Exception e) {
            // zenity失败，使用控制台输入
        }
        
        // 控制台输入
        System.out.print(title + ": ");
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            String result = reader.readLine();
            if (result != null && !result.trim().isEmpty()) {
                return Paths.get(result.trim());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * 确认对话框
     */
    private static boolean confirm(String message) {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                "zenity", "--question", "--text=" + message
            );
            pb.redirectErrorStream(true);
            Process process = pb.start();
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            // 控制台确认
            System.out.print(message + " (y/n): ");
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
                String result = reader.readLine();
                return result != null && result.trim().toLowerCase().startsWith("y");
            } catch (IOException ex) {
                return false;
            }
        }
    }
    
    /**
     * 显示消息
     */
    private static void showMessage(String message, String type) {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                "zenity", "--" + type, "--text=" + message
            );
            pb.inheritIO();
            pb.start();
        } catch (Exception e) {
            System.out.println(message);
        }
    }
    
    /**
     * 扫描目录中的文件
     */
    private static List<FileInfo> scanDirectory(Path dir) {
        List<FileInfo> files = new ArrayList<>();
        
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            for (Path path : stream) {
                if (Files.isRegularFile(path) && Files.size(path) > 0) {
                    String name = path.getFileName().toString();
                    if (!name.startsWith(".")) {
                        files.add(new FileInfo(name, path, Files.size(path)));
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("扫描目录失败: " + e.getMessage());
        }
        
        return files;
    }
    
    /**
     * 计算文件SHA256哈希
     */
    private static String calculateHash(Path path) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] fileBytes = Files.readAllBytes(path);
            byte[] hashBytes = digest.digest(fileBytes);
            
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return "error";
        }
    }
    
    /**
     * 获取文件扩展名
     */
    private static String getExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot > 0) {
            return filename.substring(lastDot);
        }
        return "";
    }
    
    /**
     * 在组中找到名称最短的文件索引
     */
    private static int findShortestInGroup(List<FileInfo> files, List<Integer> indices) {
        int shortestIdx = indices.get(0);
        int minLen = files.get(shortestIdx).name.length();
        
        for (int i = 1; i < indices.size(); i++) {
            int idx = indices.get(i);
            int len = files.get(idx).name.length();
            if (len < minLen) {
                minLen = len;
                shortestIdx = idx;
            }
        }
        
        return shortestIdx;
    }
    
    /**
     * 移动文件到目标目录
     */
    private static boolean moveFile(Path src, Path dstDir, String name) {
        try {
            Path dst = dstDir.resolve(name);
            
            // 处理重名
            int n = 1;
            while (Files.exists(dst)) {
                String base = name;
                String ext = "";
                int lastDot = name.lastIndexOf('.');
                if (lastDot > 0) {
                    base = name.substring(0, lastDot);
                    ext = name.substring(lastDot);
                }
                dst = dstDir.resolve(base + "-" + n + ext);
                n++;
                if (n > 100) return false;
            }
            
            Files.move(src, dst, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            System.err.println("移动文件失败: " + src + " -> " + e.getMessage());
            return false;
        }
    }
}
