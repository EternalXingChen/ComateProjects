/*
 * 文件整理及去重工具
 * - 重复文件: 保留名称最短的，复制到目标目录
 * - 源目录: 删除已复制的重复文件
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <dirent.h>
#include <sys/stat.h>
#include <unistd.h>
#include <sys/types.h>

#define MAX_PATH 2048
#define MAX_NAME 256
#define MAX_FILES 5000
#define MAX_GROUPS 1000

typedef struct {
    char name[MAX_NAME];
    char path[MAX_PATH];
    char hash[65];
    off_t size;
    int group_id;
} FileInfo;

typedef struct {
    int file_indices[MAX_FILES];
    int count;
    char hash[65];
} DupGroup;

/* 目录选择 - Zenity优先，失败则用终端 */
static int get_directory(const char *title, char *result, int size) {
    char cmd[MAX_PATH + 100];
    snprintf(cmd, sizeof(cmd), "zenity --file-selection --directory --title=\"%s\" 2>/dev/null", title);
    
    FILE *fp = popen(cmd, "r");
    if (fp) {
        if (fgets(result, size, fp)) {
            result[strcspn(result, "\n")] = '\0';
        }
        pclose(fp);
        if (result[0]) return 1;
    }
    
    printf("%s: ", title);
    if (fgets(result, size, stdin)) {
        result[strcspn(result, "\n")] = '\0';
        if (result[0]) return 2;
    }
    return 0;
}

static void get_hash(const char *path, char *hash) {
    char cmd[MAX_PATH + 100];
    snprintf(cmd, sizeof(cmd), "sha256sum \"%s\" 2>/dev/null | cut -d' ' -f1", path);
    
    FILE *fp = popen(cmd, "r");
    if (!fp) {
        strcpy(hash, "error");
        return;
    }
    
    if (fgets(hash, 65, fp)) {
        hash[strcspn(hash, "\n")] = '\0';
    } else {
        strcpy(hash, "error");
    }
    pclose(fp);
}

static int scan_dir(const char *dir, FileInfo *files, int max) {
    int count = 0;
    DIR *d = opendir(dir);
    if (!d) return 0;
    
    struct dirent *e;
    char path[MAX_PATH];
    
    while ((e = readdir(d)) && count < max) {
        if (e->d_name[0] == '.') continue;
        
        snprintf(path, sizeof(path), "%s/%s", dir, e->d_name);
        
        struct stat st;
        if (stat(path, &st) == 0 && S_ISREG(st.st_mode) && st.st_size > 0) {
            strncpy(files[count].name, e->d_name, MAX_NAME - 1);
            strncpy(files[count].path, path, MAX_PATH - 1);
            files[count].size = st.st_size;
            files[count].hash[0] = '\0';
            files[count].group_id = -1;
            count++;
        }
    }
    closedir(d);
    return count;
}

static int copy_file(const char *src, const char *dst_dir, const char *name) {
    char dst[MAX_PATH];
    snprintf(dst, sizeof(dst), "%s/%s", dst_dir, name);
    
    if (access(dst, F_OK) == 0) {
        char base[MAX_NAME], ext[64] = "";
        const char *dot = strrchr(name, '.');
        if (dot) {
            size_t len = dot - name;
            if (len > MAX_NAME - 1) len = MAX_NAME - 1;
            strncpy(base, name, len);
            base[len] = '\0';
            strncpy(ext, dot, 63);
        } else {
            strncpy(base, name, MAX_NAME - 1);
        }
        
        int n = 1;
        while (access(dst, F_OK) == 0) {
            if (ext[0]) {
                snprintf(dst, sizeof(dst), "%s/%s-%d%s", dst_dir, base, n, ext);
            } else {
                snprintf(dst, sizeof(dst), "%s/%s-%d", dst_dir, base, n);
            }
            n++;
            if (n > 100) break;
        }
    }
    
    char cmd[MAX_PATH * 2];
    snprintf(cmd, sizeof(cmd), "cp \"%s\" \"%s\"", src, dst);
    return system(cmd) == 0;
}

static int delete_file(const char *path) {
    char cmd[MAX_PATH + 50];
    snprintf(cmd, sizeof(cmd), "rm \"%s\"", path);
    return system(cmd) == 0;
}

static const char* get_ext_dir(const char *ext) {
    if (ext && ext[0]) return ext + 1;
    return "no_extension";
}

static int find_shortest_in_group(FileInfo *files, int *indices, int count) {
    int shortest_idx = indices[0];
    int min_len = strlen(files[shortest_idx].name);
    
    for (int i = 1; i < count; i++) {
        int idx = indices[i];
        int len = strlen(files[idx].name);
        if (len < min_len) {
            min_len = len;
            shortest_idx = idx;
        }
    }
    return shortest_idx;
}

/* 显示消息 */
static void show_msg(const char *msg, const char *type) {
    char cmd[8192];
    snprintf(cmd, sizeof(cmd), "zenity --%s --text=\"%s\" 2>/dev/null &", type, msg);
    system(cmd);
}

static void show_progress(int pct, const char *text) {
    char cmd[512];
    snprintf(cmd, sizeof(cmd), "zenity --progress --title=\"整理\" --text=\"%s\" --percentage=%d 2>/dev/null &", text, pct);
    system(cmd);
}

/**
 * 主函数 - 文件整理及去重工具入口
 *
 * 功能说明：
 * 1. 通过命令行参数或图形对话框选择源目录和目标目录
 * 2. 扫描源目录中的所有文件
 * 3. 计算文件哈希值找出重复文件
 * 4. 将唯一文件和重复组中名称最短的文件复制到目标目录
 * 5. 删除源目录中的重复文件
 *
 * @param argc 命令行参数个数
 * @param argv 命令行参数数组，argv[1]为源目录，argv[2]为目标目录
 * @return 0表示成功，1表示失败
 */
int main(int argc, char *argv[]) {
    char src[MAX_PATH];
    char dst[MAX_PATH];
    char input[10];
    
    printf("===================================\n");
    printf("  文件整理及去重工具\n");
    printf("===================================\n\n");
    
    /* 使用命令行参数或对话框选择 */
    if (argc >= 3) {
        strncpy(src, argv[1], MAX_PATH - 1);
        strncpy(dst, argv[2], MAX_PATH - 1);
        printf("使用命令行参数\n");
    } else {
        /* 选择源目录 */
        if (!get_directory("选择源目录", src, sizeof(src))) {
            printf("未选择源目录\n");
            return 1;
        }
        
        /* 选择目标目录 */
        if (!get_directory("选择目标目录", dst, sizeof(dst))) {
            printf("未选择目标目录\n");
            return 1;
        }
    }
    
    printf("源: %s\n", src);
    printf("目标: %s\n\n", dst);
    
    /* 确认 */
    if (argc < 3) {
        char confirm[2048];
        snprintf(confirm, sizeof(confirm), "源: %s\n目标: %s\n\n确认开始?", src, dst);
        
        char cmd[2100];
        snprintf(cmd, sizeof(cmd), "zenity --question --text=\"%s\" 2>/dev/null", confirm);
        if (system(cmd) != 0) {
            printf("已取消\n");
            return 0;
        }
    }
    
    printf("\n--- 开始处理 ---\n");
    
    FileInfo *files = malloc(sizeof(FileInfo) * MAX_FILES);
    if (!files) return 1;
    
    int total = scan_dir(src, files, MAX_FILES);
    printf("扫描到 %d 个文件\n", total);
    
    if (total == 0) {
        printf("未找到文件\n");
        free(files);
        return 0;
    }
    
    printf("分析文件...\n");
    
    /* 找出需要计算hash的文件(有重复大小的) */
    int *need_hash = malloc(sizeof(int) * total);
    int need_hash_count = 0;
    
    for (int i = 0; i < total; i++) {
        if (files[i].size == 0) continue;
        for (int j = 0; j < total; j++) {
            if (i != j && files[i].size == files[j].size) {
                need_hash[need_hash_count++] = i;
                break;
            }
        }
    }
    
    printf("需要计算Hash: %d 个\n", need_hash_count);
    
    if (need_hash_count > 0) {
        /* 计算hash */
        for (int i = 0; i < need_hash_count; i++) {
            int idx = need_hash[i];
            get_hash(files[idx].path, files[idx].hash);
            
            if ((i + 1) % 10 == 0 || i == need_hash_count - 1) {
                int pct = 10 + (i + 1) * 40 / need_hash_count;
                char txt[100];
                snprintf(txt, sizeof(txt), "计算Hash %d/%d", i + 1, need_hash_count);
                show_progress(pct, txt);
                printf("  Hash: %d/%d\n", i + 1, need_hash_count);
            }
        }
    }
    
    /* 标记大小唯一的文件 */
    for (int i = 0; i < total; i++) {
        if (files[i].hash[0] == '\0') {
            strcpy(files[i].hash, "UNIQUE");
        }
    }
    
    /* 找出重复组 */
    printf("分析重复文件...\n");
    
    int *processed = calloc(total, sizeof(int));
    DupGroup *groups = malloc(sizeof(DupGroup) * MAX_GROUPS);
    int group_count = 0;
    
    for (int i = 0; i < total; i++) {
        if (processed[i]) continue;
        if (strcmp(files[i].hash, "UNIQUE") == 0 || strcmp(files[i].hash, "error") == 0) {
            processed[i] = 1;
            continue;
        }
        
        if (group_count >= MAX_GROUPS) break;
        
        groups[group_count].count = 0;
        strcpy(groups[group_count].hash, files[i].hash);
        
        for (int j = i; j < total; j++) {
            if (!processed[j] && strcmp(files[i].hash, files[j].hash) == 0) {
                const char *ext1 = strrchr(files[i].name, '.');
                const char *ext2 = strrchr(files[j].name, '.');
                int same_ext = (ext1 && ext2 && strcmp(ext1, ext2) == 0) || (!ext1 && !ext2);
                
                if (same_ext) {
                    groups[group_count].file_indices[groups[group_count].count++] = j;
                    processed[j] = 1;
                }
            }
        }
        
        if (groups[group_count].count > 1) {
            group_count++;
        } else {
            processed[i] = 0;
        }
    }
    
    printf("找到 %d 组重复\n", group_count);
    
    /* 处理重复组 */
    int copied = 0;
    int deleted = 0;
    
    show_progress(50, "处理重复文件...");
    
    for (int g = 0; g < group_count; g++) {
        if (groups[g].count == 0) continue;
        
        int shortest_idx = find_shortest_in_group(files, groups[g].file_indices, groups[g].count);
        
        printf("组%d (%d个): 保留 [%s]\n", g+1, groups[g].count, files[shortest_idx].name);
        
        /* 创建目标目录 */
        const char *ext = strrchr(files[shortest_idx].name, '.');
        char ext_dir[MAX_PATH];
        snprintf(ext_dir, sizeof(ext_dir), "%s/%s", dst, get_ext_dir(ext));
        mkdir(ext_dir, 0755);
        
        /* 复制最短名称的文件 */
        if (copy_file(files[shortest_idx].path, ext_dir, files[shortest_idx].name)) {
            copied++;
            printf("  [复制] %s | hash: %s\n", files[shortest_idx].name, files[shortest_idx].hash);
        }
        
        /* 删除源目录中的其他重复文件 */
        for (int k = 0; k < groups[g].count; k++) {
            int idx = groups[g].file_indices[k];
            if (idx == shortest_idx) continue;
            
            printf("  [删除] %s\n", files[idx].name);
            if (delete_file(files[idx].path)) {
                deleted++;
            }
        }
        
        if ((g + 1) % 5 == 0) {
            int pct = 50 + (g + 1) * 40 / group_count;
            char txt[100];
            snprintf(txt, sizeof(txt), "处理 %d/%d 组", g + 1, group_count);
            show_progress(pct, txt);
        }
    }
    
    /* 处理唯一文件 - 移动到目标目录 */
    printf("处理唯一文件...\n");
    for (int i = 0; i < total; i++) {
        if (!processed[i]) {
            const char *ext = strrchr(files[i].name, '.');
            char ext_dir[MAX_PATH];
            snprintf(ext_dir, sizeof(ext_dir), "%s/%s", dst, get_ext_dir(ext));
            mkdir(ext_dir, 0755);
            
            /* 移动唯一文件到目标目录 */
            if (copy_file(files[i].path, ext_dir, files[i].name)) {
                copied++;
                printf("  [移动] %s | Hash: %s\n", files[i].name, files[i].hash);
                /* 删除源文件 */
                if (delete_file(files[i].path)) {
                    deleted++;
                }
            }
            processed[i] = 1;
        }
    }
    
    printf("\n===================================\n");
    printf("处理完成!\n");
    printf("已复制到目标: %d\n", copied);
    printf("已删除重复: %d\n", deleted);
    printf("===================================\n");
    
    show_progress(100, "完成");
    
    char result[512];
    snprintf(result, sizeof(result), "处理完成!\n\n已复制: %d\n已删除: %d", copied, deleted);
    show_msg(result, "info");
    
    free(files);
    free(need_hash);
    free(processed);
    free(groups);
    
    return 0;
}