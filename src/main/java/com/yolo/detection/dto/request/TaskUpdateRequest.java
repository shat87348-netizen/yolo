package com.yolo.detection.dto.request;

import lombok.Data;

/**
 * 任务更新请求DTO
 */
@Data
public class TaskUpdateRequest {

    /**
     * 任务名称
     */
    private String taskName;

    /**
     * 任务描述
     */
    private String description;
}

