package com.example.parking_lot_reservation_system.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReservationRequestDto {
    @NotNull
    private Long slotId;

    @Pattern(regexp = "^[A-Z]{2}\\d{2}[A-Z]{2}\\d{4}$",
            message = "Vehicle number must match format XX00XX0000")
    private String vehicleNumber;

    @NotNull
    private LocalDateTime startTime;

    @NotNull
    private LocalDateTime endTime;
}

