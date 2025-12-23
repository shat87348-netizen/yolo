# YOLO目标检测系统 - Backend

基于Spring Boot的YOLO目标检测任务管理系统后端服务。

## 📋 项目概述

本项目是一个Java后端服务，用于管理YOLO目标检测任务。系统包含三个核心模块：
- **数据管理模块**: 管理训练图片数据
- **模型管理模块**: 管理YOLO模型文件
- **任务管理模块**: 管理检测任务和执行流程

## 🚀 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Docker Desktop/Engine

### 环境准备（阶段0）

1. **检查环境**
   ```bash
   ./scripts/check-environment.sh
   ```

2. **初始化数据库**
   ```bash
   mysql -u root -p < scripts/init-database.sql
   ```

3. **创建存储目录**
   ```bash
   ./scripts/setup-storage.sh
   ```

4. **设置Docker环境**
   ```bash
   ./scripts/setup-docker.sh
   ```

详细说明请参考：[环境准备指南](./docs/phase0-setup-guide.md)

## 📁 项目结构

详细的项目结构说明请参考：[项目结构文档](./docs/project-structure.md)

### 主要目录

```
backend/
├── data/                    # 文件存储目录（运行时生成）
│   ├── data/               # 图片数据
│   ├── models/             # 模型文件
│   ├── configs/            # YAML配置
│   ├── results/            # 任务结果
│   └── temp/               # 临时文件
├── docs/                   # 文档目录（21个Markdown文档）
├── scripts/                # 脚本目录（11个脚本文件）
├── src/                    # 源代码目录
│   ├── main/               # 主代码（64个Java文件）
│   └── test/               # 测试代码（5个Java文件）
├── Dockerfile              # Docker镜像构建
├── docker-compose.yml      # Docker Compose配置
├── mkdocs.yml              # MkDocs文档配置
└── pom.xml                 # Maven项目配置
```

**完整结构**: 69个Java文件，21个文档文件，11个脚本文件

## 📚 文档

### 设计文档
- [架构设计文档](./docs/architecture.md) - 系统架构和设计说明
- [项目开发计划](./docs/project-plan.md) - 详细的开发计划
- [项目完成总结](./docs/project-summary.md) - 项目完成情况总结

### 部署文档
- [部署指南](./docs/deployment-guide.md) - 详细的部署说明
- [环境准备指南](./docs/phase0-setup-guide.md) - 环境配置详细说明
- [API使用指南](./docs/api-guide.md) - API使用说明和示例

### 开发文档
- [开发指南](./docs/development-guide.md) - 代码规范和开发流程
- [用户操作手册](./docs/user-manual.md) - 用户操作说明

### 阶段总结
- [阶段0总结](./docs/phase0-summary.md)
- [阶段1总结](./docs/phase1-summary.md)
- [阶段2总结](./docs/phase2-summary.md)
- [阶段3总结](./docs/phase3-summary.md)
- [阶段4总结](./docs/phase4-summary.md)
- [阶段5总结](./docs/phase5-summary.md)
- [阶段6总结](./docs/phase6-summary.md)
- [阶段7总结](./docs/phase7-summary.md)
- [阶段8总结](./docs/phase8-summary.md)

## 🛠️ 开发状态

**当前进度**: 8/9 阶段已完成（88.9%）

### ✅ 阶段0：环境准备 - 已完成
- [x] 环境检查脚本
- [x] 数据库初始化脚本
- [x] 文件存储目录脚本
- [x] Docker环境脚本
- [x] 文档编写

### ✅ 阶段1：项目骨架搭建 - 已完成
- [x] Spring Boot项目初始化
- [x] Maven项目结构和pom.xml配置
- [x] 项目目录结构和包结构
- [x] application.yml配置文件（dev/prod）
- [x] 主应用类
- [x] 通用响应类和错误码
- [x] 全局异常处理器
- [x] Swagger配置

### ✅ 阶段2：数据管理模块 - 已完成
- [x] TrainingData实体类和Repository
- [x] DataService服务层实现
- [x] DataController控制器层实现
- [x] FileStorageService文件存储服务
- [x] FileUtils工具类
- [x] DTO类（请求和响应）

### ✅ 阶段3：模型管理模块 - 已完成
- [x] YoloModel实体类和Repository
- [x] ModelService服务层实现
- [x] ModelController控制器层实现
- [x] 模型文件验证（.pt, .onnx等格式）
- [x] Docker镜像自动设置

### ✅ 阶段4：配置管理模块 - 已完成
- [x] YamlConfig实体类和Repository
- [x] ConfigService服务层实现
- [x] ConfigController控制器层实现
- [x] YAML格式验证功能
- [x] 支持文件上传和直接输入内容两种方式

### ✅ 阶段5：Docker集成 - 已完成
- [x] Docker配置类
- [x] DockerService服务层实现
- [x] Docker工具类
- [x] 容器管理功能
- [x] 命令执行功能

### ✅ 阶段6：任务管理模块 - 已完成
- [x] DetectionTask实体类和Repository
- [x] TaskService服务层实现
- [x] TaskController控制器层实现
- [x] 任务状态管理
- [x] 关联资源验证

### ✅ 阶段7：任务执行引擎 - 已完成
- [x] TaskExecutionEngine任务执行引擎
- [x] 环境准备逻辑
- [x] YOLO命令构建和执行
- [x] 任务执行流程（异步）
- [x] 结果提取逻辑
- [x] 资源清理逻辑
- [x] 异步任务配置

### ✅ 阶段8：测试与优化 - 已完成
- [x] 单元测试基础结构
- [x] Service层单元测试示例
- [x] Controller层集成测试示例
- [x] 安全加固（路径验证、文件名安全）
- [x] 性能优化配置
- [x] CORS配置

### ✅ 阶段9：文档与部署 - 已完成
- [x] 完善API文档和Swagger配置
- [x] 编写部署文档（开发/生产/Docker）
- [x] 创建部署脚本和Docker配置
- [x] 编写用户操作手册
- [x] 编写开发指南
- [x] 项目完成总结

## 🎉 项目完成

**当前进度**: 9/9 阶段已完成（100%）

所有核心功能已实现，文档已完善，可以投入使用！

## 📝 开发计划

项目按照9个阶段进行开发，预计5-7周完成。详细计划请参考：[项目开发计划](./docs/project-plan.md)

## 🔧 脚本使用

所有脚本位于 `scripts/` 目录，详细说明请参考：[脚本说明](./scripts/README.md)

### 常用脚本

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

## 📚 文档管理

项目使用 **MkDocs** 管理所有文档，提供美观的文档浏览界面。

### 安装文档工具
```bash
./scripts/setup-docs.sh
```

### 启动文档服务器
```bash
./scripts/start-docs.sh
```
然后访问：http://localhost:8000

### 构建静态站点
```bash
./scripts/build-docs.sh
```

详细说明请参考：[文档管理说明](./docs/README.md)

## 📞 技术支持

如有问题，请参考：
1. [环境准备指南](./docs/phase0-setup-guide.md) - 常见问题解答
2. [架构设计文档](./docs/architecture.md) - 技术细节

## 📄 许可证

[待添加]

---

**当前版本**: 1.0.0 (所有阶段已完成)  
**最后更新**: 2024年12月

