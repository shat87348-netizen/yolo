package com.yolo.detection.dto.response;

import com.yolo.detection.entity.TrainingData;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 数据响应DTO
 */
@Data
public class DataResponse {

    private Long id;
    private String fileName;
    private String originalFileName;
    private String filePath;
    private Long fileSize;
    private String fileType;
    private String description;
    private LocalDateTime uploadTime;
    private LocalDateTime updateTime;
    private String uploader;
    private Integer status;

    /**
     * 从实体转换为DTO
     */
    public static DataResponse fromEntity(TrainingData entity) {
        DataResponse response = new DataResponse();
        response.setId(entity.getId());
        response.setFileName(entity.getFileName());
        response.setOriginalFileName(entity.getOriginalFileName());
        response.setFilePath(entity.getFilePath());
        response.setFileSize(entity.getFileSize());
        response.setFileType(entity.getFileType());
        response.setDescription(entity.getDescription());
        response.setUploadTime(entity.getUploadTime());
        response.setUpdateTime(entity.getUpdateTime());
        response.setUploader(entity.getUploader());
        response.setStatus(entity.getStatus());
        return response;
    }
}

