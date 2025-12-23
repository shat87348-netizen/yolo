package com.yolo.detection.dto.request;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * 数据上传请求DTO
 */
@Data
public class DataUploadRequest {

    /**
     * 上传的文件
     */
    private MultipartFile file;

    /**
     * 描述信息
     */
    private String description;

    /**
     * 上传者
     */
    private String uploader;
}

