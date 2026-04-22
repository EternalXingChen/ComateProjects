#!/bin/bash

# 文件整理工具 v2 - 编译脚本（GUI版）

echo "==================================="
echo "  文件整理工具 v2 - 编译脚本"
echo "==================================="
echo ""

# 检查Java版本
JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
echo "Java版本: $JAVA_VERSION"

if [ "$JAVA_VERSION" -lt 11 ]; then
    echo "错误: 需要Java 11或更高版本"
    exit 1
fi

# 检查JavaFX
if ! command -v javafx &> /dev/null; then
    echo "警告: JavaFX可能未安装"
    echo "如果出现JavaFX相关错误，请安装JavaFX"
fi

# 编译参数
SRC_DIR="src/main/java"
RES_DIR="src/main/resources"
BUILD_DIR="build"
LIB_DIR="lib"

# 创建构建目录
mkdir -p "$BUILD_DIR"

echo ""
echo "编译Java源文件..."

# 查找所有Java文件
JAVA_FILES=$(find "$SRC_DIR" -name "*.java")

if [ -z "$JAVA_FILES" ]; then
    echo "错误: 没有找到Java源文件"
    exit 1
fi

# 编译所有Java文件
javac -d "$BUILD_DIR" \n      -sourcepath "$SRC_DIR" \n      -cp "$LIB_DIR/*" \n      --add-modules javafx.controls,javafx.fxml,javafx.graphics \n      $JAVA_FILES

if [ $? -eq 0 ]; then
    echo "✓ 编译成功"
else
    echo "✗ 编译失败"
    exit 1
fi

# 复制资源文件
echo ""
echo "复制资源文件..."
if [ -d "$RES_DIR" ]; then
    cp -r "$RES_DIR"/* "$BUILD_DIR/"
    echo "✓ 资源文件复制完成"
fi

echo ""
echo "==================================="
echo "  编译完成!"
echo "==================================="
echo ""
echo "运行程序（GUI版本）:"
echo "  ./run_gui.sh"
echo ""
echo "运行程序（命令行版本）:"
echo "  java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.Main <源目录>"
echo ""