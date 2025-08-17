package com.example.parking_lot_reservation_system.controller;

import com.example.parking_lot_reservation_system.dto.request.FloorRequestDto;
import com.example.parking_lot_reservation_system.dto.response.FloorResponseDto;
import com.example.parking_lot_reservation_system.service.FloorService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FloorController.class)
class FloorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FloorService floorService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createFloor_Success() throws Exception {
        // Given
        FloorRequestDto requestDto = new FloorRequestDto();
        requestDto.setName("Ground Floor");

        FloorResponseDto responseDto = FloorResponseDto.builder()
                .id(1L)
                .name("Ground Floor")
                .build();

        when(floorService.createFloor(any(FloorRequestDto.class))).thenReturn(responseDto);

        // When & Then
        mockMvc.perform(post("/floors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Ground Floor"));
    }

    @Test
    void createFloor_InvalidInput_ValidationError() throws Exception {
        // Given
        FloorRequestDto requestDto = new FloorRequestDto();
        // name is null - should trigger validation error

        // When & Then
        mockMvc.perform(post("/floors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllFloors_Success() throws Exception {
        // Given
        List<FloorResponseDto> floors = List.of(
                FloorResponseDto.builder().id(1L).name("Ground Floor").build(),
                FloorResponseDto.builder().id(2L).name("First Floor").build()
        );

        when(floorService.getAllFloors()).thenReturn(floors);

        // When & Then
        mockMvc.perform(get("/floors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Ground Floor"));
    }
}