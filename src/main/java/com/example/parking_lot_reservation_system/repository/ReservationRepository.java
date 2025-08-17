package com.example.parking_lot_reservation_system.repository;

import com.example.parking_lot_reservation_system.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("SELECT r FROM Reservation r WHERE r.slot.id = :slotId " +
            "AND ((:start BETWEEN r.startTime AND r.endTime) " +
            "OR (:end BETWEEN r.startTime AND r.endTime) " +
            "OR (r.startTime BETWEEN :start AND :end))")
    List<Reservation> findConflicts(@Param("slotId") Long slotId,
                                    @Param("start") LocalDateTime start,
                                    @Param("end") LocalDateTime end);
}
