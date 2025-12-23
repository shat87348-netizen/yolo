# 阶段0：环境准备检查清单

使用此清单来跟踪阶段0的完成情况。

## ✅ 步骤0.1：安装Java开发环境

- [x] 安装JDK 17或更高版本
  - 当前版本: `openjdk version "17.0.16"`
- [ ] 配置JAVA_HOME环境变量（可选但推荐）
  ```bash
  # MacOS/Linux: 添加到 ~/.zshrc 或 ~/.bash_profile
  export JAVA_HOME=$(/usr/libexec/java_home -v 17)
  export PATH=$JAVA_HOME/bin:$PATH
  ```
- [x] 验证安装：`java -version` ✓

## ✅ 步骤0.2：安装和配置MySQL数据库

- [x] 安装MySQL 8.0+
  - 当前版本: `mysql Ver 9.3.0`
- [ ] 创建数据库
  ```bash
  mysql -u root -p < scripts/init-database.sql
  ```
- [ ] 创建数据库用户并授权（可选）
  ```sql
  CREATE USER 'yolo_user'@'localhost' IDENTIFIED BY 'your_password';
  GRANT ALL PRIVILEGES ON yolo_detection.* TO 'yolo_user'@'localhost';
  FLUSH PRIVILEGES;
  ```
- [ ] 验证连接：使用客户端工具连接数据库
  ```bash
  mysql -u root -p yolo_detection
  ```

## ✅ 步骤0.3：安装和配置Docker

- [x] 安装Docker Desktop（Mac/Windows）或Docker Engine（Linux）
  - 当前版本: `Docker version 29.0.1`
- [x] 启动Docker服务 ✓
- [x] 验证安装：`docker --version` 和 `docker ps` ✓
- [ ] 拉取YOLO基础镜像
  ```bash
  ./scripts/setup-docker.sh
  # 或手动: docker pull ultralytics/ultralytics:latest
  ```
- [ ] 测试Docker API连接
  ```bash
  docker info
  ```

## ✅ 步骤0.4：准备文件存储目录

- [x] 创建本地存储目录结构
  - 目录位置: `/Users/shatang/509/backend/data/`
  - 子目录已创建:
    - ✓ data/          # 图片数据
    - ✓ models/        # 模型文件
    - ✓ configs/       # YAML配置
    - ✓ results/       # 任务结果
    - ✓ temp/          # 临时文件
- [x] 设置目录权限（确保应用有读写权限）✓

**注意:** 当前使用项目目录下的 `data/` 目录。在生产环境中，建议使用 `/data/yolo-detection/` 或对象存储。

## ✅ 步骤0.5：安装开发工具

- [x] 安装Maven（如果未安装）
  - 当前版本: `Apache Maven 3.9.11`
- [ ] 安装Postman或类似API测试工具（可选但推荐）
  - Postman: https://www.postman.com/downloads/
  - 或使用浏览器扩展: REST Client
- [ ] 配置IDE的Maven和JDK设置
  - IntelliJ IDEA: File → Settings → Build → Build Tools → Maven
  - Eclipse: Window → Preferences → Maven

## 📋 验收标准

- [x] Java环境正常，可以编译运行Java程序 ✓
- [ ] MySQL数据库可以正常连接（需要手动验证）
- [x] Docker服务正常运行 ✓
- [ ] Docker可以拉取镜像（需要手动执行）
- [x] 文件存储目录已创建并有适当权限 ✓
- [x] IDE可以正常使用（需要手动配置）

## 🚀 快速验证

运行环境检查脚本：
```bash
./scripts/check-environment.sh
```

## 📝 下一步

完成所有检查项后，可以进入**阶段1：项目骨架搭建**。

### 需要手动完成的任务：

1. **配置JAVA_HOME**（可选）
   ```bash
   # MacOS
   echo 'export JAVA_HOME=$(/usr/libexec/java_home -v 17)' >> ~/.zshrc
   source ~/.zshrc
   ```

2. **初始化数据库**
   ```bash
   mysql -u root -p < scripts/init-database.sql
   ```

3. **拉取Docker镜像**
   ```bash
   ./scripts/setup-docker.sh
   ```

4. **配置IDE**
   - 打开IDE（IntelliJ IDEA或Eclipse）
   - 配置JDK和Maven
   - 导入项目（阶段1完成后）

## 📚 相关文档

- [环境准备指南](./phase0-setup-guide.md) - 详细的安装和配置说明
- [脚本说明](../scripts/README.md) - 脚本使用方法

