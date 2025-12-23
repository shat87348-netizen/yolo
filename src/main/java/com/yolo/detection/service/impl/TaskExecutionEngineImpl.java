package com.yolo.detection.service.impl;

import com.yolo.detection.config.StorageConfig;
import com.yolo.detection.entity.DetectionTask;
import com.yolo.detection.entity.TaskStatus;
import com.yolo.detection.entity.TrainingData;
import com.yolo.detection.entity.YoloModel;
import com.yolo.detection.exception.DockerException;
import com.yolo.detection.exception.ResourceNotFoundException;
import com.yolo.detection.exception.TaskExecutionException;
import com.yolo.detection.repository.DetectionTaskRepository;
import com.yolo.detection.repository.YamlConfigRepository;
import com.yolo.detection.service.DockerService;
import com.yolo.detection.service.FileStorageService;
import com.yolo.detection.service.TaskExecutionEngine;
import com.yolo.detection.util.DockerUtils;
import com.yolo.detection.util.FileUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 任务执行引擎实现
 */
@Slf4j
@Service
public class TaskExecutionEngineImpl implements TaskExecutionEngine {

    @Autowired
    private DetectionTaskRepository detectionTaskRepository;

    @Autowired
    private DockerService dockerService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private YamlConfigRepository yamlConfigRepository;

    @Autowired
    private StorageConfig storageConfig;

    @Value("${task.timeout:3600}")
    private Integer taskTimeout;

    @Value("${task.cleanup-after-completion:true}")
    private Boolean cleanupAfterCompletion;

    @Override
    @Async("taskExecutor")
    public void executeTaskAsync(Long taskId) {
        executeTask(taskId);
    }

    @Override
    @Transactional
    public void executeTask(Long taskId) {
        DetectionTask task = detectionTaskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("任务不存在，ID: " + taskId));

        // 检查任务状态
        if (task.getStatus() != TaskStatus.PENDING) {
            throw new IllegalStateException("只有待执行状态的任务可以执行，当前状态: " + task.getStatus());
        }

        String tempDir = null;
        String containerId = null;

        try {
            // 1. 更新任务状态为执行中
            task.setStatus(TaskStatus.RUNNING);
            task.setStartTime(LocalDateTime.now());
            detectionTaskRepository.save(task);
            log.info("任务开始执行，ID: {}", taskId);

            // 2. 准备执行环境
            ExecutionEnvironment env = prepareExecutionEnvironment(task);
            tempDir = env.getTempDir();

            // 3. 创建Docker容器
            String containerName = DockerUtils.generateTaskContainerName(taskId);
            containerId = dockerService.createContainer(
                    task.getDockerImage(),
                    containerName,
                    env.getDataDir(),
                    env.getModelPath(),
                    env.getYamlPath(),
                    env.getOutputDir()
            );
            task.setContainerId(containerId);
            task.setContainerName(containerName);
            detectionTaskRepository.save(task);
            log.info("Docker容器创建成功，容器ID: {}", containerId);

            // 4. 启动容器
            dockerService.startContainer(containerId);
            log.info("Docker容器启动成功");

            // 5. 构建并执行YOLO命令
            String command = buildYoloCommand(task, env);
            log.info("执行YOLO命令: {}", command);
            
            String output = dockerService.executeCommand(containerId, command);
            log.info("YOLO命令执行完成，输出长度: {}", output.length());

            // 6. 提取结果
            extractResults(task, env.getOutputDir());

            // 7. 更新任务状态为已完成
            task.setStatus(TaskStatus.COMPLETED);
            task.setEndTime(LocalDateTime.now());
            detectionTaskRepository.save(task);
            log.info("任务执行完成，ID: {}", taskId);

        } catch (Exception e) {
            log.error("任务执行失败，ID: {}", taskId, e);
            
            // 更新任务状态为失败
            task.setStatus(TaskStatus.FAILED);
            task.setErrorMessage(e.getMessage());
            task.setEndTime(LocalDateTime.now());
            detectionTaskRepository.save(task);
            
            throw new TaskExecutionException("任务执行失败: " + e.getMessage(), e);
        } finally {
            // 8. 清理资源
            cleanupResources(task, containerId, tempDir);
        }
    }

    @Override
    @Transactional
    public void cancelTaskExecution(Long taskId) {
        DetectionTask task = detectionTaskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("任务不存在，ID: " + taskId));

        if (task.getStatus() != TaskStatus.RUNNING) {
            throw new IllegalStateException("只有执行中的任务可以取消");
        }

        // 停止容器
        if (StringUtils.hasText(task.getContainerId())) {
            try {
                dockerService.stopContainer(task.getContainerId());
                log.info("任务容器已停止，容器ID: {}", task.getContainerId());
            } catch (Exception e) {
                log.error("停止容器失败", e);
            }
        }

        // 更新任务状态
        task.setStatus(TaskStatus.CANCELLED);
        task.setEndTime(LocalDateTime.now());
        task.setErrorMessage("任务已取消");
        detectionTaskRepository.save(task);
        log.info("任务取消成功，ID: {}", taskId);
    }

    /**
     * 准备执行环境
     */
    private ExecutionEnvironment prepareExecutionEnvironment(DetectionTask task) throws IOException {
        log.info("准备执行环境，任务ID: {}", task.getId());

        // 创建临时目录
        String baseTempDir = storageConfig.getLocal().getTempPath();
        String tempDir = baseTempDir + "/task_" + task.getId() + "_" + UUID.randomUUID().toString().substring(0, 8);
        FileUtils.createDirectoryIfNotExists(tempDir);

        // 准备数据目录
        String dataDir = tempDir + "/data";
        FileUtils.createDirectoryIfNotExists(dataDir);
        
        // 复制图片文件到数据目录
        if (task.getTrainingDataList() != null && !task.getTrainingDataList().isEmpty()) {
            for (TrainingData trainingData : task.getTrainingDataList()) {
                String sourcePath = trainingData.getFilePath();
                if (fileStorageService.fileExists(sourcePath)) {
                    String fileName = new File(sourcePath).getName();
                    Path targetPath = Paths.get(dataDir, fileName);
                    Files.copy(Paths.get(sourcePath), targetPath, StandardCopyOption.REPLACE_EXISTING);
                    log.debug("复制数据文件: {} -> {}", sourcePath, targetPath);
                } else {
                    log.warn("数据文件不存在: {}", sourcePath);
                }
            }
        }

        // 准备模型文件路径（直接使用模型文件路径，不需要复制）
        String modelPath = null;
        if (task.getYoloModel() != null) {
            modelPath = task.getYoloModel().getFilePath();
            if (!fileStorageService.fileExists(modelPath)) {
                throw new ResourceNotFoundException("模型文件不存在: " + modelPath);
            }
        }

        // 准备YAML配置
        String yamlPath = null;
        if (task.getYamlConfigId() != null) {
            var yamlConfig = yamlConfigRepository.findByIdAndStatus(task.getYamlConfigId(), 0)
                    .orElseThrow(() -> new ResourceNotFoundException("YAML配置不存在"));
            
            if (StringUtils.hasText(yamlConfig.getFilePath())) {
                // 使用配置文件
                yamlPath = yamlConfig.getFilePath();
            } else if (StringUtils.hasText(yamlConfig.getContent())) {
                // 创建临时YAML文件
                String yamlFile = tempDir + "/config.yaml";
                Files.write(Paths.get(yamlFile), yamlConfig.getContent().getBytes());
                yamlPath = yamlFile;
            }
        } else if (StringUtils.hasText(task.getYamlConfigContent())) {
            // 使用任务中的配置内容
            String yamlFile = tempDir + "/config.yaml";
            Files.write(Paths.get(yamlFile), task.getYamlConfigContent().getBytes());
            yamlPath = yamlFile;
        }

        // 准备输出目录
        String outputDir = tempDir + "/output";
        FileUtils.createDirectoryIfNotExists(outputDir);

        ExecutionEnvironment env = new ExecutionEnvironment();
        env.setTempDir(tempDir);
        env.setDataDir(dataDir);
        env.setModelPath(modelPath);
        env.setYamlPath(yamlPath);
        env.setOutputDir(outputDir);

        log.info("执行环境准备完成，临时目录: {}", tempDir);
        return env;
    }

    /**
     * 构建YOLO命令
     */
    private String buildYoloCommand(DetectionTask task, ExecutionEnvironment env) {
        YoloModel model = task.getYoloModel();
        String modelType = model.getModelType();
        
        // 容器内的路径（挂载点）
        String dataDir = "/data";
        String modelPath = "/model/" + new File(env.getModelPath()).getName();
        String yamlPath = env.getYamlPath() != null ? "/config/" + new File(env.getYamlPath()).getName() : null;
        String outputDir = "/output";

        return DockerUtils.buildDetectCommand(modelType, dataDir, modelPath, yamlPath, outputDir);
    }

    /**
     * 提取结果
     */
    private void extractResults(DetectionTask task, String outputDir) throws IOException {
        log.info("提取任务结果，输出目录: {}", outputDir);

        // 查找结果文件（YOLO通常会在output目录下创建results目录）
        Path resultsPath = Paths.get(outputDir, "results");
        if (!Files.exists(resultsPath)) {
            resultsPath = Paths.get(outputDir);
        }

        // 查找结果文件（通常是图片或JSON文件）
        File resultsDir = resultsPath.toFile();
        File[] resultFiles = resultsDir.listFiles((dir, name) -> 
            name.endsWith(".jpg") || name.endsWith(".png") || 
            name.endsWith(".json") || name.endsWith(".txt"));

        if (resultFiles != null && resultFiles.length > 0) {
            // 创建结果存储目录
            String resultStorageDir = storageConfig.getLocal().getResultPath();
            String taskResultDir = resultStorageDir + "/task_" + task.getId();
            FileUtils.createDirectoryIfNotExists(taskResultDir);

            // 复制结果文件
            for (File resultFile : resultFiles) {
                Path targetPath = Paths.get(taskResultDir, resultFile.getName());
                Files.copy(resultFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
                log.info("复制结果文件: {} -> {}", resultFile.getName(), targetPath);
            }

            // 设置结果路径
            task.setResultPath(taskResultDir);
            task.setResultUrl("/api/task/" + task.getId() + "/result");
            log.info("结果提取完成，结果目录: {}", taskResultDir);
        } else {
            log.warn("未找到结果文件，输出目录: {}", outputDir);
        }
    }

    /**
     * 清理资源
     */
    private void cleanupResources(DetectionTask task, String containerId, String tempDir) {
        log.info("清理任务资源，任务ID: {}", task.getId());

        // 清理容器
        if (cleanupAfterCompletion && StringUtils.hasText(containerId)) {
            try {
                if (dockerService.containerExists(containerId)) {
                    dockerService.stopAndRemoveContainer(containerId);
                    log.info("容器已清理，容器ID: {}", containerId);
                }
            } catch (Exception e) {
                log.error("清理容器失败", e);
            }
        }

        // 清理临时目录
        if (tempDir != null && Files.exists(Paths.get(tempDir))) {
            try {
                deleteDirectory(Paths.get(tempDir));
                log.info("临时目录已清理: {}", tempDir);
            } catch (Exception e) {
                log.error("清理临时目录失败: {}", tempDir, e);
            }
        }
    }

    /**
     * 删除目录（递归）
     */
    private void deleteDirectory(Path path) throws IOException {
        if (Files.exists(path)) {
            Files.walk(path)
                    .sorted((a, b) -> b.compareTo(a))
                    .forEach(p -> {
                        try {
                            Files.delete(p);
                        } catch (IOException e) {
                            log.error("删除文件失败: {}", p, e);
                        }
                    });
        }
    }

    /**
     * 执行环境信息
     */
    private static class ExecutionEnvironment {
        private String tempDir;
        private String dataDir;
        private String modelPath;
        private String yamlPath;
        private String outputDir;
        private String containerId;

        // Getters and Setters
        public String getTempDir() { return tempDir; }
        public void setTempDir(String tempDir) { this.tempDir = tempDir; }
        public String getDataDir() { return dataDir; }
        public void setDataDir(String dataDir) { this.dataDir = dataDir; }
        public String getModelPath() { return modelPath; }
        public void setModelPath(String modelPath) { this.modelPath = modelPath; }
        public String getYamlPath() { return yamlPath; }
        public void setYamlPath(String yamlPath) { this.yamlPath = yamlPath; }
        public String getOutputDir() { return outputDir; }
        public void setOutputDir(String outputDir) { this.outputDir = outputDir; }
        public String getContainerId() { return containerId; }
        public void setContainerId(String containerId) { this.containerId = containerId; }
    }
}

