package com.yolo.detection.repository;

import com.yolo.detection.entity.DetectionTask;
import com.yolo.detection.entity.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 检测任务Repository
 */
@Repository
public interface DetectionTaskRepository extends JpaRepository<DetectionTask, Long> {

    /**
     * 根据状态查询
     */
    Page<DetectionTask> findByStatus(TaskStatus status, Pageable pageable);

    /**
     * 根据创建者查询
     */
    Page<DetectionTask> findByCreator(String creator, Pageable pageable);

    /**
     * 根据状态和创建者查询
     */
    Page<DetectionTask> findByStatusAndCreator(TaskStatus status, String creator, Pageable pageable);

    /**
     * 根据创建时间范围查询
     */
    @Query("SELECT t FROM DetectionTask t WHERE t.createTime BETWEEN :startTime AND :endTime")
    Page<DetectionTask> findByCreateTimeBetween(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);

    /**
     * 根据任务名称模糊查询
     */
    Page<DetectionTask> findByTaskNameContaining(String taskName, Pageable pageable);

    /**
     * 根据容器ID查询
     */
    Optional<DetectionTask> findByContainerId(String containerId);

    /**
     * 根据模型ID查询
     */
    Page<DetectionTask> findByYoloModelId(Long modelId, Pageable pageable);

    /**
     * 统计各状态的任务数量
     */
    long countByStatus(TaskStatus status);

    /**
     * 查询执行中的任务
     */
    List<DetectionTask> findByStatus(TaskStatus status);
}

