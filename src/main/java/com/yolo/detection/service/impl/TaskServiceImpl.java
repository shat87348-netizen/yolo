package com.yolo.detection.service.impl;

import com.yolo.detection.dto.request.TaskCreateRequest;
import com.yolo.detection.dto.request.TaskQueryRequest;
import com.yolo.detection.dto.request.TaskUpdateRequest;
import com.yolo.detection.dto.response.PageResponse;
import com.yolo.detection.dto.response.TaskResponse;
import com.yolo.detection.dto.response.TaskStatusResponse;
import com.yolo.detection.entity.*;
import com.yolo.detection.exception.ResourceNotFoundException;
import com.yolo.detection.repository.DetectionTaskRepository;
import com.yolo.detection.repository.TrainingDataRepository;
import com.yolo.detection.repository.YamlConfigRepository;
import com.yolo.detection.repository.YoloModelRepository;
import com.yolo.detection.service.TaskExecutionEngine;
import com.yolo.detection.service.TaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 任务管理服务实现
 */
@Slf4j
@Service
public class TaskServiceImpl implements TaskService {

    @Autowired
    private DetectionTaskRepository detectionTaskRepository;

    @Autowired
    private TrainingDataRepository trainingDataRepository;

    @Autowired
    private YoloModelRepository yoloModelRepository;

    @Autowired
    private YamlConfigRepository yamlConfigRepository;

    @Autowired
    private TaskExecutionEngine taskExecutionEngine;

    @Override
    @Transactional
    public TaskResponse createTask(TaskCreateRequest request) {
        // 验证模型是否存在
        YoloModel yoloModel = yoloModelRepository.findByIdAndStatus(request.getModelId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("模型不存在，ID: " + request.getModelId()));

        // 验证数据是否存在
        List<TrainingData> trainingDataList = new ArrayList<>();
        if (request.getDataIds() != null && !request.getDataIds().isEmpty()) {
            for (Long dataId : request.getDataIds()) {
                TrainingData trainingData = trainingDataRepository.findByIdAndStatus(dataId, 0)
                        .orElseThrow(() -> new ResourceNotFoundException("数据不存在，ID: " + dataId));
                trainingDataList.add(trainingData);
            }
        }

        // 验证YAML配置是否存在（如果提供）
        YamlConfig yamlConfig = null;
        if (request.getYamlConfigId() != null) {
            yamlConfig = yamlConfigRepository.findByIdAndStatus(request.getYamlConfigId(), 0)
                    .orElseThrow(() -> new ResourceNotFoundException("配置不存在，ID: " + request.getYamlConfigId()));
        }

        // 创建任务实体
        DetectionTask task = new DetectionTask();
        task.setTaskName(request.getTaskName());
        task.setDescription(request.getDescription());
        task.setTrainingDataList(trainingDataList);
        task.setYoloModel(yoloModel);
        task.setYamlConfigId(request.getYamlConfigId());
        
        if (yamlConfig != null) {
            task.setYamlConfigPath(yamlConfig.getFilePath());
            task.setYamlConfigContent(yamlConfig.getContent());
        }
        
        task.setDockerImage(yoloModel.getDockerImage());
        task.setStatus(TaskStatus.PENDING);
        task.setCreator(request.getCreator());

        // 保存任务
        task = detectionTaskRepository.save(task);
        log.info("任务创建成功，ID: {}", task.getId());

        return TaskResponse.fromEntity(task);
    }

    @Override
    public TaskResponse getTaskById(Long id) {
        DetectionTask task = detectionTaskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("任务不存在，ID: " + id));
        return TaskResponse.fromEntity(task);
    }

    @Override
    public PageResponse<TaskResponse> listTasks(TaskQueryRequest request) {
        // 构建分页参数
        Pageable pageable = PageRequest.of(
                request.getPage() != null ? request.getPage() : 0,
                request.getSize() != null ? request.getSize() : 10,
                Sort.by(Sort.Direction.DESC, "createTime")
        );

        Page<DetectionTask> page;

        // 解析状态
        TaskStatus status = null;
        if (StringUtils.hasText(request.getStatus())) {
            try {
                status = TaskStatus.valueOf(request.getStatus().toUpperCase());
            } catch (IllegalArgumentException e) {
                log.warn("无效的任务状态: {}", request.getStatus());
            }
        }

        // 根据查询条件构建查询
        if (status != null && StringUtils.hasText(request.getCreator())) {
            page = detectionTaskRepository.findByStatusAndCreator(status, request.getCreator(), pageable);
        } else if (status != null) {
            page = detectionTaskRepository.findByStatus(status, pageable);
        } else if (StringUtils.hasText(request.getCreator())) {
            page = detectionTaskRepository.findByCreator(request.getCreator(), pageable);
        } else if (request.getModelId() != null) {
            page = detectionTaskRepository.findByYoloModelId(request.getModelId(), pageable);
        } else if (StringUtils.hasText(request.getTaskName())) {
            page = detectionTaskRepository.findByTaskNameContaining(request.getTaskName(), pageable);
        } else if (StringUtils.hasText(request.getStartTime()) && StringUtils.hasText(request.getEndTime())) {
            LocalDateTime startTime = LocalDateTime.parse(request.getStartTime(), 
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            LocalDateTime endTime = LocalDateTime.parse(request.getEndTime(), 
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            page = detectionTaskRepository.findByCreateTimeBetween(startTime, endTime, pageable);
        } else {
            // 默认查询所有任务
            page = detectionTaskRepository.findAll(pageable);
        }

        return PageResponse.of(page.map(TaskResponse::fromEntity));
    }

    @Override
    @Transactional
    public TaskResponse updateTask(Long id, TaskUpdateRequest request) {
        DetectionTask task = detectionTaskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("任务不存在，ID: " + id));

        // 只有PENDING状态的任务可以更新
        if (task.getStatus() != TaskStatus.PENDING) {
            throw new IllegalStateException("只有待执行状态的任务可以更新");
        }

        // 更新字段
        if (StringUtils.hasText(request.getTaskName())) {
            task.setTaskName(request.getTaskName());
        }
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
        }

        task = detectionTaskRepository.save(task);
        log.info("任务更新成功，ID: {}", id);

        return TaskResponse.fromEntity(task);
    }

    @Override
    @Transactional
    public void deleteTask(Long id) {
        DetectionTask task = detectionTaskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("任务不存在，ID: " + id));

        // 如果任务正在运行，先取消
        if (task.getStatus() == TaskStatus.RUNNING) {
            cancelTask(id);
        }

        detectionTaskRepository.delete(task);
        log.info("任务删除成功，ID: {}", id);
    }

    @Override
    public TaskStatusResponse getTaskStatus(Long id) {
        DetectionTask task = detectionTaskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("任务不存在，ID: " + id));

        TaskStatusResponse response = new TaskStatusResponse();
        response.setTaskId(task.getId());
        response.setStatus(task.getStatus());
        response.setStartTime(task.getStartTime());
        response.setEndTime(task.getEndTime());
        response.setErrorMessage(task.getErrorMessage());
        response.setResultPath(task.getResultPath());
        response.setResultUrl(task.getResultUrl());

        // 计算执行时长
        if (task.getStartTime() != null && task.getEndTime() != null) {
            Duration duration = Duration.between(task.getStartTime(), task.getEndTime());
            response.setDuration(duration.getSeconds());
        } else if (task.getStartTime() != null) {
            Duration duration = Duration.between(task.getStartTime(), LocalDateTime.now());
            response.setDuration(duration.getSeconds());
        }

        // 设置状态消息
        switch (task.getStatus()) {
            case PENDING:
                response.setMessage("任务待执行");
                break;
            case RUNNING:
                response.setMessage("任务执行中");
                break;
            case COMPLETED:
                response.setMessage("任务已完成");
                break;
            case FAILED:
                response.setMessage("任务执行失败");
                break;
            case CANCELLED:
                response.setMessage("任务已取消");
                break;
        }

        return response;
    }

    @Override
    @Transactional
    public void cancelTask(Long id) {
        DetectionTask task = detectionTaskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("任务不存在，ID: " + id));

        // 只有RUNNING状态的任务可以取消
        if (task.getStatus() != TaskStatus.RUNNING) {
            throw new IllegalStateException("只有执行中的任务可以取消");
        }

        // 更新任务状态
        task.setStatus(TaskStatus.CANCELLED);
        task.setEndTime(LocalDateTime.now());
        task.setErrorMessage("任务已取消");

        // 调用任务执行引擎取消任务
        try {
            taskExecutionEngine.cancelTaskExecution(id);
        } catch (Exception e) {
            log.error("取消任务执行失败", e);
        }

        detectionTaskRepository.save(task);
        log.info("任务取消成功，ID: {}", id);
    }
}

