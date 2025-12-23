package com.yolo.detection.config;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.core.DefaultDockerClientConfig;
import com.github.dockerjava.core.DockerClientConfig;
import com.github.dockerjava.core.DockerClientImpl;
import com.github.dockerjava.zerodep.ZerodepDockerHttpClient;
import com.github.dockerjava.zerodep.ZerodepDockerHttpClient.Builder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Docker配置类
 */
@Slf4j
@Configuration
public class DockerConfig {

    @Value("${docker.host:unix:///var/run/docker.sock}")
    private String dockerHost;

    @Value("${docker.connection-timeout:30}")
    private Integer connectionTimeout;

    @Value("${docker.read-timeout:30}")
    private Integer readTimeout;

    /**
     * 创建Docker客户端
     */
    @Bean
    public DockerClient dockerClient() {
        try {
            DockerClientConfig config = DefaultDockerClientConfig.createDefaultConfigBuilder()
                    .withDockerHost(dockerHost)
                    .build();

            ZerodepDockerHttpClient httpClient = new Builder()
                    .dockerHost(config.getDockerHost())
                    .connectionTimeout(Duration.ofSeconds(connectionTimeout))
                    .responseTimeout(Duration.ofSeconds(readTimeout))
                    .build();

            DockerClient dockerClient = DockerClientImpl.getInstance(config, httpClient);
            
            // 测试连接
            testConnection(dockerClient);
            
            log.info("Docker客户端初始化成功，连接地址: {}", dockerHost);
            return dockerClient;
        } catch (Exception e) {
            log.error("Docker客户端初始化失败", e);
            throw new RuntimeException("Docker客户端初始化失败: " + e.getMessage(), e);
        }
    }

    /**
     * 测试Docker连接
     */
    private void testConnection(DockerClient dockerClient) {
        try {
            dockerClient.pingCmd().exec();
            log.info("Docker连接测试成功");
        } catch (Exception e) {
            log.warn("Docker连接测试失败: {}", e.getMessage());
            throw new RuntimeException("无法连接到Docker守护进程，请确保Docker服务正在运行", e);
        }
    }
}

