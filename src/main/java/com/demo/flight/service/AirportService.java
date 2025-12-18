package com.demo.flight.service;

import com.demo.flight.domain.request.AirportRequest;
import com.demo.flight.entity.Airport;
import java.util.List;

/**
 * Service interface for Airport entity operations.
 *
 * <p>Defines contract for CRUD operations and business logic related to airports.
 *
 * @author Flight System
 * @version 1.0
 */
public interface AirportService {

  /**
   * Create a new airport.
   *
   * @param request Airport creation request
   * @return Created airport entity
   */
  Airport createAirport(AirportRequest request);

  /**
   * Get airport by ID.
   *
   * @param id Airport ID
   * @return Airport entity
   * @throws com.demo.flight.exception.ResourceNotFoundException if airport not found
   */
  Airport getAirportById(Long id);

  /**
   * Get airport by identifier.
   *
   * @param identifier Airport identifier (IATA/ICAO code)
   * @return Airport entity
   * @throws com.demo.flight.exception.ResourceNotFoundException if airport not found
   */
  Airport getAirportByIdentifier(String identifier);

  /**
   * Get all airports.
   *
   * @return List of all airports
   */
  List<Airport> getAllAirports();

  /**
   * Get all active airports.
   *
   * @return List of active airports
   */
  List<Airport> getActiveAirports();

  /**
   * Update an existing airport.
   *
   * @param id Airport ID
   * @param request Airport update request
   * @return Updated airport entity
   * @throws com.demo.flight.exception.ResourceNotFoundException if airport not found
   */
  Airport updateAirport(Long id, AirportRequest request);

  /**
   * Delete an airport (soft delete by setting isActive to false).
   *
   * @param id Airport ID
   */
  void deleteAirport(Long id);
}
