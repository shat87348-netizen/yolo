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
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - API文档: http://localhost:8080/api-docs

详细说明请参考：[快速开始指南](QUICKSTART.md)

## 📚 文档导航

### 🏗️ 架构设计
- [系统架构](architecture.md) - 系统架构和设计说明
- [项目计划](project-plan.md) - 详细的开发计划
- [项目总结](project-summary.md) - 项目完成情况总结

### 🚀 部署文档
- [部署指南](deployment-guide.md) - 详细的部署说明
- [环境准备](phase0-setup-guide.md) - 环境配置详细说明

### 📖 使用文档
- [API使用指南](api-guide.md) - API使用说明和示例
- [用户操作手册](user-manual.md) - 用户操作说明

### 💻 开发文档
- [开发指南](development-guide.md) - 代码规范和开发流程

### 📝 阶段总结
- [阶段0-9总结](phase0-summary.md) - 各阶段开发总结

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
- **文档文件**: 21个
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
1. [环境准备指南](phase0-setup-guide.md) - 常见问题解答
2. [架构设计文档](architecture.md) - 技术细节
3. [API使用指南](api-guide.md) - API使用说明

## 📄 许可证

[待添加]

---

**当前版本**: 1.0.0  
**最后更新**: 2024年12月

