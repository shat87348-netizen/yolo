package com.yolo.detection.controller;

import com.yolo.detection.dto.request.TaskCreateRequest;
import com.yolo.detection.dto.request.TaskQueryRequest;
import com.yolo.detection.dto.request.TaskUpdateRequest;
import com.yolo.detection.dto.response.ApiResponse;
import com.yolo.detection.dto.response.PageResponse;
import com.yolo.detection.dto.response.TaskResponse;
import com.yolo.detection.dto.response.TaskStatusResponse;
import com.yolo.detection.service.DockerService;
import com.yolo.detection.service.TaskExecutionEngine;
import com.yolo.detection.service.TaskService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 任务管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/task")
@Tag(name = "任务管理", description = "检测任务管理API")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskExecutionEngine taskExecutionEngine;

    @Autowired
    private DockerService dockerService;

    @PostMapping
    @Operation(summary = "创建任务", description = "创建YOLO检测任务")
    public ApiResponse<TaskResponse> createTask(@Valid @RequestBody TaskCreateRequest request) {
        TaskResponse response = taskService.createTask(request);
        return ApiResponse.success("任务创建成功", response);
    }

    @GetMapping
    @Operation(summary = "查询任务列表", description = "分页查询任务列表，支持多种筛选条件")
    public ApiResponse<PageResponse<TaskResponse>> listTasks(@Valid TaskQueryRequest request) {
        PageResponse<TaskResponse> response = taskService.listTasks(request);
        return ApiResponse.success(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取任务详情", description = "根据ID获取任务详情（包含关联数据）")
    public ApiResponse<TaskResponse> getTaskById(
            @Parameter(description = "任务ID") @PathVariable Long id) {
        TaskResponse response = taskService.getTaskById(id);
        return ApiResponse.success(response);
    }

    @GetMapping("/{id}/status")
    @Operation(summary = "获取任务状态", description = "获取任务的详细状态信息")
    public ApiResponse<TaskStatusResponse> getTaskStatus(
            @Parameter(description = "任务ID") @PathVariable Long id) {
        TaskStatusResponse response = taskService.getTaskStatus(id);
        return ApiResponse.success(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新任务", description = "更新任务信息（仅限待执行状态）")
    public ApiResponse<TaskResponse> updateTask(
            @Parameter(description = "任务ID") @PathVariable Long id,
            @Valid @RequestBody TaskUpdateRequest request) {
        TaskResponse response = taskService.updateTask(id, request);
        return ApiResponse.success("任务更新成功", response);
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "取消任务", description = "取消正在执行的任务")
    public ApiResponse<Object> cancelTask(
            @Parameter(description = "任务ID") @PathVariable Long id) {
        taskService.cancelTask(id);
        return ApiResponse.success("任务取消成功");
    }

    @PostMapping("/{id}/execute")
    @Operation(summary = "执行任务", description = "执行YOLO检测任务（异步执行）")
    public ApiResponse<Object> executeTask(
            @Parameter(description = "任务ID") @PathVariable Long id) {
        taskExecutionEngine.executeTaskAsync(id);
        return ApiResponse.success("任务已提交执行");
    }

    @GetMapping("/{id}/result")
    @Operation(summary = "获取任务结果", description = "下载任务结果文件")
    public ResponseEntity<Resource> getTaskResult(
            @Parameter(description = "任务ID") @PathVariable Long id) {
        var task = taskService.getTaskById(id);
        
        if (task.getResultPath() == null || task.getResultPath().isEmpty()) {
            throw new com.yolo.detection.exception.ResourceNotFoundException("任务结果不存在");
        }

        java.io.File resultDir = new java.io.File(task.getResultPath());
        if (!resultDir.exists() || !resultDir.isDirectory()) {
            throw new com.yolo.detection.exception.ResourceNotFoundException("结果目录不存在");
        }

        // 查找结果文件（优先返回图片文件）
        java.io.File[] files = resultDir.listFiles((dir, name) -> 
            name.endsWith(".jpg") || name.endsWith(".png") || 
            name.endsWith(".json") || name.endsWith(".txt"));
        
        if (files == null || files.length == 0) {
            throw new com.yolo.detection.exception.ResourceNotFoundException("结果文件不存在");
        }

        // 返回第一个结果文件（或可以打包成zip返回所有文件）
        Resource resource = new org.springframework.core.io.FileSystemResource(files[0]);
        
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                        "attachment; filename=\"" + files[0].getName() + "\"")
                .body(resource);
    }

    @GetMapping("/{id}/logs")
    @Operation(summary = "获取任务日志", description = "获取任务执行日志")
    public ApiResponse<String> getTaskLogs(
            @Parameter(description = "任务ID") @PathVariable Long id,
            @Parameter(description = "日志行数") @RequestParam(value = "tail", defaultValue = "100") Integer tail) {
        var task = taskService.getTaskById(id);
        
        if (task.getContainerId() == null || task.getContainerId().isEmpty()) {
            return ApiResponse.success("任务尚未创建容器");
        }

        try {
            String logs = dockerService.getContainerLogs(task.getContainerId(), tail);
            return ApiResponse.success(logs);
        } catch (Exception e) {
            return ApiResponse.error(500, "获取日志失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除任务", description = "删除任务（如果正在运行会先取消）")
    public ApiResponse<Object> deleteTask(
            @Parameter(description = "任务ID") @PathVariable Long id) {
        taskService.deleteTask(id);
        return ApiResponse.success("任务删除成功");
    }
}

