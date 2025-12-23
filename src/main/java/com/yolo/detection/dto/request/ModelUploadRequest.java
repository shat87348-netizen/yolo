package com.yolo.detection.dto.request;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * 模型上传请求DTO
 */
@Data
public class ModelUploadRequest {

    /**
     * 上传的文件
     */
    private MultipartFile file;

    /**
     * 模型名称
     */
    private String modelName;

    /**
     * 模型版本
     */
    private String version;

    /**
     * 模型类型（yolov5, yolov8等）
     */
    private String modelType;

    /**
     * 描述信息
     */
    private String description;

    /**
     * 上传者
     */
    private String uploader;

    /**
     * Docker镜像名称
     */
    private String dockerImage;
}

