#!/bin/bash

# 下载软件安装包脚本
# 此脚本提供下载链接和说明，需要手动下载

echo "=========================================="
echo "软件下载指南"
echo "=========================================="
echo ""

SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
OFFLINE_DIR="$(dirname "$SCRIPT_DIR")"

echo "本脚本提供软件下载链接和说明"
echo "由于需要手动下载，请按照以下步骤操作："
echo ""

echo "1. JDK 17"
echo "   下载地址: https://adoptium.net/temurin/releases/?version=17"
echo "   选择: Windows x64, JDK, .msi"
echo "   文件名: OpenJDK17U-jdk_x64_windows_hotspot_17.x.x_x.msi"
echo "   保存到: $OFFLINE_DIR/software/jdk/"
echo ""

echo "2. Maven 3.9.x"
echo "   下载地址: https://maven.apache.org/download.cgi"
echo "   选择: Binary zip archive"
echo "   文件名: apache-maven-3.9.x-bin.zip"
echo "   保存到: $OFFLINE_DIR/software/maven/"
echo ""

echo "3. MySQL 8.0"
echo "   下载地址: https://dev.mysql.com/downloads/mysql/"
echo "   选择: Windows (x86, 64-bit), MSI Installer"
echo "   文件名: mysql-installer-community-8.0.x.x.msi"
echo "   保存到: $OFFLINE_DIR/software/mysql/"
echo ""

echo "4. Docker Desktop (可选)"
echo "   下载地址: https://www.docker.com/products/docker-desktop/"
echo "   文件名: Docker Desktop Installer.exe"
echo "   保存到: $OFFLINE_DIR/software/docker/"
echo "   注意: 需要Windows 10 Pro/Enterprise/Education"
echo ""

echo "创建目录..."
mkdir -p "$OFFLINE_DIR/software"/{jdk,maven,mysql,docker}

echo "✓ 目录已创建"
echo ""
echo "请手动下载上述软件到对应目录"
echo "详细说明请参考: $OFFLINE_DIR/README.md"
echo ""

