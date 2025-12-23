#!/bin/bash

# YOLO目标检测系统 - 数据库初始化脚本

echo "=========================================="
echo "YOLO目标检测系统 - 数据库初始化"
echo "=========================================="
echo ""

# 检查MySQL是否运行
if ! pgrep -x "mysqld" > /dev/null; then
    echo "错误: MySQL服务未运行，请先启动MySQL"
    exit 1
fi

# 提示输入MySQL密码
read -sp "请输入MySQL root密码（如果没有密码直接回车）: " MYSQL_PASSWORD
echo ""

# 创建数据库
echo "1. 创建数据库..."
if [ -z "$MYSQL_PASSWORD" ]; then
    mysql -u root -e "CREATE DATABASE IF NOT EXISTS yolo_detection CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;" 2>&1
else
    mysql -u root -p"$MYSQL_PASSWORD" -e "CREATE DATABASE IF NOT EXISTS yolo_detection CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;" 2>&1
fi

if [ $? -eq 0 ]; then
    echo "✓ 数据库创建成功"
else
    echo "✗ 数据库创建失败，请检查MySQL密码"
    exit 1
fi

# 初始化表结构
echo ""
echo "2. 初始化表结构..."
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"

if [ -z "$MYSQL_PASSWORD" ]; then
    mysql -u root yolo_detection < "$SCRIPT_DIR/init-database.sql" 2>&1
else
    mysql -u root -p"$MYSQL_PASSWORD" yolo_detection < "$SCRIPT_DIR/init-database.sql" 2>&1
fi

if [ $? -eq 0 ]; then
    echo "✓ 表结构初始化成功"
else
    echo "✗ 表结构初始化失败"
    exit 1
fi

# 验证
echo ""
echo "3. 验证数据库..."
if [ -z "$MYSQL_PASSWORD" ]; then
    TABLE_COUNT=$(mysql -u root yolo_detection -e "SHOW TABLES;" 2>/dev/null | wc -l)
else
    TABLE_COUNT=$(mysql -u root -p"$MYSQL_PASSWORD" yolo_detection -e "SHOW TABLES;" 2>/dev/null | wc -l)
fi

if [ $TABLE_COUNT -gt 0 ]; then
    echo "✓ 数据库验证成功，共 $((TABLE_COUNT-1)) 个表"
else
    echo "⚠ 警告: 未检测到表，请检查初始化脚本"
fi

echo ""
echo "=========================================="
echo "✓ 数据库初始化完成！"
echo "=========================================="

