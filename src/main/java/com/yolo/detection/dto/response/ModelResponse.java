package com.yolo.detection.dto.response;

import com.yolo.detection.entity.YoloModel;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 模型响应DTO
 */
@Data
public class ModelResponse {

    private Long id;
    private String modelName;
    private String version;
    private String modelType;
    private String filePath;
    private Long fileSize;
    private String description;
    private LocalDateTime uploadTime;
    private LocalDateTime updateTime;
    private String uploader;
    private Integer status;
    private String dockerImage;

    /**
     * 从实体转换为DTO
     */
    public static ModelResponse fromEntity(YoloModel entity) {
        ModelResponse response = new ModelResponse();
        response.setId(entity.getId());
        response.setModelName(entity.getModelName());
        response.setVersion(entity.getVersion());
        response.setModelType(entity.getModelType());
        response.setFilePath(entity.getFilePath());
        response.setFileSize(entity.getFileSize());
        response.setDescription(entity.getDescription());
        response.setUploadTime(entity.getUploadTime());
        response.setUpdateTime(entity.getUpdateTime());
        response.setUploader(entity.getUploader());
        response.setStatus(entity.getStatus());
        response.setDockerImage(entity.getDockerImage());
        return response;
    }
}

