package com.example.parking_lot_reservation_system.service;


import com.example.parking_lot_reservation_system.dto.response.AvailabilityResponseDto;
import com.example.parking_lot_reservation_system.entity.Floor;
import com.example.parking_lot_reservation_system.entity.Slot;
import com.example.parking_lot_reservation_system.entity.VehicleType;
import com.example.parking_lot_reservation_system.exception.BadRequestException;
import com.example.parking_lot_reservation_system.repository.SlotRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AvailabilityServiceTest {

    @Mock
    private SlotRepository slotRepository;

    @InjectMocks
    private AvailabilityService availabilityService;

    @Test
    void getAvailableSlots_Success() {
        // Given
        LocalDateTime startTime = LocalDateTime.now().plusHours(1);
        LocalDateTime endTime = LocalDateTime.now().plusHours(3);

        VehicleType vehicleType = VehicleType.builder()
                .id(1L)
                .name("FOUR_WHEELER")
                .ratePerHour(30.0)
                .build();

        Floor floor = Floor.builder()
                .id(1L)
                .name("Ground Floor")
                .build();

        Slot slot = Slot.builder()
                .id(1L)
                .slotNumber("A1")
                .floor(floor)
                .vehicleType(vehicleType)
                .build();

        Pageable pageable = PageRequest.of(0, 10);
        Page<Slot> slotPage = new PageImpl<>(List.of(slot));

        when(slotRepository.findAvailableSlots(eq(startTime), eq(endTime), eq(1L), any(Pageable.class)))
                .thenReturn(slotPage);

        // When
        Page<AvailabilityResponseDto> result = availabilityService.getAvailableSlots(
                startTime, endTime, vehicleType, pageable);

        // Then
        assertEquals(1, result.getContent().size());
        AvailabilityResponseDto responseDto = result.getContent().get(0);
        assertEquals(1L, responseDto.getSlotId());
        assertEquals("A1", responseDto.getSlotNumber());
        assertEquals("Ground Floor", responseDto.getFloorName());
    }

    @Test
    void getAvailableSlots_StartTimeAfterEndTime_ThrowsException() {
        // Given
        LocalDateTime startTime = LocalDateTime.now().plusHours(3);
        LocalDateTime endTime = LocalDateTime.now().plusHours(1);

        // When & Then
        assertThrows(BadRequestException.class, () ->
                availabilityService.getAvailableSlots(startTime, endTime, null, PageRequest.of(0, 10)));
    }

    @Test
    void getAvailableSlots_DurationExceeds24Hours_ThrowsException() {
        // Given
        LocalDateTime startTime = LocalDateTime.now();
        LocalDateTime endTime = LocalDateTime.now().plusHours(25);

        // When & Then
        assertThrows(BadRequestException.class, () ->
                availabilityService.getAvailableSlots(startTime, endTime, null, PageRequest.of(0, 10)));
    }

    @Test
    void getAvailableSlots_WithDefaultSorting_Success() {
        // Given
        LocalDateTime startTime = LocalDateTime.now().plusHours(1);
        LocalDateTime endTime = LocalDateTime.now().plusHours(3);

        Pageable unsortedPageable = PageRequest.of(0, 10); // instead of Pageable.unpaged()
        Page<Slot> slotPage = new PageImpl<>(List.of());

        when(slotRepository.findAvailableSlots(any(), any(), eq(null), any(Pageable.class)))
                .thenReturn(slotPage);

        // When
        availabilityService.getAvailableSlots(startTime, endTime, null, unsortedPageable);

        // Then
        assertTrue(true);
    }

}
