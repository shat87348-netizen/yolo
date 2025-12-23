package com.yolo.detection.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 通用API响应类
 * 
 * @param <T> 响应数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 响应码
     */
    private Integer code;

    /**
     * 响应消息
     */
    private String message;

    /**
     * 响应数据
     */
    private T data;

    /**
     * 时间戳
     */
    private LocalDateTime timestamp;

    /**
     * 成功响应（无数据）
     */
    public static <T> ApiResponse<T> success() {
        return new ApiResponse<>(
            ResponseCode.SUCCESS.getCode(),
            ResponseCode.SUCCESS.getMessage(),
            null,
            LocalDateTime.now()
        );
    }

    /**
     * 成功响应（有数据）
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(
            ResponseCode.SUCCESS.getCode(),
            ResponseCode.SUCCESS.getMessage(),
            data,
            LocalDateTime.now()
        );
    }

    /**
     * 成功响应（自定义消息）
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(
            ResponseCode.SUCCESS.getCode(),
            message,
            data,
            LocalDateTime.now()
        );
    }

    /**
     * 失败响应
     */
    public static <T> ApiResponse<T> error(ResponseCode responseCode) {
        return new ApiResponse<>(
            responseCode.getCode(),
            responseCode.getMessage(),
            null,
            LocalDateTime.now()
        );
    }

    /**
     * 失败响应（自定义消息）
     */
    public static <T> ApiResponse<T> error(Integer code, String message) {
        return new ApiResponse<>(
            code,
            message,
            null,
            LocalDateTime.now()
        );
    }

    /**
     * 失败响应（使用响应码和自定义消息）
     */
    public static <T> ApiResponse<T> error(ResponseCode responseCode, String message) {
        return new ApiResponse<>(
            responseCode.getCode(),
            message,
            null,
            LocalDateTime.now()
        );
    }
}

