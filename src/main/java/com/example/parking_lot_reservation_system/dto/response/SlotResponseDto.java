package com.example.parking_lot_reservation_system.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SlotResponseDto {
    private Long id;
    private String slotNumber;
    private String vehicleTypeName;
    private String floorName;
    private boolean reserved; // derived, not stored
}
