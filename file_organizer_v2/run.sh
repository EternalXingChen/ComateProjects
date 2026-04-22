#!/bin/bash

# 文件整理工具 v2 - 运行脚本

echo "==================================="
echo "  文件整理工具 v2 - 运行脚本"
echo "==================================="
echo ""

# 检查是否提供了源目录参数
if [ -z "$1" ]; then
    echo "使用方法: ./run.sh <源目录>"
    echo ""
    echo "示例:"
    echo "  ./run.sh /path/to/source/directory"
    echo ""
    exit 1
fi

# 检查源目录是否存在
if [ ! -d "$1" ]; then
    echo "错误: 源目录不存在: $1"
    exit 1
fi

# 检查SQLite JDBC驱动
if [ ! -f "lib/sqlite-jdbc.jar" ]; then
    echo "错误: SQLite JDBC驱动未找到"
    echo "正在下载SQLite JDBC驱动..."
    mkdir -p lib
    cd lib
    curl -L -o sqlite-jdbc.jar https://github.com/xerial/sqlite-jdbc/releases/download/3.42.0.0/sqlite-jdbc-3.42.0.0.jar
    cd ..
fi

# 检查编译文件
if [ ! -d "build" ] || [ ! -f "build/org/fileorganizer/Main.class" ]; then
    echo "编译文件不存在，正在编译..."
    ./build.sh
fi

# 运行程序
echo "扫描目录: $1"
echo ""
java -cp build:lib/sqlite-jdbc.jar org.fileorganizer.Main "$1"

echo ""
echo "==================================="
echo "  运行完成!"
echo "==================================="