package com.yolo.detection.util;

import com.yolo.detection.exception.FileUploadException;
import lombok.extern.slf4j.Slf4j;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.error.YAMLException;

import java.io.InputStream;
import java.util.Map;

/**
 * YAML工具类
 */
@Slf4j
public class YamlUtils {

    /**
     * 验证YAML格式
     */
    public static void validateYaml(String yamlContent) {
        if (yamlContent == null || yamlContent.trim().isEmpty()) {
            throw new FileUploadException("YAML内容不能为空");
        }

        try {
            Yaml yaml = new Yaml();
            yaml.load(yamlContent);
        } catch (YAMLException e) {
            log.error("YAML格式验证失败", e);
            throw new FileUploadException("YAML格式错误: " + e.getMessage());
        }
    }

    /**
     * 验证YAML文件
     */
    public static void validateYamlFile(InputStream inputStream) {
        try {
            Yaml yaml = new Yaml();
            yaml.load(inputStream);
        } catch (YAMLException e) {
            log.error("YAML文件格式验证失败", e);
            throw new FileUploadException("YAML文件格式错误: " + e.getMessage());
        }
    }

    /**
     * 解析YAML内容
     */
    public static Map<String, Object> parseYaml(String yamlContent) {
        try {
            Yaml yaml = new Yaml();
            return yaml.load(yamlContent);
        } catch (YAMLException e) {
            log.error("YAML解析失败", e);
            throw new FileUploadException("YAML解析失败: " + e.getMessage());
        }
    }
}

