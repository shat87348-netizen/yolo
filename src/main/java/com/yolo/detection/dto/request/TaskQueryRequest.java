package com.yolo.detection.dto.request;

import lombok.Data;

/**
 * 任务查询请求DTO
 */
@Data
public class TaskQueryRequest {

    /**
     * 页码（从0开始）
     */
    private Integer page = 0;

    /**
     * 每页大小
     */
    private Integer size = 10;

    /**
     * 任务状态
     */
    private String status;

    /**
     * 创建者
     */
    private String creator;

    /**
     * 任务名称（模糊查询）
     */
    private String taskName;

    /**
     * 模型ID
     */
    private Long modelId;

    /**
     * 开始时间
     */
    private String startTime;

    /**
     * 结束时间
     */
    private String endTime;
}

