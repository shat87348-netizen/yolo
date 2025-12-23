package com.yolo.detection.util;

import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Docker工具类
 */
@Slf4j
public class DockerUtils {

    /**
     * 生成容器名称
     */
    public static String generateContainerName(String prefix) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        return String.format("%s-%s-%s", prefix, timestamp, uuid);
    }

    /**
     * 生成任务容器名称
     */
    public static String generateTaskContainerName(Long taskId) {
        return generateContainerName("yolo-task-" + taskId);
    }

    /**
     * 构建YOLO检测命令
     */
    public static String buildYoloDetectCommand(String dataDir, String modelPath, String yamlPath, String outputDir) {
        // YOLOv8命令格式
        return String.format(
            "yolo detect predict source=%s model=%s data=%s project=%s name=results",
            dataDir, modelPath, yamlPath, outputDir
        );
    }

    /**
     * 构建YOLOv5检测命令
     */
    public static String buildYolov5DetectCommand(String dataDir, String modelPath, String yamlPath, String outputDir) {
        return String.format(
            "python detect.py --source %s --weights %s --data %s --project %s --name results",
            dataDir, modelPath, yamlPath, outputDir
        );
    }

    /**
     * 根据模型类型构建命令
     */
    public static String buildDetectCommand(String modelType, String dataDir, String modelPath, 
                                           String yamlPath, String outputDir) {
        if (modelType != null && modelType.toLowerCase().contains("yolov5")) {
            return buildYolov5DetectCommand(dataDir, modelPath, yamlPath, outputDir);
        } else {
            // 默认使用YOLOv8命令
            return buildYoloDetectCommand(dataDir, modelPath, yamlPath, outputDir);
        }
    }

    /**
     * 规范化路径（确保路径格式正确）
     */
    public static String normalizePath(String path) {
        if (path == null || path.isEmpty()) {
            return path;
        }
        // 替换反斜杠为正斜杠
        return path.replace("\\", "/");
    }

    /**
     * 检查容器ID格式
     */
    public static boolean isValidContainerId(String containerId) {
        return containerId != null && containerId.length() >= 12;
    }
}

