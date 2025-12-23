FROM openjdk:17-jdk-slim

LABEL maintainer="YOLO Detection Team"
LABEL description="YOLO目标检测系统后端服务"

WORKDIR /app

# 复制jar包
COPY target/yolo-detection-system-1.0.0.jar app.jar

# 创建日志目录
RUN mkdir -p /var/log/yolo-detection

# 暴露端口
EXPOSE 8080

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 设置JVM参数
ENV JAVA_OPTS="-Xms512m -Xmx2048m -XX:+UseG1GC"

# 启动应用
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

