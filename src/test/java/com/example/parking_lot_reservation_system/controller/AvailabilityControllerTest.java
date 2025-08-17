package com.example.parking_lot_reservation_system.controller;


import com.example.parking_lot_reservation_system.dto.response.AvailabilityResponseDto;
import com.example.parking_lot_reservation_system.entity.VehicleType;
import com.example.parking_lot_reservation_system.service.AvailabilityService;
import com.example.parking_lot_reservation_system.service.VehicleTypeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AvailabilityController.class)
class AvailabilityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AvailabilityService availabilityService;

    @MockitoBean
    private VehicleTypeService vehicleTypeService;

    @Test
    void getAvailableSlots_Success() throws Exception {
        // Given
        LocalDateTime startTime = LocalDateTime.now().plusHours(1);
        LocalDateTime endTime = LocalDateTime.now().plusHours(3);

        VehicleType vehicleType = VehicleType.builder()
                .id(1L)
                .name("FOUR_WHEELER")
                .ratePerHour(30.0)
                .build();

        AvailabilityResponseDto responseDto = AvailabilityResponseDto.builder()
                .slotId(1L)
                .slotNumber("A1")
                .floorName("Ground Floor")
                .vehicleType(vehicleType)
                .build();

        Page<AvailabilityResponseDto> page = new PageImpl<>(List.of(responseDto));

        when(vehicleTypeService.findByName("FOUR_WHEELER")).thenReturn(Optional.of(vehicleType));
        when(availabilityService.getAvailableSlots(any(), any(), eq(vehicleType), any())).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/availability")
                        .param("startTime", startTime.toString())
                        .param("endTime", endTime.toString())
                        .param("vehicleTypeName", "FOUR_WHEELER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].slotId").value(1L))
                .andExpect(jsonPath("$.content[0].slotNumber").value("A1"));
    }

    @Test
    void getAvailableSlots_WithoutVehicleType_Success() throws Exception {
        // Given
        LocalDateTime startTime = LocalDateTime.now().plusHours(1);
        LocalDateTime endTime = LocalDateTime.now().plusHours(3);

        AvailabilityResponseDto responseDto = AvailabilityResponseDto.builder()
                .slotId(1L)
                .slotNumber("A1")
                .floorName("Ground Floor")
                .build();

        Page<AvailabilityResponseDto> page = new PageImpl<>(List.of(responseDto));
        when(availabilityService.getAvailableSlots(any(), any(), eq(null), any())).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/availability")
                        .param("startTime", startTime.toString())
                        .param("endTime", endTime.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].slotId").value(1L));
    }

    @Test
    void getAvailableSlots_InvalidVehicleType_ThrowsBadRequest() throws Exception {
        // Given
        LocalDateTime startTime = LocalDateTime.now().plusHours(1);
        LocalDateTime endTime = LocalDateTime.now().plusHours(3);

        when(vehicleTypeService.findByName("INVALID_TYPE")).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/availability")
                        .param("startTime", startTime.toString())
                        .param("endTime", endTime.toString())
                        .param("vehicleTypeName", "INVALID_TYPE"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAvailableSlots_BlankVehicleTypeName_Success() throws Exception {
        // Given
        LocalDateTime startTime = LocalDateTime.now().plusHours(1);
        LocalDateTime endTime = LocalDateTime.now().plusHours(3);

        AvailabilityResponseDto responseDto = AvailabilityResponseDto.builder()
                .slotId(1L)
                .slotNumber("A1")
                .floorName("Ground Floor")
                .build();

        Page<AvailabilityResponseDto> page = new PageImpl<>(List.of(responseDto));
        when(availabilityService.getAvailableSlots(any(), any(), eq(null), any())).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/availability")
                        .param("startTime", startTime.toString())
                        .param("endTime", endTime.toString())
                        .param("vehicleTypeName", "   "))
                .andExpect(status().isOk());
    }
}
