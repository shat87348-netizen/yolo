package com.yolo.detection.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yolo.detection.dto.response.DataResponse;
import com.yolo.detection.dto.response.PageResponse;
import com.yolo.detection.service.DataService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 数据控制器测试
 */
@WebMvcTest(DataController.class)
class DataControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DataService dataService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testUploadData() throws Exception {
        // Given
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.jpg",
                "image/jpeg",
                "test content".getBytes()
        );

        DataResponse response = new DataResponse();
        response.setId(1L);
        response.setFileName("test.jpg");

        when(dataService.uploadData(any())).thenReturn(response);

        // When & Then
        mockMvc.perform(multipart("/api/data/upload")
                        .file(file)
                        .param("description", "Test image")
                        .param("uploader", "testuser"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1L));
    }

    @Test
    void testGetDataById() throws Exception {
        // Given
        DataResponse response = new DataResponse();
        response.setId(1L);
        response.setFileName("test.jpg");

        when(dataService.getDataById(1L)).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/data/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1L));
    }

    @Test
    void testListData() throws Exception {
        // Given
        DataResponse response = new DataResponse();
        response.setId(1L);
        PageResponse<DataResponse> pageResponse = PageResponse.of(
                new PageImpl<>(Arrays.asList(response))
        );

        when(dataService.listData(any())).thenReturn(pageResponse);

        // When & Then
        mockMvc.perform(get("/api/data")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content").isArray());
    }

    @Test
    void testDeleteData() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/data/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}

