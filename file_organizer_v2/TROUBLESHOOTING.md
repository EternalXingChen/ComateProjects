# GUI 运行故障排除

## ✅ 已修复的问题

### 问题1: 类名不匹配
**症状**: 运行 `./run_gui.sh` 时提示找不到主类

**错误信息**:
```
错误: 找不到或无法加载主类 org.fileorganizer.gui.SwingFileOrganizerGUI
原因: java.lang.ClassNotFoundException: org.fileorganizer.gui.SwingFileOrganizerGUI
```

**原因**: 脚本中使用的类名与实际创建的类名不一致

**解决方案**: ✅ 已修复 `run_gui.sh` 脚本中的类名

## 🖥️ GUI 运行环境要求

### 系统要求
- ✅ Java 11 或更高版本
- ✅ 支持Swing图形界面
- ✅ 有图形显示环境

### 当前环境检测

```bash
# 检查Java版本
java -version
# 预期: Java 11+ ✅

# 检查是否支持Swing
java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.gui.FileOrganizerSwingGUI --test 2>&1
```

## 🐛 常见运行失败原因及解决方案

### 1. 图形界面环境问题

**症状**: 程序启动后立即退出，或显示 "HeadlessException"

**原因**: 运行环境不支持图形界面（如服务器、SSH会话、Docker容器等）

**解决方案**:

#### 方案A: 使用X11转发（Linux SSH）
```bash
# 在SSH连接时启用X11转发
ssh -X username@hostname

# 然后运行GUI
./run_gui.sh
```

#### 方案B: 使用VNC
```bash
# 启动VNC服务器
vncserver :1

# 连接到VNC会话后运行
./run_gui.sh
```

#### 方案C: 使用命令行版本（推荐用于无图形环境）
```bash
# 使用命令行版本代替
./run.sh /path/to/source/directory

# 或直接运行
java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.Main /path/to/source/directory

# 查看数据库记录
java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.DatabaseViewer
```

### 2. 编译文件不存在

**症状**: 提示 "GUI编译文件不存在"

**解决方案**:
```bash
# 重新编译
./build.sh

# 检查编译结果
ls -la build/org/fileorganizer/gui/FileOrganizerSwingGUI.class

# 然后运行
./run_gui.sh
```

### 3. SQLite JDBC驱动缺失

**症状**: 提示 "SQLite JDBC驱动未找到"

**解决方案**:
```bash
# 脚本会自动下载，或者手动下载
cd lib
curl -L -o sqlite-jdbc.jar https://github.com/xerial/sqlite-jdbc/releases/download/3.42.0.0/sqlite-jdbc-3.42.0.0.jar
cd ..

# 然后运行
./run_gui.sh
```

### 4. 权限问题

**症状**: 提示权限不足或无法访问文件

**解决方案**:
```bash
# 确保脚本有执行权限
chmod +x run_gui.sh build.sh run.sh

# 确保对源目录和目标目录有读写权限
ls -la /path/to/source/directory
ls -la /path/to/target/directory

# 修复权限（如果需要）
chmod -R +r /path/to/source/directory
chmod -R +w /path/to/target/directory
```

### 5. 端口或显示问题

**症状**: 图形界面无法显示

**解决方案**:
```bash
# 检查DISPLAY环境变量
echo $DISPLAY
# 如果为空，设置DISPLAY
export DISPLAY=:0

# 测试X11连接
xeyes  # 应该显示一个眼睛图形

# 然后运行GUI
./run_gui.sh
```

## 🔧 诊断步骤

### 完整诊断流程

```bash
# 1. 检查Java版本
java -version

# 2. 检查编译状态
./build.sh
ls -la build/org/fileorganizer/gui/FileOrganizerSwingGUI.class

# 3. 检查依赖
ls -lh lib/sqlite-jdbc.jar

# 4. 测试简单Java程序
echo 'public class Test { public static void main(String[] args) { System.out.println("OK"); } }' > Test.java
javac Test.java
java Test
rm Test.java Test.class

# 5. 测试Swing支持
java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.gui.FileOrganizerSwingGUI --test 2>&1 | head -20

# 6. 运行GUI（如果上述都通过）
./run_gui.sh
```

## 📊 当前环境状态

### ✅ 已验证通过
- Java版本: 11 ✅
- 编译成功: ✅
- 类文件存在: ✅
- SQLite驱动: ✅
- 脚本权限: ✅

### ⚠️ 可能的问题
- 图形界面环境: ❓（需要验证）
- DISPLAY设置: ❓（需要验证）

## 🎯 推荐解决方案

### 推荐方案1: 使用命令行版本

如果当前环境不支持图形界面，使用命令行版本是最佳选择：

```bash
# 进入项目目录
cd /home/chen/ComateProjects/file_organizer/file_organizer_v2

# 扫描文件（命令行版本）
./run.sh /media/chen/Data/Image

# 查看数据库记录
java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.DatabaseViewer
```

### 推荐方案2: 在有图形界面的环境中运行

如果需要在GUI中使用，请：

1. **本地运行**:
   ```bash
   # 直接在桌面环境中运行
   ./run_gui.sh
   ```

2. **远程SSH带X11转发**:
   ```bash
   ssh -X username@hostname
   cd /home/chen/ComateProjects/file_organizer/file_organizer_v2
   ./run_gui.sh
   ```

3. **使用VNC**:
   ```bash
   # 启动VNC服务器
   vncserver :1
   # 连接到VNC会话后运行
   ./run_gui.sh
   ```

## 📝 运行日志示例

### 正常启动（有图形界面）
```
===================================
  文件整理工具 v2 - GUI版本
===================================

[GUI窗口打开]

[用户操作...]

[GUI窗口关闭]
===================================
  程序已关闭!
===================================
```

### 无图形界面环境
```
===================================
  文件整理工具 v2 - GUI版本
===================================

java.awt.HeadlessException
at java.awt.GraphicsEnvironment.checkHeadless(GraphicsEnvironment.java:208)
...
```

## 🆘 获取帮助

如果仍然遇到问题：

1. **查看详细错误信息**:
   ```bash
   java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.gui.FileOrganizerSwingGUI 2>&1 | tee error.log
   cat error.log
   ```

2. **查看操作日志**:
   ```bash
   # 检查数据库文件
   ls -lh file_organizer.db

   # 查看数据库内容
   java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.DatabaseViewer
   ```

3. **重新编译和清理**:
   ```bash
   # 清理旧的编译文件
   rm -rf build
   mkdir build

   # 重新编译
   ./build.sh

   # 重新运行
   ./run_gui.sh
   ```

## 🎉 成功运行的标准

当GUI成功运行时，你应该看到：

- ✅ 脚本正常启动
- ✅ 图形窗口打开
- ✅ 界面元素正常显示
- ✅ 可以进行目录选择
- ✅ 可以进行文件操作
- ✅ 操作日志正常记录

---

**提示**: 如果当前环境确实不支持图形界面，命令行版本提供了完整的功能，同样可以实现文件整理和去重的目标。

**建议**: 对于自动化处理或服务器环境，推荐使用命令行版本；对于交互式操作，推荐在有图形界面的环境中使用GUI版本。