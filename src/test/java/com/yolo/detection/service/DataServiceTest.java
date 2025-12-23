package com.yolo.detection.service;

import com.yolo.detection.dto.request.DataUploadRequest;
import com.yolo.detection.dto.response.DataResponse;
import com.yolo.detection.entity.TrainingData;
import com.yolo.detection.exception.ResourceNotFoundException;
import com.yolo.detection.repository.TrainingDataRepository;
import com.yolo.detection.service.impl.DataServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 数据服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class DataServiceTest {

    @Mock
    private TrainingDataRepository trainingDataRepository;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private DataServiceImpl dataService;

    private MultipartFile mockFile;
    private TrainingData trainingData;

    @BeforeEach
    void setUp() {
        mockFile = new MockMultipartFile(
                "file",
                "test.jpg",
                "image/jpeg",
                "test image content".getBytes()
        );

        trainingData = new TrainingData();
        trainingData.setId(1L);
        trainingData.setFileName("test.jpg");
        trainingData.setFilePath("/data/test.jpg");
        trainingData.setFileSize(1000L);
        trainingData.setFileType("image/jpeg");
        trainingData.setStatus(0);
    }

    @Test
    void testUploadData_Success() {
        // Given
        DataUploadRequest request = new DataUploadRequest();
        request.setFile(mockFile);
        request.setDescription("Test image");
        request.setUploader("testuser");

        when(fileStorageService.saveFile(any(), any())).thenReturn("/data/test.jpg");
        when(trainingDataRepository.save(any(TrainingData.class))).thenReturn(trainingData);

        // When
        DataResponse response = dataService.uploadData(request);

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(trainingDataRepository, times(1)).save(any(TrainingData.class));
    }

    @Test
    void testGetDataById_Success() {
        // Given
        when(trainingDataRepository.findByIdAndStatus(1L, 0))
                .thenReturn(Optional.of(trainingData));

        // When
        DataResponse response = dataService.getDataById(1L);

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("test.jpg", response.getFileName());
    }

    @Test
    void testGetDataById_NotFound() {
        // Given
        when(trainingDataRepository.findByIdAndStatus(1L, 0))
                .thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            dataService.getDataById(1L);
        });
    }

    @Test
    void testDeleteData_Success() {
        // Given
        when(trainingDataRepository.findByIdAndStatus(1L, 0))
                .thenReturn(Optional.of(trainingData));
        when(trainingDataRepository.save(any(TrainingData.class))).thenReturn(trainingData);

        // When
        dataService.deleteData(1L);

        // Then
        verify(trainingDataRepository, times(1)).save(any(TrainingData.class));
        assertEquals(1, trainingData.getStatus());
    }
}

