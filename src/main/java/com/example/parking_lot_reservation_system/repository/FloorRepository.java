package com.example.parking_lot_reservation_system.repository;

import com.example.parking_lot_reservation_system.entity.Floor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FloorRepository extends JpaRepository<Floor, Long> {
    boolean existsByName(String name);

    List<Floor> findAllByOrderByIdAsc();   // ascending


}
