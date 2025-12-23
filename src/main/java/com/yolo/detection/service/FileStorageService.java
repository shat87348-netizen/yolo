package com.yolo.detection.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.InputStream;

/**
 * 文件存储服务接口
 */
public interface FileStorageService {

    /**
     * 保存文件
     *
     * @param file 上传的文件
     * @param subPath 子路径（相对于存储根目录）
     * @return 文件存储路径
     */
    String saveFile(MultipartFile file, String subPath);

    /**
     * 获取文件
     *
     * @param filePath 文件路径
     * @return 文件对象
     */
    File getFile(String filePath);

    /**
     * 获取文件输入流
     *
     * @param filePath 文件路径
     * @return 文件输入流
     */
    InputStream getFileInputStream(String filePath);

    /**
     * 删除文件
     *
     * @param filePath 文件路径
     * @return 是否删除成功
     */
    boolean deleteFile(String filePath);

    /**
     * 检查文件是否存在
     *
     * @param filePath 文件路径
     * @return 是否存在
     */
    boolean fileExists(String filePath);

    /**
     * 获取文件大小
     *
     * @param filePath 文件路径
     * @return 文件大小（字节）
     */
    long getFileSize(String filePath);
}

