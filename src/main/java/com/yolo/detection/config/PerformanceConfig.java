package com.yolo.detection.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

/**
 * 性能优化配置
 */
@Configuration
@EnableScheduling
public class PerformanceConfig {

    /**
     * 定时任务执行器
     */
    @Bean
    public ScheduledExecutorService scheduledExecutorService() {
        return Executors.newScheduledThreadPool(5);
    }

    /**
     * 定期清理过期容器（每小时执行一次）
     * 注意：实际清理逻辑需要在DockerService中实现
     */
    @Scheduled(fixedRate = 3600000) // 1小时
    public void cleanupExpiredContainers() {
        // TODO: 实现清理过期容器的逻辑
        // 可以清理超过一定时间未使用的容器
    }
}

