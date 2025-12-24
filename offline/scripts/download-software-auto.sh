#!/bin/bash

# 自动下载软件安装包脚本
# 尝试从官方源下载软件安装包

echo "=========================================="
echo "自动下载软件安装包"
echo "=========================================="
echo ""

SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
OFFLINE_DIR="$(dirname "$SCRIPT_DIR")"

cd "$OFFLINE_DIR/software"

# 1. 下载JDK 17
echo "1. 下载JDK 17..."
if [ ! -f "jdk/OpenJDK17U-jdk_x64_windows_hotspot_17.0.13_11.msi" ]; then
    echo "  下载中..."
    curl -L -o "jdk/OpenJDK17U-jdk_x64_windows_hotspot_17.0.13_11.msi" \
        "https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.13%2B11/OpenJDK17U-jdk_x64_windows_hotspot_17.0.13_11.msi" \
        --progress-bar
    
    if [ -f "jdk/OpenJDK17U-jdk_x64_windows_hotspot_17.0.13_11.msi" ]; then
        SIZE=$(du -h "jdk/OpenJDK17U-jdk_x64_windows_hotspot_17.0.13_11.msi" | cut -f1)
        echo "  ✓ JDK下载完成 ($SIZE)"
    else
        echo "  ✗ JDK下载失败，请手动下载"
    fi
else
    echo "  ✓ JDK已存在"
fi

# 2. 下载Maven
echo ""
echo "2. 下载Maven 3.9.9..."
if [ ! -f "maven/apache-maven-3.9.9-bin.zip" ]; then
    echo "  下载中..."
    curl -L -o "maven/apache-maven-3.9.9-bin.zip" \
        "https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip" \
        --progress-bar
    
    if [ -f "maven/apache-maven-3.9.9-bin.zip" ]; then
        SIZE=$(du -h "maven/apache-maven-3.9.9-bin.zip" | cut -f1)
        echo "  ✓ Maven下载完成 ($SIZE)"
    else
        echo "  ✗ Maven下载失败，请手动下载"
    fi
else
    echo "  ✓ Maven已存在"
fi

# 3. MySQL需要手动下载（需要登录）
echo ""
echo "3. MySQL 8.0..."
echo "  ⚠️  MySQL需要手动下载（需要Oracle账号登录）"
echo "  下载地址: https://dev.mysql.com/downloads/mysql/"
echo "  保存到: mysql/mysql-installer-community-8.0.x.x.msi"

# 4. Docker Desktop需要手动下载
echo ""
echo "4. Docker Desktop..."
echo "  ⚠️  Docker Desktop需要手动下载"
echo "  下载地址: https://www.docker.com/products/docker-desktop/"
echo "  保存到: docker/Docker Desktop Installer.exe"

echo ""
echo "=========================================="
echo "下载完成！"
echo "=========================================="
echo ""
echo "已下载的文件："
ls -lh jdk/* maven/* 2>/dev/null | awk '{print "  " $9 " (" $5 ")"}'
echo ""
echo "需要手动下载："
echo "  • MySQL 8.0 → mysql/"
echo "  • Docker Desktop → docker/"
echo ""

