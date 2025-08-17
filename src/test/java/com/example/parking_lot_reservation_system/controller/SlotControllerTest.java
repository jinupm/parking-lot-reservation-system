package com.example.parking_lot_reservation_system.controller;

import com.example.parking_lot_reservation_system.dto.request.SlotRequestDto;
import com.example.parking_lot_reservation_system.dto.response.SlotResponseDto;
import com.example.parking_lot_reservation_system.service.SlotService;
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

@WebMvcTest(SlotController.class)
class SlotControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SlotService slotService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createSlot_Success() throws Exception {
        // Given
        SlotRequestDto requestDto = new SlotRequestDto();
        requestDto.setSlotNumber("A1");
        requestDto.setFloorId(1L);
        requestDto.setVehicleTypeId(1L);

        SlotResponseDto responseDto = SlotResponseDto.builder()
                .id(1L)
                .slotNumber("A1")
                .vehicleTypeName("FOUR_WHEELER")
                .build();

        when(slotService.createSlot(any())).thenReturn(responseDto);

        // When & Then
        mockMvc.perform(post("/slots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.slotNumber").value("A1"));
    }

    @Test
    void getAllSlots_Success() throws Exception {
        // Given
        List<SlotResponseDto> slots = List.of(
                SlotResponseDto.builder().id(1L).slotNumber("A1").build(),
                SlotResponseDto.builder().id(2L).slotNumber("A2").build()
        );

        when(slotService.getAllSlots()).thenReturn(slots);

        // When & Then
        mockMvc.perform(get("/slots"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
