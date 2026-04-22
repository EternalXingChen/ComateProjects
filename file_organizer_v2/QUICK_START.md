# 快速使用指南

## 🚀 快速开始

### 1. 编译项目
```bash
cd file_organizer_v2
./build.sh
```

### 2. 运行程序
```bash
./run.sh /path/to/source/directory
```

## 📋 常用命令

### 扫描目录
```bash
# 扫描指定目录（不递归）
java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.Main /path/to/directory

# 扫描目录（递归子目录）
# 需要修改代码中的 recursive 参数为 true
```

### 查看数据库记录
```bash
java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.DatabaseViewer
```

### 重新编译
```bash
./build.sh
```

## 📊 功能演示

### 示例1：扫描测试目录
```bash
./run.sh test_src
```

### 示例2：扫描图片目录
```bash
./run.sh /media/chen/Data/Image
```

### 示例3：查看处理结果
```bash
java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.DatabaseViewer
```

## 🎯 核心功能

### 1. 文件扫描
- ✅ 扫描指定目录下的所有文件
- ✅ 支持递归扫描子目录（可配置）
- ✅ 自动跳过隐藏文件和空文件

### 2. MD5 计算
- ✅ 计算每个文件的 MD5 哈希值
- ✅ 识别重复文件（相同 MD5）
- ✅ 快速验证文件完整性

### 3. 文件分类
- ✅ 按文件扩展名自动分类
- ✅ 支持 8 种类型：图片、视频、音频、文档、压缩、程序、网页、代码
- ✅ 50+ 文件扩展名支持

### 4. 数据库存储
- ✅ 保存所有文件记录到 SQLite 数据库
- ✅ 记录文件路径、大小、MD5、类型、处理时间等信息
- ✅ 支持条件查询和统计

## 💡 使用技巧

### 批量处理
```bash
# 处理多个目录
./run.sh /path/to/dir1
./run.sh /path/to/dir2
./run.sh /path/to/dir3
```

### 查看统计信息
```bash
# 运行数据库查看器查看详细统计
java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.DatabaseViewer
```

### 清空数据库重新开始
```bash
# 删除数据库文件
rm file_organizer.db

# 重新运行程序会自动创建新数据库
./run.sh /path/to/directory
```

## 🔍 故障排除

### 问题：编译失败
```bash
# 检查 Java 版本
java -version

# 确保是 Java 11 或更高版本
# 如果版本过低，请升级 Java
```

### 问题：运行时找不到类
```bash
# 确保先编译
./build.sh

# 检查 classpath
java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.Main
```

### 问题：SQLite 驱动未找到
```bash
# 运行脚本会自动下载
./run.sh /path/to/directory

# 或手动下载
cd lib
curl -L -o sqlite-jdbc.jar https://github.com/xerial/sqlite-jdbc/releases/download/3.42.0.0/sqlite-jdbc-3.42.0.0.jar
```

### 问题：权限错误
```bash
# 确保对源目录有读取权限
ls -la /path/to/directory

# 如果权限不足，修改权限
chmod -R +r /path/to/directory
```

## 📈 性能优化建议

### 处理大文件集
```bash
# 对于包含大量文件的目录，建议分批处理
# 每次处理一个子目录

./run.sh /path/to/dir/subdir1
./run.sh /path/to/dir/subdir2
```

### 监控处理进度
```bash
# 查看数据库记录了解处理进度
java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.DatabaseViewer
```

## 📝 输出示例

```
===================================
  文件整理工具 v2 - 运行脚本
===================================

扫描目录: /media/chen/Data/Image

===================================
  文件整理及去重工具 v2 (数据库版)
===================================

步骤1: 初始化数据库...
✓ 数据库已存在

步骤2: 测试数据库功能...
✓ 保存测试记录: 1 条
✓ 查询记录: test.jpg
✓ MD5查询: 找到 1 条记录
✓ 条件查询: 找到 1 条记录

步骤3: 数据库统计信息...
✓ Statistics{totalFiles=1234, movedFiles=567, duplicateFiles=123, filesByType={图片=1000, 视频=200, 文档=34}}

步骤4: 测试文件分类功能...
  photo.jpg -> 图片
  movie.mp4 -> 视频
  document.pdf -> 文档

步骤5: 测试MD5计算功能...
  测试文件MD5: 65a8e27d8879283831b664bd8b7f0ad4
  MD5验证: 成功

步骤6: 扫描指定目录...
  扫描到 1234 个文件
  [1] image1.jpg (1024 bytes)
      -> 新文件，类型: 图片
  [2] image2.jpg (1024 bytes)
      -> 重复文件（1 个相同文件）
  ...

===================================
  运行完成!
===================================
```

## 🎓 学习资源

- **项目文档**: README.md
- **完成总结**: COMPLETION_SUMMARY.md
- **API 文档**: 参见源代码注释

## 📞 获取帮助

如果遇到问题：
1. 检查 Java 版本（需要 Java 11+）
2. 查看编译输出中的错误信息
3. 检查文件权限
4. 查阅 README.md 故障排除部分

---

**提示**: 首次使用建议先用小数据集测试，确认功能正常后再处理大量文件。