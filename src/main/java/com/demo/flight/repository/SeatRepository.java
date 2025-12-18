package com.demo.flight.repository;

import com.demo.flight.entity.Seat;
import com.demo.flight.enums.SeatClass;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Seat entity operations.
 *
 * <p>Provides CRUD operations and custom query methods for seat data access. Includes methods for
 * finding available seats for booking.
 *
 * @author Flight System
 * @version 1.0
 */
@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

  /**
   * Find all seats for a specific schedule.
   *
   * @param scheduleId Schedule ID
   * @return List of seats for the schedule
   */
  List<Seat> findByScheduleId(Long scheduleId);

  /**
   * Find available (non-reserved) seats for a schedule.
   *
   * @param scheduleId Schedule ID
   * @return List of available seats
   */
  @Query(
      "SELECT s FROM Seat s WHERE s.schedule.id = :scheduleId "
          + "AND s.isReserved = false ORDER BY s.seatClass, s.seatIdentifier")
  List<Seat> findAvailableSeatsByScheduleId(@Param("scheduleId") Long scheduleId);

  /**
   * Find available seats for a schedule by seat class.
   *
   * @param scheduleId Schedule ID
   * @param seatClass Seat class
   * @return List of available seats in the specified class
   */
  @Query(
      "SELECT s FROM Seat s WHERE s.schedule.id = :scheduleId "
          + "AND s.seatClass = :seatClass AND s.isReserved = false "
          + "ORDER BY s.seatIdentifier")
  List<Seat> findAvailableSeatsByScheduleIdAndClass(
      @Param("scheduleId") Long scheduleId, @Param("seatClass") SeatClass seatClass);

  /**
   * Count available seats for a schedule.
   *
   * @param scheduleId Schedule ID
   * @return Count of available seats
   */
  @Query(
      "SELECT COUNT(s) FROM Seat s WHERE s.schedule.id = :scheduleId " + "AND s.isReserved = false")
  Long countAvailableSeatsByScheduleId(@Param("scheduleId") Long scheduleId);

  /**
   * Count available seats for multiple schedules. Used for multi-hop flight availability check.
   *
   * @param scheduleIds List of schedule IDs
   * @return Count of available seats across all schedules
   */
  @Query(
      "SELECT COUNT(s) FROM Seat s WHERE s.schedule.id IN :scheduleIds "
          + "AND s.isReserved = false")
  Long countAvailableSeatsByScheduleIds(@Param("scheduleIds") List<Long> scheduleIds);

  /**
   * Find seats by schedule IDs. Used for multi-hop flight seat availability.
   *
   * @param scheduleIds List of schedule IDs
   * @return List of seats for the schedules
   */
  List<Seat> findByScheduleIdIn(List<Long> scheduleIds);
}
