package com.yolo.detection.dto.request;

import lombok.Data;

/**
 * 配置更新请求DTO
 */
@Data
public class ConfigUpdateRequest {

    /**
     * 配置名称
     */
    private String configName;

    /**
     * 配置内容
     */
    private String content;

    /**
     * 描述信息
     */
    private String description;
}

