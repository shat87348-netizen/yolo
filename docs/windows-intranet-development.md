# Windows 10 内网开发指南

## 📋 概述

本文档详细说明如何在Windows 10内网环境中进行YOLO目标检测系统的开发工作。

## 🔍 内网开发环境分析

### 项目依赖分析

#### 1. 开发工具依赖
- **JDK 17+**: 必需，Java开发环境
- **Maven 3.6+**: 必需，项目构建工具
- **MySQL 8.0+**: 必需，数据库服务
- **Docker Desktop**: 可选但推荐，用于YOLO任务执行
- **Git**: 可选，版本控制

#### 2. Maven依赖分析
项目依赖的主要外部库：
- Spring Boot 3.2.0（及其依赖）
- MySQL Connector
- Docker Java API
- Swagger/OpenAPI
- Lombok
- SnakeYAML

**依赖数量**: 约100+个JAR包（包括传递依赖）

#### 3. 网络依赖
- **Maven中央仓库**: 下载依赖（内网需要离线准备）
- **Docker Hub**: 拉取YOLO镜像（内网需要离线准备）
- **GitHub**: 代码仓库（内网可能需要代理或离线）

## 🚀 内网开发方案

### 方案一：完全离线开发（推荐）

#### 步骤1：准备离线安装包

在有网络的环境中准备：

1. **JDK 17安装包**
   ```
   下载: OpenJDK 17 (Adoptium)
   文件: OpenJDK17U-jdk_x64_windows_hotspot_17.x.x_x.msi
   大小: ~150MB
   ```

2. **Maven安装包**
   ```
   下载: Apache Maven 3.9.x
   文件: apache-maven-3.9.x-bin.zip
   大小: ~10MB
   ```

3. **MySQL安装包**
   ```
   下载: MySQL 8.0 Community Server
   文件: mysql-installer-community-8.0.x.x.msi
   大小: ~400MB
   ```

4. **Docker Desktop**（可选）
   ```
   下载: Docker Desktop for Windows
   文件: Docker Desktop Installer.exe
   大小: ~500MB
   ```

#### 步骤2：准备Maven依赖（关键）

**方法1：使用Maven本地仓库（推荐）**

在有网络的环境中：

```bash
# 1. 克隆或下载项目
git clone <repository-url>
cd backend

# 2. 下载所有依赖到本地仓库
mvn dependency:go-offline

# 3. 打包Maven本地仓库
# Windows路径: C:\Users\用户名\.m2\repository
# 打包整个repository目录
```

**方法2：使用Maven依赖插件**

```bash
# 下载所有依赖到指定目录
mvn dependency:copy-dependencies -DoutputDirectory=./lib
```

**方法3：使用Maven离线模式配置**

创建 `settings.xml`:
```xml
<settings>
  <localRepository>D:\maven-repository</localRepository>
  <offline>true</offline>
  <mirrors>
    <!-- 如果有内网Maven镜像，配置这里 -->
  </mirrors>
</settings>
```

#### 步骤3：准备Docker镜像（如果使用Docker）

在有网络的环境中：

```bash
# 拉取YOLO镜像
docker pull ultralytics/ultralytics:latest

# 保存镜像为tar文件
docker save ultralytics/ultralytics:latest -o ultralytics-ultralytics-latest.tar

# 在离线环境中加载
docker load -i ultralytics-ultralytics-latest.tar
```

#### 步骤4：传输到内网环境

将以下内容复制到内网Windows 10机器：

```
offline-packages/
├── software/
│   ├── jdk-17.msi
│   ├── maven-3.9.x.zip
│   ├── mysql-8.0.msi
│   └── docker-desktop.exe
├── maven-repository/
│   └── (整个Maven本地仓库)
├── docker-images/
│   └── ultralytics-ultralytics-latest.tar
└── project/
    └── yolo-detection-backend.zip
```

### 方案二：内网Maven镜像（如果有）

如果内网有Maven镜像服务器：

1. **配置Maven镜像**

编辑 `C:\Program Files\Apache\maven\conf\settings.xml`:

```xml
<settings>
  <mirrors>
    <mirror>
      <id>internal-mirror</id>
      <name>Internal Maven Mirror</name>
      <url>http://内网Maven镜像地址/repository/maven-public/</url>
      <mirrorOf>central</mirrorOf>
    </mirror>
  </mirrors>
</settings>
```

2. **正常使用Maven**

```bash
mvn clean install
```

## 📦 内网环境搭建步骤

### 1. 安装JDK 17

```bash
# 运行安装程序
OpenJDK17U-jdk_x64_windows_hotspot_17.x.x_x.msi

# 配置环境变量
JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot
Path=%JAVA_HOME%\bin

# 验证
java -version
```

### 2. 安装Maven

```bash
# 解压到指定目录
C:\Program Files\Apache\maven

# 配置环境变量
MAVEN_HOME=C:\Program Files\Apache\maven
Path=%MAVEN_HOME%\bin

# 配置本地仓库（如果使用离线模式）
# 编辑 C:\Program Files\Apache\maven\conf\settings.xml
<localRepository>D:\maven-repository</localRepository>

# 验证
mvn -version
```

### 3. 配置Maven离线模式

如果使用离线Maven仓库：

**方法1：复制本地仓库**

```bash
# 将准备好的maven-repository复制到
D:\maven-repository

# 配置settings.xml
<localRepository>D:\maven-repository</localRepository>
```

**方法2：配置离线模式**

编辑 `settings.xml`:
```xml
<settings>
  <offline>true</offline>
  <localRepository>D:\maven-repository</localRepository>
</settings>
```

### 4. 安装MySQL

```bash
# 运行安装程序
mysql-installer-community-8.0.x.x.msi

# 选择"Server only"或"Developer Default"
# 设置root密码（记住密码）
# 配置环境变量 

# 验证 
mysql -u root -p
```

### 5. 初始化数据库

```bash
# 进入项目目录
cd D:\yolo-detection-backend

# 创建数据库
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS yolo_detection CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 初始化表结构
mysql -u root -p yolo_detection < scripts\init-database.sql
```

### 6. 安装Docker Desktop（可选）

```bash
# 运行安装程序
Docker Desktop Installer.exe

# 重启计算机
# 启动Docker Desktop

# 加载YOLO镜像（如果使用离线镜像）
docker load -i ultralytics-ultralytics-latest.tar

# 验证
docker images
```

## 💻 内网开发流程

### 1. 项目导入

```bash
# 解压项目
unzip yolo-detection-backend.zip
cd yolo-detection-backend

# 或使用IDE导入（IntelliJ IDEA / Eclipse）
```

### 2. IDE配置

#### IntelliJ IDEA

1. **配置JDK**
   - File → Project Structure → Project
   - 设置Project SDK为JDK 17

2. **配置Maven**
   - File → Settings → Build → Build Tools → Maven
   - Maven home directory: `C:\Program Files\Apache\maven`
   - User settings file: `C:\Program Files\Apache\maven\conf\settings.xml`
   - Local repository: `D:\maven-repository`（如果使用离线模式）

3. **导入项目**
   - File → Open → 选择项目目录
   - 选择"Import Maven project"
   - 等待依赖下载（或使用本地仓库）

#### Eclipse

1. **配置JDK**
   - Window → Preferences → Java → Installed JREs
   - 添加JDK 17

2. **配置Maven**
   - Window → Preferences → Maven → User Settings
   - User Settings: `C:\Program Files\Apache\maven\conf\settings.xml`
   - Local Repository: `D:\maven-repository`

3. **导入项目**
   - File → Import → Maven → Existing Maven Projects
   - 选择项目目录

### 3. 配置应用

编辑 `src\main\resources\application-dev.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/yolo_detection?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: your_mysql_password  # 修改为实际密码
```

### 4. 构建项目

```bash
# 使用Maven构建
mvn clean compile

# 如果使用离线模式，确保所有依赖都在本地仓库中
# 如果缺少依赖，会报错，需要从有网络环境补充
```

### 5. 运行项目

```bash
# 方式1：使用Maven
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 方式2：使用IDE运行
# 运行 YoloDetectionApplication.java

# 方式3：使用JAR包
mvn clean package -DskipTests
java -jar target\yolo-detection-system-1.0.0.jar --spring.profiles.active=dev
```

## 🔧 内网开发常见问题

### 问题1：Maven依赖下载失败

**错误**: `Could not resolve dependencies`

**解决方法**:
1. 检查本地仓库路径配置
2. 确认所有依赖已下载到本地仓库
3. 使用 `mvn dependency:tree` 查看缺失的依赖
4. 从有网络环境补充缺失的依赖

### 问题2：Docker镜像拉取失败

**错误**: `Unable to find image 'ultralytics/ultralytics:latest'`

**解决方法**:
1. 使用离线镜像文件：
   ```bash
   docker load -i ultralytics-ultralytics-latest.tar
   ```
2. 或配置内网Docker镜像仓库（如果有）

### 问题3：数据库连接失败

**错误**: `Cannot connect to MySQL server`

**解决方法**:
1. 确认MySQL服务运行：
   ```bash
   net start MySQL
   ```
2. 检查防火墙设置
3. 确认用户名密码正确

### 问题4：端口被占用

**错误**: `Port 8080 is already in use`

**解决方法**:
1. 查找占用进程：
   ```bash
   netstat -ano | findstr :8080
   ```
2. 结束进程或修改应用端口

### 问题5：IDE无法识别依赖

**解决方法**:
1. 刷新Maven项目：
   - IntelliJ: 右键项目 → Maven → Reload Project
   - Eclipse: 右键项目 → Maven → Update Project
2. 重新导入项目
3. 检查Maven配置是否正确

## 📋 内网开发检查清单

### 环境准备
- [ ] JDK 17已安装并配置环境变量
- [ ] Maven已安装并配置环境变量
- [ ] MySQL已安装并运行
- [ ] Docker Desktop已安装（可选）
- [ ] Maven本地仓库已准备（离线模式）
- [ ] Docker镜像已准备（如果使用Docker）

### 项目配置
- [ ] 项目已解压/克隆到本地
- [ ] IDE已配置JDK和Maven
- [ ] 数据库已初始化
- [ ] 应用配置文件已修改（数据库密码等）
- [ ] 存储目录已创建

### 验证
- [ ] Maven构建成功
- [ ] IDE可以识别所有依赖
- [ ] 应用可以启动
- [ ] Swagger UI可以访问
- [ ] 数据库连接正常

## 🎯 最佳实践

### 1. 依赖管理
- **定期更新本地仓库**: 在有网络时定期更新Maven依赖
- **版本锁定**: 使用固定版本号，避免自动更新
- **依赖清单**: 记录所有依赖版本，便于离线环境重建

### 2. 代码管理
- **使用Git**: 即使在内网，也使用Git进行版本控制
- **定期备份**: 定期备份代码和配置
- **文档同步**: 保持文档与代码同步

### 3. 开发流程
- **本地测试**: 在内网环境充分测试
- **代码审查**: 提交前进行代码审查
- **日志记录**: 记录开发过程中的问题和解决方案

### 4. 环境隔离
- **开发环境**: 独立的开发环境
- **测试环境**: 独立的测试环境（如果有）
- **配置分离**: 不同环境使用不同配置文件

## 📚 相关文档

- [Windows离线部署指南](./windows-offline-deployment.md)
- [环境准备指南](./phase0-setup-guide.md)
- [开发指南](./development-guide.md)
- [Navicat连接指南](./navicat-connection-guide.md)

## 🔗 内网资源准备清单

### 必需资源
1. JDK 17安装包
2. Maven 3.9.x安装包
3. MySQL 8.0安装包
4. Maven本地仓库（完整）
5. 项目源代码

### 可选资源
1. Docker Desktop安装包
2. Docker镜像文件
3. IDE安装包（IntelliJ IDEA / Eclipse）
4. Git for Windows

### 文件大小估算
- JDK: ~150MB
- Maven: ~10MB
- MySQL: ~400MB
- Maven仓库: ~500MB - 2GB（取决于依赖）
- Docker镜像: ~1GB
- **总计**: 约2-4GB

---

**最后更新**: 2024年12月

