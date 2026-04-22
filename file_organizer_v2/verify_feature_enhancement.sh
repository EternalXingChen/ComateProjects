#!/bin/bash

# 功能完善验证脚本

echo "==================================="
echo "  功能完善验证"
echo "==================================="
echo ""

# 1. 检查编译状态
echo "【1. 检查编译状态】"
if [ -f "build/org/fileorganizer/gui/FileOrganizerSwingGUI.class" ]; then
    echo "  ✓ GUI类文件存在"
else
    echo "  ✗ GUI类文件不存在"
    echo "  正在编译..."
    ./build.sh
fi

# 2. 创建测试环境
echo ""
echo "【2. 创建测试环境】"
rm -rf test_features
mkdir -p test_features/source/test_files
mkdir -p test_features/target

# 3. 创建测试文件（含重复文件）
echo ""
echo "【3. 创建测试文件】"
echo "same content" > test_features/source/test_files/photo.jpg
echo "same content" > test_features/source/test_files/photo_long_name.jpg
echo "same content" > test_features/source/test_files/photo_very_long_name.jpg
echo "different content" > test_features/source/test_files/unique_photo.jpg
echo "same content" > test_features/source/test_files/document.pdf
echo "different content" > test_features/source/test_files/unique_document.pdf

echo "  ✓ 创建 6 个测试文件"
echo "    - 3 个重复图片文件 (相同内容)"
echo "    - 2 个唯一文件 (不同内容)"

# 4. 显示文件信息
echo ""
echo "【4. 测试文件信息】"
echo "  重复文件组 1 (图片):"
echo "    - photo.jpg (8个字符) - 最短名称 ✓"
echo "    - photo_long_name.jpg (23个字符) - 较长名称"
echo "    - photo_very_long_name.jpg (28个字符) - 最长名称"
echo ""
echo "  重复文件组 2 (文档):"
echo "    - document.pdf (12个字符) - 重复文件"
echo ""
echo "  唯一文件:"
echo "    - unique_photo.jpg"
echo "    - unique_document.pdf"

# 5. 启动GUI提示
echo ""
echo "【5. 功能验证步骤】"
echo "  1. 程序将自动启动"
echo "  2. 源目录选择: test_features/source"
echo "  3. 目标目录选择: test_features/target"
echo "  4. 点击'开始扫描'"
echo ""
echo "  【预期扫描结果】"
echo "    - 扫描到 5 个文件"
echo "    - 计算所有文件的MD5"
echo "    - 检测到 2 组重复文件"
echo ""
echo "  【预期数据库记录】"
echo "    - 重复数量字段显示正确的重复数"
echo "    - 重复信息字段显示重复文件列表"
echo "    - 是否最短字段标识名称最短的文件"
echo ""
echo "  【模糊查询测试】"
echo "    6. 在'文件名过滤'中输入: 'photo'"
echo "    7. 点击'查询'按钮"
echo "    8. 预期结果: 显示 3 个包含'photo'的文件"
echo ""
echo "    9. 在'文件名过滤'中输入: '.pdf'"
echo "    10. 点击'查询'按钮"
echo "    11. 预期结果: 显示 2 个包含'.pdf'的文件"
echo ""
echo "    12. 在'文件名过滤'中输入: 'unique'"
echo "    13. 点击'查询'按钮"
echo "    14. 预期结果: 显示 2 个包含'unique'的文件"
echo ""
echo "  【重复信息显示测试】"
echo "    15. 查看表格的'重复数量'和'重复信息'列"
echo "    16. 预期结果:"
echo "        - photo.jpg: 重复数量=3, 信息='重复(3)-最短名称'"
echo "        - photo_long_name.jpg: 重复数量=3, 信息='重复(3)-较长名称'"
echo "        - photo_very_long_name.jpg: 重复数量=3, 信息='重复(3)-最长名称'"
echo "        - document.pdf: 重复数量=1, 信息='重复(1)'"
echo "        - unique_photo.jpg: 重复数量=0, 信息=''"
echo "        - unique_document.pdf: 重复数量=0, 信息=''"
echo ""
echo "  按回车键启动GUI进行功能验证..."
read

# 6. 启动GUI
echo ""
echo "正在启动GUI..."
java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.gui.FileOrganizerSwingGUI

# 7. 验证结果检查
echo ""
echo "==================================="
echo "  功能验证结果检查"
echo "==================================="
echo ""

echo "【数据库检查】"
if [ -f "file_organizer.db" ]; then
    echo "  ✓ 数据库文件存在"
    DB_SIZE=$(ls -lh file_organizer.db | awk '{print $5}')
    echo "  数据库大小: $DB_SIZE"
    
    echo ""
    echo "【数据库表结构检查】"
    sqlite3 file_organizer.db ".schema" 2>/dev/null | grep -E "duplicate_count|duplicate_info|is_shortest"
    
    if sqlite3 file_organizer.db ".schema" 2>/dev/null | grep -q "duplicate_count"; then
        echo "  ✓ duplicate_count 字段存在"
    else
        echo "  ✗ duplicate_count 字段不存在"
    fi
    
    if sqlite3 file_organizer.db ".schema" 2>/dev/null | grep -q "duplicate_info"; then
        echo "  ✓ duplicate_info 字段存在"
    else
        echo "  ✗ duplicate_info 字段不存在"
    fi
    
    if sqlite3 file_organizer.db ".schema" 2>/dev/null | grep -q "is_shortest"; then
        echo "  ✓ is_shortest 字段存在"
    else
        echo "  ✗ is_shortest 字段不存在"
    fi
else
    echo "  ✗ 数据库文件不存在"
fi

echo ""
echo "【验证清单】"
echo "  [ ] 前后模糊查询正常工作"
echo "  [ ] 重复文件信息正确保存"
echo "  [ ] 表格显示完整的重复信息"
echo "  [ ] 数据库字段结构正确"
echo "  [ ] 名称长度比较正确"
echo "  [ ] 查询功能支持前后匹配"
echo ""
echo "==================================="
echo "  验证完成!"
echo "==================================="
echo ""
echo "如需重新测试，请删除数据库文件:"
echo "  rm file_organizer.db"
echo ""
echo "并重新运行此脚本"