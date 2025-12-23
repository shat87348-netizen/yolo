# 阶段0：环境准备指南

本文档详细说明如何完成阶段0的环境准备工作。

## 前置条件

在开始之前，请确保：
- 已安装操作系统（MacOS/Linux/Windows）
- 有管理员权限（用于安装软件和创建目录）
- 有网络连接（用于下载软件和Docker镜像）

---

## 步骤0.1：安装Java开发环境

### MacOS

**使用Homebrew安装（推荐）:**
```bash
brew install openjdk@17
```

**配置JAVA_HOME:**
```bash
# 添加到 ~/.zshrc 或 ~/.bash_profile
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
export PATH=$JAVA_HOME/bin:$PATH
```

**验证安装:**
```bash
java -version
# 应该显示: openjdk version "17.x.x"
```

### Linux

**Ubuntu/Debian:**
```bash
sudo apt update
sudo apt install openjdk-17-jdk
```

**配置JAVA_HOME:**
```bash
# 添加到 ~/.bashrc
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
export PATH=$JAVA_HOME/bin:$PATH
```

### Windows

1. 下载JDK 17: https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html
2. 运行安装程序
3. 配置环境变量：
   - 新建系统变量 `JAVA_HOME` = `C:\Program Files\Java\jdk-17`
   - 编辑 `Path` 变量，添加 `%JAVA_HOME%\bin`

**验证安装:**
```cmd
java -version
```

---

## 步骤0.2：安装和配置MySQL数据库

### MacOS

**使用Homebrew安装:**
```bash
brew install mysql
brew services start mysql
```

**设置root密码:**
```bash
mysql_secure_installation
```

### Linux

**Ubuntu/Debian:**
```bash
sudo apt update
sudo apt install mysql-server
sudo systemctl start mysql
sudo systemctl enable mysql
sudo mysql_secure_installation
```

### Windows

1. 下载MySQL安装程序: https://dev.mysql.com/downloads/installer/
2. 运行安装程序，选择"Developer Default"
3. 设置root密码
4. 完成安装

### 创建数据库

**方法1: 使用提供的SQL脚本（推荐）**
```bash
mysql -u root -p < scripts/init-database.sql
```

**方法2: 手动创建**
```sql
-- 登录MySQL
mysql -u root -p

-- 创建数据库
CREATE DATABASE yolo_detection CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 创建用户（可选）
CREATE USER 'yolo_user'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON yolo_detection.* TO 'yolo_user'@'localhost';
FLUSH PRIVILEGES;

-- 退出
EXIT;
```

**验证连接:**
```bash
mysql -u root -p yolo_detection
# 或使用创建的用户
mysql -u yolo_user -p yolo_detection
```

---

## 步骤0.3：安装和配置Docker

### MacOS

**使用Docker Desktop（推荐）:**
1. 下载: https://www.docker.com/products/docker-desktop
2. 安装并启动Docker Desktop
3. 验证: `docker --version`

### Linux

**Ubuntu/Debian:**
```bash
# 安装Docker
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh

# 将当前用户添加到docker组
sudo usermod -aG docker $USER
# 重新登录使更改生效

# 启动Docker服务
sudo systemctl start docker
sudo systemctl enable docker
```

**验证安装:**
```bash
docker --version
docker ps
```

### Windows

1. 下载Docker Desktop: https://www.docker.com/products/docker-desktop
2. 安装并启动
3. 确保WSL2已启用

### 拉取YOLO镜像

**使用提供的脚本（推荐）:**
```bash
chmod +x scripts/setup-docker.sh
./scripts/setup-docker.sh
```

**手动拉取:**
```bash
docker pull ultralytics/ultralytics:latest
# 或使用YOLOv5: docker pull ultralytics/yolov5:latest
```

**验证镜像:**
```bash
docker images | grep ultralytics
```

---

## 步骤0.4：准备文件存储目录

### 使用提供的脚本（推荐）

```bash
chmod +x scripts/setup-storage.sh
./scripts/setup-storage.sh
```

### 手动创建

**MacOS/Linux:**
```bash
# 创建目录结构
sudo mkdir -p /data/yolo-detection/{data,models,configs,results,temp}

# 设置权限
sudo chmod -R 755 /data/yolo-detection
sudo chown -R $USER:$USER /data/yolo-detection
```

**Windows:**
```cmd
mkdir C:\data\yolo-detection\data
mkdir C:\data\yolo-detection\models
mkdir C:\data\yolo-detection\configs
mkdir C:\data\yolo-detection\results
mkdir C:\data\yolo-detection\temp
```

**目录结构:**
```
/data/yolo-detection/
├── data/          # 图片数据
├── models/        # 模型文件
├── configs/       # YAML配置
├── results/       # 任务结果
└── temp/          # 临时文件
```

**注意:** 如果不想使用 `/data` 目录，可以在应用配置中修改存储路径。

---

## 步骤0.5：安装开发工具

### Maven

**MacOS:**
```bash
brew install maven
```

**Linux:**
```bash
sudo apt install maven
```

**Windows:**
1. 下载: https://maven.apache.org/download.cgi
2. 解压到 `C:\Program Files\Apache\maven`
3. 配置环境变量 `MAVEN_HOME` 和 `Path`

**验证:**
```bash
mvn -version
```

### IDE配置

**IntelliJ IDEA（推荐）:**
1. 下载并安装: https://www.jetbrains.com/idea/
2. 配置JDK: File → Project Structure → Project → SDK
3. 配置Maven: File → Settings → Build → Build Tools → Maven

**Eclipse:**
1. 下载并安装: https://www.eclipse.org/downloads/
2. 配置JDK: Window → Preferences → Java → Installed JREs
3. 配置Maven: Window → Preferences → Maven

### API测试工具

**Postman（推荐）:**
- 下载: https://www.postman.com/downloads/
- 或使用浏览器扩展: REST Client

**其他选择:**
- Insomnia
- HTTPie
- curl（命令行）

---

## 环境验证

### 使用检查脚本（推荐）

```bash
chmod +x scripts/check-environment.sh
./scripts/check-environment.sh
```

### 手动验证清单

- [ ] Java版本 >= 17
  ```bash
  java -version
  ```

- [ ] Maven已安装
  ```bash
  mvn -version
  ```

- [ ] MySQL可以连接
  ```bash
  mysql -u root -p -e "SHOW DATABASES;"
  ```

- [ ] Docker服务运行
  ```bash
  docker ps
  ```

- [ ] YOLO镜像已拉取
  ```bash
  docker images | grep yolov8
  ```

- [ ] 存储目录存在且有权限
  ```bash
  ls -la /data/yolo-detection
  touch /data/yolo-detection/test.txt && rm /data/yolo-detection/test.txt
  ```

---

## 常见问题

### 1. Java版本问题

**问题:** `java -version` 显示的不是JDK 17

**解决:**
- MacOS: 使用 `jenv` 管理多个Java版本
- Linux: 使用 `update-alternatives` 切换Java版本
- Windows: 检查环境变量 `JAVA_HOME` 和 `Path`

### 2. MySQL连接失败

**问题:** 无法连接到MySQL

**解决:**
- 检查MySQL服务是否运行: `sudo systemctl status mysql`
- 检查防火墙设置
- 确认用户名和密码正确
- 检查MySQL配置文件中的bind-address设置

### 3. Docker权限问题

**问题:** `docker ps` 提示权限不足

**解决:**
```bash
# Linux
sudo usermod -aG docker $USER
# 重新登录

# MacOS/Windows: 确保Docker Desktop正在运行
```

### 4. 存储目录权限问题

**问题:** 无法写入存储目录

**解决:**
```bash
sudo chown -R $USER:$USER /data/yolo-detection
chmod -R 755 /data/yolo-detection
```

### 5. Maven下载慢

**问题:** Maven依赖下载很慢

**解决:**
配置国内镜像，编辑 `~/.m2/settings.xml`:
```xml
<mirrors>
  <mirror>
    <id>aliyun</id>
    <mirrorOf>central</mirrorOf>
    <url>https://maven.aliyun.com/repository/public</url>
  </mirror>
</mirrors>
```

---

## 下一步

环境准备完成后，可以进入**阶段1：项目骨架搭建**。

运行环境检查脚本确认一切就绪：
```bash
./scripts/check-environment.sh
```

如果所有检查都通过，恭喜！可以开始开发了！🎉

