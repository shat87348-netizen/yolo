package com.yolo.detection.service.impl;

import com.yolo.detection.config.StorageConfig;
import com.yolo.detection.exception.FileUploadException;
import com.yolo.detection.service.FileStorageService;
import com.yolo.detection.util.FileUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * 本地文件存储服务实现
 */
@Slf4j
@Service
public class FileStorageServiceImpl implements FileStorageService {

    @Autowired
    private StorageConfig storageConfig;

    @Override
    public String saveFile(MultipartFile file, String subPath) {
        try {
            // 获取存储路径（根据subPath决定使用哪个路径）
            String basePath;
            if ("models".equals(subPath)) {
                basePath = storageConfig.getLocal().getModelPath();
                if (basePath == null || basePath.isEmpty()) {
                    basePath = storageConfig.getLocal().getBasePath() + "/models";
                }
            } else if ("configs".equals(subPath)) {
                basePath = storageConfig.getLocal().getConfigPath();
                if (basePath == null || basePath.isEmpty()) {
                    basePath = storageConfig.getLocal().getBasePath() + "/configs";
                }
            } else {
                basePath = storageConfig.getLocal().getDataPath();
                if (basePath == null || basePath.isEmpty()) {
                    basePath = storageConfig.getLocal().getBasePath() + "/data";
                }
            }

            // 创建完整路径
            String fullPath = basePath + (subPath != null && !subPath.isEmpty() ? "/" + subPath : "");
            
            // 创建目录
            FileUtils.createDirectoryIfNotExists(fullPath);

            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String uniqueFileName = FileUtils.generateUniqueFileName(originalFilename);
            String filePath = fullPath + "/" + uniqueFileName;

            // 保存文件
            Path targetPath = Paths.get(filePath);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            log.info("文件保存成功: {}", filePath);
            return filePath;

        } catch (IOException e) {
            log.error("文件保存失败", e);
            throw new FileUploadException("文件保存失败: " + e.getMessage());
        }
    }

    @Override
    public File getFile(String filePath) {
        File file = new File(filePath);
        if (!file.exists() || !file.isFile()) {
            throw new FileUploadException("文件不存在: " + filePath);
        }
        return file;
    }

    @Override
    public InputStream getFileInputStream(String filePath) {
        try {
            File file = getFile(filePath);
            return new FileInputStream(file);
        } catch (IOException e) {
            log.error("获取文件输入流失败: {}", filePath, e);
            throw new FileUploadException("获取文件输入流失败: " + e.getMessage());
        }
    }

    @Override
    public boolean deleteFile(String filePath) {
        return FileUtils.deleteFile(filePath);
    }

    @Override
    public boolean fileExists(String filePath) {
        return FileUtils.fileExists(filePath);
    }

    @Override
    public long getFileSize(String filePath) {
        return FileUtils.getFileSize(filePath);
    }
}

