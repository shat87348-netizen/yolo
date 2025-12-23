#!/bin/bash

# YOLO目标检测系统 - 构建文档站点

echo "=========================================="
echo "YOLO目标检测系统 - 构建文档站点"
echo "=========================================="
echo ""

# 检查MkDocs是否安装
if ! python3 -m mkdocs --version &> /dev/null; then
    echo "错误: MkDocs未安装，请先运行: ./scripts/setup-docs.sh"
    exit 1
fi

# 获取脚本所在目录
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

cd "$PROJECT_DIR"

echo "构建文档站点..."
python3 -m mkdocs build

if [ $? -eq 0 ]; then
    echo ""
    echo "=========================================="
    echo "✓ 文档站点构建成功！"
    echo "=========================================="
    echo ""
    echo "构建输出目录: site/"
    echo "可以部署到静态网站托管服务（如GitHub Pages）"
    echo ""
else
    echo ""
    echo "=========================================="
    echo "✗ 文档站点构建失败！"
    echo "=========================================="
    exit 1
fi

