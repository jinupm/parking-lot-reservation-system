package com.example.parking_lot_reservation_system.mapper;

import com.example.parking_lot_reservation_system.dto.response.FloorResponseDto;
import com.example.parking_lot_reservation_system.dto.response.SlotResponseDto;
import com.example.parking_lot_reservation_system.entity.Floor;
import com.example.parking_lot_reservation_system.entity.Slot;
import com.example.parking_lot_reservation_system.entity.VehicleType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MapperTest {

    @Test
    void floorMapper_toDto_MapsCorrectly() {
        // Given
        Floor floor = Floor.builder()
                .id(1L)
                .name("Ground Floor")
                .slots(new ArrayList<>()) // Initialize empty slots list
                .build();

        // When
        FloorResponseDto dto = FloorMapper.toDto(floor);

        // Then
        assertEquals(1L, dto.getId());
        assertEquals("Ground Floor", dto.getName());
        assertEquals(0, dto.getSlots().size()); // Assert empty slots
    }

    @Test
    void floorMapper_toDto_WithSlots_MapsCorrectly() {
        // Given
        VehicleType vehicleType = VehicleType.builder()
                .id(1L)
                .name("FOUR_WHEELER")
                .ratePerHour(30.0)
                .build();

        Slot slot = Slot.builder()
                .id(1L)
                .slotNumber("A1")
                .vehicleType(vehicleType)
                .build();

        Floor floor = Floor.builder()
                .id(1L)
                .name("Ground Floor")
                .slots(Arrays.asList(slot)) // Floor with slots
                .build();

        // Set the floor reference in slot (bidirectional relationship)
        slot.setFloor(floor);

        // When
        FloorResponseDto dto = FloorMapper.toDto(floor);

        // Then
        assertEquals(1L, dto.getId());
        assertEquals("Ground Floor", dto.getName());
        assertEquals(1, dto.getSlots().size());
        assertEquals("A1", dto.getSlots().get(0).getSlotNumber());
    }

    @Test
    void slotMapper_toDto_MapsCorrectly() {
        // Given
        VehicleType vehicleType = VehicleType.builder()
                .id(1L)
                .name("FOUR_WHEELER")
                .ratePerHour(30.0)
                .build();

        Floor floor = Floor.builder()
                .id(1L)
                .name("Ground Floor")
                .slots(new ArrayList<>()) // Initialize empty slots
                .build();

        Slot slot = Slot.builder()
                .id(1L)
                .slotNumber("A1")
                .floor(floor)
                .vehicleType(vehicleType)
                .build();

        // When
        SlotResponseDto dto = SlotMapper.toDto(slot);

        // Then
        assertEquals(1L, dto.getId());
        assertEquals("A1", dto.getSlotNumber());
        assertEquals("Ground Floor", dto.getFloorName());
        assertEquals("FOUR_WHEELER", dto.getVehicleTypeName());
    }
}