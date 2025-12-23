package com.yolo.detection.service;

import com.github.dockerjava.api.model.Container;
import com.github.dockerjava.api.model.Image;

import java.util.List;

/**
 * Docker服务接口
 */
public interface DockerService {

    /**
     * 测试Docker连接
     */
    boolean testConnection();

    /**
     * 列出所有镜像
     */
    List<Image> listImages();

    /**
     * 拉取镜像
     */
    void pullImage(String imageName);

    /**
     * 创建容器
     *
     * @param imageName 镜像名称
     * @param containerName 容器名称
     * @param dataDir 数据目录（挂载到/data）
     * @param modelPath 模型文件路径（挂载到/model）
     * @param yamlPath YAML配置路径（挂载到/config）
     * @param outputDir 输出目录（挂载到/output）
     * @return 容器ID
     */
    String createContainer(String imageName, String containerName, 
                          String dataDir, String modelPath, String yamlPath, String outputDir);

    /**
     * 启动容器
     */
    void startContainer(String containerId);

    /**
     * 停止容器
     */
    void stopContainer(String containerId);

    /**
     * 在容器中执行命令
     *
     * @param containerId 容器ID
     * @param command 要执行的命令
     * @return 命令执行结果（标准输出）
     */
    String executeCommand(String containerId, String command);

    /**
     * 在容器中执行命令（异步）
     *
     * @param containerId 容器ID
     * @param command 要执行的命令
     * @return 执行ID
     */
    String executeCommandAsync(String containerId, String command);

    /**
     * 获取容器日志
     *
     * @param containerId 容器ID
     * @param tail 返回最后N行日志
     * @return 日志内容
     */
    String getContainerLogs(String containerId, int tail);

    /**
     * 获取容器状态
     */
    Container getContainerStatus(String containerId);

    /**
     * 检查容器是否存在
     */
    boolean containerExists(String containerId);

    /**
     * 删除容器
     */
    void removeContainer(String containerId);

    /**
     * 停止并删除容器
     */
    void stopAndRemoveContainer(String containerId);

    /**
     * 列出所有容器
     */
    List<Container> listContainers(boolean showAll);
}

