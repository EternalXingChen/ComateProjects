# 🔧 数据库初始化检查脚本 - 简化版

## 📋 功能说明

这个脚本提供简单的数据库检查和修复建议，避免复杂的程序逻辑。

## 🚀 快速诊断

### 检查数据库文件
```bash
cd /home/chen/ComateProjects/file_organizer/file_organizer_v2

# 检查数据库文件是否存在
ls -lh file_organizer.db

# 检查表结构
sqlite3 file_organizer.db ".schema"
```

### 问题识别
**如果看到以下情况，说明需要修复：**

#### 情况1: 数据库文件存在但表结构旧
```
sqlite3 file_organizer.db ".schema"
# 如果输出中缺少以下字段，说明是旧结构：
# - duplicate_count
# - duplicate_info  
# - is_shortest
```

#### 情况2: 表结构完整但程序仍然报错
```bash
# 尝试修复1：删除数据库文件
rm -f file_organizer.db

# 程序启动时会自动创建新表结构
./run_gui.sh
```

## 🔧 修复方案

### 方案1: 删除数据库重建（推荐）

```bash
cd /home/chen/ComateProjects/file_organizer/file_organizer_v2

# 删除旧数据库文件
rm -f file_organizer.db

# 删除数据库备份（如果有）
rm -f file_organizer.db.backup

# 启动GUI（会自动创建新的数据库）
./start.sh --gui
```

**优点**：
- ✅ 简单直接
- ✅ 确保使用新表结构
- ✅ 立即解决问题

**缺点**：
- ❌ 丢失之前的扫描记录

### 方案2: 手动升级数据库结构

```bash
cd /home/chen/ComateProjects/file_organizer/file_organizer_v2

# 备份当前数据库
cp file_organizer.db file_organizer.db.backup

# 添加缺失字段
sqlite3 file_organizer.db <<EOF
ALTER TABLE file_records ADD COLUMN duplicate_count INTEGER DEFAULT 0;
ALTER TABLE file_records ADD COLUMN duplicate_info TEXT;
ALTER TABLE file_records ADD COLUMN is_shortest BOOLEAN DEFAULT 0;
EOF

# 验证更新
sqlite3 file_organizer.db "PRAGMA table_info(file_records);" | grep -E "duplicate_count|duplicate_info|is_shortest"

# 启动GUI
./start.sh --gui
```

**优点**：
- ✅ 保留之前的扫描记录
- ✅ 升级到新表结构
- ✅ 无需重新扫描

**缺点**：
- ❌ 需要手动执行SQL
- ❌ 对于现有记录，新字段值为默认值

### 方案3: 导出数据并重建

```bash
cd /home/chen/ComateProjects/file_organizer/file_organizer_v2

# 导出数据
sqlite3 file_organizer.db ".dump" > data_export.sql

# 删除旧数据库
rm -f file_organizer.db

# 启动GUI重新扫描
./start.sh --gui

# （可选）如果需要，手动导入数据
# sqlite3 file_organizer.db < data_export.sql
```

## 🎯 推荐操作流程

### 首次使用（推荐）

```bash
cd /home/chen/ComateProjects/file_organizer/file_organizer_v2

# 删除可能存在的旧数据库文件
rm -f file_organizer.db

# 直接启动GUI
./start.sh --gui
```

### 已使用过，遇到扫描SQLite异常

```bash
cd /home/chen/ComateProjects/file_organizer/file_organizer_v2

# 检查当前数据库结构
sqlite3 file_organizer.db ".schema" | grep -E "duplicate_count|duplicate_info|is_shortest"

# 如果没有看到这些字段，执行以下修复：

# 删除旧数据库
rm -f file_organizer.db

# 启动GUI（会自动创建新数据库）
./start.sh --gui
```

### 需要保留数据

```bash
cd /home/chen/ComateProjects/file_organizer/file_organizer_v2

# 1. 备份当前数据
cp file_organizer.db file_organizer.db.backup

# 2. 升级数据库结构
sqlite3 file_organizer.db <<EOF
ALTER TABLE file_records ADD COLUMN duplicate_count INTEGER DEFAULT 0;
ALTER TABLE file_records ADD COLUMN duplicate_info TEXT;
ALTER TABLE file_records ADD COLUMN is_shortest BOOLEAN DEFAULT 0;
EOF

# 3. 验证更新
sqlite3 file_organizer.db "PRAGMA table_info(file_records);" | grep -E "duplicate_count|duplicate_info|is_shortest"

# 4. 启动GUI
./start.sh --gui
```

## 🧪 验证步骤

### 验证数据库结构

```bash
sqlite3 file_organizer.db "SELECT sql FROM sqlite_master WHERE type='table' AND name='file_records';"
```

**应该包含：**
```sql
CREATE TABLE file_records (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    file_path TEXT NOT NULL,
    file_name TEXT NOT NULL,
    file_size INTEGER NOT NULL,
    md5_hash TEXT NOT NULL,
    file_type TEXT,
    processed_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    moved BOOLEAN DEFAULT 0,
    target_path TEXT,
    duplicate_count INTEGER DEFAULT 0,      -- 新字段
    duplicate_info TEXT,                      -- 新字段
    is_shortest BOOLEAN DEFAULT 0,              -- 新字段
    UNIQUE(file_path, file_name)
)
```

### 验证字段存在

```bash
sqlite3 file_organizer.db "PRAGMA table_info(file_records);" | grep -E "duplicate_count|duplicate_info|is_shortest"
```

**应该看到：**
```
duplicate_count|0|1||INTEGER
duplicate_info|0|1||TEXT
is_shortest|0|1||BOOLEAN
```

## 📋 诊断检查清单

使用以下检查清单确认问题：

- [ ] 数据库文件是否存在
- [ ] 文件大小是否合理（应该是几KB到几MB）
- [ ] 表结构包含所有必需字段
- [ ] 表结构是新的（包含 duplicate_count, duplicate_info, is_shortest）
- [ ] 数据库完整性检查通过
- [ ] SQLite驱动文件存在
- [ ] 编译文件是最新的

## 🚀 立即行动

### 最简单的解决方案

```bash
cd /home/chen/ComateProjects/file_organizer/file_organizer_v2

# 删除数据库文件（解决SQLite异常的最快方法）
rm -f file_organizer.db

# 启动GUI
./start.sh --gui
```

**这会立即解决"扫描时提示sqlite异常"的问题！**

程序启动时会自动创建新的数据库表结构，包含所有必需的字段。

## 📞 预期结果

修复后，你应该看到：

### 扫描过程
```
✓ 扫描正常开始
✓ 文件MD5计算正常
✓ 重复文件识别正常
✓ 表格显示正常
```

### 表格显示
```
应该看到新增的列：
- 重复数量: 显示重复文件的个数
- 重复信息: 显示重复文件组的详细信息
```

### 无异常运行
```
✓ 不会出现 "no such column" 异常
✓ 不会出现 "SQLite exception" 异常
✓ 不会出现 "database locked" 异常
```

---

## 🎉 结论

**问题根源**：数据库使用旧表结构，缺少新字段

**最佳解决方案**：删除数据库文件，让程序自动创建新结构

**预期效果**：SQLite异常完全消除，程序正常运行

**推荐操作**：
```bash
rm -f file_organizer.db && ./start.sh --gui
```