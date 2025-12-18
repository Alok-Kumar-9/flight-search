package com.demo.flight.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.demo.flight.domain.request.FlightRequest;
import com.demo.flight.entity.Flight;
import com.demo.flight.exception.ResourceNotFoundException;
import com.demo.flight.exception.ValidationException;
import com.demo.flight.repository.FlightRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FlightServiceImplTest {

  @Mock private FlightRepository flightRepository;

  @InjectMocks private FlightServiceImpl flightService;

  private FlightRequest flightRequest;
  private Flight flight;

  @BeforeEach
  void setUp() {
    flightRequest =
        FlightRequest.builder()
            .identifier("6E123")
            .airlineCompany("IndiGo")
            .provider("IndiGo")
            .series("6E")
            .aircraftType("A320")
            .isActive(true)
            .build();

    flight =
        Flight.builder()
            .id(1L)
            .identifier("6E123")
            .airlineCompany("IndiGo")
            .provider("IndiGo")
            .series("6E")
            .aircraftType("A320")
            .isActive(true)
            .build();
  }

  @Test
  void testCreateFlight_Success() {
    when(flightRepository.findByIdentifier("6E123")).thenReturn(Optional.empty());
    when(flightRepository.save(any(Flight.class))).thenReturn(flight);

    Flight result = flightService.createFlight(flightRequest);

    assertNotNull(result);
    assertEquals("6E123", result.getIdentifier());
    verify(flightRepository).findByIdentifier("6E123");
    verify(flightRepository).save(any(Flight.class));
  }

  @Test
  void testCreateFlight_DuplicateIdentifier() {
    when(flightRepository.findByIdentifier("6E123")).thenReturn(Optional.of(flight));

    ValidationException exception =
        assertThrows(ValidationException.class, () -> flightService.createFlight(flightRequest));

    assertTrue(exception.getMessage().contains("already exists"));
    verify(flightRepository, never()).save(any(Flight.class));
  }

  @Test
  void testGetFlightById_Success() {
    when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));

    Flight result = flightService.getFlightById(1L);

    assertNotNull(result);
    assertEquals(1L, result.getId());
    assertEquals("6E123", result.getIdentifier());
  }

  @Test
  void testGetFlightById_NotFound() {
    when(flightRepository.findById(1L)).thenReturn(Optional.empty());

    ResourceNotFoundException exception =
        assertThrows(ResourceNotFoundException.class, () -> flightService.getFlightById(1L));

    assertTrue(exception.getMessage().contains("not found"));
  }

  @Test
  void testGetFlightById_InvalidId() {
    assertThrows(ValidationException.class, () -> flightService.getFlightById(null));
    assertThrows(ValidationException.class, () -> flightService.getFlightById(0L));
  }

  @Test
  void testGetAllFlights() {
    List<Flight> flights = List.of(flight);
    when(flightRepository.findAll()).thenReturn(flights);

    List<Flight> result = flightService.getAllFlights();

    assertNotNull(result);
    assertEquals(1, result.size());
  }

  @Test
  void testUpdateFlight_Success() {
    FlightRequest updateRequest =
        FlightRequest.builder()
            .identifier("6E123")
            .airlineCompany("Updated Airline")
            .provider("IndiGo")
            .series("6E")
            .aircraftType("A320")
            .isActive(true)
            .build();

    when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
    when(flightRepository.save(any(Flight.class))).thenReturn(flight);

    Flight result = flightService.updateFlight(1L, updateRequest);

    assertNotNull(result);
    verify(flightRepository).save(any(Flight.class));
  }

  @Test
  void testDeleteFlight_Success() {
    when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
    when(flightRepository.save(any(Flight.class))).thenReturn(flight);

    flightService.deleteFlight(1L);

    verify(flightRepository).save(any(Flight.class));
    assertFalse(flight.getIsActive());
  }
}
