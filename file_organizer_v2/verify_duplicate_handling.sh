#!/bin/bash

# 重复文件处理验证脚本

echo "==================================="
echo "  重复文件处理验证"
echo "==================================="
echo ""

# 1. 创建测试环境
echo "【1. 创建测试环境】"
rm -rf test_duplicates
mkdir -p test_duplicates/source test_duplicates/target

# 2. 创建重复文件
echo ""
echo "【2. 创建测试文件（含重复文件）】"
echo "这是内容1" > test_duplicates/source/short.txt
echo "这是内容1" > test_duplicates/source/long_name_file.txt
echo "这是内容2" > test_duplicates/source/unique.txt
echo "这是内容1" > test_duplicates/source/medium.txt
echo "这是内容1" > test_duplicates/source/very_long_name_file.txt
echo "这是内容3" > test_duplicates/source/another_unique.txt

echo "  ✓ 创建 6 个测试文件"
echo "    - 4 个重复文件 (内容相同: '这是内容1')"
echo "    - 2 个唯一文件"

# 3. 显示重复文件信息
echo ""
echo "【3. 重复文件信息】"
echo "  重复文件组 1 (内容: '这是内容1'):"
echo "    - short.txt (5个字符) - 应该移动 ✓"
echo "    - medium.txt (6个字符) - 应该保留"
echo "    - long_name_file.txt (16个字符) - 应该保留"
echo "    - very_long_name_file.txt (21个字符) - 应该保留"

# 4. 统计文件
echo ""
echo "【4. 文件统计】"
SOURCE_COUNT=$(find test_duplicates/source -type f | wc -l)
echo "  源目录文件数: $SOURCE_COUNT"
echo "  预期移动: 3 个文件"
echo "  预期保留: 3 个文件"

# 5. 启动GUI提示
echo ""
echo "【5. 测试步骤】"
echo "  1. 程序将自动启动"
echo "  2. 源目录选择: test_duplicates/source"
echo "  3. 目标目录选择: test_duplicates/target"
echo "  4. 点击'开始扫描'"
echo "  5. 验证扫描到 6 个文件"
echo "  6. 点击'移动文件'"
echo "  7. 查看重复文件处理对话框"
echo "  8. 确认移动"
echo "  9. 验证移动结果:"
echo "     - test_duplicates/target/ 中应该有 3 个文件"
echo "     - test_duplicates/source/ 中应该有 3 个文件（名称更长的重复文件）"
echo "     - 重复文件中名称最短的 'short.txt' 被移动"
echo "     - 其他重复文件保留在源目录"
echo ""
echo "  按回车键启动GUI进行测试..."
read

# 6. 启动GUI
echo ""
echo "正在启动GUI..."
java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.gui.FileOrganizerSwingGUI

# 7. 验证结果
echo ""
echo "==================================="
echo "  验证结果检查"
echo "==================================="
echo ""

echo "【文件分布检查】"
SOURCE_FILES=$(find test_duplicates/source -type f | wc -l)
TARGET_FILES=$(find test_duplicates/target -type f | wc -l)

echo "  源目录剩余文件: $SOURCE_FILES"
echo "  目标目录文件: $TARGET_FILES"

echo ""
echo "【源目录文件列表】"
ls -lh test_duplicates/source/

echo ""
echo "【目标目录文件列表】"
ls -lh test_duplicates/target/

echo ""
echo "【预期结果】"
echo "  源目录应该保留:"
echo "    - long_name_file.txt (名称较长)"
echo "    - medium.txt (名称较长)"
echo "    - very_long_name_file.txt (名称最长)"
echo ""
echo "  目标目录应该包含:"
echo "    - short.txt (名称最短的重复文件)"
echo "    - unique.txt (唯一文件)"
echo "    - another_unique.txt (唯一文件)"

echo ""
echo "【验证清单】"
echo "  [ ] 重复文件中名称最短的被移动到目标目录"
echo "  [ ] 重复文件中名称较长的保留在源目录"
echo "  [ ] 唯一文件被移动到目标目录"
echo "  [ ] 移动对话框正确显示重复文件处理信息"
echo "  [ ] 数据库中文件状态正确更新"

echo ""
echo "==================================="
echo "  验证完成!"
echo "==================================="
echo ""
echo "如需重新测试，请删除测试文件和数据库:"
echo "  rm -rf test_duplicates"
echo "  rm file_organizer.db"
echo ""
echo "然后重新运行此脚本"