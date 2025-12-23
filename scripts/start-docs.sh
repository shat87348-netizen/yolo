#!/bin/bash

# YOLO目标检测系统 - 启动文档服务器

echo "=========================================="
echo "YOLO目标检测系统 - 文档服务器"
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

echo "启动MkDocs文档服务器..."
echo "访问地址: http://localhost:8000"
echo ""
echo "按 Ctrl+C 停止服务器"
echo "=========================================="
echo ""

# 启动MkDocs服务器
python3 -m mkdocs serve --dev-addr=127.0.0.1:8000

