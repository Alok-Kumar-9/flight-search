package com.demo.flight.repository;

import com.demo.flight.entity.Schedule;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Schedule entity operations.
 *
 * <p>Provides CRUD operations and custom query methods for schedule data access. Includes methods
 * for finding schedules by route, date, and time ranges.
 *
 * @author Flight System
 * @version 1.0
 */
@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

  /**
   * Find schedules by source and destination airports.
   *
   * @param sourceAirportId Source airport ID
   * @param destinationAirportId Destination airport ID
   * @return List of schedules for the route
   */
  @Query(
      "SELECT s FROM Schedule s WHERE s.sourceAirport.id = :sourceId "
          + "AND s.destinationAirport.id = :destId AND s.isActive = true")
  List<Schedule> findByRoute(
      @Param("sourceId") Long sourceAirportId, @Param("destId") Long destinationAirportId);

  /**
   * Find schedules by source, destination, and departure date range. Searches for schedules within
   * the entire day of the given date.
   *
   * @param sourceAirportId Source airport ID
   * @param destinationAirportId Destination airport ID
   * @param startOfDay Start of the day (00:00:00)
   * @param endOfDay End of the day (23:59:59)
   * @return List of schedules matching the criteria
   */
  @Query(
      "SELECT s FROM Schedule s WHERE s.sourceAirport.id = :sourceId "
          + "AND s.destinationAirport.id = :destId "
          + "AND s.departureTime >= :startTime AND s.departureTime <= :endTime "
          + "AND s.isActive = true ORDER BY s.basePrice ASC")
  List<Schedule> findByRouteAndDateRange(
      @Param("sourceId") Long sourceAirportId,
      @Param("destId") Long destinationAirportId,
      @Param("startTime") LocalDateTime startOfDay,
      @Param("endTime") LocalDateTime endOfDay);

  /**
   * Find schedules by source airport and departure time range. Used for finding connecting flights.
   *
   * @param sourceAirportId Source airport ID
   * @param minDepartureTime Minimum departure time (for connection window)
   * @param maxDepartureTime Maximum departure time
   * @return List of schedules from the source airport
   */
  @Query(
      "SELECT s FROM Schedule s WHERE s.sourceAirport.id = :sourceId "
          + "AND s.departureTime >= :minTime AND s.departureTime <= :maxTime "
          + "AND s.isActive = true ORDER BY s.departureTime ASC")
  List<Schedule> findBySourceAndDepartureTimeRange(
      @Param("sourceId") Long sourceAirportId,
      @Param("minTime") LocalDateTime minDepartureTime,
      @Param("maxTime") LocalDateTime maxDepartureTime);

  /**
   * Find schedules by source airport only (any destination) within date range. Used for finding
   * first leg of multi-hop flights.
   *
   * @param sourceAirportId Source airport ID
   * @param startOfDay Start of the day
   * @param endOfDay End of the day
   * @return List of schedules from the source airport
   */
  @Query(
      "SELECT s FROM Schedule s WHERE s.sourceAirport.id = :sourceId "
          + "AND s.departureTime >= :startTime AND s.departureTime <= :endTime "
          + "AND s.isActive = true ORDER BY s.departureTime ASC")
  List<Schedule> findBySourceAndDateRange(
      @Param("sourceId") Long sourceAirportId,
      @Param("startTime") LocalDateTime startOfDay,
      @Param("endTime") LocalDateTime endOfDay);

  /**
   * Find schedules by destination airport and arrival time range. Used for finding connecting
   * flights.
   *
   * @param destinationAirportId Destination airport ID
   * @param minArrivalTime Minimum arrival time
   * @param maxArrivalTime Maximum arrival time
   * @return List of schedules to the destination airport
   */
  @Query(
      "SELECT s FROM Schedule s WHERE s.destinationAirport.id = :destId "
          + "AND s.arrivalTime >= :minTime AND s.arrivalTime <= :maxTime "
          + "AND s.isActive = true ORDER BY s.arrivalTime ASC")
  List<Schedule> findByDestinationAndArrivalTimeRange(
      @Param("destId") Long destinationAirportId,
      @Param("minTime") LocalDateTime minArrivalTime,
      @Param("maxTime") LocalDateTime maxArrivalTime);

  /**
   * Find schedules that arrived in the last hour. Used by cron job to generate future schedules.
   *
   * @param oneHourAgo Time one hour ago
   * @param now Current time
   * @return List of schedules that arrived in the last hour
   */
  @Query(
      "SELECT DISTINCT s FROM Schedule s WHERE s.arrivalTime >= :oneHourAgo "
          + "AND s.arrivalTime <= :now AND s.isActive = true")
  List<Schedule> findSchedulesArrivedInLastHour(
      @Param("oneHourAgo") LocalDateTime oneHourAgo, @Param("now") LocalDateTime now);

  /**
   * Check if a schedule with the same flight, route, and times already exists.
   *
   * @param flightId Flight ID
   * @param sourceAirportId Source airport ID
   * @param destinationAirportId Destination airport ID
   * @param departureTime Departure time
   * @param arrivalTime Arrival time
   * @return Optional Schedule if found
   */
  @Query(
      "SELECT s FROM Schedule s WHERE s.flight.id = :flightId "
          + "AND s.sourceAirport.id = :sourceId AND s.destinationAirport.id = :destId "
          + "AND s.departureTime = :depTime AND s.arrivalTime = :arrTime")
  Optional<Schedule> findDuplicateSchedule(
      @Param("flightId") Long flightId,
      @Param("sourceId") Long sourceAirportId,
      @Param("destId") Long destinationAirportId,
      @Param("depTime") LocalDateTime departureTime,
      @Param("arrTime") LocalDateTime arrivalTime);

  /**
   * Find all schedules for a specific flight.
   *
   * @param flightId Flight ID
   * @return List of schedules for the flight
   */
  List<Schedule> findByFlightId(Long flightId);
}
