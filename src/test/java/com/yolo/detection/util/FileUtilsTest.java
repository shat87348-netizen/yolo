package com.yolo.detection.util;

import com.yolo.detection.exception.FileUploadException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 文件工具类测试
 */
class FileUtilsTest {

    @Test
    void testValidateImageFile_Success() {
        // Given
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.jpg",
                "image/jpeg",
                "test content".getBytes()
        );

        // When & Then
        assertDoesNotThrow(() -> FileUtils.validateImageFile(file));
    }

    @Test
    void testValidateImageFile_InvalidType() {
        // Given
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "test content".getBytes()
        );

        // When & Then
        assertThrows(FileUploadException.class, () -> {
            FileUtils.validateImageFile(file);
        });
    }

    @Test
    void testValidateModelFile_Success() {
        // Given
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "model.pt",
                "application/octet-stream",
                "test content".getBytes()
        );

        // When & Then
        assertDoesNotThrow(() -> FileUtils.validateModelFile(file));
    }

    @Test
    void testValidateModelFile_InvalidType() {
        // Given
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "model.txt",
                "text/plain",
                "test content".getBytes()
        );

        // When & Then
        assertThrows(FileUploadException.class, () -> {
            FileUtils.validateModelFile(file);
        });
    }

    @Test
    void testGenerateUniqueFileName() {
        // Given
        String originalFilename = "test.jpg";

        // When
        String uniqueName = FileUtils.generateUniqueFileName(originalFilename);

        // Then
        assertNotNull(uniqueName);
        assertTrue(uniqueName.contains(".jpg"));
        assertNotEquals(originalFilename, uniqueName);
    }

    @Test
    void testGetFileExtension() {
        assertEquals(".jpg", FileUtils.getFileExtension("test.jpg"));
        assertEquals(".pt", FileUtils.getFileExtension("model.pt"));
        assertEquals("", FileUtils.getFileExtension("noextension"));
    }
}

