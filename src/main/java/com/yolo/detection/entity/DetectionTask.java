package com.yolo.detection.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 检测任务实体类
 */
@Data
@Entity
@Table(name = "detection_task")
@NoArgsConstructor
@AllArgsConstructor
public class DetectionTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 任务名称
     */
    @NotBlank(message = "任务名称不能为空")
    @Column(name = "task_name", nullable = false, length = 255)
    private String taskName;

    /**
     * 任务描述
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * 关联的图片数据（多对多）
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "task_data",
            joinColumns = @JoinColumn(name = "task_id"),
            inverseJoinColumns = @JoinColumn(name = "data_id")
    )
    private List<TrainingData> trainingDataList = new ArrayList<>();

    /**
     * 关联的模型（多对一）
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "model_id")
    @NotNull(message = "模型不能为空")
    private YoloModel yoloModel;

    /**
     * YAML配置ID（关联YamlConfig）
     */
    @Column(name = "yaml_config_id")
    private Long yamlConfigId;

    /**
     * YAML配置文件路径
     */
    @Column(name = "yaml_config_path", length = 500)
    private String yamlConfigPath;

    /**
     * YAML配置内容
     */
    @Column(name = "yaml_config_content", columnDefinition = "TEXT")
    private String yamlConfigContent;

    /**
     * Docker容器ID
     */
    @Column(name = "container_id", length = 100)
    private String containerId;

    /**
     * Docker容器名称
     */
    @Column(name = "container_name", length = 255)
    private String containerName;

    /**
     * 使用的Docker镜像
     */
    @Column(name = "docker_image", length = 255)
    private String dockerImage;

    /**
     * 任务状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TaskStatus status = TaskStatus.PENDING;

    /**
     * 结果文件路径
     */
    @Column(name = "result_path", length = 500)
    private String resultPath;

    /**
     * 结果访问URL
     */
    @Column(name = "result_url", length = 500)
    private String resultUrl;

    /**
     * 错误信息
     */
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    /**
     * 创建时间
     */
    @Column(name = "create_time")
    private LocalDateTime createTime;

    /**
     * 开始执行时间
     */
    @Column(name = "start_time")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @Column(name = "end_time")
    private LocalDateTime endTime;

    /**
     * 创建者
     */
    @Column(name = "creator", length = 100)
    private String creator;

    /**
     * 创建时自动设置创建时间
     */
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        if (status == null) {
            status = TaskStatus.PENDING;
        }
    }

    /**
     * 更新时自动设置更新时间
     */
    @PreUpdate
    protected void onUpdate() {
        // 可以在这里添加更新逻辑
    }
}

