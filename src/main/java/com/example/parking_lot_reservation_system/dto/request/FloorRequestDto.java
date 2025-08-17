package com.example.parking_lot_reservation_system.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FloorRequestDto {
    @NotBlank
    private String name;
}

