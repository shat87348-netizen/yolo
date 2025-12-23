# 环境准备脚本说明

本目录包含用于环境准备的脚本文件。

## 脚本列表

### 1. `init-database.sql`
数据库初始化脚本，用于创建数据库和表结构。

**使用方法:**
```bash
# 方式1: 使用mysql命令行
mysql -u root -p < scripts/init-database.sql

# 方式2: 使用mysql客户端连接后执行
mysql -u root -p
source scripts/init-database.sql;
```

**说明:**
- 创建数据库 `yolo_detection`
- 创建所有必要的表结构
- 插入示例YAML配置

### 2. `setup-storage.sh`
创建文件存储目录结构。

**使用方法:**
```bash
# 使用默认路径 /data/yolo-detection
chmod +x scripts/setup-storage.sh
./scripts/setup-storage.sh

# 使用自定义路径
export STORAGE_ROOT=/your/custom/path
./scripts/setup-storage.sh
```

**说明:**
- 创建存储根目录和子目录
- 设置目录权限
- 创建.gitkeep文件

### 3. `check-environment.sh`
检查开发环境是否满足要求。

**使用方法:**
```bash
chmod +x scripts/check-environment.sh
./scripts/check-environment.sh

# 如果需要检查MySQL连接
export MYSQL_USER=root
export MYSQL_PASSWORD=your_password
./scripts/check-environment.sh
```

**检查项:**
- Java环境（JDK 17+）
- Maven
- MySQL
- Docker
- 文件存储目录
- Git（可选）

### 4. `setup-docker.sh`
设置Docker环境，拉取必要的镜像。

**使用方法:**
```bash
chmod +x scripts/setup-docker.sh
./scripts/setup-docker.sh
```

**功能:**
- 检查Docker连接
- 拉取YOLO镜像（ultralytics/yolov8:latest）
- 测试容器运行

## 快速开始

### 步骤1: 检查环境
```bash
./scripts/check-environment.sh
```

### 步骤2: 初始化数据库
```bash
mysql -u root -p < scripts/init-database.sql
```

### 步骤3: 创建存储目录
```bash
./scripts/setup-storage.sh
```

### 步骤4: 设置Docker环境
```bash
./scripts/setup-docker.sh
```

### 步骤5: 再次检查环境
```bash
./scripts/check-environment.sh
```

## 注意事项

1. **数据库配置**: 根据实际情况修改数据库用户名和密码
2. **存储路径**: 默认使用 `/data/yolo-detection`，可根据需要修改
3. **权限问题**: 确保脚本有执行权限（使用 `chmod +x`）
4. **Docker权限**: 确保当前用户在docker组中，或使用sudo

## 故障排除

### MySQL连接失败
- 检查MySQL服务是否运行
- 检查用户名和密码是否正确
- 检查用户是否有创建数据库的权限

### Docker权限问题
```bash
# 将用户添加到docker组（Linux）
sudo usermod -aG docker $USER
# 然后重新登录
```

### 存储目录权限问题
```bash
# 修改目录所有者
sudo chown -R $USER:$USER /data/yolo-detection
# 或修改权限
chmod -R 755 /data/yolo-detection
```

