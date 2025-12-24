#!/bin/bash

# 准备项目源代码脚本
# 打包项目源代码，排除构建产物和临时文件

echo "=========================================="
echo "准备项目源代码"
echo "=========================================="
echo ""

SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
OFFLINE_DIR="$(dirname "$PROJECT_DIR")/offline"

cd "$PROJECT_DIR"

echo "1. 打包项目源代码..."
mkdir -p "$OFFLINE_DIR/project-source"

zip -r "$OFFLINE_DIR/project-source/yolo-detection-backend.zip" . \
    -x "target/*" \
    -x "logs/*" \
    -x "data/*" \
    -x ".git/*" \
    -x "site/*" \
    -x "*.log" \
    -x ".DS_Store" \
    -x "offline/*" \
    -x ".idea/*" \
    -x ".vscode/*" \
    -x "*.iml" \
    > /dev/null 2>&1

if [ -f "$OFFLINE_DIR/project-source/yolo-detection-backend.zip" ]; then
    ZIP_SIZE=$(du -h "$OFFLINE_DIR/project-source/yolo-detection-backend.zip" 2>/dev/null | cut -f1)
    echo "✓ 项目源代码已打包 (大小: $ZIP_SIZE)"
else
    echo "✗ 项目打包失败"
    exit 1
fi

echo ""
echo "2. 创建项目说明文件..."
cat > "$OFFLINE_DIR/project-source/README.txt" << 'EOF'
YOLO目标检测系统 - 项目源代码

解压说明：
1. 解压 yolo-detection-backend.zip 到目标目录
2. 按照 docs/windows-intranet-development.md 进行配置
3. 确保Maven依赖已准备到 maven-repository/

项目结构：
- src/         源代码目录
- docs/        文档目录
- scripts/     脚本目录
- pom.xml      Maven配置文件
- README.md    项目说明

详细文档请参考解压后的 docs/ 目录。
EOF
echo "✓ 说明文件已创建"

echo ""
echo "=========================================="
echo "✓ 项目源代码准备完成！"
echo "=========================================="
echo ""
echo "项目包位置: $OFFLINE_DIR/project-source/yolo-detection-backend.zip"
echo ""

