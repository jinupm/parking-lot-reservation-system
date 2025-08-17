package com.example.parking_lot_reservation_system.controller;

import com.example.parking_lot_reservation_system.entity.VehicleType;
import com.example.parking_lot_reservation_system.repository.VehicleTypeRepository;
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

@WebMvcTest(VehicleTypeController.class)
class VehicleTypeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VehicleTypeRepository vehicleTypeRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createVehicleType_Success() throws Exception {
        // Given
        VehicleType vehicleType = VehicleType.builder()
                .name("FOUR_WHEELER")
                .ratePerHour(30.0)
                .build();

        VehicleType savedVehicleType = VehicleType.builder()
                .id(1L)
                .name("FOUR_WHEELER")
                .ratePerHour(30.0)
                .build();

        when(vehicleTypeRepository.save(any())).thenReturn(savedVehicleType);

        // When & Then
        mockMvc.perform(post("/vehicle-types")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vehicleType)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("FOUR_WHEELER"));
    }

    @Test
    void getAllVehicleTypes_Success() throws Exception {
        // Given
        List<VehicleType> vehicleTypes = List.of(
                VehicleType.builder().id(1L).name("TWO_WHEELER").ratePerHour(20.0).build(),
                VehicleType.builder().id(2L).name("FOUR_WHEELER").ratePerHour(30.0).build()
        );

        when(vehicleTypeRepository.findAll()).thenReturn(vehicleTypes);

        // When & Then
        mockMvc.perform(get("/vehicle-types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }
}

