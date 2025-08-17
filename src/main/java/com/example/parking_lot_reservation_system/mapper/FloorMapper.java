package com.example.parking_lot_reservation_system.mapper;

import com.example.parking_lot_reservation_system.dto.response.FloorResponseDto;
import com.example.parking_lot_reservation_system.entity.Floor;
import com.example.parking_lot_reservation_system.entity.Slot;

import java.util.Comparator;
import java.util.stream.Collectors;

public class FloorMapper {

    public static FloorResponseDto toDto(Floor floor) {
        return FloorResponseDto.builder()
                .id(floor.getId())
                .name(floor.getName())
                .slots(floor.getSlots().stream()
                        .sorted(Comparator.comparing(Slot::getSlotNumber))
                        .map(SlotMapper::toDto)
                        .collect(Collectors.toList()))
                .build();
    }
}

