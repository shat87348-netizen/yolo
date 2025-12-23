package com.yolo.detection.service;

import com.yolo.detection.dto.request.DataQueryRequest;
import com.yolo.detection.dto.request.DataUpdateRequest;
import com.yolo.detection.dto.request.DataUploadRequest;
import com.yolo.detection.dto.response.DataResponse;
import com.yolo.detection.dto.response.PageResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * 数据管理服务接口
 */
public interface DataService {

    /**
     * 上传图片数据
     */
    DataResponse uploadData(DataUploadRequest request);

    /**
     * 根据ID获取数据
     */
    DataResponse getDataById(Long id);

    /**
     * 分页查询数据列表
     */
    PageResponse<DataResponse> listData(DataQueryRequest request);

    /**
     * 更新数据信息
     */
    DataResponse updateData(Long id, DataUpdateRequest request);

    /**
     * 删除数据（软删除）
     */
    void deleteData(Long id);

    /**
     * 下载数据文件
     */
    Resource downloadData(Long id);
}

