package com.example.parking_lot_reservation_system.mapper;

import com.example.parking_lot_reservation_system.dto.response.SlotResponseDto;
import com.example.parking_lot_reservation_system.entity.Slot;

public class SlotMapper {

    public static SlotResponseDto toDto(Slot slot) {
        if (slot == null) return null;

        return SlotResponseDto.builder()
                .id(slot.getId())
                .slotNumber(slot.getSlotNumber())
                .vehicleTypeName(slot.getVehicleType() != null ? slot.getVehicleType().getName() : null)
                .floorName(slot.getFloor() != null ? slot.getFloor().getName() : null)
                .reserved(slot.getReservations() != null && !slot.getReservations().isEmpty())
                .build();
    }
}
