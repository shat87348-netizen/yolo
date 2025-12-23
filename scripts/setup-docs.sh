#!/bin/bash

# YOLO目标检测系统 - 文档工具安装脚本

echo "=========================================="
echo "YOLO目标检测系统 - 文档工具安装"
echo "=========================================="
echo ""

# 检查Python3
if ! command -v python3 &> /dev/null; then
    echo "错误: 未找到Python3，请先安装Python 3.8+"
    exit 1
fi

PYTHON_VERSION=$(python3 --version | awk '{print $2}')
echo "✓ Python版本: $PYTHON_VERSION"

# 检查pip
if ! command -v pip3 &> /dev/null; then
    echo "错误: 未找到pip3，请先安装pip"
    exit 1
fi

echo "✓ pip已安装"

# 安装MkDocs和依赖
echo ""
echo "1. 安装MkDocs和依赖..."
pip3 install -r requirements-docs.txt

if [ $? -eq 0 ]; then
    echo "✓ MkDocs安装成功"
else
    echo "✗ MkDocs安装失败"
    exit 1
fi

# 验证安装
echo ""
echo "2. 验证安装..."
python3 -m mkdocs --version

if [ $? -eq 0 ]; then
    echo "✓ MkDocs验证成功"
else
    echo "✗ MkDocs验证失败"
    exit 1
fi

echo ""
echo "=========================================="
echo "✓ 文档工具安装完成！"
echo "=========================================="
echo ""
echo "使用方法："
echo "  1. 启动文档服务器: mkdocs serve"
echo "  2. 构建静态站点: mkdocs build"
echo "  3. 访问文档: http://localhost:8000"
echo ""

