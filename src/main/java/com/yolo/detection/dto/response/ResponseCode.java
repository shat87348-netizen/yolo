package com.yolo.detection.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应码枚举
 */
@Getter
@AllArgsConstructor
public enum ResponseCode {

    /**
     * 成功
     */
    SUCCESS(200, "操作成功"),

    /**
     * 参数错误
     */
    BAD_REQUEST(400, "请求参数错误"),

    /**
     * 未授权
     */
    UNAUTHORIZED(401, "未授权"),

    /**
     * 禁止访问
     */
    FORBIDDEN(403, "禁止访问"),

    /**
     * 资源不存在
     */
    NOT_FOUND(404, "资源不存在"),

    /**
     * 方法不允许
     */
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),

    /**
     * 请求冲突
     */
    CONFLICT(409, "请求冲突"),

    /**
     * 服务器内部错误
     */
    INTERNAL_SERVER_ERROR(500, "服务器内部错误"),

    /**
     * 服务不可用
     */
    SERVICE_UNAVAILABLE(503, "服务不可用"),

    /**
     * 文件上传失败
     */
    FILE_UPLOAD_ERROR(1001, "文件上传失败"),

    /**
     * 文件不存在
     */
    FILE_NOT_FOUND(1002, "文件不存在"),

    /**
     * 文件删除失败
     */
    FILE_DELETE_ERROR(1003, "文件删除失败"),

    /**
     * Docker操作失败
     */
    DOCKER_ERROR(2001, "Docker操作失败"),

    /**
     * 容器创建失败
     */
    CONTAINER_CREATE_ERROR(2002, "容器创建失败"),

    /**
     * 容器执行失败
     */
    CONTAINER_EXEC_ERROR(2003, "容器执行失败"),

    /**
     * 任务执行失败
     */
    TASK_EXECUTION_ERROR(3001, "任务执行失败"),

    /**
     * 任务不存在
     */
    TASK_NOT_FOUND(3002, "任务不存在"),

    /**
     * 任务状态错误
     */
    TASK_STATUS_ERROR(3003, "任务状态错误"),

    /**
     * 数据库操作失败
     */
    DATABASE_ERROR(4001, "数据库操作失败");

    /**
     * 响应码
     */
    private final Integer code;

    /**
     * 响应消息
     */
    private final String message;
}

