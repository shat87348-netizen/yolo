#!/bin/bash

# YOLO目标检测系统构建脚本

echo "=========================================="
echo "YOLO目标检测系统 - 构建脚本"
echo "=========================================="
echo ""

# 检查Maven
if ! command -v mvn &> /dev/null; then
    echo "错误: 未找到Maven，请先安装Maven"
    exit 1
fi

# 清理并构建
echo "1. 清理项目..."
mvn clean

echo ""
echo "2. 编译项目..."
mvn compile -DskipTests

echo ""
echo "3. 运行测试..."
mvn test

echo ""
echo "4. 打包项目..."
mvn package -DskipTests

echo ""
echo "=========================================="
if [ -f "target/yolo-detection-system-1.0.0.jar" ]; then
    echo "✓ 构建成功！"
    echo "JAR文件位置: target/yolo-detection-system-1.0.0.jar"
else
    echo "✗ 构建失败！"
    exit 1
fi
echo "=========================================="

