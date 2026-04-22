#!/bin/bash

# 文件列表问题修复验证脚本

echo "==================================="
echo "  文件列表问题修复验证"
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
rm -rf test_verify
mkdir -p test_verify/source test_verify/target

echo "  ✓ 创建测试目录完成"

# 3. 创建测试文件
echo ""
echo "【3. 创建测试文件】"
echo "content1" > test_verify/source/file1.txt
echo "content2" > test_verify/source/file2.txt
echo "content3" > test_verify/source/file3.txt
echo "content4" > test_verify/source/file4.txt
echo "content1" > test_verify/source/file1_copy.txt  # 重复文件

echo "  ✓ 创建 5 个测试文件（含1个重复）"

# 4. 统计文件
echo ""
echo "【4. 文件统计】"
FILE_COUNT=$(find test_verify/source -type f | wc -l)
echo "  源目录文件数: $FILE_COUNT"
echo "  预期记录数: 5"  # 包括重复文件

# 5. 启动GUI提示
echo ""
echo "【5. GUI测试步骤】"
echo "  1. 程序将自动启动"
echo "  2. 源目录选择: test_verify/source"
echo "  3. 目标目录选择: test_verify/target"
echo "  4. 点击'开始扫描'"
echo "  5. 验证表格记录数: 应该是 5（不是10）"
echo "  6. 验证ID列: 应该正确递增（1,2,3,4,5）"
echo "  7. 右键点击一个记录，选择'编辑记录'"
echo "  8. 修改文件名，点击确定，验证更新成功"
echo "  9. 右键点击另一个记录，选择'删除记录'"
echo "  10. 确认删除，验证记录已从表格中移除"
echo "  11. 选择未移动的记录，点击'移动文件'"
echo "  12. 验证文件成功移动，没有异常"
echo "  13. 查看test_verify/target目录下的文件"
echo ""
echo "  按回车键启动GUI..."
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

echo "【文件检查】"
SOURCE_FILES=$(find test_verify/source -type f | wc -l)
TARGET_FILES=$(find test_verify/target -type f | wc -l)

echo "  源目录剩余文件: $SOURCE_FILES"
echo "  目标目录文件: $TARGET_FILES"

echo ""
echo "【数据库检查】"
if [ -f "file_organizer.db" ]; then
    echo "  ✓ 数据库文件存在"
    DB_SIZE=$(ls -lh file_organizer.db | awk '{print $5}')
    echo "  数据库大小: $DB_SIZE"
else
    echo "  ✗ 数据库文件不存在"
fi

echo ""
echo "【验证清单】"
echo "  [ ] ID正确递增且不重复"
echo "  [ ] 表格显示5条记录（不是10条）"
echo "  [ ] 右键菜单包含'编辑记录'和'删除记录'"
echo "  [ ] 编辑记录功能正常工作"
echo "  [ ] 删除记录功能正常工作"
echo "  [ ] 文件移动没有出现NoSuchFileException异常"
echo "  [ ] 移动后表格状态更新为'已移动'"
echo "  [ ] 目标目录中文件按类型分类存储"

echo ""
echo "==================================="
echo "  验证完成!"
echo "==================================="
echo ""
echo "如需重新测试，请删除数据库文件:"
echo "  rm file_organizer.db"
echo ""
echo "并重新运行此脚本"