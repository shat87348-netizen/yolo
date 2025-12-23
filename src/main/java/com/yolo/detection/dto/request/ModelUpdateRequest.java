package com.yolo.detection.dto.request;

import lombok.Data;

/**
 * 模型更新请求DTO
 */
@Data
public class ModelUpdateRequest {

    /**
     * 模型名称
     */
    private String modelName;

    /**
     * 模型版本
     */
    private String version;

    /**
     * 模型类型
     */
    private String modelType;

    /**
     * 描述信息
     */
    private String description;

    /**
     * Docker镜像名称
     */
    private String dockerImage;
}

