package com.example.parking_lot_reservation_system.service;

import com.example.parking_lot_reservation_system.dto.request.ReservationRequestDto;
import com.example.parking_lot_reservation_system.dto.response.ReservationResponseDto;
import com.example.parking_lot_reservation_system.entity.*;
import com.example.parking_lot_reservation_system.exception.BadRequestException;
import com.example.parking_lot_reservation_system.exception.NotFoundException;
import com.example.parking_lot_reservation_system.repository.ReservationRepository;
import com.example.parking_lot_reservation_system.repository.SlotRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private SlotRepository slotRepository;

    @InjectMocks
    private ReservationService reservationService;

    // ✅ fixed baseTime for deterministic tests
    private final LocalDateTime baseTime = LocalDateTime.of(2025, 8, 17, 10, 0);

    @Test
    void reserveSlot_Success() {
        ReservationRequestDto requestDto = new ReservationRequestDto();
        requestDto.setSlotId(1L);
        requestDto.setVehicleNumber("KA05MH1234");
        requestDto.setStartTime(baseTime.plusHours(1));
        requestDto.setEndTime(baseTime.plusHours(3));

        VehicleType vehicleType = VehicleType.builder()
                .id(1L)
                .name("FOUR_WHEELER")
                .ratePerHour(30.0)
                .build();

        Floor floor = Floor.builder()
                .id(1L)
                .name("Ground Floor")
                .build();

        Slot slot = Slot.builder()
                .id(1L)
                .slotNumber("A1")
                .floor(floor)
                .vehicleType(vehicleType)
                .build();

        when(slotRepository.findById(1L)).thenReturn(Optional.of(slot));
        when(reservationRepository.findConflicts(any(), any(), any())).thenReturn(List.of());

        when(reservationRepository.saveAndFlush(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation reservation = invocation.getArgument(0);
            return Reservation.builder()
                    .id(1L)
                    .slot(reservation.getSlot())
                    .vehicleNumber(reservation.getVehicleNumber())
                    .startTime(reservation.getStartTime())
                    .endTime(reservation.getEndTime())
                    .totalCost(reservation.getTotalCost())
                    .build();
        });

        ReservationResponseDto result = reservationService.reserveSlot(requestDto);

        assertEquals(1L, result.getId());
        assertEquals("KA05MH1234", result.getVehicleNumber());
        assertEquals("A1", result.getSlotNumber());
        assertEquals(60.0, result.getTotalCost());
    }

    @Test
    void reserveSlot_SlotNotFound_ThrowsNotFoundException() {
        ReservationRequestDto requestDto = new ReservationRequestDto();
        requestDto.setSlotId(999L);

        when(slotRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> reservationService.reserveSlot(requestDto));
    }

    @Test
    void reserveSlot_StartTimeAfterEndTime_ThrowsBadRequestException() {
        ReservationRequestDto requestDto = new ReservationRequestDto();
        requestDto.setSlotId(1L);
        requestDto.setStartTime(baseTime.plusHours(3));
        requestDto.setEndTime(baseTime.plusHours(1));

        Slot slot = Slot.builder().id(1L).build();
        when(slotRepository.findById(1L)).thenReturn(Optional.of(slot));

        assertThrows(BadRequestException.class, () -> reservationService.reserveSlot(requestDto));
    }

    @Test
    void reserveSlot_DurationExceeds24Hours_ThrowsBadRequestException() {
        ReservationRequestDto requestDto = new ReservationRequestDto();
        requestDto.setSlotId(1L);
        requestDto.setStartTime(baseTime);
        requestDto.setEndTime(baseTime.plusHours(25));

        Slot slot = Slot.builder().id(1L).build();
        when(slotRepository.findById(1L)).thenReturn(Optional.of(slot));

        assertThrows(BadRequestException.class, () -> reservationService.reserveSlot(requestDto));
    }

    @Test
    void reserveSlot_ConflictingReservation_ThrowsBadRequestException() {
        ReservationRequestDto requestDto = new ReservationRequestDto();
        requestDto.setSlotId(1L);
        requestDto.setStartTime(baseTime.plusHours(1));
        requestDto.setEndTime(baseTime.plusHours(3));

        Slot slot = Slot.builder().id(1L).build();
        Reservation conflictingReservation = Reservation.builder().id(2L).build();

        when(slotRepository.findById(1L)).thenReturn(Optional.of(slot));
        when(reservationRepository.findConflicts(any(), any(), any()))
                .thenReturn(List.of(conflictingReservation));

        assertThrows(BadRequestException.class, () -> reservationService.reserveSlot(requestDto));
    }

    @Test
    void reserveSlot_PartialHourRounding_CalculatesCorrectCost() {
        ReservationRequestDto requestDto = new ReservationRequestDto();
        requestDto.setSlotId(1L);
        requestDto.setVehicleNumber("KA05MH1234");
        requestDto.setStartTime(baseTime.plusHours(1));
        requestDto.setEndTime(baseTime.plusHours(1).plusMinutes(30));

        VehicleType vehicleType = VehicleType.builder()
                .id(1L)
                .name("FOUR_WHEELER")
                .ratePerHour(30.0)
                .build();

        Floor floor = Floor.builder()
                .id(1L)
                .name("Ground Floor")
                .build();

        Slot slot = Slot.builder()
                .id(1L)
                .slotNumber("A1")
                .floor(floor)
                .vehicleType(vehicleType)
                .build();

        when(slotRepository.findById(1L)).thenReturn(Optional.of(slot));
        when(reservationRepository.findConflicts(any(), any(), any())).thenReturn(List.of());

        when(reservationRepository.saveAndFlush(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation reservation = invocation.getArgument(0);
            return Reservation.builder()
                    .id(1L)
                    .slot(reservation.getSlot())
                    .vehicleNumber(reservation.getVehicleNumber())
                    .startTime(reservation.getStartTime())
                    .endTime(reservation.getEndTime())
                    .totalCost(reservation.getTotalCost())
                    .build();
        });

        ReservationResponseDto result = reservationService.reserveSlot(requestDto);

        assertEquals(60.0, result.getTotalCost());
        assertEquals(1L, result.getId());
        assertEquals("KA05MH1234", result.getVehicleNumber());
        assertEquals("A1", result.getSlotNumber());
    }

    @Test
    void getReservation_Success() {
        VehicleType vehicleType = VehicleType.builder()
                .id(1L)
                .name("FOUR_WHEELER")
                .ratePerHour(30.0)
                .build();

        Floor floor = Floor.builder()
                .id(1L)
                .name("Ground Floor")
                .build();

        Slot slot = Slot.builder()
                .id(1L)
                .slotNumber("A1")
                .floor(floor)
                .vehicleType(vehicleType)
                .build();

        Reservation reservation = Reservation.builder()
                .id(1L)
                .vehicleNumber("KA05MH1234")
                .startTime(baseTime.plusHours(1))
                .endTime(baseTime.plusHours(3))
                .totalCost(60.0)
                .slot(slot)
                .build();

        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        ReservationResponseDto result = reservationService.getReservation(1L);

        assertEquals(1L, result.getId());
        assertEquals("KA05MH1234", result.getVehicleNumber());
        assertEquals("A1", result.getSlotNumber());
    }

    @Test
    void getReservation_NotFound_ThrowsNotFoundException() {
        when(reservationRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> reservationService.getReservation(999L));
    }

    @Test
    void getAllReservations_Success() {
        VehicleType vehicleType = VehicleType.builder()
                .id(1L)
                .name("FOUR_WHEELER")
                .ratePerHour(30.0)
                .build();

        Floor floor = Floor.builder()
                .id(1L)
                .name("Ground Floor")
                .build();

        Slot slot = Slot.builder()
                .id(1L)
                .slotNumber("A1")
                .floor(floor)
                .vehicleType(vehicleType)
                .build();

        List<Reservation> reservations = List.of(
                Reservation.builder()
                        .id(1L)
                        .vehicleNumber("KA05MH1234")
                        .totalCost(60.0)
                        .slot(slot)
                        .startTime(baseTime)
                        .endTime(baseTime.plusHours(2))
                        .build(),
                Reservation.builder()
                        .id(2L)
                        .vehicleNumber("KA05MH5678")
                        .totalCost(40.0)
                        .slot(slot)
                        .startTime(baseTime)
                        .endTime(baseTime.plusHours(1))
                        .build()
        );

        when(reservationRepository.findAll()).thenReturn(reservations);

        List<ReservationResponseDto> result = reservationService.getAllReservations();

        assertEquals(2, result.size());
        assertEquals("KA05MH1234", result.get(0).getVehicleNumber());
        assertEquals("KA05MH5678", result.get(1).getVehicleNumber());
    }

    @Test
    void cancelReservation_Success() {
        when(reservationRepository.existsById(1L)).thenReturn(true);
        doNothing().when(reservationRepository).deleteById(1L);

        reservationService.cancelReservation(1L);

        verify(reservationRepository).deleteById(1L);
    }

    @Test
    void cancelReservation_NotFound_ThrowsNotFoundException() {
        when(reservationRepository.existsById(999L)).thenReturn(false);
        assertThrows(NotFoundException.class, () -> reservationService.cancelReservation(999L));
    }
}
