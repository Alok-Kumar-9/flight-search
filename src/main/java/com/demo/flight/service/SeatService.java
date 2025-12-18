package com.demo.flight.service;

import com.demo.flight.domain.request.SeatRequest;
import com.demo.flight.domain.response.SeatResponse;
import java.util.List;

/**
 * Service interface for Seat entity operations.
 *
 * <p>Defines contract for CRUD operations and business logic related to seats.
 *
 * @author Flight System
 * @version 1.0
 */
public interface SeatService {

  /**
   * Create a new seat.
   *
   * @param request Seat creation request
   * @return Created seat entity
   */
  SeatResponse createSeat(SeatRequest request);

  /**
   * Get seat by ID.
   *
   * @param id Seat ID
   * @return Seat entity
   * @throws com.demo.flight.exception.ResourceNotFoundException if seat not found
   */
  SeatResponse getSeatById(Long id);

  /**
   * Get all seats for a schedule.
   *
   * @param scheduleId Schedule ID
   * @return List of seats for the schedule
   */
  List<SeatResponse> getSeatsByScheduleId(Long scheduleId);

  /**
   * Get all seats.
   *
   * @return List of all seats
   */
  List<SeatResponse> getAllSeats();

  /**
   * Update an existing seat.
   *
   * @param id Seat ID
   * @param request Seat update request
   * @return Updated seat entity
   * @throws com.demo.flight.exception.ResourceNotFoundException if seat not found
   */
  SeatResponse updateSeat(Long id, SeatRequest request);

  /**
   * Delete a seat.
   *
   * @param id Seat ID
   */
  void deleteSeat(Long id);
}
