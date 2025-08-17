package com.example.parking_lot_reservation_system.controller;

import com.example.parking_lot_reservation_system.dto.request.FloorRequestDto;
import com.example.parking_lot_reservation_system.dto.response.FloorResponseDto;
import com.example.parking_lot_reservation_system.service.FloorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/floors")
@RequiredArgsConstructor
public class FloorController {

    private final FloorService floorService;

    @PostMapping
    public ResponseEntity<FloorResponseDto> createFloor(@Valid @RequestBody FloorRequestDto dto) {
        FloorResponseDto floor = floorService.createFloor(dto);
        return ResponseEntity.status(201).body(floor);
    }

    @GetMapping
    public ResponseEntity<List<FloorResponseDto>> getAllFloors() {
        return ResponseEntity.ok(floorService.getAllFloors());
    }
}
