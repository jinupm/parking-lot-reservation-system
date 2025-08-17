package com.example.parking_lot_reservation_system.controller;

import com.example.parking_lot_reservation_system.entity.VehicleType;
import com.example.parking_lot_reservation_system.repository.VehicleTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vehicle-types")
@RequiredArgsConstructor
public class VehicleTypeController {

    private final VehicleTypeRepository vehicleTypeRepository;

    @PostMapping
    public ResponseEntity<VehicleType> createVehicleType(@RequestBody VehicleType type) {
        return ResponseEntity.ok(vehicleTypeRepository.save(type));
    }

    @GetMapping
    public List<VehicleType> getAllVehicleTypes() {
        return vehicleTypeRepository.findAll();
    }
}
