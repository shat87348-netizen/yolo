#!/bin/bash

# YOLO目标检测系统启动脚本

# 获取脚本所在目录
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

# 默认配置
JAR_FILE="${PROJECT_DIR}/target/yolo-detection-system-1.0.0.jar"
PROFILE="${SPRING_PROFILES_ACTIVE:-dev}"
CONFIG_FILE="${PROJECT_DIR}/src/main/resources/application-${PROFILE}.yml"

# 检查JAR文件是否存在
if [ ! -f "$JAR_FILE" ]; then
    echo "错误: JAR文件不存在: $JAR_FILE"
    echo "请先运行: mvn clean package"
    exit 1
fi

# 检查Java环境
if ! command -v java &> /dev/null; then
    echo "错误: 未找到Java，请先安装JDK 17+"
    exit 1
fi

# 设置JVM参数
JAVA_OPTS="${JAVA_OPTS:--Xms512m -Xmx2048m -XX:+UseG1GC}"

# 启动应用
echo "启动YOLO目标检测系统..."
echo "配置文件: $CONFIG_FILE"
echo "JVM参数: $JAVA_OPTS"
echo ""

java $JAVA_OPTS \
  -jar "$JAR_FILE" \
  --spring.profiles.active="$PROFILE" \
  --spring.config.location="classpath:/application.yml,file:$CONFIG_FILE"

