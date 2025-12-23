package com.yolo.detection.dto.response;

import com.yolo.detection.entity.DetectionTask;
import com.yolo.detection.entity.TaskStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 任务响应DTO
 */
@Data
public class TaskResponse {

    private Long id;
    private String taskName;
    private String description;
    private List<Long> dataIds;
    private List<DataResponse> trainingDataList;
    private Long modelId;
    private ModelResponse yoloModel;
    private Long yamlConfigId;
    private String yamlConfigPath;
    private String containerId;
    private String containerName;
    private String dockerImage;
    private TaskStatus status;
    private String resultPath;
    private String resultUrl;
    private String errorMessage;
    private LocalDateTime createTime;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String creator;

    /**
     * 从实体转换为DTO
     */
    public static TaskResponse fromEntity(DetectionTask entity) {
        TaskResponse response = new TaskResponse();
        response.setId(entity.getId());
        response.setTaskName(entity.getTaskName());
        response.setDescription(entity.getDescription());
        
        // 设置数据ID列表
        if (entity.getTrainingDataList() != null) {
            response.setDataIds(entity.getTrainingDataList().stream()
                    .map(data -> data.getId())
                    .collect(Collectors.toList()));
            response.setTrainingDataList(entity.getTrainingDataList().stream()
                    .map(DataResponse::fromEntity)
                    .collect(Collectors.toList()));
        }
        
        // 设置模型信息
        if (entity.getYoloModel() != null) {
            response.setModelId(entity.getYoloModel().getId());
            response.setYoloModel(ModelResponse.fromEntity(entity.getYoloModel()));
        }
        
        response.setYamlConfigId(entity.getYamlConfigId());
        response.setYamlConfigPath(entity.getYamlConfigPath());
        response.setContainerId(entity.getContainerId());
        response.setContainerName(entity.getContainerName());
        response.setDockerImage(entity.getDockerImage());
        response.setStatus(entity.getStatus());
        response.setResultPath(entity.getResultPath());
        response.setResultUrl(entity.getResultUrl());
        response.setErrorMessage(entity.getErrorMessage());
        response.setCreateTime(entity.getCreateTime());
        response.setStartTime(entity.getStartTime());
        response.setEndTime(entity.getEndTime());
        response.setCreator(entity.getCreator());
        return response;
    }
}

