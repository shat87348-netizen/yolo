#!/bin/bash

# YOLO目标检测系统Docker环境设置脚本
# 说明: 拉取必要的Docker镜像并测试Docker环境

echo "=========================================="
echo "YOLO目标检测系统 - Docker环境设置"
echo "=========================================="
echo ""

# 检查Docker是否运行
if ! docker ps &> /dev/null; then
    echo "错误: Docker服务未运行，请先启动Docker"
    exit 1
fi

echo "1. 检查Docker连接..."
docker info > /dev/null 2>&1
if [ $? -eq 0 ]; then
    echo "   ✓ Docker连接正常"
else
    echo "   ✗ Docker连接失败"
    exit 1
fi
echo ""

# 拉取YOLO镜像
echo "2. 拉取YOLO镜像..."
echo "   正在拉取 ultralytics/ultralytics:latest（这可能需要一些时间）..."
docker pull ultralytics/ultralytics:latest

if [ $? -eq 0 ]; then
    echo "   ✓ YOLO镜像拉取成功"
else
    echo "   ✗ YOLO镜像拉取失败"
    exit 1
fi
echo ""

# 显示已安装的镜像
echo "3. 已安装的YOLO相关镜像:"
docker images | grep -E "REPOSITORY|ultralytics" || echo "   无相关镜像"
echo ""

# 测试运行容器（可选）
echo "4. 测试运行容器..."
echo "   创建测试容器..."
TEST_CONTAINER_ID=$(docker run -d --rm ultralytics/ultralytics:latest sleep 10 2>&1)

if [ $? -eq 0 ]; then
    echo "   ✓ 测试容器创建成功"
    echo "   容器ID: $TEST_CONTAINER_ID"
    
    # 等待容器自动删除
    sleep 2
    echo "   ✓ 容器测试完成"
else
    echo "   ⚠ 容器测试失败: $TEST_CONTAINER_ID"
fi
echo ""

echo "=========================================="
echo "Docker环境设置完成！"
echo "=========================================="
echo ""
echo "提示:"
echo "1. 确保Docker有足够的磁盘空间"
echo "2. 在生产环境中，建议使用私有镜像仓库"
echo "3. 定期更新镜像: docker pull ultralytics/ultralytics:latest"
echo "4. 也可以使用其他YOLO版本: ultralytics/yolov5:latest"

