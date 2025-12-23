package com.yolo.detection.service.impl;

import com.yolo.detection.dto.request.ModelQueryRequest;
import com.yolo.detection.dto.request.ModelUpdateRequest;
import com.yolo.detection.dto.request.ModelUploadRequest;
import com.yolo.detection.dto.response.ModelResponse;
import com.yolo.detection.dto.response.PageResponse;
import com.yolo.detection.entity.YoloModel;
import com.yolo.detection.exception.ResourceNotFoundException;
import com.yolo.detection.repository.YoloModelRepository;
import com.yolo.detection.service.FileStorageService;
import com.yolo.detection.service.ModelService;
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

/**
 * 模型管理服务实现
 */
@Slf4j
@Service
public class ModelServiceImpl implements ModelService {

    @Autowired
    private YoloModelRepository yoloModelRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Override
    @Transactional
    public ModelResponse uploadModel(ModelUploadRequest request) {
        MultipartFile file = request.getFile();
        
        // 验证文件
        FileUtils.validateModelFile(file);
        FileUtils.validateFileSize(file.getSize());

        // 保存文件
        String filePath = fileStorageService.saveFile(file, "models");

        // 创建实体对象
        YoloModel yoloModel = new YoloModel();
        
        // 设置模型名称（如果没有提供，使用文件名）
        if (StringUtils.hasText(request.getModelName())) {
            yoloModel.setModelName(request.getModelName());
        } else {
            String originalFilename = file.getOriginalFilename();
            String nameWithoutExt = originalFilename.substring(0, 
                    originalFilename.lastIndexOf('.'));
            yoloModel.setModelName(nameWithoutExt);
        }
        
        yoloModel.setVersion(request.getVersion());
        yoloModel.setModelType(request.getModelType());
        yoloModel.setFilePath(filePath);
        yoloModel.setFileSize(file.getSize());
        yoloModel.setDescription(request.getDescription());
        yoloModel.setUploader(request.getUploader());
        yoloModel.setDockerImage(request.getDockerImage());
        yoloModel.setStatus(0);

        // 保存到数据库
        yoloModel = yoloModelRepository.save(yoloModel);
        log.info("模型上传成功，ID: {}", yoloModel.getId());

        return ModelResponse.fromEntity(yoloModel);
    }

    @Override
    public ModelResponse getModelById(Long id) {
        YoloModel yoloModel = yoloModelRepository.findByIdAndStatus(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("模型不存在，ID: " + id));
        return ModelResponse.fromEntity(yoloModel);
    }

    @Override
    public PageResponse<ModelResponse> listModels(ModelQueryRequest request) {
        // 构建分页参数
        Pageable pageable = PageRequest.of(
                request.getPage() != null ? request.getPage() : 0,
                request.getSize() != null ? request.getSize() : 10,
                Sort.by(Sort.Direction.DESC, "uploadTime")
        );

        Page<YoloModel> page;

        // 根据查询条件构建查询
        if (request.getStatus() != null && request.getModelType() != null) {
            page = yoloModelRepository.findByStatusAndModelType(
                    request.getStatus(), request.getModelType(), pageable);
        } else if (request.getStatus() != null) {
            page = yoloModelRepository.findByStatus(request.getStatus(), pageable);
        } else if (request.getModelType() != null) {
            page = yoloModelRepository.findByModelType(request.getModelType(), pageable);
        } else if (request.getUploader() != null) {
            page = yoloModelRepository.findByUploader(request.getUploader(), pageable);
        } else if (StringUtils.hasText(request.getModelName())) {
            page = yoloModelRepository.findByModelNameContaining(request.getModelName(), pageable);
        } else if (StringUtils.hasText(request.getStartTime()) && StringUtils.hasText(request.getEndTime())) {
            LocalDateTime startTime = LocalDateTime.parse(request.getStartTime(), 
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            LocalDateTime endTime = LocalDateTime.parse(request.getEndTime(), 
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            page = yoloModelRepository.findByUploadTimeBetween(startTime, endTime, pageable);
        } else {
            // 默认查询正常状态的模型
            page = yoloModelRepository.findByStatus(0, pageable);
        }

        return PageResponse.of(page.map(ModelResponse::fromEntity));
    }

    @Override
    @Transactional
    public ModelResponse updateModel(Long id, ModelUpdateRequest request) {
        YoloModel yoloModel = yoloModelRepository.findByIdAndStatus(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("模型不存在，ID: " + id));

        // 更新字段
        if (request.getModelName() != null) {
            yoloModel.setModelName(request.getModelName());
        }
        if (request.getVersion() != null) {
            yoloModel.setVersion(request.getVersion());
        }
        if (request.getModelType() != null) {
            yoloModel.setModelType(request.getModelType());
        }
        if (request.getDescription() != null) {
            yoloModel.setDescription(request.getDescription());
        }
        if (request.getDockerImage() != null) {
            yoloModel.setDockerImage(request.getDockerImage());
        }

        yoloModel = yoloModelRepository.save(yoloModel);
        log.info("模型更新成功，ID: {}", id);

        return ModelResponse.fromEntity(yoloModel);
    }

    @Override
    @Transactional
    public void deleteModel(Long id) {
        YoloModel yoloModel = yoloModelRepository.findByIdAndStatus(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("模型不存在，ID: " + id));

        // 软删除
        yoloModel.setStatus(1);
        yoloModelRepository.save(yoloModel);
        log.info("模型删除成功（软删除），ID: {}", id);
    }

    @Override
    public Resource downloadModel(Long id) {
        YoloModel yoloModel = yoloModelRepository.findByIdAndStatus(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("模型不存在，ID: " + id));

        String filePath = yoloModel.getFilePath();
        if (!fileStorageService.fileExists(filePath)) {
            throw new ResourceNotFoundException("文件不存在: " + filePath);
        }

        return new FileSystemResource(filePath);
    }
}

