package com.example.parking_lot_reservation_system.controller;

import com.example.parking_lot_reservation_system.dto.response.AvailabilityResponseDto;
import com.example.parking_lot_reservation_system.entity.Slot;
import com.example.parking_lot_reservation_system.entity.VehicleType;
import com.example.parking_lot_reservation_system.exception.BadRequestException;
import com.example.parking_lot_reservation_system.service.AvailabilityService;
import com.example.parking_lot_reservation_system.service.VehicleTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/availability")
@RequiredArgsConstructor
public class AvailabilityController {

    private final AvailabilityService availabilityService;
    private final VehicleTypeService vehicleTypeService;

    @GetMapping
    public ResponseEntity<Page<AvailabilityResponseDto>> getAvailableSlots(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(required = false) String vehicleTypeName,
            Pageable pageable) {

        VehicleType vehicleType = null;
        if (vehicleTypeName != null && !vehicleTypeName.isBlank()) {
            vehicleType = vehicleTypeService
                    .findByName(vehicleTypeName)
                    .orElseThrow(() -> new BadRequestException(
                            "Vehicle type not found: " + vehicleTypeName));
        }

        // Delegate entirely to the service
        Page<AvailabilityResponseDto> slots = availabilityService.getAvailableSlots(
                startTime, endTime, vehicleType, pageable);

        return ResponseEntity.ok(slots);
    }
}
