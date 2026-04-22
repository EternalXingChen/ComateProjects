#!/bin/bash

# SQLite异常诊断和修复脚本

echo "==================================="
echo "  SQLite异常诊断工具"
echo "==================================="
echo ""

# 1. 检查当前目录
echo "【1. 检查当前目录】"
pwd
cd /home/chen/ComateProjects/file_organizer/file_organizer_v2
echo "  当前目录: $(pwd)"

# 2. 检查数据库文件
echo ""
echo "【2. 检查数据库文件】"
if [ -f "file_organizer.db" ]; then
    echo "  ✓ 数据库文件存在"
    DB_SIZE=$(ls -lh file_organizer.db | awk '{print $5}')
    echo "  数据库大小: $DB_SIZE"
else
    echo "  ✗ 数据库文件不存在（这是正常的，首次运行时会创建）"
fi

# 3. 检查SQLite驱动
echo ""
echo "【3. 检查SQLite驱动】"
if [ -f "lib/sqlite-jdbc.jar" ]; then
    echo "  ✓ SQLite JDBC驱动存在"
    DRIVER_SIZE=$(ls -lh lib/sqlite-jdbc.jar | awk '{print $5}')
    echo "  驱动大小: $DRIVER_SIZE"
else
    echo "  ✗ SQLite JDBC驱动不存在"
    echo "  正在下载驱动..."
    mkdir -p lib
    cd lib
    curl -L -o sqlite-jdbc.jar https://github.com/xerial/sqlite-jdbc/releases/download/3.42.0.0/sqlite-jdbc-3.42.0.0.jar
    cd ..
fi

# 4. 检查Java类文件
echo ""
echo "【4. 检查编译文件】"
if [ -f "build/org/fileorganizer/gui/FileOrganizerSwingGUI.class" ]; then
    echo "  ✓ GUI类文件存在"
else
    echo "  ✗ GUI类文件不存在"
    echo "  正在编译..."
    ./build.sh
fi

# 5. 检查数据库表结构
echo ""
echo "【5. 检查数据库表结构】"
if [ -f "file_organizer.db" ]; then
    echo "  当前数据库表结构："
    sqlite3 file_organizer.db ".schema" 2>/dev/null | head -20
    
    echo ""
    echo "  检查新增字段是否存在："
    sqlite3 file_organizer.db "PRAGMA table_info(file_records);" 2>/dev/null | grep -E "duplicate_count|duplicate_info|is_shortest"
    
    if sqlite3 file_organizer.db "PRAGMA table_info(file_records);" 2>/dev/null | grep -q "duplicate_count"; then
        echo "  ✓ duplicate_count 字段存在"
    else
        echo "  ✗ duplicate_count 字段不存在 - 这可能是问题原因"
    fi
    
    if sqlite3 file_organizer.db "PRAGMA table_info(file_records);" 2>/dev/null | grep -q "duplicate_info"; then
        echo "  ✓ duplicate_info 字段存在"
    else
        echo "  ✗ duplicate_info 字段不存在 - 这可能是问题原因"
    fi
    
    if sqlite3 file_organizer.db "PRAGMA table_info(file_records);" 2>/dev/null | grep -q "is_shortest"; then
        echo "  ✓ is_shortest 字段存在"
    else
        echo "  ✗ is_shortest 字段不存在 - 这可能是问题原因"
    fi
else
    echo "  数据库文件不存在，跳过表结构检查"
fi

# 6. 测试数据库完整性
echo ""
echo "【6. 测试数据库完整性】"
if [ -f "file_organizer.db" ]; then
    echo "  执行完整性检查..."
    sqlite3 file_organizer.db "PRAGMA integrity_check;" 2>/dev/null
    echo "  ✓ 完整性检查完成"
    
    echo ""
    echo "  检查数据量："
    TOTAL_COUNT=$(sqlite3 file_organizer.db "SELECT COUNT(*) FROM file_records;" 2>/dev/null)
    echo "  总记录数: $TOTAL_COUNT"
    
    echo ""
    echo "  检查字段值："
    sqlite3 file_organizer.db "SELECT COUNT(*) as cnt FROM file_records WHERE duplicate_count > 0;" 2>/dev/null
    sqlite3 file_organizer.db "SELECT COUNT(*) as cnt FROM file_records WHERE duplicate_info IS NOT NULL AND duplicate_info != '';" 2>/dev/null
else
    echo "  数据库文件不存在，跳过完整性检查"
fi

# 7. 检查schema.sql文件
echo ""
echo "【7. 检查schema.sql文件】"
if [ -f "src/main/resources/database/schema.sql" ]; then
    echo "  ✓ schema.sql文件存在"
    echo ""
    echo "  schema.sql内容（前30行）："
    head -30 src/main/resources/database/schema.sql
else
    echo "  ✗ schema.sql文件不存在"
fi

# 8. 查找可能的错误日志
echo ""
echo "【8. 查找可能的错误日志】"
if [ -f "error.log" ]; then
    echo "  ✓ 找到错误日志文件"
    echo ""
    echo "  最近的错误信息："
    tail -20 error.log
else
    echo "  ✗ 没有找到error.log文件"
fi

# 9. 诊断可能的问题
echo ""
echo "【9. 诊断可能的问题】"

if [ -f "file_organizer.db" ]; then
    # 检查是否为旧数据库结构
    if ! sqlite3 file_organizer.db "PRAGMA table_info(file_records);" 2>/dev/null | grep -q "duplicate_count"; then
        echo "  🚨 发现问题：数据库使用旧表结构"
        echo "  解决方法：删除旧数据库文件"
        echo ""
        echo "  执行以下命令："
        echo "    rm file_organizer.db"
        echo "    ./start.sh --gui"
    else
        # 数据库结构正确，检查其他可能问题
        echo "  ✓ 数据库表结构正确"
        
        # 检查FileRecord类是否包含新字段
        if grep -q "duplicateCount\|duplicateInfo\|isShortest" src/main/java/org/fileorganizer/model/FileRecord.java; then
            echo "  ✓ FileRecord类包含新字段"
        else
            echo "  ✗ FileRecord类缺少新字段 - 这可能是问题原因"
        fi
        
        # 检查DatabaseManager是否更新
        if grep -q "duplicate_count\|duplicate_info\|is_shortest" src/main/java/org/fileorganizer/db/DatabaseManager.java; then
            echo "  ✓ DatabaseManager包含新字段"
        else
            echo "  ✗ DatabaseManager缺少新字段 - 这可能是问题原因"
        fi
    fi
else
    echo "  ✓ 数据库文件不存在（首次运行是正常的）"
    echo "  新问题：首次运行时数据库创建失败"
fi

# 10. 建议解决方案
echo ""
echo "【10. 建议解决方案】"

echo "基于诊断，可能的解决方案："
echo ""
echo "方案1：重新初始化数据库（推荐）"
echo "  删除旧数据库文件，让程序创建新数据库"
echo "  命令：rm -f file_organizer.db"
echo ""
echo "方案2：检查编译状态"
echo "  重新编译确保使用最新代码"
echo "  命令：./build.sh"
echo ""
echo "方案3：检查内存和磁盘空间"
echo "  确保系统有足够的内存和磁盘空间"
echo ""
echo "方案4：查看详细错误信息"
echo "  在GUI中运行时，查看控制台输出的详细错误"
echo "  或者运行：java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.gui.FileOrganizerSwingGUI"
echo ""

# 11. 自动修复选项
echo "【11. 自动修复选项】"
echo "是否要执行自动修复？"
echo "1. 删除旧数据库并重新初始化"
echo "2. 重新编译项目"
echo "3. 创建测试环境"
echo "4. 跳过自动修复"
echo ""
echo "请输入选项 (1-4): "
read choice

case $choice in
    1)
        echo ""
        echo "【执行方案1：删除旧数据库】"
        rm -f file_organizer.db
        echo "  ✓ 旧数据库已删除"
        echo ""
        echo "  启动GUI（将创建新数据库）..."
        java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.gui.FileOrganizerSwingGUI
        ;;
    2)
        echo ""
        echo "【执行方案2：重新编译项目】"
        ./build.sh
        echo "  ✓ 项目已重新编译"
        echo ""
        echo "  启动GUI..."
        java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.gui.FileOrganizerSwingGUI
        ;;
    3)
        echo ""
        echo "【执行方案3：创建测试环境】"
        # 创建测试数据库
        rm -f test_database.db
        
        # 测试数据库创建
        echo "  创建测试数据库..."
        sqlite3 test_database.db < src/main/resources/database/schema.sql
        
        if [ $? -eq 0 ]; then
            echo "  ✓ 测试数据库创建成功"
            
            # 验证表结构
            echo "  验证表结构..."
            sqlite3 test_database.db ".schema" | head -20
            
            echo ""
            echo "  测试数据库已准备好"
            echo "  要使用测试数据库吗？"
            echo "  如果是，请运行: cp test_database.db file_organizer.db"
        else
            echo "  ✗ 测试数据库创建失败"
        fi
        ;;
    4)
        echo "跳过自动修复"
        echo "请手动根据上述诊断信息进行修复"
        ;;
    *)
        echo "无效选项，跳过自动修复"
        ;;
esac

echo ""
echo "==================================="
echo "  诊断完成!"
echo "==================================="
echo ""
echo "如果问题仍然存在，请查看控制台输出的详细错误信息"