package com.demo.flight.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.demo.flight.domain.request.AirportRequest;
import com.demo.flight.entity.Airport;
import com.demo.flight.exception.ResourceNotFoundException;
import com.demo.flight.exception.ValidationException;
import com.demo.flight.repository.AirportRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AirportServiceImplTest {

  @Mock private AirportRepository airportRepository;

  @InjectMocks private AirportServiceImpl airportService;

  private AirportRequest airportRequest;
  private Airport airport;

  @BeforeEach
  void setUp() {
    airportRequest =
        AirportRequest.builder()
            .identifier("DEL")
            .name("Indira Gandhi International Airport")
            .city("New Delhi")
            .country("India")
            .latitude(new BigDecimal("28.5562"))
            .longitude(new BigDecimal("77.1000"))
            .timezone("IST")
            .isActive(true)
            .build();

    airport =
        Airport.builder()
            .id(1L)
            .identifier("DEL")
            .name("Indira Gandhi International Airport")
            .city("New Delhi")
            .country("India")
            .latitude(new BigDecimal("28.5562"))
            .longitude(new BigDecimal("77.1000"))
            .timezone("IST")
            .isActive(true)
            .build();
  }

  @Test
  void testCreateAirport_Success() {
    when(airportRepository.findByIdentifier("DEL")).thenReturn(Optional.empty());
    when(airportRepository.save(any(Airport.class))).thenReturn(airport);

    Airport result = airportService.createAirport(airportRequest);

    assertNotNull(result);
    assertEquals("DEL", result.getIdentifier());
    verify(airportRepository).findByIdentifier("DEL");
    verify(airportRepository).save(any(Airport.class));
  }

  @Test
  void testCreateAirport_DuplicateIdentifier() {
    when(airportRepository.findByIdentifier("DEL")).thenReturn(Optional.of(airport));

    ValidationException exception =
        assertThrows(ValidationException.class, () -> airportService.createAirport(airportRequest));

    assertTrue(exception.getMessage().contains("already exists"));
    verify(airportRepository, never()).save(any(Airport.class));
  }

  @Test
  void testGetAirportById_Success() {
    when(airportRepository.findById(1L)).thenReturn(Optional.of(airport));

    Airport result = airportService.getAirportById(1L);

    assertNotNull(result);
    assertEquals(1L, result.getId());
    assertEquals("DEL", result.getIdentifier());
  }

  @Test
  void testGetAirportById_NotFound() {
    when(airportRepository.findById(1L)).thenReturn(Optional.empty());

    ResourceNotFoundException exception =
        assertThrows(ResourceNotFoundException.class, () -> airportService.getAirportById(1L));

    assertTrue(exception.getMessage().contains("not found"));
  }

  @Test
  void testGetAirportById_InvalidId() {
    assertThrows(ValidationException.class, () -> airportService.getAirportById(null));
    assertThrows(ValidationException.class, () -> airportService.getAirportById(0L));
    assertThrows(ValidationException.class, () -> airportService.getAirportById(-1L));
  }

  @Test
  void testGetAirportByIdentifier_Success() {
    when(airportRepository.findByIdentifier("DEL")).thenReturn(Optional.of(airport));

    Airport result = airportService.getAirportByIdentifier("DEL");

    assertNotNull(result);
    assertEquals("DEL", result.getIdentifier());
  }

  @Test
  void testGetAllAirports() {
    List<Airport> airports = List.of(airport);
    when(airportRepository.findAll()).thenReturn(airports);

    List<Airport> result = airportService.getAllAirports();

    assertNotNull(result);
    assertEquals(1, result.size());
  }

  @Test
  void testUpdateAirport_Success() {
    AirportRequest updateRequest =
        AirportRequest.builder()
            .identifier("DEL")
            .name("Updated Name")
            .city("New Delhi")
            .country("India")
            .latitude(new BigDecimal("28.5562"))
            .longitude(new BigDecimal("77.1000"))
            .timezone("IST")
            .isActive(true)
            .build();

    when(airportRepository.findById(1L)).thenReturn(Optional.of(airport));
    when(airportRepository.save(any(Airport.class))).thenReturn(airport);

    Airport result = airportService.updateAirport(1L, updateRequest);

    assertNotNull(result);
    verify(airportRepository).save(any(Airport.class));
  }

  @Test
  void testUpdateAirport_NotFound() {
    when(airportRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(
        ResourceNotFoundException.class, () -> airportService.updateAirport(1L, airportRequest));
  }

  @Test
  void testDeleteAirport_Success() {
    when(airportRepository.findById(1L)).thenReturn(Optional.of(airport));
    when(airportRepository.save(any(Airport.class))).thenReturn(airport);

    airportService.deleteAirport(1L);

    verify(airportRepository).save(any(Airport.class));
    assertFalse(airport.getIsActive());
  }
}
