package com.example.parking_lot_reservation_system.controller;

import com.example.parking_lot_reservation_system.dto.request.SlotRequestDto;
import com.example.parking_lot_reservation_system.dto.response.SlotResponseDto;
import com.example.parking_lot_reservation_system.service.SlotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/slots")
@RequiredArgsConstructor
public class SlotController {

    private final SlotService slotService;

    @PostMapping
    public ResponseEntity<SlotResponseDto> createSlot(@Valid @RequestBody SlotRequestDto dto) {
        SlotResponseDto slot = slotService.createSlot(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(slot);
    }

    @GetMapping
    public ResponseEntity<List<SlotResponseDto>> getAllSlots() {
        return ResponseEntity.ok(slotService.getAllSlots());
    }
}
