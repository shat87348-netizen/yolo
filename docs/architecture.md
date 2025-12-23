# YOLO目标检测系统架构设计文档

## 1. 项目概述

本项目是一个基于Java的YOLO目标检测任务管理系统，通过Web接口接收浏览器请求，管理训练数据、YOLO模型和检测任务，并通过Docker容器执行YOLO模型推理。

## 2. 技术栈

### 2.1 后端框架
- **Spring Boot 3.x**: 主框架
- **Spring Web**: RESTful API
- **Spring Data JPA**: 数据持久化
- **Spring Boot Validation**: 参数校验

### 2.2 数据库
- **MySQL 8.0+**: 关系型数据库，存储业务数据
- **MinIO/本地文件系统**: 存储图片、模型文件、YAML配置文件

### 2.3 Docker集成
- **Docker Java API**: 管理Docker容器
- **YOLO Docker镜像**: 预构建的YOLO推理环境

### 2.4 其他
- **Lombok**: 简化代码
- **MapStruct**: 对象映射
- **Swagger/OpenAPI**: API文档

## 3. 系统架构

```
┌─────────────────────────────────────────────────────────┐
│                    Web Browser                           │
└────────────────────┬────────────────────────────────────┘
                     │ HTTP/REST
┌────────────────────▼────────────────────────────────────┐
│              Spring Boot Application                     │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │ 数据管理模块  │  │ 模型管理模块  │  │ 任务管理模块  │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
│         │                  │                  │          │
│         └──────────────────┼──────────────────┘          │
│                            │                             │
│                    ┌───────▼────────┐                    │
│                    │  任务执行引擎   │                    │
│                    └───────┬────────┘                    │
└────────────────────────────┼─────────────────────────────┘
                             │
                    ┌────────▼────────┐
                    │  Docker Engine  │
                    │  (YOLO容器)     │
                    └─────────────────┘
```

## 4. 模块设计

### 4.1 数据管理模块 (Data Management)

#### 4.1.1 功能描述
- 管理训练/检测用的图片数据
- 支持图片上传、下载、删除、查询
- 支持图片元数据管理（文件名、大小、上传时间等）

#### 4.1.2 核心实体
```java
@Data
@Entity
@Table(name = "training_data")
public class TrainingData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String fileName;          // 文件名
    private String originalFileName;  // 原始文件名
    private String filePath;          // 文件存储路径
    private Long fileSize;            // 文件大小（字节）
    private String fileType;          // 文件类型（image/jpeg, image/png等）
    private String description;       // 描述信息
    private LocalDateTime uploadTime; // 上传时间
    private LocalDateTime updateTime; // 更新时间
    private String uploader;          // 上传者
    private Integer status;           // 状态（0:正常, 1:已删除）
}
```

#### 4.1.3 API接口
- `POST /api/data/upload` - 上传图片
- `GET /api/data` - 查询图片列表（支持分页、筛选）
- `GET /api/data/{id}` - 获取图片详情
- `GET /api/data/{id}/download` - 下载图片
- `PUT /api/data/{id}` - 更新图片信息
- `DELETE /api/data/{id}` - 删除图片

### 4.2 模型管理模块 (Model Management)

#### 4.2.1 功能描述
- 管理YOLO模型文件（.pt, .onnx等格式）
- 支持模型版本管理
- 支持模型元数据管理

#### 4.2.2 核心实体
```java
@Data
@Entity
@Table(name = "yolo_model")
public class YoloModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String modelName;         // 模型名称
    private String version;          // 模型版本
    private String modelType;         // 模型类型（yolov5, yolov8等）
    private String filePath;          // 模型文件路径
    private Long fileSize;            // 文件大小
    private String description;       // 描述信息
    private LocalDateTime uploadTime; // 上传时间
    private LocalDateTime updateTime; // 更新时间
    private String uploader;          // 上传者
    private Integer status;           // 状态（0:可用, 1:已删除）
    private String dockerImage;       // 对应的Docker镜像名称
}
```

#### 4.2.3 API接口
- `POST /api/model/upload` - 上传模型文件
- `GET /api/model` - 查询模型列表
- `GET /api/model/{id}` - 获取模型详情
- `GET /api/model/{id}/download` - 下载模型文件
- `PUT /api/model/{id}` - 更新模型信息
- `DELETE /api/model/{id}` - 删除模型

### 4.3 任务管理模块 (Task Management)

#### 4.3.1 功能描述
- 管理YOLO检测任务
- 任务状态跟踪（待执行、执行中、已完成、失败）
- 任务结果管理

#### 4.3.2 核心实体
```java
@Data
@Entity
@Table(name = "detection_task")
public class DetectionTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String taskName;          // 任务名称
    private String description;       // 任务描述
    
    // 关联数据
    @ManyToMany
    @JoinTable(name = "task_data",
               joinColumns = @JoinColumn(name = "task_id"),
               inverseJoinColumns = @JoinColumn(name = "data_id"))
    private List<TrainingData> trainingDataList; // 选择的图片数据
    
    // 关联模型
    @ManyToOne
    @JoinColumn(name = "model_id")
    private YoloModel yoloModel;      // 选择的模型
    
    private String yamlConfigPath;    // YAML配置文件路径
    private String yamlConfigContent; // YAML配置内容（可选，用于存储）
    
    // Docker相关
    private String containerId;       // Docker容器ID
    private String containerName;     // Docker容器名称
    private String dockerImage;       // 使用的Docker镜像
    
    // 任务状态
    @Enumerated(EnumType.STRING)
    private TaskStatus status;        // 任务状态
    
    // 结果
    private String resultPath;        // 结果文件路径
    private String resultUrl;         // 结果访问URL
    private String errorMessage;      // 错误信息
    
    // 时间信息
    private LocalDateTime createTime; // 创建时间
    private LocalDateTime startTime;  // 开始执行时间
    private LocalDateTime endTime;    // 结束时间
    
    private String creator;           // 创建者
}

public enum TaskStatus {
    PENDING,      // 待执行
    RUNNING,      // 执行中
    COMPLETED,    // 已完成
    FAILED,       // 失败
    CANCELLED     // 已取消
}
```

#### 4.3.3 API接口
- `POST /api/task` - 创建任务
- `GET /api/task` - 查询任务列表
- `GET /api/task/{id}` - 获取任务详情
- `GET /api/task/{id}/status` - 获取任务状态
- `GET /api/task/{id}/result` - 获取任务结果
- `PUT /api/task/{id}` - 更新任务信息
- `POST /api/task/{id}/execute` - 执行任务
- `POST /api/task/{id}/cancel` - 取消任务
- `DELETE /api/task/{id}` - 删除任务

### 4.4 YAML配置管理

#### 4.4.1 功能描述
- 管理YOLO任务所需的YAML配置文件
- 支持配置模板管理

#### 4.4.2 核心实体
```java
@Data
@Entity
@Table(name = "yaml_config")
public class YamlConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String configName;        // 配置名称
    private String filePath;          // 文件路径
    private String content;           // 配置内容
    private String description;       // 描述
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer status;           // 状态
}
```

#### 4.4.3 API接口
- `POST /api/config` - 创建/上传YAML配置
- `GET /api/config` - 查询配置列表
- `GET /api/config/{id}` - 获取配置详情
- `PUT /api/config/{id}` - 更新配置
- `DELETE /api/config/{id}` - 删除配置

## 5. 任务执行流程

### 5.1 流程图
```
创建任务
   │
   ├─> 选择数据（TrainingData）
   ├─> 选择模型（YoloModel）
   ├─> 选择YAML配置
   │
   ▼
验证任务参数
   │
   ▼
准备执行环境
   │
   ├─> 检查Docker环境
   ├─> 准备数据文件（挂载到容器）
   ├─> 准备模型文件（挂载到容器）
   ├─> 准备YAML配置（挂载到容器）
   │
   ▼
创建Docker容器
   │
   ├─> 使用YOLO镜像创建容器
   ├─> 挂载数据目录
   ├─> 挂载模型目录
   ├─> 挂载配置目录
   ├─> 挂载结果输出目录
   │
   ▼
执行检测任务
   │
   ├─> 在容器中执行YOLO命令
   ├─> 监控容器状态
   ├─> 捕获输出日志
   │
   ▼
处理结果
   │
   ├─> 从容器中提取结果文件
   ├─> 保存结果到存储系统
   ├─> 更新任务状态
   ├─> 清理临时资源
   │
   ▼
任务完成
```

### 5.2 任务执行引擎设计

```java
@Service
public class TaskExecutionEngine {
    
    @Autowired
    private DockerService dockerService;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    /**
     * 执行检测任务
     */
    public void executeTask(DetectionTask task) {
        try {
            // 1. 更新任务状态为执行中
            task.setStatus(TaskStatus.RUNNING);
            task.setStartTime(LocalDateTime.now());
            taskRepository.save(task);
            
            // 2. 准备文件路径
            String dataDir = prepareDataFiles(task);
            String modelPath = prepareModelFile(task);
            String yamlPath = prepareYamlConfig(task);
            String outputDir = prepareOutputDirectory(task);
            
            // 3. 创建Docker容器
            String containerId = dockerService.createContainer(
                task.getDockerImage(),
                dataDir,
                modelPath,
                yamlPath,
                outputDir
            );
            task.setContainerId(containerId);
            taskRepository.save(task);
            
            // 4. 启动容器并执行任务
            dockerService.startContainer(containerId);
            
            // 5. 执行YOLO命令
            String command = buildYoloCommand(task, dataDir, modelPath, yamlPath, outputDir);
            dockerService.executeCommand(containerId, command);
            
            // 6. 等待任务完成并监控
            waitForCompletion(containerId, task);
            
            // 7. 提取结果
            extractResults(containerId, outputDir, task);
            
            // 8. 更新任务状态
            task.setStatus(TaskStatus.COMPLETED);
            task.setEndTime(LocalDateTime.now());
            taskRepository.save(task);
            
        } catch (Exception e) {
            task.setStatus(TaskStatus.FAILED);
            task.setErrorMessage(e.getMessage());
            task.setEndTime(LocalDateTime.now());
            taskRepository.save(task);
            throw new TaskExecutionException("任务执行失败", e);
        } finally {
            // 清理资源
            cleanupResources(task);
        }
    }
    
    private String buildYoloCommand(DetectionTask task, String dataDir, 
                                   String modelPath, String yamlPath, String outputDir) {
        // 构建YOLO执行命令
        // 例如: python detect.py --source {dataDir} --weights {modelPath} --data {yamlPath} --project {outputDir}
        return String.format(
            "python detect.py --source %s --weights %s --data %s --project %s",
            dataDir, modelPath, yamlPath, outputDir
        );
    }
}
```

## 6. Docker服务设计

### 6.1 Docker服务接口
```java
@Service
public class DockerService {
    
    private DockerClient dockerClient;
    
    /**
     * 创建容器
     */
    public String createContainer(String image, String dataDir, 
                                 String modelPath, String yamlPath, String outputDir) {
        // 配置容器挂载
        List<Bind> binds = Arrays.asList(
            new Bind(dataDir, new Volume("/data")),
            new Bind(modelPath, new Volume("/model")),
            new Bind(yamlPath, new Volume("/config")),
            new Bind(outputDir, new Volume("/output"))
        );
        
        CreateContainerResponse container = dockerClient.createContainerCmd(image)
            .withBinds(binds)
            .withCmd("tail", "-f", "/dev/null") // 保持容器运行
            .exec();
            
        return container.getId();
    }
    
    /**
     * 启动容器
     */
    public void startContainer(String containerId) {
        dockerClient.startContainerCmd(containerId).exec();
    }
    
    /**
     * 在容器中执行命令
     */
    public void executeCommand(String containerId, String command) {
        ExecCreateCmdResponse execResponse = dockerClient.execCreateCmd(containerId)
            .withCmd("sh", "-c", command)
            .withAttachStdout(true)
            .withAttachStderr(true)
            .exec();
            
        dockerClient.execStartCmd(execResponse.getId())
            .exec(new ExecStartResultCallback())
            .awaitCompletion();
    }
    
    /**
     * 停止并删除容器
     */
    public void removeContainer(String containerId) {
        try {
            dockerClient.stopContainerCmd(containerId).exec();
        } catch (Exception e) {
            // 忽略停止错误
        }
        dockerClient.removeContainerCmd(containerId).exec();
    }
}
```

## 7. 项目目录结构

```
backend/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── yolo/
│       │           └── detection/
│       │               ├── YoloDetectionApplication.java
│       │               ├── config/
│       │               │   ├── DockerConfig.java
│       │               │   ├── StorageConfig.java
│       │               │   └── SwaggerConfig.java
│       │               ├── controller/
│       │               │   ├── DataController.java
│       │               │   ├── ModelController.java
│       │               │   ├── TaskController.java
│       │               │   └── ConfigController.java
│       │               ├── service/
│       │               │   ├── DataService.java
│       │               │   ├── ModelService.java
│       │               │   ├── TaskService.java
│       │               │   ├── ConfigService.java
│       │               │   ├── TaskExecutionEngine.java
│       │               │   ├── DockerService.java
│       │               │   └── FileStorageService.java
│       │               ├── repository/
│       │               │   ├── TrainingDataRepository.java
│       │               │   ├── YoloModelRepository.java
│       │               │   ├── DetectionTaskRepository.java
│       │               │   └── YamlConfigRepository.java
│       │               ├── entity/
│       │               │   ├── TrainingData.java
│       │               │   ├── YoloModel.java
│       │               │   ├── DetectionTask.java
│       │               │   └── YamlConfig.java
│       │               ├── dto/
│       │               │   ├── request/
│       │               │   │   ├── TaskCreateRequest.java
│       │               │   │   ├── DataUploadRequest.java
│       │               │   │   └── ModelUploadRequest.java
│       │               │   └── response/
│       │               │       ├── TaskResponse.java
│       │               │       ├── DataResponse.java
│       │               │       └── ModelResponse.java
│       │               ├── exception/
│       │               │   ├── GlobalExceptionHandler.java
│       │               │   ├── TaskExecutionException.java
│       │               │   └── ResourceNotFoundException.java
│       │               └── util/
│       │                   ├── FileUtils.java
│       │                   └── DockerUtils.java
│       └── resources/
│           ├── application.yml
│           ├── application-dev.yml
│           ├── application-prod.yml
│           └── db/
│               └── migration/
│                   └── V1__init.sql
├── docs/
│   └── architecture.md
├── docker/
│   ├── Dockerfile
│   └── docker-compose.yml
├── pom.xml
└── README.md
```

## 8. 数据库设计

### 8.1 表结构

#### training_data 表
```sql
CREATE TABLE training_data (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    file_name VARCHAR(255) NOT NULL,
    original_file_name VARCHAR(255),
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT,
    file_type VARCHAR(50),
    description TEXT,
    upload_time DATETIME,
    update_time DATETIME,
    uploader VARCHAR(100),
    status INT DEFAULT 0,
    INDEX idx_status (status),
    INDEX idx_upload_time (upload_time)
);
```

#### yolo_model 表
```sql
CREATE TABLE yolo_model (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    model_name VARCHAR(255) NOT NULL,
    version VARCHAR(50),
    model_type VARCHAR(50),
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT,
    description TEXT,
    upload_time DATETIME,
    update_time DATETIME,
    uploader VARCHAR(100),
    status INT DEFAULT 0,
    docker_image VARCHAR(255),
    INDEX idx_status (status),
    INDEX idx_model_type (model_type)
);
```

#### detection_task 表
```sql
CREATE TABLE detection_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_name VARCHAR(255) NOT NULL,
    description TEXT,
    model_id BIGINT,
    yaml_config_path VARCHAR(500),
    yaml_config_content TEXT,
    container_id VARCHAR(100),
    container_name VARCHAR(255),
    docker_image VARCHAR(255),
    status VARCHAR(20) DEFAULT 'PENDING',
    result_path VARCHAR(500),
    result_url VARCHAR(500),
    error_message TEXT,
    create_time DATETIME,
    start_time DATETIME,
    end_time DATETIME,
    creator VARCHAR(100),
    FOREIGN KEY (model_id) REFERENCES yolo_model(id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
);
```

#### task_data 关联表
```sql
CREATE TABLE task_data (
    task_id BIGINT,
    data_id BIGINT,
    PRIMARY KEY (task_id, data_id),
    FOREIGN KEY (task_id) REFERENCES detection_task(id),
    FOREIGN KEY (data_id) REFERENCES training_data(id)
);
```

#### yaml_config 表
```sql
CREATE TABLE yaml_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500),
    content TEXT,
    description TEXT,
    create_time DATETIME,
    update_time DATETIME,
    status INT DEFAULT 0,
    INDEX idx_status (status)
);
```

## 9. 配置文件设计

### 9.1 application.yml
```yaml
spring:
  application:
    name: yolo-detection-system
  datasource:
    url: jdbc:mysql://localhost:3306/yolo_detection?useUnicode=true&characterEncoding=utf8&useSSL=false
    username: root
    password: password
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect
        format_sql: true

# 文件存储配置
storage:
  type: local  # local 或 minio
  local:
    base-path: /data/yolo-detection
    data-path: ${storage.local.base-path}/data
    model-path: ${storage.local.base-path}/models
    config-path: ${storage.local.base-path}/configs
    result-path: ${storage.local.base-path}/results
  minio:
    endpoint: http://localhost:9000
    access-key: minioadmin
    secret-key: minioadmin
    bucket-name: yolo-detection

# Docker配置
docker:
  host: unix:///var/run/docker.sock  # Linux/Mac
  # host: tcp://localhost:2375  # Windows
  network-mode: bridge
  default-image: ultralytics/yolov8:latest

# 任务配置
task:
  max-concurrent: 5  # 最大并发任务数
  timeout: 3600  # 任务超时时间（秒）
  cleanup-after-completion: true  # 完成后是否清理容器

server:
  port: 8080

logging:
  level:
    com.yolo.detection: DEBUG
    org.springframework.web: INFO
```

## 10. API设计示例

### 10.1 创建任务
```http
POST /api/task
Content-Type: application/json

{
  "taskName": "目标检测任务001",
  "description": "检测图片中的目标",
  "dataIds": [1, 2, 3],
  "modelId": 1,
  "yamlConfigId": 1
}
```

### 10.2 执行任务
```http
POST /api/task/1/execute
```

### 10.3 查询任务状态
```http
GET /api/task/1/status
```

响应：
```json
{
  "taskId": 1,
  "status": "RUNNING",
  "progress": 50,
  "message": "正在处理图片..."
}
```

## 11. 安全考虑

1. **文件上传安全**
   - 文件类型验证
   - 文件大小限制
   - 文件名安全处理（防止路径遍历）

2. **Docker安全**
   - 容器资源限制（CPU、内存）
   - 容器网络隔离
   - 定期清理未使用的容器

3. **API安全**
   - 参数校验
   - 异常处理
   - 日志记录

## 12. 扩展性考虑

1. **异步任务处理**
   - 使用消息队列（RabbitMQ/Kafka）处理任务
   - 支持任务优先级

2. **分布式部署**
   - 支持多节点部署
   - 任务负载均衡

3. **监控和日志**
   - 集成Prometheus监控
   - 集中式日志管理（ELK）

4. **缓存优化**
   - Redis缓存常用数据
   - 模型文件缓存

## 13. 部署方案

### 13.1 开发环境
- 本地MySQL数据库
- 本地Docker环境
- 本地文件存储

### 13.2 生产环境
- MySQL主从复制
- MinIO对象存储
- Docker Swarm/Kubernetes容器编排
- Nginx反向代理
- SSL证书配置

## 14. 开发计划

### Phase 1: 基础框架搭建
- [ ] 初始化Spring Boot项目
- [ ] 配置数据库连接
- [ ] 创建基础实体和Repository

### Phase 2: 数据管理模块
- [ ] 实现图片上传功能
- [ ] 实现图片查询、删除功能
- [ ] 文件存储服务

### Phase 3: 模型管理模块
- [ ] 实现模型上传功能
- [ ] 实现模型查询、删除功能

### Phase 4: 任务管理模块
- [ ] 实现任务创建、查询功能
- [ ] 实现Docker服务集成
- [ ] 实现任务执行引擎

### Phase 5: 测试和优化
- [ ] 单元测试
- [ ] 集成测试
- [ ] 性能优化

## 15. 注意事项

1. **Docker环境要求**
   - 确保Docker守护进程运行
   - 确保有足够的磁盘空间
   - 确保Docker API可访问

2. **文件存储**
   - 定期清理临时文件
   - 备份重要数据
   - 考虑使用对象存储服务

3. **任务执行**
   - 设置合理的超时时间
   - 监控容器资源使用
   - 处理异常情况

4. **性能优化**
   - 大文件上传使用分片上传
   - 任务执行使用线程池
   - 数据库查询优化

