# 文件整理及去重工具 v2

## 项目概述

这是文件整理及去重工具的第二版，基于SQLite数据库实现，提供更强大的文件管理功能。

## 新版本特性

### 核心功能
- ✅ **基于SQLite数据库的持久化存储**
- ✅ **MD5哈希去重算法**
- ✅ **递归目录扫描**
- ✅ **智能文件分类**（图片、视频、文档、音频等）
- ✅ **完整的CRUD操作**
- ✅ **条件查询和统计功能**

### 技术架构
- **数据库**: SQLite
- **哈希算法**: MD5
- **Java版本**: JDK 17+
- **文件分类**: 按扩展名自动分类

## 项目结构

```
file_organizer_v2/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── org/
│   │   │       └── fileorganizer/
│   │   │           ├── Main.java                          # 主程序入口（命令行版）
│   │   │           ├── DatabaseViewer.java                # 数据库查看工具
│   │   │           ├── gui/
│   │   │           │   └── FileOrganizerSwingGUI.java    # Swing GUI主界面
│   │   │           ├── db/
│   │   │           │   ├── DatabaseManager.java          # 数据库管理器
│   │   │           │   ├── DatabaseInitializer.java      # 数据库初始化
│   │   │           │   └── FileRecord.java               # 文件记录模型（已移至model）
│   │   │           ├── model/
│   │   │           │   └── FileRecord.java               # 文件记录模型
│   │   │           ├── service/
│   │   │           │   ├── FileScanner.java              # 文件扫描服务
│   │   │           │   └── FileClassifier.java            # 文件分类器
│   │   │           └── util/
│   │   │               ├── MD5Calculator.java             # MD5计算工具
│   │   │               └── FileClassifier.java            # 文件分类工具
│   │   └── resources/
│   │       └── database/
│   │           └── schema.sql                            # 数据库表结构
│   └── test/
│       └── java/
│           └── org/
│               └── fileorganizer/
│                   └── db/
│                       └── DatabaseManagerTest.java      # 数据库测试
├── build/                                                # 编译输出
├── lib/                                                  # 依赖库
│   └── sqlite-jdbc.jar
├── build.sh                                              # 编译脚本
├── run.sh                                                # 命令行运行脚本
├── run_gui.sh                                            # GUI运行脚本
├── README.md                                             # 项目文档
├── GUIDE.md                                              # GUI使用指南
├── TESTING.md                                            # 测试文档
└── COMPLETION_SUMMARY.md                                 # 完成总结
```

## 快速开始

### GUI 版本（推荐，所有操作基于图形界面）

```bash
cd file_organizer_v2
./run_gui.sh
```

### 命令行版本

```bash
cd file_organizer_v2
./build.sh
./run.sh <源目录>
```

### 快速启动脚本

```bash
cd file_organizer_v2
./start.sh              # 启动GUI（默认）
./start.sh --gui       # 启动GUI版本
./start.sh --cli       # 启动命令行版本
./start.sh --db        # 启动数据库查看器
./start.sh --test      # 运行GUI环境测试
./start.sh --verify    # 验证文件列表问题修复
./start.sh --duplicates # 验证重复文件处理
```

## 🖥️ GUI 界面功能

### 主要特性
- ✅ **全图形界面操作** - 无需命令行，所有操作在GUI中完成
- ✅ **目录选择器** - 友好的目录选择对话框
- ✅ **实时进度显示** - 可视化进度条和状态信息
- ✅ **文件记录表格** - 清晰的文件列表，支持排序和筛选
- ✅ **条件查询** - 按文件名、类型、状态查询记录
- ✅ **统计信息** - 一键查看整体处理情况
- ✅ **操作日志** - 实时显示操作历史和错误信息

### 界面布局
```
┌─────────────────────────────────────────────────────────┐
│  文件整理及去重工具 v2.0 (Swing GUI)                   │
├─────────────────────────────────────────────────────────┤
│  【源目录】: [路径输入框] [浏览]                        │
│  【目标目录】: [路径输入框] [浏览]                        │
│  ☑ 递归扫描子目录                                      │
│  [扫描] [查询] [移动] [统计] [清空]                     │
├─────────────────────────────────────────────────────────┤
│  进度: ████████████░░░░░░░░░░░░░ 50% (5/10)          │
│  状态: 正在处理文件 5/10: image.jpg                   │
├─────────────────────────────────────────────────────────┤
│  文件记录表格（ID、文件名、路径、大小、类型、已移动）       │
│  查询条件：[文件名] [类型] [状态] [查询按钮]            │
├─────────────────────────────────────────────────────────┤
│  操作日志                                              │
├─────────────────────────────────────────────────────────┤
│  状态栏: 就绪                                          │
└─────────────────────────────────────────────────────────┘
```

详细使用说明请参考：[GUIDE.md](GUIDE.md)

### GUI 版本运行示例

```bash
# 启动图形界面（推荐）
./run_gui.sh

# 或直接运行
java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.gui.FileOrganizerSwingGUI
```

### 命令行版本运行示例（备选）

```bash
# 编译并运行命令行版本
./build.sh
./run.sh /path/to/source/directory

# 或直接运行
java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.Main /path/to/source/directory

# 查看数据库记录
java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.DatabaseViewer
```

## 数据库结构

### file_records 表

| 字段 | 类型 | 说明 |
|-----|------|------|
| id | INTEGER | 主键，自增 |
| file_path | TEXT | 文件路径 |
| file_name | TEXT | 文件名 |
| file_size | INTEGER | 文件大小（字节） |
| md5_hash | TEXT | MD5哈希值 |
| file_type | TEXT | 文件类型 |
| processed_time | DATETIME | 处理时间 |
| moved | BOOLEAN | 是否已移动 |
| target_path | TEXT | 目标路径 |

### 索引
- `idx_md5_hash`: 加速MD5查询
- `idx_file_type`: 加速文件类型查询
- `idx_processed_time`: 加速时间查询
- `idx_moved`: 加速移动状态查询

## 文件分类规则

| 类别 | 扩展名 |
|-----|-------|
| 图片 | jpg, jpeg, png, gif, bmp, tiff, webp, svg, ico |
| 视频 | mp4, mov, avi, mkv, flv, wmv, webm, m4v |
| 音频 | mp3, wav, flac, aac, ogg, wma, m4a |
| 文档 | pdf, doc, docx, xls, xlsx, ppt, pptx, txt, rtf |
| 压缩 | zip, rar, 7z, tar, gz, bz2 |
| 程序 | exe, msi, apk, dmg, jar |
| 网页 | html, htm |
| 代码 | css, js, java, py, c, cpp, h, php |

## API 使用示例

### 初始化数据库

```java
DatabaseManager dbManager = new DatabaseManager("file_organizer.db");
dbManager.connect();

DatabaseInitializer initializer = new DatabaseInitializer(dbManager);
initializer.initialize();
```

### 扫描文件

```java
FileScanner scanner = new FileScanner();
List<FileRecord> files = scanner.scanDirectory("/path/to/dir", true); // true表示递归
```

### 计算MD5

```java
String md5 = MD5Calculator.calculateMD5("/path/to/file");
```

### 文件分类

```java
String type = FileClassifier.classify("photo.jpg"); // 返回 "图片"
```

### 保存记录

```java
FileRecord record = new FileRecord(
    "/path/to/dir",
    "photo.jpg",
    1024,
    "d41d8cd98f00b204e9800998ecf8427e",
    "图片"
);
record.setMoved(true);
dbManager.saveFileRecord(record);
```

### 查询记录

```java
// 根据MD5查询
List<FileRecord> records = dbManager.findByMd5("d41d8cd98f00b204e9800998ecf8427e");

// 条件查询
List<FileRecord> results = dbManager.searchRecords("photo", "图片", true);
```

### 获取统计信息

```java
DatabaseManager.Statistics stats = dbManager.getStatistics();
System.out.println("总文件数: " + stats.totalFiles);
System.out.println("已移动: " + stats.movedFiles);
System.out.println("重复文件: " + stats.duplicateFiles);
```

## 测试

### 运行单元测试

```bash
javac -cp build:junit-platform-console-standalone.jar \n      src/test/java/org/fileorganizer/db/DatabaseManagerTest.java \n      -d build/test

java -jar junit-platform-console-standalone.jar \n     --class-path build \n     --scan-class-path
```

### 测试数据库功能

```bash
java -cp build org.fileorganizer.db.DatabaseManagerTest
```

## 后续开发计划

### 已完成功能 ✅
- [x] **GUI 界面开发**
  - [x] Swing 图形界面 ✅
  - [x] 目录选择对话框 ✅
  - [x] 文件处理进度显示 ✅
  - [x] 记录查询和显示 ✅
  - [x] 统计信息展示 ✅

- [x] **完整文件处理流程**
  - [x] 选择源目录 ✅
  - [x] 选择目标目录 ✅
  - [x] 递归扫描文件 ✅
  - [x] MD5去重判断 ✅
  - [x] 文件移动和分类 ✅
  - [x] 记录保存到数据库 ✅

- [x] **基础查询功能**
  - [x] 按文件名模糊查询 ✅
  - [x] 按文件类型查询 ✅
  - [x] 按移动状态查询 ✅

### 增强功能 🔄
- [ ] **高级查询功能**
  - [ ] 按时间范围查询
  - [ ] 按文件大小查询
  - [ ] 组合条件查询

- [ ] **批量操作**
  - [x] 批量移动文件 ✅
  - [ ] 批量删除记录
  - [ ] 导出查询结果（CSV/Excel）

- [ ] **性能优化**
  - [ ] 多线程处理
  - [ ] 虚拟滚动（大量数据）
  - [ ] 数据库连接池

- [ ] **用户体验增强**
  - [ ] 文件预览（图片缩略图）
  - [ ] 拖拽文件支持
  - [ ] 右键菜单
  - [ ] 快捷键支持
  - [ ] 主题切换

## 开发环境

- **Java**: JDK 11或更高版本
- **数据库**: SQLite（内嵌，无需额外安装）
- **构建工具**: 手动编译或使用Maven/Gradle
- **IDE**: IntelliJ IDEA / Eclipse / VS Code

## 依赖项

项目主要使用Java标准库，无需外部依赖：
- `java.sql.*` - JDBC数据库操作
- `java.nio.file.*` - 文件系统操作
- `java.security.*` - MD5哈希计算

## 注意事项

1. **文件权限**: 确保程序对源目录和目标目录有读写权限
2. **数据库文件**: 默认在程序运行目录创建 `file_organizer.db`
3. **大文件处理**: 对于大文件，MD5计算可能需要较长时间
4. **磁盘空间**: 确保目标目录有足够的空间存储文件

## 常见问题

### Q: 只扫描到部分文件？
A: 检查文件权限，确保程序有权限读取所有文件。

### Q: MD5计算很慢？
A: 这是正常现象，大文件需要较长时间计算哈希值。

### Q: 数据库文件在哪里？
A: 默认在程序运行目录下创建 `file_organizer.db` 文件。

### Q: 如何重新开始？
A: 删除数据库文件 `file_organizer.db`，程序会自动创建新的数据库。

## 版本历史

### v2.0 (当前版本)
- ✅ 实现SQLite数据库支持
- ✅ 实现MD5哈希计算
- ✅ 实现文件分类功能
- ✅ 实现递归目录扫描
- ✅ 实现基础CRUD操作
- ✅ 实现条件查询功能
- 🔄 GUI界面开发中
- 🔄 完整文件处理流程开发中

### v1.0 (旧版本)
- 基于内存的文件处理
- SHA-256哈希
- 命令行界面
- 无数据库支持

## 贡献

欢迎提交Issue和Pull Request！

## 许可证

MIT License