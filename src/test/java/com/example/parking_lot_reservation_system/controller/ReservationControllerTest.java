package com.example.parking_lot_reservation_system.controller;

import com.example.parking_lot_reservation_system.dto.request.ReservationRequestDto;
import com.example.parking_lot_reservation_system.dto.response.ReservationResponseDto;
import com.example.parking_lot_reservation_system.service.ReservationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReservationService reservationService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void reserveSlot_Success() throws Exception {
        // Given
        ReservationRequestDto requestDto = new ReservationRequestDto();
        requestDto.setSlotId(1L);
        requestDto.setVehicleNumber("KA05MH1234");
        requestDto.setStartTime(LocalDateTime.now().plusHours(1));
        requestDto.setEndTime(LocalDateTime.now().plusHours(3));

        ReservationResponseDto responseDto = ReservationResponseDto.builder()
                .id(1L)
                .vehicleNumber("KA05MH1234")
                .slotNumber("A1")
                .floorName("Ground Floor")
                .startTime(requestDto.getStartTime())
                .endTime(requestDto.getEndTime())
                .totalCost(60.0)
                .build();

        when(reservationService.reserveSlot(any())).thenReturn(responseDto);

        // When & Then
        mockMvc.perform(post("/reservations/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.vehicleNumber").value("KA05MH1234"));
    }

    @Test
    void getReservation_Success() throws Exception {
        // Given
        ReservationResponseDto responseDto = ReservationResponseDto.builder()
                .id(1L)
                .vehicleNumber("KA05MH1234")
                .slotNumber("A1")
                .floorName("Ground Floor")
                .totalCost(60.0)
                .build();

        when(reservationService.getReservation(1L)).thenReturn(responseDto);

        // When & Then
        mockMvc.perform(get("/reservations/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.vehicleNumber").value("KA05MH1234"));
    }

    @Test
    void getAllReservations_Success() throws Exception {
        // Given
        List<ReservationResponseDto> reservations = List.of(
                ReservationResponseDto.builder().id(1L).vehicleNumber("KA05MH1234").build(),
                ReservationResponseDto.builder().id(2L).vehicleNumber("KA05MH5678").build()
        );

        when(reservationService.getAllReservations()).thenReturn(reservations);

        // When & Then
        mockMvc.perform(get("/reservations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void cancelReservation_Success() throws Exception {
        // Given
        doNothing().when(reservationService).cancelReservation(1L);

        // When & Then
        mockMvc.perform(delete("/reservations/1"))
                .andExpect(status().isNoContent());

        verify(reservationService).cancelReservation(1L);
    }
}