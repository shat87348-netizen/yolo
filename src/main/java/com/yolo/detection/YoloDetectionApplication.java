package com.yolo.detection;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * YOLO目标检测系统主应用类
 * 
 * @author YOLO Detection Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableAsync
public class YoloDetectionApplication {

    public static void main(String[] args) {
        SpringApplication.run(YoloDetectionApplication.class, args);
    }
}

