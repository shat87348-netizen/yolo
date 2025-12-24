# Navicat连接数据库指南

## 📋 数据库连接信息

根据项目配置文件，数据库连接信息如下：

### 开发环境配置

- **数据库类型**: MySQL
- **主机地址**: `localhost` 或 `127.0.0.1`
- **端口**: `3306`
- **数据库名**: `yolo_detection`
- **用户名**: `root`（默认）
- **密码**: 根据您的MySQL配置（默认可能是空密码或您设置的密码）
- **字符集**: `utf8mb4`
- **排序规则**: `utf8mb4_unicode_ci`

### 配置文件位置

- `src/main/resources/application.yml` - 主配置
- `src/main/resources/application-dev.yml` - 开发环境配置

## 🔌 Navicat连接步骤

### 步骤1：打开Navicat

1. 启动Navicat for MySQL
2. 点击左上角"连接"按钮，选择"MySQL"

### 步骤2：填写连接信息

在弹出的"新建连接"对话框中填写：

```
连接名: YOLO Detection (可自定义)
主机名或IP地址: localhost
端口: 3306
用户名: root
密码: [您的MySQL root密码]
```

### 步骤3：测试连接

1. 点击"测试连接"按钮
2. 如果连接成功，会显示"连接成功"
3. 如果失败，检查以下内容：
   - MySQL服务是否运行
   - 用户名和密码是否正确
   - 端口3306是否被占用
   - 防火墙设置

### 步骤4：保存并连接

1. 点击"确定"保存连接
2. 双击连接名称打开连接
3. 展开数据库列表，找到 `yolo_detection` 数据库

## 📊 数据库表结构

连接成功后，您可以看到以下表：

- `training_data` - 训练数据表
- `yolo_model` - YOLO模型表
- `yaml_config` - YAML配置表
- `detection_task` - 检测任务表
- `task_data` - 任务数据关联表

## ⚙️ 高级设置

### SSL设置

如果连接时出现SSL相关错误，可以在"高级"标签页中：

1. 取消勾选"使用SSL"
2. 或设置SSL模式为"禁用"

### 字符集设置

在"高级"标签页中：

- **字符集**: `utf8mb4`
- **排序规则**: `utf8mb4_unicode_ci`

### 连接超时

- **连接超时**: 10秒（默认）
- **读取超时**: 30秒（默认）

## 🔍 验证连接

连接成功后，可以执行以下SQL验证：

```sql
-- 查看数据库
SHOW DATABASES;

-- 使用数据库
USE yolo_detection;

-- 查看所有表
SHOW TABLES;

-- 查看表结构
DESCRIBE training_data;
DESCRIBE yolo_model;
DESCRIBE yaml_config;
DESCRIBE detection_task;
```

## 🐛 常见问题

### 问题1：连接被拒绝

**错误**: `Can't connect to MySQL server on 'localhost'`

**解决方法**:
1. 检查MySQL服务是否运行：
   ```bash
   # macOS/Linux
   sudo systemctl status mysql
   # 或
   brew services list | grep mysql
   
   # Windows
   # 在服务管理器中检查MySQL服务
   ```

2. 启动MySQL服务：
   ```bash
   # macOS/Linux
   sudo systemctl start mysql
   # 或
   brew services start mysql
   ```

### 问题2：认证失败

**错误**: `Access denied for user 'root'@'localhost'`

**解决方法**:
1. 确认用户名和密码正确
2. 如果忘记密码，重置MySQL root密码：
   ```bash
   # macOS/Linux
   sudo mysql -u root
   ALTER USER 'root'@'localhost' IDENTIFIED BY '新密码';
   ```

### 问题3：数据库不存在

**错误**: `Unknown database 'yolo_detection'`

**解决方法**:
1. 运行数据库初始化脚本：
   ```bash
   mysql -u root -p < scripts/init-database.sql
   ```

2. 或手动创建数据库：
   ```sql
   CREATE DATABASE yolo_detection CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

### 问题4：端口被占用

**错误**: `Can't connect to MySQL server on 'localhost' (10061)`

**解决方法**:
1. 检查端口占用：
   ```bash
   # macOS/Linux
   lsof -i :3306
   
   # Windows
   netstat -ano | findstr :3306
   ```

2. 如果端口被其他程序占用，修改MySQL端口或停止占用端口的程序

### 问题5：SSL连接错误

**错误**: `SSL connection error`

**解决方法**:
在Navicat连接设置中：
1. 打开"高级"标签页
2. 取消勾选"使用SSL"
3. 或设置SSL模式为"禁用"

## 📝 连接配置示例

### 标准连接配置

```
连接名: YOLO Detection Dev
主机: localhost
端口: 3306
用户名: root
密码: [您的密码]
数据库: yolo_detection
字符集: utf8mb4
```

### 使用SSH隧道（如果需要）

如果MySQL在远程服务器上：

1. 在"SSH"标签页中：
   ```
   使用SSH隧道: 是
   SSH主机: [SSH服务器地址]
   SSH端口: 22
   SSH用户名: [SSH用户名]
   SSH密码: [SSH密码]
   ```

2. 然后在"常规"标签页中填写MySQL连接信息

## 🔐 安全建议

1. **不要使用root用户**（生产环境）
   - 创建专用数据库用户
   - 只授予必要的权限

2. **使用强密码**
   - 密码长度至少8位
   - 包含大小写字母、数字和特殊字符

3. **限制访问IP**
   - 只允许特定IP访问
   - 使用防火墙规则

4. **启用SSL**（生产环境）
   - 加密数据传输
   - 防止数据泄露

## 📚 相关文档

- [环境准备指南](./phase0-setup-guide.md)
- [部署指南](./deployment-guide.md)
- [数据库初始化脚本](../scripts/init-database.sql)

---

**最后更新**: 2024年12月

