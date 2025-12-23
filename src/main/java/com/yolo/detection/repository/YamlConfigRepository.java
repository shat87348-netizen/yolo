package com.yolo.detection.repository;

import com.yolo.detection.entity.YamlConfig;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * YAML配置Repository
 */
@Repository
public interface YamlConfigRepository extends JpaRepository<YamlConfig, Long> {

    /**
     * 根据状态查询
     */
    Page<YamlConfig> findByStatus(Integer status, Pageable pageable);

    /**
     * 根据配置名称查询
     */
    Optional<YamlConfig> findByConfigName(String configName);

    /**
     * 根据配置名称和状态查询
     */
    Optional<YamlConfig> findByConfigNameAndStatus(String configName, Integer status);

    /**
     * 根据配置名称模糊查询
     */
    Page<YamlConfig> findByConfigNameContaining(String configName, Pageable pageable);

    /**
     * 根据创建时间范围查询
     */
    @Query("SELECT y FROM YamlConfig y WHERE y.createTime BETWEEN :startTime AND :endTime")
    Page<YamlConfig> findByCreateTimeBetween(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);

    /**
     * 根据ID和状态查询（用于软删除后查询）
     */
    Optional<YamlConfig> findByIdAndStatus(Long id, Integer status);

    /**
     * 根据文件路径查询
     */
    Optional<YamlConfig> findByFilePath(String filePath);

    /**
     * 统计正常状态的配置数量
     */
    long countByStatus(Integer status);
}

