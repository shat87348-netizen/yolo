package com.yolo.detection.dto.response;

import com.yolo.detection.entity.YamlConfig;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 配置响应DTO
 */
@Data
public class ConfigResponse {

    private Long id;
    private String configName;
    private String filePath;
    private String content;
    private String description;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer status;

    /**
     * 从实体转换为DTO
     */
    public static ConfigResponse fromEntity(YamlConfig entity) {
        ConfigResponse response = new ConfigResponse();
        response.setId(entity.getId());
        response.setConfigName(entity.getConfigName());
        response.setFilePath(entity.getFilePath());
        response.setContent(entity.getContent());
        response.setDescription(entity.getDescription());
        response.setCreateTime(entity.getCreateTime());
        response.setUpdateTime(entity.getUpdateTime());
        response.setStatus(entity.getStatus());
        return response;
    }
}

