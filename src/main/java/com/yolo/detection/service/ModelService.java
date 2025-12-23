package com.yolo.detection.service;

import com.yolo.detection.dto.request.ModelQueryRequest;
import com.yolo.detection.dto.request.ModelUpdateRequest;
import com.yolo.detection.dto.request.ModelUploadRequest;
import com.yolo.detection.dto.response.ModelResponse;
import com.yolo.detection.dto.response.PageResponse;
import org.springframework.core.io.Resource;

/**
 * 模型管理服务接口
 */
public interface ModelService {

    /**
     * 上传模型文件
     */
    ModelResponse uploadModel(ModelUploadRequest request);

    /**
     * 根据ID获取模型
     */
    ModelResponse getModelById(Long id);

    /**
     * 分页查询模型列表
     */
    PageResponse<ModelResponse> listModels(ModelQueryRequest request);

    /**
     * 更新模型信息
     */
    ModelResponse updateModel(Long id, ModelUpdateRequest request);

    /**
     * 删除模型（软删除）
     */
    void deleteModel(Long id);

    /**
     * 下载模型文件
     */
    Resource downloadModel(Long id);
}

