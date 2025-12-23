package com.yolo.detection.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 存储配置类
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "storage")
public class StorageConfig {

    /**
     * 存储类型（local或minio）
     */
    private String type = "local";

    /**
     * 本地存储配置
     */
    private LocalStorage local = new LocalStorage();

    /**
     * MinIO存储配置
     */
    private MinioStorage minio = new MinioStorage();

    @Data
    public static class LocalStorage {
        private String basePath = "./data";
        private String dataPath;
        private String modelPath;
        private String configPath;
        private String resultPath;
        private String tempPath;
        
        // Getters with fallback
        public String getDataPath() {
            return dataPath != null && !dataPath.isEmpty() ? dataPath : basePath + "/data";
        }
        
        public String getModelPath() {
            return modelPath != null && !modelPath.isEmpty() ? modelPath : basePath + "/models";
        }
        
        public String getConfigPath() {
            return configPath != null && !configPath.isEmpty() ? configPath : basePath + "/configs";
        }
        
        public String getResultPath() {
            return resultPath != null && !resultPath.isEmpty() ? resultPath : basePath + "/results";
        }
        
        public String getTempPath() {
            return tempPath != null && !tempPath.isEmpty() ? tempPath : basePath + "/temp";
        }
    }

    @Data
    public static class MinioStorage {
        private String endpoint;
        private String accessKey;
        private String secretKey;
        private String bucketName;
    }
}

