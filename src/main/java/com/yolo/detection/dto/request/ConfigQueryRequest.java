package com.yolo.detection.dto.request;

import lombok.Data;

/**
 * 配置查询请求DTO
 */
@Data
public class ConfigQueryRequest {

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
     * 配置名称（模糊查询）
     */
    private String configName;

    /**
     * 开始时间
     */
    private String startTime;

    /**
     * 结束时间
     */
    private String endTime;
}

