package com.yolo.detection.dto.request;

import lombok.Data;

/**
 * 模型查询请求DTO
 */
@Data
public class ModelQueryRequest {

    /**
     * 页码（从0开始）
     */
    private Integer page = 0;

    /**
     * 每页大小
     */
    private Integer size = 10;

    /**
     * 状态（0:可用, 1:已删除）
     */
    private Integer status;

    /**
     * 模型类型
     */
    private String modelType;

    /**
     * 上传者
     */
    private String uploader;

    /**
     * 模型名称（模糊查询）
     */
    private String modelName;

    /**
     * 开始时间
     */
    private String startTime;

    /**
     * 结束时间
     */
    private String endTime;
}

