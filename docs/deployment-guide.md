# YOLO目标检测系统 - 部署指南

## 📋 目录

1. [环境要求](#环境要求)
2. [开发环境部署](#开发环境部署)
3. [生产环境部署](#生产环境部署)
4. [Docker部署](#docker部署)
5. [验证部署](#验证部署)
6. [故障排除](#故障排除)

---

## 环境要求

### 最低配置
- **CPU**: 2核心
- **内存**: 4GB
- **磁盘**: 50GB（用于存储数据和模型）
- **操作系统**: Linux/macOS/Windows

### 推荐配置
- **CPU**: 4核心+
- **内存**: 8GB+
- **磁盘**: 100GB+（SSD推荐）
- **操作系统**: Linux（Ubuntu 20.04+ / CentOS 7+）

### 软件要求
- **JDK**: 17或更高版本
- **Maven**: 3.6+
- **MySQL**: 8.0+
- **Docker**: 20.10+（用于执行YOLO任务）
- **Git**: 2.0+（可选）

---

## 开发环境部署

### 步骤1：克隆项目
```bash
git clone <repository-url>
cd backend
```

### 步骤2：环境准备
```bash
# 检查环境
./scripts/check-environment.sh

# 初始化数据库
mysql -u root -p < scripts/init-database.sql

# 创建存储目录
./scripts/setup-storage.sh

# 设置Docker环境
./scripts/setup-docker.sh
```

### 步骤3：配置应用
编辑 `src/main/resources/application-dev.yml`:
```yaml
spring:
  datasource:
    username: root
    password: your_password

storage:
  local:
    base-path: ./data
```

### 步骤4：编译和运行
```bash
# 编译项目
mvn clean package -DskipTests

# 运行应用
mvn spring-boot:run

# 或使用jar包运行
java -jar target/yolo-detection-system-1.0.0.jar --spring.profiles.active=dev
```

### 步骤5：验证部署
1. 访问Swagger UI: http://localhost:8080/swagger-ui.html
2. 访问API文档: http://localhost:8080/api-docs
3. 测试健康检查: http://localhost:8080/actuator/health（如果配置了Actuator）

---

## 生产环境部署

### 步骤1：服务器准备

#### 1.1 安装Java
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install openjdk-17-jdk

# CentOS/RHEL
sudo yum install java-17-openjdk-devel

# 验证安装
java -version
```

#### 1.2 安装MySQL
```bash
# Ubuntu/Debian
sudo apt install mysql-server
sudo systemctl start mysql
sudo systemctl enable mysql

# CentOS/RHEL
sudo yum install mysql-server
sudo systemctl start mysqld
sudo systemctl enable mysqld
```

#### 1.3 安装Docker
```bash
# 使用官方脚本安装
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh
sudo systemctl start docker
sudo systemctl enable docker
```

### 步骤2：数据库配置

#### 2.1 创建数据库和用户
```bash
mysql -u root -p
```

```sql
CREATE DATABASE yolo_detection CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'yolo_user'@'localhost' IDENTIFIED BY 'strong_password';
GRANT ALL PRIVILEGES ON yolo_detection.* TO 'yolo_user'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

#### 2.2 初始化数据库
```bash
mysql -u yolo_user -p yolo_detection < scripts/init-database.sql
```

### 步骤3：应用配置

#### 3.1 创建应用用户
```bash
sudo useradd -m -s /bin/bash yoloapp
sudo mkdir -p /opt/yolo-detection
sudo chown yoloapp:yoloapp /opt/yolo-detection
```

#### 3.2 创建存储目录
```bash
sudo mkdir -p /data/yolo-detection/{data,models,configs,results,temp}
sudo chown -R yoloapp:yoloapp /data/yolo-detection
sudo chmod -R 755 /data/yolo-detection
```

#### 3.3 配置文件
创建 `/opt/yolo-detection/application-prod.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/yolo_detection?useUnicode=true&characterEncoding=utf8&useSSL=true&serverTimezone=Asia/Shanghai
    username: ${DB_USER:yolo_user}
    password: ${DB_PASSWORD}

storage:
  local:
    base-path: /data/yolo-detection

docker:
  host: unix:///var/run/docker.sock

logging:
  file:
    name: /var/log/yolo-detection/application.log
```

### 步骤4：部署应用

#### 4.1 构建应用
```bash
mvn clean package -DskipTests
```

#### 4.2 复制文件
```bash
sudo cp target/yolo-detection-system-1.0.0.jar /opt/yolo-detection/
sudo cp src/main/resources/application-prod.yml /opt/yolo-detection/
```

#### 4.3 创建启动脚本
创建 `/opt/yolo-detection/start.sh`:
```bash
#!/bin/bash
cd /opt/yolo-detection
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
export DB_PASSWORD=your_password
java -jar yolo-detection-system-1.0.0.jar \
  --spring.profiles.active=prod \
  --spring.config.location=classpath:/application.yml,file:./application-prod.yml
```

```bash
chmod +x /opt/yolo-detection/start.sh
```

#### 4.4 创建systemd服务
创建 `/etc/systemd/system/yolo-detection.service`:
```ini
[Unit]
Description=YOLO Detection System
After=network.target mysql.service docker.service

[Service]
Type=simple
User=yoloapp
WorkingDirectory=/opt/yolo-detection
ExecStart=/opt/yolo-detection/start.sh
Restart=always
RestartSec=10
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
```

启动服务:
```bash
sudo systemctl daemon-reload
sudo systemctl enable yolo-detection
sudo systemctl start yolo-detection
sudo systemctl status yolo-detection
```

---

## Docker部署

### 步骤1：创建Dockerfile

创建 `Dockerfile`:
```dockerfile
FROM openjdk:17-jdk-slim

WORKDIR /app

# 复制jar包
COPY target/yolo-detection-system-1.0.0.jar app.jar

# 暴露端口
EXPOSE 8080

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 启动应用
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### 步骤2：创建docker-compose.yml

创建 `docker-compose.yml`:
```yaml
version: '3.8'

services:
  app:
    build: .
    container_name: yolo-detection-app
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - DB_HOST=mysql
      - DB_USER=yolo_user
      - DB_PASSWORD=${DB_PASSWORD}
      - DOCKER_HOST=unix:///var/run/docker.sock
    volumes:
      - /var/run/docker.sock:/var/run/docker.sock
      - ./data:/data
      - ./logs:/var/log/yolo-detection
    depends_on:
      - mysql
    restart: unless-stopped
    networks:
      - yolo-network

  mysql:
    image: mysql:8.0
    container_name: yolo-detection-mysql
    environment:
      - MYSQL_ROOT_PASSWORD=${MYSQL_ROOT_PASSWORD}
      - MYSQL_DATABASE=yolo_detection
      - MYSQL_USER=yolo_user
      - MYSQL_PASSWORD=${MYSQL_PASSWORD}
    volumes:
      - mysql-data:/var/lib/mysql
      - ./scripts/init-database.sql:/docker-entrypoint-initdb.d/init.sql
    ports:
      - "3306:3306"
    restart: unless-stopped
    networks:
      - yolo-network

volumes:
  mysql-data:

networks:
  yolo-network:
    driver: bridge
```

### 步骤3：创建.env文件

创建 `.env`:
```env
DB_PASSWORD=your_password
MYSQL_ROOT_PASSWORD=root_password
MYSQL_PASSWORD=your_password
```

### 步骤4：构建和启动

```bash
# 构建镜像
docker-compose build

# 启动服务
docker-compose up -d

# 查看日志
docker-compose logs -f app

# 停止服务
docker-compose down
```

---

## 验证部署

### 1. 检查服务状态
```bash
# 检查应用日志
tail -f /var/log/yolo-detection/application.log

# 检查systemd服务
sudo systemctl status yolo-detection

# 检查Docker容器
docker ps
```

### 2. 测试API
```bash
# 健康检查
curl http://localhost:8080/swagger-ui.html

# 测试API
curl http://localhost:8080/api/data
```

### 3. 访问Swagger UI
打开浏览器访问: http://your-server-ip:8080/swagger-ui.html

---

## 故障排除

### 问题1：应用无法启动

**检查项**:
1. Java版本是否正确（需要JDK 17+）
2. 数据库连接是否正常
3. 端口8080是否被占用
4. 日志文件中的错误信息

**解决方案**:
```bash
# 检查Java版本
java -version

# 检查端口占用
netstat -tulpn | grep 8080

# 查看日志
tail -f /var/log/yolo-detection/application.log
```

### 问题2：Docker连接失败

**检查项**:
1. Docker服务是否运行
2. Docker Socket权限
3. 用户是否在docker组中

**解决方案**:
```bash
# 检查Docker服务
sudo systemctl status docker

# 添加用户到docker组
sudo usermod -aG docker yoloapp

# 检查权限
ls -la /var/run/docker.sock
```

### 问题3：数据库连接失败

**检查项**:
1. MySQL服务是否运行
2. 数据库用户和密码是否正确
3. 防火墙设置

**解决方案**:
```bash
# 检查MySQL服务
sudo systemctl status mysql

# 测试连接
mysql -u yolo_user -p yolo_detection

# 检查防火墙
sudo ufw status
```

### 问题4：文件上传失败

**检查项**:
1. 存储目录权限
2. 磁盘空间
3. 文件大小限制

**解决方案**:
```bash
# 检查权限
ls -la /data/yolo-detection

# 检查磁盘空间
df -h

# 修改权限
sudo chown -R yoloapp:yoloapp /data/yolo-detection
sudo chmod -R 755 /data/yolo-detection
```

---

## 性能调优

### JVM参数优化
```bash
java -Xms2g -Xmx4g \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -jar yolo-detection-system-1.0.0.jar
```

### 数据库优化
```sql
-- 添加索引
ALTER TABLE detection_task ADD INDEX idx_status_create_time (status, create_time);
ALTER TABLE training_data ADD INDEX idx_status_upload_time (status, upload_time);
```

### Docker优化
```yaml
# 限制容器资源
deploy:
  resources:
    limits:
      cpus: '2'
      memory: 4G
    reservations:
      cpus: '1'
      memory: 2G
```

---

## 监控建议

1. **应用监控**: 集成Spring Boot Actuator
2. **日志监控**: 使用ELK Stack
3. **性能监控**: 使用Prometheus + Grafana
4. **容器监控**: 使用Docker Stats或cAdvisor

---

## 备份和恢复

### 数据库备份
```bash
# 备份
mysqldump -u yolo_user -p yolo_detection > backup_$(date +%Y%m%d).sql

# 恢复
mysql -u yolo_user -p yolo_detection < backup_20241223.sql
```

### 文件备份
```bash
# 备份存储目录
tar -czf data_backup_$(date +%Y%m%d).tar.gz /data/yolo-detection
```

---

**最后更新**: 2024年12月

