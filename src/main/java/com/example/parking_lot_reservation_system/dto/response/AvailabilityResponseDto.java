package com.example.parking_lot_reservation_system.dto.response;

import com.example.parking_lot_reservation_system.entity.VehicleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AvailabilityResponseDto {
    private Long slotId;
    private String slotNumber;
    private String floorName;
    private VehicleType vehicleType;
}
