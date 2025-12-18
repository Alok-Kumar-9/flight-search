package com.demo.flight.service;

import com.demo.flight.domain.request.ScheduleRequest;
import com.demo.flight.domain.request.ScheduleSegment;
import com.demo.flight.entity.Schedule;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service interface for Schedule entity operations.
 *
 * <p>Defines contract for CRUD operations and business logic related to schedules. Includes methods
 * for generating future schedules based on frequency.
 *
 * @author Flight System
 * @version 1.0
 */
public interface ScheduleService {

  /**
   * Create schedules from a schedule request.
   *
   * <p>Parses the request and creates multiple schedule entities for each segment. Generates
   * schedules for the next 6 months based on frequency.
   *
   * @param request Schedule creation request with multiple segments
   * @return List of created schedule entities
   */
  List<Schedule> createSchedules(ScheduleRequest request);

  /**
   * Get schedule by ID.
   *
   * @param id Schedule ID
   * @return Schedule entity
   * @throws com.demo.flight.exception.ResourceNotFoundException if schedule not found
   */
  Schedule getScheduleById(Long id);

  /**
   * Get all schedules.
   *
   * @return List of all schedules
   */
  List<Schedule> getAllSchedules();

  /**
   * Update an existing schedule.
   *
   * @param id Schedule ID
   * @param request Schedule update request
   * @return Updated schedule entity
   * @throws com.demo.flight.exception.ResourceNotFoundException if schedule not found
   */
  Schedule updateSchedule(Long id, ScheduleSegment request);

  /**
   * Delete a schedule (soft delete by setting isActive to false).
   *
   * @param id Schedule ID
   */
  void deleteSchedule(Long id);

  /**
   * Generate future schedules for schedules that arrived in the last hour.
   *
   * <p>This method is called by the cron job to generate schedules for today + 6 months for
   * schedules that have just completed their journey.
   *
   * @param oneHourAgo Time one hour ago
   * @param now Current time
   */
  void generateFutureSchedules(LocalDateTime oneHourAgo, LocalDateTime now);
}
