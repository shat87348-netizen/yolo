#!/bin/bash

# YOLO目标检测系统文件存储目录初始化脚本
# 说明: 创建项目所需的文件存储目录结构

# 配置存储根目录（可根据实际情况修改）
STORAGE_ROOT="${STORAGE_ROOT:-/data/yolo-detection}"

echo "=========================================="
echo "YOLO目标检测系统 - 文件存储目录初始化"
echo "=========================================="
echo "存储根目录: $STORAGE_ROOT"
echo ""

# 创建主目录
echo "创建主存储目录..."
mkdir -p "$STORAGE_ROOT"

# 创建子目录
echo "创建子目录..."
mkdir -p "$STORAGE_ROOT/data"          # 图片数据
mkdir -p "$STORAGE_ROOT/models"        # 模型文件
mkdir -p "$STORAGE_ROOT/configs"       # YAML配置
mkdir -p "$STORAGE_ROOT/results"       # 任务结果
mkdir -p "$STORAGE_ROOT/temp"          # 临时文件

# 设置目录权限（确保当前用户有读写权限）
echo "设置目录权限..."
chmod -R 755 "$STORAGE_ROOT"

# 创建.gitkeep文件（如果目录需要版本控制）
touch "$STORAGE_ROOT/data/.gitkeep"
touch "$STORAGE_ROOT/models/.gitkeep"
touch "$STORAGE_ROOT/configs/.gitkeep"
touch "$STORAGE_ROOT/results/.gitkeep"
touch "$STORAGE_ROOT/temp/.gitkeep"

echo ""
echo "目录结构创建完成:"
echo "$STORAGE_ROOT"
tree -L 2 "$STORAGE_ROOT" 2>/dev/null || find "$STORAGE_ROOT" -maxdepth 2 -type d | sed 's|[^/]*/| |g'

echo ""
echo "=========================================="
echo "初始化完成！"
echo "=========================================="
echo ""
echo "提示:"
echo "1. 如果存储目录不在 /data 下，请设置环境变量:"
echo "   export STORAGE_ROOT=/your/custom/path"
echo "2. 确保应用有读写权限"
echo "3. 在生产环境中，建议使用对象存储（如MinIO）"

