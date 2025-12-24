#!/bin/bash

# 准备Maven依赖脚本
# 在有网络的环境中运行此脚本，下载所有Maven依赖到本地仓库

echo "=========================================="
echo "准备Maven依赖"
echo "=========================================="
echo ""

SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
OFFLINE_DIR="$PROJECT_DIR"
PROJECT_ROOT="$(dirname "$PROJECT_DIR")"

cd "$PROJECT_ROOT"

echo "1. 检查Maven..."
if ! command -v mvn &> /dev/null; then
    echo "错误: Maven未安装，请先安装Maven"
    exit 1
fi
echo "✓ Maven已安装"

echo ""
echo "2. 下载所有Maven依赖..."
echo "这可能需要几分钟时间..."
mvn dependency:go-offline -DskipTests

if [ $? -eq 0 ]; then
    echo "✓ Maven依赖下载完成"
else
    echo "✗ Maven依赖下载失败"
    exit 1
fi

echo ""
echo "3. 复制Maven本地仓库..."
if [ -d "$HOME/.m2/repository" ]; then
    echo "复制仓库到: $OFFLINE_DIR/maven-repository/"
    mkdir -p "$OFFLINE_DIR/maven-repository"
    cp -r "$HOME/.m2/repository"/* "$OFFLINE_DIR/maven-repository/" 2>/dev/null
    
    REPO_SIZE=$(du -sh "$OFFLINE_DIR/maven-repository" 2>/dev/null | cut -f1)
    echo "✓ Maven仓库已复制 (大小: $REPO_SIZE)"
else
    echo "⚠ Maven本地仓库不存在: $HOME/.m2/repository"
    exit 1
fi

echo ""
echo "4. 生成依赖树..."
mvn dependency:tree > "$OFFLINE_DIR/maven-dependencies.txt" 2>&1
echo "✓ 依赖树已保存到: maven-dependencies.txt"

echo ""
echo "=========================================="
echo "✓ Maven依赖准备完成！"
echo "=========================================="
echo ""
echo "Maven仓库位置: $OFFLINE_DIR/maven-repository/"
echo "依赖树文件: $OFFLINE_DIR/maven-dependencies.txt"
echo ""

