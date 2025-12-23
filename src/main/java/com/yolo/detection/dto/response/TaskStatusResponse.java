package com.yolo.detection.dto.response;

import com.yolo.detection.entity.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 任务状态响应DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskStatusResponse {

    private Long taskId;
    private TaskStatus status;
    private String message;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long duration; // 执行时长（秒）
    private String errorMessage;
    private String resultPath;
    private String resultUrl;
}

