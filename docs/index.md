# YOLO目标检测系统文档

欢迎来到YOLO目标检测系统的文档中心！

## 📋 项目简介

YOLO目标检测系统是一个基于Spring Boot的YOLO模型任务管理平台，支持：

- 📸 **数据管理**: 上传和管理训练/检测用的图片数据
- 🤖 **模型管理**: 上传和管理YOLO模型文件
- ⚙️ **配置管理**: 管理YOLO任务所需的YAML配置文件
- 🎯 **任务管理**: 创建和执行YOLO检测任务
- 🐳 **Docker集成**: 自动创建Docker容器执行检测任务

## 🚀 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Docker Desktop/Engine

### 快速启动

1. **初始化数据库**
   ```bash
   ./scripts/init-db.sh
   ```

2. **启动应用**
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=dev
   ```

3. **访问应用**
   - Swagger UI: http://localhost:81/swagger-ui.html
   - API文档: http://localhost:81/api-docs

详细说明请参考：[部署指南](profile/部署指南.md)

## 📚 文档导航

### 📖 [项目描述](profile/项目描述.md)
- 系统架构和设计说明
- 项目统计和功能概览
- 核心模块介绍
- 项目结构说明

### 💻 [开发指南](profile/开发指南.md)
- 代码规范和命名规范
- 开发流程和最佳实践
- 测试指南
- 扩展开发说明

### 🚀 [部署指南](profile/部署指南.md)
- 环境要求和准备
- 开发环境部署
- 生产环境部署
- Docker部署方案
- 故障排除

### 📡 [API文档](profile/API文档.md)
- API使用说明和示例
- 数据管理API
- 模型管理API
- 配置管理API
- 任务管理API

## 🔧 技术栈

- **后端框架**: Spring Boot 3.x
- **数据访问**: Spring Data JPA
- **数据库**: MySQL 8.0+
- **文件存储**: 本地文件系统（支持扩展MinIO）
- **容器化**: Docker + Docker Java API
- **API文档**: Swagger/OpenAPI
- **异步处理**: Spring @Async
- **构建工具**: Maven

## 📊 项目统计

- **Java文件**: 69个
- **API接口**: 25个RESTful接口
- **开发阶段**: 9个阶段（全部完成）

## 🎯 核心功能

### 1. 数据管理
- ✅ 支持多种图片格式（jpg, png, gif, bmp, webp）
- ✅ 文件自动重命名（防止冲突）
- ✅ 文件大小验证（最大10GB）
- ✅ 分页查询和多条件筛选

### 2. 模型管理
- ✅ 支持多种模型格式（.pt, .onnx, .torch, .pth, .weights）
- ✅ 模型类型识别
- ✅ 版本管理
- ✅ Docker镜像自动配置

### 3. 配置管理
- ✅ YAML文件上传
- ✅ YAML内容直接输入
- ✅ YAML格式验证
- ✅ 配置版本管理

### 4. 任务管理
- ✅ 任务创建（关联数据、模型、配置）
- ✅ 任务状态跟踪（PENDING, RUNNING, COMPLETED, FAILED, CANCELLED）
- ✅ 异步任务执行
- ✅ 任务结果获取
- ✅ 任务日志查看
- ✅ 任务取消功能

### 5. 任务执行
- ✅ Docker容器自动创建
- ✅ YOLO命令自动构建
- ✅ 异步执行（不阻塞主线程）
- ✅ 结果自动提取和保存
- ✅ 资源自动清理
- ✅ 错误处理和日志记录

## 📞 技术支持

如有问题，请参考：
1. [项目描述](profile/项目描述.md) - 系统架构和技术细节
2. [API文档](profile/API文档.md) - API使用说明
3. [部署指南](profile/部署指南.md) - 部署和配置说明

## 📄 许可证

[待添加]

---

**当前版本**: 1.0.0  
**最后更新**: 2024年12月
