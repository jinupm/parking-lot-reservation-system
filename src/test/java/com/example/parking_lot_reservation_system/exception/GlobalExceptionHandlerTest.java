package com.example.parking_lot_reservation_system.exception;

import com.example.parking_lot_reservation_system.controller.ReservationController;
import com.example.parking_lot_reservation_system.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReservationController.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReservationService reservationService;

    @Test
    void handleNotFoundException_Returns404() throws Exception {
        // Given
        when(reservationService.getReservation(999L))
                .thenThrow(new NotFoundException("Reservation not found"));

        // When & Then
        mockMvc.perform(get("/reservations/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void handleBadRequestException_Returns400() throws Exception {
        // Given
        when(reservationService.getReservation(1L))
                .thenThrow(new BadRequestException("Invalid request"));

        // When & Then
        mockMvc.perform(get("/reservations/1"))
                .andExpect(status().isBadRequest());
    }
}
