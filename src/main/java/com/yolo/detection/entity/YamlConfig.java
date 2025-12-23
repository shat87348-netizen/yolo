package com.yolo.detection.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * YAML配置实体类
 */
@Data
@Entity
@Table(name = "yaml_config")
@NoArgsConstructor
@AllArgsConstructor
public class YamlConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 配置名称
     */
    @NotBlank(message = "配置名称不能为空")
    @Column(name = "config_name", nullable = false, length = 255)
    private String configName;

    /**
     * 文件路径（如果通过文件上传）
     */
    @Column(name = "file_path", length = 500)
    private String filePath;

    /**
     * 配置内容
     */
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    /**
     * 描述
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * 创建时间
     */
    @Column(name = "create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    /**
     * 状态（0:正常, 1:已删除）
     */
    @Column(name = "status", nullable = false)
    private Integer status = 0;

    /**
     * 创建时自动设置创建时间
     */
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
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

