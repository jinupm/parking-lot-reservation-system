package com.example.parking_lot_reservation_system.service;


import com.example.parking_lot_reservation_system.entity.VehicleType;
import com.example.parking_lot_reservation_system.repository.VehicleTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VehicleTypeService {

    private final VehicleTypeRepository vehicleTypeRepository;


    public Optional<VehicleType> findByName(String name) {
        return vehicleTypeRepository.findByName(name);
    }
}

