package com.yolo.detection.service;

import com.yolo.detection.dto.request.TaskCreateRequest;
import com.yolo.detection.dto.response.TaskResponse;
import com.yolo.detection.entity.*;
import com.yolo.detection.exception.ResourceNotFoundException;
import com.yolo.detection.repository.*;
import com.yolo.detection.service.impl.TaskServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 任务服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private DetectionTaskRepository detectionTaskRepository;

    @Mock
    private TrainingDataRepository trainingDataRepository;

    @Mock
    private YoloModelRepository yoloModelRepository;

    @Mock
    private YamlConfigRepository yamlConfigRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    private YoloModel yoloModel;
    private TrainingData trainingData;
    private DetectionTask task;

    @BeforeEach
    void setUp() {
        yoloModel = new YoloModel();
        yoloModel.setId(1L);
        yoloModel.setModelName("yolov8");
        yoloModel.setModelType("yolov8");
        yoloModel.setDockerImage("ultralytics/ultralytics:latest");
        yoloModel.setStatus(0);

        trainingData = new TrainingData();
        trainingData.setId(1L);
        trainingData.setFileName("test.jpg");
        trainingData.setStatus(0);

        task = new DetectionTask();
        task.setId(1L);
        task.setTaskName("Test Task");
        task.setStatus(TaskStatus.PENDING);
        task.setYoloModel(yoloModel);
        task.setTrainingDataList(Arrays.asList(trainingData));
    }

    @Test
    void testCreateTask_Success() {
        // Given
        TaskCreateRequest request = new TaskCreateRequest();
        request.setTaskName("Test Task");
        request.setDataIds(Arrays.asList(1L));
        request.setModelId(1L);
        request.setCreator("testuser");

        when(yoloModelRepository.findByIdAndStatus(1L, 0))
                .thenReturn(Optional.of(yoloModel));
        when(trainingDataRepository.findByIdAndStatus(1L, 0))
                .thenReturn(Optional.of(trainingData));
        when(detectionTaskRepository.save(any(DetectionTask.class))).thenReturn(task);

        // When
        TaskResponse response = taskService.createTask(request);

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(detectionTaskRepository, times(1)).save(any(DetectionTask.class));
    }

    @Test
    void testCreateTask_ModelNotFound() {
        // Given
        TaskCreateRequest request = new TaskCreateRequest();
        request.setModelId(999L);

        when(yoloModelRepository.findByIdAndStatus(999L, 0))
                .thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            taskService.createTask(request);
        });
    }

    @Test
    void testCancelTask_Success() {
        // Given
        task.setStatus(TaskStatus.RUNNING);
        task.setContainerId("container123");

        when(detectionTaskRepository.findById(1L))
                .thenReturn(Optional.of(task));
        when(detectionTaskRepository.save(any(DetectionTask.class))).thenReturn(task);

        // When
        taskService.cancelTask(1L);

        // Then
        verify(detectionTaskRepository, times(1)).save(any(DetectionTask.class));
        assertEquals(TaskStatus.CANCELLED, task.getStatus());
    }

    @Test
    void testCancelTask_NotRunning() {
        // Given
        task.setStatus(TaskStatus.PENDING);

        when(detectionTaskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        // When & Then
        assertThrows(IllegalStateException.class, () -> {
            taskService.cancelTask(1L);
        });
    }
}

