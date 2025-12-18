package com.demo.flight.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.demo.flight.domain.request.ScheduleRequest;
import com.demo.flight.domain.request.ScheduleSegment;
import com.demo.flight.entity.Airport;
import com.demo.flight.entity.Flight;
import com.demo.flight.entity.Schedule;
import com.demo.flight.enums.Currency;
import com.demo.flight.enums.ScheduleFrequency;
import com.demo.flight.exception.ResourceNotFoundException;
import com.demo.flight.exception.ValidationException;
import com.demo.flight.repository.AirportRepository;
import com.demo.flight.repository.FlightRepository;
import com.demo.flight.repository.ScheduleRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ScheduleServiceImplTest {

  @Mock private ScheduleRepository scheduleRepository;
  @Mock private FlightRepository flightRepository;
  @Mock private AirportRepository airportRepository;

  @InjectMocks private ScheduleServiceImpl scheduleService;

  private Flight flight;
  private Airport sourceAirport;
  private Airport destAirport;
  private Schedule schedule;
  private ScheduleRequest scheduleRequest;

  @BeforeEach
  void setUp() {
    flight = Flight.builder().id(1L).identifier("6E123").airlineCompany("IndiGo").build();

    sourceAirport = Airport.builder().id(1L).identifier("DEL").name("Delhi Airport").build();

    destAirport = Airport.builder().id(2L).identifier("BOM").name("Mumbai Airport").build();

    schedule =
        Schedule.builder()
            .id(1L)
            .flight(flight)
            .sourceAirport(sourceAirport)
            .destinationAirport(destAirport)
            .departureTime(LocalDateTime.of(LocalDate.now(), LocalTime.of(18, 0)))
            .arrivalTime(LocalDateTime.of(LocalDate.now(), LocalTime.of(20, 0)))
            .frequency(ScheduleFrequency.DAILY)
            .basePrice(new BigDecimal("5000"))
            .currency(Currency.INR)
            .isActive(true)
            .build();

    ScheduleSegment segment =
        ScheduleSegment.builder()
            .source("DEL")
            .destination("BOM")
            .departureTime("18:00")
            .arrivalTime("20:00")
            .basePrice(new BigDecimal("5000"))
            .build();

    scheduleRequest =
        ScheduleRequest.builder()
            .flightId("6E123")
            .frequency(ScheduleFrequency.DAILY)
            .schedules(List.of(segment))
            .build();
  }

  @Test
  void testGetScheduleById_Success() {
    when(scheduleRepository.findById(1L)).thenReturn(Optional.of(schedule));

    Schedule result = scheduleService.getScheduleById(1L);

    assertNotNull(result);
    assertEquals(1L, result.getId());
  }

  @Test
  void testGetScheduleById_NotFound() {
    when(scheduleRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class, () -> scheduleService.getScheduleById(1L));
  }

  @Test
  void testGetScheduleById_InvalidId() {
    assertThrows(ValidationException.class, () -> scheduleService.getScheduleById(null));
    assertThrows(ValidationException.class, () -> scheduleService.getScheduleById(0L));
  }

  @Test
  void testGetAllSchedules() {
    List<Schedule> schedules = List.of(schedule);
    when(scheduleRepository.findAll()).thenReturn(schedules);

    List<Schedule> result = scheduleService.getAllSchedules();

    assertNotNull(result);
    assertEquals(1, result.size());
  }

  @Test
  void testUpdateSchedule_Success() {
    ScheduleSegment updateSegment =
        ScheduleSegment.builder()
            .source("DEL")
            .destination("BOM")
            .departureTime("19:00")
            .arrivalTime("21:00")
            .basePrice(new BigDecimal("6000"))
            .build();

    when(scheduleRepository.findById(1L)).thenReturn(Optional.of(schedule));
    when(airportRepository.findByIdentifier("DEL")).thenReturn(Optional.of(sourceAirport));
    when(airportRepository.findByIdentifier("BOM")).thenReturn(Optional.of(destAirport));
    when(scheduleRepository.save(any(Schedule.class))).thenReturn(schedule);

    Schedule result = scheduleService.updateSchedule(1L, updateSegment);

    assertNotNull(result);
    verify(scheduleRepository).save(any(Schedule.class));
  }

  @Test
  void testDeleteSchedule_Success() {
    when(scheduleRepository.findById(1L)).thenReturn(Optional.of(schedule));
    when(scheduleRepository.save(any(Schedule.class))).thenReturn(schedule);

    scheduleService.deleteSchedule(1L);

    verify(scheduleRepository).save(any(Schedule.class));
    assertFalse(schedule.getIsActive());
  }

  @Test
  void testDeleteSchedule_InvalidId() {
    assertThrows(ValidationException.class, () -> scheduleService.deleteSchedule(null));
    assertThrows(ValidationException.class, () -> scheduleService.deleteSchedule(0L));
  }
}
