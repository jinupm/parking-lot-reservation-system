package com.example.parking_lot_reservation_system.service;

import com.example.parking_lot_reservation_system.dto.request.SlotRequestDto;
import com.example.parking_lot_reservation_system.dto.response.SlotResponseDto;
import com.example.parking_lot_reservation_system.entity.Floor;
import com.example.parking_lot_reservation_system.entity.Slot;
import com.example.parking_lot_reservation_system.entity.VehicleType;
import com.example.parking_lot_reservation_system.exception.NotFoundException;
import com.example.parking_lot_reservation_system.mapper.SlotMapper;
import com.example.parking_lot_reservation_system.repository.FloorRepository;
import com.example.parking_lot_reservation_system.repository.SlotRepository;
import com.example.parking_lot_reservation_system.repository.VehicleTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SlotService {

    private final SlotRepository slotRepository;
    private final FloorRepository floorRepository;
    private final VehicleTypeRepository vehicleTypeRepository;

    /**
     * Creates a new parking slot.
     * @param dto DTO containing slotNumber, floorId, vehicleTypeId
     * @return SlotResponseDto for the created slot
     */
    public SlotResponseDto createSlot(SlotRequestDto dto) {

        // Fetch floor
        Floor floor = floorRepository.findById(dto.getFloorId())
                .orElseThrow(() -> new NotFoundException("Floor not found with ID: " + dto.getFloorId()));

        // Fetch vehicle type
        VehicleType vehicleType = vehicleTypeRepository.findById(dto.getVehicleTypeId())
                .orElseThrow(() -> new NotFoundException("Vehicle type not found with ID: " + dto.getVehicleTypeId()));

        // Build Slot entity
        Slot slot = Slot.builder()
                .slotNumber(dto.getSlotNumber())
                .floor(floor)
                .vehicleType(vehicleType)
                .reservations(new ArrayList<>()) // initialize empty reservations
                .build();

        slot = slotRepository.save(slot);

        return SlotMapper.toDto(slot);
    }

    /**
     * Retrieves all slots, sorted by slot number.
     * @return List of SlotResponseDto
     */
    public List<SlotResponseDto> getAllSlots() {
        return slotRepository.findAll().stream()
                .sorted(Comparator.comparing((Slot s) -> s.getFloor().getId())
                        .thenComparing(Slot::getSlotNumber))
                .map(SlotMapper::toDto)
                .collect(Collectors.toList());
    }

}
