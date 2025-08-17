package com.example.parking_lot_reservation_system.dto.response;

// FloorResponseDto.java

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FloorResponseDto {
    private Long id;
    private String name;
    private List<SlotResponseDto> slots;
}

