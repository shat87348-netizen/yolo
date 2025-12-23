package com.yolo.detection.util;

import com.yolo.detection.exception.FileUploadException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.nio.file.InvalidPathException;

/**
 * 文件工具类
 */
@Slf4j
public class FileUtils {

    /**
     * 允许的图片文件类型
     */
    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "image/jpeg", "image/jpg", "image/png", "image/gif", "image/bmp", "image/webp"
    );

    /**
     * 允许的图片文件扩展名
     */
    private static final List<String> ALLOWED_IMAGE_EXTENSIONS = Arrays.asList(
            ".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp"
    );

    /**
     * 允许的模型文件扩展名
     */
    private static final List<String> ALLOWED_MODEL_EXTENSIONS = Arrays.asList(
            ".pt", ".onnx", ".torch", ".pth", ".weights"
    );

    /**
     * 最大文件大小（10GB）
     */
    private static final long MAX_FILE_SIZE = 10L * 1024 * 1024 * 1024;

    /**
     * 验证文件类型是否为图片
     */
    public static void validateImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileUploadException("文件不能为空");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase())) {
            throw new FileUploadException("不支持的文件类型，仅支持图片格式（jpg, jpeg, png, gif, bmp, webp）");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new FileUploadException("文件名不能为空");
        }

        String extension = getFileExtension(originalFilename);
        if (!ALLOWED_IMAGE_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new FileUploadException("不支持的文件扩展名，仅支持图片格式");
        }
    }

    /**
     * 验证文件类型是否为模型文件
     */
    public static void validateModelFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileUploadException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new FileUploadException("文件名不能为空");
        }

        String extension = getFileExtension(originalFilename);
        if (!ALLOWED_MODEL_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new FileUploadException("不支持的文件扩展名，仅支持模型格式（.pt, .onnx, .torch, .pth, .weights）");
        }
    }

    /**
     * 验证文件大小
     */
    public static void validateFileSize(long fileSize) {
        if (fileSize <= 0) {
            throw new FileUploadException("文件大小无效");
        }
        if (fileSize > MAX_FILE_SIZE) {
            throw new FileUploadException("文件大小超过限制（最大10GB）");
        }
    }

    /**
     * 生成安全的文件名（防止路径遍历攻击）
     */
    public static String generateSafeFileName(String originalFilename) {
        if (originalFilename == null || originalFilename.isEmpty()) {
            return UUID.randomUUID().toString();
        }

        // 获取文件名（移除路径）
        String filename = new File(originalFilename).getName();
        
        // 移除路径分隔符，防止路径遍历攻击
        String safeName = filename.replaceAll("[/\\\\]", "_");
        
        // 移除特殊字符（保留字母、数字、点、下划线、连字符）
        safeName = safeName.replaceAll("[^a-zA-Z0-9._-]", "_");
        
        // 防止文件名以点开头或结尾
        safeName = safeName.replaceAll("^\\.+|\\.+$", "");
        
        // 如果文件名过长，截取前100个字符
        if (safeName.length() > 100) {
            String extension = getFileExtension(safeName);
            safeName = safeName.substring(0, 100 - extension.length()) + extension;
        }

        // 如果处理后的文件名为空，生成UUID
        if (safeName.isEmpty()) {
            safeName = UUID.randomUUID().toString();
        }

        return safeName;
    }

    /**
     * 生成唯一文件名（带时间戳和UUID）
     */
    public static String generateUniqueFileName(String originalFilename) {
        String extension = getFileExtension(originalFilename);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        return timestamp + "_" + uuid + extension;
    }

    /**
     * 获取文件扩展名
     */
    public static String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1 || lastDotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(lastDotIndex);
    }

    /**
     * 获取文件MIME类型
     */
    public static String getContentType(String filename) {
        String extension = getFileExtension(filename).toLowerCase();
        switch (extension) {
            case ".jpg":
            case ".jpeg":
                return "image/jpeg";
            case ".png":
                return "image/png";
            case ".gif":
                return "image/gif";
            case ".bmp":
                return "image/bmp";
            case ".webp":
                return "image/webp";
            default:
                return "application/octet-stream";
        }
    }

    /**
     * 创建目录（如果不存在）
     */
    public static void createDirectoryIfNotExists(String directoryPath) {
        try {
            // 验证路径安全性
            validatePath(directoryPath);
            
            Path path = Paths.get(directoryPath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                log.info("创建目录: {}", directoryPath);
            }
        } catch (IOException e) {
            log.error("创建目录失败: {}", directoryPath, e);
            throw new FileUploadException("创建目录失败: " + directoryPath);
        } catch (InvalidPathException e) {
            log.error("无效的路径: {}", directoryPath, e);
            throw new FileUploadException("无效的路径: " + directoryPath);
        }
    }

    /**
     * 验证路径安全性（防止路径遍历攻击）
     */
    public static void validatePath(String path) {
        if (path == null || path.isEmpty()) {
            throw new FileUploadException("路径不能为空");
        }
        
        // 检查是否包含路径遍历字符
        if (path.contains("..") || path.contains("~")) {
            throw new FileUploadException("路径包含非法字符");
        }
        
        // 检查路径是否在允许的范围内
        try {
            Path normalizedPath = Paths.get(path).normalize();
            String normalized = normalizedPath.toString();
            if (normalized.contains("..")) {
                throw new FileUploadException("路径包含非法字符");
            }
        } catch (InvalidPathException e) {
            throw new FileUploadException("无效的路径: " + path);
        }
    }

    /**
     * 删除文件
     */
    public static boolean deleteFile(String filePath) {
        try {
            Path path = Paths.get(filePath);
            if (Files.exists(path)) {
                Files.delete(path);
                log.info("删除文件: {}", filePath);
                return true;
            }
            return false;
        } catch (IOException e) {
            log.error("删除文件失败: {}", filePath, e);
            return false;
        }
    }

    /**
     * 检查文件是否存在
     */
    public static boolean fileExists(String filePath) {
        return Files.exists(Paths.get(filePath));
    }

    /**
     * 获取文件大小
     */
    public static long getFileSize(String filePath) {
        try {
            return Files.size(Paths.get(filePath));
        } catch (IOException e) {
            log.error("获取文件大小失败: {}", filePath, e);
            return 0;
        }
    }
}

