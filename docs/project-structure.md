# 项目结构详细说明

本文档详细说明YOLO目标检测系统的完整项目结构，精确到每个文件。

## 📁 项目根目录

```
backend/
├── .gitignore                    # Git忽略文件配置
├── Dockerfile                    # Docker镜像构建文件
├── docker-compose.yml            # Docker Compose编排配置
├── DOCS.md                       # MkDocs文档工具使用指南
├── mkdocs.yml                    # MkDocs配置文件
├── pom.xml                       # Maven项目配置文件
├── QUICKSTART.md                 # 快速启动指南
├── README.md                     # 项目主README文档
├── requirements-docs.txt         # Python依赖（用于MkDocs）
├── data/                         # 文件存储目录（运行时生成）
│   ├── data/                     # 图片数据存储
│   ├── models/                   # 模型文件存储
│   ├── configs/                  # YAML配置存储
│   ├── results/                  # 任务结果存储
│   └── temp/                     # 临时文件存储
├── docs/                         # 文档目录
├── logs/                         # 日志目录（运行时生成）
├── scripts/                      # 脚本目录
├── site/                         # MkDocs构建输出（构建时生成）
├── src/                          # 源代码目录
└── target/                       # Maven构建输出（构建时生成）
```

---

## 📚 docs/ - 文档目录

```
docs/
├── README.md                     # 文档管理说明
├── index.md                      # 文档首页（MkDocs）
├── api-guide.md                  # API使用指南
├── architecture.md               # 系统架构设计文档
├── deployment-guide.md           # 部署指南
├── development-guide.md          # 开发指南
├── project-plan.md               # 项目开发计划（9个阶段）
├── project-summary.md            # 项目完成总结
├── project-structure.md           # 项目结构说明（本文档）
├── user-manual.md                # 用户操作手册
├── phase0-checklist.md           # 阶段0检查清单
├── phase0-setup-guide.md         # 阶段0环境准备指南
├── phase0-summary.md             # 阶段0完成总结
├── phase1-summary.md             # 阶段1完成总结
├── phase2-summary.md             # 阶段2完成总结
├── phase3-summary.md             # 阶段3完成总结
├── phase4-summary.md             # 阶段4完成总结
├── phase5-summary.md             # 阶段5完成总结
├── phase6-summary.md             # 阶段6完成总结
├── phase7-summary.md             # 阶段7完成总结
├── phase8-summary.md             # 阶段8完成总结
└── phase9-summary.md             # 阶段9完成总结
```

### 文档说明

- **README.md**: MkDocs文档管理说明
- **index.md**: 文档站点首页，包含项目简介和导航
- **api-guide.md**: 完整的API接口使用指南，包含示例代码
- **architecture.md**: 系统架构设计，包含数据库设计、API设计等
- **deployment-guide.md**: 详细的部署指南（开发/生产/Docker）
- **development-guide.md**: 代码规范、开发流程、测试指南
- **project-plan.md**: 9个阶段的详细开发计划
- **project-summary.md**: 项目完成情况总结
- **user-manual.md**: 用户操作手册，包含功能使用说明
- **phase0-9-summary.md**: 各阶段开发总结文档

---

## 🔧 scripts/ - 脚本目录

```
scripts/
├── README.md                     # 脚本使用说明
├── build-docs.sh                 # 构建MkDocs文档站点
├── build.sh                      # 构建项目（Maven）
├── check-environment.sh           # 检查开发环境
├── init-database.sql             # 数据库初始化SQL脚本
├── init-db.sh                    # 数据库初始化脚本（交互式）
├── setup-docker.sh               # Docker环境设置脚本
├── setup-docs.sh                 # MkDocs工具安装脚本
├── setup-storage.sh              # 创建文件存储目录
├── start-docs.sh                 # 启动MkDocs文档服务器
└── start.sh                      # 启动应用脚本
```

### 脚本说明

- **README.md**: 所有脚本的详细使用说明
- **build-docs.sh**: 构建MkDocs静态站点到`site/`目录
- **build.sh**: Maven项目构建脚本（clean + compile + test + package）
- **check-environment.sh**: 检查Java、Maven、MySQL、Docker等环境
- **init-database.sql**: 创建数据库和所有表的SQL脚本
- **init-db.sh**: 交互式数据库初始化脚本（支持密码输入）
- **setup-docker.sh**: 拉取YOLO Docker镜像
- **setup-docs.sh**: 安装MkDocs和相关Python依赖
- **setup-storage.sh**: 创建data目录下的所有子目录
- **start-docs.sh**: 启动MkDocs开发服务器（http://localhost:8000）
- **start.sh**: 启动Spring Boot应用的便捷脚本

---

## 💻 src/ - 源代码目录

### src/main/ - 主代码目录

```
src/main/
├── java/                         # Java源代码
│   └── com/yolo/detection/       # 主包路径
└── resources/                    # 资源文件
    ├── application.yml           # 主配置文件
    ├── application-dev.yml       # 开发环境配置
    └── application-prod.yml      # 生产环境配置
```

### src/main/java/com/yolo/detection/ - Java源代码结构

```
com/yolo/detection/
├── YoloDetectionApplication.java  # Spring Boot主应用类
├── annotation/                   # 自定义注解
│   ├── FileTypeValidator.java    # 文件类型验证器
│   └── ValidFileType.java        # 文件类型验证注解
├── config/                       # 配置类
│   ├── AsyncConfig.java          # 异步任务配置
│   ├── DockerConfig.java         # Docker客户端配置
│   ├── PerformanceConfig.java   # 性能优化配置
│   ├── SecurityConfig.java       # 安全配置（CORS等）
│   ├── StorageConfig.java        # 文件存储配置
│   └── SwaggerConfig.java        # Swagger/OpenAPI配置
├── controller/                   # REST控制器层
│   ├── ConfigController.java     # YAML配置管理API
│   ├── DataController.java       # 数据管理API
│   ├── ModelController.java      # 模型管理API
│   └── TaskController.java       # 任务管理API
├── dto/                          # 数据传输对象
│   ├── request/                  # 请求DTO
│   │   ├── ConfigCreateRequest.java      # 创建配置请求
│   │   ├── ConfigQueryRequest.java       # 查询配置请求
│   │   ├── ConfigUpdateRequest.java      # 更新配置请求
│   │   ├── DataQueryRequest.java         # 查询数据请求
│   │   ├── DataUpdateRequest.java        # 更新数据请求
│   │   ├── DataUploadRequest.java        # 上传数据请求
│   │   ├── ModelQueryRequest.java        # 查询模型请求
│   │   ├── ModelUpdateRequest.java       # 更新模型请求
│   │   ├── ModelUploadRequest.java       # 上传模型请求
│   │   ├── TaskCreateRequest.java        # 创建任务请求
│   │   ├── TaskQueryRequest.java         # 查询任务请求
│   │   └── TaskUpdateRequest.java        # 更新任务请求
│   └── response/                 # 响应DTO
│       ├── ApiResponse.java              # 统一API响应包装
│       ├── ConfigResponse.java           # 配置响应
│       ├── DataResponse.java             # 数据响应
│       ├── ModelResponse.java            # 模型响应
│       ├── PageResponse.java             # 分页响应
│       ├── ResponseCode.java             # 响应码枚举
│       ├── TaskResponse.java            # 任务响应
│       └── TaskStatusResponse.java       # 任务状态响应
├── entity/                       # JPA实体类
│   ├── DetectionTask.java        # 检测任务实体
│   ├── TaskStatus.java           # 任务状态枚举
│   ├── TrainingData.java         # 训练数据实体
│   ├── YamlConfig.java           # YAML配置实体
│   └── YoloModel.java            # YOLO模型实体
├── exception/                    # 异常类
│   ├── DockerException.java      # Docker操作异常
│   ├── FileUploadException.java  # 文件上传异常
│   ├── GlobalExceptionHandler.java  # 全局异常处理器
│   ├── ResourceNotFoundException.java  # 资源未找到异常
│   └── TaskExecutionException.java    # 任务执行异常
├── repository/                   # 数据访问层（Spring Data JPA）
│   ├── DetectionTaskRepository.java    # 任务Repository
│   ├── TrainingDataRepository.java     # 数据Repository
│   ├── YamlConfigRepository.java        # 配置Repository
│   └── YoloModelRepository.java         # 模型Repository
├── service/                      # 服务层
│   ├── impl/                     # 服务实现类
│   │   ├── ConfigServiceImpl.java       # 配置服务实现
│   │   ├── DataServiceImpl.java         # 数据服务实现
│   │   ├── DockerServiceImpl.java       # Docker服务实现
│   │   ├── FileStorageServiceImpl.java  # 文件存储服务实现
│   │   ├── ModelServiceImpl.java        # 模型服务实现
│   │   ├── TaskExecutionEngineImpl.java # 任务执行引擎实现
│   │   └── TaskServiceImpl.java         # 任务服务实现
│   ├── ConfigService.java        # 配置服务接口
│   ├── DataService.java          # 数据服务接口
│   ├── DockerService.java        # Docker服务接口
│   ├── FileStorageService.java   # 文件存储服务接口
│   ├── ModelService.java         # 模型服务接口
│   ├── TaskExecutionEngine.java # 任务执行引擎接口
│   └── TaskService.java         # 任务服务接口
└── util/                         # 工具类
    ├── DockerUtils.java          # Docker工具类
    ├── FileUtils.java            # 文件工具类
    └── YamlUtils.java             # YAML工具类
```

### 核心类说明

#### 主应用类
- **YoloDetectionApplication.java**: Spring Boot启动类，启用异步支持

#### 配置类（config/）
- **AsyncConfig.java**: 配置异步任务执行线程池
- **DockerConfig.java**: 配置Docker客户端连接
- **PerformanceConfig.java**: 性能优化配置（连接池等）
- **SecurityConfig.java**: 安全配置（CORS跨域等）
- **StorageConfig.java**: 文件存储路径配置
- **SwaggerConfig.java**: Swagger API文档配置

#### 控制器（controller/）
- **ConfigController.java**: YAML配置管理REST API（CRUD）
- **DataController.java**: 数据管理REST API（上传、查询、下载等）
- **ModelController.java**: 模型管理REST API（上传、查询、下载等）
- **TaskController.java**: 任务管理REST API（创建、执行、查询状态等）

#### 实体类（entity/）
- **DetectionTask.java**: 检测任务实体，包含任务状态、关联数据、模型、配置等
- **TaskStatus.java**: 任务状态枚举（PENDING, RUNNING, COMPLETED, FAILED, CANCELLED）
- **TrainingData.java**: 训练数据实体，存储图片文件信息
- **YamlConfig.java**: YAML配置实体，存储配置文件信息
- **YoloModel.java**: YOLO模型实体，存储模型文件信息

#### 服务层（service/）
- **ConfigService/ConfigServiceImpl**: YAML配置管理业务逻辑
- **DataService/DataServiceImpl**: 数据管理业务逻辑
- **DockerService/DockerServiceImpl**: Docker容器管理（创建、启动、停止、删除）
- **FileStorageService/FileStorageServiceImpl**: 文件存储抽象（支持本地/MinIO）
- **ModelService/ModelServiceImpl**: 模型管理业务逻辑
- **TaskExecutionEngine/TaskExecutionEngineImpl**: 任务执行引擎（异步执行YOLO任务）
- **TaskService/TaskServiceImpl**: 任务管理业务逻辑

#### 工具类（util/）
- **DockerUtils.java**: Docker命令构建工具（YOLOv5/YOLOv8命令）
- **FileUtils.java**: 文件操作工具（验证、命名、路径处理）
- **YamlUtils.java**: YAML解析和验证工具

### src/main/resources/ - 资源文件

```
resources/
├── application.yml               # 主配置文件
├── application-dev.yml           # 开发环境配置
└── application-prod.yml          # 生产环境配置
```

#### 配置文件说明

- **application.yml**: 主配置文件，包含通用配置（数据源、JPA、日志、Swagger等）
- **application-dev.yml**: 开发环境特定配置（ddl-auto=update、调试日志等）
- **application-prod.yml**: 生产环境特定配置（ddl-auto=validate、生产日志等）

---

## 🧪 src/test/ - 测试代码目录

```
src/test/
├── java/                         # 测试Java代码
│   └── com/yolo/detection/
│       ├── YoloDetectionApplicationTests.java  # 应用启动测试
│       ├── controller/
│       │   └── DataControllerTest.java          # 数据控制器测试
│       ├── service/
│       │   ├── DataServiceTest.java             # 数据服务测试
│       │   └── TaskServiceTest.java             # 任务服务测试
│       └── util/
│           └── FileUtilsTest.java                # 文件工具测试
└── resources/
    └── application-test.yml     # 测试环境配置
```

### 测试说明

- **YoloDetectionApplicationTests.java**: Spring Boot应用启动测试
- **DataControllerTest.java**: 数据管理API集成测试
- **DataServiceTest.java**: 数据服务单元测试
- **TaskServiceTest.java**: 任务服务单元测试
- **FileUtilsTest.java**: 文件工具类单元测试
- **application-test.yml**: 测试环境配置（使用H2内存数据库）

---

## 📦 根目录配置文件

### pom.xml
Maven项目配置文件，包含：
- 项目基本信息（groupId, artifactId, version）
- Spring Boot父依赖（3.2.0）
- 所有依赖库（Spring Boot、MySQL、Docker Java API、Swagger、Lombok等）
- 构建插件配置（Maven Compiler、Spring Boot Maven Plugin）

### Dockerfile
Docker镜像构建文件，用于构建应用镜像：
- 基于openjdk:17-jdk-slim
- 复制JAR包
- 配置JVM参数
- 暴露8080端口

### docker-compose.yml
Docker Compose编排配置：
- 应用服务（app）
- MySQL服务（mysql）
- 网络配置
- 卷挂载配置

### mkdocs.yml
MkDocs文档站点配置：
- 站点信息
- Material主题配置
- 导航结构
- 插件配置
- Markdown扩展

### requirements-docs.txt
Python依赖文件（用于MkDocs）：
- mkdocs
- mkdocs-material
- mkdocs-git-revision-date-localized-plugin
- pymdown-extensions

### .gitignore
Git忽略文件配置：
- Maven构建输出（target/）
- IDE配置文件（.idea/, .vscode/）
- 日志文件（logs/）
- 数据文件（data/）
- MkDocs构建输出（site/）

---

## 📊 文件统计

### Java文件统计
- **总Java文件**: 69个
  - 主代码: 64个
  - 测试代码: 5个

### 按模块统计
- **配置类**: 6个
- **控制器**: 4个
- **DTO类**: 20个（请求11个 + 响应9个）
- **实体类**: 5个
- **异常类**: 5个
- **Repository**: 4个
- **Service接口**: 7个
- **Service实现**: 7个
- **工具类**: 3个
- **注解**: 2个

### 文档文件统计
- **Markdown文档**: 21个
- **脚本文件**: 11个
- **配置文件**: 5个（YAML + SQL）

---

## 🔍 关键目录说明

### data/ - 文件存储目录（运行时生成）
- **data/data/**: 存储上传的图片数据
- **data/models/**: 存储YOLO模型文件
- **data/configs/**: 存储YAML配置文件
- **data/results/**: 存储任务执行结果
- **data/temp/**: 存储临时文件

### logs/ - 日志目录（运行时生成）
- **yolo-detection.log**: 应用主日志文件

### target/ - Maven构建输出（构建时生成）
- **classes/**: 编译后的class文件
- **test-classes/**: 测试编译后的class文件
- **yolo-detection-system-1.0.0.jar**: 打包后的JAR文件

### site/ - MkDocs构建输出（构建时生成）
- 静态HTML文档站点

---

## 📝 命名规范

### 包命名
- 主包: `com.yolo.detection`
- 子包: 按功能模块划分（controller, service, entity等）

### 类命名
- **实体类**: 使用名词，如`TrainingData`, `YoloModel`
- **控制器**: 以`Controller`结尾，如`DataController`
- **服务接口**: 以`Service`结尾，如`DataService`
- **服务实现**: 以`ServiceImpl`结尾，如`DataServiceImpl`
- **Repository**: 以`Repository`结尾，如`TrainingDataRepository`
- **DTO**: 请求以`Request`结尾，响应以`Response`结尾
- **异常类**: 以`Exception`结尾，如`ResourceNotFoundException`
- **工具类**: 以`Utils`结尾，如`FileUtils`

### 文件命名
- Java文件: 与类名相同，首字母大写
- 配置文件: 小写，使用连字符，如`application-dev.yml`
- 脚本文件: 小写，使用连字符，如`setup-storage.sh`

---

## 🎯 模块依赖关系

```
Controller层
    ↓
Service层（业务逻辑）
    ↓
Repository层（数据访问）
    ↓
Entity层（数据模型）
```

### 依赖说明
- Controller依赖Service
- Service依赖Repository和Util
- Repository依赖Entity
- Service实现依赖其他Service（如TaskService依赖DockerService）

---

**最后更新**: 2024年12月

