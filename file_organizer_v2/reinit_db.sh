#!/bin/bash

# 重新初始化数据库脚本

echo "==================================="
echo "  重新初始化数据库"
echo "==================================="
echo ""

# 检查数据库文件
if [ ! -f "file_organizer.db" ]; then
    echo "  数据库文件不存在，无需删除"
    echo "  程序启动时将自动创建新的数据库"
    echo ""
    echo "  ✓ 准备就绪"
    echo ""
    echo "  请运行: ./start.sh --gui"
    exit 0
fi

echo "  找到数据库文件: file_organizer.db"
DB_SIZE=$(du -h "file_organizer.db" | cut -f1)
echo "  文件大小: $DB_SIZE"
echo ""

# 检查数据库表结构
echo "  检查当前数据库表结构..."
sqlite3 file_organizer.db ".schema" | head -15
echo ""

# 检查是否包含新字段
HAS_NEW_FIELDS=$(sqlite3 file_organizer.db "PRAGMA table_info(file_records);" 2>/dev/null | grep -c "duplicate_count")

if [ "$HAS_NEW_FIELDS" -ge 3 ]; then
    echo "  ✓ 数据库表结构正常（包含所有新字段）"
    echo "  无需删除数据库"
    exit 0
fi

echo "  ✗ 数据库使用旧表结构（缺少新字段）"
echo "  缺少的字段: duplicate_count, duplicate_info, is_shortest"
echo ""
echo "==================================="
echo "  重新初始化确认"
echo "==================================="
echo ""
echo "  这将删除当前的数据库文件"
echo "  程序启动时将自动创建新的数据库结构"
echo "  新数据库将包含以下字段:"
echo "    - duplicate_count (重复文件数量）"
echo "    - duplicate_info (重复文件详细信息）"
echo "    - is_shortest (是否是最短名称）"
echo ""
echo "  ⚠️  所有之前的扫描记录将丢失"
echo "  ⚠️  如果之前扫描了大量文件，建议先备份"
echo ""
echo "  是否要继续删除数据库文件？"
echo "  [y] 删除数据库文件并重新初始化"
echo "  [n] 取消操作"
echo ""
echo "  请输入选择 (y/n): "
read -p "" choice

case "$choice" in
    y|Y)
        echo ""
        echo "  正在删除数据库文件..."
        rm -f file_organizer.db
        
        if [ -f "file_organizer.db" ]; then
            echo "  ✗ 数据库文件删除失败"
            exit 1
        else
            echo "  ✓ 数据库文件已删除"
            echo ""
            echo "  ==================================="
            echo "  数据库已重新初始化完成!"
            echo "  ==================================="
            echo ""
            echo "  程序启动时将自动创建新的数据库结构"
            echo "  包含所有新字段（duplicate_count, duplicate_info, is_shortest）"
            echo ""
            echo "  请运行: ./start.sh --gui"
        fi
        ;;
    n|N)
        echo ""
        echo "  操作已取消"
        echo "  数据库文件保持不变"
        echo ""
        echo "  如果仍然遇到SQLite异常，请手动删除:"
        echo "    rm -f file_organizer.db"
        echo "  然后重新运行程序"
        ;;
    *)
        echo ""
        echo "  无效选择，操作已取消"
        ;;
esac