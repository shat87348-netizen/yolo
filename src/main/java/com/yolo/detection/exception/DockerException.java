package com.yolo.detection.exception;

/**
 * Docker操作异常
 */
public class DockerException extends RuntimeException {

    public DockerException(String message) {
        super(message);
    }

    public DockerException(String message, Throwable cause) {
        super(message, cause);
    }
}

