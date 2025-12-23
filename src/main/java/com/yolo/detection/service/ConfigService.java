package com.yolo.detection.service;

import com.yolo.detection.dto.request.ConfigCreateRequest;
import com.yolo.detection.dto.request.ConfigQueryRequest;
import com.yolo.detection.dto.request.ConfigUpdateRequest;
import com.yolo.detection.dto.response.ConfigResponse;
import com.yolo.detection.dto.response.PageResponse;

/**
 * 配置管理服务接口
 */
public interface ConfigService {

    /**
     * 创建配置（支持文件上传或直接输入内容）
     */
    ConfigResponse createConfig(ConfigCreateRequest request);

    /**
     * 根据ID获取配置
     */
    ConfigResponse getConfigById(Long id);

    /**
     * 分页查询配置列表
     */
    PageResponse<ConfigResponse> listConfigs(ConfigQueryRequest request);

    /**
     * 更新配置
     */
    ConfigResponse updateConfig(Long id, ConfigUpdateRequest request);

    /**
     * 删除配置（软删除）
     */
    void deleteConfig(Long id);

    /**
     * 验证YAML格式
     */
    boolean validateYaml(String yamlContent);
}

