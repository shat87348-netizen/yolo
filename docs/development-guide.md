# YOLO目标检测系统 - 开发指南

## 📋 目录

1. [代码规范](#代码规范)
2. [开发流程](#开发流程)
3. [测试指南](#测试指南)
4. [常见问题](#常见问题)
5. [扩展开发](#扩展开发)

---

## 代码规范

### 命名规范

1. **类名**: 使用大驼峰命名（PascalCase）
   ```java
   public class DataService {}
   ```

2. **方法名**: 使用小驼峰命名（camelCase）
   ```java
   public void uploadData() {}
   ```

3. **常量**: 使用全大写下划线分隔
   ```java
   private static final long MAX_FILE_SIZE = 10L * 1024 * 1024 * 1024;
   ```

4. **包名**: 全小写，使用点分隔
   ```java
   package com.yolo.detection.service;
   ```

### 代码风格

1. **使用Lombok**: 简化getter/setter
   ```java
   @Data
   @NoArgsConstructor
   @AllArgsConstructor
   public class TrainingData {}
   ```

2. **添加注释**: 类和方法都要添加JavaDoc注释
   ```java
   /**
    * 上传图片数据
    *
    * @param request 上传请求
    * @return 数据响应
    */
   ```

3. **异常处理**: 使用自定义异常，记录日志
   ```java
   try {
       // 业务逻辑
   } catch (Exception e) {
       log.error("操作失败", e);
       throw new BusinessException("操作失败", e);
   }
   ```

### 项目结构

```
com.yolo.detection/
├── config/          # 配置类
├── controller/      # 控制器层（REST API）
├── service/         # 服务层（业务逻辑）
│   └── impl/       # 服务实现
├── repository/      # 数据访问层
├── entity/          # 实体类
├── dto/             # 数据传输对象
│   ├── request/    # 请求DTO
│   └── response/    # 响应DTO
├── exception/       # 异常类
├── util/            # 工具类
└── annotation/     # 自定义注解
```

---

## 开发流程

### 1. 创建新功能

#### 步骤1: 创建实体类
```java
@Entity
@Table(name = "your_table")
@Data
public class YourEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // ... 其他字段
}
```

#### 步骤2: 创建Repository
```java
@Repository
public interface YourRepository extends JpaRepository<YourEntity, Long> {
    // 自定义查询方法
}
```

#### 步骤3: 创建DTO
```java
// Request DTO
@Data
public class YourRequest {
    // 请求字段
}

// Response DTO
@Data
public class YourResponse {
    // 响应字段
}
```

#### 步骤4: 创建Service
```java
public interface YourService {
    YourResponse create(YourRequest request);
    // ... 其他方法
}

@Service
public class YourServiceImpl implements YourService {
    // 实现方法
}
```

#### 步骤5: 创建Controller
```java
@RestController
@RequestMapping("/api/your")
public class YourController {
    @Autowired
    private YourService yourService;
    
    @PostMapping
    public ApiResponse<YourResponse> create(@RequestBody YourRequest request) {
        // 实现
    }
}
```

### 2. 代码提交规范

1. **提交前检查**:
   ```bash
   mvn clean compile
   mvn test
   ```

2. **提交信息格式**:
   ```
   [模块] 简短描述
   
   详细说明（可选）
   ```

   示例:
   ```
   [数据管理] 添加图片批量上传功能
   
   - 支持一次上传多个文件
   - 添加进度跟踪
   - 优化错误处理
   ```

---

## 测试指南

### 单元测试

#### 使用Mockito
```java
@ExtendWith(MockitoExtension.class)
class YourServiceTest {
    @Mock
    private YourRepository repository;
    
    @InjectMocks
    private YourServiceImpl service;
    
    @Test
    void testMethod() {
        // Given
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        
        // When
        YourResponse response = service.getById(1L);
        
        // Then
        assertNotNull(response);
        verify(repository, times(1)).findById(1L);
    }
}
```

### 集成测试

#### 使用MockMvc
```java
@WebMvcTest(YourController.class)
class YourControllerTest {
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private YourService service;
    
    @Test
    void testApi() throws Exception {
        mockMvc.perform(get("/api/your/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
```

### 运行测试

```bash
# 运行所有测试
mvn test

# 运行特定测试类
mvn test -Dtest=YourServiceTest

# 运行测试并生成覆盖率报告
mvn test jacoco:report
```

---

## 常见问题

### Q1: 如何添加新的API接口？

1. 在Controller中添加方法
2. 添加Swagger注解
3. 实现Service方法
4. 添加单元测试

### Q2: 如何添加新的数据库表？

1. 创建实体类
2. 创建Repository
3. 运行应用，JPA会自动创建表（开发环境）
4. 或手动执行SQL脚本

### Q3: 如何处理文件上传？

使用Spring的MultipartFile:
```java
@PostMapping("/upload")
public ApiResponse<?> upload(@RequestParam("file") MultipartFile file) {
    // 验证文件
    FileUtils.validateImageFile(file);
    
    // 保存文件
    String filePath = fileStorageService.saveFile(file, "subpath");
    
    // 保存到数据库
    // ...
}
```

### Q4: 如何实现异步任务？

使用@Async注解:
```java
@Async("taskExecutor")
public void executeAsync() {
    // 异步执行
}
```

### Q5: 如何添加日志？

使用Lombok的@Slf4j:
```java
@Slf4j
@Service
public class YourService {
    public void method() {
        log.info("操作开始");
        log.error("操作失败", e);
    }
}
```

---

## 扩展开发

### 添加新的存储类型

1. 实现FileStorageService接口
2. 创建新的实现类（如MinioStorageServiceImpl）
3. 在StorageConfig中添加配置
4. 在配置文件中切换存储类型

### 添加新的模型类型

1. 在DockerUtils中添加命令构建方法
2. 在YoloModel实体中添加模型类型
3. 更新模型验证逻辑

### 添加任务调度

1. 集成Spring Scheduler或Quartz
2. 创建定时任务类
3. 配置任务执行时间
4. 实现任务调度逻辑

---

## 调试技巧

### 1. 查看日志
```bash
tail -f logs/yolo-detection.log
```

### 2. 启用SQL日志
在application-dev.yml中:
```yaml
spring:
  jpa:
    show-sql: true
```

### 3. 使用Swagger测试
访问 http://localhost:8080/swagger-ui.html

### 4. 使用Postman
导入OpenAPI文档到Postman进行测试

---

**最后更新**: 2024年12月

