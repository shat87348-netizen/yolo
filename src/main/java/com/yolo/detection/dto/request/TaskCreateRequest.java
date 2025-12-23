package com.yolo.detection.dto.request;

import lombok.Data;

import java.util.List;

/**
 * 任务创建请求DTO
 */
@Data
public class TaskCreateRequest {

    /**
     * 任务名称
     */
    private String taskName;

    /**
     * 任务描述
     */
    private String description;

    /**
     * 数据ID列表（关联的图片数据）
     */
    private List<Long> dataIds;

    /**
     * 模型ID
     */
    private Long modelId;

    /**
     * YAML配置ID
     */
    private Long yamlConfigId;

    /**
     * 创建者
     */
    private String creator;
}

