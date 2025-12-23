package com.yolo.detection.service.impl;

import com.yolo.detection.dto.request.ConfigCreateRequest;
import com.yolo.detection.dto.request.ConfigQueryRequest;
import com.yolo.detection.dto.request.ConfigUpdateRequest;
import com.yolo.detection.dto.response.ConfigResponse;
import com.yolo.detection.dto.response.PageResponse;
import com.yolo.detection.entity.YamlConfig;
import com.yolo.detection.exception.FileUploadException;
import com.yolo.detection.exception.ResourceNotFoundException;
import com.yolo.detection.repository.YamlConfigRepository;
import com.yolo.detection.service.ConfigService;
import com.yolo.detection.service.FileStorageService;
import com.yolo.detection.util.FileUtils;
import com.yolo.detection.util.YamlUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 配置管理服务实现
 */
@Slf4j
@Service
public class ConfigServiceImpl implements ConfigService {

    @Autowired
    private YamlConfigRepository yamlConfigRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Override
    @Transactional
    public ConfigResponse createConfig(ConfigCreateRequest request) {
        YamlConfig yamlConfig = new YamlConfig();

        // 设置配置名称
        if (StringUtils.hasText(request.getConfigName())) {
            yamlConfig.setConfigName(request.getConfigName());
        } else {
            throw new FileUploadException("配置名称不能为空");
        }

        // 检查配置名称是否已存在
        yamlConfigRepository.findByConfigNameAndStatus(request.getConfigName(), 0)
                .ifPresent(config -> {
                    throw new FileUploadException("配置名称已存在: " + request.getConfigName());
                });

        String content = null;
        String filePath = null;

        // 处理文件上传方式
        if (request.getFile() != null && !request.getFile().isEmpty()) {
            MultipartFile file = request.getFile();
            
            // 验证文件扩展名（应该是.yaml或.yml）
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null) {
                throw new FileUploadException("文件名不能为空");
            }
            
            String extension = FileUtils.getFileExtension(originalFilename);
            if (!".yaml".equals(extension.toLowerCase()) && !".yml".equals(extension.toLowerCase())) {
                throw new FileUploadException("仅支持YAML格式文件（.yaml或.yml）");
            }

            // 保存文件
            filePath = fileStorageService.saveFile(file, "configs");

            // 读取文件内容
            try {
                content = new String(file.getBytes(), StandardCharsets.UTF_8);
            } catch (IOException e) {
                log.error("读取文件内容失败", e);
                throw new FileUploadException("读取文件内容失败: " + e.getMessage());
            }

            // 验证YAML格式
            YamlUtils.validateYaml(content);

            yamlConfig.setFilePath(filePath);
            yamlConfig.setContent(content);

        } else if (StringUtils.hasText(request.getContent())) {
            // 处理直接输入内容方式
            content = request.getContent();
            
            // 验证YAML格式
            YamlUtils.validateYaml(content);
            
            yamlConfig.setContent(content);
        } else {
            throw new FileUploadException("必须提供文件或配置内容");
        }

        yamlConfig.setDescription(request.getDescription());
        yamlConfig.setStatus(0);

        // 保存到数据库
        yamlConfig = yamlConfigRepository.save(yamlConfig);
        log.info("配置创建成功，ID: {}", yamlConfig.getId());

        return ConfigResponse.fromEntity(yamlConfig);
    }

    @Override
    public ConfigResponse getConfigById(Long id) {
        YamlConfig yamlConfig = yamlConfigRepository.findByIdAndStatus(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("配置不存在，ID: " + id));
        return ConfigResponse.fromEntity(yamlConfig);
    }

    @Override
    public PageResponse<ConfigResponse> listConfigs(ConfigQueryRequest request) {
        // 构建分页参数
        Pageable pageable = PageRequest.of(
                request.getPage() != null ? request.getPage() : 0,
                request.getSize() != null ? request.getSize() : 10,
                Sort.by(Sort.Direction.DESC, "createTime")
        );

        Page<YamlConfig> page;

        // 根据查询条件构建查询
        if (request.getStatus() != null && StringUtils.hasText(request.getConfigName())) {
            // 先按名称查询，然后在内存中过滤状态（因为JPA不支持同时按名称和状态查询）
            Page<YamlConfig> namePage = yamlConfigRepository.findByConfigNameContaining(request.getConfigName(), pageable);
            // 过滤出匹配状态的配置
            List<YamlConfig> filtered = namePage.getContent().stream()
                    .filter(config -> config.getStatus().equals(request.getStatus()))
                    .collect(java.util.stream.Collectors.toList());
            // 创建新的Page对象
            page = new org.springframework.data.domain.PageImpl<>(filtered, pageable, filtered.size());
        } else if (request.getStatus() != null) {
            page = yamlConfigRepository.findByStatus(request.getStatus(), pageable);
        } else if (StringUtils.hasText(request.getConfigName())) {
            page = yamlConfigRepository.findByConfigNameContaining(request.getConfigName(), pageable);
        } else if (StringUtils.hasText(request.getStartTime()) && StringUtils.hasText(request.getEndTime())) {
            LocalDateTime startTime = LocalDateTime.parse(request.getStartTime(), 
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            LocalDateTime endTime = LocalDateTime.parse(request.getEndTime(), 
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            page = yamlConfigRepository.findByCreateTimeBetween(startTime, endTime, pageable);
        } else {
            // 默认查询正常状态的配置
            page = yamlConfigRepository.findByStatus(0, pageable);
        }

        return PageResponse.of(page.map(ConfigResponse::fromEntity));
    }

    @Override
    @Transactional
    public ConfigResponse updateConfig(Long id, ConfigUpdateRequest request) {
        YamlConfig yamlConfig = yamlConfigRepository.findByIdAndStatus(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("配置不存在，ID: " + id));

        // 更新配置名称（如果提供且与现有不同）
        if (StringUtils.hasText(request.getConfigName()) && 
            !request.getConfigName().equals(yamlConfig.getConfigName())) {
            // 检查新名称是否已存在
            yamlConfigRepository.findByConfigNameAndStatus(request.getConfigName(), 0)
                    .ifPresent(config -> {
                        throw new FileUploadException("配置名称已存在: " + request.getConfigName());
                    });
            yamlConfig.setConfigName(request.getConfigName());
        }

        // 更新配置内容
        if (StringUtils.hasText(request.getContent())) {
            // 验证YAML格式
            YamlUtils.validateYaml(request.getContent());
            yamlConfig.setContent(request.getContent());
        }

        // 更新描述信息
        if (request.getDescription() != null) {
            yamlConfig.setDescription(request.getDescription());
        }

        yamlConfig = yamlConfigRepository.save(yamlConfig);
        log.info("配置更新成功，ID: {}", id);

        return ConfigResponse.fromEntity(yamlConfig);
    }

    @Override
    @Transactional
    public void deleteConfig(Long id) {
        YamlConfig yamlConfig = yamlConfigRepository.findByIdAndStatus(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("配置不存在，ID: " + id));

        // 软删除
        yamlConfig.setStatus(1);
        yamlConfigRepository.save(yamlConfig);
        log.info("配置删除成功（软删除），ID: {}", id);
    }

    @Override
    public boolean validateYaml(String yamlContent) {
        try {
            YamlUtils.validateYaml(yamlContent);
            return true;
        } catch (FileUploadException e) {
            return false;
        }
    }
}

