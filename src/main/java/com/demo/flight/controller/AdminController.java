package com.demo.flight.controller;

import com.demo.flight.constants.Constants;
import com.demo.flight.domain.request.AirportRequest;
import com.demo.flight.domain.request.FlightRequest;
import com.demo.flight.domain.request.ScheduleRequest;
import com.demo.flight.domain.request.ScheduleSegment;
import com.demo.flight.domain.request.SeatRequest;
import com.demo.flight.domain.response.ApiResponse;
import com.demo.flight.domain.response.SeatResponse;
import com.demo.flight.entity.Airport;
import com.demo.flight.entity.Flight;
import com.demo.flight.entity.Schedule;
import com.demo.flight.service.AirportService;
import com.demo.flight.service.FlightService;
import com.demo.flight.service.ScheduleService;
import com.demo.flight.service.SeatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * Admin Controller for managing flights, airports, and schedules.
 *
 * <p>Provides CRUD operations for all master data entities. All endpoints require admin privileges
 * (authentication can be added later).
 *
 * @author Flight System
 * @version 1.0
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Slf4j
@Validated
@Tag(name = "Admin", description = "Admin APIs for managing flights, airports, and schedules")
public class AdminController {

  private final AirportService airportService;
  private final FlightService flightService;
  private final ScheduleService scheduleService;
  private final SeatService seatService;

  // ==================== Airport APIs ====================

  /**
   * Create a new airport.
   *
   * @param request Airport creation request
   * @return Created airport
   */
  @PostMapping("/airports")
  @Operation(summary = "Create airport", description = "Create a new airport with provided details")
  public ResponseEntity<ApiResponse<Airport>> createAirport(
      @Valid @RequestBody AirportRequest request) {
    log.info("Creating airport: {}", request.getIdentifier());
    Airport airport = airportService.createAirport(request);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(ApiResponse.success(airport, Constants.MESSAGE_AIRPORT_CREATED_SUCCESSFULLY));
  }

  /**
   * Get airport by ID.
   *
   * @param id Airport ID
   * @return Airport details
   */
  @GetMapping("/airports/{id}")
  @Operation(summary = "Get airport by ID", description = "Retrieve airport details by ID")
  public ResponseEntity<ApiResponse<Airport>> getAirportById(
      @PathVariable @NotNull @Positive(message = "Airport ID must be a positive number") Long id) {
    Airport airport = airportService.getAirportById(id);
    return ResponseEntity.ok(ApiResponse.success(airport));
  }

  /**
   * Get all airports.
   *
   * @return List of all airports
   */
  @GetMapping("/airports")
  @Operation(summary = "Get all airports", description = "Retrieve all airports in the system")
  public ResponseEntity<ApiResponse<List<Airport>>> getAllAirports() {
    List<Airport> airports = airportService.getAllAirports();
    return ResponseEntity.ok(ApiResponse.success(airports));
  }

  /**
   * Update airport.
   *
   * @param id Airport ID
   * @param request Airport update request
   * @return Updated airport
   */
  @PutMapping("/airports/{id}")
  @Operation(summary = "Update airport", description = "Update airport details")
  public ResponseEntity<ApiResponse<Airport>> updateAirport(
      @PathVariable @NotNull @Positive(message = "Airport ID must be a positive number") Long id,
      @Valid @RequestBody AirportRequest request) {
    log.info("Updating airport with id: {}", id);
    Airport airport = airportService.updateAirport(id, request);
    return ResponseEntity.ok(
        ApiResponse.success(airport, Constants.MESSAGE_AIRPORT_UPDATED_SUCCESSFULLY));
  }

  /**
   * Delete airport (soft delete).
   *
   * @param id Airport ID
   * @return Success response
   */
  @DeleteMapping("/airports/{id}")
  @Operation(summary = "Delete airport", description = "Soft delete an airport")
  public ResponseEntity<ApiResponse<Void>> deleteAirport(
      @PathVariable @NotNull @Positive(message = "Airport ID must be a positive number") Long id) {
    airportService.deleteAirport(id);
    return ResponseEntity.ok(
        ApiResponse.success(null, Constants.MESSAGE_AIRPORT_DELETED_SUCCESSFULLY));
  }

  // ==================== Flight APIs ====================

  /**
   * Create a new flight.
   *
   * @param request Flight creation request
   * @return Created flight
   */
  @PostMapping("/flights")
  @Operation(summary = "Create flight", description = "Create a new flight with provided details")
  public ResponseEntity<ApiResponse<Flight>> createFlight(
      @Valid @RequestBody FlightRequest request) {
    log.info("Creating flight: {}", request.getIdentifier());
    Flight flight = flightService.createFlight(request);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(ApiResponse.success(flight, Constants.MESSAGE_FLIGHT_CREATED_SUCCESSFULLY));
  }

  /**
   * Get flight by ID.
   *
   * @param id Flight ID
   * @return Flight details
   */
  @GetMapping("/flights/{id}")
  @Operation(summary = "Get flight by ID", description = "Retrieve flight details by ID")
  public ResponseEntity<ApiResponse<Flight>> getFlightById(
      @PathVariable @NotNull @Positive(message = "Flight ID must be a positive number") Long id) {
    Flight flight = flightService.getFlightById(id);
    return ResponseEntity.ok(ApiResponse.success(flight));
  }

  /**
   * Get all flights.
   *
   * @return List of all flights
   */
  @GetMapping("/flights")
  @Operation(summary = "Get all flights", description = "Retrieve all flights in the system")
  public ResponseEntity<ApiResponse<List<Flight>>> getAllFlights() {
    List<Flight> flights = flightService.getAllFlights();
    return ResponseEntity.ok(ApiResponse.success(flights));
  }

  /**
   * Update flight.
   *
   * @param id Flight ID
   * @param request Flight update request
   * @return Updated flight
   */
  @PutMapping("/flights/{id}")
  @Operation(summary = "Update flight", description = "Update flight details")
  public ResponseEntity<ApiResponse<Flight>> updateFlight(
      @PathVariable @NotNull @Positive(message = "Flight ID must be a positive number") Long id,
      @Valid @RequestBody FlightRequest request) {
    log.info("Updating flight with id: {}", id);
    Flight flight = flightService.updateFlight(id, request);
    return ResponseEntity.ok(
        ApiResponse.success(flight, Constants.MESSAGE_FLIGHT_UPDATED_SUCCESSFULLY));
  }

  /**
   * Delete flight (soft delete).
   *
   * @param id Flight ID
   * @return Success response
   */
  @DeleteMapping("/flights/{id}")
  @Operation(summary = "Delete flight", description = "Soft delete a flight")
  public ResponseEntity<ApiResponse<Void>> deleteFlight(
      @PathVariable @NotNull @Positive(message = "Flight ID must be a positive number") Long id) {
    flightService.deleteFlight(id);
    return ResponseEntity.ok(
        ApiResponse.success(null, Constants.MESSAGE_FLIGHT_DELETED_SUCCESSFULLY));
  }

  // ==================== Schedule APIs ====================

  /**
   * Create schedules for a flight.
   *
   * <p>Creates multiple schedule segments and generates schedules for the next 6 months.
   *
   * @param request Schedule creation request with multiple segments
   * @return List of created schedules
   */
  @PostMapping("/schedules")
  @Operation(
      summary = "Create schedules",
      description =
          "Create schedules for a flight with multiple segments. "
              + "Schedules are generated for the next 6 months based on frequency.")
  public ResponseEntity<ApiResponse<List<Schedule>>> createSchedules(
      @Valid @RequestBody ScheduleRequest request) {
    log.info("Creating schedules for flight: {}", request.getFlightId());
    List<Schedule> schedules = scheduleService.createSchedules(request);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(ApiResponse.success(schedules, Constants.MESSAGE_SCHEDULE_CREATED_SUCCESSFULLY));
  }

  /**
   * Get schedule by ID.
   *
   * @param id Schedule ID
   * @return Schedule details
   */
  @GetMapping("/schedules/{id}")
  @Operation(summary = "Get schedule by ID", description = "Retrieve schedule details by ID")
  public ResponseEntity<ApiResponse<Schedule>> getScheduleById(
      @PathVariable @NotNull @Positive(message = "Schedule ID must be a positive number") Long id) {
    Schedule schedule = scheduleService.getScheduleById(id);
    return ResponseEntity.ok(ApiResponse.success(schedule));
  }

  /**
   * Get all schedules.
   *
   * @return List of all schedules
   */
  @GetMapping("/schedules")
  @Operation(summary = "Get all schedules", description = "Retrieve all schedules in the system")
  public ResponseEntity<ApiResponse<List<Schedule>>> getAllSchedules() {
    List<Schedule> schedules = scheduleService.getAllSchedules();
    return ResponseEntity.ok(ApiResponse.success(schedules));
  }

  /**
   * Update schedule.
   *
   * @param id Schedule ID
   * @param request Schedule update request
   * @return Updated schedule
   */
  @PutMapping("/schedules/{id}")
  @Operation(summary = "Update schedule", description = "Update schedule details")
  public ResponseEntity<ApiResponse<Schedule>> updateSchedule(
      @PathVariable @NotNull @Positive(message = "Schedule ID must be a positive number") Long id,
      @Valid @RequestBody ScheduleSegment request) {
    log.info("Updating schedule with id: {}", id);
    Schedule schedule = scheduleService.updateSchedule(id, request);
    return ResponseEntity.ok(
        ApiResponse.success(schedule, Constants.MESSAGE_SCHEDULE_UPDATED_SUCCESSFULLY));
  }

  /**
   * Delete schedule (soft delete).
   *
   * @param id Schedule ID
   * @return Success response
   */
  @DeleteMapping("/schedules/{id}")
  @Operation(summary = "Delete schedule", description = "Soft delete a schedule")
  public ResponseEntity<ApiResponse<Void>> deleteSchedule(
      @PathVariable @NotNull @Positive(message = "Schedule ID must be a positive number") Long id) {
    scheduleService.deleteSchedule(id);
    return ResponseEntity.ok(
        ApiResponse.success(null, Constants.MESSAGE_SCHEDULE_DELETED_SUCCESSFULLY));
  }

  // ==================== Seat APIs ====================

  /**
   * Create a new seat.
   *
   * @param request Seat creation request
   * @return Created seat
   */
  @PostMapping("/seats")
  @Operation(summary = "Create seat", description = "Create a new seat with provided details")
  public ResponseEntity<ApiResponse<SeatResponse>> createSeat(
      @Valid @RequestBody SeatRequest request) {
    log.info(
        "Creating seat: {} for schedule: {}", request.getSeatIdentifier(), request.getScheduleId());
    SeatResponse seat = seatService.createSeat(request);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(ApiResponse.success(seat, Constants.MESSAGE_SEAT_CREATED_SUCCESSFULLY));
  }

  /**
   * Get seat by ID.
   *
   * @param id Seat ID
   * @return Seat details
   */
  @GetMapping("/seats/{id}")
  @Operation(summary = "Get seat by ID", description = "Retrieve seat details by ID")
  public ResponseEntity<ApiResponse<SeatResponse>> getSeatById(
      @PathVariable @NotNull @Positive(message = "Seat ID must be a positive number") Long id) {
    SeatResponse seat = seatService.getSeatById(id);
    return ResponseEntity.ok(ApiResponse.success(seat));
  }

  /**
   * Get all seats for a schedule.
   *
   * @param scheduleId Schedule ID
   * @return List of seats for the schedule
   */
  @GetMapping("/schedules/{scheduleId}/seats")
  @Operation(
      summary = "Get seats by schedule ID",
      description = "Retrieve all seats for a specific schedule")
  public ResponseEntity<ApiResponse<List<SeatResponse>>> getSeatsByScheduleId(
      @PathVariable @NotNull @Positive(message = "Schedule ID must be a positive number")
          Long scheduleId) {
    List<SeatResponse> seats = seatService.getSeatsByScheduleId(scheduleId);
    return ResponseEntity.ok(ApiResponse.success(seats));
  }

  /**
   * Get all seats.
   *
   * @return List of all seats
   */
  @GetMapping("/seats")
  @Operation(summary = "Get all seats", description = "Retrieve all seats in the system")
  public ResponseEntity<ApiResponse<List<SeatResponse>>> getAllSeats() {
    List<SeatResponse> seats = seatService.getAllSeats();
    return ResponseEntity.ok(ApiResponse.success(seats));
  }

  /**
   * Update seat.
   *
   * @param id Seat ID
   * @param request Seat update request
   * @return Updated seat
   */
  @PutMapping("/seats/{id}")
  @Operation(summary = "Update seat", description = "Update seat details")
  public ResponseEntity<ApiResponse<SeatResponse>> updateSeat(
      @PathVariable @NotNull @Positive(message = "Seat ID must be a positive number") Long id,
      @Valid @RequestBody SeatRequest request) {
    log.info("Updating seat with id: {}", id);
    SeatResponse seat = seatService.updateSeat(id, request);
    return ResponseEntity.ok(
        ApiResponse.success(seat, Constants.MESSAGE_SEAT_UPDATED_SUCCESSFULLY));
  }

  /**
   * Delete seat.
   *
   * @param id Seat ID
   * @return Success response
   */
  @DeleteMapping("/seats/{id}")
  @Operation(summary = "Delete seat", description = "Delete a seat")
  public ResponseEntity<ApiResponse<Void>> deleteSeat(
      @PathVariable @NotNull @Positive(message = "Seat ID must be a positive number") Long id) {
    seatService.deleteSeat(id);
    return ResponseEntity.ok(
        ApiResponse.success(null, Constants.MESSAGE_SEAT_DELETED_SUCCESSFULLY));
  }
}
