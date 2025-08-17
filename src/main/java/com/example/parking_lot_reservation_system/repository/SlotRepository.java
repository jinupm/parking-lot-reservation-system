package com.example.parking_lot_reservation_system.repository;

import com.example.parking_lot_reservation_system.entity.Slot;
import com.example.parking_lot_reservation_system.entity.VehicleType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface SlotRepository extends JpaRepository<Slot, Long> {

    @Query("""
                SELECT s FROM Slot s
                WHERE ((:vehicleTypeId IS NULL) OR s.vehicleType.id = :vehicleTypeId)
                  AND NOT EXISTS (
                      SELECT r FROM Reservation r
                      WHERE r.slot = s
                        AND r.startTime < :endTime
                        AND r.endTime > :startTime
                  )
            """)
    Page<Slot> findAvailableSlots(@Param("startTime") LocalDateTime startTime,
                                  @Param("endTime") LocalDateTime endTime,
                                  @Param("vehicleTypeId") Long vehicleTypeId,
                                  Pageable pageable);

}
