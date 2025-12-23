package com.yolo.detection.controller;

import com.yolo.detection.dto.request.ModelQueryRequest;
import com.yolo.detection.dto.request.ModelUpdateRequest;
import com.yolo.detection.dto.request.ModelUploadRequest;
import com.yolo.detection.dto.response.ApiResponse;
import com.yolo.detection.dto.response.ModelResponse;
import com.yolo.detection.dto.response.PageResponse;
import com.yolo.detection.service.ModelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 模型管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/model")
@Tag(name = "模型管理", description = "YOLO模型管理API")
public class ModelController {

    @Autowired
    private ModelService modelService;

    @PostMapping("/upload")
    @Operation(summary = "上传模型", description = "上传YOLO模型文件（.pt, .onnx等格式）")
    public ApiResponse<ModelResponse> uploadModel(
            @Parameter(description = "上传的文件") @RequestParam("file") MultipartFile file,
            @Parameter(description = "模型名称") @RequestParam(value = "modelName", required = false) String modelName,
            @Parameter(description = "模型版本") @RequestParam(value = "version", required = false) String version,
            @Parameter(description = "模型类型") @RequestParam(value = "modelType", required = false) String modelType,
            @Parameter(description = "描述信息") @RequestParam(value = "description", required = false) String description,
            @Parameter(description = "上传者") @RequestParam(value = "uploader", required = false) String uploader,
            @Parameter(description = "Docker镜像") @RequestParam(value = "dockerImage", required = false) String dockerImage) {
        
        ModelUploadRequest request = new ModelUploadRequest();
        request.setFile(file);
        request.setModelName(modelName);
        request.setVersion(version);
        request.setModelType(modelType);
        request.setDescription(description);
        request.setUploader(uploader);
        request.setDockerImage(dockerImage);

        ModelResponse response = modelService.uploadModel(request);
        return ApiResponse.success("上传成功", response);
    }

    @GetMapping
    @Operation(summary = "查询模型列表", description = "分页查询模型列表，支持多种筛选条件")
    public ApiResponse<PageResponse<ModelResponse>> listModels(@Valid ModelQueryRequest request) {
        PageResponse<ModelResponse> response = modelService.listModels(request);
        return ApiResponse.success(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取模型详情", description = "根据ID获取模型详情")
    public ApiResponse<ModelResponse> getModelById(
            @Parameter(description = "模型ID") @PathVariable Long id) {
        ModelResponse response = modelService.getModelById(id);
        return ApiResponse.success(response);
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "下载模型文件", description = "下载YOLO模型文件")
    public ResponseEntity<Resource> downloadModel(
            @Parameter(description = "模型ID") @PathVariable Long id) {
        
        Resource resource = modelService.downloadModel(id);
        
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新模型信息", description = "更新模型的基本信息")
    public ApiResponse<ModelResponse> updateModel(
            @Parameter(description = "模型ID") @PathVariable Long id,
            @Valid @RequestBody ModelUpdateRequest request) {
        ModelResponse response = modelService.updateModel(id, request);
        return ApiResponse.success("更新成功", response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除模型", description = "删除模型（软删除）")
    public ApiResponse<Object> deleteModel(
            @Parameter(description = "模型ID") @PathVariable Long id) {
        modelService.deleteModel(id);
        return ApiResponse.success("删除成功");
    }
}

