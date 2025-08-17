package com.example.parking_lot_reservation_system.service;


import com.example.parking_lot_reservation_system.dto.request.SlotRequestDto;
import com.example.parking_lot_reservation_system.dto.response.SlotResponseDto;
import com.example.parking_lot_reservation_system.entity.Floor;
import com.example.parking_lot_reservation_system.entity.Slot;
import com.example.parking_lot_reservation_system.entity.VehicleType;
import com.example.parking_lot_reservation_system.exception.NotFoundException;
import com.example.parking_lot_reservation_system.repository.FloorRepository;
import com.example.parking_lot_reservation_system.repository.SlotRepository;
import com.example.parking_lot_reservation_system.repository.VehicleTypeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SlotServiceTest {

    @Mock
    private SlotRepository slotRepository;

    @Mock
    private FloorRepository floorRepository;

    @Mock
    private VehicleTypeRepository vehicleTypeRepository;

    @InjectMocks
    private SlotService slotService;

    @Test
    void createSlot_Success() {
        // Given
        SlotRequestDto requestDto = new SlotRequestDto();
        requestDto.setSlotNumber("A1");
        requestDto.setFloorId(1L);
        requestDto.setVehicleTypeId(1L);

        Floor floor = Floor.builder()
                .id(1L)
                .name("Ground Floor")
                .build();

        VehicleType vehicleType = VehicleType.builder()
                .id(1L)
                .name("FOUR_WHEELER")
                .ratePerHour(30.0)
                .build();

        Slot savedSlot = Slot.builder()
                .id(1L)
                .slotNumber("A1")
                .floor(floor)
                .vehicleType(vehicleType)
                .build();

        when(floorRepository.findById(1L)).thenReturn(Optional.of(floor));
        when(vehicleTypeRepository.findById(1L)).thenReturn(Optional.of(vehicleType));
        when(slotRepository.save(any(Slot.class))).thenReturn(savedSlot);

        // When
        SlotResponseDto result = slotService.createSlot(requestDto);

        // Then
        assertEquals(1L, result.getId());
        assertEquals("A1", result.getSlotNumber());
        assertEquals("Ground Floor", result.getFloorName());
        assertEquals("FOUR_WHEELER", result.getVehicleTypeName());
    }

    @Test
    void createSlot_FloorNotFound_ThrowsNotFoundException() {
        // Given
        SlotRequestDto requestDto = new SlotRequestDto();
        requestDto.setFloorId(999L);

        when(floorRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NotFoundException.class, () -> slotService.createSlot(requestDto));
    }

    @Test
    void createSlot_VehicleTypeNotFound_ThrowsNotFoundException() {
        // Given
        SlotRequestDto requestDto = new SlotRequestDto();
        requestDto.setFloorId(1L);
        requestDto.setVehicleTypeId(999L);

        Floor floor = Floor.builder().build();
        when(floorRepository.findById(1L)).thenReturn(Optional.of(floor));
        when(vehicleTypeRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NotFoundException.class, () -> slotService.createSlot(requestDto));
    }

    @Test
    void getAllSlots_Success() {
        // Given
        Floor floor1 = Floor.builder().id(1L).name("Ground Floor").build();
        Floor floor2 = Floor.builder().id(2L).name("First Floor").build();

        VehicleType vehicleType = VehicleType.builder()
                .name("FOUR_WHEELER")
                .ratePerHour(30.0)
                .build();

        List<Slot> slots = List.of(
                Slot.builder()
                        .id(1L)
                        .slotNumber("A1")
                        .floor(floor1)
                        .vehicleType(vehicleType)
                        .build(),
                Slot.builder()
                        .id(2L)
                        .slotNumber("A2")
                        .floor(floor2)
                        .vehicleType(vehicleType)
                        .build()
        );

        when(slotRepository.findAll()).thenReturn(slots);

        // When
        List<SlotResponseDto> result = slotService.getAllSlots();

        // Then
        assertEquals(2, result.size());
        assertEquals("A1", result.get(0).getSlotNumber());
        assertEquals("A2", result.get(1).getSlotNumber());
    }
}

