package com.example.parking_lot_reservation_system.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReservationResponseDto {
    private Long id;
    private String vehicleNumber;
    private String slotNumber;
    private String floorName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Double totalCost;
}

