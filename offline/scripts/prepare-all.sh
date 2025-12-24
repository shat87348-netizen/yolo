#!/bin/bash

# 准备所有离线资源脚本
# 一键准备所有离线开发所需的资源

echo "=========================================="
echo "准备所有离线资源"
echo "=========================================="
echo ""

SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
OFFLINE_DIR="$(dirname "$PROJECT_DIR")/offline"

echo "本脚本将准备以下资源："
echo "  1. Maven依赖"
echo "  2. Docker镜像"
echo "  3. 项目源代码"
echo ""
echo "注意: 软件安装包需要手动下载"
echo ""

read -p "是否继续? (y/n) " -n 1 -r
echo
if [[ ! $REPLY =~ ^[Yy]$ ]]; then
    echo "已取消"
    exit 1
fi

echo ""
echo "=========================================="
echo "步骤1: 准备Maven依赖"
echo "=========================================="
"$SCRIPT_DIR/prepare-maven-dependencies.sh"

echo ""
echo "=========================================="
echo "步骤2: 准备Docker镜像"
echo "=========================================="
if command -v docker &> /dev/null; then
    "$SCRIPT_DIR/prepare-docker-images.sh"
else
    echo "⚠ Docker未安装，跳过Docker镜像准备"
fi

echo ""
echo "=========================================="
echo "步骤3: 准备项目源代码"
echo "=========================================="
"$SCRIPT_DIR/prepare-project-source.sh"

echo ""
echo "=========================================="
echo "步骤4: 显示软件下载指南"
echo "=========================================="
"$SCRIPT_DIR/download-software.sh"

echo ""
echo "=========================================="
echo "✅ 离线资源准备完成！"
echo "=========================================="
echo ""
echo "资源统计："
if [ -d "$OFFLINE_DIR/maven-repository" ]; then
    REPO_SIZE=$(du -sh "$OFFLINE_DIR/maven-repository" 2>/dev/null | cut -f1)
    echo "  Maven仓库: $REPO_SIZE"
fi
if [ -f "$OFFLINE_DIR/project-source/yolo-detection-backend.zip" ]; then
    ZIP_SIZE=$(du -h "$OFFLINE_DIR/project-source/yolo-detection-backend.zip" 2>/dev/null | cut -f1)
    echo "  项目源码: $ZIP_SIZE"
fi
if [ -f "$OFFLINE_DIR/docker-images/ultralytics-ultralytics-latest.tar" ]; then
    IMG_SIZE=$(du -h "$OFFLINE_DIR/docker-images/ultralytics-ultralytics-latest.tar" 2>/dev/null | cut -f1)
    echo "  Docker镜像: $IMG_SIZE"
fi
echo ""
echo "下一步："
echo "  1. 手动下载软件安装包到 software/ 目录"
echo "  2. 将整个 offline/ 目录复制到Windows机器"
echo "  3. 按照 docs/windows-intranet-development.md 进行部署"
echo ""

