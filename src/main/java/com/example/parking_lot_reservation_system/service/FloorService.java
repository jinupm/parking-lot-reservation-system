package com.example.parking_lot_reservation_system.service;

import com.example.parking_lot_reservation_system.dto.request.FloorRequestDto;
import com.example.parking_lot_reservation_system.dto.response.FloorResponseDto;
import com.example.parking_lot_reservation_system.entity.Floor;
import com.example.parking_lot_reservation_system.mapper.FloorMapper;
import com.example.parking_lot_reservation_system.repository.FloorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FloorService {

    private final FloorRepository floorRepository;

    public FloorResponseDto createFloor(FloorRequestDto dto) {
        Floor floor = Floor.builder()
                .name(dto.getName())
                .build();
        Floor saved = floorRepository.save(floor);
        return FloorResponseDto.builder()
                .id(saved.getId())
                .name(saved.getName())
                .build();
    }

    public List<FloorResponseDto> getAllFloors() {
        return floorRepository.findAllByOrderByIdAsc()
                .stream()
                .map(FloorMapper::toDto) // uses your existing DTO mapping
                .collect(Collectors.toList());
    }
}
