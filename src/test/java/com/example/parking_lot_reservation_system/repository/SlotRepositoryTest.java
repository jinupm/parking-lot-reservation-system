package com.example.parking_lot_reservation_system.repository;

import com.example.parking_lot_reservation_system.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class SlotRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private SlotRepository slotRepository;

    @BeforeEach
    void setUp() {
        // Clean database before each test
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
    void findAvailableSlots_WithNoConflicts_ReturnsSlot() {
        // Given
        VehicleType vehicleType = VehicleType.builder()
                .name("FOUR_WHEELER")
                .ratePerHour(30.0)
                .build();
        entityManager.persistAndFlush(vehicleType);

        Floor floor = Floor.builder()
                .name("Ground Floor")
                .build();
        entityManager.persistAndFlush(floor);

        Slot slot = Slot.builder()
                .slotNumber("A1")
                .floor(floor)
                .vehicleType(vehicleType)
                .build();
        entityManager.persistAndFlush(slot);

        LocalDateTime startTime = LocalDateTime.now().plusHours(1);
        LocalDateTime endTime = LocalDateTime.now().plusHours(3);

        // When
        Page<Slot> result = slotRepository.findAvailableSlots(
                startTime, endTime, vehicleType.getId(), PageRequest.of(0, 10));

        // Then
        assertEquals(1, result.getContent().size());
        assertEquals("A1", result.getContent().get(0).getSlotNumber());
    }

    @Test
    void findAvailableSlots_WithConflictingReservation_DoesNotReturnSlot() {
        // Given
        VehicleType vehicleType = VehicleType.builder()
                .name("FOUR_WHEELER")
                .ratePerHour(30.0)
                .build();
        entityManager.persistAndFlush(vehicleType);

        Floor floor = Floor.builder()
                .name("Ground Floor")
                .build();
        entityManager.persistAndFlush(floor);

        Slot slot = Slot.builder()
                .slotNumber("A1")
                .floor(floor)
                .vehicleType(vehicleType)
                .build();
        entityManager.persistAndFlush(slot);

        // Create conflicting reservation
        Reservation reservation = Reservation.builder()
                .slot(slot)
                .vehicleNumber("KA05MH1234")
                .startTime(LocalDateTime.now().plusHours(1))
                .endTime(LocalDateTime.now().plusHours(3))
                .totalCost(60.0)
                .build();
        entityManager.persistAndFlush(reservation);

        LocalDateTime startTime = LocalDateTime.now().plusHours(2); // Overlaps
        LocalDateTime endTime = LocalDateTime.now().plusHours(4);

        // When
        Page<Slot> result = slotRepository.findAvailableSlots(
                startTime, endTime, vehicleType.getId(), PageRequest.of(0, 10));

        // Then
        assertEquals(0, result.getContent().size());
    }
}