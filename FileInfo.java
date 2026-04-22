import java.nio.file.Path;

/**
 * 文件信息类
 */
public class FileInfo {
    private String name;
    private Path path;
    private String hash;
    private long size;
    private int groupId;

    public FileInfo(String name, Path path, long size) {
        this.name = name;
        this.path = path;
        this.size = size;
        this.hash = "";
        this.groupId = -1;
    }

    public String getName() { return name; }
    public Path getPath() { return path; }
    public String getHash() { return hash; }
    public void setHash(String hash) { this.hash = hash; }
    public long getSize() { return size; }
    public int getGroupId() { return groupId; }
    public void setGroupId(int groupId) { this.groupId = groupId; }

    /**
     * 获取文件扩展名
     */
    public String getExtension() {
        int dotIndex = name.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < name.length() - 1) {
            return name.substring(dotIndex + 1).toLowerCase();
        }
        return "no_extension";
    }
}
