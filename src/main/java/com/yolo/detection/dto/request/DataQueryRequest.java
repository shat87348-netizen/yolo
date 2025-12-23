package com.yolo.detection.dto.request;

import lombok.Data;

/**
 * 数据查询请求DTO
 */
@Data
public class DataQueryRequest {

    /**
     * 页码（从0开始）
     */
    private Integer page = 0;

    /**
     * 每页大小
     */
    private Integer size = 10;

    /**
     * 状态（0:正常, 1:已删除）
     */
    private Integer status;

    /**
     * 上传者
     */
    private String uploader;

    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 文件名（模糊查询）
     */
    private String fileName;

    /**
     * 开始时间
     */
    private String startTime;

    /**
     * 结束时间
     */
    private String endTime;
}

