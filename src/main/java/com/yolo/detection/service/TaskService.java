package com.yolo.detection.service;

import com.yolo.detection.dto.request.TaskCreateRequest;
import com.yolo.detection.dto.request.TaskQueryRequest;
import com.yolo.detection.dto.request.TaskUpdateRequest;
import com.yolo.detection.dto.response.PageResponse;
import com.yolo.detection.dto.response.TaskResponse;
import com.yolo.detection.dto.response.TaskStatusResponse;

/**
 * 任务管理服务接口
 */
public interface TaskService {

    /**
     * 创建任务
     */
    TaskResponse createTask(TaskCreateRequest request);

    /**
     * 根据ID获取任务（包含关联数据）
     */
    TaskResponse getTaskById(Long id);

    /**
     * 分页查询任务列表
     */
    PageResponse<TaskResponse> listTasks(TaskQueryRequest request);

    /**
     * 更新任务信息
     */
    TaskResponse updateTask(Long id, TaskUpdateRequest request);

    /**
     * 删除任务
     */
    void deleteTask(Long id);

    /**
     * 获取任务状态
     */
    TaskStatusResponse getTaskStatus(Long id);

    /**
     * 取消任务
     */
    void cancelTask(Long id);
}

