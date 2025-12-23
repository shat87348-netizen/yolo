package com.yolo.detection.dto.request;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * 配置创建请求DTO
 */
@Data
public class ConfigCreateRequest {

    /**
     * 配置名称
     */
    private String configName;

    /**
     * 上传的文件（文件上传方式）
     */
    private MultipartFile file;

    /**
     * 配置内容（直接输入内容方式）
     */
    private String content;

    /**
     * 描述信息
     */
    private String description;
}

