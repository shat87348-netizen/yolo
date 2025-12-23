package com.yolo.detection.service.impl;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.async.ResultCallback;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.command.ExecCreateCmdResponse;
import com.github.dockerjava.api.model.Bind;
import com.github.dockerjava.api.model.Container;
import com.github.dockerjava.api.model.HostConfig;
import com.github.dockerjava.api.model.Image;
import com.github.dockerjava.api.model.Volume;
import com.yolo.detection.exception.DockerException;
import com.yolo.detection.service.DockerService;
import com.yolo.detection.util.DockerUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Docker服务实现
 */
@Slf4j
@Service
public class DockerServiceImpl implements DockerService {

    @Autowired
    private DockerClient dockerClient;

    @Override
    public boolean testConnection() {
        try {
            dockerClient.pingCmd().exec();
            log.info("Docker连接测试成功");
            return true;
        } catch (Exception e) {
            log.error("Docker连接测试失败", e);
            return false;
        }
    }

    @Override
    public List<Image> listImages() {
        try {
            return dockerClient.listImagesCmd().exec();
        } catch (Exception e) {
            log.error("列出镜像失败", e);
            throw new DockerException("列出镜像失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void pullImage(String imageName) {
        try {
            log.info("开始拉取镜像: {}", imageName);
            dockerClient.pullImageCmd(imageName)
                    .start()
                    .awaitCompletion(10, TimeUnit.MINUTES);
            log.info("镜像拉取成功: {}", imageName);
        } catch (Exception e) {
            log.error("拉取镜像失败: {}", imageName, e);
            throw new DockerException("拉取镜像失败: " + e.getMessage(), e);
        }
    }

    @Override
    public String createContainer(String imageName, String containerName,
                                 String dataDir, String modelPath, String yamlPath, String outputDir) {
        try {
            log.info("创建容器: {}，镜像: {}", containerName, imageName);

            // 准备挂载点
            List<Bind> binds = new ArrayList<>();
            if (dataDir != null && !dataDir.isEmpty()) {
                binds.add(new Bind(DockerUtils.normalizePath(dataDir), new Volume("/data")));
            }
            if (modelPath != null && !modelPath.isEmpty()) {
                binds.add(new Bind(DockerUtils.normalizePath(modelPath), new Volume("/model")));
            }
            if (yamlPath != null && !yamlPath.isEmpty()) {
                binds.add(new Bind(DockerUtils.normalizePath(yamlPath), new Volume("/config")));
            }
            if (outputDir != null && !outputDir.isEmpty()) {
                binds.add(new Bind(DockerUtils.normalizePath(outputDir), new Volume("/output")));
            }

            // 配置主机配置
            HostConfig hostConfig = HostConfig.newHostConfig()
                    .withBinds(binds)
                    .withAutoRemove(false) // 不自动删除容器
                    .withNetworkMode("bridge");

            // 创建容器
            CreateContainerResponse container = dockerClient.createContainerCmd(imageName)
                    .withName(containerName)
                    .withHostConfig(hostConfig)
                    .withCmd("tail", "-f", "/dev/null") // 保持容器运行
                    .withAttachStdout(true)
                    .withAttachStderr(true)
                    .exec();

            String containerId = container.getId();
            log.info("容器创建成功，ID: {}, 名称: {}", containerId, containerName);
            return containerId;

        } catch (Exception e) {
            log.error("创建容器失败", e);
            throw new DockerException("创建容器失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void startContainer(String containerId) {
        try {
            log.info("启动容器: {}", containerId);
            dockerClient.startContainerCmd(containerId).exec();
            log.info("容器启动成功: {}", containerId);
        } catch (Exception e) {
            log.error("启动容器失败: {}", containerId, e);
            throw new DockerException("启动容器失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void stopContainer(String containerId) {
        try {
            log.info("停止容器: {}", containerId);
            dockerClient.stopContainerCmd(containerId).exec();
            log.info("容器停止成功: {}", containerId);
        } catch (Exception e) {
            log.error("停止容器失败: {}", containerId, e);
            throw new DockerException("停止容器失败: " + e.getMessage(), e);
        }
    }

    @Override
    public String executeCommand(String containerId, String command) {
        try {
            log.info("在容器 {} 中执行命令: {}", containerId, command);

            // 创建执行命令
            ExecCreateCmdResponse execResponse = dockerClient.execCreateCmd(containerId)
                    .withCmd("sh", "-c", command)
                    .withAttachStdout(true)
                    .withAttachStderr(true)
                    .exec();

            // 执行命令并获取输出
            ByteArrayOutputStream stdout = new ByteArrayOutputStream();
            ByteArrayOutputStream stderr = new ByteArrayOutputStream();

            dockerClient.execStartCmd(execResponse.getId())
                    .exec(new ResultCallback.Adapter<com.github.dockerjava.api.model.Frame>() {
                        @Override
                        public void onNext(com.github.dockerjava.api.model.Frame frame) {
                            try {
                                if (frame.getStreamType() == com.github.dockerjava.api.model.StreamType.STDOUT) {
                                    stdout.write(frame.getPayload());
                                } else if (frame.getStreamType() == com.github.dockerjava.api.model.StreamType.STDERR) {
                                    stderr.write(frame.getPayload());
                                }
                            } catch (IOException e) {
                                log.error("写入命令输出失败", e);
                            }
                        }
                    })
                    .awaitCompletion(30, TimeUnit.MINUTES);

            String output = stdout.toString();
            String error = stderr.toString();

            if (!error.isEmpty()) {
                log.warn("命令执行有错误输出: {}", error);
            }

            log.info("命令执行完成，输出长度: {}", output.length());
            return output;

        } catch (Exception e) {
            log.error("执行命令失败: {}", command, e);
            throw new DockerException("执行命令失败: " + e.getMessage(), e);
        }
    }

    @Override
    public String executeCommandAsync(String containerId, String command) {
        try {
            log.info("异步执行命令: {}，容器: {}", command, containerId);

            ExecCreateCmdResponse execResponse = dockerClient.execCreateCmd(containerId)
                    .withCmd("sh", "-c", command)
                    .withAttachStdout(true)
                    .withAttachStderr(true)
                    .exec();

            // 异步执行（不等待完成）
            dockerClient.execStartCmd(execResponse.getId())
                    .exec(new ResultCallback.Adapter<com.github.dockerjava.api.model.Frame>() {
                        @Override
                        public void onNext(com.github.dockerjava.api.model.Frame frame) {
                            // 可以在这里处理实时输出
                        }
                    });

            return execResponse.getId();

        } catch (Exception e) {
            log.error("异步执行命令失败", e);
            throw new DockerException("异步执行命令失败: " + e.getMessage(), e);
        }
    }

    @Override
    public String getContainerLogs(String containerId, int tail) {
        try {
            log.info("获取容器日志: {}，最后{}行", containerId, tail);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            dockerClient.logContainerCmd(containerId)
                    .withStdOut(true)
                    .withStdErr(true)
                    .withTail(tail)
                    .exec(new ResultCallback.Adapter<com.github.dockerjava.api.model.Frame>() {
                        @Override
                        public void onNext(com.github.dockerjava.api.model.Frame frame) {
                            try {
                                outputStream.write(frame.getPayload());
                            } catch (IOException e) {
                                log.error("写入日志失败", e);
                            }
                        }
                    })
                    .awaitCompletion();

            return outputStream.toString();

        } catch (Exception e) {
            log.error("获取容器日志失败: {}", containerId, e);
            throw new DockerException("获取容器日志失败: " + e.getMessage(), e);
        }
    }

    @Override
    public Container getContainerStatus(String containerId) {
        try {
            List<Container> containers = dockerClient.listContainersCmd()
                    .withIdFilter(Arrays.asList(containerId))
                    .withShowAll(true)
                    .exec();

            if (containers.isEmpty()) {
                return null;
            }

            return containers.get(0);

        } catch (Exception e) {
            log.error("获取容器状态失败: {}", containerId, e);
            throw new DockerException("获取容器状态失败: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean containerExists(String containerId) {
        try {
            Container container = getContainerStatus(containerId);
            return container != null;
        } catch (Exception e) {
            log.error("检查容器是否存在失败: {}", containerId, e);
            return false;
        }
    }

    @Override
    public void removeContainer(String containerId) {
        try {
            log.info("删除容器: {}", containerId);
            dockerClient.removeContainerCmd(containerId).exec();
            log.info("容器删除成功: {}", containerId);
        } catch (Exception e) {
            log.error("删除容器失败: {}", containerId, e);
            throw new DockerException("删除容器失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void stopAndRemoveContainer(String containerId) {
        try {
            // 先尝试停止容器
            if (containerExists(containerId)) {
                Container container = getContainerStatus(containerId);
                if (container != null && "running".equals(container.getState())) {
                    stopContainer(containerId);
                }
            }
            // 删除容器
            removeContainer(containerId);
        } catch (Exception e) {
            log.error("停止并删除容器失败: {}", containerId, e);
            throw new DockerException("停止并删除容器失败: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Container> listContainers(boolean showAll) {
        try {
            return dockerClient.listContainersCmd()
                    .withShowAll(showAll)
                    .exec();
        } catch (Exception e) {
            log.error("列出容器失败", e);
            throw new DockerException("列出容器失败: " + e.getMessage(), e);
        }
    }
}

