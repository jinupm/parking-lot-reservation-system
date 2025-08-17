package com.example.parking_lot_reservation_system.service;

import com.example.parking_lot_reservation_system.dto.response.AvailabilityResponseDto;
import com.example.parking_lot_reservation_system.entity.Slot;
import com.example.parking_lot_reservation_system.entity.VehicleType;
import com.example.parking_lot_reservation_system.exception.BadRequestException;
import com.example.parking_lot_reservation_system.repository.SlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AvailabilityService {
    private final SlotRepository slotRepository;

    public Page<AvailabilityResponseDto> getAvailableSlots(
            LocalDateTime startTime,
            LocalDateTime endTime,
            VehicleType vehicleType,
            Pageable pageable) {

        if (startTime.isAfter(endTime)) {
            throw new BadRequestException("Start time must be before end time");
        }
        if (Duration.between(startTime, endTime).toHours() > 24) {
            throw new BadRequestException("Availability check cannot exceed 24 hours");
        }

        // Apply default sort if none is provided
        if (pageable.getSort().isUnsorted()) {
            pageable = PageRequest.of(
                    pageable.getPageNumber(),
                    pageable.getPageSize(),
                    Sort.by("floor.name").ascending()
                            .and(Sort.by("slotNumber").ascending())
                            .and(Sort.by("id").ascending()) // ensures slot IDs are in order
            );
        }

        Long vehicleTypeId = vehicleType != null ? vehicleType.getId() : null;
        Page<Slot> availableSlots = slotRepository.findAvailableSlots(startTime, endTime, vehicleTypeId, pageable);

        return availableSlots.map(slot -> AvailabilityResponseDto.builder()
                .slotId(slot.getId())
                .slotNumber(slot.getSlotNumber())
                .floorName(slot.getFloor().getName())
                .vehicleType(slot.getVehicleType())
                .build());
    }

}

