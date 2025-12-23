package com.yolo.detection.controller;

import com.yolo.detection.dto.request.DataQueryRequest;
import com.yolo.detection.dto.request.DataUpdateRequest;
import com.yolo.detection.dto.request.DataUploadRequest;
import com.yolo.detection.dto.response.ApiResponse;
import com.yolo.detection.dto.response.DataResponse;
import com.yolo.detection.dto.response.PageResponse;
import com.yolo.detection.service.DataService;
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
 * 数据管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/data")
@Tag(name = "数据管理", description = "训练数据管理API")
public class DataController {

    @Autowired
    private DataService dataService;

    @PostMapping("/upload")
    @Operation(summary = "上传图片", description = "上传训练用的图片数据")
    public ApiResponse<DataResponse> uploadData(
            @Parameter(description = "上传的文件") @RequestParam("file") MultipartFile file,
            @Parameter(description = "描述信息") @RequestParam(value = "description", required = false) String description,
            @Parameter(description = "上传者") @RequestParam(value = "uploader", required = false) String uploader) {
        
        DataUploadRequest request = new DataUploadRequest();
        request.setFile(file);
        request.setDescription(description);
        request.setUploader(uploader);

        DataResponse response = dataService.uploadData(request);
        return ApiResponse.success("上传成功", response);
    }

    @GetMapping
    @Operation(summary = "查询数据列表", description = "分页查询训练数据列表，支持多种筛选条件")
    public ApiResponse<PageResponse<DataResponse>> listData(@Valid DataQueryRequest request) {
        PageResponse<DataResponse> response = dataService.listData(request);
        return ApiResponse.success(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取数据详情", description = "根据ID获取训练数据详情")
    public ApiResponse<DataResponse> getDataById(
            @Parameter(description = "数据ID") @PathVariable Long id) {
        DataResponse response = dataService.getDataById(id);
        return ApiResponse.success(response);
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "下载文件", description = "下载训练数据文件")
    public ResponseEntity<Resource> downloadData(
            @Parameter(description = "数据ID") @PathVariable Long id) {
        
        Resource resource = dataService.downloadData(id);
        
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新数据信息", description = "更新训练数据的描述信息")
    public ApiResponse<DataResponse> updateData(
            @Parameter(description = "数据ID") @PathVariable Long id,
            @Valid @RequestBody DataUpdateRequest request) {
        DataResponse response = dataService.updateData(id, request);
        return ApiResponse.success("更新成功", response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除数据", description = "删除训练数据（软删除）")
    public ApiResponse<Object> deleteData(
            @Parameter(description = "数据ID") @PathVariable Long id) {
        dataService.deleteData(id);
        return ApiResponse.success("删除成功");
    }
}

