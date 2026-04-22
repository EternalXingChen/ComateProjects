#!/bin/bash

# 文件整理工具 v2 - Swing GUI运行脚本（包含数据库检查）

echo "==================================="
echo "  文件整理工具 v2 - GUI版本"
echo "==================================="
echo ""

# 检查SQLite驱动
if [ ! -f "lib/sqlite-jdbc.jar" ]; then
    echo "错误: SQLite JDBC驱动未找到"
    echo "正在下载SQLite JDBC驱动..."
    mkdir -p lib
    cd lib
    curl -L -o sqlite-jdbc.jar https://github.com/xerial/sqlite-jdbc/releases/download/3.42.0.0/sqlite-jdbc-3.42.0.0.jar
    cd ..
fi

# 检查数据库结构
if [ -f "file_organizer.db" ]; then
    echo "==================================="
    echo "  检查数据库结构"
    echo "==================================="
    echo ""
    
    # 检查是否包含新字段
    HAS_NEW_FIELDS=$(sqlite3 file_organizer.db "PRAGMA table_info(file_records);" 2>/dev/null | grep -c "duplicate_count")
    
    if [ "$HAS_NEW_FIELDS" -lt 3 ]; then
        echo "  ✗ 检测到数据库表结构问题"
        echo "  缺少字段: duplicate_count, duplicate_info, is_shortest"
        echo ""
        echo "  这会导致扫描时出现SQLite异常!"
        echo ""
        echo "  解决方案："
        echo "  1. 运行重新初始化脚本: ./reinit_db.sh"
        echo "  2. 或者删除数据库文件: rm -f file_organizer.db"
        echo ""
        echo "  推荐立即运行: ./reinit_db.sh"
        echo ""
        echo "  是否要运行重新初始化脚本？"
        read -p "  输入 y 运行重新初始化，其他键取消: " choice
        
        if [[ "$choice" == "y" ]]; then
            echo ""
            echo "  运行重新初始化脚本..."
            ./reinit_db.sh
            
            if [ $? -eq 0 ]; then
                echo ""
                echo "  ✓ 数据库已重新初始化"
                echo "  现在启动GUI..."
                sleep 2
            else
                echo ""
                echo "  ✗ 重新初始化失败"
                echo "  请手动检查问题"
            fi
        else
            echo ""
            echo "  跳过重新初始化"
            echo "  注意：可能会遇到SQLite异常"
        fi
    else
        echo "  ✓ 数据库表结构正常"
        echo "  包含所有必需的字段"
    fi
    
    echo ""
fi

# 检查编译文件
if [ ! -d "build" ] || [ ! -f "build/org/fileorganizer/gui/FileOrganizerSwingGUI.class" ]; then
    echo "GUI编译文件不存在，正在编译..."
    ./build.sh
fi

# 设置类路径
CLASSPATH="build:lib/sqlite-jdbc.jar"

# 运行Swing GUI程序
java -cp "$CLASSPATH" org.fileorganizer.gui.FileOrganizerSwingGUI

if [ $? -eq 0 ]; then
    echo ""
    echo "==================================="
    echo "  程序已关闭!"
    echo "==================================="
else
    echo ""
    echo "运行失败"
    echo ""
    echo "如果仍然遇到SQLite异常，请运行:"
    echo "  ./reinit_db.sh"
fi

# 检查数据库表结构
echo "检查数据库表结构..."
if [ -f "file_organizer.db" ]; then
    echo "数据库文件存在，检查表结构..."
    
    # 检查是否包含新字段
    if sqlite3 file_organizer.db "PRAGMA table_info(file_records);" 2>/dev/null | grep -q "duplicate_count"; then
        if sqlite3 file_organizer.db "PRAGMA table_info(file_records);" 2>/dev/null | grep -q "duplicate_info"; then
            if sqlite3 file_organizer.db "PRAGMA table_info(file_records);" 2>/dev/null | grep -q "is_shortest"; then
                echo "✓ 数据库表结构正确（包含所有新字段）"
            else
                echo "✗ 数据库表结构不完整（缺少is_shortest字段）"
                echo "建议：删除数据库文件以重建"
                read -p "是否删除数据库文件并重建？(y/n): " -n 5 -r
                if [[ $REPLY == [yY] ]]; then
                    rm -f file_organizer.db
                    echo "✓ 数据库文件已删除，将重建"
                else
                    echo "⚠  保留旧数据库，可能会出现SQLite异常"
                fi
            fi
        else
            echo "✗ 数据库表结构不完整（缺少duplicate_info和is_shortest字段）"
            echo "建议：删除数据库文件以重建"
            read -p "是否删除数据库文件并重建？(y/n): " -n 5 -r
            if [[ $REPLY == [yY] ]]; then
                rm -f file_organizer.db
                echo "✓ 数据库文件已删除，将重建"
            else
                echo "⚠  保留旧数据库，可能会出现SQLite异常"
            fi
        fi
    else
        echo "✓ 数据库表结构正确"
else
    echo "数据库文件不存在（首次运行是正常的）"
fi

# 检查编译文件
if [ ! -d "build" ] || [ ! -f "build/org/fileorganizer/gui/FileOrganizerSwingGUI.class" ]; then
    echo "GUI编译文件不存在，正在编译..."
    ./build.sh
fi

# 设置类路径
CLASSPATH="build:lib/sqlite-jdbc.jar"

# 运行Swing GUI程序
java -cp "$CLASSPATH" org.fileorganizer.gui.FileOrganizerSwingGUI

if [ $? -eq 0 ]; then
    echo ""
    echo "==================================="
    echo "  程序已关闭!"
    echo "==================================="
else
    echo ""
    echo "运行失败"
    echo ""
    echo "如果仍然出现SQLite异常，请执行以下操作："
    echo "1. 删除数据库文件: rm -f file_organizer.db"
    echo "2. 运行诊断工具: java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.SQLiteDiagnostics"
    echo "3. 根据诊断结果选择解决方案"
fi

# 检查编译文件
if [ ! -d "build" ] || [ ! -f "build/org/fileorganizer/gui/FileOrganizerSwingGUI.class" ]; then
    echo "GUI编译文件不存在，正在编译..."
    ./build.sh
fi

# 设置类路径
CLASSPATH="build:lib/sqlite-jdbc.jar"

# 运行Swing GUI程序
java -cp "$CLASSPATH" org.fileorganizer.gui.FileOrganizerSwingGUI

if [ $? -eq 0 ]; then
    echo ""
    echo "==================================="
    echo "  程序已关闭!"
    echo "==================================="
else
    echo ""
    echo "运行失败"
fi