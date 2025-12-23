package com.yolo.detection.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 训练数据实体类
 */
@Data
@Entity
@Table(name = "training_data")
@NoArgsConstructor
@AllArgsConstructor
public class TrainingData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 文件名
     */
    @NotBlank(message = "文件名不能为空")
    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    /**
     * 原始文件名
     */
    @Column(name = "original_file_name", length = 255)
    private String originalFileName;

    /**
     * 文件存储路径
     */
    @NotBlank(message = "文件路径不能为空")
    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    /**
     * 文件大小（字节）
     */
    @NotNull(message = "文件大小不能为空")
    @Column(name = "file_size")
    private Long fileSize;

    /**
     * 文件类型（image/jpeg, image/png等）
     */
    @Column(name = "file_type", length = 50)
    private String fileType;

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
     * 状态（0:正常, 1:已删除）
     */
    @Column(name = "status", nullable = false)
    private Integer status = 0;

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
    }

    /**
     * 更新时自动设置更新时间
     */
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}

