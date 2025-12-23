package com.yolo.detection.exception;

import com.yolo.detection.dto.response.ApiResponse;
import com.yolo.detection.dto.response.ResponseCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.HashMap;
import java.util.Map;

/**
 * 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理资源不存在异常
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<Object> handleResourceNotFoundException(ResourceNotFoundException e) {
        log.warn("资源不存在: {}", e.getMessage());
        return ApiResponse.error(ResponseCode.NOT_FOUND, e.getMessage());
    }

    /**
     * 处理文件上传异常
     */
    @ExceptionHandler(FileUploadException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Object> handleFileUploadException(FileUploadException e) {
        log.error("文件上传失败: {}", e.getMessage(), e);
        return ApiResponse.error(ResponseCode.FILE_UPLOAD_ERROR, e.getMessage());
    }

    /**
     * 处理文件大小超限异常
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Object> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException e) {
        log.warn("文件大小超限: {}", e.getMessage());
        return ApiResponse.error(ResponseCode.FILE_UPLOAD_ERROR, "文件大小超过限制");
    }

    /**
     * 处理Docker异常
     */
    @ExceptionHandler(DockerException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Object> handleDockerException(DockerException e) {
        log.error("Docker操作失败: {}", e.getMessage(), e);
        return ApiResponse.error(ResponseCode.DOCKER_ERROR, e.getMessage());
    }

    /**
     * 处理任务执行异常
     */
    @ExceptionHandler(TaskExecutionException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Object> handleTaskExecutionException(TaskExecutionException e) {
        log.error("任务执行失败: {}", e.getMessage(), e);
        return ApiResponse.error(ResponseCode.TASK_EXECUTION_ERROR, e.getMessage());
    }

    /**
     * 处理参数验证异常（@Valid）
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Map<String, String>> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException e) {
        log.warn("参数验证失败: {}", e.getMessage());
        Map<String, String> errors = new HashMap<>();
        e.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        ApiResponse<Map<String, String>> response = new ApiResponse<>();
        response.setCode(ResponseCode.BAD_REQUEST.getCode());
        response.setMessage("参数验证失败");
        response.setData(errors);
        response.setTimestamp(java.time.LocalDateTime.now());
        return response;
    }

    /**
     * 处理参数绑定异常（@Validated）
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Map<String, String>> handleBindException(BindException e) {
        log.warn("参数绑定失败: {}", e.getMessage());
        Map<String, String> errors = new HashMap<>();
        e.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        ApiResponse<Map<String, String>> response = new ApiResponse<>();
        response.setCode(ResponseCode.BAD_REQUEST.getCode());
        response.setMessage("参数绑定失败");
        response.setData(errors);
        response.setTimestamp(java.time.LocalDateTime.now());
        return response;
    }

    /**
     * 处理IllegalArgumentException
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Object> handleIllegalArgumentException(IllegalArgumentException e) {
        log.warn("非法参数: {}", e.getMessage());
        return ApiResponse.error(ResponseCode.BAD_REQUEST, e.getMessage());
    }

    /**
     * 处理通用异常
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Object> handleException(Exception e) {
        log.error("系统异常: {}", e.getMessage(), e);
        return ApiResponse.error(ResponseCode.INTERNAL_SERVER_ERROR, 
            "系统内部错误，请联系管理员");
    }
}

