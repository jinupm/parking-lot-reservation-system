package com.example.parking_lot_reservation_system.service;


import com.example.parking_lot_reservation_system.entity.VehicleType;
import com.example.parking_lot_reservation_system.repository.VehicleTypeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleTypeServiceTest {

    @Mock
    private VehicleTypeRepository vehicleTypeRepository;

    @InjectMocks
    private VehicleTypeService vehicleTypeService;

    @Test
    void findByName_Found_ReturnsVehicleType() {
        // Given
        VehicleType vehicleType = VehicleType.builder()
                .id(1L)
                .name("FOUR_WHEELER")
                .ratePerHour(30.0)
                .build();

        when(vehicleTypeRepository.findByName("FOUR_WHEELER")).thenReturn(Optional.of(vehicleType));

        // When
        Optional<VehicleType> result = vehicleTypeService.findByName("FOUR_WHEELER");

        // Then
        assertTrue(result.isPresent());
        assertEquals("FOUR_WHEELER", result.get().getName());
        assertEquals(30.0, result.get().getRatePerHour());
    }

    @Test
    void findByName_NotFound_ReturnsEmpty() {
        // Given
        when(vehicleTypeRepository.findByName("INVALID_TYPE")).thenReturn(Optional.empty());

        // When
        Optional<VehicleType> result = vehicleTypeService.findByName("INVALID_TYPE");

        // Then
        assertFalse(result.isPresent());
    }
}
