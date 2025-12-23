package com.yolo.detection.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * YOLO模型实体类
 */
@Data
@Entity
@Table(name = "yolo_model")
@NoArgsConstructor
@AllArgsConstructor
public class YoloModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 模型名称
     */
    @NotBlank(message = "模型名称不能为空")
    @Column(name = "model_name", nullable = false, length = 255)
    private String modelName;

    /**
     * 模型版本
     */
    @Column(name = "version", length = 50)
    private String version;

    /**
     * 模型类型（yolov5, yolov8等）
     */
    @Column(name = "model_type", length = 50)
    private String modelType;

    /**
     * 模型文件路径
     */
    @NotBlank(message = "文件路径不能为空")
    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    /**
     * 文件大小
     */
    @NotNull(message = "文件大小不能为空")
    @Column(name = "file_size")
    private Long fileSize;

    /**
     * 描述信息
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * 上传时间
     */
    @Column(name = "upload_time")
    private LocalDateTime uploadTime;

    /**
     * 更新时间
     */
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    /**
     * 上传者
     */
    @Column(name = "uploader", length = 100)
    private String uploader;

    /**
     * 状态（0:可用, 1:已删除）
     */
    @Column(name = "status", nullable = false)
    private Integer status = 0;

    /**
     * 对应的Docker镜像名称
     */
    @Column(name = "docker_image", length = 255)
    private String dockerImage;

    /**
     * 创建时自动设置上传时间
     */
    @PrePersist
    protected void onCreate() {
        uploadTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
        if (status == null) {
            status = 0;
        }
        // 如果没有设置Docker镜像，根据模型类型设置默认镜像
        if (dockerImage == null || dockerImage.isEmpty()) {
            if (modelType != null) {
                switch (modelType.toLowerCase()) {
                    case "yolov5":
                        dockerImage = "ultralytics/yolov5:latest";
                        break;
                    case "yolov8":
                    default:
                        dockerImage = "ultralytics/ultralytics:latest";
                        break;
                }
            } else {
                dockerImage = "ultralytics/ultralytics:latest";
            }
        }
    }

    /**
     * 更新时自动设置更新时间
     */
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}

