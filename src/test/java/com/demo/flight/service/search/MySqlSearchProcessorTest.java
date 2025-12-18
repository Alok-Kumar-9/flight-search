package com.demo.flight.service.search;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.demo.flight.constants.Constants;
import com.demo.flight.domain.request.SearchRequest;
import com.demo.flight.domain.response.FlightSearchResponse;
import com.demo.flight.entity.Airport;
import com.demo.flight.entity.Flight;
import com.demo.flight.entity.Schedule;
import com.demo.flight.enums.Currency;
import com.demo.flight.repository.AirportRepository;
import com.demo.flight.repository.ScheduleRepository;
import com.demo.flight.repository.SeatRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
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
class MySqlSearchProcessorTest {

  @Mock private ScheduleRepository scheduleRepository;
  @Mock private AirportRepository airportRepository;
  @Mock private SeatRepository seatRepository;

  @InjectMocks private MySqlSearchProcessor mySqlSearchProcessor;

  private Airport sourceAirport;
  private Airport destAirport;
  private Flight flight;
  private Schedule schedule;
  private SearchRequest searchRequest;

  @BeforeEach
  void setUp() {
    sourceAirport = Airport.builder().id(1L).identifier("DEL").build();
    destAirport = Airport.builder().id(2L).identifier("BOM").build();

    flight = Flight.builder().id(1L).identifier("6E123").airlineCompany("IndiGo").build();

    schedule =
        Schedule.builder()
            .id(1L)
            .flight(flight)
            .sourceAirport(sourceAirport)
            .destinationAirport(destAirport)
            .departureTime(LocalDateTime.of(LocalDate.now().plusDays(1), LocalTime.of(18, 0)))
            .arrivalTime(LocalDateTime.of(LocalDate.now().plusDays(1), LocalTime.of(20, 0)))
            .basePrice(new BigDecimal("5000"))
            .currency(Currency.INR)
            .isActive(true)
            .build();

    searchRequest =
        SearchRequest.builder()
            .source("DEL")
            .destination("BOM")
            .departureDate(LocalDate.now().plusDays(1))
            .numberOfSeats(2)
            .directOnly(false)
            .build();
  }

  @Test
  void testSearch_DirectFlight_Success() {
    LocalDate departureDate = searchRequest.getDepartureDate();
    LocalDateTime startOfDay = departureDate.atStartOfDay();
    LocalDateTime endOfDay = departureDate.atTime(LocalTime.MAX);

    when(airportRepository.findByIdentifier("DEL")).thenReturn(Optional.of(sourceAirport));
    when(airportRepository.findByIdentifier("BOM")).thenReturn(Optional.of(destAirport));
    when(scheduleRepository.findByRouteAndDateRange(1L, 2L, startOfDay, endOfDay))
        .thenReturn(List.of(schedule));
    when(seatRepository.countAvailableSeatsByScheduleId(1L)).thenReturn(5L);

    FlightSearchResponse result = mySqlSearchProcessor.search(searchRequest);

    assertNotNull(result);
    assertNotNull(result.getFlights());
    verify(scheduleRepository).findByRouteAndDateRange(anyLong(), anyLong(), any(), any());
  }

  @Test
  void testSearch_NoFlightsFound() {
    LocalDate departureDate = searchRequest.getDepartureDate();
    LocalDateTime startOfDay = departureDate.atStartOfDay();
    LocalDateTime endOfDay = departureDate.atTime(LocalTime.MAX);

    when(airportRepository.findByIdentifier("DEL")).thenReturn(Optional.of(sourceAirport));
    when(airportRepository.findByIdentifier("BOM")).thenReturn(Optional.of(destAirport));
    when(scheduleRepository.findByRouteAndDateRange(1L, 2L, startOfDay, endOfDay))
        .thenReturn(new ArrayList<>());

    FlightSearchResponse result = mySqlSearchProcessor.search(searchRequest);

    assertNotNull(result);
    assertEquals(0, result.getTotalOptions());
  }

  @Test
  void testSearch_DirectOnly_True() {
    searchRequest.setDirectOnly(true);
    LocalDate departureDate = searchRequest.getDepartureDate();
    LocalDateTime startOfDay = departureDate.atStartOfDay();
    LocalDateTime endOfDay = departureDate.atTime(LocalTime.MAX);

    when(airportRepository.findByIdentifier("DEL")).thenReturn(Optional.of(sourceAirport));
    when(airportRepository.findByIdentifier("BOM")).thenReturn(Optional.of(destAirport));
    when(scheduleRepository.findByRouteAndDateRange(1L, 2L, startOfDay, endOfDay))
        .thenReturn(List.of(schedule));
    when(seatRepository.countAvailableSeatsByScheduleId(1L)).thenReturn(5L);

    FlightSearchResponse result = mySqlSearchProcessor.search(searchRequest);

    assertNotNull(result);
    verify(scheduleRepository, never()).findBySourceAndDateRange(anyLong(), any(), any());
  }

  @Test
  void testGetSourceType() {
    String sourceType = mySqlSearchProcessor.getSourceType();
    assertEquals(Constants.SEARCH_PROCESSOR_MYSQL, sourceType);
  }
}
