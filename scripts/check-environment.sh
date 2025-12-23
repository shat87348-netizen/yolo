#!/bin/bash

# YOLO目标检测系统环境检查脚本
# 说明: 检查开发环境是否满足要求

echo "=========================================="
echo "YOLO目标检测系统 - 环境检查"
echo "=========================================="
echo ""

# 检查结果标志
ALL_PASSED=true

# 1. 检查Java环境
echo "1. 检查Java环境..."
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | head -n 1)
    echo "   ✓ Java已安装: $JAVA_VERSION"
    
    # 检查Java版本（需要JDK 17+）
    JAVA_MAJOR_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | awk -F '.' '{print $1}')
    if [ "$JAVA_MAJOR_VERSION" -ge 17 ]; then
        echo "   ✓ Java版本满足要求 (>= 17)"
    else
        echo "   ✗ Java版本过低，需要JDK 17或更高版本"
        ALL_PASSED=false
    fi
    
    # 检查JAVA_HOME
    if [ -n "$JAVA_HOME" ]; then
        echo "   ✓ JAVA_HOME已设置: $JAVA_HOME"
    else
        echo "   ⚠ JAVA_HOME未设置（可选，但建议设置）"
    fi
else
    echo "   ✗ Java未安装"
    ALL_PASSED=false
fi
echo ""

# 2. 检查Maven
echo "2. 检查Maven..."
if command -v mvn &> /dev/null; then
    MVN_VERSION=$(mvn -version | head -n 1)
    echo "   ✓ Maven已安装: $MVN_VERSION"
else
    echo "   ✗ Maven未安装"
    ALL_PASSED=false
fi
echo ""

# 3. 检查MySQL
echo "3. 检查MySQL..."
if command -v mysql &> /dev/null; then
    MYSQL_VERSION=$(mysql --version)
    echo "   ✓ MySQL客户端已安装: $MYSQL_VERSION"
    
    # 尝试连接MySQL（需要配置用户名和密码）
    if [ -n "$MYSQL_USER" ] && [ -n "$MYSQL_PASSWORD" ]; then
        if mysql -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" -e "SELECT 1" &> /dev/null; then
            echo "   ✓ MySQL连接成功"
        else
            echo "   ⚠ MySQL连接失败，请检查配置"
        fi
    else
        echo "   ⚠ 未配置MySQL连接信息（设置MYSQL_USER和MYSQL_PASSWORD环境变量）"
    fi
else
    echo "   ✗ MySQL客户端未安装"
    ALL_PASSED=false
fi
echo ""

# 4. 检查Docker
echo "4. 检查Docker..."
if command -v docker &> /dev/null; then
    DOCKER_VERSION=$(docker --version)
    echo "   ✓ Docker已安装: $DOCKER_VERSION"
    
    # 检查Docker服务是否运行
    if docker ps &> /dev/null; then
        echo "   ✓ Docker服务正在运行"
        
        # 检查YOLO镜像是否存在
        if docker images | grep -q "ultralytics/ultralytics"; then
            echo "   ✓ YOLO镜像已存在"
        else
            echo "   ⚠ YOLO镜像未拉取，运行: docker pull ultralytics/ultralytics:latest"
        fi
    else
        echo "   ✗ Docker服务未运行，请启动Docker"
        ALL_PASSED=false
    fi
else
    echo "   ✗ Docker未安装"
    ALL_PASSED=false
fi
echo ""

# 5. 检查文件存储目录
echo "5. 检查文件存储目录..."
STORAGE_ROOT="${STORAGE_ROOT:-/data/yolo-detection}"
if [ -d "$STORAGE_ROOT" ]; then
    echo "   ✓ 存储目录存在: $STORAGE_ROOT"
    
    # 检查子目录
    REQUIRED_DIRS=("data" "models" "configs" "results")
    for dir in "${REQUIRED_DIRS[@]}"; do
        if [ -d "$STORAGE_ROOT/$dir" ]; then
            echo "   ✓ 子目录存在: $dir"
        else
            echo "   ⚠ 子目录不存在: $dir"
        fi
    done
    
    # 检查权限
    if [ -w "$STORAGE_ROOT" ]; then
        echo "   ✓ 存储目录可写"
    else
        echo "   ✗ 存储目录不可写，请检查权限"
        ALL_PASSED=false
    fi
else
    echo "   ⚠ 存储目录不存在: $STORAGE_ROOT"
    echo "   运行脚本创建: ./scripts/setup-storage.sh"
fi
echo ""

# 6. 检查Git
echo "6. 检查Git..."
if command -v git &> /dev/null; then
    GIT_VERSION=$(git --version)
    echo "   ✓ Git已安装: $GIT_VERSION"
else
    echo "   ⚠ Git未安装（可选，但建议安装）"
fi
echo ""

# 总结
echo "=========================================="
if [ "$ALL_PASSED" = true ]; then
    echo "✓ 环境检查通过！可以开始开发。"
    exit 0
else
    echo "✗ 环境检查未完全通过，请解决上述问题。"
    exit 1
fi
echo "=========================================="

