package com.yolo.detection.repository;

import com.yolo.detection.entity.TrainingData;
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
 * 训练数据Repository
 */
@Repository
public interface TrainingDataRepository extends JpaRepository<TrainingData, Long> {

    /**
     * 根据状态查询
     */
    Page<TrainingData> findByStatus(Integer status, Pageable pageable);

    /**
     * 根据上传者查询
     */
    Page<TrainingData> findByUploader(String uploader, Pageable pageable);

    /**
     * 根据状态和上传者查询
     */
    Page<TrainingData> findByStatusAndUploader(Integer status, String uploader, Pageable pageable);

    /**
     * 根据文件类型查询
     */
    Page<TrainingData> findByFileType(String fileType, Pageable pageable);

    /**
     * 根据上传时间范围查询
     */
    @Query("SELECT t FROM TrainingData t WHERE t.uploadTime BETWEEN :startTime AND :endTime")
    Page<TrainingData> findByUploadTimeBetween(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);

    /**
     * 根据文件名模糊查询
     */
    Page<TrainingData> findByFileNameContaining(String fileName, Pageable pageable);

    /**
     * 根据ID和状态查询（用于软删除后查询）
     */
    Optional<TrainingData> findByIdAndStatus(Long id, Integer status);

    /**
     * 根据文件路径查询
     */
    Optional<TrainingData> findByFilePath(String filePath);

    /**
     * 统计正常状态的文件数量
     */
    long countByStatus(Integer status);
}

