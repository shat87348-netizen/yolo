package com.yolo.detection.service;

import com.yolo.detection.entity.DetectionTask;

/**
 * 任务执行引擎接口
 */
public interface TaskExecutionEngine {

    /**
     * 执行任务
     *
     * @param taskId 任务ID
     */
    void executeTask(Long taskId);

    /**
     * 异步执行任务
     *
     * @param taskId 任务ID
     */
    void executeTaskAsync(Long taskId);

    /**
     * 取消任务执行
     *
     * @param taskId 任务ID
     */
    void cancelTaskExecution(Long taskId);
}

