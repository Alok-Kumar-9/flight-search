package com.demo.flight.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.demo.flight.domain.request.SeatRequest;
import com.demo.flight.domain.response.SeatResponse;
import com.demo.flight.entity.Schedule;
import com.demo.flight.entity.Seat;
import com.demo.flight.enums.SeatClass;
import com.demo.flight.exception.ResourceNotFoundException;
import com.demo.flight.exception.ValidationException;
import com.demo.flight.repository.ScheduleRepository;
import com.demo.flight.repository.SeatRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SeatServiceImplTest {

  @Mock private SeatRepository seatRepository;
  @Mock private ScheduleRepository scheduleRepository;

  @InjectMocks private SeatServiceImpl seatService;

  private Schedule schedule;
  private Seat seat;
  private SeatRequest seatRequest;

  @BeforeEach
  void setUp() {
    schedule = Schedule.builder().id(1L).build();

    seat =
        Seat.builder()
            .id(1L)
            .schedule(schedule)
            .seatClass(SeatClass.ECONOMY)
            .seatIdentifier("1A")
            .isReserved(false)
            .build();

    seatRequest =
        SeatRequest.builder()
            .scheduleId(1L)
            .seatClass(SeatClass.ECONOMY)
            .seatIdentifier("1A")
            .isReserved(false)
            .build();
  }

  @Test
  void testCreateSeat_Success() {
    when(scheduleRepository.findById(1L)).thenReturn(Optional.of(schedule));
    when(seatRepository.findByScheduleId(1L)).thenReturn(new ArrayList<>());
    when(seatRepository.save(any(Seat.class))).thenReturn(seat);

    SeatResponse result = seatService.createSeat(seatRequest);

    assertNotNull(result);
    assertEquals("1A", result.getSeatIdentifier());
    verify(seatRepository).save(any(Seat.class));
  }

  @Test
  void testCreateSeat_ScheduleNotFound() {
    when(scheduleRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> seatService.createSeat(seatRequest));
  }

  @Test
  void testCreateSeat_DuplicateIdentifier() {
    when(scheduleRepository.findById(1L)).thenReturn(Optional.of(schedule));
    when(seatRepository.findByScheduleId(1L)).thenReturn(List.of(seat));

    ValidationException exception =
        assertThrows(ValidationException.class, () -> seatService.createSeat(seatRequest));

    assertTrue(exception.getMessage().contains("already exists"));
  }

  @Test
  void testGetSeatById_Success() {
    when(seatRepository.findById(1L)).thenReturn(Optional.of(seat));

    SeatResponse result = seatService.getSeatById(1L);

    assertNotNull(result);
    assertEquals(1L, result.getId());
  }

  @Test
  void testGetSeatById_NotFound() {
    when(seatRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> seatService.getSeatById(1L));
  }

  @Test
  void testGetSeatById_InvalidId() {
    assertThrows(ValidationException.class, () -> seatService.getSeatById(null));
    assertThrows(ValidationException.class, () -> seatService.getSeatById(0L));
  }

  @Test
  void testGetSeatsByScheduleId() {
    List<Seat> seats = List.of(seat);
    when(seatRepository.findByScheduleId(1L)).thenReturn(seats);

    List<SeatResponse> result = seatService.getSeatsByScheduleId(1L);

    assertNotNull(result);
    assertEquals(1, result.size());
  }

  @Test
  void testUpdateSeat_Success() {
    SeatRequest updateRequest =
        SeatRequest.builder()
            .scheduleId(1L)
            .seatClass(SeatClass.BUSINESS)
            .seatIdentifier("1B")
            .isReserved(true)
            .build();

    when(seatRepository.findById(1L)).thenReturn(Optional.of(seat));
    when(seatRepository.findByScheduleId(1L)).thenReturn(new ArrayList<>());
    when(seatRepository.save(any(Seat.class))).thenReturn(seat);

    SeatResponse result = seatService.updateSeat(1L, updateRequest);

    assertNotNull(result);
    verify(seatRepository).save(any(Seat.class));
  }

  @Test
  void testDeleteSeat_Success() {
    when(seatRepository.findById(1L)).thenReturn(Optional.of(seat));

    seatService.deleteSeat(1L);

    verify(seatRepository).delete(seat);
  }
}
