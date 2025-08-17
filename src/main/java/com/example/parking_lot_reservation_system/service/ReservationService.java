package com.example.parking_lot_reservation_system.service;

import com.example.parking_lot_reservation_system.dto.request.ReservationRequestDto;
import com.example.parking_lot_reservation_system.dto.response.ReservationResponseDto;
import com.example.parking_lot_reservation_system.entity.Reservation;
import com.example.parking_lot_reservation_system.entity.Slot;
import com.example.parking_lot_reservation_system.exception.BadRequestException;
import com.example.parking_lot_reservation_system.exception.NotFoundException;
import com.example.parking_lot_reservation_system.repository.ReservationRepository;
import com.example.parking_lot_reservation_system.repository.SlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final SlotRepository slotRepository;

    @Transactional
    public ReservationResponseDto reserveSlot(ReservationRequestDto dto) {
        // Find the specified slot or throw an exception if it doesn't exist.
        Slot slot = slotRepository.findById(dto.getSlotId())
                .orElseThrow(() -> new NotFoundException("Slot not found with id: " + dto.getSlotId()));

        // Validate that the start time is before the end time.
        if (dto.getStartTime().isAfter(dto.getEndTime())) {
            throw new BadRequestException("Start time must be before end time");
        }

        // Validate that the reservation duration does not exceed 24 hours.
        if (Duration.between(dto.getStartTime(), dto.getEndTime()).toHours() > 24) {
            throw new BadRequestException("Reservation cannot exceed 24 hours");
        }

        // Check for any conflicting reservations for the same slot in the given time range.
        List<Reservation> conflicts = reservationRepository
                .findConflicts(slot.getId(), dto.getStartTime(), dto.getEndTime());
        if (!conflicts.isEmpty()) {
            throw new BadRequestException("Slot is already booked for the given time range");
        }

        // --- CORRECTED COST CALCULATION ---
        // Calculate the duration in minutes.
        Duration duration = Duration.between(dto.getStartTime(), dto.getEndTime());
        long minutes = duration.toMinutes();

        // Convert minutes to a fractional number of hours (e.g., 90 minutes -> 1.5 hours).
        double fractionalHours = (double) minutes / 60.0;

        // Use Math.ceil() to round the fractional hours up to the next whole number.
        // This ensures any partial hour is billed as a full hour.
        long billedHours = (long) Math.ceil(fractionalHours);

        // Calculate the total cost based on the rounded-up hours.
        double cost = billedHours * slot.getVehicleType().getRatePerHour();

        // Build the reservation entity.
        Reservation reservation = Reservation.builder()
                .slot(slot)
                .vehicleNumber(dto.getVehicleNumber())
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .totalCost(cost)
                .build();

        // Save the reservation to the database and get the persisted entity with its generated ID.
        Reservation savedReservation = reservationRepository.saveAndFlush(reservation);

        // Build and return the response DTO using data from the saved entity.
        return ReservationResponseDto.builder()
                .id(savedReservation.getId())
                .vehicleNumber(savedReservation.getVehicleNumber())
                .slotNumber(slot.getSlotNumber())
                .floorName(slot.getFloor().getName())
                .startTime(savedReservation.getStartTime())
                .endTime(savedReservation.getEndTime())
                .totalCost(savedReservation.getTotalCost())
                .build();
    }

    public ReservationResponseDto getReservation(Long id) {
        // Find a reservation by its ID or throw an exception.
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Reservation not found with id: " + id));

        Slot slot = reservation.getSlot();
        // Map the entity to its corresponding response DTO.
        return ReservationResponseDto.builder()
                .id(reservation.getId())
                .vehicleNumber(reservation.getVehicleNumber())
                .slotNumber(slot.getSlotNumber())
                .floorName(slot.getFloor().getName())
                .startTime(reservation.getStartTime())
                .endTime(reservation.getEndTime())
                .totalCost(reservation.getTotalCost())
                .build();
    }

    public List<ReservationResponseDto> getAllReservations() {
        // Retrieve all reservations and map them to a list of response DTOs.
        return reservationRepository.findAll().stream()
                .map(reservation -> {
                    Slot slot = reservation.getSlot();
                    return ReservationResponseDto.builder()
                            .id(reservation.getId())
                            .vehicleNumber(reservation.getVehicleNumber())
                            .slotNumber(slot.getSlotNumber())
                            .floorName(slot.getFloor().getName())
                            .startTime(reservation.getStartTime())
                            .endTime(reservation.getEndTime())
                            .totalCost(reservation.getTotalCost())
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public void cancelReservation(Long id) {
        // Check if the reservation exists before attempting to delete it.
        if (!reservationRepository.existsById(id)) {
            throw new NotFoundException("Reservation not found with id: " + id);
        }
        reservationRepository.deleteById(id);
    }
}
