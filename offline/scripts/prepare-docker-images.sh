#!/bin/bash

# 准备Docker镜像脚本
# 在有网络的环境中运行此脚本，下载并保存Docker镜像

echo "=========================================="
echo "准备Docker镜像"
echo "=========================================="
echo ""

SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
OFFLINE_DIR="$(dirname "$PROJECT_DIR")/offline"

echo "1. 检查Docker..."
if ! command -v docker &> /dev/null; then
    echo "错误: Docker未安装，请先安装Docker"
    exit 1
fi
echo "✓ Docker已安装"

echo ""
echo "2. 拉取YOLO镜像..."
echo "镜像: ultralytics/ultralytics:latest"
docker pull ultralytics/ultralytics:latest

if [ $? -eq 0 ]; then
    echo "✓ YOLO镜像拉取成功"
else
    echo "✗ YOLO镜像拉取失败"
    exit 1
fi

echo ""
echo "3. 保存镜像为tar文件..."
mkdir -p "$OFFLINE_DIR/docker-images"
docker save ultralytics/ultralytics:latest -o "$OFFLINE_DIR/docker-images/ultralytics-ultralytics-latest.tar"

if [ -f "$OFFLINE_DIR/docker-images/ultralytics-ultralytics-latest.tar" ]; then
    IMG_SIZE=$(du -h "$OFFLINE_DIR/docker-images/ultralytics-ultralytics-latest.tar" 2>/dev/null | cut -f1)
    echo "✓ 镜像已保存 (大小: $IMG_SIZE)"
else
    echo "✗ 镜像保存失败"
    exit 1
fi

echo ""
echo "4. 验证镜像..."
docker images | grep ultralytics/ultralytics
echo ""

echo "=========================================="
echo "✓ Docker镜像准备完成！"
echo "=========================================="
echo ""
echo "镜像文件位置: $OFFLINE_DIR/docker-images/ultralytics-ultralytics-latest.tar"
echo ""
echo "在离线环境中加载镜像："
echo "  docker load -i docker-images/ultralytics-ultralytics-latest.tar"
echo ""

