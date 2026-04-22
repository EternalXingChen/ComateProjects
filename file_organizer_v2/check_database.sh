#!/bin/bash

# 智能数据库初始化检查脚本
# 用于在程序启动前检查数据库结构完整性

echo "==================================="
echo "  智能数据库初始化检查"
echo "==================================="
echo ""

# 参数检查
DATABASE_FILE="file_organizer.db"
NEEDED_FIELDS=("duplicate_count" "duplicate_info" "is_shortest")
REQUIRED_COUNT=3

# 颜要的字段定义
FIELD_DEFS=(
    "duplicate_count|INTEGER DEFAULT 0|重复文件数量"
    "duplicate_info|TEXT|重复文件详细信息"
    "is_shortest|BOOLEAN DEFAULT 0|是否是最短名称"
)

# 初始化状态
DB_EXISTS=false
TABLE_EXISTS=false
FIELDS_MISSING=0
FIELD_UPDATE_SQL=""

# 函数：检查数据库文件是否存在
check_database_exists() {
    if [ -f "$DATABASE_FILE" ]; then
        DB_EXISTS=true
        echo "  ✓ 数据库文件存在"
        local size=$(du -h "$DATABASE_FILE" | cut -f1)
        echo "  文件大小: $size"
    else
        echo "  ✗ 数据库文件不存在（首次运行是正常的）"
        return 1
    fi
    return 0
}

# 函数：检查表是否存在
check_table_exists() {
    if ! $DB_EXISTS; then
        return 1
    fi

    echo "  检查表结构..."
    
    if sqlite3 "$DATABASE_FILE" "SELECT name FROM sqlite_master WHERE type='table' AND name='file_records'" >/dev/null 2>&1; then
        TABLE_EXISTS=true
        echo "  ✓ file_records 表存在"
        return 0
    else
        echo "  ✗ file_records 表不存在"
        return 1
    fi
}

# 函数：检查字段是否存在
check_fields() {
    if ! $TABLE_EXISTS; then
        return 1
    fi

    echo "  检查必需字段..."
    
    local missing_fields=0
    local update_sql=""

    for field_def in "${FIELD_DEFS[@]}"; do
        IFS='|' read -r field_name field_type field_desc <<< "$field_def"
        
        if ! sqlite3 "$DATABASE_FILE" "PRAGMA table_info(file_records)" 2>/dev/null | grep -q "$field_name"; then
            echo "  ✗ 缺少字段: $field_name - $field_desc"
            missing_fields=$((missing_fields + 1))
            
            # 生成更新SQL
            update_sql="${update_sql}ALTER TABLE file_records ADD COLUMN $field_name $field_type;"
        else
            echo "  ✓ 字段存在: $field_name - $field_desc"
        fi
    done

    FIELDS_MISSING=$missing_fields
    FIELD_UPDATE_SQL="$update_sql"
}

# 函数：数据库完整性检查
check_integrity() {
    if ! $DB_EXISTS; then
        return 0
    fi

    echo "  检查数据库完整性..."
    
    if sqlite3 "$DATABASE_FILE" "PRAGMA integrity_check" >/dev/null 2>&1; then
        echo "  ✓ 数据库完整性检查通过"
        return 0
    else
        echo "  ✗ 数据库完整性检查失败"
        echo "  这可能表明数据库文件已损坏"
        return 1
    fi
}

# 函数：执行数据库更新
update_database() {
    if [ $FIELDS_MISSING -eq 0 ]; then
        echo "  数据库结构完整，无需更新"
        return 0
    fi

    echo ""
    echo "==================================="
    echo "  数据库结构更新"
    echo "==================================="
    echo ""
    echo "  缺少字段数量: $FIELDS_MISSING"
    echo "  需要更新: 是"
    echo ""
    echo "  更新SQL:"
    echo "$FIELD_UPDATE_SQL"
    echo ""

    # 备份数据库
    echo "  创建数据库备份..."
    cp "$DATABASE_FILE" "${DATABASE_FILE}.backup"
    echo "  ✓ 数据库已备份到: ${DATABASE_FILE}.backup"

    # 执行更新
    echo "  执行数据库结构更新..."
    if sqlite3 "$DATABASE_FILE" "$FIELD_UPDATE_SQL" >/dev/null 2>&1; then
        echo "  ✓ 数据库结构更新成功"
        
        # 验证更新结果
        local updated_count=$(sqlite3 "$DATABASE_FILE" "SELECT COUNT(*) FROM file_records WHERE duplicate_count IS NOT NULL" 2>/dev/null || echo "0")
        echo "  ✓ 新字段已应用到 $updated_count 条记录"
        
        return 0
    else
        echo "  ✗ 数据库结构更新失败"
        echo "  恢复数据库备份..."
        mv "${DATABASE_FILE}.backup" "$DATABASE_FILE"
        echo "  ✓ 数据库已恢复备份"
        return 1
    fi
}

# 函数：删除损坏的数据库
delete_corrupted_database() {
    echo ""
    echo "==================================="
    echo "  危险操作：删除损坏的数据库"
    echo "==================================="
    echo ""
    echo "  ⚠️  这将永久删除数据库文件及其所有内容"
    echo "  ⚠️  建议在删除前先备份数据"
    echo ""
    echo "  继续删除操作？"
    echo "  [1] 删除数据库"
    echo "  [2] 取消删除"
    echo ""
    read -p "请选择 (1-2): " choice

    if [ "$choice" == "1" ]; then
        rm -f "$DATABASE_FILE"
        if [ -f "${DATABASE_FILE}.backup" ]; then
            rm -f "${DATABASE_FILE}.backup"
            echo "  ✓ 数据库已删除"
            echo "  ✓ 备份已删除"
        else
            echo "  ✓ 数据库已删除"
        fi
        return 0
    else
        echo "  操作已取消"
        return 1
    fi
}

# 函数：显示诊断报告
show_diagnostic_report() {
    echo ""
    echo "==================================="
    echo "  诊断报告"
    echo "==================================="
    echo ""
    echo "【数据库文件】"
    if [ "$DB_EXISTS" == true ]; then
        echo "  状态: 存在"
        echo "  大小: $(du -h "$DATABASE_FILE" | cut -f1)"
        echo "  权限: $(ls -l "$DATABASE_FILE" | cut -d' ' -f1)"
    else
        echo "  状态: 不存在（首次运行）"
    fi

    echo ""
    echo "【表结构】"
    if [ "$TABLE_EXISTS" == true ]; then
        echo "  file_records表: 存在"
        echo "  必需字段: $((REQUIRED_COUNT - FIELDS_MISSING))/$REQUIRED_COUNT"
        
        if [ "$FIELDS_MISSING" -eq 0 ]; then
            echo "  结构状态: ✓ 完整"
        else
            echo "  结构状态: ✗ 不完整"
        fi
    else
        echo "  file_records表: 不存在"
        echo "  结构状态: -"
    fi

    echo ""
    echo "【完整性检查】"
    if [ "$DB_EXISTS" == true ] && [ "$TABLE_EXISTS" == true ]; then
        if sqlite3 "$DATABASE_FILE" "PRAGMA integrity_check" >/dev/null 2>&1; then
            echo "  完整性状态: ✓ 通过"
        else
            echo "  完整性状态: ✗ 失败"
            echo "  建议: 数据库可能已损坏"
        fi
    else
        echo "  完整性状态: -"
    fi

    echo ""
    echo "【推荐操作】"
    if [ "$FIELDS_MISSING" -gt 0 ]; then
        echo "  [1] 更新数据库结构（推荐）"
        echo "  [2] 删除数据库重新开始"
        echo "  [3] 取消操作"
    elif [ "$DB_EXISTS" == false ] || [ "$TABLE_EXISTS" == false ]; then
        echo "  数据库文件或表不存在，程序将自动创建"
    else
        echo "  数据库结构完整，无需操作"
    fi

    echo ""
    echo "==================================="
    echo "  诊断完成"
    echo "==================================="
}

# 主程序
main() {
    local auto_fix=false
    local force_recreate=false
    local show_help=false

    # 解析命令行参数
    while [[ $# -gt 0 ]]; do
        case "$1" in
            --auto-fix|-a)
                auto_fix=true
                shift
                ;;
            --force-recreate|-f)
                force_recreate=true
                shift
                ;;
            --help|-h)
                show_help=true
                shift
                ;;
            *)
                shift
                ;;
        esac
    done

    # 显示帮助
    if [ "$show_help" == true ]; then
        echo "智能数据库初始化检查脚本"
        echo ""
        echo "用法: $0 [选项]"
        echo ""
        echo "选项:"
        echo "  --auto-fix, -a         自动修复数据库结构问题"
        echo "  --force-recreate, -f   强制重建数据库"
        echo "  --help, -h           显示此帮助信息"
        echo ""
        echo "示例:"
        echo "  $0                    # 检查数据库状态"
        echo "  $0 --auto-fix         # 自动修复数据库结构"
        echo "  $0 --force-recreate    # 删除数据库重新开始"
        return 0
    fi

    # 强制重建
    if [ "$force_recreate" == true ]; then
        echo "==================================="
        echo "  强制重建数据库"
        echo "==================================="
        echo ""
        
        # 删除旧数据库
        if [ -f "$DATABASE_FILE" ]; then
            echo "  删除旧数据库文件..."
            rm -f "$DATABASE_FILE"
            echo "  ✓ 旧数据库已删除"
        fi
        
        # 删除备份
        if [ -f "${DATABASE_FILE}.backup" ]; then
            rm -f "${DATABASE_FILE}.backup"
            echo "  ✓ 备份已删除"
        fi
        
        echo ""
        echo "  ✓ 数据库已强制重建"
        echo "  程序启动时将自动创建新的数据库结构"
        return 0
    fi

    # 执行检查
    check_database_exists
    check_table_exists
    check_fields
    check_integrity

    # 显示诊断报告
    show_diagnostic_report

    # 自动修复
    if [ "$auto_fix" == true ]; then
        if [ "$FIELDS_MISSING" -gt 0 ]; then
            echo ""
            echo "==================================="
            echo "  自动修复模式"
            echo "==================================="
            echo ""
            
            # 执行更新
            if update_database; then
                echo ""
                echo "  ✓ 数据库结构自动修复完成"
                echo "  ✓ 程序现在可以正常启动"
                echo ""
                echo "  建议操作:"
                echo "  1. 运行程序: ./start.sh --gui"
                echo "  2. 扫描测试文件验证功能"
                echo "  3. 查看数据库记录"
                return 0
            else
                echo ""
                echo "  ✗ 自动修复失败"
                echo "  请手动执行以下操作:"
                echo "  1. 删除数据库: rm -f $DATABASE_FILE"
                echo "  2. 重启程序让其自动创建新数据库"
                return 1
            fi
        else
            echo ""
            echo "==================================="
            echo "  自动修复模式"
            echo "==================================="
            echo ""
            echo "  ✓ 数据库结构完整，无需修复"
            echo "  ✓ 程序可以正常启动"
            return 0
        fi
    fi

    # 交互模式
    if [ "$FIELDS_MISSING" -gt 0 ]; then
        echo ""
        echo "检测到数据库结构不完整，请选择操作:"
        echo "  [1] 更新数据库结构（推荐，保留数据）"
        echo "  [2] 删除数据库重新开始"
        echo "  [3] 取消操作"
        echo ""
        read -p "请选择 (1-3): " choice

        case $choice in
            1)
                update_database
                exit $?
                ;;
            2)
                delete_corrupted_database
                exit $?
                ;;
            3)
                echo "  操作已取消"
                exit 0
                ;;
            *)
                echo "  无效选择，退出"
                exit 1
                ;;
        esac
    else
        if [ "$DB_EXISTS" == false ] || [ "$TABLE_EXISTS" == false ]; then
            echo ""
            echo "  ✓ 数据库文件或表不存在"
            echo "  ✓ 程序启动时将自动创建新的数据库结构"
            echo "  ✓ 无需手动干预"
            exit 0
        else
            echo ""
            echo "  ✓ 数据库结构完整"
            echo "  ✓ 数据库完整性检查通过"
            echo "  ✓ 程序可以正常启动"
            exit 0
        fi
    fi
}

# 运行主程序
main