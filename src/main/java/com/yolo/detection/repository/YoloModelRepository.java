package com.yolo.detection.repository;

import com.yolo.detection.entity.YoloModel;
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
 * YOLO模型Repository
 */
@Repository
public interface YoloModelRepository extends JpaRepository<YoloModel, Long> {

    /**
     * 根据状态查询
     */
    Page<YoloModel> findByStatus(Integer status, Pageable pageable);

    /**
     * 根据模型类型查询
     */
    Page<YoloModel> findByModelType(String modelType, Pageable pageable);

    /**
     * 根据状态和模型类型查询
     */
    Page<YoloModel> findByStatusAndModelType(Integer status, String modelType, Pageable pageable);

    /**
     * 根据上传者查询
     */
    Page<YoloModel> findByUploader(String uploader, Pageable pageable);

    /**
     * 根据上传时间范围查询
     */
    @Query("SELECT m FROM YoloModel m WHERE m.uploadTime BETWEEN :startTime AND :endTime")
    Page<YoloModel> findByUploadTimeBetween(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);

    /**
     * 根据模型名称模糊查询
     */
    Page<YoloModel> findByModelNameContaining(String modelName, Pageable pageable);

    /**
     * 根据ID和状态查询（用于软删除后查询）
     */
    Optional<YoloModel> findByIdAndStatus(Long id, Integer status);

    /**
     * 根据文件路径查询
     */
    Optional<YoloModel> findByFilePath(String filePath);

    /**
     * 根据模型类型和版本查询
     */
    Optional<YoloModel> findByModelTypeAndVersion(String modelType, String version);

    /**
     * 统计正常状态的模型数量
     */
    long countByStatus(Integer status);
}

