package com.example.parking_lot_reservation_system.repository;

import com.example.parking_lot_reservation_system.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ReservationRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ReservationRepository reservationRepository;

    @BeforeEach
    void setUp() {
        entityManager.getEntityManager()
                .createQuery("DELETE FROM Reservation").executeUpdate();
        entityManager.getEntityManager()
                .createQuery("DELETE FROM Slot").executeUpdate();
        entityManager.getEntityManager()
                .createQuery("DELETE FROM Floor").executeUpdate();
        entityManager.getEntityManager()
                .createQuery("DELETE FROM VehicleType").executeUpdate();
        entityManager.flush();
    }

    @Test
    void findConflicts_WithOverlappingReservation_ReturnsConflicts() {
        // Given - Use fixed time to avoid timing issues
        LocalDateTime baseTime = LocalDateTime.of(2025, 8, 17, 10, 0);

        VehicleType vehicleType = VehicleType.builder()
                .name("FOUR_WHEELER")
                .ratePerHour(30.0)
                .build();
        entityManager.persistAndFlush(vehicleType);

        Floor floor = Floor.builder()
                .name("Ground Floor Test 1") // Different name for each test
                .build();
        entityManager.persistAndFlush(floor);

        Slot slot = Slot.builder()
                .slotNumber("A1")
                .floor(floor)
                .vehicleType(vehicleType)
                .build();
        entityManager.persistAndFlush(slot);

        // Existing reservation: 11:00 - 13:00
        Reservation existingReservation = Reservation.builder()
                .slot(slot)
                .vehicleNumber("KA05MH1234")
                .startTime(baseTime.plusHours(1)) // 11:00
                .endTime(baseTime.plusHours(3))   // 13:00
                .totalCost(60.0)
                .build();
        entityManager.persistAndFlush(existingReservation);

        // When - checking for overlapping time: 12:00 - 14:00 (overlaps 12:00-13:00)
        LocalDateTime newStart = baseTime.plusHours(2); // 12:00
        LocalDateTime newEnd = baseTime.plusHours(4);   // 14:00

        List<Reservation> conflicts = reservationRepository.findConflicts(
                slot.getId(), newStart, newEnd);

        // Then
        assertEquals(1, conflicts.size());
        assertEquals("KA05MH1234", conflicts.get(0).getVehicleNumber());
    }

    @Test
    void findConflicts_WithNoOverlap_ReturnsEmpty() {
        // Given - Use fixed time to avoid timing issues
        LocalDateTime baseTime = LocalDateTime.of(2025, 8, 17, 10, 0);

        VehicleType vehicleType = VehicleType.builder()
                .name("FOUR_WHEELER_2") // Different name for safety
                .ratePerHour(30.0)
                .build();
        entityManager.persistAndFlush(vehicleType);

        Floor floor = Floor.builder()
                .name("Ground Floor Test 2") // Different name for each test
                .build();
        entityManager.persistAndFlush(floor);

        Slot slot = Slot.builder()
                .slotNumber("A2") // Different slot number for safety
                .floor(floor)
                .vehicleType(vehicleType)
                .build();
        entityManager.persistAndFlush(slot);

        // Existing reservation: 11:00 - 13:00
        Reservation existingReservation = Reservation.builder()
                .slot(slot)
                .vehicleNumber("KA05MH1234")
                .startTime(baseTime.plusHours(1)) // 11:00
                .endTime(baseTime.plusHours(3))   // 13:00
                .totalCost(60.0)
                .build();
        entityManager.persistAndFlush(existingReservation);

        // When - checking for non-overlapping time: 14:00 - 16:00 (no overlap)
        LocalDateTime newStart = baseTime.plusHours(4); // 14:00
        LocalDateTime newEnd = baseTime.plusHours(6);   // 16:00

        List<Reservation> conflicts = reservationRepository.findConflicts(
                slot.getId(), newStart, newEnd);

        // Then
        assertEquals(0, conflicts.size());
    }

    @Test
    void findConflicts_WithExactTimeMatch_ReturnsConflicts() {
        // Given
        LocalDateTime baseTime = LocalDateTime.of(2025, 8, 17, 10, 0);

        VehicleType vehicleType = VehicleType.builder()
                .name("TWO_WHEELER")
                .ratePerHour(20.0)
                .build();
        entityManager.persistAndFlush(vehicleType);

        Floor floor = Floor.builder()
                .name("First Floor")
                .build();
        entityManager.persistAndFlush(floor);

        Slot slot = Slot.builder()
                .slotNumber("B1")
                .floor(floor)
                .vehicleType(vehicleType)
                .build();
        entityManager.persistAndFlush(slot);

        // Existing reservation: 11:00 - 13:00
        Reservation existingReservation = Reservation.builder()
                .slot(slot)
                .vehicleNumber("KA05MH5678")
                .startTime(baseTime.plusHours(1)) // 11:00
                .endTime(baseTime.plusHours(3))   // 13:00
                .totalCost(40.0)
                .build();
        entityManager.persistAndFlush(existingReservation);

        // When - checking for exact same time: 11:00 - 13:00
        LocalDateTime newStart = baseTime.plusHours(1); // 11:00
        LocalDateTime newEnd = baseTime.plusHours(3);   // 13:00

        List<Reservation> conflicts = reservationRepository.findConflicts(
                slot.getId(), newStart, newEnd);

        // Then
        assertEquals(1, conflicts.size());
        assertEquals("KA05MH5678", conflicts.get(0).getVehicleNumber());
    }
}