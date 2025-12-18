package com.demo.flight.service;

import com.demo.flight.domain.request.FlightRequest;
import com.demo.flight.entity.Flight;
import java.util.List;

/**
 * Service interface for Flight entity operations.
 *
 * <p>Defines contract for CRUD operations and business logic related to flights.
 *
 * @author Flight System
 * @version 1.0
 */
public interface FlightService {

  /**
   * Create a new flight.
   *
   * @param request Flight creation request
   * @return Created flight entity
   */
  Flight createFlight(FlightRequest request);

  /**
   * Get flight by ID.
   *
   * @param id Flight ID
   * @return Flight entity
   * @throws com.demo.flight.exception.ResourceNotFoundException if flight not found
   */
  Flight getFlightById(Long id);

  /**
   * Get flight by identifier.
   *
   * @param identifier Flight identifier
   * @return Flight entity
   * @throws com.demo.flight.exception.ResourceNotFoundException if flight not found
   */
  Flight getFlightByIdentifier(String identifier);

  /**
   * Get all flights.
   *
   * @return List of all flights
   */
  List<Flight> getAllFlights();

  /**
   * Get all active flights.
   *
   * @return List of active flights
   */
  List<Flight> getActiveFlights();

  /**
   * Update an existing flight.
   *
   * @param id Flight ID
   * @param request Flight update request
   * @return Updated flight entity
   * @throws com.demo.flight.exception.ResourceNotFoundException if flight not found
   */
  Flight updateFlight(Long id, FlightRequest request);

  /**
   * Delete a flight (soft delete by setting isActive to false).
   *
   * @param id Flight ID
   */
  void deleteFlight(Long id);
}
