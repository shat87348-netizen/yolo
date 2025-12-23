package com.yolo.detection.controller;

import com.yolo.detection.dto.request.ConfigCreateRequest;
import com.yolo.detection.dto.request.ConfigQueryRequest;
import com.yolo.detection.dto.request.ConfigUpdateRequest;
import com.yolo.detection.dto.response.ApiResponse;
import com.yolo.detection.dto.response.ConfigResponse;
import com.yolo.detection.dto.response.PageResponse;
import com.yolo.detection.service.ConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 配置管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/config")
@Tag(name = "配置管理", description = "YAML配置管理API")
public class ConfigController {

    @Autowired
    private ConfigService configService;

    @PostMapping
    @Operation(summary = "创建配置", description = "创建YAML配置，支持文件上传或直接输入内容")
    public ApiResponse<ConfigResponse> createConfig(
            @Parameter(description = "配置名称") @RequestParam(value = "configName", required = false) String configName,
            @Parameter(description = "上传的文件（文件上传方式）") @RequestParam(value = "file", required = false) MultipartFile file,
            @Parameter(description = "配置内容（直接输入内容方式）") @RequestParam(value = "content", required = false) String content,
            @Parameter(description = "描述信息") @RequestParam(value = "description", required = false) String description) {
        
        ConfigCreateRequest request = new ConfigCreateRequest();
        request.setConfigName(configName);
        request.setFile(file);
        request.setContent(content);
        request.setDescription(description);

        ConfigResponse response = configService.createConfig(request);
        return ApiResponse.success("创建成功", response);
    }

    @GetMapping
    @Operation(summary = "查询配置列表", description = "分页查询配置列表，支持多种筛选条件")
    public ApiResponse<PageResponse<ConfigResponse>> listConfigs(@Valid ConfigQueryRequest request) {
        PageResponse<ConfigResponse> response = configService.listConfigs(request);
        return ApiResponse.success(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取配置详情", description = "根据ID获取配置详情")
    public ApiResponse<ConfigResponse> getConfigById(
            @Parameter(description = "配置ID") @PathVariable Long id) {
        ConfigResponse response = configService.getConfigById(id);
        return ApiResponse.success(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新配置", description = "更新YAML配置信息")
    public ApiResponse<ConfigResponse> updateConfig(
            @Parameter(description = "配置ID") @PathVariable Long id,
            @Valid @RequestBody ConfigUpdateRequest request) {
        ConfigResponse response = configService.updateConfig(id, request);
        return ApiResponse.success("更新成功", response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除配置", description = "删除配置（软删除）")
    public ApiResponse<Object> deleteConfig(
            @Parameter(description = "配置ID") @PathVariable Long id) {
        configService.deleteConfig(id);
        return ApiResponse.success("删除成功");
    }

    @PostMapping("/validate")
    @Operation(summary = "验证YAML格式", description = "验证YAML内容格式是否正确")
    public ApiResponse<Boolean> validateYaml(
            @Parameter(description = "YAML内容") @RequestParam("content") String content) {
        boolean isValid = configService.validateYaml(content);
        return ApiResponse.success(isValid ? "YAML格式正确" : "YAML格式错误", isValid);
    }
}

