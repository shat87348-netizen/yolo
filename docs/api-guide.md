# YOLO目标检测系统 - API使用指南

## 📋 目录

1. [API概述](#api概述)
2. [认证说明](#认证说明)
3. [数据管理API](#数据管理api)
4. [模型管理API](#模型管理api)
5. [配置管理API](#配置管理api)
6. [任务管理API](#任务管理api)
7. [错误处理](#错误处理)
8. [示例代码](#示例代码)

---

## API概述

### 基础URL
```
开发环境: http://localhost:8080
生产环境: http://your-server-ip:8080
```

### API文档
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/api-docs

### 响应格式
所有API响应都遵循统一格式：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": "2024-12-23T10:00:00"
}
```

---

## 认证说明

当前版本暂未实现认证机制，所有API都可以直接访问。  
**生产环境建议添加认证和授权机制。**

---

## 数据管理API

### 1. 上传图片

**接口**: `POST /api/data/upload`

**请求**:
```bash
curl -X POST http://localhost:8080/api/data/upload \
  -F "file=@image.jpg" \
  -F "description=测试图片" \
  -F "uploader=admin"
```

**响应**:
```json
{
  "code": 200,
  "message": "上传成功",
  "data": {
    "id": 1,
    "fileName": "20241223100000_abc123.jpg",
    "originalFileName": "image.jpg",
    "filePath": "./data/data/20241223100000_abc123.jpg",
    "fileSize": 102400,
    "fileType": "image/jpeg",
    "uploadTime": "2024-12-23T10:00:00"
  }
}
```

### 2. 查询图片列表

**接口**: `GET /api/data`

**请求参数**:
- `page`: 页码（从0开始，默认0）
- `size`: 每页大小（默认10）
- `status`: 状态（0:正常, 1:已删除）
- `uploader`: 上传者
- `fileType`: 文件类型
- `fileName`: 文件名（模糊查询）

**示例**:
```bash
curl "http://localhost:8080/api/data?page=0&size=10&status=0"
```

### 3. 获取图片详情

**接口**: `GET /api/data/{id}`

**示例**:
```bash
curl http://localhost:8080/api/data/1
```

### 4. 下载图片

**接口**: `GET /api/data/{id}/download`

**示例**:
```bash
curl -O http://localhost:8080/api/data/1/download
```

### 5. 更新图片信息

**接口**: `PUT /api/data/{id}`

**请求**:
```json
{
  "description": "新的描述信息"
}
```

### 6. 删除图片

**接口**: `DELETE /api/data/{id}`

---

## 模型管理API

### 1. 上传模型

**接口**: `POST /api/model/upload`

**请求**:
```bash
curl -X POST http://localhost:8080/api/model/upload \
  -F "file=@yolov8.pt" \
  -F "modelName=yolov8n" \
  -F "version=1.0" \
  -F "modelType=yolov8" \
  -F "description=YOLOv8 Nano模型"
```

### 2. 查询模型列表

**接口**: `GET /api/model`

**请求参数**:
- `page`: 页码
- `size`: 每页大小
- `status`: 状态
- `modelType`: 模型类型
- `uploader`: 上传者

### 3. 下载模型

**接口**: `GET /api/model/{id}/download`

---

## 配置管理API

### 1. 创建配置（文件上传）

**接口**: `POST /api/config`

**请求**:
```bash
curl -X POST http://localhost:8080/api/config \
  -F "configName=default_config" \
  -F "file=@config.yaml" \
  -F "description=默认配置"
```

### 2. 创建配置（直接输入内容）

**请求**:
```bash
curl -X POST http://localhost:8080/api/config \
  -F "configName=default_config" \
  -F "content=path: /data
train: images/train
val: images/val
nc: 80" \
  -F "description=默认配置"
```

### 3. 验证YAML格式

**接口**: `POST /api/config/validate`

**请求**:
```bash
curl -X POST http://localhost:8080/api/config/validate \
  -F "content=path: /data
train: images/train"
```

---

## 任务管理API

### 1. 创建任务

**接口**: `POST /api/task`

**请求**:
```json
{
  "taskName": "目标检测任务001",
  "description": "检测图片中的目标",
  "dataIds": [1, 2, 3],
  "modelId": 1,
  "yamlConfigId": 1,
  "creator": "admin"
}
```

**示例**:
```bash
curl -X POST http://localhost:8080/api/task \
  -H "Content-Type: application/json" \
  -d '{
    "taskName": "测试任务",
    "dataIds": [1],
    "modelId": 1,
    "yamlConfigId": 1,
    "creator": "admin"
  }'
```

### 2. 执行任务

**接口**: `POST /api/task/{id}/execute`

**示例**:
```bash
curl -X POST http://localhost:8080/api/task/1/execute
```

**注意**: 任务执行是异步的，需要轮询查询任务状态。

### 3. 查询任务状态

**接口**: `GET /api/task/{id}/status`

**响应**:
```json
{
  "code": 200,
  "data": {
    "taskId": 1,
    "status": "RUNNING",
    "message": "任务执行中",
    "startTime": "2024-12-23T10:00:00",
    "duration": 120,
    "errorMessage": null
  }
}
```

### 4. 获取任务结果

**接口**: `GET /api/task/{id}/result`

**示例**:
```bash
curl -O http://localhost:8080/api/task/1/result
```

### 5. 获取任务日志

**接口**: `GET /api/task/{id}/logs?tail=100`

---

## 错误处理

### 错误响应格式
```json
{
  "code": 404,
  "message": "资源不存在",
  "data": null,
  "timestamp": "2024-12-23T10:00:00"
}
```

### 常见错误码
- `200`: 成功
- `400`: 请求参数错误
- `404`: 资源不存在
- `500`: 服务器内部错误
- `1001`: 文件上传失败
- `2001`: Docker操作失败
- `3001`: 任务执行失败

---

## 示例代码

### Java示例
```java
// 使用RestTemplate
RestTemplate restTemplate = new RestTemplate();
String url = "http://localhost:8080/api/data/upload";

MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
body.add("file", new FileSystemResource("image.jpg"));
body.add("description", "测试图片");

HttpHeaders headers = new HttpHeaders();
headers.setContentType(MediaType.MULTIPART_FORM_DATA);

HttpEntity<MultiValueMap<String, Object>> requestEntity = 
    new HttpEntity<>(body, headers);

ResponseEntity<ApiResponse> response = restTemplate.postForEntity(
    url, requestEntity, ApiResponse.class);
```

### Python示例
```python
import requests

# 上传图片
url = "http://localhost:8080/api/data/upload"
files = {'file': open('image.jpg', 'rb')}
data = {'description': '测试图片', 'uploader': 'admin'}
response = requests.post(url, files=files, data=data)
print(response.json())

# 创建任务
url = "http://localhost:8080/api/task"
data = {
    "taskName": "测试任务",
    "dataIds": [1],
    "modelId": 1,
    "yamlConfigId": 1,
    "creator": "admin"
}
response = requests.post(url, json=data)
print(response.json())

# 执行任务
task_id = response.json()['data']['id']
url = f"http://localhost:8080/api/task/{task_id}/execute"
response = requests.post(url)
print(response.json())

# 查询状态
url = f"http://localhost:8080/api/task/{task_id}/status"
while True:
    response = requests.get(url)
    status = response.json()['data']['status']
    print(f"任务状态: {status}")
    if status in ['COMPLETED', 'FAILED', 'CANCELLED']:
        break
    time.sleep(5)
```

### JavaScript示例
```javascript
// 上传图片
const formData = new FormData();
formData.append('file', fileInput.files[0]);
formData.append('description', '测试图片');

fetch('http://localhost:8080/api/data/upload', {
    method: 'POST',
    body: formData
})
.then(response => response.json())
.then(data => console.log(data));

// 创建并执行任务
const taskData = {
    taskName: '测试任务',
    dataIds: [1],
    modelId: 1,
    yamlConfigId: 1,
    creator: 'admin'
};

fetch('http://localhost:8080/api/task', {
    method: 'POST',
    headers: {'Content-Type': 'application/json'},
    body: JSON.stringify(taskData)
})
.then(response => response.json())
.then(data => {
    const taskId = data.data.id;
    // 执行任务
    return fetch(`http://localhost:8080/api/task/${taskId}/execute`, {
        method: 'POST'
    });
})
.then(response => response.json())
.then(data => console.log(data));
```

---

## 完整工作流示例

### 1. 上传图片
```bash
curl -X POST http://localhost:8080/api/data/upload \
  -F "file=@test.jpg" \
  -F "description=测试图片"
```

### 2. 上传模型
```bash
curl -X POST http://localhost:8080/api/model/upload \
  -F "file=@yolov8.pt" \
  -F "modelName=yolov8n" \
  -F "modelType=yolov8"
```

### 3. 创建配置
```bash
curl -X POST http://localhost:8080/api/config \
  -F "configName=default" \
  -F "content=path: /data
train: images/train
val: images/val
nc: 80"
```

### 4. 创建任务
```bash
curl -X POST http://localhost:8080/api/task \
  -H "Content-Type: application/json" \
  -d '{
    "taskName": "检测任务",
    "dataIds": [1],
    "modelId": 1,
    "yamlConfigId": 1
  }'
```

### 5. 执行任务
```bash
curl -X POST http://localhost:8080/api/task/1/execute
```

### 6. 查询状态
```bash
curl http://localhost:8080/api/task/1/status
```

### 7. 获取结果
```bash
curl -O http://localhost:8080/api/task/1/result
```

---

**最后更新**: 2024年12月

