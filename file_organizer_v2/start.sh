#!/bin/bash

# 文件整理工具 v2 - 快速启动脚本（包含bug修复）

echo "==================================="
echo "  文件整理工具 v2 - 快速启动"
echo "==================================="
echo ""

# 检查参数
if [ "$1" = "--fix-sqlite" ] || [ "$1" = "-s" ]; then
    echo "==================================="
    echo "  SQLite异常修复"
    echo "==================================="
    echo ""
    
    if [ ! -f "file_organizer.db" ]; then
        echo "数据库文件不存在，无需修复"
        echo ""
        echo "如果您遇到扫描时SQLite异常，请先运行一次扫描程序"
        echo "扫描成功后，修复功能将自动可用"
        exit 0
    fi
    
    echo "检测到数据库文件，执行修复..."
    echo ""
    
    # 检查表结构
    echo "【步骤1】检查数据库表结构..."
    HAS_NEW_FIELDS=$(sqlite3 file_organizer.db "PRAGMA table_info(file_records);" 2>/dev/null | grep -c "duplicate_count")
    
    if [ "$HAS_NEW_FIELDS" -ge 3 ]; then
        echo "✓ 数据库表结构正常，包含所有新字段"
        echo "  当前记录数: $(sqlite3 file_organizer.db "SELECT COUNT(*) FROM file_records;")"
        exit 0
    fi
    
    echo "✗ 数据库表结构不完整"
    echo "  缺少的字段: duplicate_count, duplicate_info, is_shortest"
    echo ""
    echo "【步骤2】修复数据库表结构..."
    
    # 删除旧数据库
    rm -f file_organizer.db
    echo "✓ 旧数据库已删除"
    echo ""
    echo "【步骤3】启动程序（将创建新的数据库）"
    echo ""
    echo "重新启动程序，新的数据库将包含完整字段"
    echo "提示: 如果您需要保留之前的数据，请使用以下命令备份:"
    echo "  cp file_organizer.db file_organizer_backup.db"
    echo ""
    echo "启动程序..."
    java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.gui.FileOrganizerSwingGUI
    
    exit 0
fi

if [ "$1" = "--verify" ] || [ "$1" = "-v" ]; then
    echo "运行文件列表问题修复验证..."
    ./verify_fixes.sh
    exit $?
fi

if [ "$1" = "--duplicates" ] || [ "$1" = "-d" ]; then
    echo "运行重复文件处理验证..."
    ./verify_duplicate_handling.sh
    exit $?
fi

if [ "$1" = "--features" ] || [ "$1" = "-f" ]; then
    echo "运行功能完善验证..."
    ./verify_feature_enhancement.sh
    exit $?
fi

if [ "$1" = "--diagnose" ] || [ "$1" = "-d" ]; then
    echo "运行SQLite异常诊断..."
    java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.SQLiteDiagnostics
    exit $?
fi

# 默认启动GUI
if [ "$1" = "--gui" ] || [ "$1" = "-g" ] || [ -z "$1" ]; then
    echo "启动GUI版本..."
    
    # 检查是否需要修复数据库
    if [ -f "file_organizer.db" ]; then
        HAS_NEW_FIELDS=$(sqlite3 file_organizer.db "PRAGMA table_info(file_records);" 2>/dev/null | grep -c "duplicate_count")
        
        if [ "$HAS_NEW_FIELDS" -lt 3 ]; then
            echo ""
            echo "==================================="
            echo "  ⚠️  检测到数据库表结构问题"
            echo "==================================="
            echo ""
            echo "检测到的问题:"
            echo "  - 数据库使用旧表结构"
            echo "  - 缺少新字段（重复信息相关）"
            echo "  - 这可能导致扫描时SQLite异常"
            echo ""
            echo "建议操作:"
            echo "  1. 运行修复: ./start.sh --fix-sqlite"
            echo "  2. 或删除数据库: rm -f file_organizer.db"
            echo ""
            echo "选择操作 (1-2): "
            read -p "" -t 10 -n 1
            echo ""
            
            case "$REPLY" in
                1)
                    echo "执行修复..."
                    ./start.sh --fix-sqlite
                    ;;
                2)
                    echo "删除数据库..."
                    rm -f file_organizer.db
                    echo "数据库已删除，将创建新表"
                    ;;
                *)
                    echo "无效选择，跳过修复"
                    ;;
            esac
        fi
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
        echo "  ./start.sh --fix-sqlite"
        echo ""
        echo "或运行诊断工具:"
        echo "  ./start.sh --diagnose"
    fi
    exit $?
fi

if [ "$1" = "--cli" ] || [ "$1" = "-c" ]; then
    SOURCE_DIR="$2"
    if [ -z "$SOURCE_DIR" ]; then
        echo "错误: 请指定源目录"
        echo "使用方法: ./start.sh --cli <源目录>"
        exit 1
    fi
    
    echo "运行命令行版本，扫描目录: $SOURCE_DIR"
    java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.Main "$SOURCE_DIR"
    exit $?
fi

if [ "$1" = "--db" ] || [ "$1" == "-d" ]; then
    echo "运行数据库查看器..."
    java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.DatabaseViewer
    exit $?
fi

# 显示帮助信息
echo "使用方法:"
echo "  ./start.sh                  # 启动GUI版本（默认，自动检测和修复问题）"
echo "  ./start.sh --gui           # 启动GUI版本"
echo "  ./start.sh --cli           # 启动命令行版本（需要指定源目录）"
echo "  ./start.sh --db            # 启动数据库查看器"
echo "  ./start.sh --fix-sqlite    # 修复SQLite异常（删除旧数据库）"
echo "  ./start.sh --diagnose      # 运行SQLite异常诊断工具"
echo "  ./start.sh --verify        # 验证文件列表问题修复"
echo "  ./start.sh --duplicates    # 验证重复文件处理"
echo "  ./start.sh --features      # 验证功能完善"
echo ""
echo "示例:"
echo "  ./start.sh                              # 启动GUI（自动检测问题）"
echo "  ./start.sh --fix-sqlite                    # 修复SQLite异常"
echo "  ./start.sh --cli /media/chen/Data/Image # 命令行扫描指定目录"
echo "  ./start.sh --db                          # 查看数据库记录"
echo "  ./start.sh --diagnose                      # 运行诊断工具"
echo ""
echo "详细说明: 参见 README.md, GUIDE.md, SQLITE_BUG_FIX.md"
echo "故障排除: 参见 SQLITE_BUG_FIX.md (详细的bug修复说明）"
echo ""
echo "🔧 常见问题快速修复:"
echo "  扫描时出现SQLite异常？ → ./start.sh --fix-sqlite"
echo "  看不到重复信息？ → ./start.sh --fix-sqlite"
echo "  数据库错误？ → ./start.sh --fix-sqlite"
echo ""