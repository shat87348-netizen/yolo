# 快速启动指南

## 🚀 启动步骤

### 1. 初始化数据库

**方式1：使用初始化脚本（推荐）**
```bash
./scripts/init-db.sh
```
脚本会提示您输入MySQL root密码。

**方式2：手动创建数据库**
```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS yolo_detection CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 初始化表结构
mysql -u root -p yolo_detection < scripts/init-database.sql
```

### 2. 配置数据库密码（可选）

如果您的MySQL密码不是默认的`password`，可以设置环境变量：
```bash
export DB_PASSWORD=your_mysql_password
```

或者在`application-dev.yml`中直接修改：
```yaml
spring:
  datasource:
    password: your_mysql_password
```

### 3. 启动应用

**方式1：使用Maven（推荐）**
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

**方式2：使用启动脚本**
```bash
./scripts/start.sh
```

**方式3：使用JAR包**
```bash
# 先构建
mvn clean package -DskipTests

# 再运行
java -jar target/yolo-detection-system-1.0.0.jar --spring.profiles.active=dev
```

### 4. 验证启动

应用启动后，访问以下URL：
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API文档**: http://localhost:8080/api-docs
- **健康检查**: http://localhost:8080/actuator/health（如果配置了Actuator）

## ⚠️ 常见问题

### 问题1：数据库连接失败

**错误**: `Unknown database 'yolo_detection'`

**解决**: 运行数据库初始化脚本：
```bash
./scripts/init-db.sh
```

### 问题2：MySQL密码错误

**错误**: `Access denied for user 'root'@'localhost'`

**解决**: 
1. 检查MySQL密码是否正确
2. 设置环境变量：`export DB_PASSWORD=your_password`
3. 或修改`application-dev.yml`中的密码配置

### 问题3：端口8080被占用

**错误**: `Port 8080 is already in use`

**解决**: 
1. 修改`application.yml`中的端口：
   ```yaml
   server:
     port: 8081
   ```
2. 或停止占用8080端口的应用

### 问题4：Docker连接失败

**错误**: `Cannot connect to Docker daemon`

**解决**: 
1. 确保Docker服务正在运行
2. 检查Docker Socket权限：`ls -la /var/run/docker.sock`
3. 将用户添加到docker组：`sudo usermod -aG docker $USER`

## 📝 日志查看

应用日志位置：`logs/yolo-detection.log`

查看日志：
```bash
tail -f logs/yolo-detection.log
```

## 🛑 停止应用

按 `Ctrl+C` 停止应用，或查找进程并终止：
```bash
pkill -f "spring-boot:run"
```

---

**提示**: 如果遇到其他问题，请查看[部署指南](./docs/deployment-guide.md)或[环境准备指南](./docs/phase0-setup-guide.md)。

