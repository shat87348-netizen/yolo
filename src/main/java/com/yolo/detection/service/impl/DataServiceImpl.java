package com.yolo.detection.service.impl;

import com.yolo.detection.dto.request.DataQueryRequest;
import com.yolo.detection.dto.request.DataUpdateRequest;
import com.yolo.detection.dto.request.DataUploadRequest;
import com.yolo.detection.dto.response.DataResponse;
import com.yolo.detection.dto.response.PageResponse;
import com.yolo.detection.entity.TrainingData;
import com.yolo.detection.exception.ResourceNotFoundException;
import com.yolo.detection.repository.TrainingDataRepository;
import com.yolo.detection.service.DataService;
import com.yolo.detection.service.FileStorageService;
import com.yolo.detection.util.FileUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

/**
 * 数据管理服务实现
 */
@Slf4j
@Service
public class DataServiceImpl implements DataService {

    @Autowired
    private TrainingDataRepository trainingDataRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Override
    @Transactional
    public DataResponse uploadData(DataUploadRequest request) {
        MultipartFile file = request.getFile();
        
        // 验证文件
        FileUtils.validateImageFile(file);
        FileUtils.validateFileSize(file.getSize());

        // 保存文件
        String filePath = fileStorageService.saveFile(file, null);

        // 创建实体对象
        TrainingData trainingData = new TrainingData();
        trainingData.setFileName(FileUtils.generateUniqueFileName(file.getOriginalFilename()));
        trainingData.setOriginalFileName(file.getOriginalFilename());
        trainingData.setFilePath(filePath);
        trainingData.setFileSize(file.getSize());
        trainingData.setFileType(file.getContentType());
        trainingData.setDescription(request.getDescription());
        trainingData.setUploader(request.getUploader());
        trainingData.setStatus(0);

        // 保存到数据库
        trainingData = trainingDataRepository.save(trainingData);
        log.info("数据上传成功，ID: {}", trainingData.getId());

        return DataResponse.fromEntity(trainingData);
    }

    @Override
    public DataResponse getDataById(Long id) {
        TrainingData trainingData = trainingDataRepository.findByIdAndStatus(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("数据不存在，ID: " + id));
        return DataResponse.fromEntity(trainingData);
    }

    @Override
    public PageResponse<DataResponse> listData(DataQueryRequest request) {
        // 构建分页参数
        Pageable pageable = PageRequest.of(
                request.getPage() != null ? request.getPage() : 0,
                request.getSize() != null ? request.getSize() : 10,
                Sort.by(Sort.Direction.DESC, "uploadTime")
        );

        Page<TrainingData> page;

        // 根据查询条件构建查询
        if (request.getStatus() != null && request.getUploader() != null) {
            page = trainingDataRepository.findByStatusAndUploader(
                    request.getStatus(), request.getUploader(), pageable);
        } else if (request.getStatus() != null) {
            page = trainingDataRepository.findByStatus(request.getStatus(), pageable);
        } else if (request.getUploader() != null) {
            page = trainingDataRepository.findByUploader(request.getUploader(), pageable);
        } else if (request.getFileType() != null) {
            page = trainingDataRepository.findByFileType(request.getFileType(), pageable);
        } else if (StringUtils.hasText(request.getFileName())) {
            page = trainingDataRepository.findByFileNameContaining(request.getFileName(), pageable);
        } else if (StringUtils.hasText(request.getStartTime()) && StringUtils.hasText(request.getEndTime())) {
            LocalDateTime startTime = LocalDateTime.parse(request.getStartTime(), 
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            LocalDateTime endTime = LocalDateTime.parse(request.getEndTime(), 
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            page = trainingDataRepository.findByUploadTimeBetween(startTime, endTime, pageable);
        } else {
            // 默认查询正常状态的数据
            page = trainingDataRepository.findByStatus(0, pageable);
        }

        return PageResponse.of(page.map(DataResponse::fromEntity));
    }

    @Override
    @Transactional
    public DataResponse updateData(Long id, DataUpdateRequest request) {
        TrainingData trainingData = trainingDataRepository.findByIdAndStatus(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("数据不存在，ID: " + id));

        // 更新描述信息
        if (request.getDescription() != null) {
            trainingData.setDescription(request.getDescription());
        }

        trainingData = trainingDataRepository.save(trainingData);
        log.info("数据更新成功，ID: {}", id);

        return DataResponse.fromEntity(trainingData);
    }

    @Override
    @Transactional
    public void deleteData(Long id) {
        TrainingData trainingData = trainingDataRepository.findByIdAndStatus(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("数据不存在，ID: " + id));

        // 软删除
        trainingData.setStatus(1);
        trainingDataRepository.save(trainingData);
        log.info("数据删除成功（软删除），ID: {}", id);
    }

    @Override
    public Resource downloadData(Long id) {
        TrainingData trainingData = trainingDataRepository.findByIdAndStatus(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("数据不存在，ID: " + id));

        String filePath = trainingData.getFilePath();
        if (!fileStorageService.fileExists(filePath)) {
            throw new ResourceNotFoundException("文件不存在: " + filePath);
        }

        return new FileSystemResource(filePath);
    }
}

