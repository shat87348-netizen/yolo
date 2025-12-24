# 内网开发环境准备检查清单

## 📦 离线资源准备（在有网络环境中）

### 软件安装包
- [ ] JDK 17 (OpenJDK)
  - 文件: `OpenJDK17U-jdk_x64_windows_hotspot_17.x.x_x.msi`
  - 大小: ~150MB
  - 下载: https://adoptium.net/

- [ ] Maven 3.9.x
  - 文件: `apache-maven-3.9.x-bin.zip`
  - 大小: ~10MB
  - 下载: https://maven.apache.org/download.cgi

- [ ] MySQL 8.0
  - 文件: `mysql-installer-community-8.0.x.x.msi`
  - 大小: ~400MB
  - 下载: https://dev.mysql.com/downloads/mysql/

- [ ] Docker Desktop (可选)
  - 文件: `Docker Desktop Installer.exe`
  - 大小: ~500MB
  - 下载: https://www.docker.com/products/docker-desktop/

### Maven依赖准备

- [ ] 下载所有Maven依赖
  ```bash
  cd backend
  mvn dependency:go-offline
  ```

- [ ] 打包Maven本地仓库
  - 源路径: `C:\Users\用户名\.m2\repository`
  - 目标: 打包为ZIP文件
  - 大小: ~500MB - 2GB

- [ ] 验证依赖完整性
  ```bash
  mvn dependency:tree > dependencies.txt
  ```

### Docker镜像准备（如果使用Docker）

- [ ] 拉取YOLO镜像
  ```bash
  docker pull ultralytics/ultralytics:latest
  ```

- [ ] 保存镜像为tar文件
  ```bash
  docker save ultralytics/ultralytics:latest -o ultralytics-ultralytics-latest.tar
  ```
  - 大小: ~1GB

### 项目源代码

- [ ] 克隆或下载项目
  ```bash
  git clone <repository-url>
  # 或下载ZIP文件
  ```

- [ ] 打包项目（排除构建产物）
  ```bash
  zip -r yolo-detection-backend.zip . \
    -x "target/*" "logs/*" "data/*" ".git/*" "site/*"
  ```

## 🚀 内网环境安装

### 1. 安装JDK 17

- [ ] 运行安装程序
- [ ] 配置环境变量
  - `JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot`
  - `Path=%JAVA_HOME%\bin`
- [ ] 验证安装
  ```bash
  java -version
  javac -version
  ```

### 2. 安装Maven

- [ ] 解压到指定目录
  - `C:\Program Files\Apache\maven`
- [ ] 配置环境变量
  - `MAVEN_HOME=C:\Program Files\Apache\maven`
  - `Path=%MAVEN_HOME%\bin`
- [ ] 配置本地仓库
  - 编辑 `settings.xml`
  - 设置 `<localRepository>D:\maven-repository</localRepository>`
- [ ] 复制Maven仓库
  - 将准备好的repository复制到 `D:\maven-repository`
- [ ] 配置离线模式（可选）
  - 在 `settings.xml` 中设置 `<offline>true</offline>`
- [ ] 验证安装
  ```bash
  mvn -version
  ```

### 3. 安装MySQL

- [ ] 运行安装程序
- [ ] 选择安装类型（Server only 或 Developer Default）
- [ ] 设置root密码（记住密码）
- [ ] 启动MySQL服务
  ```bash
  net start MySQL
  ```
- [ ] 验证安装
  ```bash
  mysql -u root -p
  ```

### 4. 安装Docker Desktop（可选）

- [ ] 运行安装程序
- [ ] 重启计算机
- [ ] 启动Docker Desktop
- [ ] 加载YOLO镜像（如果使用离线镜像）
  ```bash
  docker load -i ultralytics-ultralytics-latest.tar
  ```
- [ ] 验证安装
  ```bash
  docker --version
  docker images
  ```

## 📁 项目配置

### 1. 解压项目

- [ ] 解压项目到目标目录
  - 例如: `D:\yolo-detection-backend`

### 2. 初始化数据库

- [ ] 创建数据库
  ```bash
  mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS yolo_detection CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
  ```

- [ ] 初始化表结构
  ```bash
  mysql -u root -p yolo_detection < scripts\init-database.sql
  ```

- [ ] 验证表创建
  ```bash
  mysql -u root -p yolo_detection -e "SHOW TABLES;"
  ```

### 3. 创建存储目录

- [ ] 创建存储目录
  ```bash
  mkdir data\data
  mkdir data\models
  mkdir data\configs
  mkdir data\results
  mkdir data\temp
  mkdir logs
  ```

### 4. 配置应用

- [ ] 编辑 `src\main\resources\application-dev.yml`
- [ ] 修改数据库密码
- [ ] 检查存储路径配置
- [ ] 检查Docker配置（如果使用）

## 🔧 IDE配置

### IntelliJ IDEA

- [ ] 配置JDK 17
  - File → Project Structure → Project → Project SDK
- [ ] 配置Maven
  - File → Settings → Build → Build Tools → Maven
  - Maven home: `C:\Program Files\Apache\maven`
  - User settings: `C:\Program Files\Apache\maven\conf\settings.xml`
  - Local repository: `D:\maven-repository`
- [ ] 导入项目
  - File → Open → 选择项目目录
- [ ] 刷新Maven项目
  - 右键项目 → Maven → Reload Project

### Eclipse

- [ ] 配置JDK 17
  - Window → Preferences → Java → Installed JREs
- [ ] 配置Maven
  - Window → Preferences → Maven → User Settings
  - User Settings: `C:\Program Files\Apache\maven\conf\settings.xml`
- [ ] 导入项目
  - File → Import → Maven → Existing Maven Projects

## ✅ 验证测试

### 1. Maven构建测试

- [ ] 清理项目
  ```bash
  mvn clean
  ```

- [ ] 编译项目
  ```bash
  mvn compile
  ```

- [ ] 打包项目
  ```bash
  mvn package -DskipTests
  ```

### 2. 应用启动测试

- [ ] 启动应用
  ```bash
  mvn spring-boot:run -Dspring-boot.run.profiles=dev
  ```

- [ ] 访问Swagger UI
  - http://localhost:8080/swagger-ui.html

- [ ] 测试API接口
  ```bash
  curl http://localhost:8080/api/data
  ```

### 3. 数据库连接测试

- [ ] 使用Navicat连接数据库
- [ ] 查看表结构
- [ ] 执行测试查询

### 4. Docker测试（如果使用）

- [ ] 查看Docker镜像
  ```bash
  docker images
  ```

- [ ] 测试Docker连接
  - 创建测试任务并执行

## 📝 问题记录

### 常见问题及解决方案

- [ ] Maven依赖缺失
  - 解决方案: 从有网络环境补充缺失依赖

- [ ] 数据库连接失败
  - 解决方案: 检查MySQL服务、用户名密码、防火墙

- [ ] 端口被占用
  - 解决方案: 修改应用端口或结束占用进程

- [ ] IDE无法识别依赖
  - 解决方案: 刷新Maven项目、重新导入

## 📊 资源统计

### 文件大小估算

- JDK安装包: ~150MB
- Maven安装包: ~10MB
- MySQL安装包: ~400MB
- Docker Desktop: ~500MB
- Maven仓库: ~500MB - 2GB
- Docker镜像: ~1GB
- 项目源代码: ~50MB
- **总计**: 约2.5 - 4GB

### 传输方式

- [ ] U盘/移动硬盘
- [ ] 内网文件服务器
- [ ] 光盘刻录
- [ ] 其他方式: ___________

---

**完成日期**: ___________
**验证人**: ___________

